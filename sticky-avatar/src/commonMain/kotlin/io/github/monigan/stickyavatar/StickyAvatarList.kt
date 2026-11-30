package io.github.monigan.stickyavatar

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.overscroll
import androidx.compose.foundation.rememberOverscrollEffect
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.withoutVisualEffect
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.input.pointer.PointerEvent
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.layout.SubcomposeLayout
import androidx.compose.ui.node.ModifierNodeElement
import androidx.compose.ui.node.PointerInputModifierNode
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex

/**
 * Displays one bottom-pinned avatar per consecutive sender. When [reverseLayout] is true,
 * item zero is at the bottom. Pass the newest message first for a chronological chat.
 * A null sender skips the avatar and breaks the group (e.g. an outgoing or service message).
 *
 * @param messages Items in display order for the chosen layout. Each item is a separate lazy row.
 * @param key Unique, stable message ID suitable for saving in an Android Bundle.
 * @param sender Grouping value compared by equality. Prefer a stable author ID.
 * @param avatar Content for one sender, measured to [avatarSize].
 * @param modifier Modifier for the scrollable viewport, which requires bounded height.
 * @param state List state shared with the caller for observing or controlling scroll.
 * @param avatarSize Diameter of the avatar and minimum height of rows with a sender.
 * @param avatarSpacing Horizontal gap between the avatar and the message.
 * @param reverseLayout Places index zero at the bottom when enabled.
 * @param itemSpacing Vertical gap between adjacent rows.
 * @param clipAvatar Apply the circular crop. Disable for avatars with their own badge and shape.
 * @param content Row content, including the caller's bubble styling and alignment.
 */
@Composable
fun <T, S : Any> StickyAvatarList(
    messages: List<T>,
    key: (T) -> Any,
    sender: (T) -> S?,
    avatar: @Composable (S) -> Unit,
    modifier: Modifier = Modifier,
    state: LazyListState = rememberLazyListState(),
    avatarSize: Dp = 36.dp,
    avatarSpacing: Dp = 8.dp,
    reverseLayout: Boolean = false,
    itemSpacing: Dp = 0.dp,
    clipAvatar: Boolean = true,
    content: @Composable (T) -> Unit,
) {
    // Anchor each avatar to the oldest message so incoming messages keep the same composition.
    val groupAnchors = remember(messages, sender, reverseLayout) {
        val anchors = IntArray(messages.size)
        val oldestFirst = if (reverseLayout) messages.indices.reversed() else messages.indices
        var previousAuthor: S? = null
        var anchor = 0
        for (index in oldestFirst) {
            val author = messages[index]?.let(sender)
            if (author == null || author != previousAuthor) anchor = index
            anchors[index] = anchor
            previousAuthor = author
        }
        anchors
    }
    // The list handles overscroll gestures, but the effect must move the avatar overlay with it.
    val overscrollEffect = rememberOverscrollEffect()
    val listOverscrollEffect =
        remember(overscrollEffect) { overscrollEffect?.withoutVisualEffect() }
    Box(modifier.clipToBounds().overscroll(overscrollEffect), propagateMinConstraints = true) {
        LazyColumn(
            state = state,
            overscrollEffect = listOverscrollEffect,
            modifier = Modifier.fillMaxWidth().zIndex(1f).then(ShareAvatarTouches),
            reverseLayout = reverseLayout,
            verticalArrangement = Arrangement.spacedBy(
                itemSpacing,
                if (reverseLayout) Alignment.Bottom else Alignment.Top
            )
        ) {
            items(messages, key = key) { item ->
                val rowModifier = if (sender(item) != null) {
                    Modifier.heightIn(min = avatarSize).padding(start = avatarSize + avatarSpacing)
                } else Modifier
                Box(Modifier.fillMaxWidth().then(rowModifier)) { content(item) }
            }
        }
        SubcomposeLayout(Modifier.matchParentSize()) { constraints ->
            val diameter = avatarSize.roundToPx()
            val info = state.layoutInfo
            val visible = info.visibleItemsInfo
            layout(constraints.maxWidth, constraints.maxHeight) {
                var index = 0
                while (index < visible.size) {
                    val first = visible[index++]
                    val item = messages.getOrNull(first.index) ?: continue
                    if (key(item) != first.key) continue
                    val author = sender(item) ?: continue
                    var last = first
                    while (index < visible.size) {
                        val next = visible[index]
                        val nextItem = messages.getOrNull(next.index) ?: break
                        if (key(nextItem) != next.key || groupAnchors[next.index] != groupAnchors[first.index]) break
                        last = next
                        index++
                    }

                    val start = first.offset
                    val end = last.offset + last.size
                    // Lazy offsets follow item order. Pin against the physical bottom in both layouts.
                    val groupTop =
                        if (info.reverseLayout) info.viewportEndOffset - end else start - info.viewportStartOffset
                    val groupBottom =
                        if (info.reverseLayout) info.viewportEndOffset - start else end - info.viewportStartOffset
                    val top = maxOf(groupTop, minOf(groupBottom, constraints.maxHeight) - diameter)
                    if (top >= constraints.maxHeight || top + diameter <= 0) continue

                    val node = subcompose(key(messages[groupAnchors[first.index]])) {
                        Box(
                            if (clipAvatar) Modifier.clip(CircleShape) else Modifier,
                            propagateMinConstraints = true
                        ) { avatar(author) }
                    }.single().measure(Constraints.fixed(diameter, diameter))
                    node.placeRelative(0, top)
                }
            }
        }
    }
}

// Draw swiped messages above the avatars, while letting the list share hits in the avatar gutter.
private data object ShareAvatarTouches : ModifierNodeElement<ShareAvatarTouchesNode>() {
    override fun create() = ShareAvatarTouchesNode()
    override fun update(node: ShareAvatarTouchesNode) = Unit
}

private class ShareAvatarTouchesNode : Modifier.Node(), PointerInputModifierNode {
    override fun sharePointerInputWithSiblings() = true
    override fun onPointerEvent(
        pointerEvent: PointerEvent,
        pass: PointerEventPass,
        bounds: IntSize
    ) = Unit

    override fun onCancelPointerInput() = Unit
}
