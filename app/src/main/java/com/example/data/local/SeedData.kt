package com.example.data.local

object SeedData {

    fun initialBatches(): List<BatchEntity> = listOf(
        BatchEntity(
            id = 1,
            title = "RPSC RAS Prelims + Mains Foundation",
            targetExam = "RPSC RAS",
            teacherName = "Rajveer Sir & Senior RAS Panel",
            bannerColorHex = "#F59E0B",
            bannerSecondaryHex = "#EA580C",
            description = "Complete RPSC RAS syllabus: Rajasthan Geography (updated districts), History of Mewar & Marwar, Art & Culture, Indian Polity (Constitution), Economy & Mains 50-word Answer Writing.",
            isKhazana = false
        ),
        BatchEntity(
            id = 2,
            title = "Sainik School (AISSEE) Class 6 & 9",
            targetExam = "Sainik School",
            teacherName = "Vikram Rathore Sir",
            bannerColorHex = "#2563EB",
            bannerSecondaryHex = "#06B6D4",
            description = "NTA AISSEE syllabus: Mathematics, Intelligence / Reasoning, English & Hindi Language, General Knowledge with realistic OMR bubble sheet practice.",
            isKhazana = false
        ),
        BatchEntity(
            id = 3,
            title = "RMS (राष्ट्रीय मिलिट्री स्कूल) CET Batch",
            targetExam = "RMS",
            teacherName = "Col. Devendra Singh (Retd.) Mentor Team",
            bannerColorHex = "#10B981",
            bannerSecondaryHex = "#0D9488",
            description = "Rashtriya Military School CET (Chail, Ajmer, Belgaum, Bengaluru, Dholpur): Arithmetic, General Intelligence, English & Static Defence GK.",
            isKhazana = false
        ),
        BatchEntity(
            id = 4,
            title = "RIMC (राष्ट्रीय इंडियन मिलिट्री कॉलेज) Dehradun",
            targetExam = "RIMC",
            teacherName = "Maj. Gen. Faculty Guidance",
            bannerColorHex = "#7C3AED",
            bannerSecondaryHex = "#4338CA",
            description = "Subjective Maths problem solving, Descriptive English Essay & Grammar, and India/Defence General Knowledge aligned with RIMC Dehradun entrance.",
            isKhazana = false
        ),
        BatchEntity(
            id = 5,
            title = "JNV (जवाहर नवोदय विद्यालय) JNVST Batch",
            targetExam = "JNV",
            teacherName = "Sunita Sharma Ma'am",
            bannerColorHex = "#E11D48",
            bannerSecondaryHex = "#F59E0B",
            description = "Navodaya Vidyalaya Selection Test (Class 6 & 9): Mental Ability (Figures), Arithmetic Test, and Language Passage Comprehension with OMR sheets.",
            isKhazana = false
        ),
        BatchEntity(
            id = 6,
            title = "Class 8–12 NCERT & RBSE Foundation",
            targetExam = "Class 8–12",
            teacherName = "Dr. Ananya Sharma",
            bannerColorHex = "#0D9488",
            bannerSecondaryHex = "#1E1B4B",
            description = "Board-focused conceptual learning for Class 8, 9, 10, 11 & 12 (RBSE + NCERT): Polity, Geography, History, Science & Mathematics forming the foundation for RPSC RAS.",
            isKhazana = true
        ),
        BatchEntity(
            id = 7,
            title = "Rajasthan GK Revision Khazana",
            targetExam = "RPSC RAS",
            teacherName = "Dinesh Gehlot Sir",
            bannerColorHex = "#EA580C",
            bannerSecondaryHex = "#7C2D12",
            description = "High-yield revision archive covering Rajasthan Forts (UNESCO), Rivers, Aravalli Peaks, Folk Dances, Sanctuaries & Constitutional Bodies.",
            isKhazana = true
        )
    )

