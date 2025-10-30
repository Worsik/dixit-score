package com.vibe.dixitscore.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.vibe.dixitscore.R
import com.vibe.dixitscore.data.Player
import com.vibe.dixitscore.presentation.EditPlayerDialogState

@Composable
fun EditPlayerDialog(
    state: EditPlayerDialogState,
    onDismiss: () -> Unit,
    onConfirm: () -> Unit,
    onNameChange: (String) -> Unit,
    onColorChange: (Color) -> Unit,
    onScoreChange: (String) -> Unit,
    onIncrement: () -> Unit,
    onDecrement: () -> Unit,
    onDeleteConfirm: (Player) -> Unit
) {
    if (state.isOpen) {
        val player = state.playerToEdit ?: return
        var showConfirmDeleteDialog by remember { mutableStateOf(false) }

        if (showConfirmDeleteDialog) {
            AlertDialog(
                onDismissRequest = { showConfirmDeleteDialog = false },
                title = { Text(stringResource(id = R.string.delete_player_confirmation_title)) },
                text = { Text(stringResource(id = R.string.delete_player_confirmation_message, player.name)) },
                confirmButton = {
                    Button(
                        onClick = { 
                            onDeleteConfirm(player)
                            showConfirmDeleteDialog = false
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                    ) {
                        Text(stringResource(id = R.string.delete_button))
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showConfirmDeleteDialog = false }) {
                        Text(stringResource(id = R.string.cancel_button))
                    }
                }
            )
        }

        AlertDialog(
            onDismissRequest = onDismiss,
            title = { Text(stringResource(id = R.string.edit_player_title)) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                    OutlinedTextField(
                        value = state.name,
                        onValueChange = onNameChange,
                        label = { Text(stringResource(id = R.string.player_name_label)) },
                        singleLine = true
                    )
                    
                    // Color Picker
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        val availableColors = listOf(
                            Color.Red, Color(0xFFFFA500), Color.Yellow, Color.Green, Color.Blue, Color(0xFF800080), // Row 1
                            Color.White, Color.Gray, Color.Black, Color(0xFFA52A2A), Color(0xFFFFC0CB), Color.Cyan // Row 2
                        )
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

                    HorizontalDivider()

                    // Score Editor
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(stringResource(id = R.string.edit_score_button), modifier = Modifier.weight(1f))
                        Button(
                            onClick = onDecrement, 
                            modifier = Modifier.size(48.dp), 
                            shape = RoundedCornerShape(8.dp),
                            contentPadding = PaddingValues(0.dp)
                        ) {
                            Icon(Icons.Default.KeyboardArrowDown, contentDescription = "Decrement Score", tint = Color.White)
                        }
                        OutlinedTextField(
                            value = state.score,
                            onValueChange = onScoreChange,
                            modifier = Modifier.width(80.dp).padding(horizontal = 8.dp),
                            textStyle = LocalTextStyle.current.copy(textAlign = TextAlign.Center),
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                        )
                        Button(
                            onClick = onIncrement, 
                            modifier = Modifier.size(48.dp), 
                            shape = RoundedCornerShape(8.dp),
                            contentPadding = PaddingValues(0.dp)
                        ) {
                            Icon(Icons.Default.KeyboardArrowUp, contentDescription = "Increment Score", tint = Color.White)
                        }
                    }
                }
            },
            confirmButton = {
                Button(onClick = onConfirm, enabled = state.name.isNotBlank()) {
                    Text(stringResource(id = R.string.save_button))
                }
            },
            dismissButton = {
                Row {
                    TextButton(
                        onClick = { showConfirmDeleteDialog = true },
                        colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.error)
                    ) {
                        Text(stringResource(id = R.string.delete_button))
                    }
                    TextButton(onClick = onDismiss) {
                        Text(stringResource(id = R.string.cancel_button))
                    }
                }
            }
        )
    }
}
