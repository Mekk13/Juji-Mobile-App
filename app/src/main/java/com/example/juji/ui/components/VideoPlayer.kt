package com.example.juji.ui.components

import androidx.annotation.OptIn
import androidx.compose.foundation.clickable
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.media3.common.MediaItem
import androidx.media3.common.util.UnstableApi
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.ui.compose.PlayerSurface
import androidx.media3.ui.compose.modifiers.resizeWithContentScale
import androidx.media3.ui.compose.state.rememberPresentationState


@OptIn(UnstableApi::class)
@Composable
fun VideoPlayer(path: String, modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val player = remember(path){
        val player = ExoPlayer.Builder(context).build()
        player.setMediaItem(MediaItem.fromUri(path))
        player.prepare()
        player
    }

    DisposableEffect(player) {
        onDispose { player.release() }
    }

    val presentationState = rememberPresentationState(player)
    PlayerSurface(
        player = player,
        modifier = modifier
            .resizeWithContentScale(ContentScale.Fit, presentationState.videoSizeDp)
            .clickable { if (player.isPlaying) player.pause() else player.play() }
    )
}