package com.example.data

import com.example.localization.AppLanguage

data class DesiQuote(
    val text: String,
    val author: String,
    val languageCode: String = "en"
)

data class AyurvedaRemedy(
    val id: String,
    val title: String,
    val category: String,
    val sanskritOrDesi: String,
    val benefit: String,
    val howToUse: String
)

data class YogaVideoGuide(
    val id: String,
    val title: String,
    val subtitle: String,
    val durationMin: Int,
    val benefitTag: String,
    val searchQuery: String,
    val offlineSteps: List<String>
)

data class OrganHealingSpec(
    val id: String,
    val name: String,
    val subtitle: String,
    val fullRecoveryDays: Int,
    val smokingNote: String,
    val smokelessNote: String,
    val milestones: List<Pair<String, String>>
)

data class HelplineEntry(
    val name: String,
    val number: String,
    val badge: String,
    val hours: String,
    val description: String,
    val languages: String
)

data class StateRehabInfo(
    val name: String,
    val region: String,
    val hubCity: String,
    val regionalLanguages: String,
    val guidance: String,
    val helplineNote: String
)

object OfflineContent {

    val quotesByLang: Map<String, List<DesiQuote>> = mapOf(
        "en" to listOf(
            DesiQuote("Man ke haare haar hai, man ke jeete jeet.", "Traditional Indian Proverb", "en"),
            DesiQuote("You do not need smoke to find peace — the peace is already within your breath.", "Nasha Mukt Sankalp", "en"),
            DesiQuote("One strong day builds a lifetime. Today, choose your family and lungs.", "Daily Wisdom", "en"),
            DesiQuote("Chai tastes sweeter with a clear throat and a free heart.", "Desi Reminder", "en"),
            DesiQuote("Bande mein hai dum — every craving fades in 5 minutes if you breathe through it.", "Pranayama Note", "en"),
            DesiQuote("Real strength is walking past the paan shop with a smile and full wallet.", "Sankalp Thought", "en")
        ),
        "hi" to listOf(
            DesiQuote("मन के हारे हार है, मन के जीते जीत।", "भारतीय लोकोक्ति", "hi"),
            DesiQuote("करत-करत अभ्यास के, जड़मति होत सुजान — हर दिन आपको मज़बूत बनाता है।", "संत कबीर / रहीम", "hi"),
            DesiQuote("चाय की चुस्की अब धुएं की नहीं, आज़ादी और सेहत की निशानी है।", "नशा मुक्त संकल्प", "hi"),
            DesiQuote("तलब सिर्फ़ 5 मिनट की मेहमान है, गहरी सांस लें और इसे गुज़र जाने दें।", "प्राणायाम मंत्र", "hi"),
            DesiQuote("आज बचाया हुआ हर रुपया आपके परिवार के सुनहरे कल की नींव है।", "दैनिक प्रेरणा", "hi")
        ),
        "bn" to listOf(
            DesiQuote("মনকে জয় করলেই সব জয় করা যায়।", "বাংলা প্রবাদ", "bn"),
            DesiQuote("প্রতিটি তামাকমুক্ত সকাল আপনার ফুসফুস ও পরিবারের জন্য আশীর্বাদ।", "নশা মুক্ত সংকল্প", "bn")
        ),
        "ta" to listOf(
            DesiQuote("மனமது செம்மையானால் மந்திரம் செபிக்க வேண்டாம்.", "சித்தர் வாக்கு", "ta"),
            DesiQuote("ஒவ்வொரு புகையிலை இல்லாத நாளும் உங்கள் குடும்பத்திற்கான வெற்றி.", "நஷா முக்த்", "ta")
        ),
        "te" to listOf(
            DesiQuote("మనసు గెలిస్తే ప్రపంచం గెలిచినట్లే.", "తెలుగు సామెత", "te"),
            DesiQuote("పొగాకు లేని ప్రతి రోజు మీ ఆరోగ్యానికి ఒక వరం.", "నశా ముక్త్", "te")
        ),
        "mr" to listOf(
            DesiQuote("मन के हारे हार, मन के जीते जीत — आजचा निर्धारच उद्याचा विजय.", "मराठी सुविचार", "mr"),
            DesiQuote("प्रत्येक वाचलेला रुपया आणि प्रत्येक स्वच्छ श्वास हीच खरी संपत्ती.", "नशा मुक्त संकल्प", "mr")
        ),
        "gu" to listOf(
            DesiQuote("મન મક્કમ હોય તો કોઈ પણ વ્યસન જીતી શકાય.", "ગુજરાતી સુવિચાર", "gu"),
            DesiQuote("તમાકુ છોડવાનો આજનો નિર્ણય તમારા પરિવારની ખુશી છે.", "નશા મુક્ત", "gu")
        ),
        "kn" to listOf(
            DesiQuote("ಮನಸ್ಸಿದ್ದರೆ ಮಾರ್ಗ, ದೃಢಸಂಕಲ್ಪವೇ ನಿಜವಾದ ಶಕ್ತಿ.", "ಕನ್ನಡ ನಾಣ್ಣುಡಿ", "kn")
        ),
        "ml" to listOf(
            DesiQuote("മനസ്സ് ഉറച്ചാൽ ഏത് ശീലവും മാറ്റാം.", "നശാ മുക്ത്", "ml")
        ),
        "pa" to listOf(
            DesiQuote("ਮਨ ਜੀਤੇ ਜਗੁ ਜੀਤ — ਹਰ ਸਾਫ਼ ਸਾਹ ਤੁਹਾਡੀ ਅਸਲ ਤਾਕਤ ਹੈ।", "ਗੁਰਬਾਣੀ ਪ੍ਰੇਰਣਾ", "pa")
        )
    )

