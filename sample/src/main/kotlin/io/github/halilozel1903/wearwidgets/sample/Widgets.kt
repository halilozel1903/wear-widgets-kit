package io.github.halilozel1903.wearwidgets.sample

import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import androidx.compose.ui.graphics.Color
import androidx.glance.wear.AssociateWithGlanceWearWidget
import androidx.glance.wear.GlanceWearWidgetService
import io.github.halilozel1903.wearwidgets.TemplateWidget
import io.github.halilozel1903.wearwidgets.WidgetColors
import io.github.halilozel1903.wearwidgets.WidgetTemplate

private fun openApp(context: Context): PendingIntent =
    PendingIntent.getActivity(
        context,
        0,
        Intent(context, MainActivity::class.java),
        PendingIntent.FLAG_IMMUTABLE,
    )

class StepsWidget : TemplateWidget() {
    override val colors = WidgetColors(accent = Color(0xFF7BD88F))
    override suspend fun template(context: Context): WidgetTemplate = DemoData.steps
    override fun onTap(context: Context) = openApp(context)
}

class ReadingWidget : TemplateWidget() {
    override val colors = WidgetColors(accent = Color(0xFFF2B872))
    override suspend fun template(context: Context): WidgetTemplate = DemoData.reading
    override fun onTap(context: Context) = openApp(context)
}

class TemperatureWidget : TemplateWidget() {
    override val colors = WidgetColors(accent = Color(0xFFFF9E80))
    override suspend fun template(context: Context): WidgetTemplate = DemoData.temperature
    override fun onTap(context: Context) = openApp(context)
}

class AgendaWidget : TemplateWidget() {
    override val colors = WidgetColors(accent = Color(0xFFC3A6FF))
    override suspend fun template(context: Context): WidgetTemplate = DemoData.agenda
    override fun onTap(context: Context) = openApp(context)
}

class WaterWidget : TemplateWidget() {
    override val colors = WidgetColors(accent = Color(0xFF6EC6FF))
    override suspend fun template(context: Context): WidgetTemplate = DemoData.water(context)
}

@AssociateWithGlanceWearWidget(StepsWidget::class)
class StepsWidgetService : GlanceWearWidgetService() {
    override val widget = StepsWidget()
}

@AssociateWithGlanceWearWidget(ReadingWidget::class)
class ReadingWidgetService : GlanceWearWidgetService() {
    override val widget = ReadingWidget()
}

@AssociateWithGlanceWearWidget(TemperatureWidget::class)
class TemperatureWidgetService : GlanceWearWidgetService() {
    override val widget = TemperatureWidget()
}

@AssociateWithGlanceWearWidget(AgendaWidget::class)
class AgendaWidgetService : GlanceWearWidgetService() {
    override val widget = AgendaWidget()
}

@AssociateWithGlanceWearWidget(WaterWidget::class)
class WaterWidgetService : GlanceWearWidgetService() {
    override val widget = WaterWidget()
}
