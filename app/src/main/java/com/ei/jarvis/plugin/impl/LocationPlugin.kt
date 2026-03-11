package com.ei.jarvis.plugin.impl

import android.content.Context
import com.ei.jarvis.agent.model.AgentEvent
import com.ei.jarvis.agent.model.EventTypes
import com.ei.jarvis.agent.model.InputSchema
import com.ei.jarvis.agent.model.Tool
import com.ei.jarvis.agent.model.ToolResult
import com.ei.jarvis.plugin.Plugin

/**
 * Plugin that provides location access (mock implementation)
 */
class LocationPlugin(private val context: Context) : Plugin {

    override val name = "location"
    override val version = "1.0.0"
    override val description = "Provides access to device location (mock)"

    // Mock location data
    private var mockLatitude = 39.9042  // Beijing
    private var mockLongitude = 116.4074
    private var mockAccuracy = 10.0

    override fun getTools(): List<Tool> {
        return listOf(
            Tool(
                name = "get_location",
                description = "Get current device location (mock implementation)",
                inputSchema = InputSchema(
                    properties = emptyMap(),
                    required = emptyList()
                )
            )
        )
    }

    override fun executeTool(toolName: String, params: Map<String, Any>): ToolResult {
        return when (toolName) {
            "get_location" -> {
                val location = getMockLocation()
                ToolResult.success(location)
            }
            else -> ToolResult.error("Unknown tool: $toolName")
        }
    }

    private fun getMockLocation(): Map<String, Any> {
        return mapOf(
            "latitude" to mockLatitude,
            "longitude" to mockLongitude,
            "accuracy" to mockAccuracy,
            "timestamp" to System.currentTimeMillis()
        )
    }

    override fun getSubscribedEvents(): List<String> {
        return listOf(EventTypes.LOCATION_CHANGED)
    }

    override fun onEvent(event: AgentEvent) {
        // Handle location change events if needed
    }

    /**
     * Update mock location (for testing)
     */
    fun updateMockLocation(lat: Double, lng: Double, acc: Double) {
        mockLatitude = lat
        mockLongitude = lng
        mockAccuracy = acc
    }
}