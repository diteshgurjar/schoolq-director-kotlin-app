package com.educore.director.data

import com.educore.core.model.ClassOption
import com.educore.core.model.NoticeItem
import com.educore.core.model.NotificationItem
import com.educore.core.model.SectionOption
import com.educore.core.model.SessionState
import com.educore.core.network.ApiClient
import com.educore.core.network.ApiResult
import com.educore.core.security.optArr
import com.educore.core.security.optBoolSafe
import com.educore.core.security.optDbl
import com.educore.core.security.optIntSafe
import com.educore.core.security.optStr
import org.json.JSONArray
import org.json.JSONObject

class DirectorRepository(private val api: ApiClient) {

    suspend fun loginWithPassword(serverUrl: String, identifier: String, password: String): ApiResult<SessionState> =
        api.login(serverUrl, identifier, password, "admin")

    suspend fun fetchDashboard(): ApiResult<Triple<DirectorKpis, List<NoticeItem>, List<ExamDetailRow>>> =
        when (val res = api.getJson("admin.php?action=dashboard")) {
            is ApiResult.Failure -> res
            is ApiResult.Success -> {
                val k = res.data.optJSONObject("kpis") ?: JSONObject()
                val fin = res.data.optJSONObject("finance") ?: JSONObject()
                val kpis = DirectorKpis(
                    totalStudents = k.optIntSafe("total_students"),
                    studentsPresentToday = k.optIntSafe("students_present_today"),
                    studentsAbsentToday = k.optIntSafe("students_absent_today"),
                    studentAttendancePct = k.optDbl("student_attendance_pct"),
                    totalStaff = k.optIntSafe("total_staff"),
                    totalTeachers = k.optIntSafe("total_teachers"),
                    staffPresentToday = k.optIntSafe("staff_present_today"),
                    staffAwayToday = k.optIntSafe("staff_away_today"),
                    staffAttendancePct = k.optDbl("staff_attendance_pct"),
                    feeToday = k.optDbl("fee_today"),
                    sessionFeeCollected = fin.optDbl("total_income", k.optDbl("fee_today")),
                    pendingFees = k.optDbl("pending_fees"),
                    busesLive = k.optIntSafe("buses_live"),
                    totalBuses = k.optIntSafe("total_buses"),
                    visitorsInside = k.optIntSafe("visitors_inside"),
                    pendingLeaves = k.optIntSafe("pending_leaves"),
                    newAdmissions = k.optIntSafe("new_admissions")
                )
                val nArr = res.data.optArr("recent_notices")
                val notices = List(nArr.length()) { i ->
                    val o = nArr.optJSONObject(i) ?: JSONObject()
                    NoticeItem(
                        id = o.optIntSafe("id"),
                        title = o.optStr("title"),
                        body = o.optStr("body"),
                        audience = o.optStr("category", "All"),
                        publishAt = o.optStr("publish_at")
                    )
                }
                val exArr = res.data.optArr("upcoming_exams")
                val exams = List(exArr.length()) { i ->
                    val e = exArr.optJSONObject(i) ?: JSONObject()
                    ExamDetailRow(
                        id = e.optIntSafe("id"),
                        name = e.optStr("name"),
                        examType = e.optStr("exam_type"),
                        startDate = e.optStr("start_date"),
                        endDate = e.optStr("end_date"),
                        isPublished = e.optBoolSafe("is_published")
                    )
                }
                ApiResult.Success(Triple(kpis, notices, exams))
            }
        }

    suspend fun fetchFeeDefaulters(): List<FeeDefaulterRow> {
        val r = api.getJson("principal.php?action=fee_defaulters")
        if (r !is ApiResult.Success) return emptyList()
        val arr = r.data.optArr("defaulters")
        return List(arr.length()) { i ->
            val o = arr.optJSONObject(i) ?: JSONObject()
            val due = o.optDbl("due_total", o.optDbl("due_amount"))
            FeeDefaulterRow(
                studentFeeId = o.optIntSafe("student_fee_id", o.optIntSafe("id")),
                studentId = o.optIntSafe("student_id"),
                studentName = o.optStr("full_name", o.optStr("student_name")),
                admissionNo = o.optStr("admission_no"),
                className = o.optStr("class_name"),
                sectionName = o.optStr("section_name"),
                feeTitle = o.optStr("fee_title", o.optStr("title", "Pending Fee")),
                totalAmount = o.optDbl("amount", due),
                paidAmount = o.optDbl("paid_amount"),
                dueAmount = due,
                phone = o.optStr("contact_phone", o.optStr("phone"))
            )
        }
    }

