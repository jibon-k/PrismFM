package com.techflyers.compose.file.explorer.screen.viewer.pdf.operations

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Color as AndroidColor
import android.graphics.ColorMatrix
import android.graphics.ColorMatrixColorFilter
import android.graphics.Paint
import android.graphics.pdf.PdfRenderer
import android.net.Uri
import android.util.Log
import androidx.pdf.PdfRect
import com.artifex.mupdf.fitz.Buffer
import com.artifex.mupdf.fitz.ColorSpace
import com.artifex.mupdf.fitz.Font
import com.artifex.mupdf.fitz.Image
import com.artifex.mupdf.fitz.PDFAnnotation
import com.artifex.mupdf.fitz.PDFDocument
import com.artifex.mupdf.fitz.PDFGraftMap
import com.artifex.mupdf.fitz.PDFObject
import com.artifex.mupdf.fitz.PDFPage
import com.artifex.mupdf.fitz.Pixmap
import com.artifex.mupdf.fitz.Quad
import com.artifex.mupdf.fitz.Rect
import com.techflyers.compose.file.explorer.screen.viewer.pdf.core.MuPdfEngine
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.FileOutputStream
import java.util.Locale
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.roundToInt
import kotlin.math.sin

data class PdfStrokePoint(val x: Float, val y: Float)

data class PdfStrokeItem(
    val points: List<PdfStrokePoint>,
    val colorArgb: Int,
    val strokeWidth: Float
)

enum class AnnotationType {
    HIGHLIGHT,
    UNDERLINE,
    STRIKETHROUGH
}

data class PdfAnnotationItem(
    val type: AnnotationType,
    val bounds: List<PdfRect>,
    val colorArgb: Int
)

enum class CompressionLevel(val title: String, val targetDpi: Int, val jpegQuality: Int) {
    HIGH("High Compression (Smallest size)", 120, 58),
    RECOMMENDED("Recommended (Balanced)", 150, 72),
    LOW("Low Compression (High quality)", 200, 82)
}

enum class TargetImageFormat(val extension: String, val mimeType: String, val compressFormat: Bitmap.CompressFormat) {
    JPEG("jpg", "image/jpeg", Bitmap.CompressFormat.JPEG),
    PNG("png", "image/png", Bitmap.CompressFormat.PNG),
    WEBP("webp", "image/webp", Bitmap.CompressFormat.WEBP_LOSSY)
}

object PdfOperations {

    private const val TAG = "PdfOperations"

    private data class PdfPageBounds(
        val originX: Float,
        val originY: Float,
        val width: Float,
        val height: Float
    )

    /**
     * Apply highlights, underlines, and strikethroughs to [targetPdfFile] using native MuPDF
     * annotations with synthesized appearance streams so they render consistently across viewers.
     */
    suspend fun applyAnnotations(
        context: Context,
        targetPdfFile: File,
        annotations: List<PdfAnnotationItem>
    ): Boolean = withContext(Dispatchers.IO) {
        if (annotations.isEmpty()) return@withContext true
        val tempOut = File(targetPdfFile.parentFile, "${targetPdfFile.name}.tmp_${System.currentTimeMillis()}")
        try {
            MuPdfEngine.usePdfDocument(targetPdfFile) { doc ->
                val pageCount = doc.countPages()
                val annotationsByPage = annotations.flatMap { item ->
                    item.bounds.map { rect -> rect to item }
                }.groupBy { it.first.pageNum }

                for ((pageNum, items) in annotationsByPage) {
                    if (pageNum !in 0 until pageCount) continue
                    val page = doc.loadPage(pageNum) as? PDFPage ?: continue
                    try {
                        for ((rect, annotation) in items) {
                            val annotType = when (annotation.type) {
                                AnnotationType.HIGHLIGHT -> PDFAnnotation.TYPE_HIGHLIGHT
                                AnnotationType.UNDERLINE -> PDFAnnotation.TYPE_UNDERLINE
                                AnnotationType.STRIKETHROUGH -> PDFAnnotation.TYPE_STRIKE_OUT
                            }
                            val annot = page.createAnnotation(annotType)
                            try {
                                val c = AndroidColor.valueOf(annotation.colorArgb)
                                annot.addQuadPoint(
                                    Quad(
                                        rect.left, rect.top,
                                        rect.right, rect.top,
                                        rect.left, rect.bottom,
                                        rect.right, rect.bottom
                                    )
                                )
                                annot.setColor(floatArrayOf(c.red(), c.green(), c.blue()))
                                annot.setOpacity(
                                    if (annotation.type == AnnotationType.HIGHLIGHT) 0.38f else 0.95f
                                )
                                annot.update()
                            } finally {
                                try { annot.destroy() } catch (_: Throwable) {}
                            }
                        }
                        page.update()
                    } finally {
                        try { page.destroy() } catch (_: Throwable) {}
                    }
                }
                doc.save(tempOut.absolutePath, "compress")
            }
            replaceAtomically(tempOut, targetPdfFile)
        } catch (e: Exception) {
            Log.e(TAG, "applyAnnotations error", e)
            tempOut.delete()
            false
        }
    }

