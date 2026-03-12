# Jarvis AI Agent Android App - Implementation Plan

> **For agentic workers:** REQUIRED: Use superpowers:subagent-driven-development (if subagents available) or superpowers:executing-plans to implement this plan. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** 基于火山引擎 RTC 实现实时 AI 视频对话功能，支持以插件形式扩展工具能力，工具描述采用 MCP 格式暴露给 AI Agent。

**Architecture:** 采用分层架构 - UI 层(Compose) → Agent 核心(WebSocket) → 插件系统(Tool Provider/Event Subscriber) → RTC 引擎(VolcEngine)。插件通过接口+反射加载，支持主动工具调用和被动事件监听。

**Tech Stack:** Kotlin 2.2.10, Jetpack Compose BOM 2024.09.00, VolcEngine RTC 3.60.102.4900, OkHttp 4.12.0, Hilt 2.50, Coroutines 1.7.3, Gson 2.10.1

---

## Chunk 1: Project Setup & Dependencies

### Task 1: Update build.gradle.kts with dependencies

**Files:**
- Modify: `app/build.gradle.kts:1-60`
- Modify: `gradle/libs.versions.toml:1-35`

- [ ] **Step 1: Update libs.versions.toml with all dependencies**

```toml
[versions]
agp = "9.1.0"
coreKtx = "1.17.0"
junit = "4.13.2"
junitVersion = "1.3.0"
espressoCore = "3.7.0"
lifecycleRuntimeKtx = "2.10.0"
activityCompose = "1.12.4"
kotlin = "2.2.10"
composeBom = "2024.09.00"
hilt = "2.50"
coroutines = "1.7.3"
okhttp = "4.12.0"
gson = "2.10.1"
volcengineRtc = "3.60.102.4900"

[libraries]
androidx-core-ktx = { group = "androidx.core", name = "core-ktx", version.ref = "coreKtx" }
androidx-lifecycle-runtime-ktx = { group = "androidx.lifecycle", name = "lifecycle-runtime-ktx", version.ref = "lifecycleRuntimeKtx" }
androidx-lifecycle-runtime-compose = { group = "androidx.lifecycle", name = "lifecycle-runtime-compose", version.ref = "lifecycleRuntimeKtx" }
androidx-activity-compose = { group = "androidx.activity", name = "activity-compose", version.ref = "activityCompose" }
androidx-compose-bom = { group = "androidx.compose", name = "compose-bom", version.ref = "composeBom" }
androidx-compose-ui = { group = "androidx.compose.ui", name = "ui" }
androidx-compose-ui-graphics = { group = "androidx.compose.ui", name = "ui-graphics" }
androidx-compose-ui-tooling-preview = { group = "androidx.compose.ui", name = "ui-tooling-preview" }
androidx-compose-material3 = { group = "androidx.compose.material3", name = "material3" }

# Hilt
hilt-android = { group = "com.google.dagger", name = "hilt-android", version.ref = "hilt" }
hilt-compiler = { group = "com.google.dagger", name = "hilt-android-compiler", version.ref = "hilt" }

# Coroutines
kotlinx-coroutines-core = { group = "org.jetbrains.kotlinx", name = "kotlinx-coroutines-core", version.ref = "coroutines" }
kotlinx-coroutines-android = { group = "org.jetbrains.kotlinx", name = "kotlinx-coroutines-android", version.ref = "coroutines" }

# Network
okhttp = { group = "com.squareup.okhttp3", name = "okhttp", version.ref = "okhttp" }

# JSON
gson = { group = "com.google.code.gson", name = "gson", version.ref = "gson" }

# VolcEngine RTC
volcengine-rtc = { group = "com.volcengine", name = "VolcEngineRTC", version.ref = "volcengineRtc" }

# Testing
junit = { group = "junit", name = "junit", version.ref = "junit" }
androidx-junit = { group = "androidx.test.ext", name = "junit", version.ref = "junitVersion" }
androidx-espresso-core = { group = "androidx.test.espresso", name = "espresso-core", version.ref = "espressoCore" }

[plugins]
android-application = { id = "com.android.application", version.ref = "agp" }
kotlin-android = { id = "org.jetbrains.kotlin.android", version.ref = "kotlin" }
kotlin-compose = { id = "org.jetbrains.kotlin.plugin.compose", version.ref = "kotlin" }
hilt = { id = "com.google.dagger.hilt.android", version.ref = "hilt" }
```

- [ ] **Step 2: Update app/build.gradle.kts with plugins and dependencies**

