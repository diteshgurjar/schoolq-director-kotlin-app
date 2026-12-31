package com.educore.director.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.FactCheck
import androidx.compose.material.icons.filled.Forum
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.outlined.FactCheck
import androidx.compose.material.icons.outlined.Forum
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.educore.director.ui.DirectorSubRoute
import com.educore.director.ui.DirectorTab
import com.educore.director.ui.DirectorUiState
import com.educore.director.ui.DirectorViewModel
import com.educore.director.ui.theme.LocalDirectorColors

@Composable
fun DirectorShell(state: DirectorUiState, vm: DirectorViewModel) {
    val d = LocalDirectorColors.current
    Scaffold(
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        bottomBar = {
            Surface(
                color = MaterialTheme.colorScheme.surface,
                shadowElevation = 10.dp,
                border = BorderStroke(0.8.dp, d.cardBorder),
                shape = RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .padding(horizontal = 8.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceAround,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    val navItems = listOf(
                        Triple(DirectorTab.HOME, Pair(Icons.Filled.Home, Icons.Outlined.Home), 0),
                        Triple(DirectorTab.APPROVALS, Pair(Icons.Filled.FactCheck, Icons.Outlined.FactCheck), state.pendingLeaves.size),
                        Triple(DirectorTab.MESSAGES, Pair(Icons.Filled.Forum, Icons.Outlined.Forum), state.chatGroups.sumOf { it.unreadCount }),
                        Triple(DirectorTab.PROFILE, Pair(Icons.Filled.Person, Icons.Outlined.Person), 0)
                    )
                    navItems.forEach { (tab, icons, badge) ->
                        val selected = state.activeTab == tab && state.subRoute == DirectorSubRoute.NONE
                        val fg = if (selected) d.headerGradientEnd else MaterialTheme.colorScheme.onSurfaceVariant
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(14.dp))
                                .clickable { vm.selectTab(tab) }
                                .padding(vertical = 4.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(16.dp))
                                    .background(if (selected) d.headerGradientEnd.copy(alpha = 0.12f) else Color.Transparent)
                                    .padding(horizontal = 14.dp, vertical = 4.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = if (selected) icons.first else icons.second,
                                    contentDescription = tab.label,
                                    tint = fg,
                                    modifier = Modifier.size(21.dp)
                                )
                                if (badge > 0) {
                                    Box(
                                        modifier = Modifier
                                            .align(Alignment.TopEnd)
                                            .size(8.dp)
                                            .clip(CircleShape)
                                            .background(d.absentFg)
                                    )
                                }
                            }
                            Spacer(Modifier.height(2.dp))
                            Text(
                                text = tab.label,
                                fontSize = 11.sp,
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                color = fg,
                                maxLines = 1
                            )
                        }
                    }
                }
            }
        }
    ) { padding ->
        Box(modifier = Modifier.fillMaxSize().padding(padding)) {
            when (state.subRoute) {
                DirectorSubRoute.FEE_DEPOSIT -> DirectorFeeDepositScreen(state, vm) { vm.handleBackPress() }
                DirectorSubRoute.STUDENTS -> DirectorStudentsScreen(state, vm) { vm.handleBackPress() }
                DirectorSubRoute.STAFF_ATTENDANCE -> DirectorStaffAttendanceScreen(state, vm) { vm.handleBackPress() }
                DirectorSubRoute.FINANCE -> DirectorFinanceScreen(state, vm) { vm.handleBackPress() }
                DirectorSubRoute.TRANSPORT -> DirectorTransportScreen(state) { vm.handleBackPress() }
                DirectorSubRoute.EXAM_DETAILS -> DirectorExamDetailsScreen(state) { vm.handleBackPress() }
                DirectorSubRoute.ADMISSIONS -> DirectorAdmissionsScreen(state, vm) { vm.handleBackPress() }
                DirectorSubRoute.NOTICES -> DirectorNoticesScreen(state, vm) { vm.handleBackPress() }
                DirectorSubRoute.NONE -> {
                    when (state.activeTab) {
                        DirectorTab.HOME -> DirectorHomeScreen(state, vm)
                        DirectorTab.APPROVALS -> DirectorApprovalsScreen(state, vm)
                        DirectorTab.MESSAGES -> DirectorMessagesScreen(state, vm)
                        DirectorTab.PROFILE -> DirectorProfileScreen(state, vm)
                    }
                }
            }

            val bannerMsg = state.errorMessage ?: state.actionMessage
            if (!bannerMsg.isNullOrBlank()) {
                val isErr = state.errorMessage != null
                Surface(
                    modifier = Modifier.align(Alignment.BottomCenter).fillMaxWidth().padding(14.dp),
                    shape = RoundedCornerShape(12.dp),
                    color = if (isErr) d.absentBg else d.presentBg,
                    shadowElevation = 6.dp
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(bannerMsg, color = if (isErr) d.absentFg else d.presentFg, fontSize = 12.5.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f))
                        TextButton(onClick = vm::clearBanner) {
                            Text("OK", color = if (isErr) d.absentFg else d.presentFg, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}
