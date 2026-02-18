package com.example.somethingapp.data.repository

import com.example.somethingapp.data.dao.PlanDao
import com.example.somethingapp.data.entity.Plan
import kotlinx.coroutines.flow.Flow

class PlanRepository(private val planDao: PlanDao) {

    fun getAllPlans(): Flow<List<Plan>> = planDao.getAllPlans()

    suspend fun getPlanById(id: Long): Plan? = planDao.getPlanById(id)

    suspend fun insert(plan: Plan): Long = planDao.insert(plan)

    suspend fun update(plan: Plan) = planDao.update(plan)

    suspend fun delete(plan: Plan) = planDao.delete(plan)

    suspend fun deleteById(id: Long) = planDao.deleteById(id)
}
