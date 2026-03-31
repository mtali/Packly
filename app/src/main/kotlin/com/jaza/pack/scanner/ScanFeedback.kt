package com.jaza.pack.scanner

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay

sealed class FeedbackState {
    data object Hidden : FeedbackState()
    data class NewBarcode(val text: String) : FeedbackState()
    data object Duplicate : FeedbackState()
}

@Composable
fun ScanFeedbackChip(state: FeedbackState) {
    var visible by remember { mutableStateOf(false) }

    LaunchedEffect(state) {
        if (state is FeedbackState.Hidden) {
            visible = false
            return@LaunchedEffect
        }
        visible = true
        val dismissDelay = when (state) {
            is FeedbackState.NewBarcode -> 3000L
            is FeedbackState.Duplicate -> 2000L
            else -> 0L
        }
        delay(dismissDelay)
        visible = false
    }

    AnimatedVisibility(
        visible = visible,
        enter = fadeIn(),
        exit = fadeOut(),
    ) {
        val (icon, iconColor, text) = when (state) {
            is FeedbackState.NewBarcode -> Triple(
                Icons.Default.CheckCircle,
                Color(0xFF4CAF50),
                state.text,
            )
            is FeedbackState.Duplicate -> Triple(
                Icons.Default.Warning,
                Color(0xFFFFC107),
                "Already scanned",
            )
            else -> return@AnimatedVisibility
        }

        Surface(
            shape = RoundedCornerShape(24.dp),
            color = Color.Black.copy(alpha = 0.75f),
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = iconColor,
                    modifier = Modifier.size(20.dp),
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    text = text,
                    color = Color.White,
                    fontSize = 14.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}
