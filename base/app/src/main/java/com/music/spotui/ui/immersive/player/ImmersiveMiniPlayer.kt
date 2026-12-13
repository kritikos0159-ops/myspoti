/*
 * Adapted from BitChord (https://github.com/kushagrasinghx/BitChord), GPL-3.0-or-later,
 * app/src/main/java/com/music/bitchord/ui/components/MiniPlayer.kt at edc1e6f.
 * Modified for Myspoti, 2026-10.
 *
 * Changes: the 56dp capsule (radius 28) with cover, credits, play/pause and next, a swipe along
 * it to change track and a pull up to open the player. The dock and the
 * loading/locked states of a shared session are left out; the capsule is the Immersive glass
 * (immersiveGlassSurface: Liquid Glass or frost).
 */
package com.music.spotui.ui.immersive.player

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.drawscope.DrawScope
import kotlin.math.sin
import kotlin.random.Random
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.awaitTouchSlopOrCancellation
import androidx.compose.foundation.gestures.drag
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.positionChange
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.boundsInWindow
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import app.myspoti.engine.R
import com.bumptech.glide.integration.compose.CrossFade
import com.bumptech.glide.integration.compose.ExperimentalGlideComposeApi
import com.bumptech.glide.integration.compose.GlideImage
import com.bumptech.glide.integration.compose.placeholder
import com.music.spotui.di.Haptics
import com.music.spotui.di.SongPlayer
import com.music.spotui.ui.components.titleMarquee
import com.music.spotui.ui.immersive.Immersive
import com.music.spotui.ui.immersive.shell.immersiveGlassSurface
import com.music.spotui.ui.navigation.PlayerSheet
import com.music.spotui.ui.viewmodel.PlayerViewModel
import kotlin.math.abs

private val GLYPH_SLOT = 40.dp
private val GLYPH_SIZE = 32.dp
private val ART_CORNER = 8.dp
private val MINI_HEIGHT = 60.dp

/** How far the capsule is swiped along to change track. */
private val TRACK_SWIPE_THRESHOLD = 72.dp

/**
 * The floating capsule over the pages: cover, title and artist, play/pause and next. A tap (or a
 * pull up) opens the player ([PlayerSheet.show]); a swipe along it changes track. Nothing is drawn
 * while nothing is playing. Give it the horizontal margin and the room above the tab bar through
 * [modifier]; it fills the width it is given.
 */
