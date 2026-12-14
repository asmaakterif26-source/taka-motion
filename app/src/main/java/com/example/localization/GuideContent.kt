package com.example.localization

import com.example.data.local.AppLanguage

enum class HelpTopic {
    HOME,
    TRANSACTIONS,
    CALENDAR,
    STATISTICS,
    SAVINGS,
    PROFILE,
    SMART_TOOLS_HUB,
    CALCULATOR,
    BUDGET_PLANNER,
    LOAN_EMI,
    BILL_REMINDERS,
    SAVINGS_GROWTH,
    CASH_COUNTER,
    DENA_PAONA,
    SAVINGS_CHALLENGE,
    DISCOUNT_VAT_PROFIT,
    RECURRING,
    GUIDE
}

data class GuideToolEntry(
    val topic: HelpTopic,
    val title: String,
    val whatItDoes: String,
    val whenToUse: String,
    val howToUseSteps: List<String>,
    val exampleText: String,
    val routeId: String? = null
)

data class GuideHabitStep(
    val stepNumber: Int,
    val title: String,
    val detail: String
)

data class GuideMistakeFix(
    val problem: String,
    val solution: String
)

data class CoachMarkStep(
    val title: String,
    val body: String
)

object GuideContent {

    fun overviewBullets(lang: AppLanguage): List<Pair<String, String>> = if (lang == AppLanguage.BENGALI) {
        listOf(
            "হোম ড্যাশবোর্ড" to "আপনার আসল ব্যালেন্স, আজকের আয়-খরচ-নিট ও দ্রুত এন্ট্রি বাটন।",
            "লেনদেন ও ক্যালেন্ডার" to "তালিকা বা ক্যালেন্ডার ভিউতে তারিখ ধরে লাভ-ক্ষতি ও বিল দেখুন।",
            "পরিসংখ্যান ও গ্রাফ" to "সপ্তাহ, মাস ও বছরের লাভ-ক্ষতির বার গ্রাফ ও মোট ধারা।",
            "সঞ্চয় লক্ষ্য" to "লক্ষ্য তৈরি, টাকা জমা ও প্রয়োজনে ওয়ালেটে ফেরত (Withdraw) নিন।",
            "১১টি স্মার্ট টুল" to "ক্যালকুলেটর, বাজেট, বিল, ইএমআই, ছাড়/ভ্যাট/লাভ ও অটো লেনদেন।",
            "প্রোফাইল ও একাধিক ব্যবহারকারী" to "ভিন্ন ভিন্ন ব্যক্তির জন্য আলাদা প্রোফাইল, নিজস্ব পিন লক ও JSON/CSV ব্যাকআপ।"
        )
    } else {
        listOf(
            "Home Dashboard" to "Live Total Balance, Today's Income/Expense/Net, and quick entry shortcuts.",
            "Transactions & Calendar" to "Switch List | Calendar to inspect daily profit, loss, and bills by date.",
            "Statistics & Profit Graph" to "Week, Month & Year Profit/Loss bars, cumulative gold line, and donut chart.",
            "Savings Goals" to "Save toward targets and Withdraw back to your wallet anytime.",
            "10 Tools + Guide" to "Calculator, Budget, Bills, Loan EMI, Discount/VAT/Profit, Recurring & more.",
            "Multi-Profile & Safety" to "Separate profiles for different users, per-profile 4-digit PIN lock & JSON/CSV backups."
        )
    }

