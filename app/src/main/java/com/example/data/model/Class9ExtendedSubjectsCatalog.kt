package com.example.data.model

enum class ExamPaperCategory(val label: String) {
    CBSE_SAMPLE("CBSE Sample Paper"),
    HALF_YEARLY("Half-Yearly Exam"),
    ANNUAL("Annual Exam"),
    UNIT_TEST("Unit Test"),
    PERIODIC_TEST("Periodic Test"),
    SCHOOL_PRACTICE("School Practice"),
    PREVIOUS_YEAR("Previous Year Paper"),
    CHAPTER_WISE("Chapter-Wise Practice"),
    IMPORTANT_QS("Important Questions")
}

data class PaperCategoryMeta(
    val category: ExamPaperCategory,
    val difficulty: DifficultyLevel
)

data class GrammarAndVocabCard(
    val id: String,
    val subject: String,
    val title: String,
    val summary: String,
    val rulesAndExamples: List<String>
)

data class SstImportantDate(
    val year: String,
    val eventTitle: String,
    val chapter: String,
    val details: String
)

object Class9ExtendedSubjectsCatalog {

    val sanskritSubject = Class9Subject(
        id = "c9_san",
        name = "Sanskrit",
        textbookTitle = "NCERT Class 9 शेमुषी (भाग-१) एवं अभ्यासवान् भव (2026–27)",
        accentHex = 0xFFFB7185,
        chapters = listOf(
            Class9Chapter(
                id = "c9_san1",
                number = 1,
                title = "भारतीवसन्तगीतिः (वसन्त ऋतु व सरस्वती वन्दना)",
                summary = "पं. जानकीवल्लभ शास्त्री रचित गीत जिसमें माँ सरस्वती से नवीन वीणा बजाने और नवचेतना जगाने की प्रार्थना है।",
                teachingLesson = "1. कवि माँ वाणी (सरस्वती) से प्रार्थना करते हैं कि वे अपनी नई वीणा को मृदु एवं ललित नीति से परिपूर्ण गान के साथ बजाएँ।\n2. वसन्त ऋतु में आम्रवृक्षों की मञ्जरी पीली होकर सुशोभित है, कोयलों के समूह मधुर कूक रहे हैं और मलयाचल की सुगन्धित वायु बह रही है।\n3. मुख्य सन्धि: निनादय + अयम्, मधुरमञ्जरीपिञ्जरीभूत, समीरे + कलिन्दात्मजायाः।",
                solvedExample = "उदाहरण (सन्धि-विच्छेद): 'समुच्छलत्' का सही सन्धि-विच्छेद लिखिए।\nउत्तर: सम् + उच्छलत् (व्यञ्जन/स्वर संयोग)।\n'यस्याम्' में सप्तमी एकवचन (स्त्रीलिङ्ग 'यद्' शब्द) है।",
                keyPoints = listOf(
                    "रचयिता: पण्डित जानकीवल्लभ शास्त्री ('काकली' गीत-संग्रह से संकलित)।",
                    "कवि ने भारत की स्वतन्त्रता और नवीन जागरण के लिए माँ सरस्वती से नवीन वीणा बजाने का आह्वान किया है।"
                ),
                formulas = listOf(
                    "ललित-नीति-लीनाम् = ललितनीत्या लीनाम् (तृतीया तत्पुरुष)",
                    "अलीनाम् = भ्रमराणाम् (पर्यायवाची)  |  रसालाः = आम्राः"
                ),
                questions = listOf(
                    NcertQuestion(
                        id = "c9_san1_q1",
                        type = NcertQuestionType.EXERCISE,
                        marks = 1,
                        referenceTag = "NCERT शेमुषी प्र.1",
                        question = "कविः कां सम्बोधयति? (एकपदेन उत्तरत)",
                        solution = "वाणीम् (सरस्वतीम्)।"
                    ),
                    NcertQuestion(
                        id = "c9_san1_q2",
                        type = NcertQuestionType.EXERCISE,
                        marks = 2,
                        referenceTag = "NCERT शेमुषी प्र.2",
                        question = "वसन्ते किं भवति? (पूर्णवाक्येन उत्तरत)",
                        solution = "वसन्ते सरसाः रसालाः लसन्ति, कोकिलानां कलापाः च कूजन्ति।"
                    ),
                    NcertQuestion(
                        id = "c9_san1_q3",
                        type = NcertQuestionType.EXERCISE,
                        marks = 3,
                        referenceTag = "NCERT शेमुषी प्र.4",
                        question = "कविः भगवतीं भारतीं कस्याः नद्याः तटे मधुमाधवीनां नतां पङ्क्तिम् अवलोक्य वीणां वादयितुं कथयति?",
                        solution = "कविः भगवतीं भारतीं कलिन्दात्मजायाः (यमुनायाः) सवानीरतीरे मधुमाधवीनां नतां पङ्क्तिम् अवलोक्य वीणां वादयितुं कथयति।"
                    )
                )
            ),
            Class9Chapter(
                id = "c9_san2",
                number = 2,
                title = "स्वर्णकाकः (लोभ का दुष्परिणाम व विनम्रता)",
                summary = "पद्मशास्त्री रचित लोककथा जो सिखाती है कि लोभ त्यागकर विनम्र व सन्तोषी बनने से ही सच्चा सुख मिलता है।",
                teachingLesson = "1. एक निर्धन वृद्धा की विनम्र पुत्री ने जब स्वर्णपक्षी कौए से अपने चावल लौटाने की प्रार्थना की, तो कौए ने उसे स्वर्ण-प्रासाद में बुलाकर विनम्रता का फल दिया।\n2. उसने तीन सन्दूकों में से सबसे छोटी मञ्जूषा चुनी जिसमें अमूल्य हीरे निकले।\n3. लोभी वृद्धा की पुत्री ने सबसे बड़ी मञ्जूषा चुनी जिसमें भयंकर काला सर्प निकला—यह लोभ का दुष्परिणाम दर्शाता है।",
                solvedExample = "उदाहरण (प्रत्यय): 'विलोक्य' तथा 'गन्तुम्' में प्रकृति-प्रत्यय पृथक् कीजिए।\nउत्तर: वि + लोक् + ल्यप् = विलोक्य  |  गम् + तुमुन् = गन्तुम्।",
                keyPoints = listOf(
                    "कथा-स्रोत: श्रीपद्मशास्त्री विरचित 'विश्वकथाशतकम्' (बर्मा/म्यांमार की लोककथा)।",
                    "शिक्षा: लोभः पापस्य कारणम् — अहंकार व लालच विनाश लाते हैं।"
                ),
                formulas = listOf(
                    "क्त्वा प्रत्यय: गत्वा (गम् + क्त्वा)  |  तुमुन्: खादितुम्  |  ल्यप्: आदाय"
                ),
                questions = listOf(
                    NcertQuestion(
                        id = "c9_san2_q1",
                        type = NcertQuestionType.EXERCISE,
                        marks = 1,
                        referenceTag = "NCERT शेमुषी प्र.1",
                        question = "निर्धनायाः वृद्धायाः दुहिता कीदृशी आसीत्?",
                        solution = "विनम्रा मनोहरा च आसीत्।"
                    ),
                    NcertQuestion(
                        id = "c9_san2_q2",
                        type = NcertQuestionType.EXERCISE,
                        marks = 3,
                        referenceTag = "NCERT शेमुषी प्र.3",
                        question = "लोभाविष्टा बालिका कीदृशीं मञ्जूषां नयति, तस्यां च किं प्राप्नोति?",
                        solution = "लोभाविष्टा बालिका बृहत्तमां मञ्जूषां नयति। यदा सा ताम् उद्घाटयति तदा तस्यां भीषणः कृष्णसर्पः दृष्टः।"
                    )
                )
            ),
            Class9Chapter(
                id = "c9_san3",
                number = 3,
                title = "गोदोहनम् एवं सूक्तिमौक्तिकम् (सुभाषितानि व व्यवहार)",
                summary = "चतुराङ्ग नाट्य-अंश और विदुरनीति/मनुस्मृति के सुभाषित जो सत्कर्म, परोपकार और समय पर कार्य करने की सीख देते हैं।",
                teachingLesson = "1. 'गोदोहनम्' में चन्दन और मल्लिका एक माह बाद सीधा ३०० सेटक दूध निकालने के लालच में गाय को बिना दुहे रखते हैं; अन्त में गाय लात मारती है—सिखाता है कि समय का कार्य समय पर ही करना चाहिए।\n2. 'सूक्तिमौक्तिकम्' के मुख्य श्लोक: नद्यः स्वयं जल नहीं पीतीं, वृक्ष स्वयं फल नहीं खाते, और सज्जन परोपकार के लिए ही जीते हैं।\n3. गुणेष्वेव हि कर्तव्यः प्रयत्नः पुरुषैः सदा।",
                solvedExample = "उदाहरण (सन्धि): 'प्रकृत्यैव' = प्रकृत्या + एव (वृद्धि सन्धि) | 'अद्यैव' = अद्य + एव।",
                keyPoints = listOf(
                    "'अद्यतनं कार्यम् अद्यैव करणीयम्' — कार्य को टालने से हानि होती है।",
                    "'परोपकाराय सतां विभूतयः' — सज्जनों की सम्पत्ति दूसरों की भलाई के लिए होती है।"
                ),
                formulas = listOf(
                    "वृत्तं यत्नेन संरक्षेत् वित्तमेति च याति च (चरित्र की रक्षा यत्न से करें)"
                ),
                questions = listOf(
                    NcertQuestion(
                        id = "c9_san3_q1",
                        type = NcertQuestionType.EXERCISE,
                        marks = 2,
                        referenceTag = "NCERT शेमुषी प्र.2",
                        question = "अस्माभिः कीदृशं कर्म न आचरणीयम्? ('सूक्तिमौक्तिकम्' आधारेण)",
                        solution = "आत्मनः प्रतिकूलं कर्म परेषां न समाचरेत् (जो स्वयं को अच्छा न लगे वैसा व्यवहार दूसरों से न करें)।"
                    ),
                    NcertQuestion(
                        id = "c9_san3_q2",
                        type = NcertQuestionType.COMPETENCY,
                        marks = 3,
                        referenceTag = "अभ्यासवान् भव 2026–27",
                        question = "व्याकरण अभ्यास: लट् लकार से लृट् लकार में परिवर्तित कीजिए — 'सः पुस्तकं पठति' और 'ते ग्रामं गच्छन्ति'।",
                        solution = "1. सः पुस्तकं पठिष्यति।\n2. ते ग्रामं गमिष्यन्ति।"
                    )
                )
            )
        )
    )

