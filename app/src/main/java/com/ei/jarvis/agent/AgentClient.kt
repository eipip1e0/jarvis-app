package com.ei.jarvis.agent

import com.ei.jarvis.agent.model.AgentMessage.Companion as MsgType
import com.ei.jarvis.agent.model.AgentEvent
import com.ei.jarvis.agent.model.IncomingMessage
import com.ei.jarvis.agent.model.OutgoingMessage
import com.ei.jarvis.agent.model.ToolCall
import com.ei.jarvis.agent.model.ToolResult
import com.ei.jarvis.plugin.PluginManager
import com.google.gson.Gson
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.Response
import okhttp3.WebSocket
import okhttp3.WebSocketListener
import java.util.concurrent.TimeUnit

/**
 * WebSocket client for AI Agent communication
 */
class AgentClient(
    private val pluginManager: PluginManager
) : ToolHandler {

    private val gson = Gson()
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    private var webSocket: WebSocket? = null
    private var isConnected = false
    private var wsUrl: String = ""

    private var toolHandler: ToolHandler? = null
    private val eventListeners = mutableListOf<EventListener>()

    private val client = OkHttpClient.Builder()
        .readTimeout(30, TimeUnit.SECONDS)
        .pingInterval(15, TimeUnit.SECONDS)
        .build()

    private var pingJob: Job? = null

    /**
     * Connect to AI Agent WebSocket server
     */
    fun connect(url: String) {
        wsUrl = url

        val request = Request.Builder().url(url).build()

        webSocket = client.newWebSocket(request, object : WebSocketListener() {
            override fun onOpen(webSocket: WebSocket, response: Response) {
                isConnected = true
                startPing()
                sendToolsToServer()
            }

            override fun onMessage(webSocket: WebSocket, text: String) {
                handleMessage(text)
            }

            override fun onClosing(webSocket: WebSocket, code: Int, reason: String) {
                webSocket.close(1000, null)
                isConnected = false
                stopPing()
            }

            override fun onClosed(webSocket: WebSocket, code: Int, reason: String) {
                isConnected = false
                stopPing()
            }

            override fun onFailure(webSocket: WebSocket, t: Throwable, response: Response?) {
                isConnected = false
                stopPing()
                scope.launch {
                    delay(3000)
                    if (!isConnected) connect(wsUrl)
                }
            }
        })
    }

    fun disconnect() {
        stopPing()
        webSocket?.close(1000, "User disconnected")
        webSocket = null
        isConnected = false
    }

    fun registerToolHandler(handler: ToolHandler) {
        toolHandler = handler
    }

    fun addEventListener(listener: EventListener) {
        eventListeners.add(listener)
    }

    fun sendTextMessage(content: String) {
        val message = OutgoingMessage(type = MsgType.TYPE_TEXT, content = content)
        sendMessage(message)
    }

    fun sendEvent(eventType: String, data: Any) {
        val message = OutgoingMessage(type = MsgType.TYPE_EVENT, eventType = eventType, data = data)
        sendMessage(message)
    }

    fun isConnected(): Boolean = isConnected

    private fun sendMessage(message: OutgoingMessage) {
        if (isConnected) {
            val json = gson.toJson(message)
            webSocket?.send(json)
        }
    }

    private fun handleMessage(text: String) {
        try {
            val incoming = gson.fromJson(text, IncomingMessage::class.java)
            when (incoming.type) {
                MsgType.TYPE_TOOL_CALL -> handleToolCall(incoming)
                MsgType.TYPE_PING -> sendPong()
            }
        } catch (e: Exception) {
            // Log error
        }
    }

    private fun handleToolCall(incoming: IncomingMessage) {
        val toolCall = ToolCall(
            id = incoming.id ?: "",
            name = incoming.name ?: "",
            params = incoming.params ?: emptyMap()
        )

        val result = toolHandler?.handleToolCall(toolCall)
            ?: pluginManager.executeTool(toolCall.name, toolCall.params)

        val response = OutgoingMessage(type = MsgType.TYPE_TOOL_RESULT, id = incoming.id, result = result)
        sendMessage(response)
    }

    override fun handleToolCall(toolCall: ToolCall): ToolResult {
        return pluginManager.executeTool(toolCall.name, toolCall.params)
    }

    private fun sendToolsToServer() {
        val tools = pluginManager.getAllTools()
        val message = OutgoingMessage(type = MsgType.TYPE_TOOLS, tools = tools)
        sendMessage(message)
    }

    private fun sendPong() {
        sendMessage(OutgoingMessage(type = MsgType.TYPE_PONG))
    }

    private fun startPing() {
        pingJob = scope.launch {
            while (isConnected) {
                delay(15000)
                sendMessage(OutgoingMessage(type = MsgType.TYPE_PING))
            }
        }
    }

    private fun stopPing() {
        pingJob?.cancel()
        pingJob = null
    }

    fun dispatchEvent(event: AgentEvent) {
        eventListeners.forEach { it.onEvent(event) }
        sendEvent(event.eventType, event.data)
    }
}