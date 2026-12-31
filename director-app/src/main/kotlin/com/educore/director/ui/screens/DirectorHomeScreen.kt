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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AccountBalanceWallet
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.Campaign
import androidx.compose.material.icons.outlined.CurrencyRupee
import androidx.compose.material.icons.outlined.DirectionsBus
import androidx.compose.material.icons.outlined.FactCheck
import androidx.compose.material.icons.outlined.Forum
import androidx.compose.material.icons.outlined.HowToReg
import androidx.compose.material.icons.outlined.PersonAdd
import androidx.compose.material.icons.outlined.School
import androidx.compose.material.icons.outlined.SupervisorAccount
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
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
import kotlin.math.roundToInt

@Composable
fun DirectorHomeScreen(state: DirectorUiState, vm: DirectorViewModel) {
    val d = LocalDirectorColors.current
    val user = state.session.user
    val kpis = state.kpis
    val unreadCount = state.notifications.count { !it.isRead }
    val schoolName = state.session.school.name.ifBlank { "Gurjar Public School" }
    val roleName = user.roleLabel.ifBlank { "Director" }
    val welcomeName = user.fullName.ifBlank { "Director" }
    val sessionName = state.session.activeSession.name.ifBlank { "2026-27" }

    Column(modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        // Top Header: School Name, Role Name, and Welcome Message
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
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // 1. Compact Director Identity & Session Strip
            DirectorCard(modifier = Modifier.fillMaxWidth(), padding = 10.dp) {
                Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    DirectorInitialsAvatar(name = welcomeName, size = 38.dp, photoUrl = user.avatarUrl)
                    Spacer(Modifier.width(10.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = welcomeName,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "$roleName · Session $sessionName",
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    DirectorPillBadge(
                        label = "${kpis.totalTeachers} Teachers",
                        fgColor = DirectorPalette.NavyPrimary,
                        bgColor = DirectorPalette.RoyalBlue.copy(alpha = 0.10f)
                    )
                }
            }

            // 2. Dual Today's Present Cards (Students & Staff — same clean count + % + bar layout)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                AttendanceOverviewCard(
                    title = "Students Today",
                    icon = Icons.Outlined.School,
                    presentCount = kpis.studentsPresentToday,
                    totalCount = kpis.totalStudents,
                    pct = kpis.studentAttendancePct,
                    subLabel = "Absent: ${kpis.studentsAbsentToday}",
                    accentColor = DirectorPalette.RoyalBlue,
                    pillBg = DirectorPalette.RoyalBlue.copy(alpha = 0.12f),
                    onClick = { vm.openSubRoute(DirectorSubRoute.STUDENTS) },
                    modifier = Modifier.weight(1f)
                )
                AttendanceOverviewCard(
                    title = "Staff Today",
                    icon = Icons.Outlined.SupervisorAccount,
                    presentCount = kpis.staffPresentToday,
                    totalCount = kpis.totalStaff,
                    pct = kpis.staffAttendancePct,
                    subLabel = "Away: ${kpis.staffAwayToday}",
                    accentColor = d.presentFg,
                    pillBg = d.presentBg,
                    onClick = { vm.openSubRoute(DirectorSubRoute.STAFF_ATTENDANCE) },
                    modifier = Modifier.weight(1f)
                )
            }

            // 3. 3-Column Quick Actions Grid (Student icon removed; School Chat included)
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
                        title = "Staff Att.",
                        icon = Icons.Outlined.HowToReg,
                        iconTint = DirectorPalette.NavyPrimary,
                        onClick = { vm.openSubRoute(DirectorSubRoute.STAFF_ATTENDANCE) },
                        modifier = Modifier.weight(1f)
                    )
                    DirectorDashboardTile(
                        title = "School Chat",
                        icon = Icons.Outlined.Forum,
                        iconTint = Color(0xFF0F766E),
                        badgeCount = state.chatGroups.sumOf { it.unreadCount },
                        onClick = { vm.openSubRoute(DirectorSubRoute.MESSAGES) },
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

            // 4. Today's Fee & Transport Snapshot Card
            DirectorCard(
                modifier = Modifier.fillMaxWidth(),
                padding = 12.dp,
                onClick = { vm.openSubRoute(DirectorSubRoute.FEE_DEPOSIT) }
            ) {
                Row(
                    Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text("Today's Fee Collection", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text(
                            "₹${kpis.feeToday.roundToInt()}",
                            fontSize = 17.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = d.presentFg
                        )
                    }
                    Column(horizontalAlignment = Alignment.End) {
                        Text("Pending Dues", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text(
                            "₹${kpis.pendingFees.roundToInt()}",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = d.absentFg
                        )
                    }
                }
                HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp), color = d.cardBorder)
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text(
                        "Buses Live: ${kpis.busesLive}/${kpis.totalBuses}",
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = DirectorPalette.RoyalBlue
                    )
                    Text(
                        "Pending Leaves: ${kpis.pendingLeaves}",
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

@Composable
private fun AttendanceOverviewCard(
    title: String,
    icon: ImageVector,
    presentCount: Int,
    totalCount: Int,
    pct: Double,
    subLabel: String,
    accentColor: Color,
    pillBg: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val d = LocalDirectorColors.current
    val safePct = pct.coerceIn(0.0, 100.0)
    DirectorCard(modifier = modifier, padding = 11.dp, onClick = onClick) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                Icon(icon, contentDescription = title, tint = accentColor, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(5.dp))
                Text(
                    text = title,
                    fontSize = 11.5.sp,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            DirectorPillBadge(
                label = "${safePct.roundToInt()}%",
                fgColor = accentColor,
                bgColor = pillBg
            )
        }
        Spacer(Modifier.height(6.dp))
        Text(
            text = "$presentCount / $totalCount",
            fontSize = 17.sp,
            fontWeight = FontWeight.ExtraBold,
            color = accentColor
        )
        Spacer(Modifier.height(5.dp))
        LinearProgressIndicator(
            progress = { (safePct / 100.0).toFloat() },
            color = accentColor,
            trackColor = d.mutedTileBg,
            modifier = Modifier.fillMaxWidth().height(5.dp).clip(RoundedCornerShape(50))
        )
        Spacer(Modifier.height(5.dp))
        Text(
            text = subLabel,
            fontSize = 10.5.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}
