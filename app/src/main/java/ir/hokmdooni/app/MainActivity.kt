package ir.hokmdooni.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import ir.hokmdooni.core.data.HokmDatabase
import ir.hokmdooni.core.data.PlayerRepository
import ir.hokmdooni.core.data.TeamRepository
import ir.hokmdooni.designsystem.HokmdooniTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val database = HokmDatabase.getInstance(applicationContext)
        val playerRepository = PlayerRepository(database.playerDao())
        val teamRepository = TeamRepository(database)
        val financeRepository = ir.hokmdooni.core.data.FinanceRepository(database)
        val trophyRepository = ir.hokmdooni.core.data.TrophyRepository(database.trophyDao())
        setContent {
            HokmdooniTheme {
                HokmdooniApp(playerRepository, teamRepository, financeRepository, trophyRepository)
            }
        }
    }
}
