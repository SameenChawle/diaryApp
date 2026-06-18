package com.example.diaryapp

import android.content.ContentProvider
import android.content.ContentValues
import android.content.UriMatcher
import android.database.Cursor
import android.database.MatrixCursor
import android.net.Uri

//to allow other apps to view content of this app
class DiaryContentProvider : ContentProvider() {

    companion object {
        //unique name for provider
        const val AUTHORITY = "com.example.diaryapp.provider"

        //uri for other app to use to access data from this app
        val CONTENT_URI: Uri = Uri.parse("content://$AUTHORITY/entries")

        const val ENTRIES = 1

        //checking if someone's asking for entries
        private val uriMatcher = UriMatcher(UriMatcher.NO_MATCH).apply {
            addURI(AUTHORITY, "entries", ENTRIES)
        }
    }

    //access SQLite database
    private lateinit var dbHelper: DiaryDatabaseHelper

    override fun onCreate(): Boolean {
        dbHelper = DiaryDatabaseHelper(context!!)
        return true
    }

    //function that will return data when queried for diary entries
    override fun query(
        uri: Uri,
        projection: Array<out String>?,
        selection: String?,
        selectionArgs: Array<out String>?,
        sortOrder: String?
    ): Cursor? {
        //if uri doesnt match, return nothing
        if (uriMatcher.match(uri) != ENTRIES)
        {
            return null
        }

        //getting all entries from the database
        val entries = dbHelper.getAllEntries()
        //create object with column names
        val cursor = MatrixCursor(arrayOf("date", "text", "imageUri"))
        for (e in entries) {
            cursor.addRow(arrayOf(e.date, e.text, e.imageUri))
        }
        return cursor
    }

    //functions are not used currently so they return null
    override fun getType(uri: Uri): String? = null
    override fun insert(uri: Uri, values: ContentValues?): Uri? = null
    override fun delete(uri: Uri, selection: String?, selectionArgs: Array<out String>?): Int = 0
    override fun update(uri: Uri, values: ContentValues?, selection: String?, selectionArgs: Array<out String>?): Int = 0
}
