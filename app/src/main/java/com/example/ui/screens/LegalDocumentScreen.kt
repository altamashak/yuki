package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.LegalDocument
import com.example.ui.components.AppIcon
import com.example.ui.components.YukiIconName
import com.example.ui.components.YukiPushedTopBar
import com.example.ui.theme.*

@Composable
fun LegalDocumentScreen(
    document: LegalDocument,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler { onBack() }
    val colors = YukiThemeTokens.colors
    val typo = YukiThemeTokens.typography
    val dimens = YukiThemeTokens.dimens

    var isTocExpanded by remember { mutableStateOf(false) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(colors.canvas)
            .navigationBarsPadding()
    ) {
        YukiPushedTopBar(title = document.title, onBack = onBack)
        HorizontalDivider(thickness = 0.5.dp, color = colors.divider)

        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .widthIn(max = 600.dp)
                .align(Alignment.CenterHorizontally)
                .fillMaxWidth(),
            contentPadding = PaddingValues(horizontal = dimens.screenMargin, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                Surface(
                    shape = YukiThemeTokens.shapes.card,
                    color = colors.cyanTint8,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = document.title,
                            style = typo.title20,
                            color = colors.textPrimary
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("Version ${document.version}", style = typo.support12, color = colors.textSecondary)
                            Text("Effective: ${document.effectiveDate}", style = typo.support12, color = colors.textSecondary)
                        }
                    }
                }
            }

            item {
                Surface(
                    shape = YukiThemeTokens.shapes.card,
                    color = colors.shell,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { isTocExpanded = !isTocExpanded }
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("Table of Contents", style = typo.body14.copy(fontWeight = FontWeight.SemiBold), color = colors.textPrimary)
                            AppIcon(
                                name = YukiIconName.CHEVRON_DOWN,
                                contentDescription = null,
                                tint = colors.textSecondary,
                                size = 18.dp,
                                modifier = Modifier.rotate(if (isTocExpanded) 180f else 0f)
                            )
                        }

                        if (isTocExpanded) {
                            Spacer(modifier = Modifier.height(8.dp))
                            document.sections.forEach { sec ->
                                Text(
                                    text = sec.title,
                                    style = typo.support12,
                                    color = colors.primary,
                                    modifier = Modifier.padding(vertical = 3.dp)
                                )
                            }
                        }
                    }
                }
            }

            items(document.sections, key = { it.id }) { section ->
                Column(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = section.title,
                        style = typo.heading17,
                        color = colors.textPrimary
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = section.content,
                        style = typo.body14,
                        color = colors.textPrimary
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    HorizontalDivider(thickness = 0.5.dp, color = colors.divider)
                }
            }

            item {
                Surface(
                    shape = YukiThemeTokens.shapes.card,
                    color = colors.cyanTint8,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = "Questions or Concerns?",
                            style = typo.body14.copy(fontWeight = FontWeight.SemiBold),
                            color = if (colors.isDark) colors.primary else colors.primaryPressed
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Inquiries regarding legal notices or data rights may be submitted to legal@yuki.app.",
                            style = typo.support12,
                            color = colors.textSecondary
                        )
                    }
                }
                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }
}
