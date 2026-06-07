package com.example.ui.components

import androidx.compose.animation.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.*
import com.example.ui.SynapseTab
import com.example.ui.WorkspaceViewModel
import com.example.ui.theme.*
import kotlinx.coroutines.launch
import kotlinx.coroutines.delay
import kotlin.math.sin

// ==========================================
// CENTRAL NAVIGATION COLLABORATION DRAWER & APP SHELL
// ==========================================

@Composable
fun SynapseAppShell(viewModel: WorkspaceViewModel) {
    val selectedTab by viewModel.selectedTab.collectAsState()
    val activeUser by viewModel.currentUser.collectAsState()
    val activeRole by viewModel.currentRole.collectAsState()
    val channelsList by viewModel.channels.collectAsState()
    val selectedChannelId by viewModel.currentChannelId.collectAsState()
    val presences by viewModel.usersPresence.collectAsState()

    var showProfileDropdown by remember { mutableStateOf(false) }

    Row(modifier = Modifier.fillMaxSize().background(SlateBack)) {
        // Left Column: Slack-Style System Sidebar Workspace Navigation
        Column(
            modifier = Modifier
                .width(260.dp)
                .fillMaxHeight()
                .background(ElegantSidebar)
                .drawBehind { drawLine(color = BorderColor, start = Offset(size.width, 0f), end = Offset(size.width, size.height), strokeWidth = 1.dp.toPx()) }
        ) {
            // Workspace Identity Header
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(Brush.radialGradient(listOf(IndigoPrimary, CyanAccent))),
                    contentAlignment = Alignment.Center
                ) {
                    Text("SY", color = ElegantTextOnPurple, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                }
                Spacer(modifier = Modifier.width(10.dp))
                Column {
                    Text(
                        text = "SYNAPSE HQ",
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp,
                        letterSpacing = 1.sp
                    )
                    Text(
                        text = "Cloud Pod Node: EMEA-4",
                        color = CyanAccent,
                        fontSize = 10.sp,
                        fontFamily = FontFamily.Monospace
                    )
                }
            }

            HorizontalDivider(color = BorderColor)

            // User Space / Role Capsule Selector
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(12.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(SlateSurf)
                    .clickable { showProfileDropdown = !showProfileDropdown }
                    .padding(10.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(32.dp)
                            .clip(CircleShape)
                            .background(BorderColor),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = activeUser.first().toString(),
                            color = IndigoPrimary,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = activeUser,
                            color = Color.White,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(6.dp)
                                    .clip(CircleShape)
                                    .background(EmeraldSuccess)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "Role: $activeRole",
                                color = TextSecondary,
                                fontSize = 10.sp
                            )
                        }
                    }
                    Icon(
                        imageVector = Icons.Default.ArrowDropDown,
                        contentDescription = "Dropdown user swap",
                        tint = TextSecondary
                    )
                }

                DropdownMenu(
                    expanded = showProfileDropdown,
                    onDismissRequest = { showProfileDropdown = false },
                    modifier = Modifier.background(SlateSurf).border(1.dp, BorderColor)
                ) {
                    viewModel.repository.activeUsers.forEach { user ->
                        DropdownMenuItem(
                            text = { Text(user, color = Color.White) },
                            onClick = {
                                viewModel.changeUserProfile(user)
                                showProfileDropdown = false
                            }
                        )
                    }
                }
            }

            // Core Platform Tabs List
            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 8.dp)
            ) {
                Text(
                    "CHANNELS & WORKSPACE",
                    color = TextSecondary,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(8.dp)
                )

                NavItem(
                    label = "Messaging Channels",
                    icon = Icons.Default.Chat,
                    isSelected = selectedTab == SynapseTab.MESSAGING,
                    tag = "nav_messaging",
                    onClick = { viewModel.selectTab(SynapseTab.MESSAGING) }
                )

                // Sub channels section if MESSAGING is active
                AnimatedVisibility(visible = true) {
                    Column(modifier = Modifier.padding(start = 12.dp, bottom = 8.dp)) {
                        channelsList.forEach { chan ->
                            val isChanSelected = selectedChannelId == chan.id && selectedTab == SynapseTab.MESSAGING
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(if (isChanSelected) BorderColor.copy(alpha = 0.5f) else Color.Transparent)
                                    .clickable {
                                        viewModel.selectTab(SynapseTab.MESSAGING)
                                        viewModel.selectChannel(chan.id)
                                    }
                                    .padding(vertical = 6.dp, horizontal = 12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = if (chan.isPrivate) "🔒" else "＃",
                                    color = if (isChanSelected) CyanAccent else TextSecondaryDark,
                                    fontSize = 14.sp
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = chan.name.replace("📢 ", "").replace("💻 ", "").replace("📈 ", "").replace("🤝 ", "").replace("🔥 ", ""),
                                    color = if (isChanSelected) Color.White else TextSecondary,
                                    fontSize = 13.sp,
                                    fontWeight = if (isChanSelected) FontWeight.Bold else FontWeight.Normal,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }

                Text(
                    "INTEGRATED PLATFORM",
                    color = TextSecondary,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(start = 8.dp, bottom = 4.dp, top = 8.dp)
                )

                NavItem(
                    label = "Notion Wiki Doc Hub",
                    icon = Icons.Default.Book,
                    isSelected = selectedTab == SynapseTab.KNOWLEDGE,
                    tag = "nav_wiki",
                    onClick = { viewModel.selectTab(SynapseTab.KNOWLEDGE) }
                )

                NavItem(
                    label = "Jira Kanban Board",
                    icon = Icons.Default.GridView,
                    isSelected = selectedTab == SynapseTab.KANBAN,
                    tag = "nav_kanban",
                    onClick = { viewModel.selectTab(SynapseTab.KANBAN) }
                )

                NavItem(
                    label = "Automation Builder",
                    icon = Icons.Default.AccountTree,
                    isSelected = selectedTab == SynapseTab.WORKFLOW_BUILDER,
                    tag = "nav_workflow",
                    onClick = { viewModel.selectTab(SynapseTab.WORKFLOW_BUILDER) }
                )

                NavItem(
                    label = "Voice & Transcription",
                    icon = Icons.Default.Call,
                    isSelected = selectedTab == SynapseTab.MEETINGS,
                    tag = "nav_voice",
                    onClick = { viewModel.selectTab(SynapseTab.MEETINGS) }
                )

                NavItem(
                    label = "AI Copilot Workspace",
                    icon = Icons.Default.Psychology,
                    isSelected = selectedTab == SynapseTab.AI_COPILOT,
                    tag = "nav_copilot",
                    onClick = { viewModel.selectTab(SynapseTab.AI_COPILOT) }
                )

                Text(
                    "SYSTEM ADMIN (API)",
                    color = TextSecondary,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(start = 8.dp, bottom = 4.dp, top = 8.dp)
                )

                NavItem(
                    label = "API Trace Terminal",
                    icon = Icons.Default.Code,
                    isSelected = selectedTab == SynapseTab.API_EXPLORER,
                    tag = "nav_api",
                    onClick = { viewModel.selectTab(SynapseTab.API_EXPLORER) }
                )

                NavItem(
                    label = "Security Compliance",
                    icon = Icons.Default.Security,
                    isSelected = selectedTab == SynapseTab.COMPLIANCE_KPI,
                    tag = "nav_security",
                    onClick = { viewModel.selectTab(SynapseTab.COMPLIANCE_KPI) }
                )
            }

            // Compliance Badge bottom
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(ElegantSidebar)
                    .padding(12.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(8.dp)
                            .clip(CircleShape)
                            .background(EmeraldSuccess)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "SOC-2 CERTIFIED (AUDIT READY)",
                        color = TextSecondary,
                        fontSize = 9.sp,
                        fontFamily = FontFamily.Monospace,
                        letterSpacing = 0.5.sp
                    )
                }
            }
        }

        // Right Column: Tab Viewport Contents Screen Panel
        Column(modifier = Modifier.weight(1f).fillMaxHeight()) {
            // Header panel showing active screen context info etc.
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(64.dp)
                    .background(SlateBack)
                    .drawBehind { drawLine(color = BorderColor, start = Offset(0f, size.height), end = Offset(size.width, size.height), strokeWidth = 1.dp.toPx()) }
                    .padding(horizontal = 16.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxSize(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        val headerText = when (selectedTab) {
                            SynapseTab.MESSAGING -> "MESSAGING OPERATIONAL HUB"
                            SynapseTab.KNOWLEDGE -> "ENTERPRISE KNOWLEDGE HUB (WIKI)"
                            SynapseTab.KANBAN -> "SAAS TASK & SPRINT BOARD (KANBAN)"
                            SynapseTab.WORKFLOW_BUILDER -> "TRIGGER-ACTION AUTOMATION PLATFORM"
                            SynapseTab.MEETINGS -> "VOICE HUB & AI SUMMARY SUITE"
                            SynapseTab.API_EXPLORER -> "SAAS CENTRAL API SANDBOX TERMINAL"
                            SynapseTab.AI_COPILOT -> "SYNAPSE AI WORKPLACE CO-PILOT"
                            SynapseTab.COMPLIANCE_KPI -> "SECURITY & COMPLIANCE HUD"
                        }
                        Text(
                            text = headerText,
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp,
                            letterSpacing = 0.5.sp
                        )
                    }

                    // Network indicator status tags
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Card(
                            colors = CardDefaults.cardColors(containerColor = SlateSurf),
                            border = BorderStroke(1.dp, BorderColor)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(6.dp)
                                        .clip(CircleShape)
                                        .background(CyanAccent)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    "Ktor Broker pools: UP",
                                    color = CyanAccent,
                                    fontSize = 11.sp,
                                    fontFamily = FontFamily.Monospace
                                )
                            }
                        }
                    }
                }
            }

            // Central content section
            Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
                when (selectedTab) {
                    SynapseTab.MESSAGING -> MessagingHubView(viewModel)
                    SynapseTab.KNOWLEDGE -> KnowledgeHubView(viewModel)
                    SynapseTab.KANBAN -> KanbanBoardView(viewModel)
                    SynapseTab.WORKFLOW_BUILDER -> WorkflowBuilderView(viewModel)
                    SynapseTab.MEETINGS -> VoiceMeetingHubView(viewModel)
                    SynapseTab.API_EXPLORER -> ApiPlatformView(viewModel)
                    SynapseTab.AI_COPILOT -> AiCopilotView(viewModel)
                    SynapseTab.COMPLIANCE_KPI -> ComplianceDashboardView(viewModel)
                }
            }
        }
    }
}

