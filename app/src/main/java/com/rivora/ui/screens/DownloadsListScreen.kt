package com.rivora.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.rivora.data.DownloadItem
import com.rivora.theme.RivoraColor
import com.rivora.theme.RivoraType
import com.rivora.ui.components.NetworkDot
import com.rivora.ui.components.RivoraButton
import com.rivora.ui.components.RivoraButtonVariant
import com.rivora.ui.components.RivoraCard
import com.rivora.ui.components.RivoraInsetBox

/**
 * Downloads Screen (Rivora Editorial Redesign):
 * Restrained, editorial, tactile list management screen.
 * Preserves all existing parameters, callbacks, and state wiring.
 */
@Composable
fun DownloadsListScreen(
  activeItem: DownloadItem,
  finishedItem: DownloadItem,
  currentSpeedText: String,
  unitText: String,
  cellularActive: Boolean,
  onOpenItem: (DownloadItem) -> Unit,
  onOpenNetworks: () -> Unit,
  onOpenNewDownload: () -> Unit,
  onOpenSettings: () -> Unit = {},
  isWifiConnected: Boolean = true,
  isCellularConnected: Boolean = true,
  modifier: Modifier = Modifier
) {
  val progress = if (activeItem.totalBytes > 0) (activeItem.downloadedBytes.toFloat() / activeItem.totalBytes).coerceIn(0f, 1f) else 0f
  val activeNetworks = (if (isWifiConnected) 1 else 0) + (if (cellularActive && isCellularConnected) 1 else 0)
  var inlineUrlInput by remember { mutableStateOf("magnet:?xt=urn:btih:3b245504cf5f11bbdbe1201...") }

  Column(
    modifier = modifier
      .fillMaxSize()
      .background(RivoraColor.App)
  ) {
    // 1. Top Bar
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .padding(horizontal = 16.dp, vertical = 12.dp),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically
    ) {
      Text(
        text = "All downloads",
        style = RivoraType.ListTitle.copy(color = RivoraColor.TextPrimary, fontSize = 18.sp, fontWeight = FontWeight.SemiBold)
      )

      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
      ) {
        // Network Status Button
        Row(
          modifier = Modifier
            .clip(RoundedCornerShape(8.dp))
            .background(RivoraColor.Surface)
            .border(1.dp, RivoraColor.BorderDefault, RoundedCornerShape(8.dp))
            .clickable { onOpenNetworks() }
            .padding(horizontal = 10.dp, vertical = 6.dp),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
          NetworkDot(color = RivoraColor.Orange, size = 7.dp)
          Text(
            text = when (activeNetworks) { 2 -> "2 networks"; 1 -> "1 network"; else -> "Offline" },
            style = RivoraType.ButtonLabel.copy(color = RivoraColor.TextPrimary, fontSize = 11.sp)
          )
        }

        // New Download Action Button
        RivoraButton(
          text = "+ New download",
          onClick = onOpenNewDownload,
          variant = RivoraButtonVariant.AMBER,
          height = 32.dp
        )
      }
    }

    Box(modifier = Modifier.fillMaxWidth().height(1.dp).background(RivoraColor.BorderSubtle))

    // 2. Scrollable Cards
    LazyColumn(
      modifier = Modifier
        .weight(1f)
        .padding(horizontal = 16.dp, vertical = 12.dp),
      verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
      // Card 1: Add download Panel
      item {
        RivoraCard {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
          ) {
            Text(
              text = "Add download",
              style = RivoraType.headingCard.copy(color = RivoraColor.TextPrimary, fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
            )
            Text(
              text = "URL · MAGNET · .TORRENT",
              style = RivoraType.Eyebrow.copy(color = RivoraColor.TextSecondary)
            )
          }

          // Input Bar with Add button
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .height(46.dp)
              .clip(RoundedCornerShape(10.dp))
              .background(RivoraColor.SurfaceRaised)
              .border(1.dp, RivoraColor.BorderDefault, RoundedCornerShape(10.dp))
              .padding(start = 12.dp, end = 6.dp),
            verticalAlignment = Alignment.CenterVertically
          ) {
            BasicTextField(
              value = inlineUrlInput,
              onValueChange = { inlineUrlInput = it },
              singleLine = true,
              cursorBrush = SolidColor(RivoraColor.Orange),
              textStyle = TextStyle(
                fontFamily = RivoraType.Mono,
                fontSize = 12.sp,
                color = RivoraColor.TextPrimary
              ),
              modifier = Modifier.weight(1f),
              decorationBox = { innerTextField ->
                if (inlineUrlInput.isEmpty()) {
                  Text(
                    text = "magnet:?xt=... or https://...",
                    style = TextStyle(
                      fontFamily = RivoraType.Mono,
                      fontSize = 12.sp,
                      color = RivoraColor.TextMuted
                    )
                  )
                }
                innerTextField()
              }
            )

            RivoraButton(
              text = "Add",
              onClick = onOpenNewDownload,
              variant = RivoraButtonVariant.AMBER,
              height = 34.dp
            )
          }
        }
      }

      // Card 2: Queue Panel
      item {
        RivoraCard {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
          ) {
            Text(
              text = "Queue",
              style = RivoraType.headingCard.copy(color = RivoraColor.TextPrimary, fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
            )
            Text(
              text = "Downloading",
              style = RivoraType.Eyebrow.copy(color = RivoraColor.OrangeBright)
            )
          }

          // Item 1: Active File
          QueueItemRow(
            badgeText = "FILE",
            isTorrent = false,
            title = activeItem.fileName,
            percentText = "${(progress * 100).toInt()}%",
            subtitle = String.format("%.1f GB of %.1f GB · %s",
              activeItem.downloadedBytes / (1024f*1024f*1024f),
              activeItem.totalBytes / (1024f*1024f*1024f),
              if (activeNetworks > 1) "2 networks" else "1 network"
            ),
            progress = progress,
            barColor = RivoraColor.Orange,
            onClick = { onOpenItem(activeItem) }
          )

          // Item 2: Finished / Torrent
          QueueItemRow(
            badgeText = "TORRENT",
            isTorrent = true,
            title = finishedItem.fileName,
            percentText = "34%",
            subtitle = "2.0 GB of 5.8 GB · 48 peers",
            progress = 0.34f,
            barColor = RivoraColor.StreamSecondary,
            onClick = { onOpenItem(finishedItem) }
          )

          // Item 3: Queued
          QueueItemRow(
            badgeText = "FILE",
            isTorrent = false,
            title = "Footage_Final_4K.mov",
            percentText = "Queued",
            subtitle = "3.4 GB · waiting",
            progress = 0f,
            barColor = Color.Transparent,
            isQueued = true,
            onClick = {}
          )
        }
      }
    }

    // 3. Bottom Summary Bar
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .background(RivoraColor.ListGroupBar)
        .border(1.dp, RivoraColor.BorderSubtle)
        .padding(horizontal = 16.dp, vertical = 10.dp),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically
    ) {
      Text(
        text = "3 items total",
        style = RivoraType.rivoraText(RivoraType.Mono, 11f, FontWeight.Normal, 0f, 15f).copy(color = RivoraColor.TextSecondary)
      )

      RivoraButton(
        text = "View Active Download →",
        onClick = { onOpenItem(activeItem) },
        variant = RivoraButtonVariant.DARK,
        height = 30.dp
      )
    }
  }
}

