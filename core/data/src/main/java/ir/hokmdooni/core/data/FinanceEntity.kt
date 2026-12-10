package ir.hokmdooni.core.data

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(tableName = "finance_entries", indices = [Index("settlementId"), Index("teamId")])
data class FinanceEntryEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val settlementId: String,
    val teamId: Long,
    val teamName: String,
    val counterpartyTeamId: Long,
    val counterpartyName: String,
    /** Positive means this team is owed money; negative means it owes money. */
    val amount: Long,
    val description: String,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "trophy_awards", indices = [Index("matchId"), Index("teamId")])
data class TrophyAwardEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val matchId: String,
    val teamId: Long,
    val teamName: String,
    /** KOT, HAKEM_KOT, or CARROT */
    val type: String,
    val opponentTeamId: Long,
    val opponentName: String,
    val createdAt: Long = System.currentTimeMillis()
)
