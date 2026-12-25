package io.github.halilozel1903.wearwidgets

import android.app.PendingIntent
import android.content.Context
import androidx.compose.remote.creation.compose.action.RemoteAction
import androidx.compose.remote.creation.compose.action.combinedAction
import androidx.compose.remote.creation.compose.action.rememberPendingIntentAction
import androidx.compose.remote.creation.compose.action.valueChangeAction
import androidx.compose.remote.creation.compose.layout.RemoteAlignment
import androidx.compose.remote.creation.compose.layout.RemoteArrangement
import androidx.compose.remote.creation.compose.layout.RemoteBox
import androidx.compose.remote.creation.compose.layout.RemoteCanvas
import androidx.compose.remote.creation.compose.layout.RemoteColumn
import androidx.compose.remote.creation.compose.layout.RemoteComposable
import androidx.compose.remote.creation.compose.layout.RemoteCornerRadius
import androidx.compose.remote.creation.compose.layout.RemoteOffset
import androidx.compose.remote.creation.compose.layout.RemoteRow
import androidx.compose.remote.creation.compose.layout.RemoteSize
import androidx.compose.remote.creation.compose.modifier.RemoteModifier
import androidx.compose.remote.creation.compose.modifier.background
import androidx.compose.remote.creation.compose.modifier.clickable
import androidx.compose.remote.creation.compose.modifier.fillMaxSize
import androidx.compose.remote.creation.compose.modifier.fillMaxWidth
import androidx.compose.remote.creation.compose.modifier.height
import androidx.compose.remote.creation.compose.modifier.size
import androidx.compose.remote.creation.compose.modifier.width
import androidx.compose.remote.creation.compose.shapes.RemoteCircleShape
import androidx.compose.remote.creation.compose.state.MutableRemoteInt
import androidx.compose.remote.creation.compose.state.RemotePaint
import androidx.compose.remote.creation.compose.state.RemotePaintingStyle
import androidx.compose.remote.creation.compose.state.RemoteString
import androidx.compose.remote.creation.compose.state.RemoteStrokeCap
import androidx.compose.remote.creation.compose.state.clamp
import androidx.compose.remote.creation.compose.state.max
import androidx.compose.remote.creation.compose.state.rc
import androidx.compose.remote.creation.compose.state.rdp
import androidx.compose.remote.creation.compose.state.rf
import androidx.compose.remote.creation.compose.state.ri
import androidx.compose.remote.creation.compose.state.rs
import androidx.compose.remote.creation.compose.state.rsp
import androidx.compose.remote.creation.compose.text.RemoteFontWeight
import androidx.compose.remote.creation.compose.text.RemoteTextAlign
import androidx.compose.remote.creation.compose.text.RemoteTextOverflow
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.Color
import androidx.glance.wear.WearWidgetDocument
import androidx.glance.wear.core.ContainerInfo
import androidx.glance.wear.core.WearWidgetParams
import androidx.wear.compose.remote.material3.RemoteText

/**
 * Lays the template out as a widget document, for widgets that extend
 * [androidx.glance.wear.GlanceWearWidget] directly instead of [TemplateWidget].
 */
public fun WidgetTemplate.toDocument(
    params: WearWidgetParams,
    colors: WidgetColors = WidgetColors(),
    onTap: PendingIntent? = null,
): WearWidgetDocument {
    val large = params.containerType == ContainerInfo.CONTAINER_TYPE_LARGE
    return WearWidgetDocument(
        background = { RemoteBox(RemoteModifier.fillMaxSize().background(colors.background.rc)) },
        content = { TemplateContent(this, colors, large, params.heightDp, onTap) },
    )
}