    fun dailyHabitSteps(lang: AppLanguage): List<GuideHabitStep> = if (lang == AppLanguage.BENGALI) {
        listOf(
            GuideHabitStep(1, "প্রারম্ভিক ব্যালেন্স দিন", "প্রথম দিন 'টাকা যোগ করুন' দিয়ে হাতে বা ব্যাংকে থাকা বর্তমান টাকা লিখুন।"),
            GuideHabitStep(2, "আয় বনাম টাকা যোগ পার্থক্য", "বেতন বা ব্যবসার লাভ লিখুন 'আয় যোগ'-এ। শুধু নিজের টাকা জমাতে লিখুন 'টাকা যোগ'-এ—এতে লাভের গ্রাফ বিকৃত হবে না।"),
            GuideHabitStep(3, "প্রতিদিনের খরচ লিখুন", "বাজার, রিকশা বা বিল খরচ হলে 'খরচ যোগ' দিন (সর্বোচ্চ ২ দশমিক ঘর, যেমন ২৫০.৫০)।"),
            GuideHabitStep(4, "আজকের নিট দেখুন", "হোম স্ক্রিনের আজকের আয়, খরচ ও নিট দেখে দিনের অবস্থা বুঝুন।"),
            GuideHabitStep(5, "ক্যালেন্ডার যাচাই করুন", "লেনদেন > ক্যালেন্ডার ট্যাবে সবুজ (লাভ) আর লাল (ক্ষতি) দিন দেখুন। যেকোনো তারিখে ট্যাপ করে এন্ট্রি দিন।"),
            GuideHabitStep(6, "বিল, ইএমআই ও অটো নিয়ম", "বেতন, ভাড়া বা লোনের কিস্তি অটো লেনদেনে রাখলে প্রতি মাসে হিসাব নিজে থেকেই হয়ে যাবে।"),
            GuideHabitStep(7, "ব্যাকআপ ও নিরাপত্তা", "তথ্য সুরক্ষিত রাখতে মাঝে মাঝে প্রোফাইল থেকে JSON বা CSV ব্যাকআপ সংরক্ষণ করুন।")
        )
    } else {
        listOf(
            GuideHabitStep(1, "Add Opening Balance", "On Day 1, tap Add Money to record cash or bank money you already hold."),
            GuideHabitStep(2, "Income vs Add Money", "Use Add Income for salary or profit so Statistics & Calendar track true Profit. Use Add Money when moving cash you already own."),
            GuideHabitStep(3, "Record Daily Expenses", "Log groceries, transport, or bills with Add Expense using clean numbers."),
            GuideHabitStep(4, "Check Today's Net", "Review Today In, Today Out, and Today Net right on the Home dashboard."),
            GuideHabitStep(5, "Check Calendar View", "Open Transactions > Calendar to spot green Profit days and red Loss days. Tap any date to add or edit entries."),
            GuideHabitStep(6, "Automate Bills, EMI & Recurring", "Set monthly bills, Loan EMI auto-pay, or salary in Recurring so due items post automatically."),
            GuideHabitStep(7, "Backups & Safety", "Export JSON backups or CSV spreadsheets anytime from Profile to keep your records safe.")
        )
    }

    fun mistakesAndFixes(lang: AppLanguage): List<GuideMistakeFix> = if (lang == AppLanguage.BENGALI) {
        listOf(
            GuideMistakeFix("ভুল অঙ্ক লিখে ফেলেছেন?", "লেনদেনটির ওপর ট্যাপ করুন এবং 'সম্পাদনা' করে ঠিক পরিমাণ বা তারিখ সংরক্ষণ করুন।"),
            GuideMistakeFix("ব্যালেন্স মিলছে না মনে হচ্ছে?", "সূত্র: মোট ব্যালেন্স = টাকা যোগ + আয় - খরচ। লেনদেন তালিকায় প্রতিটি এন্ট্রি দেখে নিন।"),
            GuideMistakeFix("ফোন পরিবর্তন করছেন?", "পুরোনো ফোনে প্রোফাইল > JSON ব্যাকআপ নিন এবং নতুন ফোনে JSON রিস্টোর করুন।")
        )
    } else {
        listOf(
            GuideMistakeFix("Entered the wrong amount or date?", "Tap the transaction row in Home or Transactions, update the amount or date, and press Save."),
            GuideMistakeFix("Balance looks different?", "Formula: Balance = Add Money + Income - Expense. Review your entries in Transactions."),
            GuideMistakeFix("Switching to a new phone?", "Export a JSON Backup in Profile and restore it with Restore JSON on your new phone.")
        )
    }

    fun coachMarkSteps(lang: AppLanguage): List<CoachMarkStep> = if (lang == AppLanguage.BENGALI) {
        listOf(
            CoachMarkStep("আপনার আসল ব্যালেন্স", "এখানে মোট ব্যালেন্স ও আজকের আয়-খরচ-নিট একসাথে দেখা যায়।"),
            CoachMarkStep("৩টি দ্রুত বাটন", "টাকা যোগ, আয় যোগ বা খরচ যোগ—যেকোনো ট্যাপে নোট অ্যানিমেশনসহ সাথে সাথে হিসাব যোগ করুন।"),
            CoachMarkStep("ক্যালেন্ডার ও লাভের গ্রাফ", "লেনদেন ট্যাবে তালিকা ও ক্যালেন্ডার, আর পরিসংখ্যান ট্যাবে সপ্তাহ/মাস/বছরের লাভ-ক্ষতির গ্রাফ পাবেন।"),
            CoachMarkStep("১১টি টুল ও '?' সাহায্য", "হোমের স্মার্ট টুলস বা উপরের '?' আইকনে ট্যাপ করলে প্রতি স্ক্রিনের বাংলা নির্দেশিকা পাবেন।")
        )
    } else {
        listOf(
            CoachMarkStep("Live Balance & Today Net", "Your real Balance starts at ৳0 and updates live with Today's Income, Expense, and Net."),
            CoachMarkStep("3 Quick Actions", "Use Add Money, Add Income, or Add Expense to log cash and earnings immediately."),
            CoachMarkStep("Calendar & Profit Graphs", "Switch List | Calendar in Transactions, and view Week/Month/Year Profit graphs in Statistics."),
            CoachMarkStep("10 Smart Tools & '?' Help", "Open Smart Tools from Home, and tap '?' on any screen anytime for instant guidance.")
        )
    }

