package com.varabyte.truthish

import com.varabyte.truthish.assertions.*
import com.varabyte.truthish.failure.DetailsFor
import com.varabyte.truthish.failure.assertSubstrings
import kotlin.test.Test

class PairingAsserts {
    data class User(val id: Int, val name: String, val age: Int)

    @Test
    fun pairingDoesNotAffectPassingChecks() {
        val users = listOf(User(1, "Ann", 30), User(2, "Bob", 40))
        val subject = assertThat(users).pairingMismatchesWhen { actual, expected -> actual.id == expected.id }

        subject.containsExactly(User(2, "Bob", 40), User(1, "Ann", 30))
        subject.containsExactly(User(1, "Ann", 30), User(2, "Bob", 40)).inOrder()
        subject.containsExactly(listOf(User(1, "Ann", 30), User(2, "Bob", 40))).inOrder()
        subject.containsExactly(arrayOf(User(1, "Ann", 30), User(2, "Bob", 40))).inOrder()
    }

    @Test
    fun singleMismatchHasNoBullet() {
        val e = assertThrows<AssertionError> {
            assertThat(listOf(User(1, "Ann", 30), User(2, "Bob", 41)))
                .pairingMismatchesWhen { actual, expected -> actual.id == expected.id }
                .containsExactly(User(1, "Ann", 30), User(2, "Bob", 40))
        }
        assertThat(e.message!!).isEqualTo(
            """
            A collection did not contain exactly the expected element(s)

            Expected exactly all elements from: [ User(id=1, name=Ann, age=30), User(id=2, name=Bob, age=40) ]
            But was                           : [ User(id=1, name=Ann, age=30), User(id=2, name=Bob, age=41) ]
            Mismatch                          : expected User(id=2, name=Bob, age=40)
                                                but was  User(id=2, name=Bob, age=41)

            """.trimIndent()
        )
    }

    @Test
    fun severalMismatchesHaveBulletsAndUnpairedElementsStayMissing() {
        val actual = listOf(User(1, "Ann", 30), User(2, "Bob", 41), User(3, "Cy", 25))
        val expected = listOf(User(1, "Ann", 30), User(2, "Bob", 40), User(3, "Cy", 26), User(4, "Diana", 50))

        val e = assertThrows<AssertionError> {
            assertThat(actual)
                .pairingMismatchesWhen { actual, expected -> actual.id == expected.id }
                .containsExactly(expected)
        }
        assertThat(e.message!!).isEqualTo(
            """
            A collection did not contain exactly the expected element(s)

            Expected exactly all elements from: [ User(id=1, name=Ann, age=30), User(id=2, name=Bob, age=40), User(id=3, name=Cy, age=26), User(id=4, name=Diana, age=50) ]
            But was                           : [ User(id=1, name=Ann, age=30), User(id=2, name=Bob, age=41), User(id=3, name=Cy, age=25) ]
            Missing                           : [ User(id=4, name=Diana, age=50) ]
            Mismatch                          : • expected User(id=2, name=Bob, age=40)
                                                  but was  User(id=2, name=Bob, age=41)
                                                • expected User(id=3, name=Cy, age=26)
                                                  but was  User(id=3, name=Cy, age=25)

            """.trimIndent()
        )
    }

    @Test
    fun unpairedExtraneousElementsStayExtraneous() {
        assertThrows<AssertionError> {
            assertThat(listOf(User(2, "Bob", 41), User(5, "Eve", 22)))
                .pairingMismatchesWhen { actual, expected -> actual.id == expected.id }
                .containsExactly(User(2, "Bob", 40))
        }.assertSubstrings(
            DetailsFor.EXTRANEOUS, "[ User(id=5, name=Eve, age=22) ]",
            DetailsFor.MISMATCH, "expected User(id=2, name=Bob, age=40)",
            "but was  User(id=2, name=Bob, age=41)",
        )
    }

