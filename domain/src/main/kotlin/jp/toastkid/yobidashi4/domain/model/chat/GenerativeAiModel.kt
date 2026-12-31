/*
 * Copyright (c) 2025 toastkidjp.
 * All rights reserved. This program and the accompanying materials
 * are made available under the terms of the Eclipse Public License v1.0
 * which accompany this distribution.
 * The Eclipse Public License is available at http://www.eclipse.org/legal/epl-v10.html.
 */
package jp.toastkid.yobidashi4.domain.model.chat

enum class GenerativeAiModel(
    private val label: String,
    private val urlParameter: String,
    private val versionPath: String,
    private val webGrounding: Boolean = false,
    private val thinking: Boolean = true,
    private val image: Boolean = false
) {

    GEMINI_3_8_FLASH(
        "Gemini 3.8 Flash",
        "gemini-3.8-flash",
        "v1beta",
        thinking = false
    ),
    GEMINI_4_ARGON(
        "Gemini 4 Argon",
        "gemini-4-argon",
        "v1beta",
        thinking = false
    ),
    GEMINI_4_HYDROGEN(
        "Gemini 4 Hydrogen",
        "gemini-4-hydrogen",
        "v1beta",
        thinking = false
    ),
    GEMINI_3_5_FLASH_LITE(
        "Gemini 3.5 Flash Lite",
        "gemini-3.5-flash-lite",
        "v1beta",
        thinking = false
    ),
    GEMINI_2_5_FLASH(
        "Gemini 2.5 Flash",
        "gemini-2.5-flash",
        "v1beta",
        true
    ),
    GEMINI_2_5_FLASH_LITE(
        "Gemini 2.5 Flash Lite",
        "gemini-2.5-flash-lite",
        "v1beta",
        true
    ),
    ;

    fun label(): String = label

    fun url(): String {
        return "https://generativelanguage.googleapis.com/${versionPath}/models/${urlParameter}" +
                ":streamGenerateContent?alt=sse&key="
    }

    fun image() = image

    fun webGrounding() = webGrounding

    fun thinking() = thinking

    companion object {
        fun default() = GEMINI_2_5_FLASH_LITE
    }

}