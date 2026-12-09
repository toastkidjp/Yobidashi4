/*
 * Copyright (c) 2026 toastkidjp.
 * All rights reserved. This program and the accompanying materials
 * are made available under the terms of the Eclipse Public License v1.0
 * which accompany this distribution.
 * The Eclipse Public License is available at http://www.eclipse.org/legal/epl-v10.html.
 */
package jp.toastkid.yobidashi4.domain.service.loan

import io.mockk.MockKAnnotations
import io.mockk.Runs
import io.mockk.every
import io.mockk.impl.annotations.MockK
import io.mockk.just
import io.mockk.mockk
import io.mockk.unmockkAll
import io.mockk.verify
import jp.toastkid.yobidashi4.domain.model.loan.Factor
import jp.toastkid.yobidashi4.domain.model.loan.LoanPayment
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.launch
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import java.util.concurrent.CountDownLatch
import java.util.concurrent.TimeUnit

class DebouncedCalculatorServiceTest {

    private lateinit var debouncedCalculatorService: DebouncedCalculatorService

    private val inputChannel: Channel<String> = Channel()

    private val calculatorFlow = MutableStateFlow<LoanPaymentCalculator>(mockk())

    @MockK
    private lateinit var currentFactorProvider: () -> Factor

    @MockK
    private lateinit var onResult: (LoanPayment) -> Unit

    @MockK
    private lateinit var calculator: LevelPaymentCalculator

    @BeforeEach
    fun setUp() {
        MockKAnnotations.init(this)

        every { currentFactorProvider() } returns Factor(
            100000000,
            35,
            1.0,
            1000000,
            10000,
            10000
        )
        every { calculator.invoke(any()) } returns mockk()
        every { onResult(any()) } just Runs


        debouncedCalculatorService = DebouncedCalculatorService(
            inputChannel, calculatorFlow, currentFactorProvider, onResult, Dispatchers.Unconfined
        )
    }

    @AfterEach
    fun tearDown() {
        unmockkAll()
    }

    @Test
    fun invoke() {
        debouncedCalculatorService.invoke()

        val countDownLatch = CountDownLatch(1)
        every { onResult(any()) } answers {
            countDownLatch.countDown()
        }

        val job = CoroutineScope(Dispatchers.Unconfined).launch {
            calculatorFlow.value = (calculator)
            inputChannel.send("test")
        }

        countDownLatch.await(5, TimeUnit.SECONDS)
        job.cancel()

        verify { currentFactorProvider() }
        verify { calculator.invoke(any()) }
        verify { onResult(any()) }
    }
}