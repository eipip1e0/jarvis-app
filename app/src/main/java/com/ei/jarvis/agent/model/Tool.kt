package com.ei.jarvis.agent.model

import com.google.gson.annotations.SerializedName

/**
 * MCP-style tool definition
 */
data class Tool(
    @SerializedName("name")
    val name: String,

    @SerializedName("description")
    val description: String,

    @SerializedName("inputSchema")
    val inputSchema: InputSchema
)

data class InputSchema(
    @SerializedName("type")
    val type: String = "object",

    @SerializedName("properties")
    val properties: Map<String, ParamProperty> = emptyMap(),

    @SerializedName("required")
    val required: List<String> = emptyList()
)

data class ParamProperty(
    @SerializedName("type")
    val type: String,

    @SerializedName("description")
    val description: String = ""
)

/**
 * Tool call request from AI
 */
data class ToolCall(
    @SerializedName("id")
    val id: String,

    @SerializedName("name")
    val name: String,

    @SerializedName("params")
    val params: Map<String, Any> = emptyMap()
)

/**
 * Container for tool list response
 */
data class ToolsResponse(
    @SerializedName("tools")
    val tools: List<Tool>
)