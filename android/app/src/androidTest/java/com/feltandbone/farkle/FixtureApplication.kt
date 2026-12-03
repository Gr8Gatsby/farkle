package com.feltandbone.farkle

import android.app.Application
import android.content.Context
import androidx.test.core.app.ApplicationProvider
import java.io.File
import java.util.UUID

/** Keep UI test games separate from any existing games on a connected device. */
internal class FixtureApplication(base: Context) : Application() {
    private val fixtureFiles = File(base.cacheDir, "ui-fixtures/${UUID.randomUUID()}").apply { mkdirs() }
    init { attachBaseContext(base) }
    override fun getFilesDir(): File = fixtureFiles
}

internal fun fixtureApplication() = FixtureApplication(ApplicationProvider.getApplicationContext<Application>())