@Composable
fun NavItem(
    label: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    isSelected: Boolean,
    tag: String,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .testTag(tag)
            .padding(vertical = 2.dp)
            .clip(RoundedCornerShape(8.dp))
            .background(if (isSelected) SlateSurf else Color.Transparent)
            .clickable { onClick() }
            .padding(10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = if (isSelected) IndigoPrimary else TextSecondary,
            modifier = Modifier.size(18.dp)
        )
        Spacer(modifier = Modifier.width(10.dp))
        Text(
            text = label,
            color = if (isSelected) Color.White else TextSecondary,
            fontSize = 13.sp,
            fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal
        )
    }
}

// ==========================================
// 1. MESSAGING MODULE VIEW
// ==========================================

@Composable
fun MessagingHubView(viewModel: WorkspaceViewModel) {
    val messages by viewModel.currentMessages.collectAsState()
    val channels by viewModel.channels.collectAsState()
    val currentChannelId by viewModel.currentChannelId.collectAsState()
    val typingMap by viewModel.typingIndicator.collectAsState()

    val currentChannel = channels.find { it.id == currentChannelId } ?: Channel("", "General", "General discussion", false, "public")

    var messageText by remember { mutableStateOf("") }

    Column(modifier = Modifier.fillMaxSize().background(SlateBack)) {
        // Channel Meta Top details
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(SlateSurf)
                .drawBehind { drawLine(color = BorderColor, start = Offset(0f, size.height), end = Offset(size.width, size.height), strokeWidth = 1.dp.toPx()) }
                .padding(12.dp)
        ) {
            Column {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        currentChannel.name,
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(4.dp))
                            .background(BorderColor)
                            .padding(horizontal = 6.dp, vertical = 2.dp)
                    ) {
                        Text(
                            currentChannel.type.uppercase(),
                            color = TextSecondary,
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
                Text(
                    currentChannel.description,
                    color = TextSecondary,
                    fontSize = 12.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }

        // Messages list
        Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
            if (messages.isEmpty()) {
                Column(
                    modifier = Modifier.fillMaxSize(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.ChatBubbleOutline,
                        contentDescription = "Empty Channel",
                        tint = TextSecondary,
                        modifier = Modifier.size(48.dp)
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("No messages in this workspace yet.", color = TextSecondaryDark, fontSize = 13.sp)
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize().padding(horizontal = 14.dp, vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(messages) { msg ->
                        Row(modifier = Modifier.fillMaxWidth()) {
                            // Avatar Letter Circle
                            Box(
                                modifier = Modifier
                                    .size(38.dp)
                                    .clip(CircleShape)
                                    .background(
                                        Brush.linearGradient(
                                            colors = when (msg.senderRole) {
                                                "Engineer" -> listOf(Color(0xFF6366F1), Color(0xFF4F46E5))
                                                "IT Admin" -> listOf(Color(0xFFEF4444), Color(0xFFDC2626))
                                                "Manager" -> listOf(Color(0xFFF59E0B), Color(0xFFD97706))
                                                "AI Assistant" -> listOf(Color(0xFF06B6D4), Color(0xFF0891B2))
                                                else -> listOf(Color(0xFF94A3B8), Color(0xFF64748B))
                                            }
                                        )
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    msg.senderName.first().toString(),
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 15.sp
                                )
                            }
                            Spacer(modifier = Modifier.width(10.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(
                                        msg.senderName,
                                        color = Color.White,
                                        fontWeight = FontWeight.SemiBold,
                                        fontSize = 13.sp
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    // Custom user role capsule badge
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(4.dp))
                                            .background(
                                                when (msg.senderRole) {
                                                    "Engineer" -> Color(0xFF1E1B4B)
                                                    "IT Admin" -> Color(0xFF451A03)
                                                    "Manager" -> Color(0xFF422006)
                                                    "AI Assistant" -> Color(0xFF083344)
                                                    else -> Color(0xFF1F2937)
                                                }
                                            )
                                            .padding(horizontal = 6.dp, vertical = 1.dp)
                                    ) {
                                        Text(
                                            msg.senderRole.uppercase(),
                                            color = when (msg.senderRole) {
                                                "Engineer" -> Color(0xFF818CF8)
                                                "IT Admin" -> Color(0xFFFCA5A5)
                                                "Manager" -> Color(0xFFFCD34D)
                                                "AI Assistant" -> Color(0xFF67E8F9)
                                                else -> Color(0xFFD1D5DB)
                                            },
                                            fontSize = 9.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = android.text.format.DateFormat.format("hh:mm a", msg.timestamp).toString(),
                                        color = TextSecondary,
                                        fontSize = 10.sp
                                    )
                                }
                                Spacer(modifier = Modifier.height(3.dp))
                                Text(
                                    msg.content,
                                    color = TextPrimary,
                                    fontSize = 13.sp,
                                    lineHeight = 18.sp
                                )

                                // Emoji reactions view block
                                if (msg.reactions.isNotBlank()) {
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                        msg.reactions.split(",").forEach { react ->
                                            val split = react.split(":")
                                            if (split.size == 2) {
                                                val emoji = split[0]
                                                val count = split[1].toInt()
                                                Box(
                                                    modifier = Modifier
                                                        .clip(RoundedCornerShape(6.dp))
                                                        .background(BorderColor)
                                                        .border(1.dp, BorderColor, RoundedCornerShape(6.dp))
                                                        .padding(horizontal = 6.dp, vertical = 2.dp)
                                                ) {
                                                    Text("$emoji $count", color = CyanAccent, fontSize = 10.sp)
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // Live typing coworker indicators
        val typingUsersInChan = typingMap.filter { it.key == currentChannelId }.values
        if (typingUsersInChan.isNotEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 4.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    CircularProgressIndicator(modifier = Modifier.size(10.dp), strokeWidth = 1.5.dp, color = CyanAccent)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        "${typingUsersInChan.joinToString()} is writing tech specs...",
                        color = CyanAccent,
                        fontSize = 11.sp,
                        fontStyle = androidx.compose.ui.text.font.FontStyle.Italic
                    )
                }
            }
        }

        // Input bottom bar panel
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(SlateSurf)
                .drawBehind { drawLine(color = BorderColor, start = Offset(0f, 0f), end = Offset(size.width, 0f), strokeWidth = 1.dp.toPx()) }
                .padding(12.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                TextField(
                    value = messageText,
                    onValueChange = { messageText = it },
                    placeholder = { Text("Compile messages inside #${currentChannel.name}...", color = TextSecondary, fontSize = 13.sp) },
                    modifier = Modifier.weight(1f).testTag("message_input_field"),
                    shape = RoundedCornerShape(8.dp),
                    colors = TextFieldDefaults.colors(
                        focusedContainerColor = SlateBack,
                        unfocusedContainerColor = SlateBack,
                        focusedIndicatorColor = Color.Transparent,
                        unfocusedIndicatorColor = Color.Transparent,
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White
                    ),
                    trailingIcon = {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            IconButton(
                                onClick = {
                                    // Simulated Auto AI Grammar assist
                                    if (messageText.isNotBlank()) {
                                        viewModel.askCopilot("Polish and format this sentence beautifully for corporate enterprise comms: '$messageText'")
                                        viewModel.selectTab(SynapseTab.AI_COPILOT)
                                    }
                                }
                            ) {
                                Icon(Icons.Default.Psychology, contentDescription = "AI Assistant Help", tint = CyanAccent)
                            }
                        }
                    }
                )
                Spacer(modifier = Modifier.width(10.dp))
                IconButton(
                    onClick = {
                        if (messageText.isNotBlank()) {
                            viewModel.sendMessage(messageText)
                            messageText = ""
                        }
                    },
                    modifier = Modifier
                        .testTag("submit_message_button")
                        .size(44.dp)
                        .clip(CircleShape)
                        .background(IndigoPrimary),
                    colors = IconButtonDefaults.iconButtonColors(contentColor = ElegantTextOnPurple)
                ) {
                    Icon(imageVector = Icons.Default.Send, contentDescription = "Publish message")
                }
            }
        }
    }
}

// ==========================================
// 2. KNOWLEDGE HUB MODULE VIEW (WIKI)
// ==========================================

@Composable
fun KnowledgeHubView(viewModel: WorkspaceViewModel) {
    val documents by viewModel.wikiDocs.collectAsState()
    val selectedDocId by viewModel.selectedDocId.collectAsState()

    var showDraftForm by remember { mutableStateOf(false) }
    var inputDocTitle by remember { mutableStateOf("") }
    var inputDocBody by remember { mutableStateOf("") }

    val activeSelectedDoc = documents.find { it.id == selectedDocId }

    Row(modifier = Modifier.fillMaxSize().background(Color(0xFF0B0F19))) {
        // Left Column SOP Index list
        Column(
            modifier = Modifier
                .width(280.dp)
                .fillMaxHeight()
                .drawBehind { drawLine(color = Color(0xFF1E293B), start = Offset(size.width, 0f), end = Offset(size.width, size.height), strokeWidth = 1.dp.toPx()) }
                .padding(12.dp)
        ) {
            Button(
                onClick = { showDraftForm = true; viewModel.selectDocument(null) },
                modifier = Modifier.fillMaxWidth().testTag("add_doc_sop_button"),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF6366F1))
            ) {
                Icon(Icons.Default.Add, contentDescription = "DRAFT")
                Spacer(modifier = Modifier.width(6.dp))
                Text("Draft SOP Blueprint", fontSize = 12.sp)
            }

            Spacer(modifier = Modifier.height(14.dp))
            Text("NOTION SCHEMAS", color = Color(0xFF64748B), fontSize = 11.sp, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(8.dp))

            LazyColumn(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                items(documents) { doc ->
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { viewModel.selectDocument(doc.id); showDraftForm = false },
                        colors = CardDefaults.cardColors(
                            containerColor = if (selectedDocId == doc.id) Color(0xFF1E293B) else Color(0xFF141F32)
                        ),
                        border = BorderStroke(1.dp, if (selectedDocId == doc.id) Color(0xFF6366F1) else Color(0xFF1E293B))
                    ) {
                        Column(modifier = Modifier.padding(10.dp)) {
                            Text(
                                doc.title,
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text("Rev: v${doc.version}", color = Color(0xFF06B6D4), fontSize = 9.sp, fontFamily = FontFamily.Monospace)
                                Text("By: ${doc.updatedBy.take(8)}", color = Color(0xFF94A3B8), fontSize = 9.sp)
                            }
                        }
                    }
                }
            }
        }

        // Right Content View/Form
        Column(modifier = Modifier.weight(1f).fillMaxHeight().padding(16.dp)) {
            if (showDraftForm) {
                // Creation Form View
                Text("DRAFT NEXT-GEN COLLABORATION bluePrint SOP", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                Spacer(modifier = Modifier.height(14.dp))

                TextField(
                    value = inputDocTitle,
                    onValueChange = { inputDocTitle = it },
                    placeholder = { Text("Enter Document Title (e.g. SOP-110 Infrastructure Spec)", color = Color(0xFF64748B)) },
                    modifier = Modifier.fillMaxWidth(),
                    colors = TextFieldDefaults.colors(focusedTextColor = Color.White, unfocusedTextColor = Color.White, focusedContainerColor = Color(0xFF141F32), unfocusedContainerColor = Color(0xFF141F32))
                )
                Spacer(modifier = Modifier.height(10.dp))

                TextField(
                    value = inputDocBody,
                    onValueChange = { inputDocBody = it },
                    placeholder = { Text("Draft documentation using Markdown details...", color = Color(0xFF64748B)) },
                    modifier = Modifier.fillMaxWidth().weight(1f),
                    colors = TextFieldDefaults.colors(focusedTextColor = Color.White, unfocusedTextColor = Color.White, focusedContainerColor = Color(0xFF141F32), unfocusedContainerColor = Color(0xFF141F32))
                )

                Spacer(modifier = Modifier.height(12.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(
                        onClick = {
                            viewModel.createWikiDocument(inputDocTitle, inputDocBody)
                            inputDocTitle = ""
                            inputDocBody = ""
                            showDraftForm = false
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF10B981))
                    ) {
                        Text("Publish SOP Document")
                    }
                    OutlinedButton(onClick = { showDraftForm = false }) {
                        Text("Cancel", color = Color.White)
                    }
                }

            } else if (activeSelectedDoc != null) {
                // Viewer Block
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(activeSelectedDoc.title, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .background(Color(0xFF111827))
                            .border(1.dp, Color(0xFF1E293B), RoundedCornerShape(6.dp))
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        Text("Active Version: v${activeSelectedDoc.version}", color = Color(0xFF10B981), fontSize = 10.sp, fontFamily = FontFamily.Monospace)
                    }
                }

                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Revised: ${android.text.format.DateFormat.format("yyyy-MM-dd hh:mm a", activeSelectedDoc.updatedAt)} by ${activeSelectedDoc.updatedBy}",
                    color = Color(0xFF64748B),
                    fontSize = 11.sp
                )
                Spacer(modifier = Modifier.height(12.dp))
                Divider(color = Color(0xFF1E293B))
                Spacer(modifier = Modifier.height(12.dp))

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState())
                        .background(Color(0xFF0F172A))
                        .padding(14.dp)
                ) {
                    Text(
                        text = activeSelectedDoc.content,
                        color = Color(0xFFCBD5E1),
                        fontSize = 13.sp,
                        lineHeight = 22.sp
                    )
                }

            } else {
                Column(
                    modifier = Modifier.fillMaxSize(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Icon(Icons.Default.Book, contentDescription = "Notion Book", modifier = Modifier.size(64.dp), tint = Color(0xFF334155))
                    Spacer(modifier = Modifier.height(10.dp))
                    Text("Select a SOP Schema Document on the left menu.", color = Color(0xFF64748B), fontSize = 13.sp)
                }
            }
        }
    }
}

// ==========================================
// 3. JIRA KANBAN BOARD MODULE VIEW
// ==========================================

@Composable
fun KanbanBoardView(viewModel: WorkspaceViewModel) {
    val taskList by viewModel.tasks.collectAsState()

    var showCreateForm by remember { mutableStateOf(false) }
    var inputTaskTitle by remember { mutableStateOf("") }
    var inputTaskDesc by remember { mutableStateOf("") }
    var inputTaskStatus by remember { mutableStateOf("Backlog") }
    var inputTaskAssignee by remember { mutableStateOf("Alice (Engineer)") }
    var inputTaskPriority by remember { mutableStateOf("High") }

    val statusLanes = listOf("Backlog", "In Progress", "Review", "Done")

    Column(modifier = Modifier.fillMaxSize().padding(14.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.Assignment, contentDescription = "Sprint Sprint", tint = Color(0xFF6366F1))
                Spacer(modifier = Modifier.width(8.dp))
                Text("Sprint Core Active Tasks: Jira Model", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 16.sp)
            }
            Button(
                onClick = { showCreateForm = true },
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF6366F1)),
                modifier = Modifier.testTag("jira_create_task_button")
            ) {
                Icon(Icons.Default.Add, "Task Add")
                Spacer(modifier = Modifier.width(6.dp))
                Text("Create Task Item", fontSize = 12.sp)
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        if (showCreateForm) {
            // Task Form Dialog replacement overlay
            Card(
                modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFF141F32)),
                border = BorderStroke(1.dp, Color(0xFF1E293B))
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Text("CREATE NEW SPRINT TICKET", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    Spacer(modifier = Modifier.height(10.dp))

                    TextField(
                        value = inputTaskTitle,
                        onValueChange = { inputTaskTitle = it },
                        placeholder = { Text("Task Summary title (e.g. Secure client keystore storage)", color = Color(0xFF64748B)) },
                        modifier = Modifier.fillMaxWidth(),
                        colors = TextFieldDefaults.colors(focusedTextColor = Color.White, unfocusedTextColor = Color.White, focusedContainerColor = Color(0xFF0B0F19), unfocusedContainerColor = Color(0xFF0B0F19))
                    )
                    Spacer(modifier = Modifier.height(8.dp))

                    TextField(
                        value = inputTaskDesc,
                        onValueChange = { inputTaskDesc = it },
                        placeholder = { Text("Sprint ticket detailed specifications...", color = Color(0xFF64748B)) },
                        modifier = Modifier.fillMaxWidth(),
                        colors = TextFieldDefaults.colors(focusedTextColor = Color.White, unfocusedTextColor = Color.White, focusedContainerColor = Color(0xFF0B0F19), unfocusedContainerColor = Color(0xFF0B0F19))
                    )
                    Spacer(modifier = Modifier.height(8.dp))

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        DropdownSelectorSimple(
                            label = "Status",
                            currentValue = inputTaskStatus,
                            options = statusLanes,
                            onValueChange = { inputTaskStatus = it }
                        )

                        DropdownSelectorSimple(
                            label = "Assignee",
                            currentValue = inputTaskAssignee,
                            options = viewModel.repository.activeUsers,
                            onValueChange = { inputTaskAssignee = it }
                        )

                        DropdownSelectorSimple(
                            label = "Priority",
                            currentValue = inputTaskPriority,
                            options = listOf("Low", "Medium", "High", "Critical"),
                            onValueChange = { inputTaskPriority = it }
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))
                    Row {
                        Button(
                            onClick = {
                                if (inputTaskTitle.isNotBlank()) {
                                    viewModel.createTask(
                                        inputTaskTitle,
                                        inputTaskDesc,
                                        inputTaskStatus,
                                        inputTaskAssignee,
                                        inputTaskPriority,
                                        "2026-06-25"
                                    )
                                    inputTaskTitle = ""
                                    inputTaskDesc = ""
                                    showCreateForm = false
                                }
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF10B981))
                        ) {
                            Text("Provision Task")
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        OutlinedButton(onClick = { showCreateForm = false }) {
                            Text("Dismiss", color = Color.White)
                        }
                    }
                }
            }
        }

        // Kanban Rows columns
        Row(
            modifier = Modifier.weight(1f).fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            statusLanes.forEach { statusLabel ->
                val laneTasks = taskList.filter { it.status == statusLabel }
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .clip(RoundedCornerShape(10.dp))
                        .background(Color(0xFF0D1424))
                        .padding(8.dp)
                ) {
                    // Header Column status labels
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(4.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = statusLabel.uppercase(),
                            color = when(statusLabel) {
                                "Backlog" -> Color(0xFF94A3B8)
                                "In Progress" -> Color(0xFF6366F1)
                                "Review" -> Color(0xFFF59E0B)
                                else -> Color(0xFF10B981)
                            },
                            fontWeight = FontWeight.Bold,
                            fontSize = 11.sp,
                            letterSpacing = 0.5.sp
                        )

                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(10.dp))
                                .background(Color(0xFF1E293B))
                                .padding(horizontal = 6.dp, vertical = 2.dp)
                        ) {
                            Text(laneTasks.size.toString(), color = Color.White, fontSize = 9.sp, fontFamily = FontFamily.Monospace)
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    LazyColumn(
                        modifier = Modifier.weight(1f).fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(laneTasks) { task ->
                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("task_item_${task.id}"),
                                colors = CardDefaults.cardColors(containerColor = Color(0xFF141F32)),
                                border = BorderStroke(1.dp, Color(0xFF1E293B))
                            ) {
                                Column(modifier = Modifier.padding(10.dp)) {
                                    // Highlighting Priority accent bars
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(3.dp)
                                            .clip(RoundedCornerShape(1.dp))
                                            .background(
                                                when (task.priority) {
                                                    "Critical" -> Color(0xFFEF4444)
                                                    "High" -> Color(0xFFF59E0B)
                                                    "Medium" -> Color(0xFF6366F1)
                                                    else -> Color(0xFF64748B)
                                                }
                                            )
                                    )
                                    Spacer(modifier = Modifier.height(6.dp))

                                    Text(
                                        task.title,
                                        color = Color.White,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 12.sp,
                                        lineHeight = 16.sp
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        task.description,
                                        color = Color(0xFF94A3B8),
                                        fontSize = 11.sp,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Spacer(modifier = Modifier.height(10.dp))

                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(Icons.Default.Person, "Owner", tint = Color(0xFF475569), modifier = Modifier.size(11.dp))
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text(
                                            task.assignee,
                                            color = Color(0xFF64748B),
                                            fontSize = 9.sp,
                                            fontWeight = FontWeight.SemiBold
                                        )
                                    }

                                    Spacer(modifier = Modifier.height(8.dp))

                                    Divider(color = Color(0xFF1E293B))

                                    Spacer(modifier = Modifier.height(6.dp))

                                    // Movements Arrow buttons (Shift tasks across columns)
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            task.priority.uppercase(),
                                            color = when(task.priority){
                                                "Critical" -> Color(0xFFEF4444)
                                                "High" -> Color(0xFFF59E0B)
                                                else -> Color(0xFF38BDF8)
                                            },
                                            fontSize = 8.sp,
                                            fontWeight = FontWeight.Bold,
                                            fontFamily = FontFamily.Monospace
                                        )

                                        Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                                            // Left Move button
                                            val currentIdx = statusLanes.indexOf(statusLabel)
                                            IconButton(
                                                onClick = {
                                                    if (currentIdx > 0) {
                                                        viewModel.updateTaskStatus(task.id, statusLanes[currentIdx - 1])
                                                    }
                                                },
                                                enabled = currentIdx > 0,
                                                modifier = Modifier.size(22.dp)
                                            ) {
                                                Icon(
                                                    Icons.Default.ArrowBack,
                                                    contentDescription = "Shift column left",
                                                    modifier = Modifier.size(12.dp),
                                                    tint = if (currentIdx > 0) Color.White else Color(0xFF475569)
                                                )
                                            }

                                            // Right move button
                                            IconButton(
                                                onClick = {
                                                    if (currentIdx < statusLanes.size - 1) {
                                                        viewModel.updateTaskStatus(task.id, statusLanes[currentIdx + 1])
                                                    }
                                                },
                                                enabled = currentIdx < statusLanes.size - 1,
                                                modifier = Modifier.size(22.dp)
                                            ) {
                                                Icon(
                                                    Icons.Default.ArrowForward,
                                                    contentDescription = "Shift column right",
                                                    modifier = Modifier.size(12.dp),
                                                    tint = if (currentIdx < statusLanes.size - 1) Color.White else Color(0xFF475569)
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun DropdownSelectorSimple(
    label: String,
    currentValue: String,
    options: List<String>,
    onValueChange: (String) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }

    Box {
        OutlinedButton(
            onClick = { expanded = true },
            modifier = Modifier.padding(2.dp)
        ) {
            Text("$label: $currentValue", color = Color.White, fontSize = 11.sp)
        }
        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false },
            modifier = Modifier.background(Color(0xFF141F32))
        ) {
            options.forEach { opt ->
                DropdownMenuItem(
                    text = { Text(opt, color = Color.White, fontSize = 11.sp) },
                    onClick = { onValueChange(opt); expanded = false }
                )
            }
        }
    }
}

// ==========================================
// 4. AUTOMATION CANVAS ENGINE MODULE VIEW
// ==========================================

@Composable
fun WorkflowBuilderView(viewModel: WorkspaceViewModel) {
    val workflows by viewModel.workflows.collectAsState()
    val coroutineScope = rememberCoroutineScope()

    var inputWfName by remember { mutableStateOf("") }
    var inputTrigger by remember { mutableStateOf("employee_joined") }
    var inputAction by remember { mutableStateOf("notify_channel") }
    var inputTarget by remember { mutableStateOf("announcements") }

    Column(modifier = Modifier.fillMaxSize().padding(14.dp).verticalScroll(rememberScrollState())) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Default.AccountTree, contentDescription = "Topology Nodes", tint = Color(0xFF06B6D4))
            Spacer(modifier = Modifier.width(8.dp))
            Text("Decentralized Automation Node Creator (Flow Graph)", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 16.sp)
        }
        Spacer(modifier = Modifier.height(14.dp))

        // Create flow card form
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = Color(0xFF141F32)),
            border = BorderStroke(1.dp, Color(0xFF1E293B))
        ) {
            Column(modifier = Modifier.padding(14.dp)) {
                Text("ADD CUSTOM WEBHOOK FLOW TRIGGER NODE", color = Color(0xFF06B6D4), fontWeight = FontWeight.Bold, fontSize = 11.sp, letterSpacing = 0.5.sp)
                Spacer(modifier = Modifier.height(10.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TextField(
                        value = inputWfName,
                        onValueChange = { inputWfName = it },
                        placeholder = { Text("Flow descriptor (e.g. Finance Triumph Router)", color = Color(0xFF64748B), fontSize = 12.sp) },
                        modifier = Modifier.weight(1.5f),
                        colors = TextFieldDefaults.colors(focusedTextColor = Color.White, unfocusedTextColor = Color.White, focusedContainerColor = Color(0xFF0B0F19), unfocusedContainerColor = Color(0xFF0B0F19))
                    )

                    DropdownSelectorSimple(
                        label = "Trigger",
                        currentValue = inputTrigger,
                        options = listOf("employee_joined", "deal_closed", "ticket_created"),
                        onValueChange = { inputTrigger = it }
                    )

                    DropdownSelectorSimple(
                        label = "Action",
                        currentValue = inputAction,
                        options = listOf("notify_channel"),
                        onValueChange = { inputAction = it }
                    )

                    DropdownSelectorSimple(
                        label = "Dest",
                        currentValue = inputTarget,
                        options = listOf("announcements", "engineering", "deals-closed"),
                        onValueChange = { inputTarget = it }
                    )

                    Button(
                        onClick = {
                            if (inputWfName.isNotBlank()) {
                                viewModel.createWorkflow(inputWfName, inputTrigger, inputAction, inputTarget)
                                inputWfName = ""
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF6366F1))
                    ) {
                        Text("Add Node", fontSize = 11.sp)
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(20.dp))
        Text("ACTIVE AUTOMATION NETWORK INSTANCES", color = Color(0xFF64748B), fontWeight = FontWeight.Bold, fontSize = 11.sp)
        Spacer(modifier = Modifier.height(10.dp))

        // Visual Layout illustrating connections Trigger -> Action Target
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            workflows.forEach { wf ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, if (wf.isActive) Color(0xFF1E293B) else Color(0xFF334155), RoundedCornerShape(8.dp)),
                    colors = CardDefaults.cardColors(containerColor = if (wf.isActive) Color(0xFF111827) else Color(0xFF0D1424))
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    modifier = Modifier
                                        .size(8.dp)
                                        .clip(CircleShape)
                                        .background(if (wf.isActive) Color(0xFF10B981) else Color(0xFFEF4444))
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(wf.name, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                            }

                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = "System active",
                                    color = Color(0xFF94A3B8),
                                    fontSize = 11.sp,
                                    modifier = Modifier.padding(end = 4.dp)
                                )
                                Switch(
                                    checked = wf.isActive,
                                    onCheckedChange = { viewModel.toggleWorkflow(wf.id, it) }
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        // Connect Flow visually draw
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(Color(0xFF0F172A))
                                .border(BorderStroke(1.dp, Color(0xFF1E293B)), RoundedCornerShape(6.dp))
                                .padding(8.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(4.dp))
                                    .background(Color(0xFF1E1B4B))
                                    .border(1.dp, Color(0xFF6366F1), RoundedCornerShape(4.dp))
                                    .padding(horizontal = 8.dp, vertical = 4.dp)
                            ) {
                                Text("EVENT: ${wf.triggerType.uppercase()}", color = Color(0xFF818CF8), fontSize = 10.sp, fontFamily = FontFamily.Monospace)
                            }

                            Icon(
                                Icons.Default.ArrowForward,
                                "Connect Line",
                                tint = Color(0xFF06B6D4),
                                modifier = Modifier.padding(horizontal = 12.dp).size(16.dp)
                            )

                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(4.dp))
                                    .background(Color(0xFF032B30))
                                    .border(1.dp, Color(0xFF06B6D4), RoundedCornerShape(4.dp))
                                    .padding(horizontal = 8.dp, vertical = 4.dp)
                            ) {
                                Text("ACTION: ${wf.actionType.uppercase()}", color = Color(0xFF67E8F9), fontSize = 10.sp, fontFamily = FontFamily.Monospace)
                            }

                            Icon(
                                Icons.Default.ArrowForward,
                                "Connect Line",
                                tint = Color(0xFF64748B),
                                modifier = Modifier.padding(horizontal = 12.dp).size(16.dp)
                            )

                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(4.dp))
                                    .background(Color(0xFF090D16))
                                    .padding(horizontal = 8.dp, vertical = 4.dp)
                            ) {
                                Text("TARGET: #${wf.actionTarget}", color = Color.White, fontSize = 10.sp)
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Engine Trigger Executions: ${wf.runCount} Runs",
                                color = Color(0xFF06B6D4),
                                fontSize = 11.sp,
                                fontFamily = FontFamily.Monospace
                            )
                            if (wf.isActive) {
                                Button(
                                    onClick = {
                                        coroutineScope.launch {
                                            viewModel.repository.triggerWorkflowEvent(wf.triggerType)
                                        }
                                    },
                                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF22C55E)),
                                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 2.dp),
                                    modifier = Modifier.height(26.dp)
                                ) {
                                    Text("TEST TRIGGER", fontSize = 9.sp)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

// ==========================================
// 5. VOICE HUB & MEETING GENERATED AI SUMMARIES MODULE VIEW
// ==========================================

@Composable
fun VoiceMeetingHubView(viewModel: WorkspaceViewModel) {
    val isCallActive by viewModel.isCallActive.collectAsState()
    val isRunningSummary by viewModel.isMeetingSummarizing.collectAsState()
    val summaryResult by viewModel.aiSummaryText.collectAsState()
    val actionItemsResult by viewModel.aiActionItemsText.collectAsState()

    var customTransLine by remember { mutableStateOf("") }

    Column(modifier = Modifier.fillMaxSize().padding(14.dp).verticalScroll(rememberScrollState())) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Default.PhoneCallback, "SIP Node", tint = Color(0xFF10B981))
            Spacer(modifier = Modifier.width(8.dp))
            Text("Voice Hub & Soundwaves Real-Time Transcribe", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 16.sp)
        }

        Spacer(modifier = Modifier.height(14.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Left Call Controller panel
            Column(modifier = Modifier.weight(1f)) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF141F32)),
                    border = BorderStroke(1.dp, Color(0xFF1E293B)),
                ) {
                    Column(modifier = Modifier.padding(14.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            "SPRINT REVIEW SUITE SIP ROOM: C12",
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp
                        )
                        Spacer(modifier = Modifier.height(14.dp))

                        if (!isCallActive) {
                            Button(
                                onClick = { viewModel.startMeetingMock() },
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF10B981)),
                                modifier = Modifier.fillMaxWidth().height(48.dp).testTag("join_voice_lobby_button")
                            ) {
                                Icon(Icons.Default.Phone, "dial")
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("ESTABLISH SIP MEETING CONNECT")
                            }
                        } else {
                            // Active soundwave visualizer canvas simulation!
                            SoundwaveOscillator()

                            Spacer(modifier = Modifier.height(14.dp))
                            Button(
                                onClick = { viewModel.stopAndSummarizeMeeting() },
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFEF4444)),
                                modifier = Modifier.fillMaxWidth().height(48.dp).testTag("leave_voice_call_button")
                            ) {
                                Icon(Icons.Default.CallEnd, "disconnect")
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("STOP MEETING & EXTRACT MINUTES (AI)")
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Rolling Transcription view block
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF0F172A)),
                    border = BorderStroke(1.dp, Color(0xFF1E293B))
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text("LIVE SIP AUDIO CAPTURE STREAM TRANSCRIPT", color = Color(0xFF06B6D4), fontSize = 11.sp, fontFamily = FontFamily.Monospace)
                        Spacer(modifier = Modifier.height(10.dp))

                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(180.dp)
                                .background(Color(0xFF090E1A))
                                .padding(8.dp)
                        ) {
                            LazyColumn(reverseLayout = true, modifier = Modifier.fillMaxSize()) {
                                items(viewModel.transcriptionLogs.toList().reversed()) { line ->
                                    Text(line, color = Color(0xFFCBD5E1), fontSize = 11.sp, modifier = Modifier.padding(vertical = 2.dp))
                                }
                            }
                        }

                        // Add manual conversation line mock form if call is active
                        if (isCallActive) {
                            Spacer(modifier = Modifier.height(8.dp))
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                TextField(
                                    value = customTransLine,
                                    onValueChange = { customTransLine = it },
                                    placeholder = { Text("Speak custom sentence...", color = Color(0xFF64748B), fontSize = 11.sp) },
                                    modifier = Modifier.weight(1f),
                                    colors = TextFieldDefaults.colors(focusedTextColor = Color.White, unfocusedTextColor = Color.White, focusedContainerColor = Color(0xFF141F32), unfocusedContainerColor = Color(0xFF141F32))
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Button(
                                    onClick = {
                                        if (customTransLine.isNotBlank()) {
                                            viewModel.addMockTranscriptLine("[You] $customTransLine")
                                            customTransLine = ""
                                        }
                                    }
                                ) {
                                    Text("Speak", fontSize = 10.sp)
                                }
                            }
                        }
                    }
                }
            }

            // Right AI Summary block
            Column(modifier = Modifier.weight(1.2f)) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF141F32)),
                    border = BorderStroke(1.dp, Color(0xFF1E293B))
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Text("GEMINI AI MEETING SUMMARY ENGINE", color = Color(0xFF6366F1), fontWeight = FontWeight.Bold, fontSize = 12.sp)
                        Spacer(modifier = Modifier.height(10.dp))

                        if (isRunningSummary) {
                            Column(
                                modifier = Modifier.fillMaxWidth().height(260.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center
                            ) {
                                CircularProgressIndicator(color = Color(0xFF06B6D4))
                                Spacer(modifier = Modifier.height(8.dp))
                                Text("Analyzing conference files and extracting actions...", color = Color(0xFF94A3B8), fontSize = 12.sp)
                            }
                        } else if (summaryResult.isNotBlank()) {
                            Text("Brief Minutes Summary:", color = Color.White, fontWeight = FontWeight.SemiBold, fontSize = 12.sp)
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                summaryResult,
                                color = Color(0xFF94A3B8),
                                fontSize = 11.sp,
                                lineHeight = 16.sp,
                                modifier = Modifier.background(Color(0xFF0D1424)).padding(8.dp).fillMaxWidth()
                            )

                            Spacer(modifier = Modifier.height(12.dp))

                            Text("Extracted Action Assignment Items:", color = Color.White, fontWeight = FontWeight.SemiBold, fontSize = 12.sp)
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                actionItemsResult,
                                color = Color(0xFF38BDF8),
                                fontSize = 11.sp,
                                lineHeight = 16.sp,
                                modifier = Modifier.background(Color(0xFF0D1424)).padding(8.dp).fillMaxWidth()
                            )
                        } else {
                            Column(
                                modifier = Modifier.fillMaxWidth().height(260.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center
                            ) {
                                Icon(Icons.Default.Psychology, "AI", modifier = Modifier.size(52.dp), tint = Color(0xFF27272A))
                                Spacer(modifier = Modifier.height(10.dp))
                                Text("Awaiting Call complete log upload.", color = Color(0xFF475569), fontSize = 12.sp)
                            }
                        }
                    }
                }
            }
        }
    }
}

