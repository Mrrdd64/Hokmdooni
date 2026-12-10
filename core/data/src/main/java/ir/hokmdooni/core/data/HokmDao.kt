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

data class TeamListItem(val id: Long, val name: String, val memberNames: String, val kotWins: Int, val hakimKotWins: Int, val carrotWins: Int, val handsWon: Int, val gamesWon: Int)

@Dao
interface TeamDao {
    @Query("""
        SELECT teams.id AS id, teams.name AS name, teams.kotWins AS kotWins, teams.hakimKotWins AS hakimKotWins, teams.carrotWins AS carrotWins, teams.handsWon AS handsWon, teams.gamesWon AS gamesWon,
        COALESCE((SELECT group_concat(players.name, '، ')
          FROM team_members INNER JOIN players ON players.id = team_members.playerId
          WHERE team_members.teamId = teams.id ORDER BY team_members.seat), '') AS memberNames
        FROM teams ORDER BY teams.createdAt DESC, teams.id DESC
    """)
    fun observeTeamList(): Flow<List<TeamListItem>>

    @Query("SELECT * FROM teams WHERE id = :teamId")
    suspend fun getTeam(teamId: Long): TeamEntity?

    @androidx.room.Update
    suspend fun updateTeam(team: TeamEntity)

    @Query("""
        UPDATE teams SET
          kotWins = kotWins + CASE WHEN :type = 'KOT' THEN 1 ELSE 0 END,
          hakimKotWins = hakimKotWins + CASE WHEN :type = 'HAKEM_KOT' THEN 1 ELSE 0 END,
          carrotWins = carrotWins + CASE WHEN :type = 'CARROT' THEN 1 ELSE 0 END
        WHERE id = :teamId
    """)
    suspend fun incrementTrophy(teamId: Long, type: String)

    @Query("UPDATE teams SET handsWon = handsWon + 1 WHERE id = :teamId")
    suspend fun incrementHandWin(teamId: Long)

    @Query("UPDATE teams SET gamesWon = gamesWon + 1 WHERE id = :teamId")
    suspend fun incrementGameWin(teamId: Long)

    @Query("""
        UPDATE teams SET
          kotWins = MAX(0, kotWins + CASE WHEN :type = 'KOT' THEN :delta ELSE 0 END),
          hakimKotWins = MAX(0, hakimKotWins + CASE WHEN :type = 'HAKEM_KOT' THEN :delta ELSE 0 END),
          carrotWins = MAX(0, carrotWins + CASE WHEN :type = 'CARROT' THEN :delta ELSE 0 END)
        WHERE id = :teamId
    """)
    suspend fun adjustTrophy(teamId: Long, type: String, delta: Int)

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

    @Query("SELECT * FROM trophy_awards WHERE id = :id")
    suspend fun getAward(id: Long): TrophyAwardEntity?

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insert(award: TrophyAwardEntity): Long

    @androidx.room.Update
    suspend fun update(award: TrophyAwardEntity)

    @Query("DELETE FROM trophy_awards WHERE id = :id")
    suspend fun delete(id: Long)
}
