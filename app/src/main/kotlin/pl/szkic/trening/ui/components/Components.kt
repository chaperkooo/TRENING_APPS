package pl.szkic.trening.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import pl.szkic.trening.ui.theme.Ink
import pl.szkic.trening.ui.theme.Type
import pl.szkic.trening.ui.theme.body
import pl.szkic.trening.ui.theme.heading

/**
 * `.blueprint`: hairline border plus four registration-mark crosses (11 dp) centred on the corners.
 * The marks are drawn outside the bounds, as in the CSS.
 */
fun Modifier.blueprint(border: Boolean = true, borderColor: Color = Ink.divider): Modifier = this
    .then(if (border) Modifier.border(1.dp, borderColor) else Modifier)
    .drawWithContent {
        drawContent()
        val arm = 5.5.dp.toPx()
        val sw = 1.dp.toPx()
        listOf(Offset(0f, 0f), Offset(size.width, 0f), Offset(0f, size.height), Offset(size.width, size.height)).forEach { c ->
            drawLine(Ink.corner, Offset(c.x - arm, c.y), Offset(c.x + arm, c.y), sw)
            drawLine(Ink.corner, Offset(c.x, c.y - arm), Offset(c.x, c.y + arm), sw)
        }
    }

@Composable
fun T(text: String, style: TextStyle, modifier: Modifier = Modifier, color: Color = Color.Unspecified, align: TextAlign? = null, maxLines: Int = Int.MAX_VALUE) {
    Text(text, modifier, color = color, style = style, textAlign = align, maxLines = maxLines)
}

@Composable
fun Kicker(text: String, modifier: Modifier = Modifier) = T(text.uppercase(), Type.kicker, modifier)

@Composable
fun H6(text: String, modifier: Modifier = Modifier) = T(text.uppercase(), Type.h6, modifier)

@Composable
fun Muted(text: String, size: TextUnit = 14.sp, modifier: Modifier = Modifier) = T(text, body(size, Ink.muted), modifier)

/** Heading + muted subtitle used at the top of onboarding screens. */
@Composable
fun ScreenTitle(title: String, sub: String) {
    Column {
        T(title, Type.h2, Modifier.padding(bottom = 4.dp))
        Muted(sub)
    }
}

enum class BtnKind { Primary, Secondary, Ghost }

@Composable
fun Btn(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    kind: BtnKind = BtnKind.Secondary,
    enabled: Boolean = true,
    minHeight: Dp = 44.dp,
    fontSize: TextUnit = 14.sp,
    icon: ImageVector? = null,
    iconSize: Dp = 18.dp,
    blueprint: Boolean = kind == BtnKind.Primary,
    background: Color? = null,
    contentColor: Color? = null,
    borderColor: Color? = null,
    arrangement: Arrangement.Horizontal = Arrangement.Center,
) {
    val source = remember { MutableInteractionSource() }
    val pressed by source.collectIsPressedAsState()
    val bg = background ?: when (kind) {
        BtnKind.Primary -> if (pressed) Ink.accent700 else Ink.accent
        BtnKind.Secondary -> if (pressed) Ink.text.copy(alpha = 0.14f) else Color.Transparent
        BtnKind.Ghost -> if (pressed) Ink.accent.copy(alpha = 0.18f) else Color.Transparent
    }
    val fg = contentColor ?: when (kind) {
        BtnKind.Primary -> Ink.bg
        BtnKind.Secondary -> Ink.text
        BtnKind.Ghost -> Ink.accent
    }
    val bc = borderColor ?: when (kind) {
        BtnKind.Primary -> Ink.accent
        BtnKind.Secondary -> Ink.divider
        BtnKind.Ghost -> Color.Transparent
    }
    Row(
        modifier
            .alpha(if (enabled) 1f else 0.45f)
            .heightIn(min = minHeight)
            .then(if (blueprint) Modifier.blueprint(false) else Modifier)
            .background(bg)
            .border(1.dp, bc)
            .clickable(source, indication = null, enabled = enabled, role = Role.Button, onClick = onClick)
            .padding(horizontal = if (kind == BtnKind.Ghost) 4.dp else 12.dp, vertical = 7.dp),
        horizontalArrangement = Arrangement.spacedBy(6.dp, arrangement.let { if (it == Arrangement.Start) Alignment.Start else Alignment.CenterHorizontally }),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        CompositionLocalProvider(LocalContentColor provides fg) {
            if (icon != null) Icon(icon, null, Modifier.size(iconSize), tint = fg)
            T(text, heading(fontSize, fg, lineHeight = 1.2f))
        }
    }
}

