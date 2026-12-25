package com.newrozSoft.rojhejmer.data

import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import android.util.Log
import java.io.File
import java.io.FileOutputStream
import java.io.IOException

class PrayerTimesDatabaseHelper private constructor(private val context: Context) :
    SQLiteOpenHelper(context.applicationContext, DB_NAME, null, DB_VERSION) {

    companion object {
        private const val DB_NAME = "rojhejmer_offline_times.db"
        private const val DB_VERSION = 5
        private const val TAG = "PrayerTimesDB"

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
    fun getPrayerTimesForLocation(lat: Double, lng: Double, dateString: String): PrayerTimesFromDb? {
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

        if (sourceId != -1) {
            // 2. Fetch prayer times using the mapped source_id and date (format: MM-DD)
            val cursor = db.rawQuery(
                "SELECT fajr, sunrise, dhuhr, asr, maghrib, isha FROM prayer_times WHERE source_id = ? AND date = ?",
                arrayOf(sourceId.toString(), dateString)
            )

            if (cursor.moveToFirst()) {
                result = PrayerTimesFromDb(
                    fajr = cursor.getString(0),
                    sunrise = cursor.getString(1),
                    dhuhr = cursor.getString(2),
                    asr = cursor.getString(3),
                    maghrib = cursor.getString(4),
                    isha = cursor.getString(5)
                )
            }
            cursor.close()
        }
        
        // Do not call db.close() here; SQLiteOpenHelper manages open connections efficiently
        return result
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
