package com.ei.jarvis.agent

import com.ei.jarvis.agent.model.ToolCall
import com.ei.jarvis.agent.model.ToolResult

/**
 * Interface for handling tool calls from AI
 */
interface ToolHandler {
    fun handleToolCall(toolCall: ToolCall): ToolResult
}