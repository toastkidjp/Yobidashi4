/*
 * Copyright (c) 2026 toastkidjp.
 * All rights reserved. This program and the accompanying materials
 * are made available under the terms of the Eclipse Public License v1.0
 * which accompany this distribution.
 * The Eclipse Public License is available at http://www.eclipse.org/legal/epl-v10.html.
 */
package jp.toastkid.yobidashi4.presentation.photo

data class ColorFilterMaterial(
    val colorMatrix: FloatArray,
    val useSaturation: Boolean,
) {

    companion object {

        private val EMPTY = ColorFilterMaterial(
            floatArrayOf(
                0f, 0f, 0f, 0f, 000f,
                0f, 0f, 0f, 0f, 000f,
                0f, 0f, 0f, 0f, 000f,
                0f, 0f, 0f, 0f, 000f
            ),
            false
        )

        fun empty() = EMPTY

    }
}