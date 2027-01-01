package com.ates.hesap

import java.io.File
import org.junit.Assert.*
import org.junit.Test

class AndroidPageAssetsTest {
    @Test fun nativeDocumentDoesNotDependOnCachedExternalStyles() {
        val root = File("src/main/assets")
        val html = root.resolve("finans-ilk-prototip.html").readText()
        val css = root.resolve("android-ui.css").readText()
        val rendered = AndroidPageAssets.inject(html, css, 6)
        assertTrue(rendered.contains("android-bridge.js?v=6"))
        assertFalse(rendered.contains("href=\"/assets/android-ui.css"))
        assertTrue(rendered.contains("<style id=\"hesap-android-ui\">$css</style>"))
        assertFalse(rendered.contains("env(safe-area-inset-"))
        val report = File("build/reports/native-page/hesap.html")
        report.parentFile.mkdirs()
        report.writeText(rendered)
    }
}
