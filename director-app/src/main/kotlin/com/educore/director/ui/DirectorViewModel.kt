package com.educore.director.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.educore.core.model.AppClientId
import com.educore.core.model.ClassOption
import com.educore.core.model.NoticeItem
import com.educore.core.model.NotificationItem
import com.educore.core.model.SectionOption
import com.educore.core.model.SessionState
import com.educore.core.network.ApiClient
import com.educore.core.network.ApiResult
import com.educore.core.security.EncryptedTokenStore
import com.educore.director.data.AdmissionLeadRow
import com.educore.director.data.BusStatusRow
import com.educore.director.data.DirectorChatGroupRow
import com.educore.director.data.DirectorChatMessageRow
import com.educore.director.data.DirectorDirectMessageRow
import com.educore.director.data.DirectorDirectPeerRow
import com.educore.director.data.DirectorKpis
import com.educore.director.data.DirectorRepository
import com.educore.director.data.DirectorStudentRow
import com.educore.director.data.ExamDetailRow
import com.educore.director.data.FeeDefaulterRow
import com.educore.director.data.FinanceSummaryData
import com.educore.director.data.LeaveApprovalRow
import com.educore.director.data.StaffAttendanceRow
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.LocalDate

enum class DirectorTab(val label: String) {
    HOME("Home"),
    APPROVALS("Approvals"),
    MESSAGES("Messages"),
    PROFILE("Profile")
}

enum class DirectorSubRoute(val title: String) {
    NONE(""),
    FEE_DEPOSIT("Fee Deposit"),
    STUDENTS("Students"),
    STAFF_ATTENDANCE("Staff & Teacher Attendance"),
    FINANCE("Finance & P&L"),
    TRANSPORT("Transport & Buses"),
    EXAM_DETAILS("Exam Details"),
    ADMISSIONS("Admissions"),
    NOTICES("Notices & Alerts")
}

data class DirectorUiState(
    val session: SessionState = SessionState(serverUrl = DirectorViewModel.DEFAULT_SERVER_URL),
    val darkTheme: Boolean = false,
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val actionMessage: String? = null,
    val activeTab: DirectorTab = DirectorTab.HOME,
    val subRoute: DirectorSubRoute = DirectorSubRoute.NONE,
    val kpis: DirectorKpis = DirectorKpis(),
    val notices: List<NoticeItem> = emptyList(),
    val notifications: List<NotificationItem> = emptyList(),
    val upcomingExams: List<ExamDetailRow> = emptyList(),
    val feeDefaulters: List<FeeDefaulterRow> = emptyList(),
    val students: List<DirectorStudentRow> = emptyList(),
    val studentSearchQuery: String = "",
    val staffAttendance: List<StaffAttendanceRow> = emptyList(),
    val staffAttendanceDate: String = LocalDate.now().toString(),
    val pendingLeaves: List<LeaveApprovalRow> = emptyList(),
    val financeSummary: FinanceSummaryData = FinanceSummaryData(),
    val admissions: List<AdmissionLeadRow> = emptyList(),
    val buses: List<BusStatusRow> = emptyList(),
    val chatGroups: List<DirectorChatGroupRow> = emptyList(),
    val activeChatGroupId: Int? = null,
    val chatMessages: List<DirectorChatMessageRow> = emptyList(),
    val directPeers: List<DirectorDirectPeerRow> = emptyList(),
    val directMessages: List<DirectorDirectMessageRow> = emptyList(),
    val activeDirectPeerId: Int? = null,
    val classes: List<ClassOption> = emptyList(),
    val sections: List<SectionOption> = emptyList()
)

class DirectorViewModel(application: Application) : AndroidViewModel(application) {
    private val tokenStore = EncryptedTokenStore(application, AppClientId.TEACHER_APP)
    private val apiClient = ApiClient(AppClientId.TEACHER_APP, tokenStore) {
        _uiState.update { DirectorUiState(darkTheme = tokenStore.isDarkTheme(), session = SessionState(serverUrl = DEFAULT_SERVER_URL)) }
    }
    private val repo = DirectorRepository(apiClient)
    private val _uiState = MutableStateFlow(DirectorUiState(darkTheme = tokenStore.isDarkTheme()))
    val uiState: StateFlow<DirectorUiState> = _uiState.asStateFlow()

