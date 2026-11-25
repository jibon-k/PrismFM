package com.techflyers.compose.file.explorer.coil.remote

import coil3.ImageLoader
import coil3.decode.DataSource
import coil3.decode.ImageSource
import coil3.fetch.FetchResult
import coil3.fetch.Fetcher
import coil3.fetch.SourceFetchResult
import coil3.key.Keyer
import coil3.request.Options
import com.techflyers.compose.file.explorer.screen.main.tab.files.holder.RemoteFileHolder
import com.techflyers.compose.file.explorer.screen.main.tab.files.service.remote.RemoteConnectionPool
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.sync.Semaphore
import kotlinx.coroutines.sync.withPermit
import kotlinx.coroutines.withContext

/**
 * Streams a remote image into Coil's disk cache so its thumbnail can be decoded (and downsampled)
 * like a local file. Only used when the connection has "Show thumbnails" turned on.
 */
class RemoteFileFetcher(
    private val data: RemoteFileHolder,
    private val imageLoader: ImageLoader
) : Fetcher {

    override suspend fun fetch(): FetchResult {
        val diskCache = imageLoader.diskCache ?: error("Disk cache unavailable")
        val key = cacheKey(data)

        diskCache.openSnapshot(key)?.let { snapshot ->
            return result(ImageSource(snapshot.data, diskCache.fileSystem, key, snapshot), DataSource.DISK)
        }

        downloads.withPermit {
            withContext(Dispatchers.IO) {
                val editor = diskCache.openEditor(key) ?: error("Disk cache busy")
                try {
                    RemoteConnectionPool.thumbnailClientFor(data.connection)
                        .downloadFile(data.remotePath, editor.data.toFile().absolutePath) {}
                    editor.commit()
                } catch (e: Throwable) {
                    editor.abort()
                    throw e
                }
            }
        }
        val snapshot = diskCache.openSnapshot(key) ?: error("Disk cache write failed")

        return result(ImageSource(snapshot.data, diskCache.fileSystem, key, snapshot), DataSource.NETWORK)
    }

    private fun result(source: ImageSource, dataSource: DataSource) =
        SourceFetchResult(source = source, mimeType = null, dataSource = dataSource)

    class Factory : Fetcher.Factory<RemoteFileHolder> {
        override fun create(data: RemoteFileHolder, options: Options, imageLoader: ImageLoader): Fetcher? =
            if (supports(data)) RemoteFileFetcher(data, imageLoader) else null
    }

    class RemoteKeyer : Keyer<RemoteFileHolder> {
        override fun key(data: RemoteFileHolder, options: Options) = cacheKey(data)
    }

    companion object {
        private const val MAX_SIZE = 20L * 1024 * 1024
        private val IMAGE_EXTENSIONS = setOf("jpg", "jpeg", "png", "webp", "gif", "bmp", "heic")

        // One download at a time: all thumbnails share one pooled client, and FTP can't run two transfers on one connection.
        private val downloads = Semaphore(1)

        // Size + mtime in the key so a changed file gets a fresh thumbnail.
        private fun cacheKey(data: RemoteFileHolder) =
            "remote_thumb:${data.uniquePath}:${data.size}:${data.lastModified}"

        /** Unknown sizes (0) are skipped too, since the cap can't be enforced for them. */
        fun supports(holder: RemoteFileHolder): Boolean =
            holder.connection.effectiveShowThumbnails &&
                !holder.isFolder &&
                holder.size in 1..MAX_SIZE &&
                holder.extension in IMAGE_EXTENSIONS
    }
}