    suspend fun collectFee(studentFeeId: Int, amountPaid: Double, mode: String, ref: String): ApiResult<String> {
        val p = JSONObject()
            .put("student_fee_id", studentFeeId)
            .put("amount_paid", amountPaid)
            .put("payment_mode", mode)
            .put("transaction_ref", ref)
        return when (val r = api.postJson("principal.php?action=collect_fee", p)) {
            is ApiResult.Failure -> r
            is ApiResult.Success -> ApiResult.Success(r.data.optStr("message", "Fee deposited successfully."))
        }
    }

    suspend fun fetchStudents(query: String = ""): List<DirectorStudentRow> {
        val q = java.net.URLEncoder.encode(query.trim(), "UTF-8")
        val r = api.getJson("admin.php?action=students&q=$q")
        if (r !is ApiResult.Success) return emptyList()
        val arr = r.data.optArr("students")
        return List(arr.length()) { i ->
            val s = arr.optJSONObject(i) ?: JSONObject()
            DirectorStudentRow(
                id = s.optIntSafe("id"),
                admissionNo = s.optStr("admission_no"),
                rollNo = s.optStr("roll_no"),
                fullName = s.optStr("full_name"),
                className = s.optStr("class_name"),
                sectionName = s.optStr("section_name"),
                guardianName = s.optStr("father_name", s.optStr("guardian_name")),
                phone = s.optStr("parent_phone", s.optStr("phone")),
                photoUrl = s.optStr("photo_url"),
                pendingFee = s.optDbl("pending_fee"),
                attendancePct = s.optDbl("attendance_pct", 100.0)
            )
        }
    }

    suspend fun fetchStaffAttendance(date: String): List<StaffAttendanceRow> {
        val r = api.getJson("admin.php?action=staff_attendance_list&date=$date")
        if (r !is ApiResult.Success) return emptyList()
        val arr = r.data.optArr("staff")
        return List(arr.length()) { i ->
            val s = arr.optJSONObject(i) ?: JSONObject()
            StaffAttendanceRow(
                staffId = s.optIntSafe("id", s.optIntSafe("staff_id")),
                employeeId = s.optStr("employee_id"),
                fullName = s.optStr("full_name"),
                roleLabel = s.optStr("designation", s.optStr("role_type", "Staff")),
                department = s.optStr("department"),
                status = s.optStr("attendance_status", s.optStr("status", "not_marked")),
                checkInTime = s.optStr("check_in_time", "-"),
                photoUrl = s.optStr("photo_url")
            )
        }
    }

    suspend fun markStaffAttendance(date: String, records: List<Pair<Int, String>>): ApiResult<String> {
        val arr = JSONArray()
        records.forEach { (sid, st) ->
            arr.put(JSONObject().put("staff_id", sid).put("status", st))
        }
        val p = JSONObject().put("date", date).put("records", arr)
        return when (val r = api.postJson("admin.php?action=mark_staff_attendance", p)) {
            is ApiResult.Failure -> r
            is ApiResult.Success -> ApiResult.Success(r.data.optStr("message", "Staff attendance saved."))
        }
    }

    suspend fun fetchPendingLeaves(status: String = "pending"): List<LeaveApprovalRow> {
        val r = api.getJson("principal.php?action=leaves&status=$status")
        if (r !is ApiResult.Success) return emptyList()
        val arr = r.data.optArr("leaves")
        return List(arr.length()) { i ->
            val l = arr.optJSONObject(i) ?: JSONObject()
            LeaveApprovalRow(
                id = l.optIntSafe("id"),
                fullName = l.optStr("full_name"),
                role = l.optStr("role"),
                leaveType = l.optStr("leave_type", "Leave"),
                fromDate = l.optStr("from_date"),
                toDate = l.optStr("to_date"),
                reason = l.optStr("reason"),
                status = l.optStr("status", "pending")
            )
        }
    }

    suspend fun addExpense(category: String, title: String, amount: Double, notes: String): ApiResult<String> {
        val p = JSONObject()
            .put("category", category)
            .put("title", title)
            .put("amount", amount)
            .put("notes", notes)
        return when (val r = api.postJson("principal.php?action=add_expense", p)) {
            is ApiResult.Failure -> r
            is ApiResult.Success -> ApiResult.Success(r.data.optStr("message", "Expense recorded."))
        }
    }

