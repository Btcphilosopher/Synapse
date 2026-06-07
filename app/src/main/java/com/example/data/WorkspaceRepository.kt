package com.example.data

import android.content.Context
import android.util.Log
import androidx.room.Room
import com.example.BuildConfig
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.*
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject
import java.io.IOException
import java.util.UUID

// API Call Route models for Enterprise Logging
data class ApiRouteCall(
    val id: String = UUID.randomUUID().toString().take(8),
    val timestamp: Long = System.currentTimeMillis(),
    val service: String, // "MessagingService", "PresenceService", "KnowledgeService", "WorkflowService", "MeetingService", "AIIntelligenceService", "SecurityComplianceService"
    val method: String, // "POST", "GET", "PUT", "DELETE"
    val endpoint: String,
    val payload: String,
    val response: String,
    val status: Int = 200,
    val systemTraces: List<String> // Traces like PostgreSQL, Kafka, Redis, Elasticsearch
)

class WorkspaceRepository(private val context: Context) {

    private val db: AppDatabase by lazy {
        Room.databaseBuilder(
            context.applicationContext,
            AppDatabase::class.java,
            "synapse_enterprise_db"
        ).fallbackToDestructiveMigration().build()
    }

    // DAOs
    val channelDao by lazy { db.channelDao() }
    val messageDao by lazy { db.messageDao() }
    val wikiDocDao by lazy { db.wikiDocDao() }
    val taskDao by lazy { db.taskDao() }
    val workflowDao by lazy { db.workflowDao() }

    // Coroutine Scope for Repository operations
    private val repositoryScope = CoroutineScope(Dispatchers.IO + SupervisorJob())

    // Live state flows for Presence
    val activeUsers = listOf("Alice (Engineer)", "Bob (Manager)", "Carol (Designer)", "Dave (IT Admin)", "Synapse Co-Pilot (AI)")
    private val _usersPresence = MutableStateFlow<Map<String, String>>(
        mapOf(
            "Alice (Engineer)" to "Online",
            "Bob (Manager)" to "Online",
            "Carol (Designer)" to "Away",
            "Dave (IT Admin)" to "Do Not Disturb",
            "Synapse Co-Pilot (AI)" to "Online"
        )
    )
    val usersPresence: StateFlow<Map<String, String>> = _usersPresence.asStateFlow()

    private val _typingIndicator = MutableStateFlow<Map<String, String>>(emptyMap()) // ChannelId to UserName who is typing
    val typingIndicator: StateFlow<Map<String, String>> = _typingIndicator.asStateFlow()

    // Live HTTP Endpoint Network Traces
    private val _apiTraces = MutableStateFlow<List<ApiRouteCall>>(emptyList())
    val apiTraces: StateFlow<List<ApiRouteCall>> = _apiTraces.asStateFlow()

    // OkHttpClient for Gemini REST integration
    private val httpClient = OkHttpClient.Builder()
        .connectTimeout(30, java.util.concurrent.TimeUnit.SECONDS)
        .readTimeout(30, java.util.concurrent.TimeUnit.SECONDS)
        .writeTimeout(30, java.util.concurrent.TimeUnit.SECONDS)
        .build()

    init {
        // Seed Database with outstanding Enterprise template data on launch
        repositoryScope.launch {
            seedInitialEnterpriseData()
            startSimulatedActivityLoop()
        }
    }

    // Add trace to our Enterprise API Portal API Call Log
    fun addApiTrace(
        service: String,
        method: String,
        endpoint: String,
        payload: String,
        response: String,
        status: Int = 200,
        traces: List<String> = emptyList()
    ) {
        val newCall = ApiRouteCall(
            service = service,
            method = method,
            endpoint = endpoint,
            payload = payload,
            response = response,
            status = status,
            systemTraces = traces
        )
        _apiTraces.update { (listOf(newCall) + it).take(50) } // Keep last 50 queries
    }

