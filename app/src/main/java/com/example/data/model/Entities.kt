package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "users")
data class User(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val username: String,
    val email: String,
    val passwordHash: String, // Simply stored in local DB for mockup/demo
    val role: String = "student", // "student" or "admin"
    val joinedAt: String
)

@Entity(tableName = "courses")
data class Course(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val title: String,
    val description: String,
    val category: String, // "UPSC", "MPSC", "SSC", "Banking", "Foundation"
    val fee: Double,
    val duration: String,
    val syllabusHighlights: String // Comma or newline separated points
)

@Entity(tableName = "notices")
data class Notice(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val title: String,
    val content: String,
    val date: String,
    val isImportant: Boolean = false
)

@Entity(tableName = "contact_inquiries")
data class ContactInquiry(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val name: String,
    val email: String,
    val phone: String,
    val courseInterest: String,
    val message: String,
    val date: String
)

@Entity(tableName = "articles")
data class Article(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val title: String,
    val content: String,
    val category: String,
    val tags: String, // Comma separated tags
    val date: String,
    val author: String
)

@Entity(tableName = "pdf_documents")
data class PdfDocument(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val title: String,
    val category: String, // "UPSC", "MPSC", "Current Affairs", "Notes", "Previous Year Papers"
    val description: String,
    val size: String,
    val url: String, // Mock local/remote url
    val date: String,
    val downloadCount: Int = 0
)

@Entity(tableName = "bookmarks")
data class BookmarkedItem(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val userId: Int,
    val itemId: Int, // Can be articleId or pdfId
    val itemType: String // "pdf" or "article"
)

@Entity(tableName = "download_history")
data class DownloadHistory(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val userId: Int,
    val pdfId: Int,
    val downloadedAt: String
)

@Entity(tableName = "comments")
data class Comment(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val articleId: Int,
    val username: String,
    val content: String,
    val date: String
)

@Entity(tableName = "course_enrollments")
data class CourseEnrollment(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val userId: Int,
    val courseId: Int,
    val enrolledAt: String,
    val progress: Int = 0, // 0 to 100
    val status: String = "Active", // "Active" or "Completed"
    val lastAccessedAt: String
)
