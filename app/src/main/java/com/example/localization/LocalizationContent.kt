package com.example.localization

import com.example.data.AyurvedaRemedy
import com.example.data.CopingAction
import com.example.data.TobaccoType
import com.example.data.TriggerType

data class LocalizedAyurvedaCopy(
    val title: String,
    val category: String,
    val benefit: String,
    val howToUse: String
)

data class LocalizedUiCopy(
    val stepProfileTitle: String,
    val stepHabitTitle: String,
    val stepHabitSubtitle: String,
    val stepTriggerTitle: String,
    val stepTriggerSubtitle: String,
    val stepGoalTitle: String,
    val stepGoalSubtitle: String,
    val fullNameLabel: String,
    val phoneLabel: String,
    val stateLabel: String,
    val dailyUnitsLabel: String,
    val dailySpendLabel: String,
    val yearsUsedLabel: String,
    val motivationLabel: String,
    val firstGoalLabel: String,
    val targetAmountLabel: String,
    val ayurvedaTabLabel: String,
    val yogaTabLabel: String,
    val howToUseLabel: String,
    val logCravingTitle: String,
    val editCravingTitle: String,
    val dailyPledgeTitle: String,
    val triggerPlanTitle: String,
    val callSathiLabel: String,
    val sosTextLabel: String
)

object LocalizationContent {

    private val defaultUi = LocalizedUiCopy(
        stepProfileTitle = "Your Profile & Language",
        stepHabitTitle = "Your Tobacco Habit & Cost",
        stepHabitSubtitle = "Select all smoking or smokeless forms you are quitting:",
        stepTriggerTitle = "Top Craving Triggers & Why",
        stepTriggerSubtitle = "When do urges hit hardest? We'll tailor your SOS tips.",
        stepGoalTitle = "Set Your Quit Start & First Goal",
        stepGoalSubtitle = "Already tobacco-free? Honor your existing progress:",
        fullNameLabel = "Full Name",
        phoneLabel = "Phone Number (+91, optional)",
        stateLabel = "Indian State / UT",
        dailyUnitsLabel = "Daily Units (sticks / pouches)",
        dailySpendLabel = "Daily Spend",
        yearsUsedLabel = "Years of Use",
        motivationLabel = "My Primary Motivation (Sankalp Why)",
        firstGoalLabel = "First Rupee Savings Goal",
        targetAmountLabel = "Target Amount (₹)",
        ayurvedaTabLabel = "Ayurveda Tips",
        yogaTabLabel = "Yoga & Videos",
        howToUseLabel = "How to use",
        logCravingTitle = "Log Tobacco Craving",
        editCravingTitle = "Edit Craving Log",
        dailyPledgeTitle = "Daily Sankalp Check-In",
        triggerPlanTitle = "If-Then Relapse Prevention Plan",
        callSathiLabel = "Call Sathi",
        sosTextLabel = "SOS Text"
    )

