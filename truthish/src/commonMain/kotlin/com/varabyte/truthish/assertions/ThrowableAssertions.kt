package com.varabyte.truthish.assertions

import com.varabyte.truthish.failure.SkipStrategy
import com.varabyte.truthish.failure.derivedFrom
import com.varabyte.truthish.failure.findSimpleName
import com.varabyte.truthish.failure.valueOf
import com.varabyte.truthish.failure.withStrategy
import com.varabyte.truthish.subjects.Subject

/**
 * Returns a subject for this throwable's message, reporting a failure if it has none.
 *
 * To check that a throwable has no message, use `assertThat(e.message).isNull()`.
 *
 * For example:
 * ```
 * val e = assertThrows<IllegalStateException> { parse("") }
 * assertThat(e).hasMessageThat().contains("empty")
 * ```
 */
fun Subject<out Throwable>.hasMessageThat(): Subject<String> {
    val path = "${findPath()}.message"
    val message = actual.message
    if (message == null) {
        Subject<String?>(message).derivedFrom(this).valueOf(path).isNotNull()
        return Subject("").withStrategy(SkipStrategy)
    }
    return Subject(message).derivedFrom(this).valueOf(path)
}

/**
 * Returns a subject for this throwable's cause, reporting a failure if it has none.
 *
 * To check that a throwable has no cause, use `assertThat(e.cause).isNull()`.
 *
 * For example:
 * ```
 * val e = assertThrows<IllegalStateException> { parse("") }
 * assertThat(e).hasCauseThat().isInstanceOf<IOException>()
 * ```
 */
fun Subject<out Throwable>.hasCauseThat(): Subject<Throwable> {
    val path = "${findPath()}.cause"
    val cause = actual.cause
    if (cause == null) {
        Subject<Throwable?>(cause).derivedFrom(this).valueOf(path).isNotNull()
        return Subject<Throwable>(actual).withStrategy(SkipStrategy)
    }
    return Subject(cause).derivedFrom(this).valueOf(path)
}

/** The start of the [valueOf] paths for this throwable's message and cause, e.g. `ParseException.cause`. */
private fun Subject<out Throwable>.findPath(): String {
    return valueOf ?: actual::class.findSimpleName() ?: "Throwable"
}
