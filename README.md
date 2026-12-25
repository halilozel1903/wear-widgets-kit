<p align="center">
  <img src="docs/banner.svg" alt="A round watch showing a progress ring widget and a bar chart widget" width="100%">
</p>

<p align="center">
  <a href="https://github.com/halilozel1903/wear-widgets-kit/actions/workflows/ci.yml"><img src="https://github.com/halilozel1903/wear-widgets-kit/actions/workflows/ci.yml/badge.svg" alt="CI"></a>
  <a href="https://jitpack.io/#halilozel1903/wear-widgets-kit"><img src="https://jitpack.io/v/halilozel1903/wear-widgets-kit.svg" alt="JitPack"></a>
  <img src="https://img.shields.io/badge/Kotlin-2.5-7F52FF?logo=kotlin&logoColor=white" alt="Kotlin 2.5">
  <img src="https://img.shields.io/badge/minSdk-30-3DDC84?logo=android&logoColor=white" alt="minSdk 30">
  <img src="https://img.shields.io/badge/Glance%20Wear-1.0.0--alpha25-F29900" alt="Glance Wear alpha">
  <a href="LICENSE"><img src="https://img.shields.io/badge/license-MIT-blue" alt="MIT License"></a>
</p>

**wear-widgets-kit** has ready-made widgets for Wear OS 7, built with Glance Wear and Remote Compose. Return a template with your numbers and the widget lays itself out for the small and the large size: a stat with a trend line, a progress ring, a bar chart, a short list or a counter.

```kotlin
class StepsWidget : TemplateWidget() {
    override suspend fun template(context: Context) =
        WidgetTemplate.Ring("Steps", "6,240", progress = 0.78f, caption = "of 8,000")
}
```

> Glance Wear is still in alpha, so its API can change between versions. This release is built with `1.0.0-alpha25`.

## Screenshots

> **Captured in an in-app gallery, not on the watch's widget surface.** The sample draws the same widget documents the watch gets inside its own screen, and CI captures it on a Wear OS emulator. All numbers and names are demo data.

| Ring | Bars | Counter |
| :---: | :---: | :---: |
| <img src="docs/screenshots/gallery-ring.png" alt="A ring at 78 percent next to 6,240 steps of 8,000" width="220"> | <img src="docs/screenshots/gallery-bars.png" alt="Seven bars for the days of the week with the last one highlighted" width="220"> | <img src="docs/screenshots/gallery-counter.png" alt="Three glasses with minus and plus buttons and a progress bar" width="220"> |

| Stat | Rows | Small size |
| :---: | :---: | :---: |
| <img src="docs/screenshots/gallery-stat.png" alt="18 degrees with a trend line below it" width="220"> | <img src="docs/screenshots/gallery-rows.png" alt="Three upcoming events with time and place" width="220"> | <img src="docs/screenshots/gallery-small.png" alt="A small ring widget above a small counter widget" width="220"> |

## Installation

Add JitPack to `settings.gradle.kts`:

```kotlin
dependencyResolutionManagement {
    repositories {
        google()
        mavenCentral()
        maven("https://jitpack.io")
    }
}
```

Then add the dependency to your watch app. It needs `compileSdk` 37.2 or newer:

```kotlin
dependencies {
    implementation("com.github.halilozel1903.wear-widgets-kit:wear-widgets-kit:1.0.0")
}
```

## Set up a widget

**1. Write the widget and its service**

```kotlin
class StepsWidget(private val steps: StepsRepository = StepsRepository()) : TemplateWidget() {
    override val colors = WidgetColors(accent = Color(0xFF7BD88F))

    override suspend fun template(context: Context): WidgetTemplate {
        val today = steps.today()
        return WidgetTemplate.Ring("Steps", "%,d".format(today.count), today.count / today.goal.toFloat())
    }

    override fun onTap(context: Context) = PendingIntent.getActivity(
        context, 0, Intent(context, MainActivity::class.java), PendingIntent.FLAG_IMMUTABLE,
    )
}

@AssociateWithGlanceWearWidget(StepsWidget::class)
class StepsWidgetService : GlanceWearWidgetService() {
    override val widget = StepsWidget()
}
```

**2. Describe it** in `res/xml/steps_widget.xml`:

```xml
<wearwidget-provider
    description="@string/steps_description"
    icon="@drawable/ic_steps"
    label="@string/steps_label"
    preferredType="@integer/glance_wear_container_type_large">
    <container
        previewImage="@drawable/steps_small"
        type="@integer/glance_wear_container_type_small" />
    <container
        previewImage="@drawable/steps_large"
        type="@integer/glance_wear_container_type_large" />
</wearwidget-provider>
```

**3. Register the service** in the manifest:

```xml
<service
    android:name=".StepsWidgetService"
    android:exported="true"
    android:icon="@drawable/ic_steps"
    android:label="@string/steps_label"
    android:permission="com.google.android.wearable.permission.BIND_TILE_PROVIDER">
    <intent-filter>
        <action android:name="androidx.glance.wear.action.BIND_WIDGET_PROVIDER" />
        <action android:name="androidx.wear.tiles.action.BIND_TILE_PROVIDER" />
    </intent-filter>
    <meta-data
        android:name="androidx.glance.wear.widget.provider"
        android:resource="@xml/steps_widget" />
</service>
```

**4. Update it** when your data changes:

```kotlin
StepsWidget().triggerUpdateAll(context)
```

## Templates

```kotlin
WidgetTemplate.Stat("Outside", "18°", trend = listOf(11f, 12f, 14.5f, 19f, 18f))

WidgetTemplate.Bars("Reading", "42 min", bars = week.map { WidgetTemplate.Bars.Bar(it.day, it.minutes) })

WidgetTemplate.Rows(events.map { WidgetTemplate.Rows.Row(it.title, "${it.time}, ${it.place}") })

WidgetTemplate.Counter("glasses", value = 3, goal = 8, onAdd = ::addIntent, onRemove = ::removeIntent)
```

The counter changes its number on the watch as soon as a button is tapped, before your app wakes up. `onAdd` and `onRemove` send your app a `PendingIntent` so it can save the new value.

## API

| API | What it does |
| --- | --- |
| `TemplateWidget` | Override `template(context)`, and `colors` and `onTap(context)` if you need them |
| `WidgetTemplate` | `Stat`, `Ring`, `Bars` (up to 12), `Rows` (one in small, three in large) and `Counter` |
| `WidgetColors` | `background`, `content`, `muted`, `accent`, `onAccent`, `track` |
| `WidgetTemplate.toDocument(params, colors, onTap)` | The widget document, for your own `GlanceWearWidget` |

## Sample app

`./gradlew :sample:installDebug` installs a gallery with every template, plus five widgets you can add to the watch.

## License

MIT, see [LICENSE](LICENSE).