@RemoteComposable
@Composable
private fun TemplateContent(
    template: WidgetTemplate,
    colors: WidgetColors,
    large: Boolean,
    heightDp: Float,
    onTap: PendingIntent?,
) {
    val root =
        if (onTap == null) RemoteModifier.fillMaxSize()
        else RemoteModifier.fillMaxSize().clickable(rememberPendingIntentAction { onTap })
    RemoteBox(root, contentAlignment = RemoteAlignment.Center) {
        when (template) {
            is WidgetTemplate.Stat -> if (large) StatLarge(template, colors) else StatSmall(template, colors)
            is WidgetTemplate.Ring -> RingContent(template, colors, large, heightDp)
            is WidgetTemplate.Bars -> if (large) BarsLarge(template, colors) else BarsSmall(template, colors)
            is WidgetTemplate.Rows -> RowsContent(template, colors, if (large) 3 else 1)
            is WidgetTemplate.Counter -> CounterContent(template, colors, large)
        }
    }
}

// Stat

@RemoteComposable
@Composable
private fun StatSmall(stat: WidgetTemplate.Stat, colors: WidgetColors) {
    RemoteRow(RemoteModifier.fillMaxSize(), verticalAlignment = RemoteAlignment.CenterVertically) {
        RemoteColumn(RemoteModifier.weight(1f.rf)) {
            Label(stat.label, colors)
            Value(stat.value, colors, 20)
        }
        if (stat.trend.size > 1) TrendLine(stat.trend, colors, RemoteModifier.width(64.rdp).height(30.rdp))
    }
}

@RemoteComposable
@Composable
private fun StatLarge(stat: WidgetTemplate.Stat, colors: WidgetColors) {
    RemoteColumn(RemoteModifier.fillMaxSize()) {
        Label(stat.label, colors)
        Value(stat.value, colors, 28)
        if (stat.trend.size > 1) {
            RemoteBox(RemoteModifier.height(6.rdp))
            TrendLine(stat.trend, colors, RemoteModifier.fillMaxWidth().weight(1f.rf))
        }
    }
}

@RemoteComposable
@Composable
private fun TrendLine(trend: List<Float>, colors: WidgetColors, modifier: RemoteModifier) {
    val fractions = trendFractions(trend)
    RemoteCanvas(modifier) {
        val inset = 4.rdp.toPx()
        val spanX = width - inset * 2f
        val spanY = height - inset * 2f
        val points =
            fractions.mapIndexed { index, fraction ->
                RemoteOffset(
                    inset + spanX * (index / fractions.lastIndex.toFloat()),
                    inset + spanY * (1f - fraction),
                )
            }
        val line = RemotePaint {
            color = colors.accent.rc
            style = RemotePaintingStyle.Stroke
            strokeWidth = 2.5f.rdp.toPx()
            strokeCap = RemoteStrokeCap.Round
        }
        for (i in 1..points.lastIndex) drawLine(line, points[i - 1], points[i])
        drawCircle(RemotePaint { color = colors.content.rc }, 3.5f.rdp.toPx(), points.last())
    }
}

// Ring

@RemoteComposable
@Composable
private fun RingContent(ring: WidgetTemplate.Ring, colors: WidgetColors, large: Boolean, heightDp: Float) {
    val diameter = if (large) minOf(heightDp, 92f) else heightDp
    RemoteRow(RemoteModifier.fillMaxSize(), verticalAlignment = RemoteAlignment.CenterVertically) {
        RemoteBox(RemoteModifier.size(diameter.rdp), contentAlignment = RemoteAlignment.Center) {
            Ring(ring.progress.coerceIn(0f, 1f), colors, if (large) 9f else 5f)
            if (large) Value("${(ring.progress.coerceIn(0f, 1f) * 100).toInt()}%", colors, 18)
        }
        RemoteBox(RemoteModifier.width(10.rdp))
        RemoteColumn(RemoteModifier.weight(1f.rf)) {
            Label(ring.label, colors)
            Value(ring.value, colors, if (large) 22 else 18)
            if (large && ring.caption != null) Label(ring.caption, colors, maxLines = 2)
        }
    }
}

