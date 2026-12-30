package com.example.data.local

object SeedData {

    fun initialBatches(): List<BatchEntity> = listOf(
        BatchEntity(
            id = 1,
            title = "RPSC RAS Sankalp Foundation 2027",
            targetExam = "RPSC RAS",
            teacherName = "Rajveer Sir & Springboard Team",
            bannerColorHex = "#F59E0B",
            bannerSecondaryHex = "#EA580C",
            description = "Prelims + Mains + Interview complete roadmap covering 41 updated districts, Rajasthan GK, NCERT & Daily Answer Writing.",
            isKhazana = false
        ),
        BatchEntity(
            id = 2,
            title = "Class 8–12 NCERT Mastery Batch",
            targetExam = "NCERT Foundation",
            teacherName = "Dr. Ananya Sharma",
            bannerColorHex = "#10B981",
            bannerSecondaryHex = "#0D9488",
            description = "Crystal-clear conceptual lectures on Class 8 Polity (Parliament & Elections), Geography, History & Science with RBSE sync.",
            isKhazana = false
        ),
        BatchEntity(
            id = 3,
            title = "Sainik School & Navodaya Achievers",
            targetExam = "Sainik School",
            teacherName = "Vikram Rathore Sir",
            bannerColorHex = "#2563EB",
            bannerSecondaryHex = "#06B6D4",
            description = "OMR-focused drills, Mental Ability shortcuts, Vedic Maths speed workouts & full-length mock tests.",
            isKhazana = false
        ),
        BatchEntity(
            id = 4,
            title = "SSC CGL / CHSL / Railways Khazana",
            targetExam = "SSC / Railways",
            teacherName = "Mohit Sir & SelectionWay Faculty",
            bannerColorHex = "#7C3AED",
            bannerSecondaryHex = "#EC4899",
            description = "Master Archive of high-yield Quant tricks, Reasoning marathons, PYQ Vocab Booster & Static GK PDFs.",
            isKhazana = true
        ),
        BatchEntity(
            id = 5,
            title = "Rajasthan GK Khazana Archive",
            targetExam = "RPSC RAS",
            teacherName = "Dinesh Gehlot Sir",
            bannerColorHex = "#EA580C",
            bannerSecondaryHex = "#991B1B",
            description = "Timeless recorded archive of Art & Culture, Forts, Rivers, Aravalli Range & Economic Survey revision series.",
            isKhazana = true
        )
    )