    /**
     * Compress PDF by downsampling/recompressing embedded raster images at [level.targetDpi]
     * while preserving selectable vector text, fonts, and annotations, followed by MuPDF stream compaction.
     */
    suspend fun compressPdf(
        context: Context,
        sourceUri: Uri,
        destinationFile: File,
        level: CompressionLevel,
        grayscaleScan: Boolean = false,
        onProgress: ((done: Int, total: Int) -> Unit)? = null
    ): Boolean = withContext(Dispatchers.IO) {
        try {
            val sourceSize = querySourceSize(context, sourceUri)
            MuPdfEngine.usePdfDocument(context, sourceUri) { doc ->
                val root = doc.getTrailer().get("Root")
                if (!root.isNull && root.isDictionary) {
                    root.delete("PieceInfo")
                }

                val total = doc.countPages()
                val visitedXrefs = HashSet<Int>()

                for (i in 0 until total) {
                    val pageObj = doc.findPage(i)
                    if (!pageObj.isNull && pageObj.isDictionary) {
                        pageObj.delete("PieceInfo")
                        pageObj.delete("Thumb")
                    }
                    val box = readPageBox(pageObj)
                    val maxWidthPx = (box.width / 72f * level.targetDpi).roundToInt().coerceAtLeast(1)
                    val maxHeightPx = (box.height / 72f * level.targetDpi).roundToInt().coerceAtLeast(1)

                    val resources = pageObj.getInheritable("Resources")
                    if (!resources.isNull && resources.isDictionary) {
                        compressResourcesImages(
                            doc = doc,
                            resources = resources,
                            maxWidthPx = maxWidthPx,
                            maxHeightPx = maxHeightPx,
                            jpegQuality = level.jpegQuality,
                            grayscaleScan = grayscaleScan,
                            visitedXrefs = visitedXrefs
                        )
                    }
                    onProgress?.invoke(i + 1, total)
                }

                doc.save(
                    destinationFile.absolutePath,
                    "compress,compress-images,compress-fonts,garbage=deduplicate,objstms"
                )
            }
            if (!grayscaleScan && sourceSize > 0L && destinationFile.exists() && destinationFile.length() > sourceSize) {
                if (copySourceToFile(context, sourceUri, destinationFile)) {
                    return@withContext destinationFile.exists() && destinationFile.length() > 0L
                }
            }
            destinationFile.exists() && destinationFile.length() > 0L
        } catch (e: Exception) {
            Log.e(TAG, "compressPdf error", e)
            destinationFile.delete()
            false
        }
    }

    private fun compressResourcesImages(
        doc: PDFDocument,
        resources: PDFObject,
        maxWidthPx: Int,
        maxHeightPx: Int,
        jpegQuality: Int,
        grayscaleScan: Boolean,
        visitedXrefs: MutableSet<Int>
    ) {
        val xobjDict = resources.get("XObject")
        if (xobjDict.isNull || !xobjDict.isDictionary) return

        val keys = ArrayList<String>(xobjDict.size())
        for (k in xobjDict) {
            k.asName()?.let { keys.add(it) }
        }

        for (key in keys) {
            val obj = xobjDict.get(key)
            if (obj.isNull) continue
            val xref = if (obj.isIndirect) obj.asIndirect() else 0
            if (xref != 0 && !visitedXrefs.add(xref)) continue

            val subtype = obj.get("Subtype").let { if (!it.isNull && it.isName) it.asName() else null }
            when (subtype) {
                "Form" -> {
                    if (obj.isDictionary) {
                        obj.delete("PieceInfo")
                    }
                    val nested = obj.get("Resources")
                    if (!nested.isNull && nested.isDictionary) {
                        compressResourcesImages(
                            doc = doc,
                            resources = nested,
                            maxWidthPx = maxWidthPx,
                            maxHeightPx = maxHeightPx,
                            jpegQuality = jpegQuality,
                            grayscaleScan = grayscaleScan,
                            visitedXrefs = visitedXrefs
                        )
                    }
                }

                "Image" -> {
                    val isMask = obj.get("ImageMask").let { !it.isNull && it.isBoolean && it.asBoolean() }
                    if (isMask || !obj.get("SMask").isNull || !obj.get("Mask").isNull) continue

                    val origW = obj.get("Width").let { if (!it.isNull && it.isNumber) it.asInteger() else 0 }
                    val origH = obj.get("Height").let { if (!it.isNull && it.isNumber) it.asInteger() else 0 }
                    if (origW < 64 || origH < 64) continue

                    val declaredLength = obj.get("Length").let { if (!it.isNull && it.isNumber) it.asInteger() else 0 }
                    val originalStreamLen = if (declaredLength > 0) {
                        declaredLength
                    } else {
                        runCatching { obj.readRawStream()?.size ?: 0 }.getOrDefault(0)
                    }
                    var decoded: Bitmap? = null
                    var working: Bitmap? = null
                    try {
                        decoded = decodePdfImageToOpaqueBitmap(doc, obj, maxWidthPx, maxHeightPx) ?: continue

                        val scale = min(
                            1f,
                            min(maxWidthPx.toFloat() / decoded.width, maxHeightPx.toFloat() / decoded.height)
                        )
                        val targetW = (decoded.width * scale).roundToInt().coerceAtLeast(1)
                        val targetH = (decoded.height * scale).roundToInt().coerceAtLeast(1)

                        working = if (scale < 0.98f) {
                            Bitmap.createScaledBitmap(decoded, targetW, targetH, true)
                        } else {
                            decoded
                        }

                        if (grayscaleScan) {
                            val grayBitmap = applyGrayscaleScanClean(working)
                            if (working !== decoded) working.recycle()
                            working = grayBitmap
                        }

                        val jpegOut = ByteArrayOutputStream()
                        working.compress(Bitmap.CompressFormat.JPEG, jpegQuality, jpegOut)
                        val jpegBytes = jpegOut.toByteArray()

                        if (jpegBytes.isNotEmpty() && (grayscaleScan || originalStreamLen <= 0 || jpegBytes.size < originalStreamLen)) {
                            if (obj.isIndirect) {
                                replaceIndirectImageWithJpeg(
                                    doc = doc,
                                    imgObj = obj,
                                    width = working.width,
                                    height = working.height,
                                    jpegBytes = jpegBytes
                                )
                            } else {
                                val replacementImage = Image(jpegBytes)
                                try {
                                    val newObj = doc.addImage(replacementImage)
                                    if (newObj.isIndirect) {
                                        visitedXrefs.add(newObj.asIndirect())
                                    }
                                    xobjDict.put(key, newObj)
                                } finally {
                                    try { replacementImage.destroy() } catch (_: Throwable) {}
                                }
                            }
                        }
                    } catch (oom: OutOfMemoryError) {
                        Log.w(TAG, "Skipping oversized PDF image due to OOM (${origW}x$origH)", oom)
                    } finally {
                        if (working != null && working !== decoded) {
                            working.recycle()
                        }
                        decoded?.recycle()
                    }
                }
            }
        }
    }

