package com.example.eightballai.game

enum class Player { ONE, TWO; fun other() = if (this == ONE) TWO else ONE }
enum class BallGroup { SOLIDS, STRIPES; fun opposite() = if (this == SOLIDS) STRIPES else SOLIDS }
enum class MatchOutcome { IN_PROGRESS, PLAYER_ONE_WINS, PLAYER_TWO_WINS }

data class MatchState(
    val currentPlayer: Player = Player.ONE,
    val playerOneGroup: BallGroup? = null,
    val playerTwoGroup: BallGroup? = null,
    val remainingSolids: Int = 7,
    val remainingStripes: Int = 7,
    val outcome: MatchOutcome = MatchOutcome.IN_PROGRESS,
    val lastMessage: String = "Player 1 breaks"
) {
    fun groupOf(player: Player) = if (player == Player.ONE) playerOneGroup else playerTwoGroup
    fun remaining(group: BallGroup) = if (group == BallGroup.SOLIDS) remainingSolids else remainingStripes
}

data class ShotResult(val firstContact: Int?, val pottedBalls: Set<Int>, val cueBallPotted: Boolean = false)

/** Common casual 8-ball rules. Break-shot variants and league-specific rules are separate. */
object EightBallRules {
    fun resolve(state: MatchState, shot: ShotResult): MatchState {
        if (state.outcome != MatchOutcome.IN_PROGRESS) return state
        val own = state.groupOf(state.currentPlayer)
        val isEightPotted = 8 in shot.pottedBalls
        val objectPots = shot.pottedBalls.filter { it in 1..15 && it != 8 }
        val potSolids = objectPots.count { it in 1..7 }
        val potStripes = objectPots.count { it in 9..15 }
        val first = shot.firstContact
        val legalFirstHit = when {
            first == null -> false
            first == 8 -> own != null && state.remaining(own) == 0
            first in 1..7 -> own == null || own == BallGroup.SOLIDS
            first in 9..15 -> own == null || own == BallGroup.STRIPES
            else -> false
        }
        val foul = shot.cueBallPotted || !legalFirstHit
        if (isEightPotted) {
            val canWin = !foul && own != null && state.remaining(own) == 0
            val winner = if (canWin) state.currentPlayer else state.currentPlayer.other()
            return state.copy(
                outcome = if (winner == Player.ONE) MatchOutcome.PLAYER_ONE_WINS else MatchOutcome.PLAYER_TWO_WINS,
                lastMessage = if (canWin) "8-ball legally potted. $winner wins." else "8-ball potted illegally. $winner wins."
            )
        }
        var p1 = state.playerOneGroup
        var p2 = state.playerTwoGroup
        val solids = (state.remainingSolids - potSolids).coerceAtLeast(0)
        val stripes = (state.remainingStripes - potStripes).coerceAtLeast(0)
        if (own == null && !foul && potSolids + potStripes > 0) {
            val assigned = if (potSolids > 0) BallGroup.SOLIDS else BallGroup.STRIPES
            if (state.currentPlayer == Player.ONE) { p1 = assigned; p2 = assigned.opposite() }
            else { p2 = assigned; p1 = assigned.opposite() }
        }
        val assignedOwn = if (state.currentPlayer == Player.ONE) p1 else p2
        val pottedOwn = when (assignedOwn) {
            BallGroup.SOLIDS -> potSolids > 0
            BallGroup.STRIPES -> potStripes > 0
            null -> false
        }
        val next = if (foul || !pottedOwn) state.currentPlayer.other() else state.currentPlayer
        return state.copy(
            currentPlayer = next, playerOneGroup = p1, playerTwoGroup = p2,
            remainingSolids = solids, remainingStripes = stripes,
            lastMessage = when {
                foul -> "Foul. $next plays next."
                pottedOwn -> "${state.currentPlayer} potted a group ball and plays again."
                else -> "$next plays next."
            }
        )
    }
}