    fun initialLectures(): List<LectureEntity> = listOf(
        LectureEntity(
            id = 1,
            batchId = 1,
            chapterName = "हमारा राजस्थान • Ch. 1",
            title = "स्थिति एवं विस्तार (41 Updated Districts Map)",
            teacherName = "Rajveer Sir",
            videoUrl = "https://www.youtube.com/watch?v=aqz-KE-bpKQ",
            youtubeId = "aqz-KE-bpKQ",
            pdfTitle = "Rajasthan_Location_41_Districts_Annotated.pdf",
            pdfUrl = "local://rajasthan_ch1.pdf",
            defaultSpeed = 1.0f,
            durationSec = 3120,
            isLive = true,
            liveViewers = 4286,
            isCompleted = false
        ),
        LectureEntity(
            id = 2,
            batchId = 1,
            chapterName = "Rajasthan Geography • Ch. 2",
            title = "भौतिक प्रदेश: थार का मरुस्थल व अरावली पर्वतमाला",
            teacherName = "Rajveer Sir",
            videoUrl = "https://youtu.be/YE7VzlLtp-4",
            youtubeId = "YE7VzlLtp-4",
            pdfTitle = "Aravalli_Thar_Desert_MindMap.pdf",
            pdfUrl = "local://aravalli_ch2.pdf",
            defaultSpeed = 1.25f,
            durationSec = 2850,
            isLive = false,
            liveViewers = 0,
            isCompleted = true
        ),
        LectureEntity(
            id = 3,
            batchId = 2,
            chapterName = "Class 8 Polity • Ch. 3",
            title = "Parliament & Elections (संसद और चुनाव प्रणाली)",
            teacherName = "Dr. Ananya Sharma",
            videoUrl = "https://www.youtube.com/watch?v=LXb3EKWsInQ",
            youtubeId = "LXb3EKWsInQ",
            pdfTitle = "Class8_Polity_Parliament_NCERT_vs_RBSE.pdf",
            pdfUrl = "local://polity_ch3.pdf",
            defaultSpeed = 1.0f,
            durationSec = 2400,
            isLive = false,
            liveViewers = 0,
            isCompleted = false
        ),
        LectureEntity(
            id = 4,
            batchId = 3,
            chapterName = "Speed Maths • Module 1",
            title = "Vedic Squares, Cubes & Root Tricks (10x Faster)",
            teacherName = "Vikram Rathore Sir",
            videoUrl = "https://www.youtube.com/live/jfKfPfyJRdk",
            youtubeId = "jfKfPfyJRdk",
            pdfTitle = "Vedic_Speed_Maths_Formula_Sheet.pdf",
            pdfUrl = "local://speed_maths.pdf",
            defaultSpeed = 1.5f,
            durationSec = 1980,
            isLive = false,
            liveViewers = 0,
            isCompleted = true
        ),
        LectureEntity(
            id = 5,
            batchId = 4,
            chapterName = "SSC PYQ Vocab • Series 4",
            title = "Top 100 Roots & Idioms (SSC CGL + RAS Paper IV)",
            teacherName = "Mohit Sir",
            videoUrl = "https://www.youtube.com/watch?v=ysz5S6PUM-U",
            youtubeId = "ysz5S6PUM-U",
            pdfTitle = "PYQ_Vocab_Booster_Hindi_Meaning.pdf",
            pdfUrl = "local://vocab_series.pdf",
            defaultSpeed = 1.25f,
            durationSec = 2640,
            isLive = false,
            liveViewers = 0,
            isCompleted = false
        ),
        LectureEntity(
            id = 6,
            batchId = 5,
            chapterName = "Rajasthan Art & Culture",
            title = "मेवाड़ एवं मारवाड़ के प्रमुख दुर्ग व स्थापत्य कला",
            teacherName = "Dinesh Gehlot Sir",
            videoUrl = "https://youtu.be/aqz-KE-bpKQ",
            youtubeId = "aqz-KE-bpKQ",
            pdfTitle = "Rajasthan_Forts_UNESCO_Notes.pdf",
            pdfUrl = "local://forts_notes.pdf",
            defaultSpeed = 1.0f,
            durationSec = 3400,
            isLive = false,
            liveViewers = 0,
            isCompleted = false
        )
    )

    fun initialCurrentAffairs(): List<CurrentAffairEntity> = listOf(
        CurrentAffairEntity(
            headline = "राजस्थान में नए 41 जिलों के प्रशासनिक मानचित्र व सीमाओं का अद्यतन विवरण जारी",
            date = "Today • 29 Dec 2026",
            category = "Rajasthan",
            summary = "जयपुर, जोधपुर व सीमावर्ती जिलों की नई भौगोलिक सीमाएं अब आरपीएससी आरएएस प्रारंभिक एवं मुख्य परीक्षा के लिए अद्यतन की गई हैं।",
            tag = "Rajasthan GK",
            isBookmarked = true
        ),
        CurrentAffairEntity(
            headline = "भड़ला और जैसलमेर सौर पार्क ने भारत की कुल नवीकरणीय क्षमता में नया रिकॉर्ड बनाया",
            date = "Today • 29 Dec 2026",
            category = "Rajasthan",
            summary = "राजस्थान देश का शीर्ष सौर ऊर्जा उत्पादक राज्य बना हुआ है; थार मरुस्थल में उच्च सूर्यातप (insolation) इसका मुख्य कारण है।",
            tag = "Economy & Energy"
        ),
        CurrentAffairEntity(
            headline = "भारत के डिजिटल लोकतंत्र और संसद सत्र में ई-विधान (NeVA) प्रणाली का विस्तार",
            date = "Yesterday • 28 Dec 2026",
            category = "National",
            summary = "पेपरलेस विधान प्रक्रिया से राज्य विधानसभाओं की कार्यक्षमता और पारदर्शिता में वृद्धि, Class 8–12 Polity के लिए महत्वपूर्ण।",
            tag = "Polity"
        ),
        CurrentAffairEntity(
            headline = "इसरो ने नए संचार उपग्रह के प्रक्षेपण की तैयारी पूरी की, स्वदेशी क्रायोजेनिक तकनीक का प्रयोग",
            date = "27 Dec 2026",
            category = "National",
            summary = "ग्रामीण शिक्षा और टेली-मेडिसिन नेटवर्क को मजबूत करने हेतु जीसैट श्रेणी के नए उपग्रह की घोषणा।",
            tag = "Science & Tech"
        )
    )

