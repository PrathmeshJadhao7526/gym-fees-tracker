package com.example.somethingapp.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import com.example.somethingapp.data.dao.MemberDao
import com.example.somethingapp.data.dao.PaymentDao
import com.example.somethingapp.data.dao.PlanDao
import com.example.somethingapp.data.dao.ReminderDao
import com.example.somethingapp.data.entity.Member
import com.example.somethingapp.data.entity.Payment
import com.example.somethingapp.data.entity.Plan
import com.example.somethingapp.data.entity.Reminder
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@Database(
    entities = [Member::class, Plan::class, Payment::class, Reminder::class],
    version = 3,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {

    abstract fun memberDao(): MemberDao
    abstract fun planDao(): PlanDao
    abstract fun paymentDao(): PaymentDao
    abstract fun reminderDao(): ReminderDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "gym_fees_tracker.db"
                )
                    .addCallback(SeedDatabaseCallback())
                    .fallbackToDestructiveMigration()
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }

    private class SeedDatabaseCallback : Callback() {
        override fun onCreate(db: SupportSQLiteDatabase) {
            super.onCreate(db)
            INSTANCE?.let { database ->
                CoroutineScope(Dispatchers.IO).launch {
                    val planDao = database.planDao()
                    // Only seed if no plans exist
                    if (planDao.getCount() == 0) {
                        planDao.insert(
                            Plan(
                                title = "Monthly",
                                amount = 500.0,
                                durationDays = 30,
                                description = "Standard monthly membership"
                            )
                        )
                        planDao.insert(
                            Plan(
                                title = "Quarterly",
                                amount = 1400.0,
                                durationDays = 90,
                                description = "3-month membership (save ₹100)"
                            )
                        )
                        planDao.insert(
                            Plan(
                                title = "Yearly",
                                amount = 5000.0,
                                durationDays = 365,
                                description = "Annual membership (best value)"
                            )
                        )
                    }
                }
            }
        }
    }
}
