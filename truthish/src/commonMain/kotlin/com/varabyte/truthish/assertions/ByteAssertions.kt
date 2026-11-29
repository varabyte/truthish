package com.varabyte.truthish.assertions

import com.varabyte.truthish.failure.derivedFrom
import com.varabyte.truthish.subjects.Subject

// Bytes do not have their own range type (`1.toByte()..10.toByte()` is an `IntRange`), so check as an int
fun Subject<Byte>.isIn(range: IntRange) = Subject(actual.toInt()).derivedFrom(this).isIn(range)
fun Subject<Byte>.isNotIn(range: IntRange) = Subject(actual.toInt()).derivedFrom(this).isNotIn(range)
