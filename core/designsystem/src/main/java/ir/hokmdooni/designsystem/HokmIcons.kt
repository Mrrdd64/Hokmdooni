package ir.hokmdooni.designsystem

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.Dp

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

    /**
     * Optical correction for artwork whose paths occupy less of the shared 64x64 viewport.
     * The drawable artwork and its colors remain untouched; only its displayed bounds are balanced.
     */
    internal fun opticalScale(): Pair<Float, Float> = when (this) {
        Card -> 1.24f to 1.04f
        Hakem -> 1.34f to 0.96f
        Game -> 1.04f to 1.12f
        Teams, Coin -> 1.08f to 1.06f
        Kot -> 1.08f to 1.04f
        Crown, Trophy, Carrot -> 1.04f to 1.03f
        Home, Players, Update, More -> 1f to 1f
    }
}

@Composable
fun HokmIconImage(
    icon: HokmIcon,
    size: Dp,
    modifier: Modifier = Modifier,
    contentDescription: String? = null
) {
    val (scaleX, scaleY) = icon.opticalScale()
    Box(
        modifier = modifier.size(size),
        contentAlignment = Alignment.Center
    ) {
        Image(
            painter = painterResource(icon.resId()),
            contentDescription = contentDescription,
            modifier = Modifier
                .size(size)
                .graphicsLayer {
                    this.scaleX = scaleX
                    this.scaleY = scaleY
                }
        )
    }
}
