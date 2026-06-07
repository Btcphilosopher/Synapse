package com.example.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface ChannelDao {
    @Query("SELECT * FROM channels")
    fun getAllChannels(): Flow<List<Channel>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertChannel(channel: Channel)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(channels: List<Channel>)

    @Query("DELETE FROM channels WHERE id = :id")
    suspend fun deleteChannel(id: String)
}

@Dao
interface MessageDao {
    @Query("SELECT * FROM messages WHERE channelId = :channelId ORDER BY timestamp ASC")
    fun getMessagesForChannel(channelId: String): Flow<List<Message>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMessage(message: Message)

    @Query("UPDATE messages SET isPinned = :pinned WHERE id = :id")
    suspend fun updatePinned(id: String, pinned: Boolean)

    @Query("UPDATE messages SET reactions = :reactions WHERE id = :id")
    suspend fun updateReactions(id: String, reactions: String)

    @Query("DELETE FROM messages WHERE id = :id")
    suspend fun deleteMessage(id: String)
}

@Dao
interface WikiDocDao {
    @Query("SELECT * FROM wiki_docs ORDER BY updatedAt DESC")
    fun getAllDocs(): Flow<List<WikiDoc>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDoc(doc: WikiDoc)

    @Query("DELETE FROM wiki_docs WHERE id = :id")
    suspend fun deleteDoc(id: String)
}

@Dao
interface TaskDao {
    @Query("SELECT * FROM tasks")
    fun getAllTasks(): Flow<List<Task>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTask(task: Task)

    @Query("UPDATE tasks SET status = :status WHERE id = :id")
    suspend fun updateTaskStatus(id: String, status: String)

    @Query("DELETE FROM tasks WHERE id = :id")
    suspend fun deleteTask(id: String)
}

@Dao
interface WorkflowDao {
    @Query("SELECT * FROM workflows")
    fun getAllWorkflows(): Flow<List<Workflow>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertWorkflow(workflow: Workflow)

    @Query("UPDATE workflows SET isActive = :isActive WHERE id = :id")
    suspend fun updateWorkflowActive(id: String, isActive: Boolean)

    @Query("UPDATE workflows SET runCount = runCount + 1, lastRunTime = :lastRunTime WHERE id = :id")
    suspend fun incrementRunCount(id: String, lastRunTime: Long)

    @Query("DELETE FROM workflows WHERE id = :id")
    suspend fun deleteWorkflow(id: String)
}

@Database(entities = [Channel::class, Message::class, WikiDoc::class, Task::class, Workflow::class], version = 1, exportSchema = false)
abstract class AppDatabase : RoomDatabase() {
    abstract fun channelDao(): ChannelDao
    abstract fun messageDao(): MessageDao
    abstract fun wikiDocDao(): WikiDocDao
    abstract fun taskDao(): TaskDao
    abstract fun workflowDao(): WorkflowDao
}
