package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "channels")
data class Channel(
    @PrimaryKey val id: String,
    val name: String,
    val description: String,
    val isPrivate: Boolean,
    val type: String // "public", "private", "project", "department"
)

@Entity(tableName = "messages")
data class Message(
    @PrimaryKey val id: String,
    val channelId: String,
    val senderName: String,
    val senderRole: String, // "Engineer", "Manager", "Executive", "IT Admin", "AI Assistant"
    val content: String,
    val timestamp: Long,
    val isPinned: Boolean = false,
    val reactions: String = "" // serialized list: e.g. "👍:2,🔥:3"
)

@Entity(tableName = "wiki_docs")
data class WikiDoc(
    @PrimaryKey val id: String,
    val title: String,
    val content: String,
    val updatedBy: String,
    val updatedAt: Long,
    val version: Int
)

@Entity(tableName = "tasks")
data class Task(
    @PrimaryKey val id: String,
    val title: String,
    val description: String,
    val status: String, // "Backlog", "In Progress", "Review", "Done"
    val assignee: String,
    val priority: String, // "Low", "Medium", "High", "Critical"
    val dueDate: String
)

@Entity(tableName = "workflows")
data class Workflow(
    @PrimaryKey val id: String,
    val name: String,
    val triggerType: String, // "employee_joined", "ticket_created", "deal_closed"
    val actionType: String,  // "notify_channel", "assign_status", "ai_summary"
    val actionTarget: String, // e.g. channel ID or status code or context
    val isActive: Boolean = true,
    val runCount: Int = 0,
    val lastRunTime: Long = 0L
)

// AuditLog is a standard data class for enterprise active-log telemetry, does not need persistence for simple dashboard visualization
data class AuditLog(
    val id: String,
    val timestamp: Long,
    val user: String,
    val action: String,
    val status: String,
    val details: String
)