    fun initialLectures(): List<LectureEntity> = listOf(
        LectureEntity(
            id = 1,
            batchId = 1,
            chapterName = "हमारा राजस्थान • Ch. 1",
            title = "राजस्थान: स्थिति, विस्तार एवं सीमाएं (3,42,239 वर्ग किमी)",
            teacherName = "Rajveer Sir",
            videoUrl = "",
            youtubeId = "",
            pdfTitle = "Rajasthan_Location_Extent_Notes.pdf",
            pdfUrl = "local://rajasthan_ch1.pdf",
            defaultSpeed = 1.0f,
            durationSec = 3120,
            isLive = true,
            liveViewers = 0,
            isCompleted = false
        ),
        LectureEntity(
            id = 2,
            batchId = 1,
            chapterName = "Rajasthan Geography • Ch. 2",
            title = "भौतिक प्रदेश: थार मरुस्थल, अरावली पर्वतमाला व पठार",
            teacherName = "Rajveer Sir",
            videoUrl = "",
            youtubeId = "",
            pdfTitle = "Aravalli_Thar_Geography_Notes.pdf",
            pdfUrl = "local://aravalli_ch2.pdf",
            defaultSpeed = 1.25f,
            durationSec = 2850,
            isLive = false,
            liveViewers = 0,
            isCompleted = false
        ),
        LectureEntity(
            id = 3,
            batchId = 2,
            chapterName = "AISSEE Maths • Ch. 1",
            title = "Number System, HCF/LCM & Perimeter–Area OMR Tricks",
            teacherName = "Vikram Rathore Sir",
            videoUrl = "",
            youtubeId = "",
            pdfTitle = "Sainik_School_Maths_Formula_Sheet.pdf",
            pdfUrl = "local://sainik_maths.pdf",
            defaultSpeed = 1.0f,
            durationSec = 2400,
            isLive = false,
            liveViewers = 0,
            isCompleted = false
        ),
        LectureEntity(
            id = 4,
            batchId = 3,
            chapterName = "RMS CET Intelligence",
            title = "Analogy, Number Series & Blood Relation Shortcuts",
            teacherName = "RMS Mentor Team",
            videoUrl = "",
            youtubeId = "",
            pdfTitle = "RMS_CET_Reasoning_Practice.pdf",
            pdfUrl = "local://rms_reasoning.pdf",
            defaultSpeed = 1.0f,
            durationSec = 2160,
            isLive = false,
            liveViewers = 0,
            isCompleted = false
        ),
        LectureEntity(
            id = 5,
            batchId = 4,
            chapterName = "RIMC Descriptive English",
            title = "Essay Writing, Active–Passive Voice & Comprehension",
            teacherName = "RIMC Faculty",
            videoUrl = "",
            youtubeId = "",
            pdfTitle = "RIMC_English_Grammar_Guide.pdf",
            pdfUrl = "local://rimc_english.pdf",
            defaultSpeed = 1.0f,
            durationSec = 2700,
            isLive = false,
            liveViewers = 0,
            isCompleted = false
        ),
        LectureEntity(
            id = 6,
            batchId = 5,
            chapterName = "JNVST Mental Ability",
            title = "Mirror Image, Paper Folding & Odd-Man-Out Figures",
            teacherName = "Sunita Sharma Ma'am",
            videoUrl = "",
            youtubeId = "",
            pdfTitle = "JNV_Mental_Ability_Workbook.pdf",
            pdfUrl = "local://jnv_mental.pdf",
            defaultSpeed = 1.0f,
            durationSec = 1980,
            isLive = false,
            liveViewers = 0,
            isCompleted = false
        ),
        LectureEntity(
            id = 7,
            batchId = 6,
            chapterName = "Class 8 Polity (NCERT/RBSE)",
            title = "भारतीय संसद एवं चुनाव प्रणाली (Parliament & Elections)",
            teacherName = "Dr. Ananya Sharma",
            videoUrl = "",
            youtubeId = "",
            pdfTitle = "Class8_Polity_Parliament_Notes.pdf",
            pdfUrl = "local://polity_ch3.pdf",
            defaultSpeed = 1.0f,
            durationSec = 2520,
            isLive = false,
            liveViewers = 0,
            isCompleted = false
        ),
        LectureEntity(
            id = 8,
            batchId = 7,
            chapterName = "Rajasthan Art & Culture",
            title = "राजस्थान के प्रमुख दुर्ग (UNESCO World Heritage Hill Forts)",
            teacherName = "Dinesh Gehlot Sir",
            videoUrl = "",
            youtubeId = "",
            pdfTitle = "Rajasthan_6_Hill_Forts_Notes.pdf",
            pdfUrl = "local://forts_notes.pdf",
            defaultSpeed = 1.0f,
            durationSec = 3000,
            isLive = false,
            liveViewers = 0,
            isCompleted = false
        )
    )