    val itSubject = Class9Subject(
        id = "c9_it",
        name = "Information Technology",
        textbookTitle = "CBSE Class 9 Information Technology (Code 402 — 2026–27)",
        accentHex = 0xFF38BDF8,
        chapters = listOf(
            Class9Chapter(
                id = "c9_it1",
                number = 1,
                title = "Introduction to IT–ITeS Industry & Data Entry Skills",
                summary = "IT vs ITeS, BPO/BPM services, IT applications in Education, Healthcare, Banking, Governance, and Touch Typing ergonomics.",
                teachingLesson = "Step 1: Information Technology (IT) means creating, managing, storing, and exchanging information using computers & networks. ITeS (IT-enabled Services) delivers quality business services like BPO, Call Centres, and Medical Transcription using IT.\nStep 2: Real-world IT uses: LMS & Smartboards in Education; MRI/ECG/Telemedicine in Healthcare; ATM/UPI/NEFT in Banking; DigiLocker/Passport Seva in e-Governance.\nStep 3: Touch Typing uses Home Row keys (ASDF for left hand, JKL; for right hand), keeping wrists straight, eyes on screen, and measuring speed in WPM (Words Per Minute).",
                solvedExample = "Example: If a student types 225 characters including spaces in 1 minute with 2 errors, calculate Net WPM (standard 5 chars = 1 word).\nSolution:\nGross words = 225 / 5 = 45 words.\nNet WPM = 45 - 2 = 43 WPM.",
                keyPoints = listOf(
                    "Home Row keys: A, S, D, F (Left hand) and J, K, L, ; (Right hand); F & J have tactile bumps.",
                    "BPM (Business Process Management) optimizes enterprise workflows; LMS stands for Learning Management System."
                ),
                formulas = listOf(
                    "Gross WPM = (Total Keystrokes / 5) / Minutes",
                    "Accuracy % = ((Correct Keystrokes) / Total Keystrokes) × 100"
                ),
                questions = listOf(
                    NcertQuestion(
                        id = "c9_it1_q1",
                        type = NcertQuestionType.EXERCISE,
                        marks = 2,
                        referenceTag = "CBSE 402 Unit 1",
                        question = "Distinguish between IT and ITeS with two examples.",
                        solution = "• IT (Information Technology): Core hardware, software, networks, and database tools used to process data (e.g., Developing a banking app).\n• ITeS (IT-enabled Services): Outsourcing and delivery of business services powered by IT infrastructure (e.g., Customer Support BPO, Insurance Claims Processing)."
                    ),
                    NcertQuestion(
                        id = "c9_it1_q2",
                        type = NcertQuestionType.EXERCISE,
                        marks = 3,
                        referenceTag = "CBSE 402 Unit 2",
                        question = "State three ergonomic rules for sitting posture while practicing touch typing.",
                        solution = "1. Keep back straight against the chair and feet flat on the floor.\n2. Keep elbows bent at ~90°, wrists hovering slightly above the keyboard without resting heavily.\n3. Place monitor at eye level ~45–70 cm away and take breaks every 30 minutes to prevent eye strain."
                    )
                )
            ),
            Class9Chapter(
                id = "c9_it2",
                number = 2,
                title = "Digital Documentation (LibreOffice Writer)",
                summary = "Word processor formatting, Find & Replace, Page Styles, Tables, Headers/Footers, Track Changes, and Mail Merge.",
                teachingLesson = "Step 1: Digital Documentation replaces manual typewriters with editable Writer documents (.odt / .docx).\nStep 2: Essential Shortcuts: Ctrl+B (Bold), Ctrl+I (Italic), Ctrl+U (Underline), Ctrl+H (Find & Replace), Ctrl+Z (Undo), Ctrl+P (Print).\nStep 3: Mail Merge combines a Main Document (letter template) + Data Source (spreadsheet/address list) to generate personalized letters/certificates in bulk.",
                solvedExample = "Example: A school wants to send 250 Annual Result Notices with unique student names and marks using one template.\nSolution:\nUse Mail Merge Wizard: Create the notice body in Writer, connect the Calc spreadsheet as the Data Source, insert <Student_Name> and <Marks> merge fields, and merge to PDF/Print.",
                keyPoints = listOf(
                    "Non-printing characters (Toggle with Ctrl+F10) show spaces (dots), Tab arrows, and Paragraph breaks (¶).",
                    "Header appears at top margin of every page; Footer holds page numbers/dates at bottom margin."
                ),
                formulas = listOf(
                    "Shortcuts: Ctrl+S (Save) | Ctrl+H (Find & Replace) | Ctrl+Shift+P (Superscript)"
                ),
                questions = listOf(
                    NcertQuestion(
                        id = "c9_it2_q1",
                        type = NcertQuestionType.EXERCISE,
                        marks = 3,
                        referenceTag = "CBSE 402 Unit 3",
                        question = "What is Mail Merge? List its two main components.",
                        solution = "Mail Merge is a word-processing feature used to produce multiple personalized letters, labels, or invitations at once.\nComponents:\n1. Main Document: Contains common fixed text and placeholders (merge fields).\n2. Data Source: Table/spreadsheet storing variable records (names, addresses, roll numbers)."
                    )
                )
            ),
            Class9Chapter(
                id = "c9_it3",
                number = 3,
                title = "Electronic Spreadsheet & Digital Presentation",
                summary = "Calc formulas, Relative vs Absolute referencing (\$A\$1), SUM/AVERAGE/MAX/IF functions, Charts, and Impress slide layouts.",
                teachingLesson = "Step 1: A spreadsheet (LibreOffice Calc, .ods) organizes data in Rows (1, 2, 3...) and Columns (A, B, C...). Intersection is a Cell (e.g., B4).\nStep 2: Every formula MUST begin with '=' (e.g., =SUM(B2:B6), =AVERAGE(C2:C6), =MAX(D2:D10)).\nStep 3: Cell Referencing: Relative (A1 changes when copied), Absolute (\$A\$1 stays locked when copied), Mixed (\$A1 or A\$1).\nStep 4: Presentation (Impress, .odp) best practices: 6×6 rule (max 6 bullets, 6 words each), high contrast text, and Slide Master for uniform branding.",
                solvedExample = "Example: If cell C2 has formula =B2*\$E\$1 and is copied down to C3, what does C3 contain?\nSolution:\nB2 is relative so it becomes B3; \$E\$1 is absolute so it stays \$E\$1.\nResult in C3: =B3*\$E\$1.",
                keyPoints = listOf(
                    "Absolute reference uses '$' before column and row (\$A\$1) so it never shifts during AutoFill.",
                    "Bar/Column charts compare categories; Line charts show trends over time; Pie charts show % share."
                ),
                formulas = listOf(
                    "=SUM(A1:A10) | =AVERAGE(B1:B5) | =IF(C2>=33, \"Pass\", \"Fail\")"
                ),
                questions = listOf(
                    NcertQuestion(
                        id = "c9_it3_q1",
                        type = NcertQuestionType.EXERCISE,
                        marks = 3,
                        referenceTag = "CBSE 402 Unit 4",
                        question = "Differentiate between Relative and Absolute cell referencing in a spreadsheet with an example.",
                        solution = "• Relative Reference (e.g., =A1+B1): Automatically adjusts row/column coordinates when copied to another cell.\n• Absolute Reference (e.g., =A1*\$C\$1): Uses '$' sign to lock a fixed column and row so the reference stays unchanged when copied."
                    ),
                    NcertQuestion(
                        id = "c9_it3_q2",
                        type = NcertQuestionType.COMPETENCY,
                        marks = 2,
                        referenceTag = "CBSE 402 Unit 5",
                        question = "What is Slide Master in LibreOffice Impress and why is it useful?",
                        solution = "Slide Master controls the default background, fonts, logo placement, and header/footer across all slides simultaneously, ensuring visual consistency and saving editing time."
                    )
                )
            )
        )
    )

