package com.example.data.db

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import com.example.data.model.*
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@Database(
    entities = [
        User::class,
        Course::class,
        Notice::class,
        ContactInquiry::class,
        Article::class,
        PdfDocument::class,
        BookmarkedItem::class,
        DownloadHistory::class,
        Comment::class,
        CourseEnrollment::class
    ],
    version = 2,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun academyDao(): AcademyDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "mane_academy_database"
                )
                .fallbackToDestructiveMigration()
                .addCallback(DatabaseCallback(context))
                .build()
                INSTANCE = instance
                instance
            }
        }
    }

    private class DatabaseCallback(
        private val context: Context
    ) : RoomDatabase.Callback() {
        override fun onCreate(db: SupportSQLiteDatabase) {
            super.onCreate(db)
            INSTANCE?.let { database ->
                CoroutineScope(Dispatchers.IO).launch {
                    seedDatabase(database.academyDao())
                }
            }
        }

        private suspend fun seedDatabase(dao: AcademyDao) {
            // Seed Admin User
            dao.insertUser(
                User(
                    username = "Admin",
                    email = "admin@maneacademy.com",
                    passwordHash = "admin123", // Simple plain password for demo login
                    role = "admin",
                    joinedAt = "2026-01-01"
                )
            )

            // Seed Standard User
            dao.insertUser(
                User(
                    username = "Mayank Mane",
                    email = "student@maneacademy.com",
                    passwordHash = "password",
                    role = "student",
                    joinedAt = "2026-06-15"
                )
            )

            // Seed Courses
            val courses = listOf(
                Course(
                    title = "UPSC Comprehensive CSE Course",
                    description = "Complete guide covering Prelims (GS + CSAT) and Mains (GS I-IV + Essay). Includes weekly mock tests, personalized mentoring, and answer writing practice sessions.",
                    category = "UPSC",
                    fee = 45000.0,
                    duration = "12 Months",
                    syllabusHighlights = "GS Prelims Syllabus,CSAT Quantitative and Verbal,GS Mains Papers I-IV,Essay Writing Framework,Weekly Interactive Mock Tests,Personalized Mentorship"
                ),
                Course(
                    title = "MPSC Rajyaseva Integrated Program",
                    description = "Specialized batch covering General Studies, Marathi and English, with absolute alignment with the new descriptive pattern of MPSC.",
                    category = "MPSC",
                    fee = 35000.0,
                    duration = "10 Months",
                    syllabusHighlights = "Maharashtra History & Geography,Descriptive GS Writing,Marathi Language Mastery,English Grammar and Translation,State Polity and Administration"
                ),
                Course(
                    title = "SSC CGL Elite Batch",
                    description = "Crash and regular courses targeting Tier I and Tier II exams. Focused worksheets, shortcuts in math, and high-quality reasoning sessions.",
                    category = "SSC",
                    fee = 12000.0,
                    duration = "6 Months",
                    syllabusHighlights = "Quantitative Aptitude Shortcuts,Logical Reasoning & IQ,General Awareness & Science,English Comprehension & Vocab,Speed and Accuracy Drills"
                ),
                Course(
                    title = "Banking & Insurance Exam Masterclass",
                    description = "Master quantitative, English, reasoning, computer aptitude, and banking awareness for IBPS PO, Clerk, SBI PO, and RBI Assistant exams.",
                    category = "Banking",
                    fee = 15000.0,
                    duration = "6 Months",
                    syllabusHighlights = "Data Interpretation Mastery,Banking Sector Concepts,Logical Puzzle Solving,Financial Awareness Basics,Mock IBPS Interview Training"
                ),
                Course(
                    title = "Civil Services Foundation Course",
                    description = "Designed for college students (1st/2nd/3rd year) to build core basics of History, Polity, Geography, and Economics from NCERT books.",
                    category = "Foundation",
                    fee = 8000.0,
                    duration = "4 Months",
                    syllabusHighlights = "NCERT Core Mapping,Basic Indian Constitution,Indian Geography Foundations,Fundamental Economic Principles,Analytical Reading Development"
                )
            )
            courses.forEach { dao.insertCourse(it) }

            // Seed Notices
            val notices = listOf(
                Notice(
                    title = "New Batch for MPSC descriptive pattern starting on 10th July!",
                    content = "Admissions are open for our MPSC Rajyaseva Descriptive Batch. First 50 registrations will get an early bird 10% discount on the premium fees. Register soon to book your seat!",
                    date = "2026-06-30",
                    isImportant = true
                ),
                Notice(
                    title = "Mock Test Series Schedule - July 2026",
                    content = "The weekly mock test schedule for UPSC and MPSC is uploaded in the student portal under Exam Section. First test will be conducted online on July 5th.",
                    date = "2026-06-28",
                    isImportant = false
                ),
                Notice(
                    title = "Special Guest Lecture by UPSC Topper (AIR 14)",
                    content = "Mane Academy is proud to host a live motivation and Strategy Session by our alumni (AIR 14) on 8th July at 4:00 PM on YouTube Live and offline campus. Attendance is mandatory.",
                    date = "2026-06-25",
                    isImportant = true
                )
            )
            notices.forEach { dao.insertNotice(it) }

            // Seed PDF Documents
            val pdfs = listOf(
                PdfDocument(
                    title = "UPSC Prelims GS-I Blueprint",
                    category = "UPSC",
                    description = "Complete syllabus breakdown, topic weightage of last 10 years, and list of essential reference books.",
                    size = "3.2 MB",
                    url = "https://example.com/pdfs/upsc_gs_blueprint.pdf",
                    date = "2026-06-29"
                ),
                PdfDocument(
                    title = "MPSC Maharashtra Geography Notes",
                    category = "MPSC",
                    description = "Detailed visual maps and structured notes on rivers, climate, soils, minerals, and industries of Maharashtra.",
                    size = "5.8 MB",
                    url = "https://example.com/pdfs/mpsc_geography_notes.pdf",
                    date = "2026-06-27"
                ),
                PdfDocument(
                    title = "Current Affairs Weekly Digest - June Week 4",
                    category = "Current Affairs",
                    description = "Summarized current events of national and international importance, specially filtered for civil services preparation.",
                    size = "1.9 MB",
                    url = "https://example.com/pdfs/ca_weekly_june_w4.pdf",
                    date = "2026-06-26"
                ),
                PdfDocument(
                    title = "Indian Polity - Fundamental Rights Summary",
                    category = "Notes",
                    description = "Handwritten notes with quick shortcuts on Articles 12-35, landmark Supreme Court cases, and direct mnemonics.",
                    size = "2.4 MB",
                    url = "https://example.com/pdfs/polity_fundamental_rights.pdf",
                    date = "2026-06-20"
                ),
                PdfDocument(
                    title = "SSC CGL 2025 Tier I Question Paper",
                    category = "Previous Year Papers",
                    description = "Official solved exam paper with detailed explanations and time-saving shortcuts for all quantitative questions.",
                    size = "4.1 MB",
                    url = "https://example.com/pdfs/ssc_cgl_2025_solved.pdf",
                    date = "2026-06-18"
                )
            )
            pdfs.forEach { dao.insertPdf(it) }

            // Seed Articles
            val articles = listOf(
                Article(
                    title = "How to Read Newspapers Effectively for Civil Services",
                    content = """Newspaper reading is the backbone of UPSC preparation, but many candidates end up wasting 2-3 hours on it daily. Here is a definitive guide to limit it to 45-60 minutes:

1. Focus on the 'Why' and 'How': Avoid political blame games or local crime stories. Focus on policy decisions, national issues, global events, and sociological impacts.
2. The Editorial Page is Your Goldmine: editorials provide balanced pros and cons which directly help in mains answer writing.
3. Syllabus Mapping: Keep a copy of your syllabus on your desk. Only read articles that directly match keywords like 'Inflation', 'Indo-Pacific Relations', 'Biodiversity conservation', etc.
4. Make Digital/Loose Sheets Notes: Don't write extensive summaries. Instead, use point-wise facts and quotes for ready recall.

Keep practicing and analyzing past year papers to master this critical skill!""",
                    category = "UPSC",
                    tags = "Newspaper,UPSC,Preparation,Strategy",
                    date = "2026-06-28",
                    author = "Prof. Mayank Mane"
                ),
                Article(
                    title = "MPSC descriptive pattern: Answer Writing Strategy",
                    content = """The shift of MPSC Rajyaseva towards a descriptive exam modeled after UPSC means the era of simple rote learning is gone. Here's your strategy to write high-scoring descriptive answers:

1. Understand the Directive: Learn the subtle differences between 'Discuss', 'Critically Analyze', 'Evaluate', and 'Explain'.
2. Structure is King: Every answer must contain an elegant Introduction (definition or recent current context), a Body (with side headings and neat bullet points), and a positive, forward-looking Conclusion.
3. Add a Touch of Maharashtra: Whenever you discuss polity, economics, or history, try to quote relevant examples or schemes from Maharashtra to make your answer distinct!
4. Diagrams and Flowcharts: Break the monotony of paragraphs. Use simple hub-and-spoke flowcharts to represent causes or impacts.

Start writing 1 answer daily. Getting it evaluated by mentors at Mane Academy is highly recommended!""",
                    category = "MPSC",
                    tags = "MPSC,Descriptive,Answer Writing,Strategy",
                    date = "2026-06-26",
                    author = "Academic Team"
                ),
                Article(
                    title = "Demystifying Inflation: CPI vs WPI in India",
                    content = """Inflation is a favorite topic in civil services economics papers. Let's make it super simple:

- CPI (Consumer Price Index): Measures price changes from the perspective of retail buyers. It has a high weightage of food and beverages (approx 45.8%) and is released by NSO.
- WPI (Wholesale Price Index): Measures price changes at the wholesale level. It is released by the Office of Economic Adviser (DPIIT) and has zero service components.

For RBI monetary policy, CPI is used as the nominal anchor to target inflation at 4% with a band of +/- 2%.""",
                    category = "Current Affairs",
                    tags = "Economics,Inflation,CPI,WPI,Current Affairs",
                    date = "2026-06-25",
                    author = "Dr. Rajendra Mane"
                )
            )
            articles.forEach { dao.insertArticle(it) }
        }
    }
}
