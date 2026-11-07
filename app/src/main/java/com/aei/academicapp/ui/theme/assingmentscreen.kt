package com.aei.academicapp.ui.theme

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun AssignmentsScreen(onNavigate: (String) -> Unit = {}) {
    Scaffold(
        containerColor = Color.White,
        bottomBar = { AppBottomBar("Assignments", onNavigate) }
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
        ) {
            Spacer(Modifier.height(12.dp))

            // Header
            Row(
                Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text("A LITTLE PROGRESS,", fontSize = 11.sp, color = MutedText)
                    Text("Assignments", fontSize = 30.sp, color = DarkText)
                }
                Surface(
                    shape = CircleShape,
                    color = Color.White,
                    border = BorderStroke(1.dp, BorderGray),
                    modifier = Modifier.size(40.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(Icons.Filled.Notifications, "Notifications", tint = DarkText, modifier = Modifier.size(20.dp))
                    }
                }
            }

            Spacer(Modifier.height(16.dp))

            // Course selector card
            Surface(shape = RoundedCornerShape(16.dp), color = SoftBg, modifier = Modifier.fillMaxWidth()) {
                Row(Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        Modifier.size(40.dp).background(Color.White, RoundedCornerShape(10.dp)),
                        contentAlignment = Alignment.Center
                    ) { Text("</>", fontSize = 12.sp, color = AppBlue, fontWeight = FontWeight.Bold) }
                    Spacer(Modifier.width(12.dp))
                    Column(Modifier.weight(1f)) {
                        Text("Python Programming", fontSize = 14.sp, fontWeight = FontWeight.Medium, color = DarkText)
                        Text("CS 101 · Cohort B · Autumn 2026", fontSize = 11.sp, color = MutedText)
                    }
                    Icon(Icons.Filled.KeyboardArrowDown, null, tint = DarkText)
                }
            }

            Spacer(Modifier.height(12.dp))

            // Progress card
            Surface(shape = RoundedCornerShape(16.dp), color = SoftBg, modifier = Modifier.fillMaxWidth()) {
                Row(Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        Modifier.size(44.dp).background(Color.White, CircleShape),
                        contentAlignment = Alignment.Center
                    ) { Text("3/5", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = DarkText) }
                    Spacer(Modifier.width(12.dp))
                    Column(Modifier.weight(1f)) {
                        Text("You're making good progress", fontSize = 13.sp, fontWeight = FontWeight.Medium, color = DarkText)
                        Text("2 assignments left this month", fontSize = 11.sp, color = MutedText)
                        Spacer(Modifier.height(6.dp))
                        LinearProgressIndicator(
                            progress = { 0.6f },
                            color = AppBlue,
                            trackColor = BorderGray,
                            modifier = Modifier.fillMaxWidth().height(4.dp)
                        )
                    }
                }
            }

            Spacer(Modifier.height(16.dp))

            // Tabs
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Chip("To do · 2", AppLightBlue, AppBlue)
                Chip("Completed · 3", SoftBg, BodyText)
            }

            Spacer(Modifier.height(16.dp))

            AssignmentCard(
                tag = "Due tomorrow", tagBg = AppLightBlue, tagFg = AppBlue,
                due = "20 Oct · 11:59 PM",
                title = "Write a program using if-else",
                meta = "Programming · Individual · 20 points",
                action = "Continue assignment",
                highlighted = true
            )
            Spacer(Modifier.height(12.dp))
            AssignmentCard(
                tag = "To do", tagBg = SoftBg, tagFg = BodyText,
                due = "23 Oct · 11:59 PM",
                title = "Trace a loop with a list",
                meta = "Worksheet · Individual · 10 points",
                action = "View assignment",
                highlighted = false
            )

            Spacer(Modifier.height(20.dp))

            Text("Recently completed", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = DarkText)
            Spacer(Modifier.height(10.dp))
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Filled.Check, null, tint = AppBlue, modifier = Modifier.size(20.dp))
                Spacer(Modifier.width(12.dp))
                Column(Modifier.weight(1f)) {
                    Text("Python variables quiz", fontSize = 14.sp, color = DarkText)
                    Text("Submitted 17 Oct · 9/10 points", fontSize = 11.sp, color = MutedText)
                }
                Text(">", fontSize = 18.sp, color = DarkText)
            }

            Spacer(Modifier.height(16.dp))
        }
    }
}

@Composable
fun AssignmentCard(
    tag: String, tagBg: Color, tagFg: Color,
    due: String, title: String, meta: String, action: String,
    highlighted: Boolean
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = Color.White,
        border = BorderStroke(1.dp, if (highlighted) AppBlue else BorderGray),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(Modifier.padding(16.dp)) {
            Row(
                Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Chip(tag, tagBg, tagFg)
                Text(due, fontSize = 11.sp, color = MutedText)
            }
            Spacer(Modifier.height(12.dp))
            Text(title, fontSize = 18.sp, fontWeight = FontWeight.Bold, color = DarkText)
            Spacer(Modifier.height(4.dp))
            Text(meta, fontSize = 12.sp, color = MutedText)
            Spacer(Modifier.height(10.dp))
            Row(
                Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(action, fontSize = 12.sp, color = AppBlue)
                Text("→", fontSize = 18.sp, color = DarkText)
            }
        }
    }
}

@Composable
fun AppBottomBar(selectedLabel: String, onSelect: (String) -> Unit = {}) {
    NavigationBar(containerColor = Color.White) {
        val items = listOf(
            "Home" to Icons.Filled.Home,
            "Materials" to Icons.Filled.Menu,
            "Assignments" to Icons.Filled.Check,
            "AI" to Icons.Filled.Star,
            "People" to Icons.Filled.Person
        )
        items.forEach { (label, icon) ->
            NavigationBarItem(
                selected = label == selectedLabel,
                onClick = { onSelect(label) },
                icon = { Icon(icon, contentDescription = label) },
                label = { Text(label, fontSize = 10.sp, maxLines = 1, softWrap = false) },
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = AppBlue,
                    selectedTextColor = AppBlue,
                    indicatorColor = AppLightBlue
                )
            )
        }
    }
}