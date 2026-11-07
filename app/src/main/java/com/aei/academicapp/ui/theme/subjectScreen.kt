package com.aei.academicapp.ui.theme

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

data class SubjectItem(
    val name: String,
    val code: String,
    val chapters: Int,
    val glyph: String
)

val sampleSubjects = listOf(
    SubjectItem("Python Programming", "CS 101", 4, "</>"),
    SubjectItem("Data Structures", "CS 201", 8, "≡"),
    SubjectItem("Database Management", "CS 203", 6, "DB"),
    SubjectItem("Computer Networks", "CS 205", 7, "NW")
)

@Composable
fun SubjectsScreen(onNavigate: (String) -> Unit = {}) {
    var query by remember { mutableStateOf("") }
    val filtered = sampleSubjects.filter { it.name.contains(query, ignoreCase = true) }

    Scaffold(
        containerColor = Color.White,
        bottomBar = { AppBottomBar("Materials", onNavigate) }
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
        ) {
            Spacer(Modifier.height(12.dp))

            Row(
                Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text("MONDAY, 19 OCTOBER", fontSize = 11.sp, color = MutedText)
                    Text("Your subjects", fontSize = 30.sp, color = DarkText)
                }
                Surface(
                    shape = CircleShape,
                    color = Color.White,
                    border = BorderStroke(1.dp, BorderGray),
                    modifier = Modifier.size(40.dp).clickable { onNavigate("Notifications") }
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(Icons.Filled.Notifications, "Notifications", tint = DarkText, modifier = Modifier.size(20.dp))
                    }
                }
            }

            Spacer(Modifier.height(16.dp))

            Surface(shape = RoundedCornerShape(16.dp), color = SoftBg, modifier = Modifier.fillMaxWidth())
            {
                Row(Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        Modifier.size(40.dp).background(Color.White, RoundedCornerShape(10.dp)),
                        contentAlignment = Alignment.Center
                    ) { Text("🎓", fontSize = 18.sp) }
                    Spacer(Modifier.width(12.dp))
                    Column(Modifier.weight(1f)) {
                        Text("Computer Engineering", fontSize = 14.sp, fontWeight = FontWeight.Medium, color = DarkText)
                        Text("Semester 3 · Cohort B · Autumn 2026", fontSize = 11.sp, color = MutedText)
                    }
                    Icon(Icons.Filled.KeyboardArrowDown, null, tint = DarkText)
                }
            }

            Spacer(Modifier.height(12.dp))

            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                placeholder = { Text("Find a subject", color = MutedText) },
                leadingIcon = { Icon(Icons.Filled.Search, null, tint = MutedText) },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(Modifier.height(20.dp))

            Row(
                Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("Your subjects", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = DarkText)
                Text("${filtered.size} subjects", fontSize = 12.sp, color = MutedText)
            }

            Spacer(Modifier.height(12.dp))

            filtered.forEach { subject ->
                SubjectCard(subject) { onNavigate("Chapters") }
                Spacer(Modifier.height(12.dp))
            }

            Spacer(Modifier.height(4.dp))
            Text(
                "All your chapters and files, organised by subject.",
                fontSize = 12.sp,
                color = MutedText,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(16.dp))
        }
    }
}

@Composable
fun SubjectCard(s: SubjectItem, onClick: () -> Unit) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = Color.White,
        border = BorderStroke(1.dp, BorderGray),
        modifier = Modifier.fillMaxWidth().clickable { onClick() }
    ) {
        Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(
                Modifier.size(44.dp).background(AppLightBlue, RoundedCornerShape(12.dp)),
                contentAlignment = Alignment.Center
            ) { Text(s.glyph, fontSize = 13.sp, color = AppBlue, fontWeight = FontWeight.Bold) }
            Spacer(Modifier.width(14.dp))
            Column(Modifier.weight(1f)) {
                Text(s.name, fontSize = 15.sp, fontWeight = FontWeight.Bold, color = DarkText)
                Text("${s.code} · ${s.chapters} chapters", fontSize = 12.sp, color = MutedText)
            }
            Text(">", fontSize = 18.sp, color = MutedText)
        }
    }
}