```kotlin
plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.hilt)
}

android {
    namespace = "com.ei.jarvis"
    compileSdk = 36

    defaultConfig {
        applicationId = "com.ei.jarvis"
        minSdk = 24
        targetSdk = 36
        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    buildTypes {
        release {
            isMinifyEnabled = false
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    buildFeatures {
        compose = true
    }
}

dependencies {
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.androidx.lifecycle.runtime.compose)
    implementation(libs.androidx.activity.compose)
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.ui.graphics)
    implementation(libs.androidx.compose.ui.tooling.preview)
    implementation(libs.androidx.compose.material3)

    // Hilt
    implementation(libs.hilt.android)
    kapt(libs.hilt.compiler)

    // Coroutines
    implementation(libs.kotlinx.coroutines.core)
    implementation(libs.kotlinx.coroutines.android)

    // Network
    implementation(libs.okhttp)
    implementation(libs.gson)

    // VolcEngine RTC
    implementation(libs.volcengine.rtc)

    testImplementation(libs.junit)
    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(platform(libs.androidx.compose.bom))
    androidTestImplementation(libs.androidx.compose.ui.test.junit4)
    debugImplementation(libs.androidx.compose.ui.tooling)
    debugImplementation(libs.androidx.compose.ui.test.manifest)
}

kapt {
    correctErrorTypes = true
}
```

- [ ] **Step 3: Run Gradle sync to verify dependencies**

Run: `./gradlew dependencies --configuration debugRuntimeClasspath`
Expected: No error, all dependencies resolved

- [ ] **Step 4: Commit**

```bash
git add app/build.gradle.kts gradle/libs.versions.toml
git commit -m "chore: add VolcEngine RTC and other dependencies"
```

---

## Chunk 2: Core Models

### Task 2: Create Tool and Event models

**Files:**
- Create: `app/src/main/java/com/ei/jarvis/agent/model/Tool.kt`
- Create: `app/src/main/java/com/ei/jarvis/agent/model/Event.kt`
- Create: `app/src/main/java/com/ei/jarvis/agent/model/ToolResult.kt`
- Create: `app/src/main/java/com/ei/jarvis/agent/model/AgentMessage.kt`

- [ ] **Step 1: Create Tool.kt**

```kotlin
package com.ei.jarvis.agent.model

import com.google.gson.annotations.SerializedName

/**
 * MCP-style tool definition
 */
data class Tool(
    @SerializedName("name")
    val name: String,

    @SerializedName("description")
    val description: String,

    @SerializedName("inputSchema")
    val inputSchema: InputSchema
)

data class InputSchema(
    @SerializedName("type")
    val type: String = "object",

    @SerializedName("properties")
    val properties: Map<String, ParamProperty> = emptyMap(),

    @SerializedName("required")
    val required: List<String> = emptyList()
)

data class ParamProperty(
    @SerializedName("type")
    val type: String,

    @SerializedName("description")
    val description: String = ""
)

/**
 * Tool call request from AI
 */
data class ToolCall(
    @SerializedName("id")
    val id: String,

    @SerializedName("name")
    val name: String,

    @SerializedName("params")
    val params: Map<String, Any> = emptyMap()
)

/**
 * Container for tool list response
 */
data class ToolsResponse(
    @SerializedName("tools")
    val tools: List<Tool>
)
```

- [ ] **Step 2: Create Event.kt**

```kotlin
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
```

- [ ] **Step 3: Create ToolResult.kt**

```kotlin
package com.ei.jarvis.agent.model

import com.google.gson.annotations.SerializedName

/**
 * Result of tool execution
 */
data class ToolResult(
    @SerializedName("success")
    val success: Boolean,

    @SerializedName("data")
    val data: Any? = null,

    @SerializedName("error")
    val error: String? = null
) {
    companion object {
        fun success(data: Any? = null): ToolResult = ToolResult(success = true, data = data)
        fun error(message: String): ToolResult = ToolResult(success = false, error = message)
    }
}
```

- [ ] **Step 4: Create AgentMessage.kt**

```kotlin
package com.ei.jarvis.agent.model

import com.google.gson.annotations.SerializedName

/**
 * WebSocket message types
 */
sealed class AgentMessage {
    companion object {
        const val TYPE_TEXT = "text"
        const val TYPE_TOOL_CALL = "tool_call"
        const val TYPE_TOOL_RESULT = "tool_result"
        const val TYPE_EVENT = "event"
        const val TYPE_PING = "ping"
        const val TYPE_PONG = "pong"
        const val TYPE_TOOLS = "tools"
    }
}

/**
 * Incoming message from AI server
 */
data class IncomingMessage(
    @SerializedName("type")
    val type: String,

    @SerializedName("id")
    val id: String? = null,

    @SerializedName("name")
    val name: String? = null,

    @SerializedName("params")
    val params: Map<String, Any>? = null,

    @SerializedName("content")
    val content: String? = null,

    @SerializedName("eventType")
    val eventType: String? = null,

    @SerializedName("data")
    val data: Map<String, Any>? = null
)

/**
 * Outgoing message to AI server
 */
data class OutgoingMessage(
    @SerializedName("type")
    val type: String,

    @SerializedName("id")
    val id: String? = null,

    @SerializedName("result")
    val result: ToolResult? = null,

    @SerializedName("tools")
    val tools: List<Tool>? = null,

    @SerializedName("content")
    val content: String? = null,

    @SerializedName("eventType")
    val eventType: String? = null,

    @SerializedName("data")
    val data: Any? = null
)
```

