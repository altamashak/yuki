package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.model.Moment
import com.example.ui.components.AppIcon
import com.example.ui.components.YukiEmptyState
import com.example.ui.components.YukiIconName
import com.example.ui.components.YukiPushedTopBar
import com.example.ui.theme.*

@Composable
fun SavedMomentsScreen(
    savedMoments: List<Moment>,
    onUnsaveMoment: (String) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler { onBack() }

    val colors = YukiThemeTokens.colors
    val typo = YukiThemeTokens.typography
    val dimens = YukiThemeTokens.dimens

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(colors.canvas)
            .navigationBarsPadding()
    ) {
        YukiPushedTopBar(
            title = "Saved Moments",
            onBack = onBack
        )

        if (savedMoments.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentAlignment = Alignment.Center
            ) {
                YukiEmptyState(
                    message = "Moments you save will appear here.",
                    icon = YukiIconName.FEED_BOOKMARK_FILLED
                )
            }
        } else {
            LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                contentPadding = PaddingValues(dimens.screenMargin),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
            ) {
                items(savedMoments, key = { it.id }) { moment ->
                    Surface(
                        shape = YukiThemeTokens.shapes.card,
                        color = colors.shell,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(8.dp)) {
                            Box {
                                AsyncImage(
                                    model = moment.imageUrl,
                                    contentDescription = null,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(130.dp)
                                        .clip(RoundedCornerShape(12.dp))
                                )
                                IconButton(
                                    onClick = { onUnsaveMoment(moment.id) },
                                    modifier = Modifier
                                        .align(Alignment.TopEnd)
                                        .padding(4.dp)
                                        .size(32.dp)
                                        .background(colors.scrim, CircleShape)
                                ) {
                                    AppIcon(
                                        name = YukiIconName.FEED_BOOKMARK_FILLED,
                                        contentDescription = "Unsave",
                                        tint = YukiWhite,
                                        size = 16.dp
                                    )
                                }
                            }
                            if (moment.caption.isNotBlank()) {
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = moment.caption,
                                    style = typo.support12,
                                    color = colors.textPrimary,
                                    maxLines = 2
                                )
                            }
                            Text(
                                text = moment.userName,
                                style = typo.meta11,
                                color = colors.textSecondary
                            )
                        }
                    }
                }
            }
        }
    }
}
