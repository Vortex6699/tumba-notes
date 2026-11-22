package com.example

import org.junit.Assert.assertNotNull
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * Smoke test: the real MainActivity must survive creation and the first composition.
 * SDK 33 keeps it runnable on the Java 17 toolchain used by this project.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [33])
class AppLaunchTest {

    @Test
    fun activityStarts() {
        val controller = Robolectric.buildActivity(MainActivity::class.java).setup()
        assertNotNull(controller.get())
    }
}