- [ ] **Step 5: Run unit tests (create test first, then run)**

Create test: `app/src/test/java/com/ei/jarvis/agent/model/ToolTest.kt`
```kotlin
package com.ei.jarvis.agent.model

import org.junit.Test
import org.junit.Assert.*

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
}
```

Run: `./gradlew test --tests "com.ei.jarvis.agent.model.ToolTest"`
Expected: PASS

- [ ] **Step 6: Commit**

```bash
git add app/src/main/java/com/ei/jarvis/agent/model/
git add app/src/test/java/com/ei/jarvis/agent/model/
git commit -m "feat: add Tool, Event, ToolResult, AgentMessage models with tests"
```

---

## Chunk 3: Plugin System

### Task 3: Create Plugin interfaces

**Files:**
- Create: `app/src/main/java/com/ei/jarvis/plugin/Plugin.kt`
- Create: `app/src/main/java/com/ei/jarvis/plugin/ToolProvider.kt`
- Create: `app/src/main/java/com/ei/jarvis/plugin/EventSubscriber.kt`

- [ ] **Step 1: Create ToolProvider.kt**

```kotlin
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
```

- [ ] **Step 2: Create EventSubscriber.kt**

```kotlin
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
```

- [ ] **Step 3: Create Plugin.kt**

```kotlin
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
```

- [ ] **Step 4: Commit**

```bash
git add app/src/main/java/com/ei/jarvis/plugin/
git commit -m "feat: add Plugin, ToolProvider, EventSubscriber interfaces"
```

### Task 4: Create PluginManager

**Files:**
- Create: `app/src/main/java/com/ei/jarvis/plugin/PluginManager.kt`
- Create: `app/src/test/java/com/ei/jarvis/plugin/PluginManagerTest.kt`

- [ ] **Step 1: Create PluginManager.kt**

```kotlin
package com.ei.jarvis.plugin

import com.ei.jarvis.agent.model.AgentEvent
import com.ei.jarvis.agent.model.Tool
import com.ei.jarvis.agent.model.ToolResult
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Manages all plugins - loads, executes tools, dispatches events
 */
@Singleton
class PluginManager @Inject constructor() {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val plugins = mutableListOf<Plugin>()
    private val eventListeners = mutableMapOf<String, MutableList<EventSubscriber>>()

    /**
     * Initialize and load all plugins via reflection
     */
    fun loadPlugins() {
        // Load built-in plugins
        plugins.add(AppListPlugin())
        plugins.add(LocationPlugin())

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
}
```

- [ ] **Step 2: Create PluginManagerTest.kt**

```kotlin
package com.ei.jarvis.plugin

import com.ei.jarvis.agent.model.ToolResult
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test

class PluginManagerTest {
    private lateinit var pluginManager: PluginManager

    @Before
    fun setup() {
        pluginManager = PluginManager()
        pluginManager.loadPlugins()
    }

    @Test
    fun testLoadPlugins() {
        assertTrue(pluginManager.getPlugins().isNotEmpty())
    }

    @Test
    fun testGetAllTools() {
        val tools = pluginManager.getAllTools()
        assertTrue(tools.isNotEmpty())
        assertTrue(tools.any { it.name == "get_app_list" })
        assertTrue(tools.any { it.name == "get_location" })
    }

    @Test
    fun testExecuteTool() {
        val result = pluginManager.executeTool("get_location", emptyMap())
        assertTrue(result.success)
    }

    @Test
    fun testExecuteUnknownTool() {
        val result = pluginManager.executeTool("unknown_tool", emptyMap())
        assertFalse(result.success)
    }
}
```

- [ ] **Step 3: Run tests**

Run: `./gradlew test --tests "com.ei.jarvis.plugin.PluginManagerTest"`
Expected: PASS

- [ ] **Step 4: Commit**

```bash
git add app/src/main/java/com/ei/jarvis/plugin/PluginManager.kt
git add app/src/test/java/com/ei/jarvis/plugin/
git commit -m "feat: add PluginManager for plugin loading and execution"
```

---

## Chunk 4: Built-in Plugins

### Task 5: Create AppListPlugin

**Files:**
- Create: `app/src/main/java/com/ei/jarvis/plugin/impl/AppListPlugin.kt`

- [ ] **Step 1: Create AppListPlugin.kt**

```kotlin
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
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject

/**
 * Plugin that provides access to running app list
 */
class AppListPlugin @Inject constructor(
    @ApplicationContext private val context: Context
) : Plugin {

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
```

- [ ] **Step 2: Commit**

```bash
git add app/src/main/java/com/ei/jarvis/plugin/impl/AppListPlugin.kt
git commit -m "feat: add AppListPlugin for getting running apps"
```

### Task 6: Create LocationPlugin (Mock)

**Files:**
- Create: `app/src/main/java/com/ei/jarvis/plugin/impl/LocationPlugin.kt`

- [ ] **Step 1: Create LocationPlugin.kt**

