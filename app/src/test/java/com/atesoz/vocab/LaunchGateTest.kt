package com.atesoz.vocab

import android.view.View
import org.junit.Assert.*
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [28])
class LaunchGateTest {
    @Test fun loadingFramesStayBehindStartingWindowUntilVisualCommit() {
        val view = View(RuntimeEnvironment.getApplication())
        val gate = LaunchGate(view)
        // Android cancels each incomplete Activity draw, leaving the starting window.
        repeat(3) { assertTrue(view.viewTreeObserver.dispatchOnPreDraw()) }
        gate.open()
        assertFalse(view.viewTreeObserver.dispatchOnPreDraw())
        // Removing the listener means normal draws keep running after launch.
        repeat(3) { assertFalse(view.viewTreeObserver.dispatchOnPreDraw()) }
        gate.open()
        assertFalse(view.viewTreeObserver.dispatchOnPreDraw())
    }
}
