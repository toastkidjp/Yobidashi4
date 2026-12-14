/*
 * Copyright (c) 2026 toastkidjp.
 * All rights reserved. This program and the accompanying materials
 * are made available under the terms of the Eclipse Public License v1.0
 * which accompany this distribution.
 * The Eclipse Public License is available at http://www.eclipse.org/legal/epl-v10.html.
 */
package jp.toastkid.yobidashi4.presentation.main.content

import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.clickable
import androidx.compose.foundation.draganddrop.dragAndDropTarget
import androidx.compose.foundation.hoverable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsHoveredAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.material.Icon
import androidx.compose.material.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import jp.toastkid.yobidashi4.library.resources.Res
import jp.toastkid.yobidashi4.library.resources.ic_left_panel_close
import jp.toastkid.yobidashi4.library.resources.ic_left_panel_open
import jp.toastkid.yobidashi4.presentation.lib.annotation.ExcludeCoverageCalculation
import jp.toastkid.yobidashi4.presentation.main.component.AggregationBox
import jp.toastkid.yobidashi4.presentation.main.component.FindInPageBox
import jp.toastkid.yobidashi4.presentation.main.component.InputBox
import jp.toastkid.yobidashi4.presentation.main.component.MemoryUsageBox
import jp.toastkid.yobidashi4.presentation.main.component.WebSearchBox
import jp.toastkid.yobidashi4.presentation.main.drop.DropTarget
import jp.toastkid.yobidashi4.presentation.time.WorldTimeView
import jp.toastkid.yobidashi4.presentation.viewmodel.main.MainViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.painterResource
import org.koin.compose.koinInject
import java.nio.file.Path

@ExcludeCoverageCalculation
@Composable
fun MultiTabContent() {
    MultiTabContent(koinInject())
}

@Composable
fun MultiTabContent(viewModel: MainViewModel) {
    Column {
        if (viewModel.showWebSearch()) {
            WebSearchBox()
        }

        if (viewModel.showAggregationBox()) {
            AggregationBox()
        }

        if (viewModel.openFind()) {
            FindInPageBox()
        }

        if (viewModel.showInputBox()) {
            InputBox()
        }

        if (viewModel.openMemoryUsageBox()) {
            MemoryUsageBox()
        }

        MainContentBox()
    }

    LaunchedEffect(viewModel) {
        withContext(Dispatchers.IO) {
            viewModel.reloadAllArticle()
        }
    }
}

@ExcludeCoverageCalculation
@Composable
private fun MainContentBox() {
    MainContentBox(koinInject())
}

@Composable
private fun MainContentBox(viewModel: MainViewModel) {
    Box(modifier = Modifier.fillMaxWidth()
        .dragAndDropTarget(
            shouldStartDragAndDrop = { true },
            target = DropTarget()
        )
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box {
                ArticleListView(
                    viewModel::openArticleList,
                    viewModel.articles()
                )

                if (viewModel.openArticleList()) {
                    ArticleListSwitch(
                        Res.drawable.ic_left_panel_close,
                        viewModel::hideArticleList,
                        Modifier
                            .align(Alignment.CenterEnd)
                            .semantics { contentDescription = "Close file list." }
                    )
                }
            }

            TabsView(
                modifier = Modifier.fillMaxHeight().weight(1f)
            )
        }

        Box(modifier = Modifier.align(Alignment.CenterEnd).wrapContentWidth(Alignment.End)) {
            WorldTimeArea(viewModel::openWorldTime)

            if (viewModel.openWorldTime()) {
                ArticleListSwitch(
                    Res.drawable.ic_left_panel_open,
                    viewModel::toggleWorldTime,
                    Modifier
                        .align(Alignment.CenterEnd)
                        .semantics { contentDescription = "Close world time widget." }
                )
            }
        }
    }
}

@Composable
private fun ArticleListView(openArticleList: () -> Boolean, articles: List<Path>) {
    val width = animateDpAsState(if (openArticleList()) 330.dp else 0.dp)

    FileListView(
        articles,
        modifier = Modifier.widthIn(max = width.value).wrapContentWidth(Alignment.Start)
    )
}

@OptIn(ExperimentalComposeUiApi::class)
@Composable
private fun ArticleListSwitch(iconDrawableResource: DrawableResource, onClick: () -> Unit, modifier: Modifier) {
    val interactionSource = remember { MutableInteractionSource() }
    val isHovered = interactionSource.collectIsHoveredAsState()

    Icon(
        painterResource(iconDrawableResource),
        contentDescription = "Clear input.",
        tint = MaterialTheme.colors.secondary,
        modifier = modifier
            .alpha(animateFloatAsState(if (isHovered.value) 1f else 0f).value)
            .hoverable(interactionSource)
            .clickable(onClick = onClick)
    )
}

@Composable
private fun WorldTimeArea(open: () -> Boolean) {
    val width = animateDpAsState(if (open()) 330.dp else 0.dp)

    WorldTimeView(
        modifier = Modifier.widthIn(max = width.value)
    )
}