```kotlin
package com.ei.jarvis.plugin.impl

import android.content.Context
import com.ei.jarvis.agent.model.AgentEvent
import com.ei.jarvis.agent.model.EventTypes
import com.ei.jarvis.agent.model.InputSchema
import com.ei.jarvis.agent.model.ParamProperty
import com.ei.jarvis.agent.model.Tool
import com.ei.jarvis.agent.model.ToolResult
import com.ei.jarvis.plugin.Plugin
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject

/**
 * Plugin that provides location access (mock implementation)
 */
class LocationPlugin @Inject constructor(
    @ApplicationContext private val context: Context
) : Plugin {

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
```

- [ ] **Step 2: Commit**

```bash
git add app/src/main/java/com/ei/jarvis/plugin/impl/LocationPlugin.kt
git commit -m "feat: add LocationPlugin with mock implementation"
```

---

## Chunk 5: Agent Core (WebSocket)

### Task 7: Create AgentClient

**Files:**
- Create: `app/src/main/java/com/ei/jarvis/agent/AgentClient.kt`
- Create: `app/src/main/java/com/ei/jarvis/agent/ToolHandler.kt`
- Create: `app/src/main/java/com/ei/jarvis/agent/EventListener.kt`
- Test: `app/src/test/java/com/ei/jarvis/agent/AgentClientTest.kt`

- [ ] **Step 1: Create ToolHandler.kt**

```kotlin
package com.ei.jarvis.agent

import com.ei.jarvis.agent.model.ToolCall
import com.ei.jarvis.agent.model.ToolResult

/**
 * Interface for handling tool calls from AI
 */
interface ToolHandler {
    fun handleToolCall(toolCall: ToolCall): ToolResult
}
```

- [ ] **Step 2: Create EventListener.kt**

```kotlin
package com.ei.jarvis.agent

import com.ei.jarvis.agent.model.AgentEvent

/**
 * Interface for listening to agent events
 */
interface EventListener {
    fun onEvent(event: AgentEvent)
}
```

- [ ] **Step 3: Create AgentClient.kt**

```kotlin
package com.ei.jarvis.agent

import com.ei.jarvis.agent.model.AgentMessage.Companion as MsgType
import com.ei.jarvis.agent.model.AgentEvent
import com.ei.jarvis.agent.model.IncomingMessage
import com.ei.jarvis.agent.model.OutgoingMessage
import com.ei.jarvis.agent.model.ToolCall
import com.ei.jarvis.agent.model.ToolResult
import com.ei.jarvis.plugin.PluginManager
import com.google.gson.Gson
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.Response
import okhttp3.WebSocket
import okhttp3.WebSocketListener
import java.util.concurrent.TimeUnit
import javax.inject.Inject
import javax.inject.Singleton

/**
 * WebSocket client for AI Agent communication
 */
@Singleton
class AgentClient @Inject constructor(
    private val pluginManager: PluginManager
) : ToolHandler {

    private val gson = Gson()
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    private var webSocket: WebSocket? = null
    private var isConnected = false
    private var wsUrl: String = ""

    private var toolHandler: ToolHandler? = null
    private val eventListeners = mutableListOf<EventListener>()

    private val client = OkHttpClient.Builder()
        .readTimeout(30, TimeUnit.SECONDS)
        .pingInterval(15, TimeUnit.SECONDS)
        .build()

    private var pingJob: Job? = null

    /**
     * Connect to AI Agent WebSocket server
     */
    fun connect(url: String) {
        wsUrl = url

        val request = Request.Builder().url(url).build()

        webSocket = client.newWebSocket(request, object : WebSocketListener() {
            override fun onOpen(webSocket: WebSocket, response: Response) {
                isConnected = true
                startPing()
                sendToolsToServer()
            }

            override fun onMessage(webSocket: WebSocket, text: String) {
                handleMessage(text)
            }

            override fun onClosing(webSocket: WebSocket, code: Int, reason: String) {
                webSocket.close(1000, null)
                isConnected = false
                stopPing()
            }

            override fun onClosed(webSocket: WebSocket, code: Int, reason: String) {
                isConnected = false
                stopPing()
            }

            override fun onFailure(webSocket: WebSocket, t: Throwable, response: Response?) {
                isConnected = false
                stopPing()
                scope.launch {
                    delay(3000)
                    if (!isConnected) connect(wsUrl)
                }
            }
        })
    }

    fun disconnect() {
        stopPing()
        webSocket?.close(1000, "User disconnected")
        webSocket = null
        isConnected = false
    }

    fun registerToolHandler(handler: ToolHandler) {
        toolHandler = handler
    }

    fun addEventListener(listener: EventListener) {
        eventListeners.add(listener)
    }

    fun sendTextMessage(content: String) {
        val message = OutgoingMessage(type = MsgType.TYPE_TEXT, content = content)
        sendMessage(message)
    }

    fun sendEvent(eventType: String, data: Any) {
        val message = OutgoingMessage(type = MsgType.TYPE_EVENT, eventType = eventType, data = data)
        sendMessage(message)
    }

    fun isConnected(): Boolean = isConnected

    private fun sendMessage(message: OutgoingMessage) {
        if (isConnected) {
            val json = gson.toJson(message)
            webSocket?.send(json)
        }
    }

    private fun handleMessage(text: String) {
        try {
            val incoming = gson.fromJson(text, IncomingMessage::class.java)
            when (incoming.type) {
                MsgType.TYPE_TOOL_CALL -> handleToolCall(incoming)
                MsgType.TYPE_PING -> sendPong()
            }
        } catch (e: Exception) {
            // Log error
        }
    }

    private fun handleToolCall(incoming: IncomingMessage) {
        val toolCall = ToolCall(
            id = incoming.id ?: "",
            name = incoming.name ?: "",
            params = incoming.params ?: emptyMap()
        )

        val result = toolHandler?.handleToolCall(toolCall)
            ?: pluginManager.executeTool(toolCall.name, toolCall.params)

        val response = OutgoingMessage(type = MsgType.TYPE_TOOL_RESULT, id = incoming.id, result = result)
        sendMessage(response)
    }

    override fun handleToolCall(toolCall: ToolCall): ToolResult {
        return pluginManager.executeTool(toolCall.name, toolCall.params)
    }

    private fun sendToolsToServer() {
        val tools = pluginManager.getAllTools()
        val message = OutgoingMessage(type = MsgType.TYPE_TOOLS, tools = tools)
        sendMessage(message)
    }

    private fun sendPong() {
        sendMessage(OutgoingMessage(type = MsgType.TYPE_PONG))
    }

    private fun startPing() {
        pingJob = scope.launch {
            while (isConnected) {
                delay(15000)
                sendMessage(OutgoingMessage(type = MsgType.TYPE_PING))
            }
        }
    }

    private fun stopPing() {
        pingJob?.cancel()
        pingJob = null
    }

    fun dispatchEvent(event: AgentEvent) {
        eventListeners.forEach { it.onEvent(event) }
        sendEvent(event.eventType, event.data)
    }
}
```

