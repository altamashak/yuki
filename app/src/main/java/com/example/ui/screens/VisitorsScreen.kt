package com.example.ui.screens

import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import com.example.model.ProfileVisitor
import com.example.ui.components.*
import com.example.ui.theme.*

/**
 * S-PR9 — Visitors Screen
 * Header hero card (160dp, white->CyanTint8 gradient) with up to 3 overlapping 56dp visitor avatars,
 * cyan-highlighted summary count, "Appear in Visitors" YukiSwitch, and real visitor rows (no purchase button).
 */
@Composable
fun VisitorsScreen(
    visitors: List<ProfileVisitor>,
    appearInVisitors: Boolean,
    onToggleAppearInVisitors: (Boolean) -> Unit,
    onOpenProfile: (String) -> Unit,
    onBack: () -> Unit,
    currentUserName: String = "",
    modifier: Modifier = Modifier
) {
    BackHandler { onBack() }
    val context = LocalContext.current
    val colors = YukiThemeTokens.colors
    val typo = YukiThemeTokens.typography
    val dimens = YukiThemeTokens.dimens

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(colors.groupedBackground)
            .navigationBarsPadding()
    ) {
        YukiPushedTopBar(
            title = "Visitors",
            onBack = onBack
        )

        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .widthIn(max = 600.dp)
                .align(Alignment.CenterHorizontally)
                .fillMaxWidth(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Hero Card (160dp)
            item(key = "visitors_hero") {
                Surface(
                    shape = YukiThemeTokens.shapes.card,
                    color = colors.surface,
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 160.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                Brush.verticalGradient(
                                    colors = listOf(colors.surface, colors.cyanTint8)
                                )
                            )
                            .padding(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Text(
                            text = if (currentUserName.isNotBlank()) "Hi, $currentUserName" else "Profile Visitors",
                            style = typo.heading17,
                            color = colors.textPrimary
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        if (appearInVisitors && visitors.isNotEmpty()) {
                            // Up to 3 overlapping 56dp avatars
                            Row(
                                horizontalArrangement = Arrangement.spacedBy((-14).dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                visitors.take(3).forEach { visitor ->
                                    Box(
                                        modifier = Modifier
                                            .size(56.dp)
                                            .clip(CircleShape)
                                            .border(2.dp, colors.surface, CircleShape)
                                    ) {
                                        YukiAvatar(
                                            imageUrl = visitor.avatarUrl,
                                            name = visitor.name,
                                            size = 56.dp
                                        )
                                    }
                                }
                            }
                            Spacer(modifier = Modifier.height(12.dp))
                        }

                        val summary = if (!appearInVisitors) {
                            buildAnnotatedString {
                                append("Visitor tracking is currently off.")
                            }
                        } else {
                            buildAnnotatedString {
                                append("You have ")
                                withStyle(SpanStyle(color = colors.primary, fontWeight = FontWeight.Bold)) {
                                    append("${visitors.size}")
                                }
                                append(if (visitors.size == 1) " visitor" else " visitors")
                            }
                        }

                        Text(
                            text = summary,
                            style = typo.body14,
                            color = colors.textSecondary
                        )
                    }
                }
            }

            // Reciprocal Privacy Switch
            item(key = "appear_switch") {
                YukiSettingsGroup {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = dimens.screenMargin, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Appear in Visitors",
                                style = typo.body16,
                                color = colors.textPrimary
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = "When off, your visits are hidden and your list is paused.",
                                style = typo.support12,
                                color = colors.textSecondary
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        YukiSwitch(
                            checked = appearInVisitors,
                            onCheckedChange = {
                                onToggleAppearInVisitors(it)
                                Toast.makeText(
                                    context,
                                    if (it) "Visitors tracking enabled" else "Visitors tracking disabled",
                                    Toast.LENGTH_SHORT
                                ).show()
                            }
                        )
                    }
                }
            }

            if (!appearInVisitors) {
                item {
                    YukiEmptyState(
                        message = "Visitors list is hidden while 'Appear in Visitors' is turned off.",
                        icon = YukiIconName.VISIBILITY_OUTLINE
                    )
                }
            } else if (visitors.isEmpty()) {
                item {
                    YukiEmptyState(
                        message = "No visitors yet",
                        icon = YukiIconName.VISIBILITY_OUTLINE
                    )
                }
            } else {
                item {
                    YukiSettingsGroup {
                        visitors.forEachIndexed { idx, visitor ->
                            YukiListRow(
                                title = visitor.name,
                                subtitle = "Visited ${visitor.timeAgo}",
                                leading = {
                                    YukiAvatar(
                                        imageUrl = visitor.avatarUrl,
                                        name = visitor.name,
                                        size = 48.dp
                                    )
                                },
                                showDivider = idx < visitors.lastIndex,
                                onClick = { onOpenProfile(visitor.visitorId) }
                            )
                        }
                    }
                }
            }
        }
    }
}
