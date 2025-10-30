package com.vibe.dixitscore.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.BottomAppBar
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.vibe.dixitscore.R
import com.vibe.dixitscore.data.Player
import com.vibe.dixitscore.presentation.GameViewModel
import kotlinx.coroutines.flow.collectLatest

@Composable
fun GameScreen(gameViewModel: GameViewModel = viewModel()) {
    val players by gameViewModel.players.collectAsState()
    val addDialogState by gameViewModel.addPlayerDialogState.collectAsState()
    val editDialogState by gameViewModel.editPlayerDialogState.collectAsState()
    val scoringDialogState by gameViewModel.scoringDialogState.collectAsState()
    val roundNumber by gameViewModel.roundNumber.collectAsState()
    var menuExpanded by remember { mutableStateOf(false) }
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(Unit) {
        gameViewModel.uiEvents.collectLatest { event ->
            when (event) {
                is GameViewModel.UiEvent.ShowSnackbar -> {
                    snackbarHostState.showSnackbar(
                        message = event.message
                    )
                }
            }
        }
    }

    AddPlayerDialog(
        state = addDialogState,
        onDismiss = gameViewModel::onAddPlayerDialogDismiss,
        onConfirm = gameViewModel::addPlayer,
        onNameChange = gameViewModel::onPlayerNameChange,
        onColorChange = gameViewModel::onPlayerColorChange
    )

    EditPlayerDialog(
        state = editDialogState,
        onDismiss = gameViewModel::onEditPlayerDialogDismiss,
        onConfirm = gameViewModel::updatePlayer,
        onNameChange = gameViewModel::onEditPlayerNameChange,
        onColorChange = gameViewModel::onEditPlayerColorChange,
        onScoreChange = gameViewModel::onEditPlayerScoreChange,
        onIncrement = gameViewModel::onIncrementEditPlayerScore,
        onDecrement = gameViewModel::onDecrementEditPlayerScore,
        onDeleteConfirm = { gameViewModel.deletePlayer(it) }
    )

    ScoringDialog(
        state = scoringDialogState,
        onDismiss = gameViewModel::onScoringDialogDismiss,
        onSelectionConfirmed = gameViewModel::onSelectionConfirmed,
        onBonusVotesConfirmed = gameViewModel::onBonusVotesConfirmed,
        onBackToSelection = gameViewModel::onBackToSelection,
        onBackFromSummary = gameViewModel::onBackFromSummary,
        onConfirmAndApplyScores = gameViewModel::confirmAndApplyScores,
        onVoterSelected = gameViewModel::onVoterSelected,
        onSelectAll = gameViewModel::onSelectAllVoters,
        onPlayerSelectedForBonus = gameViewModel::onPlayerSelectedForBonus,
        onPlayerDeselectedForBonus = gameViewModel::onPlayerDeselectedForBonus,
        onBonusPointAssigned = gameViewModel::onBonusPointAssigned,
        onBonusPointRemoved = gameViewModel::onBonusPointRemoved
    )

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(MaterialTheme.colorScheme.background)
                    .padding(horizontal = 16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Image(
                    painter = painterResource(id = R.drawable.dixit_score_logo),
                    contentDescription = "Dixit Score Logo",
                    modifier = Modifier.height(150.dp)
                )
                Column(horizontalAlignment = Alignment.End) {
                    Box {
                        TextButton(onClick = { menuExpanded = true }) {
                            Icon(Icons.Default.Refresh, contentDescription = stringResource(id = R.string.new_game), modifier = Modifier.padding(end = 8.dp))
                            Text(stringResource(id = R.string.new_game))
                        }
                        DropdownMenu(
                            expanded = menuExpanded,
                            onDismissRequest = { menuExpanded = false }
                        ) {
                            players.forEach { player ->
                                DropdownMenuItem(
                                    text = { Text(player.name) },
                                    onClick = { 
                                        gameViewModel.startNewGame(player)
                                        menuExpanded = false 
                                    }
                                )
                            }
                        }
                    }
                    TextButton(onClick = { gameViewModel.onAddPlayerClick() }) {
                        Icon(Icons.Default.Add, contentDescription = stringResource(id = R.string.add_player), modifier = Modifier.padding(end = 8.dp))
                        Text(stringResource(id = R.string.add_player))
                    }
                }
            }
        },
        bottomBar = {
            BottomAppBar {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center
                ) {
                    Button(onClick = { gameViewModel.onScoringClick() }) {
                        Icon(Icons.Default.Star, contentDescription = stringResource(id = R.string.scoring_button))
                        Text(
                            text = stringResource(id = R.string.scoring_button_round, roundNumber),
                            modifier = Modifier.padding(start = 8.dp)
                        )
                    }
                }
            }
        }
    ) { paddingValues ->
        if (players.size > 6) {
            LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
                    .padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(players, key = { it.id }) { player ->
                    PlayerRow(
                        player = player,
                        isDragging = false, // Dragging not supported in grid view
                        modifier = Modifier.pointerInput(player) { 
                            detectTapGestures(
                                onTap = { gameViewModel.onEditPlayerClick(player) }
                            )
                        }
                    )
                }
            }
        } else {
            ReorderableLazyColumn(
                items = players,
                onMove = gameViewModel::movePlayer,
                key = { it.id },
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
                    .padding(horizontal = 16.dp),
                itemContent = { index, player, isDragging ->
                    PlayerRow(
                        player = player,
                        isDragging = isDragging,
                        modifier = Modifier.padding(vertical = 4.dp).pointerInput(player) { 
                            detectTapGestures(
                                onTap = { gameViewModel.onEditPlayerClick(player) }
                            )
                        }
                    )
                }
            )
        }
    }
}

@Composable
fun PlayerRow(player: Player, isDragging: Boolean, modifier: Modifier = Modifier) {
    Card(
        modifier = modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = player.color.copy(alpha = 0.2f)
        ),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(text = player.name, style = MaterialTheme.typography.headlineSmall)
                if (player.isStoryteller) {
                    Text(stringResource(id = R.string.storyteller), style = MaterialTheme.typography.bodySmall)
                }
                if (player.isNextStoryteller) {
                    Text(stringResource(id = R.string.next_storyteller), style = MaterialTheme.typography.bodySmall)
                }
            }
            Text(text = player.score.toString(), style = MaterialTheme.typography.headlineMedium)
        }
    }
}