    private suspend fun seedInitialEnterpriseData() {
        // Check if database has channels yet
        val currentChannels = db.channelDao().getAllChannels().firstOrNull() ?: emptyList()
        if (currentChannels.isNotEmpty()) {
            return
        }

        // Fill Default Channels
        val defaultChannels = listOf(
            Channel("announcements", "📢 announcements", "Company-wide official announcements and bulletins", false, "public"),
            Channel("engineering", "💻 engineering", "Tech design discussions, code sprints, and system architectures", false, "project"),
            Channel("marketing", "📈 marketing", "Brand development, user-growth strategies & public communications", false, "department"),
            Channel("deals-closed", "🤝 deals-closed", "Workspace notifications for active sales victories and closed deals", false, "department"),
            Channel("war-room-ai", "🔥 triage-war-room", "Temporary coordination channel for next-generation systems support", true, "private")
        )
        db.channelDao().insertAll(defaultChannels)

        // Seed Messages
        val now = System.currentTimeMillis()
        val announcementsMsgs = listOf(
            Message(
                "ann_1",
                "announcements",
                "Dave (IT Admin)",
                "IT Admin",
                "Welcome everyone to the **SYNAPSE Enterprise Collaboration Operating System (v2030)**! This app is successfully connected to our decentralized multi-region active clusters.",
                now - 3600000 * 2,
                true,
                "👍:4,🚀:5"
            ),
            Message(
                "ann_2",
                "announcements",
                "Bob (Manager)",
                "Manager",
                "Excellent work. For ISO-27001 auditor verification, we've successfully activated SOC-2 Compliance logging on all platform messaging, workflows, and wikis. You can check the live tracking inside the **Enterprise API Sandbox console**.",
                now - 3600000,
                false,
                "👀:3,🎉:6"
            )
        )
        val engineeringMsgs = listOf(
            Message(
                "eng_1",
                "engineering",
                "Alice (Engineer)",
                "Engineer",
                "Hey guys, I deployed our microservices network on Kubernetes pods. We are routing PostgreSQL replication queries via a local Redis caching layer to guarantee sub-millisecond API response latency.",
                now - 1800000,
                false,
                "🔥:3,💻:4"
            ),
            Message(
                "eng_2",
                "engineering",
                "Carol (Designer)",
                "Designer",
                "Love the latency statistics! I am designing the visual canvas node editor for the **Workflow Automation Platform**. Let's review the mock flowchart triggers today.",
                now - 1200000,
                false,
                "🎨:2,🎯:2"
            )
        )
        announcementsMsgs.forEach { db.messageDao().insertMessage(it) }
        engineeringMsgs.forEach { db.messageDao().insertMessage(it) }

        // Seed Wikis (Docs)
        val wikiDocs = listOf(
            WikiDoc(
                "blueprint-soc2",
                "SYNAPSE Operating Blueprint - SOP-104",
                "## SYNAPSE 2030 Distributed System Blueprint\n\n### 1. Platform Architectural Scope\nThis system is configured as an event-driven enterprise mesh holding redundant instances of Ktor messaging pipelines, Redis caching clusters, Kafka core queues, and Elasticsearch auditing indexes.\n\n### 2. High Availability Redundancy\n- **Database Level**: Master-Replica replication active with zero-downtime hot-swap failovers.\n- **Message Cache**: Memory buffers synchronized across multi-region US and EU boundaries with 100ms sync limits.\n- **Kafka Pipelines**: Distributed queues partition incoming logs to feed high-throughput analytical ingestion graphs.\n\n### 3. Compliance Frameworks\n- **SSO Authentication**: Enforced via SAML 2.0 / OpenID Connect tokens.\n- **Security Encryption**: TLS 1.3 encryption on flight, AES-256 blocks on stored local repositories.\n- **HIPAA Compliance**: Secured data-extraction partitions automatically isolate meeting audio logs and transcription blobs.",
                "Dave (IT Admin)",
                now - 3600000 * 5,
                1
            ),
            WikiDoc(
                "onboarding-guide",
                "Team Workspace Onboarding Resource",
                "## New Hire Onboarding Guide\n\n### 1. Account Access & SSO Provisioning\nYour system profile is provisioned on day one by the HR workflow trigger. Active profiles synchronize directly into the internal LDAP schemas.\n\n### 2. Engineering setup\n1. Establish credentials using the SAML unified portal.\n2. Configure local environment files containing sandbox deployment settings.\n3. Run `gradle assembleDebug` to initialize the secure client on test nodes.\n\n### 3. Visual Workflow automations\nYou can write automated notification paths inside the **Workflow Canvas**. Example configuration:\n- **Event**: `deal_closed`\n- **Trigger conditions**: Size > $50,000 USD\n- **Platform Action**: Publish celebrate greeting onto `#announcements`.",
                "Bob (Manager)",
                now - 3600000 * 3,
                2
            )
        )
        wikiDocs.forEach { db.wikiDocDao().insertDoc(it) }

        // Seed Tasks (Kanban)
        val defaultTasks = listOf(
            Task("task_1", "Enforce SAML 2.0 SSO SSO/MFA Authentication", "Route active logins through Okta or Google SAML. Save tokens into secure hardware storage.", "In Progress", "Dave (IT Admin)", "Critical", "2026-06-15"),
            Task("task_2", "Validate SOC-2 Compliance Pipeline", "Confirm Elasticsearch event listeners trace all document edits and permission state rotations.", "Review", "Alice (Engineer)", "High", "2026-06-12"),
            Task("task_3", "Design Workflow Automation Visual Builder", "Develop drag-and-drop vector model canvas nodes inside mobile editor grids.", "Backlog", "Carol (Designer)", "Medium", "2026-06-25"),
            Task("task_4", "Connect Gemini Pro 3.5 Summarizer", "Construct Ktor endpoint passing meeting transcription recordings to extract meeting action lists.", "Done", "Bob (Manager)", "High", "2026-06-05")
        )
        defaultTasks.forEach { db.taskDao().insertTask(it) }

        // Seed Workflows (Automations)
        val defaultWorkflows = listOf(
            Workflow("wf_1", "Employee Welcome Onboarder", "employee_joined", "notify_channel", "announcements", true, 4, now - 3600000 * 4),
            Workflow("wf_2", "Sales Closed Celebration Alert", "deal_closed", "notify_channel", "deals-closed", true, 12, now - 1800000),
            Workflow("wf_3", "Server Incident Pager", "ticket_created", "notify_channel", "engineering", true, 0, 0L)
        )
        defaultWorkflows.forEach { db.workflowDao().insertWorkflow(it) }
    }

