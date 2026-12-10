package ir.hokmdooni.core.game

enum class HokmTeam { BLUE, ORANGE }

data class HokmMatchState(
    val blueScore: Int = 0,
    val orangeScore: Int = 0,
    val handsPlayed: Int = 0,
    val winner: HokmTeam? = null
) {
    init {
        require(blueScore >= 0) { "Blue score cannot be negative." }
        require(orangeScore >= 0) { "Orange score cannot be negative." }
        require(handsPlayed >= blueScore + orangeScore) {
            "Hands played cannot be lower than the combined score."
        }
    }
    val isFinished: Boolean get() = winner != null
}

data class HokmRules(val targetScore: Int = 7) {
    init { require(targetScore > 0) { "Target score must be greater than zero." } }
}

/** Awards one point to the winning team for a completed hand. */
fun HokmMatchState.recordHand(
    winningTeam: HokmTeam,
    rules: HokmRules = HokmRules()
): HokmMatchState {
    check(!isFinished) { "This match has already finished." }
    val nextBlue = blueScore + if (winningTeam == HokmTeam.BLUE) 1 else 0
    val nextOrange = orangeScore + if (winningTeam == HokmTeam.ORANGE) 1 else 0
    return copy(
        blueScore = nextBlue,
        orangeScore = nextOrange,
        handsPlayed = handsPlayed + 1,
        winner = when {
            nextBlue >= rules.targetScore -> HokmTeam.BLUE
            nextOrange >= rules.targetScore -> HokmTeam.ORANGE
            else -> null
        }
    )
}
