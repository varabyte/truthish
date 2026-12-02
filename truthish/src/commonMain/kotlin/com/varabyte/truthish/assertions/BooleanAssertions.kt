package com.varabyte.truthish.assertions

import com.varabyte.truthish.failure.Report
import com.varabyte.truthish.failure.Summaries
import com.varabyte.truthish.subjects.Subject

/**
 * Asserts that the value is `true`.
 */
fun Subject<Boolean>.isTrue() {
    if (!actual) {
        report(Report(Summaries.EXPECTED_TRUE))
    }
}

/**
 * Asserts that the value is `false`.
 */
fun Subject<Boolean>.isFalse() {
    if (actual) {
        report(Report(Summaries.EXPECTED_FALSE))
    }
}
