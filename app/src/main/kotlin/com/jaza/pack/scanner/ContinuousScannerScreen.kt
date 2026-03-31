package com.jaza.pack.scanner

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.unit.sp

@Composable
fun ContinuousScannerScreen(
    onDone: (List<String>) -> Unit,
    onClose: () -> Unit,
) {
    val haptic = LocalHapticFeedback.current
    var scannedList by remember { mutableStateOf(listOf<String>()) }
    val dedup = remember { mutableSetOf<String>() }
    var feedback by remember { mutableStateOf<FeedbackState>(FeedbackState.Hidden) }
    var lastScanned by remember { mutableStateOf<String?>(null) }

    BarcodeScannerScreen(
        onBarcodeDetected = { barcode ->
            if (dedup.add(barcode)) {
                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                scannedList = scannedList + barcode
                lastScanned = barcode
                feedback = FeedbackState.NewBarcode(barcode)
            } else if (barcode == lastScanned) {
                feedback = FeedbackState.NewBarcode(barcode)
            } else {
                feedback = FeedbackState.Duplicate
            }
        },
        onClose = onClose,
        feedbackContent = { ScanFeedbackChip(state = feedback) },
        bottomContent = {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                if (scannedList.isNotEmpty()) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = Color.Black.copy(alpha = 0.7f),
                    ) {
                        Text(
                            text = "${scannedList.size} scanned",
                            color = Color.White,
                            fontSize = 14.sp,
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                        )
                    }
                    Spacer(Modifier.height(12.dp))
                }

                Button(
                    onClick = { onDone(scannedList) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 32.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color.White,
                        contentColor = Color.Black,
                    ),
                ) {
                    Text(
                        text = "Done (${scannedList.size})",
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 16.sp,
                    )
                }
                Spacer(Modifier.height(16.dp))
            }
        },
    )
}
