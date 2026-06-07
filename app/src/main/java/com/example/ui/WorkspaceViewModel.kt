package com.example.ui

import android.app.Application
import androidx.compose.runtime.mutableStateListOf
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.*
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.util.UUID

enum class SynapseTab {
    MESSAGING,
    KNOWLEDGE,
    KANBAN,
    WORKFLOW_BUILDER,
    MEETINGS,
    API_EXPLORER,
    AI_COPILOT,
    COMPLIANCE_KPI
}

data class ChatMessage(
    val id: String = UUID.randomUUID().toString(),
    val sender: String,
    val text: String,
    val isUser: Boolean,
    val timestamp: Long = System.currentTimeMillis()
)

class WorkspaceViewModel(application: Application) : AndroidViewModel(application) {

    val repository = WorkspaceRepository(application)

    // Reactive database states
    val channels: StateFlow<List<Channel>> = repository.channelDao.getAllChannels()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _currentChannelId = MutableStateFlow("announcements")
    val currentChannelId: StateFlow<String> = _currentChannelId.asStateFlow()

    val currentMessages: StateFlow<List<Message>> = _currentChannelId
        .flatMapLatest { channelId -> repository.messageDao.getMessagesForChannel(channelId) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val wikiDocs: StateFlow<List<WikiDoc>> = repository.wikiDocDao.getAllDocs()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val tasks: StateFlow<List<Task>> = repository.taskDao.getAllTasks()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val workflows: StateFlow<List<Workflow>> = repository.workflowDao.getAllWorkflows()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Simulated presence & log states
    val usersPresence: StateFlow<Map<String, String>> = repository.usersPresence
    val typingIndicator: StateFlow<Map<String, String>> = repository.typingIndicator
    val apiTraces: StateFlow<List<ApiRouteCall>> = repository.apiTraces

    // UI Interactive States
    private val _selectedTab = MutableStateFlow(SynapseTab.MESSAGING)
    val selectedTab: StateFlow<SynapseTab> = _selectedTab.asStateFlow()

    private val _currentUser = MutableStateFlow("Dave (IT Admin)") // Role selection simulation
    val currentUser: StateFlow<String> = _currentUser.asStateFlow()

    private val _currentRole = MutableStateFlow("IT Admin")
    val currentRole: StateFlow<String> = _currentRole.asStateFlow()

    // Wiki editing selected document
    private val _selectedDocId = MutableStateFlow<String?>(null)
    val selectedDocId: StateFlow<String?> = _selectedDocId.asStateFlow()

    // Call / Transcription Simulation States
    private val _isCallActive = MutableStateFlow(false)
    val isCallActive: StateFlow<Boolean> = _isCallActive.asStateFlow()

    private val _isRecording = MutableStateFlow(false)
    val isRecording: StateFlow<Boolean> = _isRecording.asStateFlow()

    val transcriptionLogs = mutableStateListOf<String>()

    private val _aiSummaryText = MutableStateFlow("")
    val aiSummaryText: StateFlow<String> = _aiSummaryText.asStateFlow()

    private val _aiActionItemsText = MutableStateFlow("")
    val aiActionItemsText: StateFlow<String> = _aiActionItemsText.asStateFlow()

    private val _isMeetingSummarizing = MutableStateFlow(false)
    val isMeetingSummarizing: StateFlow<Boolean> = _isMeetingSummarizing.asStateFlow()

    // Copilot AI Assistant Chat history
    val aiChatMessages = mutableStateListOf<ChatMessage>()
    private val _isAiTyping = MutableStateFlow(false)
    val isAiTyping: StateFlow<Boolean> = _isAiTyping.asStateFlow()

    init {
        // Welcoming AI assistant text
        aiChatMessages.add(
            ChatMessage(
                sender = "Synapse Co-Pilot (AI)",
                text = "Welcome to **SYNAPSE 2030** Workspace! 🚀\n\nI am your deep-context enterprise agent. I can help compile microservice database specs, summarize visual flowchart structures, configure Kafka REST queries, or schedule Jira ticket SLAs. Try asking me fields like: 'Explain SOC-2 encryption standards' or 'How can I configure new webhook actions?'",
                isUser = false
            )
        )
    }

    fun selectTab(tab: SynapseTab) {
        _selectedTab.value = tab
        // Write API tracing log
        repository.addApiTrace(
            service = "AnalyticsService",
            method = "GET",
            endpoint = "/analytics/screenview/${tab.name.lowercase()}",
            payload = "{}",
            response = "{\"logged\": true}",
            traces = listOf("[Redis] Counter incremented for viewport layout: ${tab.name}")
        )
    }

    fun selectChannel(channelId: String) {
        _currentChannelId.value = channelId
        // Tracing GET Messages REST Call
        repository.addApiTrace(
            service = "MessagingService",
            method = "GET",
            endpoint = "/messages/channel/$channelId",
            payload = "{}",
            response = "{\"status\": \"FETCHED\", \"scopedId\": \"$channelId\"}",
            traces = listOf(
                "[PostgreSQL] SELECT * FROM messages WHERE channel_id = '$channelId' ORDER BY timestamp ASC",
                "[Redis] Cache hit for channel metadata: 'meta:$channelId'"
            )
        )
    }

    fun changeUserProfile(user: String) {
        _currentUser.value = user
        _currentRole.value = when (user) {
            "Alice (Engineer)" -> "Engineer"
            "Bob (Manager)" -> "Manager"
            "Carol (Designer)" -> "Designer"
            "Dave (IT Admin)" -> "IT Admin"
            else -> "Assistant"
        }
        repository.updateUserPresence(user, "Online")
    }

    // Messaging Hub Actions
    fun sendMessage(content: String) {
        if (content.isBlank()) return
        viewModelScope.launch {
            repository.sendMessage(
                channelId = _currentChannelId.value,
                sender = _currentUser.value,
                role = _currentRole.value,
                content = content
            )
        }
    }

    // Task Board Actions (Jira/Kanban)
    fun updateTaskStatus(taskId: String, newStatus: String) {
        viewModelScope.launch {
            repository.moveTask(taskId, newStatus)
        }
    }

    fun createTask(title: String, description: String, status: String, assignee: String, priority: String, dueDate: String) {
        viewModelScope.launch {
            repository.createTask(title, description, status, assignee, priority, dueDate)
        }
    }

    // Wiki Knowledge Hub actions
    fun createWikiDocument(title: String, content: String) {
        if (title.isBlank() || content.isBlank()) return
        viewModelScope.launch {
            repository.createWikiDoc(title, content, _currentUser.value)
        }
    }

    fun selectDocument(docId: String?) {
        _selectedDocId.value = docId
        if (docId != null) {
            repository.addApiTrace(
                service = "KnowledgeService",
                method = "GET",
                endpoint = "/docs/$docId",
                payload = "{}",
                response = "{\"status\": \"OK\", \"revisions\": 2}",
                traces = listOf("[PostgreSQL] SELECT * FROM wiki_docs WHERE id = '$docId'")
            )
        }
    }

    // Workflow creations
    fun createWorkflow(name: String, triggerType: String, actionType: String, actionTarget: String) {
        viewModelScope.launch {
            repository.createWorkflow(name, triggerType, actionType, actionTarget)
        }
    }

    fun toggleWorkflow(workflowId: String, active: Boolean) {
        viewModelScope.launch {
            repository.workflowDao.updateWorkflowActive(workflowId, active)
            repository.addApiTrace(
                service = "WorkflowService",
                method = "POST",
                endpoint = "/workflow/toggle/$workflowId",
                payload = "{\"isActive\": $active}",
                response = "{\"success\": true}",
                traces = listOf("[PostgreSQL] UPDATE workflows SET is_active = $active WHERE id = '$workflowId'")
            )
        }
    }

    // Voice & Audio Simulations
    fun startMeetingMock() {
        _isCallActive.value = true
        transcriptionLogs.clear()
        transcriptionLogs.add("[Alice] Welcome everyone to our sprint assessment. Let's record action requirements.")
        transcriptionLogs.add("[Bob] Perfect. Carol did you complete the layout schemas for the workflow builder on Android?")
        transcriptionLogs.add("[Carol] Yes! I updated the vector canvas nodes and mapped them to PostgreSQL channels.")
        transcriptionLogs.add("[Alice] Great. Dave, we must guarantee that compliance triggers save logs securely on AES blocks for ISO-27001 validation.")
        transcriptionLogs.add("[Dave] Agreed, fully audit-ready metadata is routing successfully to Elasticsearch indices.")

        repository.addApiTrace(
            service = "MeetingService",
            method = "POST",
            endpoint = "/meeting/create",
            payload = "{\"room\": \"Sprint Review Suite\", \"encryption\": \"TLS-1.3\"}",
            response = "{\"roomCode\": \"SYN-SIP-PRIV\", \"wsRelayNode\": \"UK-Core-Room1\"}",
            traces = listOf(
                "[SIP RELAY] Handshake resolved on port 5060.",
                "[Redis] Created meeting active ticket token."
            )
        )
    }

    fun stopAndSummarizeMeeting() {
        if (!_isCallActive.value) return
        _isCallActive.value = false
        _isMeetingSummarizing.value = true

        val combinedTranscript = transcriptionLogs.joinToString("\n")

        viewModelScope.launch {
            val result = repository.summarizeMeetingTranscription(combinedTranscript)
            _aiSummaryText.value = result.first
            _aiActionItemsText.value = result.second
            _isMeetingSummarizing.value = false

            repository.addApiTrace(
                service = "MeetingService",
                method = "POST",
                endpoint = "/meeting/recording",
                payload = "{\"durationSec\": 120, \"transcriptLines\": ${transcriptionLogs.size}}",
                response = "{\"status\": \"SAVED\", \"summaryLength\": ${result.first.length}}",
                traces = listOf("[Elasticsearch] Transcripts loaded under global indices.")
            )
        }
    }

    fun addMockTranscriptLine(line: String) {
        transcriptionLogs.add(line)
    }

    // AI Copilot Actions
    fun askCopilot(userText: String) {
        if (userText.isBlank()) return
        aiChatMessages.add(ChatMessage(sender = _currentUser.value, text = userText, isUser = true))
        _isAiTyping.value = true

        // Tracing API Trigger
        repository.addApiTrace(
            service = "AIIntelligenceService",
            method = "POST",
            endpoint = "/ai/assistant",
            payload = "{\"prompt\": \"$userText\"}",
            response = "{\"status\": \"QUEUED\"}",
            traces = listOf("[Kafka] Published prompt token queue matching 'ai.cluster.tasks'")
        )

        viewModelScope.launch {
            val response = repository.askGeminiAssistant(userText)
            aiChatMessages.add(ChatMessage(sender = "Synapse Co-Pilot (AI)", text = response, isUser = false))
            _isAiTyping.value = false
        }
    }

    fun clearApiTraces() {
        // Clear logic (represented in repo)
        repository.addApiTrace(
            service = "SecurityComplianceService",
            method = "DELETE",
            endpoint = "/analytics/traces/flush",
            payload = "{}",
            response = "{\"success\": true}",
            traces = listOf("[Elasticsearch] Flushed temporary sandbox logger traces. Immutable production records are preserved.")
        )
    }
}
