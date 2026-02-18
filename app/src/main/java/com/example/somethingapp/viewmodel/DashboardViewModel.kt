package com.example.somethingapp.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.somethingapp.GymFeesApp
import com.example.somethingapp.data.entity.MemberWithPlan
import com.example.somethingapp.data.repository.MemberRepository
import com.example.somethingapp.data.repository.PaymentRepository
import com.example.somethingapp.util.DateUtils
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

data class DashboardUiState(
    val dueTodayCount: Int = 0,
    val totalCollectedThisMonth: Double = 0.0,
    val outstandingMembers: List<DueMemberInfo> = emptyList(),
    val activeMemberCount: Int = 0
)

data class DueMemberInfo(
    val memberId: Long,
    val memberName: String,
    val phone: String?,
    val planTitle: String,
    val expireDate: String,
    val daysSinceExpiry: Int,
    val amountDue: Double
)

class DashboardViewModel(application: Application) : AndroidViewModel(application) {

    private val db = (application as GymFeesApp).database
    private val memberRepo = MemberRepository(db.memberDao())
    private val paymentRepo = PaymentRepository(db.paymentDao())

    private val _uiState = MutableStateFlow(DashboardUiState())
    val uiState: StateFlow<DashboardUiState> = _uiState.asStateFlow()

    init {
        loadDashboard()
    }

    fun loadDashboard() {
        viewModelScope.launch {
            // Active member count
            memberRepo.getActiveMemberCount().collect { count ->
                _uiState.update { it.copy(activeMemberCount = count) }
            }
        }

        viewModelScope.launch {
            // Total collected this month
            val firstDay = DateUtils.firstDayOfMonth()
            val lastDay = DateUtils.lastDayOfMonth()
            paymentRepo.getTotalCollected(firstDay, lastDay).collect { total ->
                _uiState.update { it.copy(totalCollectedThisMonth = total) }
            }
        }

        viewModelScope.launch {
            // Calculate due-today count and outstanding members (expired, no recent payment)
            memberRepo.getAllMembersWithPlan().collect { members ->
                val today = DateUtils.today()
                val outstandingList = mutableListOf<DueMemberInfo>()
                var dueTodayCount = 0

                for (mwp in members) {
                    if (mwp.member.status != "active" || mwp.plan == null) continue

                    val expireDate = mwp.member.expireDate
                    if (expireDate == null) continue

                    val daysUntilExpiry = DateUtils.daysUntil(expireDate)

                    // Count members due today (expiring today)
                    if (daysUntilExpiry == 0) dueTodayCount++

                    // Outstanding = expire date has passed (daysUntilExpiry < 0)
                    if (daysUntilExpiry < 0) {
                        outstandingList.add(
                            DueMemberInfo(
                                memberId = mwp.member.id,
                                memberName = mwp.member.name,
                                phone = mwp.member.phone,
                                planTitle = mwp.plan.title,
                                expireDate = expireDate,
                                daysSinceExpiry = -daysUntilExpiry,
                                amountDue = mwp.member.customFee ?: mwp.plan.amount
                            )
                        )
                    }
                }

                // Sort by expire date ascending (earliest expired first)
                outstandingList.sortBy { it.expireDate }

                _uiState.update {
                    it.copy(
                        dueTodayCount = dueTodayCount,
                        outstandingMembers = outstandingList
                    )
                }
            }
        }
    }
}