// Custom decorative Canvas soundwave wave
@Composable
fun SoundwaveOscillator() {
    var oscillationFactor by remember { mutableStateOf(0f) }

    LaunchedEffect(key1 = true) {
        while (true) {
            oscillationFactor += 0.15f
            delay(50)
        }
    }

    Canvas(
        modifier = Modifier
            .fillMaxWidth()
            .height(70.dp)
            .background(Color(0xFF090E1A))
    ) {
        val width = size.width
        val height = size.height
        val midY = height / 2f
        val points = 30
        val step = width / points

        for (i in 0 until points) {
            val progress = i.toFloat() / points
            val angle = progress * 4f * Math.PI.toFloat() + oscillationFactor
            val amp = (midY - 10f) * sin(angle)
            
            // Random vocal jitter
            val jitter = (5..15).random().toFloat()
            val finalAmp = if (i in 5..25) amp * (1f - (i - 15f)*(i - 15f)/100f) else jitter

            drawLine(
                color = if (i % 2 == 0) Color(0xFF6366F1) else Color(0xFF06B6D4),
                start = Offset(i * step, midY - finalAmp),
                end = Offset(i * step, midY + finalAmp),
                strokeWidth = 3.dp.toPx()
            )
        }
    }
}

// ==========================================
// 6. CENTRAL SAAS WEB API SANDBOX TERMINAL
// ==========================================