    suspend fun updateAdmissionStatus(id: Int, status: String, notes: String): ApiResult<String> {
        val p = JSONObject()
            .put("id", id)
            .put("status", status)
            .put("follow_up_notes", notes)
        return when (val r = api.postJson("principal.php?action=update_admission", p)) {
            is ApiResult.Failure -> r
            is ApiResult.Success -> ApiResult.Success(r.data.optStr("message", "Admission updated."))
        }
    }

    suspend fun publishNotice(title: String, content: String, audience: String): ApiResult<String> {
        val p = JSONObject()
            .put("title", title)
            .put("content", content)
            .put("target_audience", audience)
            .put("category", "general")
        return when (val r = api.postJson("teacher.php?action=post_notice", p)) {
            is ApiResult.Failure -> r
            is ApiResult.Success -> ApiResult.Success(r.data.optStr("message", "Notice published."))
        }
    }

    suspend fun reviewLeave(leaveId: Int, decision: String): ApiResult<String> {
        val p = JSONObject().put("leave_id", leaveId).put("decision", decision)
        return when (val r = api.postJson("principal.php?action=review_leave", p)) {
            is ApiResult.Failure -> r
            is ApiResult.Success -> ApiResult.Success(r.data.optStr("message", "Leave $decision."))
        }
    }

    suspend fun fetchFinanceSummary(): FinanceSummaryData {
        val r = api.getJson("principal.php?action=finance_summary")
        if (r !is ApiResult.Success) return FinanceSummaryData()
        val s = r.data.optJSONObject("summary") ?: r.data
        val expArr = r.data.optArr("expenses")
        val expenses = List(expArr.length()) { i ->
            val e = expArr.optJSONObject(i) ?: JSONObject()
            ExpenseRow(
                id = e.optIntSafe("id"),
                title = e.optStr("title"),
                category = e.optStr("category"),
                amount = e.optDbl("amount"),
                expenseDate = e.optStr("expense_date")
            )
        }
        return FinanceSummaryData(
            totalIncome = s.optDbl("total_income", s.optDbl("fee_collected")),
            totalExpense = s.optDbl("total_expense", s.optDbl("expenses")),
            netBalance = s.optDbl("net_balance"),
            recentExpenses = expenses
        )
    }

    suspend fun fetchAdmissions(): List<AdmissionLeadRow> {
        val r = api.getJson("principal.php?action=admissions")
        if (r !is ApiResult.Success) return emptyList()
        val arr = r.data.optArr("applications").let { if (it.length() > 0) it else r.data.optArr("admissions") }
        return List(arr.length()) { i ->
            val a = arr.optJSONObject(i) ?: JSONObject()
            AdmissionLeadRow(
                id = a.optIntSafe("id"),
                studentName = a.optStr("student_name", a.optStr("full_name")),
                appliedClass = a.optStr("class_name", a.optStr("applying_for_class")),
                parentName = a.optStr("father_name", a.optStr("parent_name")),
                phone = a.optStr("phone"),
                status = a.optStr("status", "new")
            )
        }
    }

    suspend fun fetchBuses(): List<BusStatusRow> {
        val r = api.getJson("common.php?action=bus_live")
        if (r !is ApiResult.Success) return emptyList()
        val arr = r.data.optArr("buses")
        return List(arr.length()) { i ->
            val b = arr.optJSONObject(i) ?: JSONObject()
            BusStatusRow(
                id = b.optIntSafe("id"),
                busNumber = b.optStr("bus_number", "Bus"),
                routeName = b.optStr("route_name", "Assigned Route"),
                driverName = b.optStr("driver_name", "Driver"),
                driverPhone = b.optStr("driver_phone"),
                tripStatus = b.optStr("trip_status", "idle")
            )
        }
    }

    suspend fun fetchNotices(): List<NoticeItem> {
        val r = api.getJson("common.php?action=notices")
        if (r !is ApiResult.Success) return emptyList()
        val arr = r.data.optArr("notices")
        return List(arr.length()) { i ->
            val n = arr.optJSONObject(i) ?: JSONObject()
            NoticeItem(
                id = n.optIntSafe("id"),
                title = n.optStr("title"),
                body = n.optStr("content", n.optStr("body")),
                audience = n.optStr("target_audience", "all"),
                publishAt = n.optStr("publish_at")
            )
        }
    }

    suspend fun fetchNotifications(): List<NotificationItem> {
        val r = api.getJson("common.php?action=notifications")
        if (r !is ApiResult.Success) return emptyList()
        val arr = r.data.optArr("items").let { if (it.length() > 0) it else r.data.optArr("notifications") }
        return List(arr.length()) { i ->
            val n = arr.optJSONObject(i) ?: JSONObject()
            NotificationItem(
                id = n.optIntSafe("id"),
                title = n.optStr("title"),
                body = n.optStr("body"),
                category = n.optStr("category", "general"),
                isRead = n.optBoolSafe("is_read"),
                createdAt = n.optStr("created_at")
            )
        }
    }

