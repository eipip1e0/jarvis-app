package com.ei.jarvis.plugin

import com.ei.jarvis.agent.model.Tool
import com.ei.jarvis.agent.model.ToolResult

/**
 * Interface for plugins that provide tools (active capability)
 */
interface ToolProvider {
    /**
     * Get list of tools this provider exposes
     */
    fun getTools(): List<Tool>

    /**
     * Execute a tool by name with given parameters
     * @return ToolResult indicating success or failure
     */
    fun executeTool(toolName: String, params: Map<String, Any>): ToolResult
}