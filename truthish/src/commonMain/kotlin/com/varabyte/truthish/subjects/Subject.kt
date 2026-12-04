package com.varabyte.truthish.subjects

import com.varabyte.truthish.failure.Reportable
import com.varabyte.truthish.named
import com.varabyte.truthish.withMessage
import com.varabyte.truthish.withStrategy

/**
 * A value under test, which assertions are made against.
 *
 * Assertions are extension functions in the `com.varabyte.truthish.assertions` package, on a subject of the type they
 * apply to, e.g. `Subject<String>.startsWith`.
 *
 * Truthish subclasses a subject only when its assertions need state computed from the value, e.g. [IterableSubject].
 *
 * To add your own checks:
 * - A check built from existing assertions can be an extension on an existing subject:
 *   ```
 *   fun Subject<String>.isUuid() = matches(Regex("[0-9a-f]{8}(-[0-9a-f]{4}){3}-[0-9a-f]{12}"))
 *   ```
 * - A check that needs the value itself belongs in a subclass that keeps the value, with the checks as members (a
 *   subject's value isn't visible outside Truthish):
 *   ```
 *   class PersonSubject(private val person: Person) : Subject<Person>(person) {
 *       // Setting `valueOf` is optional but recommended as it produces a clearer report.
 *       fun hasName(name: String) = Subject(person.name).derivedFrom(this).valueOf("Person.name").isEqualTo(name)
 *   }
 *   ```
 *   See [com.varabyte.truthish.AssertionEntryPoint] for how to make `assertThat` return it.
 */
// `actual` is internal so that it doesn't show up at the end of every assertion chain, e.g. `assertThat(x).actual`
open class Subject<T>(internal val actual: T) : Reportable()

/**
 * Copies [other]'s message, name and failure strategy, so this subject reports failures like it would.
 *
 * This pattern is useful if you are exposing a child subject from a parent subject. For example, imagine you created a
 * custom `UserSubject` and wanted to return a child `Subject<String>` representing the user's name. You could write:
 * ```
 * fun hasNameThat() = Subject(user.name).derivedFrom(this).valueOf("User.name")
 * ```
 */
fun <S : Subject<*>> S.derivedFrom(other: Subject<*>): S =
    named(other.name).withMessage(other.message).withStrategy(other.strategy)