@Composable
private fun QueueItemRow(
  badgeText: String,
  isTorrent: Boolean,
  title: String,
  percentText: String,
  subtitle: String,
  progress: Float,
  barColor: Color,
  isQueued: Boolean = false,
  onClick: () -> Unit
) {
  RivoraInsetBox(padding = 12.dp) {
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .clickable { onClick() },
      verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
      ) {
        Box(
          modifier = Modifier
            .clip(RoundedCornerShape(6.dp))
            .background(RivoraColor.SurfaceRaised)
            .border(1.dp, RivoraColor.BorderSubtle, RoundedCornerShape(6.dp))
            .padding(horizontal = 6.dp, vertical = 2.dp),
          contentAlignment = Alignment.Center
        ) {
          Text(
            text = badgeText,
            style = RivoraType.rivoraText(RivoraType.Mono, 9.5f, FontWeight.SemiBold, 0f, 12f).copy(
              color = if (isTorrent) RivoraColor.OrangeBright else RivoraColor.TextSecondary
            )
          )
        }

        Text(
          text = title,
          style = RivoraType.RowName.copy(
            color = if (isQueued) RivoraColor.TextSecondary else RivoraColor.TextPrimary,
            fontWeight = FontWeight.Medium
          ),
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
          modifier = Modifier.weight(1f)
        )

        Text(
          text = percentText,
          style = RivoraType.rivoraText(RivoraType.Mono, 11.5f, FontWeight.Medium, 0f, 15f).copy(
            color = if (isQueued) RivoraColor.TextMuted else RivoraColor.TextSecondary
          )
        )
      }

      Text(
        text = subtitle,
        style = RivoraType.RowSub.copy(color = RivoraColor.TextMuted),
        maxLines = 1,
        overflow = TextOverflow.Ellipsis
      )

      if (progress > 0f) {
        Box(
          modifier = Modifier
            .fillMaxWidth()
            .height(4.dp)
            .clip(RoundedCornerShape(999.dp))
            .background(RivoraColor.ProgressTrack)
        ) {
          Box(
            modifier = Modifier
              .fillMaxWidth(progress.coerceIn(0f, 1f))
              .fillMaxHeight()
              .clip(RoundedCornerShape(999.dp))
              .background(barColor)
          )
        }
      }
    }
  }
}
