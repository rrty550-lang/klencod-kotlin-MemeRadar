package com.example.memehunter

import android.app.Activity
import android.app.AlertDialog
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.SharedPreferences
import android.graphics.Color
import android.graphics.PorterDuff
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.text.InputType
import android.view.Gravity
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.FrameLayout
import android.widget.LinearLayout
import android.widget.ProgressBar
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast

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
    private val coins = ArrayList<CoinItem>()
    private val trials = ArrayList<TrialLog>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val prefs = getSharedPreferences("MemeHunterAppPrefs", Context.MODE_PRIVATE)
        seedData()

        rootLayout = FrameLayout(this)
        rootLayout.setBackgroundColor(cBlack)

        buildDisclaimer(prefs)
        buildAuth(prefs)
        buildApp(prefs)

        rootLayout.addView(screenDisclaimer)
        rootLayout.addView(screenAuth)
        rootLayout.addView(screenApp)

        val accepted = prefs.getBoolean("accepted_risk", false)
        val user = prefs.getString("current_user", null)

        if (!accepted) {
            showRootScreen(screenDisclaimer)
        } else if (user == null || user.isEmpty()) {
            showRootScreen(screenAuth)
        } else {
            tvHeaderSub.text = "الحساب: " + user + " • رادار 100K → 500K"
            showRootScreen(screenApp)
            switchTab("coins")
        }

        setContentView(rootLayout)
    }

    private fun showRootScreen(target: View) {
        if (target === screenDisclaimer) {
            screenDisclaimer.visibility = View.VISIBLE
            screenAuth.visibility = View.GONE
            screenApp.visibility = View.GONE
        } else if (target === screenAuth) {
            screenDisclaimer.visibility = View.GONE
            screenAuth.visibility = View.VISIBLE
            screenApp.visibility = View.GONE
        } else {
            screenDisclaimer.visibility = View.GONE
            screenAuth.visibility = View.GONE
            screenApp.visibility = View.VISIBLE
        }
    }

    private fun boxDrawable(fill: Int, stroke: Int, radius: Float, strokeWidth: Int): GradientDrawable {
        val gd = GradientDrawable()
        gd.setColor(fill)
        gd.cornerRadius = radius
        if (strokeWidth > 0) {
            gd.setStroke(strokeWidth, stroke)
        }
        return gd
    }

    private fun buildDisclaimer(prefs: SharedPreferences) {
        screenDisclaimer = LinearLayout(this)
        screenDisclaimer.orientation = LinearLayout.VERTICAL
        screenDisclaimer.gravity = Gravity.CENTER
        screenDisclaimer.setPadding(44, 44, 44, 44)
        screenDisclaimer.setBackgroundColor(cBlack)

        val badge = TextView(this)
        badge.text = "⚠️ تحذير الانتباه وإدارة المخاطر"
        badge.setTextColor(cBlack)
        badge.textSize = 14f
        badge.setTypeface(null, Typeface.BOLD)
        badge.setPadding(28, 12, 28, 12)
        badge.background = boxDrawable(cYellow, cYellow, 30f, 0)

        val card = LinearLayout(this)
        card.orientation = LinearLayout.VERTICAL
        card.setPadding(36, 36, 36, 36)
        card.background = boxDrawable(cCard, cYellow, 28f, 2)
        val cardLp = LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT,
            LinearLayout.LayoutParams.WRAP_CONTENT
        )
        cardLp.setMargins(0, 28, 0, 34)
        card.layoutParams = cardLp

        val title = TextView(this)
        title.text = "اقرأ هذا التنبيه بعناية قبل المتابعة"
        title.setTextColor(cWhite)
        title.textSize = 17f
        title.setTypeface(null, Typeface.BOLD)

        val body = TextView(this)
        body.text = "• صعود أي عملة ميم من 100K إلى 500K غير مضمون بنسبة 100%.\n\n" +
                "• النسب المعروضة (65% - 90%) تعبّر عن قوة تطابق البيانات والزخم، وليست وعداً بالربح.\n\n" +
                "• انتبه لأموالك، راقب السيولة، ولا تدخل بما لا تتحمل خسارته؛ أنت المسؤول الأول عن قراراتك."
        body.setTextColor(cGray)
        body.textSize = 13.5f
        body.setLineSpacing(8f, 1.15f)
        val bodyLp = LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT,
            LinearLayout.LayoutParams.WRAP_CONTENT
        )
        bodyLp.setMargins(0, 18, 0, 0)
        body.layoutParams = bodyLp

        card.addView(title)
        card.addView(body)

        val btnAccept = Button(this)
        btnAccept.text = "أنتبه للمخاطر وأوافق على الدخول"
        btnAccept.setTextColor(cBlack)
        btnAccept.textSize = 15f
        btnAccept.setTypeface(null, Typeface.BOLD)
        btnAccept.background = boxDrawable(cYellow, cYellow, 22f, 0)
        btnAccept.layoutParams = LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT,
            122
        )
        btnAccept.setOnClickListener(View.OnClickListener {
            prefs.edit().putBoolean("accepted_risk", true).apply()
            showRootScreen(screenAuth)
        })

        screenDisclaimer.addView(badge)
        screenDisclaimer.addView(card)
        screenDisclaimer.addView(btnAccept)
    }

    private fun buildAuth(prefs: SharedPreferences) {
        screenAuth = LinearLayout(this)
        screenAuth.orientation = LinearLayout.VERTICAL
        screenAuth.gravity = Gravity.CENTER
        screenAuth.setPadding(44, 44, 44, 44)
        screenAuth.setBackgroundColor(cBlack)

        val logoTitle = TextView(this)
        logoTitle.text = "MEME RADAR"
        logoTitle.setTextColor(cYellow)
        logoTitle.textSize = 28f
        logoTitle.setTypeface(null, Typeface.BOLD)
        logoTitle.gravity = Gravity.CENTER

        val subTitle = TextView(this)
        subTitle.text = "تسجيل الدخول إلى حسابك ومتابعة تجاربك"
        subTitle.setTextColor(cWhite)
        subTitle.textSize = 13.5f
        subTitle.gravity = Gravity.CENTER
        val subLp = LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT,
            LinearLayout.LayoutParams.WRAP_CONTENT
        )
        subLp.setMargins(0, 10, 0, 36)
        subTitle.layoutParams = subLp

        val etAccount = EditText(this)
        etAccount.hint = "اسم الحساب أو البريد الإلكتروني"
        etAccount.setHintTextColor(cGray)
        etAccount.setTextColor(cWhite)
        etAccount.textSize = 14f
        etAccount.inputType = InputType.TYPE_TEXT_VARIATION_EMAIL_ADDRESS
        etAccount.setPadding(32, 28, 32, 28)
        etAccount.background = boxDrawable(cCard, cBorder, 20f, 2)
        val accLp = LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT,
            LinearLayout.LayoutParams.WRAP_CONTENT
        )
        accLp.setMargins(0, 0, 0, 20)
        etAccount.layoutParams = accLp

        val etPass = EditText(this)
        etPass.hint = "كلمة المرور"
        etPass.setHintTextColor(cGray)
        etPass.setTextColor(cWhite)
        etPass.textSize = 14f
        etPass.inputType = InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_PASSWORD
        etPass.setPadding(32, 28, 32, 28)
        etPass.background = boxDrawable(cCard, cBorder, 20f, 2)
        val passLp = LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT,
            LinearLayout.LayoutParams.WRAP_CONTENT
        )
        passLp.setMargins(0, 0, 0, 30)
        etPass.layoutParams = passLp

        val btnSubmit = Button(this)
        btnSubmit.text = "تسجيل الدخول"
        btnSubmit.setTextColor(cBlack)
        btnSubmit.textSize = 15f
        btnSubmit.setTypeface(null, Typeface.BOLD)
        btnSubmit.background = boxDrawable(cYellow, cYellow, 22f, 0)
        btnSubmit.layoutParams = LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT,
            122
        )

        val tvToggle = TextView(this)
        tvToggle.text = "ليس لديك حساب؟ إنشاء حساب جديد"
        tvToggle.setTextColor(cYellowSoft)
        tvToggle.textSize = 13.5f
        tvToggle.gravity = Gravity.CENTER
        tvToggle.setPadding(16, 26, 16, 12)
        tvToggle.setOnClickListener(View.OnClickListener {
            isRegister = !isRegister
            if (isRegister) {
                btnSubmit.text = "إنشاء حساب"
                subTitle.text = "أنشئ حساباً جديداً لحفظ بياناتك وتحليل تجاربك"
                tvToggle.text = "لديك حساب؟ تسجيل الدخول"
            } else {
                btnSubmit.text = "تسجيل الدخول"
                subTitle.text = "تسجيل الدخول إلى حسابك ومتابعة تجاربك"
                tvToggle.text = "ليس لديك حساب؟ إنشاء حساب جديد"
            }
        })

        btnSubmit.setOnClickListener(View.OnClickListener {
            val acc = etAccount.text.toString().trim()
            val pw = etPass.text.toString().trim()

            if (acc.isEmpty() || pw.length < 4) {
                Toast.makeText(this, "أدخل اسم الحساب وكلمة مرور (4 أحرف فأكثر)", Toast.LENGTH_SHORT).show()
                return@OnClickListener
            }

            if (isRegister) {
                prefs.edit()
                    .putString("acc_name", acc)
                    .putString("acc_pass", pw)
                    .putString("current_user", acc)
                    .apply()
                Toast.makeText(this, "تم إنشاء الحساب بنجاح", Toast.LENGTH_SHORT).show()
                tvHeaderSub.text = "الحساب: " + acc + " • رادار 100K → 500K"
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
                    tvHeaderSub.text = "الحساب: " + acc + " • رادار 100K → 500K"
                    showRootScreen(screenApp)
                    switchTab("coins")
                } else {
                    Toast.makeText(this, "اسم الحساب أو كلمة المرور غير صحيحة", Toast.LENGTH_SHORT).show()
                }
            }
        })

        screenAuth.addView(logoTitle)
        screenAuth.addView(subTitle)
        screenAuth.addView(etAccount)
        screenAuth.addView(etPass)
        screenAuth.addView(btnSubmit)
        screenAuth.addView(tvToggle)
    }

    private fun buildApp(prefs: SharedPreferences) {
        screenApp = LinearLayout(this)
        screenApp.orientation = LinearLayout.VERTICAL
        screenApp.setBackgroundColor(cBlack)

        val topBar = LinearLayout(this)
        topBar.orientation = LinearLayout.HORIZONTAL
        topBar.gravity = Gravity.CENTER_VERTICAL
        topBar.setPadding(28, 22, 28, 22)
        topBar.setBackgroundColor(cCard)

        val topTextBox = LinearLayout(this)
        topTextBox.orientation = LinearLayout.VERTICAL
        topTextBox.layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)

        val topTitle = TextView(this)
        topTitle.text = "⚡ PUMP RADAR"
        topTitle.setTextColor(cYellow)
        topTitle.textSize = 18f
        topTitle.setTypeface(null, Typeface.BOLD)

        tvHeaderSub = TextView(this)
        tvHeaderSub.text = "رادار 100K → 500K"
        tvHeaderSub.setTextColor(cWhite)
        tvHeaderSub.textSize = 11.5f

        topTextBox.addView(topTitle)
        topTextBox.addView(tvHeaderSub)

        val btnGuide = Button(this)
        btnGuide.text = "التعليمات"
        btnGuide.setTextColor(cBlack)
        btnGuide.textSize = 11.5f
        btnGuide.setTypeface(null, Typeface.BOLD)
        btnGuide.background = boxDrawable(cYellow, cYellow, 16f, 0)
        val guideLp = LinearLayout.LayoutParams(LinearLayout.LayoutParams.WRAP_CONTENT, 84)
        guideLp.setMargins(0, 0, 10, 0)
        btnGuide.layoutParams = guideLp
        btnGuide.setOnClickListener(View.OnClickListener { openInstructionsDialog() })

        val btnSignOut = Button(this)
        btnSignOut.text = "خروج"
        btnSignOut.setTextColor(cWhite)
        btnSignOut.textSize = 11.5f
        btnSignOut.background = boxDrawable(cCardSoft, cBorder, 16f, 2)
        btnSignOut.layoutParams = LinearLayout.LayoutParams(LinearLayout.LayoutParams.WRAP_CONTENT, 84)
        btnSignOut.setOnClickListener(View.OnClickListener {
            prefs.edit().remove("current_user").apply()
            showRootScreen(screenAuth)
        })

        topBar.addView(topTextBox)
        topBar.addView(btnGuide)
        topBar.addView(btnSignOut)

        val bodyContainer = FrameLayout(this)
        bodyContainer.layoutParams = LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT,
            0,
            1f
        )

        buildCoinsTab()
        buildProfileTab()

        bodyContainer.addView(tabCoinsView)
        bodyContainer.addView(tabProfileView)

        val bottomBar = LinearLayout(this)
        bottomBar.orientation = LinearLayout.HORIZONTAL
        bottomBar.setPadding(20, 14, 20, 16)
        bottomBar.setBackgroundColor(cCard)

        btnNavCoins = Button(this)
        btnNavCoins.text = "🪙 العملات (Pump)"
        btnNavCoins.textSize = 13f
        btnNavCoins.setTypeface(null, Typeface.BOLD)
        val nav1Lp = LinearLayout.LayoutParams(0, 106, 1f)
        nav1Lp.setMargins(0, 0, 10, 0)
        btnNavCoins.layoutParams = nav1Lp
        btnNavCoins.setOnClickListener(View.OnClickListener { switchTab("coins") })

        btnNavProfile = Button(this)
        btnNavProfile.text = "👤 ملفي وتحليل تجاربي"
        btnNavProfile.textSize = 13f
        btnNavProfile.setTypeface(null, Typeface.BOLD)
        btnNavProfile.layoutParams = LinearLayout.LayoutParams(0, 106, 1f)
        btnNavProfile.setOnClickListener(View.OnClickListener { switchTab("profile") })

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
        tabCoinsView = ScrollView(this)
        tabCoinsView.setBackgroundColor(cBlack)

        val wrapper = LinearLayout(this)
        wrapper.orientation = LinearLayout.VERTICAL
        wrapper.setPadding(22, 16, 22, 24)

        val controlsRow = LinearLayout(this)
        controlsRow.orientation = LinearLayout.HORIZONTAL
        val ctrlLp = LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT,
            LinearLayout.LayoutParams.WRAP_CONTENT
        )
        ctrlLp.setMargins(0, 0, 0, 14)
        controlsRow.layoutParams = ctrlLp

        val btnAll = Button(this)
        btnAll.text = "الكل"
        btnAll.setTextColor(cBlack)
        btnAll.textSize = 12f
        btnAll.setTypeface(null, Typeface.BOLD)
        btnAll.background = boxDrawable(cYellow, cYellow, 16f, 0)
        val allLp = LinearLayout.LayoutParams(0, 82, 1f)
        allLp.setMargins(0, 0, 8, 0)
        btnAll.layoutParams = allLp

        val btnStrong = Button(this)
        btnStrong.text = "إشارة +80%"
        btnStrong.setTextColor(cWhite)
        btnStrong.textSize = 12f
        btnStrong.setTypeface(null, Typeface.BOLD)
        btnStrong.background = boxDrawable(cCard, cBorder, 16f, 2)
        val strongLp = LinearLayout.LayoutParams(0, 82, 1f)
        strongLp.setMargins(0, 0, 8, 0)
        btnStrong.layoutParams = strongLp

        val btnScan = Button(this)
        btnScan.text = "⚡ فحص سريع"
        btnScan.setTextColor(cYellow)
        btnScan.textSize = 12f
        btnScan.setTypeface(null, Typeface.BOLD)
        btnScan.background = boxDrawable(cCard, cYellow, 16f, 2)
        btnScan.layoutParams = LinearLayout.LayoutParams(0, 82, 1f)

        btnAll.setOnClickListener(View.OnClickListener {
            btnAll.setTextColor(cBlack)
            btnAll.background = boxDrawable(cYellow, cYellow, 16f, 0)
            btnStrong.setTextColor(cWhite)
            btnStrong.background = boxDrawable(cCard, cBorder, 16f, 2)
            renderCoins(coins)
        })

        btnStrong.setOnClickListener(View.OnClickListener {
            btnStrong.setTextColor(cBlack)
            btnStrong.background = boxDrawable(cYellow, cYellow, 16f, 0)
            btnAll.setTextColor(cWhite)
            btnAll.background = boxDrawable(cCard, cBorder, 16f, 2)
            val filtered = ArrayList<CoinItem>()
            for (c in coins) {
                if (c.score >= 80) {
                    filtered.add(c)
                }
            }
            renderCoins(filtered)
        })

        btnScan.setOnClickListener(View.OnClickListener {
            Toast.makeText(this, "تم تحديث قراءة العملات حول 100K", Toast.LENGTH_SHORT).show()
            val shuffled = ArrayList(coins)
            shuffled.shuffle()
            renderCoins(shuffled)
        })

        controlsRow.addView(btnAll)
        controlsRow.addView(btnStrong)
        controlsRow.addView(btnScan)

        coinsListContainer = LinearLayout(this)
        coinsListContainer.orientation = LinearLayout.VERTICAL

        wrapper.addView(controlsRow)
        wrapper.addView(coinsListContainer)
        tabCoinsView.addView(wrapper)
    }

    private fun renderCoins(list: List<CoinItem>) {
        coinsListContainer.removeAllViews()

        