package com.example.data

import androidx.room.Dao
import androidx.room.Database
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.RoomDatabase
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "leave_requests")
data class LeaveRequest(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val dateStr: String,
    val reason: String,
    val details: String,
    val status: String // "Pending", "Approved", "Rejected"
)

@Entity(tableName = "chat_messages")
data class ChatMessage(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val sender: String, // "Student", "Teacher"
    val content: String,
    val timestamp: Long,
    val timeStr: String,
    val hasAttachment: Boolean = false,
    val attachmentName: String = "",
    val attachmentSize: String = ""
)

@Entity(tableName = "payment_installments")
data class PaymentInstallment(
    @PrimaryKey val id: Int, // 1, 2, 3, 4
    val title: String, // "1st Installment", "2nd Installment", "3rd Installment", "Final Installment"
    val dueDateStr: String,
    val amount: Int,
    val isPaid: Boolean,
    val paidDateStr: String
)

@Dao
interface AcademyDao {
    // Leave Requests
    @Query("SELECT * FROM leave_requests ORDER BY id DESC")
    fun getAllLeaveRequests(): Flow<List<LeaveRequest>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertLeaveRequest(request: LeaveRequest)

    @Query("DELETE FROM leave_requests")
    suspend fun clearLeaveRequests()

    // Chat Messages
    @Query("SELECT * FROM chat_messages ORDER BY timestamp ASC")
    fun getAllMessages(): Flow<List<ChatMessage>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMessage(message: ChatMessage)

    @Query("DELETE FROM chat_messages")
    suspend fun clearMessages()

    // Payment Installments
    @Query("SELECT * FROM payment_installments ORDER BY id ASC")
    fun getAllInstallments(): Flow<List<PaymentInstallment>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertInstallments(installments: List<PaymentInstallment>)

    @Update
    suspend fun updateInstallment(installment: PaymentInstallment)

    @Query("DELETE FROM payment_installments")
    suspend fun clearInstallments()
}

@Database(
    entities = [LeaveRequest::class, ChatMessage::class, PaymentInstallment::class],
    version = 1,
    exportSchema = false
)
abstract class AcademyDatabase : RoomDatabase() {
    abstract fun academyDao(): AcademyDao

    companion object {
        @Volatile
        private var INSTANCE: AcademyDatabase? = null

        fun getDatabase(context: android.content.Context): AcademyDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = androidx.room.Room.databaseBuilder(
                    context.applicationContext,
                    AcademyDatabase::class.java,
                    "academy_database"
                ).fallbackToDestructiveMigration().build()
                INSTANCE = instance
                instance
            }
        }
    }
}
