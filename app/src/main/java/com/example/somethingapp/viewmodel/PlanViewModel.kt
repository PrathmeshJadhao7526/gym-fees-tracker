package com.example.somethingapp.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.somethingapp.GymFeesApp
import com.example.somethingapp.data.entity.Plan
import com.example.somethingapp.data.repository.PlanRepository
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

class PlanViewModel(application: Application) : AndroidViewModel(application) {

    private val db = (application as GymFeesApp).database
    private val planRepo = PlanRepository(db.planDao())

    val plans: StateFlow<List<Plan>> = planRepo.getAllPlans()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun savePlan(
        id: Long?,
        title: String,
        amount: Double,
        durationDays: Int,
        description: String?,
        onComplete: () -> Unit
    ) {
        viewModelScope.launch {
            if (id != null && id > 0) {
                val existing = planRepo.getPlanById(id)
                if (existing != null) {
                    planRepo.update(
                        existing.copy(
                            title = title,
                            amount = amount,
                            durationDays = durationDays,
                            description = description
                        )
                    )
                }
            } else {
                planRepo.insert(
                    Plan(
                        title = title,
                        amount = amount,
                        durationDays = durationDays,
                        description = description
                    )
                )
            }
            onComplete()
        }
    }

    fun deletePlan(planId: Long) {
        viewModelScope.launch {
            planRepo.deleteById(planId)
        }
    }
}
