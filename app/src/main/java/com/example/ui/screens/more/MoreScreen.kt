package com.example.ui.screens.more

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Book
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.Insights
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.AmberAccent
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.viewmodel.NavigationDestination

@Composable
fun MoreScreen(
    onNavigate: (NavigationDestination) -> Unit
) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("more_screen"),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            Text(
                text = "Personal Modules",
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(bottom = 4.dp)
            )
        }

        item {
            MoreNavigationRow(
                title = "Prayer Tracker",
                subtitle = "Fajr, Dhuhr, Asr, Maghrib, Isha tracking & totals",
                icon = Icons.Default.CalendarMonth,
                iconColor = EmeraldSuccess,
                onClick = { onNavigate(NavigationDestination.Prayer) },
                tag = "more_nav_prayer"
            )
        }

        item {
            MoreNavigationRow(
                title = "Religious Library",
                subtitle = "Notes, topics, and source references",
                icon = Icons.Default.Book,
                iconColor = Color(0xFF8B5CF6),
                onClick = { onNavigate(NavigationDestination.Religious) },
                tag = "more_nav_religious"
            )
        }

        item {
            MoreNavigationRow(
                title = "Insights & Trends",
                subtitle = "Module analytics, work hours & execution metrics",
                icon = Icons.Default.Insights,
                iconColor = AmberAccent,
                onClick = { onNavigate(NavigationDestination.Insights) },
                tag = "more_nav_insights"
            )
        }

        item {
            MoreNavigationRow(
                title = "Global Search",
                subtitle = "Search tasks, learning sessions, and notes",
                icon = Icons.Default.Search,
                iconColor = MaterialTheme.colorScheme.primary,
                onClick = { onNavigate(NavigationDestination.Search) },
                tag = "more_nav_search"
            )
        }

        item {
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = "System & Security",
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(bottom = 4.dp)
            )
        }

        item {
            MoreNavigationRow(
                title = "Settings & Privacy",
                subtitle = "Widget controls, data export, sync & local security",
                icon = Icons.Default.Settings,
                iconColor = MaterialTheme.colorScheme.secondary,
                onClick = { onNavigate(NavigationDestination.Settings) },
                tag = "more_nav_settings"
            )
        }

        item { Spacer(modifier = Modifier.height(60.dp)) }
    }
}

@Composable
fun MoreNavigationRow(
    title: String,
    subtitle: String,
    icon: ImageVector,
    iconColor: Color,
    onClick: () -> Unit,
    tag: String
) {
    Card(
        onClick = onClick,
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        modifier = Modifier.fillMaxWidth().testTag(tag)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(42.dp)
                    .clip(CircleShape)
                    .background(iconColor.copy(alpha = 0.15f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = title,
                    tint = iconColor,
                    modifier = Modifier.size(22.dp)
                )
            }

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall.copy(fontSize = 12.sp),
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                contentDescription = "Open",
                tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f),
                modifier = Modifier.size(18.dp)
            )
        }
    }
}
