package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.ui.theme.YukiTextPrimary
import com.example.ui.theme.YukiWhite
import kotlin.math.abs

@Composable
fun QrCodeCanvas(
    payload: String,
    modifier: Modifier = Modifier,
    moduleColor: Color = YukiTextPrimary,
    backgroundColor: Color = YukiWhite
) {
    Box(
        modifier = modifier
            .aspectRatio(1f)
            .background(backgroundColor, RoundedCornerShape(16.dp))
            .padding(16.dp)
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val canvasSize = size.minDimension
            val matrixSize = 25 // Standard 25x25 QR matrix
            val moduleSize = canvasSize / matrixSize

            // Helper to draw position detection pattern (7x7) at (top, left)
            fun drawFinder(startX: Int, startY: Int) {
                // Outer 7x7
                drawRoundRect(
                    color = moduleColor,
                    topLeft = Offset(startX * moduleSize, startY * moduleSize),
                    size = Size(7 * moduleSize, 7 * moduleSize),
                    cornerRadius = CornerRadius(moduleSize * 1.5f, moduleSize * 1.5f)
                )
                // Middle 5x5 white
                drawRoundRect(
                    color = backgroundColor,
                    topLeft = Offset((startX + 1) * moduleSize, (startY + 1) * moduleSize),
                    size = Size(5 * moduleSize, 5 * moduleSize),
                    cornerRadius = CornerRadius(moduleSize, moduleSize)
                )
                // Center 3x3
                drawRoundRect(
                    color = moduleColor,
                    topLeft = Offset((startX + 2) * moduleSize, (startY + 2) * moduleSize),
                    size = Size(3 * moduleSize, 3 * moduleSize),
                    cornerRadius = CornerRadius(moduleSize * 0.8f, moduleSize * 0.8f)
                )
            }

            // Draw three finder patterns
            drawFinder(0, 0)
            drawFinder(matrixSize - 7, 0)
            drawFinder(0, matrixSize - 7)

            // Fill deterministic pseudo-random QR modules based on payload hash
            val seed = payload.hashCode().toLong()
            for (row in 0 until matrixSize) {
                for (col in 0 until matrixSize) {
                    // Skip finder areas + separator (8x8 corners)
                    val inTopLeft = row < 8 && col < 8
                    val inTopRight = row < 8 && col >= matrixSize - 8
                    val inBottomLeft = row >= matrixSize - 8 && col < 8
                    if (inTopLeft || inTopRight || inBottomLeft) continue

                    // Timing patterns
                    if (row == 6 || col == 6) {
                        if ((row + col) % 2 == 0) {
                            drawRect(
                                color = moduleColor,
                                topLeft = Offset(col * moduleSize, row * moduleSize),
                                size = Size(moduleSize * 0.92f, moduleSize * 0.92f)
                            )
                        }
                        continue
                    }

                    // Hash bit simulation
                    val cellHash = abs((seed xor (row.toLong() * 31L + col.toLong() * 17L)).hashCode())
                    if (cellHash % 3 != 0) {
                        drawRoundRect(
                            color = moduleColor,
                            topLeft = Offset(col * moduleSize, row * moduleSize),
                            size = Size(moduleSize * 0.92f, moduleSize * 0.92f),
                            cornerRadius = CornerRadius(moduleSize * 0.2f, moduleSize * 0.2f)
                        )
                    }
                }
            }
        }
    }
}
