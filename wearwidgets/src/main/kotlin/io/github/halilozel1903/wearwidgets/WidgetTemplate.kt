package io.github.halilozel1903.wearwidgets

import android.app.PendingIntent
import android.content.Context

/** What a widget shows. Each template lays itself out for the small and the large container. */
public sealed interface WidgetTemplate {

    /**
     * One number with a trend line next to it (small) or below it (large).
     *
     * @param trend values from oldest to newest. Fewer than two values draw no line.
     */
    public data class Stat(
        val label: String,
        val value: String,
        val trend: List<Float> = emptyList(),
    ) : WidgetTemplate {
        init {
            require(trend.all { it.isFinite() }) { "trend values must be finite" }
        }
    }

    /**
     * Progress toward a goal as a ring.
     *
     * @param progress 0 to 1. Values outside are drawn as an empty or a full ring.
     * @param caption a short second line, for example "of 8,000 steps".
     */
    public data class Ring(
        val label: String,
        val value: String,
        val progress: Float,
        val caption: String? = null,
    ) : WidgetTemplate {
        init {
            require(progress.isFinite()) { "progress must be finite" }
        }
    }

    /**
     * A small bar chart, such as the last seven days.
     *
     * @param highlighted index of the bar drawn in the accent color. The rest are dimmed.
     */
    public data class Bars(
        val label: String,
        val value: String,
        val bars: List<Bar>,
        val highlighted: Int = bars.lastIndex,
    ) : WidgetTemplate {
        init {
            require(bars.size in 1..MAX_BARS) { "a widget fits 1 to $MAX_BARS bars, got ${bars.size}" }
        }

        public data class Bar(val label: String, val value: Float) {
            init {
                require(value.isFinite() && value >= 0f) { "bar values must be zero or more" }
            }
        }

        public companion object {
            public const val MAX_BARS: Int = 12
        }
    }

    /** A short list. The small container shows the first row, the large one shows three. */
    public data class Rows(val rows: List<Row>) : WidgetTemplate {
        init {
            require(rows.isNotEmpty()) { "rows must not be empty" }
        }

        public data class Row(val title: String, val detail: String)
    }

    /**
     * A number with minus and plus buttons.
     *
     * The number changes on the watch face side as soon as a button is tapped, without waiting for
     * your app. [onAdd] and [onRemove] tell your app about the tap so it can save the new value.
     *
     * @param goal draws a progress bar in the large container when set.
     */
    public data class Counter(
        val label: String,
        val value: Int,
        val step: Int = 1,
        val goal: Int? = null,
        val onAdd: ((Context) -> PendingIntent)? = null,
        val onRemove: ((Context) -> PendingIntent)? = null,
    ) : WidgetTemplate {
        init {
            require(value >= 0) { "value must be zero or more" }
            require(step > 0) { "step must be positive" }
            require(goal == null || goal > 0) { "goal must be positive" }
        }
    }
}