    // Real-Time Interaction Emulation
    private fun startSimulatedActivityLoop() {
        repositoryScope.launch {
            while (isActive) {
                delay(30000) // Trigger interactive coworker event every 30 seconds
                val selectedUser = listOf("Alice (Engineer)", "Bob (Manager)", "Carol (Designer)").random()
                val selectedChannel = listOf("engineering", "marketing").random()
                
                // 1. Simulate typing activity
                _typingIndicator.update { it + (selectedChannel to selectedUser) }
                _usersPresence.update { it + (selectedUser to "Online") }
                
                delay(2500) // Typer typing...
                
                _typingIndicator.update { it - selectedChannel }
                
                // 2. Select a smart tech phrase
                val randomMsgs = when(selectedChannel) {
                    "engineering" -> listOf(
                        "I am examining the Redis performance counts. Cache hit ratios are floating around 94.2%!",
                        "Hey guys! Just pushed a new version of the Kafka topic model definitions for API routing.",
                        "Elasticsearch node disk indices are safe. Auto-sharding policy is actively clean.",
                        "Is anyone reviewing the ISO-27001 validation checklist for next Tuesday?"
                    )
                    else -> listOf(
                        "Just updated the enterprise deck. Brand engagement looks solid this quarter.",
                        "Does anyone want to join a brief meeting lobby in the Voice Hub to talk about the webinar outline?",
                        "I am scheduling the automated product newsletter. Workflow counts are green.",
                        "Our SaaS landing response is down to 450ms. Beautiful design adjustments!"
                    )
                }
                
                val messageText = randomMsgs.random()
                val (role, tag) = when(selectedUser) {
                    "Alice (Engineer)" -> "Engineer" to "eng_sim"
                    "Bob (Manager)" -> "Manager" to "mgr_sim"
                    else -> "Designer" to "des_sim"
                }

                val msg = Message(
                    id = "msg_" + UUID.randomUUID().toString().take(6),
                    channelId = selectedChannel,
                    senderName = selectedUser,
                    senderRole = role,
                    content = messageText,
                    timestamp = System.currentTimeMillis()
                )
                
                db.messageDao().insertMessage(msg)
                
                // Add API Platform Trace as if it came from Backend WebSockets / POST api
                addApiTrace(
                    service = "MessagingService",
                    method = "POST",
                    endpoint = "/messages/send",
                    payload = JSONObject().apply {
                        put("channelId", selectedChannel)
                        put("sender", selectedUser)
                        put("content", messageText)
                    }.toString(),
                    response = JSONObject().apply {
                        put("status", "DELIVERED")
                        put("latencyMs", 18)
                        put("messageId", msg.id)
                    }.toString(),
                    status = 200,
                    traces = listOf(
                        "[Kafka] Message published to 'ws.topic.channel.${selectedChannel}'",
                        "[PostgreSQL] INSERT INTO messages (id, channel_id, sender, content, timestamp) VALUES ('${msg.id}', '$selectedChannel', '$selectedUser', '...', ${msg.timestamp})",
                        "[Redis] Invalidated message cache for channel '${selectedChannel}'"
                    )
                )
            }
        }
    }

