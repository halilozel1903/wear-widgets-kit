package io.github.halilozel1903.wearwidgets.sample

import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import androidx.core.content.edit

/** Keeps today's count, so the widget shows the same number after it is drawn again. */
class WaterStore(context: Context) {
    private val prefs = context.getSharedPreferences("water", Context.MODE_PRIVATE)

    val glasses: Int get() = prefs.getInt(KEY, 3)

    fun change(by: Int) = prefs.edit { putInt(KEY, (glasses + by).coerceAtLeast(0)) }

    companion object {
        const val GOAL = 8
        private const val KEY = "glasses"
    }
}

/** The widget already changed the number on screen. This saves it. */
class WaterReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) =
        WaterStore(context).change(intent.getIntExtra(CHANGE, 0))

    companion object {
        private const val CHANGE = "change"

        fun tap(context: Context, change: Int): PendingIntent =
            PendingIntent.getBroadcast(
                context,
                change,
                Intent(context, WaterReceiver::class.java).putExtra(CHANGE, change),
                PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT,
            )
    }
}
