package com.example.game.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Pets
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Water
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import coil.compose.SubcomposeAsyncImage
import coil.request.ImageRequest
import com.example.game.net.DailyNatureCard
import com.example.game.net.OnlineSpeciesInfo
import com.example.ui.theme.LagoonTeal
import com.example.ui.theme.LeafEmerald

@Composable
fun OnlineSpeciesAvatar(
    speciesId: String,
    isFish: Boolean,
    fallbackColor: Color,
    onlineSpecies: Map<String, OnlineSpeciesInfo>,
    onRequestInfo: (String) -> Unit,
    size: Dp = 54.dp,
    modifier: Modifier = Modifier
) {
    LaunchedEffect(speciesId) {
        onRequestInfo(speciesId)
    }
    val info = onlineSpecies[speciesId]
    val url = info?.imageUrl
    val shape = RoundedCornerShape(14.dp)

    Box(
        modifier = modifier
            .size(size)
            .clip(shape)
            .background(
                Brush.linearGradient(
                    listOf(fallbackColor.copy(alpha = 0.85f), fallbackColor.copy(alpha = 0.42f))
                )
            )
            .border(1.5.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.35f), shape),
        contentAlignment = Alignment.Center
    ) {
        if (!url.isNullOrBlank()) {
            SubcomposeAsyncImage(
                model = ImageRequest.Builder(LocalContext.current)
                    .data(url)
                    .crossfade(true)
                    .build(),
                contentDescription = info.scientificName.ifBlank { speciesId },
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
                loading = {
                    Icon(
                        imageVector = if (isFish) Icons.Rounded.Water else Icons.Rounded.Pets,
                        contentDescription = null,
                        tint = Color.White.copy(alpha = 0.85f),
                        modifier = Modifier.size(size * 0.45f)
                    )
                },
                error = {
                    Icon(
                        imageVector = if (isFish) Icons.Rounded.Water else Icons.Rounded.Pets,
                        contentDescription = null,
                        tint = Color.White.copy(alpha = 0.85f),
                        modifier = Modifier.size(size * 0.45f)
                    )
                }
            )
        } else {
            Icon(
                imageVector = if (isFish) Icons.Rounded.Water else Icons.Rounded.Pets,
                contentDescription = null,
                tint = Color.White.copy(alpha = 0.9f),
                modifier = Modifier.size(size * 0.46f)
            )
        }
    }
}

@Composable
fun OnlineSpeciesFactCard(
    speciesId: String,
    displayTitle: String,
    isFish: Boolean,
    fallbackColor: Color,
    onlineSpecies: Map<String, OnlineSpeciesInfo>,
    onRequestInfo: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    LaunchedEffect(speciesId) {
        onRequestInfo(speciesId)
    }
    val info = onlineSpecies[speciesId]

    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.65f),
        modifier = modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(10.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            OnlineSpeciesAvatar(
                speciesId = speciesId,
                isFish = isFish,
                fallbackColor = fallbackColor,
                onlineSpecies = onlineSpecies,
                onRequestInfo = onRequestInfo,
                size = 64.dp
            )
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = displayTitle,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = (if (isFish) LagoonTeal else LeafEmerald).copy(alpha = 0.18f)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                            horizontalArrangement = Arrangement.spacedBy(3.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                Icons.Rounded.Public,
                                contentDescription = null,
                                tint = if (isFish) LagoonTeal else LeafEmerald,
                                modifier = Modifier.size(11.dp)
                            )
                            Text(
                                text = info?.sourceLabel ?: "Ansiklopedi",
                                style = MaterialTheme.typography.labelSmall,
                                color = if (isFish) LagoonTeal else LeafEmerald,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }
                if (!info?.scientificName.isNullOrBlank()) {
                    val obs = info?.observationsCount ?: 0
                    val obsLabel = if (obs >= 1000) " • ${obs / 1000}k doğa gözlemi" else if (obs > 0) " • $obs gözlem" else ""
                    Text(
                        text = info!!.scientificName + obsLabel,
                        style = MaterialTheme.typography.labelSmall,
                        fontStyle = FontStyle.Italic,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Text(
                    text = info?.summaryTr?.takeIf { it.isNotBlank() }
                        ?: if (info?.isLoading == true) "İnternetten tür bilgisi ve gerçek fotoğraf yükleniyor..." else "Gerçek dünya biyoloji kartı hazır.",
                    style = MaterialTheme.typography.bodySmall,
                    maxLines = 3,
                    overflow = TextOverflow.Ellipsis,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
        val gallery = info?.galleryUrls.orEmpty()
        if (gallery.size > 1) {
            androidx.compose.foundation.layout.Spacer(Modifier.size(4.dp))
            Row(
                modifier = Modifier.padding(start = 10.dp, end = 10.dp, bottom = 10.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                gallery.take(4).forEach { thumbUrl ->
                    SubcomposeAsyncImage(
                        model = ImageRequest.Builder(LocalContext.current)
                            .data(thumbUrl)
                            .crossfade(true)
                            .build(),
                        contentDescription = displayTitle,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .size(48.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .border(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.25f), RoundedCornerShape(10.dp))
                    )
                }
            }
        }
    }
}

@Composable
fun DailyNatureBannerCard(
    card: DailyNatureCard?,
    onRefresh: () -> Unit,
    modifier: Modifier = Modifier
) {
    if (card == null) return
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.72f),
        modifier = modifier
            .fillMaxWidth()
            .border(1.dp, LagoonTeal.copy(alpha = 0.32f), RoundedCornerShape(16.dp))
    ) {
        Row(
            modifier = Modifier.padding(10.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(72.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(LagoonTeal.copy(alpha = 0.25f)),
                contentAlignment = Alignment.Center
            ) {
                if (!card.imageUrl.isNullOrBlank()) {
                    SubcomposeAsyncImage(
                        model = ImageRequest.Builder(LocalContext.current)
                            .data(card.imageUrl)
                            .crossfade(true)
                            .build(),
                        contentDescription = card.title,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                } else {
                    Icon(Icons.Rounded.Public, contentDescription = null, tint = LagoonTeal, modifier = Modifier.size(32.dp))
                }
            }
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Canlı Doğa Ansiklopedisi • ${card.title}",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = LagoonTeal,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    IconButton(
                        onClick = onRefresh,
                        modifier = Modifier.size(28.dp)
                    ) {
                        Icon(
                            Icons.Rounded.Refresh,
                            contentDescription = "İnternet Kartını Yenile",
                            tint = LagoonTeal,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
                Text(
                    text = card.extract,
                    style = MaterialTheme.typography.bodySmall,
                    maxLines = 3,
                    overflow = TextOverflow.Ellipsis,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}
