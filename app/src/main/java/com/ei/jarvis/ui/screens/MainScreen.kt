package com.ei.jarvis.ui.screens

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier

@Composable
fun MainScreen(
    onStartCall: (roomId: String, token: String, userId: String) -> Unit
) {
    var roomId by remember { mutableStateOf("test_room") }
    var token by remember { mutableStateOf("") }
    var userId by remember { mutableStateOf("user_${System.currentTimeMillis()}") }

    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Button(onClick = { onStartCall(roomId, token, userId) }) {
            Text("Start Video Call")
        }
    }
}