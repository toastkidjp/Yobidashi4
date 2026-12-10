/*
 * Copyright (c) 2026 toastkidjp.
 * All rights reserved. This program and the accompanying materials
 * are made available under the terms of the Eclipse Public License v1.0
 * which accompany this distribution.
 * The Eclipse Public License is available at http://www.eclipse.org/legal/epl-v10.html.
 */
package jp.toastkid.yobidashi4.presentation.main.theme

import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.v2.runComposeUiTest
import org.junit.jupiter.api.Test

class AppThemeKtTest {

    @OptIn(ExperimentalTestApi::class)
    @Test
    fun lightModeCase() {
        runComposeUiTest {
            setContent {
                AppTheme(darkTheme = false) {

                }
            }
        }
    }

    @OptIn(ExperimentalTestApi::class)
    @Test
    fun darkModeCase() {
        runComposeUiTest {
            setContent {
                AppTheme(darkTheme = true) {

                }
            }
        }
    }

}