- [ ] **Step 4: Create AgentClientTest.kt**

```kotlin
package com.ei.jarvis.agent

import com.ei.jarvis.agent.model.ToolCall
import com.ei.jarvis.agent.model.ToolResult
import com.ei.jarvis.plugin.PluginManager
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test

class AgentClientTest {
    private lateinit var agentClient: AgentClient

    @Before
    fun setup() {
        val pluginManager = PluginManager()
        pluginManager.loadPlugins()
        agentClient = AgentClient(pluginManager)
    }

    @Test
    fun testHandleToolCall() {
        val toolCall = ToolCall("1", "get_location", emptyMap())
        val result = agentClient.handleToolCall(toolCall)
        assertTrue(result.success)
    }

    @Test
    fun testIsConnectedInitiallyFalse() {
        assertFalse(agentClient.isConnected())
    }
}
```

- [ ] **Step 5: Run tests**

Run: `./gradlew test --tests "com.ei.jarvis.agent.AgentClientTest"`
Expected: PASS

- [ ] **Step 6: Commit**

```bash
git add app/src/main/java/com/ei/jarvis/agent/
git add app/src/test/java/com/ei/jarvis/agent/
git commit -m "feat: add AgentClient WebSocket implementation with tests"
```

---

## Chunk 6: RTC Engine

### Task 8: Create RtcEngine wrapper

**Files:**
- Create: `app/src/main/java/com/ei/jarvis/rtc/RtcEngine.kt`
- Create: `app/src/main/java/com/ei/jarvis/rtc/CallState.kt`
- Create: `app/src/main/java/com/ei/jarvis/rtc/RtcEventHandler.kt`

- [ ] **Step 1: Create CallState.kt**

```kotlin
package com.ei.jarvis.rtc

enum class CallState {
    IDLE,
    CONNECTING,
    CONNECTED,
    RECONNECTING,
    DISCONNECTED
}
```

- [ ] **Step 2: Create RtcEventHandler.kt**

```kotlin
package com.ei.jarvis.rtc

interface RtcEventHandler {
    fun onJoinRoomSuccess(roomId: String, userId: String)
    fun onLeaveRoom()
    fun onUserJoined(userId: String)
    fun onUserLeft(userId: String)
    fun onError(errorCode: Int, errorMsg: String)
    fun onStateChanged(state: CallState)
}
```

- [ ] **Step 3: Create RtcEngine.kt**

