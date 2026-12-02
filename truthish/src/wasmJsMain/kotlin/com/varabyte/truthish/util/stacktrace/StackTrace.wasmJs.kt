package com.varabyte.truthish.util.stacktrace

// Wasm frames name only a function index in the binary, e.g. `(wasm://wasm/...:wasm-function[6768]:0xc3785)`, with no
// file or line to show.
internal actual val stackTraceFormat: StackTraceFormat? = null