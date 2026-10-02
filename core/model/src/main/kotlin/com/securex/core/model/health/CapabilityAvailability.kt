package com.securex.core.model.health

/** Whether a check CAN run on this device right now (Phase 0.5, C-12). */
enum class CapabilityAvailability {
    AVAILABLE,
    LIMITED,
    PERMISSION_REQUIRED,
    UNAVAILABLE,
    UNSUPPORTED,
}
