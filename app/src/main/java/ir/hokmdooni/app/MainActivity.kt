package ir.hokmdooni.app

import android.app.AlertDialog
import android.os.Bundle
import android.graphics.Typeface
import android.graphics.BitmapFactory
import android.graphics.drawable.BitmapDrawable
import android.graphics.drawable.Drawable
import android.graphics.drawable.GradientDrawable
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.*
import android.text.Editable
import android.text.TextWatcher
import androidx.activity.ComponentActivity
import androidx.lifecycle.lifecycleScope
import ir.hokmdooni.app.databinding.ActivityMainBinding
import ir.hokmdooni.core.data.*
import ir.hokmdooni.core.game.*
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import java.text.NumberFormat
import java.util.Locale
import java.util.UUID

class MainActivity : ComponentActivity() {
    private lateinit var binding: ActivityMainBinding
    private lateinit var playersRepo: PlayerRepository
    private lateinit var teamsRepo: TeamRepository
    private lateinit var financeRepo: FinanceRepository
    private lateinit var trophyRepo: TrophyRepository
    private lateinit var releaseUpdater: NativeReleaseUpdater
    private var players: List<PlayerEntity> = emptyList()
    private var teams: List<TeamListItem> = emptyList()
    private var balances: List<TeamBalance> = emptyList()
    private var entries: List<FinanceHistoryItem> = emptyList()
    private var awards: List<TrophyAwardEntity> = emptyList()
    private var tab = Tab.HOME
    private var match = HokmMatchState()
    private var matchId = UUID.randomUUID().toString()
    private var matchAmount = "0"
    private var selectedBlue: Long? = null
    private var selectedOrange: Long? = null
    private val money = NumberFormat.getNumberInstance(Locale("fa", "IR"))

