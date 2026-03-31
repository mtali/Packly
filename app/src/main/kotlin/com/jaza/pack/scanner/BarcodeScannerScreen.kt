package com.jaza.pack.scanner

import android.graphics.Rect
import android.util.Log
import androidx.annotation.OptIn
import androidx.camera.core.ExperimentalGetImage
import androidx.camera.core.ImageAnalysis
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.google.mlkit.vision.barcode.BarcodeScannerOptions
import com.google.mlkit.vision.barcode.BarcodeScanning
import com.google.mlkit.vision.barcode.common.Barcode
import com.google.mlkit.vision.common.InputImage
import com.jaza.pack.R
import com.ujizin.camposer.CameraPreview
import com.ujizin.camposer.controller.camera.CameraController
import com.ujizin.camposer.session.rememberCameraSession
import com.ujizin.camposer.session.rememberImageAnalyzer
import com.ujizin.camposer.state.properties.selector.CamSelector

private const val FOCUS_RECT_RATIO = 0.7f

@OptIn(ExperimentalGetImage::class)
@Composable
fun BarcodeScannerScreen(
    onBarcodeDetected: (String) -> Unit,
    onClose: () -> Unit,
    bottomContent: @Composable () -> Unit = {},
    feedbackContent: @Composable () -> Unit = {},
) {
    val controller = remember { CameraController() }
    val cameraSession = rememberCameraSession(controller)

    val barcodeScanner = remember {
        val options = BarcodeScannerOptions.Builder()
            .setBarcodeFormats(Barcode.FORMAT_QR_CODE, Barcode.FORMAT_DATA_MATRIX)
            .build()
        BarcodeScanning.getClient(options)
    }
    val imageAnalyzer = cameraSession.rememberImageAnalyzer(
        analyze = ImageAnalysis.Analyzer { imageProxy ->
            val mediaImage = imageProxy.image
            if (mediaImage != null) {
                val inputImage = InputImage.fromMediaImage(
                    mediaImage, imageProxy.imageInfo.rotationDegrees,
                )
                barcodeScanner.process(inputImage)
                    .addOnSuccessListener { barcodes ->
                        val imgWidth = imageProxy.width
                        val imgHeight = imageProxy.height
                        val rectSize = (imgWidth * FOCUS_RECT_RATIO).toInt()
                        val rectLeft = (imgWidth - rectSize) / 2
                        val rectTop = (imgHeight - rectSize) / 2
                        val focusRect = Rect(
                            rectLeft, rectTop,
                            rectLeft + rectSize, rectTop + rectSize,
                        )
                        barcodes.firstOrNull { barcode ->
                            barcode.boundingBox?.let { focusRect.contains(it) } == true
                        }?.rawValue?.let(onBarcodeDetected)
                    }
                    .addOnFailureListener { e ->
                        Log.e("BarcodeScannerScreen", "ML Kit error", e)
                    }
                    .addOnCompleteListener { imageProxy.close() }
            } else {
                imageProxy.close()
            }
        },
    )

    val isTorchEnabled by cameraSession.state.isTorchEnabled.collectAsStateWithLifecycle()
    val cameraInfo by cameraSession.info.state.collectAsStateWithLifecycle()

    Box(Modifier.fillMaxSize()) {
        CameraPreview(
            cameraSession = cameraSession,
            camSelector = CamSelector.Back,
            imageAnalyzer = imageAnalyzer,
            modifier = Modifier.fillMaxSize(),
        )

        // Focus rectangle overlay
        val transition = rememberInfiniteTransition(label = "focus")
        val borderAlpha by transition.animateFloat(
            initialValue = 0.4f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 1000),
                repeatMode = RepeatMode.Reverse,
            ),
            label = "borderAlpha",
        )

        Canvas(
            Modifier
                .fillMaxSize()
                .graphicsLayer { compositingStrategy = CompositingStrategy.Offscreen }
        ) {
            val rectWidth = size.width * FOCUS_RECT_RATIO
            val rectHeight = rectWidth
            val left = (size.width - rectWidth) / 2
            val top = (size.height - rectHeight) / 2

            drawRect(color = Color.Black.copy(alpha = 0.5f))
            drawRoundRect(
                color = Color.Transparent,
                topLeft = Offset(left, top),
                size = Size(rectWidth, rectHeight),
                cornerRadius = CornerRadius(16.dp.toPx()),
                blendMode = BlendMode.Clear,
            )
            drawRoundRect(
                color = Color.White.copy(alpha = borderAlpha),
                topLeft = Offset(left, top),
                size = Size(rectWidth, rectHeight),
                cornerRadius = CornerRadius(16.dp.toPx()),
                style = Stroke(width = 2.dp.toPx()),
            )
        }

        // Top bar overlay
        Box(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .padding(16.dp)
        ) {
            // Close button (top-left)
            IconButton(
                onClick = onClose,
                modifier = Modifier.align(Alignment.TopStart),
                colors = IconButtonDefaults.iconButtonColors(
                    containerColor = Color.Black.copy(alpha = 0.5f),
                    contentColor = Color.White,
                ),
            ) {
                Icon(
                    imageVector = Icons.Default.Close,
                    contentDescription = "Close scanner",
                    modifier = Modifier.size(24.dp),
                )
            }

            // Flash toggle (top-right)
            if (cameraInfo.isTorchSupported) {
                IconButton(
                    onClick = {
                        cameraSession.controller.setTorchEnabled(!isTorchEnabled)
                    },
                    modifier = Modifier.align(Alignment.TopEnd),
                    colors = IconButtonDefaults.iconButtonColors(
                        containerColor = Color.Black.copy(alpha = 0.5f),
                        contentColor = Color.White,
                    ),
                ) {
                    Icon(
                        painter = painterResource(
                            if (isTorchEnabled) R.drawable.ic_flash_on
                            else R.drawable.ic_flash_off
                        ),
                        contentDescription = "Toggle flash",
                        modifier = Modifier.size(24.dp),
                    )
                }
            }

            // Feedback content (center area)
            Box(modifier = Modifier.align(Alignment.Center)) {
                feedbackContent()
            }

            // Bottom content
            Box(modifier = Modifier.align(Alignment.BottomCenter)) {
                bottomContent()
            }
        }
    }
}
