package com.varabyte.truthish.subjects

import com.varabyte.truthish.Correspondence

/**
 * Assertions about a [KeyedSubject]'s entries, e.g. a map's, whose values are compared using a [Correspondence] (while
 * their keys are still compared with direct equality).
 *
 * Like [KeyedSubject], mismatched entries are paired by key by default.
 *
 * @param C The type of the container the entries came from, so extensions can apply to one kind of container only,
 *   e.g. `containsExactly(Map)` after comparing a map's values.
 */
class KeyedCorrespondenceSubject<C, K, V, E> internal constructor(
    parent: KeyedSubject<C, K, V>,
    correspondence: Correspondence<V, E>,
) : CorrespondenceSubject<Pair<K, V>, Pair<K, E>>(
    parent,
    Correspondence(correspondence.description) { actual, expected ->
        actual.first == expected.first && correspondence.compare(actual.second, expected.second)
    },
    pairing = { actual, expected -> actual.first == expected.first },
)
