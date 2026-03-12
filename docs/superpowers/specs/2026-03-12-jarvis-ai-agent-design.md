# Jarvis AI Agent Android App - 设计文档

## 1. 项目概述

**项目名称**: Jarvis AI Agent Android App

**项目类型**: Android 实时音视频对话应用

**核心功能**: 基于火山引擎 RTC 实现实时 AI 视频对话功能，支持以插件形式扩展工具能力，工具描述采用 MCP 格式暴露给 AI Agent。

**目标用户**: 需要与 AI 进行实时视频对话的终端用户

---

## 2. 技术架构

### 2.1 系统架构

```
┌─────────────────────────────────────────────────────────────┐
│                      Jarvis App                              │
├─────────────────────────────────────────────────────────────┤
│  ┌─────────────┐  ┌─────────────┐  ┌─────────────────────┐  │
│  │  UI Layer   │  │Agent Core   │  │  Plugin System      │  │
│  │  (Compose)  │◄─┤  (WebSocket)├──┤  (Tool Provider)   │  │
│  └─────────────┘  └─────────────┘  └─────────────────────┘  │
│         │                │                    │             │
│         ▼                ▼                    ▼             │
│  ┌─────────────────────────────────────────────────────┐   │
│  │              RTC Engine (VolcEngine)                │   │
│  │  - 摄像头/麦克风采集                                  │   │
│  │  - 音视频渲染                                         │   │
│  └─────────────────────────────────────────────────────┘   │
└─────────────────────────────────────────────────────────────┘
```

### 2.2 技术选型

| 模块 | 技术选型 | 版本 |
|------|----------|------|
| 语言 | Kotlin | 1.9.x |
| UI | Jetpack Compose | BOM 2024.02.00 |
| 音视频 | VolcEngine RTC | 3.60.102.4900 |
| 网络通信 | OkHttp + WebSocket | 4.12.0 |
| 协程 | Kotlin Coroutines | 1.7.3 |
| DI | Hilt | 2.48.1 |
| JSON | Gson | 2.10.1 |
| 反射 | Kotlin Reflection | 内置 |

> **注意**: VolcEngine RTC 版本 `3.60.102.4900` 取自官方示例项目，如有更新请参考官网或示例项目。

---

## 3. 功能模块设计

### 3.1 核心模块

#### 3.1.1 RTC 引擎模块 (rtc)

**职责**: 负责音视频的采集、传输、渲染

**核心功能**:
- 初始化 RTC 引擎
- 开启/关闭摄像头
- 开启/关闭麦克风
- 加入/离开房间（Room Token 由 AI 服务端下发）
- 本地/远端视频渲染
- 音频播放

**通话状态管理**:
```kotlin
enum class CallState {
    IDLE,           // 初始状态
    CONNECTING,     // 正在连接
    CONNECTED,      // 已连接
    RECONNECTING,   // 正在重连
    DISCONNECTED    // 已断开
}
```

**关键类**:
```kotlin
class RtcEngine {
    fun initialize(appId: String, context: Context)
    fun joinRoom(roomId: String, token: String, userId: String)
    fun leaveRoom()
    fun startCapture()
    fun stopCapture()
    fun startMicrophone()
    fun stopMicrophone()
    fun setLocalVideoView(view: View)
    fun setRemoteVideoView(userId: String, view: View)
    fun getCallState(): CallState
    fun setCallStateListener(listener: (CallState) -> Unit)
}
```

> **注意**: Room Token 由 AI 后端服务统一下发，客户端只负责接收和使用。

#### 3.1.2 AI Agent 核心模块 (agent)

**职责**: 负责与 AI 后端的 WebSocket 通信

**核心功能**:
- WebSocket 连接管理（支持自动重连）
- 消息发送/接收
- 工具调用转发
- 事件监听回调
- 心跳保活

**WebSocket 消息协议**:
- 文本消息: `{"type":"text","content":"hello"}`
- 工具调用: `{"type":"tool_call","id":"call_1","name":"get_app_list","params":{}}`
- 工具结果: `{"type":"tool_result","id":"call_1","result":{"success":true,"data":[]}}`
- 事件推送: `{"type":"event","eventType":"location_changed","data":{}}`
- 心跳: `{"type":"ping"}` / `{"type":"pong"}`

