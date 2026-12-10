package ir.hokmdooni.core.game

import org.junit.Assert.*
import org.junit.Test

class HokmMatchTest {
    @Test fun startsAtZero() {
        val state = HokmMatchState()
        assertEquals(0, state.blueScore)
        assertEquals(0, state.orangeScore)
        assertFalse(state.isFinished)
    }

    @Test fun singleWinAddsOnePoint() {
        val next = HokmMatchState().recordHand(HokmTeam.ORANGE, HokmHandType.SINGLE)
        assertEquals(0, next.blueScore)
        assertEquals(1, next.orangeScore)
        assertEquals(1, next.handsPlayed)
    }

    @Test fun kotAddsTwoPoints() {
        val next = HokmMatchState().recordHand(HokmTeam.BLUE, HokmHandType.KOT)
        assertEquals(2, next.blueScore)
    }

    @Test fun hakemKotAddsThreePoints() {
        val next = HokmMatchState().recordHand(HokmTeam.ORANGE, HokmHandType.HAKEM_KOT)
        assertEquals(3, next.orangeScore)
    }

    @Test fun firstTeamToSevenWinsBeforeOvertime() {
        var state = HokmMatchState()
        repeat(6) { state = state.recordHand(HokmTeam.BLUE) }
        assertNull(state.winner)
        state = state.recordHand(HokmTeam.BLUE)
        assertEquals(HokmTeam.BLUE, state.winner)
        assertEquals(7, state.blueScore)
    }

    @Test fun tiedSixSixActivatesEightPointOvertime() {
        var state = HokmMatchState()
        repeat(6) {
            state = state.recordHand(HokmTeam.BLUE)
            state = state.recordHand(HokmTeam.ORANGE)
        }
        assertNull(state.winner)
        assertTrue(state.overtimeEnabled)
        assertEquals(8, state.targetScore)
        state = state.recordHand(HokmTeam.ORANGE)
        assertEquals(HokmTeam.ORANGE, state.winner)
        assertEquals(7, state.orangeScore)
        assertFalse(state.isFinished)
    }

    @Test fun overtimeWinnerIsFirstToReachEight() {
        var state = HokmMatchState(blueScore = 6, orangeScore = 6, handsPlayed = 12, overtimeEnabled = true)
        state = state.recordHand(HokmTeam.BLUE, HokmHandType.KOT)
        assertEquals(8, state.blueScore)
        assertEquals(HokmTeam.BLUE, state.winner)
    }

    @Test fun cannotRecordHandAfterMatchEnds() {
        var state = HokmMatchState()
        repeat(7) { state = state.recordHand(HokmTeam.ORANGE) }
        try {
            state.recordHand(HokmTeam.BLUE)
            fail("Expected a finished match to reject another hand.")
        } catch (_: IllegalStateException) { }
    }

    @Test fun supportsCustomTarget() {
        var state = HokmMatchState()
        repeat(3) { state = state.recordHand(HokmTeam.BLUE, rules = HokmRules(targetScore = 3, overtimeScore = 4)) }
        assertEquals(HokmTeam.BLUE, state.winner)
    }
}
