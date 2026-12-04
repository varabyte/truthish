package com.varabyte.truthish

import com.varabyte.truthish.assertions.comparingElementsUsing
import com.varabyte.truthish.assertions.explainingMismatchesWith
import com.varabyte.truthish.assertions.pairingMismatchesWhen
import com.varabyte.truthish.subjects.ElementsSubject
import com.varabyte.truthish.subjects.PairedSubject

/**
 * A [Correspondence] bundled with how to pair and explain its mismatches, so it can be shared across tests.
 *
 * For example, to check warnings against the substrings each one should contain:
 * ```
 * // With a plain Correspondence
 * val containsAllSubstrings = Correspondence<String, List<String>>("contains every substring in") { text, substrings ->
 *     substrings.all { it in text }
 * }
 *
 * assertThat(warnings)
 *     .comparingElementsUsing(containsAllSubstrings)
 *     // Every other assertion using containsAllSubstrings needs to also specify the pairing logic.
 *     .pairingMismatchesWhen { text, substrings -> substrings.any { it in text } }
 *     .explainingMismatchesWith { text, substrings -> "is missing ${substrings.filterNot { it in text }}" }
 *     .containsExactly(expectedSubstrings)
 *
 * // With a PairingCorrespondence
 * val containsAllSubstrings = PairingCorrespondence(
 *     Correspondence<String, List<String>>("contains every substring in") { text, substrings ->
 *         substrings.all { it in text }
 *     },
 *     pairer = { text, substrings -> substrings.any { it in text } },
 *     explainer = { text, substrings -> "is missing ${substrings.filterNot { it in text }}" },
 * )
 *
 * assertThat(warnings)
 *     .comparingElementsUsing(containsAllSubstrings)
 *     .containsExactly(expectedSubstrings)
 * ```
 *
 * @param pairer See [ElementsSubject.pairingMismatchesWhen].
 * @param explainer See [PairedSubject.explainingMismatchesWith].
 *
 * @see ElementsSubject.comparingElementsUsing
 */
class PairingCorrespondence<in A, in E>(
    val correspondence: Correspondence<A, E>,
    val pairer: (actual: A, expected: E) -> Boolean,
    val explainer: MismatchExplainer<A, E>? = null,
)
