package com.example.memehunter

import android.app.Activity
import android.app.AlertDialog
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.graphics.Color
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

class MainActivity : Activity() {

    private var screenDisclaimer: LinearLayout? = null
    private var screenAuth: LinearLayout? = null
    private var screenApp: LinearLayout? = null

    private var tabCoinsView: ScrollView? = null
    private var tabProfileView: ScrollView? = null
    private var coinsListContainer: LinearLayout? = null
    private var profileStatsContainer: LinearLayout? = null

    private var btnNavCoins: Button? = null
    private var btnNavProfile: Button? = null
    private var tvHeaderSub: TextView? = null

    private var isRegister = false

    private val coinNames = arrayOf("Golden Pepe", "Flash Yellow", "Night Pulse")
    private val coinSymbols = arrayOf("GPEPE", "FLSH", "NPULSE")
    private val coinContracts = arrayOf(
        "7xKXtg2CW87d97TXJSDpbD5jBkheTqA83TZRuJosgAsU",
        "9mNp4vR2kL8qW1zX5cVbN7mKjH3gFdSaP9oIuYtReWqA",
        "4bVc8xZ1aSdFgHjKlQwErTyUiOp987654321mNbVcXzA"
    )
    private val coinMcK = intArrayOf(118, 155, 94)
    private val coinLiqK = intArrayOf(41, 48, 27)
    private val coinScores = intArrayOf(87, 82, 71)
    private val coinNotes = arrayOf(
        "زخم شراء متصاعد وسيولة مستقرة قرب حاجز 100K.",
        "حركة نشطة وتوازن جيد بين الشراء والبيع.",
        "بداية مبكرة؛ راقب السيولة بحذر قبل اتخاذ أي خطوة."
    )

    private val trialTitles = ArrayList<String>()
    private val trialOutcomes = ArrayList<String>()
    private val trialNotes = ArrayList<String>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        trialTitles.clear()
        trialOutcomes.clear()
        trialNotes.clear()
        trialTitles.add("GPEPE (115K)")
        trialOutcomes.add("صعود إيجابي")
        trialNotes.add("الدخول بعد التأكد من ثبات السيولة كان أكثر أماناً.")

        val cBlack = Color.parseColor("#0A0A0C")
        val cCard = Color.parseColor("#141419")
        val cCardSoft = Color.parseColor("#1C1C24")
        val cBorder = Color.parseColor("#2A2A35")
        val cYellow = Color.parseColor("#FACC15")
        val cYellowSoft = Color.parseColor("#FDE047")
        val cWhite = Color.parseColor("#FFFFFF")
        val cGray = Color.parseColor("#B4B4BE")

        val prefs = getSharedPreferences("MemeHunterAppPrefs", Context.MODE_PRIVATE)

        val rootLayout = FrameLayout(this)
        rootLayout.setBackgroundColor(cBlack)

        // 1. شاشة التحذير
        val dLayout = LinearLayout(this)
        dLayout.orientation = LinearLayout.VERTICAL
        dLayout.gravity = Gravity.CENTER
        dLayout.setPadding(44, 44, 44, 44)
        dLayout.setBackgroundColor(cBlack)

        val dBadge = TextView(this)
        dBadge.text = "تحذير الانتباه وإدارة المخاطر"
        dBadge.setTextColor(cBlack)
        dBadge.textSize = 14f
        dBadge.setTypeface(null, Typeface.BOLD)
        dBadge.setPadding(28, 12, 28, 12)
        dBadge.background = makeBox(cYellow, cYellow, 30f, 0)

