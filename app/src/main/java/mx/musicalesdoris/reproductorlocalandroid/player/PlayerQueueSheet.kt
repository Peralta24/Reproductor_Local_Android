package mx.musicalesdoris.reproductorlocalandroid.player

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import mx.musicalesdoris.reproductorlocalandroid.PlayerTheme
import mx.musicalesdoris.reproductorlocalandroid.PlayerViewModel
import mx.musicalesdoris.reproductorlocalandroid.Song
import mx.musicalesdoris.reproductorlocalandroid.library.components.artwork.ArtworkView
import mx.musicalesdoris.reproductorlocalandroid.ui.theme.DialogSystemBars

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun PlayerQueueSheet(queue: List<Song>, currentSongId: String?, theme: PlayerTheme,
                              player: PlayerViewModel, onDismiss: () -> Unit) {
    val listState = rememberLazyListState()
    LaunchedEffect(currentSongId, queue) {
        if (queue.isNotEmpty())
            listState.scrollToItem(queue.indexOfFirst { it.id == currentSongId }.coerceAtLeast(0))
    }
    ModalBottomSheet(onDismissRequest = onDismiss, containerColor = theme.background) {
        DialogSystemBars(lightBars = theme.id == "soniq")
        Column(Modifier.fillMaxWidth().padding(horizontal = 20.dp)) {
            Text("Cola de reproducción", color = theme.foreground, fontSize = 22.sp,
                fontWeight = FontWeight.Bold)
            Text("${queue.size} ${if (queue.size == 1) "canción" else "canciones"} · Toca una para reproducirla",
                color = theme.muted, fontSize = 13.sp, modifier = Modifier.padding(top = 3.dp, bottom = 14.dp))
        }
        if (queue.isEmpty()) {
            Text("No hay canciones en la cola", color = theme.muted,
                modifier = Modifier.padding(horizontal = 20.dp, vertical = 24.dp))
        } else {
            LazyColumn(Modifier.fillMaxWidth().height((queue.size * 74 + 24).dp.coerceAtMost(500.dp)),
                state = listState,
                contentPadding = PaddingValues(start = 12.dp, end = 12.dp, bottom = 24.dp)) {
                itemsIndexed(queue, key = { _, item -> item.id }) { index, item ->
                    val current = item.id == currentSongId
                    Row(Modifier.fillMaxWidth().padding(vertical = 3.dp)
                        .background(if (current) theme.accent.copy(alpha = .16f) else theme.surface.copy(alpha = .55f),
                            RoundedCornerShape(14.dp))
                        .clickable {
                            player.select(item, preserveQueue = true)
                            onDismiss()
                        }
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically) {
                        Text("${index + 1}", color = if (current) theme.accent else theme.muted,
                            fontSize = 12.sp, modifier = Modifier.width(27.dp))
                        ArtworkView(player.library.artworkFor(item), theme, 42.dp, item.id)
                        Spacer(Modifier.width(12.dp))
                        Column(Modifier.weight(1f)) {
                            Text(item.title, color = theme.foreground, fontSize = 14.sp,
                                fontWeight = if (current) FontWeight.Bold else FontWeight.Medium,
                                maxLines = 1, overflow = TextOverflow.Ellipsis)
                            Text(item.artist?.takeIf(String::isNotBlank) ?: "Archivo local",
                                color = theme.muted, fontSize = 12.sp, maxLines = 1,
                                overflow = TextOverflow.Ellipsis)
                        }
                        if (current) Text("SONANDO", color = theme.accent, fontSize = 10.sp,
                            fontWeight = FontWeight.Bold, modifier = Modifier.padding(start = 8.dp))
                    }
                }
            }
        }
    }
}