    fun initialCurrentAffairs(): List<CurrentAffairEntity> = listOf(
        CurrentAffairEntity(
            headline = "राजस्थान क्षेत्रफल, सीमाएं एवं प्रशासनिक इकाइयाँ (RPSC RAS Foundation Fact)",
            date = "Static + Current • Rajasthan GK",
            category = "Rajasthan",
            summary = "राजस्थान का कुल क्षेत्रफल 3,42,239 वर्ग किमी (भारत का 10.41%) है। पाकिस्तान के साथ अंतर्राष्ट्रीय सीमा (रेडक्लिफ रेखा) 1,070 किमी एवं कुल स्थलीय सीमा 5,920 किमी है।",
            tag = "RPSC RAS",
            isBookmarked = true
        ),
        CurrentAffairEntity(
            headline = "राजस्थान के 6 UNESCO विश्व धरोहर पहाड़ी दुर्ग (Hill Forts of Rajasthan)",
            date = "Art & Culture • RAS / RMS / Sainik",
            category = "Rajasthan",
            summary = "2013 में यूनेस्को सूची में शामिल दुर्ग: चित्तौड़गढ़, कुम्भलगढ़, रणथंभौर, गागरोन, आमेर एवं जैसलमेर (सोनार किला)।",
            tag = "Rajasthan GK"
        ),
        CurrentAffairEntity(
            headline = "भड़ला सोलर पार्क (फलौदी, राजस्थान): भारत का विशालतम सौर ऊर्जा केंद्र",
            date = "Economy & Geography • RPSC RAS",
            category = "Rajasthan",
            summary = "उच्च सौर विकिरण (Solar Insolation) के कारण राजस्थान भारत के नवीकरणीय सौर ऊर्जा उत्पादन में अग्रणी राज्य है।",
            tag = "Geography"
        ),
        CurrentAffairEntity(
            headline = "भारत के राष्ट्रीय मिलिट्री स्कूल (RMS) — देश के 5 प्रमुख केंद्र",
            date = "Defence Schools Guide • RMS",
            category = "National",
            summary = "भारत में 5 राष्ट्रीय मिलिट्री स्कूल हैं: चैल (हिमाचल), अजमेर (राजस्थान), बेलगाम (कर्नाटक), बेंगलुरु (कर्नाटक) और धौलपुर (राजस्थान)।",
            tag = "RMS / Sainik"
        ),
        CurrentAffairEntity(
            headline = "भारतीय संविधान अनुच्छेद 79: संसद की संरचना (Class 8–12 NCERT Polity)",
            date = "Polity • Class 8–12 & RAS",
            category = "National",
            summary = "अनुच्छेद 79 के अंतर्गत भारत की संसद में राष्ट्रपति और दो सदन — राज्यसभा (उच्च सदन) एवं लोकसभा (निम्न सदन) सम्मिलित हैं।",
            tag = "NCERT Polity"
        )
    )