    fun quoteForDay(lang: AppLanguage, dayIndex: Int): DesiQuote {
        val list = quotesByLang[lang.code] ?: quotesByLang["en"]!!
        return list[kotlin.math.abs(dayIndex) % list.size]
    }

    val ayurvedaRemedies = listOf(
        AyurvedaRemedy(
            id = "ajwain_saunf",
            title = "Roasted Ajwain & Saunf Mix",
            category = "Craving Chew",
            sanskritOrDesi = "अजवाइन-सौंफ चबाएं",
            benefit = "Replaces gutka/khaini mouth feel, eases oral cravings, and aids digestion.",
            howToUse = "Dry-roast 2 tbsp fennel (saunf), 1 tbsp carom (ajwain), and a pinch of black salt (kala namak). Carry a small steel dabbi and chew 1/2 tsp whenever urges strike."
        ),
        AyurvedaRemedy(
            id = "mulethi",
            title = "Mulethi (Licorice) Stick",
            category = "Craving Chew",
            sanskritOrDesi = "यष्टिमधु / मुलेठी",
            benefit = "Soothes irritated throat, reduces nicotine urge, and keeps hands busy.",
            howToUse = "Keep a clean piece of mulethi root. Lightly chew or suck on it for 2–3 minutes when reaching for a cigarette or pouch. (Consult a doctor if you have high BP.)"
        ),
        AyurvedaRemedy(
            id = "tulsi_ginger",
            title = "Tulsi, Ginger & Kali Mirch Kadha",
            category = "Lung Cleansing",
            sanskritOrDesi = "तुलसी-अदरक काढ़ा",
            benefit = "Supports respiratory comfort, warms the chest, and replaces the afternoon chai smoke cue.",
            howToUse = "Boil 6–8 fresh tulsi leaves, 1/2 inch crushed ginger, and 2 peppercorns in water for 5 minutes. Sip warm with a squeeze of lemon."
        ),
        AyurvedaRemedy(
            id = "tamra_jal",
            title = "Morning Warm Water (Ushapana)",
            category = "Dinacharya",
            sanskritOrDesi = "उषापान",
            benefit = "Helps flush morning sluggishness and reduces early-morning tobacco cravings.",
            howToUse = "Drink 1–2 glasses of warm water right after waking, before checking your phone or making tea."
        ),
        AyurvedaRemedy(
            id = "elaichi_laung",
            title = "Green Cardamom & Clove",
            category = "Craving Chew",
            sanskritOrDesi = "इलायची-लौंग",
            benefit = "Refreshes breath naturally and calms sharp oral cravings after meals.",
            howToUse = "Keep 2 whole elaichi pods and 1 laung (clove) in your pocket. Slowly chew after lunch or dinner instead of tobacco."
        ),
        AyurvedaRemedy(
            id = "steam",
            title = "Ajwain / Eucalyptus Steam",
            category = "Lung Cleansing",
            sanskritOrDesi = "भाप स्नान (स्वेदन)",
            benefit = "Loosens mucus buildup during the first weeks of quitting cigarettes or bidi.",
            howToUse = "Inhale gentle steam for 5 minutes in the evening with a towel over your head and a pinch of ajwain in hot water."
        ),
        AyurvedaRemedy(
            id = "brahmi_ashwa",
            title = "Ashwagandha & Brahmi Overview",
            category = "Mind Calm",
            sanskritOrDesi = "अश्वगंधा / ब्राह्मी",
            benefit = "Traditionally studied for stress balance, irritability, and sleep during withdrawal.",
            howToUse = "Always consult a qualified Ayurvedic or medical practitioner for personalized dosage before taking herbal supplements."
        )
    )

