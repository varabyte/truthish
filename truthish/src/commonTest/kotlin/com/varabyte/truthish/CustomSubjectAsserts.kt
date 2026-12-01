package com.varabyte.truthish

import com.varabyte.truthish.failure.DetailsFor
import com.varabyte.truthish.failure.MultipleReportsError
import com.varabyte.truthish.failure.Summaries
import com.varabyte.truthish.failure.assertSubstrings
import com.varabyte.truthish.failure.derivedFrom
import com.varabyte.truthish.failure.valueOf
import com.varabyte.truthish.assertions.*
import com.varabyte.truthish.subjects.ElementsSubject
import com.varabyte.truthish.subjects.KeyedSubject
import com.varabyte.truthish.subjects.Subject
import kotlin.test.Test

class CustomSubjectAsserts {
    // region PersonSubject

    class Person(val name: String)

    class PersonSubject(private val person: Person) : Subject<Person>(person) {
        fun hasName(name: String) = Subject(person.name).derivedFrom(this).valueOf("Person.name").isEqualTo(name)
    }

    private fun AssertionEntryPoint.that(person: Person) = prepare(PersonSubject(person))
    private fun assertThat(person: Person) = AssertionEntryPoint.that(person)

    private val alice = Person("Alice")
    private val bob = Person("Bob")

    // endregion

    // region MultimapSubject

    class Multimap<K, V>(val valuesByKey: Map<K, List<V>>)

    class MultimapSubject<K, V>(actual: Multimap<K, V>) : KeyedSubject<Multimap<K, V>, K, V>(actual) {
        override fun Multimap<K, V>.toIterable() = valuesByKey.flatMap { (key, values) -> values.map { key to it } }
    }

    private fun <K, V> AssertionEntryPoint.that(multimap: Multimap<K, V>) = prepare(MultimapSubject(multimap))
    private fun <K, V> assertThat(multimap: Multimap<K, V>) = AssertionEntryPoint.that(multimap)

    // endregion

    // region LinesSubject

    class LinesSubject(text: String, private val skipBlankLines: Boolean) : ElementsSubject<String, String>(text) {
        // `toIterable` once ran during base class construction, before subclass fields were set. Reading a field here
        // makes sure we don't accidentally regress.
        override fun String.toIterable() = lines().filter { !skipBlankLines || it.isNotBlank() }
    }

    @Suppress("SameParameterValue")
    private fun assertThatLines(text: String, skipBlankLines: Boolean) =
        AssertionEntryPoint.prepare(LinesSubject(text, skipBlankLines))

    // endregion

    @Test
    fun customSubjectInAssertThat() {
        assertThat(alice).hasName("Alice")

        assertThrows<AssertionError> {
            assertThat(alice).hasName("Bob")
        }.assertSubstrings(Summaries.EXPECTED_EQUAL, DetailsFor.VALUE_OF, "Person.name")
    }

    @Test
    fun customKeyedSubject() {
        // Test true statements

        val multimap = Multimap(mapOf("a" to listOf(1, 2), "b" to listOf(3)))
        assertThat(multimap).contains("a" to 2)
        assertThat(multimap).containsExactly("a" to 1, "a" to 2, "b" to 3)
        assertThat(multimap).containsKey("a")
        assertThat(multimap).doesNotContainKey("c")
        assertThat(multimap).containsValue(2)
        assertThat(multimap).doesNotContainValue(4)
        assertThat(multimap).containsEntry("a", 2)
        assertThat(multimap).doesNotContainEntry("a", 3)

        // Test false statements

        assertThrows<AssertionError> {
            assertThat(multimap).doesNotContainKey("a")
        }.assertSubstrings(Summaries.EXPECTED_COLLECTION_NOT_CONTAINS, "{ \"a\", \"b\" }")
        assertThrows<AssertionError> {
            assertThat(multimap).containsValue(4)
        }.assertSubstrings(Summaries.EXPECTED_COLLECTION_CONTAINS, "[ 1, 2, 3 ]")
        assertThrows<AssertionError> {
            assertThat(multimap).containsEntry("a", 3)
        }.assertSubstrings(Summaries.EXPECTED_COLLECTION_CONTAINS, "[ \"a\" to 1, \"a\" to 2, \"b\" to 3 ]")

        assertThrows<AssertionError> {
            assertThat(multimap).containsExactly("a" to 1, "a" to 2, "b" to 4)
        }.assertSubstrings(
            Summaries.EXPECTED_COLLECTION_CONTAINS_EXACTLY,
            // Paired by key, like a map's entries
            DetailsFor.MISMATCH, "expected \"b\" to 4", "but was  \"b\" to 3",
        )
    }