    fun initialQuestions(): List<QuestionEntity> = listOf(
        // RPSC RAS Authentic Questions
        QuestionEntity(
            subjectTag = "Rajasthan GK",
            examTag = "RPSC RAS",
            category = "OMR",
            questionText = "क्षेत्रफल की दृष्टि से भारत में राजस्थान का कौन सा स्थान है?",
            optionA = "दूसरा",
            optionB = "प्रथम",
            optionC = "तीसरा",
            optionD = "चौथा",
            correctIndex = 1,
            explanation = "1 नवंबर 2000 को छत्तीसगढ़ के गठन के बाद राजस्थान (3,42,239 वर्ग किमी) क्षेत्रफल की दृष्टि से भारत का प्रथम राज्य है।",
            isBookmarked = true
        ),
        QuestionEntity(
            subjectTag = "Rajasthan GK",
            examTag = "RPSC RAS",
            category = "OMR",
            questionText = "राजस्थान के साथ पाकिस्तान की अंतर्राष्ट्रीय सीमा (रेडक्लिफ रेखा) की लंबाई कितनी है?",
            optionA = "970 किमी",
            optionB = "1,070 किमी",
            optionC = "1,250 किमी",
            optionD = "890 किमी",
            correctIndex = 1,
            explanation = "रेडक्लिफ रेखा की राजस्थान में कुल लंबाई 1,070 किमी है जबकि कुल स्थलीय सीमा 5,920 किमी है।"
        ),
        QuestionEntity(
            subjectTag = "Rajasthan Geography",
            examTag = "RPSC RAS",
            category = "OMR",
            questionText = "अरावली पर्वतमाला की सर्वोच्च चोटी 'गुरु शिखर' की ऊँचाई कितनी है?",
            optionA = "1,597 मीटर",
            optionB = "1,722 मीटर",
            optionC = "1,442 मीटर",
            optionD = "1,380 मीटर",
            correctIndex = 1,
            explanation = "गुरु शिखर माउंट आबू (सिरोही) में स्थित है; इसकी ऊँचाई 1,722 मीटर (दत्तात्रेय मंदिर सहित 1,727 मीटर) है।"
        ),
        QuestionEntity(
            subjectTag = "Rajasthan History",
            examTag = "RPSC RAS",
            category = "PYQ",
            questionText = "हल्दीघाटी का ऐतिहासिक युद्ध किस तिथि को लड़ा गया था?",
            optionA = "18 जून 1576",
            optionB = "15 मार्च 1527",
            optionC = "21 जून 1568",
            optionD = "10 अप्रैल 1582",
            correctIndex = 0,
            explanation = "हल्दीघाटी का युद्ध 18 जून 1576 को महाराणा प्रताप और अकबर की सेना (मानसिंह) के मध्य लड़ा गया था।"
        ),
        QuestionEntity(
            subjectTag = "Rajasthan Geography",
            examTag = "RPSC RAS",
            category = "PYQ",
            questionText = "कर्क रेखा (Tropic of Cancer) राजस्थान के किन दो जिलों से होकर गुजरती है?",
            optionA = "उदयपुर और चित्तौड़गढ़",
            optionB = "डूंगरपुर और बांसवाड़ा",
            optionC = "प्रतापगढ़ और झालावाड़",
            optionD = "सिरोही और पाली",
            correctIndex = 1,
            explanation = "कर्क रेखा राजस्थान के दक्षिणी जिलों डूंगरपुर और बांसवाड़ा (कुशलगढ़ के निकट) से होकर गुजरती है।"
        ),
        QuestionEntity(
            subjectTag = "Rajasthan Polity",
            examTag = "RPSC RAS",
            category = "DPP",
            questionText = "राज्य निर्वाचन आयोग (State Election Commission) किस अनुच्छेद के अंतर्गत पंचायती राज चुनाव कराता है?",
            optionA = "अनुच्छेद 324",
            optionB = "अनुच्छेद 243K",
            optionC = "अनुच्छेद 280",
            optionD = "अनुच्छेद 163",
            correctIndex = 1,
            explanation = "भारतीय संविधान के अनुच्छेद 243K (पंचायत) एवं 243ZA (नगरपालिका) के अंतर्गत राज्य निर्वाचन आयोग चुनाव कराता है।"
        ),
        // Sainik School (AISSEE) Authentic Questions
        QuestionEntity(
            subjectTag = "Mathematics",
            examTag = "Sainik School",
            category = "OMR",
            questionText = "यदि किसी वर्ग की भुजा 12 सेमी है, तो उसका परिमाप और क्षेत्रफल क्रमशः क्या होगा?",
            optionA = "48 सेमी, 144 सेमी²",
            optionB = "36 सेमी, 120 सेमी²",
            optionC = "48 सेमी, 124 सेमी²",
            optionD = "24 सेमी, 144 सेमी²",
            correctIndex = 0,
            explanation = "परिमाप = 4 × भुजा = 4 × 12 = 48 सेमी; क्षेत्रफल = भुजा² = 12 × 12 = 144 सेमी²।"
        ),
        QuestionEntity(
            subjectTag = "Mathematics",
            examTag = "Sainik School",
            category = "OMR",
            questionText = "√625 + 15² का सही मान क्या है?",
            optionA = "225",
            optionB = "240",
            optionC = "250",
            optionD = "275",
            correctIndex = 2,
            explanation = "√625 = 25 तथा 15² = 225, इसलिए 25 + 225 = 250।"
        ),
        // RMS Authentic Questions
        QuestionEntity(
            subjectTag = "Defence GK",
            examTag = "RMS",
            category = "DPP",
            questionText = "राजस्थान में राष्ट्रीय मिलिट्री स्कूल (RMS) किन दो शहरों में स्थित हैं?",
            optionA = "जयपुर और जोधपुर",
            optionB = "अजमेर और धौलपुर",
            optionC = "उदयपुर और कोटा",
            optionD = "बीकानेर और अलवर",
            correctIndex = 1,
            explanation = "भारत के 5 राष्ट्रीय मिलिट्री स्कूलों में से 2 राजस्थान में हैं: अजमेर एवं धौलपुर।"
        ),
        // RIMC Authentic Questions
        QuestionEntity(
            subjectTag = "English & GK",
            examTag = "RIMC",
            category = "PYQ",
            questionText = "Where is the Rashtriya Indian Military College (RIMC) located?",
            optionA = "Pune, Maharashtra",
            optionB = "Dehradun, Uttarakhand",
            optionC = "Ajmer, Rajasthan",
            optionD = "Khadakwasla, Pune",
            correctIndex = 1,
            explanation = "RIMC (established in 1922) is located in Dehradun, Uttarakhand."
        ),
        // JNV (Jawahar Navodaya Vidyalaya) Authentic Questions
        QuestionEntity(
            subjectTag = "Arithmetic",
            examTag = "JNV",
            category = "OMR",
            questionText = "सबसे छोटी अभाज्य संख्या (Smallest Prime Number) कौन सी है?",
            optionA = "0",
            optionB = "1",
            optionC = "2",
            optionD = "3",
            correctIndex = 2,
            explanation = "2 सबसे छोटी और एकमात्र सम (even) अभाज्य संख्या है।"
        ),
        // Class 8-12 NCERT / RBSE Authentic Questions
        QuestionEntity(
            subjectTag = "Polity",
            examTag = "Class 8 NCERT",
            category = "Chapter",
            questionText = "संविधान के अनुच्छेद 79 के अनुसार भारतीय संसद के अंग हैं:",
            optionA = "केवल लोकसभा और राज्यसभा",
            optionB = "राष्ट्रपति, राज्यसभा और लोकसभा",
            optionC = "प्रधानमंत्री और मंत्रिपरिषद",
            optionD = "सर्वोच्च न्यायालय और लोकसभा",
            correctIndex = 1,
            explanation = "अनुच्छेद 79 के तहत भारत की संसद राष्ट्रपति और दोनों सदनों (राज्यसभा व लोकसभा) से मिलकर बनती है।"
        ),
        QuestionEntity(
            subjectTag = "Polity",
            examTag = "Class 8 NCERT",
            category = "DPP",
            questionText = "लोकसभा की 543 निर्वाचित सीटों में सामान्य बहुमत का आंकड़ा कितना होता है?",
            optionA = "250",
            optionB = "272",
            optionC = "300",
            optionD = "362",
            correctIndex = 1,
            explanation = "लोकसभा में आधे से अधिक (543 ÷ 2 + 1) अर्थात् 272 सीटें बहुमत के लिए आवश्यक हैं।"
        ),
        QuestionEntity(
            subjectTag = "Science",
            examTag = "Class 9–10 NCERT",
            category = "Chapter",
            questionText = "प्रकाश वर्ष (Light Year) किस भौतिक राशि की इकाई है?",
            optionA = "समय",
            optionB = "खगोलीय दूरी",
            optionC = "प्रकाश की तीव्रता",
            optionD = "ध्वनि की चाल",
            correctIndex = 1,
            explanation = "निर्वात में प्रकाश द्वारा एक वर्ष में तय की गई दूरी को एक प्रकाश वर्ष कहते हैं।"
        )
    )

