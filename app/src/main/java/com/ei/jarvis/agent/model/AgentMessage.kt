package com.ei.jarvis.agent.model

import com.google.gson.annotations.SerializedName

/**
 * WebSocket message types
 */
sealed class AgentMessage {
    companion object {
        const val TYPE_TEXT = "text"
        const val TYPE_TOOL_CALL = "tool_call"
        const val TYPE_TOOL_RESULT = "tool_result"
        const val TYPE_EVENT = "event"
        const val TYPE_PING = "ping"
        const val TYPE_PONG = "pong"
        const val TYPE_TOOLS = "tools"
    }
}

/**
 * Incoming message from AI server
 */
data class IncomingMessage(
    @SerializedName("type")
    val type: String,

    @SerializedName("id")
    val id: String? = null,

    @SerializedName("name")
    val name: String? = null,

    @SerializedName("params")
    val params: Map<String, Any>? = null,

    @SerializedName("content")
    val content: String? = null,

    @SerializedName("eventType")
    val eventType: String? = null,

    @SerializedName("data")
    val data: Map<String, Any>? = null
)

/**
 * Outgoing message to AI server
 */
data class OutgoingMessage(
    @SerializedName("type")
    val type: String,

    @SerializedName("id")
    val id: String? = null,

    @SerializedName("result")
    val result: ToolResult? = null,

    @SerializedName("tools")
    val tools: List<Tool>? = null,

    @SerializedName("content")
    val content: String? = null,

    @SerializedName("eventType")
    val eventType: String? = null,

    @SerializedName("data")
    val data: Any? = null
)