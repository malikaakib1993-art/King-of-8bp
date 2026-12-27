package com.example.eightballai.game

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Test

class EightBallRulesTest {
    @Test fun `legal pot assigns groups and keeps turn`() {
        val next = EightBallRules.resolve(MatchState(), ShotResult(1, setOf(1)))
        assertEquals(BallGroup.SOLIDS, next.playerOneGroup)
        assertEquals(BallGroup.STRIPES, next.playerTwoGroup)
        assertEquals(Player.ONE, next.currentPlayer)
    }

    @Test fun `scratch changes turn`() {
        val state = MatchState(playerOneGroup = BallGroup.SOLIDS, playerTwoGroup = BallGroup.STRIPES)
        val next = EightBallRules.resolve(state, ShotResult(1, setOf(1), cueBallPotted = true))
        assertEquals(Player.TWO, next.currentPlayer)
    }

    @Test fun `early eight ball loses`() {
        val state = MatchState(playerOneGroup = BallGroup.SOLIDS, playerTwoGroup = BallGroup.STRIPES, remainingSolids = 3)
        val next = EightBallRules.resolve(state, ShotResult(1, setOf(8)))
        assertEquals(MatchOutcome.PLAYER_TWO_WINS, next.outcome)
    }

    @Test fun `eight ball after own group cleared wins`() {
        val state = MatchState(playerOneGroup = BallGroup.SOLIDS, playerTwoGroup = BallGroup.STRIPES, remainingSolids = 0)
        val next = EightBallRules.resolve(state, ShotResult(8, setOf(8)))
        assertEquals(MatchOutcome.PLAYER_ONE_WINS, next.outcome)
    }
}