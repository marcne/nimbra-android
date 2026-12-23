package com.riangle.nimbra.app

import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import com.riangle.nimbra.app.keyboard.LocalMailKeys
import com.riangle.nimbra.app.keyboard.ThreadKeys
import com.riangle.nimbra.core.Mailbox
import com.riangle.nimbra.features.thread.ThreadScreen
import com.riangle.nimbra.model.AppModel
import com.riangle.nimbra.model.AppState
import com.riangle.nimbra.model.ListChoice
import com.riangle.nimbra.model.ThreadKey
import com.riangle.nimbra.model.canReportSpam
import com.riangle.nimbra.model.markDoneFromThread
import com.riangle.nimbra.model.neighbours
import com.riangle.nimbra.model.outsideInbox
import com.riangle.nimbra.model.reportSpam
import com.riangle.nimbra.model.threadKeys
import com.riangle.nimbra.model.trash
import kotlinx.coroutines.launch

/**
 * A thread over the phone's tabs, handing the hardware keyboard its thread as the tablet's
 * [com.riangle.nimbra.app.regular.ThreadColumn] does: for phones with a keyboard of their own.
 *
 * [list] is the list it was opened from, for the previous and next thread; null from Search,
 * which has none. [isShown]: this is the page in front, not one sliding away, whose keys would
 * otherwise replace those of the page that took its place.
 */
@Composable
fun PhoneThread(
    model: AppModel,
    state: AppState,
    key: ThreadKey,
    list: ListChoice?,
    isShown: Boolean,
    onSelect: (ThreadKey) -> Unit,
    onBack: () -> Unit,
) {
    val keys = LocalMailKeys.current
    val scope = rememberCoroutineScope()
    val snoozing = remember { mutableStateOf(false) }
    val (previous, next) = list?.let { neighbours(state.threadKeys(it), key) } ?: (null to null)

    // None while Snooze is up, as beside the tablet's list.
    SideEffect {
        if (!isShown) return@SideEffect
        keys?.thread = if (snoozing.value) null else ThreadKeys(
            key = key,
            previous = previous?.let { { onSelect(it) } },
            next = next?.let { { onSelect(it) } },
            done = { scope.launch { model.markDoneFromThread(key) } },
            snooze = { snoozing.value = true },
            // In Trash it would be for good: that asks first, from the thread's menu.
            trash = if (state.outsideInbox(key) == Mailbox.Trash) null else ({ scope.launch { model.trash(key) } }),
            back = onBack,
            spam = if (state.canReportSpam(key)) ({ scope.launch { model.reportSpam(key) } }) else null,
        )
    }
    // Once it is not in front, its keys go, unless the next thread's already took their place.
    DisposableEffect(keys, isShown) {
        onDispose { if (isShown && keys?.thread?.key == key) keys.thread = null }
    }

    ThreadScreen(model, state, key, snoozing = snoozing, onBack = onBack)
}