    private fun replaceIndirectImageWithJpeg(
        doc: PDFDocument,
        imgObj: PDFObject,
        width: Int,
        height: Int,
        jpegBytes: ByteArray
    ) {
        val newDict = doc.newDictionary()
        newDict.put("Type", doc.newName("XObject"))
        newDict.put("Subtype", doc.newName("Image"))
        newDict.put("Width", width)
        newDict.put("Height", height)
        newDict.put("BitsPerComponent", 8)
        newDict.put("ColorSpace", doc.newName("DeviceRGB"))
        newDict.put("Filter", doc.newName("DCTDecode"))
        newDict.put("Length", jpegBytes.size)
        imgObj.writeObject(newDict)

        val streamBuf = Buffer(jpegBytes.size)
        try {
            streamBuf.writeBytes(jpegBytes)
            imgObj.writeRawStream(streamBuf)
        } finally {
            try { streamBuf.destroy() } catch (_: Throwable) {}
        }
    }

    private fun querySourceSize(context: Context, sourceUri: Uri): Long {
        if (sourceUri.scheme == "file") {
            val path = sourceUri.path
            if (!path.isNullOrEmpty()) {
                val f = File(path)
                if (f.exists()) return f.length()
            }
        }
        return runCatching {
            context.contentResolver.openAssetFileDescriptor(sourceUri, "r")?.use { it.length } ?: -1L
        }.getOrDefault(-1L)
    }

    private fun copySourceToFile(context: Context, sourceUri: Uri, destinationFile: File): Boolean {
        if (sourceUri.scheme == "file") {
            val srcPath = sourceUri.path
            if (!srcPath.isNullOrEmpty()) {
                val sameTarget = runCatching {
                    File(srcPath).canonicalPath == destinationFile.canonicalPath
                }.getOrDefault(false)
                if (sameTarget) return false
            }
        }
        val tempOrig = File(destinationFile.parentFile, "${destinationFile.name}.orig_${System.currentTimeMillis()}")
        return try {
            val copied = if (sourceUri.scheme == "file" && !sourceUri.path.isNullOrEmpty()) {
                File(sourceUri.path!!).inputStream().use { input ->
                    FileOutputStream(tempOrig).use { output -> input.copyTo(output) }
                }
                true
            } else {
                context.contentResolver.openInputStream(sourceUri)?.use { input ->
                    FileOutputStream(tempOrig).use { output -> input.copyTo(output) }
                    true
                } ?: false
            }
            if (!copied) {
                tempOrig.delete()
                false
            } else {
                replaceAtomically(tempOrig, destinationFile)
            }
        } catch (e: Exception) {
            Log.w(TAG, "Failed to restore original PDF after size check", e)
            tempOrig.delete()
            false
        }
    }

