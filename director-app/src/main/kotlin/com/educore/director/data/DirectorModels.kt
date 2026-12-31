package com.educore.director.data

data class DirectorKpis(
    val totalStudents: Int = 0,
    val studentsPresentToday: Int = 0,
    val studentsAbsentToday: Int = 0,
    val studentAttendancePct: Double = 0.0,
    val totalStaff: Int = 0,
    val totalTeachers: Int = 0,
    val staffPresentToday: Int = 0,
    val staffAwayToday: Int = 0,
    val staffAttendancePct: Double = 0.0,
    val feeToday: Double = 0.0,
    val sessionFeeCollected: Double = 0.0,
    val pendingFees: Double = 0.0,
    val busesLive: Int = 0,
    val totalBuses: Int = 0,
    val visitorsInside: Int = 0,
    val pendingLeaves: Int = 0,
    val pendingApprovals: Int = 0,
    val newAdmissions: Int = 0
)

data class FeeDefaulterRow(
    val studentFeeId: Int,
    val studentId: Int,
    val studentName: String,
    val admissionNo: String,
    val className: String,
    val sectionName: String,
    val feeTitle: String,
    val totalAmount: Double,
    val paidAmount: Double,
    val dueAmount: Double,
    val phone: String = ""
)

data class DirectorStudentRow(
    val id: Int,
    val admissionNo: String,
    val rollNo: String,
    val fullName: String,
    val className: String,
    val sectionName: String,
    val guardianName: String = "",
    val phone: String = "",
    val photoUrl: String = "",
    val pendingFee: Double = 0.0,
    val attendancePct: Double = 100.0
)

data class StaffAttendanceRow(
    val staffId: Int,
    val employeeId: String,
    val fullName: String,
    val roleLabel: String,
    val department: String,
    val status: String, // present, absent, on_leave, late
    val checkInTime: String = "-",
    val photoUrl: String = ""
)

data class LeaveApprovalRow(
    val id: Int,
    val fullName: String,
    val role: String,
    val leaveType: String,
    val fromDate: String,
    val toDate: String,
    val reason: String,
    val status: String
)

data class BusStatusRow(
    val id: Int,
    val busNumber: String,
    val routeName: String,
    val driverName: String,
    val driverPhone: String,
    val tripStatus: String
)

data class ExamDetailRow(
    val id: Int,
    val name: String,
    val examType: String,
    val startDate: String,
    val endDate: String,
    val isPublished: Boolean
)

data class AdmissionLeadRow(
    val id: Int,
    val studentName: String,
    val appliedClass: String,
    val parentName: String,
    val phone: String,
    val status: String
)

data class FinanceSummaryData(
    val totalIncome: Double = 0.0,
    val totalExpense: Double = 0.0,
    val netBalance: Double = 0.0,
    val recentExpenses: List<ExpenseRow> = emptyList()
)

data class ExpenseRow(
    val id: Int,
    val title: String,
    val category: String,
    val amount: Double,
    val expenseDate: String
)

data class DirectorChatGroupRow(
    val id: Int,
    val name: String,
    val lastMessage: String,
    val unreadCount: Int,
    val dpPhotoUrl: String = "",
    val memberCount: Int = 0,
    val groupType: String = "class",
    val allowStudentReply: Boolean = true
)

data class DirectorChatMessageRow(
    val id: Int,
    val senderName: String,
    val senderRole: String,
    val body: String,
    val createdAt: String,
    val isMine: Boolean,
    val senderPhotoUrl: String = "",
    val attachmentUrl: String = "",
    val attachmentFilename: String = "",
    val attachmentType: String = "none",
    val canDelete: Boolean = false,
    val isDeleted: Boolean = false
)

data class DirectorDirectPeerRow(
    val userId: Int,
    val fullName: String,
    val role: String,
    val photoUrl: String = "",
    val lastMessage: String = "",
    val lastAt: String = ""
)

data class DirectorDirectMessageRow(
    val id: Int,
    val senderId: Int,
    val receiverId: Int,
    val senderName: String,
    val body: String,
    val createdAt: String,
    val isMine: Boolean
)
