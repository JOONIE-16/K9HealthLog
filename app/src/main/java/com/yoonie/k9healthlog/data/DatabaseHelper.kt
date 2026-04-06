package com.yoonie.k9healthlog.data

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper

class DatabaseHelper(context: Context) :
    SQLiteOpenHelper(context, DB_NAME, null, DB_VERSION) {

    companion object {
        const val DB_NAME    = "k9health.db"
        const val DB_VERSION = 1
        const val TABLE      = "health_events"
        const val COL_ID     = "id"
        const val COL_TITLE  = "title"
        const val COL_DESC   = "description"
        const val COL_CAT    = "category"
        const val COL_DATE   = "date"
        const val COL_STATUS = "status"
    }

    override fun onCreate(db: SQLiteDatabase) {
        db.execSQL("""
            CREATE TABLE $TABLE (
                $COL_ID     INTEGER PRIMARY KEY AUTOINCREMENT,
                $COL_TITLE  TEXT NOT NULL,
                $COL_DESC   TEXT,
                $COL_CAT    TEXT NOT NULL,
                $COL_DATE   TEXT NOT NULL,
                $COL_STATUS TEXT NOT NULL DEFAULT 'Activo'
            )
        """.trimIndent())
    }

    override fun onUpgrade(db: SQLiteDatabase, oldV: Int, newV: Int) {
        db.execSQL("DROP TABLE IF EXISTS $TABLE")
        onCreate(db)
    }

    // ─── CREATE ───────────────────────────────────────────
    fun insertEvent(event: HealthEvent): Long {
        val cv = ContentValues().apply {
            put(COL_TITLE,  event.title)
            put(COL_DESC,   event.description)
            put(COL_CAT,    event.category)
            put(COL_DATE,   event.date)
            put(COL_STATUS, event.status)
        }
        return writableDatabase.insert(TABLE, null, cv)
    }

    // ─── READ (todos) ────────────────────────────────────
    fun getAllEvents(): List<HealthEvent> {
        val list = mutableListOf<HealthEvent>()
        val cursor = readableDatabase.query(
            TABLE, null, null, null, null, null, "$COL_DATE DESC"
        )
        cursor.use {
            while (it.moveToNext()) list.add(it.toEvent())
        }
        return list
    }

    // ─── READ (por categoría) ────────────────────────────
    fun getEventsByCategory(category: String): List<HealthEvent> {
        val list = mutableListOf<HealthEvent>()
        val cursor = readableDatabase.query(
            TABLE, null,
            "$COL_CAT = ?", arrayOf(category),
            null, null, "$COL_DATE DESC"
        )
        cursor.use {
            while (it.moveToNext()) list.add(it.toEvent())
        }
        return list
    }

    // ─── UPDATE ──────────────────────────────────────────
    fun updateEvent(event: HealthEvent): Int {
        val cv = ContentValues().apply {
            put(COL_TITLE,  event.title)
            put(COL_DESC,   event.description)
            put(COL_CAT,    event.category)
            put(COL_DATE,   event.date)
            put(COL_STATUS, event.status)
        }
        return writableDatabase.update(TABLE, cv, "$COL_ID = ?", arrayOf(event.id.toString()))
    }

    // ─── DELETE ──────────────────────────────────────────
    fun deleteEvent(id: Int): Int {
        return writableDatabase.delete(TABLE, "$COL_ID = ?", arrayOf(id.toString()))
    }

    // ─── Helper extension ────────────────────────────────
    private fun android.database.Cursor.toEvent() = HealthEvent(
        id          = getInt(getColumnIndexOrThrow(COL_ID)),
        title       = getString(getColumnIndexOrThrow(COL_TITLE)),
        description = getString(getColumnIndexOrThrow(COL_DESC)) ?: "",
        category    = getString(getColumnIndexOrThrow(COL_CAT)),
        date        = getString(getColumnIndexOrThrow(COL_DATE)),
        status      = getString(getColumnIndexOrThrow(COL_STATUS))
    )
}