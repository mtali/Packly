# Packly

A minimal Android barcode and QR code scanner built with Jetpack Compose and Google ML Kit.

## Features

- **One-shot scan** — capture a single barcode and return the result immediately
- **Continuous scan** — accumulate multiple barcodes with deduplication and haptic feedback
- **Focus rectangle** — guided scanning area with animated pulsing border; only barcodes within the focus zone are detected
- **Torch control** — toggle the flashlight directly from the scanner
- **Visual feedback** — auto-dismissing chips for new detections and duplicate warnings
- **Runtime permissions** — camera permission request with fallback UI

## Tech Stack

| Layer | Library |
|-------|---------|
| UI | Jetpack Compose + Material 3 |
| Camera | [Camposer](https://github.com/ujizin/camposer) (CameraX wrapper) |
| Barcode detection | Google ML Kit Barcode Scanning |
| Language | Kotlin |

## Requirements

- Android Studio Ladybug or newer
- Min SDK 24 (Android 7.0)
- Target SDK 36
- Device with a rear camera

## Getting Started

```bash
git clone https://github.com/<your-username>/Packly.git
cd Packly
```

Open in Android Studio, sync Gradle, and run on a physical device (camera required).

## Project Structure

```
app/src/main/kotlin/com/jaza/pack/
├── MainActivity.kt                 # Navigation between home, one-shot, and continuous screens
└── scanner/
    ├── BarcodeScannerScreen.kt     # Core camera preview with ML Kit analysis and focus overlay
    ├── OneShotScannerScreen.kt     # Single-scan mode
    ├── ContinuousScannerScreen.kt  # Multi-scan mode with dedup and done button
    ├── CameraPermission.kt         # Runtime camera permission handler
    └── ScanFeedback.kt             # Animated feedback chip (new/duplicate)
```

## Supported Formats

- QR Code
- Data Matrix

Additional formats can be added by updating the `BarcodeScannerOptions` in `BarcodeScannerScreen.kt`.

## License

MIT