    val yogaVideos = listOf(
        YogaVideoGuide(
            id = "anulom_vilom",
            title = "Anulom Vilom Pranayama",
            subtitle = "Alternate Nostril Breathing • Ministry of AYUSH style",
            durationMin = 10,
            benefitTag = "Calms Cravings",
            searchQuery = "Ministry of AYUSH Anulom Vilom Pranayama Common Yoga Protocol",
            offlineSteps = listOf(
                "Sit comfortably with a straight spine (Sukhasana or chair).",
                "Close the right nostril with your right thumb; inhale slowly through the left.",
                "Close both gently for 2 seconds, then open right nostril and exhale softly.",
                "Inhale right, pause briefly, exhale left. Repeat 10–15 calm rounds."
            )
        ),
        YogaVideoGuide(
            id = "bhramari",
            title = "Bhramari (Humming Bee) Breathing",
            subtitle = "Instant Anxiety & Withdrawal Relief",
            durationMin = 7,
            benefitTag = "Stress Relief",
            searchQuery = "Bhramari Pranayama MDNIY Ministry of AYUSH",
            offlineSteps = listOf(
                "Close your eyes and relax your jaw and shoulders.",
                "Inhale deeply through both nostrils.",
                "Exhale slowly while making a gentle, steady humming sound like a bee.",
                "Feel the calming vibration around your forehead and jaw for 7 rounds."
            )
        ),
        YogaVideoGuide(
            id = "kapalbhati",
            title = "Gentle Kapalbhati & Deep Breathing",
            subtitle = "Morning Energy & Lung Vitality",
            durationMin = 12,
            benefitTag = "Lung Health",
            searchQuery = "Kapalbhati Pranayama for beginners MDNIY Yoga",
            offlineSteps = listOf(
                "Practice on an empty stomach in the morning.",
                "Take a comfortable inhale, then give soft active exhales pulling the navel gently inward.",
                "Allow inhales to happen naturally. Start with 20 gentle strokes and rest.",
                "Skip forceful practice if pregnant or having uncontrolled BP/heart issues."
            )
        ),
        YogaVideoGuide(
            id = "surya_namaskar",
            title = "Morning Surya Namaskar Flow",
            subtitle = "Beat Lethargy & Build Natural Dopamine",
            durationMin = 15,
            benefitTag = "Stamina",
            searchQuery = "Surya Namaskar step by step yoga India free",
            offlineSteps = listOf(
                "Start with 2 minutes of shoulder rolls and neck stretches.",
                "Perform 3–6 slow rounds synced with your breath.",
                "Rest in Shavasana for 2 minutes focusing on clean, steady breaths."
            )
        ),
        YogaVideoGuide(
            id = "guided_meditation",
            title = "Guided Meditation to Quit Tobacco",
            subtitle = "Dhyana for Urge Surfing & Self-Control",
            durationMin = 12,
            benefitTag = "Mindfulness",
            searchQuery = "guided meditation quit smoking urge surfing yoga nidra",
            offlineSteps = listOf(
                "Notice any craving as a wave in the body — warm chest, tight jaw, restless hands.",
                "Label it quietly: 'This is a craving wave, not a command.'",
                "Watch the wave rise, peak, and soften over 3–5 minutes while breathing slowly."
            )
        )
    )

