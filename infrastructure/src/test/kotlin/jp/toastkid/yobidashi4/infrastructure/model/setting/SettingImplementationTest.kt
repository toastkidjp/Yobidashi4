/*
 * Copyright (c) 2026 toastkidjp.
 * All rights reserved. This program and the accompanying materials
 * are made available under the terms of the Eclipse Public License v1.0
 * which accompany this distribution.
 * The Eclipse Public License is available at http://www.eclipse.org/legal/epl-v10.html.
 */
package jp.toastkid.yobidashi4.infrastructure.model.setting

import io.mockk.MockKAnnotations
import io.mockk.every
import io.mockk.impl.annotations.MockK
import io.mockk.spyk
import io.mockk.unmockkAll
import okio.Path.Companion.toPath
import okio.fakefilesystem.FakeFileSystem
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertNotNull
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test

class SettingImplementationTest {

    private lateinit var subject: SettingImplementation

    private lateinit var fakeFileSystem: FakeFileSystem

    @MockK
    private lateinit var path: okio.Path

    @BeforeEach
    fun setUp() {
        MockKAnnotations.init(this)

        fakeFileSystem = spyk(FakeFileSystem())
        fakeFileSystem.createDirectory("user".toPath())
        path = "user/setting.properties".toPath()
        fakeFileSystem.write(path) {}
        every { fakeFileSystem.exists(any()) } returns true

        subject = SettingImplementation(fakeFileSystem)
    }

    @AfterEach
    fun tearDown() {
        unmockkAll()
    }

    @Test
    fun makeFolderIfNeed() {
        fakeFileSystem.deleteRecursively("user".toPath())

        subject = SettingImplementation(FakeFileSystem())
    }

    @Test
    fun darkMode() {
        assertFalse(subject.darkMode())

        subject.setDarkMode(true)

        assertTrue(subject.darkMode())
    }

    @Test
    fun articleFolder() {
        assertTrue(subject.articleFolder().isEmpty())
    }

    @Test
    fun articleFolderPath() {
        assertNotNull(subject.articleFolderPath())
    }

    @Test
    fun userOffDayInitial() {
        assertTrue(subject.userOffDay().isEmpty())
    }

    @Test
    fun userOffDay() {
        fakeFileSystem.delete(path)
        fakeFileSystem.write(path) {
            writeUtf8("user_off_day=12/29,12/30")
        }
        subject = SettingImplementation(fakeFileSystem)

        val userOffDay = subject.userOffDay()
        assertEquals(2, userOffDay.size)
        assertEquals(12, userOffDay.get(0).first)
        assertEquals(29, userOffDay.get(0).second)
        assertEquals(12, userOffDay.get(1).first)
        assertEquals(30, userOffDay.get(1).second)
    }

    @Test
    fun setUseCaseSensitiveInFinder() {
        assertFalse(subject.useCaseSensitiveInFinder())

        subject.setUseCaseSensitiveInFinder(true)

        assertTrue(subject.useCaseSensitiveInFinder())
    }

    @Test
    fun setEditorBackgroundColor() {
        assertEquals(java.awt.Color(225, 225, 225, 255),  subject.editorBackgroundColor())

        subject.setEditorBackgroundColor(java.awt.Color.BLACK)
        subject.setEditorBackgroundColor(null)
    }

    @Test
    fun setEditorForegroundColor() {
        assertNull(subject.editorForegroundColor())

        subject.setEditorForegroundColor(java.awt.Color.WHITE)

        assertEquals(java.awt.Color.WHITE,  subject.editorForegroundColor())
    }

    @Test
    fun setEditorForegroundColorWithNull() {
        assertNull(subject.editorForegroundColor())

        subject.setEditorForegroundColor(null)

        assertEquals(java.awt.Color.BLACK,  subject.editorForegroundColor())
    }

    @Test
    fun resetEditorColorSetting() {
        subject.setEditorForegroundColor(java.awt.Color.WHITE)

        subject.resetEditorColorSetting()

        assertEquals(java.awt.Color(225, 225, 225, 255),  subject.editorBackgroundColor())
        assertNull(subject.editorForegroundColor())
    }

    @Test
    fun editorFontFamily() {
        assertNull(subject.editorFontFamily())

        subject.setEditorFontFamily("test")

        assertEquals("test", subject.editorFontFamily())
    }

    @Test
    fun editorFontFamilyWithNull() {
        assertNull(subject.editorFontFamily())

        subject.setEditorFontFamily(null)

        assertNull(subject.editorFontFamily())
    }

    @Test
    fun editorFontSize() {
        assertEquals(16, subject.editorFontSize())

        subject.setEditorFontSize(1)

        assertEquals(1, subject.editorFontSize())

        subject.setEditorFontSize(null)

        assertEquals(1, subject.editorFontSize())

        subject.update("editor_font_size", "test")

        assertEquals(16, subject.editorFontSize())
    }

    @Test
    fun editorLineHeight() {
        assertEquals(1.5f, subject.editorLineHeight())

        assertTrue(subject.editorLineHeight() > 0)

        subject.update("editor_line_height", "test")

        assertEquals(1.5f, subject.editorLineHeight())

        subject.update("editor_line_height", "3f")

        assertEquals(3f, subject.editorLineHeight())
    }

    @Test
    fun editorConversionLimit() {
        assertTrue(subject.editorConversionLimit() > 0)

        subject.update("editor_conversion_limit", "test")

        assertEquals(4500, subject.editorConversionLimit())

        subject.update("editor_conversion_limit", "3000")

        assertEquals(3000, subject.editorConversionLimit())
    }

    @Test
    fun mediaPlayerPath() {
        assertNull(subject.mediaPlayerPath())
    }

    @Test
    fun mediaFolderPath() {
        assertNull(subject.mediaFolderPath())
    }

    @Test
    fun save() {
        subject.save()
    }

    @Test
    fun saveWithFolderCreation() {
        fakeFileSystem.delete(path)

        subject.save()
    }

    @Test
    fun switchWrapLine() {
        assertFalse(subject.wrapLine())

        subject.switchWrapLine()

        assertTrue(subject.wrapLine())
    }

    @Test
    fun setMaskingCount() {
        assertEquals(20, subject.getMaskingCount())

        subject.setMaskingCount(3)

        assertEquals(3, subject.getMaskingCount())

        subject.update("number_place_masking_count", "invalid")

        assertEquals(20, subject.getMaskingCount())
    }

    @Test
    fun setUserAgentName() {
        assertTrue(subject.userAgentName().isEmpty())

        subject.setUserAgentName("test")

        assertEquals("test", subject.userAgentName())
    }

    @Test
    fun switchUseBackground() {
        assertTrue(subject.useBackground())

        subject.switchUseBackground()

        assertFalse(subject.useBackground())

        subject.update("use_background", "test")

        assertTrue(subject.useBackground())
    }

    @Test
    fun chatApiKey() {
        assertNull(subject.chatApiKey())

        subject.update("chat_api_key", "test")

        assertEquals("test", subject.chatApiKey())
    }

    @Test
    fun test() {
        subject.setArticleFolderPath("test")

        assertEquals("test", subject.articleFolder())
    }

    @Test
    fun items() {
        assertTrue(subject.items().isEmpty())
    }

    @Test
    fun update() {
        subject.update("test", "new value")
        assertEquals("new value", subject.items().get("test"))
    }

}