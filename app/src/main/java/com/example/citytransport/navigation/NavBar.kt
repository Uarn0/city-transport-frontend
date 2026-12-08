package com.example.citytransport.navigation

import androidx.compose.material3.BottomAppBar
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation3.runtime.NavKey

@Composable
fun NavBar(
    items: List<AppDestinations>,
    selectedKey: NavKey?,
    onSelectedKey: (NavKey) -> Unit,
    modifier: Modifier = Modifier,
) {
    BottomAppBar(modifier = modifier) {
        items.forEach { data ->
            NavigationBarItem(
                selected = data.screen == selectedKey,
                onClick = { onSelectedKey(data.screen) },
                icon = {
                    Icon(
                        imageVector = data.icon,
                        contentDescription = data.label
                    )
                },
                label = { Text(data.label) }
            )
        }
    }
}