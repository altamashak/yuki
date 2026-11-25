package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.components.AppIcon
import com.example.ui.components.YukiIconName
import com.example.ui.theme.*

/**
 * App Lock Screen — 72dp circular Shell number keys, cyan PIN dots, YukiThemeTokens.
 */
@Composable
fun AppLockScreen(
    correctPin: String = "1234",
    onUnlocked: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = YukiThemeTokens.colors
    val typo = YukiThemeTokens.typography
    val targetLength = correctPin.length.coerceIn(4, 6)

    var enteredPin by remember { mutableStateOf("") }
    var isError by remember { mutableStateOf(false) }

    fun handleDigit(digit: String) {
        if (enteredPin.length < targetLength) {
            val newPin = enteredPin + digit
            enteredPin = newPin
            isError = false
            if (newPin.length == targetLength) {
                if (newPin == correctPin) {
                    onUnlocked()
                } else {
                    isError = true
                    enteredPin = ""
                }
            }
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(colors.canvas)
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.padding(top = 40.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(64.dp)
                    .clip(CircleShape)
                    .background(colors.cyanTint12),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "雪",
                    color = colors.primary,
                    fontSize = 30.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            Text(
                text = "YUKI Lock",
                style = typo.title20,
                color = colors.textPrimary
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = if (isError) "Incorrect PIN. Try again." else "Enter $targetLength-digit PIN",
                style = typo.body14,
                color = if (isError) colors.pink else colors.textSecondary
            )

            Spacer(modifier = Modifier.height(28.dp))

            // Cyan PIN Dots
            Row(
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                repeat(targetLength) { idx ->
                    val isFilled = idx < enteredPin.length
                    Box(
                        modifier = Modifier
                            .size(14.dp)
                            .clip(CircleShape)
                            .background(
                                if (isFilled) colors.primary else colors.divider
                            )
                    )
                }
            }
        }

        // Keypad (72dp circular Shell keys)
        Column(
            modifier = Modifier
                .widthIn(max = 320.dp)
                .fillMaxWidth()
                .padding(bottom = 20.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            val rows = listOf(
                listOf("1", "2", "3"),
                listOf("4", "5", "6"),
                listOf("7", "8", "9")
            )

            rows.forEach { row ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    row.forEach { digit ->
                        KeypadButton(text = digit, onClick = { handleDigit(digit) })
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = onUnlocked,
                    modifier = Modifier.size(72.dp)
                ) {
                    AppIcon(
                        name = YukiIconName.SHIELD_CHECK,
                        contentDescription = "Biometric Unlock",
                        tint = colors.primary,
                        size = 32.dp
                    )
                }

                KeypadButton(text = "0", onClick = { handleDigit("0") })

                IconButton(
                    onClick = {
                        if (enteredPin.isNotEmpty()) {
                            enteredPin = enteredPin.dropLast(1)
                        }
                    },
                    modifier = Modifier.size(72.dp)
                ) {
                    AppIcon(
                        name = YukiIconName.CLEAR_X_CIRCLE,
                        contentDescription = "Backspace",
                        tint = colors.textSecondary,
                        size = 26.dp
                    )
                }
            }
        }
    }
}

@Composable
fun KeypadButton(
    text: String,
    onClick: () -> Unit
) {
    val colors = YukiThemeTokens.colors
    val typo = YukiThemeTokens.typography

    Box(
        modifier = Modifier
            .size(72.dp)
            .clip(CircleShape)
            .background(colors.shell)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            style = typo.title20,
            color = colors.textPrimary
        )
    }
}
