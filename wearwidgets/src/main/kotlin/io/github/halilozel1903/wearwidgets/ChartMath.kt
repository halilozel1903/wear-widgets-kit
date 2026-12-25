package io.github.halilozel1903.wearwidgets

/** Scales [values] to 0..1 between their own minimum and maximum. A flat line sits in the middle. */
internal fun trendFractions(values: List<Float>): List<Float> {
    if (values.isEmpty()) return emptyList()
    val min = values.min()
    val range = values.max() - min
    return if (range == 0f) values.map { 0.5f } else values.map { (it - min) / range }
}

/** Scales [values] to 0..1 from zero, so bar heights stay comparable. */
internal fun barFractions(values: List<Float>): List<Float> {
    val max = values.maxOrNull() ?: return emptyList()
    return if (max <= 0f) values.map { 0f } else values.map { it / max }
}
