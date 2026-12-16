/*
 * Copyright (c) 2026 toastkidjp.
 * All rights reserved. This program and the accompanying materials
 * are made available under the terms of the Eclipse Public License v1.0
 * which accompany this distribution.
 * The Eclipse Public License is available at http://www.eclipse.org/legal/epl-v10.html.
 */
package jp.toastkid.yobidashi4.main

import jp.toastkid.yobidashi4.infrastructure.di.DependencyInjectionContainer
import jp.toastkid.yobidashi4.infrastructure.service.article.TodayArticleGeneratorImplementation
import jp.toastkid.yobidashi4.infrastructure.service.article.finder.AsynchronousArticleIndexerServiceImplementation
import jp.toastkid.yobidashi4.infrastructure.service.main.AppCloserThreadFactory
import jp.toastkid.yobidashi4.main.handler.UncaughtExceptionHandler
import jp.toastkid.yobidashi4.presentation.main.launchMainApplication
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

fun main() {
    DependencyInjectionContainer.start()

    CoroutineScope(Dispatchers.IO).launch {
        TodayArticleGeneratorImplementation().invoke()
    }

    AsynchronousArticleIndexerServiceImplementation().invoke(Dispatchers.IO)

    Thread.setDefaultUncaughtExceptionHandler(UncaughtExceptionHandler())

    launchMainApplication()

    Runtime.getRuntime().addShutdownHook(AppCloserThreadFactory().invoke())
}
