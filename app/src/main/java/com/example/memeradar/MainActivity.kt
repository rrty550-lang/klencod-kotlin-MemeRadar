package com.zeno.memehunter

import android.app.Activity
import android.app.AlertDialog
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.SharedPreferences
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.text.InputType
import android.view.Gravity
import android.view.View
import android.widget.*

data class CoinItem(
    val name: String,
    val symbol: String,
    val contract: String,
    val mcK: Int,
    val targetK: Int,
    val liqK: Int,
    val score: Int,
    val note: String
)

data class TrialLog(
    val title: String,
    val outcome: String,
    val reflection: String
)

class MainActivity : Activity() {

    private val cBlack = Color.parseColor("#0A0A0C")
    private val cCard = Color.parseColor("#141419")
    private val cCardSoft = Color.parseColor("#1C1C24")
    private val cBorder = Color.parseColor("#2A2A35")
    private val cYellow = Color.parseColor("#FACC15")
    private val cYellowSoft = Color.parseColor("#FDE047")
    private val cWhite = Color.parseColor("#FFFFFF")
    private val cGray = Color.parseColor("#B4B4BE")

    private lateinit var rootLayout: FrameLayout
    private lateinit var screenDisclaimer: LinearLayout
    private lateinit var screenAuth: LinearLayout
    private lateinit var screenApp: LinearLayout

    private lateinit var tabCoinsView: ScrollView
    private lateinit var tabProfileView: ScrollView
    private lateinit var coinsListContainer: LinearLayout
    private lateinit var profileStatsContainer: LinearLayout

    private lateinit var btnNavCoins: Button
    private lateinit var btnNavProfile: Button
    private lateinit var tvHeaderSub: TextView

    private var isRegister = false
    private val coins = mutableListOf<CoinItem>()
    private val trials = mutableListOf<TrialLog>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val prefs = getSharedPreferences("MemeHunterAppPrefs", Context.MODE_PRIVATE)
        seedData()

        rootLayout = FrameLayout(this).apply {
            setBackgroundColor(cBlack)
        }

        buildDisclaimer(prefs)
        buildAuth(prefs)
        buildApp(prefs)

        rootLayout.addView(screenDisclaimer)
        rootLayout.addView(screenAuth)
        rootLayout.addView(screenApp)

        val accepted = prefs.getBoolean("accepted_risk", false)
        val user = prefs.getString("current_user", null)

        when {
            !accepted -> showRootScreen(screenDisclaimer)
            user == null -> showRootScreen(screenAuth)
            else -> {
                tvHeaderSub.text = "الحساب: $user • رادار 100K → 500K"
                showRootScreen(screenApp)
                switchTab("coins")
            }
        }