    @Test
    fun elementsLinkedToSeveralOthersAreShownTogether() {
        val actual = listOf(
            User(2, "Bob", 41), User(2, "Bob", 42),
            User(3, "Cy", 25),
            User(4, "Diana", 52),
            User(5, "Eve", 22), User(5, "Eva", 23),
        )
        val expected = listOf(
            User(2, "Bob", 40),
            User(3, "Cy", 26),
            User(4, "Diana", 50), User(4, "Dee", 51),
            User(5, "Eve", 20), User(5, "Eva", 21),
        )

        val e = assertThrows<AssertionError> {
            assertThat(actual)
                .pairingMismatchesWhen { actual, expected -> actual.id == expected.id }
                .containsExactly(expected)
        }
        assertThat(e.message!!).isEqualTo(
            """
            A collection did not contain exactly the expected element(s)

            Expected exactly all elements from: [ User(id=2, name=Bob, age=40), User(id=3, name=Cy, age=26), User(id=4, name=Diana, age=50), User(id=4, name=Dee, age=51), User(id=5, name=Eve, age=20), User(id=5, name=Eva, age=21) ]
            But was                           : [ User(id=2, name=Bob, age=41), User(id=2, name=Bob, age=42), User(id=3, name=Cy, age=25), User(id=4, name=Diana, age=52), User(id=5, name=Eve, age=22), User(id=5, name=Eva, age=23) ]
            Mismatch                          : • expected User(id=2, name=Bob, age=40)
                                                  but was  User(id=2, name=Bob, age=41)
                                                           User(id=2, name=Bob, age=42)
                                                • expected User(id=3, name=Cy, age=26)
                                                  but was  User(id=3, name=Cy, age=25)
                                                • expected User(id=4, name=Diana, age=50)
                                                           User(id=4, name=Dee, age=51)
                                                  but was  User(id=4, name=Diana, age=52)
                                                • expected User(id=5, name=Eve, age=20)
                                                           User(id=5, name=Eva, age=21)
                                                  but was  User(id=5, name=Eve, age=22)
                                                           User(id=5, name=Eva, age=23)

            """.trimIndent()
        )
    }

    @Test
    fun matchedElementsAreNeverPaired() {
        val ann = User(1, "Ann", 30)
        assertThrows<AssertionError> {
            assertThat(listOf(ann, ann, User(2, "Bob", 41)))
                .pairingMismatchesWhen { actual, expected ->
                    check(actual != ann && expected != ann) { "matched elements should never be paired" }
                    actual.id == expected.id
                }
                .containsExactly(ann, ann, User(2, "Bob", 40))
        }.assertSubstrings(
            DetailsFor.MISMATCH, "expected User(id=2, name=Bob, age=40)",
            "but was  User(id=2, name=Bob, age=41)",
        )
    }

    @Test
    fun explanationsFollowCleanPairs() {
        val actual = listOf(User(1, "Ann", 30), User(2, "Bob", 41), User(3, "Cy", 25), User(4, "Diana", 50))
        val expected = listOf(User(1, "Ann", 30), User(2, "Bob", 40), User(3, "Cy", 26), User(4, "Dee", 50))

        val e = assertThrows<AssertionError> {
            assertThat(actual)
                .pairingMismatchesWhen { actual, expected -> actual.id == expected.id }
                .explainingMismatchesWith { actual, expected ->
                    if (actual.age != expected.age) "age is off by ${actual.age - expected.age}" else null
                }
                .containsExactly(expected)
        }
        assertThat(e.message!!).isEqualTo(
            """
            A collection did not contain exactly the expected element(s)

            Expected exactly all elements from: [ User(id=1, name=Ann, age=30), User(id=2, name=Bob, age=40), User(id=3, name=Cy, age=26), User(id=4, name=Dee, age=50) ]
            But was                           : [ User(id=1, name=Ann, age=30), User(id=2, name=Bob, age=41), User(id=3, name=Cy, age=25), User(id=4, name=Diana, age=50) ]
            Mismatch                          : • expected User(id=2, name=Bob, age=40)
                                                  but was  User(id=2, name=Bob, age=41)
                                                  → age is off by 1
                                                • expected User(id=3, name=Cy, age=26)
                                                  but was  User(id=3, name=Cy, age=25)
                                                  → age is off by -1
                                                • expected User(id=4, name=Dee, age=50)
                                                  but was  User(id=4, name=Diana, age=50)

            """.trimIndent()
        )
    }

