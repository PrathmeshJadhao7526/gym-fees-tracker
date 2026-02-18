package com.example.somethingapp.worker

import android.content.Context
import androidx.work.*
import com.example.somethingapp.data.AppDatabase
import com.example.somethingapp.util.DateUtils
import java.util.concurrent.TimeUnit

class DueReminderWorker(
    context: Context,
    workerParams: WorkerParameters
) : CoroutineWorker(context, workerParams) {

    override suspend fun doWork(): Result {
        try {
            val db = AppDatabase.getDatabase(applicationContext)
            val members = db.memberDao().getAllMembersSync()

            var notificationId = 1000
            for (member in members) {
                if (member.status != "active") continue

                val expireDate = member.expireDate ?: continue
                val daysUntil = DateUtils.daysUntil(expireDate)

                // Notify for members due tomorrow, due today, or up to 3 days overdue
                if (daysUntil in -3..1) {
                    val plan = if (member.planId != null) {
                        db.planDao().getPlanById(member.planId)
                    } else null

                    val amount = member.customFee ?: plan?.amount ?: 0.0

                    val dueInfo = when {
                        daysUntil < 0 -> "${-daysUntil} days overdue"
                        daysUntil == 0 -> "Due today!"
                        else -> "Due tomorrow"
                    }

                    NotificationHelper.showDueNotification(
                        context = applicationContext,
                        notificationId = notificationId++,
                        memberName = member.name,
                        amount = "₹${amount.toLong()}",
                        dueInfo = dueInfo
                    )
                }
            }

            return Result.success()
        } catch (e: Exception) {
            return Result.retry()
        }
    }

    companion object {
        private const val WORK_NAME = "due_reminder_check"

        fun schedule(context: Context) {
            val request = PeriodicWorkRequestBuilder<DueReminderWorker>(
                1, TimeUnit.DAYS
            )
                .setInitialDelay(1, TimeUnit.HOURS)
                .setConstraints(
                    Constraints.Builder()
                        .setRequiresBatteryNotLow(true)
                        .build()
                )
                .build()

            WorkManager.getInstance(context).enqueueUniquePeriodicWork(
                WORK_NAME,
                ExistingPeriodicWorkPolicy.KEEP,
                request
            )
        }
    }
}
