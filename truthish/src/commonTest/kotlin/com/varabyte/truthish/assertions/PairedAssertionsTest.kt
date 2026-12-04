package com.varabyte.truthish.assertions

import com.varabyte.truthish.*
import com.varabyte.truthish.failure.DetailsFor
import com.varabyte.truthish.failure.MultipleReportsError
import com.varabyte.truthish.failure.assertSubstrings
import kotlin.test.Test
import kotlin.test.fail

class PairedAssertionsTest {
    data class User(val id: Int, val name: String, val age: Int)

    @Test
    fun pairingIsSkippedWhenChecksPass() {
        val subject = assertThat(listOf(User(1, "Ann", 30), User(2, "Bob", 40)))
            .pairingMismatchesWhen { _, _ -> fail("should not be called") }

        subject.containsExactly(User(2, "Bob", 40), User(1, "Ann", 30))
        subject.containsExactly(User(1, "Ann", 30), User(2, "Bob", 40)).inOrder()
        subject.containsExactly(listOf(User(1, "Ann", 30), User(2, "Bob", 40))).inOrder()
        subject.containsExactly(arrayOf(User(1, "Ann", 30), User(2, "Bob", 40))).inOrder()
        subject.containsAllIn(User(1, "Ann", 30)).inOrder()
        subject.containsAllIn(listOf(User(1, "Ann", 30), User(2, "Bob", 40))).inOrder(consecutive = true)
        subject.containsAllIn(arrayOf(User(1, "Ann", 30), User(2, "Bob", 40))).inOrder()
        subject.contains(User(2, "Bob", 40))
    }

