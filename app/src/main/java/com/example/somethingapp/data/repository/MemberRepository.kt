package com.example.somethingapp.data.repository

import com.example.somethingapp.data.dao.MemberDao
import com.example.somethingapp.data.entity.Member
import com.example.somethingapp.data.entity.MemberWithPlan
import kotlinx.coroutines.flow.Flow

class MemberRepository(private val memberDao: MemberDao) {

    fun getAllMembersWithPlan(): Flow<List<MemberWithPlan>> = memberDao.getAllMembersWithPlan()

    fun getAllMembers(): Flow<List<Member>> = memberDao.getAllMembers()

    suspend fun getMemberWithPlanById(id: Long): MemberWithPlan? = memberDao.getMemberWithPlanById(id)

    suspend fun getMemberById(id: Long): Member? = memberDao.getMemberById(id)

    fun searchMembers(query: String): Flow<List<MemberWithPlan>> = memberDao.searchMembers(query)

    fun getMembersByStatus(status: String): Flow<List<MemberWithPlan>> = memberDao.getMembersByStatus(status)

    fun getActiveMemberCount(): Flow<Int> = memberDao.getActiveMemberCount()

    suspend fun insert(member: Member): Long = memberDao.insert(member)

    suspend fun update(member: Member) = memberDao.update(member)

    suspend fun delete(member: Member) = memberDao.delete(member)

    suspend fun deleteById(id: Long) = memberDao.deleteById(id)
}
