package com.ei.jarvis

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import com.ei.jarvis.agent.AgentClient
import com.ei.jarvis.plugin.PluginManager
import com.ei.jarvis.rtc.RtcEngine
import com.ei.jarvis.ui.screens.MainScreen
import com.ei.jarvis.ui.screens.VideoCallScreen
import com.ei.jarvis.ui.screens.VideoCallViewModel
import com.ei.jarvis.ui.theme.JarvisappTheme

class MainActivity : ComponentActivity() {

    private lateinit var rtcEngine: RtcEngine
    private lateinit var agentClient: AgentClient
    private lateinit var pluginManager: PluginManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Initialize components
        pluginManager = PluginManager.getInstance(applicationContext)
        pluginManager.loadPlugins()

        rtcEngine = RtcEngine()
        rtcEngine.initialize(this, "your_app_id")

        agentClient = AgentClient(pluginManager)

        setContent {
            JarvisappTheme {
                JarvisApp(
                    rtcEngine = rtcEngine,
                    agentClient = agentClient
                )
            }
        }

        // Hide system bars for immersive experience
        hideSystemBars()
    }

    private fun hideSystemBars() {
        val windowInsetsController = WindowCompat.getInsetsController(window, window.decorView)
        windowInsetsController.systemBarsBehavior = WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
        windowInsetsController.hide(WindowInsetsCompat.Type.systemBars())
    }

    override fun onDestroy() {
        super.onDestroy()
        rtcEngine.release()
        agentClient.disconnect()
    }
}

@Composable
fun JarvisApp(
    rtcEngine: RtcEngine,
    agentClient: AgentClient
) {
    var inCall by remember { mutableStateOf(false) }

    if (inCall) {
        val viewModel = remember { VideoCallViewModel(rtcEngine, agentClient) }
        VideoCallScreen(
            viewModel = viewModel,
            onLeaveCall = { inCall = false }
        )
    } else {
        MainScreen(
            onStartCall = { _, _, _ ->
                inCall = true
            }
        )
    }
}