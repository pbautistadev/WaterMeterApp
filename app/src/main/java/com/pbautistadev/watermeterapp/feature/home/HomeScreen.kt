package com.pbautistadev.watermeterapp.feature.home

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ExitToApp
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.*
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.pbautistadev.watermeterapp.WaterMeterApplication
import com.pbautistadev.watermeterapp.core.network.Command

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    onCommandSelected: (Command) -> Unit,
    onLogout: () -> Unit,
    onSettingsClick: () -> Unit,
    viewModel: HomeViewModel = viewModel()
) {

    val context = LocalContext.current
    val sessionManager = remember {
        (context.applicationContext as WaterMeterApplication).sessionManager
    }

    LaunchedEffect(Unit) {
        if (!sessionManager.isSessionValid()) {
            onLogout()
        }
    }

    val actions = viewModel.actions
    val groupKeys = remember(actions) { actions.keys.toList() }

    var selectedTabIndex by remember { mutableIntStateOf(0) }

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text("Water Meter Control") },
                actions = {
                    IconButton(onClick = onSettingsClick) {
                        Icon(
                            imageVector = Icons.Default.Settings,
                            contentDescription = "Configure Bluetooth"
                        )
                    }
                    IconButton(onClick = onLogout) {
                        Icon(
                            imageVector = Icons.Default.ExitToApp,
                            contentDescription = "Logout"
                        )
                    }
                }
            )
        }
    ) { innerPadding ->

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            if (groupKeys.isNotEmpty()) {
                ScrollableTabRow(
                    selectedTabIndex = selectedTabIndex,
                    edgePadding = 16.dp,
                    containerColor = MaterialTheme.colorScheme.surface,
                    contentColor = MaterialTheme.colorScheme.primary,
                    indicator = { tabPositions ->
                        if (selectedTabIndex < tabPositions.size) {
                            TabRowDefaults.SecondaryIndicator(
                                Modifier.tabIndicatorOffset(tabPositions[selectedTabIndex])
                            )
                        }
                    }
                ) {
                    groupKeys.forEachIndexed { index, key ->
                        val group = actions[key]
                        Tab(
                            selected = selectedTabIndex == index,
                            onClick = { selectedTabIndex = index },
                            text = {
                                Text(text = group?.label ?: key)
                            }
                        )
                    }
                }

                val selectedGroupKey = groupKeys.getOrNull(selectedTabIndex)
                val selectedGroup = actions[selectedGroupKey]

                if (selectedGroup != null) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(16.dp)
                            .verticalScroll(rememberScrollState())
                    ) {
                        ActionGroupSection(
                            title = selectedGroup.label,
                            commands = selectedGroup.items.values.toList(),
                            onCommandSelected = onCommandSelected
                        )
                    }
                }
            } else {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator()
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        text = "Loading...",
                        modifier = Modifier.padding(top = 48.dp),
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }
        }
    }
}