    fun initialVocab(): List<VocabCardEntity> = listOf(
        VocabCardEntity(
            word = "Resilient",
            examTag = "RPSC RAS / RIMC",
            hindiMeaning = "लचीला / कठिन परिस्थितियों से उबरने वाला",
            synonyms = "Durable, Flexible, Hardy, Tough",
            antonyms = "Fragile, Weak, Brittle",
            exampleSentence = "Desert plants in the Thar are remarkably resilient to extreme heat."
        ),
        VocabCardEntity(
            word = "Discipline",
            examTag = "Sainik / RMS / RIMC",
            hindiMeaning = "अनुशासन / नियमित अभ्यास",
            synonyms = "Self-control, Order, Restraint",
            antonyms = "Indiscipline, Chaos, Disorder",
            exampleSentence = "Strict discipline is the hallmark of Sainik School and RMS cadets."
        ),
        VocabCardEntity(
            word = "Pragmatic",
            examTag = "RAS Mains Paper IV",
            hindiMeaning = "व्यावहारिक / यथार्थवादी",
            synonyms = "Practical, Realistic, Sensible",
            antonyms = "Idealistic, Impractical",
            exampleSentence = "A pragmatic revision plan ensures full syllabus coverage before exams."
        ),
        VocabCardEntity(
            word = "Tenacious",
            examTag = "RIMC / RAS",
            hindiMeaning = "दृढ़ निश्चयी / अटल",
            synonyms = "Persistent, Determined, Resolute",
            antonyms = "Yielding, Weak, Hesitant",
            exampleSentence = "Tenacious aspirants solve daily OMR sheets without skipping a day."
        ),
        VocabCardEntity(
            word = "Benevolent",
            examTag = "Class 8–12 / Sainik",
            hindiMeaning = "दयालु / परोपकारी",
            synonyms = "Kind, Compassionate, Generous",
            antonyms = "Cruel, Selfish, Harsh",
            exampleSentence = "Benevolent rulers constructed baoris (stepwells) across Rajasthan."
        ),
        VocabCardEntity(
            word = "Mitigate",
            examTag = "RAS Mains 2024",
            hindiMeaning = "कम करना / प्रभाव घटाना",
            synonyms = "Alleviate, Reduce, Lessen",
            antonyms = "Aggravate, Intensify, Worsen",
            exampleSentence = "Solar energy parks in Rajasthan help mitigate carbon emissions."
        ),
        VocabCardEntity(
            word = "Valor",
            examTag = "RMS / RIMC / History",
            hindiMeaning = "वीरता / पराक्रम",
            synonyms = "Bravery, Courage, Heroism",
            antonyms = "Cowardice, Fear, Timidity",
            exampleSentence = "The valor of Maharana Pratap at Haldighati inspires generations."
        ),
        VocabCardEntity(
            word = "Sovereign",
            examTag = "Class 8–12 Polity",
            hindiMeaning = "संप्रभु / स्वतंत्र सर्वोच्च शक्ति वाला",
            synonyms = "Independent, Autonomous, Supreme",
            antonyms = "Dependent, Subordinate",
            exampleSentence = "The Preamble declares India a Sovereign, Socialist, Secular, Democratic Republic."
        )
    )