@Composable
fun ApiPlatformView(viewModel: WorkspaceViewModel) {
    val logs by viewModel.apiTraces.collectAsState()

    var inputCustomEndpoint by remember { mutableStateOf("/messages/send") }
    var inputCustomPayload by remember { mutableStateOf("{\"channelId\": \"engineering\", \"content\": \"Manual REST compilation token\"}") }

    Row(modifier = Modifier.fillMaxSize().padding(14.dp)) {
        // Left trigger explorer pane
        Column(
            modifier = Modifier
                .width(360.dp)
                .fillMaxHeight()
                .drawBehind { drawLine(color = Color(0xFF1E293B), start = Offset(size.width, 0f), end = Offset(size.width, size.height), strokeWidth = 1.dp.toPx()) }
                .padding(end = 14.dp)
        ) {
            Text("API ENDPOINT TEST PROV_GRID", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 13.sp)
            Spacer(modifier = Modifier.height(10.dp))

            TextField(
                value = inputCustomEndpoint,
                onValueChange = { inputCustomEndpoint = it },
                label = { Text("Route Endpoint Target", color = Color(0xFF64748B)) },
                modifier = Modifier.fillMaxWidth(),
                colors = TextFieldDefaults.colors(focusedTextColor = Color.White, unfocusedTextColor = Color.White, focusedContainerColor = Color(0xFF141F32), unfocusedContainerColor = Color(0xFF141F32))
            )
            Spacer(modifier = Modifier.height(8.dp))

            TextField(
                value = inputCustomPayload,
                onValueChange = { inputCustomPayload = it },
                label = { Text("HTTP JSON parameters payload", color = Color(0xFF64748B)) },
                modifier = Modifier.fillMaxWidth().height(140.dp),
                colors = TextFieldDefaults.colors(focusedTextColor = Color.White, unfocusedTextColor = Color.White, focusedContainerColor = Color(0xFF141F32), unfocusedContainerColor = Color(0xFF141F32))
            )
            Spacer(modifier = Modifier.height(12.dp))

            Button(
                onClick = {
                    val split = inputCustomEndpoint.split("/")
                    viewModel.repository.addApiTrace(
                        service = "GatewayProxyRoute",
                        method = "POST",
                        endpoint = inputCustomEndpoint,
                        payload = inputCustomPayload,
                        response = "{\"success\": true, \"receivedAt\": ${System.currentTimeMillis()}}",
                        traces = listOf(
                            "[API Gateway] Resolving REST method targets: '${inputCustomEndpoint}'",
                            "[PostgreSQL] Matching table query locks",
                            "[Kafka] Fired asynchronous trace update event block."
                        )
                    )
                },
                modifier = Modifier.fillMaxWidth().testTag("execute_api_test_button"),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF06B6D4))
            ) {
                Text("CURL POST NETWORK REQUEST")
            }

            Spacer(modifier = Modifier.height(20.dp))
            Text("REST SERVICES INTEGRATED PATHS", color = Color(0xFF64748B), fontWeight = FontWeight.Bold, fontSize = 11.sp)
            Spacer(modifier = Modifier.height(8.dp))

            // Renders lists of available service endpoint configurations
            LazyColumn(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                val demoRoutes = listOf(
                    "POST" to "/messages/send",
                    "GET" to "/messages/channel/{id}",
                    "POST" to "/workflow/execute",
                    "GET" to "/presence/{userId}",
                    "POST" to "/presence/update",
                    "POST" to "/meeting/create"
                )
                items(demoRoutes) { (m, r) ->
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                inputCustomEndpoint = r
                                inputCustomPayload = when (r) {
                                    "/workflow/execute" -> "{\"trigger\": \"deal_closed\"}"
                                    "/presence/update" -> "{\"userId\": \"Dave (IT Admin)\", \"presence\": \"Away\"}"
                                    else -> "{\"parameter\": \"DEMO_TOKEN\"}"
                                }
                            },
                        colors = CardDefaults.cardColors(containerColor = Color(0xFF141F32))
                    ) {
                        Row(modifier = Modifier.padding(10.dp), verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(4.dp))
                                    .background(if (m == "POST") Color(0xFF032B30) else Color(0xFF1E1B4B))
                                    .padding(horizontal = 6.dp, vertical = 2.dp)
                            ) {
                                Text(m, color = if (m == "POST") Color(0xFF06B6D4) else Color(0xFF818CF8), fontSize = 10.sp, fontWeight = FontWeight.Bold)
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(r, color = Color.White, fontSize = 11.sp, fontFamily = FontFamily.Monospace)
                        }
                    }
                }
            }
        }

        // Right side live logger monitor console
        Column(modifier = Modifier.weight(1f).fillMaxHeight().padding(start = 14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("LIVE SAAS CLUSTER LOGGER MONITORS", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                Button(
                    onClick = { viewModel.clearApiTraces() },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFEF4444)),
                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
                    modifier = Modifier.height(26.dp)
                ) {
                    Text("FLUSH TERMINAL LOGS", fontSize = 9.sp)
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .background(Color(0xFF090E1A))
                    .padding(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (logs.isEmpty()){
                    item {
                        Text("No logs yet. Perform actions (type messages, drag cards, join call) to verify real-time SQL and Kafka traces.", color = Color(0xFF475569), fontSize = 11.sp, fontFamily = FontFamily.Monospace)
                    }
                } else {
                    items(logs) { log ->
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .border(1.dp, Color(0xFF1E293B), RoundedCornerShape(4.dp))
                                .background(Color(0xFF0D1424))
                                .padding(10.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row {
                                    Text("[${log.method}]", color = if (log.method == "POST") Color(0xFF10B981) else Color(0xFF6366F1), fontWeight = FontWeight.Bold, fontSize = 11.sp, fontFamily = FontFamily.Monospace)
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(log.endpoint, color = Color.White, fontSize = 11.sp, fontFamily = FontFamily.Monospace, fontWeight = FontWeight.SemiBold)
                                }
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(3.dp))
                                        .background(if (log.status == 200) Color(0xFF065F46) else Color(0xFF991B1B))
                                        .padding(horizontal = 4.dp, vertical = 1.dp)
                                ) {
                                    Text("HTTP ${log.status}", color = Color.White, fontSize = 9.sp, fontFamily = FontFamily.Monospace)
                                }
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Text("Service Core: ${log.service}  •  ID Log: ${log.id}", color = Color(0xFF64748B), fontSize = 9.sp, fontFamily = FontFamily.Monospace)
                            Spacer(modifier = Modifier.height(4.dp))
                            Text("Payload Parameters: ${log.payload}", color = Color(0xFF94A3B8), fontSize = 10.sp, fontFamily = FontFamily.Monospace)
                            Spacer(modifier = Modifier.height(6.dp))

                            // Draw system inner database/Kafka broker logs
                            log.systemTraces.forEach { trace ->
                                val color = when {
                                    trace.contains("PostgreSQL", ignoreCase = true) -> Color(0xFFFCD34D)
                                    trace.contains("Kafka", ignoreCase = true) -> Color(0xFFFCA5A5)
                                    trace.contains("Redis", ignoreCase = true) -> Color(0xFF818CF8)
                                    else -> Color(0xFF67E8F9)
                                }
                                Row(modifier = Modifier.padding(vertical = 1.dp)) {
                                    Text(trace, color = color, fontSize = 10.sp, fontFamily = FontFamily.Monospace)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

// ==========================================
// 7. MULTI-TURN AI COPILOT CHAT FEED VIEW
// ==========================================

@Composable
fun AiCopilotView(viewModel: WorkspaceViewModel) {
    val messages = viewModel.aiChatMessages
    val typingCo by viewModel.isAiTyping.collectAsState()

    var textInput by remember { mutableStateOf("") }

    Column(modifier = Modifier.fillMaxSize().background(Color(0xFF0B0F19))) {
        LazyColumn(
            modifier = Modifier.weight(1f).fillMaxWidth().padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(messages) { msg ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = if (msg.isUser) 16.dp else 4.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = if (msg.isUser) Color(0xFF141F32) else Color(0xFF111827)
                    ),
                    border = BorderStroke(1.dp, if (msg.isUser) Color(0xFF1E293B) else Color(0xFF06B6D4))
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(24.dp)
                                    .clip(CircleShape)
                                    .background(if (msg.isUser) Color(0xFF6366F1) else Color(0xFF06B6D4)),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = if (msg.isUser) "U" else "G",
                                    color = Color.White,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = msg.sender,
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp
                            )
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = msg.text,
                            color = Color(0xFFE2E8F0),
                            fontSize = 13.sp,
                            lineHeight = 18.sp
                        )
                    }
                }
            }
        }

        // Typing progress metrics
        if (typingCo) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 6.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    CircularProgressIndicator(modifier = Modifier.size(12.dp), color = Color(0xFF06B6D4), strokeWidth = 1.5.dp)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Synapse Agent (Gemini 3.5 Flash) is compiling workspace patterns...", color = Color(0xFF06B6D4), fontSize = 11.sp, fontFamily = FontFamily.Monospace)
                }
            }
        }

        // Prompt input bottom bar
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color(0xFF0F172A))
                .drawBehind { drawLine(color = Color(0xFF1E293B), start = Offset(0f, 0f), end = Offset(size.width, 0f), strokeWidth = 1.dp.toPx()) }
                .padding(12.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                TextField(
                    value = textInput,
                    onValueChange = { textInput = it },
                    placeholder = { Text("Ask the Co-Pilot to summarize, outline tasks, write SOPs etc...", color = Color(0xFF64748B), fontSize = 13.sp) },
                    modifier = Modifier.weight(1f).testTag("copilot_input_field"),
                    shape = RoundedCornerShape(8.dp),
                    colors = TextFieldDefaults.colors(focusedTextColor = Color.White, unfocusedTextColor = Color.White, focusedContainerColor = Color(0xFF0B0F19), unfocusedContainerColor = Color(0xFF0B0F19))
                )
                Spacer(modifier = Modifier.width(10.dp))
                Button(
                    onClick = {
                        if (textInput.isNotBlank()) {
                            viewModel.askCopilot(textInput)
                            textInput = ""
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF6366F1))
                ) {
                    Text("Submit")
                }
            }
        }
    }
}