    private val uiByLang: Map<String, LocalizedUiCopy> = mapOf(
        "hi" to LocalizedUiCopy(
            stepProfileTitle = "आपकी प्रोफ़ाइल और भाषा",
            stepHabitTitle = "तम्बाकू की आदत और खर्च",
            stepHabitSubtitle = "जिन धूम्रपान या बिना धुएं वाले रूपों को छोड़ रहे हैं, उन्हें चुनें:",
            stepTriggerTitle = "मुख्य तलब कारण और संकल्प",
            stepTriggerSubtitle = "तलब कब सबसे ज़्यादा होती है? हम उसी अनुसार SOS सलाह देंगे।",
            stepGoalTitle = "शुरुआत की तारीख़ और पहला लक्ष्य",
            stepGoalSubtitle = "पहले से तम्बाकू-मुक्त हैं? अपनी प्रगति चुनें:",
            fullNameLabel = "पूरा नाम",
            phoneLabel = "फ़ोन नंबर (+91, वैकल्पिक)",
            stateLabel = "राज्य / केंद्र शासित प्रदेश",
            dailyUnitsLabel = "रोज़ाना मात्रा (स्टिक / पाउच)",
            dailySpendLabel = "दैनिक खर्च",
            yearsUsedLabel = "कितने वर्षों से उपयोग",
            motivationLabel = "मेरा मुख्य कारण (संकल्प क्यों)",
            firstGoalLabel = "पहला बचत लक्ष्य",
            targetAmountLabel = "लक्ष्य राशि (₹)",
            ayurvedaTabLabel = "आयुर्वेद उपाय",
            yogaTabLabel = "योग और वीडियो",
            howToUseLabel = "उपयोग विधि",
            logCravingTitle = "तलब दर्ज करें",
            editCravingTitle = "तलब लॉग संपादित करें",
            dailyPledgeTitle = "दैनिक संकल्प चेक-इन",
            triggerPlanTitle = "यदि-तो (If-Then) बचाव योजना",
            callSathiLabel = "साथी को कॉल",
            sosTextLabel = "SOS संदेश"
        ),
        "bn" to LocalizedUiCopy(
            stepProfileTitle = "আপনার প্রোফাইল ও ভাষা",
            stepHabitTitle = "তামাকের অভ্যাস ও খরচ",
            stepHabitSubtitle = "আপনি যে সব ধূমপান বা গুটখা/খৈনি ছাড়ছেন তা নির্বাচন করুন:",
            stepTriggerTitle = "প্রধান তলবের কারণ ও প্রেরণা",
            stepTriggerSubtitle = "কখন তীব্র ইচ্ছা হয়? সেই অনুযায়ী আমরা সাহায্য করব।",
            stepGoalTitle = "শুরুর দিন ও প্রথম সঞ্চয় লক্ষ্য",
            stepGoalSubtitle = "ইতিমধ্যে তামাকমুক্ত হলে দিন বেছে নিন:",
            fullNameLabel = "পূর্ণ নাম",
            phoneLabel = "ফোন নম্বর (+91, ঐচ্ছিক)",
            stateLabel = "রাজ্য / কেন্দ্রশাসিত অঞ্চল",
            dailyUnitsLabel = "দৈনিক সংখ্যা (কাঠি / পাউচ)",
            dailySpendLabel = "দৈনিক খরচ",
            yearsUsedLabel = "কত বছর ধরে ব্যবহার",
            motivationLabel = "আমার প্রধান কারণ (সংকল্প)",
            firstGoalLabel = "প্রথম সঞ্চয় লক্ষ্য",
            targetAmountLabel = "লক্ষ্যের পরিমাণ (₹)",
            ayurvedaTabLabel = "আয়ুর্বেদ টিপস",
            yogaTabLabel = "যোগ ও ভিডিও",
            howToUseLabel = "ব্যবহারের নিয়ম",
            logCravingTitle = "আকাঙ্ক্ষা নথিভুক্ত করুন",
            editCravingTitle = "আকাঙ্ক্ষা সম্পাদনা করুন",
            dailyPledgeTitle = "দৈনিক সংকল্প চেক-ইন",
            triggerPlanTitle = "যদি-তাহলে প্রতিরোধ পরিকল্পনা",
            callSathiLabel = "সাথীকে কল",
            sosTextLabel = "SOS বার্তা"
        ),
        "ta" to LocalizedUiCopy(
            stepProfileTitle = "உங்கள் சுயவிவரம் & மொழி",
            stepHabitTitle = "புகையிலை பழக்கம் & செலவு",
            stepHabitSubtitle = "நீங்கள் விடும் புகை அல்லது புகையிலை வகைகளைத் தேர்வு செய்யவும்:",
            stepTriggerTitle = "முக்கிய தூண்டுதல்கள் & நோக்கம்",
            stepTriggerSubtitle = "ஆசை எப்போது அதிகம் வரும்? SOS குறிப்புகள் அதற்கேற்ப அமையும்.",
            stepGoalTitle = "தொடக்க நாள் & முதல் இலக்கு",
            stepGoalSubtitle = "ஏற்கனவே புகையிலை இல்லாமல் இருந்தால் தேர்வு செய்யவும்:",
            fullNameLabel = "முழு பெயர்",
            phoneLabel = "தொலைபேசி எண் (+91, விருப்பம்)",
            stateLabel = "மாநிலம் / யூனியன் பிரதேசம்",
            dailyUnitsLabel = "தினசரி அளவு (சிகரெட் / பாக்கெட்)",
            dailySpendLabel = "தினசரி செலவு",
            yearsUsedLabel = "பயன்படுத்திய ஆண்டுகள்",
            motivationLabel = "எனது முக்கிய நோக்கம் (சங்கல்பம்)",
            firstGoalLabel = "முதல் சேமிப்பு இலக்கு",
            targetAmountLabel = "இலக்கு தொகை (₹)",
            ayurvedaTabLabel = "ஆயுர்வேதம்",
            yogaTabLabel = "யோகா & வீடியோ",
            howToUseLabel = "பயன்படுத்தும் முறை",
            logCravingTitle = "ஆசையைப் பதிவு செய்",
            editCravingTitle = "பதிவைத் திருத்து",
            dailyPledgeTitle = "தினசரி உறுதிமொழி",
            triggerPlanTitle = "தடுப்புத் திட்டம் (If-Then)",
            callSathiLabel = "துணையை அழை",
            sosTextLabel = "SOS செய்தி"
        ),
        "te" to LocalizedUiCopy(
            stepProfileTitle = "మీ ప్రొఫైల్ & భాష",
            stepHabitTitle = "పొగాకు అలవాటు & ఖర్చు",
            stepHabitSubtitle = "మీరు మానుకుంటున్న అన్ని పొగాకు రకాలను ఎంచుకోండి:",
            stepTriggerTitle = "ప్రధాన కారణాలు & సంకల్పం",
            stepTriggerSubtitle = "కోరిక ఎప్పుడు ఎక్కువగా వస్తుంది? తగిన SOS సూచనలు అందిస్తాం.",
            stepGoalTitle = "ప్రారంభ తేదీ & మొదటి లక్ష్యం",
            stepGoalSubtitle = "ఇప్పటికే పొగాకు మానేసి ఉంటే ఎంచుకోండి:",
            fullNameLabel = "పూర్తి పేరు",
            phoneLabel = "ఫోన్ నంబర్ (+91, ఐచ్ఛికం)",
            stateLabel = "రాష్ట్రం / కేంద్రపాలిత ప్రాంతం",
            dailyUnitsLabel = "రోజువారీ యూనిట్లు (స్టిక్స్ / పౌచ్‌లు)",
            dailySpendLabel = "రోజువారీ ఖర్చు",
            yearsUsedLabel = "వాడిన సంవత్సరాలు",
            motivationLabel = "నా ప్రధాన ప్రేరణ (సంకల్పం)",
            firstGoalLabel = "మొదటి పొదుపు లక్ష్యం",
            targetAmountLabel = "లక్ష్య మొత్తం (₹)",
            ayurvedaTabLabel = "ఆయుర్వేద చిట్కాలు",
            yogaTabLabel = "యోగా & వీడియోలు",
            howToUseLabel = "వాడే విధానం",
            logCravingTitle = "కోరిక నమోదు చేయండి",
            editCravingTitle = "నమోదును సవరించండి",
            dailyPledgeTitle = "రోజువారీ సంకల్ప చెక్-ఇన్",
            triggerPlanTitle = "నివారణ ప్రణాళిక (If-Then)",
            callSathiLabel = "సాథీకి కాల్",
            sosTextLabel = "SOS సందేశం"
        ),
        "mr" to LocalizedUiCopy(
            stepProfileTitle = "तुमची प्रोफाइल आणि भाषा",
            stepHabitTitle = "तंबाखूची सवय आणि खर्च",
            stepHabitSubtitle = "सोडत असलेले धूम्रपान किंवा गुटखा/खैनी प्रकार निवडा:",
            stepTriggerTitle = "मुख्य कारणे आणि संकल्प",
            stepTriggerSubtitle = "तलफ केव्हा जास्त येते? त्यानुसार SOS सल्ला मिळेल.",
            stepGoalTitle = "सुरुवात आणि पहिले बचत ध्येय",
            stepGoalSubtitle = "आधीच तंबाखूमुक्त असल्यास निवडा:",
            fullNameLabel = "पूर्ण नाव",
            phoneLabel = "फोन नंबर (+91, ऐच्छिक)",
            stateLabel = "राज्य / केंद्रशासित प्रदेश",
            dailyUnitsLabel = "रोजचे प्रमाण (काड्या / पुड्या)",
            dailySpendLabel = "दैनिक खर्च",
            yearsUsedLabel = "किती वर्षांपासून सवय",
            motivationLabel = "माझे मुख्य कारण (संकल्प)",
            firstGoalLabel = "पहिले बचत ध्येय",
            targetAmountLabel = "ध्येय रक्कम (₹)",
            ayurvedaTabLabel = "आयुर्वेद उपाय",
            yogaTabLabel = "योग आणि व्हिडिओ",
            howToUseLabel = "कसे वापरावे",
            logCravingTitle = "तलफ नोंदवा",
            editCravingTitle = "नोंद संपादित करा",
            dailyPledgeTitle = "दैनिक संकल्प चेक-इन",
            triggerPlanTitle = "जर-तर (If-Then) बचाव योजना",
            callSathiLabel = "साथीला कॉल",
            sosTextLabel = "SOS संदेश"
        )
    )

