package io.github.halilozel1903.wearwidgets

import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import androidx.glance.wear.core.ContainerInfo
import androidx.glance.wear.core.WearWidgetParams
import androidx.glance.wear.tooling.preview.SquircleAllWidgetPreviewParams
import kotlin.test.Test
import kotlin.test.assertContains
import kotlin.test.assertEquals
import kotlin.test.assertTrue
import kotlinx.coroutines.runBlocking
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class WidgetDocumentTest {

    private val context: Context = RuntimeEnvironment.getApplication()
    private val allParams = SquircleAllWidgetPreviewParams().values.toList()
    private val small = allParams.first { it.containerType == ContainerInfo.CONTAINER_TYPE_SMALL }
    private val large = allParams.first { it.containerType == ContainerInfo.CONTAINER_TYPE_LARGE }

    private val templates =
        listOf(
            WidgetTemplate.Stat("Heart rate", "64 bpm", listOf(62f, 70f, 64f)),
            WidgetTemplate.Stat("Heart rate", "64 bpm"),
            WidgetTemplate.Ring("Steps", "6,240", 0.78f, "of 8,000"),
            WidgetTemplate.Bars("Sleep", "7h 10m", List(12) { WidgetTemplate.Bars.Bar("$it", it.toFloat()) }),
            WidgetTemplate.Rows(List(5) { WidgetTemplate.Rows.Row("Row $it", "Detail $it") }),
            WidgetTemplate.Counter("glasses", 3, goal = 8),
        )

    private fun capture(template: WidgetTemplate, params: WearWidgetParams, tap: PendingIntent? = null) =
        runBlocking {
            object : TemplateWidget() {
                override suspend fun template(context: Context) = template
                override fun onTap(context: Context) = tap
            }.provideWidgetDataAsRawContent(context, params)
        }

    private fun text(template: WidgetTemplate, params: WearWidgetParams) =
        capture(template, params).rcDocument.toString(Charsets.ISO_8859_1)

    @Test
    fun everyTemplateFitsEveryContainer() {
        for (template in templates) for (params in allParams) {
            val size = capture(template, params).rcDocument.size
            // The host refuses documents above 400 KB. Vector widgets stay far below it.
            assertTrue(size in 1..20_000, "$template is $size bytes")
        }
    }

    @Test
    fun smallListShowsOnlyTheFirstRow() {
        val rows = templates.filterIsInstance<WidgetTemplate.Rows>().single()
        assertContains(text(rows, small), "Row 0")
        assertTrue("Row 1" !in text(rows, small))
        assertContains(text(rows, large), "Row 2")
        assertTrue("Row 3" !in text(rows, large))
    }

    @Test
    fun tapsTravelWithTheDocument() {
        val tap = PendingIntent.getActivity(context, 1, Intent("open"), PendingIntent.FLAG_IMMUTABLE)
        val passive = capture(templates.first(), large)
        val active = capture(templates.first(), large, tap)
        assertEquals(0, passive.pendingIntentCount())
        assertEquals(1, active.pendingIntentCount())
    }

    @Test
    fun counterTellsTheAppAboutBothButtons() {
        fun broadcast(code: Int): (Context) -> PendingIntent = {
            PendingIntent.getBroadcast(it, code, Intent("tap"), PendingIntent.FLAG_IMMUTABLE)
        }
        val counter = WidgetTemplate.Counter("glasses", 3, onAdd = broadcast(1), onRemove = broadcast(2))
        assertEquals(2, capture(counter, small).pendingIntentCount())
    }

    private fun androidx.glance.wear.core.WearWidgetRawContent.pendingIntentCount(): Int =
        extras.getBundle("pending_intents")?.size() ?: 0
}