    fun initialQuestions(): List<QuestionEntity> = listOf(
        QuestionEntity(
            subjectTag = "Rajasthan GK",
            examTag = "RPSC RAS",
            category = "OMR",
            questionText = "क्षेत्रफल की दृष्टि से भारत में राजस्थान का कौन सा स्थान है? (What is Rajasthan's rank by area in India?)",
            optionA = "दूसरा (Second)",
            optionB = "प्रथम (First)",
            optionC = "तीसरा (Third)",
            optionD = "चौथा (Fourth)",
            correctIndex = 1,
            explanation = "मध्य प्रदेश से छत्तीसगढ़ के विभाजन (1 नवंबर 2000) के बाद से राजस्थान 3,42,239 वर्ग किमी क्षेत्रफल के साथ भारत का सबसे बड़ा राज्य है।",
            isBookmarked = true
        ),
        QuestionEntity(
            subjectTag = "Rajasthan GK",
            examTag = "RPSC RAS",
            category = "OMR",
            questionText = "राजस्थान के साथ किस देश की अंतर्राष्ट्रीय सीमा लगती है और उसका नाम क्या है?",
            optionA = "चीन - मैकमोहन रेखा",
            optionB = "बांग्लादेश - डूरंड रेखा",
            optionC = "पाकिस्तान - रेडक्लिफ रेखा (1070 किमी)",
            optionD = "नेपाल - सुनौली सीमा",
            correctIndex = 2,
            explanation = "राजस्थान की अंतर्राष्ट्रीय सीमा पाकिस्तान के साथ 1070 किमी लंबी है, जिसे रेडक्लिफ रेखा कहा जाता है।"
        ),
        QuestionEntity(
            subjectTag = "Rajasthan GK",
            examTag = "RPSC RAS",
            category = "DPP",
            questionText = "अरावली पर्वतमाला की सर्वोच्च चोटी 'गुरु शिखर' की ऊँचाई कितनी है?",
            optionA = "1597 मीटर",
            optionB = "1722 मीटर",
            optionC = "1431 मीटर",
            optionD = "1380 मीटर",
            correctIndex = 1,
            explanation = "गुरु शिखर सिरोही जिले के माउंट आबू में स्थित है जिसकी ऊँचाई 1722 मीटर (दत्तात्रेय मंदिर सहित 1727 मीटर) है।"
        ),
        QuestionEntity(
            subjectTag = "Polity",
            examTag = "Class 8 NCERT",
            category = "Chapter",
            questionText = "भारतीय संसद के मुख्य अंग कौन-कौन से हैं? (Which are the main organs of the Indian Parliament?)",
            optionA = "केवल लोकसभा और राज्यसभा",
            optionB = "राष्ट्रपति, राज्यसभा और लोकसभा",
            optionC = "प्रधानमंत्री और मंत्रिपरिषद",
            optionD = "सर्वोच्च न्यायालय और लोकसभा",
            correctIndex = 1,
            explanation = "संविधान के अनुच्छेद 79 के अनुसार भारत की संसद राष्ट्रपति और दो सदनों (राज्यसभा व लोकसभा) से मिलकर बनती है।"
        ),
        QuestionEntity(
            subjectTag = "Polity",
            examTag = "Class 8 NCERT",
            category = "DPP",
            questionText = "लोकसभा में बहुमत सिद्ध करने के लिए किसी दल को सामान्यतः कितने प्रतिशत से अधिक सीटों की आवश्यकता होती है?",
            optionA = "एक तिहाई (33%)",
            optionB = "दो तिहाई (66%)",
            optionC = "आधे से अधिक (50% + 1 = 272 सीटें)",
            optionD = "केवल 200 सीटें",
            correctIndex = 2,
            explanation = "543 निर्वाचित लोकसभा सीटों में बहुमत का जादुई आंकड़ा 272 (आधे से अधिक) होता है।"
        ),
        QuestionEntity(
            subjectTag = "Maths",
            examTag = "Sainik School",
            category = "OMR",
            questionText = "यदि किसी वर्ग की भुजा 12 सेमी है, तो उसका परिमाप और क्षेत्रफल क्या होगा?",
            optionA = "48 सेमी, 144 सेमी²",
            optionB = "36 सेमी, 120 सेमी²",
            optionC = "48 सेमी, 124 सेमी²",
            optionD = "24 सेमी, 144 सेमी²",
            correctIndex = 0,
            explanation = "परिमाप = 4 × भुजा = 4 × 12 = 48 सेमी; क्षेत्रफल = भुजा² = 12² = 144 सेमी²।"
        ),
        QuestionEntity(
            subjectTag = "Maths",
            examTag = "Sainik School",
            category = "Sectional",
            questionText = "√625 + 15² का मान क्या होगा?",
            optionA = "225",
            optionB = "240",
            optionC = "250",
            optionD = "275",
            correctIndex = 2,
            explanation = "√625 = 25 और 15² = 225, अतः 25 + 225 = 250।"
        ),
        QuestionEntity(
            subjectTag = "Rajasthan GK",
            examTag = "PYQ 2024",
            category = "PYQ",
            questionText = "कर्क रेखा (Tropic of Cancer) राजस्थान के किन दो जिलों से होकर गुजरती है?",
            optionA = "उदयपुर और चित्तौड़गढ़",
            optionB = "डूंगरपुर और बांसवाड़ा",
            optionC = "प्रतापगढ़ और झालावाड़",
            optionD = "सिरोही और पाली",
            correctIndex = 1,
            explanation = "कर्क रेखा राजस्थान के दक्षिणी जिलों डूंगरपुर (चिखली गांव) और बांसवाड़ा (कुशलगढ़ के पास) से होकर गुजरती है।",
            isMistake = true
        ),
        QuestionEntity(
            subjectTag = "Science",
            examTag = "SSC CGL",
            category = "PYQ",
            questionText = "प्रकाश वर्ष (Light Year) किसकी इकाई है?",
            optionA = "समय (Time)",
            optionB = "खगोलीय दूरी (Astronomical Distance)",
            optionC = "प्रकाश की तीव्रता",
            optionD = "ध्वनि की चाल",
            correctIndex = 1,
            explanation = "प्रकाश द्वारा निर्वात में एक वर्ष में तय की गई दूरी को प्रकाश वर्ष कहते हैं।"
        ),
        QuestionEntity(
            subjectTag = "History",
            examTag = "RPSC RAS",
            category = "OMR",
            questionText = "हल्दीघाटी का ऐतिहासिक युद्ध किस वर्ष लड़ा गया था?",
            optionA = "1568 ई.",
            optionB = "1576 ई.",
            optionC = "1582 ई.",
            optionD = "1597 ई.",
            correctIndex = 1,
            explanation = "हल्दीघाटी का प्रसिद्ध युद्ध 18 जून 1576 को महाराणा प्रताप और अकबर की सेना (मानसिंह) के मध्य लड़ा गया।"
        ),
        QuestionEntity(
            subjectTag = "Polity",
            examTag = "RPSC RAS",
            category = "Sectional",
            questionText = "भारत में राज्य चुनाव आयोग (State Election Commission) मुख्य रूप से किसके चुनाव कराता है?",
            optionA = "राष्ट्रपति व उपराष्ट्रपति",
            optionB = "लोकसभा",
            optionC = "पंचायती राज और नगर पालिकाएं",
            optionD = "विधानसभा",
            correctIndex = 2,
            explanation = "अनुच्छेद 243K और 243ZA के तहत राज्य निर्वाचन आयोग स्थानीय स्वशासन (पंचायत व निकाय) के चुनाव कराता है।"
        ),
        QuestionEntity(
            subjectTag = "English",
            examTag = "SSC CGL",
            category = "PYQ",
            questionText = "Choose the correct synonym of 'RESILIENT':",
            optionA = "Fragile",
            optionB = "Adaptable & Strong",
            optionC = "Stubborn",
            optionD = "Hesitant",
            correctIndex = 1,
            explanation = "Resilient means able to withstand or recover quickly from difficult conditions (लचीला व मजबूत)।"
        )
    )