    private fun decodePdfImageToOpaqueBitmap(
        doc: PDFDocument,
        imgObj: PDFObject,
        maxWidthPx: Int,
        maxHeightPx: Int
    ): Bitmap? {
        // Fast path: decode standard RGB/Grayscale JPEG streams with power-of-2 subsampling
        // so large scans don't allocate unnecessary full-size intermediate buffers.
        tryDecodeStandardJpeg(imgObj, maxWidthPx, maxHeightPx)?.let { return it }

        var image: Image? = null
        var pixmap: Pixmap? = null
        var rgbPixmap: Pixmap? = null
        var bmp: Bitmap? = null
        return try {
            image = doc.loadImage(imgObj)
            pixmap = image.toPixmap()
            if (pixmap.alpha) return null

            val alreadyRgb = pixmap.colorSpace?.isRGB == true && pixmap.numberOfComponents == 3
            rgbPixmap = if (alreadyRgb) {
                pixmap
            } else {
                pixmap.convertToColorSpace(ColorSpace.DeviceRGB, null, null, 0, false)
            }

            val w = rgbPixmap.width
            val h = rgbPixmap.height
            val stride = rgbPixmap.stride
            val samples = rgbPixmap.samples

            if (rgbPixmap !== pixmap) {
                try { rgbPixmap.destroy() } catch (_: Throwable) {}
            }
            rgbPixmap = null
            try { pixmap.destroy() } catch (_: Throwable) {}
            pixmap = null
            try { image.destroy() } catch (_: Throwable) {}
            image = null

            require(w > 0 && h > 0 && stride >= w * 3) {
                "Invalid RGB pixmap dimensions: ${w}x$h stride=$stride"
            }
            val requiredBytes = (h - 1) * stride + w * 3
            require(samples.size >= requiredBytes) {
                "Sample buffer too small: ${samples.size} < $requiredBytes"
            }

            bmp = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
            bmp.setHasAlpha(false)
            val rowPixels = IntArray(w)
            for (y in 0 until h) {
                rgbRowToArgbPixels(samples, y * stride, w, rowPixels)
                bmp.setPixels(rowPixels, 0, w, 0, y, w, 1)
            }
            val result = bmp
            bmp = null
            result
        } catch (oom: OutOfMemoryError) {
            Log.w(TAG, "Skipping oversized PDF image due to OOM", oom)
            null
        } catch (e: Exception) {
            Log.w(TAG, "Failed to decode PDF image for compression", e)
            null
        } finally {
            bmp?.recycle()
            if (rgbPixmap != null && rgbPixmap !== pixmap) {
                try { rgbPixmap.destroy() } catch (_: Throwable) {}
            }
            try { pixmap?.destroy() } catch (_: Throwable) {}
            try { image?.destroy() } catch (_: Throwable) {}
        }
    }

    private fun tryDecodeStandardJpeg(
        imgObj: PDFObject,
        maxWidthPx: Int,
        maxHeightPx: Int
    ): Bitmap? {
        val filterObj = imgObj.get("Filter")
        val isJpeg = when {
            filterObj.isNull -> false
            filterObj.isName -> filterObj.asName() == "DCTDecode"
            filterObj.isArray && filterObj.size() == 1 -> filterObj.get(0).let { !it.isNull && it.isName && it.asName() == "DCTDecode" }
            else -> false
        }
        if (!isJpeg || !imgObj.get("Decode").isNull) return null

        val csObj = imgObj.get("ColorSpace")
        val csName = if (!csObj.isNull && csObj.isName) csObj.asName() else null
        if (csName != "DeviceRGB" && csName != "DeviceGray") return null

        return try {
            val raw = imgObj.readRawStream() ?: return null
            if (raw.isEmpty()) return null
            val boundsOpts = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            BitmapFactory.decodeByteArray(raw, 0, raw.size, boundsOpts)
            if (boundsOpts.outWidth <= 0 || boundsOpts.outHeight <= 0) return null

            var sampleSize = 1
            while ((boundsOpts.outWidth / (sampleSize * 2)) >= maxWidthPx &&
                (boundsOpts.outHeight / (sampleSize * 2)) >= maxHeightPx
            ) {
                sampleSize *= 2
            }

            val decodeOpts = BitmapFactory.Options().apply {
                inSampleSize = sampleSize
                inPreferredConfig = Bitmap.Config.ARGB_8888
            }
            BitmapFactory.decodeByteArray(raw, 0, raw.size, decodeOpts)?.apply {
                setHasAlpha(false)
            }
        } catch (oom: OutOfMemoryError) {
            Log.w(TAG, "JPEG fast-path OOM, skipping fast path", oom)
            null
        } catch (e: Exception) {
            Log.w(TAG, "JPEG fast-path decode failed, falling back to MuPDF", e)
            null
        }
    }

    internal fun rgbRowToArgbPixels(
        samples: ByteArray,
        rowOffset: Int,
        width: Int,
        dest: IntArray
    ) {
        require(width > 0 && rowOffset >= 0 && dest.size >= width) {
            "Invalid RGB row conversion args: width=$width rowOffset=$rowOffset dest=${dest.size}"
        }
        require(samples.size >= rowOffset + width * 3) {
            "Sample buffer too small for row: ${samples.size} < ${rowOffset + width * 3}"
        }
        var inIdx = rowOffset
        for (x in 0 until width) {
            val r = samples[inIdx].toInt() and 0xFF
            val g = samples[inIdx + 1].toInt() and 0xFF
            val b = samples[inIdx + 2].toInt() and 0xFF
            dest[x] = (0xFF shl 24) or (r shl 16) or (g shl 8) or b
            inIdx += 3
        }
    }

    internal fun rgbSamplesToArgbPixels(
        samples: ByteArray,
        width: Int,
        height: Int,
        stride: Int
    ): IntArray {
        require(width > 0 && height > 0 && stride >= width * 3) {
            "Invalid RGB pixmap dimensions: ${width}x$height stride=$stride"
        }
        val requiredBytes = (height - 1) * stride + width * 3
        require(samples.size >= requiredBytes) {
            "Sample buffer too small: ${samples.size} < $requiredBytes"
        }
        val pixels = IntArray(width * height)
        val rowPixels = IntArray(width)
        for (y in 0 until height) {
            rgbRowToArgbPixels(samples, y * stride, width, rowPixels)
            System.arraycopy(rowPixels, 0, pixels, y * width, width)
        }
        return pixels
    }

