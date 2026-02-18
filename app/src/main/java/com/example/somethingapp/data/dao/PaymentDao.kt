package com.example.somethingapp.data.dao

import androidx.room.*
import com.example.somethingapp.data.entity.Payment
import kotlinx.coroutines.flow.Flow

@Dao
interface PaymentDao {

    @Query("SELECT * FROM payments WHERE member_id = :memberId ORDER BY date DESC")
    fun getPaymentsByMember(memberId: Long): Flow<List<Payment>>

    @Query("SELECT * FROM payments WHERE date BETWEEN :startDate AND :endDate ORDER BY date DESC")
    fun getPaymentsByDateRange(startDate: String, endDate: String): Flow<List<Payment>>

    @Query("SELECT * FROM payments ORDER BY date DESC")
    fun getAllPayments(): Flow<List<Payment>>

    @Query("SELECT COALESCE(SUM(amount), 0.0) FROM payments WHERE date BETWEEN :startDate AND :endDate")
    fun getTotalCollected(startDate: String, endDate: String): Flow<Double>

    @Query("SELECT COALESCE(SUM(amount), 0.0) FROM payments WHERE member_id = :memberId")
    suspend fun getTotalPaidByMember(memberId: Long): Double

    @Query("SELECT * FROM payments WHERE member_id = :memberId ORDER BY date DESC LIMIT 1")
    suspend fun getLastPaymentByMember(memberId: Long): Payment?

    @Query("SELECT COUNT(*) FROM payments WHERE date BETWEEN :startDate AND :endDate")
    fun getPaymentCount(startDate: String, endDate: String): Flow<Int>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(payment: Payment): Long

    @Delete
    suspend fun delete(payment: Payment)

    @Query("DELETE FROM payments WHERE id = :id")
    suspend fun deleteById(id: Long)
}