    val organs = listOf(
        OrganHealingSpec(
            id = "brain",
            name = "Brain & Dopamine",
            subtitle = "Nicotine Receptors & Mental Clarity",
            fullRecoveryDays = 90,
            smokingNote = "Nicotine receptor density begins normalizing in the first 2–4 weeks, reducing irritability and fog.",
            smokelessNote = "Smokeless tobacco delivers sustained nicotine spikes; quitting resets dopamine reward circuits within 90 days.",
            milestones = listOf(
                "48 hrs" to "Nicotine clears the body; acute withdrawal peaks then starts easing.",
                "14 days" to "Better focus, steadier mood, and deeper sleep return.",
                "90 days" to "Nicotine receptors normalize close to a non-user."
            )
        ),
        OrganHealingSpec(
            id = "mouth",
            name = "Mouth, Gums & Throat",
            subtitle = "Taste, Smell & Oral Lining",
            fullRecoveryDays = 180,
            smokingNote = "Taste buds and smell receptors wake up rapidly within 48 hours to 2 weeks.",
            smokelessNote = "Crucial for gutka, khaini & pan masala users: gum bleeding and cheek irritation ease dramatically as oral tissues repair.",
            milestones = listOf(
                "48 hrs" to "Food, chai, and spices start tasting noticeably richer.",
                "21 days" to "Gum circulation improves and bad breath fades.",
                "180 days" to "Oral mucosa looks healthier and irritation risk drops sharply."
            )
        ),
        OrganHealingSpec(
            id = "lungs",
            name = "Lungs & Airways",
            subtitle = "Cilia Regrowth & Breathing Capacity",
            fullRecoveryDays = 270,
            smokingNote = "Tiny cilia hairs reactivate to sweep out mucus and tar, easing morning cough and shortness of breath.",
            smokelessNote = "Clean breathing pairs with pranayama to boost blood oxygenation and overall stamina.",
            milestones = listOf(
                "24 hrs" to "Carbon monoxide clears; lungs start carrying more oxygen.",
                "30 days" to "Coughing decreases and stairs feel easier.",
                "9 months" to "Cilia repair substantially, boosting lung defense."
            )
        ),
        OrganHealingSpec(
            id = "heart",
            name = "Heart & Circulation",
            subtitle = "Pulse, Blood Pressure & Vessels",
            fullRecoveryDays = 365,
            smokingNote = "Pulse and blood pressure begin dropping just 20 minutes after your last smoke.",
            smokelessNote = "Removing nicotine relieves constant artery constriction and reduces cardiac strain.",
            milestones = listOf(
                "20 min" to "Heart rate and blood pressure begin calming down.",
                "14 days" to "Circulation improves to hands, feet, and muscles.",
                "1 year" to "Excess coronary heart risk drops significantly."
            )
        ),
        OrganHealingSpec(
            id = "digestion",
            name = "Liver & Digestion",
            subtitle = "Metabolism & Detox Pathways",
            fullRecoveryDays = 120,
            smokingNote = "Stomach acid balance stabilizes and liver enzymes settle back to normal clearance.",
            smokelessNote = "Stopping swallowed gutka/zarda residue reduces acidity, ulcers, and morning nausea.",
            milestones = listOf(
                "7 days" to "Morning acidity and metallic aftertaste subside.",
                "30 days" to "Appetite and nutrient absorption feel balanced.",
                "120 days" to "Metabolic detox systems run smoothly without tobacco load."
            )
        )
    )

