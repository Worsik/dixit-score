package com.vibe.dixitscore.presentation

import androidx.compose.ui.graphics.Color
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.vibe.dixitscore.R
import com.vibe.dixitscore.data.Player
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.UUID

class GameViewModel : ViewModel() {
    private val _players = MutableStateFlow<List<Player>>(emptyList())
    val players: StateFlow<List<Player>> = _players.asStateFlow()

    private val _addPlayerDialogState = MutableStateFlow(AddPlayerDialogState())
    val addPlayerDialogState = _addPlayerDialogState.asStateFlow()

    private val _editPlayerDialogState = MutableStateFlow(EditPlayerDialogState())
    val editPlayerDialogState = _editPlayerDialogState.asStateFlow()

    private val _scoringDialogState = MutableStateFlow(ScoringDialogState())
    val scoringDialogState = _scoringDialogState.asStateFlow()

    private val _roundNumber = MutableStateFlow(1)
    val roundNumber = _roundNumber.asStateFlow()

    private val _uiEvents = MutableSharedFlow<UiEvent>()
    val uiEvents = _uiEvents.asSharedFlow()

    init {
        // No sample data
    }

    // --- Game Logic ---
    fun startNewGame(storyteller: Player) {
        _roundNumber.value = 1
        _players.update { currentPlayers ->
            val updatedPlayers = currentPlayers.map { it.copy(score = 0) }
            updateStorytellerRoles(updatedPlayers, storyteller)
        }
    }

    private fun updateStorytellerRoles(players: List<Player>, designatedStoryteller: Player? = null): List<Player> {
        if (players.isEmpty()) return emptyList()

        val storyteller = designatedStoryteller?.let { des -> players.find { it.id == des.id } }
            ?: players.find { it.isStoryteller }
            ?: players.first()

        val nextStorytellerTurnOrder = (storyteller.turnOrder + 1) % players.size

        return players.map { player ->
            player.copy(
                isStoryteller = player.id == storyteller.id,
                isNextStoryteller = player.turnOrder == nextStorytellerTurnOrder
            )
        }
    }

    // --- Scoring Logic ---
    fun onScoringDialogDismiss() {
        _scoringDialogState.update { ScoringDialogState() } // Reset state
    }

    fun onScoringClick() {
        val storyteller = _players.value.find { it.isStoryteller } ?: return
        val voters = _players.value.filter { !it.isStoryteller }
        _scoringDialogState.update {
            it.copy(
                isOpen = true,
                step = ScoringStep.SELECTION,
                storyteller = storyteller,
                voters = voters.map { p -> ScoringPlayer(player = p) },
                selectedVoters = emptySet(),
                bonusPointsCandidates = voters
            )
        }
        recalculatePendingScores(emptySet())
    }

    fun onVoterSelected(player: Player, isSelected: Boolean) {
        val newSelected = if (isSelected) {
            _scoringDialogState.value.selectedVoters + player
        } else {
            _scoringDialogState.value.selectedVoters - player
        }
        recalculatePendingScores(newSelected)
    }

    fun onSelectAllVoters(isSelected: Boolean) {
        val allVoters = _scoringDialogState.value.voters.map { it.player }.toSet()
        val newSelected = if (isSelected) allVoters else emptySet()
        recalculatePendingScores(newSelected)
    }

    private fun recalculatePendingScores(selectedVoters: Set<Player>) {
        val state = _scoringDialogState.value
        val storyteller = state.storyteller ?: return
        val voters = state.voters.map { it.player }

        val allGuessedCorrectly = selectedVoters.size == voters.size && voters.isNotEmpty()
        val noneGuessedCorrectly = selectedVoters.isEmpty()

        val (pointsForStoryteller, updatedVoters) = if (allGuessedCorrectly || noneGuessedCorrectly) {
            val updated = state.voters.map { it.copy(pendingPoints = 2) }
            0 to updated
        } else {
            val updated = state.voters.map {
                val points = if (it.player in selectedVoters) 3 else 0
                it.copy(pendingPoints = points)
            }
            3 to updated
        }

        _scoringDialogState.update { 
            it.copy(
                selectedVoters = selectedVoters,
                voters = updatedVoters,
                storytellerPendingPoints = pointsForStoryteller
            )
        }
    }
    
