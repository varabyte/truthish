package com.varabyte.truthish.failure

import com.varabyte.truthish.assertThat
import com.varabyte.truthish.assertThrows
import com.varabyte.truthish.assertions.*
import kotlin.test.Test

class ReportableTest {
    class Stub

    @Test
    fun assertNamed() {
        val stub: Stub? = Stub()
        assertThrows<AssertionError> {
            assertThat(stub).named("Stubby McStubberson").isNull()
        }.assertSubstrings("Stubby McStubberson")
    }
}
