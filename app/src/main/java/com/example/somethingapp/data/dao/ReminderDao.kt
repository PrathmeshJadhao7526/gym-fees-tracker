package com.example.somethingapp.data.dao

import androidx.room.*
import com.example.somethingapp.data.entity.Reminder
import kotlinx.coroutines.flow.Flow

@Dao
interface ReminderDao {

    @Query("SELECT * FROM reminders WHERE sent = 0 AND notify_date <= :today ORDER BY notify_date ASC")
    fun getPendingReminders(today: String): Flow<List<Reminder>>

    @Query("SELECT * FROM reminders WHERE member_id = :memberId ORDER BY notify_date DESC")
    fun getRemindersByMember(memberId: Long): Flow<List<Reminder>>

    @Query("SELECT * FROM reminders WHERE sent = 0 AND notify_date <= :today")
    suspend fun getPendingRemindersSync(today: String): List<Reminder>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(reminder: Reminder): Long

    @Query("UPDATE reminders SET sent = 1 WHERE id = :id")
    suspend fun markSent(id: Long)

    @Delete
    suspend fun delete(reminder: Reminder)

    @Query("DELETE FROM reminders WHERE member_id = :memberId")
    suspend fun deleteByMember(memberId: Long)
}
