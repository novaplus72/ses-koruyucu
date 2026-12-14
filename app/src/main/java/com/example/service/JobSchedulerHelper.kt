package com.example.service

import android.app.job.JobInfo
import android.app.job.JobScheduler
import android.content.ComponentName
import android.content.Context
import android.provider.Settings

/**
 * Arka plan servisi kapatılsa bile sistem ayar değişikliklerinde (ContentUriTrigger)
 * ve periyodik bakım aralıklarında uygulamayı uyandıran JobScheduler yöneticisi.
 */
object JobSchedulerHelper {

    const val JOB_ID_CONTENT_OBSERVER = 5101
    const val JOB_ID_PERIODIC_HEALTH = 5102

    private const val PERIODIC_INTERVAL_MS = 15L * 60L * 1000L

    fun ensureScheduled(context: Context, enabled: Boolean) {
        if (!enabled) {
            cancelAll(context)
            return
        }
        val scheduler = context.getSystemService(Context.JOB_SCHEDULER_SERVICE) as JobScheduler
        if (scheduler.getPendingJob(JOB_ID_CONTENT_OBSERVER) == null) {
            scheduleContentTriggerJob(context, scheduler)
        }
        if (scheduler.getPendingJob(JOB_ID_PERIODIC_HEALTH) == null) {
            schedulePeriodicHealthJob(context, scheduler)
        }
    }

    fun scheduleContentTriggerJob(
        context: Context,
        scheduler: JobScheduler = context.getSystemService(Context.JOB_SCHEDULER_SERVICE) as JobScheduler,
    ) {
        val component = ComponentName(context, VolumeWatchdogJobService::class.java)
        val triggerUri = JobInfo.TriggerContentUri(
            Settings.System.CONTENT_URI,
            JobInfo.TriggerContentUri.FLAG_NOTIFY_FOR_DESCENDANTS,
        )
        val job = JobInfo.Builder(JOB_ID_CONTENT_OBSERVER, component)
            .addTriggerContentUri(triggerUri)
            .setTriggerContentUpdateDelay(200L)
            .setTriggerContentMaxDelay(1000L)
            .build()
        try {
            scheduler.schedule(job)
        } catch (_: Exception) {
        }
    }

    fun ensurePeriodicHealthJob(
        context: Context,
        scheduler: JobScheduler = context.getSystemService(Context.JOB_SCHEDULER_SERVICE) as JobScheduler,
    ) {
        if (scheduler.getPendingJob(JOB_ID_PERIODIC_HEALTH) != null) return
        schedulePeriodicHealthJob(context, scheduler)
    }

    private fun schedulePeriodicHealthJob(context: Context, scheduler: JobScheduler) {
        val component = ComponentName(context, VolumeWatchdogJobService::class.java)
        val job = JobInfo.Builder(JOB_ID_PERIODIC_HEALTH, component)
            .setPeriodic(PERIODIC_INTERVAL_MS)
            .setPersisted(true)
            .build()
        try {
            scheduler.schedule(job)
        } catch (_: Exception) {
        }
    }

    fun cancelAll(context: Context) {
        val scheduler = context.getSystemService(Context.JOB_SCHEDULER_SERVICE) as JobScheduler
        scheduler.cancel(JOB_ID_CONTENT_OBSERVER)
        scheduler.cancel(JOB_ID_PERIODIC_HEALTH)
    }
}
