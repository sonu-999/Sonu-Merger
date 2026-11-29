package com.rivora.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.rivora.R
import com.rivora.data.DownloadItem
import com.rivora.data.DownloadStatus
import com.rivora.theme.RivoraColor
import com.rivora.theme.RivoraType
import com.rivora.ui.components.NetworkDot
import com.rivora.util.ByteFormatter
import com.rivora.ui.components.RivoraCard

/**
 * Downloads Screen (Rivora Editorial Redesign):
 * Restrained, editorial, tactile download manager.
 * Preserves all existing parameters, callbacks, and state wiring.
 */
@Composable
fun QueueScreen(
  activeItem: DownloadItem?,
  queue: List<DownloadItem>,
  finished: List<DownloadItem>,
  currentSpeedText: String,
  unitText: String,
  cellularActive: Boolean,
  isPaused: Boolean = false,
  etaText: String = "",
  onOpenDetail: (DownloadItem) -> Unit,
  onNavigateToAdd: () -> Unit,
  onOpenNetworks: () -> Unit,
  onOpenSettings: () -> Unit = {},
  modifier: Modifier = Modifier,
  onTogglePause: () -> Unit = {},
  onCancelActive: () -> Unit = {},
  onStartQueued: (String) -> Unit = {},
  onRemoveQueued: (String) -> Unit = {},
  onOpenFile: (DownloadItem) -> Unit = {},
  onDeleteFinished: (DownloadItem) -> Unit = {},
  wifiActive: Boolean = true,
  isWifiConnected: Boolean = false,
  isCellularConnected: Boolean = true
) {
  var showCancelConfirm by remember { mutableStateOf(false) }
  val activeCount = if (activeItem != null && (activeItem.status == DownloadStatus.ACTIVE || activeItem.status == DownloadStatus.PAUSED)) 1 else 0
  val queueCount = queue.size
  val activeNetworks = (if (wifiActive && isWifiConnected) 1 else 0) + (if (cellularActive && isCellularConnected) 1 else 0)

  Box(
    modifier = modifier
      .fillMaxSize()
      .background(RivoraColor.App)
  ) {
    Column(
      modifier = Modifier.fillMaxSize()
    ) {
      // 1. Top Bar: Brand & Network Status
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .padding(horizontal = 16.dp, vertical = 14.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
      ) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
          Image(
            painter = painterResource(id = R.drawable.sonu_merger_logo),
            contentDescription = "Sonu Merger Logo",
            modifier = Modifier
              .size(24.dp)
              .clip(RoundedCornerShape(6.dp))
          )
          Text(
            text = "Sonu Merger",
            style = RivoraType.headingScreen.copy(
              color = RivoraColor.TextPrimary,
              fontSize = 18.sp,
              fontWeight = FontWeight.SemiBold
            )
          )
        }

        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
          // Network Status Pill
          Row(
            modifier = Modifier
              .clip(RoundedCornerShape(8.dp))
              .background(RivoraColor.Surface)
              .border(1.dp, RivoraColor.BorderDefault, RoundedCornerShape(8.dp))
              .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onOpenNetworks
              )
              .padding(horizontal = 10.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
          ) {
            NetworkDot(
              color = if (isWifiConnected) RivoraColor.Orange else if (isCellularConnected) RivoraColor.StreamSecondary else RivoraColor.TextDisabled,
              size = 7.dp
            )
            Text(
              text = when (activeNetworks) {
                2 -> "2 networks"
                1 -> "1 network"
                else -> "Offline"
              },
              style = RivoraType.ButtonLabel.copy(color = RivoraColor.TextPrimary, fontSize = 11.sp)
            )
          }

          // Settings Button
          Box(
            modifier = Modifier
              .size(32.dp)
              .clip(RoundedCornerShape(8.dp))
              .background(RivoraColor.Surface)
              .border(1.dp, RivoraColor.BorderDefault, RoundedCornerShape(8.dp))
              .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onOpenSettings
              ),
            contentAlignment = Alignment.Center
          ) {
            Icon(
              imageVector = Icons.Rounded.Settings,
              contentDescription = "Settings",
              tint = RivoraColor.TextSecondary,
              modifier = Modifier.size(15.dp)
            )
          }
        }
      }

      // 2. Queue Content List
      LazyColumn(
        modifier = Modifier
          .weight(1f)
          .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
      ) {
        // Section Header: Downloads
        item {
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .padding(top = 4.dp, bottom = 4.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
          ) {
            Text(
              text = "Downloads",
              style = RivoraType.headingScreen.copy(color = RivoraColor.TextPrimary, fontSize = 20.sp, fontWeight = FontWeight.SemiBold)
            )
            if (activeCount > 0 || queueCount > 0) {
              Text(
                text = when {
                  activeCount > 0 && isPaused -> "Paused"
                  activeCount > 0 -> "Downloading"
                  queueCount > 0 -> "Queued"
                  else -> ""
                },
                style = RivoraType.rivoraText(RivoraType.Mono, 11f, FontWeight.Medium, 0.5f, 14f).copy(
                  color = when {
                    activeCount > 0 && isPaused -> RivoraColor.Orange
                    activeCount > 0 -> RivoraColor.OrangeBright
                    else -> RivoraColor.TextSecondary
                  }
                )
              )
            }
          }
        }

        // Active Download Card
        if (activeItem != null && (activeItem.status == DownloadStatus.ACTIVE || activeItem.status == DownloadStatus.PAUSED)) {
          val progress = if (activeItem.totalBytes > 0) {
            (activeItem.downloadedBytes.toFloat() / activeItem.totalBytes).coerceIn(0f, 1f)
          } else 0f

          item {
            RivoraCard(
              modifier = Modifier
                .fillMaxWidth()
                .clickable { onOpenDetail(activeItem) }
            ) {
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
              ) {
                Row(
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.spacedBy(8.dp),
                  modifier = Modifier.weight(1f)
                ) {
                  Box(
                    modifier = Modifier
                      .clip(RoundedCornerShape(6.dp))
                      .background(RivoraColor.SurfaceRaised)
                      .border(1.dp, RivoraColor.OutlineSoft, RoundedCornerShape(6.dp))
                      .padding(horizontal = 6.dp, vertical = 2.dp)
                  ) {
                    Text(
                      text = activeItem.fileExtension.ifBlank { "FILE" },
                      style = RivoraType.rivoraText(RivoraType.Mono, 10f, FontWeight.SemiBold, 0f, 12f)
                        .copy(color = RivoraColor.OrangeBright)
                    )
                  }
                  Text(
                    text = activeItem.fileName,
                    style = RivoraType.RowName.copy(
                      color = RivoraColor.TextPrimary,
                      fontWeight = FontWeight.Medium
                    ),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                  )
                }
                Spacer(modifier = Modifier.width(8.dp))
                Row(
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                  // Percentage Badge in Monospace
                  Box(
                    modifier = Modifier
                      .clip(RoundedCornerShape(6.dp))
                      .background(RivoraColor.SurfaceRaised)
                      .border(1.dp, RivoraColor.BorderSubtle, RoundedCornerShape(6.dp))
                      .padding(horizontal = 7.dp, vertical = 3.dp),
                    contentAlignment = Alignment.Center
                  ) {
                    Text(
                      text = "${(progress * 100).toInt()}%",
                      style = RivoraType.rivoraText(RivoraType.Mono, 11.5f, FontWeight.Medium, 0f, 15f)
                        .copy(color = RivoraColor.OrangeBright)
                    )
                  }

                  // Pause / Resume Button
                  Box(
                    modifier = Modifier
                      .size(28.dp)
                      .clip(CircleShape)
                      .background(RivoraColor.SurfaceRaised)
                      .border(1.dp, RivoraColor.BorderSubtle, CircleShape)
                      .clickable { onTogglePause() },
                    contentAlignment = Alignment.Center
                  ) {
                    Icon(
                      imageVector = if (isPaused) Icons.Rounded.PlayArrow else Icons.Rounded.Pause,
                      contentDescription = if (isPaused) "Resume" else "Pause",
                      tint = RivoraColor.TextPrimary,
                      modifier = Modifier.size(15.dp)
                    )
                  }

                  // Cancel Button
                  Box(
                    modifier = Modifier
                      .size(28.dp)
                      .clip(CircleShape)
                      .background(RivoraColor.SurfaceRaised)
                      .border(1.dp, RivoraColor.BorderSubtle, CircleShape)
                      .clickable { showCancelConfirm = true },
                    contentAlignment = Alignment.Center
                  ) {
                    Icon(
                      imageVector = Icons.Rounded.Close,
                      contentDescription = "Cancel",
                      tint = RivoraColor.TextSecondary,
                      modifier = Modifier.size(14.dp)
                    )
                  }
                }
              }

              // Telemetry & Size Row
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
              ) {
                val progressText = if (activeItem.totalBytes > 0) {
                  ByteFormatter.formatProgress(activeItem.downloadedBytes, activeItem.totalBytes)
                } else {
                  ByteFormatter.formatBytes(activeItem.downloadedBytes)
                }
                val etaInfo = if (!isPaused && etaText.isNotBlank() && etaText != "Calculating...") {
                  etaText
                } else {
                  when (activeNetworks) {
                    2 -> "2 networks"
                    1 -> "1 network"
                    else -> "Offline"
                  }
                }
                val sizeText = "$progressText · $etaInfo"

                Text(
                  text = sizeText,
                  style = RivoraType.MetaLine.copy(color = RivoraColor.TextSecondary),
                  modifier = Modifier.weight(1f, fill = false),
                  maxLines = 1,
                  overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                  text = if (isPaused) "Paused" else "$currentSpeedText $unitText",
                  style = RivoraType.rivoraText(RivoraType.Mono, 11.5f, FontWeight.SemiBold, 0f, 15f)
                    .copy(color = RivoraColor.Orange),
                  softWrap = false,
                  maxLines = 1
                )
              }

              // Slim Solid Progress Bar
              Box(
                modifier = Modifier
                  .fillMaxWidth()
                  .height(5.dp)
                  .clip(RoundedCornerShape(999.dp))
                  .background(RivoraColor.ProgressTrack)
              ) {
                Box(
                  modifier = Modifier
                    .fillMaxWidth(progress.coerceIn(0f, 1f))
                    .fillMaxHeight()
                    .background(if (isPaused) RivoraColor.TextMuted else RivoraColor.Orange)
                )
              }
            }
          }
        }

        // Queued Items
        items(queue) { item ->
          RivoraCard(modifier = Modifier.fillMaxWidth()) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically
            ) {
              Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.weight(1f)
              ) {
                Box(
                  modifier = Modifier
                    .clip(RoundedCornerShape(6.dp))
                    .background(RivoraColor.SurfaceRaised)
                    .border(1.dp, RivoraColor.BorderSubtle, RoundedCornerShape(6.dp))
                    .padding(horizontal = 6.dp, vertical = 2.dp)
                ) {
                  Text(
                    text = item.fileExtension.ifBlank { "FILE" },
                    style = RivoraType.rivoraText(RivoraType.Mono, 10f, FontWeight.SemiBold, 0f, 12f)
                      .copy(color = RivoraColor.TextMuted)
                  )
                }
                Text(
                  text = item.fileName,
                  style = RivoraType.RowName.copy(
                    color = RivoraColor.TextSecondary,
                    fontWeight = FontWeight.Medium
                  ),
                  maxLines = 1,
                  overflow = TextOverflow.Ellipsis
                )
              }
              Spacer(modifier = Modifier.width(8.dp))
              Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
              ) {
                Box(
                  modifier = Modifier
                    .clip(RoundedCornerShape(6.dp))
                    .background(RivoraColor.SurfaceRaised)
                    .border(1.dp, RivoraColor.BorderDefault, RoundedCornerShape(6.dp))
                    .clickable { onStartQueued(item.id) }
                    .padding(horizontal = 8.dp, vertical = 4.dp),
                  contentAlignment = Alignment.Center
                ) {
                  Text(
                    text = "Start",
                    style = RivoraType.rivoraText(RivoraType.Sans, 11f, FontWeight.Medium, 0f, 14f)
                      .copy(color = RivoraColor.TextPrimary)
                  )
                }
                Box(
                  modifier = Modifier
                    .size(28.dp)
                    .clip(CircleShape)
                    .background(RivoraColor.SurfaceRaised)
                    .border(1.dp, RivoraColor.BorderSubtle, CircleShape)
                    .clickable { onRemoveQueued(item.id) },
                  contentAlignment = Alignment.Center
                ) {
                  Icon(
                    imageVector = Icons.Rounded.Close,
                    contentDescription = "Remove",
                    tint = RivoraColor.TextSecondary,
                    modifier = Modifier.size(13.dp)
                  )
                }
              }
            }

            val sizeFormatted = if (item.totalBytes > 0) {
              ByteFormatter.formatBytes(item.totalBytes)
            } else {
              "Stream"
            }

            Text(
              text = "$sizeFormatted · Queued",
              style = RivoraType.MetaLine.copy(color = RivoraColor.TextMuted)
            )

            Box(
              modifier = Modifier
                .fillMaxWidth()
                .height(5.dp)
                .clip(RoundedCornerShape(999.dp))
                .background(RivoraColor.ProgressTrack)
            )
          }
        }

        // Completed Items
        items(finished) { item ->
          RivoraCard(
            modifier = Modifier
              .fillMaxWidth()
              .clickable { onOpenFile(item) }
          ) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically
            ) {
              Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.weight(1f)
              ) {
                Box(
                  modifier = Modifier
                    .clip(RoundedCornerShape(6.dp))
                    .background(RivoraColor.SurfaceRaised)
                    .border(1.dp, RivoraColor.BorderSubtle, RoundedCornerShape(6.dp))
                    .padding(horizontal = 6.dp, vertical = 2.dp)
                ) {
                  Text(
                    text = item.fileExtension.ifBlank { "DONE" },
                    style = RivoraType.rivoraText(RivoraType.Mono, 10f, FontWeight.SemiBold, 0f, 12f)
                      .copy(color = RivoraColor.TextPrimary)
                  )
                }
                Text(
                  text = item.fileName,
                  style = RivoraType.RowName.copy(
                    color = RivoraColor.TextPrimary,
                    fontWeight = FontWeight.Medium
                  ),
                  maxLines = 1,
                  overflow = TextOverflow.Ellipsis
                )
              }
              Spacer(modifier = Modifier.width(8.dp))
              Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
              ) {
                Box(
                  modifier = Modifier
                    .clip(RoundedCornerShape(6.dp))
                    .background(RivoraColor.SurfaceRaised)
                    .border(1.dp, RivoraColor.BorderDefault, RoundedCornerShape(6.dp))
                    .clickable { onOpenFile(item) }
                    .padding(horizontal = 8.dp, vertical = 4.dp),
                  contentAlignment = Alignment.Center
                ) {
                  Text(
                    text = "Open",
                    style = RivoraType.rivoraText(RivoraType.Sans, 11f, FontWeight.Medium, 0f, 14f)
                      .copy(color = RivoraColor.TextPrimary)
                  )
                }
                Box(
                  modifier = Modifier
                    .size(28.dp)
                    .clip(CircleShape)
                    .background(RivoraColor.SurfaceRaised)
                    .border(1.dp, RivoraColor.BorderSubtle, CircleShape)
                    .clickable { onDeleteFinished(item) },
                  contentAlignment = Alignment.Center
                ) {
                  Text(
                    text = "✕",
                    style = TextStyle(fontSize = 11.sp, color = RivoraColor.TextSecondary, fontWeight = FontWeight.Bold),
                    textAlign = TextAlign.Center
                  )
                }
              }
            }

            val sizeFormatted = if (item.totalBytes > 0) {
              ByteFormatter.formatBytes(item.totalBytes)
            } else {
              "Completed"
            }

            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically
            ) {
              Text(
                text = "$sizeFormatted · Completed",
                style = RivoraType.MetaLine.copy(color = RivoraColor.TextSecondary)
              )
              Text(
                text = "100%",
                style = RivoraType.rivoraText(RivoraType.Mono, 11.5f, FontWeight.Medium, 0f, 14f)
                  .copy(color = RivoraColor.TextPrimary)
              )
            }

            Box(
              modifier = Modifier
                .fillMaxWidth()
                .height(5.dp)
                .clip(RoundedCornerShape(999.dp))
                .background(RivoraColor.ProgressTrack)
            ) {
              Box(
                modifier = Modifier
                  .fillMaxWidth()
                  .fillMaxHeight()
                  .background(RivoraColor.TextPrimary)
              )
            }
          }
        }

        // Clean Empty State
        if (activeItem == null && queue.isEmpty() && finished.isEmpty()) {
          item {
            Box(
              modifier = Modifier
                .fillMaxWidth()
                .padding(top = 180.dp),
              contentAlignment = Alignment.Center
            ) {
              Text(
                text = "Add download",
                style = RivoraType.rivoraText(
                  family = RivoraType.Sans,
                  size = 15f,
                  weight = FontWeight.Medium,
                  tracking = 0f,
                  line = 20f
                ).copy(color = RivoraColor.TextMuted),
                textAlign = TextAlign.Center
              )
            }
          }
        }
      }
    }

    // Floating Circular Action Button (+) at Bottom Right
    Box(
      modifier = Modifier
        .align(Alignment.BottomEnd)
        .padding(end = 20.dp, bottom = 24.dp)
        .size(54.dp)
        .clip(CircleShape)
        .background(RivoraColor.Orange)
        .clickable(
          interactionSource = remember { MutableInteractionSource() },
          indication = null,
          onClick = onNavigateToAdd
        ),
      contentAlignment = Alignment.Center
    ) {
      Text(
        text = "+",
        style = TextStyle(
          fontSize = 30.sp,
          fontWeight = FontWeight.Light,
          color = Color.White,
          textAlign = TextAlign.Center
        ),
        modifier = Modifier.offset(y = (-1).dp)
      )
    }
  }

  if (showCancelConfirm) {
    val activeFileName = activeItem?.fileName ?: "this file"
    CancelDownloadConfirmDialog(
      fileName = activeFileName,
      onConfirmCancel = {
        showCancelConfirm = false
        onCancelActive()
      },
      onDismiss = {
        showCancelConfirm = false
      }
    )
  }
}
