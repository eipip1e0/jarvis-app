package com.ei.jarvis.rtc

/**
 * Interface for RTC event callbacks
 */
interface RtcEventHandler {
    fun onJoinRoomSuccess(roomId: String, userId: String)
    fun onLeaveRoom()
    fun onUserJoined(userId: String)
    fun onUserLeft(userId: String)
    fun onError(errorCode: Int, errorMsg: String)
    fun onStateChanged(state: CallState)
}