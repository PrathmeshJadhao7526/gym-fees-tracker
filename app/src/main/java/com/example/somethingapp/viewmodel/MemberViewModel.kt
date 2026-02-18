package com.example.somethingapp.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.somethingapp.GymFeesApp
import com.example.somethingapp.data.entity.Member
import com.example.somethingapp.data.entity.MemberWithPlan
import com.example.somethingapp.data.repository.MemberRepository
import com.example.somethingapp.util.DateUtils
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

class MemberViewModel(application: Application) : AndroidViewModel(application) {

    private val db = (application as GymFeesApp).database
    private val memberRepo = MemberRepository(db.memberDao())

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _filterStatus = MutableStateFlow("all") // all, active, overdue, paused
    val filterStatus: StateFlow<String> = _filterStatus.asStateFlow()

    @OptIn(ExperimentalCoroutinesApi::class)
    val members: StateFlow<List<MemberWithPlan>> = combine(
        _searchQuery,
        _filterStatus
    ) { query, status ->
        Pair(query, status)
    }.flatMapLatest { (query, status) ->
        when {
            query.isNotBlank() -> memberRepo.searchMembers(query)
            status == "active" -> memberRepo.getMembersByStatus("active")
            status == "paused" -> memberRepo.getMembersByStatus("paused")
            status == "left" -> memberRepo.getMembersByStatus("left")
            else -> memberRepo.getAllMembersWithPlan()
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _selectedMember = MutableStateFlow<MemberWithPlan?>(null)
    val selectedMember: StateFlow<MemberWithPlan?> = _selectedMember.asStateFlow()

    fun updateSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun updateFilter(status: String) {
        _filterStatus.value = status
    }

    fun loadMember(memberId: Long) {
        viewModelScope.launch {
            _selectedMember.value = memberRepo.getMemberWithPlanById(memberId)
        }
    }

    fun saveMember(
        id: Long?,
        name: String,
        phone: String?,
        planId: Long?,
        startDate: String?,
        expireDate: String?,
        notes: String?,
        photoPath: String?,
        customFee: Double? = null,
        onComplete: () -> Unit
    ) {
        viewModelScope.launch {
            val now = DateUtils.nowTimestamp()
            if (id != null && id > 0) {
                val existing = memberRepo.getMemberById(id)
                if (existing != null) {
                    memberRepo.update(
                        existing.copy(
                            name = name,
                            phone = phone,
                            planId = planId,
                            startDate = startDate ?: existing.startDate,
                            expireDate = expireDate ?: existing.expireDate,
                            notes = notes,
                            photoPath = photoPath ?: existing.photoPath,
                            customFee = customFee,
                            updatedAt = now
                        )
                    )
                }
            } else {
                memberRepo.insert(
                    Member(
                        name = name,
                        phone = phone,
                        planId = planId,
                        startDate = startDate ?: DateUtils.today(),
                        expireDate = expireDate,
                        notes = notes,
                        photoPath = photoPath,
                        customFee = customFee,
                        createdAt = now,
                        updatedAt = now
                    )
                )
            }
            onComplete()
        }
    }

    fun updateMemberStatus(memberId: Long, newStatus: String) {
        viewModelScope.launch {
            val existing = memberRepo.getMemberById(memberId)
            if (existing != null) {
                memberRepo.update(
                    existing.copy(
                        status = newStatus,
                        updatedAt = DateUtils.nowTimestamp()
                    )
                )
                // Refresh the selected member
                _selectedMember.value = memberRepo.getMemberWithPlanById(memberId)
            }
        }
    }

    fun deleteMember(memberId: Long, onComplete: () -> Unit) {
        viewModelScope.launch {
            memberRepo.deleteById(memberId)
            onComplete()
        }
    }
}