    @Test
    fun customKeyedSubjectExplainingMismatches() {
        val multimap = Multimap(mapOf("a" to listOf(1, 2), "b" to listOf(3)))

        assertThrows<AssertionError> {
            assertThat(multimap)
                .explainingMismatchesWith { actual, expected -> "off by ${actual - expected}" }
                .containsExactly(listOf("a" to 1, "a" to 2, "b" to 5))
        }.assertSubstrings(
            Summaries.EXPECTED_COLLECTION_CONTAINS_EXACTLY,
            DetailsFor.MISMATCH, "expected \"b\" to 5", "but was  \"b\" to 3", "→ off by -2",
        )
    }

    @Test
    fun customKeyedSubjectComparingValues() {
        val multimap = Multimap(mapOf("a" to listOf("apple", "avocado"), "b" to listOf("banana")))
        val hasLength = Correspondence("has length") { word: String, length: Int -> word.length == length }
        assertThat(multimap).comparingValuesUsing(hasLength).containsExactly("a" to 5, "a" to 7, "b" to 6)

        assertThrows<AssertionError> {
            assertThat(multimap).comparingValuesUsing(hasLength).containsExactly("a" to 5, "a" to 7, "b" to 5)
        }.assertSubstrings(
            Summaries.EXPECTED_COLLECTION_CONTAINS_EXACTLY,
            DetailsFor.TESTING_WHETHER, "actual value has length expected value",
            DetailsFor.MISMATCH, "expected \"b\" to 5", "but was  \"b\" to \"banana\"",
        )
    }

    @Test
    fun customElementsSubjectCanUseItsOwnState() {
        assertThatLines("b\n\na", skipBlankLines = false).containsExactly("b", "", "a").inOrder()
        assertThatLines("b\n\na", skipBlankLines = true).containsExactly("b", "a").inOrder()
    }

    @Test
    fun customSubjectInAssertAll() {
        assertAll {
            that(alice).hasName("Alice")
            that(bob).hasName("Bob")
        }

        assertThrows<MultipleReportsError> {
            assertAll {
                that(alice).hasName("Bob")
                that(bob).hasName("Alice")
            }
        }.let { e ->
            assertThat(e.reports.size).isEqualTo(2)
            e.assertSubstrings(
                Summaries.EXPECTED_EQUAL, DetailsFor.VALUE_OF, "Person.name", "\"Bob\"", "\"Alice\"",
                Summaries.EXPECTED_EQUAL, DetailsFor.VALUE_OF, "Person.name", "\"Alice\"", "\"Bob\"",
            )
        }
    }

    @Test
    fun customSubjectWithMessage() {
        assertWithMessage(TEST_MESSAGE).that(alice).hasName("Alice")

        assertThrows<AssertionError> {
            assertWithMessage(TEST_MESSAGE).that(alice).hasName("Bob")
        }.assertSubstrings(Summaries.EXPECTED_EQUAL, DetailsFor.MESSAGE, TEST_MESSAGE, DetailsFor.VALUE_OF, "Person.name")

        assertThrows<MultipleReportsError> {
            assertAll {
                withMessage(TEST_MESSAGE).that(alice).hasName("Bob")
                that(bob).hasName("Alice")
            }
        }.let { e ->
            assertThat(e.reports.size).isEqualTo(2)
            e.assertSubstrings(DetailsFor.MESSAGE, TEST_MESSAGE, DetailsFor.VALUE_OF, "Person.name")
        }
    }
}
