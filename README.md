<div align="center">

<img src="assets/app_icon.png" width="120" alt="PrismFM logo"/>

# PrismFM

### The file manager that does the work of ten apps.

Browse, read, edit, share, lock and automate your files — all in one free, open-source Android app.

[![Platform](https://img.shields.io/badge/Android-11%2B-3DDC84?logo=android&logoColor=white)](https://www.android.com/)
[![Built with](https://img.shields.io/badge/Kotlin-Jetpack%20Compose-7F52FF?logo=kotlin&logoColor=white)](https://developer.android.com/compose)
[![License](https://img.shields.io/badge/License-GPLv3-blue.svg)](LICENSE)
[![Release](https://img.shields.io/github/v/release/jibon-k/PrismFM?label=Release)](https://github.com/jibon-k/PrismFM/releases)
[![Stars](https://img.shields.io/github/stars/jibon-k/PrismFM?style=flat&logo=github)](https://github.com/jibon-k/PrismFM/stargazers)
[![Forks](https://img.shields.io/github/forks/jibon-k/PrismFM?style=flat&logo=github)](https://github.com/jibon-k/PrismFM/network/members)
[![Last commit](https://img.shields.io/github/last-commit/jibon-k/PrismFM)](https://github.com/jibon-k/PrismFM/commits/master)
[![Pre-release build](https://img.shields.io/github/actions/workflow/status/jibon-k/PrismFM/android.yml?branch=master&label=Pre-release%20build&logo=githubactions&logoColor=white)](https://github.com/jibon-k/PrismFM/actions/workflows/android.yml)

[**Download**](#-download) · [**Screenshots**](#-screenshots) · [**Features**](#-everything-it-can-do) · [**FAQ**](#-faq) · [**Build it**](#-build-it-yourself) · [**Contribute**](#-contribute)

</div>

---

## ✨ Why PrismFM?

Most file managers copy, paste and delete. **PrismFM does that too — then keeps going.**

| | |
|---|---|
| 📖 **Opens almost anything** | PDF, Word, Excel, PowerPoint, e-books, comics, Markdown, LaTeX, code, video, audio. No extra apps needed. |
| 🛠️ **Built-in tools** | Edit PDFs, edit images, merge videos, manage 7z/RAR/ZIP archives, find duplicates, run a Linux terminal. |
| 🔒 **Keeps secrets safe** | AES-encrypted Private Wallet, folder locks, and password-protected local sharing. |
| 🌐 **Shares and connects** | Run an FTP server, share to any browser, or open FTP, SFTP, WebDAV and SMB servers. |
| 🧠 **Searches smartly** | Find files by *meaning*, by text inside documents, or inside photos and scanned PDFs. All on your phone. |
| 🎨 **Looks great** | Material 3 design with Dynamic Color, light and dark themes, tabs, and a fast Compose interface. |

---

## 📥 Download

[![Download APK](https://img.shields.io/badge/Download-Latest%20Release-black?style=for-the-badge&logo=github)](https://github.com/jibon-k/PrismFM/releases)
[![Pre-release APK](https://img.shields.io/badge/Download-Pre--release%20APK-orange?style=for-the-badge&logo=githubactions&logoColor=white)](https://nightly.link/jibon-k/PrismFM/workflows/android/master/prism-pre-release-apks.zip)

**Which one should I pick?**

| | 🟢 Stable release | 🟠 Pre-release (newest build) |
|---|---|---|
| **Where from** | [GitHub Releases](https://github.com/jibon-k/PrismFM/releases) | Built automatically from the latest `master` code |
| **Best for** | Everyday use | Trying new features early |
| **Bugs** | Fewer | More likely |
| **Install** | Replaces or updates your current app | Installs **next to** the stable app  |
| **File** | One APK per phone type (see below) | A ZIP that holds the same APKs |

**Quick install**

1. Download an APK from **Releases**. Pick `arm64-v8a` if unsure: it fits nearly every phone from the last several years.
2. *Want the newest build instead?* Tap **Pre-release APK**, unzip the file, and open the APK for your phone type.
3. Open the APK and allow *"Install from this source"* if Android asks.
4. Start the app and allow file access when asked. The first-run screen explains why.

| APK | For |
|---|---|
| `arm64-v8a` | Most phones and tablets from the last several years. |
| `armeabi-v7a` | Older 32-bit ARM devices. |
| `x86_64` | Emulators, Chromebooks and Waydroid. |
| `universal` | All of the above, but the largest download. |

**Requirements:** Android 11 (API 30) or newer.

<details>
<summary><b>🔗 Pre-release links and how they work</b></summary>
<br/>

| Link | What it does |
|---|---|
| [Direct download (ZIP)](https://nightly.link/jibon-k/PrismFM/workflows/android/master/prism-pre-release-apks.zip) | Always gives you the newest successful build. |
| [Download page](https://nightly.link/jibon-k/PrismFM/workflows/android/master/prism-pre-release-apks) | Shows the build details before you download. |
| [Build history](https://github.com/jibon-k/PrismFM/actions/workflows/android.yml) | See every build and whether it passed. |

- A new build starts when app code is pushed to `master`. The first link always points to the latest one that **passed**.
- GitHub deletes old build files after a set time (90 days by default). The link keeps working as long as a recent build exists.
- Pre-release builds install as a separate app, so your stable app and its data are not touched.

</details>

---

## 📱 Screenshots

<div align="center">
<table>
  <tr>
    <td align="center"><img src="assets/image1.png" width="150"/><br/><sub><b>Home</b><br/>Recent files &amp; categories</sub></td>
    <td align="center"><img src="assets/image2.png" width="150"/><br/><sub><b>Files</b><br/>Tabs &amp; breadcrumbs</sub></td>
    <td align="center"><img src="assets/image3.png" width="150"/><br/><sub><b>Apps</b><br/>See &amp; extract apps</sub></td>
    <td align="center"><img src="assets/image9.png" width="150"/><br/><sub><b>Drawer</b><br/>Wallet, FTP, Web share</sub></td>
    <td align="center"><img src="assets/image12.png" width="150"/><br/><sub><b>Smart search</b><br/>Search by meaning</sub></td>
    <td align="center"><img src="assets/image10.png" width="150"/><br/><sub><b>Web share</b><br/>QR code &amp; link</sub></td>
  </tr>
  <tr>
    <td align="center"><img src="assets/image4.png" width="150"/><br/><sub><b>Code editor</b><br/>49+ languages</sub></td>
    <td align="center"><img src="assets/image5.png" width="150"/><br/><sub><b>PDF viewer</b><br/>Page bubble</sub></td>
    <td align="center"><img src="assets/image7.png" width="150"/><br/><sub><b>PDF reading</b><br/>Select, search, zoom</sub></td>
    <td align="center"><img src="assets/image11.png" width="150"/><br/><sub><b>Word viewer</b><br/>Opens .docx</sub></td>
    <td align="center"><img src="assets/image6.png" width="150"/><br/><sub><b>Image editor</b><br/>Crop, filters, draw</sub></td>
    <td align="center"><img src="assets/image8.png" width="150"/><br/><sub><b>Terminal</b><br/>Ubuntu inside the app</sub></td>
  </tr>
</table>
<table>
  <tr>
    <td align="center"><img src="assets/prismfm-search.png" width="200"/><br/><sub><b>In Content search</b><br/>Every match, with its page or line</sub></td>
    <td align="center"><img src="assets/prismfm-pdf-markdown.png" width="200"/><br/><sub><b>PDF to Markdown</b><br/>Tables come out as tables</sub></td>
    <td align="center"><img src="assets/prismfm-markdown.png" width="200"/><br/><sub><b>Markdown viewer</b><br/>Math and colored code</sub></td>
  </tr>
</table>
</div>

---

## 🚀 Everything it can do

Tap a section to open it.

<details open>
<summary><b>📖 Read almost any file</b></summary>
<br/>

| Feature | What you get |
|---|---|
| **PDF viewer** | Fast Jetpack PDF viewer with text selection, find-in-document and sharp zoom. Uses Android's native PDF engine on Android 15+, with MuPDF as fallback. |
| **Office files** | Word, PowerPoint and OpenDocument files. Use the optional LibreOffice engine for best looks, or the built-in viewer. |
| **Spreadsheets** | XLS, XLSX, XLSM, ODS, CSV and TSV in a scrollable grid with sheet tabs. |
| **E-books & comics** | EPUB, MOBI, AZW, AZW3, PRC, FB2, RTF, ODT, DjVu, CBZ, CBR, CB7 and CBT. |
| **Markdown** | Clean preview with KaTeX math, colored code blocks, tables, task lists, footnotes, bare links, heading anchors and front matter. Print it too. |
| **HTML** | Preview a page, edit its code, or open a live preview. |
| **LaTeX** | Write and compile LaTeX offline with the built-in Tectonic engine; packages download on demand. |
| **Quick summary & Q&A** | Get a fast summary of a document and ask it questions. Works offline. |
| **Convert to PDF online** | *Optional.* Use your own Convertio key to convert hard-to-open files. |

</details>

<details>
<summary><b>📄 PDF toolkit</b></summary>
<br/>

| Feature | What you get |
|---|---|
| **Draw & highlight** | Mark up a PDF with pens and highlights. |
| **Sign** | Draw your signature and place it on a page. |
| **Compress** | Make big PDFs smaller. |
| **Watermark** | Stamp your own text on every page. |
| **Organize pages** | Reorder, rotate or remove pages. |
| **PDF → images** | Turn pages into pictures. |
| **Images → PDF** | Turn pictures into one PDF. |
| **Merge PDFs** | Join many PDFs into one. |
| **PDF → Markdown** | Export a PDF as Markdown, keeping headings, lists, code blocks and tables (with OCR for scanned pages). |

</details>

<details>
<summary><b>🎬 Photos, music and video</b></summary>
<br/>

| Feature | What you get |
|---|---|
| **Image viewer & editor** | Smooth swiping, delete from the viewer, plus crop, rotate, flip, filters, adjustments and drawing. |
| **Convert & merge images** | Change an image to another format, or stitch photos side by side or top to bottom. |
| **Video player** | Software decoding (FFmpeg), speed control, brightness/volume gestures, picture-in-picture, resume playback, and delete from the viewer. |
| **Audio & subtitle tracks** | Switch audio languages, pick embedded subtitles, and shift subtitle timing. |
| **Audio player** | Play queue, shuffle, sleep timer, working equalizer (settings remembered), notification player, and background playback. |
| **Merge audio & video** | Join audio tracks or video clips into one file. |

</details>

<details>
<summary><b>💻 Code and terminal</b></summary>
<br/>

| Feature | What you get |
|---|---|
| **Code editor** | Syntax highlighting for 49+ languages, code snippets, auto-closing tags, smart bullet lists and a read-only mode. |
| **Run from editor** | Run a script or program straight from the text editor. |
| **Built-in terminal** | A real terminal inside the app with persistent sessions and an on-screen row of special keys. |
| **Ubuntu environment** | A private Ubuntu setup (PRoot) with no root needed. |
| **Termux option** | Prefer Termux? Send commands there instead. |

</details>

<details>
<summary><b>🌐 Share and connect</b></summary>
<br/>

| Feature | What you get |
|---|---|
| **FTP server** | Turn your phone into a password-protected FTP server scoped to the shared folder, with a notification and Quick Settings tile. |
| **Web share** | Open your files from any browser on the same Wi-Fi (with access key and QR code). Upload, stream videos, or toggle via Quick Settings tile. |
| **Internet link** | Make a public link with a secure tunnel ([localhost.run](https://localhost.run)). |
| **Remote clients** | Browse, upload, download and manage files over **FTP**, **SFTP** (with host-key verification), **WebDAV** and **SMB** (with LAN discovery). |
| **Connection wizard** | Save your servers securely (excluded from backups), reuse them, and optionally enable thumbnails per connection. |

</details>

<details>
<summary><b>🔒 Privacy and access</b></summary>
<br/>

| Feature | What you get |
|---|---|
| **Private Wallet** | A PIN-locked, AES-encrypted vault with a keypad. Files open temporarily in cache and are cleaned up on exit. |
| **Folder lock** | Lock a folder with a PIN or pattern, encrypted with AES, PBKDF2 and Android Keystore. |
| **Encrypted archives** | Create and browse password-protected ZIP and 7-Zip archives (AES-256). |
| **Shizuku mode** | See and manage protected folders without full root. |
| **Root mode** | Optional. Never checked on its own at startup. |
| **Permissions & SELinux** | See and edit Linux permissions, owners, SELinux labels and symlinks. |

</details>

<details>
<summary><b>🧠 Smart search</b></summary>
<br/>

| Feature | What you get |
|---|---|
| **Instant filename search** | Starts as you type using an index first, then searches subfolders in parallel. |
| **Search inside documents** | Cached In Content search (up to 100 MB) lists every match with its page or line number. |
| **Search by meaning** | Type *"tax form"* and find files about it, even if the name differs. Runs on your phone (ONNX). |
| **Text in pictures (OCR)** | Find words inside photos and scanned PDFs. |
| **Smart file detection** | Google's Magika model finds the true type of a file, with one-tap format filters. |

</details>

<details>
<summary><b>🧰 File tools, archives and customization</b></summary>
<br/>

| Feature | What you get |
|---|---|
| **7-Zip archive engine** | Extract, create and browse ZIP, 7z, RAR, TAR and multi-part split archives, copy/move inside archives, and pick compression levels from Store to Ultra. |
| **Recycle Bin** | Restore files to their original location, auto-empty after a chosen number of days, or disable it completely for permanent deletes. |
| **Duplicate finder & storage analysis** | Find duplicate files, see wasted space, and inspect storage usage by category. |
| **Scheduled tasks** | Auto-move or copy files by name pattern, once or on repeat. |
| **Drag & drop + live refresh** | Drag files to copy or move (or set a default), and folders refresh automatically when their contents change. |
| **Compare & deep info** | Compare files by checksum (with progress bar) or compare two folders, plus EXIF data and MD5/SHA-1/SHA-256/CRC32 hashes. |
| **Customizable UI** | Dynamic Color or Prism blue palette, customizable Home screen with pinned files/folders, bottom toolbar for one-hand use, landscape toolbar and custom action bar. |

</details>

<details>
<summary><b>📲 Works well with Android</b></summary>
<br/>

| Feature | What you get |
|---|---|
| **Storage provider & file picker** | PrismFM shows up in other apps' file pickers and can pick files or folders for them. |
| **Save to Prism** | Share anything from another app, then pick a folder and a name for it. |
| **Share folders as ZIP** | Send a whole folder as one compressed file. |
| **Split APK installer** | Install `.apks`, `.xapk` and `.apkm` bundles. |
| **Remember "Open with"** | Pick an app once. Review or clear your defaults anytime. |
| **First-run guide** | A friendly screen that explains each permission. |

</details>

---

## 📚 Supported file types

| Type | Formats |
|---|---|
| **Documents** | PDF, DOC, DOCX, ODT, RTF, PPT, PPTX, ODP |
| **Spreadsheets** | XLS, XLSX, XLSM, ODS, CSV, TSV |
| **E-books & comics** | EPUB, MOBI, AZW, AZW3, PRC, FB2, DjVu, CBZ, CBR, CB7, CBT |
| **Code & text** | 49+ languages, plus Markdown, LaTeX, HTML, JSON, XML, YAML, logs |
| **Archives** | ZIP, 7Z, RAR, TAR, GZ, BZ2, XZ, ISO and more |
| **Media** | JPEG, PNG, GIF, WebP, SVG, MP4, MKV, MOV, MP3, FLAC, WAV, OGG and more |
| **Apps** | APK, APKS, XAPK, APKM |

---

## 🛡️ Permissions, explained simply

| Permission | Why the app asks |
|---|---|
| **All files access** | To show and manage every file on your phone. This is what a file manager does. |
| **Internet / Wi-Fi state** | For FTP, Web share, remote servers and optional downloads (see FAQ). |
| **Notifications & foreground service** | To show progress and keep servers or the terminal running. |
| **Install packages** | To install APK files you choose. |
| **See installed apps** | To list your apps and show "Open with" choices. |
| **Shizuku** | Only if you turn on Shizuku mode. |
| **Run Termux commands** | Only if you pick Termux as your terminal. |

Root access is **opt-in** and is never checked automatically at startup.

---

## ❓ FAQ

<details>
<summary><b>Is it free? Are there ads?</b></summary>
<br/>
Free and open source under GPLv3. The code includes no ad or tracking libraries — you can check <code>app/build.gradle.kts</code>.
</details>

<details>
<summary><b>Does it need root?</b></summary>
<br/>
No. Root and Shizuku are optional extras for protected folders.
</details>

<details>
<summary><b>What uses the internet?</b></summary>
<br/>
Only features you choose to use: checking GitHub for app updates, Web share and its public link, FTP/SFTP/WebDAV/SMB connections, downloading the optional Office engine (about 45 MB), downloading the smart-search model (about 23 MB, or 90 MB for the full one), on-demand LaTeX packages, the Ubuntu terminal setup, and the optional Convertio cloud conversion. Searching and OCR run on your device.
</details>

<details>
<summary><b>How safe is the Private Wallet?</b></summary>
<br/>
It locks files behind a PIN and encrypts them with AES. Your files are only as safe as your PIN, so pick one that is hard to guess. Keep a backup elsewhere: if you forget the PIN or uninstall the app, the files cannot be recovered.
</details>

<details>
<summary><b>Is the public Web share link private?</b></summary>
<br/>
Only people with the access key can open it. The key is in the link and QR code the app shows, so anyone you send them to gets in. Share only what you want to share, and tap <b>Stop Tunnel</b> when you finish.
</details>

<details>
<summary><b>Why does Play Protect or my antivirus warn me?</b></summary>
<br/>
Some power tools look unusual to scanners. The <b>Linux terminal (PRoot)</b> may get a "dual-use" label, the same class of tool as Termux — it is not a root exploit. <b>Split-APK install</b> signs the merged APK on your phone with its own app-only key. The <b>internet tunnel</b> creates its own SSH key on your device. The app is installed from GitHub, not the Play Store, so scanners know it less well.
</details>

<details>
<summary><b>Office files will not open nicely. What now?</b></summary>
<br/>
The app offers the optional LibreOffice engine the first time you open an Office file. You can also manage it in <b>Preferences → Behavior</b>. The engine works on 64-bit and 32-bit ARM phones (not x86). If you skip it, the built-in viewer is used.
</details>

<details>
<summary><b>Which languages is the app in?</b></summary>
<br/>
English, Spanish, French, Persian, Polish, Portuguese (Brazil), Russian, Turkish and Chinese.
</details>

---

## 🔨 Build it yourself

**You need:** JDK 21, Android SDK 37, NDK `28.2.13676358` and Git.

```bash
# 1. Get the code
git clone https://github.com/jibon-k/PrismFM.git
cd PrismFM

# 2. Build a debug APK
./gradlew assembleDebug

# 3. Or build the optimized release (one APK per CPU + a universal APK)
./gradlew assembleRelease

# Only one CPU type, e.g. most modern phones (much faster to build)
./gradlew assembleRelease -Pabis=arm64-v8a
```

Find your APKs in `app/build/outputs/apk/debug/` or `app/build/outputs/apk/release/`.

To sign release builds with your own key, add these lines to `local.properties`:

```properties
signing.storeFilePath=/path/to/your.keystore
signing.storePassword=...
signing.keyAlias=...
signing.keyPassword=...
```

Without them, release builds use the debug key.

**Publishing a release:** raise `versionName` and `versionCode` in `app/build.gradle.kts`, add a `## <version>` section to `CHANGELOG.md`, then push a tag such as `v1.3.0`. GitHub Actions builds signed APKs for each phone type plus a universal one, and publishes them with that changelog section as the release notes. It needs the repository secrets `ANDROID_KEYSTORE_BASE64`, `ANDROID_KEYSTORE_PASSWORD`, `ANDROID_KEY_ALIAS` and `ANDROID_KEY_PASSWORD`.

---

## 🧱 Built with

| Tech | Used for | Version |
|---|---|---|
| **Kotlin** | Language | 2.5.0 |
| **Jetpack Compose** (Material 3) | User interface | BOM 2026.12.00 |
| **Android Gradle Plugin** | Build | 9.5.3 |
| **Media3 / ExoPlayer** + FFmpeg ext. | Video and audio | 1.11.1 |
| **androidx.pdf** · **MuPDF** | PDF viewing and editing | 1.0.0-beta01 · 1.28.5 |
| **Sora Editor** | Code editor | 0.23.6 |
| **commonmark-java** + KaTeX, highlight.js | Markdown and math | 0.33.0 |
| **ONNX Runtime** · **ML Kit** | Smart search · OCR | 1.23.2 · 16.0.1 |
| **7-Zip** · **zip4j** · **Commons Compress** | Native archive engine & compression | bundled · 2.11.6 · 1.28.0 |
| **SSHJ** · **smbj** · **Commons Net** | SFTP/SSH · SMB · FTP | 0.41.2 · 0.15.0 · 3.13.0 |
| **Shizuku** | Privileged access | 13.1.5 |
| **Tectonic** | Offline LaTeX | bundled |
| **Coil 3** | Images and thumbnails | 3.6.3 |

<details>
<summary><b>📂 Project layout</b></summary>
<br/>

```
PrismFM/
├── app/                 Main app (screens, viewers, tools, servers)
├── terminal-emulator/   Terminal engine
├── terminal-view/       Terminal screen
├── proot/               Ubuntu environment support
├── link2symlink/        Symlink helper for the terminal
├── baselineProfile/     Startup speed profile
├── assets/              Logo and screenshots
└── fastlane/            Store text and images
```

</details>

---

## 🤝 Contribute

Bug reports, ideas and pull requests are welcome.

1. **Fork** this repo
2. **Create** a branch: `git checkout -b feature/my-idea`
3. **Commit** your changes: `git commit -m "Add my idea"`
4. **Push**: `git push origin feature/my-idea`
5. **Open** a Pull Request

Please follow Kotlin coding conventions and write clear commit messages. Found a bug? [Open an issue](https://github.com/jibon-k/PrismFM/issues).

---

## 🙏 Credits

PrismFM stands on the shoulders of great open-source work:

- **[techflyers](https://github.com/techflyers/Prism-File-Explorer)** — Prism File Explorer + (v2.6), which PrismFM originally started from.
- **[Raival-e](https://github.com/Raival-e/Prism-File-Explorer)** — created the original Prism File Explorer.
- **[NFile](https://github.com/Senzme/NFile)** — inspiration for the Private Wallet, FTP server and Web sharing.
- **[Xed-Editor](https://github.com/Xed-Editor/Xed-Editor)** — terminal and Ubuntu packages.
- **[LibreOffice-Lite](https://github.com/vasuki-re/LibreOffice-Lite)** — the optional Office engine (MPL-2.0).
- **[7-Zip](https://www.7-zip.org/) / [p7zip](https://github.com/p7zip-project/p7zip)** — bundled native `lib7za.so` binary powering archive extraction, creation, and multi-part split archives.
- **[MuPDF](https://mupdf.com/)** — PDF editing, compression and text fallback, bundled as a slim PDF-only build (AGPL-3.0; rebuild it with `scripts/build-mupdf-slim.sh`).
- **[Shizuku](https://github.com/RikkaApps/Shizuku)**, **[Sora Editor](https://github.com/Rosemoe/sora-editor)**, **[Tectonic](https://tectonic-typesetting.github.io/)**, **[Magika](https://github.com/google/magika)** and every library in the table above.

<details>
<summary><b>ℹ️ Coming from Prism File Explorer +?</b></summary>
<br/>

PrismFM originally diverged from [techflyers/Prism-File-Explorer](https://github.com/techflyers/Prism-File-Explorer) v2.6 and is now maintained independently:

- **Installs side-by-side:** Uses its own app ID (`com.jibon.prismfm`) and version numbering, so it won't overwrite Prism File Explorer + (settings and data are separate).
- **Requirements:** Requires **Android 11+** (instead of Android 8), and SMB1-only servers are no longer supported (`smbj` replaces `jcifs-ng`).
- **Key additions:** PDF to Markdown export, cached In Content search, upgraded Markdown viewer (KaTeX, code highlighting, footnotes, front matter), on-demand LaTeX packages, Save to Prism share sheet, Dynamic Color switch, pinned Home tiles, Quick Settings tiles, live folder refresh, disableable Recycle Bin, video resume & audio/subtitle track controls, working audio equalizer & background playback, AES/PBKDF2/Keystore encryption for locks/vault/connections, SFTP host-key verification, Android 15+ native PDF engine, and a modernized Kotlin 2.5 / AGP 9.5 / `kotlinx.serialization` stack.

</details>

---

## 📄 License

Licensed under the **GNU General Public License v3.0**. See [LICENSE](LICENSE) for the full text.

```
PrismFM — a feature-rich Android file manager
Copyright (C) 2024 techflyers and contributors
Modified 2026 by jibon-k

This program is free software: you can redistribute it and/or modify
it under the terms of the GNU General Public License as published by
the Free Software Foundation, either version 3 of the License, or
(at your option) any later version.
```

<div align="center">

### ⭐ If PrismFM helps you, please give it a star!

[![Star History](https://img.shields.io/github/stars/jibon-k/PrismFM?style=social)](https://github.com/jibon-k/PrismFM/stargazers)

</div>