```kotlin
package com.ei.jarvis.rtc

import android.content.Context
import android.view.SurfaceView
import com.bytedance.lark.larksdk.biz.rtc.RTCEngine
import com.bytedance.lark.larksdk.biz.rtc.RTCEngine.RTCRoomType
import com.bytedance.lark.larksdk.biz.rtc.RTCEngine.UserInfo
import com.bytedance.lark.larksdk.biz.rtc.RTCEngine.VideoCanvas
import com.bytedance.lark.larksdk.biz.rtc.RTCInternalEngine
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class RtcEngine @Inject constructor() {

    private var engine: RTCInternalEngine? = null
    private var currentState = CallState.IDLE
    private var eventHandler: RtcEventHandler? = null
    private var localView: SurfaceView? = null
    private var remoteViews = mutableMapOf<String, SurfaceView>()
    private var appId: String = ""
    private var roomId: String = ""
    private var userId: String = ""
    private var stateListener: ((CallState) -> Unit)? = null

    fun initialize(context: Context, appId: String) {
        this.appId = appId
        engine = RTCInternalEngine.sharedInstance(context).apply {
            setAppId(appId)
            setEventHandler(RtcCallbackAdapter())
        }
    }

    fun joinRoom(roomId: String, token: String, userId: String) {
        this.roomId = roomId
        this.userId = userId
        updateState(CallState.CONNECTING)
        val userInfo = UserInfo().apply { setUserId(userId) }
        engine?.joinRoom(token, roomId, RTCRoomType.RTC_ROOM_TYPE_SINGLE, userInfo)
    }

    fun leaveRoom() {
        engine?.leaveRoom()
        updateState(CallState.IDLE)
    }

    fun startCapture() = engine?.startVideoCapture()
    fun stopCapture() = engine?.stopVideoCapture()
    fun startMicrophone() = engine?.startAudioCapture()
    fun stopMicrophone() = engine?.stopAudioCapture()

    fun setLocalVideoView(view: SurfaceView) {
        localView = view
        val canvas = VideoCanvas().apply {
            setRenderMode(RTCEngine.VideoRenderMode.RENDER_MODE_HIDDEN)
            setView(view)
        }
        engine?.setLocalVideoCanvas(canvas)
    }

    fun setRemoteVideoView(userId: String, view: SurfaceView) {
        remoteViews[userId] = view
        val canvas = VideoCanvas().apply {
            setRenderMode(RTCEngine.VideoRenderMode.RENDER_MODE_HIDDEN)
            setView(view)
        }
        engine?.setRemoteVideoCanvas(userId, canvas)
    }

    fun getCallState(): CallState = currentState

    fun setCallStateListener(listener: (CallState) -> Unit) {
        stateListener = listener
    }

    fun setEventHandler(handler: RtcEventHandler) {
        eventHandler = handler
    }

    fun release() {
        engine?.release()
        engine = null
        updateState(CallState.IDLE)
    }

    private fun updateState(newState: CallState) {
        if (currentState != newState) {
            currentState = newState
            eventHandler?.onStateChanged(newState)
            stateListener?.invoke(newState)
        }
    }

    private inner class RtcCallbackAdapter : RTCEngine.RTCEventHandler() {
        override fun onJoinRoomSuccess(roomId: String, uid: String) {
            updateState(CallState.CONNECTED)
            eventHandler?.onJoinRoomSuccess(roomId, uid)
        }

        override fun onLeaveRoom() {
            updateState(CallState.IDLE)
            eventHandler?.onLeaveRoom()
        }

        override fun onUserJoined(uid: String) = eventHandler?.onUserJoined(uid)
        override fun onUserLeave(uid: String) = eventHandler?.onUserLeft(uid)

        override fun onError(errorCode: Int, errorMsg: String?) {
            updateState(CallState.DISCONNECTED)
            eventHandler?.onError(errorCode, errorMsg ?: "Unknown error")
        }

        override fun onReconnectStart() = updateState(CallState.RECONNECTING)
        override fun onReconnectSuccess() = updateState(CallState.CONNECTED)
        override fun onConnectionLost() = updateState(CallState.DISCONNECTED)
    }
}
```

- [ ] **Step 4: Commit**

```bash
git add app/src/main/java/com/ei/jarvis/rtc/
git commit -m "feat: add RtcEngine wrapper for VolcEngine"
```

---

## Chunk 7: UI Layer

### Task 9: Create VideoCallScreen

**Files:**
- Create: `app/src/main/java/com/ei/jarvis/ui/screens/VideoCallScreen.kt`
- Create: `app/src/main/java/com/ei/jarvis/ui/screens/VideoCallViewModel.kt`
- Create: `app/src/main/java/com/ei/jarvis/ui/screens/MainScreen.kt`
- Modify: `app/src/main/java/com/ei/jarvis/MainActivity.kt`

- [ ] **Step 1: Create VideoCallScreen.kt**

