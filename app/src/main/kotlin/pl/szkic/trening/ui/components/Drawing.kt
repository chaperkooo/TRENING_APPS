package pl.szkic.trening.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.vector.PathParser
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlin.math.min

fun svgPath(d: String): Path = PathParser().parsePathString(d).toPath()

/**
 * Draws [block] in an SVG-like view box of [vbW]×[vbH] units, scaled with `xMidYMid meet`.
 * Coordinates inside the block are view-box units; [unit] converts 1 CSS px (dp) to units for stroke widths.
 */
fun DrawScope.viewBox(vbW: Float, vbH: Float, block: DrawScope.(unit: Float) -> Unit) {
    val s = min(size.width / vbW, size.height / vbH)
    val dx = (size.width - vbW * s) / 2
    val dy = (size.height - vbH * s) / 2
    translate(dx, dy) {
        withTransform({ scale(s, s, pivot = androidx.compose.ui.geometry.Offset.Zero) }) {
            block(density / s)
        }
    }
}

/** Width-filling view box (`svg style="width:100%"`): height follows the aspect ratio. */
@Composable
fun ViewBoxCanvas(vbW: Float, vbH: Float, modifier: Modifier = Modifier, block: DrawScope.(unit: Float) -> Unit) {
    Canvas(modifier.fillMaxWidth().aspectRatio(vbW / vbH)) { viewBox(vbW, vbH, block) }
}

/** Scrollable screen body (`flex:1; overflow:auto; display:flex; flex-direction:column; gap`). */
@Composable
fun ColumnScope.ScrollBody(padding: PaddingValues = PaddingValues(start = 24.dp, end = 24.dp, top = 4.dp, bottom = 20.dp), gap: Dp = 16.dp, content: @Composable ColumnScope.() -> Unit) {
    Column(
        Modifier.weight(1f).fillMaxWidth().verticalScroll(rememberScrollState()).padding(padding),
        verticalArrangement = Arrangement.spacedBy(gap),
        content = content,
    )
}
