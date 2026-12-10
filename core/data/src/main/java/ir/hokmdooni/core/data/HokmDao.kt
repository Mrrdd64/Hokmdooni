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