    val extraSamplePapers: List<Class9SamplePaper> = listOf(
        Class9SamplePaper(
            id = "sp_san_2026_1",
            subjectId = "c9_san",
            subjectName = "Sanskrit",
            title = "Class 9 Sanskrit Sample Paper — 2026–27",
            setLabel = "CBSE/NCERT 2026–27",
            accentHex = 0xFFFB7185,
            instructions = listOf(
                "पूर्णांक: 80 | समय: 3 होराः | खण्ड क (अपठित), खण्ड ख (रचनात्मक), खण्ड ग (व्याकरण), खण्ड घ (पठित अवबोधन)।"
            ),
            questions = listOf(
                SamplePaperQuestion(
                    id = "spsan_q1",
                    qNumber = "प्र.1",
                    sectionLabel = "खण्ड ग (सन्धि MCQ)",
                    marks = 1,
                    question = "'अद्य + एव' इति पदस्य सन्धिः भविष्यति:",
                    options = listOf("अद्येव", "अद्यैव", "अद्याव", "अद्येयव"),
                    correctOptionIndex = 1,
                    solution = "वृद्धि सन्धि (अ + ए = ऐ) से 'अद्य + एव = अद्यैव' बनता है।"
                ),
                SamplePaperQuestion(
                    id = "spsan_q2",
                    qNumber = "प्र.2",
                    sectionLabel = "खण्ड ग (प्रत्यय MCQ)",
                    marks = 1,
                    question = "'गत्वा' इत्यस्मिन् पदे कः प्रत्ययः अस्ति?",
                    options = listOf("तुमुन्", "ल्यप्", "क्त्वा", "शतृ"),
                    correctOptionIndex = 2,
                    solution = "गम् धातु में 'क्त्वा' प्रत्यय लगने से 'गत्वा' (जाकर) बनता है।"
                ),
                SamplePaperQuestion(
                    id = "spsan_q3",
                    qNumber = "प्र.3",
                    sectionLabel = "खण्ड घ (शेमुषी)",
                    marks = 3,
                    question = "स्वर्णकाकः निर्धनां बालिकां प्रासादम् आनीय किम् अकरोत्?",
                    solution = "स्वर्णकाकः तां सुवर्णमये प्रासादे सुवर्णस्थाल्यां भोजनम् अकारयत् तथा विनम्रतायाः पुरस्काररूपेण तिस्रः मञ्जूषाः अदर्शयत्।"
                )
            )
        ),
        Class9SamplePaper(
            id = "sp_it_2026_1",
            subjectId = "c9_it",
            subjectName = "Information Technology",
            title = "Class 9 IT (Code 402) Sample Paper — 2026–27",
            setLabel = "CBSE Code 402 (50M)",
            totalMarks = 50,
            duration = "2 Hours",
            accentHex = 0xFF38BDF8,
            instructions = listOf(
                "Max Marks: 50 Theory + 50 Practical | Employability Skills (10M) + Subject Specific Skills (40M)."
            ),
            questions = listOf(
                SamplePaperQuestion(
                    id = "spit_q1",
                    qNumber = "Q1",
                    sectionLabel = "Section A (Objective)",
                    marks = 1,
                    question = "Which keys on a standard QWERTY keyboard form the Left Hand Home Row?",
                    options = listOf("Q, W, E, R", "A, S, D, F", "Z, X, C, V", "J, K, L, ;"),
                    correctOptionIndex = 1,
                    solution = "A, S, D, F belong to the Left Hand Home Row; J, K, L, ; belong to the Right Hand Home Row."
                ),
                SamplePaperQuestion(
                    id = "spit_q2",
                    qNumber = "Q2",
                    sectionLabel = "Section A (Spreadsheet)",
                    marks = 1,
                    question = "Which symbol locks a cell address as an Absolute Reference in LibreOffice Calc?",
                    options = listOf("#", "&", "$", "@"),
                    correctOptionIndex = 2,
                    solution = "The dollar sign ($) locks column and/or row (e.g., \$B\$2)."
                ),
                SamplePaperQuestion(
                    id = "spit_q3",
                    qNumber = "Q3",
                    sectionLabel = "Section B (Descriptive)",
                    marks = 4,
                    question = "Explain four applications of IT in Healthcare and Education.",
                    solution = "• Education: Smart classrooms, LMS portals, Virtual labs, Digital NCERT textbooks.\n• Healthcare: MRI/CT scanning, Computerized patient EHR records, ECG monitoring, Telemedicine consultations."
                )
            )
        ),
        Class9SamplePaper(
            id = "sp_math_hy_2026",
            subjectId = "c9_math",
            subjectName = "Mathematics",
            title = "Half-Yearly Exam Paper (Ch 1 to 6) — Maths",
            setLabel = "Half-Yearly 2026–27",
            accentHex = 0xFF00E5FF,
            instructions = listOf(
                "Max Marks: 80 | Covers Number Systems, Polynomials, Coordinate Geometry, Linear Equations, Euclid's Geometry, Lines & Angles."
            ),
            questions = listOf(
                SamplePaperQuestion(
                    id = "spmhy_q1",
                    qNumber = "Q1",
                    sectionLabel = "Section A (MCQ)",
                    marks = 1,
                    question = "If x + 1/x = 5, then the value of x² + 1/x² is:",
                    options = listOf("25", "23", "27", "21"),
                    correctOptionIndex = 1,
                    solution = "(x + 1/x)² = x² + 1/x² + 2 = 25 ⇒ x² + 1/x² = 25 - 2 = 23."
                ),
                SamplePaperQuestion(
                    id = "spmhy_q2",
                    qNumber = "Q2",
                    sectionLabel = "Section C (Short)",
                    marks = 3,
                    question = "Find the coordinates of the point where the linear equation 3x + 4y = 12 cuts the X-axis and Y-axis.",
                    solution = "At X-axis, y = 0 ⇒ 3x = 12 ⇒ x = 4 ⇒ Point (4, 0).\nAt Y-axis, x = 0 ⇒ 4y = 12 ⇒ y = 3 ⇒ Point (0, 3)."
                )
            )
        ),
        Class9SamplePaper(
            id = "sp_sci_ut1_2026",
            subjectId = "c9_sci",
            subjectName = "Science",
            title = "Unit Test / Periodic Test 1 (Ch 1, 5, 7) — Science",
            setLabel = "Periodic Test (40M)",
            totalMarks = 40,
            duration = "90 Minutes",
            accentHex = 0xFF10B981,
            instructions = listOf(
                "Max Marks: 40 | Covers Matter in Our Surroundings, Fundamental Unit of Life, Motion."
            ),
            questions = listOf(
                SamplePaperQuestion(
                    id = "spsut_q1",
                    qNumber = "Q1",
                    sectionLabel = "Section A (MCQ)",
                    marks = 1,
                    question = "Why does desert cooler cool better on a hot dry day?",
                    options = listOf(
                        "High humidity slows evaporation",
                        "High temperature & low humidity increase evaporation",
                        "Water boils inside cooler",
                        "Wind stops evaporation"
                    ),
                    correctOptionIndex = 1,
                    solution = "High temperature and low humidity maximize evaporation rate, absorbing more latent heat."
                ),
                SamplePaperQuestion(
                    id = "spsut_q2",
                    qNumber = "Q2",
                    sectionLabel = "Section B (Numerical)",
                    marks = 3,
                    question = "A bus decreases its speed from 80 km/h to 60 km/h in 5 s. Find the acceleration of the bus.",
                    solution = "u = 80 × 5/18 = 22.22 m/s, v = 60 × 5/18 = 16.67 m/s, t = 5 s.\na = (v - u)/t = (16.67 - 22.22)/5 = -1.11 m/s²."
                )
            )
        ),
        Class9SamplePaper(
            id = "sp_sst_pyq_2025",
            subjectId = "c9_sst",
            subjectName = "Social Science",
            title = "Previous Year Annual Question Paper — SST",
            setLabel = "Previous Year Annual",
            accentHex = 0xFFFFB300,
            instructions = listOf(
                "Max Marks: 80 | Includes Case-Based, Map Work & Full Syllabus Annual Questions."
            ),
            questions = listOf(
                SamplePaperQuestion(
                    id = "spsstpyq_q1",
                    qNumber = "Q1",
                    sectionLabel = "Section A (MCQ)",
                    marks = 1,
                    question = "Which Tropic passes almost halfway through India?",
                    options = listOf("Tropic of Capricorn", "Equator", "Tropic of Cancer (23°30'N)", "Arctic Circle"),
                    correctOptionIndex = 2,
                    solution = "Tropic of Cancer (23°30'N) divides India into almost two equal climatic halves across 8 states."
                ),
                SamplePaperQuestion(
                    id = "spsstpyq_q2",
                    qNumber = "Q2",
                    sectionLabel = "Section E (Map Work)",
                    marks = 3,
                    question = "Name the Himalayan peak highest in India, the largest saline water lake on the East Coast, and the southern tip of India's mainland.",
                    solution = "1. Highest Himalayan peak in India: Kanchenjunga (8,598 m).\n2. Largest saline lake on East Coast: Chilika Lake (Odisha).\n3. Southernmost point of Indian mainland: Kanyakumari (8°4'N)."
                )
            )
        )
    )

