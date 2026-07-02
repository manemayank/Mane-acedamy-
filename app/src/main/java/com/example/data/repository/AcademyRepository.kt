package com.example.data.repository

import com.example.data.db.AcademyDao
import com.example.data.model.*
import kotlinx.coroutines.flow.Flow

class AcademyRepository(private val dao: AcademyDao) {

    // Users
    suspend fun registerUser(user: User): Long = dao.insertUser(user)
    suspend fun getUserByEmail(email: String): User? = dao.getUserByEmail(email)
    suspend fun getUserById(id: Int): User? = dao.getUserById(id)
    fun getUsersCountFlow(): Flow<Int> = dao.getUsersCountFlow()

    // Courses
    suspend fun createCourse(course: Course): Long = dao.insertCourse(course)
    suspend fun updateCourse(course: Course) = dao.updateCourse(course)
    suspend fun deleteCourse(course: Course) = dao.deleteCourse(course)
    fun getAllCoursesFlow(): Flow<List<Course>> = dao.getAllCoursesFlow()

    // Notices
    suspend fun createNotice(notice: Notice): Long = dao.insertNotice(notice)
    suspend fun deleteNotice(notice: Notice) = dao.deleteNotice(notice)
    fun getAllNoticesFlow(): Flow<List<Notice>> = dao.getAllNoticesFlow()

    // Inquiries
    suspend fun submitInquiry(inquiry: ContactInquiry): Long = dao.insertInquiry(inquiry)
    fun getAllInquiriesFlow(): Flow<List<ContactInquiry>> = dao.getAllInquiriesFlow()
    suspend fun deleteInquiry(inquiry: ContactInquiry) = dao.deleteInquiry(inquiry)

    // Articles
    suspend fun createArticle(article: Article): Long = dao.insertArticle(article)
    suspend fun updateArticle(article: Article) = dao.updateArticle(article)
    suspend fun deleteArticle(article: Article) = dao.deleteArticle(article)
    fun getAllArticlesFlow(): Flow<List<Article>> = dao.getAllArticlesFlow()
    suspend fun getArticleById(id: Int): Article? = dao.getArticleById(id)

    // PDFs
    suspend fun createPdf(pdf: PdfDocument): Long = dao.insertPdf(pdf)
    suspend fun updatePdf(pdf: PdfDocument) = dao.updatePdf(pdf)
    suspend fun deletePdf(pdf: PdfDocument) = dao.deletePdf(pdf)
    fun getAllPdfsFlow(): Flow<List<PdfDocument>> = dao.getAllPdfsFlow()
    suspend fun getPdfById(id: Int): PdfDocument? = dao.getPdfById(id)

    // Bookmarks
    suspend fun addBookmark(bookmark: BookmarkedItem): Long = dao.insertBookmark(bookmark)
    suspend fun removeBookmark(userId: Int, itemId: Int, itemType: String) =
        dao.deleteBookmark(userId, itemId, itemType)
    fun getUserBookmarksFlow(userId: Int): Flow<List<BookmarkedItem>> =
        dao.getUserBookmarksFlow(userId)
    fun isBookmarkedFlow(userId: Int, itemId: Int, itemType: String): Flow<Boolean> =
        dao.isBookmarkedFlow(userId, itemId, itemType)

    // Download History
    suspend fun addDownload(download: DownloadHistory): Long = dao.insertDownload(download)
    fun getUserDownloadsFlow(userId: Int): Flow<List<DownloadHistory>> =
        dao.getUserDownloadsFlow(userId)

    // Comments
    suspend fun addComment(comment: Comment): Long = dao.insertComment(comment)
    fun getCommentsForArticleFlow(articleId: Int): Flow<List<Comment>> =
        dao.getCommentsForArticleFlow(articleId)

    // Course Enrollments
    suspend fun addEnrollment(enrollment: CourseEnrollment): Long = dao.insertEnrollment(enrollment)
    suspend fun updateEnrollment(enrollment: CourseEnrollment) = dao.updateEnrollment(enrollment)
    fun getUserEnrollmentsFlow(userId: Int): Flow<List<CourseEnrollment>> = dao.getUserEnrollmentsFlow(userId)
    suspend fun getEnrollment(userId: Int, courseId: Int): CourseEnrollment? = dao.getEnrollment(userId, courseId)
}
