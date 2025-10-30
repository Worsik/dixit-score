package com.vibe.dixitscore.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.vibe.dixitscore.R
import com.vibe.dixitscore.presentation.AddPlayerDialogState

@Composable
fun AddPlayerDialog(
    state: AddPlayerDialogState,
    onDismiss: () -> Unit,
    onConfirm: () -> Unit,
    onNameChange: (String) -> Unit,
    onColorChange: (Color) -> Unit
) {
    if (state.isOpen) {
        val availableColors = listOf(
            Color.Red, Color(0xFFFFA500), Color.Yellow, Color.Green, Color.Blue, Color(0xFF800080), // Row 1
            Color.White, Color.Gray, Color.Black, Color(0xFFA52A2A), Color(0xFFFFC0CB), Color.Cyan // Row 2
        )

        AlertDialog(
            onDismissRequest = onDismiss,
            title = { Text(stringResource(id = R.string.add_new_player_title)) },
            text = {
                Column {
                    OutlinedTextField(
                        value = state.name,
                        onValueChange = onNameChange,
                        label = { Text(stringResource(id = R.string.player_name_label)) },
                        singleLine = true
                    )
                    Spacer(Modifier.height(16.dp))
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        availableColors.chunked(6).forEach { rowColors ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceEvenly
                            ) {
                                rowColors.forEach { color ->
                                    ColorPickerItem(color = color, isSelected = state.selectedColor == color) {
                                        onColorChange(color)
                                    }
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {
                Button(onClick = onConfirm, enabled = state.name.isNotBlank()) {
                    Text(stringResource(id = R.string.add_button))
                }
            },
            dismissButton = {
                TextButton(onClick = onDismiss) {
                    Text(stringResource(id = R.string.cancel_button))
                }
            }
        )
    }
}

@Composable
fun ColorPickerItem(color: Color, isSelected: Boolean, onClick: () -> Unit) {
    val displayColor = if (color == Color.White || color == Color.Black) color else color.copy(alpha = 0.2f)
    Box(
        modifier = Modifier
            .size(40.dp)
            .clip(CircleShape)
            .background(displayColor)
            .clickable(onClick = onClick)
            .border(
                border = if (isSelected) BorderStroke(2.dp, MaterialTheme.colorScheme.onSurface) 
                         else BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                shape = CircleShape
            )
    )
}
