package com.music.spotui.ui.immersive

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.music.spotui.ui.look.ImmersiveDisplay
import com.music.spotui.ui.look.ImmersiveSans

/*
 * The Immersive look's tokens, shared by every Immersive screen so they read as one app:
 * a black page, Inter, large bold titles, rounded covers, translucent "glass" bars and an
 * accent taken from the playing cover where there is one.
 */
object Immersive {
    private val aurora get() = com.music.spotui.data.preferences.LookPref.look == com.music.spotui.data.preferences.Look.AURORA
    private val spectrum get() = com.music.spotui.data.preferences.LookPref.look == com.music.spotui.data.preferences.Look.SPECTRUM
    private val starry get() = com.music.spotui.data.preferences.LookPref.look == com.music.spotui.data.preferences.Look.STARRY_NIGHT
    private val glassify get() = com.music.spotui.data.preferences.LookPref.look == com.music.spotui.data.preferences.Look.GLASSIFY
    private val liquid get() = com.music.spotui.data.preferences.LookPref.look == com.music.spotui.data.preferences.Look.LIQUID_MUSIC
    private val spotifusion get() = com.music.spotui.data.preferences.LookPref.look == com.music.spotui.data.preferences.Look.SPOTIFUSION
    // Colours — Aurora is deep navy; Spectrum is black with hot rainbow accents; otherwise light.
    val Page: Color get() = when {
        spectrum -> Color(0xFF07040E)
        starry -> Color(0xFF0A1422)
        glassify -> Color(0xFF0C1018)
        liquid -> Color(0xFF000000)
        spotifusion -> Color(0xFF121212)
        aurora -> Color(0xFF0B1020)
        else -> Color(0xFFF7F7F8)
    }
    val Raised: Color get() = when {
        spectrum -> Color(0xFF1A0B2E)
        starry -> Color(0xFF152238)
        glassify -> Color(0xFF1A2230)
        liquid -> Color(0xFF111111)
        spotifusion -> Color(0xFF181818)
        aurora -> Color(0xFF141A2E)
        else -> Color(0xFFFFFFFF)
    }
    val Separator get() = when {
        spectrum -> Color(0xFFFF4DDB).copy(alpha = 0.18f)
        aurora -> Color.White.copy(alpha = 0.08f)
        else -> Color.Black.copy(alpha = 0.08f)
    }
    val Text get() = if (aurora || spectrum || starry || glassify || liquid || spotifusion) Color(0xFFFFF7FF) else Color(0xFF1A1A1A)
    val TextSecondary get() = when {
        spectrum -> Color(0xFFE7D4FF).copy(alpha = 0.82f)
        starry -> Color(0xFFE6D9A8).copy(alpha = 0.78f)
        liquid -> Color.White.copy(alpha = 0.72f)
        spotifusion -> Color.White.copy(alpha = 0.7f)
        glassify -> Color.White.copy(alpha = 0.75f)
        aurora -> Color(0xFFC8D0E8).copy(alpha = 0.78f)
        else -> Color(0xFF1A1A1A).copy(alpha = 0.62f)
    }
    val TextTertiary get() = when {
        spectrum -> Color(0xFFE7D4FF).copy(alpha = 0.5f)
        starry -> Color(0xFFE6D9A8).copy(alpha = 0.45f)
        liquid -> Color.White.copy(alpha = 0.45f)
        spotifusion -> Color.White.copy(alpha = 0.45f)
        glassify -> Color.White.copy(alpha = 0.45f)
        aurora -> Color(0xFFC8D0E8).copy(alpha = 0.48f)
        else -> Color(0xFF1A1A1A).copy(alpha = 0.40f)
    }
    val Accent: Color get() = com.music.spotui.extensions.ExtensionLook.color(app.myspoti.extensions.UiStyle.ACCENT)
        ?: when {
            spectrum -> Color(0xFFFF4DDB)
            starry -> Color(0xFFE6D9A8)
            glassify -> Color(0xFF85B7EB)
            liquid -> Color(0xFFFF3B30)
            spotifusion -> Color(0xFF1DB954)
            aurora -> Color(0xFF5CE1E6)
            else -> com.music.spotui.data.api.SupportReminder.run { if (immersiveAccentChosen) immersiveAccent.color else Color(0xFF7C5CFF) }
        }
    val GlassFill get() = when {
        spectrum -> Color(0xFF2A1048).copy(alpha = 0.88f)
        starry -> Color(0xFF152238).copy(alpha = 0.86f)
        glassify -> Color(0xFF1A2230).copy(alpha = 0.7f)
        liquid -> Color(0xFF1A1A1A).copy(alpha = 0.9f)
        spotifusion -> Color(0xFF282828).copy(alpha = 0.92f)
        aurora -> Color(0xFF1A2240).copy(alpha = 0.86f)
        else -> Color.White.copy(alpha = 0.92f)
    }
    val GlassEdge get() = when {
        spectrum -> Color(0xFFFF4DDB).copy(alpha = 0.55f)
        starry -> Color(0xFFE6D9A8).copy(alpha = 0.35f)
        glassify -> Color.White.copy(alpha = 0.25f)
        liquid -> Color(0xFFFF3B30).copy(alpha = 0.4f)
        spotifusion -> Color(0xFF1DB954).copy(alpha = 0.4f)
        aurora -> Color(0xFF5CE1E6).copy(alpha = 0.22f)
        else -> Color.Black.copy(alpha = 0.08f)
    }
    /** The red of a destructive swipe, menu entry or confirmation (Leave, Remove, an error). */
    val Destructive = Color(0xFFFF453A)

