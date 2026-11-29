package com.varabyte.truthish.assertions

import com.varabyte.truthish.failure.Report
import com.varabyte.truthish.failure.Summaries
import com.varabyte.truthish.subjects.Subject

fun Subject<Boolean>.isTrue() {
    if (!actual) {
        report(Report(Summaries.EXPECTED_TRUE))
    }
}

fun Subject<Boolean>.isFalse() {
    if (actual) {
        report(Report(Summaries.EXPECTED_FALSE))
    }
}