    init {
        tokenStore.loadSessionSnapshot()?.let { restored ->
            if (restored.isAuthenticated) {
                _uiState.update { it.copy(session = restored) }
                refreshDashboard()
            }
        }
    }

    fun clearBanner() = _uiState.update { it.copy(errorMessage = null, actionMessage = null) }

    fun toggleDarkTheme() {
        val next = !_uiState.value.darkTheme
        tokenStore.setDarkTheme(next)
        _uiState.update { it.copy(darkTheme = next) }
    }

    fun loginWithPassword(identifier: String, password: String) {
        if (identifier.isBlank() || password.isBlank()) {
            _uiState.update { it.copy(errorMessage = "Username / ID and password are required.") }
            return
        }
        _uiState.update { it.copy(isLoading = true, errorMessage = null) }
        viewModelScope.launch {
            when (val r = repo.loginWithPassword(DEFAULT_SERVER_URL, identifier.trim(), password)) {
                is ApiResult.Failure -> _uiState.update { it.copy(isLoading = false, errorMessage = r.message) }
                is ApiResult.Success -> {
                    tokenStore.saveSessionSnapshot(r.data)
                    tokenStore.saveRememberedLogin(true, identifier.trim())
                    _uiState.update { it.copy(isLoading = false, session = r.data) }
                    refreshDashboard()
                }
            }
        }
    }

    fun refreshDashboard() {
        viewModelScope.launch {
            coroutineScope {
                val dDash = async { repo.fetchDashboard() }
                val dNotif = async { repo.fetchNotifications() }
                val dLeaves = async { repo.fetchPendingLeaves() }
                val dChat = async { repo.fetchChatGroups() }
                val dashRes = dDash.await()
                val notifs = dNotif.await()
                val leaves = dLeaves.await()
                val chats = dChat.await()
                _uiState.update { cur ->
                    when (dashRes) {
                        is ApiResult.Success -> cur.copy(
                            kpis = dashRes.data.first,
                            notices = dashRes.data.second,
                            upcomingExams = dashRes.data.third,
                            notifications = notifs,
                            pendingLeaves = leaves,
                            chatGroups = chats
                        )
                        is ApiResult.Failure -> cur.copy(errorMessage = dashRes.message)
                    }
                }
            }
        }
    }

    fun selectTab(tab: DirectorTab) {
        _uiState.update { it.copy(activeTab = tab, subRoute = DirectorSubRoute.NONE, activeChatGroupId = null, activeDirectPeerId = null, errorMessage = null) }
        viewModelScope.launch {
            when (tab) {
                DirectorTab.HOME -> refreshDashboard()
                DirectorTab.APPROVALS -> _uiState.update { it.copy(pendingLeaves = repo.fetchPendingLeaves()) }
                DirectorTab.MESSAGES -> coroutineScope {
                    val gDef = async { repo.fetchChatGroups() }
                    val dmDef = async { repo.fetchDirectMessages(_uiState.value.session.user.id, _uiState.value.session.serverUrl) }
                    val mDef = async { repo.fetchMeta() }
                    val (peers, dms) = dmDef.await()
                    val (cls, secs) = mDef.await()
                    _uiState.update {
                        it.copy(
                            chatGroups = gDef.await(),
                            directPeers = peers,
                            directMessages = dms,
                            classes = cls.ifEmpty { it.classes },
                            sections = secs.ifEmpty { it.sections }
                        )
                    }
                }
                DirectorTab.PROFILE -> Unit
            }
        }
    }

    fun openSubRoute(route: DirectorSubRoute) {
        _uiState.update { it.copy(subRoute = route, errorMessage = null) }
        viewModelScope.launch {
            when (route) {
                DirectorSubRoute.FEE_DEPOSIT -> _uiState.update { it.copy(feeDefaulters = repo.fetchFeeDefaulters()) }
                DirectorSubRoute.STUDENTS -> _uiState.update { it.copy(students = repo.fetchStudents(_uiState.value.studentSearchQuery)) }
                DirectorSubRoute.STAFF_ATTENDANCE -> _uiState.update { it.copy(staffAttendance = repo.fetchStaffAttendance(_uiState.value.staffAttendanceDate)) }
                DirectorSubRoute.FINANCE -> _uiState.update { it.copy(financeSummary = repo.fetchFinanceSummary()) }
                DirectorSubRoute.TRANSPORT -> _uiState.update { it.copy(buses = repo.fetchBuses()) }
                DirectorSubRoute.ADMISSIONS -> _uiState.update { it.copy(admissions = repo.fetchAdmissions()) }
                DirectorSubRoute.NOTICES -> _uiState.update { it.copy(notices = repo.fetchNotices(), notifications = repo.fetchNotifications()) }
                else -> Unit
            }
        }
    }

