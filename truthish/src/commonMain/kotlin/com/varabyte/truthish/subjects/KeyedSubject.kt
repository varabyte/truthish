package com.varabyte.truthish.subjects

/**
 * A subject for a value of container type [C] that holds values of type [V] by keys of type [K], e.g. a map.
 *
 * Its elements are `key to value` pairs, e.g. `assertThat(map).contains('a' to 97)`.
 *
 * Mismatched entries with the same key are paired by default, so a failure report shows an entry whose value is wrong
 * next to the expected one.
 */
abstract class KeyedSubject<C, K, V> protected constructor(actual: C) :
    ContainmentSubject<C, Pair<K, V>>(actual, pairing = { actual, expected -> actual.first == expected.first })
