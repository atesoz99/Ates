package com.ates.hesap

/** Bundle styles with the document so stale or missing CSS cannot expose the underlay. */
internal object AndroidPageAssets {
    fun inject(html: String, css: String, revision: Int): String = html
        .replace(Regex("env\\(safe-area-inset-(?:top|right|bottom|left)\\)"), "0px")
        .replaceFirst("<head>", "<head><script src=\"/assets/android-bridge.js?v=$revision\"></script>")
        .replaceFirst("</head>", "<style id=\"hesap-android-ui\">$css</style></head>")
}
