package com.vibe.dixitscore.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TriStateCheckbox
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.state.ToggleableState
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.vibe.dixitscore.R
import com.vibe.dixitscore.data.Player
import com.vibe.dixitscore.presentation.ScoringDialogState
import com.vibe.dixitscore.presentation.ScoringStep

@Composable
fun ScoringDialog(
    state: ScoringDialogState,
    onDismiss: () -> Unit,
    onSelectionConfirmed: () -> Unit,
    onBonusVotesConfirmed: () -> Unit,
    onBackToSelection: () -> Unit,
    onBackFromSummary: () -> Unit,
    onConfirmAndApplyScores: () -> Unit,
    onVoterSelected: (Player, Boolean) -> Unit,
    onSelectAll: (Boolean) -> Unit,
    onPlayerSelectedForBonus: (Player) -> Unit,
    onPlayerDeselectedForBonus: (Player) -> Unit,
    onBonusPointAssigned: (Player) -> Unit,
    onBonusPointRemoved: (Player) -> Unit
) {
    if (state.isOpen) {
        when (state.step) {
            ScoringStep.SELECTION -> {
                ScoringSelectionDialog(
                    state = state,
                    onDismiss = onDismiss,
                    onConfirm = onSelectionConfirmed,
                    onVoterSelected = onVoterSelected,
                    onSelectAll = onSelectAll
                )
            }
            ScoringStep.BONUS_VOTES -> {
                BonusVotesDialog(
                    state = state,
                    onDismiss = onDismiss,
                    onConfirm = onBonusVotesConfirmed,
                    onBack = onBackToSelection,
                    onPlayerSelected = onPlayerSelectedForBonus,
                    onPlayerDeselected = onPlayerDeselectedForBonus,
                    onAssignPoint = onBonusPointAssigned,
                    onRemovePoint = onBonusPointRemoved
                )
            }
            ScoringStep.SUMMARY -> {
                ScoringSummaryDialog(
                    state = state,
                    onDismiss = onDismiss,
                    onBack = onBackFromSummary,
                    onConfirm = onConfirmAndApplyScores
                )
            }
        }
    }
}

@Composable
private fun ScoringSelectionDialog(
    state: ScoringDialogState,
    onDismiss: () -> Unit,
    onConfirm: () -> Unit,
    onVoterSelected: (Player, Boolean) -> Unit,
    onSelectAll: (Boolean) -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(id = R.string.scoring_dialog_title)) },
        text = {
            Column {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(stringResource(R.string.scoring_dialog_storyteller_label) + " " + (state.storyteller?.name ?: ""))
                    Text("+${state.storytellerPendingPoints}")
                }
                Spacer(Modifier.height(16.dp))
                Text(stringResource(id = R.string.scoring_dialog_question))
                Spacer(Modifier.height(8.dp))

                val checkboxState = when {
                    state.selectedVoters.isEmpty() -> ToggleableState.Off
                    state.selectedVoters.size == state.voters.size && state.voters.isNotEmpty() -> ToggleableState.On
                    else -> ToggleableState.Indeterminate
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    TriStateCheckbox(
                        state = checkboxState,
                        onClick = { onSelectAll(checkboxState != ToggleableState.On) }
                    )
                    Text(stringResource(id = R.string.select_all))
                }
                HorizontalDivider()

                state.voters.forEach { scoringPlayer ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Checkbox(
                                checked = scoringPlayer.player in state.selectedVoters,
                                onCheckedChange = { onVoterSelected(scoringPlayer.player, it) }
                            )
                            Text(scoringPlayer.player.name)
                        }
                        Text("+${scoringPlayer.pendingPoints}")
                    }
                }
            }
        },
        confirmButton = {
            Button(onClick = onConfirm) {
                Text(stringResource(id = R.string.confirm_button))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(id = R.string.cancel_button))
            }
        }
    )
}

