package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "users")
data class User(
    @PrimaryKey val userId: String,
    val name: String,
    val role: String, // "teacher", "student", "parent"
    val password: String,
    val classOrDesignation: String = "", // e.g., "Class 10", "Math Head"
    val extraInfo: String = "" // For parents, this is the studentId of their child
)

@Entity(tableName = "notices")
data class Notice(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val title: String,
    val description: String,
    val date: String,
    val authorName: String
)

@Entity(tableName = "attendance")
data class Attendance(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val userId: String,
    val userName: String,
    val role: String, // "teacher" or "student"
    val date: String, // "YYYY-MM-DD"
    val isPresent: Boolean
)

@Entity(tableName = "results")
data class SchoolResult(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val studentId: String,
    val studentName: String,
    val subject: String,
    val marksObtained: Double,
    val maxMarks: Double = 100.0,
    val grade: String,
    val remarks: String,
    val examTerm: String = "Final Term"
)

@Entity(tableName = "events")
data class SchoolEvent(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val title: String,
    val description: String,
    val date: String, // "YYYY-MM-DD"
    val type: String // "Holiday", "Exam", "Sports", "Meeting", "Other"
)

@Entity(tableName = "videos")
data class SchoolVideo(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val title: String,
    val description: String,
    val videoUrl: String, // Can be YT or educational link or offline asset
    val uploaderName: String,
    val date: String
)
