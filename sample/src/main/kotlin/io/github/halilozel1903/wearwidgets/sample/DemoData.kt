package io.github.halilozel1903.wearwidgets.sample

import android.content.Context
import io.github.halilozel1903.wearwidgets.WidgetTemplate

/** Made-up numbers for the demo. A real app loads these from its own database or from Health Services. */
object DemoData {
    val steps = WidgetTemplate.Ring("Steps", "6,240", progress = 0.78f, caption = "of 8,000")

    val temperature =
        WidgetTemplate.Stat(
            label = "Outside",
            value = "18°",
            trend = listOf(11f, 10f, 10.5f, 12f, 14.5f, 17f, 19f, 19.5f, 18f),
        )

    val reading =
        WidgetTemplate.Bars(
            label = "Reading",
            value = "42 min",
            bars = listOf(18, 25, 0, 32, 12, 38, 42).zip(listOf("M", "T", "W", "T", "F", "S", "S")) { minutes, day ->
                WidgetTemplate.Bars.Bar(day, minutes.toFloat())
            },
        )

    val agenda =
        WidgetTemplate.Rows(
            listOf(
                WidgetTemplate.Rows.Row("Pottery class", "10:30, Studio 2"),
                WidgetTemplate.Rows.Row("Lunch with Ada", "13:00, Harbor Cafe"),
                WidgetTemplate.Rows.Row("Train home", "17:45, Platform 4"),
            )
        )

    fun water(context: Context) =
        WidgetTemplate.Counter(
            label = "glasses",
            value = WaterStore(context).glasses,
            goal = WaterStore.GOAL,
            onAdd = { WaterReceiver.tap(it, +1) },
            onRemove = { WaterReceiver.tap(it, -1) },
        )
}