@RemoteComposable
@Composable
private fun Ring(progress: Float, colors: WidgetColors, thickness: Float) {
    RemoteCanvas(RemoteModifier.fillMaxSize()) {
        val stroke = thickness.rdp.toPx()
        val topLeft = RemoteOffset(stroke / 2f, stroke / 2f)
        val size = RemoteSize(width - stroke, height - stroke)
        fun arc(arcColor: Color, sweep: Float) =
            drawArc(
                paint = RemotePaint {
                    color = arcColor.rc
                    style = RemotePaintingStyle.Stroke
                    strokeWidth = stroke
                    strokeCap = RemoteStrokeCap.Round
                },
                startAngle = (-90f).rf,
                sweepAngle = sweep.rf,
                useCenter = false,
                topLeft = topLeft,
                size = size,
            )
        arc(colors.track, 360f)
        if (progress > 0f) arc(colors.accent, 360f * progress)
    }
}

// Bars

@RemoteComposable
@Composable
private fun BarsSmall(bars: WidgetTemplate.Bars, colors: WidgetColors) {
    RemoteRow(RemoteModifier.fillMaxSize(), verticalAlignment = RemoteAlignment.CenterVertically) {
        RemoteColumn(RemoteModifier.weight(1f.rf)) {
            Label(bars.label, colors)
            Value(bars.value, colors, 20)
        }
        BarCanvas(bars, colors, RemoteModifier.width(68.rdp).height(36.rdp))
    }
}

@RemoteComposable
@Composable
private fun BarsLarge(bars: WidgetTemplate.Bars, colors: WidgetColors) {
    RemoteColumn(RemoteModifier.fillMaxSize()) {
        RemoteRow(RemoteModifier.fillMaxWidth(), verticalAlignment = RemoteAlignment.CenterVertically) {
            Label(bars.label, colors, RemoteModifier.weight(1f.rf))
            Value(bars.value, colors, 18)
        }
        RemoteBox(RemoteModifier.height(6.rdp))
        BarCanvas(bars, colors, RemoteModifier.fillMaxWidth().weight(1f.rf))
        RemoteBox(RemoteModifier.height(3.rdp))
        RemoteRow(RemoteModifier.fillMaxWidth()) {
            bars.bars.forEachIndexed { index, bar ->
                RemoteText(
                    text = bar.label.rs,
                    modifier = RemoteModifier.weight(1f.rf),
                    color = (if (index == bars.highlighted) colors.content else colors.muted).rc,
                    fontSize = 10.rsp,
                    textAlign = RemoteTextAlign.Center,
                    maxLines = 1,
                )
            }
        }
    }
}

@RemoteComposable
@Composable
private fun BarCanvas(bars: WidgetTemplate.Bars, colors: WidgetColors, modifier: RemoteModifier) {
    val fractions = barFractions(bars.bars.map { it.value })
    RemoteCanvas(modifier) {
        val slot = width / fractions.size.toFloat()
        val barWidth = slot * 0.62f
        val radius = RemoteCornerRadius(barWidth / 2f)
        fractions.forEachIndexed { index, fraction ->
            // An empty day still shows a dot, so the chart keeps its rhythm.
            val barHeight = max(height * fraction, barWidth)
            drawRoundRect(
                paint = RemotePaint {
                    color = (if (index == bars.highlighted) colors.accent else colors.track).rc
                },
                topLeft = RemoteOffset(slot * index.toFloat() + (slot - barWidth) / 2f, height - barHeight),
                size = RemoteSize(barWidth, barHeight),
                cornerRadius = radius,
            )
        }
    }
}

// Rows

@RemoteComposable
@Composable
private fun RowsContent(rows: WidgetTemplate.Rows, colors: WidgetColors, limit: Int) {
    RemoteColumn(
        RemoteModifier.fillMaxSize(),
        verticalArrangement = RemoteArrangement.SpaceEvenly,
    ) {
        rows.rows.take(limit).forEachIndexed { index, row ->
            RemoteRow(RemoteModifier.fillMaxWidth(), verticalAlignment = RemoteAlignment.CenterVertically) {
                // The first row is the one that matters now, so it gets the accent.
                RemoteBox(
                    RemoteModifier.width(4.rdp).height(26.rdp)
                        .background((if (index == 0) colors.accent else colors.track).rc, RemoteCircleShape)
                )
                RemoteBox(RemoteModifier.width(8.rdp))
                RemoteColumn(RemoteModifier.weight(1f.rf)) {
                    Text(row.title.rs, colors.content, 14, RemoteFontWeight.SemiBold)
                    Label(row.detail, colors)
                }
            }
        }
    }
}