    @Test
    fun pairingIsNotTriggeredOnMatchingElements() {
        val ann = User(1, "Ann", 30)
        val evaluated = mutableSetOf<User>()
        assertThrows<AssertionError> {
            assertThat(listOf(ann, ann, User(2, "Bob", 41)))
                .pairingMismatchesWhen { actual, expected ->
                    evaluated.add(actual)
                    evaluated.add(expected)
                    actual.id == expected.id
                }
                .containsExactly(ann, ann, User(2, "Bob", 40))
        }.assertSubstrings(
            DetailsFor.MISMATCH, "expected User(id=2, name=Bob, age=40)",
            "but was  User(id=2, name=Bob, age=41)",
        )
        assertThat(evaluated).doesNotContain(ann)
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
    fun longMismatchRowsAreCutShort() {
        assertThrows<AssertionError> {
            assertThat((1..13).map { User(it, "User$it", 20) })
                .pairingMismatchesWhen { actual, expected -> actual.id == expected.id }
                .containsExactly((1..13).map { User(it, "User$it", 21) })
        }.assertSubstrings(
            DetailsFor.MISMATCH, "• expected User(id=1, name=User1, age=21)",
            "• expected User(id=11, name=User11, age=21)",
            "  but was  User(id=11, name=User11, age=20)",
            "… (2 more mismatches)",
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
    fun containsAllInPairsMissingElementsWithUnmatchedOnes() {
        val e = assertThrows<AssertionError> {
            assertThat(listOf(User(1, "Ann", 30), User(2, "Bob", 41), User(3, "Cy", 25)))
                .pairingMismatchesWhen { actual, expected -> actual.id == expected.id }
                .containsAllIn(User(1, "Ann", 30), User(2, "Bob", 40), User(4, "Diana", 50))
        }
        assertThat(e.message!!).isEqualTo(
            """
            A collection did not contain element(s)

            Expected all elements from: [ User(id=1, name=Ann, age=30), User(id=2, name=Bob, age=40), User(id=4, name=Diana, age=50) ]
            But was                   : [ User(id=1, name=Ann, age=30), User(id=2, name=Bob, age=41), User(id=3, name=Cy, age=25) ]
            Missing                   : [ User(id=4, name=Diana, age=50) ]
            Mismatch                  : expected User(id=2, name=Bob, age=40)
                                        but was  User(id=2, name=Bob, age=41)

            """.trimIndent()
        )
    }

    @Test
    fun containsPairsWithAnyElement() {
        val e = assertThrows<AssertionError> {
            assertThat(listOf(User(1, "Ann", 30), User(2, "Bob", 41)))
                .pairingMismatchesWhen { actual, expected -> actual.id == expected.id }
                .explainingMismatchesWith { actual, expected ->
                    if (actual.age != expected.age) "age is off by ${actual.age - expected.age}" else null
                }
                .contains(User(2, "Bob", 40))
        }
        assertThat(e.message!!).isEqualTo(
            """
            A collection did not contain element(s)

            Expected to contain: User(id=2, name=Bob, age=40)
            But was            : [ User(id=1, name=Ann, age=30), User(id=2, name=Bob, age=41) ]
            Mismatch           : expected User(id=2, name=Bob, age=40)
                                 but was  User(id=2, name=Bob, age=41)
                                 → age is off by 1

            """.trimIndent()
        )
    }

    @Test
    fun pairingByKeyPairsElementsWithEqualKeys() {
        assertThrows<AssertionError> {
            assertThat(listOf(User(1, "Ann", 30), User(2, "Bob", 41)))
                .pairingMismatchesBy { it.id }
                .containsExactly(User(1, "Ann", 30), User(2, "Bob", 40))
        }.assertSubstrings(
            DetailsFor.MISMATCH, "expected User(id=2, name=Bob, age=40)",
            "but was  User(id=2, name=Bob, age=41)",
        )
    }

    @Test
    fun pairingByKeyNeverPairsNullKeys() {
        data class Contact(val name: String, val email: String?)

        val e = assertThrows<AssertionError> {
            assertThat(listOf(Contact("Ann", null)))
                .pairingMismatchesBy { it.email }
                .containsExactly(Contact("Annie", null))
        }
        assertThat(e.message!!).isEqualTo(
            """
            A collection did not contain exactly the expected element(s)

            Expected exactly all elements from: [ Contact(name=Annie, email=null) ]
            But was                           : [ Contact(name=Ann, email=null) ]
            Missing                           : [ Contact(name=Annie, email=null) ]
            Extraneous                        : [ Contact(name=Ann, email=null) ]

            """.trimIndent()
        )
    }

    @Test
    fun correspondencesPairElementsOfDifferentTypes() {
        val warnings = listOf(
            "Variant `Outlined` is not public. Suppress with `PRIVATE_VARIANT`.",
            "Keyframes `Spin` is not public. Suppress with `KEYFRAMES_PRIVATE`.",
        )
        val e = assertThrows<AssertionError> {
            assertThat(warnings)
                .comparingElementsUsing("contains every substring in") { warning, substrings: List<String> ->
                    substrings.all { it in warning }
                }
                .pairingMismatchesWhen { warning, substrings -> substrings.first() in warning }
                .explainingMismatchesWith { warning, substrings ->
                    substrings.filterNot { it in warning }.joinToString(prefix = "is missing ")
                }
                .containsExactly(
                    listOf("Variant `Outlined`", "`PRIVATE_VARIANT`"),
                    listOf("Keyframes `Spin`", "`PRIVATE_KEYFRAMES`"),
                )
        }
        assertThat(e.message!!).isEqualTo(
            """
            A collection did not contain exactly the expected element(s)

            Expected exactly all elements from: [ [ "Variant `Outlined`", "`PRIVATE_VARIANT`" ], [ "Keyframes `Spin`", "`PRIVATE_KEYFRAMES`" ] ]
            But was                           : [ "Variant `Outlined` is not public. Suppress with `PRIVATE_VARIANT`.", "Keyframes `Spin` is not public. Suppress with `KEYFRAMES_PRIVATE`." ]
            Testing whether                   : actual value contains every substring in expected value
            Mismatch                          : expected [ "Keyframes `Spin`", "`PRIVATE_KEYFRAMES`" ]
                                                but was  "Keyframes `Spin` is not public. Suppress with `KEYFRAMES_PRIVATE`."
                                                → is missing `PRIVATE_KEYFRAMES`

            """.trimIndent()
        )
    }

    @Test
    fun pairingCorrespondencesPairAndExplainMismatches() {
        val containsAllSubstrings = PairingCorrespondence(
            Correspondence<String, List<String>>("contains every substring in") { text, substrings ->
                substrings.all { it in text }
            },
            pairer = { text, substrings -> substrings.any { it in text } },
            explainer = { text, substrings -> "is missing ${substrings.filterNot { it in text }}" },
        )
        val warnings = listOf(
            "Variant `Outlined` is not public. Suppress with `PRIVATE_VARIANT`.",
            "Keyframes `Spin` is not public. Suppress with `KEYFRAMES_PRIVATE`.",
        )
        val e = assertThrows<AssertionError> {
            assertThat(warnings)
                .comparingElementsUsing(containsAllSubstrings)
                .containsExactly(
                    listOf("Variant `Outlined`", "`PRIVATE_VARIANT`"),
                    listOf("Keyframes `Spin`", "`PRIVATE_KEYFRAMES`"),
                )
        }
        assertThat(e.message!!).isEqualTo(
            """
            A collection did not contain exactly the expected element(s)

            Expected exactly all elements from: [ [ "Variant `Outlined`", "`PRIVATE_VARIANT`" ], [ "Keyframes `Spin`", "`PRIVATE_KEYFRAMES`" ] ]
            But was                           : [ "Variant `Outlined` is not public. Suppress with `PRIVATE_VARIANT`.", "Keyframes `Spin` is not public. Suppress with `KEYFRAMES_PRIVATE`." ]
            Testing whether                   : actual value contains every substring in expected value
            Mismatch                          : expected [ "Keyframes `Spin`", "`PRIVATE_KEYFRAMES`" ]
                                                but was  "Keyframes `Spin` is not public. Suppress with `KEYFRAMES_PRIVATE`."
                                                → is missing [`PRIVATE_KEYFRAMES`]

            """.trimIndent()
        )
    }

    @Test
    fun pairingCorrespondencesWithoutAnExplainerStillPair() {
        val startsWithSameLetter = PairingCorrespondence(
            Correspondence.startsWith,
            pairer = { actual, expected -> actual.first() == expected.first() },
        )
        val e = assertThrows<AssertionError> {
            assertThat(listOf("apple", "banana"))
                .comparingElementsUsing(startsWithSameLetter)
                .containsExactly("app", "bean")
        }
        assertThat(e.message!!).isEqualTo(
            """
            A collection did not contain exactly the expected element(s)

            Expected exactly all elements from: [ "app", "bean" ]
            But was                           : [ "apple", "banana" ]
            Testing whether                   : actual value starts with expected value
            Mismatch                          : expected "bean"
                                                but was  "banana"

            """.trimIndent()
        )
    }

    @Test
    fun pairingCorrespondenceExplainersCanBeReplaced() {
        val startsWithSameLetter = PairingCorrespondence(
            Correspondence.startsWith,
            pairer = { actual, expected -> actual.first() == expected.first() },
            explainer = { _, _ -> "default explanation" },
        )
        val e = assertThrows<AssertionError> {
            assertThat(listOf("apple", "banana"))
                .comparingElementsUsing(startsWithSameLetter)
                .explainingMismatchesWith { _, _ -> "overridden explanation" }
                .containsExactly("app", "bean")
        }
        assertThat(e.message!!).isEqualTo(
            """
            A collection did not contain exactly the expected element(s)

            Expected exactly all elements from: [ "app", "bean" ]
            But was                           : [ "apple", "banana" ]
            Testing whether                   : actual value starts with expected value
            Mismatch                          : expected "bean"
                                                but was  "banana"
                                                → overridden explanation

            """.trimIndent()
        )
    }

    @Test
    fun elementsThatMayNotBeLeftOverAreNeverPaired() {
        // "ab" can match "a" or "b", so one of them is only possibly missing, and is never paired
        val e = assertThrows<AssertionError> {
            assertThat(listOf("ab", "zz"))
                .comparingElementsUsing(Correspondence.contains)
                .pairingMismatchesWhen { _, _ -> true }
                .containsExactly("a", "b", "c")
        }
        assertThat(e.message!!).isEqualTo(
            """
            A collection did not contain exactly the expected element(s)

            Expected exactly all elements from: [ "a", "b", "c" ]
            But was                           : [ "ab", "zz" ]
            Testing whether                   : actual value contains expected value
            Possibly missing                  : 1 of [ "a", "b" ]
            Mismatch                          : expected "c"
                                                but was  "zz"

            """.trimIndent()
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
    fun pairingPredicateExceptionsAreNotedOnce() {
        data class Contact(val id: Int, val name: String, val email: String?)

        fun String?.normalizedEmail(): String {
            val email = requireNotNull(this) { "no email" }.lowercase()
            check('@' in email) { "no @ in $email" }
            return email
        }

        val e = assertThrows<AssertionError> {
            assertThat(listOf(Contact(1, "Ann", "ann@a.com"), Contact(2, "Bob", null), Contact(5, "Eve", "eve-at-a.com")))
                .pairingMismatchesWhen { actual, expected ->
                    actual.email.normalizedEmail() == expected.email.normalizedEmail()
                }
                .containsExactly(
                    Contact(1, "Annie", "ANN@a.com"),
                    Contact(2, "Bob", "bob@a.com"),
                    Contact(5, "Eve", "eve@a.com"),
                )
        }
        assertThat(e.message!!).isEqualTo(
            """
            A collection did not contain exactly the expected element(s)

            Expected exactly all elements from: [ Contact(id=1, name=Annie, email=ANN@a.com), Contact(id=2, name=Bob, email=bob@a.com), Contact(id=5, name=Eve, email=eve@a.com) ]
            But was                           : [ Contact(id=1, name=Ann, email=ann@a.com), Contact(id=2, name=Bob, email=null), Contact(id=5, name=Eve, email=eve-at-a.com) ]
            Missing                           : [ Contact(id=2, name=Bob, email=bob@a.com), Contact(id=5, name=Eve, email=eve@a.com) ]
            Extraneous                        : [ Contact(id=2, name=Bob, email=null), Contact(id=5, name=Eve, email=eve-at-a.com) ]
            Mismatch                          : expected Contact(id=1, name=Annie, email=ANN@a.com)
                                                but was  Contact(id=1, name=Ann, email=ann@a.com)
            Note                              : The pairing predicate threw when evaluating these pairs:
                                                IllegalArgumentException → no email
                                                  actual   Contact(id=2, name=Bob, email=null)
                                                  expected Contact(id=1, name=Annie, email=ANN@a.com)
                                                IllegalStateException → no @ in eve-at-a.com
                                                  actual   Contact(id=5, name=Eve, email=eve-at-a.com)
                                                  expected Contact(id=1, name=Annie, email=ANN@a.com)

            """.trimIndent()
        )
    }

    @Test
    fun pairingPredicateExceptionsWithoutAMessageShowJustTheirType() {
        val e = assertThrows<AssertionError> {
            assertThat(listOf(User(1, "Ann", 31), User(2, "Bob", 41)))
                .pairingMismatchesWhen { actual, expected ->
                    if (actual.name == "Ann" && expected.name == "Bob") throw UnsupportedOperationException()
                    actual.id == expected.id
                }
                .containsExactly(User(1, "Ann", 30), User(2, "Bob", 40))
        }
        assertThat(e.message!!).isEqualTo(
            """
            A collection did not contain exactly the expected element(s)

            Expected exactly all elements from: [ User(id=1, name=Ann, age=30), User(id=2, name=Bob, age=40) ]
            But was                           : [ User(id=1, name=Ann, age=31), User(id=2, name=Bob, age=41) ]
            Mismatch                          : • expected User(id=1, name=Ann, age=30)
                                                  but was  User(id=1, name=Ann, age=31)
                                                • expected User(id=2, name=Bob, age=40)
                                                  but was  User(id=2, name=Bob, age=41)
            Note                              : The pairing predicate threw when evaluating these pairs:
                                                UnsupportedOperationException
                                                  actual   User(id=1, name=Ann, age=31)
                                                  expected User(id=2, name=Bob, age=40)

            """.trimIndent()
        )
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

    @Test
    fun pairedFailuresAreCollectedInsideAssertAll() {
        assertThrows<MultipleReportsError> {
            assertAll {
                that(listOf(User(2, "Bob", 41)))
                    .pairingMismatchesWhen { actual, expected -> actual.id == expected.id }
                    .containsExactly(User(2, "Bob", 40))
                that(mapOf("pear" to 3)).containsExactly(mapOf("pear" to 2))
            }
        }.let { e ->
            assertThat(e.reports.size).isEqualTo(2)
            e.assertSubstrings(
                DetailsFor.MISMATCH, "expected User(id=2, name=Bob, age=40)",
                DetailsFor.MISMATCH, "expected \"pear\" to 2",
            )
        }
    }
}