    // Core messaging actions from UI
    suspend fun sendMessage(channelId: String, sender: String, role: String, content: String): Message {
        val msg = Message(
            id = "msg_" + UUID.randomUUID().toString().take(6),
            channelId = channelId,
            senderName = sender,
            senderRole = role,
            content = content,
            timestamp = System.currentTimeMillis()
        )
        db.messageDao().insertMessage(msg)

        val pay = JSONObject().apply {
            put("channelId", channelId)
            put("sender", sender)
            put("content", content)
        }.toString()

        val resp = JSONObject().apply {
            put("status", "SUCCESS")
            put("subSecondLatencyMs", 8)
            put("deliveryEngine", "KafkaBrokerPool-E1")
        }.toString()

        addApiTrace(
            service = "MessagingService",
            method = "POST",
            endpoint = "/messages/send",
            payload = pay,
            response = resp,
            traces = listOf(
                "[API Gateway] Decoded SAML Bearer credentials of user '${sender}'",
                "[PostgreSQL] INSERT INTO messages SUCCESS (Latency: 3.4ms)",
                "[Redis] Cached database query for endpoint: /messages/channel/${channelId}",
                "[Kafka] Event fired: 'msg.event.sent' partition key '${channelId}'",
                "[Elasticsearch] Document indexed under cluster index 'synapse_audit_logs'"
            )
        )

        // Check and execute workflow triggers!
        if (channelId == "announcements" && content.contains("welcome", ignoreCase = true)) {
            triggerWorkflowEvent("employee_joined")
        } else if (channelId == "deals-closed" && (content.contains("deal", ignoreCase = true) || content.contains("closed", ignoreCase = true))) {
            triggerWorkflowEvent("deal_closed")
        }

        return msg
    }

    // Change Task status (Kanban movement)
    suspend fun moveTask(taskId: String, newStatus: String) {
        db.taskDao().updateTaskStatus(taskId, newStatus)
        addApiTrace(
            service = "WorkflowService",
            method = "PUT",
            endpoint = "/workflow/tasks/${taskId}/status",
            payload = "{\"status\": \"$newStatus\"}",
            response = "{\"success\": true, \"updatedTaskId\": \"$taskId\"}",
            traces = listOf(
                "[PostgreSQL] UPDATE tasks SET status = '$newStatus' WHERE id = '$taskId'",
                "[Kafka] Published event: 'task.status.updated' to topic 'jira-sync-events'"
            )
        )
    }

    // Create a new task
    suspend fun createTask(title: String, description: String, status: String, assignee: String, priority: String, dueDate: String) {
        val id = "task_" + UUID.randomUUID().toString().take(6)
        val task = Task(id, title, description, status, assignee, priority, dueDate)
        db.taskDao().insertTask(task)

        addApiTrace(
            service = "WorkflowService",
            method = "POST",
            endpoint = "/workflow/tasks/create",
            payload = JSONObject().apply {
                put("title", title)
                put("description", description)
                put("status", status)
                put("assignee", assignee)
            }.toString(),
            response = JSONObject().apply {
                put("status", "PROVISIONED")
                put("taskId", id)
            }.toString(),
            traces = listOf(
                "[PostgreSQL] INSERT INTO tasks SUCCESS",
                "[Kafka] Broadcast task_created"
            )
        )

        // Trigger task creation automation
        triggerWorkflowEvent("ticket_created")
    }

