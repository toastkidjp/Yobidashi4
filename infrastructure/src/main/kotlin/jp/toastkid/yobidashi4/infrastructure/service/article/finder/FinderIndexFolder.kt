/*
 * Copyright (c) 2026 toastkidjp.
 * All rights reserved. This program and the accompanying materials
 * are made available under the terms of the Eclipse Public License v1.0
 * which accompany this distribution.
 * The Eclipse Public License is available at http://www.eclipse.org/legal/epl-v10.html.
 */
package jp.toastkid.yobidashi4.infrastructure.service.article.finder

import java.nio.file.Path
import kotlin.io.path.ExperimentalPathApi
import kotlin.io.path.deleteRecursively

object FinderIndexFolder {

    private val path = Path.of("temporary/finder/index")

    fun path(): Path = path

    @OptIn(ExperimentalPathApi::class)
    fun deleteRecursively() {
        path().deleteRecursively()
    }

}

