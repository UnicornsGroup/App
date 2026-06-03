package com.example.data

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

sealed class Screen {
    object Splash : Screen()
    object Login : Screen()
    object MainApp : Screen()
    object Results : Screen()
    object Fees : Screen()
}

sealed class SubTab {
    object Home : SubTab()
    object Attendance : SubTab()
    object Notes : SubTab()
    object Chat : SubTab()
    object Settings : SubTab()
}

sealed class AttendanceViewMode {
    object StatsAndCalendar : AttendanceViewMode()
    object LeaveRequests : AttendanceViewMode()
}

class AcademyViewModel(application: Application) : AndroidViewModel(application) {

    private val database = AcademyDatabase.getDatabase(application)
    private val repository = AcademyRepository(database.academyDao())

    // Screen navigation state
    val currentScreen = MutableStateFlow<Screen>(Screen.Splash)
    val activeTab = MutableStateFlow<SubTab>(SubTab.Home)
    val attendanceMode = MutableStateFlow<AttendanceViewMode>(AttendanceViewMode.StatsAndCalendar)

    // Logged in user info
    val usernameInput = MutableStateFlow("")
    val passwordInput = MutableStateFlow("")
    val isPasswordVisible = MutableStateFlow(false)
    val rememberMe = MutableStateFlow(false)
    val loggedInUser = MutableStateFlow("Aryan Patel")

    // Database reactive flows
    val leaveRequests: StateFlow<List<LeaveRequest>> = repository.leaveRequests
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val chatMessages: StateFlow<List<ChatMessage>> = repository.chatMessages
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val paymentInstallments: StateFlow<List<PaymentInstallment>> = repository.paymentInstallments
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Direct search/filter state in Notes Library
    val searchInput = MutableStateFlow("")
    val selectedFilter = MutableStateFlow("All Standards") // "All Standards", "Std.10 EM", "Std.10 GM", "Std.12 Science"

    init {
        // Pre-populate database with realistic school portal info if empty
        viewModelScope.launch {
            // Check installments
            val currentInstallments = repository.paymentInstallments.first()
            if (currentInstallments.isEmpty()) {
                repository.initDefaultInstallments(
                    listOf(
                        PaymentInstallment(1, "1st Installment", "Paid on 12 Jun, 2023", 5000, true, "Paid on 12 Jun, 2023"),
                        PaymentInstallment(2, "2nd Installment", "Paid on 15 Aug, 2023", 4000, true, "Paid on 15 Aug, 2023"),
                        PaymentInstallment(3, "3rd Installment", "Paid on 01 Oct, 2023", 3000, true, "Paid on 01 Oct, 2023"),
                        PaymentInstallment(4, "Final Installment", "Due by 15 Nov, 2023", 3000, false, "")
                    )
                )
            }

            // Check messages
            val currentMsg = repository.chatMessages.first()
            if (currentMsg.isEmpty()) {
                repository.initDefaultMessages(
                    listOf(
                        ChatMessage(
                            sender = "Teacher",
                            content = "Hello! How are you progressing with the Business English module? Let me know if you need any clarification on the idioms we discussed yesterday.",
                            timestamp = System.currentTimeMillis() - 600000, // 10 minutes ago
                            timeStr = "10:15 AM"
                        ),
                        ChatMessage(
                            sender = "Student",
                            content = "Hi Sarah! I'm doing well. I had a bit of trouble with 'touch base' vs 'circle back'. Could you explain the context differences again?",
                            timestamp = System.currentTimeMillis() - 400000, // 6 minutes ago
                            timeStr = "10:18 AM"
                        ),
                        ChatMessage(
                            sender = "Teacher",
                            content = "Of course! Here's a quick cheat sheet that summarizes common workplace idioms and their specific scenarios.",
                            timestamp = System.currentTimeMillis() - 200000, // 3 minutes ago
                            timeStr = "10:22 AM",
                            hasAttachment = true,
                            attachmentName = "Workplace_Idioms_V2.pdf",
                            attachmentSize = "1.2 MB"
                        )
                    )
                )
            }

            // Check leave requests
            val currentLeaves = repository.leaveRequests.first()
            if (currentLeaves.isEmpty()) {
                repository.initDefaultLeaveRequests(
                    listOf(
                        LeaveRequest(id = 1, dateStr = "2023-10-24", reason = "medical", details = "Medical Checkup - Routine visit to the dentist for cleaning.", status = "Pending"),
                        LeaveRequest(id = 2, dateStr = "2023-10-18", reason = "family", details = "Family Emergency - Needed to travel out of town unexpectedly.", status = "Approved"),
                        LeaveRequest(id = 3, dateStr = "2023-10-05", reason = "personal", details = "Personal - Request denied due to scheduled final examinations.", status = "Rejected")
                    )
                )
            }
        }
    }

    // Interactive operations
    fun handleLogin() {
        if (usernameInput.value.isNotBlank()) {
            loggedInUser.value = usernameInput.value
        }
        currentScreen.value = Screen.MainApp
    }

    fun submitLeaveRequest(dateStr: String, reason: String, details: String) {
        viewModelScope.launch {
            val request = LeaveRequest(
                dateStr = dateStr,
                reason = reason,
                details = details,
                status = "Pending"
            )
            repository.addLeaveRequest(request)
        }
    }

    fun sendChatMessage(text: String) {
        if (text.isBlank()) return
        viewModelScope.launch {
            val studentMessage = ChatMessage(
                sender = "Student",
                content = text,
                timestamp = System.currentTimeMillis(),
                timeStr = getCurrentTimeFormatted()
            )
            repository.addChatMessage(studentMessage)

            // Dynamic automated reply simulated for a professional interactive feeling!
            viewModelScope.launch {
                kotlinx.coroutines.delay(1800) // typing delay
                val teacherReply = ChatMessage(
                    sender = "Teacher",
                    content = "Excellent input. Let's cover that in our next board revision session. I have saved your progress!",
                    timestamp = System.currentTimeMillis(),
                    timeStr = getCurrentTimeFormatted()
                )
                repository.addChatMessage(teacherReply)
            }
        }
    }

    fun payInstallment(id: Int) {
        viewModelScope.launch {
            val list = repository.paymentInstallments.first()
            val item = list.find { it.id == id }
            if (item != null) {
                val updated = item.copy(
                    isPaid = true,
                    dueDateStr = "Paid on ${getCurrentDateFormatted()}",
                    paidDateStr = "Paid on ${getCurrentDateFormatted()}"
                )
                repository.updateInstallment(updated)
            }
        }
    }

    private fun getCurrentTimeFormatted(): String {
        val calendar = java.util.Calendar.getInstance()
        val hours = calendar.get(java.util.Calendar.HOUR_OF_DAY)
        val minutes = calendar.get(java.util.Calendar.MINUTE)
        val amPm = if (calendar.get(java.util.Calendar.AM_PM) == java.util.Calendar.AM) "AM" else "PM"
        val displayHours = if (hours % 12 == 0) 12 else hours % 12
        return String.format("%d:%02d %s", displayHours, minutes, amPm)
    }

    private fun getCurrentDateFormatted(): String {
        val sdf = java.text.SimpleDateFormat("dd MMM, yyyy", java.util.Locale.US)
        return sdf.format(java.util.Date())
    }
}
