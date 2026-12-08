import java.util.Properties

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.compose.compiler)
    alias(libs.plugins.kotlin.serialization)
    alias(libs.plugins.baselineprofile)
}

android {
    namespace = "com.techflyers.compose.file.explorer"
    compileSdk {
        version = release(37) { minorApiLevel = 2 }
    }
    ndkVersion = "28.2.13676358"

    defaultConfig {
        applicationId = "com.jibon.prismfm"
        minSdk = 30
        targetSdk = 36
        versionCode = 22
        versionName = "1.2.0"
    }

    dependenciesInfo {
        includeInApk = false
        includeInBundle = false
    }

    buildFeatures {
        viewBinding = true
    }

    signingConfigs {
        create("release") {
            val localProperties = Properties()
            val localPropertiesFile = rootProject.file("local.properties")
            if (localPropertiesFile.exists()) {
                localPropertiesFile.inputStream().use { localProperties.load(it) }
            }
            val storeFilePath = localProperties.getProperty("signing.storeFilePath")
            if (!storeFilePath.isNullOrEmpty() && file(storeFilePath).exists()) {
                storeFile = file(storeFilePath)
                storePassword = localProperties.getProperty("signing.storePassword")
                keyAlias = localProperties.getProperty("signing.keyAlias")
                keyPassword = localProperties.getProperty("signing.keyPassword")
            }
        }
    }

    buildTypes {
        debug {
            applicationIdSuffix = ".debug"
            versionNameSuffix = "-debug"
            val releaseSigning = signingConfigs.getByName("release")
            if (releaseSigning.storeFile != null) {
                signingConfig = releaseSigning
            }
        }
        release {
            isMinifyEnabled = true
            isShrinkResources = true
            val releaseSigning = signingConfigs.getByName("release")
            signingConfig = if (releaseSigning.storeFile != null) {
                releaseSigning
            } else {
                signingConfigs.getByName("debug")
            }
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }
    }

    packaging {
        resources {
            excludes += "META-INF/versions/9/OSGI-INF/MANIFEST.MF"
            excludes += setOf("META-INF/LICENSE.md", "META-INF/NOTICE.md") // duplicated across BouncyCastle jars
            // APKEditor.jar bundles framework stubs for API 22-35. Its merger only needs the newest, and its
            // scan reaches android-35 only if android-34 is present, so keep those two and drop the rest.
            excludes += (22..33).map { "frameworks/android/android-$it.apk" }
        }
    }

    compileOptions {
        isCoreLibraryDesugaringEnabled = true

        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }


    baselineProfile {
        dexLayoutOptimization = true
    }

    packaging {
        jniLibs.useLegacyPackaging = true
        // The universal APK takes every ABI its dependencies ship; keep 32-bit x86 out of it too.
        jniLibs.excludes += "**/x86/*.so"
    }

    splits {
        abi {
            isEnable = true
            reset()
            // Local builds default to arm64-v8a only; CI or -Pabis=all builds every ABI + universal APK.
            val abisProp = providers.gradleProperty("abis").orNull
            val buildAllAbis = abisProp == "all" || (abisProp == null && System.getenv("CI") == "true")
            val abis = when {
                // No 32-bit x86: lib7za.so and libtectonic.so have no x86 build
                buildAllAbis -> listOf("armeabi-v7a", "arm64-v8a", "x86_64")
                abisProp != null -> abisProp.split(",")
                else -> listOf("arm64-v8a")
            }
            include(*abis.toTypedArray())
            isUniversalApk = buildAllAbis
        }
    }

    lint {
        abortOnError = false
        checkReleaseBuilds = false
    }
}

