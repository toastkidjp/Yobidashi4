/*
 * Copyright (c) 2026 toastkidjp.
 * All rights reserved. This program and the accompanying materials
 * are made available under the terms of the Eclipse Public License v1.0
 * which accompany this distribution.
 * The Eclipse Public License is available at http://www.eclipse.org/legal/epl-v10.html.
 */
package jp.toastkid.yobidashi4.presentation.main.title

import io.mockk.every
import io.mockk.mockkConstructor
import io.mockk.unmockkAll
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

class LauncherJarTimestampReaderTest {

    private lateinit var subject: LauncherJarTimestampReader

    @BeforeEach
    fun setUp() {
        subject = LauncherJarTimestampReader()

        mockkConstructor(ClassLoader::class)
        every { anyConstructed<ClassLoader>().getResourceAsStream("build-info.properties") } returns "build.timestamp=2023-12-10(Sun) 09:55:56".byteInputStream()
    }

    @AfterEach
    fun tearDown() {
        unmockkAll()
    }

    @Test
    fun invoke() {
        val lastUpdated = subject.invoke("fantastic.jar")

        val date = LocalDate.now()
            .format(DateTimeFormatter.ofPattern("yyyy-MM-dd(E)").withLocale(Locale.ENGLISH))
        assertTrue(lastUpdated?.startsWith(date) == true)
    }

}