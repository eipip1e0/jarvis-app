package com.ei.jarvis.agent

import com.ei.jarvis.agent.model.AgentEvent

/**
 * Interface for listening to agent events
 */
interface EventListener {
    fun onEvent(event: AgentEvent)
}