@Composable
fun PrimaryButton(text: String, onClick: () -> Unit, modifier: Modifier = Modifier.fillMaxWidth(), enabled: Boolean = true, minHeight: Dp = 48.dp, fontSize: TextUnit = 17.sp, icon: ImageVector? = null) =
    Btn(text, onClick, modifier, BtnKind.Primary, enabled, minHeight, fontSize, icon)

@Composable
fun IconBtn(icon: ImageVector, onClick: () -> Unit, contentDescription: String, size: Dp = 44.dp) {
    Box(
        Modifier.size(size).clickable(role = Role.Button, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) { Icon(icon, contentDescription, Modifier.size(22.dp), tint = Ink.text) }
}

/** Fixed bottom action area: `padding:12px 24px 16px; border-top:1px solid divider`. */
@Composable
fun BottomAction(horizontal: Dp = 24.dp, background: Color = Color.Transparent, content: @Composable ColumnScope.() -> Unit) {
    Column(
        Modifier
            .fillMaxWidth()
            .background(background)
            .drawWithContent { drawContent(); drawLine(Ink.divider, Offset.Zero, Offset(size.width, 0f), 1.dp.toPx()) }
            .padding(start = horizontal, end = horizontal, top = 12.dp, bottom = 16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
        content = content,
    )
}

data class SegItem(val label: String, val selected: Boolean, val onClick: () -> Unit, val sub: String = "")

/** `.seg` with equal-width options in one row. */
@Composable
fun SegRow(items: List<SegItem>, modifier: Modifier = Modifier, minHeight: Dp = 44.dp, fontSize: TextUnit = 14.sp) {
    Row(modifier.fillMaxWidth().height(IntrinsicSize.Min).border(1.dp, Ink.divider)) {
        items.forEachIndexed { i, it ->
            if (i > 0) Box(Modifier.width(1.dp).fillMaxHeight().background(Ink.divider))
            Box(
                Modifier
                    .weight(1f)
                    .heightIn(min = minHeight)
                    .background(if (it.selected) Ink.accent else Color.Transparent)
                    .clickable(role = Role.RadioButton, onClick = it.onClick)
                    .padding(horizontal = 12.dp, vertical = 7.dp),
                contentAlignment = Alignment.Center,
            ) { T(it.label, body(fontSize, if (it.selected) Ink.bg else Ink.text, lineHeight = 1.3f), align = TextAlign.Center) }
        }
    }
}

/** A single `.seg > .seg-opt` box spanning the full width; content laid out in a row. */
@Composable
fun SegBox(
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    minHeight: Dp = 48.dp,
    padding: PaddingValues = PaddingValues(horizontal = 12.dp, vertical = 7.dp),
    horizontalArrangement: Arrangement.Horizontal = Arrangement.spacedBy(6.dp),
    role: Role = Role.RadioButton,
    content: @Composable RowScope.(fg: Color) -> Unit,
) {
    val fg = if (selected) Ink.bg else Ink.text
    Row(
        modifier
            .fillMaxWidth()
            .heightIn(min = minHeight)
            .border(1.dp, Ink.divider)
            .background(if (selected) Ink.accent else Color.Transparent)
            .clickable(role = role, onClick = onClick)
            .padding(padding),
        horizontalArrangement = horizontalArrangement,
        verticalAlignment = Alignment.CenterVertically,
    ) { content(fg) }
}

enum class TagKind { Accent, Outline, Neutral }

@Composable
fun Tag(text: String, kind: TagKind = TagKind.Accent, modifier: Modifier = Modifier, fontSize: TextUnit = 11.sp, padding: PaddingValues = PaddingValues(horizontal = 10.dp, vertical = 3.dp)) {
    val (bg, fg) = when (kind) {
        TagKind.Accent -> Ink.accent100 to Ink.accent800
        TagKind.Outline -> Color.Transparent to Ink.accent
        TagKind.Neutral -> Ink.neutral100 to Ink.neutral800
    }
    Box(
        modifier
            .background(bg)
            .then(if (kind == TagKind.Outline) Modifier.border(1.dp, Ink.accent) else Modifier)
            .padding(padding),
    ) { T(text, body(fontSize, fg, lineHeight = 1.3f).copy(letterSpacing = 0.02.em)) }
}

@Composable
fun Field(label: String, modifier: Modifier = Modifier, content: @Composable () -> Unit) {
    Column(modifier) {
        T(label, body(12.sp, Ink.label, lineHeight = 1.3f), Modifier.padding(bottom = 5.dp))
        content()
    }
}

@Composable
fun NumberInput(value: String, onValueChange: (String) -> Unit, modifier: Modifier = Modifier, decimal: Boolean = false, placeholder: String = "") {
    BasicTextField(
        value = value,
        onValueChange = { v -> onValueChange(v.filter { it.isDigit() || (decimal && (it == ',' || it == '.')) }) },
        singleLine = true,
        textStyle = body(14.sp, Ink.text, lineHeight = 1.3f),
        cursorBrush = SolidColor(Ink.accent),
        keyboardOptions = KeyboardOptions(keyboardType = if (decimal) KeyboardType.Decimal else KeyboardType.Number),
        modifier = modifier,
        decorationBox = { inner ->
            Box(
                Modifier.fillMaxWidth().heightIn(min = 44.dp).background(Ink.surface).border(1.dp, Ink.divider).padding(horizontal = 10.dp, vertical = 6.dp),
                contentAlignment = Alignment.CenterStart,
            ) {
                if (value.isEmpty() && placeholder.isNotEmpty()) T(placeholder, body(14.sp, Ink.muted, lineHeight = 1.3f))
                inner()
            }
        },
    )
}

/** 3 px progress bar. */
@Composable
fun Bar(fraction: Float, modifier: Modifier = Modifier, track: Color = Ink.neutral300, fill: Color = Ink.accent, height: Dp = 3.dp) {
    Box(modifier.fillMaxWidth().height(height).background(track)) {
        Box(Modifier.fillMaxWidth(fraction.coerceIn(0f, 1f)).height(height).background(fill))
    }
}

/**
 * Grid of cells separated by hairlines (`border-top/left` on the grid, `border-right/bottom` on each cell).
 */
@Composable
fun <T> HairlineGrid(items: List<T>, columns: Int, modifier: Modifier = Modifier, cell: @Composable (T) -> Unit) {
    Column(modifier.fillMaxWidth().drawWithContent {
        drawContent()
        drawLine(Ink.divider, Offset.Zero, Offset(size.width, 0f), 1.dp.toPx())
        drawLine(Ink.divider, Offset.Zero, Offset(0f, size.height), 1.dp.toPx())
    }) {
        items.chunked(columns).forEach { row ->
            Row(Modifier.fillMaxWidth().height(IntrinsicSize.Min)) {
                row.forEach { item ->
                    Box(Modifier.weight(1f).fillMaxHeight().drawWithContent {
                        drawContent()
                        val s = 1.dp.toPx()
                        drawLine(Ink.divider, Offset(size.width - s / 2, 0f), Offset(size.width - s / 2, size.height), s)
                        drawLine(Ink.divider, Offset(0f, size.height - s / 2), Offset(size.width, size.height - s / 2), s)
                    }) { cell(item) }
                }
                repeat(columns - row.size) { Spacer(Modifier.weight(1f)) }
            }
        }
    }
}

/** Numbered line: "01  text" with accent index (grid 22px 1fr). */
@Composable
fun Numbered(index: String, text: String, indexWidth: Dp = 22.dp, fontSize: TextUnit = 14.sp, color: Color = Ink.text) {
    Row {
        T(index, body(fontSize, Ink.accent700), Modifier.width(indexWidth))
        T(text, body(fontSize, color), Modifier.weight(1f))
    }
}

/** Horizontal rule under list rows. */
fun Modifier.bottomRule(): Modifier = drawWithContent {
    drawContent()
    val s = 1.dp.toPx()
    drawLine(Ink.divider, Offset(0f, size.height - s / 2), Offset(size.width, size.height - s / 2), s)
}
