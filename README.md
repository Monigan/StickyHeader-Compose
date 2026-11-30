# Sticky Avatar

[Русская версия](README.ru.md)

Sticky Avatar is a Compose Multiplatform chat list that keeps one avatar at the bottom of each visible group of consecutive messages from the same sender. The avatar follows its group as you scroll, so the sender stays visible even when part of the group is offscreen.

The list renders messages lazily. You provide the message bubbles and avatar content, and can use either top-start or bottom-start scrolling.

## Supported platforms

| Platform | Target |
| --- | --- |
| Android | API 23 and up |
| iPhone and iPad | `iosArm64` |
| iOS Simulator on Apple Silicon | `iosSimulatorArm64` |

This release is built with Kotlin 2.2.20 and Compose Multiplatform Foundation 1.9.3.

## Installation

```sh
./gradlew :sticky-avatar:publishToMavenLocal -PunsignedLocalPublication
```

Add `mavenLocal()` to the consuming project's dependency repositories alongside `google()` and `mavenCentral()`. After the public release, the dependency will resolve through `mavenCentral()`.

Add the dependency in `commonMain` of your shared Compose module:

```kotlin
kotlin {
    sourceSets.commonMain.dependencies {
        implementation("io.github.monigan:sticky-avatar:0.1.0")
    }
}
```

For an Android-only Compose module, put the same `implementation(...)` line in its top-level `dependencies` block.

## Quick start

Pass a stable message ID, a sender ID, and composables for the avatar and message body:

```kotlin
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import io.github.monigan.stickyavatar.StickyAvatarList

data class Message(val id: Long, val senderId: String?, val text: String)

@Composable
fun Conversation(messages: List<Message>, avatar: @Composable (String) -> Unit) {
    StickyAvatarList(
        messages = messages,
        key = Message::id,
        sender = Message::senderId,
        avatar = avatar,
        modifier = Modifier.fillMaxSize(),
    ) { message ->
        BasicText(message.text)
    }
}
```

Use a unique key for every message. Return the same sender ID for consecutive messages that should share an avatar. A null sender breaks the group and gives that row the full width, which is useful for outgoing messages or date separators. Pass a new list when the conversation changes.

### Message order and layout

| Layout | Message order | Position of index 0 |
| --- | --- | --- |
| `reverseLayout = false` (default) | Oldest first | Top |
| `reverseLayout = true` | Newest first | Bottom |

The viewport needs a bounded height. In a full-height `Column`, for example, use `Modifier.weight(1f)`. Pass a `LazyListState` to `state` to observe or control scroll position. Use `avatarSize` (36 dp), `avatarSpacing` (8 dp), and `itemSpacing` (0 dp) to adjust the default layout. Set `clipAvatar = false` if your avatar composable supplies its own shape.

## Demo

Open the repository root as a Gradle project in Android Studio with JDK 17 and Android SDK 36. After Gradle sync, select **Sticky Avatar Demo** and run it on an Android emulator or device. The demo shows message grouping and lets you switch between the two layouts. [Demo source](composeApp/src/commonMain/kotlin/com/example/stickyheader/ChatDemo.kt)

To build the demo APK from the terminal, run `./gradlew :composeApp:assembleDebug`.

## Publishing and license

See the [Maven Central release guide](docs/PUBLISHING.ru.md) for the signing and publishing steps. Sticky Avatar is licensed under the [Apache License 2.0](LICENSE).