    private enum class Tab(val title: String, val icon: String) {
        HOME("خانه", "⌂"), GAME("بازی", "★"), PLAYERS("بازیکنان", "♟"),
        TEAMS("تیم‌ها", "♛"), FINANCE("حساب‌وکتاب", "◈"), TROPHIES("افتخارات", "🏆"),
        UPDATE("بروزرسانی", "↻")
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)
        val db = HokmDatabase.getInstance(applicationContext)
        playersRepo = PlayerRepository(db.playerDao())
        teamsRepo = TeamRepository(db)
        financeRepo = FinanceRepository(db)
        trophyRepo = TrophyRepository(db)
        releaseUpdater = NativeReleaseUpdater(this)
        buildNavigation()
        observeData()
        render()
    }

    private fun observeData() {
        lifecycleScope.launch { playersRepo.players.collectLatest { players = it; render() } }
        lifecycleScope.launch { teamsRepo.teams.collectLatest { teams = it; render() } }
        lifecycleScope.launch { financeRepo.balances.collectLatest { balances = it; if (tab == Tab.FINANCE) render() } }
        lifecycleScope.launch { financeRepo.entries.collectLatest { entries = it; if (tab == Tab.FINANCE) render() } }
        lifecycleScope.launch { trophyRepo.awards.collectLatest { awards = it; if (tab == Tab.TROPHIES) render() } }
    }

    private fun buildNavigation() {
        binding.navigationBar.removeAllViews()
        Tab.entries.forEach { item ->
            val button = LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL
                gravity = Gravity.CENTER
                setPadding(dp(10), dp(5), dp(10), dp(5))
                background = candyDrawable(
                    "navigation/candy-navigation-kit/png/${if (item == tab) "tab-active" else "tab-inactive"}@2x.png"
                )
                val iconName = when (item) {
                    Tab.HOME -> "home"
                    Tab.GAME -> "star"
                    Tab.PLAYERS -> "user"
                    Tab.TEAMS -> "shield"
                    Tab.FINANCE -> "coin"
                    Tab.TROPHIES -> "trophy"
                    Tab.UPDATE -> "refresh"
                }
                val icon = ImageView(this@MainActivity).apply {
                    setImageDrawable(candyDrawable("icons/candy-menu-icons-32/png/icon-$iconName@2x.png"))
                    scaleType = ImageView.ScaleType.FIT_CENTER
                }
                addView(icon, LinearLayout.LayoutParams(dp(23), dp(23)))
                val label = TextView(this@MainActivity).apply {
                    text = item.title
                    textSize = 10f
                    gravity = Gravity.CENTER
                    setTextColor(if (item == tab) 0xFFFFFFFF.toInt() else 0xFF68447D.toInt())
                }
                addView(label, LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT))
                setOnClickListener { tab = item; buildNavigation(); render() }
            }
            CandyMotion.bindPressFeedback(button)
            binding.navigationBar.addView(button, LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, dp(58)))
        }
    }

    private fun render() {
        if (!::binding.isInitialized) return
        binding.titleText.text = when (tab) {
            Tab.HOME -> "حکم‌دونی · دورهمی، رقابت، قهرمانی!"
            Tab.GAME -> "ثبت نتیجه بازی"
            else -> tab.title
        }
        val root = binding.contentContainer
        root.removeAllViews()
        when (tab) {
            Tab.HOME -> homeScreen(root)
            Tab.GAME -> gameScreen(root)
            Tab.PLAYERS -> playersScreen(root)
            Tab.TEAMS -> teamsScreen(root)
            Tab.FINANCE -> financeScreen(root)
            Tab.TROPHIES -> trophiesScreen(root)
            Tab.UPDATE -> updateScreen(root)
        }
    }

    private fun homeScreen(root: LinearLayout) {
        panel(root, "سلام قهرمان! ✨", "چهار بازیکن، دو تیم، یک رقابت شیرین.")
        val hero = TextView(this).apply {
            text = "🏆\nحکم‌دونی\n\nهر دست یک خاطره؛ هر بازی یک قهرمان!"
            gravity = Gravity.CENTER
            textSize = 23f
            setTextColor(0xFFFFFFFF.toInt())
            setPadding(dp(20), dp(28), dp(20), dp(28))
            setBackgroundColor(0xFF7951CF.toInt())
        }
        root.addView(hero, matchWidth())
        CandyMotion.pop(hero)
        action(root, "شروع بازی جدید  ✨", 0xFFFFB33E.toInt()) {
            match = HokmMatchState(); matchId = UUID.randomUUID().toString(); matchAmount = "0"; tab = Tab.GAME; buildNavigation(); render()
        }
        action(root, "مدیریت بازیکنان", 0xFF42A9E9.toInt()) { tab = Tab.PLAYERS; buildNavigation(); render() }
        action(root, "تیم‌های قهرمانی", 0xFF9C65DF.toInt()) { tab = Tab.TEAMS; buildNavigation(); render() }
        action(root, "حساب‌وکتاب", 0xFF42C9A6.toInt()) { tab = Tab.FINANCE; buildNavigation(); render() }
        action(root, "تالار افتخارات", 0xFFFF8B57.toInt()) { tab = Tab.TROPHIES; buildNavigation(); render() }
        panel(root, "آمار سریع", "${players.size} بازیکن  ·  ${teams.size} تیم  ·  ${awards.size} افتخار ثبت‌شده")
        panel(root, "اعتبار گرافیک", "Candy UI assets by Oğuzhan Girgin · CC BY 4.0 · colorosse.com")
    }

    private fun gameScreen(root: LinearLayout) {
        panel(root, "نتیجه رقابت", "دست ${match.handsPlayed + 1} از بازی · هدف ${match.targetScore} امتیاز")
        if (teams.size < 2) {
            panel(root, "هنوز آماده نیست!", "ابتدا دو تیم دونفره بساز.")
            action(root, "رفتن به بخش تیم‌ها", 0xFF8F56D8.toInt()) { tab = Tab.TEAMS; buildNavigation(); render() }
            return
        }
        if (selectedBlue == null || teams.none { it.id == selectedBlue }) selectedBlue = teams.first().id
        if (selectedOrange == null || teams.none { it.id == selectedOrange } || selectedOrange == selectedBlue)
            selectedOrange = teams.firstOrNull { it.id != selectedBlue }?.id
        val blue = teams.firstOrNull { it.id == selectedBlue } ?: return
        val orange = teams.firstOrNull { it.id == selectedOrange } ?: return
        action(root, "تیم آبی: ${blue.name}  · تغییر", 0xFF399FE8.toInt()) { chooseTeam(true) }
        action(root, "تیم نارنجی: ${orange.name}  · تغییر", 0xFFFF9147.toInt()) { chooseTeam(false) }
        val score = TextView(this).apply {
            text = "🔵 ${blue.name}   ${match.blueScore}  —  ${match.orangeScore}   ${orange.name} 🟠"
            textSize = 19f; gravity = Gravity.CENTER; setTypeface(null, Typeface.BOLD)
            setTextColor(0xFF553A69.toInt()); setPadding(dp(10), dp(22), dp(10), dp(22))
            setBackgroundColor(0xFFFFE6F1.toInt())
        }
        root.addView(score, matchWidth())
        panel(root, "نوع برد این دست", "تک = ۱ امتیاز  ·  کُت = ۲ امتیاز  ·  حاکم‌کُت = ۳ امتیاز")
        listOf(HokmHandType.SINGLE, HokmHandType.KOT, HokmHandType.HAKEM_KOT).forEach { type ->
            action(root, "${type.title}  ·  ${type.points} امتیاز", 0xFF9A5BDD.toInt()) {
                AlertDialog.Builder(this).setTitle("کدام تیم این دست را برد؟")
                    .setItems(arrayOf("🔵 ${blue.name}", "🟠 ${orange.name}")) { _, which ->
                        val winner = if (which == 0) HokmTeam.BLUE else HokmTeam.ORANGE
                        recordHand(winner, type, blue, orange)
                    }.show()
            }
        }
        val amount = EditText(this).apply {
            hint = "مبلغ کل بازی به تومان"
            inputType = android.text.InputType.TYPE_CLASS_NUMBER
            setText(matchAmount)
            isEnabled = match.handsPlayed == 0
            setPadding(dp(12), dp(12), dp(12), dp(12))
        }
        root.addView(amount, matchWidth())
        amount.addTextChangedListener(object : TextWatcher { override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) = Unit; override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) { matchAmount = s?.toString().orEmpty() }; override fun afterTextChanged(s: Editable?) = Unit })
        if (match.winner != null) {
            val winning = if (match.winner == HokmTeam.BLUE) blue else orange
            panel(root, "🏆 قهرمان: ${winning.name}", "بازی با ${match.targetScore} امتیاز تمام شد!")
            action(root, "جشن قهرمانی ✨", 0xFFFFB53D.toInt()) { celebrate(winning.name) }
            action(root, "شروع بازی بعدی", 0xFF42C99E.toInt()) {
                match = HokmMatchState(); matchId = UUID.randomUUID().toString(); matchAmount = "0"; render()
            }
        } else {
            action(root, "ثبت مبلغ بازی", 0xFF42C99E.toInt()) { matchAmount = amount.text.toString(); Toast.makeText(this, "مبلغ بازی ذخیره شد.", Toast.LENGTH_SHORT).show() }
        }
    }

    private fun recordHand(winner: HokmTeam, type: HokmHandType, blue: TeamListItem, orange: TeamListItem) {
        val next = match.recordHand(winner, type, HokmRules())
        match = next
        lifecycleScope.launch {
            val win = if (winner == HokmTeam.BLUE) blue else orange
            val lose = if (winner == HokmTeam.BLUE) orange else blue
            teamsRepo.recordHandWon(win.id)
            if (type == HokmHandType.KOT) trophyRepo.award("$matchId-hand-${next.handsPlayed}", win.id, win.name, "KOT", lose.id, lose.name)
            if (type == HokmHandType.HAKEM_KOT) trophyRepo.award("$matchId-hand-${next.handsPlayed}", win.id, win.name, "HAKEM_KOT", lose.id, lose.name)
            if (next.winner != null) {
                val champion = if (next.winner == HokmTeam.BLUE) blue else orange
                val defeated = if (next.winner == HokmTeam.BLUE) orange else blue
                teamsRepo.recordGameWon(champion.id)
                if ((next.blueScore == 7 && next.orangeScore == 0) || (next.orangeScore == 7 && next.blueScore == 0))
                    trophyRepo.award("$matchId-carrot", defeated.id, defeated.name, "CARROT", champion.id, champion.name)
                matchAmount.toLongOrNull()?.takeIf { it > 0 }?.let {
                    financeRepo.settleMatch(matchId, champion.id, champion.name, defeated.id, defeated.name, it)
                }
                celebrate(champion.name)
            }
            render()
        }
        render()
    }

    private fun chooseTeam(blue: Boolean) {
        val choices = teams.filter { it.id != if (blue) selectedOrange else selectedBlue }
        AlertDialog.Builder(this).setTitle("انتخاب تیم")
            .setItems(choices.map { it.name }.toTypedArray()) { _, index ->
                if (blue) selectedBlue = choices[index].id else selectedOrange = choices[index].id
                render()
            }.show()
    }

    private fun celebrate(name: String) {
        val content = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(dp(24), dp(28), dp(24), dp(24))
        }
        val trophy = ImageView(this).apply {
            setImageDrawable(candyDrawable("icons/candy-menu-icons-32/png/icon-trophy@4x.png"))
            scaleType = ImageView.ScaleType.FIT_CENTER
        }
        content.addView(trophy, LinearLayout.LayoutParams(dp(76), dp(76)))
        val headline = TextView(this).apply {
            text = "قهرمان قهرمان‌ها!"
            textSize = 22f
            gravity = Gravity.CENTER
            setTypeface(null, Typeface.BOLD)
            setTextColor(0xFF70418F.toInt())
            setPadding(0, dp(12), 0, dp(8))
        }
        content.addView(headline, matchWidth())
        val winner = TextView(this).apply {
            text = name
            textSize = 19f
            gravity = Gravity.CENTER
            setTypeface(null, Typeface.BOLD)
            setTextColor(0xFFE58B32.toInt())
        }
        content.addView(winner, matchWidth())
        val message = TextView(this).apply {
            text = "این جام برای شماست؛ مبارک قهرمان! ✨"
            textSize = 14f
            gravity = Gravity.CENTER
            setTextColor(0xFF806A8A.toInt())
            setPadding(0, dp(8), 0, dp(18))
        }
        content.addView(message, matchWidth())
        val host = FrameLayout(this).apply {
            background = candyDrawable("modals/candy-modals/png/modal-info@2x.png")
            addView(content, FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT,
                Gravity.CENTER
            ))
        }
        val dialog = AlertDialog.Builder(this).setView(host).create()
        dialog.setOnShowListener {
            dialog.window?.setBackgroundDrawableResource(android.R.color.transparent)
            CandyMotion.pop(trophy)
            trophy.post {
                CandyMotion.sparkleBurst(
                    host,
                    trophy,
                    intArrayOf(0xFFFFC857.toInt(), 0xFFFF79B8.toInt(), 0xFF8F56D8.toInt(), 0xFF62D6B0.toInt())
                )
            }
        }
        dialog.show()
        val continueButton = Button(this).apply {
            text = "ادامه بازی"
            isAllCaps = false
            setTextColor(0xFFFFFFFF.toInt())
            background = candyDrawable("panels/candy-panel-ui-kit/png/button-default@2x.png")
            setOnClickListener { dialog.dismiss() }
        }
        content.addView(continueButton, LinearLayout.LayoutParams(matchWidth()).apply {
            topMargin = dp(6)
            height = dp(48)
        })
    }

    private fun playersScreen(root: LinearLayout) {
        panel(root, "باشگاه بازیکنان", "${players.size} بازیکن ثبت‌شده")
        action(root, "افزودن بازیکن +", 0xFF42A9E9.toInt()) { addPlayerDialog() }
        if (players.isEmpty()) panel(root, "جای قهرمان‌ها خالیه!", "اسم دوستانت را اضافه کن تا تیم بسازیم.")
        players.forEach { player ->
            panel(root, "👤  ${player.name}", "عضو باشگاه حکم‌دونی")
            action(root, "حذف ${player.name}", 0xFFE97882.toInt()) {
                AlertDialog.Builder(this).setMessage("بازیکن حذف شود؟")
                    .setNegativeButton("انصراف", null)
                    .setPositiveButton("حذف") { _, _ -> lifecycleScope.launch { playersRepo.removePlayer(player.id) } }.show()
            }
        }
    }

    private fun addPlayerDialog() {
        val input = EditText(this).apply { hint = "نام بازیکن" }
        AlertDialog.Builder(this).setTitle("بازیکن جدید").setView(input)
            .setNegativeButton("انصراف", null)
            .setPositiveButton("ذخیره") { _, _ ->
                lifecycleScope.launch {
                    runCatching { playersRepo.addPlayer(input.text.toString()) }
                        .onFailure { Toast.makeText(this@MainActivity, it.message, Toast.LENGTH_LONG).show() }
                }
            }.show()
    }

    private fun teamsScreen(root: LinearLayout) {
        panel(root, "تیم‌های قهرمانی", "${teams.size} تیم · آمار و افتخارات")
        action(root, "ساخت تیم جدید +", 0xFFFFA83E.toInt()) { createTeamDialog() }
        if (teams.isEmpty()) panel(root, "اولین تیم را بساز", "برای هر تیم دو بازیکن متفاوت انتخاب کن.")
        teams.forEach { team ->
            panel(root, "🏆  ${team.name}", "${team.memberNames}\nکُت: ${team.kotWins}  ·  حاکم‌کُت: ${team.hakimKotWins}  ·  هویج: ${team.carrotWins}\nدست برده: ${team.handsWon}  ·  بازی برده: ${team.gamesWon}")
            action(root, "ویرایش آمار ${team.name}", 0xFF8F56D8.toInt()) { editTeamDialog(team) }
            action(root, "حذف تیم ${team.name}", 0xFFE97882.toInt()) {
                AlertDialog.Builder(this).setMessage("تیم حذف شود؟")
                    .setNegativeButton("انصراف", null)
                    .setPositiveButton("حذف") { _, _ -> lifecycleScope.launch { teamsRepo.deleteTeam(team.id) } }.show()
            }
        }
    }

    private fun createTeamDialog() {
        if (players.size < 2) { Toast.makeText(this, "ابتدا حداقل دو بازیکن ثبت کن.", Toast.LENGTH_SHORT).show(); return }
        val name = EditText(this).apply { hint = "نام تیم" }
        var first: PlayerEntity? = null
        var second: PlayerEntity? = null
        val layout = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setPadding(dp(20), 0, dp(20), 0) }
        layout.addView(name)
        val one = Button(this).apply { text = "انتخاب بازیکن اول" }
        val two = Button(this).apply { text = "انتخاب بازیکن دوم" }
        layout.addView(one); layout.addView(two)
        one.setOnClickListener { choosePlayer { first = it; one.text = "بازیکن اول: ${it.name}" } }
        two.setOnClickListener { choosePlayer { second = it; two.text = "بازیکن دوم: ${it.name}" } }
        AlertDialog.Builder(this).setTitle("ساخت تیم دونفره").setView(layout)
            .setNegativeButton("انصراف", null)
            .setPositiveButton("ساخت") { _, _ ->
                val p1 = first; val p2 = second
                if (p1 == null || p2 == null) Toast.makeText(this, "هر دو بازیکن را انتخاب کن.", Toast.LENGTH_SHORT).show()
                else lifecycleScope.launch {
                    runCatching { teamsRepo.createTeam(name.text.toString(), p1.id, p2.id) }
                        .onFailure { Toast.makeText(this@MainActivity, it.message, Toast.LENGTH_LONG).show() }
                }
            }.show()
    }

    private fun choosePlayer(onPick: (PlayerEntity) -> Unit) {
        AlertDialog.Builder(this).setTitle("انتخاب بازیکن")
            .setItems(players.map { it.name }.toTypedArray()) { _, index -> onPick(players[index]) }.show()
    }

    private fun editTeamDialog(team: TeamListItem) {
        val fields = listOf(
            EditText(this).apply { setText(team.name); hint = "نام تیم" },
            EditText(this).apply { setText(team.kotWins.toString()); hint = "کُت" },
            EditText(this).apply { setText(team.hakimKotWins.toString()); hint = "حاکم‌کُت" },
            EditText(this).apply { setText(team.carrotWins.toString()); hint = "هویج" },
            EditText(this).apply { setText(team.handsWon.toString()); hint = "دست برده" },
            EditText(this).apply { setText(team.gamesWon.toString()); hint = "بازی برده" }
        )
        fields.drop(1).forEach { it.inputType = android.text.InputType.TYPE_CLASS_NUMBER }
        val box = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setPadding(dp(20), 0, dp(20), 0) }
        fields.forEach { box.addView(it) }
        AlertDialog.Builder(this).setTitle("ویرایش تیم").setView(box)
            .setNegativeButton("انصراف", null)
            .setPositiveButton("ذخیره") { _, _ ->
                val v = fields.drop(1).map { it.text.toString().toIntOrNull() }
                if (v.all { it != null && it >= 0 }) lifecycleScope.launch {
                    runCatching { teamsRepo.updateTeamStats(team.id, fields[0].text.toString(), v[0]!!, v[1]!!, v[2]!!, v[3]!!, v[4]!!) }
                        .onFailure { Toast.makeText(this@MainActivity, it.message, Toast.LENGTH_LONG).show() }
                } else Toast.makeText(this, "آمار معتبر وارد کن.", Toast.LENGTH_SHORT).show()
            }.show()
    }

    private fun financeScreen(root: LinearLayout) {
        panel(root, "خزانه‌ی بازی", "موجودی مثبت یعنی طلب؛ موجودی منفی یعنی بدهی.")
        if (balances.isEmpty()) panel(root, "صندوق هنوز خالی است", "بعد از پایان اولین بازی، طلب و بدهی تیم‌ها اینجا ثبت می‌شود.")
        balances.forEach { panel(root, "🪙  ${it.teamName}", "${money.format(it.balance)} تومان") }
        panel(root, "تاریخچه تسویه‌ها", "${entries.size} ردیف تراکنش")
        entries.distinctBy { it.settlementId }.forEach { entry ->
            panel(root, entry.description + " · " + entry.teamName, "طرف حساب: ${entry.counterpartyName}\n${money.format(kotlin.math.abs(entry.amount))} تومان")
            action(root, "ویرایش مبلغ این تسویه", 0xFF8F56D8.toInt()) { editSettlement(entry.settlementId) }
            action(root, "حذف تسویه", 0xFFE97882.toInt()) {
                AlertDialog.Builder(this).setMessage("تسویه حذف شود؟").setNegativeButton("انصراف", null)
                    .setPositiveButton("حذف") { _, _ -> lifecycleScope.launch { financeRepo.deleteSettlement(entry.settlementId) } }.show()
            }
        }
    }

    private fun editSettlement(id: String) {
        val input = EditText(this).apply { hint = "مبلغ کل بازی"; inputType = android.text.InputType.TYPE_CLASS_NUMBER }
        AlertDialog.Builder(this).setTitle("ویرایش مبلغ").setView(input)
            .setNegativeButton("انصراف", null).setPositiveButton("ذخیره") { _, _ ->
                val value = input.text.toString().toLongOrNull()
                if (value != null && value > 0) lifecycleScope.launch {
                    runCatching { financeRepo.editSettlement(id, value) }
                        .onFailure { Toast.makeText(this@MainActivity, it.message, Toast.LENGTH_LONG).show() }
                }
            }.show()
    }

    private fun trophiesScreen(root: LinearLayout) {
        panel(root, "تالار افتخارات", "${teams.size} تیم · ${awards.size} جام ثبت‌شده")
        teams.forEach { team ->
            panel(root, "🏆  ${team.name}", "کُت: ${team.kotWins} · حاکم‌کُت: ${team.hakimKotWins} · هویج: ${team.carrotWins}\nدست: ${team.handsWon} · بازی: ${team.gamesWon}")
        }
        panel(root, "آخرین افتخارات", "تاریخچه جام‌های ثبت‌شده")
        awards.take(30).forEach { award ->
            val title = when (award.type) { "KOT" -> "🏆 جام کُت"; "HAKEM_KOT" -> "👑 جام حاکم‌کُت"; "CARROT" -> "🥕 جام هویج"; else -> "🎖️ جام" }
            panel(root, title, "${award.teamName} · مقابل ${award.opponentName}")
        }
    }

    private fun updateScreen(root: LinearLayout) {
        releaseUpdater.render(root)
    }

    override fun onStart() {
        super.onStart()
        if (::releaseUpdater.isInitialized) releaseUpdater.onStart()
    }

    override fun onStop() {
        if (::releaseUpdater.isInitialized) releaseUpdater.onStop()
        super.onStop()
    }

    private fun panel(root: LinearLayout, title: String, subtitle: String) {
        val box = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(16), dp(14), dp(16), dp(14))
            background = candyDrawable("panels/candy-panel-ui-kit/png/panel-window@2x.png")
                ?: candyShape(0xFFFFF8FC.toInt(), 0xFFF0D9F0.toInt(), 19)
            elevation = dp(3).toFloat()
        }
        val heading = TextView(this).apply { text = title; textSize = 17f; setTypeface(null, Typeface.BOLD); setTextColor(0xFF50365F.toInt()) }
        val body = TextView(this).apply { text = subtitle; textSize = 13f; setTextColor(0xFF866D91.toInt()); setPadding(0, dp(6), 0, 0) }
        box.addView(heading); box.addView(body)
        val params = LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT)
        params.bottomMargin = dp(10)
        root.addView(box, params)
    }

    private fun action(root: LinearLayout, label: String, color: Int, onClick: () -> Unit) {
        val button = Button(this).apply {
            text = label; isAllCaps = false; textSize = 14f; setTextColor(0xFFFFFFFF.toInt())
            background = candyDrawable("panels/candy-panel-ui-kit/png/button-default@2x.png")
                ?: candyShape(color, shadeColor(color), 26)
            elevation = dp(4).toFloat()
            setPadding(dp(14), dp(8), dp(14), dp(8))
            setOnClickListener { onClick() }
        }
        CandyMotion.bindPressFeedback(button)
        val params = LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(54))
        params.bottomMargin = dp(9)
        root.addView(button, params)
    }

    private fun candyDrawable(path: String): Drawable? = runCatching {
        assets.open("candy_ui/$path").use { stream ->
            val bitmap = BitmapFactory.decodeStream(stream) ?: return@runCatching null
            BitmapDrawable(resources, bitmap).apply {
                gravity = Gravity.FILL
                isFilterBitmap = true
            }
        }
    }.getOrNull()

    private fun candyShape(fill: Int, stroke: Int, radiusDp: Int): GradientDrawable =
        GradientDrawable().apply {
            shape = GradientDrawable.RECTANGLE
            cornerRadius = dp(radiusDp).toFloat()
            setColor(fill)
            setStroke(dp(2), stroke)
        }

    private fun shadeColor(color: Int): Int {
        val a = (color ushr 24) and 0xFF
        val r = (((color ushr 16) and 0xFF) * 0.72f).toInt()
        val g = (((color ushr 8) and 0xFF) * 0.72f).toInt()
        val b = ((color and 0xFF) * 0.72f).toInt()
        return (a shl 24) or (r shl 16) or (g shl 8) or b
    }

    private fun matchWidth() = LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT)
    private fun dp(value: Int) = (value * resources.displayMetrics.density).toInt()
}
