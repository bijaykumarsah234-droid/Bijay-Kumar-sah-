package com.example.data

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.firstOrNull
import java.text.SimpleDateFormat
import java.util.*

class SchoolRepository(private val schoolDao: SchoolDao) {

    // --- Authentication ---
    suspend fun authenticate(userId: String, password: String): User? {
        val user = schoolDao.getUserById(userId)
        return if (user != null && user.password == password) user else null
    }

    suspend fun registerUser(user: User): Boolean {
        val existing = schoolDao.getUserById(user.userId)
        if (existing != null) return false
        schoolDao.insertUser(user)
        return true
    }

    suspend fun getUser(userId: String): User? {
        return schoolDao.getUserById(userId)
    }

    // --- Notices ---
    val allNotices: Flow<List<Notice>> = schoolDao.getAllNotices()
    suspend fun uploadNotice(notice: Notice) = schoolDao.insertNotice(notice)
    suspend fun deleteNotice(notice: Notice) = schoolDao.deleteNotice(notice)

    // --- Attendance ---
    val allAttendance: Flow<List<Attendance>> = schoolDao.getAllAttendance()
    fun getAttendanceForUser(userId: String): Flow<List<Attendance>> = schoolDao.getAttendanceForUser(userId)
    fun getAttendanceForRole(role: String): Flow<List<Attendance>> = schoolDao.getAttendanceForRole(role)
    suspend fun recordAttendance(attendance: Attendance) = schoolDao.insertAttendance(attendance)

    // --- Results ---
    val allResults: Flow<List<SchoolResult>> = schoolDao.getAllResults()
    fun getResultsForStudent(studentId: String): Flow<List<SchoolResult>> = schoolDao.getResultsForStudent(studentId)
    suspend fun uploadResult(result: SchoolResult) = schoolDao.insertResult(result)
    suspend fun deleteResult(result: SchoolResult) = schoolDao.deleteResult(result)

    // --- Calendar Events ---
    val allEvents: Flow<List<SchoolEvent>> = schoolDao.getAllEvents()
    suspend fun addEvent(event: SchoolEvent) = schoolDao.insertEvent(event)
    suspend fun deleteEvent(event: SchoolEvent) = schoolDao.deleteEvent(event)

    // --- Videos ---
    val allVideos: Flow<List<SchoolVideo>> = schoolDao.getAllVideos()
    suspend fun uploadVideo(video: SchoolVideo) = schoolDao.insertVideo(video)
    suspend fun deleteVideo(video: SchoolVideo) = schoolDao.deleteVideo(video)

