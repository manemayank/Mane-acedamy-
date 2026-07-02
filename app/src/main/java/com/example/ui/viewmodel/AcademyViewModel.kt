package com.example.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.db.AppDatabase
import com.example.data.repository.AcademyRepository
import com.example.data.model.*
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*

class AcademyViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: AcademyRepository

    // UI States
    private val _currentUser = MutableStateFlow<User?>(null)
    val currentUser: StateFlow<User?> = _currentUser.asStateFlow()

    private val _loginError = MutableStateFlow<String?>(null)
    val loginError: StateFlow<String?> = _loginError.asStateFlow()

    private val _registerError = MutableStateFlow<String?>(null)
    val registerError: StateFlow<String?> = _registerError.asStateFlow()

    private val _registerSuccess = MutableStateFlow<Boolean>(false)
    val registerSuccess: StateFlow<Boolean> = _registerSuccess.asStateFlow()

    // Dark Theme State
    private val _isDarkTheme = MutableStateFlow(false)
    val isDarkTheme: StateFlow<Boolean> = _isDarkTheme.asStateFlow()

    // Subscribed Emails List (Simulated)
    private val _subscribedEmails = MutableStateFlow<List<String>>(emptyList())
    val subscribedEmails: StateFlow<List<String>> = _subscribedEmails.asStateFlow()

    // In-App Notification Message
    private val _notification = MutableStateFlow<String?>(null)
    val notification: StateFlow<String?> = _notification.asStateFlow()

    init {
        val database = AppDatabase.getDatabase(application)
        repository = AcademyRepository(database.academyDao())

        // Auto log-in standard user on startup to showcase student dashboard/bookmarks immediately!
        viewModelScope.launch {
            // Attempt to get the seeded student user
            val defaultStudent = repository.getUserByEmail("student@maneacademy.com")
            if (defaultStudent != null) {
                _currentUser.value = defaultStudent
            } else {
                // If DB callback hasn't run yet or finished, try again shortly or create inline
                _currentUser.value = User(
                    id = 2,
                    username = "Mayank Mane",
                    email = "student@maneacademy.com",
                    passwordHash = "password",
                    role = "student",
                    joinedAt = getCurrentDate()
                )
            }
        }
    }

    // Toggle Dark Theme
    fun toggleDarkTheme() {
        _isDarkTheme.value = !_isDarkTheme.value
    }

    // Clear notifications
    fun clearNotification() {
        _notification.value = null
    }

    // Database Flows
    val courses: StateFlow<List<Course>> = repository.getAllCoursesFlow()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val notices: StateFlow<List<Notice>> = repository.getAllNoticesFlow()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val articles: StateFlow<List<Article>> = repository.getAllArticlesFlow()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val pdfs: StateFlow<List<PdfDocument>> = repository.getAllPdfsFlow()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val inquiries: StateFlow<List<ContactInquiry>> = repository.getAllInquiriesFlow()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Bookmarks flow for current logged in user
    val userBookmarks: StateFlow<List<BookmarkedItem>> = currentUser
        .flatMapLatest { user ->
            if (user != null) repository.getUserBookmarksFlow(user.id)
            else flowOf(emptyList())
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Download history flow for current user
    val downloadHistory: StateFlow<List<DownloadHistory>> = currentUser
        .flatMapLatest { user ->
            if (user != null) repository.getUserDownloadsFlow(user.id)
            else flowOf(emptyList())
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Enrollments history flow for current user
    val userEnrollments: StateFlow<List<CourseEnrollment>> = currentUser
        .flatMapLatest { user ->
            if (user != null) repository.getUserEnrollmentsFlow(user.id)
            else flowOf(emptyList())
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Check if item is bookmarked (helper for details pages)
    fun isBookmarked(itemId: Int, itemType: String): Flow<Boolean> {
        return currentUser.flatMapLatest { user ->
            if (user != null) repository.isBookmarkedFlow(user.id, itemId, itemType)
            else flowOf(false)
        }
    }

    // Comments for active article
    fun getCommentsForArticle(articleId: Int): Flow<List<Comment>> {
        return repository.getCommentsForArticleFlow(articleId)
    }

    // Student Authentication
    fun login(email: String, passwordHash: String, onSuccess: () -> Unit = {}) {
        viewModelScope.launch {
            _loginError.value = null
            val user = repository.getUserByEmail(email)
            if (user == null) {
                _loginError.value = "User not found with this email."
            } else if (user.passwordHash != passwordHash) {
                _loginError.value = "Incorrect password. Please try again."
            } else {
                _currentUser.value = user
                _notification.value = "Welcome back, ${user.username}!"
                onSuccess()
            }
        }
    }

    fun register(username: String, email: String, passwordHash: String, onSuccess: () -> Unit = {}) {
        viewModelScope.launch {
            _registerError.value = null
            _registerSuccess.value = false
            if (username.isBlank() || email.isBlank() || passwordHash.isBlank()) {
                _registerError.value = "All fields are required."
                return@launch
            }
            if (!android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
                _registerError.value = "Please enter a valid email address."
                return@launch
            }
            val existing = repository.getUserByEmail(email)
            if (existing != null) {
                _registerError.value = "Email is already registered."
                return@launch
            }

            val newUser = User(
                username = username,
                email = email,
                passwordHash = passwordHash,
                role = "student",
                joinedAt = getCurrentDate()
            )
            repository.registerUser(newUser)
            _registerSuccess.value = true
            _notification.value = "Registration successful! You can now log in."
            onSuccess()
        }
    }

    fun logout() {
        _currentUser.value = null
        _notification.value = "Logged out successfully."
    }

    // Toggle Bookmarks
    fun toggleBookmark(itemId: Int, itemType: String) {
        val user = _currentUser.value
        if (user == null) {
            _notification.value = "Please log in to bookmark content."
            return
        }
        viewModelScope.launch {
            val isFav = userBookmarks.value.any { it.itemId == itemId && it.itemType == itemType }
            if (isFav) {
                repository.removeBookmark(user.id, itemId, itemType)
                _notification.value = "Removed from bookmarks."
            } else {
                repository.addBookmark(BookmarkedItem(userId = user.id, itemId = itemId, itemType = itemType))
                _notification.value = "Added to bookmarks!"
            }
        }
    }

    // Simulate download of PDFs
    fun downloadPdf(pdf: PdfDocument) {
        val user = _currentUser.value
        if (user == null) {
            _notification.value = "Please log in to download PDFs."
            return
        }
        viewModelScope.launch {
            // Update download count on the PDF
            val updated = pdf.copy(downloadCount = pdf.downloadCount + 1)
            repository.updatePdf(updated)

            // Add record to download history
            repository.addDownload(
                DownloadHistory(
                    userId = user.id,
                    pdfId = pdf.id,
                    downloadedAt = getCurrentDateTime()
                )
            )
            _notification.value = "Downloaded '${pdf.title}' successfully!"
        }
    }

    // Course Enrollment
    fun enrollInCourse(course: Course) {
        val user = _currentUser.value
        if (user == null) {
            _notification.value = "Please register or log in to enroll in ${course.title}."
            return
        }
        viewModelScope.launch {
            val existing = repository.getEnrollment(user.id, course.id)
            if (existing != null) {
                _notification.value = "You are already enrolled in ${course.title}."
                return@launch
            }
            val enrollment = CourseEnrollment(
                userId = user.id,
                courseId = course.id,
                enrolledAt = getCurrentDate(),
                progress = 0,
                status = "Active",
                lastAccessedAt = getCurrentDateTime()
            )
            repository.addEnrollment(enrollment)
            _notification.value = "Successfully enrolled in ${course.title}! Welcome aboard!"
        }
    }

    // Update Course Progress
    fun updateCourseProgress(enrollment: CourseEnrollment, newProgress: Int) {
        viewModelScope.launch {
            val updatedProgress = newProgress.coerceIn(0, 100)
            val updatedStatus = if (updatedProgress == 100) "Completed" else "Active"
            val updatedEnrollment = enrollment.copy(
                progress = updatedProgress,
                status = updatedStatus,
                lastAccessedAt = getCurrentDateTime()
            )
            repository.updateEnrollment(updatedEnrollment)
            if (updatedProgress == 100) {
                _notification.value = "Congratulations! You have successfully completed '${repository.getAllCoursesFlow().firstOrNull()?.find { it.id == enrollment.courseId }?.title ?: ""}'!"
            } else {
                _notification.value = "Progress updated to $updatedProgress%!"
            }
        }
    }

    // Submit inquiry from Contact screen
    fun submitContactInquiry(name: String, email: String, phone: String, courseInterest: String, message: String, onComplete: () -> Unit) {
        viewModelScope.launch {
            if (name.isBlank() || email.isBlank() || phone.isBlank() || message.isBlank()) {
                _notification.value = "Please fill in all contact form fields."
                return@launch
            }
            val inquiry = ContactInquiry(
                name = name,
                email = email,
                phone = phone,
                courseInterest = courseInterest,
                message = message,
                date = getCurrentDate()
            )
            repository.submitInquiry(inquiry)
            _notification.value = "Inquiry submitted! We will contact you soon."
            onComplete()
        }
    }

    // Submit blog/article comment
    fun addComment(articleId: Int, content: String) {
        val user = _currentUser.value
        if (user == null) {
            _notification.value = "Please log in to write comments."
            return
        }
        if (content.isBlank()) return

        viewModelScope.launch {
            val comment = Comment(
                articleId = articleId,
                username = user.username,
                content = content.trim(),
                date = getCurrentDateTime()
            )
            repository.addComment(comment)
            _notification.value = "Comment posted!"
        }
    }

    // Newsletter subscription
    fun subscribeNewsletter(email: String): Boolean {
        if (email.isBlank() || !android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            _notification.value = "Please enter a valid email address."
            return false
        }
        val list = _subscribedEmails.value.toMutableList()
        if (list.contains(email)) {
            _notification.value = "Email is already subscribed!"
            return true
        }
        list.add(email)
        _subscribedEmails.value = list
        _notification.value = "Subscribed to newsletter updates successfully!"
        return true
    }

    // ADMIN OPERATIONS

    // Manage PDFs
    fun addPdfDocument(title: String, category: String, description: String, size: String, url: String) {
        viewModelScope.launch {
            if (title.isBlank() || description.isBlank()) {
                _notification.value = "PDF Title and Description cannot be blank."
                return@launch
            }
            val newPdf = PdfDocument(
                title = title.trim(),
                category = category,
                description = description.trim(),
                size = if (size.isBlank()) "2.5 MB" else size,
                url = if (url.isBlank()) "https://example.com/pdfs/custom_notes.pdf" else url,
                date = getCurrentDate()
            )
            repository.createPdf(newPdf)
            _notification.value = "PDF uploaded successfully!"
        }
    }

    fun deletePdfDocument(pdf: PdfDocument) {
        viewModelScope.launch {
            repository.deletePdf(pdf)
            _notification.value = "PDF deleted successfully."
        }
    }

    // Manage Articles
    fun addArticle(title: String, content: String, category: String, tags: String) {
        viewModelScope.launch {
            if (title.isBlank() || content.isBlank()) {
                _notification.value = "Article Title and Content cannot be blank."
                return@launch
            }
            val newArticle = Article(
                title = title.trim(),
                content = content,
                category = category,
                tags = if (tags.isBlank()) "General" else tags,
                date = getCurrentDate(),
                author = _currentUser.value?.username ?: "Admin"
            )
            repository.createArticle(newArticle)
            _notification.value = "Article published successfully!"
        }
    }

    fun deleteArticle(article: Article) {
        viewModelScope.launch {
            repository.deleteArticle(article)
            _notification.value = "Article deleted successfully."
        }
    }

    // Manage Courses
    fun addCourse(title: String, description: String, category: String, fee: Double, duration: String, syllabus: String) {
        viewModelScope.launch {
            if (title.isBlank() || description.isBlank() || duration.isBlank()) {
                _notification.value = "Course Title, Description, and Duration are required."
                return@launch
            }
            val newCourse = Course(
                title = title.trim(),
                description = description.trim(),
                category = category,
                fee = fee,
                duration = duration.trim(),
                syllabusHighlights = syllabus.split("\n")
                    .filter { it.isNotBlank() }
                    .joinToString(",")
            )
            repository.createCourse(newCourse)
            _notification.value = "Course added successfully!"
        }
    }

    fun deleteCourse(course: Course) {
        viewModelScope.launch {
            repository.deleteCourse(course)
            _notification.value = "Course deleted."
        }
    }

    // Manage Notices
    fun addNotice(title: String, content: String, isImportant: Boolean) {
        viewModelScope.launch {
            if (title.isBlank() || content.isBlank()) {
                _notification.value = "Notice Title and Content are required."
                return@launch
            }
            val newNotice = Notice(
                title = title.trim(),
                content = content.trim(),
                date = getCurrentDate(),
                isImportant = isImportant
            )
            repository.createNotice(newNotice)
            _notification.value = "Notice posted successfully!"
        }
    }

    fun deleteNotice(notice: Notice) {
        viewModelScope.launch {
            repository.deleteNotice(notice)
            _notification.value = "Notice removed."
        }
    }

    fun deleteInquiry(inquiry: ContactInquiry) {
        viewModelScope.launch {
            repository.deleteInquiry(inquiry)
            _notification.value = "Inquiry cleared."
        }
    }

    // Date Utilities
    private fun getCurrentDate(): String {
        val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
        return sdf.format(Date())
    }

    private fun getCurrentDateTime(): String {
        val sdf = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault())
        return sdf.format(Date())
    }
}