dependencies {
    "baselineProfile"(project(":baselineprofile"))
    implementation(libs.androidx.profileinstaller)
    coreLibraryDesugaring(libs.desugar.jdk.libs)

    // Terminal Emulator
    implementation(project(":terminal-emulator"))
    implementation(project(":terminal-view"))
    implementation(project(":proot"))
    implementation(project(":link2symlink"))

    // Local/File-based dependencies
    implementation(files("libs/APKEditor.jar"))
    implementation(files("libs/mupdf-fitz-slim.aar"))

    // AndroidX - Core & Lifecycle
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.appcompat)
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.runtime.compose.android)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.material)

    // Jetpack Compose
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.compose.foundation)
    implementation(libs.androidx.compose.icons.extended)
    implementation(libs.androidx.compose.material3)

    // Other Jetpack & Android Libraries
    implementation(libs.androidx.datastore)
    implementation(libs.androidx.work.runtime.ktx)
    implementation(libs.androidx.media3.exoplayer)
    implementation(libs.androidx.media3.ui)
    implementation(libs.androidx.media3.ui.compose)
    implementation(libs.nextlib.media3ext)
    implementation(libs.androidx.palette.ktx)

    // Sora Code Editor
    implementation(libs.sora.editor)
    implementation(libs.sora.editor.language.java)
    implementation(libs.sora.editor.language.textmate)

    // Image Loading - Coil
    implementation(libs.coil.compose)
    implementation(libs.coil.gif)
    implementation(libs.coil.svg)
    implementation(libs.coil.video)
    implementation(libs.zoomable.image.coil3)
    implementation(libs.okio)

    // Third-Party UI/Compose Utilities
    implementation(libs.cascade.compose)
    implementation(libs.compose.swipebox)
    implementation(libs.reorderable)

    // Third-Party General Utilities
    implementation(libs.apksig)
    implementation(libs.commons.net)
    implementation(libs.kotlinx.serialization.json)
    implementation(libs.storage)
    implementation(libs.zip4j)
    implementation(libs.commons.compress)
    implementation(libs.xz)
    implementation(libs.rtfparserkit)

    // Apache POI for legacy .doc / .xls / .ppt fallback conversion

    // Markdown Rendering

    // Networking (Convertio API)
    implementation(libs.okhttp)

    // ONNX Runtime (FileAI Semantic Search)
    implementation(libs.onnxruntime.android)

    // Jetpack PDF viewer — native text selection + native Find-in-document
    implementation("androidx.pdf:pdf-viewer-fragment:1.0.0-beta01")
    implementation("androidx.fragment:fragment-compose:1.9.1")

    implementation(libs.commonmark)
    implementation(libs.commonmark.ext.gfm.tables)
    implementation(libs.commonmark.ext.gfm.strikethrough)
    implementation(libs.commonmark.ext.task.list.items)
    implementation(libs.commonmark.ext.autolink)
    implementation(libs.commonmark.ext.footnotes)
    implementation(libs.commonmark.ext.heading.anchor)
    implementation(libs.commonmark.ext.yaml.front.matter)

    implementation(libs.sshj)
    implementation("org.bouncycastle:bcprov-jdk18on:1.87")
    implementation("org.bouncycastle:bcpkix-jdk18on:1.87")

    // SMB2/3 client; smbj-rpc (dcerpc) lists shares. Its -jre Guava is excluded so the
    // -android Guava that Media3 already brings is used instead.
    implementation(libs.smbj) {
        exclude(group = "org.bouncycastle", module = "bcprov-jdk18on")
    }
    implementation(libs.smbj.rpc) {
        exclude(group = "org.bouncycastle", module = "bcprov-jdk18on")
        exclude(group = "com.google.guava", module = "guava")
    }

    // QR Code Generation (offline)
    implementation("com.google.zxing:core:3.5.4")

    // Google ML Kit — on-device OCR for images and scanned PDFs
    implementation(libs.mlkit.text.recognition)

    // Shizuku (privileged file access)
    implementation("dev.rikka.shizuku:api:13.1.5")
    implementation("dev.rikka.shizuku:provider:13.1.5")

    testImplementation("junit:junit:4.13.2")
}

configurations.all {
    exclude(group = "org.bouncycastle", module = "bcprov-jdk15to18")
    exclude(group = "org.bouncycastle", module = "bcpkix-jdk15to18")
    exclude(group = "org.bouncycastle", module = "bcutil-jdk15to18")
}