package com.educore.director.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Assignment
import androidx.compose.material.icons.outlined.AccountBalanceWallet
import androidx.compose.material.icons.outlined.Badge
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.Campaign
import androidx.compose.material.icons.outlined.CurrencyRupee
import androidx.compose.material.icons.outlined.DirectionsBus
import androidx.compose.material.icons.outlined.FactCheck
import androidx.compose.material.icons.outlined.Groups
import androidx.compose.material.icons.outlined.HowToReg
import androidx.compose.material.icons.outlined.PersonAdd
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.educore.director.ui.DirectorSubRoute
import com.educore.director.ui.DirectorTab
import com.educore.director.ui.DirectorUiState
import com.educore.director.ui.DirectorViewModel
import com.educore.director.ui.components.DirectorCard
import com.educore.director.ui.components.DirectorDashboardTile
import com.educore.director.ui.components.DirectorInitialsAvatar
import com.educore.director.ui.components.DirectorPillBadge
import com.educore.director.ui.components.DirectorTopHeader
import com.educore.director.ui.theme.DirectorPalette
import com.educore.director.ui.theme.LocalDirectorColors

@Composable
fun DirectorHomeScreen(state: DirectorUiState, vm: DirectorViewModel) {
    val d = LocalDirectorColors.current
    val user = state.session.user
    val kpis = state.kpis
    val unreadCount = state.notifications.count { !it.isRead }
    val schoolName = state.session.school.name.ifBlank { "Gurjar Public School" }
    val roleName = user.roleLabel.ifBlank { "Director" }
    val welcomeName = user.fullName.ifBlank { "Director" }

    Column(modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        // Top Header: School Name, Role Name, and Welcome Message with Name
        DirectorTopHeader(
            title = schoolName,
            subtitle = "Welcome, $welcomeName · $roleName",
            unreadAlerts = unreadCount,
            onNotificationsClick = { vm.openSubRoute(DirectorSubRoute.NOTICES) }
        )

        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // 1. Stylish Today's Present Staff & Teachers Card
            DirectorCard(
                modifier = Modifier.fillMaxWidth(),
                padding = 12.dp,
                onClick = { vm.openSubRoute(DirectorSubRoute.STAFF_ATTENDANCE) }
            ) {
                Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    DirectorInitialsAvatar(name = welcomeName, size = 40.dp, photoUrl = user.avatarUrl)
                    Spacer(Modifier.width(10.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Today's Present Staff & Teachers",
                            fontSize = 13.5.sp,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "Teachers: ${kpis.totalTeachers} · Total Staff: ${kpis.totalStaff}",
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    DirectorPillBadge(
                        label = "${kpis.staffAttendancePct.toInt()}% Present",
                        fgColor = d.presentFg,
                        bgColor = d.presentBg
                    )
                }

                Spacer(Modifier.height(8.dp))
                val pct = (kpis.staffAttendancePct / 100.0).toFloat().coerceIn(0f, 1f)
                LinearProgressIndicator(
                    progress = { pct },
                    color = d.presentFg,
                    trackColor = d.mutedTileBg,
                    modifier = Modifier.fillMaxWidth().height(6.dp).clip(RoundedCornerShape(50))
                )
                Spacer(Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    StatCol("Present", "${kpis.staffPresentToday}", d.presentFg)
                    StatSep()
                    StatCol("Away / Leave", "${kpis.staffAwayToday}", d.absentFg)
                    StatSep()
                    StatCol("Students Today", "${kpis.studentAttendancePct.toInt()}%", DirectorPalette.RoyalBlue)
                }
            }

            // 2. 3-Column Non-Scrollable Important Icons Grid (Matching Teacher App UI & Icons)
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    DirectorDashboardTile(
                        title = "Fee Deposit",
                        icon = Icons.Outlined.CurrencyRupee,
                        iconTint = DirectorPalette.PresentGreen,
                        onClick = { vm.openSubRoute(DirectorSubRoute.FEE_DEPOSIT) },
                        modifier = Modifier.weight(1f)
                    )
                    DirectorDashboardTile(
                        title = "Students",
                        icon = Icons.Outlined.Groups,
                        iconTint = Color(0xFF0F766E),
                        onClick = { vm.openSubRoute(DirectorSubRoute.STUDENTS) },
                        modifier = Modifier.weight(1f)
                    )
                    DirectorDashboardTile(
                        title = "Staff Att.",
                        icon = Icons.Outlined.HowToReg,
                        iconTint = DirectorPalette.NavyPrimary,
                        onClick = { vm.openSubRoute(DirectorSubRoute.STAFF_ATTENDANCE) },
                        modifier = Modifier.weight(1f)
                    )
                }
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    DirectorDashboardTile(
                        title = "Approvals",
                        icon = Icons.Outlined.FactCheck,
                        iconTint = DirectorPalette.WarningAmber,
                        badgeCount = kpis.pendingLeaves,
                        onClick = { vm.selectTab(DirectorTab.APPROVALS) },
                        modifier = Modifier.weight(1f)
                    )
                    DirectorDashboardTile(
                        title = "Transport",
                        icon = Icons.Outlined.DirectionsBus,
                        iconTint = DirectorPalette.RoyalBlue,
                        onClick = { vm.openSubRoute(DirectorSubRoute.TRANSPORT) },
                        modifier = Modifier.weight(1f)
                    )
                    DirectorDashboardTile(
                        title = "Exam Details",
                        icon = Icons.Outlined.CalendarMonth,
                        iconTint = Color(0xFF4338CA),
                        onClick = { vm.openSubRoute(DirectorSubRoute.EXAM_DETAILS) },
                        modifier = Modifier.weight(1f)
                    )
                }
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    DirectorDashboardTile(
                        title = "Finance P&L",
                        icon = Icons.Outlined.AccountBalanceWallet,
                        iconTint = Color(0xFF0284C7),
                        onClick = { vm.openSubRoute(DirectorSubRoute.FINANCE) },
                        modifier = Modifier.weight(1f)
                    )
                    DirectorDashboardTile(
                        title = "Admissions",
                        icon = Icons.Outlined.PersonAdd,
                        iconTint = Color(0xFF7C3AED),
                        badgeCount = kpis.newAdmissions,
                        onClick = { vm.openSubRoute(DirectorSubRoute.ADMISSIONS) },
                        modifier = Modifier.weight(1f)
                    )
                    DirectorDashboardTile(
                        title = "Notices",
                        icon = Icons.Outlined.Campaign,
                        iconTint = Color(0xFFDC2626),
                        onClick = { vm.openSubRoute(DirectorSubRoute.NOTICES) },
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            // 3. Today's Fee & School Snapshot Card
            DirectorCard(modifier = Modifier.fillMaxWidth(), padding = 12.dp, onClick = { vm.openSubRoute(DirectorSubRoute.FEE_DEPOSIT) }) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Column {
                        Text("Today's Fee Collection", fontSize = 11.5.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text("Rs ${kpis.feeToday.toInt()}", fontSize = 17.sp, fontWeight = FontWeight.ExtraBold, color = d.presentFg)
                    }
                    Column(horizontalAlignment = Alignment.End) {
                        Text("Pending Dues", fontSize = 11.5.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text("Rs ${kpis.pendingFees.toInt()}", fontSize = 15.sp, fontWeight = FontWeight.Bold, color = d.absentFg)
                    }
                }
                HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp), color = d.cardBorder)
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("Total Students: ${kpis.totalStudents}", fontSize = 11.5.sp, fontWeight = FontWeight.SemiBold)
                    Text("Buses Active: ${kpis.busesLive}/${kpis.totalBuses}", fontSize = 11.5.sp, fontWeight = FontWeight.SemiBold)
                }
            }
        }
    }
}

@Composable
private fun StatCol(label: String, value: String, color: Color) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(value, fontSize = 13.5.sp, fontWeight = FontWeight.ExtraBold, color = color)
        Text(label, fontSize = 10.5.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
private fun StatSep() {
    Box(modifier = Modifier.width(1.dp).height(22.dp).background(LocalDirectorColors.current.cardBorder))
}
