package com.ei.jarvis.plugin.impl

import android.content.Context
import android.content.Intent
import android.content.pm.ApplicationInfo
import android.content.pm.PackageManager
import com.ei.jarvis.agent.model.AgentEvent
import com.ei.jarvis.agent.model.InputSchema
import com.ei.jarvis.agent.model.ParamProperty
import com.ei.jarvis.agent.model.Tool
import com.ei.jarvis.agent.model.ToolResult
import com.ei.jarvis.plugin.Plugin

/**
 * Plugin that provides access to running app list
 */
class AppListPlugin(private val context: Context) : Plugin {

    override val name = "app_list"
    override val version = "1.0.0"
    override val description = "Provides access to running application list"

    override fun getTools(): List<Tool> {
        return listOf(
            Tool(
                name = "get_app_list",
                description = "Get list of running applications on the device",
                inputSchema = InputSchema(
                    properties = mapOf(
                        "includeSystemApps" to ParamProperty(
                            type = "boolean",
                            description = "Whether to include system apps, default false"
                        )
                    ),
                    required = emptyList()
                )
            )
        )
    }

    override fun executeTool(toolName: String, params: Map<String, Any>): ToolResult {
        return when (toolName) {
            "get_app_list" -> {
                val includeSystem = params["includeSystemApps"] as? Boolean ?: false
                val apps = getRunningApps(includeSystem)
                ToolResult.success(apps)
            }
            else -> ToolResult.error("Unknown tool: $toolName")
        }
    }

    private fun getRunningApps(includeSystem: Boolean): List<Map<String, Any>> {
        val pm = context.packageManager
        val apps = mutableListOf<Map<String, Any>>()

        val intent = Intent(Intent.ACTION_MAIN).apply {
            addCategory(Intent.CATEGORY_LAUNCHER)
        }

        val resolveInfos = pm.queryIntentActivities(intent, 0)

        for (info in resolveInfos) {
            val appInfo = info.activityInfo?.applicationInfo ?: continue

            if (!includeSystem && (appInfo.flags and ApplicationInfo.FLAG_SYSTEM) != 0) {
                continue
            }

            apps.add(
                mapOf(
                    "packageName" to (appInfo.packageName ?: ""),
                    "appName" to (pm.getApplicationLabel(appInfo).toString())
                )
            )
        }

        return apps
    }

    override fun getSubscribedEvents(): List<String> = emptyList()

    override fun onEvent(event: AgentEvent) {
        // Not used for this plugin
    }
}