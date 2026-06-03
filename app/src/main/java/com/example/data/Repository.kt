package com.example.data

import kotlinx.coroutines.flow.Flow

class AcademyRepository(private val dao: AcademyDao) {

    val leaveRequests: Flow<List<LeaveRequest>> = dao.getAllLeaveRequests()
    val chatMessages: Flow<List<ChatMessage>> = dao.getAllMessages()
    val paymentInstallments: Flow<List<PaymentInstallment>> = dao.getAllInstallments()

    suspend fun addLeaveRequest(request: LeaveRequest) {
        dao.insertLeaveRequest(request)
    }

    suspend fun addChatMessage(message: ChatMessage) {
        dao.insertMessage(message)
    }

    suspend fun updateInstallment(installment: PaymentInstallment) {
        dao.updateInstallment(installment)
    }

    suspend fun initDefaultInstallments(installments: List<PaymentInstallment>) {
        dao.insertInstallments(installments)
    }

    suspend fun initDefaultMessages(messages: List<ChatMessage>) {
        dao.insertMessages(messages)
    }

    suspend fun initDefaultLeaveRequests(requests: List<LeaveRequest>) {
        requests.forEach { dao.insertLeaveRequest(it) }
    }
}

// Extension to insert multiple messages quickly
suspend fun AcademyDao.insertMessages(messages: List<ChatMessage>) {
    messages.forEach { insertMessage(it) }
}