**关键类**:
```kotlin
class AgentClient {
    fun connect(wsUrl: String)
    fun disconnect()
    fun sendMessage(message: String)
    fun sendTextMessage(content: String)
    fun sendToolResult(callId: String, result: ToolResult)
    fun registerToolHandler(handler: ToolHandler)
    fun registerEventListener(listener: EventListener)
    fun isConnected(): Boolean
}

interface ToolHandler {
    fun handleToolCall(toolCall: ToolCall): ToolResult
}

interface EventListener {
    fun onEvent(event: AgentEvent)
}
```

> **注意**: TTS（语音合成）由 AI 后端处理，后端返回音频数据或直接通过 RTC 播放。

#### 3.1.3 插件系统模块 (plugin)

**职责**: 负责插件的加载、管理和工具暴露

**核心功能**:
- 插件接口定义
- 反射扫描加载插件
- MCP 格式工具描述生成
- 主动工具调用处理
- 被动事件监听管理

**关键接口**:
```kotlin
interface ToolProvider {
    fun getTools(): List<Tool>
    fun executeTool(toolName: String, params: Map<String, Any>): ToolResult
}

interface EventSubscriber {
    fun getSubscribedEvents(): List<String>
    fun onEvent(event: AgentEvent)
}

interface Plugin : ToolProvider, EventSubscriber {
    val name: String
    val version: String
    val description: String
}
```

### 3.2 工具描述格式 (类 MCP 格式)

工具描述采用类似 MCP (Model Context Protocol) 的简化格式：

**工具定义结构**:
```json
{
  "tools": [
    {
      "name": "tool_name",
      "description": "工具描述",
      "inputSchema": {
        "type": "object",
        "properties": {
          "param_name": {
            "type": "param_type",
            "description": "参数描述"
          }
        },
        "required": ["param_name"]
      }
    }
  ]
}
```

**工具调用请求**:
```json
{
  "type": "tool_call",
  "id": "call_123",
  "name": "tool_name",
  "params": {
    "param_name": "value"
  }
}
```

**工具调用响应**:
```json
{
  "type": "tool_result",
  "id": "call_123",
  "result": {
    "success": true,
    "data": {}
  },
  "error": null
}
```

**事件推送**:
```json
{
  "type": "event",
  "eventType": "location_changed",
  "data": {
    "latitude": 0.0,
    "longitude": 0.0
  }
}
```

### 3.3 内置插件设计

#### 3.3.1 AppListPlugin (主动调用)

**功能**: 获取当前运行的应用程序列表

**工具定义**:
```json
{
  "name": "get_app_list",
  "description": "获取当前运行的应用程序列表",
  "inputSchema": {
    "type": "object",
    "properties": {
      "includeSystemApps": {
        "type": "boolean",
        "description": "是否包含系统应用，默认为 false"
      }
    }
  }
}
```

#### 3.3.2 LocationPlugin (主动调用 + 被动监听)

**主动工具**:
```json
{
  "name": "get_location",
  "description": "获取当前位置信息"
}
```

**被动事件**:
```json
{
  "eventType": "location_changed",
  "description": "位置变化事件",
  "data": {
    "latitude": 0.0,
    "longitude": 0.0,
    "accuracy": 0.0
  }
}
```

**Mock 实现**: 由于定位功能需要 mock，提供模拟坐标返回。

---

## 4. 数据流设计

### 4.1 视频对话流程

```
┌──────────┐     ┌──────────┐     ┌──────────┐     ┌──────────┐
│  用户    │────►│   RTC    │────►│  网络    │────►│  AI 后端 │
│  摄像头  │     │  采集    │     │  传输    │     │  服务    │
└──────────┘     └──────────┘     └──────────┘     └──────────┘
                                                            │
                         ┌──────────┐     ┌──────────┐      │
                         │   TTS    │◄────│  AI 响应  │◄─────┘
                         │  语音合成 │     │  处理    │
                         └──────────┘     └──────────┘
                                │
                    ┌───────────┴───────────┐
                    ▼                       ▼
             ┌──────────┐            ┌──────────┐
             │  本地播放  │            │  远端传输  │
             │  AI 语音  │            │  (可选)   │
             └──────────┘            └──────────┘
```

### 4.2 工具调用流程

