package com.example.ui.screens

import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.ui.components.*
import com.example.ui.theme.*

@Composable
fun NewCommunityScreen(
    onCreateCommunity: (name: String, description: String) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler { onBack() }

    val context = LocalContext.current
    val colors = YukiThemeTokens.colors
    val typo = YukiThemeTokens.typography
    val dimens = YukiThemeTokens.dimens

    var name by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(colors.groupedBackground)
            .navigationBarsPadding()
    ) {
        YukiPushedTopBar(
            title = "New Community",
            onBack = onBack
        )

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .widthIn(max = 600.dp)
                .align(Alignment.CenterHorizontally)
                .padding(dimens.screenMargin),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Surface(
                shape = YukiThemeTokens.shapes.card,
                color = colors.cyanTint8,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                            .background(colors.cyanTint12),
                        contentAlignment = Alignment.Center
                    ) {
                        AppIcon(
                            name = YukiIconName.GROUPS,
                            contentDescription = null,
                            tint = colors.primary,
                            size = 26.dp
                        )
                    }
                    Spacer(modifier = Modifier.width(14.dp))
                    Column {
                        Text(
                            text = "Connect Multiple Groups",
                            style = typo.body16.copy(fontWeight = FontWeight.SemiBold),
                            color = colors.textPrimary
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "Bring related topic groups together with shared announcement channels.",
                            style = typo.support12,
                            color = colors.textSecondary
                        )
                    }
                }
            }

            Surface(
                shape = YukiThemeTokens.shapes.card,
                color = colors.surface,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text("Community Name", style = typo.body14, color = colors.textSecondary)
                    YukiTextField(
                        value = name,
                        onValueChange = { if (it.length <= 50) name = it },
                        placeholder = "Enter community name"
                    )

                    Text("Description", style = typo.body14, color = colors.textSecondary)
                    YukiTextField(
                        value = description,
                        onValueChange = { if (it.length <= 300) description = it },
                        placeholder = "Describe the purpose of this community",
                        singleLine = false,
                        maxLines = 5,
                        minHeight = 110.dp,
                        showClearButton = false
                    )
                }
            }

            Spacer(modifier = Modifier.weight(1f))

            YukiPrimaryButton(
                text = "Create Community",
                enabled = name.isNotBlank(),
                onClick = {
                    val trimmed = name.trim()
                    onCreateCommunity(trimmed, description.trim())
                    Toast.makeText(context, "Community \"$trimmed\" created", Toast.LENGTH_SHORT).show()
                },
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}
