package com.securex.applock

/** Never restore a target on ordinary background/finish or overwrite a newer pending target. */
internal fun configurationLockTarget(
    changingConfigurations: Boolean,
    finishing: Boolean,
    enforcing: Boolean,
    activityTarget: String?,
    pendingTarget: String?
): String? = if (changingConfigurations && !finishing && enforcing &&
    activityTarget != null && activityTarget == pendingTarget
) {
    activityTarget
} else {
    null
}
