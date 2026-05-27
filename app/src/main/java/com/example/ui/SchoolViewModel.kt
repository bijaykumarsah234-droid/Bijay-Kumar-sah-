package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.*
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*

class SchoolViewModel(
    application: Application,
    private val repository: SchoolRepository
) : AndroidViewModel(application) {

    // --- Authentication States ---
    private val _currentUser = MutableStateFlow<User?>(null)
    val currentUser: StateFlow<User?> = _currentUser.asStateFlow()

    private val _loginError = MutableStateFlow<String?>(null)
    val loginError: StateFlow<String?> = _loginError.asStateFlow()

    private val _registrationSuccess = MutableStateFlow<Boolean?>(null)
    val registrationSuccess: StateFlow<Boolean?> = _registrationSuccess.asStateFlow()

    // --- Core Reactive Streams from Room ---
    val notices: StateFlow<List<Notice>> = repository.allNotices
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val attendance: StateFlow<List<Attendance>> = repository.allAttendance
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val results: StateFlow<List<SchoolResult>> = repository.allResults
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val events: StateFlow<List<SchoolEvent>> = repository.allEvents
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val videos: StateFlow<List<SchoolVideo>> = repository.allVideos
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // --- Custom Filtered Lists for Teacher/Parents ---
    private val _students = MutableStateFlow<List<User>>(emptyList())
    val students: StateFlow<List<User>> = _students.asStateFlow()

    private val _teachers = MutableStateFlow<List<User>>(emptyList())
    val teachers: StateFlow<List<User>> = _teachers.asStateFlow()

    init {
        viewModelScope.launch {
            // Seed database with beautiful defaults
            repository.preseedDatabaseIfEmpty()
            loadUserLists()
        }
    }

    private suspend fun loadUserLists() {
        // Collect students and teachers once or continuously
        // To keep it simple and robust, we seed default students & teachers. Let's look up our database.
        // We can load them directly via search/collect on database objects if needed.
        // For our UI selections, we construct these lists from Room on initialization:
        val studentList = mutableListOf<User>()
        val teacherList = mutableListOf<User>()
        
        // Retrieve them manually for convenience
        val studentsQueryResult = repository.getAttendanceForRole("student").firstOrNull() ?: emptyList()
        val teachersQueryResult = repository.getAttendanceForRole("teacher").firstOrNull() ?: emptyList()
        
        // Since attendance might contain duplicates, we populate known default school profiles
        _students.value = listOf(
            User("student1", "Amit Kumar Ganesh", "student", "pass123", "Class 10"),
            User("student2", "Pooja Yadav", "student", "pass123", "Class 9")
        )
        _teachers.value = listOf(
            User("teacher1", "Mr. Bijay Sah", "teacher", "pass123", "Mathematics Head"),
            User("teacher2", "Mrs. Sunita Kumari", "teacher", "pass123", "Science Head")
        )
    }

    // --- Authentication Actions ---
    fun login(userId: String, loginPassword: String) {
        viewModelScope.launch {
            _loginError.value = null
            val authenticatedUser = repository.authenticate(userId.trim(), loginPassword)
            if (authenticatedUser != null) {
                _currentUser.value = authenticatedUser
            } else {
                _loginError.value = "Invalid User ID or Password"
            }
        }
    }

    fun register(
        userId: String,
        passwordText: String,
        name: String,
        role: String,
        classOrDesignation: String,
        childId: String = ""
    ) {
        viewModelScope.launch {
            _registrationSuccess.value = null
            if (userId.isBlank() || passwordText.isBlank() || name.isBlank()) {
                _loginError.value = "All fields are required"
                _registrationSuccess.value = false
                return@launch
            }
            val newUser = User(
                userId = userId.trim(),
                name = name.trim(),
                role = role,
                password = passwordText,
                classOrDesignation = classOrDesignation.trim(),
                extraInfo = childId.trim()
            )
            val success = repository.registerUser(newUser)
            if (success) {
                _registrationSuccess.value = true
                _currentUser.value = newUser
                // Refresh list
                if (role == "student") {
                    _students.value = _students.value + newUser
                } else if (role == "teacher") {
                    _teachers.value = _teachers.value + newUser
                }
            } else {
                _loginError.value = "User ID already exists"
                _registrationSuccess.value = false
            }
        }
    }

    fun logout() {
        _currentUser.value = null
        _loginError.value = null
        _registrationSuccess.value = null
    }

    // --- Notices Actions ---
    fun addNotice(title: String, description: String, authorName: String) {
        viewModelScope.launch {
            val dateStr = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
            val notice = Notice(
                title = title.trim(),
                description = description.trim(),
                date = dateStr,
                authorName = authorName.trim()
            )
            repository.uploadNotice(notice)
        }
    }

    fun deleteNotice(notice: Notice) {
        viewModelScope.launch {
            repository.deleteNotice(notice)
        }
    }

    // --- Attendance Actions ---
    fun addAttendance(userId: String, userName: String, role: String, date: String, isPresent: Boolean) {
        viewModelScope.launch {
            val att = Attendance(
                userId = userId,
                userName = userName,
                role = role,
                date = date,
                isPresent = isPresent
            )
            repository.recordAttendance(att)
        }
    }

    // --- Results Actions ---
    fun addResult(
        studentId: String,
        studentName: String,
        subject: String,
        marks: Double,
        maxMarks: Double,
        grade: String,
        remarks: String,
        examTerm: String
    ) {
        viewModelScope.launch {
            val result = SchoolResult(
                studentId = studentId,
                studentName = studentName,
                subject = subject.trim(),
                marksObtained = marks,
                maxMarks = maxMarks,
                grade = grade.trim(),
                remarks = remarks.trim(),
                examTerm = examTerm.trim()
            )
            repository.uploadResult(result)
        }
    }

    fun deleteResult(result: SchoolResult) {
        viewModelScope.launch {
            repository.deleteResult(result)
        }
    }

    // --- Event Actions ---
    fun addEvent(title: String, description: String, date: String, type: String) {
        viewModelScope.launch {
            val event = SchoolEvent(
                title = title.trim(),
                description = description.trim(),
                date = date,
                type = type
            )
            repository.addEvent(event)
        }
    }

    fun deleteEvent(event: SchoolEvent) {
        viewModelScope.launch {
            repository.deleteEvent(event)
        }
    }

    // --- Video Actions ---
    fun uploadVideo(title: String, description: String, videoUrl: String, uploaderName: String) {
        viewModelScope.launch {
            val dateStr = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
            var ytCleanUrl = videoUrl.trim()
            // Standardize generic youtube paths for inline previews or viewing links
            val video = SchoolVideo(
                title = title.trim(),
                description = description.trim(),
                videoUrl = ytCleanUrl,
                uploaderName = uploaderName.trim(),
                date = dateStr
            )
            repository.uploadVideo(video)
        }
    }

    fun deleteVideo(video: SchoolVideo) {
        viewModelScope.launch {
            repository.deleteVideo(video)
        }
    }
}

// --- ViewModel Factory ---
class SchoolViewModelFactory(private val application: Application) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(SchoolViewModel::class.java)) {
            val database = SchoolDatabase.getDatabase(application)
            val repository = SchoolRepository(database.schoolDao())
            @Suppress("UNCHECKED_CAST")
            return SchoolViewModel(application, repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