    private val paperMetadataMap: Map<String, PaperCategoryMeta> = mapOf(
        "sp_math_2026_1" to PaperCategoryMeta(ExamPaperCategory.CBSE_SAMPLE, DifficultyLevel.Medium),
        "sp_math_2026_2" to PaperCategoryMeta(ExamPaperCategory.ANNUAL, DifficultyLevel.Hard),
        "sp_sci_2026_1" to PaperCategoryMeta(ExamPaperCategory.CBSE_SAMPLE, DifficultyLevel.Medium),
        "sp_sst_2026_1" to PaperCategoryMeta(ExamPaperCategory.SCHOOL_PRACTICE, DifficultyLevel.Medium),
        "sp_eng_2026_1" to PaperCategoryMeta(ExamPaperCategory.CBSE_SAMPLE, DifficultyLevel.Easy),
        "sp_hin_2026_1" to PaperCategoryMeta(ExamPaperCategory.CBSE_SAMPLE, DifficultyLevel.Medium),
        "sp_san_2026_1" to PaperCategoryMeta(ExamPaperCategory.CBSE_SAMPLE, DifficultyLevel.Medium),
        "sp_it_2026_1" to PaperCategoryMeta(ExamPaperCategory.IMPORTANT_QS, DifficultyLevel.Easy),
        "sp_math_hy_2026" to PaperCategoryMeta(ExamPaperCategory.HALF_YEARLY, DifficultyLevel.Medium),
        "sp_sci_ut1_2026" to PaperCategoryMeta(ExamPaperCategory.UNIT_TEST, DifficultyLevel.Easy),
        "sp_sst_pyq_2025" to PaperCategoryMeta(ExamPaperCategory.PREVIOUS_YEAR, DifficultyLevel.Hard)
    )