    suspend fun fetchMeta(): Pair<List<ClassOption>, List<SectionOption>> {
        val boot = api.getJson("common.php?action=bootstrap")
        if (boot !is ApiResult.Success) return emptyList<ClassOption>() to emptyList()
        val cArr = boot.data.optArr("classes")
        val classes = List(cArr.length()) { i ->
            val o = cArr.optJSONObject(i) ?: JSONObject()
            ClassOption(o.optIntSafe("id"), o.optStr("name"), o.optStr("stream"))
        }
        val sArr = boot.data.optArr("sections")
        val sections = List(sArr.length()) { i ->
            val o = sArr.optJSONObject(i) ?: JSONObject()
            SectionOption(o.optIntSafe("id"), o.optIntSafe("class_id"), o.optStr("name"), o.optStr("class_name"))
        }
        return classes to sections
    }

    suspend fun fetchChatGroups(): List<DirectorChatGroupRow> {
        val r = api.getJson("chat.php?action=groups")
        if (r !is ApiResult.Success) return emptyList()
        val arr = r.data.optArr("groups")
        return List(arr.length()) { i ->
            val g = arr.optJSONObject(i) ?: JSONObject()
            DirectorChatGroupRow(
                id = g.optIntSafe("id"),
                name = g.optStr("name"),
                lastMessage = g.optStr("last_preview", g.optStr("last_message")),
                unreadCount = g.optIntSafe("unread_count"),
                dpPhotoUrl = g.optStr("dp_photo_url"),
                memberCount = g.optIntSafe("member_count"),
                groupType = g.optStr("group_type", "class"),
                allowStudentReply = g.optIntSafe("allow_student_reply", 1) == 1
            )
        }
    }

    suspend fun fetchGroupMessages(groupId: Int): List<DirectorChatMessageRow> {
        val r = api.getJson("chat.php?action=messages&group_id=$groupId")
        if (r !is ApiResult.Success) return emptyList()
        val arr = r.data.optArr("messages")
        return List(arr.length()) { i ->
            val m = arr.optJSONObject(i) ?: JSONObject()
            DirectorChatMessageRow(
                id = m.optIntSafe("id"),
                senderName = m.optStr("sender_name"),
                senderRole = m.optStr("sender_role_label", m.optStr("sender_role")),
                body = m.optStr("message_text", m.optStr("body")),
                createdAt = m.optStr("created_at"),
                isMine = m.optBoolSafe("is_mine"),
                senderPhotoUrl = m.optStr("sender_photo_url"),
                attachmentUrl = m.optStr("attachment_url"),
                attachmentFilename = m.optStr("attachment_filename"),
                attachmentType = m.optStr("attachment_type", "none"),
                canDelete = m.optBoolSafe("can_delete"),
                isDeleted = m.optBoolSafe("is_deleted")
            )
        }
    }

    suspend fun sendGroupMessage(
        groupId: Int,
        body: String,
        fileBytes: ByteArray? = null,
        fileName: String? = null,
        mimeType: String? = null
    ): ApiResult<Unit> {
        val res = if (fileBytes != null && fileBytes.isNotEmpty()) {
            api.postMultipart(
                "chat.php?action=send",
                mapOf("group_id" to groupId.toString(), "message_text" to body),
                "attachment",
                fileName ?: "attachment.jpg",
                fileBytes,
                mimeType ?: "image/jpeg"
            )
        } else {
            api.postJson("chat.php?action=send", JSONObject().put("group_id", groupId).put("message_text", body))
        }
        return when (res) {
            is ApiResult.Failure -> res
            is ApiResult.Success -> ApiResult.Success(Unit)
        }
    }

    suspend fun deleteGroupMessage(groupId: Int, msgId: Int): ApiResult<Unit> {
        return when (val r = api.postJson("chat.php?action=delete", JSONObject().put("group_id", groupId).put("msg_id", msgId))) {
            is ApiResult.Failure -> r
            is ApiResult.Success -> ApiResult.Success(Unit)
        }
    }

    suspend fun toggleGroupReply(groupId: Int, allow: Boolean): ApiResult<Unit> {
        return when (val r = api.postJson("chat.php?action=toggle_reply", JSONObject().put("group_id", groupId).put("allow_student_reply", if (allow) 1 else 0))) {
            is ApiResult.Failure -> r
            is ApiResult.Success -> ApiResult.Success(Unit)
        }
    }

