package com.example.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface SchoolDao {

    // --- User Queries ---
    @Query("SELECT * FROM users WHERE userId = :userId LIMIT 1")
    suspend fun getUserById(userId: String): User?

    @Query("SELECT * FROM users WHERE role = :role")
    fun getUsersByRole(role: String): Flow<List<User>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertUser(user: User)

    // --- Notice Queries ---
    @Query("SELECT * FROM notices ORDER BY id DESC")
    fun getAllNotices(): Flow<List<Notice>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertNotice(notice: Notice)

    @Delete
    suspend fun deleteNotice(notice: Notice)

    // --- Attendance Queries ---
    @Query("SELECT * FROM attendance ORDER BY date DESC")
    fun getAllAttendance(): Flow<List<Attendance>>

    @Query("SELECT * FROM attendance WHERE userId = :userId ORDER BY date DESC")
    fun getAttendanceForUser(userId: String): Flow<List<Attendance>>

    @Query("SELECT * FROM attendance WHERE role = :role ORDER BY date DESC")
    fun getAttendanceForRole(role: String): Flow<List<Attendance>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAttendance(attendance: Attendance)

    // --- Result Queries ---
    @Query("SELECT * FROM results ORDER BY id DESC")
    fun getAllResults(): Flow<List<SchoolResult>>

    @Query("SELECT * FROM results WHERE studentId = :studentId ORDER BY id DESC")
    fun getResultsForStudent(studentId: String): Flow<List<SchoolResult>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertResult(result: SchoolResult)

    @Delete
    suspend fun deleteResult(result: SchoolResult)

    // --- Event Queries ---
    @Query("SELECT * FROM events ORDER BY date ASC")
    fun getAllEvents(): Flow<List<SchoolEvent>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertEvent(event: SchoolEvent)

    @Delete
    suspend fun deleteEvent(event: SchoolEvent)

    // --- Video Queries ---
    @Query("SELECT * FROM videos ORDER BY id DESC")
    fun getAllVideos(): Flow<List<SchoolVideo>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertVideo(video: SchoolVideo)

    @Delete
    suspend fun deleteVideo(video: SchoolVideo)
}