    fun initialChat(): List<ChatMessageEntity> = listOf(
        ChatMessageEntity(
            lectureId = 1,
            senderName = "Rajveer Sir",
            isTeacher = true,
            message = "नमस्ते विद्यार्थियों! इस कक्षा में हम राजस्थान की स्थिति, विस्तार, अक्षांश–देशांतर व सीमाओं का अध्ययन करेंगे। अपने प्रश्न चैट में लिखें।",
            timestampLabel = "01:00"
        )
    )

    fun initialCustomTrack(): List<CustomTrackItemEntity> = listOf(
        CustomTrackItemEntity(title = "RPSC RAS: Rajasthan Geography & Location", category = "RPSC RAS", teacherName = "Rajveer Sir", isSelected = true),
        CustomTrackItemEntity(title = "RPSC RAS: Mewar & Marwar History", category = "RPSC RAS", teacherName = "Dinesh Gehlot Sir", isSelected = true),
        CustomTrackItemEntity(title = "Sainik School (AISSEE) Maths & OMR", category = "Sainik School", teacherName = "Vikram Rathore Sir", isSelected = false),
        CustomTrackItemEntity(title = "RMS (Ajmer/Dholpur) CET Reasoning", category = "RMS", teacherName = "RMS Mentor Team", isSelected = false),
        CustomTrackItemEntity(title = "RIMC Dehradun Descriptive English", category = "RIMC", teacherName = "RIMC Faculty", isSelected = false),
        CustomTrackItemEntity(title = "JNV (JNVST) Mental Ability & Arithmetic", category = "JNV", teacherName = "Sunita Sharma Ma'am", isSelected = false),
        CustomTrackItemEntity(title = "Class 8–12 Polity: Parliament & Elections", category = "Class 8–12", teacherName = "Dr. Ananya Sharma", isSelected = true),
        CustomTrackItemEntity(title = "Daily 50-Word RAS Mains Answer Writing", category = "RPSC RAS", teacherName = "Senior RAS Panel", isSelected = true)
    )

