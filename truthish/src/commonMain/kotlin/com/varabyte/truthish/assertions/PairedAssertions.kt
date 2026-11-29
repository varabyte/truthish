package com.varabyte.truthish.assertions

import com.varabyte.truthish.subjects.OrderedAsserter
import com.varabyte.truthish.subjects.PairedSubject
import kotlin.jvm.JvmName

fun <A, E> PairedSubject<A, E>.containsExactly(other: Iterable<E>): OrderedAsserter = asserter.containsExactly(other)

fun <A, E> PairedSubject<A, E>.containsExactly(vararg elements: E) = containsExactly(elements.asIterable())

// Avoids a clash on the JVM with the `vararg` overload, which also compiles to an array parameter
@JvmName("containsExactlyArray")
fun <A, E> PairedSubject<A, E>.containsExactly(other: Array<out E>) = containsExactly(*other)
