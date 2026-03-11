package com.ei.jarvis.rtc

/**
 * RTC call states
 */
enum class CallState {
    IDLE,
    CONNECTING,
    CONNECTED,
    RECONNECTING,
    DISCONNECTED
}