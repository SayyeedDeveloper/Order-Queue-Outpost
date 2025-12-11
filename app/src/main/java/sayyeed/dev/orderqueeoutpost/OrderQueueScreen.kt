package sayyeed.dev.orderqueeoutpost

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun OrderQueueScreen(
    viewModel: OrderQueueViewModel,
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsState()

    Box(
        modifier = modifier
            .fillMaxSize()
            .padding(20.dp),
        contentAlignment = Alignment.Center
    ) {
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(
                containerColor = Color.White
            ),
            elevation = CardDefaults.cardElevation(
                defaultElevation = 4.dp
            )
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(40.dp),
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
                        .height(56.dp)
                        .then(
                            if (!uiState.isRunning) {
                                Modifier.border(
                                    width = 2.dp,
                                    color = Color(0xFF37B98B),
                                    shape = RoundedCornerShape(12.dp)
                                )
                            } else Modifier
                        ),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (uiState.isRunning) Color(0xFFE2E5E9) else Color(0xFF37B98B),
                        contentColor = if (uiState.isRunning) Color(0xFF000000) else Color(0xFFFFFFFF)
                    ),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    if (uiState.isRunning) {
                        Canvas(modifier = Modifier.size(18.dp)) {
                            val barWidth = size.width * 0.28f
                            val spacing = size.width * 0.1f
                            drawRect(
                                color = Color.Black,
                                topLeft = Offset(spacing, 0f),
                                size = Size(barWidth, size.height)
                            )
                            drawRect(
                                color = Color.Black,
                                topLeft = Offset(size.width - barWidth - spacing, 0f),
                                size = Size(barWidth, size.height)
                            )
                        }
                    } else {
                        Icon(
                            imageVector = Icons.Default.PlayArrow,
                            contentDescription = "Start"
                        )
                    }
                    Text(
                        text = if (uiState.isRunning) "Pause" else "Start",
                        modifier = Modifier.padding(start = 8.dp),
                        fontSize = 18.sp
                    )
                }
            }
        }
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

    Box(
        modifier = modifier
            .height(16.dp)
            .clip(RoundedCornerShape(8.dp))
            .background(Color(0xFFE0E0E0))
    ) {

        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(16.dp)
        ) {
            val width = size.width
            val height = size.height
            val progressWidth = width * clampedProgress
            val cornerRadius = 8.dp.toPx()

            drawRoundRect(
                color = finalColor,
                topLeft = Offset(0f, 0f),
                size = Size(progressWidth, height),
                cornerRadius = CornerRadius(cornerRadius, cornerRadius)
            )

            val dividerColor = Color.White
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
