package com.ei.jarvis.plugin

import android.content.Context
import com.ei.jarvis.agent.model.AgentEvent
import com.ei.jarvis.agent.model.Tool
import com.ei.jarvis.agent.model.ToolResult
import com.ei.jarvis.plugin.impl.AppListPlugin
import com.ei.jarvis.plugin.impl.LocationPlugin
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

/**
 * Manages all plugins - loads, executes tools, dispatches events
 */
class PluginManager private constructor(private val context: Context) {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val plugins = mutableListOf<Plugin>()
    private val eventListeners = mutableMapOf<String, MutableList<EventSubscriber>>()

    /**
     * Initialize and load all plugins
     */
    fun loadPlugins() {
        // Load built-in plugins
        plugins.add(AppListPlugin(context))
        plugins.add(LocationPlugin(context))

        // Register event subscribers
        plugins.filterIsInstance<EventSubscriber>().forEach { subscriber ->
            subscriber.getSubscribedEvents().forEach { eventType ->
                eventListeners.getOrPut(eventType) { mutableListOf() }.add(subscriber)
            }
        }
    }

    /**
     * Get all tools from all plugins
     */
    fun getAllTools(): List<Tool> {
        return plugins.flatMap { it.getTools() }
    }

    /**
     * Execute a tool by name
     */
    fun executeTool(toolName: String, params: Map<String, Any>): ToolResult {
        for (plugin in plugins) {
            val tools = plugin.getTools()
            if (tools.any { it.name == toolName }) {
                return try {
                    plugin.executeTool(toolName, params)
                } catch (e: Exception) {
                    ToolResult.error(e.message ?: "Unknown error")
                }
            }
        }
        return ToolResult.error("Tool not found: $toolName")
    }

    /**
     * Dispatch an event to all subscribers
     */
    fun dispatchEvent(event: AgentEvent) {
        scope.launch {
            eventListeners[event.eventType]?.forEach { subscriber ->
                try {
                    subscriber.onEvent(event)
                } catch (e: Exception) {
                    // Log error but don't crash
                }
            }
        }
    }

    /**
     * Get registered event types
     */
    fun getSubscribedEvents(): List<String> {
        return eventListeners.keys.toList()
    }

    /**
     * Get loaded plugins (for testing)
     */
    fun getPlugins(): List<Plugin> = plugins.toList()

    companion object {
        @Volatile
        private var instance: PluginManager? = null

        fun getInstance(context: Context): PluginManager {
            return instance ?: synchronized(this) {
                instance ?: PluginManager(context.applicationContext).also { instance = it }
            }
        }
    }
}