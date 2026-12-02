package com.varabyte.truthish.util.stacktrace

// e.g. at com.varabyte.truthish.AssertAllTest.assertAllCallstacksAreCorrect$lambda$0(AssertAllTest.kt:125)
internal actual val stackTraceFormat: StackTraceFormat? = StackTraceFormat(frame = Regex("\\s+at (.+)"))