package com.example.data.db

import androidx.room.*
import com.example.data.model.*
import kotlinx.coroutines.flow.Flow

@Dao
interface AcademyDao {

    // Users
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertUser(user: User): Long

    @Query("SELECT * FROM users WHERE email = :email LIMIT 1")
    suspend fun getUserByEmail(email: String): User?

    @Query("SELECT * FROM users WHERE id = :id LIMIT 1")
    suspend fun getUserById(id: Int): User?

    @Query("SELECT COUNT(*) FROM users")
    fun getUsersCountFlow(): Flow<Int>

    // Courses
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCourse(course: Course): Long

    @Update
    suspend fun updateCourse(course: Course)

    @Delete
    suspend fun deleteCourse(course: Course)

    @Query("SELECT * FROM courses ORDER BY id DESC")
    fun getAllCoursesFlow(): Flow<List<Course>>

    // Notices
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertNotice(notice: Notice): Long

    @Delete
    suspend fun deleteNotice(notice: Notice)

    @Query("SELECT * FROM notices ORDER BY id DESC")
    fun getAllNoticesFlow(): Flow<List<Notice>>

    // Contact Inquiries
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertInquiry(inquiry: ContactInquiry): Long

    @Query("SELECT * FROM contact_inquiries ORDER BY id DESC")
    fun getAllInquiriesFlow(): Flow<List<ContactInquiry>>

    @Delete
    suspend fun deleteInquiry(inquiry: ContactInquiry)

    // Articles
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertArticle(article: Article): Long

    @Update
    suspend fun updateArticle(article: Article)

    @Delete
    suspend fun deleteArticle(article: Article)

    @Query("SELECT * FROM articles ORDER BY id DESC")
    fun getAllArticlesFlow(): Flow<List<Article>>

    @Query("SELECT * FROM articles WHERE id = :id")
    suspend fun getArticleById(id: Int): Article?

    // PDFs
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPdf(pdf: PdfDocument): Long

    @Update
    suspend fun updatePdf(pdf: PdfDocument)

    @Delete
    suspend fun deletePdf(pdf: PdfDocument)

    @Query("SELECT * FROM pdf_documents ORDER BY id DESC")
    fun getAllPdfsFlow(): Flow<List<PdfDocument>>

    @Query("SELECT * FROM pdf_documents WHERE id = :id")
    suspend fun getPdfById(id: Int): PdfDocument?

    // Bookmarks
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBookmark(bookmark: BookmarkedItem): Long

    @Query("DELETE FROM bookmarks WHERE userId = :userId AND itemId = :itemId AND itemType = :itemType")
    suspend fun deleteBookmark(userId: Int, itemId: Int, itemType: String)

    @Query("SELECT * FROM bookmarks WHERE userId = :userId")
    fun getUserBookmarksFlow(userId: Int): Flow<List<BookmarkedItem>>

    @Query("SELECT EXISTS(SELECT 1 FROM bookmarks WHERE userId = :userId AND itemId = :itemId AND itemType = :itemType)")
    fun isBookmarkedFlow(userId: Int, itemId: Int, itemType: String): Flow<Boolean>

    // Download History
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDownload(download: DownloadHistory): Long

    @Query("SELECT * FROM download_history WHERE userId = :userId ORDER BY id DESC")
    fun getUserDownloadsFlow(userId: Int): Flow<List<DownloadHistory>>

    // Comments
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertComment(comment: Comment): Long

    @Query("SELECT * FROM comments WHERE articleId = :articleId ORDER BY id DESC")
    fun getCommentsForArticleFlow(articleId: Int): Flow<List<Comment>>

    // Course Enrollments
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertEnrollment(enrollment: CourseEnrollment): Long

    @Update
    suspend fun updateEnrollment(enrollment: CourseEnrollment)

    @Query("SELECT * FROM course_enrollments WHERE userId = :userId ORDER BY enrolledAt DESC")
    fun getUserEnrollmentsFlow(userId: Int): Flow<List<CourseEnrollment>>

    @Query("SELECT * FROM course_enrollments WHERE userId = :userId AND courseId = :courseId LIMIT 1")
    suspend fun getEnrollment(userId: Int, courseId: Int): CourseEnrollment?
}
