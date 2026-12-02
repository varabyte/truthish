package com.varabyte.truthish.failure

/**
 * Summary lines for failure reports, used by the built-in assertions and available to custom ones.
 */
object Summaries {
    const val EXPECTED_NULL = "An object was not null"
    const val EXPECTED_NOT_NULL = "An object was null"
    const val EXPECTED_EQUAL = "Two objects were not equal"
    const val EXPECTED_NOT_EQUAL = "Two objects were equal"
    const val EXPECTED_SAME = "Two objects were not the same"
    const val EXPECTED_NOT_SAME = "Two objects were the same"
    const val EXPECTED_ANY_OF = "An object was not any of the expected values"
    const val EXPECTED_NONE_OF = "An object was one of the unexpected values"
    const val EXPECTED_INSTANCE = "An object was not an instance of a class"
    const val EXPECTED_NOT_INSTANCE = "An object was an instance of a class"

    const val EXPECTED_TRUE = "A value was false"
    const val EXPECTED_FALSE = "A value was true"

    const val EXPECTED_EXCEPTION = "An exception was not thrown"
    const val EXPECTED_EXCEPTION_TYPE = "An unexpected exception type was thrown"

    const val EXPECTED_COMPARISON = "Two values did not compare with each other as expected"
    const val EXPECTED_IN_RANGE = "A value was not in an expected range"
    const val EXPECTED_NOT_IN_RANGE = "A value was in an unexpected range"

    const val EXPECTED_NAN = "A value was not NaN"
    const val EXPECTED_NOT_NAN = "A value was NaN"
    const val EXPECTED_FINITE = "A value was not finite"
    const val EXPECTED_POSITIVE_INFINITY = "A value was not positive infinity"
    const val EXPECTED_NEGATIVE_INFINITY = "A value was not negative infinity"
    const val EXPECTED_ZERO = "A value was not zero"
    const val EXPECTED_NON_ZERO = "A value was zero"

    const val EXPECTED_EMPTY = "A value was not empty"
    const val EXPECTED_BLANK = "A value was not blank"
    const val EXPECTED_NOT_EMPTY = "A value was empty"
    const val EXPECTED_NOT_BLANK = "A value was blank"
    const val EXPECTED_LENGTH = "A value had an unexpected length"

    const val EXPECTED_STARTS_WITH = "A value did not start with another"
    const val EXPECTED_NOT_STARTS_WITH = "A value started with another"
    const val EXPECTED_ENDS_WITH = "A value did not end with another"
    const val EXPECTED_NOT_ENDS_WITH = "A value ended with another"
    const val EXPECTED_CONTAINS = "A value did not contain another"
    const val EXPECTED_NOT_CONTAINS = "A value contained another"
    const val EXPECTED_MATCH = "A value did not match another"
    const val EXPECTED_NOT_MATCH = "A value matched another"

    const val EXPECTED_COLLECTION_EMPTY = "A collection was not empty"
    const val EXPECTED_COLLECTION_NOT_EMPTY = "A collection was empty"
    const val EXPECTED_COLLECTION_SIZE = "A collection had an unexpected size"
    const val EXPECTED_COLLECTION_CONTAINS = "A collection did not contain element(s)"
    const val EXPECTED_COLLECTION_NOT_CONTAINS = "A collection contained element(s)"
    const val EXPECTED_COLLECTION_CONTAINS_EXACTLY = "A collection did not contain exactly the expected element(s)"
    const val EXPECTED_COLLECTION_NO_DUPLICATES = "A collection had duplicates"
    const val EXPECTED_COLLECTION_ORDERED = "A collection did not contain element(s) in an expected order"
    const val EXPECTED_COLLECTION_SORTED = "A collection was not in order"
    const val EXPECTED_COLLECTION_STRICTLY_SORTED = "A collection was not in strict order"
}