package ir.hokmdooni.core.data

import androidx.room.withTransaction
import kotlinx.coroutines.flow.Flow

data class TeamBalance(val teamId: Long, val teamName: String, val balance: Long)
data class FinanceHistoryItem(
    val settlementId: String, val teamId: Long, val teamName: String,
    val counterpartyTeamId: Long, val counterpartyName: String,
    val amount: Long, val description: String, val createdAt: Long
)

class FinanceRepository(private val database: HokmDatabase) {
    private val dao = database.financeDao()
    val entries: Flow<List<FinanceHistoryItem>> = dao.observeEntries()
    val balances: Flow<List<TeamBalance>> = dao.observeBalances()

    suspend fun settleMatch(
        settlementId: String, winnerId: Long, winnerName: String,
        loserId: Long, loserName: String, amount: Long
    ) {
        require(winnerId != loserId) { "تیم‌های بازی باید متفاوت باشند." }
        require(amount > 0) { "مبلغ بازی باید بیشتر از صفر باشد." }
        database.withTransaction {
            if (dao.countSettlement(settlementId) > 0) return@withTransaction
            dao.insert(FinanceEntryEntity(
                settlementId = settlementId, teamId = winnerId, teamName = winnerName,
                counterpartyTeamId = loserId, counterpartyName = loserName,
                amount = amount, description = "برد بازی"
            ))
            dao.insert(FinanceEntryEntity(
                settlementId = settlementId, teamId = loserId, teamName = loserName,
                counterpartyTeamId = winnerId, counterpartyName = winnerName,
                amount = -amount, description = "باخت بازی"
            ))
        }
    }

    suspend fun editSettlement(settlementId: String, amount: Long) {
        require(amount > 0) { "مبلغ باید بیشتر از صفر باشد." }
        database.withTransaction {
            val rows = dao.getSettlement(settlementId)
            require(rows.size == 2) { "تسویه کامل پیدا نشد." }
            rows.forEach { row ->
                dao.update(row.copy(amount = if (row.amount > 0) amount else -amount))
            }
        }
    }

    suspend fun deleteSettlement(settlementId: String) {
        database.withTransaction { dao.deleteSettlement(settlementId) }
    }
}

class TrophyRepository(private val database: HokmDatabase) {
    private val dao = database.trophyDao()
    private val teams = database.teamDao()
    val awards: Flow<List<TrophyAwardEntity>> = dao.observeAwards()

    suspend fun award(
        matchId: String, teamId: Long, teamName: String, type: String,
        opponentId: Long, opponentName: String
    ) {
        database.withTransaction {
            if (dao.countMatchAward(matchId, teamId, type) == 0) {
                dao.insert(TrophyAwardEntity(
                    matchId = matchId, teamId = teamId, teamName = teamName, type = type,
                    opponentTeamId = opponentId, opponentName = opponentName
                ))
                teams.incrementTrophy(teamId, type)
            }
        }
    }

    suspend fun edit(award: TrophyAwardEntity) {
        database.withTransaction {
            val old = dao.getAward(award.id) ?: return@withTransaction
            if (old.teamId != award.teamId || old.type != award.type) {
                teams.adjustTrophy(old.teamId, old.type, -1)
                teams.adjustTrophy(award.teamId, award.type, 1)
            }
            dao.update(award)
        }
    }

    suspend fun delete(id: Long) {
        database.withTransaction {
            dao.getAward(id)?.let { teams.adjustTrophy(it.teamId, it.type, -1) }
            dao.delete(id)
        }
    }
}