    internal fun applyGrayscaleScanClean(source: Bitmap): Bitmap {
        val out = Bitmap.createBitmap(source.width, source.height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(out)
        val grayMatrix = ColorMatrix().apply { setSaturation(0f) }
        val contrast = 1.25f
        val translate = (-0.5f * contrast + 0.5f + 0.06f) * 255f
        val contrastMatrix = ColorMatrix(
            floatArrayOf(
                contrast, 0f, 0f, 0f, translate,
                0f, contrast, 0f, 0f, translate,
                0f, 0f, contrast, 0f, translate,
                0f, 0f, 0f, 1f, 0f
            )
        )
        grayMatrix.postConcat(contrastMatrix)
        val paint = Paint(Paint.FILTER_BITMAP_FLAG).apply {
            colorFilter = ColorMatrixColorFilter(grayMatrix)
        }
        canvas.drawBitmap(source, 0f, 0f, paint)
        return out
    }

    /**
     * Render each PDF page to an image file (JPEG / PNG / WEBP) at the target DPI.
     */
    suspend fun rasterizePdf(
        context: Context,
        sourceUri: Uri,
        format: TargetImageFormat,
        dpi: Int = 150,
        quality: Int = 90,
        onProgress: ((done: Int, total: Int) -> Unit)? = null
    ): List<File> = withContext(Dispatchers.IO) {
        val outDir = File(context.cacheDir, "pdf_raster_${System.currentTimeMillis()}").apply { mkdirs() }
        val outputFiles = mutableListOf<File>()

        val pfd = context.contentResolver.openFileDescriptor(sourceUri, "r") ?: return@withContext emptyList()
        pfd.use { descriptor ->
            PdfRenderer(descriptor).use { renderer ->
                val total = renderer.pageCount
                val scale = dpi / 72f
                for (i in 0 until total) {
                    renderer.openPage(i).use { page ->
                        val w = (page.width * scale).toInt().coerceAtLeast(1)
                        val h = (page.height * scale).toInt().coerceAtLeast(1)
                        val bitmap = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
                        bitmap.eraseColor(AndroidColor.WHITE)
                        page.render(bitmap, null, null, PdfRenderer.Page.RENDER_MODE_FOR_DISPLAY)

                        val file = File(outDir, "page_${i + 1}.${format.extension}")
                        FileOutputStream(file).use { out ->
                            bitmap.compress(format.compressFormat, quality.coerceIn(10, 100), out)
                        }
                        bitmap.recycle()
                        outputFiles.add(file)
                    }
                    onProgress?.invoke(i + 1, total)
                }
            }
        }
        outputFiles
    }

    /**
     * Merge multiple PDF files into [destinationFile] while preserving vector text and shared resources.
     */
    suspend fun mergePdfs(
        sourceFiles: List<File>,
        destinationFile: File
    ): Boolean = withContext(Dispatchers.IO) {
        if (sourceFiles.isEmpty()) return@withContext false
        MuPdfEngine.ensureInit()
        val outputDoc = PDFDocument()
        try {
            for (srcFile in sourceFiles) {
                MuPdfEngine.usePdfDocument(srcFile) { srcDoc ->
                    val graftMap: PDFGraftMap = outputDoc.newPDFGraftMap()
                    try {
                        val count = srcDoc.countPages()
                        for (p in 0 until count) {
                            graftMap.graftPage(-1, srcDoc, p)
                        }
                    } finally {
                        try { graftMap.destroy() } catch (_: Throwable) {}
                    }
                }
            }
            if (outputDoc.countPages() == 0) return@withContext false
            outputDoc.save(destinationFile.absolutePath, "compress,garbage=compact")
            destinationFile.exists() && destinationFile.length() > 0L
        } catch (e: Exception) {
            Log.e(TAG, "mergePdfs error", e)
            destinationFile.delete()
            false
        } finally {
            try { outputDoc.destroy() } catch (_: Throwable) {}
        }
    }

    /**
     * Reorder, rotate, or delete pages while preserving the vector & text fidelity of the document.
     */
    suspend fun organizePages(
        context: Context,
        sourceUri: Uri,
        order: List<Int>,
        rotationByOriginalIndex: Map<Int, Int>,
        destinationFile: File
    ): Boolean = withContext(Dispatchers.IO) {
        if (order.isEmpty()) return@withContext false
        MuPdfEngine.ensureInit()
        val outputDoc = PDFDocument()
        try {
            MuPdfEngine.usePdfDocument(context, sourceUri) { srcDoc ->
                val pageCount = srcDoc.countPages()
                val graftMap = outputDoc.newPDFGraftMap()
                try {
                    for (orig in order) {
                        if (orig !in 0 until pageCount) continue
                        val srcRotate = srcDoc.findPage(orig).getInheritable("Rotate")
                            .let { if (!it.isNull && it.isInteger) it.asInteger() else 0 }
                        graftMap.graftPage(-1, srcDoc, orig)
                        val extraRotation = rotationByOriginalIndex[orig] ?: 0
                        if (extraRotation != 0) {
                            val newRotate = (((srcRotate + extraRotation) % 360) + 360) % 360
                            val destPage = outputDoc.findPage(outputDoc.countPages() - 1)
                            destPage.put("Rotate", newRotate)
                        }
                    }
                } finally {
                    try { graftMap.destroy() } catch (_: Throwable) {}
                }
                if (outputDoc.countPages() == 0) return@withContext false
                outputDoc.save(destinationFile.absolutePath, "compress,garbage=compact")
            }
            destinationFile.exists() && destinationFile.length() > 0L
        } catch (e: Exception) {
            Log.e(TAG, "organizePages error", e)
            destinationFile.delete()
            false
        } finally {
            try { outputDoc.destroy() } catch (_: Throwable) {}
        }
    }

    /**
     * Apply a centered text watermark on all pages of the PDF.
     */
    suspend fun applyWatermark(
        context: Context,
        sourceUri: Uri,
        destinationFile: File,
        text: String,
        opacity: Float = 0.25f,
        diagonal: Boolean = true,
        colorArgb: Int = 0xFF8A8A8A.toInt()
    ): Boolean = withContext(Dispatchers.IO) {
        val sanitized = text.trim()
        if (sanitized.isEmpty()) return@withContext false
        val c = AndroidColor.valueOf(colorArgb)
        val alpha = opacity.coerceIn(0.05f, 1f)

        try {
            MuPdfEngine.usePdfDocument(context, sourceUri) { doc ->
                val font = Font("Helvetica-Bold")
                try {
                    val fontObj = doc.addSimpleFont(font, Font.SIMPLE_ENCODING_LATIN)
                    val gsDict = doc.newDictionary().apply {
                        put("Type", doc.newName("ExtGState"))
                        put("ca", alpha)
                        put("CA", alpha)
                    }
                    val gsObj = doc.addObject(gsDict)

                    val pageCount = doc.countPages()
                    val escapedText = escapePdfLiteralString(sanitized)

                    for (i in 0 until pageCount) {
                        val pageObj = doc.findPage(i)
                        val box = readPageBox(pageObj)
                        val fontSize = (min(box.width, box.height) * 0.11f).coerceIn(18f, 120f)

                        var emWidth = 0f
                        for (ch in sanitized) {
                            val gid = font.encodeCharacter(ch.code)
                            emWidth += font.advanceGlyph(gid)
                        }
                        val textWidth = if (emWidth > 0f) emWidth * fontSize else sanitized.length * fontSize * 0.56f

                        val cx = box.originX + box.width / 2f
                        val cy = box.originY + box.height / 2f
                        val baselineOffset = fontSize / 2.6f

                        val resources = ensureOwnResources(doc, pageObj)
                        val fontDict = ensureSubDict(doc, resources, "Font")
                        fontDict.put("PrismWmFont", fontObj)
                        val gsResDict = ensureSubDict(doc, resources, "ExtGState")
                        gsResDict.put("PrismWmGs", gsObj)

                        val tm = if (diagonal) {
                            val rad = Math.toRadians(45.0)
                            val cosA = cos(rad).toFloat()
                            val sinA = sin(rad).toFloat()
                            val dx = -textWidth / 2f
                            val dy = -baselineOffset
                            val tx = cx + dx * cosA - dy * sinA
                            val ty = cy + dx * sinA + dy * cosA
                            String.format(
                                Locale.US,
                                "%.5f %.5f %.5f %.5f %.2f %.2f Tm",
                                cosA, sinA, -sinA, cosA, tx, ty
                            )
                        } else {
                            val tx = cx - textWidth / 2f
                            val ty = cy - baselineOffset
                            String.format(Locale.US, "1 0 0 1 %.2f %.2f Tm", tx, ty)
                        }

                        val contentStr = String.format(
                            Locale.US,
                            "q\n/PrismWmGs gs\n%.4f %.4f %.4f rg\nBT\n/PrismWmFont %.2f Tf\n%s\n(%s) Tj\nET\nQ\n",
                            c.red(), c.green(), c.blue(), fontSize, tm, escapedText
                        )
                        appendPageContentStream(doc, pageObj, contentStr)
                    }
                    doc.save(destinationFile.absolutePath, "compress")
                } finally {
                    try { font.destroy() } catch (_: Throwable) {}
                }
            }
            destinationFile.exists() && destinationFile.length() > 0L
        } catch (e: Exception) {
            Log.e(TAG, "applyWatermark error", e)
            destinationFile.delete()
            false
        }
    }

    /**
     * Convert multiple image files into a single PDF document.
     */
    suspend fun imagesToPdf(
        context: Context,
        imageUris: List<Uri>,
        destinationFile: File,
        fitToA4: Boolean = true,
        jpegQuality: Int = 85,
        onProgress: ((done: Int, total: Int) -> Unit)? = null
    ): Boolean = withContext(Dispatchers.IO) {
        if (imageUris.isEmpty()) return@withContext false
        MuPdfEngine.ensureInit()
        val doc = PDFDocument()
        var pagesAdded = 0
        try {
            imageUris.forEachIndexed { index, uri ->
                val bitmap = decodeBitmap(context, uri) ?: return@forEachIndexed
                val finalBitmap = flattenAlphaToWhite(bitmap)
                try {
                    val jpegStream = ByteArrayOutputStream()
                    finalBitmap.compress(Bitmap.CompressFormat.JPEG, jpegQuality.coerceIn(10, 100), jpegStream)
                    val jpegBytes = jpegStream.toByteArray()
                    val imgW = finalBitmap.width.toFloat()
                    val imgH = finalBitmap.height.toFloat()

                    val pageW = if (fitToA4) 595f else imgW
                    val pageH = if (fitToA4) 842f else imgH
                    val drawW: Float
                    val drawH: Float
                    val drawX: Float
                    val drawY: Float
                    if (fitToA4) {
                        val scale = minOf(pageW / imgW, pageH / imgH)
                        drawW = imgW * scale
                        drawH = imgH * scale
                        drawX = (pageW - drawW) / 2f
                        drawY = (pageH - drawH) / 2f
                    } else {
                        drawW = pageW
                        drawH = pageH
                        drawX = 0f
                        drawY = 0f
                    }

                    val image = Image(jpegBytes)
                    try {
                        val imageObj = doc.addImage(image)
                        val xobjDict = doc.newDictionary().apply { put("Im0", imageObj) }
                        val resources = doc.newDictionary().apply { put("XObject", xobjDict) }
                        val contents = String.format(
                            Locale.US,
                            "q\n%.2f 0 0 %.2f %.2f %.2f cm\n/Im0 Do\nQ\n",
                            drawW, drawH, drawX, drawY
                        )
                        val pageObj = doc.addPage(Rect(0f, 0f, pageW, pageH), 0, resources, contents)
                        doc.insertPage(-1, pageObj)
                    } finally {
                        try { image.destroy() } catch (_: Throwable) {}
                    }

                    pagesAdded++
                    onProgress?.invoke(index + 1, imageUris.size)
                } finally {
                    if (finalBitmap !== bitmap) {
                        finalBitmap.recycle()
                    }
                    bitmap.recycle()
                }
            }

            if (pagesAdded == 0) return@withContext false
            doc.save(destinationFile.absolutePath, "compress")
            destinationFile.exists() && destinationFile.length() > 0L
        } catch (e: Exception) {
            Log.e(TAG, "imagesToPdf error", e)
            destinationFile.delete()
            false
        } finally {
            try { doc.destroy() } catch (_: Throwable) {}
        }
    }

    /**
     * If the bitmap has alpha/transparency and target format does not support it (e.g. JPEG),
     * composite it over a solid white background so transparent areas do not become black.
     */
    fun flattenAlphaToWhite(bitmap: Bitmap): Bitmap {
        if (!bitmap.hasAlpha()) return bitmap
        val whiteBitmap = Bitmap.createBitmap(bitmap.width, bitmap.height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(whiteBitmap)
        canvas.drawColor(AndroidColor.WHITE)
        val paint = Paint(Paint.FILTER_BITMAP_FLAG)
        canvas.drawBitmap(bitmap, 0f, 0f, paint)
        return whiteBitmap
    }

    /**
     * Convert an image from one format to another (JPEG, PNG, WEBP).
     */
    suspend fun convertImageFormat(
        context: Context,
        sourceUri: Uri,
        destinationFile: File,
        targetFormat: TargetImageFormat,
        quality: Int = 90
    ): Boolean = withContext(Dispatchers.IO) {
        val bitmap = decodeBitmap(context, sourceUri) ?: return@withContext false
        val finalBitmap = if (targetFormat == TargetImageFormat.JPEG) {
            flattenAlphaToWhite(bitmap)
        } else {
            bitmap
        }
        try {
            FileOutputStream(destinationFile).use { out ->
                finalBitmap.compress(targetFormat.compressFormat, quality.coerceIn(10, 100), out)
                out.flush()
            }
            true
        } catch (e: Exception) {
            Log.e(TAG, "convertImageFormat error", e)
            destinationFile.delete()
            false
        } finally {
            if (finalBitmap !== bitmap) {
                finalBitmap.recycle()
            }
            bitmap.recycle()
        }
    }

    private fun decodeBitmap(context: Context, uri: Uri): Bitmap? {
        return try {
            context.contentResolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it) }
        } catch (e: Exception) {
            Log.e(TAG, "decodeBitmap error for uri: $uri", e)
            null
        }
    }

