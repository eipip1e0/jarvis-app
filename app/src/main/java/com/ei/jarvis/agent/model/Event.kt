package com.ei.jarvis.agent.model

import com.google.gson.annotations.SerializedName

/**
 * Agent event model for passive event push
 */
data class AgentEvent(
    @SerializedName("eventType")
    val eventType: String,

    @SerializedName("data")
    val data: Map<String, Any> = emptyMap()
)

/**
 * Event types
 */
object EventTypes {
    const val LOCATION_CHANGED = "location_changed"
    const val APP_LIST_CHANGED = "app_list_changed"
}