package com.ei.jarvis.plugin

/**
 * Base interface for all plugins
 */
interface Plugin : ToolProvider, EventSubscriber {
    /**
     * Unique name of the plugin
     */
    val name: String

    /**
     * Version of the plugin
     */
    val version: String

    /**
     * Description of the plugin
     */
    val description: String
}