    @Test
    fun multiLineExplanationsAreIndented() {
        val e = assertThrows<AssertionError> {
            assertThat(listOf(User(2, "Bob", 41)))
                .pairingMismatchesWhen { actual, expected -> actual.id == expected.id }
                .explainingMismatchesWith { _, _ -> "age is off by 1\nname is the same" }
                .containsExactly(User(2, "Bob", 40))
        }
        assertThat(e.message!!).isEqualTo(
            """
            A collection did not contain exactly the expected element(s)

            Expected exactly all elements from: [ User(id=2, name=Bob, age=40) ]
            But was                           : [ User(id=2, name=Bob, age=41) ]
            Mismatch                          : expected User(id=2, name=Bob, age=40)
                                                but was  User(id=2, name=Bob, age=41)
                                                → age is off by 1
                                                  name is the same

            """.trimIndent()
        )
    }

    @Test
    fun ambiguousGroupsAreNotExplained() {
        val actual = listOf(User(2, "Bob", 41), User(2, "Bob", 42), User(3, "Cy", 25))
        val expected = listOf(User(2, "Bob", 40), User(3, "Cy", 26))

        val e = assertThrows<AssertionError> {
            assertThat(actual)
                .pairingMismatchesWhen { actual, expected -> actual.id == expected.id }
                .explainingMismatchesWith { actual, expected ->
                    check(actual.id != 2) { "ambiguous groups should never be explained" }
                    "age is off by ${actual.age - expected.age}"
                }
                .containsExactly(expected)
        }
        assertThat(e.message!!).isEqualTo(
            """
            A collection did not contain exactly the expected element(s)

            Expected exactly all elements from: [ User(id=2, name=Bob, age=40), User(id=3, name=Cy, age=26) ]
            But was                           : [ User(id=2, name=Bob, age=41), User(id=2, name=Bob, age=42), User(id=3, name=Cy, age=25) ]
            Mismatch                          : • expected User(id=2, name=Bob, age=40)
                                                  but was  User(id=2, name=Bob, age=41)
                                                           User(id=2, name=Bob, age=42)
                                                • expected User(id=3, name=Cy, age=26)
                                                  but was  User(id=3, name=Cy, age=25)
                                                  → age is off by -1
            Note                              : Some mismatches could pair with more than one element, so they weren't explained

            """.trimIndent()
        )

        // Without an explainer, there's nothing to note
        val unexplained = assertThrows<AssertionError> {
            assertThat(actual)
                .pairingMismatchesWhen { actual, expected -> actual.id == expected.id }
                .containsExactly(expected)
        }
        assertThat(unexplained.message!!).doesNotContain(DetailsFor.NOTE)
    }

    @Test
    fun explanationsThatThrowAreReported() {
        assertThrows<AssertionError> {
            assertThat(listOf(User(1, "Ann", 31), User(2, "Bob", 41)))
                .pairingMismatchesWhen { actual, expected -> actual.id == expected.id }
                .explainingMismatchesWith { actual, _ ->
                    check(actual.name != "Bob") { "bad explanation" }
                    "age is off"
                }
                .containsExactly(User(1, "Ann", 30), User(2, "Bob", 40))
        }.assertSubstrings(
            "→ age is off",
            "→ explanation threw IllegalStateException: bad explanation",
        )

        assertThrows<AssertionError> {
            assertThat(listOf(User(2, "Bob", 41)))
                .pairingMismatchesWhen { actual, expected -> actual.id == expected.id }
                .explainingMismatchesWith { _, _ -> throw IllegalArgumentException() }
                .containsExactly(User(2, "Bob", 40))
        }.assertSubstrings("→ explanation threw IllegalArgumentException\n")
    }

    @Test
    fun pairedFailuresKeepTheAssertionMessage() {
        assertThrows<AssertionError> {
            assertWithMessage("Users should match")
                .that(listOf(User(2, "Bob", 41)))
                .pairingMismatchesWhen { actual, expected -> actual.id == expected.id }
                .containsExactly(User(2, "Bob", 40))
        }.assertSubstrings(DetailsFor.MESSAGE, "Users should match", DetailsFor.MISMATCH)
    }
}
