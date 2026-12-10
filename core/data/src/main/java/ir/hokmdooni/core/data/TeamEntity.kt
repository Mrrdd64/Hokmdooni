package ir.hokmdooni.core.data

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(tableName = "teams")
data class TeamEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val createdAt: Long = System.currentTimeMillis(),
    @ColumnInfo(defaultValue = "0") val kotWins: Int = 0,
    @ColumnInfo(defaultValue = "0") val hakimKotWins: Int = 0,
    @ColumnInfo(defaultValue = "0") val carrotWins: Int = 0,
    @ColumnInfo(defaultValue = "0") val handsWon: Int = 0,
    @ColumnInfo(defaultValue = "0") val gamesWon: Int = 0
)

@Entity(
    tableName = "team_members",
    primaryKeys = ["teamId", "playerId"],
    indices = [Index("playerId")],
    foreignKeys = [
        ForeignKey(
            entity = TeamEntity::class,
            parentColumns = ["id"],
            childColumns = ["teamId"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = PlayerEntity::class,
            parentColumns = ["id"],
            childColumns = ["playerId"],
            onDelete = ForeignKey.CASCADE
        )
    ]
)
data class TeamMemberEntity(
    val teamId: Long,
    val playerId: Long,
    val seat: Int
)
