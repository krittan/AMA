package com.aei.academicapp.ui.theme

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

val DarkText = Color(0xFF14171C)
val BodyText = Color(0xFF434B58)
val MutedText = Color(0xFF757B86)
val BorderGray = Color(0xFFE9EBEF)

@Composable
fun StudyMaterialScreen(onNavigate: (String) -> Unit = {}) {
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
            // Top bar
            Row(
                Modifier.fillMaxWidth().padding(vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Icon(
                    Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Back",
                    tint = DarkText
                )
                Text(
                    "Study material",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Medium,
                    color = DarkText
                )
                Icon(Icons.Filled.Star, contentDescription = "Save", tint = DarkText)
            }

            // Image placeholder
            Box(
                Modifier
                    .fillMaxWidth()
                    .height(140.dp)
                    .background(Color(0xFFD1D5DB), RoundedCornerShape(20.dp))
            )

            Spacer(Modifier.height(16.dp))

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Chip("LECTURE 03", AppLightBlue, AppBlue)
                Chip("CS 101", SoftBg, BodyText)
            }

            Spacer(Modifier.height(12.dp))

            Text(
                "Python conditional statements",
                fontSize = 28.sp,
                lineHeight = 34.sp,
                color = DarkText
            )

            Spacer(Modifier.height(12.dp))

            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    Modifier.size(32.dp).background(AppLightBlue, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Text("JW", fontSize = 11.sp, color = AppBlue, fontWeight = FontWeight.Medium)
                }
                Spacer(Modifier.width(8.dp))
                Text("Prof. James Wilson · 16 October 2026", fontSize = 12.sp, color = MutedText)
            }

            Spacer(Modifier.height(16.dp))

            Text(
                "Learn to make decisions in Python with comparisons, Boolean expressions and if-elif-else.",
                fontSize = 14.sp,
                color = BodyText
            )

            Spacer(Modifier.height(20.dp))

            Text(
                "What you'll learn",
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = DarkText
            )
            Spacer(Modifier.height(10.dp))
            LearnItem("Write conditions with comparison operators")
            LearnItem("Choose branches with if, elif and else")
            LearnItem("Test boundary cases and indentation")

            Spacer(Modifier.height(20.dp))

            Surface(
                shape = RoundedCornerShape(14.dp),
                color = Color.White,
                border = BorderStroke(1.dp, BorderGray),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        Modifier.size(36.dp).background(AppLightBlue, RoundedCornerShape(8.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            "PDF",
                            fontSize = 10.sp,
                            color = AppBlue,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Spacer(Modifier.width(12.dp))
                    Column(Modifier.weight(1f)) {
                        Text("Python conditionals.pdf", fontSize = 14.sp, color = DarkText)
                        Text("18 slides · 1.4 MB", fontSize = 12.sp, color = MutedText)
                    }
                    Text("↓", fontSize = 20.sp, color = DarkText)
                }
            }

            Spacer(Modifier.height(20.dp))

            Button(
                onClick = { },
                colors = ButtonDefaults.buttonColors(containerColor = AppBlue),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth().height(52.dp)
            ) {
                Text("✦  Ask AI about this material", fontSize = 15.sp)
            }

            Spacer(Modifier.height(8.dp))

            Text(
                "Answers grounded in your class notes, with sources.",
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
fun LearnItem(text: String) {
    Row(
        Modifier.padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(Icons.Filled.Check, null, tint = AppBlue, modifier = Modifier.size(16.dp))
        Spacer(Modifier.width(8.dp))
        Text(text, fontSize = 13.sp, color = BodyText)
    }
}