    fun ui(lang: AppLanguage): LocalizedUiCopy = uiByLang[lang.code] ?: defaultUi

    private val tobaccoLabels: Map<String, Map<TobaccoType, String>> = mapOf(
        "hi" to mapOf(
            TobaccoType.CIGARETTE to "सिगरेट",
            TobaccoType.BIDI to "बीड़ी",
            TobaccoType.GUTKA to "गुटखा",
            TobaccoType.KHAINI to "खैनी",
            TobaccoType.PAN_MASALA to "पान मसाला",
            TobaccoType.ZARDA to "ज़र्दा / तम्बाकू"
        ),
        "bn" to mapOf(
            TobaccoType.CIGARETTE to "সিগারেট",
            TobaccoType.BIDI to "বিড়ি",
            TobaccoType.GUTKA to "গুটখা",
            TobaccoType.KHAINI to "খৈনি",
            TobaccoType.PAN_MASALA to "পান মশলা",
            TobaccoType.ZARDA to "জর্দা / তামাক"
        ),
        "ta" to mapOf(
            TobaccoType.CIGARETTE to "சிகரெட்",
            TobaccoType.BIDI to "பீடி",
            TobaccoType.GUTKA to "குட்கா",
            TobaccoType.KHAINI to "கைனி",
            TobaccoType.PAN_MASALA to "பான் மசாலா",
            TobaccoType.ZARDA to "ஜர்தா / புகையிலை"
        ),
        "te" to mapOf(
            TobaccoType.CIGARETTE to "సిగరెట్",
            TobaccoType.BIDI to "బీడీ",
            TobaccoType.GUTKA to "గుట్కా",
            TobaccoType.KHAINI to "ఖైనీ",
            TobaccoType.PAN_MASALA to "పాన్ మసాలా",
            TobaccoType.ZARDA to "జర్థా / పొగాకు"
        ),
        "mr" to mapOf(
            TobaccoType.CIGARETTE to "सिगारेट",
            TobaccoType.BIDI to "बिडी",
            TobaccoType.GUTKA to "गुटखा",
            TobaccoType.KHAINI to "खैनी",
            TobaccoType.PAN_MASALA to "पान मसाला",
            TobaccoType.ZARDA to "जर्दा / तंबाखू"
        )
    )

