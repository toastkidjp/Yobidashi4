/*
 * Copyright (c) 2026 toastkidjp.
 * All rights reserved. This program and the accompanying materials
 * are made available under the terms of the Eclipse Public License v1.0
 * which accompany this distribution.
 * The Eclipse Public License is available at http://www.eclipse.org/legal/epl-v10.html.
 */
package jp.toastkid.yobidashi4.infrastructure.service.article.finder

import io.mockk.Runs
import io.mockk.every
import io.mockk.just
import io.mockk.mockk
import io.mockk.mockkObject
import io.mockk.mockkStatic
import io.mockk.unmockkAll
import io.mockk.verify
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.Assertions.assertSame
import org.junit.jupiter.api.Test
import java.nio.file.Path
import kotlin.io.path.ExperimentalPathApi
import kotlin.io.path.deleteRecursively

class FinderIndexFolderTest {

    @AfterEach
    fun tearDown() {
        unmockkAll()
    }

    @Test
    fun path() {
        assertSame(FinderIndexFolder.path(), FinderIndexFolder.path())
    }

    @OptIn(ExperimentalPathApi::class)
    @Test
    fun deleteRecursively() {
        mockkObject(FinderIndexFolder)
        val path = mockk<Path>()
        every { FinderIndexFolder.path() } returns path
        mockkStatic("kotlin.io.path.PathsKt__PathRecursiveFunctionsKt")
        every { path.deleteRecursively() } just Runs

        FinderIndexFolder.deleteRecursively()

        verify { path.deleteRecursively() }
    }

}