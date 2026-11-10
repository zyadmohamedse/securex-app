package com.securex.feature.urlscanner

/** In-memory event. null text represents rejected shared content; id distinguishes repeats. */
data class SharedUrlInput(val id: Long, val text: String?)