    /**
     * Stamp an image or signature bitmap onto a specific page of [targetPdfFile].
     * Coordinates (pdfX, pdfY) are in top-left PDF points matching `androidx.pdf` view coordinates.
     */
    suspend fun stampBitmap(
        context: Context,
        targetPdfFile: File,
        pageIndex: Int,
        bitmap: Bitmap,
        pdfX: Float,
        pdfY: Float,
        widthPdf: Float,
        heightPdf: Float
    ): Boolean = withContext(Dispatchers.IO) {
        val tempOut = File(targetPdfFile.parentFile, "${targetPdfFile.name}.tmp_stamp_${System.currentTimeMillis()}")
        try {
            val pngStream = ByteArrayOutputStream()
            bitmap.compress(Bitmap.CompressFormat.PNG, 100, pngStream)
            val pngBytes = pngStream.toByteArray()

            MuPdfEngine.usePdfDocument(targetPdfFile) { doc ->
                if (pageIndex !in 0 until doc.countPages()) return@withContext false
                val pageObj = doc.findPage(pageIndex)
                val box = readPageBox(pageObj)
                val drawX = box.originX + pdfX
                val drawY = box.originY + (box.height - pdfY - heightPdf).coerceAtLeast(0f)

                val image = Image(pngBytes)
                try {
                    val imageObj = doc.addImage(image)
                    val resources = ensureOwnResources(doc, pageObj)
                    val xobjDict = ensureSubDict(doc, resources, "XObject")
                    val imgKey = "PrismStamp_${System.currentTimeMillis()}"
                    xobjDict.put(imgKey, imageObj)

                    val contentStr = String.format(
                        Locale.US,
                        "q\n%.2f 0 0 %.2f %.2f %.2f cm\n/%s Do\nQ\n",
                        widthPdf, heightPdf, drawX, drawY, imgKey
                    )
                    appendPageContentStream(doc, pageObj, contentStr)
                } finally {
                    try { image.destroy() } catch (_: Throwable) {}
                }
                doc.save(tempOut.absolutePath, "compress")
            }
            replaceAtomically(tempOut, targetPdfFile)
        } catch (e: Exception) {
            Log.e(TAG, "stampBitmap error", e)
            tempOut.delete()
            false
        }
    }

