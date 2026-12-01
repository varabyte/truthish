package com.varabyte.truthish.subjects

import com.varabyte.truthish.Correspondence

/**
 * Assertions about a [KeyedSubject]'s entries, e.g. a map's, whose values are compared using a [Correspondence] (while
 * their keys are still compared with direct equality).
 *
 * Like [KeyedSubject], mismatched entries are paired by key by default.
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