    fun paperMetadata(paperId: String): PaperCategoryMeta {
        return paperMetadataMap[paperId] ?: PaperCategoryMeta(ExamPaperCategory.CHAPTER_WISE, DifficultyLevel.Medium)
    }

    val sstImportantDates: List<SstImportantDate> = listOf(
        SstImportantDate("5 May 1789", "Estates-General Convened", "French Revolution", "Louis XVI summoned Estates-General; 3rd Estate demanded 'One Member, One Vote'."),
        SstImportantDate("14 July 1789", "Storming of the Bastille", "French Revolution", "Demolition of royal fortress-prison in Paris; start of French Revolution."),
        SstImportantDate("1791 & 1793–94", "Constitution & Reign of Terror", "French Revolution", "1791 created Constitutional Monarchy; Robespierre led Jacobin Reign of Terror in 1793–94."),
        SstImportantDate("1905 (Bloody Sunday)", "Russian Workers Protest", "Socialism in Europe", "Father Gapon led peaceful workers; Tsar's firing sparked creation of Duma."),
        SstImportantDate("Feb & Oct 1917", "Russian Revolutions", "Russian Revolution", "Feb overthrew Tsar Nicholas II; Lenin's Bolsheviks seized power in Oct 1917."),
        SstImportantDate("28 June 1919", "Treaty of Versailles", "Nazism & Hitler", "Harsh reparations and territorial loss imposed on defeated Germany."),
        SstImportantDate("30 Jan & Mar 1933", "Hitler Chancellor & Enabling Act", "Nazism & Hitler", "Enabling Act sidelined Reichstag and gave Hitler dictatorial powers."),
        SstImportantDate("26 Nov 1949 / 26 Jan 1950", "Indian Constitution Adopted & Enforced", "Constitutional Design", "Drafting Committee chaired by Dr. B.R. Ambedkar; Republic Day enforced."),
        SstImportantDate("2005 (MGNREGA)", "100-Day Rural Employment Act", "Poverty as a Challenge", "Guaranteed 100 days of wage employment per year for rural households.")
    )

