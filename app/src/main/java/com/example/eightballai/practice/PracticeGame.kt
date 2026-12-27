package com.example.eightballai.practice

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import com.example.eightballai.game.EightBallRules
import com.example.eightballai.game.MatchState
import com.example.eightballai.game.MatchOutcome
import com.example.eightballai.game.ShotResult

class PracticeGame : ViewModel() {
    var balls by mutableStateOf(PoolTable.rack()); private set
    var angle by mutableStateOf(0.0); private set
    var power by mutableStateOf(0.65); private set
    var moving by mutableStateOf(false); private set
    var message by mutableStateOf("Player 1 breaks. Drag to aim, then shoot."); private set
    var prediction by mutableStateOf(predict(balls, angle, power)); private set
    var match by mutableStateOf(MatchState()); private set
    var mode by mutableStateOf(Mode.AIM)
    var difficulty by mutableStateOf(Difficulty.MEDIUM)
    var showPaths by mutableStateOf(true)
    private var shot: Simulation? = null
    enum class Mode(val label: String) { AIM("Aim Guide"), BOT("Practice Bot"), PRESETS("Shot Types") }

    fun aim(degrees: Double) = whenStill { angle = normalise(degrees); refresh() }
    fun aimAt(x: Double, y: Double) {
        val cue = balls.firstOrNull { it.id == CUE_ID } ?: return
        if (x != cue.x || y != cue.y) aim(degrees(x - cue.x, y - cue.y))
    }
    fun changePower(value: Double) = whenStill { power = value.coerceIn(MIN_POWER, 1.0); refresh() }

    fun moveCue(x: Double, y: Double) = whenStill {
        if (!match.ballInHand) return@whenStill
        val r = PoolTable.BALL_RADIUS
        val cx = x.coerceIn(r, PoolTable.WIDTH - r)
        val cy = y.coerceIn(r, PoolTable.HEIGHT - r)
        val others = balls.filter { it.id != CUE_ID }
        if (PoolTable.isFree(cx, cy, others)) {
            balls = listOf(PoolBall(CUE_ID, cx, cy)) + others
            match = match.copy(ballInHand = false, lastMessage = "Cue ball placed. " + match.currentPlayer + " to shoot.")
            message = match.lastMessage
            refresh()
        }
    }

    /** Test/drill helper: load a deterministic table layout and shot settings. */
    internal fun applyLayout(layout: List<PoolBall>, shotAngle: Double, shotPower: Double) = whenStill {
        shot = null
        moving = false
        balls = layout.toList()
        angle = normalise(shotAngle)
        power = shotPower.coerceIn(MIN_POWER, 1.0)
        match = MatchState()
        message = "Custom practice layout."
        refresh()
    }

    fun reset() {
        shot = null; moving = false; balls = PoolTable.rack(); match = MatchState()
        angle = 0.0; message = match.lastMessage; refresh()
    }

    fun usePreset(preset: ShotPreset) = whenStill {
        val solved = preset.solve() ?: return@whenStill
        balls = preset.balls; angle = normalise(solved); power = preset.power
        message = preset.label + " drill setup. Not a scored match."
        refresh()
    }

    fun letBotAim() = whenStill {
        val own = match.groupOf(match.currentPlayer)
        val cue = balls.firstOrNull { it.id == CUE_ID } ?: return@whenStill
        val legal = balls.filter { b ->
            b.id != CUE_ID && when {
                b.id == EIGHT_ID -> own != null && match.remaining(own) == 0
                own == null -> b.id != EIGHT_ID
                own.name == "SOLIDS" -> b.id in 1..7
                else -> b.id in 9..15
            }
        }
        val planned = PracticeBot.chooseShot(listOf(cue) + legal, difficulty)
        if (planned == null) message = "No legal target. Reset the rack."
        else { angle = planned.angle; power = planned.power; refresh(); message = "Practice bot selected a shot. Press Shoot." }
    }

    fun shoot() = whenStill {
        if (match.outcome != MatchOutcome.IN_PROGRESS || match.ballInHand) return@whenStill
        shot = Simulation(balls, angle, power); message = "Balls are rolling..."; moving = true
    }

    fun advance(seconds: Double) {
        val current = shot ?: return
        current.advance(seconds); balls = current.balls()
        if (!current.isMoving) finish(current)
    }

    private fun finish(done: Simulation) {
        shot = null; moving = false
        val result = ShotResult(done.firstHit, done.potted.toSet(), CUE_ID in done.potted, done.totalRailHits)
        match = EightBallRules.resolve(match, result)
        val survivors = done.balls().filter { it.id != CUE_ID }
        balls = if (CUE_ID in done.potted) listOf(freeCueSpot(survivors)) + survivors else done.balls()
        message = when {
            CUE_ID in done.potted && EIGHT_ID in done.potted ->
                "Scratch on the 8-ball. In a real game that is a loss."
            CUE_ID in done.potted ->
                "Scratch. " + match.lastMessage
            match.outcome == MatchOutcome.PLAYER_ONE_WINS ->
                "PLAYER 1 WINS! " + match.lastMessage
            match.outcome == MatchOutcome.PLAYER_TWO_WINS ->
                "PLAYER 2 WINS! " + match.lastMessage
            else ->
                match.lastMessage + if (done.potted.isNotEmpty()) "\nPotted: " + done.potted.joinToString() else ""
        }
        refresh()
    }

    private fun freeCueSpot(others: List<PoolBall>): PoolBall {
        val spot = PoolTable.cueSpot
        for (step in 0..40) for (i in 0..31) {
            val radius = step * 0.015
            val a = Math.toRadians(i * 11.25)
            val x = (spot.x + kotlin.math.cos(a) * radius).coerceIn(PoolTable.BALL_RADIUS, PoolTable.WIDTH - PoolTable.BALL_RADIUS)
            val y = (spot.y + kotlin.math.sin(a) * radius).coerceIn(PoolTable.BALL_RADIUS, PoolTable.HEIGHT - PoolTable.BALL_RADIUS)
            if (PoolTable.isFree(x, y, others)) return PoolBall(CUE_ID, x, y)
        }
        return PoolBall(CUE_ID, spot.x, spot.y)
    }

    private fun refresh() { prediction = predict(balls, angle, power) }
    private inline fun whenStill(block: () -> Unit) { if (!moving) block() }
    companion object { const val MIN_POWER = 0.05 }
}
