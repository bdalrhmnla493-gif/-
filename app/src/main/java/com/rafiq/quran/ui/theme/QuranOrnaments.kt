package com.rafiq.quran.ui.theme

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathOperation
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/** زخارف أركان على شكل أقواس ذهبية. تُرسم داخل حدود العنصر دون تغطية النص. */
fun Modifier.cornerOrnaments(color: Color, radius: Dp = 20.dp): Modifier = drawBehind {
    val r = radius.toPx()
    val w = size.width
    val h = size.height
    val st = Stroke(1.dp.toPx(), cap = StrokeCap.Round)
    fun corner(cx: Float, cy: Float, start: Float) {
        drawArc(color, start, 90f, false, Offset(cx - r, cy - r), Size(2 * r, 2 * r), style = st)
        drawArc(
            color.copy(alpha = color.alpha * 0.6f), start, 90f, false,
            Offset(cx - r * 0.6f, cy - r * 0.6f), Size(r * 1.2f, r * 1.2f), style = st
        )
    }
    corner(0f, 0f, 0f)
    corner(w, 0f, 90f)
    corner(w, h, 180f)
    corner(0f, h, 270f)
}

@Composable
fun OrnamentalCard(
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    padding: Dp = 16.dp,
    content: @Composable ColumnScope.() -> Unit
) {
    val p = quranPalette()
    val shape = RoundedCornerShape(20.dp)
    val border = BorderStroke(1.dp, p.goldBright.copy(alpha = 0.55f))
    val inner: @Composable () -> Unit = {
        Column(
            Modifier.cornerOrnaments(p.goldBright.copy(alpha = 0.8f)).padding(padding),
            content = content
        )
    }
    if (onClick != null) {
        Surface(
            onClick = onClick, shape = shape, color = p.card, border = border,
            shadowElevation = 2.dp, modifier = modifier.fillMaxWidth(), content = inner
        )
    } else {
        Surface(
            shape = shape, color = p.card, border = border,
            shadowElevation = 2.dp, modifier = modifier.fillMaxWidth(), content = inner
        )
    }
}

/** فاصل هندسي: خط – معين – خط. */
@Composable
fun GeometricDivider(modifier: Modifier = Modifier) {
    val p = quranPalette()
    val line = p.goldBright.copy(alpha = 0.7f)
    Canvas(modifier.fillMaxWidth().height(12.dp)) {
        val cy = size.height / 2
        val cx = size.width / 2
        val gap = 10.dp.toPx()
        drawLine(line, Offset(0f, cy), Offset(cx - gap, cy), 1.dp.toPx())
        drawLine(line, Offset(cx + gap, cy), Offset(size.width, cy), 1.dp.toPx())
        val d = 4.dp.toPx()
        val diamond = Path().apply {
            moveTo(cx, cy - d); lineTo(cx + d, cy); lineTo(cx, cy + d); lineTo(cx - d, cy); close()
        }
        drawPath(diamond, p.goldBright)
    }
}

/** عنوان قسم بخطين ذهبيين على الجانبين. */
@Composable
fun OrnamentTitle(text: String, modifier: Modifier = Modifier) {
    val p = quranPalette()
    Row(
        modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Box(Modifier.weight(1f).height(1.dp).background(p.goldBright.copy(alpha = 0.6f)))
        Text(text, style = MaterialTheme.typography.titleMedium, color = p.gold)
        Box(Modifier.weight(1f).height(1.dp).background(p.goldBright.copy(alpha = 0.6f)))
    }
}

private fun DrawScope.drawStarPattern(color: Color) {
    val cell = 40.dp.toPx()
    val s = cell * 0.46f
    val stroke = Stroke(0.8.dp.toPx())
    var y = cell / 2
    while (y < size.height) {
        var x = cell / 2
        while (x < size.width) {
            val tl = Offset(x - s / 2, y - s / 2)
            drawRect(color, tl, Size(s, s), style = stroke)
            rotate(45f, Offset(x, y)) { drawRect(color, tl, Size(s, s), style = stroke) }
            x += cell
        }
        y += cell
    }
}

private fun DrawScope.drawArch(color: Color) {
    val cx = size.width / 2
    val half = size.width * 0.34f
    val baseY = size.height
    val apexY = size.height * 0.04f
    fun arch(inset: Float) = Path().apply {
        moveTo(cx - half + inset, baseY)
        lineTo(cx - half + inset, size.height * 0.45f)
        quadraticTo(cx - half + inset, size.height * 0.12f + inset, cx, apexY + inset)
        quadraticTo(cx + half - inset, size.height * 0.12f + inset, cx + half - inset, size.height * 0.45f)
        lineTo(cx + half - inset, baseY)
    }
    drawPath(arch(0f), color, style = Stroke(1.6.dp.toPx(), cap = StrokeCap.Round))
    drawPath(arch(7.dp.toPx()), color.copy(alpha = color.alpha * 0.6f), style = Stroke(1.dp.toPx()))
}