    val grammarAndVocabNotes: List<GrammarAndVocabCard> = listOf(
        GrammarAndVocabCard(
            id = "gv_eng_grammar",
            subject = "English",
            title = "Class 9 English Grammar (Tenses, Modals, Subject-Verb & Reported Speech)",
            summary = "High-yield CBSE Class 9 Grammar rules for Gap Filling, Editing & Transformation.",
            rulesAndExamples = listOf(
                "Subject-Verb Concord: 'Each/Every/Neither/Either + singular noun' takes singular verb (Each student HAS a pass). 'Neither A nor B' agrees with B.",
                "Modals: Can (ability), May (permission/possibility), Must (strong obligation), Should (advice), Used to (past habit).",
                "Reported Speech: Present Simple -> Past Simple ('am/is' -> 'was', 'today' -> 'that day', 'tomorrow' -> 'the next day'). Universal truths do NOT shift tense!",
                "Determiners: 'Few' (almost none) vs 'A few' (some) for countable; 'Little' vs 'A little' for uncountable."
            )
        ),
        GrammarAndVocabCard(
            id = "gv_eng_vocab",
            subject = "English",
            title = "Beehive & Moments Key Vocabulary & Idioms",
            summary = "Meanings and contextual usage of important NCERT textbook words.",
            rulesAndExamples = listOf(
                "Crinkly: With many folds or lines (Margie's real book pages in 'The Fun They Had').",
                "Daunting: Frightening or intimidating (Evelyn Glennie entering Royal Academy of Music).",
                "Auspicious: Promising good fortune (Shehnai played at weddings & temples).",
                "Ephemeral / Serene: Short-lived / Peaceful and calm (Lake Isle of Innisfree)."
            )
        ),
        GrammarAndVocabCard(
            id = "gv_hin_grammar",
            subject = "Hindi",
            title = "हिन्दी व्याकरण: उपसर्ग-प्रत्यय, समास, वाक्य-भेद व अलंकार",
            summary = "कक्षा 9 हिन्दी (कोर्स A) के 16 अंकों के व्याकरण भाग का सम्पूर्ण सार।",
            rulesAndExamples = listOf(
                "उपसर्ग (शब्द के आरम्भ में): अति + अधिक = अत्यधिक | अभि + मान = अभिमान | सु + गम = सुगम।",
                "प्रत्यय (शब्द के अन्त में): समाज + इक = सामाजिक | मित्र + ता = मित्रता | पढ़ + आई = पढ़ाई।",
                "समास: तत्पुरुष (राजपुत्र), द्विगु (पंचवटी—संख्यावाची), द्वंद्व (माता-पिता), कर्मधारय (नीलकमल), बहुव्रीहि (लंबोदर)।",
                "अर्थ के आधार पर 8 वाक्य-भेद: विधानवाचक, निषेधवाचक, प्रश्नवाचक, विस्मयादिबोधक, आज्ञावाचक, इच्छावाचक, संदेहवाचक, संकेतवाचक।",
                "अलंकार: अनुप्रास (वर्ण आवृत्ति), यमक (काली घटा का घमंड घटा), श्लेष (रहिमन पानी राखिए), उपमा, रूपक, उत्प्रेक्षा (मानो/जनु)।"
            )
        ),
        GrammarAndVocabCard(
            id = "gv_san_grammar",
            subject = "Sanskrit",
            title = "संस्कृत व्याकरण: सन्धि, शब्दरूप, धातुरूप एवं प्रत्यय",
            summary = "स्वर सन्धि (दीर्घ, गुण, वृद्धि, यण्), क्त्वा-तुमुन्-ल्यप् प्रत्यय और लकार नियम।",
            rulesAndExamples = listOf(
                "दीर्घ सन्धि: विद्या + आलयः = विद्यालयः | गुण: सुर + ईशः = सुरेशः | वृद्धि: सदा + एव = सदैव | यण्: इति + आदि = इत्यादि।",
                "प्रत्यय: पठ् + क्त्वा = पठित्वा (पढ़कर) | गम् + तुमुन् = गन्तुम् (जाने के लिए) | वि + हस् + ल्यप् = विहस्य।",
                "लकार: लट् (वर्तमान - पठति), लृट् (भविष्यत् - पठिष्यति), लङ् (भूत - अपठत्), लोट् (आज्ञा - पठतु)।"
            )
        )
    )

