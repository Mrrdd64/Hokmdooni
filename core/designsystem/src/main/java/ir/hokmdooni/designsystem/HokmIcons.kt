package ir.hokmdooni.designsystem

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * ست آیکن‌های آرکیدی حکم‌دونی.
 * هر مقدار به یک VectorDrawable در همین ماژول نگاشت می‌شود.
 */
enum class HokmIcon {
    Home, Game, Players, Teams, Trophy, Coin, Crown, Card, Kot, Hakem, Carrot, Update, More;

    internal fun resId(): Int = when (this) {
        Home -> R.drawable.ic_hokm_home
        Game -> R.drawable.ic_hokm_game
        Players -> R.drawable.ic_hokm_players
        Teams -> R.drawable.ic_hokm_teams
        Trophy -> R.drawable.ic_hokm_trophy
        Coin -> R.drawable.ic_hokm_coin
        Crown -> R.drawable.ic_hokm_crown
        Card -> R.drawable.ic_hokm_card
        Kot -> R.drawable.ic_hokm_kot
        Hakem -> R.drawable.ic_hokm_hakem
        Carrot -> R.drawable.ic_hokm_carrot
        Update -> R.drawable.ic_hokm_update
        More -> R.drawable.ic_hokm_more
    }
}

@Composable
fun HokmIconImage(
    icon: HokmIcon,
    size: Dp,
    modifier: Modifier = Modifier,
    contentDescription: String? = null
) {
    Image(
        painter = painterResource(icon.resId()),
        contentDescription = contentDescription,
        modifier = modifier.size(size)
    )
}