    fun onSelectionConfirmed() {
        val state = _scoringDialogState.value
        val voters = state.voters.map { it.player }
        val allGuessedCorrectly = state.selectedVoters.size == voters.size && voters.isNotEmpty()
        
        if (allGuessedCorrectly) {
            _scoringDialogState.update { it.copy(step = ScoringStep.SUMMARY) } // Skip bonus votes
        } else {
            val incorrectVoters = voters.filter { it !in state.selectedVoters }
            _scoringDialogState.update { 
                it.copy(
                    step = ScoringStep.BONUS_VOTES, 
                    pointsToDistribute = incorrectVoters.size,
                    bonusPointsAssignments = emptyMap(),
                    playersGettingBonusPoints = emptyList()
                )
            }
        }
    }
    
    fun onBackToSelection() {
        _scoringDialogState.update { it.copy(step = ScoringStep.SELECTION) }
    }

    fun onPlayerSelectedForBonus(player: Player) {
        _scoringDialogState.update { state -> 
            state.copy(playersGettingBonusPoints = state.playersGettingBonusPoints + player)
        }
    }

    fun onPlayerDeselectedForBonus(player: Player) {
        _scoringDialogState.update { state -> 
            val newAssignments = state.bonusPointsAssignments.toMutableMap()
            newAssignments.remove(player.id)
            state.copy(
                playersGettingBonusPoints = state.playersGettingBonusPoints - player,
                bonusPointsAssignments = newAssignments
            )
        }
    }

    fun onBonusPointAssigned(player: Player) {
        val state = _scoringDialogState.value
        val totalAssigned = state.bonusPointsAssignments.values.sum()
        if (totalAssigned < state.pointsToDistribute) {
            val currentPoints = state.bonusPointsAssignments[player.id] ?: 0
            val newAssignments = state.bonusPointsAssignments.toMutableMap()
            newAssignments[player.id] = currentPoints + 1
            _scoringDialogState.update { it.copy(bonusPointsAssignments = newAssignments) }
        }
    }

    fun onBonusPointRemoved(player: Player) {
        val state = _scoringDialogState.value
        val currentPoints = state.bonusPointsAssignments[player.id] ?: 0
        if (currentPoints > 0) {
            val newAssignments = state.bonusPointsAssignments.toMutableMap()
            newAssignments[player.id] = currentPoints - 1
            _scoringDialogState.update { it.copy(bonusPointsAssignments = newAssignments) }
        }
    }

    fun onBonusVotesConfirmed() {
        // Recalculate pending points to include bonus points
        _scoringDialogState.update { state ->
            val bonusPointsMap = state.bonusPointsAssignments
            val updatedVoters = state.voters.map { scoringPlayer ->
                val bonusPoints = bonusPointsMap[scoringPlayer.player.id] ?: 0
                scoringPlayer.copy(pendingPoints = scoringPlayer.pendingPoints + bonusPoints)
            }
            state.copy(voters = updatedVoters, step = ScoringStep.SUMMARY)
        }
    }
    
    fun onBackFromSummary() {
        // Revert pending points calculation before going back
        recalculatePendingScores(_scoringDialogState.value.selectedVoters)
        val state = _scoringDialogState.value
        val voters = state.voters.map { it.player }
        val allGuessedCorrectly = state.selectedVoters.size == voters.size && voters.isNotEmpty()
        
        if (allGuessedCorrectly) {
             _scoringDialogState.update { it.copy(step = ScoringStep.SELECTION) }
        } else {
             _scoringDialogState.update { it.copy(step = ScoringStep.BONUS_VOTES) }
        }
    }

    fun confirmAndApplyScores() {
        val storyteller = _players.value.find { it.isStoryteller } ?: return
        val state = _scoringDialogState.value

        _players.update { currentPlayers ->
            val updatedPlayers = currentPlayers.map { p ->
                val voterInfo = state.voters.find { it.player.id == p.id }
                val pointsToAdd = if (p.id == storyteller.id) state.storytellerPendingPoints else voterInfo?.pendingPoints ?: 0
                p.copy(score = p.score + pointsToAdd)
            }
            val nextStoryteller = updatedPlayers.find { it.isNextStoryteller }
            updateStorytellerRoles(updatedPlayers, nextStoryteller)
        }

        _roundNumber.update { it + 1 }
        onScoringDialogDismiss()
    }
    
    // --- Add Player Logic & other methods... (rest of the file is unchanged)
    
    fun onAddPlayerDialogDismiss() {
        _addPlayerDialogState.update { it.copy(isOpen = false) }
    }

    fun onAddPlayerClick() {
        if (_players.value.size >= 12) {
            viewModelScope.launch {
                _uiEvents.emit(UiEvent.ShowSnackbar(R.string.max_players_reached.toString()))
            }
        } else {
            _addPlayerDialogState.update { it.copy(isOpen = true, name = "", selectedColor = Color.Gray) }
        }
    }

    fun onPlayerNameChange(name: String) {
        _addPlayerDialogState.update { it.copy(name = name) }
    }