    fun initialVocab(): List<VocabCardEntity> = listOf(
        VocabCardEntity(
            word = "Resilient",
            examTag = "RAS / SSC 2024",
            hindiMeaning = "लचीला / कठिन परिस्थितियों से उबरने वाला",
            synonyms = "Durable, Flexible, Hardy, Tough",
            antonyms = "Fragile, Weak, Brittle",
            exampleSentence = "Desert plants in the Thar are remarkably resilient to extreme heat."
        ),
        VocabCardEntity(
            word = "Ubiquitous",
            examTag = "SSC CGL 2024",
            hindiMeaning = "सर्वव्यापी / हर जगह मौजूद",
            synonyms = "Omnipresent, Pervasive, Universal",
            antonyms = "Rare, Scarce, Uncommon",
            exampleSentence = "Smartphones have become ubiquitous in modern exam preparation."
        ),
        VocabCardEntity(
            word = "Pragmatic",
            examTag = "RAS Paper IV",
            hindiMeaning = "व्यावहारिक / यथार्थवादी",
            synonyms = "Practical, Realistic, Sensible",
            antonyms = "Idealistic, Impractical, Theoretical",
            exampleSentence = "A pragmatic study schedule beats an overly ambitious one."
        ),
        VocabCardEntity(
            word = "Eloquent",
            examTag = "SSC CHSL 2023",
            hindiMeaning = "सुवक्ता / प्रभावशाली भाषण देने वाला",
            synonyms = "Articulate, Expressive, Fluent",
            antonyms = "Inarticulate, Hesitant, Tongue-tied",
            exampleSentence = "The officer delivered an eloquent address during the seminar."
        ),
        VocabCardEntity(
            word = "Mitigate",
            examTag = "RAS Mains 2024",
            hindiMeaning = "कम करना / गंभीरता घटाना",
            synonyms = "Alleviate, Reduce, Lessen, Ease",
            antonyms = "Aggravate, Intensify, Worsen",
            exampleSentence = "Solar energy projects help mitigate carbon emissions across Rajasthan."
        ),
        VocabCardEntity(
            word = "Tenacious",
            examTag = "CPO / NDA 2024",
            hindiMeaning = "दृढ़ निश्चयी / अटल",
            synonyms = "Persistent, Determined, Resolute",
            antonyms = "Yielding, Irresolute, Weak",
            exampleSentence = "Tenacious aspirants clear RPSC RAS with consistent daily revision."
        ),
        VocabCardEntity(
            word = "Benevolent",
            examTag = "Sainik / SSC 2023",
            hindiMeaning = "दयालु / परोपकारी",
            synonyms = "Kind, Compassionate, Generous",
            antonyms = "Cruel, Malevolent, Selfish",
            exampleSentence = "The benevolent ruler built stepwells (baoris) for travelers."
        ),
        VocabCardEntity(
            word = "Ephemeral",
            examTag = "RAS / SSC 2024",
            hindiMeaning = "क्षणभंगुर / अल्पकालिक",
            synonyms = "Transient, Fleeting, Brief",
            antonyms = "Permanent, Eternal, Enduring",
            exampleSentence = "Shortcuts provide ephemeral confidence; deep concepts last forever."
        )
    )

