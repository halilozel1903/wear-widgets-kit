package io.github.halilozel1903.wearwidgets

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color

/** Colors of a widget. Widgets sit on a dark surface, so keep [background] dark. */
@Immutable
public data class WidgetColors(
    val background: Color = Color(0xFF1B1D22),
    val content: Color = Color(0xFFF4F5F7),
    val muted: Color = Color(0xFFA9AFBA),
    val accent: Color = Color(0xFF8AB4F8),
    val onAccent: Color = Color(0xFF10131A),
    /** Unfilled part of rings and bars. */
    val track: Color = Color(0xFF383C45),
)
