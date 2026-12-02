package com.varabyte.truthish.util.stacktrace

// e.g. at 2 test.kexe 0x100f91fdf kfun:com.varabyte.truthish.AssertAllTest.AssertAllTest$assertAllCallstacksAreCorrect$lambda.invoke#internal + 195 (/Users/me/truthish/src/commonTest/kotlin/com/varabyte/truthish/AssertAllTest.kt:125:31)
// Linux and Windows stack traces may lack the file and line.
internal actual val stackTraceFormat: StackTraceFormat? = StackTraceFormat(
    frame = Regex("\\s+at .+kfun:(.+)"),
    // A lambda is called through e.g. `kotlin.Function1#invoke(1:0){}1:1 + 99` and a `$<bridge-DNC>invoke` frame,
    // which points at the line of the call that was passed the lambda
    glueFrame = Regex("^kotlin\\.|<bridge-"),
)