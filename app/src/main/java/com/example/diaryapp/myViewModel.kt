package com.example.diaryapp

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.MutableLiveData
import android.widget.Toast

//view model to manage diary entries and UI
class MyViewModel(application: Application) : AndroidViewModel(application) {

    //to hold search query entered by user
    val searchQuery = MutableLiveData<String>("")
    //hold list of entries to display
    val displayedEntries = MutableLiveData<List<DiaryEntry>>()
    //date to filter by
    val filterDate = MutableLiveData<String>("")
    // date selected for creating a new diary entry
    private val _selectedDate = MutableLiveData<String>()
    val selectedDate: MutableLiveData<String> get() = _selectedDate

    //helper class for SQLite database operations
    private val dbHelper = DiaryDatabaseHelper(application)

    init {
        _selectedDate.value = "" //no date at first
        displayedEntries.value = dbHelper.getAllEntries() //start app with all entries
    }

    //add new entries
    fun addEntry(entry: DiaryEntry) {
        val allEntries = dbHelper.getAllEntries()
        if (allEntries.size >= 50) { //make sure number of entries doesn't exceed 50
            //show a message to the user
             Toast.makeText(getApplication(), "Maximum of 50 entries reached", Toast.LENGTH_SHORT).show()
            return  // do not add new entry
        }

        dbHelper.addEntry(entry)
        filterList() //show refreshed list after adding
    }

    //update existing entry
    fun editEntry(entry: DiaryEntry, newText: String) {
        dbHelper.updateEntry(entry, newText)
        filterList()
    }

    //delete entry from database
    fun deleteEntry(entry: DiaryEntry) {
        dbHelper.deleteEntry(entry)
        filterList()
    }

    //update search query
    fun setSearchQuery(query: String) {
        searchQuery.value = query
        filterList()
    }

    //filter by date and refresh the displayed list
    fun setFilterDate(date: String) {
        filterDate.value = date
        filterList()
    }

    //get entries after applying both search and filter query
    private fun filterList() {
        val all = dbHelper.getAllEntries()
        val q = searchQuery.value?.lowercase() ?: "" //current search query
        val filterD = filterDate.value ?: "" //current date filter

        displayedEntries.value = all.filter { entry ->
            val matchesQuery = q.isEmpty() ||
                    entry.text.lowercase().contains(q) ||
                    entry.date.contains(q) //match text or date
            val matchesDate = filterD.isEmpty() || entry.date == filterD
            matchesQuery && matchesDate //include only entries matching both
        }
    }
}