```kotlin
package com.ei.jarvis.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CallEnd
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.MicOff
import androidx.compose.material.icons.filled.Videocam
import androidx.compose.material.icons.filled.VideocamOff
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.ei.jarvis.rtc.CallState

@Composable
fun VideoCallScreen(
    viewModel: VideoCallViewModel = hiltViewModel(),
    onLeaveCall: () -> Unit
) {
    val callState by viewModel.callState.collectAsState()
    val isMuted by viewModel.isMuted.collectAsState()
    val isCameraOn by viewModel.isCameraOn.collectAsState()

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black)
    ) {
        // Remote video (AI)
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.DarkGray),
            contentAlignment = Alignment.Center
        ) {
            Text(text = "AI Video", color = Color.White)
        }

        // Local video (self)
        Box(
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(16.dp)
                .size(120.dp)
                .background(Color.Gray),
            contentAlignment = Alignment.Center
        ) {
            Text(text = "You", color = Color.White)
        }

        // Call state indicator
        Text(
            text = when (callState) {
                CallState.CONNECTING -> "Connecting..."
                CallState.CONNECTED -> "Connected"
                CallState.RECONNECTING -> "Reconnecting..."
                CallState.DISCONNECTED -> "Disconnected"
                else -> ""
            },
            color = Color.White,
            modifier = Modifier
                .align(Alignment.TopStart)
                .padding(16.dp)
        )

        // Control buttons
        Row(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .padding(bottom = 32.dp),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            FloatingActionButton(
                onClick = { viewModel.toggleMute() },
                containerColor = if (isMuted) Color.Red else MaterialTheme.colorScheme.primary
            ) {
                Icon(
                    imageVector = if (isMuted) Icons.Default.MicOff else Icons.Default.Mic,
                    contentDescription = if (isMuted) "Unmute" else "Mute"
                )
            }

            FloatingActionButton(
                onClick = {
                    viewModel.leaveCall()
                    onLeaveCall()
                },
                containerColor = Color.Red
            ) {
                Icon(imageVector = Icons.Default.CallEnd, contentDescription = "End call")
            }

            FloatingActionButton(
                onClick = { viewModel.toggleCamera() },
                containerColor = if (!isCameraOn) Color.Red else MaterialTheme.colorScheme.primary
            ) {
                Icon(
                    imageVector = if (isCameraOn) Icons.Default.Videocam else Icons.Default.VideocamOff,
                    contentDescription = if (isCameraOn) "Turn off camera" else "Turn on camera"
                )
            }
        }
    }
}
```

- [ ] **Step 2: Create VideoCallViewModel.kt**

```kotlin
package com.ei.jarvis.ui.screens

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ei.jarvis.agent.AgentClient
import com.ei.jarvis.rtc.CallState
import com.ei.jarvis.rtc.RtcEngine
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class VideoCallViewModel @Inject constructor(
    private val rtcEngine: RtcEngine,
    private val agentClient: AgentClient
) : ViewModel() {

    private val _callState = MutableStateFlow(CallState.IDLE)
    val callState: StateFlow<CallState> = _callState.asStateFlow()

    private val _isMuted = MutableStateFlow(false)
    val isMuted: StateFlow<Boolean> = _isMuted.asStateFlow()

    private val _isCameraOn = MutableStateFlow(true)
    val isCameraOn: StateFlow<Boolean> = _isCameraOn.asStateFlow()

    init {
        rtcEngine.setCallStateListener { state -> _callState.value = state }
    }

    fun startCall(roomId: String, token: String, userId: String) {
        viewModelScope.launch {
            rtcEngine.joinRoom(roomId, token, userId)
            rtcEngine.startCapture()
            rtcEngine.startMicrophone()
            agentClient.connect("wss://your-agent-server.com/ws")
        }
    }

    fun leaveCall() {
        rtcEngine.leaveRoom()
        agentClient.disconnect()
    }

    fun toggleMute() {
        _isMuted.value = !_isMuted.value
        if (_isMuted.value) rtcEngine.stopMicrophone() else rtcEngine.startMicrophone()
    }

    fun toggleCamera() {
        _isCameraOn.value = !_isCameraOn.value
        if (_isCameraOn.value) rtcEngine.startCapture() else rtcEngine.stopCapture()
    }

    override fun onCleared() {
        super.onCleared()
        rtcEngine.leaveRoom()
        agentClient.disconnect()
    }
}
```

- [ ] **Step 3: Create MainScreen.kt**

```kotlin
package com.ei.jarvis.ui.screens

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier

@Composable
fun MainScreen(
    onStartCall: (roomId: String, token: String, userId: String) -> Unit
) {
    var roomId by remember { mutableStateOf("test_room") }
    var token by remember { mutableStateOf("") }
    var userId by remember { mutableStateOf("user_${System.currentTimeMillis()}") }

    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Button(onClick = { onStartCall(roomId, token, userId) }) {
            Text("Start Video Call")
        }
    }
}
```

- [ ] **Step 4: Modify MainActivity.kt**

