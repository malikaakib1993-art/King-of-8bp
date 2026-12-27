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
    val isBreak: Boolean = true,
    val ballInHand: Boolean = false,
    val lastMessage: String = "Player 1 breaks"
) {
    fun groupOf(player: Player) = if (player == Player.ONE) playerOneGroup else playerTwoGroup
    fun remaining(group: BallGroup) = if (group == BallGroup.SOLIDS) remainingSolids else remainingStripes
}

data class ShotResult(val firstContact: Int?, val pottedBalls: Set<Int>, val cueBallPotted: Boolean = false, val railHits: Int = 0)

/** Common casual 8-ball rules; break-shot and ball-in-hand state are included. */
object EightBallRules {
    fun resolve(state: MatchState, shot: ShotResult): MatchState {
        if (state.outcome != MatchOutcome.IN_PROGRESS) return state
        val own = state.groupOf(state.currentPlayer)
        val pots = shot.pottedBalls.filter { it in 1..15 }
        val eightPotted = 8 in pots
        val objectPots = pots.filter { it != 8 }
        val potSolids = objectPots.count { it in 1..7 }
        val potStripes = objectPots.count { it in 9..15 }
        val first = shot.firstContact
        val legalFirst = when {
            first == null -> false
            state.isBreak -> first in 1..15
            first == 8 -> own != null && state.remaining(own) == 0
            first in 1..7 -> own == null || own == BallGroup.SOLIDS
            first in 9..15 -> own == null || own == BallGroup.STRIPES
            else -> false
        }
        val breakFoul = state.isBreak && objectPots.isEmpty() && shot.railHits < 4
        val foul = shot.cueBallPotted || !legalFirst || breakFoul
        if (eightPotted) {
            val canWin = !state.isBreak && !foul && own != null && state.remaining(own) == 0
            val winner = if (canWin) state.currentPlayer else state.currentPlayer.other()
            return state.copy(
                outcome = if (winner == Player.ONE) MatchOutcome.PLAYER_ONE_WINS else MatchOutcome.PLAYER_TWO_WINS,
                ballInHand = false,
                lastMessage = if (canWin) "8-ball legally potted. $winner wins." else "Illegal 8-ball pot. $winner wins."
            )
        }
        var p1 = state.playerOneGroup
        var p2 = state.playerTwoGroup
        var solids = (state.remainingSolids - potSolids).coerceAtLeast(0)
        var stripes = (state.remainingStripes - potStripes).coerceAtLeast(0)
        // On an open table, assign only when exactly one group was potted.
        if (!state.isBreak && own == null && !foul && (potSolids == 0) != (potStripes == 0)) {
            val assigned = if (potSolids > 0) BallGroup.SOLIDS else BallGroup.STRIPES
            if (state.currentPlayer == Player.ONE) { p1 = assigned; p2 = assigned.opposite() }
            else { p2 = assigned; p1 = assigned.opposite() }
        }
        val assignedOwn = if (state.currentPlayer == Player.ONE) p1 else p2
        val ownPotted = when (assignedOwn) {
            BallGroup.SOLIDS -> potSolids > 0
            BallGroup.STRIPES -> potStripes > 0
            null -> false
        }
        val keepTurn = !foul && if (state.isBreak) objectPots.isNotEmpty() else ownPotted
        val next = if (keepTurn) state.currentPlayer else state.currentPlayer.other()
        val message = when {
            foul && breakFoul -> "Break foul: no ball potted and fewer than four rails. Ball in hand."
            foul -> "Foul. Ball in hand for $next."
            state.isBreak && objectPots.isNotEmpty() -> "Break successful. $next continues."
            keepTurn -> "$next potted a group ball and plays again."
            else -> "$next plays next."
        }
        return state.copy(
            currentPlayer = next, playerOneGroup = p1, playerTwoGroup = p2,
            remainingSolids = solids, remainingStripes = stripes,
            isBreak = false, ballInHand = foul, lastMessage = message
        )
    }
}