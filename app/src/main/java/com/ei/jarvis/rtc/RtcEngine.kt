package com.ei.jarvis.rtc

import android.content.Context

/**
 * Mock RTC engine for development and testing
 * Note: Replace with actual VolcEngine RTC implementation when SDK is available
 */
class RtcEngine {

    private var currentState = CallState.IDLE
    private var eventHandler: RtcEventHandler? = null
    private var stateListener: ((CallState) -> Unit)? = null
    private var appId: String = ""
    private var roomId: String = ""
    private var userId: String = ""

    /**
     * Initialize RTC engine (mock - no-op)
     */
    fun initialize(context: Context, appId: String) {
        this.appId = appId
        updateState(CallState.IDLE)
    }

    /**
     * Join RTC room (mock)
     */
    fun joinRoom(roomId: String, token: String, userId: String) {
        this.roomId = roomId
        this.userId = userId
        updateState(CallState.CONNECTING)

        // Simulate async join
        Thread {
            Thread.sleep(1000)
            updateState(CallState.CONNECTED)
            eventHandler?.onJoinRoomSuccess(roomId, userId)
        }.start()
    }

    /**
     * Leave RTC room (mock)
     */
    fun leaveRoom() {
        updateState(CallState.IDLE)
        eventHandler?.onLeaveRoom()
    }

    /**
     * Start video capture (mock - no-op)
     */
    fun startCapture() {
        // Mock - would start camera in real implementation
    }

    /**
     * Stop video capture (mock - no-op)
     */
    fun stopCapture() {
        // Mock - would stop camera in real implementation
    }

    /**
     * Start microphone (mock - no-op)
     */
    fun startMicrophone() {
        // Mock - would start mic in real implementation
    }

    /**
     * Stop microphone (mock - no-op)
     */
    fun stopMicrophone() {
        // Mock - would stop mic in real implementation
    }

    /**
     * Get current call state
     */
    fun getCallState(): CallState = currentState

    /**
     * Set state change listener
     */
    fun setCallStateListener(listener: (CallState) -> Unit) {
        stateListener = listener
    }

    /**
     * Set event handler
     */
    fun setEventHandler(handler: RtcEventHandler) {
        eventHandler = handler
    }

    /**
     * Release resources (mock)
     */
    fun release() {
        updateState(CallState.IDLE)
    }

    private fun updateState(newState: CallState) {
        if (currentState != newState) {
            currentState = newState
            eventHandler?.onStateChanged(newState)
            stateListener?.invoke(newState)
        }
    }
}