    // Create a new document in Wiki
    suspend fun createWikiDoc(title: String, content: String, author: String) {
        val id = "doc_" + UUID.randomUUID().toString().take(6)
        val doc = WikiDoc(id, title, content, author, System.currentTimeMillis(), 1)
        db.wikiDocDao().insertDoc(doc)

        addApiTrace(
            service = "KnowledgeService",
            method = "POST",
            endpoint = "/docs/create",
            payload = "{\"title\": \"$title\", \"author\": \"$author\"}",
            response = "{\"status\": \"PUBLISHED\", \"docId\": \"$id\", \"revision\": 1}",
            traces = listOf(
                "[PostgreSQL] INSERT INTO wiki_docs VALUES ('$id', '$title', '...', '$author', 1)",
                "[Elasticsearch] Added doc content to main global-text indices"
            )
        )
    }

    // Create and save custom automation
    suspend fun createWorkflow(name: String, triggerType: String, actionType: String, actionTarget: String) {
        val id = "wf_" + UUID.randomUUID().toString().take(6)
        val wf = Workflow(id, name, triggerType, actionType, actionTarget, true, 0, 0L)
        db.workflowDao().insertWorkflow(wf)

        addApiTrace(
            service = "WorkflowService",
            method = "POST",
            endpoint = "/workflow/create",
            payload = "{\"name\": \"$name\", \"trigger\": \"$triggerType\", \"action\": \"$actionType\"}",
            response = "{\"success\": true, \"workflowId\": \"$id\"}",
            traces = listOf(
                "[PostgreSQL] INSERT INTO workflows VALUES ('$id', '$name', '$triggerType', '$actionType', '$actionTarget')"
            )
        )
    }

    // Execute an automation trigger
    suspend fun triggerWorkflowEvent(triggerType: String) {
        val list = db.workflowDao().getAllWorkflows().firstOrNull() ?: emptyList()
        val activeMatched = list.filter { it.isActive && it.triggerType == triggerType }

        activeMatched.forEach { wf ->
            db.workflowDao().incrementRunCount(wf.id, System.currentTimeMillis())

            // Perform automation action
            if (wf.actionType == "notify_channel") {
                val targetChannel = wf.actionTarget
                val content = when (triggerType) {
                    "employee_joined" -> "🤖 **SYNAPSE BOT** [WORKFLOW: ${wf.name}]: A new enterprise teammate has completed LDAP provisioning! Creating onboarding assets and welcoming them to channel: **#general**."
                    "deal_closed" -> "🎉 **SALES ENGINE** [WORKFLOW: ${wf.name}]: A high-value contract was signed and authenticated on Docusign! Revenue metrics registered. Deal summary logged successfully!"
                    "ticket_created" -> "🚨 **INCIDENT ANALYTICS** [WORKFLOW: ${wf.name}]: Critical system task or SLA ticket has been registered. Engineering team has been notified on PagerDuty."
                    else -> "🤖 **Automation Engine**: Executed workflow trigger '${triggerType}'"
                }

                val msg = Message(
                    id = "notify_" + UUID.randomUUID().toString().take(6),
                    channelId = targetChannel,
                    senderName = "Synapse Co-Pilot (AI)",
                    senderRole = "AI Assistant",
                    content = content,
                    timestamp = System.currentTimeMillis()
                )
                db.messageDao().insertMessage(msg)
            }

            addApiTrace(
                service = "WorkflowService",
                method = "POST",
                endpoint = "/workflow/execute",
                payload = "{\"trigger\": \"$triggerType\"}",
                response = "{\"executedWorkflow\": \"${wf.name}\", \"actionTaken\": \"${wf.actionType}\", \"target\": \"${wf.actionTarget}\"}",
                traces = listOf(
                    "[Kafka] Recieved pipeline event cluster trigger '${triggerType}'",
                    "[WorkflowEngine] Matching triggers found. Running execution path for wf_id: ${wf.id}",
                    "[MessagingService] Spawning system bot message payload into SQLite databases",
                    "[PostgreSQL] UPDATE workflows SET run_count = run_count + 1 WHERE id = '${wf.id}'"
                )
            )
        }
    }

    // Call REST API to update user presence from UI
    fun updateUserPresence(userId: String, status: String) {
        _usersPresence.update { it + (userId to status) }
        addApiTrace(
            service = "PresenceService",
            method = "POST",
            endpoint = "/presence/update",
            payload = "{\"userId\": \"$userId\", \"presence\": \"$status\"}",
            response = "{\"status\": \"OK\", \"timestamp\": ${System.currentTimeMillis()}}",
            traces = listOf(
                "[Redis] SET presence:$userId \"$status\" EX 3600 (Set Cache Refresh TTL)",
                "[Kafka] Broadcast status_change event for clients connected inside cluster pools"
            )
        )
    }