        val dCard = TextView(this)
        dCard.text = "اقرأ هذا التنبيه بعناية قبل المتابعة\n\n" +
                "• صعود أي عملة ميم من 100K إلى 500K غير مضمون بنسبة 100%.\n\n" +
                "• النسب المعروضة (65% - 90%) تعبّر عن قوة تطابق البيانات والزخم، وليست وعداً بالربح.\n\n" +
                "• انتبه لأموالك، راقب السيولة، ولا تدخل بما لا تتحمل خسارته؛ أنت المسؤول الأول عن قراراتك."
        dCard.setTextColor(cWhite)
        dCard.textSize = 13.5f
        dCard.setPadding(34, 34, 34, 34)
        dCard.background = makeBox(cCard, cYellow, 26f, 2)
        val dLp = LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT,
            LinearLayout.LayoutParams.WRAP_CONTENT
        )
        dLp.setMargins(0, 26, 0, 32)
        dCard.layoutParams = dLp

        val btnAccept = Button(this)
        btnAccept.text = "أنتبه للمخاطر وأوافق على الدخول"
        btnAccept.setTextColor(cBlack)
        btnAccept.textSize = 15f
        btnAccept.setTypeface(null, Typeface.BOLD)
        btnAccept.background = makeBox(cYellow, cYellow, 22f, 0)
        btnAccept.layoutParams = LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, 120)

        dLayout.addView(dBadge)
        dLayout.addView(dCard)
        dLayout.addView(btnAccept)
        screenDisclaimer = dLayout

        // 2. شاشة تسجيل الدخول
        val aLayout = LinearLayout(this)
        aLayout.orientation = LinearLayout.VERTICAL
        aLayout.gravity = Gravity.CENTER
        aLayout.setPadding(44, 44, 44, 44)
        aLayout.setBackgroundColor(cBlack)

        val logo = TextView(this)
        logo.text = "MEME RADAR"
        logo.setTextColor(cYellow)
        logo.textSize = 28f
        logo.setTypeface(null, Typeface.BOLD)
        logo.gravity = Gravity.CENTER

        val sub = TextView(this)
        sub.text = "تسجيل الدخول إلى حسابك ومتابعة تجاربك"
        sub.setTextColor(cWhite)
        sub.textSize = 13.5f
        sub.gravity = Gravity.CENTER
        val subLp = LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT,
            LinearLayout.LayoutParams.WRAP_CONTENT
        )
        subLp.setMargins(0, 10, 0, 34)
        sub.layoutParams = subLp

        val etAccount = EditText(this)
        etAccount.hint = "اسم الحساب أو البريد الإلكتروني"
        etAccount.setHintTextColor(cGray)
        etAccount.setTextColor(cWhite)
        etAccount.textSize = 14f
        etAccount.inputType = InputType.TYPE_TEXT_VARIATION_EMAIL_ADDRESS
        etAccount.setPadding(30, 26, 30, 26)
        etAccount.background = makeBox(cCard, cBorder, 20f, 2)
        val accLp = LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT,
            LinearLayout.LayoutParams.WRAP_CONTENT
        )
        accLp.setMargins(0, 0, 0, 18)
        etAccount.layoutParams = accLp

        val etPass = EditText(this)
        etPass.hint = "كلمة المرور"
        etPass.setHintTextColor(cGray)
        etPass.setTextColor(cWhite)
        etPass.textSize = 14f
        etPass.inputType = InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_PASSWORD
        etPass.setPadding(30, 26, 30, 26)
        etPass.background = makeBox(cCard, cBorder, 20f, 2)
        val passLp = LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT,
            LinearLayout.LayoutParams.WRAP_CONTENT
        )
        passLp.setMargins(0, 0, 0, 28)
        etPass.layoutParams = passLp

        val btnSubmit = Button(this)
        btnSubmit.text = "تسجيل الدخول"
        btnSubmit.setTextColor(cBlack)
        btnSubmit.textSize = 15f
        btnSubmit.setTypeface(null, Typeface.BOLD)
        btnSubmit.background = makeBox(cYellow, cYellow, 22f, 0)
        btnSubmit.layoutParams = LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, 120)

        val tvToggle = TextView(this)
        tvToggle.text = "ليس لديك حساب؟ إنشاء حساب جديد"
        tvToggle.setTextColor(cYellowSoft)
        tvToggle.textSize = 13.5f
        tvToggle.gravity = Gravity.CENTER
        tvToggle.setPadding(16, 24, 16, 12)

        aLayout.addView(logo)
        aLayout.addView(sub)
        aLayout.addView(etAccount)
        aLayout.addView(etPass)
        aLayout.addView(btnSubmit)
        aLayout.addView(tvToggle)
        screenAuth = aLayout

        // 3. التطبيق الرئيسي (خانتان فقط في الأسفل)
        val mainLayout = LinearLayout(this)
        mainLayout.orientation = LinearLayout.VERTICAL
        mainLayout.setBackgroundColor(cBlack)

        val topBar = LinearLayout(this)
        topBar.orientation = LinearLayout.HORIZONTAL
        topBar.gravity = Gravity.CENTER_VERTICAL
        topBar.setPadding(26, 20, 26, 20)
        topBar.setBackgroundColor(cCard)

        val titleBox = LinearLayout(this)
        titleBox.orientation = LinearLayout.VERTICAL
        titleBox.layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)

        val topTitle = TextView(this)
        topTitle.text = "PUMP RADAR"
        topTitle.setTextColor(cYellow)
        topTitle.textSize = 18f
        topTitle.setTypeface(null, Typeface.BOLD)

        val hSub = TextView(this)
        hSub.text = "رادار 100K -> 500K"
        hSub.setTextColor(cWhite)
        hSub.textSize = 11.5f
        tvHeaderSub = hSub

        titleBox.addView(topTitle)
        titleBox.addView(hSub)

        val btnGuide = Button(this)
        btnGuide.text = "التعليمات"
        btnGuide.setTextColor(cBlack)
        btnGuide.textSize = 11.5f
        btnGuide.setTypeface(null, Typeface.BOLD)
        btnGuide.background = makeBox(cYellow, cYellow, 16f, 0)
        val gLp = LinearLayout.LayoutParams(LinearLayout.LayoutParams.WRAP_CONTENT, 82)
        gLp.setMargins(0, 0, 10, 0)
        btnGuide.layoutParams = gLp

        val btnLogout = Button(this)
        btnLogout.text = "خروج"
        btnLogout.setTextColor(cWhite)
        btnLogout.textSize = 11.5f
        btnLogout.background = makeBox(cCardSoft, cBorder, 16f, 2)
        btnLogout.layoutParams = LinearLayout.LayoutParams(LinearLayout.LayoutParams.WRAP_CONTENT, 82)

        topBar.addView(titleBox)
        topBar.addView(btnGuide)
        topBar.addView(btnLogout)

        val bodyFrame = FrameLayout(this)
        bodyFrame.layoutParams = LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, 0, 1f)

        // خانة 1: العملات (Pump)
        val cScroll = ScrollView(this)
        cScroll.setBackgroundColor(cBlack)
        val cWrapper = LinearLayout(this)
        cWrapper.orientation = LinearLayout.VERTICAL
        cWrapper.setPadding(22, 16, 22, 24)

        val fRow = LinearLayout(this)
        fRow.orientation = LinearLayout.HORIZONTAL
        val fLp = LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT)
        fLp.setMargins(0, 0, 0, 14)
        fRow.layoutParams = fLp

        val btnAll = Button(this)
        btnAll.text = "الكل"
        btnAll.setTextColor(cBlack)
        btnAll.textSize = 12f
        btnAll.setTypeface(null, Typeface.BOLD)
        btnAll.background = makeBox(cYellow, cYellow, 16f, 0)
        val b1Lp = LinearLayout.LayoutParams(0, 82, 1f)
        b1Lp.setMargins(0, 0, 8, 0)
        btnAll.layoutParams = b1Lp

        val btnHigh = Button(this)
        btnHigh.text = "إشارة +80%"
        btnHigh.setTextColor(cWhite)
        btnHigh.textSize = 12f
        btnHigh.setTypeface(null, Typeface.BOLD)
        btnHigh.background = makeBox(cCard, cBorder, 16f, 2)
        val b2Lp = LinearLayout.LayoutParams(0, 82, 1f)
        b2Lp.setMargins(0, 0, 8, 0)
        btnHigh.layoutParams = b2Lp

        val btnScan = Button(this)
        btnScan.text = "فحص سريع"
        btnScan.setTextColor(cYellow)
        btnScan.textSize = 12f
        btnScan.setTypeface(null, Typeface.BOLD)
        btnScan.background = makeBox(cCard, cYellow, 16f, 2)
        btnScan.layoutParams = LinearLayout.LayoutParams(0, 82, 1f)

        fRow.addView(btnAll)
        fRow.addView(btnHigh)
        fRow.addView(btnScan)

        val listBox = LinearLayout(this)
        listBox.orientation = LinearLayout.VERTICAL
        coinsListContainer = listBox

        cWrapper.addView(fRow)
        cWrapper.addView(listBox)
        cScroll.addView(cWrapper)
        tabCoinsView = cScroll

        // خانة 2: ملفي الشخصي وتحليل التجارب
        val pScroll = ScrollView(this)
        pScroll.setBackgroundColor(cBlack)
        val pBox = LinearLayout(this)
        pBox.orientation = LinearLayout.VERTICAL
        pBox.setPadding(22, 18, 22, 28)
        profileStatsContainer = pBox
        pScroll.addView(pBox)
        tabProfileView = pScroll

        bodyFrame.addView(cScroll)
        bodyFrame.addView(pScroll)

        // الشريط السفلي (خانتين فقط)
        val bottomBar = LinearLayout(this)
        bottomBar.orientation = LinearLayout.HORIZONTAL
        bottomBar.setPadding(20, 14, 20, 16)
        bottomBar.setBackgroundColor(cCard)

        val nav1 = Button(this)
        nav1.text = "العملات (Pump)"
        nav1.textSize = 13f
        nav1.setTypeface(null, Typeface.BOLD)
        val n1Lp = LinearLayout.LayoutParams(0, 104, 1f)
        n1Lp.setMargins(0, 0, 10, 0)
        nav1.layoutParams = n1Lp
        btnNavCoins = nav1

        val nav2 = Button(this)
        nav2.text = "ملفي وتحليل تجاربي"
        nav2.textSize = 13f
        nav2.setTypeface(null, Typeface.BOLD)
        nav2.layoutParams = LinearLayout.LayoutParams(0, 104, 1f)
        btnNavProfile = nav2

        bottomBar.addView(nav1)
        bottomBar.addView(nav2)

        mainLayout.addView(topBar)
        mainLayout.addView(bodyFrame)
        mainLayout.addView(bottomBar)
        screenApp = mainLayout

        rootLayout.addView(dLayout)
        rootLayout.addView(aLayout)
        rootLayout.addView(mainLayout)

        // الأحداث
        btnAccept.setOnClickListener(View.OnClickListener {
            prefs.edit().putBoolean("accepted_risk", true).apply()
            showRoot(2)
        })

        tvToggle.setOnClickListener(View.OnClickListener {
            isRegister = !isRegister
            if (isRegister) {
                btnSubmit.text = "إنشاء حساب"
                sub.text = "أنشئ حساباً جديداً لحفظ بياناتك وتحليل تجاربك"
                tvToggle.text = "لديك حساب؟ تسجيل الدخول"
            } else {
                btnSubmit.text = "تسجيل الدخول"
                sub.text = "تسجيل الدخول إلى حسابك ومتابعة تجاربك"
                tvToggle.text = "ليس لديك حساب؟ إنشاء حساب جديد"
            }
        })

        btnSubmit.setOnClickListener(View.OnClickListener {
            val acc = etAccount.text.toString().trim()
            val pw = etPass.text.toString().trim()
            if (acc.isEmpty() || pw.length < 4) {
                Toast.makeText(this, "أدخل الحساب وكلمة مرور (4 أحرف فأكثر)", Toast.LENGTH_SHORT).show()
            } else {
                if (isRegister) {
                    prefs.edit().putString("acc_name", acc).putString("acc_pass", pw).putString("current_user", acc).apply()
                    Toast.makeText(this, "تم إنشاء الحساب بنجاح", Toast.LENGTH_SHORT).show()
                } else {
                    val savedAcc = prefs.getString("acc_name", null)
                    val savedPass = prefs.getString("acc_pass", null)
                    if (savedAcc != null && (acc != savedAcc || pw != savedPass)) {
                        Toast.makeText(this, "اسم الحساب أو كلمة المرور غير صحيحة", Toast.LENGTH_SHORT).show()
                        return@OnClickListener
                    }
                    if (savedAcc == null) {
                        prefs.edit().putString("acc_name", acc).putString("acc_pass", pw).apply()
                    }
                    prefs.edit().putString("current_user", acc).apply()
                }
                tvHeaderSub?.text = "الحساب: " + acc + " • 100K -> 500K"
                showRoot(3)
                selectTab(1, cBlack, cCard, cCardSoft, cBorder, cYellow, cWhite)
            }
        })

        btnGuide.setOnClickListener(View.OnClickListener {
            val b = AlertDialog.Builder(this)
            b.setTitle("التعليمات وتنبيه الانتباه")
            b.setMessage(
                "1. خانة (العملات): تعرض العملات المرصودة حول 100K نحو هدف 500K مع أزرار فلترة ونسخ عقد مباشر.\n\n" +
                        "2. خانة (ملفي وتحليل تجاربي): تراجع تجاربك وملاحظاتك لتحسين انضباطك.\n\n" +
                        "3. تحذير: الصعود غير مضمون بنسبة 100%، والانتباه لأموالك مسؤوليتك الكاملة."
            )
            b.setPositiveButton("فهمت", null)
            b.show()
        })

        btnLogout.setOnClickListener(View.OnClickListener {
            prefs.edit().remove("current_user").apply()
            showRoot(2)
        })

        nav1.setOnClickListener(View.OnClickListener {
            selectTab(1, cBlack, cCard, cCardSoft, cBorder, cYellow, cWhite)
        })

        nav2.setOnClickListener(View.OnClickListener {
            selectTab(2, cBlack, cCard, cCardSoft, cBorder, cYellow, cWhite)
        })

        btnAll.setOnClickListener(View.OnClickListener {
            btnAll.setTextColor(cBlack)
            btnAll.background = makeBox(cYellow, cYellow, 16f, 0)
            btnHigh.setTextColor(cWhite)
            btnHigh.background = makeBox(cCard, cBorder, 16f, 2)
            renderCoinsList(false, cBlack, cCard, cBorder, cYellow, cYellowSoft, cWhite, cGray)
        })

        btnHigh.setOnClickListener(View.OnClickListener {
            btnHigh.setTextColor(cBlack)
            btnHigh.background = makeBox(cYellow, cYellow, 16f, 0)
            btnAll.setTextColor(cWhite)
            btnAll.background = makeBox(cCard, cBorder, 16f, 2)
            renderCoinsList(true, cBlack, cCard, cBorder, cYellow, cYellowSoft, cWhite, cGray)
        })

        btnScan.setOnClickListener(View.OnClickListener {
            Toast.makeText(this, "تم تحديث قراءة العملات حول 100K", Toast.LENGTH_SHORT).show()
            renderCoinsList(false, cBlack, cCard, cBorder, cYellow, cYellowSoft, cWhite, cGray)
        })

        val accepted = prefs.getBoolean("accepted_risk", false)
        val user = prefs.getString("current_user", null)
        if (!accepted) {
            showRoot(1)
        } else if (user == null || user.isEmpty()) {
            showRoot(2)
        } else {
            tvHeaderSub?.text = "الحساب: " + user + " • 100K -> 500K"
            showRoot(3)
            selectTab(1, cBlack, cCard, cCardSoft, cBorder, cYellow, cWhite)
        }

        setContentView(rootLayout)
    }

    private fun showRoot(which: Int) {
        screenDisclaimer?.visibility = if (which == 1) View.VISIBLE else View.GONE
        screenAuth?.visibility = if (which == 2) View.VISIBLE else View.GONE
        screenApp?.visibility = if (which == 3) View.VISIBLE else View.GONE
    }

    private fun selectTab(
        tabNum: Int,
        cBlack: Int,
        cCard: Int,
        cCardSoft: Int,
        cBorder: Int,
        cYellow: Int,
        cWhite: Int
    ) {
        val cYellowSoft = Color.parseColor("#FDE047")
        val cGray = Color.parseColor("#B4B4BE")
        if (tabNum == 1) {
            tabCoinsView?.visibility = View.VISIBLE
            tabProfileView?.visibility = View.GONE
            btnNavCoins?.setTextColor(cBlack)
            btnNavCoins?.background = makeBox(cYellow, cYellow, 20f, 0)
            btnNavProfile?.setTextColor(cWhite)
            btnNavProfile?.background = makeBox(cCardSoft, cBorder, 20f, 2)
            renderCoinsList(false, cBlack, cCard, cBorder, cYellow, cYellowSoft, cWhite, cGray)
        } else {
            tabCoinsView?.visibility = View.GONE
            tabProfileView?.visibility = View.VISIBLE
            btnNavProfile?.setTextColor(cBlack)
            btnNavProfile?.background = makeBox(cYellow, cYellow, 20f, 0)
            btnNavCoins?.setTextColor(cWhite)
            btnNavCoins?.background = makeBox(cCardSoft, cBorder, 20f, 2)
            renderProfileSection(cBlack, cCard, cBorder, cYellow, cWhite, cGray)
        }
    }

    private fun renderCoinsList(
        onlyHigh: Boolean,
        cBlack: Int,
        cCard: Int,
        cBorder: Int,
        cYellow: Int,
        cYellowSoft: Int,
        cWhite: Int,
        cGray: Int
    ) {
        val box = coinsListContainer ?: return
        box.removeAllViews()

        for (i in coinNames.indices) {
         