    private val hindiChapterTitleMap: Map<String, String> = mapOf(
        "c9_m1" to "संख्या पद्धति (Number Systems)",
        "c9_m2" to "बहुपद (Polynomials)",
        "c9_m3" to "निर्देशांक ज्यामिति (Coordinate Geometry)",
        "c9_m4" to "दो चरों वाले रैखिक समीकरण (Linear Equations)",
        "c9_m5" to "यूक्लिड की ज्यामिति का परिचय (Euclid's Geometry)",
        "c9_m6" to "रेखाएँ और कोण (Lines and Angles)",
        "c9_m7" to "त्रिभुज (Triangles)",
        "c9_m8" to "चतुर्भुज (Quadrilaterals)",
        "c9_m9" to "वृत्त (Circles)",
        "c9_m10" to "हीरोन का सूत्र (Heron's Formula)",
        "c9_m11" to "पृष्ठीय क्षेत्रफल और आयतन (Surface Areas & Volumes)",
        "c9_m12" to "सांख्यिकी (Statistics)",
        "c9_s1" to "हमारे आस-पास के पदार्थ (Matter in Our Surroundings)",
        "c9_s2" to "क्या हमारे आस-पास के पदार्थ शुद्ध हैं",
        "c9_s3" to "परमाणु एवं अणु (Atoms and Molecules)",
        "c9_s4" to "परमाणु की संरचना (Structure of the Atom)",
        "c9_s5" to "जीवन की मौलिक इकाई (Fundamental Unit of Life)",
        "c9_s6" to "ऊतक (Tissues)",
        "c9_s7" to "गति (Motion)",
        "c9_s8" to "बल तथा गति के नियम (Force and Laws of Motion)",
        "c9_s9" to "गुरुत्वाकर्षण (Gravitation)",
        "c9_s10" to "कार्य तथा ऊर्जा (Work and Energy)",
        "c9_s11" to "ध्वनि (Sound)",
        "c9_s12" to "खाद्य संसाधनों में सुधार (Improvement in Food Resources)",
        "c9_sst_h1" to "इतिहास: फ्रांसीसी क्रांति (French Revolution)",
        "c9_sst_h2" to "इतिहास: यूरोप में समाजवाद एवं नात्सीवाद",
        "c9_sst_g1" to "भूगोल: भारत – आकार, स्थिति, भौतिक स्वरूप एवं अपवाह",
        "c9_sst_c1" to "नागरिक शास्त्र: लोकतंत्र, संविधान व संस्थाएँ",
        "c9_sst_e1" to "अर्थशास्त्र: पालमपुर, मानव संसाधन व निर्धनता"
    )

    fun displayChapterTitle(chapter: Class9Chapter, medium: String): String {
        return if (medium == "Hindi") {
            hindiChapterTitleMap[chapter.id] ?: chapter.title
        } else {
            chapter.title
        }
    }

    fun khareTitleFor(subject: Class9Subject): String = when (subject.id) {
        "c9_math" -> "Khare Maths"
        "c9_sci" -> "Khare Science"
        "c9_sst" -> "Khare SST"
        "c9_eng" -> "Khare English"
        "c9_hin" -> "Khare Hindi"
        "c9_san" -> "Khare Sanskrit"
        "c9_it" -> "Khare IT 402"
        else -> if (subject.name.startsWith("Khare")) subject.name else "Khare ${subject.name}"
    }