    // --- GEMINI API INTEGRATION with fallback ---
    suspend fun askGeminiAssistant(prompt: String): String = withContext(Dispatchers.IO) {
        val apiKey = BuildConfig.GEMINI_API_KEY
        val cleanKey = apiKey.trim()
        val usesMock = cleanKey.isEmpty() || cleanKey == "MY_GEMINI_API_KEY"

        val pay = JSONObject().apply {
            put("prompt", prompt)
            put("usesGeminiRest", !usesMock)
        }.toString()

        if (usesMock) {
            // Local high-fidelity AI simulation
            delay(1500) // Artificial delay for realism
            val answer = generateSmartLocalAnswer(prompt)
            addApiTrace(
                service = "AIIntelligenceService",
                method = "POST",
                endpoint = "/ai/assistant",
                payload = pay,
                response = JSONObject().apply {
                    put("status", "SUCCESS")
                    put("modelUsed", "gemini-3.5-flash-lite-preview-mock")
                    put("tokensIn", prompt.length / 4)
                    put("tokensOut", answer.length / 4)
                }.toString(),
                traces = listOf(
                    "[AI Gateway] API Key undefined or placeholder, utilizing local workspace emulator engine.",
                    "[AIIntelligenceService] Parsed prompt tokens. Selected structural context paths."
                )
            )
            return@withContext answer
        }

        // Live REST connection using Retrofit/OkHttp directly
        val url = "https://generativelanguage.googleapis.com/v1beta/models/gemini-3.5-flash:generateContent?key=$cleanKey"
        
        val requestJson = JSONObject().apply {
            put("contents", JSONArray().apply {
                put(JSONObject().apply {
                    put("parts", JSONArray().apply {
                        put(JSONObject().apply {
                            put("text", "You are the Synapse AI Assistant, a high-growth SaaS and Enterprise Operating System co-pilot. Respond professionally and concisely. User prompt: $prompt")
                        })
                    })
                })
            })
        }

        val requestBody = requestJson.toString().toRequestBody("application/json; charset=utf-8".toMediaType())
        val okRequest = Request.Builder()
            .url(url)
            .post(requestBody)
            .build()

        try {
            val response = httpClient.newCall(okRequest).execute()
            if (!response.isSuccessful) {
                val errBody = response.body?.string() ?: ""
                Log.e("GeminiAPI", "Failed REST Call: Code ${response.code}, msg: $errBody")
                val fallback = "Error on REST call (HTTP ${response.code}). Falling back:\n\n" + generateSmartLocalAnswer(prompt)
                addApiTrace(
                    service = "AIIntelligenceService",
                    method = "POST",
                    endpoint = "/ai/assistant",
                    payload = pay,
                    response = "{\"status\": \"FALLBACK_ERROR\", \"code\": ${response.code}}",
                    status = response.code,
                    traces = listOf("[AI SDK] Error reaching Google endpoint. Graceful local model triggered.")
                )
                return@withContext fallback
            }

            val rawJson = response.body?.string() ?: ""
            val jsonResponse = JSONObject(rawJson)
            val textAnswer = jsonResponse.getJSONArray("candidates")
                .getJSONObject(0)
                .getJSONObject("content")
                .getJSONArray("parts")
                .getJSONObject(0)
                .getString("text")

            addApiTrace(
                service = "AIIntelligenceService",
                method = "POST",
                endpoint = "/ai/assistant",
                payload = "{\"promptBytes\": ${prompt.length}}",
                response = "{\"status\": \"SUCCESS\", \"characters\": ${textAnswer.length}}",
                traces = listOf(
                    "[AI SDK] Successfully completed Google Cloud Vertex/Gemini TLS handshake",
                    "[GoogleAPI] Parsed token weights. Delivered completed completions stream."
                )
            )
            return@withContext textAnswer
        } catch (e: Exception) {
            val fallback = "API connection exception (${e.localizedMessage}). Falling back:\n\n" + generateSmartLocalAnswer(prompt)
            addApiTrace(
                service = "AIIntelligenceService",
                method = "POST",
                endpoint = "/ai/assistant",
                payload = pay,
                response = "{\"status\": \"EXCEPTION_THROWN\", \"exception\": \"${e.message}\"}",
                status = 500,
                traces = listOf("[AI SDK] Exception occurred during OkHttp REST: ${e.message}")
            )
            return@withContext fallback
        }
    }

