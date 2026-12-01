package pl.szkic.trening.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.LineHeightStyle
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import pl.szkic.trening.R

/** "Industry" design-system tokens (see _ds/industry…/styles.css in the design bundle). */
object Ink {
    val bg = Color(0xFFF2F2F3)
    val surface = Color(0xFFE9E9EA)
    val text = Color(0xFF1D1F20)
    val accent = Color(0xFF5980A6)
    val divider = text.copy(alpha = 0.16f)
    val muted = text.copy(alpha = 0.55f)
    val label = text.copy(alpha = 0.70f)
    val corner = text.copy(alpha = 0.55f)

    val neutral100 = Color(0xFFF5F5F8)
    val neutral200 = Color(0xFFE7E7EA)
    val neutral300 = Color(0xFFD4D4D7)
    val neutral400 = Color(0xFFB7B7BA)
    val neutral500 = Color(0xFF98989B)
    val neutral600 = Color(0xFF7A7A7D)
    val neutral700 = Color(0xFF5D5D60)
    val neutral800 = Color(0xFF424244)
    val neutral900 = Color(0xFF2B2B2D)

    val accent100 = Color(0xFFEEF6FF)
    val accent200 = Color(0xFFD6EBFF)
    val accent300 = Color(0xFFB5D9FD)
    val accent400 = Color(0xFF94BCE3)
    val accent500 = Color(0xFF749DC4)
    val accent600 = Color(0xFF597EA3)
    val accent700 = Color(0xFF416180)
    val accent800 = Color(0xFF2C455D)
    val accent900 = Color(0xFF1D2D3D)
}

val Barlow = FontFamily(
    Font(R.font.barlow_regular, FontWeight.Normal),
    Font(R.font.barlow_medium, FontWeight.Medium),
    Font(R.font.barlow_bold, FontWeight.Bold),
)

val BarlowCondensed = FontFamily(
    Font(R.font.barlowcondensed_regular, FontWeight.Normal),
    Font(R.font.barlowcondensed_semibold, FontWeight.SemiBold),
)

private val tightLines = LineHeightStyle(LineHeightStyle.Alignment.Center, LineHeightStyle.Trim.None)

/** Barlow Condensed SemiBold, line-height 1.12, letter-spacing −0.015em. */
fun heading(size: TextUnit, color: Color = Color.Unspecified, lineHeight: Float = 1.12f) = TextStyle(
    fontFamily = BarlowCondensed,
    fontWeight = FontWeight.SemiBold,
    fontSize = size,
    lineHeight = size * lineHeight,
    letterSpacing = (-0.015).em,
    color = color,
    lineHeightStyle = tightLines,
)

fun body(size: TextUnit = 15.sp, color: Color = Color.Unspecified, weight: FontWeight = FontWeight.Normal, lineHeight: Float = 1.55f) = TextStyle(
    fontFamily = Barlow,
    fontWeight = weight,
    fontSize = size,
    lineHeight = size * lineHeight,
    color = color,
    lineHeightStyle = tightLines,
)

object Type {
    val h1 = heading(42.sp)
    val h2 = heading(32.sp)
    val h4 = heading(20.sp)
    /** h6: 13px uppercase, letter-spacing .08em */
    val h6 = heading(13.sp).copy(letterSpacing = 0.08.em)
    /** .card-kicker: 10px, .1em, uppercase, accent */
    val kicker = body(10.sp, Ink.accent, lineHeight = 1.3f).copy(letterSpacing = 0.1.em)
    val cardTitle = heading(17.sp, lineHeight = 1.2f)
    /** Uppercase micro-label used above metrics. */
    val microLabel = body(11.sp, Ink.muted, lineHeight = 1.3f).copy(letterSpacing = 0.08.em)
}

@Composable
fun SzkicTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = lightColorScheme(
            primary = Ink.accent,
            onPrimary = Ink.bg,
            background = Ink.bg,
            onBackground = Ink.text,
            surface = Ink.bg,
            onSurface = Ink.text,
            surfaceVariant = Ink.surface,
            outline = Ink.divider,
        ),
        typography = MaterialTheme.typography.copy(bodyLarge = body(), bodyMedium = body()),
        content = content,
    )
}
