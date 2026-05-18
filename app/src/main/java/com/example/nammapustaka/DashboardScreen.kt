package com.example.nammapustaka

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.nammapustaka.ui.theme.BluePrimary
import com.example.nammapustaka.ui.theme.GreenPrimary
import com.example.nammapustaka.ui.theme.RedOverdue
import com.google.firebase.firestore.FirebaseFirestore

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashboardScreen(navController: NavController) {

    val db = FirebaseFirestore.getInstance()
    var totalBooks by remember { mutableIntStateOf(0) }
    var availableBooks by remember { mutableIntStateOf(0) }
    var issuedBooks by remember { mutableIntStateOf(0) }
    var issuedBooksList by remember { mutableStateOf<List<LibraryBook>>(emptyList()) }
    var isLoading by remember { mutableStateOf(true) }

    LaunchedEffect(Unit) {
        db.collection("books").get().addOnSuccessListener { result ->
            totalBooks = result.size()
            availableBooks = result.count { it.getString("status") == "Available" }
            issuedBooks = result.count { it.getString("status") == "Issued" }

            issuedBooksList = result.documents
                .filter { it.getString("status") == "Issued" }
                .map { doc ->
                    LibraryBook(
                        documentId = doc.id,
                        title = doc.getString("title") ?: "",
                        author = doc.getString("author") ?: "",
                        category = doc.getString("category") ?: "",
                        status = doc.getString("status") ?: "Issued",
                        issuedTo = doc.getString("issuedTo") ?: ""
                    )
                }

            isLoading = false
        }.addOnFailureListener {
            isLoading = false
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Dashboard", fontWeight = FontWeight.SemiBold) },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back"
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = BluePrimary,
                    titleContentColor = Color.White,
                    navigationIconContentColor = Color.White
                )
            )
        }
    ) { paddingValues ->

        if (isLoading) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(color = BluePrimary)
            }
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Text(
                    text = "Library Overview",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    BigStatCard(
                        modifier = Modifier.weight(1f),
                        value = totalBooks.toString(),
                        label = "Total Books",
                        emoji = "📚",
                        bgColor = BluePrimary
                    )

                    BigStatCard(
                        modifier = Modifier.weight(1f),
                        value = availableBooks.toString(),
                        label = "Available",
                        emoji = "✅",
                        bgColor = GreenPrimary
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    BigStatCard(
                        modifier = Modifier.weight(1f),
                        value = issuedBooks.toString(),
                        label = "Issued",
                        emoji = "📕",
                        bgColor = RedOverdue
                    )

                    val availability = if (totalBooks > 0) {
                        ((availableBooks.toFloat() / totalBooks) * 100).toInt()
                    } else {
                        0
                    }

                    BigStatCard(
                        modifier = Modifier.weight(1f),
                        value = "$availability%",
                        label = "Availability",
                        emoji = "📊",
                        bgColor = Color(0xFF7C3AED)
                    )
                }

                if (issuedBooksList.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(4.dp))

                    Text(
                        text = "Currently Issued Books",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold
                    )

                    issuedBooksList.forEach { book ->
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = RedOverdue.copy(alpha = 0.05f)
                            ),
                            border = CardDefaults.outlinedCardBorder().copy(
                                brush = androidx.compose.ui.graphics.SolidColor(
                                    RedOverdue.copy(alpha = 0.3f)
                                )
                            )
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(44.dp)
                                        .background(
                                            color = RedOverdue.copy(alpha = 0.1f),
                                            shape = RoundedCornerShape(12.dp)
                                        ),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text("📕", fontSize = 20.sp)
                                }

                                Spacer(modifier = Modifier.width(12.dp))

                                Column {
                                    Text(
                                        text = book.title,
                                        fontWeight = FontWeight.SemiBold,
                                        style = MaterialTheme.typography.bodyMedium
                                    )

                                    Text(
                                        text = "Issued to: ${book.issuedTo}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = RedOverdue
                                    )
                                }
                            }
                        }
                    }
                } else {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = GreenPrimary.copy(alpha = 0.08f)
                        )
                    ) {
                        Row(
                            modifier = Modifier.padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("🎉", fontSize = 24.sp)

                            Spacer(modifier = Modifier.width(12.dp))

                            Text(
                                text = "All books are currently available!",
                                style = MaterialTheme.typography.bodyMedium,
                                color = GreenPrimary,
                                fontWeight = FontWeight.Medium
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))
            }
        }
    }
}

@Composable
fun BigStatCard(
    modifier: Modifier = Modifier,
    value: String,
    label: String,
    emoji: String,
    bgColor: Color
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = bgColor),
        elevation = CardDefaults.cardElevation(4.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(text = emoji, fontSize = 28.sp)

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = value,
                fontSize = 32.sp,
                fontWeight = FontWeight.ExtraBold,
                color = Color.White
            )

            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = Color.White.copy(alpha = 0.85f)
            )
        }
    }
}