    /**
     * Add drawn pen strokes onto a specific page of [targetPdfFile].
     * Coordinates are in top-left PDF points matching `androidx.pdf` view coordinates.
     */
    suspend fun addStrokes(
        context: Context,
        targetPdfFile: File,
        pageIndex: Int,
        strokes: List<PdfStrokeItem>
    ): Boolean = withContext(Dispatchers.IO) {
        if (strokes.isEmpty()) return@withContext true
        val tempOut = File(targetPdfFile.parentFile, "${targetPdfFile.name}.tmp_strokes_${System.currentTimeMillis()}")
        try {
            MuPdfEngine.usePdfDocument(targetPdfFile) { doc ->
                if (pageIndex !in 0 until doc.countPages()) return@withContext false
                val page = doc.loadPage(pageIndex) as? PDFPage ?: return@withContext false
                try {
                    for (stroke in strokes) {
                        if (stroke.points.size < 2) continue
                        val c = AndroidColor.valueOf(stroke.colorArgb)
                        val annot = page.createAnnotation(PDFAnnotation.TYPE_INK)
                        try {
                            annot.addInkListStroke()
                            for (pt in stroke.points) {
                                annot.addInkListStrokeVertex(pt.x, pt.y)
                            }
                            annot.setColor(floatArrayOf(c.red(), c.green(), c.blue()))
                            annot.setOpacity(c.alpha())
                            annot.setBorderWidth(stroke.strokeWidth)
                            annot.update()
                        } finally {
                            try { annot.destroy() } catch (_: Throwable) {}
                        }
                    }
                    page.update()
                } finally {
                    try { page.destroy() } catch (_: Throwable) {}
                }
                doc.save(tempOut.absolutePath, "compress")
            }
            replaceAtomically(tempOut, targetPdfFile)
        } catch (e: Exception) {
            Log.e(TAG, "addStrokes error", e)
            tempOut.delete()
            false
        }
    }

