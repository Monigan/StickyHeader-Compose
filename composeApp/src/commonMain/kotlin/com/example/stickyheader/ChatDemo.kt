package com.example.stickyheader

import io.github.monigan.stickyavatar.StickyAvatarList
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

private enum class Author(val initials: String, val tint: Color) {
    Alina("А", Color(0xFF365C53)),
    Dima("Д", Color(0xFF74539A)),
}

private data class ChatMessage(val id: Int, val author: Author?, val text: String)

private val messages = listOf(
    Author.Alina to "Кто едет в субботу за город?",
    Author.Alina to "Я нашла маршрут вдоль реки.",
    Author.Alina to "Можно пройти до станции и оттуда вернуться на электричке.",
    Author.Dima to "Я еду! Во сколько встречаемся?",
    Author.Dima to "Мне удобнее выехать пораньше.",
    null to "Давайте встретимся в девять у входа на вокзал.",
    Author.Alina to "Подходит.",
    Author.Alina to "Возьму термос и что-нибудь к чаю.",
    Author.Alina to "Ещё захвачу карту. Там местами пропадает связь.",
    Author.Alina to "Посмотрела прогноз: к обеду обещают солнце.",
    Author.Alina to "Остановимся пообедать у воды?",
    Author.Dima to "Давайте.",
    Author.Dima to "Я возьму бутерброды.",
    null to "Тогда до субботы!",
    Author.Alina to "До встречи!",
    Author.Dima to "Если что, пишите сюда.",
    Author.Dima to "Я буду на месте чуть раньше.",
).mapIndexed { index, (author, text) -> ChatMessage(index, author, text) }

private val reversedMessages = messages.asReversed()

@Composable
fun ChatDemo() {
    var reverseLayout by rememberSaveable { mutableStateOf(false) }

    MaterialTheme {
        Surface(color = Color(0xFFF5F6F1), modifier = Modifier.fillMaxSize()) {
            Column(Modifier.safeDrawingPadding()) {
                Row(
                    modifier = Modifier.fillMaxWidth()
                        .background(Color.White)
                        .padding(horizontal = 20.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column {
                        Text(
                            "Поездка за город",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.SemiBold,
                        )
                        Text(
                            "Обратный список",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    Switch(
                        checked = reverseLayout,
                        onCheckedChange = { reverseLayout = it },
                        modifier = Modifier.semantics { contentDescription = "Обратный список" },
                    )
                }

                key(reverseLayout) {
                    StickyAvatarList(
                        messages = if (reverseLayout) reversedMessages else messages,
                        key = ChatMessage::id,
                        sender = ChatMessage::author,
                        avatar = { author ->
                            Box(
                                modifier = Modifier.fillMaxSize().background(author.tint),
                                contentAlignment = Alignment.Center,
                            ) {
                                Text(author.initials, color = Color.White, fontWeight = FontWeight.SemiBold)
                            }
                        },
                        modifier = Modifier.weight(1f).padding(horizontal = 16.dp, vertical = 8.dp),
                        reverseLayout = reverseLayout,
                        itemSpacing = 6.dp,
                    ) { message ->
                        val outgoing = message.author == null
                        Box(
                            modifier = Modifier.fillMaxWidth(),
                            contentAlignment = if (outgoing) Alignment.CenterEnd else Alignment.CenterStart,
                        ) {
                            Surface(
                                modifier = Modifier.widthIn(max = 300.dp),
                                color = if (outgoing) Color(0xFFDDEDE0) else Color.White,
                                shape = RoundedCornerShape(14.dp),
                            ) {
                                Text(
                                    text = message.text,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                    style = MaterialTheme.typography.bodyMedium,
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
