package com.varabyte.truthish.subjects

import com.varabyte.truthish.failure.Reportable

/**
 * A value under test, which assertions are made against.
 *
 * Assertions are extension functions in the `com.varabyte.truthish.assertions` package, on a subject of the type they
 * apply to, e.g. `Subject<String>.startsWith`.
 *
 * Truthish subclasses a subject only when its assertions need state computed from the value, e.g. [IterableSubject],
 * which reads its iterable only once.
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