    fun handleBackPress(): Boolean {
        val s = _uiState.value
        if (s.activeChatGroupId != null || s.activeDirectPeerId != null) {
            _uiState.update { it.copy(activeChatGroupId = null, activeDirectPeerId = null) }
            return true
        }
        if (s.subRoute != DirectorSubRoute.NONE) {
            _uiState.update { it.copy(subRoute = DirectorSubRoute.NONE) }
            return true
        }
        if (s.activeTab != DirectorTab.HOME) {
            selectTab(DirectorTab.HOME)
            return true
        }
        return false
    }

    fun searchStudents(q: String) {
        _uiState.update { it.copy(studentSearchQuery = q) }
        viewModelScope.launch { _uiState.update { it.copy(students = repo.fetchStudents(q)) } }
    }

    fun collectFee(studentFeeId: Int, amount: Double, mode: String, ref: String) {
        viewModelScope.launch {
            when (val r = repo.collectFee(studentFeeId, amount, mode, ref)) {
                is ApiResult.Failure -> _uiState.update { it.copy(errorMessage = r.message) }
                is ApiResult.Success -> {
                    _uiState.update { it.copy(actionMessage = r.data, feeDefaulters = repo.fetchFeeDefaulters()) }
                    refreshDashboard()
                }
            }
        }
    }

    fun markSingleStaffStatus(staffId: Int, status: String) {
        viewModelScope.launch {
            val d = _uiState.value.staffAttendanceDate
            when (val r = repo.markStaffAttendance(d, listOf(staffId to status))) {
                is ApiResult.Failure -> _uiState.update { it.copy(errorMessage = r.message) }
                is ApiResult.Success -> {
                    _uiState.update { it.copy(actionMessage = r.data, staffAttendance = repo.fetchStaffAttendance(d)) }
                    refreshDashboard()
                }
            }
        }
    }

    fun reviewLeave(leaveId: Int, decision: String) {
        viewModelScope.launch {
            when (val r = repo.reviewLeave(leaveId, decision)) {
                is ApiResult.Failure -> _uiState.update { it.copy(errorMessage = r.message) }
                is ApiResult.Success -> {
                    _uiState.update { it.copy(actionMessage = r.data, pendingLeaves = repo.fetchPendingLeaves()) }
                    refreshDashboard()
                }
            }
        }
    }

    fun addExpense(category: String, title: String, amount: Double, notes: String) {
        viewModelScope.launch {
            when (val r = repo.addExpense(category, title, amount, notes)) {
                is ApiResult.Failure -> _uiState.update { it.copy(errorMessage = r.message) }
                is ApiResult.Success -> {
                    _uiState.update { it.copy(actionMessage = r.data, financeSummary = repo.fetchFinanceSummary()) }
                    refreshDashboard()
                }
            }
        }
    }

    fun updateAdmissionStatus(id: Int, status: String, notes: String = "") {
        viewModelScope.launch {
            when (val r = repo.updateAdmissionStatus(id, status, notes)) {
                is ApiResult.Failure -> _uiState.update { it.copy(errorMessage = r.message) }
                is ApiResult.Success -> {
                    _uiState.update { it.copy(actionMessage = r.data, admissions = repo.fetchAdmissions()) }
                    refreshDashboard()
                }
            }
        }
    }

    fun publishNotice(title: String, content: String, audience: String) {
        viewModelScope.launch {
            when (val r = repo.publishNotice(title, content, audience)) {
                is ApiResult.Failure -> _uiState.update { it.copy(errorMessage = r.message) }
                is ApiResult.Success -> {
                    _uiState.update { it.copy(actionMessage = r.data, notices = repo.fetchNotices()) }
                    refreshDashboard()
                }
            }
        }
    }

