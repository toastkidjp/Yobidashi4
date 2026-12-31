/*
 * Copyright (c) 2025 toastkidjp.
 * All rights reserved. This program and the accompanying materials
 * are made available under the terms of the Eclipse Public License v1.0
 * which accompany this distribution.
 * The Eclipse Public License is available at http://www.eclipse.org/legal/epl-v10.html.
 */
package jp.toastkid.yobidashi4.domain.model.chat

import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertSame
import org.junit.jupiter.api.Test

class GenerativeAiModelTest {

    @Test
    fun default() {
        assertSame(GenerativeAiModel.GEMINI_2_5_FLASH_LITE, GenerativeAiModel.default())
    }

    @Test
    fun property() {
        assertFalse(GenerativeAiModel.GEMINI_3_8_FLASH.thinking())
    }

}