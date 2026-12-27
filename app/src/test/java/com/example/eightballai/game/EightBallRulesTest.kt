package com.example.eightballai.game

import org.junit.Assert.assertEquals
import org.junit.Test

class EightBallRulesTest {
    @Test fun legalPotAssignsGroupsAndKeepsTurn() {
        val next = EightBallRules.resolve(MatchState(isBreak = false), ShotResult(1, setOf(1)))
        assertEquals(BallGroup.SOLIDS, next.playerOneGroup)
        assertEquals(BallGroup.STRIPES, next.playerTwoGroup)
        assertEquals(Player.ONE, next.currentPlayer)
    }

    @Test fun scratchChangesTurnAndAwardsBallInHand() {
        val state = MatchState(playerOneGroup = BallGroup.SOLIDS, playerTwoGroup = BallGroup.STRIPES, isBreak = false)
        val next = EightBallRules.resolve(state, ShotResult(1, setOf(1), cueBallPotted = true))
        assertEquals(Player.TWO, next.currentPlayer)
        assertEquals(true, next.ballInHand)
    }

    @Test fun earlyEightBallLoses() {
        val state = MatchState(playerOneGroup = BallGroup.SOLIDS, playerTwoGroup = BallGroup.STRIPES, remainingSolids = 3, isBreak = false)
        val next = EightBallRules.resolve(state, ShotResult(1, setOf(8)))
        assertEquals(MatchOutcome.PLAYER_TWO_WINS, next.outcome)
    }

    @Test fun eightBallAfterOwnGroupClearedWins() {
        val state = MatchState(playerOneGroup = BallGroup.SOLIDS, playerTwoGroup = BallGroup.STRIPES, remainingSolids = 0, isBreak = false)
        val next = EightBallRules.resolve(state, ShotResult(8, setOf(8)))
        assertEquals(MatchOutcome.PLAYER_ONE_WINS, next.outcome)
    }

    @Test fun breakWithFourRailsIsLegalAndEndsBreak() {
        val next = EightBallRules.resolve(MatchState(), ShotResult(1, emptySet(), railHits = 4))
        assertEquals(false, next.isBreak)
        assertEquals(false, next.ballInHand)
    }

    @Test fun breakWithNoPotAndTooFewRailsIsFoul() {
        val next = EightBallRules.resolve(MatchState(), ShotResult(1, emptySet(), railHits = 2))
        assertEquals(true, next.ballInHand)
        assertEquals(Player.TWO, next.currentPlayer)
    }

    @Test fun mixedOpenTablePotDoesNotAssignGroup() {
        val next = EightBallRules.resolve(MatchState(isBreak = false), ShotResult(1, setOf(1, 9)))
        assertEquals(null, next.playerOneGroup)
        assertEquals(null, next.playerTwoGroup)
    }
}
