package com.securex.applock

/** Treat OS labels as untrusted display data; never allow control text to distort the gate. */
internal fun appLockDisplayLabel(raw: String): String = raw.take(512)
    .filterNot { it.isISOControl() || Character.getType(it) == Character.FORMAT.toInt() }
    .trim().take(80)