@OptIn(ExperimentalGlideComposeApi::class)
@Composable
fun ImmersiveMiniPlayer(modifier: Modifier = Modifier) {
    val vm: PlayerViewModel = viewModel()
    // A crossfade: the words stay the outgoing song's until half way (see SongBlend).
    val blend = com.music.spotui.ui.components.rememberSongBlend()
    val outgoing = blend?.takeIf { it.outgoingWords }?.song
    val title = outgoing?.title ?: vm.currentSongTitle.value
    if (title.isBlank()) return
    val singer = outgoing?.artist ?: vm.currentSongSinger.value
    val cover = vm.currentSongCoverUri.value
    val playing = vm.currentSongPlayingState.value
    val adPlaying = SongPlayer.adPlaying
    val buffering = SongPlayer.isBuffering
    val shape = RoundedCornerShape(MINI_HEIGHT / 2)
    val capsuleSource = remember { MutableInteractionSource() }
    var showOptions by remember { mutableStateOf(false) }

    val progress = remember {
        // Approximate progress from SongPlayer (updated frequently enough for a thin bar)
        androidx.compose.runtime.mutableStateOf(0f)
    }
    androidx.compose.runtime.LaunchedEffect(Unit) {
        while (true) {
            val dur = com.music.spotui.di.SongPlayer.durationMs
            val pos = com.music.spotui.di.SongPlayer.positionMs
            progress.value = if (dur > 0) (pos.toFloat() / dur).coerceIn(0f, 1f) else 0f
            kotlinx.coroutines.delay(400)
        }
    }

    Box(modifier) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(MINI_HEIGHT)
            // Where the Classic sheet rises from; kept up to date for the pages that read it.
            .onGloballyPositioned { PlayerSheet.miniTop = it.boundsInWindow().top }
            .miniPlayerGestures()
            .immersiveGlassSurface(shape, interactionSource = capsuleSource)
            .background(Color(0xFF1A0A0A).copy(alpha = 0.15f))
            .clip(shape)
            .combinedClickable(
                interactionSource = capsuleSource,
                indication = null,
                onClick = { PlayerSheet.show() },
                onLongClick = { showOptions = true },
            )
            .padding(horizontal = 12.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(Modifier.size(40.dp).clip(RoundedCornerShape(ART_CORNER)).background(Color.Black.copy(alpha = 0.18f))) {
            GlideImage(
                model = cover.takeIf { it.isNotBlank() },
                contentDescription = null,
                contentScale = ContentScale.Crop,
                transition = CrossFade,
                loading = placeholder(R.drawable.placeholder),
                failure = placeholder(R.drawable.placeholder),
                modifier = Modifier.size(40.dp),
            )
            // The outgoing cover dissolving into this one.
            com.music.spotui.ui.components.SongBlendCover(blend, Modifier.size(40.dp))
        }
        Spacer(Modifier.width(10.dp))
        Column(Modifier.weight(1f).graphicsLayer { alpha = blend?.wordsAlpha() ?: 1f }) {
            Text(
                text = if (adPlaying) stringResource(R.string.immersive_player_ad) else title,
                // Title and artist set close, as the official mini player: the default line heights left a gap.
                style = Immersive.BodyStrong.copy(fontSize = 15.sp, lineHeight = 19.sp),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                // Once per song then rests: the mini player is always on screen.
                modifier = Modifier.titleMarquee(iterations = 1),
            )
            if (!adPlaying) {
                Text(
                    text = singer, style = Immersive.Subhead.copy(lineHeight = 16.sp), maxLines = 1, overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.titleMarquee(iterations = 1),
                )
            }
        }
        // The spinner and the button hand over in a short fade, not in one frame.
        com.music.spotui.ui.components.LoadedFade(buffering) { loading ->
        if (loading) {
            Box(Modifier.size(GLYPH_SLOT), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = Immersive.Text, strokeWidth = 2.dp, modifier = Modifier.size(22.dp))
            }
        } else {
            Box(
                Modifier.size(GLYPH_SLOT).clickable(interactionSource = remember { MutableInteractionSource() }, indication = null) {
                    Haptics.click()
                    // The same optimistic update as the Classic mini player: the glyph flips at once.
                    if (playing) SongPlayer.pause() else SongPlayer.play()
                    vm.updateSongState(cover, vm.currentSongTitle.value, vm.currentSongSinger.value, !playing, vm.currentSongId.value, vm.currentSongIndex.value, vm.currentSongAlbum.value)
                },
                contentAlignment = Alignment.Center,
            ) {
                // Play and pause swap as in the full player.
                com.music.spotui.ui.components.GlyphSwap(playing) { on ->
                    Icon(
                        imageVector = if (on) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                        contentDescription = stringResource(if (on) R.string.immersive_player_pause else R.string.immersive_player_play),
                        tint = Immersive.Text,
                        modifier = Modifier.size(GLYPH_SIZE),
                    )
                }
            }
        }
        }
        Box(
            Modifier.size(GLYPH_SLOT).clickable(interactionSource = remember { MutableInteractionSource() }, indication = null) {
                Haptics.click()
                SongPlayer.swipeNext()
            },
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = Icons.Rounded.SkipNext,
                contentDescription = stringResource(R.string.immersive_player_next),
                tint = Immersive.Text,
                modifier = Modifier.size(GLYPH_SIZE),
            )
        }
    }

        // Snowfall animation over the mini player
        val snowTransition = rememberInfiniteTransition(label = "snow")
        val snowPhase by snowTransition.animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(tween(3500, easing = LinearEasing)),
            label = "snowPhase"
        )
        Canvas(Modifier.fillMaxWidth().height(MINI_HEIGHT)) {
            val flakes = 18
            for (i in 0 until flakes) {
                val seed = i * 17
                val x = ((sin(snowPhase * 6.28f + seed) * 0.15f + 0.5f + (i * 0.07f) % 1f) * size.width)
                val y = ((snowPhase * 1.4f + i * 0.11f) % 1f) * size.height
                val sizeFlake = 1.5f + (i % 3) * 0.8f
                val alpha = 0.25f + (i % 4) * 0.12f
                drawCircle(
                    color = Color.White.copy(alpha = alpha),
                    radius = sizeFlake,
                    center = Offset(x, y)
                )
            }
        }

        // Christmas progress line — warm red with a gold tip
        Box(
            Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .height(3.dp)
                .padding(horizontal = 20.dp)
                .clip(RoundedCornerShape(1.5.dp))
                .background(Color(0xFFC41E3A).copy(alpha = 0.25f))
        ) {
            Box(
                Modifier
                    .fillMaxWidth(progress.value)
                    .height(3.dp)
                    .background(
                        androidx.compose.ui.graphics.Brush.horizontalGradient(
                            listOf(Color(0xFFC41E3A), Color(0xFFD4AF37))
                        )
                    )
            )
        }
        // Small festive accent on the left of the capsule
        Text(
            text = "🎄",
            modifier = Modifier
                .align(Alignment.CenterStart)
                .padding(start = 6.dp)
                .graphicsLayer { alpha = 0.7f },
            fontSize = 12.sp,
        )
    }
    // Long-press opens options (full sheet needs more context; placeholder for now)
    if (showOptions) {
        showOptions = false
        PlayerSheet.show()
    }
}



/**
 * A swipe along the capsule changes track (past [TRACK_SWIPE_THRESHOLD]); a pull up opens the
 * player. A tap is left to the capsule's own click.
 */
private fun Modifier.miniPlayerGestures(): Modifier = pointerInput(Unit) {
    val threshold = TRACK_SWIPE_THRESHOLD.toPx()
    awaitEachGesture {
        val down = awaitFirstDown(requireUnconsumed = false)
        val slopped = awaitTouchSlopOrCancellation(down.id) { change, _ -> change.consume() } ?: return@awaitEachGesture
        val moved = slopped.position - down.position
        if (abs(moved.y) > abs(moved.x)) {
            if (moved.y < 0f) PlayerSheet.show()
            drag(slopped.id) { it.consume() }
            return@awaitEachGesture
        }
        var dragged = moved.x
        val finished = drag(slopped.id) { change ->
            dragged += change.positionChange().x
            change.consume()
        }
        if (!finished) return@awaitEachGesture
        when {
            dragged <= -threshold -> SongPlayer.swipeNext()
            dragged >= threshold -> SongPlayer.previous()
        }
    }
}
