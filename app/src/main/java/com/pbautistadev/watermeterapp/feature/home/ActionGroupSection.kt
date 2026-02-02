package com.pbautistadev.watermeterapp.feature.home

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.clickable
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.pbautistadev.watermeterapp.core.network.Command

@Composable
fun ActionGroupSection(
    title: String,
    commands: List<Command>,
    onCommandSelected: (Command) -> Unit
) {
    Column(
        modifier = Modifier.padding(vertical = 8.dp)
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium
        )

        Spacer(modifier = Modifier.height(8.dp))

        commands.forEach { command ->
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp)
                    .clickable {
                        onCommandSelected(command)
                    }
            ) {
                Text(
                    text = command.label,
                    modifier = Modifier.padding(16.dp)
                )
            }
        }
    }
}