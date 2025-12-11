package sayyeed.dev.orderqueeoutpost

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun OrderQueueScreen(
    viewModel: OrderQueueViewModel,
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsState()

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = "Order Queue Outpost",
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onBackground
        )

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = if (uiState.isRunning) "Processing orders..." else "Press Play to start processing orders",
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Spacer(modifier = Modifier.height(48.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Queue: ${uiState.queueSize}/${uiState.queueCapacity}",
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Medium,
                color = Color(0xFF2E3642)
            )

            Text(
                text = "${(uiState.progress * 100).toInt()}%",
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Medium,
                color = Color(0xFF66707F)
            )
        }

        Spacer(modifier = Modifier.height(8.dp))

        QueueProgressBar(
            progress = uiState.progress,
            queueSize = uiState.queueSize,
            capacity = uiState.queueCapacity,
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(48.dp))

        Button(
            onClick = { viewModel.togglePlayPause() },
            modifier = Modifier
                .fillMaxWidth(0.6f)
                .height(56.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = if (uiState.isRunning) Color(0xFFE2E5E9) else Color(0xFF37B98B),
                contentColor = if (uiState.isRunning) Color(0xFF000000) else Color(0xFFFFFFFF)
            )
        ) {
            if (!uiState.isRunning) {
                Icon(
                    imageVector = Icons.Default.PlayArrow,
                    contentDescription = "Start"
                )
            }
            Text(
                text = if (uiState.isRunning) "Pause" else "Start",
                modifier = Modifier.padding(start = if (uiState.isRunning) 0.dp else 8.dp),
                fontSize = 18.sp
            )
        }

        Spacer(modifier = Modifier.height(24.dp))

        Text(
            text = "Processed: ${uiState.processedCount}",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
fun QueueProgressBar(
    progress: Float,
    queueSize: Int,
    capacity: Int,
    modifier: Modifier = Modifier
) {
    val clampedProgress = progress.coerceIn(0f, 1f)

    val progressColor = when {
        progress < 0.34f -> Color(0xFF37B98B)
        progress < 0.66f -> Color(0xFFFEB43C)
        progress < 0.88f -> Color(0xFFF9465A)
        else -> Color(0xFFA60A36)
    }

    val isOverflow = queueSize >= capacity
    val infiniteTransition = rememberInfiniteTransition(label = "overflow")
    val alpha by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue = 0.4f,
        animationSpec = infiniteRepeatable(
            animation = tween(500),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse"
    )

    val finalColor = if (isOverflow) {
        progressColor.copy(alpha = alpha)
    } else {
        progressColor
    }

    Box(modifier = modifier) {
        LinearProgressIndicator(
            progress = { clampedProgress },
            modifier = Modifier
                .fillMaxWidth()
                .height(16.dp),
            color = finalColor,
            trackColor = MaterialTheme.colorScheme.surfaceVariant,
        )

        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(16.dp)
        ) {
            val dividerColor = Color.White
            val width = size.width
            val height = size.height

            // Draw 3 vertical lines at 25%, 50%, and 75%
            for (i in 1..3) {
                val x = width * (i / 4f)
                drawLine(
                    color = dividerColor,
                    start = Offset(x, 0f),
                    end = Offset(x, height),
                    strokeWidth = 2f
                )
            }
        }
    }
}