    fun initialChat(): List<ChatMessageEntity> = listOf(
        ChatMessageEntity(
            lectureId = 1,
            senderName = "Rajveer Sir",
            isTeacher = true,
            message = "नमस्ते साथियों! आज हम अद्यतन 41 जिलों के अनुसार स्थिति व विस्तार समझेंगे। अपने नोट्स खोल लें।",
            timestampLabel = "02:14"
        ),
        ChatMessageEntity(
            lectureId = 1,
            senderName = "Priya_Jaipur",
            isTeacher = false,
            message = "Sir, international border length 1070 km hi rahegi na?",
            timestampLabel = "05:40"
        ),
        ChatMessageEntity(
            lectureId = 1,
            senderName = "Rajveer Sir",
            isTeacher = true,
            message = "बिल्कुल प्रिया! कुल अंतर्राष्ट्रीय सीमा 1070 km ही है और कुल स्थलीय सीमा 5920 km है।",
            timestampLabel = "06:12"
        ),
        ChatMessageEntity(
            lectureId = 1,
            senderName = "Arjun_RAS27",
            isTeacher = false,
            message = "1.5x speed aur timestamp note feature zabardast hai 🔥",
            timestampLabel = "09:05"
        )
    )

    fun initialCustomTrack(): List<CustomTrackItemEntity> = listOf(
        CustomTrackItemEntity(title = "Rajasthan Geography (41 Districts)", category = "RAS GK", teacherName = "Rajveer Sir", isSelected = true),
        CustomTrackItemEntity(title = "Class 8 Polity: Parliament & Elections", category = "NCERT", teacherName = "Dr. Ananya Sharma", isSelected = true),
        CustomTrackItemEntity(title = "Maths Algebra & Speed Tricks", category = "Quant", teacherName = "Vikram Rathore Sir", isSelected = false),
        CustomTrackItemEntity(title = "Rajasthan Art, Forts & Folk Dances", category = "Culture", teacherName = "Dinesh Gehlot Sir", isSelected = true),
        CustomTrackItemEntity(title = "PYQ English Vocab & Idioms", category = "English", teacherName = "Mohit Sir", isSelected = false),
        CustomTrackItemEntity(title = "Daily Mains 50-Word Answer Writing", category = "Mains", teacherName = "Springboard Panel", isSelected = true),
        CustomTrackItemEntity(title = "Sainik School Mental Ability OMR", category = "Reasoning", teacherName = "Vikram Rathore Sir", isSelected = false),
        CustomTrackItemEntity(title = "Rajasthan Economic Survey Highlights", category = "Economy", teacherName = "Rajveer Sir", isSelected = false)
    )