private fun DrawScope.drawLantern(cx: Float, color: Color) {
    val len = 22.dp.toPx()
    drawLine(color, Offset(cx, 0f), Offset(cx, len), strokeWidth = 1.dp.toPx())
    val w = 16.dp.toPx()
    val h = 30.dp.toPx()
    val body = Path().apply {
        moveTo(cx - w * 0.35f, len); lineTo(cx + w * 0.35f, len)
        lineTo(cx + w / 2, len + h * 0.35f); lineTo(cx + w / 2, len + h * 0.75f)
        lineTo(cx, len + h)
        lineTo(cx - w / 2, len + h * 0.75f); lineTo(cx - w / 2, len + h * 0.35f)
        close()
    }
    drawPath(body, color.copy(alpha = 0.18f))
    drawPath(body, color, style = Stroke(1.2.dp.toPx()))
    drawLine(color, Offset(cx, len), Offset(cx, len + h), strokeWidth = 0.8.dp.toPx())
    drawCircle(color, 2.dp.toPx(), Offset(cx, len + h * 0.5f))
}

private fun DrawScope.drawCrescent(center: Offset, color: Color) {
    val r = 11.dp.toPx()
    val outer = Path().apply { addOval(Rect(center, r)) }
    val inner = Path().apply { addOval(Rect(Offset(center.x + r * 0.45f, center.y - r * 0.2f), r * 0.85f)) }
    drawPath(Path.combine(PathOperation.Difference, outer, inner), color)
}

/** رأس بقوس مدبّب مزدوج ونقش نجمي خفيف وفانوسين وهلال. للاستخدام في مركز القرآن والإعدادات. */
@Composable
fun QuranArchHeader(
    title: String,
    subtitle: String?,
    modifier: Modifier = Modifier,
    onIndex: (() -> Unit)? = null,
    onSearch: (() -> Unit)? = null,
    onSettings: (() -> Unit)? = null
) {
    val p = quranPalette()
    val top = if (p.dark) Color(0xFF2E2418) else Color(0xFFE9D7AC)
    Box(
        modifier.fillMaxWidth().height(236.dp)
            .background(Brush.verticalGradient(listOf(top, p.bg)))
    ) {
        Canvas(Modifier.fillMaxSize()) {
            drawStarPattern(p.goldBright.copy(alpha = if (p.dark) 0.10f else 0.16f))
            drawArch(p.goldBright.copy(alpha = 0.9f))
            drawLantern(size.width * 0.27f, p.goldBright)
            drawLantern(size.width * 0.73f, p.goldBright)
            drawCrescent(Offset(size.width / 2, size.height * 0.20f), p.goldBright)
        }
        Column(
            Modifier.align(Alignment.BottomCenter).padding(bottom = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(title, style = MaterialTheme.typography.headlineMedium, color = p.text)
            if (subtitle != null) {
                Text(subtitle, style = MaterialTheme.typography.bodyMedium, color = p.gold)
            }
        }
        Row(
            Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            if (onIndex != null) {
                Surface(
                    onClick = onIndex, shape = RoundedCornerShape(50),
                    color = p.card.copy(alpha = 0.85f),
                    border = BorderStroke(1.dp, p.goldBright),
                    modifier = Modifier.height(44.dp)
                ) {
                    Row(
                        Modifier.padding(horizontal = 14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(Icons.AutoMirrored.Filled.MenuBook, null, tint = p.gold, modifier = Modifier.size(20.dp))
                        Text("الفهرس", style = MaterialTheme.typography.labelLarge, color = p.text)
                    }
                }
            }
            Box(Modifier.weight(1f))
            if (onSearch != null) HeaderCircle(Icons.Filled.Search, "بحث في القرآن", onSearch)
            if (onSettings != null) HeaderCircle(Icons.Filled.Settings, "إعدادات المصحف", onSettings)
        }
    }
}

@Composable
private fun HeaderCircle(icon: ImageVector, description: String, onClick: () -> Unit) {
    val p = quranPalette()
    Surface(
        onClick = onClick, shape = CircleShape, color = p.card.copy(alpha = 0.85f),
        border = BorderStroke(1.dp, p.goldBright), modifier = Modifier.size(48.dp)
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(icon, contentDescription = description, tint = p.gold)
        }
    }
}
