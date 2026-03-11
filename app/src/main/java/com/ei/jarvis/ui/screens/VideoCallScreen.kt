package com.ei.jarvis.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ei.jarvis.rtc.CallState

@Composable
fun VideoCallScreen(
    viewModel: VideoCallViewModel,
    onLeaveCall: () -> Unit
) {
    val callState by viewModel.callState.collectAsState()
    val isMuted by viewModel.isMuted.collectAsState()
    val isCameraOn by viewModel.isCameraOn.collectAsState()

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black)
    ) {
        // Remote video (AI) - placeholder
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.DarkGray),
            contentAlignment = Alignment.Center
        ) {
            Text(text = "AI Video", color = Color.White, fontSize = 24.sp)
        }

        // Local video (self) - placeholder
        Box(
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(16.dp)
                .size(120.dp)
                .background(Color.Gray),
            contentAlignment = Alignment.Center
        ) {
            Text(text = "You", color = Color.White)
        }

        // Call state indicator
        Text(
            text = when (callState) {
                CallState.CONNECTING -> "Connecting..."
                CallState.CONNECTED -> "Connected"
                CallState.RECONNECTING -> "Reconnecting..."
                CallState.DISCONNECTED -> "Disconnected"
                else -> ""
            },
            color = Color.White,
            modifier = Modifier
                .align(Alignment.TopStart)
                .padding(16.dp)
        )

        // Control buttons
        Row(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .padding(bottom = 32.dp),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            FloatingActionButton(
                onClick = { viewModel.toggleMute() },
                containerColor = if (isMuted) Color.Red else MaterialTheme.colorScheme.primary
            ) {
                Text(
                    text = if (isMuted) "Mute" else "Mic",
                    color = Color.White
                )
            }

            FloatingActionButton(
                onClick = {
                    viewModel.leaveCall()
                    onLeaveCall()
                },
                containerColor = Color.Red
            ) {
                Text(text = "End", color = Color.White)
            }

            FloatingActionButton(
                onClick = { viewModel.toggleCamera() },
                containerColor = if (!isCameraOn) Color.Red else MaterialTheme.colorScheme.primary
            ) {
                Text(
                    text = if (isCameraOn) "Cam On" else "Cam Off",
                    color = Color.White
                )
            }
        }
    }
}