package com.atesoz.vocab

import android.view.View
import android.view.ViewTreeObserver

/** Keep Android's starting window until a complete WebView frame is queued. */
internal class LaunchGate(private val view: View) : ViewTreeObserver.OnPreDrawListener {
    var isOpen = false
        private set

    init { view.viewTreeObserver.addOnPreDrawListener(this) }

    override fun onPreDraw(): Boolean {
        if (!isOpen) return false
        view.viewTreeObserver.removeOnPreDrawListener(this)
        return true
    }

    fun open() {
        if (isOpen) return
        isOpen = true
        view.invalidate()
    }
}
