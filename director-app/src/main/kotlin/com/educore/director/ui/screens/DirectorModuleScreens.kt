package com.educore.director.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ReceiptLong
import androidx.compose.material.icons.automirrored.outlined.Send
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.Call
import androidx.compose.material.icons.outlined.CameraAlt
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.CurrencyRupee
import androidx.compose.material.icons.outlined.DarkMode
import androidx.compose.material.icons.outlined.DirectionsBus
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.LockOpen
import androidx.compose.material.icons.outlined.PhotoLibrary
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.educore.director.data.DirectorStudentRow
import com.educore.director.data.FeeDefaulterRow
import com.educore.director.ui.DirectorUiState
import com.educore.director.ui.DirectorViewModel
import com.educore.director.ui.components.DirectorCard
import com.educore.director.ui.components.DirectorInitialsAvatar
import com.educore.director.ui.components.DirectorPillBadge
import com.educore.director.ui.components.DirectorSegmentedTabs
import com.educore.director.ui.components.DirectorTopHeader
import com.educore.director.ui.theme.DirectorPalette
import com.educore.director.ui.theme.LocalDirectorColors

@Composable
fun DirectorFeeDepositScreen(state: DirectorUiState, vm: DirectorViewModel, onBack: () -> Unit) {
    val d = LocalDirectorColors.current
    var query by remember { mutableStateOf("") }
    var collectTarget by remember { mutableStateOf<FeeDefaulterRow?>(null) }

    val filtered = remember(state.feeDefaulters, query) {
        val q = query.trim()
        if (q.isBlank()) state.feeDefaulters
        else state.feeDefaulters.filter {
            it.studentName.contains(q, true) || it.admissionNo.contains(q, true) || it.className.contains(q, true)
        }
    }

    Column(modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        DirectorTopHeader(title = "Fee Deposit", subtitle = "Pending Invoices & Quick Collection", showBack = true, onBack = onBack)
        Column(modifier = Modifier.fillMaxSize().padding(12.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            DirectorCard(modifier = Modifier.fillMaxWidth(), padding = 12.dp) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Column {
                        Text("Today Collected", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text("Rs ${state.kpis.feeToday.toInt()}", fontSize = 16.sp, fontWeight = FontWeight.ExtraBold, color = d.presentFg)
                    }
                    Column(horizontalAlignment = Alignment.End) {
                        Text("Total Pending", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text("Rs ${state.kpis.pendingFees.toInt()}", fontSize = 16.sp, fontWeight = FontWeight.ExtraBold, color = d.absentFg)
                    }
                }
            }

            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                placeholder = { Text("Search student, admission no, class...") },
                leadingIcon = { Icon(Icons.Outlined.Search, null) },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            )
            LazyColumn(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                if (filtered.isEmpty()) {
                    item {
                        DirectorCard(modifier = Modifier.fillMaxWidth()) {
                            Text("No pending fee records match your search.", fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                } else {
                    items(filtered, key = { it.studentFeeId }) { row ->
                        DirectorCard(modifier = Modifier.fillMaxWidth()) {
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                Column(Modifier.weight(1f)) {
                                    Text(row.studentName, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                    Text("${row.className}-${row.sectionName} · Adm: ${row.admissionNo}", fontSize = 11.5.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    Text(row.feeTitle, fontSize = 12.sp, color = MaterialTheme.colorScheme.primary)
                                }
                                DirectorPillBadge("Due Rs ${row.dueAmount.toInt()}", d.absentFg, d.absentBg)
                            }
                            Spacer(Modifier.height(8.dp))
                            Button(
                                onClick = { collectTarget = row },
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = d.presentFg),
                                modifier = Modifier.fillMaxWidth().height(40.dp)
                            ) {
                                Icon(Icons.Outlined.CurrencyRupee, null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("Collect Fee", fontWeight = FontWeight.Bold, fontSize = 12.5.sp)
                            }
                        }
                    }
                }
            }
        }
    }

    collectTarget?.let { target ->
        var amountStr by remember(target.studentFeeId) { mutableStateOf(target.dueAmount.toInt().toString()) }
        var mode by remember { mutableStateOf("cash") }
        var ref by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { collectTarget = null },
            title = { Text("Deposit Fee — ${target.studentName}", fontWeight = FontWeight.Bold, fontSize = 15.5.sp) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("${target.feeTitle} · Pending: Rs ${target.dueAmount.toInt()}", fontSize = 12.5.sp)
                    OutlinedTextField(
                        value = amountStr,
                        onValueChange = { amountStr = it },
                        label = { Text("Amount (Rs)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf("cash", "upi", "card").forEach { m ->
                            OutlinedButton(
                                onClick = { mode = m },
                                colors = ButtonDefaults.outlinedButtonColors(containerColor = if (mode == m) d.infoBg else Color.Transparent),
                                modifier = Modifier.weight(1f)
                            ) { Text(m.uppercase(), fontSize = 11.5.sp, fontWeight = FontWeight.Bold) }
                        }
                    }
                    if (mode != "cash") {
                        OutlinedTextField(value = ref, onValueChange = { ref = it }, label = { Text("Transaction Ref") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    }
                }
            },
            confirmButton = {
                Button(onClick = {
                    val amt = amountStr.toDoubleOrNull() ?: 0.0
                    if (amt > 0) vm.collectFee(target.studentFeeId, amt, mode, ref)
                    collectTarget = null
                }) { Text("Confirm Deposit") }
            },
            dismissButton = { TextButton(onClick = { collectTarget = null }) { Text("Cancel") } }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DirectorStudentsScreen(state: DirectorUiState, vm: DirectorViewModel, onBack: () -> Unit) {
    val d = LocalDirectorColors.current
    val ctx = LocalContext.current
    var inspectedStudent by remember { mutableStateOf<DirectorStudentRow?>(null) }

    Column(modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        DirectorTopHeader(title = "Students Directory", subtitle = "${state.students.size} students loaded", showBack = true, onBack = onBack)
        Column(modifier = Modifier.fillMaxSize().padding(12.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            OutlinedTextField(
                value = state.studentSearchQuery,
                onValueChange = { vm.searchStudents(it) },
                placeholder = { Text("Search name, roll no, admission no...") },
                leadingIcon = { Icon(Icons.Outlined.Search, null) },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            )
            LazyColumn(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                items(state.students, key = { it.id }) { s ->
                    DirectorCard(modifier = Modifier.fillMaxWidth(), padding = 12.dp, onClick = { inspectedStudent = s }) {
                        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                            DirectorInitialsAvatar(name = s.fullName, size = 44.dp, photoUrl = s.photoUrl)
                            Spacer(Modifier.width(10.dp))
                            Column(Modifier.weight(1f)) {
                                Text(s.fullName, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                Text("${s.className}-${s.sectionName} · Roll ${s.rollNo} · Adm ${s.admissionNo}", fontSize = 11.5.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                if (s.guardianName.isNotBlank()) Text("Parent: ${s.guardianName}", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            DirectorPillBadge("${s.attendancePct.toInt()}%", d.presentFg, d.presentBg)
                        }
                    }
                }
            }
        }
    }

    inspectedStudent?.let { stu ->
        ModalBottomSheet(onDismissRequest = { inspectedStudent = null }) {
            Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 18.dp).padding(bottom = 26.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    DirectorInitialsAvatar(name = stu.fullName, size = 58.dp, photoUrl = stu.photoUrl)
                    Spacer(Modifier.width(12.dp))
                    Column(Modifier.weight(1f)) {
                        Text(stu.fullName, fontWeight = FontWeight.ExtraBold, fontSize = 17.sp)
                        Text("${stu.className}-${stu.sectionName} · Roll ${stu.rollNo}", fontSize = 12.5.sp, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.SemiBold)
                        Text("Admission No: ${stu.admissionNo}", fontSize = 11.5.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
                HorizontalDivider(color = d.cardBorder)
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Column { Text("Attendance", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant); Text("${stu.attendancePct.toInt()}%", fontWeight = FontWeight.Bold, color = d.presentFg, fontSize = 15.sp) }
                    Column(horizontalAlignment = Alignment.End) { Text("Pending Fees", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant); Text("Rs ${stu.pendingFee.toInt()}", fontWeight = FontWeight.Bold, color = if (stu.pendingFee > 0) d.absentFg else d.presentFg, fontSize = 15.sp) }
                }
                if (stu.guardianName.isNotBlank() || stu.phone.isNotBlank()) {
                    DirectorCard(modifier = Modifier.fillMaxWidth(), padding = 12.dp, containerColor = d.mutedTileBg) {
                        Text("Parent / Guardian: ${stu.guardianName.ifBlank { "-" }}", fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                        if (stu.phone.isNotBlank()) Text("Phone: ${stu.phone}", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
                if (stu.phone.isNotBlank()) {
                    Button(
                        onClick = {
                            runCatching { ctx.startActivity(Intent(Intent.ACTION_DIAL, Uri.parse("tel:${stu.phone}"))) }
                        },
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = DirectorPalette.NavyPrimary),
                        modifier = Modifier.fillMaxWidth().height(46.dp)
                    ) {
                        Icon(Icons.Outlined.Call, null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Call Parent", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Composable
fun DirectorStaffAttendanceScreen(state: DirectorUiState, vm: DirectorViewModel, onBack: () -> Unit) {
    val d = LocalDirectorColors.current
    var filter by remember { mutableStateOf("All") }
    var search by remember { mutableStateOf("") }

    val presentCnt = state.staffAttendance.count { it.status.equals("present", true) }
    val absentCnt = state.staffAttendance.count { it.status.equals("absent", true) }
    val leaveCnt = state.staffAttendance.count { it.status.equals("on_leave", true) }

    val shown = remember(state.staffAttendance, filter, search) {
        state.staffAttendance.filter { st ->
            val okFilter = when (filter) {
                "Present" -> st.status.equals("present", true)
                "Absent" -> st.status.equals("absent", true)
                "Leave" -> st.status.equals("on_leave", true)
                else -> true
            }
            val okSearch = search.isBlank() || st.fullName.contains(search, true) || st.roleLabel.contains(search, true)
            okFilter && okSearch
        }
    }

    Column(modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        DirectorTopHeader(title = "Staff & Teacher Attendance", subtitle = "Date: ${state.staffAttendanceDate}", showBack = true, onBack = onBack)
        Column(modifier = Modifier.fillMaxSize().padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            DirectorCard(modifier = Modifier.fillMaxWidth(), padding = 10.dp) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceAround) {
                    Text("Present: $presentCnt", fontWeight = FontWeight.Bold, fontSize = 12.sp, color = d.presentFg)
                    Text("Absent: $absentCnt", fontWeight = FontWeight.Bold, fontSize = 12.sp, color = d.absentFg)
                    Text("Leave: $leaveCnt", fontWeight = FontWeight.Bold, fontSize = 12.sp, color = d.warningFg)
                }
            }
            OutlinedTextField(
                value = search,
                onValueChange = { search = it },
                placeholder = { Text("Search teacher or staff...") },
                leadingIcon = { Icon(Icons.Outlined.Search, null) },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            )
            Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("All", "Present", "Absent", "Leave").forEach { tag ->
                    FilterChip(selected = filter == tag, onClick = { filter = tag }, label = { Text(tag, fontSize = 12.sp) })
                }
            }
            LazyColumn(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                items(shown, key = { it.staffId }) { st ->
                    DirectorCard(modifier = Modifier.fillMaxWidth(), padding = 12.dp) {
                        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                            DirectorInitialsAvatar(name = st.fullName, size = 42.dp, photoUrl = st.photoUrl)
                            Spacer(Modifier.width(10.dp))
                            Column(Modifier.weight(1f)) {
                                Text(st.fullName, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                Text("${st.roleLabel} · In: ${st.checkInTime}", fontSize = 11.5.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            val isPres = st.status.equals("present", true)
                            DirectorPillBadge(
                                st.status.replace('_', ' ').uppercase(),
                                if (isPres) d.presentFg else d.warningFg,
                                if (isPres) d.presentBg else d.warningBg
                            )
                        }
                        Spacer(Modifier.height(8.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                            OutlinedButton(onClick = { vm.markSingleStaffStatus(st.staffId, "present") }, modifier = Modifier.weight(1f).height(36.dp)) {
                                Text("Present", fontSize = 11.5.sp, color = d.presentFg, fontWeight = FontWeight.Bold)
                            }
                            OutlinedButton(onClick = { vm.markSingleStaffStatus(st.staffId, "absent") }, modifier = Modifier.weight(1f).height(36.dp)) {
                                Text("Absent", fontSize = 11.5.sp, color = d.absentFg, fontWeight = FontWeight.Bold)
                            }
                            OutlinedButton(onClick = { vm.markSingleStaffStatus(st.staffId, "on_leave") }, modifier = Modifier.weight(1f).height(36.dp)) {
                                Text("Leave", fontSize = 11.5.sp, color = d.warningFg, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun DirectorApprovalsScreen(state: DirectorUiState, vm: DirectorViewModel) {
    val d = LocalDirectorColors.current
    Column(modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        DirectorTopHeader(title = "Approvals & Leaves", subtitle = "${state.pendingLeaves.size} pending requests", showBack = false)
        LazyColumn(contentPadding = PaddingValues(12.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            if (state.pendingLeaves.isEmpty()) {
                item {
                    DirectorCard(modifier = Modifier.fillMaxWidth()) {
                        Text("All Caught Up!", fontWeight = FontWeight.Bold, fontSize = 15.sp)
                        Text("No pending leave or approval requests right now.", fontSize = 12.5.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            } else {
                items(state.pendingLeaves, key = { it.id }) { lr ->
                    DirectorCard(modifier = Modifier.fillMaxWidth()) {
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Column(Modifier.weight(1f)) {
                                Text(lr.fullName, fontWeight = FontWeight.Bold, fontSize = 14.5.sp)
                                Text("${lr.role.uppercase()} · ${lr.leaveType}", fontSize = 11.5.sp, color = MaterialTheme.colorScheme.primary)
                            }
                            DirectorPillBadge("${lr.fromDate} → ${lr.toDate}", d.infoFg, d.infoBg)
                        }
                        Spacer(Modifier.height(6.dp))
                        Text(lr.reason, fontSize = 12.5.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Spacer(Modifier.height(10.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                            OutlinedButton(
                                onClick = { vm.reviewLeave(lr.id, "reject") },
                                modifier = Modifier.weight(1f).height(40.dp),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Icon(Icons.Outlined.Close, null, tint = d.absentFg, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("Reject", color = d.absentFg, fontWeight = FontWeight.Bold)
                            }
                            Button(
                                onClick = { vm.reviewLeave(lr.id, "approve") },
                                colors = ButtonDefaults.buttonColors(containerColor = d.presentFg),
                                modifier = Modifier.weight(1f).height(40.dp),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Icon(Icons.Outlined.Check, null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("Approve", fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun DirectorExamDetailsScreen(state: DirectorUiState, onBack: () -> Unit) {
    val d = LocalDirectorColors.current
    Column(modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        DirectorTopHeader(title = "Exam Details", subtitle = "View-Only Schedule & Status", showBack = true, onBack = onBack)
        LazyColumn(contentPadding = PaddingValues(12.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            item {
                Surface(color = d.infoBg, shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth()) {
                    Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Outlined.Info, null, tint = d.infoFg, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("Exams are created & published from the Web/Desktop Admin Panel. View-only schedule is shown here.", fontSize = 12.sp, color = d.infoFg)
                    }
                }
            }
            if (state.upcomingExams.isEmpty()) {
                item {
                    DirectorCard(modifier = Modifier.fillMaxWidth()) {
                        Text("No Upcoming Exams", fontWeight = FontWeight.Bold, fontSize = 14.5.sp)
                        Text("Scheduled exams will appear here once created in the Admin Panel.", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            } else {
                items(state.upcomingExams, key = { it.id }) { ex ->
                    DirectorCard(modifier = Modifier.fillMaxWidth()) {
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Column(Modifier.weight(1f)) {
                                Text(ex.name, fontWeight = FontWeight.Bold, fontSize = 14.5.sp)
                                Text("${ex.examType} · ${ex.startDate} to ${ex.endDate}", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            DirectorPillBadge(
                                if (ex.isPublished) "Published" else "Scheduled",
                                if (ex.isPublished) d.presentFg else d.infoFg,
                                if (ex.isPublished) d.presentBg else d.infoBg
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun DirectorTransportScreen(state: DirectorUiState, onBack: () -> Unit) {
    val d = LocalDirectorColors.current
    val ctx = LocalContext.current
    Column(modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        DirectorTopHeader(title = "Transport & Fleet", subtitle = "Active Buses: ${state.kpis.busesLive} / ${state.kpis.totalBuses}", showBack = true, onBack = onBack)
        LazyColumn(contentPadding = PaddingValues(12.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            item {
                DirectorCard(modifier = Modifier.fillMaxWidth()) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Outlined.DirectionsBus, null, tint = DirectorPalette.RoyalBlue, modifier = Modifier.size(34.dp))
                        Spacer(Modifier.width(12.dp))
                        Column {
                            Text("Live Fleet Summary", fontWeight = FontWeight.Bold, fontSize = 15.sp)
                            Text("${state.kpis.busesLive} buses on route · ${state.buses.size} active buses.", fontSize = 12.5.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
            }
            items(state.buses, key = { it.id }) { bus ->
                val isLive = bus.tripStatus.contains("en_route", true) || bus.tripStatus.equals("on_trip", true)
                DirectorCard(modifier = Modifier.fillMaxWidth(), padding = 12.dp) {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text(bus.busNumber, fontWeight = FontWeight.Bold, fontSize = 14.5.sp)
                            Text(bus.routeName, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text("Driver: ${bus.driverName}", fontSize = 11.5.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        DirectorPillBadge(
                            bus.tripStatus.replace('_', ' ').uppercase(),
                            if (isLive) d.presentFg else d.infoFg,
                            if (isLive) d.presentBg else d.infoBg
                        )
                    }
                    if (bus.driverPhone.isNotBlank()) {
                        Spacer(Modifier.height(8.dp))
                        OutlinedButton(
                            onClick = { runCatching { ctx.startActivity(Intent(Intent.ACTION_DIAL, Uri.parse("tel:${bus.driverPhone}"))) } },
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.fillMaxWidth().height(36.dp)
                        ) {
                            Icon(Icons.Outlined.Call, null, modifier = Modifier.size(15.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Call Driver (${bus.driverPhone})", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun DirectorFinanceScreen(state: DirectorUiState, vm: DirectorViewModel, onBack: () -> Unit) {
    val d = LocalDirectorColors.current
    val fin = state.financeSummary
    var showAddExp by remember { mutableStateOf(false) }

    Column(modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        DirectorTopHeader(
            title = "Finance & P&L",
            subtitle = "Income, Expenses & Net Balance",
            showBack = true,
            onBack = onBack,
            trailingContent = {
                TextButton(onClick = { showAddExp = true }) {
                    Icon(Icons.Outlined.Add, null, tint = Color.White, modifier = Modifier.size(16.dp))
                    Text("Expense", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                }
            }
        )
        LazyColumn(contentPadding = PaddingValues(12.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            item {
                DirectorCard(modifier = Modifier.fillMaxWidth()) {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Column { Text("Income", fontSize = 11.sp); Text("Rs ${fin.totalIncome.toInt()}", fontWeight = FontWeight.Bold, color = d.presentFg) }
                        Column { Text("Expenses", fontSize = 11.sp); Text("Rs ${fin.totalExpense.toInt()}", fontWeight = FontWeight.Bold, color = d.absentFg) }
                        Column { Text("Net", fontSize = 11.sp); Text("Rs ${fin.netBalance.toInt()}", fontWeight = FontWeight.Bold, color = DirectorPalette.RoyalBlue) }
                    }
                }
            }
            items(fin.recentExpenses, key = { it.id }) { exp ->
                DirectorCard(modifier = Modifier.fillMaxWidth(), padding = 12.dp) {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Column { Text(exp.title, fontWeight = FontWeight.Bold, fontSize = 13.5.sp); Text("${exp.category} · ${exp.expenseDate}", fontSize = 11.5.sp, color = MaterialTheme.colorScheme.onSurfaceVariant) }
                        Text("-Rs ${exp.amount.toInt()}", fontWeight = FontWeight.Bold, color = d.absentFg)
                    }
                }
            }
        }
    }

    if (showAddExp) {
        var title by remember { mutableStateOf("") }
        var category by remember { mutableStateOf("Operations") }
        var amountStr by remember { mutableStateOf("") }
        var notes by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showAddExp = false },
            title = { Text("Record Expense", fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Title *") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = category, onValueChange = { category = it }, label = { Text("Category") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = amountStr, onValueChange = { amountStr = it }, label = { Text("Amount (Rs) *") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = notes, onValueChange = { notes = it }, label = { Text("Notes") }, modifier = Modifier.fillMaxWidth())
                }
            },
            confirmButton = {
                Button(onClick = {
                    val amt = amountStr.toDoubleOrNull() ?: 0.0
                    if (title.isNotBlank() && amt > 0) vm.addExpense(category, title, amt, notes)
                    showAddExp = false
                }) { Text("Save") }
            },
            dismissButton = { TextButton(onClick = { showAddExp = false }) { Text("Cancel") } }
        )
    }
}

@Composable
fun DirectorAdmissionsScreen(state: DirectorUiState, vm: DirectorViewModel, onBack: () -> Unit) {
    val d = LocalDirectorColors.current
    Column(modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        DirectorTopHeader(title = "Admissions & Leads", subtitle = "${state.admissions.size} enquiries", showBack = true, onBack = onBack)
        LazyColumn(contentPadding = PaddingValues(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            items(state.admissions, key = { it.id }) { adm ->
                DirectorCard(modifier = Modifier.fillMaxWidth(), padding = 12.dp) {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Column(Modifier.weight(1f)) {
                            Text(adm.studentName, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                            Text("Class: ${adm.appliedClass} · Parent: ${adm.parentName} (${adm.phone})", fontSize = 11.5.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        DirectorPillBadge(adm.status.uppercase(), d.infoFg, d.infoBg)
                    }
                    Spacer(Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                        OutlinedButton(onClick = { vm.updateAdmissionStatus(adm.id, "follow_up") }, modifier = Modifier.weight(1f).height(34.dp)) {
                            Text("Follow Up", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }
                        Button(onClick = { vm.updateAdmissionStatus(adm.id, "approved") }, colors = ButtonDefaults.buttonColors(containerColor = d.presentFg), modifier = Modifier.weight(1f).height(34.dp)) {
                            Text("Approve", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun DirectorNoticesScreen(state: DirectorUiState, vm: DirectorViewModel, onBack: () -> Unit) {
    var tab by remember { mutableIntStateOf(0) }
    var showCreate by remember { mutableStateOf(false) }

    Column(modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        DirectorTopHeader(
            title = "Notices & Alerts",
            subtitle = "${state.notices.size} notices",
            showBack = true,
            onBack = onBack,
            trailingContent = {
                TextButton(onClick = { showCreate = true }) {
                    Icon(Icons.Outlined.Add, null, tint = Color.White, modifier = Modifier.size(16.dp))
                    Text("Publish", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                }
            }
        )
        Column(modifier = Modifier.fillMaxSize().padding(12.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            DirectorSegmentedTabs(listOf("Notices (${state.notices.size})", "Alerts (${state.notifications.size})"), tab, onSelect = { tab = it })
            LazyColumn(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                if (tab == 0) {
                    items(state.notices, key = { it.id }) { n ->
                        DirectorCard(modifier = Modifier.fillMaxWidth()) {
                            Text(n.title, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                            if (n.body.isNotBlank()) Text(n.body, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                } else {
                    items(state.notifications, key = { it.id }) { a ->
                        DirectorCard(modifier = Modifier.fillMaxWidth()) {
                            Text(a.title, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                            Text(a.body, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
            }
        }
    }

    if (showCreate) {
        var title by remember { mutableStateOf("") }
        var body by remember { mutableStateOf("") }
        var audience by remember { mutableStateOf("all") }
        AlertDialog(
            onDismissRequest = { showCreate = false },
            title = { Text("Publish Notice", fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Notice Title *") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = body, onValueChange = { body = it }, label = { Text("Message *") }, minLines = 3, modifier = Modifier.fillMaxWidth())
                    Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf("all", "staff", "students", "parents").forEach { aud ->
                            FilterChip(selected = audience == aud, onClick = { audience = aud }, label = { Text(aud.uppercase(), fontSize = 11.sp) })
                        }
                    }
                }
            },
            confirmButton = {
                Button(onClick = {
                    if (title.isNotBlank() && body.isNotBlank()) vm.publishNotice(title, body, audience)
                    showCreate = false
                }) { Text("Broadcast") }
            },
            dismissButton = { TextButton(onClick = { showCreate = false }) { Text("Cancel") } }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DirectorMessagesScreen(state: DirectorUiState, vm: DirectorViewModel) {
    val d = LocalDirectorColors.current
    val ctx = LocalContext.current
    val gid = state.activeChatGroupId
    val pid = state.activeDirectPeerId
    var tab by remember { mutableIntStateOf(0) } // 0=Groups, 1=Staff & Direct
    var staffSearch by remember { mutableStateOf("") }
    var showCreateGroup by remember { mutableStateOf(false) }
    var zoomPhotoUrl by remember { mutableStateOf<String?>(null) }

    val activeGroup = state.chatGroups.firstOrNull { it.id == gid }
    val activePeer = state.directPeers.firstOrNull { it.userId == pid }

    Column(modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        DirectorTopHeader(
            title = when {
                activeGroup != null -> activeGroup.name
                activePeer != null -> activePeer.fullName
                else -> "School Group Chat"
            },
            subtitle = when {
                activeGroup != null -> "${activeGroup.memberCount.coerceAtLeast(1)} members · ${if (activeGroup.allowStudentReply) "Replies On" else "Broadcast Only"}"
                activePeer != null -> "${activePeer.role} · Direct Chat"
                else -> "Manage Groups, Teachers & Students"
            },
            showBack = gid != null || pid != null,
            onBack = { vm.handleBackPress() },
            trailingContent = {
                when {
                    gid == null && pid == null -> {
                        TextButton(onClick = { showCreateGroup = true }) {
                            Icon(Icons.Outlined.Add, null, tint = Color.White, modifier = Modifier.size(16.dp))
                            Text("New Group", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                        }
                    }
                    activeGroup != null -> {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            IconButton(onClick = { vm.toggleGroupReply(activeGroup.id, !activeGroup.allowStudentReply) }) {
                                Icon(
                                    if (activeGroup.allowStudentReply) Icons.Outlined.LockOpen else Icons.Outlined.Lock,
                                    contentDescription = "Toggle Student Replies",
                                    tint = Color.White,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                            if (activeGroup.dpPhotoUrl.isNotBlank()) {
                                DirectorInitialsAvatar(name = activeGroup.name, size = 32.dp, photoUrl = activeGroup.dpPhotoUrl)
                            }
                        }
                    }
                }
            }
        )

        if (gid == null && pid == null) {
            Column(modifier = Modifier.fillMaxSize().padding(12.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                DirectorSegmentedTabs(
                    listOf("Groups (${state.chatGroups.size})", "Staff & Direct (${state.directPeers.size})"),
                    tab,
                    onSelect = { tab = it }
                )

                if (tab == 0) {
                    LazyColumn(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(state.chatGroups, key = { it.id }) { g ->
                            DirectorCard(modifier = Modifier.fillMaxWidth(), onClick = { vm.openChatGroup(g.id) }) {
                                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                                    DirectorInitialsAvatar(name = g.name, size = 46.dp, photoUrl = g.dpPhotoUrl)
                                    Spacer(Modifier.width(12.dp))
                                    Column(Modifier.weight(1f)) {
                                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                            Text(g.name, fontWeight = FontWeight.Bold, fontSize = 14.5.sp, modifier = Modifier.weight(1f))
                                            if (g.unreadCount > 0) DirectorPillBadge("${g.unreadCount}", Color.White, d.presentFg)
                                        }
                                        Spacer(Modifier.height(2.dp))
                                        Text(
                                            g.lastMessage.ifBlank { "${g.memberCount} members · ${g.groupType.uppercase()}" },
                                            fontSize = 12.sp,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            maxLines = 1
                                        )
                                    }
                                }
                            }
                        }
                    }
                } else {
                    OutlinedTextField(
                        value = staffSearch,
                        onValueChange = { staffSearch = it },
                        placeholder = { Text("Search teacher, staff or student...") },
                        leadingIcon = { Icon(Icons.Outlined.Search, null) },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth()
                    )
                    val shownPeers = remember(state.directPeers, staffSearch) {
                        val q = staffSearch.trim()
                        if (q.isBlank()) state.directPeers
                        else state.directPeers.filter { it.fullName.contains(q, true) || it.role.contains(q, true) }
                    }
                    LazyColumn(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(shownPeers, key = { it.userId }) { peer ->
                            DirectorCard(modifier = Modifier.fillMaxWidth(), onClick = { vm.openDirectPeer(peer.userId) }) {
                                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                                    DirectorInitialsAvatar(name = peer.fullName, size = 44.dp, photoUrl = peer.photoUrl)
                                    Spacer(Modifier.width(12.dp))
                                    Column(Modifier.weight(1f)) {
                                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                            Text(peer.fullName, fontWeight = FontWeight.Bold, fontSize = 14.sp, modifier = Modifier.weight(1f))
                                            DirectorPillBadge(peer.role, d.infoFg, d.infoBg)
                                        }
                                        Text(peer.lastMessage.ifBlank { "Tap to message" }, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        } else if (gid != null) {
            var txt by remember { mutableStateOf("") }
            var showAttachSheet by remember { mutableStateOf(false) }
            var pendingCamUri by remember { mutableStateOf<Uri?>(null) }

            val sendPickedUri: (Uri, Boolean) -> Unit = { uri, isPdf ->
                val rawBytes = runCatching { ctx.contentResolver.openInputStream(uri)?.use { it.readBytes() } }.getOrNull()
                if (rawBytes != null && rawBytes.isNotEmpty()) {
                    if (isPdf) {
                        vm.sendChatMessage(txt, rawBytes, "doc_${System.currentTimeMillis()}.pdf", "application/pdf")
                        txt = ""
                    } else {
                        val compressed = runCatching {
                            val bounds = android.graphics.BitmapFactory.Options().apply { inJustDecodeBounds = true }
                            android.graphics.BitmapFactory.decodeByteArray(rawBytes, 0, rawBytes.size, bounds)
                            var sample = 1
                            while (bounds.outWidth / sample > 1600 || bounds.outHeight / sample > 1600) sample *= 2
                            val b = android.graphics.BitmapFactory.decodeByteArray(rawBytes, 0, rawBytes.size, android.graphics.BitmapFactory.Options().apply { inSampleSize = sample }) ?: return@runCatching rawBytes
                            val out = java.io.ByteArrayOutputStream()
                            b.compress(android.graphics.Bitmap.CompressFormat.JPEG, 82, out)
                            b.recycle()
                            out.toByteArray()
                        }.getOrDefault(rawBytes)
                        vm.sendChatMessage(txt, compressed, "photo_${System.currentTimeMillis()}.jpg", "image/jpeg")
                        txt = ""
                    }
                }
            }

            val camLauncher = rememberLauncherForActivityResult(ActivityResultContracts.TakePicture()) { ok ->
                val u = pendingCamUri
                if (ok && u != null) sendPickedUri(u, false)
            }
            val launchCam: () -> Unit = {
                val dir = java.io.File(ctx.cacheDir, "dir_chat_cam").apply { mkdirs() }
                val f = java.io.File(dir, "chat_${System.currentTimeMillis()}.jpg")
                val u = androidx.core.content.FileProvider.getUriForFile(ctx, "${ctx.packageName}.fileprovider", f)
                pendingCamUri = u
                camLauncher.launch(u)
            }
            val camPermLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
                if (granted) launchCam()
            }
            val photoPicker = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { u ->
                if (u != null) sendPickedUri(u, false)
            }
            val pdfPicker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { u ->
                if (u != null) {
                    val mime = ctx.contentResolver.getType(u).orEmpty()
                    sendPickedUri(u, mime.contains("pdf", true))
                }
            }

            Column(Modifier.fillMaxSize().padding(10.dp)) {
                LazyColumn(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(state.chatMessages, key = { it.id }) { m ->
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = if (m.isMine) Arrangement.End else Arrangement.Start) {
                            Surface(
                                shape = RoundedCornerShape(
                                    topStart = 14.dp,
                                    topEnd = 14.dp,
                                    bottomStart = if (m.isMine) 14.dp else 4.dp,
                                    bottomEnd = if (m.isMine) 4.dp else 14.dp
                                ),
                                color = if (m.isMine) d.headerGradientEnd.copy(alpha = 0.12f) else MaterialTheme.colorScheme.surface,
                                border = BorderStroke(1.dp, d.cardBorder),
                                modifier = Modifier.fillMaxWidth(0.84f)
                            ) {
                                Column(Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                                            if (!m.isMine && m.senderPhotoUrl.isNotBlank()) {
                                                DirectorInitialsAvatar(name = m.senderName, size = 20.dp, photoUrl = m.senderPhotoUrl)
                                                Spacer(Modifier.width(5.dp))
                                            }
                                            Text(if (m.isMine) "You" else "${m.senderName} · ${m.senderRole}", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                                        }
                                        if (m.canDelete && !m.isDeleted) {
                                            IconButton(onClick = { vm.deleteChatMessage(m.id) }, modifier = Modifier.size(20.dp)) {
                                                Icon(Icons.Outlined.Close, null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(13.dp))
                                            }
                                        }
                                    }
                                    if (m.isDeleted) {
                                        Text("This message was deleted", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    } else {
                                        if (m.attachmentUrl.isNotBlank() && m.attachmentType == "image") {
                                            val bmp = com.educore.director.ui.components.rememberDirectorRemoteBitmap(m.attachmentUrl)
                                            Box(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .height(170.dp)
                                                    .clip(RoundedCornerShape(10.dp))
                                                    .background(MaterialTheme.colorScheme.surfaceVariant)
                                                    .clickable { zoomPhotoUrl = m.attachmentUrl },
                                                contentAlignment = Alignment.Center
                                            ) {
                                                if (bmp != null) {
                                                    Image(bitmap = bmp, contentDescription = "Chat Photo", contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize())
                                                } else {
                                                    CircularProgressIndicator(modifier = Modifier.size(22.dp), strokeWidth = 2.dp)
                                                }
                                            }
                                        } else if (m.attachmentUrl.isNotBlank() && (m.attachmentType == "pdf" || m.attachmentType == "video")) {
                                            Surface(
                                                onClick = { runCatching { ctx.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(m.attachmentUrl))) } },
                                                shape = RoundedCornerShape(10.dp),
                                                color = d.infoBg,
                                                modifier = Modifier.fillMaxWidth()
                                            ) {
                                                Row(modifier = Modifier.padding(10.dp), verticalAlignment = Alignment.CenterVertically) {
                                                    Icon(Icons.AutoMirrored.Outlined.ReceiptLong, null, tint = d.infoFg, modifier = Modifier.size(22.dp))
                                                    Spacer(Modifier.width(8.dp))
                                                    Column(Modifier.weight(1f)) {
                                                        Text(m.attachmentFilename.ifBlank { "Document.pdf" }, fontWeight = FontWeight.Bold, fontSize = 12.5.sp, color = d.infoFg, maxLines = 1)
                                                        Text("Tap to download & open", fontSize = 10.5.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                                    }
                                                }
                                            }
                                        }
                                        if (m.body.isNotBlank()) Text(m.body, fontSize = 13.5.sp)
                                    }
                                    Text(m.createdAt, fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.align(Alignment.End))
                                }
                            }
                        }
                    }
                }
                Spacer(Modifier.height(6.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = { showAttachSheet = true },
                        modifier = Modifier.size(44.dp).background(MaterialTheme.colorScheme.surfaceVariant, CircleShape)
                    ) { Icon(Icons.Outlined.Add, contentDescription = "Attach Photo or PDF", tint = MaterialTheme.colorScheme.primary) }
                    Spacer(Modifier.width(6.dp))
                    OutlinedTextField(value = txt, onValueChange = { txt = it }, placeholder = { Text("Type message...") }, singleLine = true, shape = RoundedCornerShape(24.dp), modifier = Modifier.weight(1f))
                    Spacer(Modifier.width(6.dp))
                    IconButton(onClick = { if (txt.isNotBlank()) { vm.sendChatMessage(txt); txt = "" } }, modifier = Modifier.size(46.dp).background(d.headerGradientEnd, CircleShape)) {
                        Icon(Icons.AutoMirrored.Outlined.Send, null, tint = Color.White)
                    }
                }
            }

            if (showAttachSheet) {
                ModalBottomSheet(onDismissRequest = { showAttachSheet = false }) {
                    Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp).padding(bottom = 24.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text("Send Attachment", fontWeight = FontWeight.ExtraBold, fontSize = 16.sp)
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                            FilledTonalButton(
                                onClick = {
                                    showAttachSheet = false
                                    val ok = androidx.core.content.ContextCompat.checkSelfPermission(ctx, android.Manifest.permission.CAMERA) ==
                                        android.content.pm.PackageManager.PERMISSION_GRANTED
                                    if (ok) launchCam() else camPermLauncher.launch(android.Manifest.permission.CAMERA)
                                },
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier.weight(1f).height(50.dp)
                            ) {
                                Icon(Icons.Outlined.CameraAlt, null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(5.dp))
                                Text("Camera", fontWeight = FontWeight.Bold)
                            }
                            FilledTonalButton(
                                onClick = { showAttachSheet = false; photoPicker.launch("image/*") },
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier.weight(1f).height(50.dp)
                            ) {
                                Icon(Icons.Outlined.PhotoLibrary, null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(5.dp))
                                Text("Photo", fontWeight = FontWeight.Bold)
                            }
                            FilledTonalButton(
                                onClick = { showAttachSheet = false; pdfPicker.launch(arrayOf("application/pdf")) },
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier.weight(1f).height(50.dp)
                            ) {
                                Icon(Icons.AutoMirrored.Outlined.ReceiptLong, null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(5.dp))
                                Text("PDF", fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        } else if (pid != null) {
            var dmText by remember { mutableStateOf("") }
            val peerMsgs = remember(state.directMessages, pid) {
                state.directMessages.filter { it.senderId == pid || it.receiverId == pid }
            }
            Column(Modifier.fillMaxSize().padding(12.dp)) {
                LazyColumn(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(peerMsgs, key = { it.id }) { m ->
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = if (m.isMine) Arrangement.End else Arrangement.Start) {
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = if (m.isMine) d.headerGradientEnd.copy(alpha = 0.12f) else MaterialTheme.colorScheme.surface,
                                border = BorderStroke(1.dp, d.cardBorder),
                                modifier = Modifier.fillMaxWidth(0.82f)
                            ) {
                                Column(Modifier.padding(10.dp)) {
                                    Text(m.body, fontSize = 13.5.sp)
                                    Text(m.createdAt, fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.align(Alignment.End))
                                }
                            }
                        }
                    }
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    OutlinedTextField(value = dmText, onValueChange = { dmText = it }, placeholder = { Text("Message ${activePeer?.fullName ?: ""}...") }, singleLine = true, shape = RoundedCornerShape(24.dp), modifier = Modifier.weight(1f))
                    Spacer(Modifier.width(6.dp))
                    IconButton(onClick = { if (dmText.isNotBlank()) { vm.sendDirectMessage(dmText); dmText = "" } }, modifier = Modifier.size(46.dp).background(d.headerGradientEnd, CircleShape)) {
                        Icon(Icons.AutoMirrored.Outlined.Send, null, tint = Color.White)
                    }
                }
            }
        }
    }

    if (showCreateGroup) {
        var groupName by remember { mutableStateOf("") }
        var groupType by remember { mutableStateOf("class") }
        var selectedClassId by remember { mutableIntStateOf(state.classes.firstOrNull()?.id ?: 0) }
        var selectedSectionId by remember { mutableIntStateOf(0) }
        var allowStuReply by remember { mutableStateOf(true) }
        var dpUri by remember { mutableStateOf<Uri?>(null) }
        val selectedMemberIds = remember { androidx.compose.runtime.mutableStateListOf<Int>() }
        val dpPicker = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { u -> if (u != null) dpUri = u }
        val staffPeers = remember(state.directPeers) {
            state.directPeers.filter { !it.role.equals("student", true) && !it.role.equals("parent", true) }
        }
        val classSections = remember(state.sections, selectedClassId) {
            state.sections.filter { it.classId == selectedClassId }
        }

        ModalBottomSheet(onDismissRequest = { showCreateGroup = false }) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp)
                    .padding(bottom = 26.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text("Create School Chat Group", fontWeight = FontWeight.ExtraBold, fontSize = 17.sp)

                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Surface(
                        onClick = { dpPicker.launch("image/*") },
                        shape = CircleShape,
                        color = d.infoBg,
                        modifier = Modifier.size(56.dp)
                    ) {
                        val dpBmp = dpUri?.let { u ->
                            remember(u) {
                                runCatching {
                                    ctx.contentResolver.openInputStream(u)?.use { s ->
                                        android.graphics.BitmapFactory.decodeStream(s, null, android.graphics.BitmapFactory.Options().apply { inSampleSize = 4 })?.asImageBitmap()
                                    }
                                }.getOrNull()
                            }
                        }
                        Box(contentAlignment = Alignment.Center) {
                            if (dpBmp != null) {
                                Image(bitmap = dpBmp, contentDescription = "Group Photo", contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize())
                            } else {
                                Icon(Icons.Outlined.CameraAlt, null, tint = d.infoFg)
                            }
                        }
                    }
                    OutlinedTextField(
                        value = groupName,
                        onValueChange = { groupName = it },
                        label = { Text("Group Name *") },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.weight(1f)
                    )
                }

                Text("Group Type", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf("class" to "Class Group", "staff" to "Staff Group", "school" to "School All", "custom" to "Custom").forEach { (k, lbl) ->
                        FilterChip(selected = groupType == k, onClick = { groupType = k }, label = { Text(lbl, fontSize = 11.5.sp) })
                    }
                }

                if (groupType == "class" || groupType == "custom") {
                    Text("Select Class (adds students)", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        state.classes.forEach { c ->
                            FilterChip(
                                selected = selectedClassId == c.id,
                                onClick = { selectedClassId = c.id; selectedSectionId = 0 },
                                label = { Text(c.name, fontSize = 11.5.sp) }
                            )
                        }
                    }
                    if (classSections.isNotEmpty()) {
                        Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            FilterChip(selected = selectedSectionId == 0, onClick = { selectedSectionId = 0 }, label = { Text("All Sections", fontSize = 11.sp) })
                            classSections.forEach { sec ->
                                FilterChip(selected = selectedSectionId == sec.id, onClick = { selectedSectionId = sec.id }, label = { Text("Sec ${sec.name}", fontSize = 11.sp) })
                            }
                        }
                    }
                }

                if (staffPeers.isNotEmpty()) {
                    Text("Add Teachers / Staff (${selectedMemberIds.size} selected)", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        staffPeers.take(12).forEach { sp ->
                            val checked = selectedMemberIds.contains(sp.userId)
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(10.dp))
                                    .clickable { if (checked) selectedMemberIds.remove(sp.userId) else selectedMemberIds.add(sp.userId) }
                                    .padding(vertical = 4.dp, horizontal = 6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Checkbox(checked = checked, onCheckedChange = { if (checked) selectedMemberIds.remove(sp.userId) else selectedMemberIds.add(sp.userId) })
                                Text("${sp.fullName} (${sp.role})", fontSize = 12.5.sp)
                            }
                        }
                    }
                }

                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text("Allow Students to Reply", fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                    Switch(checked = allowStuReply, onCheckedChange = { allowStuReply = it })
                }

                Button(
                    onClick = {
                        val dpBytes = dpUri?.let { u ->
                            runCatching {
                                val raw = ctx.contentResolver.openInputStream(u)?.use { it.readBytes() } ?: return@runCatching null
                                val b = android.graphics.BitmapFactory.decodeByteArray(raw, 0, raw.size) ?: return@runCatching raw
                                val out = java.io.ByteArrayOutputStream()
                                b.compress(android.graphics.Bitmap.CompressFormat.JPEG, 80, out)
                                b.recycle()
                                out.toByteArray()
                            }.getOrNull()
                        }
                        vm.createChatGroup(
                            name = groupName.trim(),
                            groupType = groupType,
                            classId = if (groupType == "class" || groupType == "custom") selectedClassId else 0,
                            sectionId = if (groupType == "class" || groupType == "custom") selectedSectionId else 0,
                            allowStudentReply = allowStuReply,
                            addClassStudents = groupType == "class",
                            memberUserIds = selectedMemberIds.toList(),
                            dpPhotoBytes = dpBytes
                        )
                        showCreateGroup = false
                    },
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = DirectorPalette.NavyPrimary),
                    modifier = Modifier.fillMaxWidth().height(48.dp)
                ) { Text("Create Group", fontWeight = FontWeight.Bold) }
            }
        }
    }

    zoomPhotoUrl?.let { url ->
        androidx.compose.ui.window.Dialog(
            onDismissRequest = { zoomPhotoUrl = null },
            properties = androidx.compose.ui.window.DialogProperties(usePlatformDefaultWidth = false)
        ) {
            Box(
                modifier = Modifier.fillMaxSize().background(Color.Black.copy(alpha = 0.94f)).clickable { zoomPhotoUrl = null },
                contentAlignment = Alignment.Center
            ) {
                val fullBmp = com.educore.director.ui.components.rememberDirectorRemoteBitmap(url)
                if (fullBmp != null) {
                    Image(bitmap = fullBmp, contentDescription = "Photo", contentScale = ContentScale.Fit, modifier = Modifier.fillMaxSize().padding(16.dp))
                } else {
                    CircularProgressIndicator(color = Color.White)
                }
            }
        }
    }
}

@Composable
fun DirectorProfileScreen(state: DirectorUiState, vm: DirectorViewModel) {
    val u = state.session.user
    val d = LocalDirectorColors.current
    Column(modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        DirectorTopHeader(title = "Director Profile", subtitle = u.roleLabel.ifBlank { "Administrator" }, showBack = false)
        Column(modifier = Modifier.fillMaxSize().padding(14.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            DirectorCard(modifier = Modifier.fillMaxWidth()) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    DirectorInitialsAvatar(name = u.fullName, size = 56.dp, photoUrl = u.avatarUrl)
                    Spacer(Modifier.width(12.dp))
                    Column {
                        Text(u.fullName.ifBlank { "Director" }, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                        Text(u.email.ifBlank { u.phone }, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
            DirectorCard(modifier = Modifier.fillMaxWidth(), onClick = vm::refreshDashboard) {
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Outlined.Refresh, null, tint = MaterialTheme.colorScheme.primary)
                    Spacer(Modifier.width(10.dp))
                    Text("Sync School Dashboard", fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                }
            }
            DirectorCard(modifier = Modifier.fillMaxWidth()) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Outlined.DarkMode, null, tint = MaterialTheme.colorScheme.primary)
                        Spacer(Modifier.width(10.dp))
                        Text("Dark Theme", fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                    }
                    Switch(checked = state.darkTheme, onCheckedChange = { vm.toggleDarkTheme() })
                }
            }
            Button(
                onClick = vm::signOut,
                colors = ButtonDefaults.buttonColors(containerColor = d.absentFg),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth().height(48.dp)
            ) { Text("Sign Out", fontWeight = FontWeight.Bold) }
        }
    }
}
