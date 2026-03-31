package com.jaza.pack.scanner

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue

@Composable
fun OneShotScannerScreen(
    onResult: (String) -> Unit,
    onClose: () -> Unit,
) {
    var scanned by remember { mutableStateOf(false) }
    var feedback by remember { mutableStateOf<FeedbackState>(FeedbackState.Hidden) }

    BarcodeScannerScreen(
        onBarcodeDetected = { barcode ->
            if (!scanned) {
                scanned = true
                feedback = FeedbackState.NewBarcode(barcode)
                onResult(barcode)
            }
        },
        onClose = onClose,
        feedbackContent = { ScanFeedbackChip(state = feedback) },
    )
}
