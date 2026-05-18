package com.example.nammapustaka

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Search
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
fun ViewBooksScreen(navController: NavController) {
    val db = FirebaseFirestore.getInstance()
    var booksList by remember { mutableStateOf<List<LibraryBook>>(emptyList()) }
    var searchQuery by remember { mutableStateOf("") }
    var isLoading by remember { mutableStateOf(true) }

    LaunchedEffect(Unit) {
        db.collection("books").addSnapshotListener { snapshot, _ ->
            if (snapshot != null) {
                booksList = snapshot.documents.map { doc ->
                    LibraryBook(
                        documentId = doc.id,
                        title = doc.getString("title") ?: "",
                        author = doc.getString("author") ?: "",
                        category = doc.getString("category") ?: "",
                        status = doc.getString("status") ?: "Available",
                        issuedTo = doc.getString("issuedTo") ?: ""
                    )
                }
            }
            isLoading = false
        }
    }

    val filteredBooks = booksList.filter {
        it.title.contains(searchQuery, ignoreCase = true) || 
        it.author.contains(searchQuery, ignoreCase = true)
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Library Collection", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = BluePrimary,
                    titleContentColor = Color.White,
                    navigationIconContentColor = Color.White
                )
            )
        }
    ) { padding ->
        Column(modifier = Modifier.padding(padding).fillMaxSize()) {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                modifier = Modifier.fillMaxWidth().padding(16.dp),
                placeholder = { Text("Search by title or author...") },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                shape = RoundedCornerShape(12.dp)
            )

            if (isLoading) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = BluePrimary)
                }
            } else {
                LazyColumn(
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(filteredBooks) { book ->
                        BookListItem(book)
                    }
                }
            }
        }
    }
}

@Composable
fun BookListItem(book: LibraryBook) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        elevation = CardDefaults.cardElevation(2.dp)
    ) {
        Row(
            modifier = Modifier.padding(16.dp).fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(text = book.title, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                Text(text = book.author, style = MaterialTheme.typography.bodySmall, color = Color.Gray)
                Text(
                    text = book.category,
                    style = MaterialTheme.typography.labelSmall,
                    color = BluePrimary,
                    modifier = Modifier.padding(top = 4.dp)
                )
            }
            
            val statusColor = if (book.status == "Available") GreenPrimary else RedOverdue
            Surface(
                color = statusColor.copy(alpha = 0.1f),
                shape = RoundedCornerShape(8.dp)
            ) {
                Text(
                    text = book.status,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                    color = statusColor,
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}
