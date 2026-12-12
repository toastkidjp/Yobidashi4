/*
 * Copyright (c) 2026 toastkidjp.
 * All rights reserved. This program and the accompanying materials
 * are made available under the terms of the Eclipse Public License v1.0
 * which accompany this distribution.
 * The Eclipse Public License is available at http://www.eclipse.org/legal/epl-v10.html.
 */
package jp.toastkid.yobidashi4.presentation.web

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.material.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.awt.SwingPanel
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalFocusManager
import jp.toastkid.yobidashi4.domain.model.tab.WebTab
import jp.toastkid.yobidashi4.presentation.lib.annotation.ExcludeCoverageCalculation
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.koin.compose.koinInject
import java.awt.BorderLayout
import java.awt.Color
import javax.swing.JPanel

@ExcludeCoverageCalculation
@Composable
internal fun WebTabView(tab: WebTab) {
    WebTabView(tab, koinInject())
}

@ExcludeCoverageCalculation
@Composable
private fun PlatformDependComponent(
    container: JPanel,
    modifier: Modifier
) {
    if (System.getProperty("testing") == "true") {
        return
    }

    SwingPanel(
        factory = {
            container
        },
        modifier = modifier
    )
}

@Composable
internal fun WebTabView(
    tab: WebTab,
    viewModel: WebTabViewModel
) {
    val background = Color(MaterialTheme.colors.surface.toArgb())

    val container = remember { JPanel(BorderLayout()) }

    Column {
        PlatformDependComponent(
            container,
            Modifier
                .fillMaxSize()
                .weight(1f)
                .focusRequester(viewModel.focusRequester())
        )

        Spacer(modifier = Modifier.height(viewModel.spacerHeight()))
    }

    LaunchedEffect(tab.id()) {
        val webUiComponent = viewModel.component(tab)
        webUiComponent.background = background
        if (container.components.isNotEmpty()) {
            container.remove(0)
        }
        container.revalidate()
        container.add(webUiComponent, BorderLayout.CENTER)

        withContext(Dispatchers.Unconfined) {
            viewModel.start(tab.id())
        }
    }

    val focusManager = LocalFocusManager.current

    DisposableEffect(tab.id()) {
        onDispose {
            focusManager.clearFocus(true)
        }
    }
}
