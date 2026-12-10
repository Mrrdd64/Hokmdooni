package ir.hokmdooni.core.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [PlayerEntity::class, TeamEntity::class, TeamMemberEntity::class, FinanceEntryEntity::class, TrophyAwardEntity::class],
    version = 3,
    exportSchema = true
)
abstract class HokmDatabase : RoomDatabase() {
    abstract fun playerDao(): PlayerDao
    abstract fun teamDao(): TeamDao
    abstract fun financeDao(): FinanceDao
    abstract fun trophyDao(): TrophyDao

    companion object {
        private val MIGRATION_1_2 = object : androidx.room.migration.Migration(1, 2) {
            override fun migrate(db: androidx.sqlite.db.SupportSQLiteDatabase) {
                db.execSQL("""CREATE TABLE IF NOT EXISTS finance_entries (
                    id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                    settlementId TEXT NOT NULL, teamId INTEGER NOT NULL, teamName TEXT NOT NULL,
                    counterpartyTeamId INTEGER NOT NULL, counterpartyName TEXT NOT NULL,
                    amount INTEGER NOT NULL, description TEXT NOT NULL, createdAt INTEGER NOT NULL
                )""")
                db.execSQL("CREATE INDEX IF NOT EXISTS index_finance_entries_settlementId ON finance_entries(settlementId)")
                db.execSQL("CREATE INDEX IF NOT EXISTS index_finance_entries_teamId ON finance_entries(teamId)")
                db.execSQL("""CREATE TABLE IF NOT EXISTS trophy_awards (
                    id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                    matchId TEXT NOT NULL, teamId INTEGER NOT NULL, teamName TEXT NOT NULL,
                    type TEXT NOT NULL, opponentTeamId INTEGER NOT NULL, opponentName TEXT NOT NULL,
                    createdAt INTEGER NOT NULL
                )""")
                db.execSQL("CREATE INDEX IF NOT EXISTS index_trophy_awards_matchId ON trophy_awards(matchId)")
                db.execSQL("CREATE INDEX IF NOT EXISTS index_trophy_awards_teamId ON trophy_awards(teamId)")
            }
        }
        private val MIGRATION_2_3 = object : androidx.room.migration.Migration(2, 3) {
            override fun migrate(db: androidx.sqlite.db.SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE teams ADD COLUMN kotWins INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE teams ADD COLUMN hakimKotWins INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE teams ADD COLUMN carrotWins INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE teams ADD COLUMN handsWon INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE teams ADD COLUMN gamesWon INTEGER NOT NULL DEFAULT 0")
                db.execSQL("UPDATE teams SET kotWins = (SELECT COUNT(*) FROM trophy_awards WHERE trophy_awards.teamId = teams.id AND type = 'KOT')")
                db.execSQL("UPDATE teams SET hakimKotWins = (SELECT COUNT(*) FROM trophy_awards WHERE trophy_awards.teamId = teams.id AND type = 'HAKEM_KOT')")
                db.execSQL("UPDATE teams SET carrotWins = (SELECT COUNT(*) FROM trophy_awards WHERE trophy_awards.teamId = teams.id AND type = 'CARROT')")
            }
        }
        @Volatile private var instance: HokmDatabase? = null

        fun getInstance(context: Context): HokmDatabase =
            instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    HokmDatabase::class.java,
                    "hokmdooni.db"
                ).addMigrations(MIGRATION_1_2, MIGRATION_2_3).build().also { instance = it }
            }
    }
}