@Composable
private fun BonusVotesDialog(
    state: ScoringDialogState,
    onDismiss: () -> Unit,
    onConfirm: () -> Unit,
    onBack: () -> Unit,
    onPlayerSelected: (Player) -> Unit,
    onPlayerDeselected: (Player) -> Unit,
    onAssignPoint: (Player) -> Unit,
    onRemovePoint: (Player) -> Unit
) {
    val totalAssignedPoints = state.bonusPointsAssignments.values.sum()
    val pointsLeft = state.pointsToDistribute - totalAssignedPoints
    val allPlayersHavePoints = state.playersGettingBonusPoints.all { (state.bonusPointsAssignments[it.id] ?: 0) > 0 }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(id = R.string.scoring_bonus_votes_title)) },
        text = {
            Column {
                Text(stringResource(R.string.scoring_bonus_votes_points_to_distribute, pointsLeft))
                Spacer(Modifier.height(16.dp))

                Text(stringResource(R.string.scoring_bonus_votes_select_card), style = MaterialTheme.typography.labelMedium)
                LazyVerticalGrid(
                    columns = GridCells.Fixed(3),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.padding(top = 8.dp)
                ) {
                    items(state.bonusPointsCandidates.filter { candidate -> state.playersGettingBonusPoints.none { it.id == candidate.id } }) { player ->
                        PlayerVoteCandidateTile(
                            player = player,
                            onClick = { onPlayerSelected(player) }
                        )
                    }
                }

                if (state.playersGettingBonusPoints.isNotEmpty()) {
                    HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))
                    Text(stringResource(R.string.scoring_bonus_votes_assign_points), style = MaterialTheme.typography.labelMedium)
                    
                    LazyColumn(modifier = Modifier.padding(top = 8.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        items(state.playersGettingBonusPoints) { player ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(player.color.copy(alpha = 0.2f))
                                    .padding(horizontal = 8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                IconButton(onClick = { onPlayerDeselected(player) }) {
                                    Icon(Icons.Default.Delete, contentDescription = stringResource(R.string.scoring_bonus_votes_remove_player))
                                }
                                Text(player.name, modifier = Modifier.weight(1f))
                                IconButton(onClick = { onRemovePoint(player) }, enabled = (state.bonusPointsAssignments[player.id] ?: 0) > 0) {
                                    Icon(Icons.Default.KeyboardArrowDown, contentDescription = "Decrement bonus point")
                                }
                                Text((state.bonusPointsAssignments[player.id] ?: 0).toString())
                                IconButton(onClick = { onAssignPoint(player) }, enabled = pointsLeft > 0) {
                                    Icon(Icons.Default.KeyboardArrowUp, contentDescription = "Increment bonus point")
                                }
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(onClick = onConfirm, enabled = pointsLeft == 0 && allPlayersHavePoints) {
                Text(stringResource(id = R.string.confirm_button))
            }
        },
        dismissButton = {
            TextButton(onClick = onBack) {
                Text(stringResource(id = R.string.back_button))
            }
        }
    )
}

@Composable
private fun PlayerVoteCandidateTile(player: Player, onClick: () -> Unit) {
    Surface(
        modifier = Modifier.clickable(onClick = onClick),
        shape = RoundedCornerShape(8.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        color = player.color.copy(alpha = 0.2f)
    ) {
        Text(
            text = player.name,
            modifier = Modifier.padding(vertical = 12.dp, horizontal = 8.dp),
            textAlign = TextAlign.Center,
            style = MaterialTheme.typography.bodyMedium
        )
    }
}

@Composable
private fun ScoringSummaryDialog(
    state: ScoringDialogState,
    onDismiss: () -> Unit,
    onBack: () -> Unit,
    onConfirm: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(id = R.string.scoring_dialog_title)) },
        text = {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                // Storyteller
                item {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(8.dp))
                            .background(state.storyteller?.color?.copy(alpha = 0.2f) ?: MaterialTheme.colorScheme.surfaceVariant)
                            .padding(horizontal = 16.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(state.storyteller?.name ?: "", fontWeight = FontWeight.Bold)
                        Text("+${state.storytellerPendingPoints}", fontWeight = FontWeight.Bold)
                    }
                }

                item { 
                    HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp)) 
                }

                // Voters
                items(state.voters) { scoringPlayer ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(8.dp))
                            .background(scoringPlayer.player.color.copy(alpha = 0.2f))
                            .padding(horizontal = 16.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(scoringPlayer.player.name)
                        Text("+${scoringPlayer.pendingPoints}")
                    }
                }
            }
        },
        confirmButton = {
            Button(onClick = onConfirm) {
                Text(stringResource(id = R.string.confirm_button))
            }
        },
        dismissButton = {
            TextButton(onClick = onBack) {
                Text(stringResource(id = R.string.back_button))
            }
        }
    )
}
