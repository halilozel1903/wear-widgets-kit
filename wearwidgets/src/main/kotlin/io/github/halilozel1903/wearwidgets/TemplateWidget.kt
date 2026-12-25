package io.github.halilozel1903.wearwidgets

import android.app.PendingIntent
import android.content.Context
import androidx.glance.wear.GlanceWearWidget
import androidx.glance.wear.WearWidgetData
import androidx.glance.wear.core.WearWidgetParams

/**
 * A Wear OS widget that shows a [WidgetTemplate].
 *
 * Return the template from [template] and register the widget with a
 * [androidx.glance.wear.GlanceWearWidgetService]. When your data changes, call [triggerUpdateAll].
 */
public abstract class TemplateWidget : GlanceWearWidget() {

    /** Colors of the widget. */
    public open val colors: WidgetColors = WidgetColors()

    /** Loads the data and returns what to show. */
    public abstract suspend fun template(context: Context): WidgetTemplate

    /** What a tap on the widget opens, usually your activity. Null makes the widget passive. */
    public open fun onTap(context: Context): PendingIntent? = null

    final override suspend fun provideWidgetData(
        context: Context,
        params: WearWidgetParams,
    ): WearWidgetData = template(context).toDocument(params, colors, onTap(context))
}
