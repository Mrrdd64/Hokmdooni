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
    @Test fun incrementsOnlyWinningTeam() {
        val next = HokmMatchState().recordHand(HokmTeam.ORANGE)
        assertEquals(0, next.blueScore)
        assertEquals(1, next.orangeScore)
        assertEquals(1, next.handsPlayed)
    }
    @Test fun firstTeamToSevenWins() {
        var state = HokmMatchState()
        repeat(6) { state = state.recordHand(HokmTeam.BLUE) }
        assertNull(state.winner)
        state = state.recordHand(HokmTeam.BLUE)
        assertEquals(HokmTeam.BLUE, state.winner)
        assertTrue(state.isFinished)
        assertEquals(7, state.blueScore)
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
        repeat(3) { state = state.recordHand(HokmTeam.BLUE, HokmRules(targetScore = 3)) }
        assertEquals(HokmTeam.BLUE, state.winner)
    }
}
