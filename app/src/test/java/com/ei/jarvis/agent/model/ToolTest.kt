package com.ei.jarvis.agent.model

import org.junit.Assert.*
import org.junit.Test

class ToolTest {
    @Test
    fun testToolSerialization() {
        val tool = Tool(
            name = "test_tool",
            description = "Test tool",
            inputSchema = InputSchema(
                properties = mapOf(
                    "param1" to ParamProperty("string", "Test param")
                ),
                required = listOf("param1")
            )
        )
        assertEquals("test_tool", tool.name)
        assertEquals("Test tool", tool.description)
        assertEquals(1, tool.inputSchema.properties.size)
    }

    @Test
    fun testToolResultSuccess() {
        val result = ToolResult.success(mapOf("key" to "value"))
        assertTrue(result.success)
        assertEquals("value", (result.data as Map<*, *>)["key"])
    }

    @Test
    fun testToolResultError() {
        val result = ToolResult.error("Error occurred")
        assertFalse(result.success)
        assertEquals("Error occurred", result.error)
    }

    @Test
    fun testToolCall() {
        val toolCall = ToolCall(
            id = "call_123",
            name = "get_location",
            params = mapOf("includeSystemApps" to true)
        )
        assertEquals("call_123", toolCall.id)
        assertEquals("get_location", toolCall.name)
        assertEquals(true, toolCall.params["includeSystemApps"])
    }

    @Test
    fun testAgentEvent() {
        val event = AgentEvent(
            eventType = EventTypes.LOCATION_CHANGED,
            data = mapOf("latitude" to 39.9042, "longitude" to 116.4074)
        )
        assertEquals(EventTypes.LOCATION_CHANGED, event.eventType)
        assertEquals(39.9042, event.data["latitude"])
    }
}