    fun allEntries(lang: AppLanguage): List<GuideToolEntry> = if (lang == AppLanguage.BENGALI) {
        listOf(
            GuideToolEntry(
                topic = HelpTopic.CALCULATOR,
                title = "ক্যালকুলেটর",
                whatItDoes = "দৈনিক বাজার বা ব্যবসার দ্রুত হিসাব করে সরাসরি খরচ বা আয়ে বসায়।",
                whenToUse = "একসাথে অনেকগুলো জিনিসের দাম যোগ বা শতাংশ (%) হিসাব করার সময়।",
                howToUseSteps = listOf("সংখ্যা, ব্র্যাকেট () ও % দিয়ে হিসাব করুন।", "'=' চেপে চূড়ান্ত ফল দেখুন।", "'খরচ হিসেবে যোগ' বা 'আয় হিসেবে যোগ' চাপুন।"),
                exampleText = "উদাহরণ: (500 + 250) - 10% = 675 -> এক ট্যাপে ৬৭৫ টাকা খরচে যোগ।",
                routeId = "calculator"
            ),
            GuideToolEntry(
                topic = HelpTopic.BUDGET_PLANNER,
                title = "বাজেট প্ল্যানার",
                whatItDoes = "প্রতিটি খাতে মাসিক খরচের সীমা ঠিক রাখে ও ৮০% বা ১০০% ছাড়ালে সতর্ক করে।",
                whenToUse = "মাসের শুরুতে খাবার, যাতায়াত বা বিলের সীমা নির্ধারণ করতে।",
                howToUseSteps = listOf("প্রতিটি ক্যাটাগরিতে মাসিক সীমা বসান।", "সবুজ (<৮০%), কমলা (৮০%+) ও লাল (>১০০%) রঙ দেখুন।", "বাজেট ছাড়ালে খরচ নিয়ন্ত্রণ করুন।"),
                exampleText = "উদাহরণ: খাবার বাজেট ৮,০০০ টাকা, খরচ ৬,৮০০ হলে কমলা সতর্কতা দেখাবে।",
                routeId = "budget"
            ),
            GuideToolEntry(
                topic = HelpTopic.LOAN_EMI,
                title = "লোন ইএমআই (স্বয়ংক্রিয় হিসাব)",
                whatItDoes = "মাসিক কিস্তি ও সুদ বের করে এবং এক ট্যাপে খরচে যোগ বা মাসিক অটো-পে নিয়ম বানায়।",
                whenToUse = "ব্যাংক লোন, বাইক বা ব্যবসার কিস্তি নেওয়ার আগে ও পরিশোধের সময়।",
                howToUseSteps = listOf("ঋণের পরিমাণ, সুদের হার ও মাস লিখুন।", "স্লাইডার বা ইনপুটে মাসিক EMI ও মোট সুদ দেখুন।", "'১ মাসের কিস্তি খরচে যোগ' বা 'মাসিক অটো-পে চালু' চাপুন।"),
                exampleText = "উদাহরণ: ১,০০,০০০ টাকা ঋণে ১২% সুদে ১২ মাসে কিস্তি ৳৮,৮৮৫ অটো খরচে যুক্ত হবে।",
                routeId = "emi"
            ),
            GuideToolEntry(
                topic = HelpTopic.BILL_REMINDERS,
                title = "বিল রিমাইন্ডার",
                whatItDoes = "বিদ্যুৎ, ইন্টারনেট ও বাসাভাড়ার তারিখ মনে রাখে এবং ক্যালেন্ডারে দেখায়।",
                whenToUse = "প্রতি মাসে নির্ধারিত তারিখের বিল সময়মতো পরিশোধ করতে।",
                howToUseSteps = listOf("বিলের নাম, পরিমাণ ও তারিখ (১-৩১) যোগ করুন।", "সময় হলে 'পরিশোধিত' বোতাম চাপুন।", "বিল স্বয়ংক্রিয়ভাবে বিলের খরচে যুক্ত হয়ে যাবে।"),
                exampleText = "উদাহরণ: ওয়াইফাই ১,২০০ টাকা (১০ তারিখ) -> এক ট্যাপে পরিশোধিত।",
                routeId = "bills"
            ),
            GuideToolEntry(
                topic = HelpTopic.SAVINGS_GROWTH,
                title = "সঞ্চয় বৃদ্ধি (আনুমানিক)",
                whatItDoes = "মাসিক জমা ও সুদের হারে কয়েক বছরে সঞ্চয় কত বাড়বে তার আনুমানিক হিসাব দেখায়।",
                whenToUse = "ডিপিএস বা দীর্ঘমেয়াদি সঞ্চয় পরিকল্পনা করতে।",
                howToUseSteps = listOf("প্রাথমিক জমা, মাসিক জমা, হার ও বছর দিন।", "নিচে মোট বিনিয়োগ ও অর্জিত মুনাফা দেখুন।", "বছরভিত্তিক তালিকা থেকে প্রবৃদ্ধি তুলনা করুন।"),
                exampleText = "উদাহরণ: মাসে ৩,০০০ টাকা করে ৫ বছরে ৮% হারে ~৳২.২০ লক্ষ আনুমানিক সঞ্চয়।",
                routeId = "growth"
            ),
            GuideToolEntry(
                topic = HelpTopic.CASH_COUNTER,
                title = "নোট গণনা (ক্যাশ কাউন্টার)",
                whatItDoes = "৳১০০০ থেকে ৳১০ টাকার নোট গুনে মোট টাকা বের করে ওয়ালেটে যোগ করে।",
                whenToUse = "দোকানের ক্যাশ বা মানিব্যাগের নগদ টাকা গোনার সময়।",
                howToUseSteps = listOf("প্রতিটি নোটের পাশে + বা সংখ্যা লিখুন।", "মোট টাকার পরিমাণ সাথে সাথে দেখে নিন।", "'ব্যালেন্সে এই টাকা যোগ করুন' চাপুন।"),
                exampleText = "উদাহরণ: ৫টি ৳১০০০ + ৪টি ৳৫০০ = ৳৭,০০০ সরাসরি ওয়ালেটে যোগ।",
                routeId = "cash_counter"
            ),
            GuideToolEntry(
                topic = HelpTopic.DENA_PAONA,
                title = "দেনা-পাওনা",
                whatItDoes = "কে আপনার কাছে টাকা পাবে এবং আপনি কার কাছে পাবেন তা আলাদা রাখে।",
                whenToUse = "বন্ধু, আত্মীয় বা ব্যবসার বাকি হিসাব রাখতে।",
                howToUseSteps = listOf("'আমি পাবো' বা 'আমাকে দিতে হবে' বেছে এন্ট্রি দিন।", "আংশিক জমা বা সম্পূর্ণ নিষ্পত্তি লগ করুন।", "বকেয়া ও নিষ্পত্তি ফিল্টার দিয়ে সহজে খুঁজুন।"),
                exampleText = "উদাহরণ: রহিম ৩,৫০০ টাকা থেকে ১,০০০ ফেরত দিলে বাকি ২,৫০০ স্বয়ংক্রিয়ভাবে দেখাবে।",
                routeId = "dena_paona"
            ),
            GuideToolEntry(
                topic = HelpTopic.SAVINGS_CHALLENGE,
                title = "সঞ্চয় চ্যালেঞ্জ",
                whatItDoes = "৩০ দিন বা ৫২ সপ্তাহের গ্রিডে ধাপে ধাপে টাকা জমানোর অভ্যাস তৈরি করে।",
                whenToUse = "প্রতিদিন বা প্রতি সপ্তাহে ছোট অঙ্ক জমিয়ে বড় তহবিল করতে।",
                howToUseSteps = listOf("৩০ দিন বা ৫২ সপ্তাহ বেছে নিন ও শুরুর টাকা দিন।", "চাইলে একটি সঞ্চয় লক্ষ্যের সাথে লিংক করুন।", "প্রতি দিন টাকা জমিয়ে বক্সে টিক দিন।"),
                exampleText = "উদাহরণ: ৩০ দিনে ১০০ টাকা করে জমিয়ে সহজে ৪৬,৫০০ টাকা সঞ্চয়।",
                routeId = "challenge"
            ),
            GuideToolEntry(
                topic = HelpTopic.DISCOUNT_VAT_PROFIT,
                title = "ছাড়, ভ্যাট ও লাভ (স্বয়ংক্রিয়)",
                whatItDoes = "ডিসকাউন্ট, ভ্যাট যোগ/বাদ এবং লাভের মার্জিন হিসাব করে সরাসরি খরচ বা আয়ে যোগ করে।",
                whenToUse = "কেনাকাটায় ছাড়, বিলে ভ্যাট বা ব্যবসার পণ্যে লাভ বের করতে।",
                howToUseSteps = listOf("ছাড়, ভ্যাট বা লাভ ট্যাব বেছে নিন।", "দাম ও শতাংশ দিলে ফলাফল স্বয়ংক্রিয়ভাবে আসবে।", "'চূড়ান্ত দাম খরচে যোগ' বা 'লাভ আয়ে যোগ' ট্যাপ করুন।"),
                exampleText = "উদাহরণ: ক্রয় ২,০০০ ও বিক্রয় ২,৬০০ -> ৳৬০০ লাভ (৩০%) এক ট্যাপে আয়ে যোগ।",
                routeId = "discount_vat_profit"
            ),
            GuideToolEntry(
                topic = HelpTopic.RECURRING,
                title = "অটো লেনদেন (Recurring)",
                whatItDoes = "বেতন, বাসাভাড়া বা ইএমআই নির্ধারিত তারিখে স্বয়ংক্রিয়ভাবে ওয়ালেটে যোগ করে।",
                whenToUse = "প্রতিদিন, সপ্তাহে বা মাসে নিয়মিত আসা আয় ও খরচ অটো করতে।",
                howToUseSteps = listOf("শিরোনাম, পরিমাণ, আয়/খরচ ও সময়কাল দিন।", "অ্যাপ খুললেই সময় হওয়া নিয়ম নিজে থেকেই পোস্ট হয়।", "চাইলে 'এখনই চালাও' দিয়ে তাৎক্ষণিক চেক করুন।"),
                exampleText = "উদাহরণ: প্রতি মাসের ১ তারিখে ৳৪০,০০০ বেতন নিজে থেকেই আয়ে যুক্ত হবে।",
                routeId = "recurring"
            ),
            GuideToolEntry(
                topic = HelpTopic.HOME,
                title = "হোম, ক্যালেন্ডার ও পরিসংখ্যান",
                whatItDoes = "সব হিসাবের মূল ছবি, দৈনিক লাভ-ক্ষতির ক্যালেন্ডার এবং সপ্তাহ/মাস/বছরের গ্রাফ দেখায়।",
                whenToUse = "প্রতিদিন সারসংক্ষেপ ও মাস শেষে লাভ-ক্ষতি পর্যালোচনা করতে।",
                howToUseSteps = listOf("হোম থেকে ৩টি বাটনে লেনদেন যোগ করুন।", "লেনদেন ট্যাবে 'তালিকা | ক্যালেন্ডার' বদলান।", "পরিসংখ্যানে সপ্তাহ, মাস বা বছর ধরে লাভের গ্রাফ দেখুন।"),
                exampleText = "সূত্র: ব্যালেন্স = টাকা যোগ + আয় - খরচ। আর লাভ = আয় - খরচ।"
            )
        )
    } else {
        listOf(
            GuideToolEntry(
                topic = HelpTopic.CALCULATOR,
                title = "Calculator",
                whatItDoes = "Evaluates math with parentheses () & %, then posts directly to Expense or Income.",
                whenToUse = "Totaling shopping receipts, commissions, or multi-item invoices.",
                howToUseSteps = listOf("Enter digits, (), or % on the keypad.", "Tap '=' to compute and save in recent history.", "Tap 'Use as expense' or 'Use as income' to post."),
                exampleText = "Example: (500 + 250) - 10% = 675 -> 1 tap logs ৳675 expense.",
                routeId = "calculator"
            ),
            GuideToolEntry(
                topic = HelpTopic.BUDGET_PLANNER,
                title = "Budget Planner",
                whatItDoes = "Sets monthly spending caps per category and warns at 80% (orange) and 100%+ (red).",
                whenToUse = "At the start of every month to control Food, Transport, Shopping, and Bills.",
                howToUseSteps = listOf("Tap any category limit to adjust its monthly target.", "Watch progress bars change from green to orange (80%+) or red (>100%).", "Cut back early when a category enters orange."),
                exampleText = "Example: Food limit ৳8,000 shows an orange warning badge once you pass ৳6,400.",
                routeId = "budget"
            ),
            GuideToolEntry(
                topic = HelpTopic.LOAN_EMI,
                title = "Loan EMI (Auto-Post)",
                whatItDoes = "Computes monthly EMI & interest split, logs 1 EMI to Expense, or creates an auto-pay recurring rule.",
                whenToUse = "Planning a loan or automating monthly EMI deductions into your accounts.",
                howToUseSteps = listOf("Enter loan amount, yearly rate %, and months.", "Review monthly EMI, principal vs interest ratio, and total payable.", "Tap 'Log 1 EMI Expense' or 'Auto-Pay Monthly EMI' to schedule automatically."),
                exampleText = "Example: ৳100,000 at 12% for 12m -> ৳8,885/mo auto-scheduled in Recurring.",
                routeId = "emi"
            ),
            GuideToolEntry(
                topic = HelpTopic.BILL_REMINDERS,
                title = "Bill Reminders",
                whatItDoes = "Tracks monthly utility/rent due dates and shows bell markers right on Calendar View.",
                whenToUse = "For Wi-Fi, electricity, water, or rent due on fixed days each month.",
                howToUseSteps = listOf("Add bill name, amount, and due day (1–31).", "See overdue, due today, and upcoming badges.", "Tap 'Mark paid' to automatically record an Expense in Bills."),
                exampleText = "Example: Home Wi-Fi ৳1,200 on Day 10 marks paid once per month without duplicates.",
                routeId = "bills"
            ),
            GuideToolEntry(
                topic = HelpTopic.SAVINGS_GROWTH,
                title = "Savings Growth (Estimate)",
                whatItDoes = "Projects compound growth across years based on your initial and monthly deposits.",
                whenToUse = "Planning DPS, FDR, or long-term goal targets.",
                howToUseSteps = listOf("Set initial deposit, monthly deposit, yearly rate, and years.", "Compare total invested vs projected interest earned.", "Review the year-by-year breakdown below."),
                exampleText = "Example: ৳3,000/mo for 5 years at 8% estimates ~৳220,400 total.",
                routeId = "growth"
            ),
            GuideToolEntry(
                topic = HelpTopic.CASH_COUNTER,
                title = "Cash Counter",
                whatItDoes = "Counts Bangladeshi banknotes (৳1000 down to ৳10) and deposits the total to your wallet.",
                whenToUse = "Counting physical wallet cash, shop drawer cash, or Eid Salami notes.",
                howToUseSteps = listOf("Tap + / - or type note counts for each denomination.", "Inspect the live grand total at the top.", "Tap 'Add this cash to my balance' to post an Add Money entry."),
                exampleText = "Example: 5 × ৳1000 + 4 × ৳500 = ৳7,000 posted in one tap.",
                routeId = "cash_counter"
            ),
            GuideToolEntry(
                topic = HelpTopic.DENA_PAONA,
                title = "Dena-Paona (Debts)",
                whatItDoes = "Separates money you will receive (Paona) from money you owe (Dena).",
                whenToUse = "Tracking personal loans, shared expenses, or store credit with friends.",
                howToUseSteps = listOf("Choose 'I will get' or 'I have to give' and add person + amount.", "Record partial repayments anytime.", "Filter by Overdue or Settled to stay organized."),
                exampleText = "Example: Rahim repays ৳1,000 of ৳3,500 -> remaining ৳2,500 updates automatically.",
                routeId = "dena_paona"
            ),
            GuideToolEntry(
                topic = HelpTopic.SAVINGS_CHALLENGE,
                title = "Savings Challenge",
                whatItDoes = "Builds a daily 30-day or weekly 52-week streak grid optionally linked to a Savings Goal.",
                whenToUse = "Gamifying consistent daily or weekly deposits.",
                howToUseSteps = listOf("Pick 30-Day or 52-Week and set your starting amount.", "Optionally link a Savings Goal for automatic deposits.", "Tap each day tile as you set the cash aside."),
                exampleText = "Example: ৳100 increments over 30 days builds ৳46,500 cleanly.",
                routeId = "challenge"
            ),
            GuideToolEntry(
                topic = HelpTopic.DISCOUNT_VAT_PROFIT,
                title = "Discount, VAT & Profit (Auto)",
                whatItDoes = "Auto-calculates shopping discounts, add/remove VAT, and shop profit/margin with 1-tap logging.",
                whenToUse = "Retail purchases, GST/VAT invoices, or checking profit margin before logging.",
                howToUseSteps = listOf("Switch between Discount, VAT / Tax, and Profit tabs.", "Type prices and % to see instant net totals.", "Tap 'Log Final Price as Expense', 'Log VAT', or 'Log Profit as Income'."),
                exampleText = "Example: Cost ৳2,000 & Sell ৳2,600 -> ৳600 profit (30% margin) logged as Income.",
                routeId = "discount_vat_profit"
            ),
            GuideToolEntry(
                topic = HelpTopic.RECURRING,
                title = "Recurring Transactions",
                whatItDoes = "Automatically posts salary, rent, allowances, or Loan EMI on Daily, Weekly, or Monthly schedules.",
                whenToUse = "Repeating income or bills so you never forget an entry.",
                howToUseSteps = listOf("Create a rule with title, amount, Income/Expense, and schedule.", "Taka Motion checks due rules automatically when you open the app.", "Tap 'Run due now' anytime to process overdue schedules immediately."),
                exampleText = "Example: Monthly Rent ৳14,000 posts on its due date into Expenses & Calendar.",
                routeId = "recurring"
            ),
            GuideToolEntry(
                topic = HelpTopic.HOME,
                title = "Home, Calendar & Profit Graphs",
                whatItDoes = "Unifies live Balance, Calendar daily Profit/Loss view, and Week/Month/Year Statistics graphs.",
                whenToUse = "Reviewing daily performance and month-over-month net savings.",
                howToUseSteps = listOf("Home: Balance = Add Money + Income - Expense.", "Transactions: Toggle List | Calendar to inspect any date or add backdated items.", "Statistics: View Profit (green) vs Loss (red) bars & golden cumulative curve."),
                exampleText = "Note: Add Money funds your wallet without inflating Profit graphs."
            )
        )
    }

