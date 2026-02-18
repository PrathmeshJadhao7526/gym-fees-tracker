package com.example.somethingapp.data.dao

import androidx.room.*
import com.example.somethingapp.data.entity.Member
import com.example.somethingapp.data.entity.MemberWithPlan
import kotlinx.coroutines.flow.Flow

@Dao
interface MemberDao {

    @Transaction
    @Query("SELECT * FROM members ORDER BY name ASC")
    fun getAllMembersWithPlan(): Flow<List<MemberWithPlan>>

    @Query("SELECT * FROM members ORDER BY name ASC")
    fun getAllMembers(): Flow<List<Member>>

    @Transaction
    @Query("SELECT * FROM members WHERE id = :id")
    suspend fun getMemberWithPlanById(id: Long): MemberWithPlan?

    @Query("SELECT * FROM members WHERE id = :id")
    suspend fun getMemberById(id: Long): Member?

    @Transaction
    @Query("SELECT * FROM members WHERE name LIKE '%' || :query || '%' OR phone LIKE '%' || :query || '%' ORDER BY name ASC")
    fun searchMembers(query: String): Flow<List<MemberWithPlan>>

    @Transaction
    @Query("SELECT * FROM members WHERE status = :status ORDER BY name ASC")
    fun getMembersByStatus(status: String): Flow<List<MemberWithPlan>>

    @Query("SELECT COUNT(*) FROM members WHERE status = 'active'")
    fun getActiveMemberCount(): Flow<Int>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(member: Member): Long

    @Update
    suspend fun update(member: Member)

    @Delete
    suspend fun delete(member: Member)

    @Query("DELETE FROM members WHERE id = :id")
    suspend fun deleteById(id: Long)

    @Query("SELECT * FROM members WHERE status = 'active'")
    suspend fun getAllMembersSync(): List<Member>
}
