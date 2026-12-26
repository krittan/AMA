package com.aei.academicapp.ui.theme

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.sp

@Composable
fun AppBottomBar(selectedLabel: String, onSelect: (String) -> Unit = {}) {
    NavigationBar(containerColor = AppBg) {
        val items = listOf(
            "Home" to Icons.Filled.Home,
            "Materials" to Icons.Filled.Menu,
            "Assignments" to Icons.Filled.Check,
            "AI" to Icons.Filled.Star,
            "Profile" to Icons.Filled.Person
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
                    indicatorColor = AppLightBlue,
                    unselectedIconColor = MutedText,
                    unselectedTextColor = MutedText
                )
            )
        }
    }
}