```
┌──────────┐     ┌──────────┐     ┌──────────┐     ┌──────────┐
│   AI     │────►│ Agent    │────►│ Plugin   │────►│ Android  │
│  请求工具  │     │ 转发     │     │ 执行     │     │ 系统调用 │
└──────────┘     └──────────┘     └──────────┘     └──────────┘
```

### 4.3 事件监听流程

```
┌──────────┐     ┌──────────┐     ┌──────────┐     ┌──────────┐
│ Android  │────►│ Plugin   │────►│ Agent    │────►│   AI     │
│ 系统事件  │     │ 监听    │     │ 转发     │     │  消费    │
└──────────┘     └──────────┘     └──────────┘     └──────────┘
```

---

## 5. UI 设计

### 5.1 核心页面

1. **主页面** - 一键开始视频对话
2. **视频通话页面** - 实时视频对话界面
3. **设置页面** - 配置 AI 服务地址等

### 5.2 视频通话页面布局

```
┌────────────────────────────────┐
│  ┌──────────────┐              │
│  │  远端视频    │              │
│  │  (AI 虚拟形象)│              │
│  └──────────────┘              │
│                                │
│  ┌────────┐                    │
│  │ 本地   │                    │
│  │ 预览  │                    │
│  └────────┘                    │
│                                │
│  ┌─────┐ ┌─────┐ ┌─────┐      │
│  │ 静音 │ │ 挂断 │ │摄像头│      │
│  └─────┘ └─────┘ └─────┘      │
└────────────────────────────────┘
```

---

## 6. 错误处理

| 错误类型 | 处理策略 |
|----------|----------|
| 网络断开 | 自动重连，显示提示 |
| RTC 连接失败 | 提示用户检查网络 |
| 插件执行失败 | 返回错误信息给 AI |
| 权限不足 | 提示用户授权 |

---

## 7. 安全性与权限

### 7.1 权限清单

**必需权限**:
```kotlin
android.permission.CAMERA           // 摄像头
android.permission.RECORD_AUDIO     // 麦克风
android.permission.INTERNET         // 网络通信
```

**可选权限**:
```kotlin
android.permission.ACCESS_FINE_LOCATION      // 精确定位
android.permission.ACCESS_COARSE_LOCATION     // 粗略定位
```

### 7.2 插件隔离

- 插件执行使用 try-catch 包装，插件异常不会导致主应用崩溃
- 插件异常会捕获并返回错误信息给 AI
- 敏感权限需要用户动态授权

---

## 8. 项目结构

```
app/src/main/java/com/ei/jarvis/
├── MainActivity.kt
├── jarvis/
│   ├── JarvisApp.kt              # Application 类
│   ├── rtc/
│   │   └── RtcEngine.kt          # RTC 引擎封装
│   ├── agent/
│   │   ├── AgentClient.kt        # WebSocket 客户端
│   │   ├── model/
│   │   │   ├── Tool.kt           # 工具模型
│   │   │   └── Event.kt         # 事件模型
│   │   └── handler/
│   │       └── ToolHandler.kt   # 工具处理器
│   └── plugin/
│       ├── PluginManager.kt      # 插件管理器
│       ├── Plugin.kt             # 插件接口
│       ├── ToolProvider.kt       # 工具提供者接口
│       ├── EventSubscriber.kt    # 事件订阅者接口
│       └── impl/
│           ├── AppListPlugin.kt  # 应用列表插件
│           └── LocationPlugin.kt # 定位插件
└── ui/
    ├── theme/
    └── screens/
        └── VideoCallScreen.kt    # 视频通话页面
```

---

## 9. 依赖项

| 依赖 | 用途 | 版本 |
|------|------|------|
| com.volcengine:VolcEngineRTC | 实时音视频 | 3.60.102.4900 |
| com.squareup.okhttp3:okhttp | WebSocket | 4.12.0 |
| org.jetbrains.kotlinx:kotlinx-coroutines-android | 异步编程 | 1.7.3 |
| com.google.dagger:hilt | 依赖注入 | 2.48.1 |
| com.google.code.gson:gson | JSON 解析 | 2.10.1 |

---

## 10. 后续扩展

- 支持更多 AI 服务提供商
- 添加更多内置插件（短信、通知等）
- 支持虚拟形象动画
- 添加 AI 通话记录存储