    fun initialPdfLibrary(): List<PdfResourceEntity> = listOf(
        PdfResourceEntity(
            title = "हमारा राजस्थान: स्थिति व विस्तार (Ch. 1)",
            subject = "Rajasthan GK",
            examTag = "RPSC RAS + RBSE",
            pages = 18,
            isDownloaded = false,
            isAudioAvailable = true,
            summaryText = "अक्षांशीय विस्तार: 23°3' N से 30°12' N\nदेशांतरीय विस्तार: 69°30' E से 78°17' E\nक्षेत्रफल: 3,42,239 वर्ग किमी (भारत का 10.41%)\nअंतर्राष्ट्रीय सीमा (रेडक्लिफ रेखा): 1,070 किमी | कुल स्थलीय सीमा: 5,920 किमी"
        ),
        PdfResourceEntity(
            title = "Class 8–12 Polity: संसद और चुनाव प्रणाली",
            subject = "Polity",
            examTag = "NCERT + RBSE",
            pages = 14,
            isDownloaded = false,
            isAudioAvailable = true,
            summaryText = "अनुच्छेद 79: संसद = राष्ट्रपति + राज्यसभा + लोकसभा\nलोकसभा बहुमत आंकड़ा: 272 सीटें (543 में से)\nसार्वभौमिक वयस्क मताधिकार: 18+ वर्ष (अनुच्छेद 326)"
        ),
        PdfResourceEntity(
            title = "अरावली पर्वतमाला प्रमुख चोटियाँ (क्रम अनुसार)",
            subject = "Geography",
            examTag = "RPSC RAS",
            pages = 9,
            isDownloaded = false,
            isAudioAvailable = false,
            summaryText = "1. गुरु शिखर (सिरोही): 1,722m\n2. सेर (सिरोही): 1,597m\n3. दिलवाड़ा (सिरोही): 1,442m\n4. जरगा (उदयपुर): 1,431m\n5. अचलगढ़ (सिरोही): 1,380m"
        ),
        PdfResourceEntity(
            title = "Sainik School / RMS / RIMC / JNV Maths Formula Sheet",
            subject = "Mathematics",
            examTag = "AISSEE / RMS / JNV",
            pages = 16,
            isDownloaded = false,
            isAudioAvailable = true,
            summaryText = "वर्ग परिमाप = 4×भुजा | क्षेत्रफल = भुजा²\nआयत परिमाप = 2(L+B) | साधारण ब्याज = (P×R×T)/100\nLCM × HCF = पहली संख्या × दूसरी संख्या"
        ),
        PdfResourceEntity(
            title = "भारत के 5 RMS, RIMC देहरादून व JNV चयन परीक्षा सार",
            subject = "Defence Schools",
            examTag = "RMS / RIMC / JNV",
            pages = 10,
            isDownloaded = false,
            isAudioAvailable = true,
            summaryText = "RMS केंद्र: चैल, अजमेर, बेलगाम, बेंगलुरु, धौलपुर\nRIMC: देहरादून (स्थापना 1922)\nJNV: नवोदय विद्यालय समिति (JNVST कक्षा 6 व 9)"
        )
    )
}