    fun initialPdfLibrary(): List<PdfResourceEntity> = listOf(
        PdfResourceEntity(
            title = "हमारा राजस्थान: स्थिति व विस्तार (Ch. 1)",
            subject = "Rajasthan GK",
            examTag = "RAS + RBSE",
            pages = 18,
            isDownloaded = true,
            isAudioAvailable = true,
            summaryText = "अक्षांशीय विस्तार: 23°3' N से 30°12' N\nदेशांतरीय विस्तार: 69°30' E से 78°17' E\nक्षेत्रफल: 3,42,239 वर्ग किमी (भारत का 10.41%)\nकुल अंतर्राष्ट्रीय सीमा: 1,070 किमी (रेडक्लिफ रेखा)"
        ),
        PdfResourceEntity(
            title = "Class 8 Polity: संसद और चुनाव प्रणाली",
            subject = "Polity",
            examTag = "NCERT",
            pages = 14,
            isDownloaded = false,
            isAudioAvailable = true,
            summaryText = "संसद के 3 अंग: राष्ट्रपति, राज्यसभा, लोकसभा।\nसार्वभौमिक वयस्क मताधिकार: 18+ वर्ष।\nईवीएम (EVM) व आदर्श आचार संहिता।\nRBSE बनाम NCERT मुख्य अंतर तालिका सहित।"
        ),
        PdfResourceEntity(
            title = "अरावली एवं थार मरुस्थल माइंड मैप",
            subject = "Geography",
            examTag = "RAS Mains",
            pages = 9,
            isDownloaded = true,
            isAudioAvailable = false,
            summaryText = "गुरु शिखर (1722m), सेर (1597m), दिलवाड़ा (1442m)।\nथार का मरुस्थल राज्य के 61.11% क्षेत्र में फैला है और 40% जनसंख्या निवास करती है।"
        ),
        PdfResourceEntity(
            title = "Vedic Speed Maths & Roots Cheat Sheet",
            subject = "Maths",
            examTag = "SSC / Sainik",
            pages = 12,
            isDownloaded = false,
            isAudioAvailable = true,
            summaryText = "1 से 50 तक वर्ग (Squares), 1 से 25 तक घन (Cubes), इकाई अंक से वर्गमूल ट्रिक, और तेज़ गुणा करने का ऊर्ध्व-तिर्यग्भ्याम् सूत्र।"
        ),
        PdfResourceEntity(
            title = "Monthly Current Affairs Digest (Dec 2026)",
            subject = "Current Affairs",
            examTag = "All Exams",
            pages = 26,
            isDownloaded = false,
            isAudioAvailable = true,
            summaryText = "राजस्थान के सौर पार्क, नए प्रशासनिक संभाग व जिले, राष्ट्रीय ई-विधान परियोजना, और महत्वपूर्ण पुरस्कार व सूचकांक।"
        )
    )
}
