package com.homecon.core.ui.state

// UI-level mirror of domain SyncStatus to keep :core:ui decoupled in Phase 1.
enum class SyncBadgeStatus {
    LOCAL_ONLY,
    PENDING_SYNC,
    SYNCED,
    CONFLICT,
}