    fun khareShortNameFor(subject: Class9Subject): String = when (subject.id) {
        "c9_math" -> "Maths"
        "c9_sci" -> "Science"
        "c9_sst" -> "SST"
        "c9_eng" -> "English"
        "c9_hin" -> "Hindi"
        "c9_san" -> "Sanskrit"
        "c9_it" -> "IT 402"
        else -> subject.name.take(9)
    }

    val allSevenSubjects: List<Class9Subject> by lazy {
        Class9HumanitiesAndPapersCatalog.allSubjects + listOf(sanskritSubject, itSubject)
    }

    val allSamplePapers: List<Class9SamplePaper> by lazy {
        Class9HumanitiesAndPapersCatalog.samplePapers + extraSamplePapers
    }

    fun mergedSubjects(adminItems: List<AdminContentItem>): List<Class9Subject> {
        val base = allSevenSubjects.toMutableList()
        // 1. Add custom subjects created by Admin
        adminItems.filter { it.typeEnum() == AdminItemType.SUBJECT }.forEach { item ->
            val subId = item.subjectId.ifBlank { "custom_${item.id}" }
            if (base.none { it.id == subId }) {
                base.add(
                    Class9Subject(
                        id = subId,
                        name = item.title,
                        textbookTitle = item.subtitle.ifBlank { "Custom Class 9 Subject (2026–27)" },
                        sessionTag = "Admin Custom",
                        accentHex = 0xFF38BDF8,
                        chapters = listOf(
                            Class9Chapter(
                                id = "adm_ch_${item.id}",
                                number = 1,
                                title = item.title,
                                summary = item.subtitle.ifBlank { item.title },
                                teachingLesson = item.body,
                                keyPoints = listOf(item.body.take(180)),
                                formulas = emptyList(),
                                questions = emptyList()
                            )
                        )
                    )
                )
            }
        }
        // 2. Append custom chapters, Q&As, syllabus updates & notes to matching subject
        return base.map { subject ->
            val matchingChapters = adminItems
                .filter {
                    it.subjectId == subject.id &&
                        it.typeEnum() in setOf(
                            AdminItemType.CHAPTER,
                            AdminItemType.QA,
                            AdminItemType.SYLLABUS,
                            AdminItemType.NOTE_MATERIAL,
                            AdminItemType.PDF
                        )
                }
            if (matchingChapters.isEmpty()) {
                subject
            } else {
                val extraChapters = matchingChapters
                    .filter { it.typeEnum() == AdminItemType.CHAPTER || it.typeEnum() == AdminItemType.NOTE_MATERIAL || it.typeEnum() == AdminItemType.PDF }
                    .mapIndexed { idx, adm ->
                        Class9Chapter(
                            id = "adm_${adm.id}",
                            number = subject.chapters.size + idx + 1,
                            title = "[Admin] ${adm.title}",
                            summary = adm.subtitle.ifBlank { "Added by StudyXTasleem Admin (${adm.medium})" },
                            teachingLesson = adm.body,
                            keyPoints = listOfNotNull(
                                adm.body.take(160).takeIf { it.isNotBlank() },
                                adm.localPdfPath.takeIf { it.isNotBlank() }?.let { "Attached PDF: $it" }
                            ),
                            formulas = emptyList(),
                            questions = emptyList()
                        )
                    }
                val extraQas = matchingChapters
                    .filter { it.typeEnum() == AdminItemType.QA }
                    .map { adm ->
                        NcertQuestion(
                            id = "adm_qa_${adm.id}",
                            type = NcertQuestionType.COMPETENCY,
                            marks = when (adm.difficulty) {
                                "Hard" -> 5
                                "Easy" -> 1
                                else -> 3
                            },
                            referenceTag = "Admin • ${adm.difficulty}",
                            question = adm.title + if (adm.subtitle.isNotBlank()) " (${adm.subtitle})" else "",
                            solution = adm.body
                        )
                    }
                val updatedChapters = if (extraQas.isNotEmpty() && subject.chapters.isNotEmpty()) {
                    val first = subject.chapters.first()
                    listOf(first.copy(questions = first.questions + extraQas)) + subject.chapters.drop(1)
                } else {
                    subject.chapters
                }
                subject.copy(chapters = updatedChapters + extraChapters)
            }
        }
    }

    fun mergedSamplePapers(adminItems: List<AdminContentItem>): List<Class9SamplePaper> {
        val customPapers = adminItems
            .filter { it.typeEnum() == AdminItemType.SAMPLE_PAPER }
            .map { adm ->
                val subName = allSevenSubjects.firstOrNull { it.id == adm.subjectId }?.name ?: adm.subjectId
                Class9SamplePaper(
                    id = "adm_sp_${adm.id}",
                    subjectId = adm.subjectId,
                    subjectName = subName,
                    title = adm.title,
                    setLabel = "Admin • ${adm.difficulty}",
                    accentHex = 0xFF8B5CF6,
                    instructions = listOf(adm.subtitle.ifBlank { "Added via StudyXTasleem Admin Panel (${adm.medium})" }),
                    questions = listOf(
                        SamplePaperQuestion(
                            id = "adm_spq_${adm.id}",
                            qNumber = "Q1",
                            sectionLabel = adm.difficulty,
                            marks = 5,
                            question = adm.title,
                            solution = adm.body
                        )
                    )
                )
            }
        return allSamplePapers + customPapers
    }
}
