# AudioPDF Read PDF Aloud

Kotlin + Jetpack Compose, package `com.audiopdf.reader`. Works offline after installation; no ads or login. Supports Android 8 to 15 (API 26–35).

## Features
- Paste text, searchable library folders, reading progress percentages, remove, read aloud, highlight, tap to start, and a persistent dark/light switch.
- Quick link to Android text-to-speech settings for installed engines and voice packs.
- Adjustable speech rate from 0.5× to 2×, with saved reader text size and appearance controls.
- Import PDF, DOCX, and EPUB from phone storage or cloud providers using Android's system document picker.
- Imported documents are copied into app-private storage so reading does not require a network connection or continued access to the original cloud URI.
- PDF text extraction preserves page numbers, uses layout heuristics for headings and paragraphs, reads detected table rows left-to-right, and ignores images.
- DOCX and EPUB parsing preserve chapters/headings and skip embedded images offline.
- Background playback via a `mediaPlayback` foreground service with notification and lock screen media controls (Play/Pause, Previous, Next, and ±30 seconds).
- Night sleep timer with 10, 15, 30, and 60 minute options and live countdown.

## PDF support and limitations
PDF parsing uses the free Apache-licensed PdfBox-Android library. The parser extracts selectable text. Image-only/scanned PDFs do not contain a text layer and currently require OCR, which is not included. Password-protected or damaged PDFs may fail to open. Heading and table recognition are heuristic because PDFs do not reliably encode semantic document structure.

## Dependencies
- `com.tom-roush:pdfbox-android:2.0.27.0`
- `org.jetbrains.kotlinx:kotlinx-coroutines-android:1.9.0`
- `androidx.core:core-ktx:1.15.0`
- `androidx.media:media:1.7.0`

## Build APK
Upload all files to a GitHub repository (keep the `.github` folder).
Actions tab -> Build APK -> download `AudioPDF-apk`.
