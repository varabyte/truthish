package com.varabyte.truthish

import com.varabyte.truthish.assertions.*
import com.varabyte.truthish.failure.assertSubstrings
import kotlin.test.Test

class ModifiersTest {
    class Stub

    @Test
    fun assertNamed() {
        val stub: Stub? = Stub()
        assertThrows<AssertionError> {
            assertThat(stub).named("Stubby McStubberson").isNull()
        }.assertSubstrings("Stubby McStubberson")
    }
}
