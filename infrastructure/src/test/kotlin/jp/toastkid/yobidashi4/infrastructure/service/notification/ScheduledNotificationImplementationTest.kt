/*
 * Copyright (c) 2026 toastkidjp.
 * All rights reserved. This program and the accompanying materials
 * are made available under the terms of the Eclipse Public License v1.0
 * which accompany this distribution.
 * The Eclipse Public License is available at http://www.eclipse.org/legal/epl-v10.html.
 */
package jp.toastkid.yobidashi4.infrastructure.service.notification

import io.mockk.MockKAnnotations
import io.mockk.Runs
import io.mockk.every
import io.mockk.impl.annotations.MockK
import io.mockk.just
import io.mockk.unmockkAll
import jp.toastkid.yobidashi4.domain.model.notification.NotificationEvent
import jp.toastkid.yobidashi4.domain.repository.notification.NotificationEventRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.koin.core.context.startKoin
import org.koin.core.context.stopKoin
import org.koin.dsl.bind
import org.koin.dsl.module
import java.time.LocalDateTime
import java.util.concurrent.CountDownLatch
import java.util.concurrent.TimeUnit

class ScheduledNotificationImplementationTest {

    private lateinit var subject: ScheduledNotificationImplementation

    @MockK
    private lateinit var repository: NotificationEventRepository

    @BeforeEach
    fun setUp() {
        startKoin {
            modules(
                module {
                    single(qualifier = null) { repository } bind(NotificationEventRepository::class)
                }
            )
        }

        MockKAnnotations.init(this)

        subject = ScheduledNotificationImplementation()

        val today = LocalDateTime.now()
        every { repository.delete(any()) } just Runs
        every { repository.readAll() } returns listOf(
            NotificationEvent("test", "test", today.minusMinutes(3)),
            NotificationEvent("fail", "fail", today.plusYears(10))
        )
    }

    @AfterEach
    fun tearDown() {
        unmockkAll()
        stopKoin()
    }

    @Test
    fun start() {
        val countDownLatch = CountDownLatch(1)
        val job = CoroutineScope(Dispatchers.Unconfined).launch {
            subject.notificationFlow().collect {
                assertEquals("test", it.title)
                assertEquals("test", it.text)
                countDownLatch.countDown()
            }
        }

        val sendJob = CoroutineScope(Dispatchers.Unconfined).launch {
            subject.start(1)
        }

        countDownLatch.await(2, TimeUnit.SECONDS)
        job.cancel()
        sendJob.cancel()
    }

    @Test
    fun runningCase() {
        val job = CoroutineScope(Dispatchers.Unconfined).launch {
            subject.notificationFlow().collect {
                assertEquals("test", it.title)
                assertEquals("test", it.text)
            }
        }

        val sendJob = CoroutineScope(Dispatchers.Unconfined).launch {
            subject.start(10000)
        }
        val sendJob2 = CoroutineScope(Dispatchers.Unconfined).launch {
            subject.start(1)
        }

        job.cancel()
        sendJob.cancel()
        sendJob2.cancel()
    }

    @Test
    fun emptyCase() {
        every { repository.readAll() } returns emptyList()
        val job = CoroutineScope(Dispatchers.Unconfined).launch {
            subject.notificationFlow().collect {
                assertEquals("test", it.title)
                assertEquals("test", it.text)
            }
        }

        val sendJob = CoroutineScope(Dispatchers.Unconfined).launch {
            subject.start(1)
        }

        job.cancel()
        sendJob.cancel()
    }

}