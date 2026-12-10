package ir.hokmdooni.core.game

enum class HokmTeam { BLUE, ORANGE }

enum class HokmHandType(val points: Int, val title: String) {
    SINGLE(1, "تک"),
    KOT(2, "کُت"),
    HAKEM_KOT(3, "حاکم‌کُتی")
}

data class HokmMatchState(
    val blueScore: Int = 0,
    val orangeScore: Int = 0,
    val handsPlayed: Int = 0,
    val winner: HokmTeam? = null,
    val overtimeEnabled: Boolean = false
) {
    init {
        require(blueScore >= 0) { "Blue score cannot be negative." }
        require(orangeScore >= 0) { "Orange score cannot be negative." }
        require(handsPlayed >= 0) { "Hands played cannot be negative." }
    }

    val isFinished: Boolean get() = winner != null
    val targetScore: Int get() = if (overtimeEnabled) 8 else 7
}

data class HokmRules(val targetScore: Int = 7, val overtimeScore: Int = 8) {
    init {
        require(targetScore > 0) { "Target score must be greater than zero." }
        require(overtimeScore > targetScore) { "Overtime score must be greater than target score." }
    }
}

/** Adds the selected hand value to the winning team and activates 8-point overtime at 6-6. */
fun HokmMatchState.recordHand(
    winningTeam: HokmTeam,
    handType: HokmHandType = HokmHandType.SINGLE,
    rules: HokmRules = HokmRules()
): HokmMatchState {
    check(!isFinished) { "This match has already finished." }

    val nextBlue = blueScore + if (winningTeam == HokmTeam.BLUE) handType.points else 0
    val nextOrange = orangeScore + if (winningTeam == HokmTeam.ORANGE) handType.points else 0
    val nextOvertime = overtimeEnabled || (nextBlue == 6 && nextOrange == 6)
    val target = if (nextOvertime) rules.overtimeScore else rules.targetScore

    return copy(
        blueScore = nextBlue,
        orangeScore = nextOrange,
        handsPlayed = handsPlayed + 1,
        overtimeEnabled = nextOvertime,
        winner = when {
            nextBlue >= target -> HokmTeam.BLUE
            nextOrange >= target -> HokmTeam.ORANGE
            else -> null
        }
    )
}
