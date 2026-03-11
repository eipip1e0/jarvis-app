package com.ei.jarvis.ui.screens

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ei.jarvis.agent.AgentClient
import com.ei.jarvis.rtc.CallState
import com.ei.jarvis.rtc.RtcEngine
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class VideoCallViewModel(
    private val rtcEngine: RtcEngine,
    private val agentClient: AgentClient
) : ViewModel() {

    private val _callState = MutableStateFlow(CallState.IDLE)
    val callState: StateFlow<CallState> = _callState.asStateFlow()

    private val _isMuted = MutableStateFlow(false)
    val isMuted: StateFlow<Boolean> = _isMuted.asStateFlow()

    private val _isCameraOn = MutableStateFlow(true)
    val isCameraOn: StateFlow<Boolean> = _isCameraOn.asStateFlow()

    init {
        rtcEngine.setCallStateListener { state -> _callState.value = state }
    }

    fun startCall(roomId: String, token: String, userId: String) {
        viewModelScope.launch {
            rtcEngine.joinRoom(roomId, token, userId)
            rtcEngine.startCapture()
            rtcEngine.startMicrophone()
            // Note: Agent client would be connected here in production
        }
    }

    fun leaveCall() {
        rtcEngine.leaveRoom()
        agentClient.disconnect()
    }

    fun toggleMute() {
        _isMuted.value = !_isMuted.value
        if (_isMuted.value) rtcEngine.stopMicrophone() else rtcEngine.startMicrophone()
    }

    fun toggleCamera() {
        _isCameraOn.value = !_isCameraOn.value
        if (_isCameraOn.value) rtcEngine.startCapture() else rtcEngine.stopCapture()
    }

    override fun onCleared() {
        super.onCleared()
        rtcEngine.leaveRoom()
        agentClient.disconnect()
    }
}