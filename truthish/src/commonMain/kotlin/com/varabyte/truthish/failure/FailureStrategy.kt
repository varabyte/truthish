package com.varabyte.truthish.failure

import com.varabyte.truthish.assertAll

/**
 * A strategy for how an assertion failure should be handled.
 *
 * The most common strategy is to throw an exception, but a custom strategy can be registered with
 * a [Reportable] if needed.
 */
interface FailureStrategy {
    /** Handles a failed assertion's [report], e.g. by throwing an error or by collecting it for later. */
    fun handle(report: Report)
}

/**
 * A strategy that will cause the test to fail immediately.
 */
class AssertionStrategy : FailureStrategy {
    override fun handle(report: Report) {
        throw report.toAssertionError()
    }
}

/**
 * A strategy that collects reports and defers them from asserting until we request it.
 *
 * This is useful for cases where multiple assertions are being made in a group, and you want to collect all the
 * failures at the same time, instead of dying on the first one you run into.
 */
class DeferredStrategy(private val summary: String? = null) : FailureStrategy {
    private val reports = mutableListOf<Report>()

    // e.g. JVM: at com.varabyte.truthish.AssertAllTest.assertAllCallstacksAreCorrect(AssertAllTest.kt:133)
    // exclude slashes so as not to clash with js node
    private val jvmCallstackRegex = Regex("\\s+at ([^ /]+\\.kt:\\d+[^ ]+)")

    // e.g. Node: at /Users/d9n/Code/1p/truthish/src/commonTest/kotlin/com/varabyte/truthish/AssertAllTest.kt:18:25
    // NOTE: There are also callstack lines like "at AssertAllTest.protoOf.assertAllCollectsMultipleErrors_tljnxt_k$ (/Users/d9n/Code/1p/truthish/src/commonTest/kotlin/com/varabyte/truthish/AssertAllTest.kt:14:13)"
    //       but I think we can skip over them and still get the user callstack line that we want, as user code will
    //       always(?) look like this.
    private val jsNodeCallstackRegex = Regex("\\s+at (/[^)]+)\\)?")

    // e.g. at 1 test.kexe 0x104adf41f kfun:com.varabyte.truthish.AssertAllTest#assertAllCallstacksAreCorrect(){} + 1847 (/Users/d9n/Code/1p/truthish/src/commonTest/kotlin/com/varabyte/truthish/AssertAllTest.kt:133:21)
    private val knCallstackRegex = Regex("\\s+at.+kfun:(.+)")

    // Truthish's own frames, e.g. JVM: `com.varabyte.truthish.assertions.StringAssertionsKt.isEqualTo(...)`, or for a
    // top-level function in Kotlin/Native: `com.varabyte.truthish.assertions#isEqualTo__at__...`
    private val truthishCallstackRegex = Regex("^com\\.varabyte\\.truthish\\.(assertions|failure|subjects)[.#]")

    // e.g. at protoOf.assertAllCallstacksAreCorrect_nyk2hi(/var/folders/5x/f_r3s2p53rx2l_lffc7m9nmw0000gn/T/_karma_webpack_413015/commons.js:29616)
    private val jsBrowserCallstackRegex = Regex("\\.js\\?")

    override fun handle(report: Report) {
        reports.add(report)

        val callstackLine =
            Throwable()
            .stackTraceToString()
            // Reject JS browser callstacks because they're mangled
            .takeUnless { jsBrowserCallstackRegex.containsMatchIn(it) }
            ?.split("\n")
            ?.drop(1) // Drop "java.lang.Throwable" line
            ?.asSequence()
            ?.mapNotNull { stackTraceLine ->
                jvmCallstackRegex.matchEntire(stackTraceLine)
                    ?: knCallstackRegex.matchEntire(stackTraceLine)
                    ?: jsNodeCallstackRegex.matchEntire(stackTraceLine)
            }
            ?.map { match -> match.groupValues[1] }
            ?.filterNot {
                truthishCallstackRegex.containsMatchIn(it)
                        || it.startsWith("kotlin.") // Kotlin/Native
            }
            ?.firstOrNull()

        if (callstackLine != null) {
            report.details.add(DetailsFor.AT to AnyStringifier(callstackLine))
        }
    }

    /** Throws an error listing every report collected so far, if there are any. */
    fun handleNow() {
        if (reports.isNotEmpty()) {
            throw MultipleReportsError(reports, summary)
        }
    }
}

/**
 * A strategy that ignores every failure.
 *
 * This is useful for a subject that is already considered invalid after an earlier failure (e.g. one returned for a
 * derived value that turned out to be missing), at which point later assertions would just be noise.
 *
 * This is especially important in an [assertAll] block, where failures aren't simply thrown on the first error but
 * are instead collected in their entirety.
 */
object SkipStrategy : FailureStrategy {
    override fun handle(report: Report) = Unit
}