    private val triggerLabels: Map<String, Map<TriggerType, String>> = mapOf(
        "hi" to mapOf(
            TriggerType.CHAI_BREAK to "चाय ब्रेक",
            TriggerType.AFTER_MEAL to "खाने के बाद",
            TriggerType.STRESS to "काम / तनाव",
            TriggerType.FRIENDS to "दोस्त / महफ़िल",
            TriggerType.COMMUTE to "सफ़र / ड्राइविंग",
            TriggerType.MORNING to "सुबह की आदत",
            TriggerType.BOREDOM to "बोरियत",
            TriggerType.LATE_NIGHT to "देर रात"
        ),
        "bn" to mapOf(
            TriggerType.CHAI_BREAK to "চায়ের বিরতি",
            TriggerType.AFTER_MEAL to "খাওয়ার পর",
            TriggerType.STRESS to "কাজ / চাপ",
            TriggerType.FRIENDS to "বন্ধু / আড্ডা",
            TriggerType.COMMUTE to "যাতায়াত / ড্রাইভিং",
            TriggerType.MORNING to "সকালের অভ্যাস",
            TriggerType.BOREDOM to "একঘেয়েমি",
            TriggerType.LATE_NIGHT to "গভীর রাত"
        ),
        "ta" to mapOf(
            TriggerType.CHAI_BREAK to "தேநீர் இடைவேளை",
            TriggerType.AFTER_MEAL to "உணவுக்குப் பின்",
            TriggerType.STRESS to "வேலை / மன அழுத்தம்",
            TriggerType.FRIENDS to "நண்பர்கள்",
            TriggerType.COMMUTE to "பயணம் / ஓட்டுதல்",
            TriggerType.MORNING to "காலை பழக்கம்",
            TriggerType.BOREDOM to "சலிப்பு",
            TriggerType.LATE_NIGHT to "இரவு நேரம்"
        ),
        "te" to mapOf(
            TriggerType.CHAI_BREAK to "టీ విరామం",
            TriggerType.AFTER_MEAL to "భోజనం తర్వాత",
            TriggerType.STRESS to "పని / ఒత్తిడి",
            TriggerType.FRIENDS to "స్నేహితులు",
            TriggerType.COMMUTE to "ప్రయాణం / డ్రైవింగ్",
            TriggerType.MORNING to "ఉదయం అలవాటు",
            TriggerType.BOREDOM to "విసుగు",
            TriggerType.LATE_NIGHT to "అర్ధరాత్రి"
        ),
        "mr" to mapOf(
            TriggerType.CHAI_BREAK to "चहा ब्रेक",
            TriggerType.AFTER_MEAL to "जेवणानंतर",
            TriggerType.STRESS to "काम / ताण",
            TriggerType.FRIENDS to "मित्र / गप्पा",
            TriggerType.COMMUTE to "प्रवास / ड्रायव्हिंग",
            TriggerType.MORNING to "सकाळची सवय",
            TriggerType.BOREDOM to "कंटाळा",
            TriggerType.LATE_NIGHT to "उशिरा रात्री"
        )
    )

