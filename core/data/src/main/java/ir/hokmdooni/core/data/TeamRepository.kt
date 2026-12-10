package ir.hokmdooni.core.data

import androidx.room.withTransaction
import kotlinx.coroutines.flow.Flow

class TeamRepository(private val database: HokmDatabase) {
    private val teamDao = database.teamDao()
    private val playerDao = database.playerDao()
    val teams: Flow<List<TeamListItem>> = teamDao.observeTeamList()

    suspend fun createTeam(rawName: String, firstPlayerId: Long, secondPlayerId: Long): Long {
        val name = rawName.trim()
        require(name.isNotEmpty()) { "نام تیم را وارد کن." }
        require(name.length <= 40) { "نام تیم نباید بیشتر از ۴۰ نویسه باشد." }
        require(firstPlayerId != secondPlayerId) { "دو عضو تیم باید متفاوت باشند." }
        return database.withTransaction {
            val ids = listOf(firstPlayerId, secondPlayerId)
            require(playerDao.getPlayersByIds(ids).size == 2) { "یکی از بازیکنان انتخاب‌شده وجود ندارد." }
            require(teamDao.countExistingMemberships(ids) == 0) { "هر بازیکن فقط می‌تواند عضو یک تیم باشد." }
            val teamId = teamDao.insertTeam(TeamEntity(name = name))
            teamDao.addMember(TeamMemberEntity(teamId, firstPlayerId, 1))
            teamDao.addMember(TeamMemberEntity(teamId, secondPlayerId, 2))
            teamId
        }
    }

    suspend fun updateTeamStats(teamId: Long, name: String, kot: Int, hakimKot: Int, carrot: Int, hands: Int, games: Int) {
        val cleanName = name.trim()
        require(cleanName.isNotEmpty()) { "نام تیم را وارد کن." }
        require(cleanName.length <= 40) { "نام تیم نباید بیشتر از ۴۰ نویسه باشد." }
        require(listOf(kot, hakimKot, carrot, hands, games).all { it >= 0 }) { "آمار نمی‌تواند منفی باشد." }
        val current = teamDao.getTeam(teamId) ?: error("تیم پیدا نشد.")
        teamDao.updateTeam(current.copy(name = cleanName, kotWins = kot, hakimKotWins = hakimKot,
            carrotWins = carrot, handsWon = hands, gamesWon = games))
    }

    suspend fun recordHandWon(teamId: Long) = teamDao.incrementHandWin(teamId)
    suspend fun recordGameWon(teamId: Long) = teamDao.incrementGameWin(teamId)
    suspend fun deleteTeam(teamId: Long) = teamDao.deleteTeam(teamId)
}
