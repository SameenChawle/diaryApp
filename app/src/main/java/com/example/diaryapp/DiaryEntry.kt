package com.example.diaryapp

//class to represent a single diary entry
data class DiaryEntry(
    val date: String,
    val text: String,
    val imageUri: String? = null //optional image
)
