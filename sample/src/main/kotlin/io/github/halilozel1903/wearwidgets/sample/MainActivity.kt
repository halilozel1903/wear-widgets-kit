package io.github.halilozel1903.wearwidgets.sample

import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.pager.VerticalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.glance.wear.core.ContainerInfo
import androidx.glance.wear.core.WearWidgetParams
import androidx.glance.wear.tooling.preview.SquircleAllWidgetPreviewParams
import androidx.glance.wear.tooling.preview.WearWidgetPreview
import io.github.halilozel1903.wearwidgets.TemplateWidget

/** Shows the same widget documents the watch gets, one template per page. Swipe up for the next. */
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val scene = intent.getStringExtra("scene")
        setContent { Gallery(scene) }
    }
}

private class GalleryPage(
    val scene: String,
    val title: String,
    val containerType: Int,
    val widgets: List<TemplateWidget>,
)

private val pages =
    listOf(
        GalleryPage("ring", "Ring", ContainerInfo.CONTAINER_TYPE_LARGE, listOf(StepsWidget())),
        GalleryPage("bars", "Bars", ContainerInfo.CONTAINER_TYPE_LARGE, listOf(ReadingWidget())),
        GalleryPage("counter", "Counter", ContainerInfo.CONTAINER_TYPE_LARGE, listOf(WaterWidget())),
        GalleryPage("stat", "Stat", ContainerInfo.CONTAINER_TYPE_LARGE, listOf(TemperatureWidget())),
        GalleryPage("rows", "Rows", ContainerInfo.CONTAINER_TYPE_LARGE, listOf(AgendaWidget())),
        GalleryPage(
            "small", "Small", ContainerInfo.CONTAINER_TYPE_SMALL, listOf(StepsWidget(), WaterWidget()),
        ),
        GalleryPage(
            "small-charts", "Small charts", ContainerInfo.CONTAINER_TYPE_SMALL,
            listOf(ReadingWidget(), TemperatureWidget()),
        ),
    )

@Composable
private fun Gallery(scene: String?) {
    val pager = rememberPagerState(pages.indexOfFirst { it.scene == scene }.coerceAtLeast(0)) { pages.size }
    VerticalPager(pager, Modifier.fillMaxSize().background(Color.Black)) { index ->
        val page = pages[index]
        Column(
            Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterVertically),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(page.title, color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
            page.widgets.forEach { Widget(it, page.containerType) }
            Text("In-app gallery", color = Color(0xFF9AA0AC), fontSize = 11.sp)
        }
    }
    LaunchedEffect(pager.settledPage) {
        // The widgets draw from the second frame on.
        repeat(10) { withFrameNanos { } }
        Log.i("SampleScene", "SCENE_READY ${pages[pager.settledPage].scene}")
    }
}

@Composable
private fun Widget(widget: TemplateWidget, containerType: Int) {
    val params: WearWidgetParams = remember(containerType) {
        SquircleAllWidgetPreviewParams().values.first { it.containerType == containerType }
    }
    WearWidgetPreview(widget, params, Modifier.clip(RoundedCornerShape(params.cornerRadiusDp.dp)))
}