    fun helpEntryFor(topic: HelpTopic, lang: AppLanguage): GuideToolEntry {
        val entries = allEntries(lang)
        val direct = entries.firstOrNull { it.topic == topic }
        if (direct != null) return direct
        val bn = (lang == AppLanguage.BENGALI)
        return when (topic) {
            HelpTopic.TRANSACTIONS, HelpTopic.CALENDAR -> GuideToolEntry(
                topic = topic,
                title = if (bn) "লেনদেন ও ক্যালেন্ডার" else "Transactions & Calendar",
                whatItDoes = if (bn) "তালিকা বা ক্যালেন্ডার ভিউতে প্রতিদিনের আয়, খরচ ও বিল দেখুন।" else "Search all entries or inspect daily Profit (green) vs Loss (red) on the Calendar grid.",
                whenToUse = if (bn) "পুরোনো হিসাব খুঁজতে বা নির্দিষ্ট তারিখের লাভ-ক্ষতি দেখতে।" else "Reviewing a full month by day, checking bill due dates, or adding backdated entries.",
                howToUseSteps = if (bn) listOf("উপরে 'তালিকা | ক্যালেন্ডার' সুইচ করুন।", "যেকোনো তারিখে ট্যাপ করে ওই দিনের লেনদেন দেখুন।", "'এই তারিখে লেনদেন যোগ' দিয়ে পুরোনো তারিখে এন্ট্রি দিন।") else listOf("Switch 'List | Calendar' at the top.", "Tap any date cell to inspect Income, Expense, Net & Bills.", "Tap 'Add transaction on this date' to log entries on that day."),
                exampleText = if (bn) "টিপস: যেকোনো তারিখে ট্যাপ করে সরাসরি লেনদেন যোগ বা সম্পাদনা করতে পারেন।" else "Tip: Tap any date cell or search by date to inspect, add, or edit entries."
            )
            HelpTopic.STATISTICS -> GuideToolEntry(
                topic = topic,
                title = if (bn) "পরিসংখ্যান ও লাভের গ্রাফ" else "Statistics & Profit Graphs",
                whatItDoes = if (bn) "সপ্তাহ, মাস ও বছরের লাভ (সবুজ) বনাম ক্ষতি (লাল) এবং সঞ্চিত মোট রেখা দেখায়।" else "Plots Profit (green bars up) vs Loss (red bars down) with a golden cumulative curve.",
                whenToUse = if (bn) "আপনার সেরা দিন, সবচেয়ে খারাপ দিন ও গড় নিট বুঝতে।" else "Analyzing weekly, monthly, or yearly net profit and category spending.",
                howToUseSteps = if (bn) listOf("উপরে সপ্তাহ / মাস / বছর বেছে নিন।", "যেকোনো বারে ট্যাপ করে ওই দিনের বিস্তারিত দেখুন।", "নিচে ক্যাটাগরি ডোনাট চার্ট ও ৬ মাসের তুলনা দেখুন।") else listOf("Switch between Week, Month, and Year periods.", "Tap any bar to see exact Income, Expense, and Net.", "Review Best/Worst highlights and the Category Donut below."),
                exampleText = if (bn) "লাভ = আয় - খরচ (সঞ্চয় লক্ষ্যে জমা খরচ নয়, তাই ব্যয় চাপে না)।" else "Net Profit = Income - Expense (Savings Goal deposits are excluded from spending)."
            )
            HelpTopic.SAVINGS -> GuideToolEntry(
                topic = topic,
                title = if (bn) "সঞ্চয় লক্ষ্য" else "Savings Goals",
                whatItDoes = if (bn) "নতুন লক্ষ্য তৈরি করে টাকা জমান এবং প্রয়োজনে ওয়ালেটে ফেরত নিন।" else "Save toward personal milestones and withdraw funds back to your wallet when needed.",
                whenToUse = if (bn) "ভ্রমণ, ইমার্জেন্সি ফান্ড বা বড় কেনাকাটার টাকা আলাদা করতে।" else "Setting money aside for travel, emergency fund, or big purchases.",
                howToUseSteps = if (bn) listOf("'নতুন লক্ষ্য' বোতামে নাম ও লক্ষ্যমাত্রা দিন।", "'জমা' দিয়ে ব্যালেন্স থেকে লক্ষ্যে টাকা রাখুন।", "প্রয়োজনে 'উত্তোলন' চেপে ব্যালেন্সে ফেরত আনুন।") else listOf("Tap New Goal to set a target amount.", "Tap '+ Add' to move wallet cash into the goal.", "Tap 'Withdraw' to return saved money back to wallet Balance."),
                exampleText = if (bn) "লক্ষ্য ১০০% পূর্ণ হলে গোল্ডেন কনফেটি উদযাপন দেখায়।" else "Reaching 100% triggers a celebration while keeping Balance accurate."
            )
            HelpTopic.PROFILE -> GuideToolEntry(
                topic = topic,
                title = if (bn) "একাধিক প্রোফাইল ও নিরাপত্তা" else "Multi-Profile & Safety",
                whatItDoes = if (bn) "একই অ্যাপে একাধিক ব্যক্তির আলাদা প্রোফাইল, ভাষা, থিম, নিজস্ব পিন লক ও ব্যাকআপ নিয়ন্ত্রণ করে।" else "Create separate profiles for different people, manage per-profile PIN locks, language, theme & backups.",
                whenToUse = if (bn) "নতুন ব্যবহারকারীর প্রোফাইল খুলতে, প্রোফাইল বদলাতে বা সেটিংস সাজাতে।" else "Adding another person's profile, switching accounts, setting a PIN lock, or exporting backups.",
                howToUseSteps = if (bn) listOf("'নতুন প্রোফাইল' চেপে অন্য ব্যক্তির নাম, রঙ ও ঐচ্ছিক পিন দিয়ে আলাদা হিসাব খুলুন।", "হোম স্ক্রিনের নাম বা প্রোফাইল তালিকা থেকে ১ ট্যাপে প্রোফাইল বদলান।", "প্রতিটি প্রোফাইলের ব্যালেন্স, লেনদেন, লক্ষ্য ও ব্যাকআপ সম্পূর্ণ আলাদা থাকে।") else listOf("Tap 'Add Profile' to create a separate space with its own name, color, and optional PIN.", "Switch users in 1 tap from the Home header or Profile list.", "Each profile keeps completely separate balance, transactions, goals, and backups."),
                exampleText = if (bn) "প্রতিদিন স্বয়ংক্রিয়ভাবে প্রতিটি প্রোফাইলের ৭ দিনের স্থানীয় ব্যাকআপ সংরক্ষিত থাকে।" else "Automatic daily local safety backups keep the last 7 snapshots per profile."
            )
            else -> entries.last()
        }
    }
}