    fun onPlayerColorChange(color: Color) {
        _addPlayerDialogState.update { it.copy(selectedColor = color) }
    }

    fun addPlayer() {
        val state = _addPlayerDialogState.value
        if (state.name.isNotBlank()) {
            val newPlayer = Player(
                name = state.name,
                color = state.selectedColor,
                turnOrder = _players.value.size
            )
            _players.update { currentPlayers ->
                val updatedPlayers = (currentPlayers + newPlayer).sortedBy { it.turnOrder }
                updateStorytellerRoles(updatedPlayers)
            }
            onAddPlayerDialogDismiss()
        }
    }

    fun onEditPlayerClick(player: Player) {
        _editPlayerDialogState.update {
            it.copy(
                isOpen = true,
                playerToEdit = player,
                name = player.name,
                score = player.score.toString(),
                selectedColor = player.color
            )
        }
    }

    fun onEditPlayerDialogDismiss() {
        _editPlayerDialogState.update { it.copy(isOpen = false, playerToEdit = null) }
    }

    fun onEditPlayerNameChange(name: String) {
        _editPlayerDialogState.update { it.copy(name = name) }
    }

    fun onEditPlayerColorChange(color: Color) {
        _editPlayerDialogState.update { it.copy(selectedColor = color) }
    }
    
    fun onEditPlayerScoreChange(score: String) {
        _editPlayerDialogState.update { it.copy(score = score) }
    }
    
    fun onIncrementEditPlayerScore() {
        val currentScore = _editPlayerDialogState.value.score.toIntOrNull() ?: 0
        onEditPlayerScoreChange((currentScore + 1).toString())
    }
    
    fun onDecrementEditPlayerScore() {
        val currentScore = _editPlayerDialogState.value.score.toIntOrNull() ?: 0
        onEditPlayerScoreChange((currentScore - 1).toString())
    }

    fun updatePlayer() {
        val state = _editPlayerDialogState.value
        val playerToUpdate = state.playerToEdit ?: return

        if (state.name.isNotBlank()) {
            _players.update { currentPlayers ->
                currentPlayers.map {
                    if (it.id == playerToUpdate.id) {
                        it.copy(
                            name = state.name, 
                            color = state.selectedColor,
                            score = state.score.toIntOrNull() ?: it.score
                        )
                    } else {
                        it
                    }
                }
            }
            onEditPlayerDialogDismiss()
        }
    }

    fun deletePlayer(player: Player) {
        _players.update { currentPlayers ->
            val nextStoryteller = if (player.isStoryteller) {
                currentPlayers.find { it.isNextStoryteller }
            } else null

            val remainingPlayers = currentPlayers
                .filterNot { it.id == player.id }
                .mapIndexed { index, p -> p.copy(turnOrder = index) }

            updateStorytellerRoles(remainingPlayers, nextStoryteller)
        }
        onEditPlayerDialogDismiss()
    }

    fun movePlayer(from: Int, to: Int) {
        _players.update { currentPlayers ->
            val mutablePlayers = currentPlayers.toMutableList()
            mutablePlayers.add(to, mutablePlayers.removeAt(from))
            val reorderedPlayers = mutablePlayers.mapIndexed { index, player ->
                player.copy(turnOrder = index)
            }
            updateStorytellerRoles(reorderedPlayers)
        }
    }

    sealed class UiEvent {
        data class ShowSnackbar(val message: String) : UiEvent()
    }
}

// --- State Data Classes ---
data class AddPlayerDialogState(
    val isOpen: Boolean = false,
    val name: String = "",
    val selectedColor: Color = Color.Gray
)

data class EditPlayerDialogState(
    val isOpen: Boolean = false,
    val playerToEdit: Player? = null,
    val name: String = "",
    val score: String = "",
    val selectedColor: Color = Color.Gray
)

enum class ScoringStep { SELECTION, BONUS_VOTES, SUMMARY }

data class ScoringPlayer(
    val player: Player,
    val pendingPoints: Int = 0
)

data class ScoringDialogState(
    val isOpen: Boolean = false,
    val step: ScoringStep = ScoringStep.SELECTION,
    val storyteller: Player? = null,
    val voters: List<ScoringPlayer> = emptyList(),
    val selectedVoters: Set<Player> = emptySet(),
    val storytellerPendingPoints: Int = 0,
    val bonusPointsCandidates: List<Player> = emptyList(),
    val playersGettingBonusPoints: List<Player> = emptyList(),
    val bonusPointsAssignments: Map<UUID, Int> = emptyMap(),
    val pointsToDistribute: Int = 0
)
