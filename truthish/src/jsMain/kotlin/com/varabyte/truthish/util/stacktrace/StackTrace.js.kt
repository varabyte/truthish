package com.varabyte.truthish.util.stacktrace

// e.g. Node: at AssertAllTest$assertAllCallstacksAreCorrect$lambda (/Users/me/truthish/src/commonTest/kotlin/com/varabyte/truthish/AssertAllTest.kt:125:31)
// Only frames with file paths are matched: in a browser, frames point at a URL of bundled, mangled code, which isn't
// worth showing.
internal actual val stackTraceFormat: StackTraceFormat? = StackTraceFormat(frame = Regex("\\s+at (.+ \\(/.+\\)|/.+)"))