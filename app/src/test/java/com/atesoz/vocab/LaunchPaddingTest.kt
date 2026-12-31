package com.atesoz.vocab

import android.graphics.Rect
import android.graphics.drawable.ColorDrawable
import android.graphics.drawable.InsetDrawable
import android.graphics.drawable.LayerDrawable
import org.junit.Assert.*
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [28])
class LaunchPaddingTest {
    @Test fun launchBackgroundHasNoWindowContentPadding() {
        val context = RuntimeEnvironment.getApplication()
        val background = context.getDrawable(R.drawable.launch_background)!!
        val padding = Rect()
        background.getPadding(padding)
        assertEquals(Rect(0, 0, 0, 0), padding)
        val logo = context.getDrawable(R.drawable.splash_logo)!!
        logo.getPadding(padding)
        assertEquals(Rect(0, 0, 0, 0), padding)
    }

    @Test fun insetLogoPropagatesPaddingToLayerBackground() {
        // Reproduces the old resource structure: inset logo inside window background.
        val oldBackground = LayerDrawable(arrayOf(ColorDrawable(), InsetDrawable(ColorDrawable(), 24)))
        val padding = Rect()
        oldBackground.getPadding(padding)
        assertEquals(Rect(24, 24, 24, 24), padding)
    }
}
