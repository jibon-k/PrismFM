<div align="center">

<img src="assets/app_icon.png" width="120" alt="PrismFM logo"/>

# PrismFM

A fork of [Prism File Explorer +](https://github.com/techflyers/Prism-File-Explorer) by techflyers, based on its version 2.6. [What it changes ↓](#-what-this-fork-changes-compared-to-techflyers)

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
| 🛠️ **Built-in tools** | Edit PDFs, edit images, merge videos, find duplicates, run a Linux terminal. |
| 🔒 **Keeps secrets safe** | A PIN-locked Private Wallet and folder locks. |
| 🌐 **Shares and connects** | Run an FTP server, share to any browser, or open FTP, SFTP, WebDAV and SMB servers. |
| 🧠 **Searches smartly** | Find files by *meaning*, or by the text inside photos and scanned PDFs. All on your phone. |
| 🎨 **Looks great** | Material 3 design, light and dark themes, tabs, and a fast Compose interface. |

> **Prism File Explorer +**, which PrismFM is forked from, is an extended version of [Prism File Explorer](https://github.com/Raival-e/Prism-File-Explorer) by Raival-e. It adds **74 new features** and **12 big upgrades**. [See the full list ↓](#-whats-new-compared-to-the-original)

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
</div>

---

## 🚀 Everything it can do

Tap a section to open it.

<details open>
<summary><b>📖 Read almost any file (10 features)</b></summary>
<br/>

| Feature | What you get |
|---|---|
| **Office files** | Word, PowerPoint and OpenDocument files. Use the optional LibreOffice engine for best looks, or the built-in viewer. |
| **Spreadsheets** | XLS, XLSX, ODS, CSV and TSV in a scrollable grid with sheet tabs. |
| **E-books** | EPUB, MOBI, AZW, AZW3, PRC, FB2, RTF and ODT. |
| **Comics** | CBZ, CBR, CB7 and CBT. |
| **DjVu** | Open scanned DjVu documents. |
| **Markdown** | Clean preview with tables, task lists and math. Print it too. |
| **HTML** | Preview a page, edit its code, or open a live preview. |
| **LaTeX** | Write and compile LaTeX offline with the built-in Tectonic engine. |
| **Quick summary & Q&A** | Get a fast summary of a document and ask it questions. Works offline. |
| **Convert to PDF online** | *Optional.* Use your own Convertio key to convert hard-to-open files. |

</details>

<details>
<summary><b>📄 PDF toolkit (9 features)</b></summary>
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
| **PDF → Markdown** | Export a PDF as Markdown, with headings, lists, code and tables. |

</details>

<details>
<summary><b>🎬 Photos, music and video (11 features)</b></summary>
<br/>

| Feature | What you get |
|---|---|
| **Image editor** | Crop, rotate, flip, filters, adjustments and drawing. |
| **Convert images** | Change an image to another format. |
| **Merge images** | Stitch photos into one, side by side or top to bottom. |
| **Merge audio** | Join audio files into one track. |
| **Merge video** | Join video clips into one. |
| **More video formats** | Software decoding (FFmpeg) plays files other players skip. |
| **Picture-in-picture** | Keep watching in a small window. |
| **Shuffle & sleep timer** | Shuffle your queue, and let the music stop by itself. |
| **Equalizer** | Shape the sound with your device's equalizer bands. Your settings are remembered. |
| **Resume videos** | Videos pick up where you stopped watching. |
| **Audio & subtitle tracks** | Switch audio languages, pick subtitles stored in the video, and shift subtitle timing. |

</details>

<details>
<summary><b>💻 Code and terminal (7 features)</b></summary>
<br/>

| Feature | What you get |
|---|---|
| **Built-in terminal** | A real terminal inside the app. |
| **Ubuntu environment** | A private Ubuntu setup (PRoot) with no root needed. |
| **Termux option** | Prefer Termux? Send commands there instead. |
| **Sessions & keys** | Keep sessions alive, with an on-screen row of special keys. |
| **Run from editor** | Run a script or program straight from the text editor. |
| **Code snippets** | Insert common code blocks quickly. |
| **Smart editing** | Auto-close tags and keep bullet lists going as you type. |

</details>

<details>
<summary><b>🌐 Share and connect (11 features)</b></summary>
<br/>

| Feature | What you get |
|---|---|
| **FTP server** | Turn your phone into an FTP server, with a notification to stop it. |
| **Web share** | Open your files from any browser on the same Wi-Fi. Upload and stream videos too. |
| **Internet link** | Make a public link with a secure tunnel ([localhost.run](https://localhost.run)). |
| **QR code** | Scan to open the shared folder. |
| **FTP client** | Browse and manage files on an FTP server. |
| **SFTP client** | Same, over SSH. |
| **WebDAV client** | Connect to WebDAV and many cloud/NAS tools. |
| **SMB client** | Open Windows and NAS shares. |
| **Find SMB servers** | Discovers servers on your Wi-Fi for you. |
| **Connection wizard** | Save your servers and reuse them. |
| **Remote explorer** | Download, upload, create folders and delete on the server. |

</details>

<details>
<summary><b>🔒 Privacy and access (6 features)</b></summary>
<br/>

| Feature | What you get |
|---|---|
| **Private Wallet** | A PIN-locked vault with a keypad. Files open temporarily in cache and are cleaned up on exit. |
| **Folder lock** | Lock a folder with a PIN or pattern. Big folders (over 100 MB) are also encrypted with AES-256. |
| **Encrypted ZIP** | Create ZIP files with an AES-256 password. |
| **Shizuku mode** | See and manage protected folders without full root. |
| **Root mode** | Optional. Never checked on its own at startup. |
| **Permissions & SELinux** | See and edit Linux permissions, owners, SELinux labels and symlinks. |

</details>

<details>
<summary><b>🧠 Smart search (5 features)</b></summary>
<br/>

| Feature | What you get |
|---|---|
| **Search by meaning** | Type *"tax form"* and find files about it, even if the name differs. Runs on your phone (ONNX). |
| **Text in pictures (OCR)** | Find words inside photos and scanned PDFs. |
| **Search inside documents** | Look through the text of your documents, not just their names. |
| **Smart file detection** | Google's Magika model finds the true type of a file. |
| **Format filters** | Filter results by file type with one tap. |

</details>

<details>
<summary><b>🧰 File tools and automation (10 features)</b></summary>
<br/>

| Feature | What you get |
|---|---|
| **Duplicate finder** | Find copies, see the wasted space, and delete them. |
| **Storage analysis** | See what takes up your space, by category. |
| **Scheduled tasks** | Auto-move or copy files by rule (name pattern), once or on repeat. |
| **Drag & drop** | Drag files to a new place, then choose copy or move. Or set a default so it never asks. |
| **Compare files & folders** | Check if two files match by checksum, or compare two folders. |
| **Deep file info** | Extra details like EXIF data and checksums (MD5, SHA-1, SHA-256, CRC32). |
| **Jump to path** | Type a path and go there. |
| **Compression levels** | Choose from Store, Fastest, Fast, Normal, Maximum or Ultra. |
| **Bottom toolbar** | Move the tabs and toolbar to the bottom for one-hand use. |
| **Custom action bar** | Choose which actions appear when you select files. |

</details>

<details>
<summary><b>📲 Works well with Android (7 features)</b></summary>
<br/>

| Feature | What you get |
|---|---|
| **Storage provider** | PrismFM shows up in other apps' file pickers. |
| **File picker** | Other apps can use PrismFM to pick files and folders. |
| **Save to Prism** | Share anything from another app, then pick a folder and a name for it. |
| **Share folders as ZIP** | Send a whole folder as one compressed file. |
| **Split APK installer** | Install `.apks`, `.xapk` and `.apkm` bundles. |
| **Remember "Open with"** | Pick an app once. Review or clear your defaults anytime. |
| **First-run guide** | A friendly screen that explains each permission. |

</details>

### ⭐ Big upgrades to existing features

| Area | What got better |
|---|---|
| **PDF viewer** | Rebuilt on Jetpack's PDF viewer: faster loading, text selection, find in document, sharp zoom. |
| **Text editor** | From 4 languages to 49+ with colored syntax. |
| **Archives** | Powered by 7-Zip: 7z, RAR, TAR and more. Multi-part archives, encrypted archive browsing, and copy or move inside archives. |
| **Recycle Bin** | Restore files to their *original* place. Auto-empty after the number of days you choose. |
| **Video player** | Speed control, brightness and volume gestures, resume, audio and subtitle track choice, subtitle timing, delete from the viewer. |
| **Audio player** | Play queue, a working equalizer, a notification player, and playback that keeps going with the screen off. |
| **Image viewer** | Smoother swiping, delete from the viewer, and it moves to the next photo after you delete one. |
| **Home screen** | Reorder the dashboard and pin bookmarks. |
| **Search** | Starts as you type. |
| **Checksums** | Now with a progress bar. |
| **Navigation** | Side drawer, swipe gestures and a landscape toolbar. |
| **Speed** | Icon caching and baseline profiles for smoother scrolling. |

---

## 🆚 What's new compared to the original

Compared with [Raival-e/Prism-File-Explorer](https://github.com/Raival-e/Prism-File-Explorer) (v1.3.2):

| | Original v1.3.2 | **Prism File Explorer + v2.5** |
|---|:---:|:---:|
| New features | — | **74** |
| Big upgrades | — | **12** |
| Built-in viewers | 5 | **13** |
| Screens (activities) | 9 | **23** |
| Background services | 1 | **7** |
| Code modules | 2 | **6** |
| Kotlin/Java source files | 204 | **507** |
| Lines of code | ~31,000 | **~147,000** |
| Text-editor languages | 4 | **49+** |
| Text strings (for translation) | 454 | **852** |

*Counts come from comparing the two code bases. A "feature" is something new you can see and use. A "big upgrade" is a feature that already existed but changed a lot.*

---

## 🍴 What this fork changes compared to techflyers

This fork ([jibon-k/PrismFM](https://github.com/jibon-k/PrismFM)) is based on [techflyers/Prism-File-Explorer](https://github.com/techflyers/Prism-File-Explorer). It adds the following:

<div align="center">
<table>
  <tr>
    <td align="center"><img src="assets/prismfm-search.png" width="200"/><br/><sub><b>In Content search</b><br/>Every match, with its page or line</sub></td>
    <td align="center"><img src="assets/prismfm-pdf-markdown.png" width="200"/><br/><sub><b>PDF to Markdown</b><br/>Tables come out as tables</sub></td>
    <td align="center"><img src="assets/prismfm-markdown.png" width="200"/><br/><sub><b>Markdown viewer</b><br/>Math and colored code</sub></td>
  </tr>
</table>
</div>

**New features**
- **PDF to Markdown.** Export from the PDF viewer's menu or a PDF's file menu. Headings, lists, paragraphs, code blocks and tables are kept, and scanned pages are read with OCR.
- **Faster In Content search.** It saves the text it reads (up to 100 MB, in the app's cache), so the next search is much faster. It stops reading a PDF at its first match and lists every match with its page or line.
- **Disable Recycle Bin.** A setting that makes every delete permanent and hides the recycle bin.
- **Dynamic color switch.** Use your wallpaper colors or the Prism blue palette.
- **Pinned files as Home tiles.** Each tile can have its own icon, color and name, and you can add files by path.
- **Thumbnails for network files.** Turn them on for each connection.
- **Quick Settings tiles** for the FTP server and web sharing.
- **Folders refresh by themselves** when their files change.
- **A read-only option** for text files.
- **A better Markdown viewer.** It shows math (KaTeX), colored code, footnotes, bare links, heading anchors and front matter.
- **LaTeX packages download when needed**, so they aren't bundled in the app.
- **"Save to Prism" in the share sheet.** Share any file to Prism, then choose a folder and a name for it.

**Security**
- Folder locks, the vault and saved connection passwords are encrypted properly (AES, PBKDF2, Android Keystore).
- The FTP server needs a password, and web sharing needs an access key. Neither can reach files outside the shared folder.
- SFTP remembers each server's key the first time you connect and refuses a server whose key changed.
- Saved connections are left out of backups.

**Speed**
- PDFs are read with Android's own PDF engine on Android 15 and newer. That's faster for text, search and passwords, and MuPDF stays as the fallback.
- Filename search shows results from an index first, and searches subfolders in parallel.
- Big folders load faster. Network thumbnails and SFTP downloads are faster too.
- The app starts faster.

**Fixes**
- Opening old `.xls` files and SMB folders with special characters in their names.
- Drawing the lock pattern.
- Spreadsheet row heights.
- PDF annotations on Android 15+.
- The LaTeX viewer rewriting files just by opening them.
- A crash in the search dialog in non-English languages.
- Many more.

**Under the hood**
- Its own app id (`com.jibon.prismfm`), so it installs **next to** Prism File Explorer + instead of replacing it. Settings and data are not shared.
- Its own version numbers, starting at 1.0.0.
- Needs **Android 11 or newer**; the original needs Android 8.
- Kotlin 2.5, AGP 9.5 and Gradle 9.9.
- kotlinx.serialization replaces Gson, smbj replaces jcifs-ng, commonmark replaces Markwon, and Apache POI is removed.
- SMB servers that only support SMB1 no longer work.
- Debug builds have their own app id, so they install next to the release.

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
Only features you choose to use: Web share and its public link, FTP/SFTP/WebDAV/SMB connections, downloading the optional Office engine (about 45 MB), downloading the smart-search model (about 23 MB, or 90 MB for the full one), the Ubuntu terminal setup, and the optional Convertio cloud conversion. Searching and OCR run on your device.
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

- **[techflyers](https://github.com/techflyers/Prism-File-Explorer)** — Prism File Explorer +, which this app is forked from.
- **[Raival-e](https://github.com/Raival-e/Prism-File-Explorer)** — created the original Prism File Explorer.
- **[NFile](https://github.com/Senzme/NFile)** — inspiration for the Private Wallet, FTP server and Web sharing.
- **[Xed-Editor](https://github.com/Xed-Editor/Xed-Editor)** — terminal and Ubuntu packages.
- **[LibreOffice-Lite](https://github.com/vasuki-re/LibreOffice-Lite)** — the optional Office engine (MPL-2.0).
- **[7-Zip](https://www.7-zip.org/) / [p7zip](https://github.com/p7zip-project/p7zip)** — bundled native `lib7za.so` binary powering archive extraction, creation, and multi-part split archives.
- **[MuPDF](https://mupdf.com/)** — PDF editing, compression and text fallback, bundled as a slim PDF-only build (AGPL-3.0; rebuild it with `scripts/build-mupdf-slim.sh`).
- **[Shizuku](https://github.com/RikkaApps/Shizuku)**, **[Sora Editor](https://github.com/Rosemoe/sora-editor)**, **[Tectonic](https://tectonic-typesetting.github.io/)**, **[Magika](https://github.com/google/magika)** and every library in the table above.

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