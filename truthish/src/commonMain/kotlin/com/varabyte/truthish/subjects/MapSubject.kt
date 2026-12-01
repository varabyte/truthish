package com.varabyte.truthish.subjects

/**
 * Return this map as an iterable of its entries, as pairs.
 *
 * We convert a map's entries to pairs because it is much easier for a user to write assertions around it,
 * e.g. `assertThat(map).contains('e' to 101)`
 */
// Return as a set, so reports show the entries the way a map is shown, e.g. `{ "a" to 1 }`
internal fun <K, V> Map<K, V>.toKeyValuePairs(): Iterable<Pair<K, V>> = entries.map { it.toPair() }.toSet()

/**
 * A subject useful for testing the state of a [Map]'s entries.
 *
 * Note that if you want to make assertions about a map's keys or values, you can assert against
 * them directly:
 *
 * ```
 * val asciiMap: Map<Char, Int> = ... // mapping of 'a-z' to their ascii codes
 *
 * assertThat(map).contains('e' to 101)
 * assertThat(map).containsKey('e')
 * assertThat(map).containsValue(101)
 * assertThat(map.keys).contains('e')
 * assertThat(map.values).contains(101)
 *
 * assertThat(map).containsAllIn('a' to 97, 'z' to 122)
 * assertThat(map.keys).containsAllIn('a', 'z')
 * assertThat(map.values).containsAllIn(97, 122)
 * ```
 */
class MapSubject<K, V>(actual: Map<K, V>) : ContainmentSubject<Map<K, V>, Pair<K, V>>(
    actual,
    // Maps are already keyed, so let's take advantage of that by registering a default pairing for them
    // This has the effect of highlighting differing expected / actual values that have the same key
    pairing = { actual, expected -> actual.first == expected.first },
) {
    override fun Map<K, V>.toIterable() = toKeyValuePairs()
}
