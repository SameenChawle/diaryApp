package com.example.diaryapp

import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import android.content.ContentValues
import android.database.Cursor

//class to help create and manage diary SQLite database
class DiaryDatabaseHelper(context: Context) :
    SQLiteOpenHelper(context, DATABASE_NAME, null, DATABASE_VERSION) {

    companion object {
        private const val DATABASE_NAME = "diary.db"
        private const val DATABASE_VERSION = 1

        //table name and column names
        const val TABLE_NAME = "entries"
        const val COLUMN_DATE = "date"
        const val COLUMN_TEXT = "text"
        const val COLUMN_IMAGE_URI = "imageUri"
    }

    override fun onCreate(db: SQLiteDatabase) {
        //sql command to create the diary table
        val createTable = """
            CREATE TABLE $TABLE_NAME (
                $COLUMN_DATE TEXT NOT NULL,
                $COLUMN_TEXT TEXT NOT NULL,
                $COLUMN_IMAGE_URI TEXT
            )
        """.trimIndent()
        db.execSQL(createTable)
    }

    //for upgrading the table
    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        db.execSQL("DROP TABLE IF EXISTS $TABLE_NAME")
        onCreate(db)
    }

    //adding a new diary entry
    fun addEntry(entry: DiaryEntry) {
        val db = writableDatabase //open database for writing
        val values = ContentValues().apply {
            //storing date text and image
            put(COLUMN_DATE, entry.date)
            put(COLUMN_TEXT, entry.text)
            put(COLUMN_IMAGE_URI, entry.imageUri)
        }
        db.insert(TABLE_NAME, null, values)//insert into table
        db.close()
    }

    //for updating text of existing diary entry
    fun updateEntry(oldEntry: DiaryEntry, newText: String) {
        val db = writableDatabase
        val values = ContentValues().apply { put(COLUMN_TEXT, newText) }
        db.update(
            TABLE_NAME,
            values,
            "$COLUMN_DATE=? AND $COLUMN_TEXT=?",
            arrayOf(oldEntry.date, oldEntry.text)
        )
        db.close()
    }

    //deleting a diary entry
    fun deleteEntry(entry: DiaryEntry) {
        val db = writableDatabase
        db.delete(
            TABLE_NAME,
            "$COLUMN_DATE=? AND $COLUMN_TEXT=?",
            arrayOf(entry.date, entry.text)
        )
        db.close()
    }

    fun getAllEntries(): List<DiaryEntry> {
        val list = mutableListOf<DiaryEntry>()
        val db = readableDatabase
        val cursor: Cursor = db.query(
            TABLE_NAME, null, null, null, null, null, "$COLUMN_DATE ASC" //sort by date
        )
        if (cursor.moveToFirst()) {
            do {
                val date = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_DATE))
                val text = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_TEXT))
                val imageUri = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_IMAGE_URI))
                list.add(DiaryEntry(date, text, imageUri))
            } while (cursor.moveToNext())
        }
        cursor.close()
        db.close()
        return list
    }

    //delete all entries from the diary
    fun clearAll() {
        val db = writableDatabase
        db.delete(TABLE_NAME, null, null)
        db.close()
    }
}
