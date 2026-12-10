package ir.hokmdooni.core.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [PlayerEntity::class, TeamEntity::class, TeamMemberEntity::class],
    version = 1,
    exportSchema = true
)
abstract class HokmDatabase : RoomDatabase() {
    abstract fun playerDao(): PlayerDao
    abstract fun teamDao(): TeamDao

    companion object {
        @Volatile private var instance: HokmDatabase? = null

        fun getInstance(context: Context): HokmDatabase =
            instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    HokmDatabase::class.java,
                    "hokmdooni.db"
                ).build().also { instance = it }
            }
    }
}