    fun openChatGroup(groupId: Int) {
        _uiState.update { it.copy(activeChatGroupId = groupId) }
        viewModelScope.launch { _uiState.update { it.copy(chatMessages = repo.fetchGroupMessages(groupId)) } }
    }

    fun sendChatMessage(
        body: String,
        fileBytes: ByteArray? = null,
        fileName: String? = null,
        mimeType: String? = null
    ) {
        val gid = _uiState.value.activeChatGroupId ?: return
        if (body.isBlank() && (fileBytes == null || fileBytes.isEmpty())) return
        viewModelScope.launch {
            when (val r = repo.sendGroupMessage(gid, body.trim(), fileBytes, fileName, mimeType)) {
                is ApiResult.Failure -> _uiState.update { it.copy(errorMessage = r.message) }
                is ApiResult.Success -> _uiState.update { it.copy(chatMessages = repo.fetchGroupMessages(gid)) }
            }
        }
    }

    fun deleteChatMessage(msgId: Int) {
        val gid = _uiState.value.activeChatGroupId ?: return
        viewModelScope.launch {
            when (val r = repo.deleteGroupMessage(gid, msgId)) {
                is ApiResult.Failure -> _uiState.update { it.copy(errorMessage = r.message) }
                is ApiResult.Success -> _uiState.update { it.copy(chatMessages = repo.fetchGroupMessages(gid)) }
            }
        }
    }

    fun toggleGroupReply(groupId: Int, allow: Boolean) {
        viewModelScope.launch {
            when (val r = repo.toggleGroupReply(groupId, allow)) {
                is ApiResult.Failure -> _uiState.update { it.copy(errorMessage = r.message) }
                is ApiResult.Success -> _uiState.update {
                    it.copy(
                        chatGroups = repo.fetchChatGroups(),
                        actionMessage = if (allow) "Student replies enabled." else "Student replies disabled."
                    )
                }
            }
        }
    }

    fun createChatGroup(
        name: String,
        groupType: String,
        classId: Int,
        sectionId: Int,
        allowStudentReply: Boolean,
        addClassStudents: Boolean,
        memberUserIds: List<Int>,
        dpPhotoBytes: ByteArray? = null
    ) {
        viewModelScope.launch {
            when (val r = repo.createChatGroup(name, groupType, classId, sectionId, allowStudentReply, addClassStudents, memberUserIds, dpPhotoBytes)) {
                is ApiResult.Failure -> _uiState.update { it.copy(errorMessage = r.message) }
                is ApiResult.Success -> _uiState.update {
                    it.copy(
                        chatGroups = repo.fetchChatGroups(),
                        actionMessage = r.data
                    )
                }
            }
        }
    }

    fun openDirectPeer(peerId: Int) {
        _uiState.update { it.copy(activeDirectPeerId = peerId) }
        viewModelScope.launch {
            val (peers, dms) = repo.fetchDirectMessages(_uiState.value.session.user.id, _uiState.value.session.serverUrl)
            _uiState.update { it.copy(directPeers = peers, directMessages = dms) }
        }
    }

    fun sendDirectMessage(body: String) {
        val pid = _uiState.value.activeDirectPeerId ?: return
        if (body.isBlank()) return
        viewModelScope.launch {
            when (val r = repo.sendDirectMessage(pid, body.trim())) {
                is ApiResult.Failure -> _uiState.update { it.copy(errorMessage = r.message) }
                is ApiResult.Success -> {
                    val (peers, dms) = repo.fetchDirectMessages(_uiState.value.session.user.id, _uiState.value.session.serverUrl)
                    _uiState.update { it.copy(directPeers = peers, directMessages = dms) }
                }
            }
        }
    }

    fun signOut() {
        viewModelScope.launch {
            repo.logout()
            tokenStore.clearSession()
            _uiState.update { DirectorUiState(darkTheme = tokenStore.isDarkTheme(), session = SessionState(serverUrl = DEFAULT_SERVER_URL)) }
        }
    }

    companion object {
        const val DEFAULT_SERVER_URL = "https://schoolq-erp-api.onrender.com"
    }
}
