/*
 * Copyright (c) 2026 toastkidjp.
 * All rights reserved. This program and the accompanying materials
 * are made available under the terms of the Eclipse Public License v1.0
 * which accompany this distribution.
 * The Eclipse Public License is available at http://www.eclipse.org/legal/epl-v10.html.
 */
package jp.toastkid.yobidashi4.presentation.viewmodel.main

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.text.TextContextMenu
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.material.SnackbarHostState
import androidx.compose.runtime.State
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.window.TrayState
import androidx.compose.ui.window.WindowState
import jp.toastkid.yobidashi4.domain.model.chat.GenerativeAiModel
import jp.toastkid.yobidashi4.domain.model.find.FindOrder
import jp.toastkid.yobidashi4.domain.model.notification.NotificationEvent
import jp.toastkid.yobidashi4.domain.model.tab.CalendarTab
import jp.toastkid.yobidashi4.domain.model.tab.FileTab
import jp.toastkid.yobidashi4.domain.model.tab.ScrollableContentTab
import jp.toastkid.yobidashi4.domain.model.tab.Tab
import jp.toastkid.yobidashi4.presentation.main.drop.DroppedPathReceiverAction
import jp.toastkid.yobidashi4.presentation.main.snackbar.SnackbarEvent
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.SharedFlow
import java.nio.file.Path

interface MainViewModel {
    val selected: State<Int>
    val tabs: List<Tab>
    fun showWebSearch(): Boolean
    fun showAggregationBox(): Boolean
    fun switchAggregationBox(newState: Boolean)
    fun initialAggregationType(): Int
    fun setInitialAggregationType(ordinal: Int)

    fun findArticle(query: String?)

    fun showInputBox(): Boolean
    fun setShowInputBox(action: ((String) -> Unit)? = null)
    fun invokeInputAction(input: String?)
    fun currentTab(): Tab?
    fun darkMode(): Boolean

    fun switchDarkMode()
    fun backgroundImage(): ImageBitmap
    fun showBackgroundImage(): Boolean
    fun switchUseBackground()
    fun loadBackgroundImage()

    fun setSelectedIndex(newIndex: Int)

    fun moveTabIndex(moveBy: Int)
    fun swapTab(fromIndex: Int, toIndex: Int)
    fun openTab(tab: Tab)
    fun openFileListTab(title: String, items: Collection<Path>, type: FileTab.Type)
    fun openFile(path: Path)
    fun openPreview(path: Path, onBackground: Boolean = false)
    fun openUrl(url: String, background: Boolean)

    fun webSearch(query: String?, background: Boolean = false)

    fun webSearchWithSelectedText()

    fun edit(path: Path, onBackground: Boolean = false)
    fun editWithTitle(title: String, onBackground: Boolean = false)

    fun browseUri(uri: String?)

    fun removeTabAt(index: Int)
    fun closeCurrent()
    fun closeOtherTabs()
    fun closeAllTabs()

    fun makeNewArticle()

    fun saveCurrentEditorTab()
    fun saveAllEditorTab()
    fun updateEditorContent(path: Path, text: CharSequence, caretPosition: Int = -1, scroll: Double = -1.0, resetEditing: Boolean)
    fun openingEditor(): Boolean
    fun setShowWebSearch(newState: Boolean = true)
    fun updateWebTab(id: String, title: String, url: String?)
    fun updateCalendarTab(tab: CalendarTab, year: Int, month: Int)
    fun updateScrollableTab(tab: ScrollableContentTab, scrollPosition: Int)

    fun replaceTab(target: Tab, replacement: Tab)

    fun windowState(): WindowState

    fun windowVisible(): Boolean

    fun toggleFullscreen()
    fun toggleFullscreenLabel(): String
    fun toggleNarrowWindow()

    fun toDefaultWindowSize()

    fun showingSnackbar(): Boolean
    fun snackbarHostState(): SnackbarHostState
    fun showSnackbar(message: String, actionLabel: String? = null, action: () -> Unit = {})
    fun snackbarEventFlow(): SharedFlow<SnackbarEvent>

    fun dismissSnackbar()

    fun articles(): List<Path>
    fun reloadAllArticle()
    fun openArticleList(): Boolean
    fun switchArticleList()
    fun hideArticleList()
    fun openTextFile(path: Path)

    fun openWorldTime(): Boolean

    fun toggleWorldTime()

    fun openMemoryUsageBox(): Boolean

    fun switchMemoryUsageBox()

    fun openFind(): Boolean

    fun switchFind()

    fun inputValue(): TextFieldState

    fun replaceInputValue(): TextFieldState

    fun caseSensitive(): Boolean

    fun switchCaseSensitive()

    fun finderFlow(): Flow<FindOrder>

    fun onFindInputChange()

    fun findUp()

    fun findDown()

    fun replaceAll()

    fun setFindStatus(status: String)

    fun findStatus(): String

    fun emitDroppedPath(paths: Collection<Path>)

    fun registerDroppedPathReceiver(receiver: DroppedPathReceiverAction)

    fun unregisterDroppedPathReceiver()

    suspend fun launchDroppedPathFlow()

    fun slideshowPath(): Path?

    fun slideshow(path: Path)

    fun closeSlideshow()

    @OptIn(ExperimentalFoundationApi::class)
    fun setTextManager(textManager: TextContextMenu.TextManager)

    fun selectedText(): String?

    fun putSecondaryClickItem(item: String)

    fun getSecondaryClickItem(): String

    fun trayState(): TrayState

    fun sendNotification(notificationEvent: NotificationEvent)

    fun openInputHistory(category: String)

    fun askGenerativeAi(question: String, model: GenerativeAiModel)

    fun clipText(text: CharSequence?)

    fun startUpNanos(): Long

}