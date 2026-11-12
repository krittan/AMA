package com.aei.academicapp.ui.theme

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun StudentSubjectsScreen(onNavigate: (String) -> Unit, onOpen: (FsSubject) -> Unit) {
    val subjects = rememberSubjects()

    Scaffold(
        containerColor = Color.White,
        bottomBar = { AppBottomBar("Materials", onNavigate) }
    ) { padding ->
        Column(
            Modifier
                .padding(padding)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
        ) {
            ScreenHeader("STUDY MATERIALS", "Subjects")
            Text(
                "Choose a subject to open its chapters and PDF notes.",
                fontSize = 13.sp, color = MutedText
            )
            Spacer(Modifier.height(16.dp))
            SectionHeader("Your subjects", "${subjects.list.size}")

            subjects.error?.let {
                Text(it, color = MaterialTheme.colorScheme.error, fontSize = 13.sp)
                Spacer(Modifier.height(12.dp))
            }

            if (subjects.loading) {
                CircularProgressIndicator(
                    modifier = Modifier.align(Alignment.CenterHorizontally),
                    color = AppBlue
                )
            } else if (subjects.list.isEmpty() && subjects.error == null) {
                EmptyCard(
                    "No subjects yet",
                    "Your teachers will add subjects here."
                )
            }

            subjects.list.forEach { s ->
                Surface(
                    onClick = { onOpen(s) },
                    shape = RoundedCornerShape(18.dp),
                    color = Color.White,
                    border = BorderStroke(1.dp, BorderGray),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            Modifier.size(46.dp).background(AppLightBlue, RoundedCornerShape(14.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                s.name.take(1).uppercase(), fontSize = 18.sp,
                                fontWeight = FontWeight.Bold, color = AppBlue
                            )
                        }
                        Spacer(Modifier.width(12.dp))
                        Column(Modifier.weight(1f)) {
                            Text(
                                s.name, fontSize = 16.sp,
                                fontWeight = FontWeight.Medium, color = DarkText
                            )
                            Spacer(Modifier.height(4.dp))
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                InfoPill(s.code)
                                Text("View chapters ›", fontSize = 12.sp, color = AppBlue)
                            }
                        }
                    }
                }
                Spacer(Modifier.height(10.dp))
            }
            Spacer(Modifier.height(24.dp))
        }
    }
}