    private fun readPageBox(pageObj: PDFObject): PdfPageBounds {
        val boxObj = pageObj.getInheritable("CropBox").takeIf { !it.isNull && it.isArray && it.size() >= 4 }
            ?: pageObj.getInheritable("MediaBox").takeIf { !it.isNull && it.isArray && it.size() >= 4 }
            ?: return PdfPageBounds(0f, 0f, 595f, 842f)
        val x0 = boxObj.get(0).asFloat()
        val y0 = boxObj.get(1).asFloat()
        val x1 = boxObj.get(2).asFloat()
        val y1 = boxObj.get(3).asFloat()
        val minX = minOf(x0, x1)
        val minY = minOf(y0, y1)
        val w = kotlin.math.abs(x1 - x0).coerceAtLeast(1f)
        val h = kotlin.math.abs(y1 - y0).coerceAtLeast(1f)
        return PdfPageBounds(minX, minY, w, h)
    }

    private fun ensureOwnResources(doc: PDFDocument, pageObj: PDFObject): PDFObject {
        val direct = pageObj.get("Resources")
        if (!direct.isNull && direct.isDictionary) return direct
        val newRes = doc.newDictionary()
        val inherited = pageObj.getInheritable("Resources")
        if (!inherited.isNull && inherited.isDictionary) {
            for (k in inherited) {
                k.asName()?.let { name -> newRes.put(name, inherited.get(name)) }
            }
        }
        pageObj.put("Resources", newRes)
        return newRes
    }

    private fun ensureSubDict(doc: PDFDocument, parent: PDFObject, key: String): PDFObject {
        val existing = parent.get(key)
        if (!existing.isNull && existing.isDictionary) return existing
        val sub = doc.newDictionary()
        parent.put(key, sub)
        return sub
    }

    private fun appendPageContentStream(doc: PDFDocument, pageObj: PDFObject, contentStr: String) {
        val newStream = doc.addStream(contentStr)
        val existing = pageObj.get("Contents")
        when {
            existing.isNull -> pageObj.put("Contents", newStream)
            existing.isArray -> existing.push(newStream)
            else -> {
                val arr = doc.newArray()
                arr.push(existing)
                arr.push(newStream)
                pageObj.put("Contents", arr)
            }
        }
    }

    private fun escapePdfLiteralString(input: String): String = buildString(input.length) {
        for (ch in input) {
            when (ch) {
                '\\', '(', ')' -> append('\\').append(ch)
                '\r', '\n', '\t' -> append(' ')
                else -> append(if (ch.code in 32..126) ch else ' ')
            }
        }
    }

    private fun replaceAtomically(tempOut: File, targetFile: File): Boolean {
        return if (tempOut.exists() && tempOut.length() > 0L) {
            targetFile.delete()
            tempOut.renameTo(targetFile)
        } else {
            tempOut.delete()
            false
        }
    }
}
