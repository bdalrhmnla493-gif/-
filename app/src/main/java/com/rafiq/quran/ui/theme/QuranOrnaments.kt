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
import androidx.compose.foundation.layout.heightIn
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
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/** زخارف أركان اختيارية للاستخدام المحدود، ولا تُطبّق تلقائيًا على كل بطاقة. */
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
    val inner: @Composable () -> Unit = {
        Column(Modifier.padding(padding), content = content)
    }
    if (onClick != null) {
        Surface(
            onClick = onClick,
            shape = RoundedCornerShape(20.dp),
            color = p.card,
            border = BorderStroke(1.dp, p.border),
            shadowElevation = 1.dp,
            modifier = modifier.fillMaxWidth(),
            content = inner
        )
    } else {
        Surface(
            shape = RoundedCornerShape(20.dp),
            color = p.card,
            border = BorderStroke(1.dp, p.border),
            shadowElevation = 1.dp,
            modifier = modifier.fillMaxWidth(),
            content = inner
        )
    }
}

/** فاصل هندسي هادئ: خطان رفيعان ومعين صغير. */
@Composable
fun GeometricDivider(modifier: Modifier = Modifier) {
    val p = quranPalette()
    Canvas(modifier.fillMaxWidth().height(10.dp)) {
        val cy = size.height / 2
        val cx = size.width / 2
        val gap = 8.dp.toPx()
        drawLine(p.border, Offset(0f, cy), Offset(cx - gap, cy), 1.dp.toPx())
        drawLine(p.border, Offset(cx + gap, cy), Offset(size.width, cy), 1.dp.toPx())
        val d = 3.dp.toPx()
        val diamond = Path().apply {
            moveTo(cx, cy - d)
            lineTo(cx + d, cy)
            lineTo(cx, cy + d)
            lineTo(cx - d, cy)
            close()
        }
        drawPath(diamond, p.goldBright)
    }
}

/** عنوان قسم بخطين هادئين على الجانبين. */
@Composable
fun OrnamentTitle(text: String, modifier: Modifier = Modifier) {
    val p = quranPalette()
    Row(
        modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Box(Modifier.weight(1f).height(1.dp).background(p.border.copy(alpha = 0.55f)))
        Text(text, style = MaterialTheme.typography.titleMedium, color = p.gold)
        Box(Modifier.weight(1f).height(1.dp).background(p.border.copy(alpha = 0.55f)))
    }
}

private fun DrawScope.drawArch(color: Color) {
    val cx = size.width / 2
    val half = size.width * 0.28f
    val baseY = size.height * 0.9f
    val apexY = size.height * 0.16f
    fun arch(inset: Float) = Path().apply {
        moveTo(cx - half + inset, baseY)
        lineTo(cx - half + inset, size.height * 0.54f)
        quadraticTo(cx - half + inset, size.height * 0.25f + inset, cx, apexY + inset)
        quadraticTo(cx + half - inset, size.height * 0.25f + inset, cx + half - inset, size.height * 0.54f)
        lineTo(cx + half - inset, baseY)
    }
    drawPath(arch(0f), color, style = Stroke(1.5.dp.toPx(), cap = StrokeCap.Round))
    drawPath(arch(6.dp.toPx()), color.copy(alpha = color.alpha * 0.45f), style = Stroke(0.8.dp.toPx()))
}

/** رأس مصحف هادئ؛ مساحة مرنة تستوعب تكبير النص. */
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
    Box(
        modifier.fillMaxWidth().heightIn(min = 168.dp)
            .background(Brush.verticalGradient(listOf(p.bgDeep, p.bg)))
    ) {
        Canvas(Modifier.fillMaxSize()) {
            drawArch(p.goldBright.copy(alpha = if (p.dark) 0.42f else 0.30f))
        }
        Column(
            Modifier.align(Alignment.BottomCenter).padding(start = 16.dp, end = 16.dp, bottom = 18.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(title, style = MaterialTheme.typography.headlineSmall, color = p.text)
            if (subtitle != null) {
                Text(subtitle, style = MaterialTheme.typography.bodyMedium, color = p.muted)
            }
        }
        Row(
            Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            if (onIndex != null) {
                Surface(
                    onClick = onIndex,
                    shape = RoundedCornerShape(50),
                    color = p.card,
                    border = BorderStroke(1.dp, p.border),
                    modifier = Modifier.heightIn(min = 48.dp)
                ) {
                    Row(
                        Modifier.padding(horizontal = 14.dp, vertical = 4.dp),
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
        onClick = onClick,
        shape = CircleShape,
        color = p.card,
        border = BorderStroke(1.dp, p.border),
        modifier = Modifier.size(48.dp)
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(icon, contentDescription = description, tint = p.gold)
        }
    }
}