    // --- Pre-seeding database ---
    suspend fun preseedDatabaseIfEmpty() {
        // Check if we already have users
        val existingUsers = schoolDao.getUsersByRole("teacher").firstOrNull()
        if (existingUsers.isNullOrEmpty()) {
            // Seed Users
            val users = listOf(
                User("teacher1", "Mr. Bijay Sah", "teacher", "pass123", "Mathematics Head"),
                User("teacher2", "Mrs. Sunita Kumari", "teacher", "pass123", "Science Head"),
                User("student1", "Amit Kumar Ganesh", "student", "pass123", "Class 10", "Parent: Ramesh Ganesh"),
                User("student2", "Pooja Yadav", "student", "pass123", "Class 9", "Parent: Suresh Yadav"),
                User("parent1", "Ramesh Ganesh", "parent", "pass123", "Parent", "student1"),
                User("parent2", "Suresh Yadav", "parent", "pass123", "Parent", "student2")
            )
            for (u in users) {
                schoolDao.insertUser(u)
            }

            // Seed Notices
            val notices = listOf(
                Notice(0, "First Term Examination Schedule", "The First Term Examinations will commence from June 15, 2026. All students are required to clear any outstanding school fees before collecting their admit cards.", "2026-05-25", "Principal Office"),
                Notice(0, "Holiday Notice - Nepal Republic Day", "The school will remain closed on May 29, 2026 (Jestha 15) in celebration of Republic Day of Nepal.", "2026-05-27", "Admin Office"),
                Notice(0, "Science Exhibition 2026", "A Science and Arts Exhibition is scheduled for June 5, 2026. All classroom models should be submitted to Mrs. Sunita Kumari by June 3.", "2026-05-20", "Science Club")
            )
            for (n in notices) {
                schoolDao.insertNotice(n)
            }

            // Seed Calendar Events
            val dateFormat = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
            val calendar = Calendar.getInstance()
            
            // Format dates relative to today
            val todayStr = dateFormat.format(calendar.time)
            
            calendar.add(Calendar.DAY_OF_YEAR, 2)
            val republicDayStr = dateFormat.format(calendar.time) // approx Republic day
            
            calendar.add(Calendar.DAY_OF_YEAR, 7)
            val exhibitionStr = dateFormat.format(calendar.time)

            calendar.add(Calendar.DAY_OF_YEAR, 10)
            val examStartStr = dateFormat.format(calendar.time)

            val events = listOf(
                SchoolEvent(0, "Today's Briefing Meeting", "Morning assembly briefing for teachers regarding online result uploads.", todayStr, "Meeting"),
                SchoolEvent(0, "Republic Day Celebration", "Republic Day national holiday. School is closed.", republicDayStr, "Holiday"),
                SchoolEvent(0, "Annual Science & Craft Exhibition", "Creative projects showcase at the main block hall.", exhibitionStr, "Sports"),
                SchoolEvent(0, "First Term Examination Starts", "Major examination schedule for all classes.", examStartStr, "Exam")
            )
            for (e in events) {
                schoolDao.insertEvent(e)
            }

            // Seed Attendance (teachers & students) for today and yesterday
            calendar.time = Date()
            val day0 = dateFormat.format(calendar.time)
            calendar.add(Calendar.DAY_OF_YEAR, -1)
            val dayMinus1 = dateFormat.format(calendar.time)

            val attendances = listOf(
                Attendance(0, "teacher1", "Mr. Bijay Sah", "teacher", day0, true),
                Attendance(0, "teacher2", "Mrs. Sunita Kumari", "teacher", day0, true),
                Attendance(0, "student1", "Amit Kumar Ganesh", "student", day0, true),
                Attendance(0, "student2", "Pooja Yadav", "student", day0, false), // absent today

                Attendance(0, "teacher1", "Mr. Bijay Sah", "teacher", dayMinus1, true),
                Attendance(0, "teacher2", "Mrs. Sunita Kumari", "teacher", dayMinus1, true),
                Attendance(0, "student1", "Amit Kumar Ganesh", "student", dayMinus1, true),
                Attendance(0, "student2", "Pooja Yadav", "student", dayMinus1, true)
            )
            for (a in attendances) {
                schoolDao.insertAttendance(a)
            }

            // Seed Results for amit (student1) and pooja (student2)
            val results = listOf(
                SchoolResult(0, "student1", "Amit Kumar Ganesh", "Mathematics", 92.0, 100.0, "A+", "Excellent performance, keep it up!", "Unit Test I"),
                SchoolResult(0, "student1", "Amit Kumar Ganesh", "Science", 85.0, 100.0, "A", "Very good understanding of physics", "Unit Test I"),
                SchoolResult(0, "student1", "Amit Kumar Ganesh", "English", 78.0, 100.0, "B+", "Good efforts, minor spelling spelling improvements needed", "Unit Test I"),
                
                SchoolResult(0, "student2", "Pooja Yadav", "Mathematics", 88.0, 100.0, "A", "Strong math logic, highly interactive", "Unit Test I"),
                SchoolResult(0, "student2", "Pooja Yadav", "Science", 94.0, 100.0, "A+", "Outstanding marks and research work", "Unit Test I")
            )
            for (r in results) {
                schoolDao.insertResult(r)
            }

            // Seed Videos
            val videos = listOf(
                SchoolVideo(0, "Introduction to Trigonometry - Class 10", "Learn the essential concepts of tri-angles, helper ratios high scoring tips by Mr. Bijay Sah.", "https://www.youtube.com/watch?v=g8V3Lp1XlO8", "Mr. Bijay Sah", "2026-05-22"),
                SchoolVideo(0, "Photosynthesis Process and Solar Energy", "Visual animated video showing plant cellular functions during chloroplast activities.", "https://www.youtube.com/watch?v=D1Ymc311XS4", "Mrs. Sunita Kumari", "2026-05-24"),
                SchoolVideo(0, "Shree Ganesh School Playground Tour", "A look at our state of the art campus and playground facilities in dakneshwori.", "https://www.youtube.com/watch?v=dQw4w9WgXcQ", "Admin Team", "2026-05-26")
            )
            for (v in videos) {
                schoolDao.insertVideo(v)
            }
        }
    }
}