    private val copingLabels: Map<String, Map<CopingAction, String>> = mapOf(
        "hi" to mapOf(
            CopingAction.ANULOM_VILOM to "अनुलोम-विलोम",
            CopingAction.DEEP_BREATH to "4-7-8 श्वास",
            CopingAction.SAUNF_CHEW to "सौंफ-अजवाइन",
            CopingAction.MULETHI to "मुलेठी / लौंग",
            CopingAction.WARM_WATER to "गुनगुना पानी",
            CopingAction.WALK to "5 मिनट की सैर",
            CopingAction.CALL_FRIEND to "परिवार/मित्र कॉल",
            CopingAction.QUITLINE to "क्विटलाइन सहायता"
        ),
        "bn" to mapOf(
            CopingAction.ANULOM_VILOM to "অনুলোম-বিলোম",
            CopingAction.DEEP_BREATH to "4-7-8 শ্বাস",
            CopingAction.SAUNF_CHEW to "মৌরি ও জোয়ান",
            CopingAction.MULETHI to "যষ্টিমধু / লবঙ্গ",
            CopingAction.WARM_WATER to "কুসুম গরম জল",
            CopingAction.WALK to "5 মিনিট হাঁটা",
            CopingAction.CALL_FRIEND to "পরিবার/বন্ধু কল",
            CopingAction.QUITLINE to "কুইটলাইন সাহায্য"
        ),
        "ta" to mapOf(
            CopingAction.ANULOM_VILOM to "அனுலோம் விலோம்",
            CopingAction.DEEP_BREATH to "4-7-8 மூச்சு",
            CopingAction.SAUNF_CHEW to "சோம்பு / ஓமம்",
            CopingAction.MULETHI to "அதிமதுரம் / கிராம்பு",
            CopingAction.WARM_WATER to "வெதுவெதுப்பான நீர்",
            CopingAction.WALK to "5 நிமிட நடை",
            CopingAction.CALL_FRIEND to "குடும்ப/நண்பர் அழைப்பு",
            CopingAction.QUITLINE to "உதவி எண்"
        ),
        "te" to mapOf(
            CopingAction.ANULOM_VILOM to "అనులోమ విలోమ",
            CopingAction.DEEP_BREATH to "4-7-8 శ్వాస",
            CopingAction.SAUNF_CHEW to "సోంపు / వాము",
            CopingAction.MULETHI to "అతిమధురం / లవంగం",
            CopingAction.WARM_WATER to "గోరువెచ్చని నీరు",
            CopingAction.WALK to "5 నిమి. నడక",
            CopingAction.CALL_FRIEND to "కుటుంబ/మిత్రుని కాల్",
            CopingAction.QUITLINE to "క్విట్‌లైన్ సహాయం"
        ),
        "mr" to mapOf(
            CopingAction.ANULOM_VILOM to "अनुलोम-विलोम",
            CopingAction.DEEP_BREATH to "4-7-8 श्वास",
            CopingAction.SAUNF_CHEW to "बडीशेप-ओवा",
            CopingAction.MULETHI to "ज्येष्ठमध / लवंग",
            CopingAction.WARM_WATER to "कोमट पाणी",
            CopingAction.WALK to "5 मिनि. चालणे",
            CopingAction.CALL_FRIEND to "कुटुंब/मित्र कॉल",
            CopingAction.QUITLINE to "क्विटलाइन मदत"
        )
    )