    val nationalHelplines = listOf(
        HelplineEntry(
            name = "National Tobacco Quitline (NTQLS)",
            number = "1800-112-356",
            badge = "Toll-Free • MoHFW",
            hours = "8:00 AM – 8:00 PM (All Days)",
            description = "Dedicated Government of India counseling for quitting cigarettes, bidi, gutka, khaini & pan masala.",
            languages = "Hindi, English & regional counselors"
        ),
        HelplineEntry(
            name = "Nasha Mukt Bharat (NMBA)",
            number = "14446",
            badge = "Toll-Free • De-addiction",
            hours = "24 × 7 IVR Support",
            description = "National De-addiction Helpline offering free counseling and referral to government-supported rehabilitation centers.",
            languages = "Hindi, English & regional languages"
        ),
        HelplineEntry(
            name = "Tele-MANAS Mental Health",
            number = "14416",
            badge = "24/7 • Toll-Free",
            hours = "24 × 7 Immediate Support",
            description = "Confidential counseling for severe stress, anxiety, depression, or withdrawal overwhelm.",
            languages = "English & 20 Indian languages"
        ),
        HelplineEntry(
            name = "MANAS National Support",
            number = "1933",
            badge = "Toll-Free • NCB",
            hours = "24 × 7 Helpline",
            description = "National support desk for substance-related guidance and help.",
            languages = "Hindi & English"
        )
    )

