package ir.hokmdooni.core.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface PlayerDao {
    @Query("SELECT * FROM players ORDER BY createdAt DESC, id DESC")
    fun observePlayers(): Flow<List<PlayerEntity>>

    @Query("SELECT * FROM players WHERE id IN (:playerIds)")
    suspend fun getPlayersByIds(playerIds: List<Long>): List<PlayerEntity>

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertPlayer(player: PlayerEntity): Long

    @Query("DELETE FROM players WHERE id = :playerId")
    suspend fun deletePlayer(playerId: Long)
}

data class TeamListItem(val id: Long, val name: String, val memberNames: String)

@Dao
interface TeamDao {
    @Query("""
        SELECT teams.id AS id, teams.name AS name,
        COALESCE((SELECT group_concat(players.name, '، ')
          FROM team_members INNER JOIN players ON players.id = team_members.playerId
          WHERE team_members.teamId = teams.id ORDER BY team_members.seat), '') AS memberNames
        FROM teams ORDER BY teams.createdAt DESC, teams.id DESC
    """)
    fun observeTeamList(): Flow<List<TeamListItem>>

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertTeam(team: TeamEntity): Long

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun addMember(member: TeamMemberEntity)

    @Query("SELECT COUNT(*) FROM team_members WHERE playerId IN (:playerIds)")
    suspend fun countExistingMemberships(playerIds: List<Long>): Int

    @Query("DELETE FROM teams WHERE id = :teamId")
    suspend fun deleteTeam(teamId: Long)
}


@Dao
interface FinanceDao {
    @Query("SELECT settlementId, teamId, teamName, counterpartyTeamId, counterpartyName, amount, description, createdAt FROM finance_entries ORDER BY createdAt DESC, id DESC")
    fun observeEntries(): Flow<List<FinanceHistoryItem>>

    @Query("SELECT teamId, teamName, SUM(amount) AS balance FROM finance_entries GROUP BY teamId, teamName ORDER BY teamName")
    fun observeBalances(): Flow<List<TeamBalance>>

    @Query("SELECT COUNT(*) FROM finance_entries WHERE settlementId = :settlementId")
    suspend fun countSettlement(settlementId: String): Int

    @Query("SELECT * FROM finance_entries WHERE settlementId = :settlementId")
    suspend fun getSettlement(settlementId: String): List<FinanceEntryEntity>

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insert(entry: FinanceEntryEntity): Long

    @androidx.room.Update
    suspend fun update(entry: FinanceEntryEntity)

    @Query("DELETE FROM finance_entries WHERE settlementId = :settlementId")
    suspend fun deleteSettlement(settlementId: String)
}

@Dao
interface TrophyDao {
    @Query("SELECT * FROM trophy_awards ORDER BY createdAt DESC, id DESC")
    fun observeAwards(): Flow<List<TrophyAwardEntity>>

    @Query("SELECT COUNT(*) FROM trophy_awards WHERE matchId = :matchId AND teamId = :teamId AND type = :type")
    suspend fun countMatchAward(matchId: String, teamId: Long, type: String): Int

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insert(award: TrophyAwardEntity): Long

    @androidx.room.Update
    suspend fun update(award: TrophyAwardEntity)

    @Query("DELETE FROM trophy_awards WHERE id = :id")
    suspend fun delete(id: Long)
}
