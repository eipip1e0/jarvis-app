package com.ei.jarvis.agent.model

import com.google.gson.annotations.SerializedName

/**
 * Result of tool execution
 */
data class ToolResult(
    @SerializedName("success")
    val success: Boolean,

    @SerializedName("data")
    val data: Any? = null,

    @SerializedName("error")
    val error: String? = null
) {
    companion object {
        fun success(data: Any? = null): ToolResult = ToolResult(success = true, data = data)
        fun error(message: String): ToolResult = ToolResult(success = false, error = message)
    }
}