    // Shapes.
    val CoverSmall: Shape = RoundedCornerShape(6.dp)
    val CoverMedium: Shape = RoundedCornerShape(10.dp)
    val CoverLarge: Shape = RoundedCornerShape(14.dp)
    val Card: Shape = RoundedCornerShape(14.dp)
    val Button: Shape = RoundedCornerShape(14.dp)

    // Type (Inter, or the phone's system font when chosen in the settings: AppFontPref).
    private class Type(val sans: androidx.compose.ui.text.font.FontFamily, display: androidx.compose.ui.text.font.FontFamily) {
        private val base = TextStyle(fontFamily = sans, color = Text)
        private val shown = TextStyle(fontFamily = display, color = Text)
        val largeTitle = shown.copy(fontSize = 32.sp, lineHeight = 38.sp, fontWeight = FontWeight.Bold)
        val title = shown.copy(fontSize = 22.sp, lineHeight = 28.sp, fontWeight = FontWeight.Bold)
        val headline = shown.copy(fontSize = 20.sp, lineHeight = 25.sp, fontWeight = FontWeight.SemiBold)
        val body = base.copy(fontSize = 16.sp, lineHeight = 21.sp)
        val bodyStrong = body.copy(fontWeight = FontWeight.SemiBold)
        val subhead = base.copy(fontSize = 14.sp, lineHeight = 19.sp, color = TextSecondary)
        val caption = base.copy(fontSize = 12.sp, lineHeight = 16.sp, color = TextSecondary)
        val lyric = shown.copy(fontSize = 30.sp, lineHeight = 36.sp, fontWeight = FontWeight.Bold)
    }
    // The styles of the font in use, made again only when the font changes. Reading the font reads
    // its setting: a screen drawn with these styles redraws when it changes.
    @Volatile private var type: Type? = null
    private fun type(): Type {
        val sans = ImmersiveSans
        return type?.takeIf { it.sans === sans } ?: Type(sans, ImmersiveDisplay).also { type = it }
    }
    val LargeTitle: TextStyle get() = type().largeTitle
    val Title: TextStyle get() = type().title
    val Headline: TextStyle get() = type().headline
    val Body: TextStyle get() = type().body
    val BodyStrong: TextStyle get() = type().bodyStrong
    val Subhead: TextStyle get() = type().subhead
    val Caption: TextStyle get() = type().caption
    val Lyric: TextStyle get() = type().lyric

    // Spacing.
    val Gutter = 20.dp
    val RowHeight = 60.dp
    /** Room the floating tab bar and mini player take at the bottom of every page. */
    val BottomChrome = 170.dp
}

/** A translucent bar or capsule (tab bar, mini player, menus). */
fun Modifier.glass(shape: Shape = CircleShape): Modifier =
    this.background(Immersive.GlassFill, shape).border(1.dp, Immersive.GlassEdge, shape)
