// HealthConnectHelper.kt
package com.example.healthapp

import android.content.Context
import android.util.Log
import androidx.health.connect.client.HealthConnectClient
import androidx.health.connect.client.permission.HealthPermission
import androidx.health.connect.client.records.HeartRateRecord
import androidx.health.connect.client.records.StepsRecord
import androidx.health.connect.client.request.AggregateRequest
import androidx.health.connect.client.request.ReadRecordsRequest
import androidx.health.connect.client.time.TimeRangeFilter
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withContext
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.ZonedDateTime
import androidx.health.connect.client.records.SleepSessionRecord


object HealthConnectHelper {
    @JvmStatic
    fun getReadHeartRatePermission(): Set<String> {
        return setOf(HealthPermission.getReadPermission(HeartRateRecord::class))
    }

    @JvmStatic
    fun areStepPermissionsGranted(context: Context): Boolean {
        return runBlocking {
            val client = HealthConnectClient.getOrCreate(context)
            val granted = client.permissionController.getGrantedPermissions()
            val required = HealthPermission.getReadPermission(StepsRecord::class)
            granted.contains(required)
        }
    }

    @JvmStatic
    fun getReadStepPermissions(): Set<String> {
        return setOf(HealthPermission.getReadPermission(StepsRecord::class))
    }


    @JvmStatic
    suspend fun readTodayStepCount(client: HealthConnectClient): Long {
        val today = LocalDate.now()
        val start = today.atStartOfDay(ZoneId.systemDefault()).toInstant()
        val end = start.plusSeconds(60 * 60 * 24) // add 1 day in seconds

        val response = client.readRecords(
            ReadRecordsRequest(
                recordType = StepsRecord::class,
                timeRangeFilter = TimeRangeFilter.between(start, end)
            )
        )

        return response.records.sumOf { it.count }
    }

    suspend fun readTodayStepCountBlocking(context: Context): Long {
        val client = HealthConnectClient.getOrCreate(context)

        val now = ZonedDateTime.now()
        val startOfDay = now.toLocalDate().atStartOfDay(now.zone).toInstant()
        val endOfDay = now.toLocalDate().plusDays(1).atStartOfDay(now.zone).toInstant()

        val response = client.aggregate(
            AggregateRequest(
                metrics = setOf(StepsRecord.COUNT_TOTAL),
                timeRangeFilter = TimeRangeFilter.between(startOfDay, endOfDay)
            )
        )

        return response[StepsRecord.COUNT_TOTAL] ?: 0L
    }

    @JvmStatic
    fun readTodayStepCountForJava(context: Context): Long {
        return runBlocking {
            readTodayStepCountBlocking(context)
        }
    }




    @JvmStatic
    fun readLatestHeartRateBlocking(context: Context): Long? {
        return runBlocking {
            val client = HealthConnectClient.getOrCreate(context)
            val now = Instant.now()
            val yesterday = now.minusSeconds(60 * 60 * 24)

            val request = ReadRecordsRequest(
                HeartRateRecord::class,
                timeRangeFilter = TimeRangeFilter.between(yesterday, now)
            )

            val response = withContext(Dispatchers.IO) {
                client.readRecords(request)
            }

            response.records.firstOrNull()?.samples?.firstOrNull()?.beatsPerMinute
        }
    }
    @JvmStatic
    fun readTodayHeartRateStatsBlocking(context: Context): Triple<Double, Double, Double>? {
        return runBlocking {
            val client = HealthConnectClient.getOrCreate(context)

            val startTime = LocalDate.now().atStartOfDay(ZoneId.systemDefault()).toInstant()
            val endTime = Instant.now()

            val request = ReadRecordsRequest(
                recordType = HeartRateRecord::class,
                timeRangeFilter = TimeRangeFilter.between(startTime, endTime)
            )


            val response = withContext(Dispatchers.IO) {
                client.readRecords(request)
            }

            val bpmList = response.records.flatMap { it.samples }.map { it.beatsPerMinute }

            if (bpmList.isEmpty()) return@runBlocking null

            val avg = bpmList.average()
            val min = bpmList.minOrNull()?.toDouble() ?: avg
            val max = bpmList.maxOrNull()?.toDouble() ?: avg

            Triple(min, avg, max)
        }
    }


    @JvmStatic
    fun hasAllHeartRatePermissions(context: Context): Boolean {
        return runBlocking {
            val client = HealthConnectClient.getOrCreate(context)
            val granted = client.permissionController.getGrantedPermissions()
            granted.containsAll(getReadHeartRatePermission())
        }
    }

    @JvmStatic
    fun areHeartRatePermissionsGranted(context: Context): Boolean {
        return runBlocking {
            val client = HealthConnectClient.getOrCreate(context)
            val allGranted = client.permissionController.getGrantedPermissions()
            val required = HealthPermission.getReadPermission(HeartRateRecord::class)
            allGranted.containsAll(listOf(required))
        }
    }
    @JvmStatic
    fun getReadSleepPermissions(): Set<String> {
        return setOf(
            HealthPermission.getReadPermission(SleepSessionRecord::class)
        )
    }

    @JvmStatic
    fun areSleepPermissionsGranted(context: Context): Boolean {
        return runBlocking {
            val client = HealthConnectClient.getOrCreate(context)
            val granted = client.permissionController.getGrantedPermissions()
            granted.containsAll(getReadSleepPermissions())
        }
    }

    @JvmStatic
    fun readTodaySleepData(context: Context): Map<String, Long> = runBlocking {
        val client = HealthConnectClient.getOrCreate(context)
        val now = ZonedDateTime.now()
        val start = now.toLocalDate().minusDays(1).atStartOfDay(now.zone).toInstant()
        val end = now.toLocalDate().plusDays(1).atStartOfDay(now.zone).toInstant()
        Log.d("SleepDebug", "Sleep read window: from $start to $end")

        val response = client.readRecords(
            ReadRecordsRequest(SleepSessionRecord::class, TimeRangeFilter.between(start, end))
        )
        Log.d("SleepDebug", "Total sleep records: ${response.records.size}")

        val stageDur = mutableMapOf("Deep" to 0L, "Light" to 0L, "REM" to 0L)
        var total = 0L

        response.records.forEach { record ->
            Log.d("SleepDebug", "Session ${record.startTime} → ${record.endTime}, stages: ${record.stages.size}")
            total += record.endTime.toEpochMilli() - record.startTime.toEpochMilli()
            record.stages.forEach { stage ->
                val ms = stage.endTime.toEpochMilli() - stage.startTime.toEpochMilli()
                when (stage.stage) {
                    SleepSessionRecord.STAGE_TYPE_DEEP -> stageDur["Deep"] = stageDur["Deep"]!! + ms
                    SleepSessionRecord.STAGE_TYPE_LIGHT -> stageDur["Light"] = stageDur["Light"]!! + ms
                    SleepSessionRecord.STAGE_TYPE_REM -> stageDur["REM"] = stageDur["REM"]!! + ms
                    // STAGE_TYPE_AWAKE is ignored
                }
            }
        }

        stageDur["Total"] = total
        Log.d("SleepDebug", "Final sleep stage durations: $stageDur")
        stageDur
    }





}