// Counter

@RemoteComposable
@Composable
private fun CounterContent(counter: WidgetTemplate.Counter, colors: WidgetColors, large: Boolean) {
    val count = remember(counter.value) { MutableRemoteInt(counter.value) }
    val add = counterAction(valueChangeAction(count, count + counter.step), counter.onAdd)
    val remove = counterAction(
        valueChangeAction(count, max(count - counter.step, 0.ri)),
        counter.onRemove,
    )
    val button = if (large) 44 else 36
    RemoteColumn(RemoteModifier.fillMaxSize(), verticalArrangement = RemoteArrangement.Center) {
        RemoteRow(RemoteModifier.fillMaxWidth(), verticalAlignment = RemoteAlignment.CenterVertically) {
            RoundButton(plus = false, button, colors.track, colors.content, remove)
            RemoteColumn(
                RemoteModifier.weight(1f.rf),
                horizontalAlignment = RemoteAlignment.CenterHorizontally,
            ) {
                Text(count.toRemoteString(), colors.content, if (large) 30 else 20, RemoteFontWeight.Bold)
                Label(counter.label, colors)
            }
            RoundButton(plus = true, button, colors.accent, colors.onAccent, add)
        }
        if (large && counter.goal != null) {
            RemoteBox(RemoteModifier.height(14.rdp))
            RemoteCanvas(RemoteModifier.fillMaxWidth().height(8.rdp)) {
                val radius = RemoteCornerRadius(height / 2f)
                val filled = clamp(count.toRemoteFloat() / counter.goal.toFloat(), 0f, 1f)
                drawRoundRect(RemotePaint { color = colors.track.rc }, cornerRadius = radius)
                drawRoundRect(
                    paint = RemotePaint { color = colors.accent.rc },
                    size = RemoteSize(width * filled, height),
                    cornerRadius = radius,
                )
            }
        }
    }
}

@RemoteComposable
@Composable
private fun counterAction(change: RemoteAction, notify: ((Context) -> PendingIntent)?): RemoteAction =
    if (notify == null) change else combinedAction(change, rememberPendingIntentAction(pendingIntent = notify))

@RemoteComposable
@Composable
private fun RoundButton(plus: Boolean, sizeDp: Int, fill: Color, icon: Color, action: RemoteAction) {
    RemoteCanvas(RemoteModifier.size(sizeDp.rdp).clickable(action)) {
        drawCircle(RemotePaint { color = fill.rc }, width / 2f)
        val stroke = RemotePaint {
            color = icon.rc
            style = RemotePaintingStyle.Stroke
            strokeWidth = 2.5f.rdp.toPx()
            strokeCap = RemoteStrokeCap.Round
        }
        val arm = width * 0.18f
        drawLine(stroke, RemoteOffset(center.x - arm, center.y), RemoteOffset(center.x + arm, center.y))
        if (plus) {
            drawLine(stroke, RemoteOffset(center.x, center.y - arm), RemoteOffset(center.x, center.y + arm))
        }
    }
}

// Text

@RemoteComposable
@Composable
private fun Label(
    text: String,
    colors: WidgetColors,
    modifier: RemoteModifier = RemoteModifier,
    maxLines: Int = 1,
) = Text(text.rs, colors.muted, 12, RemoteFontWeight.Medium, modifier, maxLines)

@RemoteComposable
@Composable
private fun Value(text: String, colors: WidgetColors, sizeSp: Int) =
    Text(text.rs, colors.content, sizeSp, RemoteFontWeight.Bold)

@RemoteComposable
@Composable
private fun Text(
    text: RemoteString,
    color: Color,
    sizeSp: Int,
    weight: RemoteFontWeight,
    modifier: RemoteModifier = RemoteModifier,
    maxLines: Int = 1,
) = RemoteText(
    text = text,
    modifier = modifier,
    color = color.rc,
    fontSize = sizeSp.rsp,
    fontWeight = weight,
    overflow = RemoteTextOverflow.Ellipsis,
    maxLines = maxLines,
)
