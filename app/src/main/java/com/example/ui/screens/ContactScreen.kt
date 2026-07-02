package com.example.ui.screens

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.viewmodel.AcademyViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ContactScreen(
    viewModel: AcademyViewModel,
    modifier: Modifier = Modifier
) {
    var nameState by remember { mutableStateOf("") }
    var emailState by remember { mutableStateOf("") }
    var phoneState by remember { mutableStateOf("") }
    var courseInterestState by remember { mutableStateOf("UPSC") }
    var messageState by remember { mutableStateOf("") }
    var expandedDropdown by remember { mutableStateOf(false) }

    val courseOptions = listOf("UPSC", "MPSC", "SSC", "Banking", "Foundation")
    val context = LocalContext.current

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        // Header
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(MaterialTheme.colorScheme.primary)
                .padding(vertical = 16.dp, horizontal = 16.dp)
        ) {
            Column {
                Text(
                    text = "Contact Us",
                    color = Color.White,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "Have questions? Visit us or send a quick online inquiry.",
                    color = Color.White.copy(alpha = 0.8f),
                    style = MaterialTheme.typography.bodySmall
                )
            }
        }

        LazyColumn(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .testTag("contact_scroll"),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Interactive Map Representation
            item {
                Column {
                    Text(
                        "Our Main Campus Location",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(bottom = 8.dp)
                    )

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(180.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .border(BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant))
                    ) {
                        // Custom Canvas Map Drawing
                        Canvas(modifier = Modifier.fillMaxSize().background(Color(0xFFE2E8F0))) {
                            // Roads
                            drawLine(Color.White, Offset(0f, 100f), Offset(size.width, 100f), strokeWidth = 30f)
                            drawLine(Color.White, Offset(size.width / 2, 0f), Offset(size.width / 2, size.height), strokeWidth = 30f)
                            drawLine(Color.White, Offset(0f, size.height - 100f), Offset(size.width, size.height - 100f), strokeWidth = 20f)

                            // Mane Academy Building representation
                            drawRect(
                                color = Color(0xFF1E3A8A).copy(alpha = 0.8f),
                                topLeft = Offset(size.width / 2 + 30f, 130f),
                                size = androidx.compose.ui.geometry.Size(150f, 100f)
                            )

                            // Pointer Marker
                            val pinX = size.width / 2 + 105f
                            val pinY = 180f
                            drawCircle(Color(0xFFEF4444), radius = 12f, center = Offset(pinX, pinY))
                            drawCircle(Color.White, radius = 5f, center = Offset(pinX, pinY))
                        }

                        // Map Pin Label
                        Card(
                            modifier = Modifier
                                .align(Alignment.BottomStart)
                                .padding(12.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            shape = RoundedCornerShape(4.dp),
                            elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
                        ) {
                            Column(modifier = Modifier.padding(8.dp)) {
                                Text("Mane Academy HQ", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                Text("Sadashiv Peth, Pune", fontSize = 9.sp, color = Color.Gray)
                            }
                        }

                        // Direction launcher button
                        IconButton(
                            onClick = {
                                val gmmIntentUri = Uri.parse("geo:18.5132,73.8478?q=Sadashiv+Peth+Pune")
                                val mapIntent = Intent(Intent.ACTION_VIEW, gmmIntentUri).apply {
                                    setPackage("com.google.android.apps.maps")
                                }
                                if (mapIntent.resolveActivity(context.packageManager) != null) {
                                    context.startActivity(mapIntent)
                                } else {
                                    // Fallback to browser
                                    context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("https://maps.google.com/?q=Sadashiv+Peth+Pune")))
                                }
                            },
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .padding(12.dp)
                                .background(MaterialTheme.colorScheme.primary, RoundedCornerShape(20.dp))
                                .size(36.dp)
                        ) {
                            Icon(Icons.Default.Directions, contentDescription = "Get Directions", tint = Color.White, modifier = Modifier.size(18.dp))
                        }
                    }
                }
            }

            // Quick Connect Social Buttons (WhatsApp & Telegram & Email)
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    ContactButton(
                        icon = Icons.Default.Chat,
                        label = "WhatsApp",
                        color = Color(0xFF25D366),
                        onClick = {
                            val contactNo = "+919876543210" // Mock contact
                            val url = "https://api.whatsapp.com/send?phone=$contactNo&text=Hello%20Mane%20Academy!%20I%20want%20to%20inquire%20about%20your%20batches."
                            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
                            context.startActivity(intent)
                        },
                        modifier = Modifier.weight(1f)
                    )

                    ContactButton(
                        icon = Icons.Default.Call,
                        label = "Call Desk",
                        color = MaterialTheme.colorScheme.primary,
                        onClick = {
                            val intent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:+919876543210"))
                            context.startActivity(intent)
                        },
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            // Contact Info Details
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Text("Mane Academy Contact Info", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)

                        ContactRow(icon = Icons.Default.LocationOn, title = "Campus Address", desc = "1205, Sadashiv Peth, Near Lal Bahadur Shastri Road, Pune, Maharashtra 411030")
                        ContactRow(icon = Icons.Default.Email, title = "Academic Support", desc = "admissions@maneacademy.com")
                        ContactRow(icon = Icons.Default.Schedule, title = "Office Hours", desc = "Monday - Saturday: 9:00 AM - 7:30 PM")
                    }
                }
            }

            // Inquiry Form Card
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    shape = RoundedCornerShape(12.dp),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            text = "Send Online Inquiry",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )

                        Text(
                            text = "Fill up this form and our admissions coordinator will arrange a free call guidance.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                        )

                        // Name Field
                        OutlinedTextField(
                            value = nameState,
                            onValueChange = { nameState = it },
                            label = { Text("Your Name") },
                            singleLine = true,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("inquiry_name_input"),
                            shape = RoundedCornerShape(8.dp)
                        )

                        // Email Field
                        OutlinedTextField(
                            value = emailState,
                            onValueChange = { emailState = it },
                            label = { Text("Your Email Address") },
                            singleLine = true,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("inquiry_email_input"),
                            shape = RoundedCornerShape(8.dp)
                        )

                        // Phone Field
                        OutlinedTextField(
                            value = phoneState,
                            onValueChange = { phoneState = it },
                            label = { Text("Phone Number") },
                            singleLine = true,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("inquiry_phone_input"),
                            shape = RoundedCornerShape(8.dp)
                        )

                        // Course Interest Dropdown/Selector
                        Box(modifier = Modifier.fillMaxWidth()) {
                            ExposedDropdownMenuBox(
                                expanded = expandedDropdown,
                                onExpandedChange = { expandedDropdown = !expandedDropdown }
                            ) {
                                OutlinedTextField(
                                    value = "Interested Category: $courseInterestState",
                                    onValueChange = {},
                                    readOnly = true,
                                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expandedDropdown) },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .menuAnchor()
                                        .testTag("inquiry_course_dropdown"),
                                    shape = RoundedCornerShape(8.dp)
                                )

                                ExposedDropdownMenu(
                                    expanded = expandedDropdown,
                                    onDismissRequest = { expandedDropdown = false }
                                ) {
                                    courseOptions.forEach { course ->
                                        DropdownMenuItem(
                                            text = { Text(course) },
                                            onClick = {
                                                courseInterestState = course
                                                expandedDropdown = false
                                            }
                                        )
                                    }
                                }
                            }
                        }

                        // Message Field
                        OutlinedTextField(
                            value = messageState,
                            onValueChange = { messageState = it },
                            label = { Text("How can we help you?") },
                            singleLine = false,
                            minLines = 3,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("inquiry_message_input"),
                            shape = RoundedCornerShape(8.dp)
                        )

                        Spacer(modifier = Modifier.height(4.dp))

                        Button(
                            onClick = {
                                viewModel.submitContactInquiry(
                                    name = nameState,
                                    email = emailState,
                                    phone = phoneState,
                                    courseInterest = courseInterestState,
                                    message = messageState
                                ) {
                                    // Clear fields on completion
                                    nameState = ""
                                    emailState = ""
                                    phoneState = ""
                                    messageState = ""
                                }
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("submit_inquiry_btn"),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text("Submit Inquiry Form", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ContactButton(
    icon: ImageVector,
    label: String,
    color: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Button(
        onClick = onClick,
        colors = ButtonDefaults.buttonColors(containerColor = color, contentColor = Color.White),
        shape = RoundedCornerShape(12.dp),
        modifier = modifier.height(48.dp)
    ) {
        Icon(icon, contentDescription = null, modifier = Modifier.size(18.dp))
        Spacer(modifier = Modifier.width(8.dp))
        Text(label, fontWeight = FontWeight.Bold, fontSize = 14.sp)
    }
}

@Composable
fun ContactRow(
    icon: ImageVector,
    title: String,
    desc: String
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.Top
    ) {
        Icon(
            icon,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier
                .size(20.dp)
                .padding(top = 2.dp)
        )
        Spacer(modifier = Modifier.width(12.dp))
        Column {
            Text(
                text = title,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = desc,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f),
                lineHeight = 18.sp
            )
        }
    }
}
