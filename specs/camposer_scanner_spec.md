# Camposer Barcode Scanner Spec

**Goal:** Replace the custom Camera1 + MLKit barcode scanning infrastructure with
[Camposer](https://github.com/ujizin/Camposer), a Jetpack Compose camera library with built-in
code scanning. This spec is implementation-independent — meant as a reference for a standalone trial
project before integration into StarApp.

## Problem

The current scanner uses the deprecated Camera1 API (`android.hardware.Camera`) with ~20 custom
files: `CameraSource`, `CameraSourcePreview`, `GraphicOverlay`, `WorkflowModel`, reticle graphics,
frame processors, etc. This is fragile, hard to maintain, and increasingly incompatible with modern
Android.

## Proposed Solution: Camposer

Camposer (`io.github.ujizin:camposer`) wraps CameraX in Jetpack Compose composables. Its
`camposer-code-scanner` module provides built-in barcode/QR detection with continuous scanning
support — replacing the entire custom camera + detection pipeline.

**Key benefits:**
* Compose-native — no XML layouts, no Activity inheritance chains
* CameraX lifecycle management handled automatically
* Built-in code scanning with `rememberCodeImageAnalyzer`
* Flash/torch control via session API
* ~20 files of custom code replaced by a few composables

## Dependencies

```toml
# libs.versions.toml
[versions]
camposer = "1.0.1"

[libraries]
camposer = { module = "io.github.ujizin:camposer", version.ref = "camposer" }
camposer-code-scanner = { module = "io.github.ujizin:camposer-code-scanner", version.ref = "camposer" }
```

```kotlin
// build.gradle.kts
implementation(libs.camposer)
implementation(libs.camposer.code.scanner)
```

## Scanning Modes

The scanner must support two distinct modes:

### 1. One-Time Scanning

Scan a single barcode and return the result immediately.

**Behavior:**
* Camera opens, detection runs continuously
* On first valid detection → haptic feedback → return result → close scanner
* A guard flag prevents multiple callbacks from rapid successive detections

**API shape:**

```kotlin
@Composable
fun OneShotScannerScreen(
    onResult: (String) -> Unit,
    onClose: () -> Unit,
)
```

### 2. Continuous Scanning

Scan multiple barcodes, accumulate them, and return the full list when the user taps "Done".

**Behavior:**
* Camera stays open, detection runs continuously
* Each new barcode is added to an accumulation list (with deduplication)
* New scan → haptic feedback + visual confirmation (chip/toast)
* Duplicate scan → different visual indicator, no re-add
* User taps "Done" → return accumulated list → close scanner

**API shape:**

```kotlin
@Composable
fun ContinuousScannerScreen(
    onDone: (List<String>) -> Unit,
    onClose: () -> Unit,
)
```

## Core Components

### BarcodeScannerScreen (shared base)

A reusable full-screen composable wrapping Camposer's camera + code analyzer:

```kotlin
@Composable
fun BarcodeScannerScreen(
    onBarcodeDetected: (String) -> Unit,
    onClose: () -> Unit,
) {
    val cameraSession = rememberCameraSession()
    val codeAnalyzer = cameraSession.rememberCodeImageAnalyzer(
        codeTypes = listOf(CodeType.QRCode, CodeType.DataMatrix),
        onError = { /* log error */ }
    ) { result ->
        onBarcodeDetected(result.text)
    }

    Box(Modifier.fillMaxSize()) {
        CameraPreview(
            cameraSession = cameraSession,
            imageAnalyzer = codeAnalyzer,
            camSelector = CamSelector.Back,
            modifier = Modifier.fillMaxSize()
        )

        // Close button (top-left)
        // Flash toggle button (top-right, using cameraSession torch API)
    }
}
```

**Supported code types:** `QRCode`, `DataMatrix` (matching current MLKit configuration).

### Flash/Torch Control

Use Camposer's `cameraSession` torch API. Only show the toggle button if the device has a
flashlight (`context.packageManager.hasSystemFeature(PackageManager.FEATURE_CAMERA_FLASH)`).

### Haptic Feedback

On each new barcode detection:

```kotlin
LocalView.current.performHapticFeedback(HapticFeedbackConstants.LONG_PRESS)
```

### Deduplication

* One-time mode: boolean flag (`scanned = true` after first detection)
* Continuous mode: `mutableSetOf<String>()` — `dedup.add(barcode)` returns false for duplicates

### Scan Result Feedback

After each detection, show a temporary visual indicator (chip or snackbar):
* **New barcode:** success icon + barcode text, auto-dismiss after 3 seconds
* **Duplicate:** warning icon + "Already scanned", auto-dismiss after 2 seconds

## UI Layout

```
┌─────────────────────────────┐
│ [X]                   [Flash]│  ← Top bar (overlaid on camera)
│                              │
│                              │
│      Camera Preview          │  ← Full-screen CameraPreview
│      (Camposer)              │
│                              │
│                              │
│    ┌──────────────────┐      │
│    │  Scan feedback    │      │  ← Prompt chip (auto-dismiss)
│    └──────────────────┘      │
│                              │
│  ┌────────────────────────┐  │
│  │  Top overlay            │  │  ← Scanned count / pack list (continuous mode only)
│  └────────────────────────┘  │
│                              │
│  ┌────────────────────────┐  │
│  │    [ Done (N) ]         │  │  ← Bottom overlay (continuous mode only)
│  └────────────────────────┘  │
└─────────────────────────────┘
```

## Camera Permission

Verify whether Camposer handles `CAMERA` permission internally or if we need to request it before
showing `CameraPreview`. If not handled, use Accompanist's `rememberPermissionState` or the
standard `ActivityResultContracts.RequestPermission`.

## Trial Validation Checklist

These items must be verified in the standalone trial project before StarApp integration:

| # | Item | Pass/Fail |
|---|------|-----------|
| 1 | `rememberCodeImageAnalyzer` fires continuously (not just once) | |
| 2 | Detection speed is comparable to current MLKit setup | |
| 3 | `CodeType.DataMatrix` detects pack ID barcodes correctly | |
| 4 | `CodeType.QRCode` detects QR codes correctly | |
| 5 | Torch toggle works via Camposer session API | |
| 6 | Callback runs on main thread (safe for UI updates) | |
| 7 | Camera stops/starts on lifecycle changes (background/foreground) | |
| 8 | Device rotation does not crash | |
| 9 | One-time mode: returns single result and closes | |
| 10 | Continuous mode: accumulates barcodes with dedup | |
| 11 | Continuous mode: Done button returns full list | |
| 12 | Haptic feedback fires on each new detection | |
| 13 | Camera permission flow works correctly | |

## References

* Camposer GitHub: https://github.com/ujizin/Camposer
* Code analyzer docs: https://ujizin.github.io/Camposer/image-analyzer/code-analyzer/
* Image analyzer docs: https://ujizin.github.io/Camposer/image-analyzer/image-analyzer/