    private val ayurvedaByLang: Map<String, Map<String, LocalizedAyurvedaCopy>> = mapOf(
        "hi" to mapOf(
            "ajwain_saunf" to LocalizedAyurvedaCopy(
                title = "भुनी अजवाइन और सौंफ का मिश्रण",
                category = "तलब उपाय",
                benefit = "गुटखा/खैनी चबाने की आदत की जगह लेता है, मुँह की तलब शांत करता है और पाचन सुधारता है।",
                howToUse = "2 चम्मच सौंफ, 1 चम्मच अजवाइन और चुटकी भर काला नमक हल्का भूनकर डिब्बी में रखें और तलब आने पर आधा चम्मच चबाएं।"
            ),
            "mulethi" to LocalizedAyurvedaCopy(
                title = "मुलेठी की डंडी",
                category = "तलब उपाय",
                benefit = "गले को आराम देती है, निकोटीन की तलब कम करती है और हाथों को व्यस्त रखती है।",
                howToUse = "साफ़ मुलेठी का छोटा टुकड़ा साथ रखें और सिगरेट/पुड़िया की तलब पर 2–3 मिनट चूसें। (हाई बीपी में डॉक्टर से पूछें।)"
            ),
            "tulsi_ginger" to LocalizedAyurvedaCopy(
                title = "तुलसी, अदरक और काली मिर्च काढ़ा",
                category = "फेफड़ों की सफाई",
                benefit = "सांस नली को राहत देता है और शाम की चाय-सिगरेट वाली आदत का स्वस्थ विकल्प है।",
                howToUse = "6–8 तुलसी पत्ते, आधा इंच अदरक और 2 काली मिर्च पानी में 5 मिनट उबालें व गुनगुना पिएं।"
            ),
            "tamra_jal" to LocalizedAyurvedaCopy(
                title = "सुबह गुनगुना पानी (उषापान)",
                category = "दिनचर्या",
                benefit = "सुबह की सुस्ती दूर करता है और उठते ही होने वाली तम्बाकू तलब घटाता है।",
                howToUse = "सुबह उठते ही चाय या फ़ोन से पहले 1–2 गिलास गुनगुना पानी पिएं।"
            ),
            "elaichi_laung" to LocalizedAyurvedaCopy(
                title = "हरी इलायची और लौंग",
                category = "तलब उपाय",
                benefit = "सांस तरोताज़ा रखती है और खाने के बाद की तेज़ तलब शांत करती है।",
                howToUse = "जेब में 2 इलायची व 1 लौंग रखें और भोजन के बाद तम्बाकू के बजाय धीरे-धीरे चबाएं।"
            ),
            "steam" to LocalizedAyurvedaCopy(
                title = "अजवाइन की भाप (स्वेदन)",
                category = "फेफड़ों की सफाई",
                benefit = "सिगरेट या बीड़ी छोड़ने के शुरुआती हफ़्तों में जमा बलगम ढीला करने में मददगार।",
                howToUse = "गर्म पानी में चुटकी भर अजवाइन डालकर शाम को 5 मिनट हल्की भाप लें।"
            ),
            "brahmi_ashwa" to LocalizedAyurvedaCopy(
                title = "अश्वगंधा और ब्राह्मी जानकारी",
                category = "मानसिक शांति",
                benefit = "पारंपरिक रूप से तनाव, चिड़चिड़ापन और नींद सुधारने में अध्ययन किया गया है।",
                howToUse = "कोई भी हर्बल सप्लीमेंट लेने से पहले योग्य आयुर्वेदिक या मेडिकल डॉक्टर से सलाह लें।"
            )
        ),
        "bn" to mapOf(
            "ajwain_saunf" to LocalizedAyurvedaCopy(
                title = "ভাজা জোয়ান ও মৌরি মিশ্রণ",
                category = "তলব উপায়",
                benefit = "গুটখা/খৈনি চিবানোর অভ্যাস প্রতিস্থাপন করে ও মুখের আকাঙ্ক্ষা কমায়।",
                howToUse = "মৌরি, জোয়ান ও সামান্য বিট লবণ শুকনো ভেজে ছোট কৌটায় রাখুন এবং তলব হলে চিবিয়ে খান।"
            ),
            "mulethi" to LocalizedAyurvedaCopy(
                title = "যষ্টিমধু কাঠি",
                category = "তলব উপায়",
                benefit = "গলা আরাম দেয় এবং নিকোটিনের আকাঙ্ক্ষা কমাতে সাহায্য করে।",
                howToUse = "সিগারেট বা গুটখার ইচ্ছা হলে ২–৩ মিনিট হালকা চিবিয়ে নিন।"
            ),
            "tulsi_ginger" to LocalizedAyurvedaCopy(
                title = "তুলসী, আদা ও গোলমরিচ কাড়া",
                category = "ফুসফুসের যত্ন",
                benefit = "শ্বাসযন্ত্রে আরাম দেয় এবং বিকেলের চা-সিগারেটের ভালো বিকল্প।",
                howToUse = "৬–৮টি তুলসী পাতা, আদা ও ২টি গোলমরিচ ৫ মিনিট ফুটিয়ে গরম পান করুন।"
            ),
            "tamra_jal" to LocalizedAyurvedaCopy(
                title = "সকালে উষ্ণ জল (উষাপান)",
                category = "দিনচর্য্যা",
                benefit = "সকালের আলস্য দূর করে ও তামাকের প্রথম তলব কমায়।",
                howToUse = "ঘুম থেকে উঠে চায়ের আগে ১–২ গ্লাস হালকা গরম জল পান করুন।"
            ),
            "elaichi_laung" to LocalizedAyurvedaCopy(
                title = "এলাচ ও লবঙ্গ",
                category = "তলব উপায়",
                benefit = "মুখের দুর্গন্ধ দূর করে ও খাওয়ার পরের তলব শান্ত করে।",
                howToUse = "খাওয়ার পর তামাকের বদলে এলাচ ও লবঙ্গ ধীরে ধীরে চিবোন।"
            )
        ),
        "ta" to mapOf(
            "ajwain_saunf" to LocalizedAyurvedaCopy(
                title = "வறுத்த ஓமம் & சோம்பு",
                category = "ஆசை தணிப்பு",
                benefit = "குட்கா/கைனி மெல்லும் பழக்கத்தை மாற்றி வாயின் ஆசையைக் குறைக்கும்.",
                howToUse = "சோம்பு, ஓமம், சிறிது கல் உப்பு வறுத்து வைத்துக் கொண்டு ஆசை வரும்போது மெல்லவும்."
            ),
            "mulethi" to LocalizedAyurvedaCopy(
                title = "அதிமதுரம் குச்சி",
                category = "ஆசை தணிப்பு",
                benefit = "தொண்டையை அமைதிப்படுத்தி நிகோடின் ஆசையைக் குறைக்கும்.",
                howToUse = "புகைப்பிடிக்கத் தோன்றும்போது 2–3 நிமிடம் மெதுவாகச் சுவைக்கவும்."
            ),
            "tulsi_ginger" to LocalizedAyurvedaCopy(
                title = "துளசி, இஞ்சி & மிளகு கஷாயம்",
                category = "நுரையீரல் நலம்",
                benefit = "சுவாசத்திற்கு இதம் தந்து மாலை தேநீர்-சிகரெட் பழக்கத்திற்கு மாற்றாகும்.",
                howToUse = "துளசி இலைகள், இஞ்சி, 2 மிளகை 5 நிமிடம் கொதிக்க வைத்து வெதுவெதுப்பாகப் பருகவும்."
            ),
            "tamra_jal" to LocalizedAyurvedaCopy(
                title = "காலை வெதுவெதுப்பான நீர்",
                category = "தினசரி பழக்கம்",
                benefit = "காலை சோர்வை நீக்கி முதல் புகையிலை ஆசையைக் குறைக்கும்.",
                howToUse = "எழுந்ததும் தேநீருக்கு முன் 1–2 கிளாஸ் வெதுவெதுப்பான நீர் குடிக்கவும்."
            ),
            "elaichi_laung" to LocalizedAyurvedaCopy(
                title = "ஏலக்காய் & கிராம்பு",
                category = "ஆசை தணிப்பு",
                benefit = "சுவாசத்தை புத்துணர்ச்சியாக்கி உணவுக்குப் பிந்தைய ஆசையைத் தணிக்கும்.",
                howToUse = "உணவுக்குப் பின் 2 ஏலக்காய் மற்றும் 1 கிராம்பை மெதுவாக மெல்லவும்."
            )
        ),
        "te" to mapOf(
            "ajwain_saunf" to LocalizedAyurvedaCopy(
                title = "వేయించిన వాము & సోంపు",
                category = "కోరిక నివారణ",
                benefit = "గుట్కా/ఖైనీ నమిలే అలవాటుకు బదులుగా ఉపయోగపడి నోటి కోరికను తగ్గిస్తుంది.",
                howToUse = "సోంపు, వాము, చిటికెడు నల్ల ఉప్పు వేయించి చిన్న డబ్బాలో ఉంచి అవసరం వచ్చినప్పుడు నమలండి."
            ),
            "mulethi" to LocalizedAyurvedaCopy(
                title = "అతిమధురం ముక్క",
                category = "కోరిక నివారణ",
                benefit = "గొంతుకు ఉపశమనం ఇచ్చి నికోటిన్ కోరికను తగ్గిస్తుంది.",
                howToUse = "సిగరెట్ లేదా గుట్కా తలపు వచ్చినప్పుడు 2–3 నిమిషాలు చప్పరించండి."
            ),
            "tulsi_ginger" to LocalizedAyurvedaCopy(
                title = "తులసి, అల్లం & మిరియాల కషాయం",
                category = "ఊపిరితిత్తుల ఆరోగ్యం",
                benefit = "శ్వాసకు హాయిగా ఉండి సాయంత్రం టీ-సిగరెట్ అలవాటుకు ఆరోగ్యకరమైన ప్రత్యామ్నాయం.",
                howToUse = "తులసి ఆకులు, అల్లం, 2 మిరియాలు నీటిలో 5 నిమిషాలు మరిగించి గోరువెచ్చగా తాగండి."
            ),
            "tamra_jal" to LocalizedAyurvedaCopy(
                title = "ఉదయం గోరువెచ్చని నీరు",
                category = "దినచర్య",
                benefit = "ఉదయపు బద్ధకాన్ని తగ్గించి మొదటి పొగాకు కోరికను అదుపు చేస్తుంది.",
                howToUse = "నిద్రలేచిన వెంటనే టీ కంటే ముందు 1–2 గ్లాసుల గోరువెచ్చని నీరు తాగండి."
            ),
            "elaichi_laung" to LocalizedAyurvedaCopy(
                title = "యాలకులు & లవంగం",
                category = "కోరిక నివారణ",
                benefit = "శ్వాసను తాజాగా ఉంచి భోజనం తర్వాతి కోరికను తగ్గిస్తుంది.",
                howToUse = "భోజనం తర్వాత పొగాకుకు బదులు 2 యాలకులు, 1 లవంగం నెమ్మదిగా నమలండి."
            )
        ),
        "mr" to mapOf(
            "ajwain_saunf" to LocalizedAyurvedaCopy(
                title = "भाजलेला ओवा आणि बडीशेप मिश्रण",
                category = "तलफ उपाय",
                benefit = "गुटखा/खैनी चघळण्याच्या सवयीला उत्तम पर्याय, तोंडाची तलफ कमी करून पचन सुधारते.",
                howToUse = "2 चमचे बडीशेप, 1 चमचा ओवा व चिमूटभर काळे मीठ भाजून डबीत ठेवा व तलफ आल्यावर चघळा."
            ),
            "mulethi" to LocalizedAyurvedaCopy(
                title = "ज्येष्ठमध काडी",
                category = "तलफ उपाय",
                benefit = "घशाला आराम देते व निकोटीनची तलफ शांत करते.",
                howToUse = "सिगारेट किंवा पुडीची तलफ आल्यावर 2–3 मिनिटे चघळा."
            ),
            "tulsi_ginger" to LocalizedAyurvedaCopy(
                title = "तुळस, आले व काळी मिरी काढा",
                category = "फुफ्फुसांची काळजी",
                benefit = "श्वसनास आराम देते व संध्याकाळच्या चहा-सिगारेटला आरोग्यदायी पर्याय ठरते.",
                howToUse = "6–8 तुळशीची पाने, आले व 2 काळी मिरी 5 मिनिटे उकळून कोमट प्या."
            ),
            "tamra_jal" to LocalizedAyurvedaCopy(
                title = "सकाळी कोमट पाणी (उषापान)",
                category = "दिनचर्या",
                benefit = "सकाळचा आळस घालवून पहिली तंबाखूची तलफ कमी करते.",
                howToUse = "उठल्यावर चहापूर्वी 1–2 ग्लास कोमट पाणी प्या."
            ),
            "elaichi_laung" to LocalizedAyurvedaCopy(
                title = "हिरवी वेलची आणि लवंग",
                category = "तलफ उपाय",
                benefit = "श्वास ताजा ठेवते व जेवणानंतरची तीव्र तलफ शांत करते.",
                howToUse = "जेवणानंतर तंबाखूऐवजी 2 वेलची व 1 लवंग हळूहळू चघळा."
            )
        )
    )

    fun tobaccoLabel(lang: AppLanguage, type: TobaccoType): String =
        tobaccoLabels[lang.code]?.get(type) ?: type.labelEn

    fun triggerLabel(lang: AppLanguage, trigger: TriggerType): String =
        triggerLabels[lang.code]?.get(trigger) ?: trigger.labelEn

    fun copingLabel(lang: AppLanguage, coping: CopingAction): String =
        copingLabels[lang.code]?.get(coping) ?: coping.labelEn

    fun ayurvedaCopy(lang: AppLanguage, remedy: AyurvedaRemedy): LocalizedAyurvedaCopy =
        ayurvedaByLang[lang.code]?.get(remedy.id) ?: LocalizedAyurvedaCopy(
            title = remedy.title,
            category = remedy.category,
            benefit = remedy.benefit,
            howToUse = remedy.howToUse
        )
}
