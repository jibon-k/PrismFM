# Changelog

The release workflow copies the section for the tagged version into the GitHub release, so add a `## <version>` section here before tagging.

## 1.3.0

### New
- **Video player resumes** where you left off in each video (videos longer than a minute).
- **Audio track choice** for videos with more than one audio language or mix.
- **Embedded subtitles:** pick subtitle tracks stored inside the video, not only separate subtitle files.
- **Subtitle timing:** shift subtitles earlier or later in 0.1 s or 1 s steps (SRT, VTT, ASS and SSA files).
- **Working equalizer** in the audio player: it uses your device's own bands, changes the sound, and remembers your settings.

### Fixed
- FLAC files no longer play as loud noise on Samsung phones.
- Music keeps playing with the screen off or the app in the background.

## 1.2.0

### New
- **Protect with Password:** save a PDF copy encrypted with AES-256.
- **Split / Extract Pages:** pull page ranges into one file, one file per range, or one file per page.
- **Add Page Numbers:** left, centre or right, top or bottom, with an optional "of N" total.
- **Contents & Bookmarks:** a panel showing the PDF's table of contents and your bookmarked pages, with a floating button that hides with the rest of the controls.

### Fixed
- Editing a password-protected PDF (watermark, page numbers, organize and so on) no longer produces blank pages. The app asks for the password again and saves the edited copy without protection.
- Watermarks and stamps no longer land in the wrong place on PDFs that leave their graphics state changed.
- Watermark text in non-Latin scripts is drawn correctly.
- A failed save can no longer delete the original file.
- PDF compression keeps correct colours for images with ICC profiles.

### Changed
- The APKs are about 5 MB smaller (arm64-v8a: 71.1 MB to 65.7 MB).
- The 32-bit x86 APK is no longer published. It shipped without archive and LaTeX support; x86 emulators and Chromebooks use the x86_64 APK.

## 1.1.1

### Fixed
- PDF compression: images decode correctly, replaced images are no longer kept in the file, and oversized scans no longer crash the app by running out of memory.

## 1.1.0

### Changed
- PDF editing, merging, metadata, unlocking, search and Markdown export now run on MuPDF instead of PDFBox.
- PDF compression recompresses images at 120–200 DPI and keeps text and vector graphics sharp, replacing the old low-resolution page rasteriser. An optional grayscale mode is available for scans.
- Releases now include arm64-v8a, armeabi-v7a, x86_64 and universal APKs, and the in-app updater picks the one for your device.

### Fixed
- "Save Copy" no longer leaves compressed PDFs in the app cache.

## 1.0.1

### Fixed
- Search lists a file once when both its name and its content match.
- The Markdown viewer no longer rewrites a document just because it was opened.
- Markdown export finds table columns that sit close together.

## 1.0.0

First release of PrismFM, a fork of Prism File Explorer with its own name, package and release channel.