    suspend fun createChatGroup(
        name: String,
        groupType: String,
        classId: Int,
        sectionId: Int,
        allowStudentReply: Boolean,
        addClassStudents: Boolean,
        memberUserIds: List<Int>,
        dpPhotoBytes: ByteArray? = null
    ): ApiResult<String> {
        val fields = buildMap {
            put("name", name)
            put("group_type", groupType)
            if (classId > 0) put("class_id", classId.toString())
            if (sectionId > 0) put("section_id", sectionId.toString())
            put("allow_student_reply", if (allowStudentReply) "1" else "0")
            if (addClassStudents) put("add_class_students", "1")
            if (memberUserIds.isNotEmpty()) put("member_user_ids", JSONArray(memberUserIds).toString())
        }
        val res = if (dpPhotoBytes != null && dpPhotoBytes.isNotEmpty()) {
            api.postMultipart("chat.php?action=create_group", fields, "dp_photo", "group_dp_${System.currentTimeMillis()}.jpg", dpPhotoBytes, "image/jpeg")
        } else {
            val payload = JSONObject().apply {
                put("name", name)
                put("group_type", groupType)
                if (classId > 0) put("class_id", classId)
                if (sectionId > 0) put("section_id", sectionId)
                put("allow_student_reply", if (allowStudentReply) 1 else 0)
                if (addClassStudents) put("add_class_students", 1)
                if (memberUserIds.isNotEmpty()) put("member_user_ids", JSONArray(memberUserIds))
            }
            api.postJson("chat.php?action=create_group", payload)
        }
        return when (res) {
            is ApiResult.Failure -> res
            is ApiResult.Success -> ApiResult.Success("Group '${res.data.optStr("name", name)}' created (${res.data.optIntSafe("member_count")} members).")
        }
    }

    suspend fun fetchDirectMessages(currentUserId: Int, baseServerUrl: String): Pair<List<DirectorDirectPeerRow>, List<DirectorDirectMessageRow>> {
        val r = api.getJson("common.php?action=messages")
        if (r !is ApiResult.Success) return emptyList<DirectorDirectPeerRow>() to emptyList()
        val msgArr = r.data.optArr("messages")
        val msgs = List(msgArr.length()) { i ->
            val m = msgArr.optJSONObject(i) ?: JSONObject()
            val sid = m.optIntSafe("sender_id")
            DirectorDirectMessageRow(
                id = m.optIntSafe("id"),
                senderId = sid,
                receiverId = m.optIntSafe("receiver_id"),
                senderName = m.optStr("sender_name"),
                body = m.optStr("body"),
                createdAt = m.optStr("created_at"),
                isMine = sid == currentUserId
            )
        }.reversed()

        val recArr = r.data.optArr("allowed_recipients").let {
            if (it.length() > 0) it else r.data.optArr("recipients")
        }
        val peers = List(recArr.length()) { i ->
            val p = recArr.optJSONObject(i) ?: JSONObject()
            val uid = p.optIntSafe("id")
            val rawPhoto = p.optStr("staff_photo").ifBlank { p.optStr("avatar") }
            val photoUrl = when {
                rawPhoto.startsWith("http", ignoreCase = true) -> rawPhoto
                rawPhoto.isNotBlank() && !rawPhoto.equals("null", true) -> "${baseServerUrl.trimEnd('/')}/${rawPhoto.trimStart('/')}"
                else -> ""
            }
            val lastMsg = msgs.lastOrNull { it.senderId == uid || it.receiverId == uid }
            DirectorDirectPeerRow(
                userId = uid,
                fullName = p.optStr("full_name"),
                role = p.optStr("role").replace('_', ' ').replaceFirstChar { it.uppercase() },
                photoUrl = photoUrl,
                lastMessage = lastMsg?.body.orEmpty(),
                lastAt = lastMsg?.createdAt.orEmpty()
            )
        }.sortedByDescending { it.lastAt }
        return peers to msgs
    }

    suspend fun sendDirectMessage(receiverId: Int, body: String): ApiResult<Unit> {
        val p = JSONObject().put("receiver_id", receiverId).put("subject", "Direct Message").put("body", body)
        return when (val r = api.postJson("common.php?action=send_message", p)) {
            is ApiResult.Failure -> r
            is ApiResult.Success -> ApiResult.Success(Unit)
        }
    }

    suspend fun logout() {
        api.postJson("auth.php?action=logout")
    }
}
