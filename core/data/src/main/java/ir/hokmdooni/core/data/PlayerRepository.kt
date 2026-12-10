package ir.hokmdooni.core.data

import kotlinx.coroutines.flow.Flow

class PlayerRepository(private val dao: PlayerDao) {
    val players: Flow<List<PlayerEntity>> = dao.observePlayers()

    suspend fun addPlayer(rawName: String): Long {
        val name = rawName.trim()
        require(name.isNotEmpty()) { "نام بازیکن نمی‌تواند خالی باشد." }
        require(name.length <= 40) { "نام بازیکن نباید بیشتر از ۴۰ نویسه باشد." }
        return dao.insertPlayer(PlayerEntity(name = name))
    }

    suspend fun removePlayer(playerId: Long) {
        dao.deletePlayer(playerId)
    }
}
