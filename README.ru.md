# Sticky Avatar

[English version](README.md)

Sticky Avatar — список сообщений на Compose Multiplatform с одним аватаром на группу соседних сообщений от одного отправителя. При прокрутке аватар остаётся у нижнего края видимой части группы, поэтому отправителя видно, даже когда часть сообщений ушла за пределы экрана.

Список отрисовывает сообщения лениво. Внешний вид аватаров и сообщений задаёт приложение. Список можно открывать как с начала переписки, так и с последних сообщений.

## Поддерживаемые платформы

| Платформа | Цель сборки |
| --- | --- |
| Android | API 23 и выше |
| iPhone и iPad | `iosArm64` |
| Симулятор iOS на Mac с Apple Silicon | `iosSimulatorArm64` |

Библиотека собирается с Kotlin 2.2.20 и Compose Multiplatform Foundation 1.9.3.

## Подключение

```sh
./gradlew :sticky-avatar:publishToMavenLocal -PunsignedLocalPublication
```

Добавьте `mavenLocal()` в репозитории проекта-потребителя вместе с `google()` и `mavenCentral()`. После публичного релиза зависимость будет доступна через `mavenCentral()`.

Добавьте зависимость в `commonMain` общего Compose-модуля:

```kotlin
kotlin {
    sourceSets.commonMain.dependencies {
        implementation("io.github.monigan:sticky-avatar:0.1.0")
    }
}
```

В проекте только для Android добавьте ту же строку `implementation(...)` в блок `dependencies` Android-модуля с Compose.

## Быстрый старт

Передайте стабильный идентификатор сообщения, идентификатор отправителя и composable-функции для аватара и содержимого сообщения:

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

У каждого сообщения должен быть свой стабильный ключ. Возвращайте одинаковый идентификатор отправителя для соседних сообщений, которые должны иметь общий аватар. Значение `null` завершает группу и позволяет строке занять всю ширину. Это удобно для исходящих сообщений и разделителей дат. При изменении переписки передавайте новый список.

### Порядок сообщений и настройки списка

| Режим | Порядок сообщений | Положение индекса 0 |
| --- | --- | --- |
| `reverseLayout = false` (по умолчанию) | Сначала старые | Сверху |
| `reverseLayout = true` | Сначала новые | Снизу |

Ограничьте высоту списка. Например, в `Column` с заданной высотой используйте `Modifier.weight(1f)`. Чтобы читать или менять позицию прокрутки, передайте `LazyListState` в параметр `state`. Размер аватара и отступы настраиваются через `avatarSize` (36 dp), `avatarSpacing` (8 dp) и `itemSpacing` (0 dp). Если аватар задаёт собственную форму, используйте `clipAvatar = false`.

## Демо

Откройте корень репозитория в Android Studio как Gradle-проект с JDK 17 и Android SDK 36. После синхронизации выберите **Sticky Avatar Demo** и запустите его на эмуляторе или устройстве Android. Демо позволяет проверить группировку сообщений и переключаться между двумя режимами списка. [Исходный код демо](composeApp/src/commonMain/kotlin/com/example/stickyheader/ChatDemo.kt)

Для сборки APK из терминала выполните `./gradlew :composeApp:assembleDebug`.

## Публикация и лицензия

Подпись артефактов и выпуск описаны в [инструкции по публикации в Maven Central](docs/PUBLISHING.ru.md). Библиотека распространяется под лицензией [Apache License 2.0](LICENSE).
