package com.ei.jarvis.plugin

import com.ei.jarvis.agent.model.AgentEvent

/**
 * Interface for plugins that subscribe to events (passive capability)
 */
interface EventSubscriber {
    /**
     * Get list of event types this subscriber is interested in
     */
    fun getSubscribedEvents(): List<String>

    /**
     * Handle an incoming event
     */
    fun onEvent(event: AgentEvent)
}