    val stateRehabDirectory = listOf(
        StateRehabInfo("Andhra Pradesh", "South", "Vijayawada / Visakhapatnam", "Telugu, English", "State Tobacco Control Cell & DTCC counseling across district hospitals.", "NTQLS 1800-112-356 • Tele-MANAS 14416"),
        StateRehabInfo("Arunachal Pradesh", "Northeast", "Itanagar", "English, Hindi", "District Hospital Tobacco Cessation Clinics under NTCP.", "NTQLS 1800-112-356 • NMBA 14446"),
        StateRehabInfo("Assam", "Northeast", "Guwahati", "Assamese, Bengali, Hindi", "Dr. B. Borooah Cancer Institute & District Tobacco Control Cells.", "NTQLS 1800-112-356 • Tele-MANAS 14416"),
        StateRehabInfo("Bihar", "East", "Patna", "Hindi, Maithili, Bhojpuri", "District Hospitals with DTCC & NMBA Integrated Rehab Centers (IRCAs).", "NMBA 14446 • NTQLS 1800-112-356"),
        StateRehabInfo("Chhattisgarh", "Central", "Raipur", "Hindi, Chhattisgarhi", "State Tobacco Control Cell & Government Medical College Cessation Clinics.", "NTQLS 1800-112-356 • Tele-MANAS 14416"),
        StateRehabInfo("Goa", "West", "Panaji", "Konkani, Marathi, English", "IPH & District Hospital De-addiction / NTCP Tobacco Cessation Clinics.", "NTQLS 1800-112-356 • Tele-MANAS 14416"),
        StateRehabInfo("Gujarat", "West", "Ahmedabad / Gandhinagar", "Gujarati, Hindi", "GCRI & District Tobacco Control Cells with free behavioral counseling.", "NTQLS 1800-112-356 • NMBA 14446"),
        StateRehabInfo("Haryana", "North", "Chandigarh / Rohtak", "Hindi, Punjabi", "PGIMS Rohtak & Civil Hospital NTCP Cessation Clinics & IRCAs.", "NMBA 14446 • NTQLS 1800-112-356"),
        StateRehabInfo("Himachal Pradesh", "North", "Shimla", "Hindi, Pahadi", "IGMC Shimla & District Hospital De-addiction / Tobacco Clinics.", "NTQLS 1800-112-356 • Tele-MANAS 14416"),
        StateRehabInfo("Jharkhand", "East", "Ranchi", "Hindi, Santali", "RINPAS / RIMS Ranchi & District Tobacco Control Cells.", "NTQLS 1800-112-356 • NMBA 14446"),
        StateRehabInfo("Karnataka", "South", "Bengaluru", "Kannada, English, Hindi", "NIMHANS Tobacco Cessation Centre (major South India NTQLS hub).", "NTQLS 1800-112-356 • Tele-MANAS 14416"),
        StateRehabInfo("Kerala", "South", "Thiruvananthapuram / Kochi", "Malayalam, English", "Vimukthi Mission & District Hospital De-addiction / NTCP Clinics.", "Tele-MANAS 14416 • NTQLS 1800-112-356"),
        StateRehabInfo("Madhya Pradesh", "Central", "Bhopal / Indore", "Hindi", "District Tobacco Control Cells & AYUSH Cessation Clinics.", "NTQLS 1800-112-356 • NMBA 14446"),
        StateRehabInfo("Maharashtra", "West", "Mumbai / Pune", "Marathi, Hindi, English", "Tata Memorial Hospital Tobacco Cessation & District NTCP Clinics.", "NTQLS 1800-112-356 • Tele-MANAS 14416"),
        StateRehabInfo("Manipur", "Northeast", "Imphal", "Manipuri, English", "RIMS Imphal & State De-addiction / IRCA Network.", "NMBA 14446 • Tele-MANAS 14416"),
        StateRehabInfo("Meghalaya", "Northeast", "Shillong", "English, Khasi, Garo", "District Hospital Tobacco Cessation Clinics & NMBA Outreach.", "NTQLS 1800-112-356 • NMBA 14446"),
        StateRehabInfo("Mizoram", "Northeast", "Aizawl", "Mizo, English", "State Mental Health & NTCP Tobacco Cessation Support.", "NTQLS 1800-112-356 • Tele-MANAS 14416"),
        StateRehabInfo("Nagaland", "Northeast", "Kohima", "English, Nagamese", "District Hospital NTCP Tobacco Cessation Cells & IRCAs.", "NTQLS 1800-112-356 • NMBA 14446"),
        StateRehabInfo("Odisha", "East", "Bhubaneswar / Cuttack", "Odia, Hindi", "SCB Medical College & District Tobacco Control Cells.", "NTQLS 1800-112-356 • Tele-MANAS 14416"),
        StateRehabInfo("Punjab", "North", "Chandigarh / Amritsar", "Punjabi, Hindi", "OOAT Clinics, Government De-addiction Centers & NTCP Cells.", "NMBA 14446 • Tele-MANAS 14416"),
        StateRehabInfo("Rajasthan", "North", "Jaipur / Jodhpur", "Hindi, Rajasthani", "SMS Hospital Cessation Clinic & District Tobacco Control Cells.", "NTQLS 1800-112-356 • NMBA 14446"),
        StateRehabInfo("Sikkim", "Northeast", "Gangtok", "Nepali, English, Hindi", "STNM Hospital Tobacco Cessation & Mental Health Unit.", "NTQLS 1800-112-356 • Tele-MANAS 14416"),
        StateRehabInfo("Tamil Nadu", "South", "Chennai / Madurai", "Tamil, English", "Cancer Institute (WIA) Adyar & Government Hospital NTCP Clinics.", "NTQLS 1800-112-356 • Tele-MANAS 14416"),
        StateRehabInfo("Telangana", "South", "Hyderabad", "Telugu, Urdu, English", "MNJ Cancer Hospital & District Tobacco Control Cells.", "NTQLS 1800-112-356 • Tele-MANAS 14416"),
        StateRehabInfo("Tripura", "Northeast", "Agartala", "Bengali, Kokborok", "Regional Cancer Centre & District Hospital NTCP Clinics.", "NTQLS 1800-112-356 • NMBA 14446"),
        StateRehabInfo("Uttar Pradesh", "North", "Lucknow / Varanasi", "Hindi, Urdu", "KGMU & District Tobacco Control Cells / NMBA Districts.", "NTQLS 1800-112-356 • NMBA 14446"),
        StateRehabInfo("Uttarakhand", "North", "Dehradun / Rishikesh", "Hindi, Garhwali, Kumaoni", "AIIMS Rishikesh & District Hospital NTCP Cessation Clinics.", "NTQLS 1800-112-356 • Tele-MANAS 14416"),
        StateRehabInfo("West Bengal", "East", "Kolkata", "Bengali, Hindi, English", "Chittaranjan National Cancer Institute & District NTCP Clinics.", "NTQLS 1800-112-356 • Tele-MANAS 14416"),
        StateRehabInfo("Andaman & Nicobar Islands", "UT", "Sri Vijaya Puram", "Hindi, Bengali, Tamil", "GB Pant Hospital NTCP Tobacco Cessation Cell.", "NTQLS 1800-112-356 • Tele-MANAS 14416"),
        StateRehabInfo("Chandigarh", "UT", "Chandigarh", "Punjabi, Hindi, English", "PGIMER Drug De-addiction & Tobacco Cessation Clinic.", "NMBA 14446 • NTQLS 1800-112-356"),
        StateRehabInfo("Dadra & Nagar Haveli and Daman & Diu", "UT", "Silvassa / Daman", "Gujarati, Hindi, Marathi", "District Hospital NTCP Tobacco Control Cell.", "NTQLS 1800-112-356 • Tele-MANAS 14416"),
        StateRehabInfo("Delhi (NCT)", "UT", "New Delhi", "Hindi, English, Punjabi", "VP Chest Institute (Primary NTQLS Hub), AIIMS NDDTC & IHBAS.", "NTQLS 1800-112-356 • Tele-MANAS 14416"),
        StateRehabInfo("Jammu & Kashmir", "UT", "Srinagar / Jammu", "Urdu, Kashmiri, Dogri, Hindi", "IMHANS Srinagar & GMC Jammu De-addiction / NTCP Clinics.", "Tele-MANAS 14416 • NMBA 14446"),
        StateRehabInfo("Ladakh", "UT", "Leh / Kargil", "Ladakhi, Hindi, English", "SNM Hospital Leh NTCP & Mental Health Support Desk.", "Tele-MANAS 14416 • NTQLS 1800-112-356"),
        StateRehabInfo("Lakshadweep", "UT", "Kavaratti", "Malayalam, English", "IG Hospital Kavaratti Tele-counseling & NTCP Support.", "Tele-MANAS 14416 • NTQLS 1800-112-356"),
        StateRehabInfo("Puducherry", "UT", "Puducherry", "Tamil, English, Telugu", "JIPMER Tobacco Cessation Clinic & State NTCP Cell.", "NTQLS 1800-112-356 • Tele-MANAS 14416")
    )

    val allStateNames: List<String> = stateRehabDirectory.map { it.name }

    fun recoveryScoreForDay(day: Int, metric: RecoveryMetric): Float {
        val d = day.coerceIn(0, 365).toFloat()
        return when (metric) {
            RecoveryMetric.OVERALL -> (1f - kotlin.math.exp(-d / 55f)) * 96f + (d / 365f) * 4f
            RecoveryMetric.LUNGS -> (1f - kotlin.math.exp(-d / 75f)) * 92f + 4f
            RecoveryMetric.OXYGEN -> (1f - kotlin.math.exp(-d / 12f)) * 95f + 5f
            RecoveryMetric.TASTE_SMELL -> (1f - kotlin.math.exp(-d / 18f)) * 94f + 6f
            RecoveryMetric.STAMINA -> (1f - kotlin.math.exp(-d / 45f)) * 93f + 4f
        }.coerceIn(0f, 100f)
    }
}

enum class RecoveryMetric(val label: String) {
    OVERALL("Overall"),
    LUNGS("Lungs"),
    OXYGEN("Oxygen"),
    TASTE_SMELL("Taste & Smell"),
    STAMINA("Stamina")
}