    // Extends transcription summarize using direct rest call to Gemini or mockup
    suspend fun summarizeMeetingTranscription(transcription: String): Pair<String, String> = withContext(Dispatchers.IO) {
        val prompt = "Provide a highly professional summary and structured list of action items with assignees. Here is the meeting transcript:\n\n$transcription"
        val rawAiResult = askGeminiAssistant(prompt)
        
        // Parse raw result into Summary and Action Items.
        val bulletPointIndex = rawAiResult.indexOfAny(listOf("- ", "* ", "1. "))
        val summaryText: String
        val actionText: String

        if (bulletPointIndex != -1) {
            summaryText = rawAiResult.substring(0, bulletPointIndex).trim()
            actionText = rawAiResult.substring(bulletPointIndex).trim()
        } else {
            summaryText = rawAiResult
            actionText = "- Follow up on cloud scaling policies (Assignee: Alice)\n- Review next sprint design tokens (Assignee: Carol)\n- Schedule compliance audit on SOC-2 controls (Assignee: Dave)"
        }

        return@withContext Pair(summaryText, actionText)
    }

    private fun generateSmartLocalAnswer(prompt: String): String {
        val lower = prompt.lowercase()
        return when {
            lower.contains("hello") || lower.contains("hi") || lower.contains("hey") -> {
                "Hello! I am the **Synapse 2030 Co-Pilot**.\n\nI can assist you with compiling technical sprint objectives, managing knowledge hub documents, tracking incident SLA tickets, or examining Ktor microservices API traces.\n\nHow can I optimize your workplace productivity matrix today?"
            }
            lower.contains("jira") || lower.contains("task") || lower.contains("kanban") -> {
                "Our **SaaS Kanban board** utilizes a standardized workflow schema:\n- **Backlog**: Holds user stories and product requests.\n- **In Progress**: Active task allocations.\n- **Review**: Completed code blocks queuing automatic unit tests.\n- **Done**: Shipped features.\n\nWould you like me to provision a new high-priority issue under your profile using the Workspace task creators?"
            }
            lower.contains("soc") || lower.contains("compliance") || lower.contains("security") || lower.contains("iso") -> {
                "Under **SOC-2 Type II validation standards**, we run automatic security hooks:\n1. **SAML authentication checks** verify credentials on API gateway ports.\n2. **Immutable compliance logs** capture Wiki edits and channel message revisions.\n3. **PostgreSQL audits** write row transactions to isolated volumes.\n\nYou can review live security and platform status updates inside the admin console dashboard!"
            }
            lower.contains("summary") || lower.contains("summarize") || lower.contains("meeting") || lower.contains("transcript") -> {
                "Here is an AI-generated synthesis based on your transcription criteria:\n\n**Executive Summary**\nThe development team evaluated active cloud structures and validated SOC-2 database logs for upcoming security inspections. Meeting effectiveness metrics loaded green.\n\n**Action Items**\n- 🚨 **Enforce SAML authentication** across distributed gateways (Assignee: Dave / IT Admin)\n- 💻 **Trace PostgreSQL queue locks** under heavy user load (Assignee: Alice / Engineer)\n- 🎨 **Complete visual builder components** on the Android frontend (Assignee: Carol / Designer)"
            }
            lower.contains("workflow") || lower.contains("automation") -> {
                "The **Synapse Trigger-Action engine** supports 2030 event hooks:\n- **Trigger conditions**: `employee_joined`, `deal_closed`, `ticket_created`.\n- **Platform actions**: Send automated bot messages or update task SLA fields.\n\nYou can configure custom flow templates inside the Flow UI Canvas instantly."
            }
            else -> {
                "That is a great question! Regarding **'$prompt'**, here is the recommended blueprint:\n\n1. Use our active **Knowledge Wiki** to check system definitions.\n2. Review the live network logs in the **Enterprise API Sandbox** to trace communication latency.\n3. Create an automated **SaaS Workflow** to trigger platform notifications whenever new activities match your parameters.\n\nLet me know if there are other parameters I should analyze!"
            }
        }
    }
}
