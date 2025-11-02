package com.example.ui.components

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.MoreHoriz
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Today
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.material.icons.outlined.MoreHoriz
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material.icons.outlined.Today
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.viewmodel.NavigationDestination

@Composable
fun DisciplineBottomNavigation(
    currentDestination: NavigationDestination,
    onNavigate: (NavigationDestination) -> Unit,
    modifier: Modifier = Modifier
) {
    val items = listOf(
        Triple(NavigationDestination.Today, Icons.Default.Today, Icons.Outlined.Today),
        Triple(NavigationDestination.Tasks, Icons.Default.CheckCircle, Icons.Outlined.CheckCircle),
        Triple(NavigationDestination.Learn, Icons.Default.MenuBook, Icons.Outlined.MenuBook),
        Triple(NavigationDestination.Social, Icons.Default.Share, Icons.Outlined.Share),
        Triple(NavigationDestination.More, Icons.Default.MoreHoriz, Icons.Outlined.MoreHoriz)
    )

    NavigationBar(
        modifier = modifier.testTag("discipline_bottom_navigation"),
        containerColor = MaterialTheme.colorScheme.surface,
        tonalElevation = 4.dp
    ) {
        items.forEach { (destination, selectedIcon, unselectedIcon) ->
            val isSelected = currentDestination == destination ||
                    (destination == NavigationDestination.More &&
                            (currentDestination is NavigationDestination.Prayer ||
                                    currentDestination is NavigationDestination.Religious ||
                                    currentDestination is NavigationDestination.Insights ||
                                    currentDestination is NavigationDestination.Search ||
                                    currentDestination is NavigationDestination.Settings))

            NavigationBarItem(
                selected = isSelected,
                onClick = { onNavigate(destination) },
                icon = {
                    Icon(
                        imageVector = if (isSelected) selectedIcon else unselectedIcon,
                        contentDescription = destination.title
                    )
                },
                label = {
                    Text(
                        text = destination.title,
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                            fontSize = 12.sp
                        )
                    )
                },
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = MaterialTheme.colorScheme.primary,
                    selectedTextColor = MaterialTheme.colorScheme.primary,
                    indicatorColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f),
                    unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                    unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                ),
                modifier = Modifier.testTag("nav_item_${destination.title.lowercase()}")
            )
        }
    }
}