// ==========================================
// 8. SECURITY & COMPLIANCE KPI MONITORING PANEL HUD
// ==========================================

@Composable
fun ComplianceDashboardView(viewModel: WorkspaceViewModel) {
    var checkSaml by remember { mutableStateOf(true) }
    var checkSoc by remember { mutableStateOf(true) }
    var checkHipaa by remember { mutableStateOf(false) }
    var checkAudit by remember { mutableStateOf(true) }

    Column(modifier = Modifier.fillMaxSize().padding(14.dp).verticalScroll(rememberScrollState())) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Default.Security, "Shield", tint = Color(0xFFEF4444))
            Spacer(modifier = Modifier.width(8.dp))
            Text("Corporate security Compliance controls", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 16.sp)
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Analytics KPIs Cards Grid row
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            KpiStatisticCard(title = "AVERAGE API LATENCY", value = "4.2 ms", subText = "Redis active caching layer", col = Color(0xFF06B6D4), modifier = Modifier.weight(1f))
            KpiStatisticCard(title = "KAFKA EVENT THROUGHPUT", value = "982 msg/s", subText = "Horizontal replication clusters", col = Color(0xFF10B981), modifier = Modifier.weight(1f))
            KpiStatisticCard(title = "COMPLIANCE STATUS", value = "98%", subText = "SOC-2 Auditor Checklists active", col = Color(0xFFEF4444), modifier = Modifier.weight(1f))
        }

        Spacer(modifier = Modifier.height(20.dp))

        // Audit check lists
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Card(
                modifier = Modifier.weight(1f),
                colors = CardDefaults.cardColors(containerColor = Color(0xFF141F32)),
                border = BorderStroke(1.dp, Color(0xFF1E293B))
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Text("ISO-27001 AUDIT REQUIREMENT LISTS", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    Spacer(modifier = Modifier.height(12.dp))

                    ComplianceListItem(checked = checkSaml, text = "SAML 2.0 Identity Single Sign-On Enforce", onToggle = { checkSaml = it })
                    ComplianceListItem(checked = checkSoc, text = "Elasticsearch Immutable audit actions index active", onToggle = { checkSoc = it })
                    ComplianceListItem(checked = checkHipaa, text = "Isolated HIPAA secure health storage blocks", onToggle = { checkHipaa = it })
                    ComplianceListItem(checked = checkAudit, text = "Periodic automated database replication sync", onToggle = { checkAudit = it })
                }
            }

            Card(
                modifier = Modifier.weight(1.2f),
                colors = CardDefaults.cardColors(containerColor = Color(0xFF141F32)),
                border = BorderStroke(1.dp, Color(0xFF1E293B))
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Text("ROLE-BASED PERMISSION RULES (RBAC)", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    Spacer(modifier = Modifier.height(12.dp))

                    MarkdownTableSimulated()
                }
            }
        }
    }
}

