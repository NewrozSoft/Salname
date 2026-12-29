package com.newrozSoft.rojhejmer.data

import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import android.location.Location
import android.util.Log
import java.io.File
import java.io.FileOutputStream
import java.io.IOException
import java.util.Calendar

class PrayerTimesDatabaseHelper private constructor(private val context: Context) :
    SQLiteOpenHelper(context.applicationContext, DB_NAME, null, DB_VERSION) {

    companion object {
        private const val DB_NAME = "rojhejmer_offline_times.db"
        private const val DB_VERSION = 5
        private const val TAG = "PrayerTimesDB"

        // A table is only valid around the place it was made for.
        private const val MAX_TABLE_DISTANCE_METERS = 60_000f

        @Volatile
        private var instance: PrayerTimesDatabaseHelper? = null

        fun getInstance(context: Context): PrayerTimesDatabaseHelper {
            return instance ?: synchronized(this) {
                instance ?: PrayerTimesDatabaseHelper(context.applicationContext).also { instance = it }
            }
        }
    }

    private val dbPath: String = context.getDatabasePath(DB_NAME).path

    init {
        copyDatabaseIfNotExist()
    }

    private fun copyDatabaseIfNotExist() {
        val dbFile = File(dbPath)
        if (!dbFile.exists()) {
            dbFile.parentFile?.mkdirs()
            try {
                copyDatabase()
                Log.d(TAG, "Database copied successfully.")
            } catch (e: IOException) {
                Log.e(TAG, "Error copying database", e)
            }
        }
    }

    private fun copyDatabase() {
        context.assets.open("databases/$DB_NAME").use { inputStream ->
            FileOutputStream(dbPath).use { outputStream ->
                val buffer = ByteArray(1024)
                var length: Int
                while (inputStream.read(buffer).also { length = it } > 0) {
                    outputStream.write(buffer, 0, length)
                }
                outputStream.flush()
            }
        }
    }

    override fun onCreate(db: SQLiteDatabase?) {
        // Nothing to do here since we're using a pre-populated DB
    }

    override fun onUpgrade(db: SQLiteDatabase?, oldVersion: Int, newVersion: Int) {
        // Drop and recopy if version changes
        if (newVersion > oldVersion) {
            File(dbPath).delete()
            copyDatabaseIfNotExist()
        }
    }

    /**
     * Gets pre-calculated prayer times from the SQLite DB.
     * @param cityId The ID of the city (e.g. "ir_sanandaj")
     * @param dateString The date in "DD-MM-YYYY" format
     */
    fun getPrayerTimesForLocation(lat: Double, lng: Double, dateString: String, year: Int): PrayerTimesFromDb? {
        var result: PrayerTimesFromDb? = null
        val db = readableDatabase
        
        // 1. Find the nearest city id, BUT ONLY if it's within a reasonable bounding box (e.g. ~1.5 degrees / ~150km)
        // This ensures users in Europe/America don't incorrectly match with a city in the Middle East.
        val threshold = 1.5 
        val cursorCity = db.rawQuery(
            "SELECT source_id, ((lat - ?) * (lat - ?) + (lon - ?) * (lon - ?)) AS dist FROM cities WHERE abs(lat - ?) < ? AND abs(lon - ?) < ? ORDER BY dist ASC LIMIT 1",
            arrayOf(
                lat.toString(), lat.toString(), lng.toString(), lng.toString(),
                lat.toString(), threshold.toString(), lng.toString(), threshold.toString()
            )
        )
        
        var sourceId = -1
        if (cursorCity.moveToFirst()) {
            sourceId = cursorCity.getInt(0)
        }
        cursorCity.close()

        if (sourceId != -1 && isTableNearby(db, sourceId, lat, lng)) {
            // 2. Fetch prayer times using the mapped source_id and date (format: MM-DD)
            val cursor = db.rawQuery(
                "SELECT fajr, sunrise, dhuhr, asr, maghrib, isha FROM prayer_times WHERE source_id = ? AND date = ?",
                arrayOf(sourceId.toString(), dateString)
            )

            if (cursor.moveToFirst()) {
                // The tables hold standard time, so add daylight saving for that date.
                val dst = daylightSavingMinutes(year, dateString)
                fun time(column: Int) =
                    PrayerTimesCalculator.formatDbTimeWithOffset(cursor.getString(column), dst)
                result = PrayerTimesFromDb(
                    fajr = time(0),
                    sunrise = time(1),
                    dhuhr = time(2),
                    asr = time(3),
                    maghrib = time(4),
                    isha = time(5)
                )
            }
            cursor.close()
        }
        
        // Do not call db.close() here; SQLiteOpenHelper manages open connections efficiently
        return result
    }

    /** True when the location the table belongs to is close enough to use it. */
    private fun isTableNearby(db: SQLiteDatabase, sourceId: Int, lat: Double, lng: Double): Boolean {
        db.rawQuery("SELECT lat, lon FROM cities WHERE id = ?", arrayOf(sourceId.toString())).use { cursor ->
            if (!cursor.moveToFirst()) return false
            val distance = FloatArray(1)
            Location.distanceBetween(lat, lng, cursor.getDouble(0), cursor.getDouble(1), distance)
            return distance[0] <= MAX_TABLE_DISTANCE_METERS
        }
    }

    /** Daylight saving in the device time zone on the given "MM-DD" date. */
    private fun daylightSavingMinutes(year: Int, dateString: String): Int {
        val (month, day) = dateString.split("-").map { it.toInt() }
        val calendar = Calendar.getInstance()
        calendar.set(year, month - 1, day, 12, 0)
        return calendar.get(Calendar.DST_OFFSET) / 60_000
    }

    /**
     * Searches cities by name from the offline database.
     */
    fun searchCities(query: String, limit: Int = 30): List<PrayerCity> {
        val result = ArrayList<PrayerCity>()
        val trimmed = query.trim()
        if (trimmed.isEmpty()) return result
        try {
            val db = readableDatabase
            val cursor = db.rawQuery(
                "SELECT name, country, lat, lon, source_id FROM cities " +
                    "WHERE name LIKE ? ORDER BY CASE WHEN name LIKE ? THEN 0 ELSE 1 END, name ASC LIMIT ?",
                arrayOf("%$trimmed%", "$trimmed%", limit.toString())
            )
            while (cursor.moveToNext()) {
                result.add(
                    PrayerCity(
                        name = cursor.getString(0) ?: "",
                        country = cursor.getString(1) ?: "",
                        latitude = cursor.getDouble(2),
                        longitude = cursor.getDouble(3),
                        sourceId = cursor.getInt(4)
                    )
                )
            }
            cursor.close()
        } catch (e: Exception) {
            Log.e(TAG, "Error searching cities", e)
        }
        return result
    }

    /**
     * Gets the nearest city name from the SQLite DB based on latitude and longitude coordinates.
     */
    fun getNearestCityName(lat: Double, lng: Double): String? {
        var cityName: String? = null
        val threshold = 1.5
        try {
            val db = readableDatabase
            val cursor = db.rawQuery(
                "SELECT name, ((lat - ?) * (lat - ?) + (lon - ?) * (lon - ?)) AS dist " +
                    "FROM cities WHERE abs(lat - ?) < ? AND abs(lon - ?) < ? ORDER BY dist ASC LIMIT 1",
                arrayOf(
                    lat.toString(), lat.toString(), lng.toString(), lng.toString(),
                    lat.toString(), threshold.toString(), lng.toString(), threshold.toString()
                )
            )
            if (cursor.moveToFirst()) {
                val distSq = cursor.getDouble(1)
                if (distSq <= threshold * threshold) {
                    cityName = cursor.getString(0)
                }
            }
            cursor.close()
        } catch (e: Exception) {
            Log.e(TAG, "Error resolving nearest city from DB", e)
        }
        return cityName
    }
}

data class PrayerTimesFromDb(
    val fajr: String,
    val sunrise: String,
    val dhuhr: String,
    val asr: String,
    val maghrib: String,
    val isha: String
)

data class PrayerCity(
    val name: String,
    val country: String,
    val latitude: Double,
    val longitude: Double,
    val sourceId: Int
)