```kotlin
package com.ei.jarvis

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import com.ei.jarvis.agent.AgentClient
import com.ei.jarvis.plugin.PluginManager
import com.ei.jarvis.rtc.RtcEngine
import com.ei.jarvis.ui.screens.MainScreen
import com.ei.jarvis.ui.screens.VideoCallScreen
import com.ei.jarvis.ui.theme.JarvisTheme
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    @Inject lateinit var rtcEngine: RtcEngine
    @Inject lateinit var agentClient: AgentClient
    @Inject lateinit var pluginManager: PluginManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        pluginManager.loadPlugins()
        rtcEngine.initialize(this, "your_app_id")

        setContent {
            JarvisTheme {
                JarvisApp(rtcEngine = rtcEngine, agentClient = agentClient)
            }
        }
        hideSystemBars()
    }

    private fun hideSystemBars() {
        val controller = WindowCompat.getInsetsController(window, window.decorView)
        controller.systemBarsBehavior = WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
        controller.hide(WindowInsetsCompat.Type.systemBars())
    }

    override fun onDestroy() {
        super.onDestroy()
        rtcEngine.release()
    }
}

@Composable
fun JarvisApp(
    rtcEngine: RtcEngine,
    agentClient: AgentClient
) {
    var inCall by mutableStateOf(false)

    if (inCall) {
        VideoCallScreen(onLeaveCall = { inCall = false })
    } else {
        MainScreen(onStartCall = { _, _, _ -> inCall = true })
    }
}
```

- [ ] **Step 5: Commit**

```bash
git add app/src/main/java/com/ei/jarvis/ui/
git commit -m "feat: add UI screens and ViewModel"
```

---

## Chunk 8: DI & Permissions

### Task 10: Setup Hilt DI Module

**Files:**
- Create: `app/src/main/java/com/ei/jarvis/di/AppModule.kt`
- Modify: `app/src/main/AndroidManifest.xml`
- Create: `app/src/main/java/com/ei/jarvis/JarvisApp.kt`

- [ ] **Step 1: Create AppModule.kt**

```kotlin
package com.ei.jarvis.di

import com.ei.jarvis.agent.AgentClient
import com.ei.jarvis.plugin.PluginManager
import com.ei.jarvis.rtc.RtcEngine
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object AppModule {
    @Provides @Singleton fun provideRtcEngine() = RtcEngine()
    @Provides @Singleton fun providePluginManager() = PluginManager()
    @Provides @Singleton fun provideAgentClient(pm: PluginManager) = AgentClient(pm)
}
```

- [ ] **Step 2: Create JarvisApp.kt**

```kotlin
package com.ei.jarvis

import android.app.Application
import dagger.hilt.android.HiltAndroidApp

@HiltAndroidApp
class JarvisApp : Application()
```

- [ ] **Step 3: Update AndroidManifest.xml**

```xml
<?xml version="1.0" encoding="utf-8"?>
<manifest xmlns:android="http://schemas.android.com/apk/res/android">

    <uses-permission android:name="android.permission.INTERNET" />
    <uses-permission android:name="android.permission.CAMERA" />
    <uses-permission android:name="android.permission.RECORD_AUDIO" />
    <uses-permission android:name="android.permission.ACCESS_FINE_LOCATION" />
    <uses-permission android:name="android.permission.ACCESS_COARSE_LOCATION" />

    <uses-feature android:name="android.hardware.camera" android:required="true" />

    <application
        android:name=".JarvisApp"
        android:allowBackup="true"
        android:icon="@mipmap/ic_launcher"
        android:label="@string/app_name"
        android:roundIcon="@mipmap/ic_launcher_round"
        android:supportsRtl="true"
        android:theme="@style/Theme.Jarvis">
        <activity
            android:name=".MainActivity"
            android:exported="true"
            android:theme="@style/Theme.Jarvis">
            <intent-filter>
                <action android:name="android.intent.action.MAIN" />
                <category android:name="android.intent.category.LAUNCHER" />
            </intent-filter>
        </activity>
    </application>
</manifest>
```

- [ ] **Step 4: Commit**

```bash
git add app/src/main/java/com/ei/jarvis/di/
git add app/src/main/java/com/ei/jarvis/JarvisApp.kt
git add app/src/main/AndroidManifest.xml
git commit -m "feat: add Hilt DI module and permissions"
```

---

## Chunk 9: Build Verification

### Task 11: Build and verify

- [ ] **Step 1: Run debug build**

Run: `./gradlew assembleDebug`
Expected: BUILD SUCCESSFUL

- [ ] **Step 2: Check for any compilation errors**

Expected: No errors, all files compile correctly

- [ ] **Step 3: Final commit**

```bash
git add -A
git commit -m "feat: complete Jarvis AI Agent Android app implementation"
```

---

## Summary

| Chunk | Tasks | Description |
|-------|-------|-------------|
| 1 | 1 | Project setup and dependencies |
| 2 | 2 | Core models with tests |
| 3 | 2 | Plugin system interfaces and manager with tests |
| 4 | 2 | Built-in plugins (AppList, Location) |
| 5 | 2 | Agent WebSocket client with tests |
| 6 | 1 | VolcEngine RTC wrapper |
| 7 | 1 | UI screens and ViewModel |
| 8 | 1 | DI module and permissions |
| 9 | 1 | Build verification |

**Total: 13 tasks**

---

Plan complete and saved to `docs/superpowers/plans/2026-03-12-jarvis-ai-agent-implementation.md`. Ready to execute?