@Composable
fun KpiStatisticCard(
    title: String,
    value: String,
    subText: String,
    col: Color,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(containerColor = Color(0xFF141F32)),
        border = BorderStroke(1.dp, Color(0xFF1E293B)),
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Text(title, color = Color(0xFF64748B), fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 0.5.sp)
            Spacer(modifier = Modifier.height(6.dp))
            Text(value, color = col, fontSize = 24.sp, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Monospace)
            Spacer(modifier = Modifier.height(4.dp))
            Text(subText, color = Color(0xFF94A3B8), fontSize = 11.sp)
        }
    }
}

@Composable
fun ComplianceListItem(
    checked: Boolean,
    text: String,
    onToggle: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Checkbox(
            checked = checked,
            onCheckedChange = { onToggle(it) }
        )
        Spacer(modifier = Modifier.width(6.dp))
        Text(text, color = Color(0xFFCBD5E1), fontSize = 12.sp)
    }
}

@Composable
fun MarkdownTableSimulated() {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color(0xFF090E1A))
            .padding(10.dp)
    ) {
        Row(modifier = Modifier.fillMaxWidth().padding(bottom = 6.dp)) {
            Text("USER ROLE", color = Color(0xFF06B6D4), fontWeight = FontWeight.Bold, fontSize = 10.sp, modifier = Modifier.weight(1f))
            Text("CHANNEL WRITE", color = Color(0xFF64748B), fontWeight = FontWeight.Bold, fontSize = 10.sp, modifier = Modifier.weight(1f))
            Text("WIKI EDIT", color = Color(0xFF64748B), fontWeight = FontWeight.Bold, fontSize = 10.sp, modifier = Modifier.weight(1f))
            Text("ADMIN CONFIG", color = Color(0xFF64748B), fontWeight = FontWeight.Bold, fontSize = 10.sp, modifier = Modifier.weight(1f))
        }
        Divider(color = Color(0xFF1E293B))
        Spacer(modifier = Modifier.height(6.dp))

        listOf(
            listOf("IT Admin", "Enforced ✔", "Full ✔", "Authorized ✔"),
            listOf("Manager", "Enforced ✔", "Full ✔", "Revoked ❌"),
            listOf("Engineer", "Enforced ✔", "Read-Only 🛈", "Revoked ❌"),
            listOf("Designer", "Enforced ✔", "Read-Only 🛈", "Revoked ❌")
        ).forEach { row ->
            val r = row[0]
            val cw = row[1]
            val we = row[2]
            val ac = row[3]
            Row(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
                Text(r, color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                Text(cw, color = Color(0xFFCBD5E1), fontSize = 11.sp, modifier = Modifier.weight(1f))
                Text(we, color = Color(0xFFCBD5E1), fontSize = 11.sp, modifier = Modifier.weight(1f))
                Text(ac, color = if (ac.contains("Authorized")) Color(0xFF10B981) else Color(0xFFEF4444), fontSize = 11.sp, modifier = Modifier.weight(1f))
            }
        }
    }
}
