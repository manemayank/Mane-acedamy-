package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.viewmodel.AcademyViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminDashboardScreen(
    viewModel: AcademyViewModel,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val pdfs by viewModel.pdfs.collectAsState()
    val articles by viewModel.articles.collectAsState()
    val courses by viewModel.courses.collectAsState()
    val notices by viewModel.notices.collectAsState()
    val inquiries by viewModel.inquiries.collectAsState()

    var activeSubTab by remember { mutableStateOf("Analytics") }
    val adminTabs = listOf("Analytics", "PDFs", "Articles", "Courses", "Notices", "Inquiries")

    // Form states
    // PDF Form
    var pdfTitle by remember { mutableStateOf("") }
    var pdfCategory by remember { mutableStateOf("UPSC") }
    var pdfDesc by remember { mutableStateOf("") }
    var pdfSize by remember { mutableStateOf("2.5 MB") }
    var pdfUrl by remember { mutableStateOf("") }
    var pdfValidationError by remember { mutableStateOf<String?>(null) }

    // Article Form
    var articleTitle by remember { mutableStateOf("") }
    var articleCategory by remember { mutableStateOf("UPSC") }
    var articleTags by remember { mutableStateOf("") }
    var articleContent by remember { mutableStateOf("") }

    // Course Form
    var courseTitle by remember { mutableStateOf("") }
    var courseCategory by remember { mutableStateOf("UPSC") }
    var courseFee by remember { mutableStateOf("") }
    var courseDuration by remember { mutableStateOf("") }
    var courseSyllabus by remember { mutableStateOf("") }

    // Notice Form
    var noticeTitle by remember { mutableStateOf("") }
    var noticeContent by remember { mutableStateOf("") }
    var noticeIsImportant by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Mane Academy Admin Console", fontSize = 18.sp, fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.errorContainer,
                    titleContentColor = MaterialTheme.colorScheme.onErrorContainer
                )
            )
        }
    ) { innerPadding ->
        Column(
            modifier = modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(MaterialTheme.colorScheme.background)
        ) {
            // Horizontal Admin Sub-Navigation Scroll Row
            ScrollableTabRow(
                selectedTabIndex = adminTabs.indexOf(activeSubTab).coerceAtLeast(0),
                edgePadding = 8.dp,
                divider = {},
                indicator = {}
            ) {
                adminTabs.forEach { tab ->
                    val isSelected = activeSubTab == tab
                    Tab(
                        selected = isSelected,
                        onClick = { activeSubTab = tab },
                        modifier = Modifier.padding(bottom = 6.dp)
                    ) {
                        Card(
                            colors = CardDefaults.cardColors(
                                containerColor = if (isSelected) MaterialTheme.colorScheme.error
                                else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                            ),
                            shape = RoundedCornerShape(20.dp),
                            border = if (isSelected) null else BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                            modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp)
                        ) {
                            Text(
                                text = tab,
                                color = if (isSelected) Color.White
                                else MaterialTheme.colorScheme.onSurfaceVariant,
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                            )
                        }
                    }
                }
            }

            Divider()

            // Conditional view based on selected tab
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .padding(12.dp)
            ) {
                when (activeSubTab) {
                    "Analytics" -> {
                        LazyColumn(
                            verticalArrangement = Arrangement.spacedBy(16.dp),
                            modifier = Modifier.testTag("admin_analytics_scroll")
                        ) {
                            item {
                                Text("Mane Academy Analytics Dashboard", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Black)
                            }

                            item {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    AnalyticsCard(title = "Total PDFs", count = pdfs.size.toString(), icon = Icons.Default.PictureAsPdf, modifier = Modifier.weight(1f))
                                    AnalyticsCard(title = "Articles published", count = articles.size.toString(), icon = Icons.Default.Article, modifier = Modifier.weight(1f))
                                }
                            }

                            item {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    AnalyticsCard(title = "Total Courses", count = courses.size.toString(), icon = Icons.Default.MenuBook, modifier = Modifier.weight(1f))
                                    AnalyticsCard(title = "Inquiries Pending", count = inquiries.size.toString(), icon = Icons.Default.NotificationsActive, color = MaterialTheme.colorScheme.error, modifier = Modifier.weight(1f))
                                }
                            }

                            item {
                                Card(
                                    modifier = Modifier.fillMaxWidth(),
                                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                                ) {
                                    Column(modifier = Modifier.padding(16.dp)) {
                                        Text("Traffic & Registrations (Simulated)", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleSmall)
                                        Spacer(modifier = Modifier.height(10.dp))
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            Text("Monthly Visitors:")
                                            Text("1,425 unique visitors", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                                        }
                                        Spacer(modifier = Modifier.height(6.dp))
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            Text("Active Student Accounts:")
                                            Text("128 registered students", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.secondary)
                                        }
                                    }
                                }
                            }
                        }
                    }

                    "PDFs" -> {
                        LazyColumn(
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                            modifier = Modifier.testTag("admin_pdfs_tab")
                        ) {
                            item {
                                Text("Add New PDF Document", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            }

                            item {
                                Card(
                                    modifier = Modifier.fillMaxWidth(),
                                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                                ) {
                                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                        OutlinedTextField(
                                            value = pdfTitle,
                                            onValueChange = { pdfTitle = it },
                                            label = { Text("PDF Title") },
                                            singleLine = true,
                                            modifier = Modifier.fillMaxWidth()
                                        )

                                        // Category Selection representation
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text("Category: ", fontWeight = FontWeight.SemiBold)
                                            Spacer(modifier = Modifier.width(8.dp))
                                            val cats = listOf("UPSC", "MPSC", "Current Affairs", "Notes", "Previous Year Papers")
                                            cats.forEach { cat ->
                                                val isSel = pdfCategory == cat
                                                ElevatedFilterChip(
                                                    selected = isSel,
                                                    onClick = { pdfCategory = cat },
                                                    label = { Text(cat, fontSize = 10.sp) },
                                                    modifier = Modifier.padding(horizontal = 2.dp)
                                                )
                                            }
                                        }

                                        OutlinedTextField(
                                            value = pdfDesc,
                                            onValueChange = { pdfDesc = it },
                                            label = { Text("Brief Description") },
                                            modifier = Modifier.fillMaxWidth()
                                        )

                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                                        ) {
                                            OutlinedTextField(
                                                value = pdfSize,
                                                onValueChange = { pdfSize = it },
                                                label = { Text("File Size (e.g. 2.4 MB)") },
                                                singleLine = true,
                                                modifier = Modifier.weight(1f)
                                            )
                                            OutlinedTextField(
                                                value = pdfUrl,
                                                onValueChange = { pdfUrl = it },
                                                label = { Text("File Source URL (Optional)") },
                                                singleLine = true,
                                                modifier = Modifier.weight(1.5f)
                                            )
                                        }

                                        // Size limits validation text
                                        pdfValidationError?.let {
                                            Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                                        }

                                        Button(
                                            onClick = {
                                                pdfValidationError = null
                                                // Validate File Size Limits (e.g., must be under 15 MB)
                                                val parsedSize = pdfSize.filter { it.isDigit() || it == '.' }.toDoubleOrNull()
                                                if (pdfTitle.isBlank() || pdfDesc.isBlank()) {
                                                    pdfValidationError = "Title and Description are required."
                                                } else if (parsedSize != null && parsedSize > 15.0 && pdfSize.contains("MB", ignoreCase = true)) {
                                                    pdfValidationError = "File size exceeds 15 MB limit. Please optimize the PDF."
                                                } else {
                                                    viewModel.addPdfDocument(pdfTitle, pdfCategory, pdfDesc, pdfSize, pdfUrl)
                                                    pdfTitle = ""
                                                    pdfDesc = ""
                                                    pdfSize = "2.5 MB"
                                                    pdfUrl = ""
                                                }
                                            },
                                            modifier = Modifier.fillMaxWidth(),
                                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                                        ) {
                                            Text("Upload to Library", fontWeight = FontWeight.Bold)
                                        }
                                    }
                                }
                            }

                            item {
                                Text("Manage Existing Library", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, modifier = Modifier.padding(top = 10.dp))
                            }

                            items(pdfs) { pdf ->
                                Card(
                                    modifier = Modifier.fillMaxWidth(),
                                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                                ) {
                                    Row(
                                        modifier = Modifier.padding(12.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(pdf.title, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                            Text("${pdf.category} • ${pdf.size} • ${pdf.downloadCount} downloads", style = MaterialTheme.typography.bodySmall, color = Color.Gray)
                                        }
                                        IconButton(onClick = { viewModel.deletePdfDocument(pdf) }) {
                                            Icon(Icons.Default.Delete, contentDescription = "Delete", tint = MaterialTheme.colorScheme.error)
                                        }
                                    }
                                }
                            }
                        }
                    }

                    "Articles" -> {
                        LazyColumn(
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                            modifier = Modifier.testTag("admin_articles_tab")
                        ) {
                            item {
                                Text("Write & Publish Article", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            }

                            item {
                                Card(
                                    modifier = Modifier.fillMaxWidth(),
                                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                                ) {
                                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                        OutlinedTextField(
                                            value = articleTitle,
                                            onValueChange = { articleTitle = it },
                                            label = { Text("Article Title") },
                                            singleLine = true,
                                            modifier = Modifier.fillMaxWidth()
                                        )

                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text("Category: ", fontWeight = FontWeight.SemiBold)
                                            Spacer(modifier = Modifier.width(6.dp))
                                            val categories = listOf("UPSC", "MPSC", "Current Affairs", "General Studies")
                                            categories.forEach { cat ->
                                                val isSel = articleCategory == cat
                                                ElevatedFilterChip(
                                                    selected = isSel,
                                                    onClick = { articleCategory = cat },
                                                    label = { Text(cat, fontSize = 9.sp) },
                                                    modifier = Modifier.padding(horizontal = 2.dp)
                                                )
                                            }
                                        }

                                        OutlinedTextField(
                                            value = articleTags,
                                            onValueChange = { articleTags = it },
                                            label = { Text("Tags (comma separated, e.g. Polity, Strategy)") },
                                            singleLine = true,
                                            modifier = Modifier.fillMaxWidth()
                                        )

                                        OutlinedTextField(
                                            value = articleContent,
                                            onValueChange = { articleContent = it },
                                            label = { Text("Article Content / Body") },
                                            minLines = 6,
                                            modifier = Modifier.fillMaxWidth()
                                        )

                                        Button(
                                            onClick = {
                                                viewModel.addArticle(articleTitle, articleContent, articleCategory, articleTags)
                                                articleTitle = ""
                                                articleContent = ""
                                                articleTags = ""
                                            },
                                            modifier = Modifier.fillMaxWidth(),
                                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                                        ) {
                                            Text("Publish Article", fontWeight = FontWeight.Bold)
                                        }
                                    }
                                }
                            }

                            item {
                                Text("Published Articles", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, modifier = Modifier.padding(top = 10.dp))
                            }

                            items(articles) { article ->
                                Card(
                                    modifier = Modifier.fillMaxWidth(),
                                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                                ) {
                                    Row(
                                        modifier = Modifier.padding(12.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(article.title, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                            Text("Category: ${article.category} • Date: ${article.date}", style = MaterialTheme.typography.bodySmall, color = Color.Gray)
                                        }
                                        IconButton(onClick = { viewModel.deleteArticle(article) }) {
                                            Icon(Icons.Default.Delete, contentDescription = "Delete", tint = MaterialTheme.colorScheme.error)
                                        }
                                    }
                                }
                            }
                        }
                    }

                    "Courses" -> {
                        LazyColumn(
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                            modifier = Modifier.testTag("admin_courses_tab")
                        ) {
                            item {
                                Text("Add New Coaching Course", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            }

                            item {
                                Card(
                                    modifier = Modifier.fillMaxWidth(),
                                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                                ) {
                                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                        OutlinedTextField(
                                            value = courseTitle,
                                            onValueChange = { courseTitle = it },
                                            label = { Text("Course Name") },
                                            singleLine = true,
                                            modifier = Modifier.fillMaxWidth()
                                        )

                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text("Target: ", fontWeight = FontWeight.SemiBold)
                                            Spacer(modifier = Modifier.width(8.dp))
                                            val categories = listOf("UPSC", "MPSC", "SSC", "Banking", "Foundation")
                                            categories.forEach { cat ->
                                                val isSel = courseCategory == cat
                                                ElevatedFilterChip(
                                                    selected = isSel,
                                                    onClick = { courseCategory = cat },
                                                    label = { Text(cat, fontSize = 9.sp) },
                                                    modifier = Modifier.padding(horizontal = 2.dp)
                                                )
                                            }
                                        }

                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                                        ) {
                                            OutlinedTextField(
                                                value = courseFee,
                                                onValueChange = { courseFee = it },
                                                label = { Text("Fees (INR)") },
                                                singleLine = true,
                                                modifier = Modifier.weight(1f)
                                            )
                                            OutlinedTextField(
                                                value = courseDuration,
                                                onValueChange = { courseDuration = it },
                                                label = { Text("Duration (e.g. 10 Months)") },
                                                singleLine = true,
                                                modifier = Modifier.weight(1f)
                                            )
                                        }

                                        OutlinedTextField(
                                            value = courseSyllabus,
                                            onValueChange = { courseSyllabus = it },
                                            placeholder = { Text("Syllabus Highlights (one point per line)") },
                                            label = { Text("Syllabus Highlights") },
                                            minLines = 3,
                                            modifier = Modifier.fillMaxWidth()
                                        )

                                        Button(
                                            onClick = {
                                                val parsedFee = courseFee.toDoubleOrNull() ?: 0.0
                                                viewModel.addCourse(courseTitle, "Coaching course for Civil services, featuring solved papers, mock tests and personal mentors.", courseCategory, parsedFee, courseDuration, courseSyllabus)
                                                courseTitle = ""
                                                courseFee = ""
                                                courseDuration = ""
                                                courseSyllabus = ""
                                            },
                                            modifier = Modifier.fillMaxWidth(),
                                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                                        ) {
                                            Text("Publish New Course Batch", fontWeight = FontWeight.Bold)
                                        }
                                    }
                                }
                            }

                            item {
                                Text("Existing Courses", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, modifier = Modifier.padding(top = 10.dp))
                            }

                            items(courses) { course ->
                                Card(
                                    modifier = Modifier.fillMaxWidth(),
                                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                                ) {
                                    Row(
                                        modifier = Modifier.padding(12.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(course.title, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                            Text("${course.category} • Fees: ₹${course.fee} • Duration: ${course.duration}", style = MaterialTheme.typography.bodySmall, color = Color.Gray)
                                        }
                                        IconButton(onClick = { viewModel.deleteCourse(course) }) {
                                            Icon(Icons.Default.Delete, contentDescription = "Delete", tint = MaterialTheme.colorScheme.error)
                                        }
                                    }
                                }
                            }
                        }
                    }

                    "Notices" -> {
                        LazyColumn(
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                            modifier = Modifier.testTag("admin_notices_tab")
                        ) {
                            item {
                                Text("Publish New Notice/Announcement", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            }

                            item {
                                Card(
                                    modifier = Modifier.fillMaxWidth(),
                                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                                ) {
                                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                        OutlinedTextField(
                                            value = noticeTitle,
                                            onValueChange = { noticeTitle = it },
                                            label = { Text("Notice Title") },
                                            singleLine = true,
                                            modifier = Modifier.fillMaxWidth()
                                        )

                                        OutlinedTextField(
                                            value = noticeContent,
                                            onValueChange = { noticeContent = it },
                                            label = { Text("Notice Content") },
                                            minLines = 3,
                                            modifier = Modifier.fillMaxWidth()
                                        )

                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            modifier = Modifier.fillMaxWidth()
                                        ) {
                                            Checkbox(
                                                checked = noticeIsImportant,
                                                onCheckedChange = { noticeIsImportant = it }
                                            )
                                            Text("Mark as IMPORTANT announcement (red warning border)")
                                        }

                                        Button(
                                            onClick = {
                                                viewModel.addNotice(noticeTitle, noticeContent, noticeIsImportant)
                                                noticeTitle = ""
                                                noticeContent = ""
                                                noticeIsImportant = false
                                            },
                                            modifier = Modifier.fillMaxWidth(),
                                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                                        ) {
                                            Text("Post Notice", fontWeight = FontWeight.Bold)
                                        }
                                    }
                                }
                            }

                            item {
                                Text("Active Board Notices", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, modifier = Modifier.padding(top = 10.dp))
                            }

                            items(notices) { notice ->
                                Card(
                                    modifier = Modifier.fillMaxWidth(),
                                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                                ) {
                                    Row(
                                        modifier = Modifier.padding(12.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(notice.title, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                            Text("Important: ${notice.isImportant} • Date: ${notice.date}", style = MaterialTheme.typography.bodySmall, color = Color.Gray)
                                        }
                                        IconButton(onClick = { viewModel.deleteNotice(notice) }) {
                                            Icon(Icons.Default.Delete, contentDescription = "Delete", tint = MaterialTheme.colorScheme.error)
                                        }
                                    }
                                }
                            }
                        }
                    }

                    "Inquiries" -> {
                        LazyColumn(
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                            modifier = Modifier.testTag("admin_inquiries_tab")
                        ) {
                            item {
                                Text("Pending Student Contact Inquiries (${inquiries.size})", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Black)
                            }

                            if (inquiries.isEmpty()) {
                                item {
                                    Card(
                                        modifier = Modifier.fillMaxWidth(),
                                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f))
                                    ) {
                                        Box(modifier = Modifier.fillMaxWidth().padding(24.dp), contentAlignment = Alignment.Center) {
                                            Text("No pending contact inquiries.", color = Color.Gray)
                                        }
                                    }
                                }
                            }

                            items(inquiries) { inquiry ->
                                Card(
                                    modifier = Modifier.fillMaxWidth(),
                                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                                ) {
                                    Column(modifier = Modifier.padding(16.dp)) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.Top
                                        ) {
                                            Column {
                                                Text(inquiry.name, fontWeight = FontWeight.Black, fontSize = 16.sp)
                                                Text("Email: ${inquiry.email}", fontSize = 13.sp, color = MaterialTheme.colorScheme.primary)
                                                Text("Phone: ${inquiry.phone}", fontSize = 13.sp, color = MaterialTheme.colorScheme.secondary)
                                            }

                                            IconButton(onClick = { viewModel.deleteInquiry(inquiry) }) {
                                                Icon(Icons.Default.Check, contentDescription = "Clear/Resolved", tint = Color(0xFF10B981))
                                            }
                                        }

                                        Divider(modifier = Modifier.padding(vertical = 10.dp))

                                        Text("Course Interest: ${inquiry.courseInterest}", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.labelLarge)
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Text(inquiry.message, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.8f))
                                        Spacer(modifier = Modifier.height(6.dp))
                                        Text("Date Received: ${inquiry.date}", style = MaterialTheme.typography.bodySmall, color = Color.Gray)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun AnalyticsCard(
    title: String,
    count: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    color: Color = MaterialTheme.colorScheme.primary,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(title, style = MaterialTheme.typography.bodySmall, color = Color.Gray, fontWeight = FontWeight.Medium)
                Icon(icon, contentDescription = null, tint = color, modifier = Modifier.size(18.dp))
            }
            Spacer(modifier = Modifier.height(10.dp))
            Text(count, style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Black)
        }
    }
}
