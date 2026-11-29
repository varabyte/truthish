package com.varabyte.truthish.subjects

open class ArraySubject<T>(internal val actualArray: Array<T>) : IterableSubject<T>(actualArray.toList())

class BooleanArraySubject(internal val actualPrimitiveArray: BooleanArray) :
    ArraySubject<Boolean>(actualPrimitiveArray.toTypedArray())

class ByteArraySubject(internal val actualPrimitiveArray: ByteArray) :
    ArraySubject<Byte>(actualPrimitiveArray.toTypedArray())

class CharArraySubject(internal val actualPrimitiveArray: CharArray) :
    ArraySubject<Char>(actualPrimitiveArray.toTypedArray())

class ShortArraySubject(internal val actualPrimitiveArray: ShortArray) :
    ArraySubject<Short>(actualPrimitiveArray.toTypedArray())

class IntArraySubject(internal val actualPrimitiveArray: IntArray) :
    ArraySubject<Int>(actualPrimitiveArray.toTypedArray())

class LongArraySubject(internal val actualPrimitiveArray: LongArray) :
    ArraySubject<Long>(actualPrimitiveArray.toTypedArray())

class FloatArraySubject(internal val actualPrimitiveArray: FloatArray) :
    ArraySubject<Float>(actualPrimitiveArray.toTypedArray())

class DoubleArraySubject(internal val actualPrimitiveArray: DoubleArray) :
    ArraySubject<Double>(actualPrimitiveArray.toTypedArray())
