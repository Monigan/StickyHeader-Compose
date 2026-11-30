# Sticky Avatar

A Compose chat list that shows one avatar per consecutive group of messages from the same sender. As the group scrolls, the avatar stays at the bottom of its visible rows. Outgoing and service messages can break a group by returning a null sender.

The library uses Compose Multiplatform. The first release targets Android (min SDK 23), iOS devices (arm64) and the iOS Simulator on Apple silicon. Message bubbles, avatar content and alignment belong to the caller.

## Installation

The planned Maven Central coordinate is `io.github.monigan:sticky-avatar:0.1.0`. To try it before the first public release, publish to Maven Local using the command below and add `mavenLocal()` to your consuming project's dependency repositories alongside `google()` and `mavenCentral()`.

In an Android module with Compose enabled:

```kotlin
dependencies {
    implementation("io.github.monigan:sticky-avatar:0.1.0")
}
```

For a Compose Multiplatform app, add the dependency to the shared UI module. The same API works in Android and iOS composables:

```kotlin
kotlin {
    iosArm64()
    iosSimulatorArm64()

    sourceSets.commonMain.dependencies {
        implementation("io.github.monigan:sticky-avatar:0.1.0")
    }
}
```

## Usage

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

- Supply a unique, stable key for each message, such as a Long ID. Use the same sender ID for messages from one person. Return null for a full-width row with no avatar.
- Pass oldest-first messages by default. For a chat that opens at the latest message, pass newest-first messages and set `reverseLayout = true`. In both modes index zero is the initial scroll position.
- Provide a bounded viewport, for example with `Modifier.weight(1f)` inside a full-height Column. To observe or control scrolling, pass a `state` from `rememberLazyListState()`.
- Avatar size defaults to 36 dp, horizontal spacing to 8 dp and row spacing to 0 dp. Use `avatarSize`, `avatarSpacing`, `itemSpacing` and `clipAvatar` to customize the layout.
- Supply a new list when updating the conversation so sender groups are recalculated.

The [Android demo](composeApp/src/commonMain/kotlin/com/example/stickyheader/ChatDemo.kt) shows incoming and outgoing bubbles and switches between both scroll directions.

## Run the Android demo

Open the repository root in Android Studio, set the Gradle JDK to 17 and sync the project with Android SDK 36 installed. Select **Sticky Avatar Demo**, choose an emulator or device running Android API 23 or newer, and click **Run**. The shared configuration builds the app and launches its main activity.

## Build and release

[Пошаговая инструкция по публикации и сравнению лицензий](docs/PUBLISHING.ru.md)

Use JDK 17 and Android SDK 36. Build the demo with `./gradlew :composeApp:assembleDebug`. To publish all targets locally, run the following on a Mac with Xcode and the iOS SDK installed:

```sh
./gradlew :sticky-avatar:publishToMavenLocal -PunsignedLocalPublication
```

For a public release, confirm the license and version in the library module, verify ownership of the `io.github.monigan` namespace in the Central Portal and publish the signing public key. Configure `mavenCentralUsername` and `mavenCentralPassword` with a Portal user token, plus `signingInMemoryKey` and `signingInMemoryKeyPassword` as private Gradle properties or CI secrets. Run `./gradlew :sticky-avatar:publishToMavenCentral`, review validation in the Portal, then publish the deployment. See the [publisher setup guide](https://vanniktech.github.io/gradle-maven-publish-plugin/central/).

## License

The current repository license is [Apache License 2.0](LICENSE).