        setContentView(rootLayout)
    }

    private fun showRootScreen(target: View) {
        screenDisclaimer.visibility = if (target == screenDisclaimer) View.VISIBLE else View.GONE
        screenAuth.visibility = if (target == screenAuth) View.VISIBLE else View.GONE
        screenApp.visibility = if (target == screenApp) View.VISIBLE else View.GONE
    }

    private fun boxDrawable(
        fill: Int = cCard,
        stroke: Int = cBorder,
        radius: Float = 26f,
        strokeWidth: Int = 2
    ): GradientDrawable {
        return GradientDrawable().apply {
            setColor(fill)
            cornerRadius = radius
            setStroke(strokeWidth, stroke)
        }
    }

    private fun buildDisclaimer(prefs: SharedPreferences) {
        screenDisclaimer = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(44, 44, 44, 44)
            setBackgroundColor(cBlack)
        }

        val badge = TextView(this).apply {
            text = "⚠️ تحذير الانتباه وإدارة المخاطر"
            setTextColor(cBlack)
            textSize = 14f
            setTypeface(null, Typeface.BOLD)
            setPadding(28, 12, 28, 12)
            background = boxDrawable(cYellow, cYellow, 30f, 0)
        }

        val card = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(36, 36, 36, 36)
            background = boxDrawable(cCard, cYellow, 28f, 2)
            val lp = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            )
            lp.setMargins(0, 28, 0, 34)
            layoutParams = lp
        }

        val title = TextView(this).apply {
            text = "اقرأ هذا التنبيه بعناية قبل المتابعة"
            setTextColor(cWhite)
            textSize = 17f
            setTypeface(null, Typeface.BOLD)
        }

        val body = TextView(this).apply {
            text = "• صعود أي عملة ميم من 100K إلى 500K غير مضمون بنسبة 100%.\n\n" +
                   "• النسب المعروضة (65% - 90%) تعبّر عن قوة تطابق البيانات والزخم، وليست وعداً بالربح.\n\n" +
                   "• انتبه لأموالك، راقب السيولة، ولا تدخل بما لا تتحمل خسارته؛ أنت المسؤول الأول عن قراراتك."
            setTextColor(cGray)
            textSize = 13.5f
            setLineSpacing(8f, 1.15f)
            val lp = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            )
            lp.setMargins(0, 18, 0, 0)
            layoutParams = lp
        }

        card.addView(title)
        card.addView(body)

        val btnAccept = Button(this).apply {
            text = "أنتبه للمخاطر وأوافق على الدخول"
            setTextColor(cBlack)
            textSize = 15f
            setTypeface(null, Typeface.BOLD)
            background = boxDrawable(cYellow, cYellow, 22f, 0)
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                122
            )
            setOnClickListener {
                prefs.edit().putBoolean("accepted_risk", true).apply()
                showRootScreen(screenAuth)
            }
        }

        screenDisclaimer.addView(badge)
        screenDisclaimer.addView(card)
        screenDisclaimer.addView(btnAccept)
    }

    private fun buildAuth(prefs: SharedPreferences) {
        screenAuth = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(44, 44, 44, 44)
            setBackgroundColor(cBlack)
        }

        val logoTitle = TextView(this).apply {
            text = "MEME RADAR"
            setTextColor(cYellow)
            textSize = 28f
            setTypeface(null, Typeface.BOLD)
            gravity = Gravity.CENTER
        }

        val subTitle = TextView(this).apply {
            text = "تسجيل الدخول إلى حسابك ومتابعة تجاربك"
            setTextColor(cWhite)
            textSize = 13.5f
            gravity = Gravity.CENTER
            val lp = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            )
            lp.setMargins(0, 10, 0, 36)
            layoutParams = lp
        }

        val etAccount = EditText(this).apply {
            hint = "اسم الحساب أو البريد الإلكتروني"
            setHintTextColor(cGray)
            setTextColor(cWhite)
            textSize = 14f
            inputType = InputType.TYPE_TEXT_VARIATION_EMAIL_ADDRESS
            setPadding(32, 28, 32, 28)
            background = boxDrawable(cCard, cBorder, 20f, 2)
            val lp = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            )
            lp.setMargins(0, 0, 0, 20)
            layoutParams = lp
        }

        val etPass = EditText(this).apply {
            hint = "كلمة المرور"
            setHintTextColor(cGray)
            setTextColor(cWhite)
            textSize = 14f
            inputType = InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_PASSWORD
            setPadding(32, 28, 32, 28)
            background = boxDrawable(cCard, cBorder, 20f, 2)
            val lp = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            )
            lp.setMargins(0, 0, 0, 30)
            layoutParams = lp
        }

        val btnSubmit = Button(this).apply {
            text = "تسجيل الدخول"
            setTextColor(cBlack)
            textSize = 15f
            setTypeface(null, Typeface.BOLD)
            background = boxDrawable(cYellow, cYellow, 22f, 0)
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                122
            )
        }

        val tvToggle = TextView(this).apply {
            text = "ليس لديك حساب؟ إنشاء حساب جديد"
            setTextColor(cYellowSoft)
            textSize = 13.5f
            gravity = Gravity.CENTER
            setPadding(16, 26, 16, 12)
            setOnClickListener {
                isRegister = !isRegister
                if (isRegister) {
                    btnSubmit.text = "إنشاء حساب"
                    subTitle.text = "أنشئ حساباً جديداً لحفظ بياناتك وتحليل تجاربك"
                    text = "لديك حساب؟ تسجيل الدخول"
                } else {
                    btnSubmit.text = "تسجيل الدخول"
                    subTitle.text = "تسجيل الدخول إلى حسابك ومتابعة تجاربك"
                    text = "ليس لديك حساب؟ إنشاء حساب جديد"
                }
            }
        }

        btnSubmit.setOnClickListener {
            val acc = etAccount.text.toString().trim()
            val pw = etPass.text.toString().trim()

            if (acc.isEmpty() || pw.length < 4) {
                Toast.makeText(this, "أدخل اسم الحساب وكلمة مرور (4 أحرف فأكثر)", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            if (isRegister) {
                prefs.edit()
                    .putString("acc_name", acc)
                    .putString("acc_pass", pw)
                    .putString("current_user", acc)
                    .apply()
                Toast.makeText(this, "تم إنشاء الحساب بنجاح", Toast.LENGTH_SHORT).show()
                tvHeaderSub.text = "الحساب: $acc • رادار 100K → 500K"
                showRootScreen(screenApp)
                switchTab("coins")
            } else {
                val savedAcc = prefs.getString("acc_name", null)
                val savedPass = prefs.getString("acc_pass", null)

                if (savedAcc == null || (acc == savedAcc && pw == savedPass)) {
                    if (savedAcc == null) {
                        prefs.edit().putString("acc_name", acc).putString("acc_pass", pw).apply()
                    }
                    prefs.edit().putString("current_user", acc).apply()
                    tvHeaderSub.text = "الحساب: $acc • رادار 100K → 500K"
                    showRootScreen(screenApp)
                    switchTab("coins")
                } else {
                    Toast.makeText(this, "اسم الحساب أو كلمة المرور غير صحيحة", Toast.LENGTH_SHORT).show()
                }
            }
        }

        screenAuth.addView(logoTitle)
        screenAuth.addView(subTitle)
        screenAuth.addView(etAccount)
        screenAuth.addView(etPass)
        screenAuth.addView(btnSubmit)
        screenAuth.addView(tvToggle)
    }

    private fun buildApp(prefs: SharedPreferences) {
        screenApp = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(cBlack)
        }

        // شريط علوي نظيف بالأسود والأصفر والأبيض
        val topBar = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(28, 22, 28, 22)
            setBackgroundColor(cCard)
        }

        val topTextBox = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
        }

        val topTitle = TextView(this).apply {
            text = "⚡ PUMP RADAR"
            setTextColor(cYellow)
            textSize = 18f
            setTypeface(null, Typeface.BOLD)
        }

        tvHeaderSub = TextView(this).apply {
            text = "رادار 100K → 500K"
            setTextColor(cWhite)
            textSize = 11.5f
        }

        topTextBox.addView(topTitle)
        topTextBox.addView(tvHeaderSub)

        val btnGuide = Button(this).apply {
            text = "التعليمات"
            setTextColor(cBlack)
            textSize = 11.5f
            setTypeface(null, Typeface.BOLD)
            background = boxDrawable(cYellow, cYellow, 16f, 0)
            val lp = LinearLayout.LayoutParams(LinearLayout.LayoutParams.WRAP_CONTENT, 84)
            lp.setMargins(0, 0, 10, 0)
            layoutParams = lp
            setOnClickListener { openInstructionsDialog() }
        }

        val btnSignOut = Button(this).apply {
            text = "خروج"
            setTextColor(cWhite)
            textSize = 11.5f
            background = boxDrawable(cCardSoft, cBorder, 16f, 2)
            layoutParams = LinearLayout.LayoutParams(LinearLayout.LayoutParams.WRAP_CONTENT, 84)
            setOnClickListener {
                prefs.edit().remove("current_user").apply()
                showRootScreen(screenAuth)
            }
        }

        topBar.addView(topTextBox)
        topBar.addView(btnGuide)
        topBar.addView(btnSignOut)

        // منطقة المحتوى الوسطى (تضم الخانتين)
        val bodyContainer = FrameLayout(this).apply {
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                0,
                1f
            )
        }

        buildCoinsTab()
        buildProfileTab()

        bodyContainer.addView(tabCoinsView)
        bodyContainer.addView(tabProfileView)

        // شريط سفلي بخانتين فقط: (1) العملات مثل Pump.fun ، (2) ملف شخصي يحلل تجاربك
        val bottomBar = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            setPadding(20, 14, 20, 16)
            setBackgroundColor(cCard)
        }

        btnNavCoins = Button(this).apply {
            text = "🪙 العملات (Pump)"
            textSize = 13f
            setTypeface(null, Typeface.BOLD)
            val lp = LinearLayout.LayoutParams(0, 106, 1f)
            lp.setMargins(0, 0, 10, 0)
            layoutParams = lp
            setOnClickListener { switchTab("coins") }
        }

        btnNavProfile = Button(this).apply {
            text = "👤 ملفي وتحليل تجاربي"
            textSize = 13f
            setTypeface(null, Typeface.BOLD)
            layoutParams = LinearLayout.LayoutParams(0, 106, 1f)
            setOnClickListener { switchTab("profile") }
        }

        bottomBar.addView(btnNavCoins)
        bottomBar.addView(btnNavProfile)

        screenApp.addView(topBar)
        screenApp.addView(bodyContainer)
        screenApp.addView(bottomBar)
    }

    private fun switchTab(tab: String) {
        if (tab == "coins") {
            tabCoinsView.visibility = View.VISIBLE
            tabProfileView.visibility = View.GONE

            btnNavCoins.setTextColor(cBlack)
            btnNavCoins.background = boxDrawable(cYellow, cYellow, 20f, 0)

            btnNavProfile.setTextColor(cWhite)
            btnNavProfile.background = boxDrawable(cCardSoft, cBorder, 20f, 2)

            renderCoins(coins)
        } else {
            tabCoinsView.visibility = View.GONE
            tabProfileView.visibility = View.VISIBLE

            btnNavProfile.setTextColor(cBlack)
            btnNavProfile.background = boxDrawable(cYellow, cYellow, 20f, 0)

            btnNavCoins.setTextColor(cWhite)
            btnNavCoins.background = boxDrawable(cCardSoft, cBorder, 20f, 2)

            renderProfileAnalysis()
        }
    }

    private fun buildCoinsTab() {
        tabCoinsView = ScrollView(this).apply {
            setBackgroundColor(cBlack)
        }

        val wrapper = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(22, 16, 22, 24)
        }

        // تحكم سلس بأسلوب FOMO (أزرار فلترة سريعة + تحديث)
        val controlsRow = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            val lp = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            )
            lp.setMargins(0, 0, 0, 14)
            layoutParams = lp
        }

        val btnAll = Button(this).apply {
            text = "الكل"
            setTextColor(cBlack)
            textSize = 12f
            setTypeface(null, Typeface.BOLD)
            background = boxDrawable(cYellow, cYellow, 16f, 0)
            val lp = LinearLayout.LayoutParams(0, 82, 1f)
            lp.setMargins(0, 0, 8, 0)
            layoutParams = lp
        }

        val btnStrong = Button(this).apply {
            text = "إشارة +80%"
            setTextColor(cWhite)
            textSize = 12f
            setTypeface(null, Typeface.BOLD)
            background = boxDrawable(cCard, cBorder, 16f, 2)
            val lp = LinearLayout.LayoutParams(0, 82, 1f)
            lp.setMargins(0, 0, 8, 0)
            layoutParams = lp
        }

        val btnScan = Button(this).apply {
            text = "⚡ فحص سريع"
            setTextColor(cYellow)
            textSize = 12f
            setTypeface(null, Typeface.BOLD)
            background = boxDrawable(cCard, cYellow, 16f, 2)
            layoutParams = LinearLayout.LayoutParams(0, 82, 1f)
        }

        btnAll.setOnClickListener {
            btnAll.setTextColor(cBlack)
            btnAll.background = boxDrawable(cYellow, cYellow, 16f, 0)
            btnStrong.setTextColor(cWhite)
            btnStrong.background = boxDrawable(cCard, cBorder, 16f, 2)
            renderCoins(coins)
        }

        btnStrong.setOnClickListener {
            btnStrong.setTextColor(cBlack)
            btnStrong.background = boxDrawable(cYellow, cYellow, 16f, 0)
            btnAll.setTextColor(cWhite)
            btnAll.background = boxDrawable(cCard, cBorder, 16f, 2)
            renderCoins(coins.filter { it.score >= 80 })
        }

        btnScan.setOnClickListener {
            Toast.makeText(this, "تم تحديث قراءة العملات حول 100K", Toast.LENGTH_SHORT).show()
            renderCoins(coins.shuffled())
        }

        controlsRow.addView(btnAll)
        controlsRow.addView(btnStrong)
        controlsRow.addView(btnScan)

        coinsListContainer = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
        }

        wrapper.addView(controlsRow)
        wrapper.addView(coinsListContainer)
        tabCoinsView.addView(wrapper)
    }

    private fun renderCoins(list: List<CoinItem>) {
        coinsListContainer.removeAllViews()

        for (item in list) {
            val card = LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL
                setPadding(30, 26, 30, 26)
                background = boxDrawable(cCard, cBorder, 24f, 2)
                val lp = LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
                )
                lp.setMargins(0, 0, 0, 16)
                layoutParams = lp
            }

            val topRow = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.CENTER_VERTICAL
            }

            val tvName = TextView(this).apply {
                text = "${item.name}  •  $${item.symbol}"
        