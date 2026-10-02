package com.securex.core.model

/** What the user can realistically do next. Typed, never auto-executed (C-14). */
enum class RecommendedAction {
    DO_NOT_OPEN,
    VERIFY_THROUGH_OFFICIAL_CHANNEL,
    PROCEED_WITH_CARE,
    NO_ACTION_NEEDED,
}
