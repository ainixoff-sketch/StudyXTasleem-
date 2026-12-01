package com.example.data.model

enum class TestQuestionFormat(val label: String) {
    MCQ("MCQ"),
    TRUE_FALSE("True / False"),
    FILL_BLANK("Fill in the Blank"),
    MATCH_FOLLOWING("Match the Following"),
    ONE_WORD("One-Word Answer"),
    SHORT_ANSWER("Short Answer")
}

data class TestQuestionItem(
    val id: String,
    val subjectId: String,
    val subjectName: String,
    val chapterName: String,
    val format: TestQuestionFormat,
    val difficulty: DifficultyLevel,
    val prompt: String,
    val promptHi: String = "",
    val options: List<String> = emptyList(),
    val correctOptionIndex: Int = 0,
    val expectedAnswer: String = "",
    val matchPairs: List<Pair<String, String>> = emptyList(),
    val explanation: String
)

object Class9TestBankCatalog {

    val allQuestions: List<TestQuestionItem> = listOf(
        // ---- MATHEMATICS (12 questions) ----
        TestQuestionItem(
            id = "tb_m1",
            subjectId = "c9_math",
            subjectName = "Mathematics",
            chapterName = "Number Systems",
            format = TestQuestionFormat.MCQ,
            difficulty = DifficultyLevel.Easy,
            prompt = "Between two distinct rational numbers, how many rational numbers exist?",
            promptHi = "दो भिन्न परिमेय संख्याओं के बीच कितनी परिमेय संख्याएँ होती हैं?",
            options = listOf("Only one", "Ten", "Infinitely many", "None"),
            correctOptionIndex = 2,
            explanation = "Between any two distinct rational numbers a and b, infinitely many rationals exist (e.g., (a+b)/2 repeated)."
        ),
        TestQuestionItem(
            id = "tb_m2",
            subjectId = "c9_math",
            subjectName = "Mathematics",
            chapterName = "Number Systems",
            format = TestQuestionFormat.ONE_WORD,
            difficulty = DifficultyLevel.Medium,
            prompt = "Write the value of (64)^(-1/2) in fraction form (p/q).",
            promptHi = "(64)^(-1/2) का मान भिन्न (p/q) रूप में लिखिए।",
            expectedAnswer = "1/8",
            explanation = "(64)^(-1/2) = (8²)^(-1/2) = 8^(-1) = 1/8."
        ),
        TestQuestionItem(
            id = "tb_m3",
            subjectId = "c9_math",
            subjectName = "Mathematics",
            chapterName = "Polynomials",
            format = TestQuestionFormat.MCQ,
            difficulty = DifficultyLevel.Easy,
            prompt = "What is the degree of a non-zero constant polynomial such as p(x) = 7?",
            promptHi = "एक अशून्य अचर बहुपद जैसे p(x) = 7 की घात क्या होती है?",
            options = listOf("0", "1", "7", "Not defined"),
            correctOptionIndex = 0,
            explanation = "7 = 7·x⁰, so the degree of any non-zero constant polynomial is 0."
        ),
        TestQuestionItem(
            id = "tb_m4",
            subjectId = "c9_math",
            subjectName = "Mathematics",
            chapterName = "Polynomials",
            format = TestQuestionFormat.FILL_BLANK,
            difficulty = DifficultyLevel.Hard,
            prompt = "If x + y + z = 0, then x³ + y³ + z³ = ______.",
            promptHi = "यदि x + y + z = 0, तो x³ + y³ + z³ = ______।",
            expectedAnswer = "3xyz",
            explanation = "From identity x³+y³+z³-3xyz = (x+y+z)(x²+y²+z²-xy-yz-zx), setting x+y+z=0 gives 3xyz."
        ),
        TestQuestionItem(
            id = "tb_m5",
            subjectId = "c9_math",
            subjectName = "Mathematics",
            chapterName = "Coordinate Geometry",
            format = TestQuestionFormat.MCQ,
            difficulty = DifficultyLevel.Easy,
            prompt = "The point (-4, 5) lies in which quadrant of the Cartesian plane?",
            promptHi = "बिंदु (-4, 5) कार्तीय तल के किस चतुर्थांश में स्थित है?",
            options = listOf("Quadrant I", "Quadrant II", "Quadrant III", "Quadrant IV"),
            correctOptionIndex = 1,
            explanation = "x < 0 and y > 0 lies in Quadrant II."
        ),
        TestQuestionItem(
            id = "tb_m6",
            subjectId = "c9_math",
            subjectName = "Mathematics",
            chapterName = "Lines and Angles",
            format = TestQuestionFormat.TRUE_FALSE,
            difficulty = DifficultyLevel.Easy,
            prompt = "True or False: If two lines intersect each other, then the vertically opposite angles are always equal.",
            promptHi = "सत्य या असत्य: यदि दो रेखाएँ परस्पर प्रतिच्छेद करती हैं, तो शीर्षाभिमुख कोण सदैव बराबर होते हैं।",
            options = listOf("True", "False"),
            correctOptionIndex = 0,
            explanation = "Theorem 6.1 NCERT Class 9: Vertically opposite angles are always equal."
        ),
        TestQuestionItem(
            id = "tb_m7",
            subjectId = "c9_math",
            subjectName = "Mathematics",
            chapterName = "Triangles",
            format = TestQuestionFormat.MCQ,
            difficulty = DifficultyLevel.Medium,
            prompt = "Which of the following is NOT a valid criterion for congruence of two triangles?",
            promptHi = "निम्न में से कौन-सा दो त्रिभुजों की सर्वांगसमता का मान्य नियम नहीं है?",
            options = listOf("SAS", "ASA", "SSA", "RHS"),
            correctOptionIndex = 2,
            explanation = "SSA (Side-Side-Angle) does not guarantee congruence; SAS, ASA, AAS, SSS, and RHS are valid."
        ),
        TestQuestionItem(
            id = "tb_m8",
            subjectId = "c9_math",
            subjectName = "Mathematics",
            chapterName = "Circles",
            format = TestQuestionFormat.MCQ,
            difficulty = DifficultyLevel.Medium,
            prompt = "The angle subtended by a diameter of a circle in a semicircle is always:",
            promptHi = "अर्धवृत्त में व्यास द्वारा बना कोण सदैव कितने अंश का होता है?",
            options = listOf("60°", "90°", "120°", "180°"),
            correctOptionIndex = 1,
            explanation = "Angle at centre = 180°, so angle at remaining part of circle = 180°/2 = 90°."
        ),
        TestQuestionItem(
            id = "tb_m9",
            subjectId = "c9_math",
            subjectName = "Mathematics",
            chapterName = "Heron's Formula",
            format = TestQuestionFormat.ONE_WORD,
            difficulty = DifficultyLevel.Medium,
            prompt = "Find the semi-perimeter s (in cm) of a triangle with sides 13 cm, 14 cm, 15 cm.",
            promptHi = "13 सेमी, 14 सेमी और 15 सेमी भुजाओं वाले त्रिभुज का अर्ध-परिमाप s (सेमी में) ज्ञात करें।",
            expectedAnswer = "21",
            explanation = "s = (13 + 14 + 15) / 2 = 42 / 2 = 21 cm."
        ),
        TestQuestionItem(
            id = "tb_m10",
            subjectId = "c9_math",
            subjectName = "Mathematics",
            chapterName = "Surface Areas & Volumes",
            format = TestQuestionFormat.MCQ,
            difficulty = DifficultyLevel.Hard,
            prompt = "If the radius of a sphere is doubled, its surface area becomes how many times the original?",
            promptHi = "यदि किसी गोले की त्रिज्या दोगुनी कर दी जाए, तो उसका पृष्ठीय क्षेत्रफल कितने गुना हो जाएगा?",
            options = listOf("2 times", "4 times", "8 times", "16 times"),
            correctOptionIndex = 1,
            explanation = "Surface area of sphere = 4πr². Replacing r with 2r gives 4π(2r)² = 4 × (4πr²)."
        ),
        TestQuestionItem(
            id = "tb_m11",
            subjectId = "c9_math",
            subjectName = "Mathematics",
            chapterName = "Formulas Match",
            format = TestQuestionFormat.MATCH_FOLLOWING,
            difficulty = DifficultyLevel.Medium,
            prompt = "Match each 3D solid with its correct Curved Surface Area (CSA) formula:",
            promptHi = "प्रत्येक 3D आकृति को उसके वक्र पृष्ठीय क्षेत्रफल सूत्र से मिलाएँ:",
            matchPairs = listOf(
                "Right Circular Cone" to "πrl",
                "Sphere" to "4πr²",
                "Hemisphere" to "2πr²"
            ),
            explanation = "Cone CSA = πrl, Sphere Total/Surface Area = 4πr², Hemisphere CSA = 2πr²."
        ),
        TestQuestionItem(
            id = "tb_m12",
            subjectId = "c9_math",
            subjectName = "Mathematics",
            chapterName = "Quadrilaterals",
            format = TestQuestionFormat.SHORT_ANSWER,
            difficulty = DifficultyLevel.Medium,
            prompt = "State the Mid-Point Theorem for a triangle.",
            promptHi = "त्रिभुज के लिए मध्य-बिंदु प्रमेय (Mid-Point Theorem) लिखिए।",
            expectedAnswer = "Line joining midpoints of two sides is parallel to and half of the third side.",
            explanation = "NCERT Theorem 8.8: The line segment joining the mid-points of two sides of a triangle is parallel to the third side and equal to half of it."
        ),

        // ---- SCIENCE (12 questions) ----
        TestQuestionItem(
            id = "tb_s1",
            subjectId = "c9_sci",
            subjectName = "Science",
            chapterName = "Matter in Our Surroundings",
            format = TestQuestionFormat.MCQ,
            difficulty = DifficultyLevel.Easy,
            prompt = "Convert 298 K into degrees Celsius (°C):",
            promptHi = "298 K को डिग्री सेल्सियस (°C) में बदलें:",
            options = listOf("25°C", "29°C", "37°C", "571°C"),
            correctOptionIndex = 0,
            explanation = "T(°C) = T(K) - 273.15 ≈ 298 - 273 = 25°C."
        ),
        TestQuestionItem(
            id = "tb_s2",
            subjectId = "c9_sci",
            subjectName = "Science",
            chapterName = "Matter in Our Surroundings",
            format = TestQuestionFormat.TRUE_FALSE,
            difficulty = DifficultyLevel.Easy,
            prompt = "True or False: Evaporation is a surface phenomenon that causes cooling.",
            promptHi = "सत्य या असत्य: वाष्पीकरण एक सतही परिघटना है जिससे शीतलता उत्पन्न होती है।",
            options = listOf("True", "False"),
            correctOptionIndex = 0,
            explanation = "Evaporating surface particles absorb latent heat from the surroundings, causing cooling."
        ),
        TestQuestionItem(
            id = "tb_s3",
            subjectId = "c9_sci",
            subjectName = "Science",
            chapterName = "Is Matter Around Us Pure",
            format = TestQuestionFormat.MCQ,
            difficulty = DifficultyLevel.Medium,
            prompt = "Which mixture exhibits the Tyndall effect by scattering a beam of light?",
            promptHi = "निम्न में से कौन-सा मिश्रण प्रकाश की किरण को फैलाकर टिंडल प्रभाव दिखाता है?",
            options = listOf("Salt in water", "Milk in water", "Sugar solution", "Vinegar"),
            correctOptionIndex = 1,
            explanation = "Milk is a colloid whose particles (1–1000 nm) scatter light (Tyndall effect)."
        ),
        TestQuestionItem(
            id = "tb_s4",
            subjectId = "c9_sci",
            subjectName = "Science",
            chapterName = "Atoms and Molecules",
            format = TestQuestionFormat.ONE_WORD,
            difficulty = DifficultyLevel.Medium,
            prompt = "Write the chemical formula of Calcium Carbonate.",
            promptHi = "कैल्शियम कार्बोनेट का रासायनिक सूत्र लिखिए।",
            expectedAnswer = "CaCO3",
            explanation = "Ca²⁺ combined with CO₃²⁻ balances charges 1:1 to form CaCO3."
        ),
        TestQuestionItem(
            id = "tb_s5",
            subjectId = "c9_sci",
            subjectName = "Science",
            chapterName = "Structure of the Atom",
            format = TestQuestionFormat.MCQ,
            difficulty = DifficultyLevel.Medium,
            prompt = "An atom of Chlorine has atomic number Z = 17. What is its valency?",
            promptHi = "क्लोरीन परमाणु का परमाणु क्रमांक Z = 17 है। इसकी संयोजकता (Valency) क्या है?",
            options = listOf("7", "1", "2", "0"),
            correctOptionIndex = 1,
            explanation = "Electronic configuration of Cl (17) is 2, 8, 7. It gains 1 electron to complete its octet, so valency = 1."
        ),
        TestQuestionItem(
            id = "tb_s6",
            subjectId = "c9_sci",
            subjectName = "Science",
            chapterName = "Fundamental Unit of Life",
            format = TestQuestionFormat.FILL_BLANK,
            difficulty = DifficultyLevel.Easy,
            prompt = "________ is known as the powerhouse of the cell because it releases energy as ATP.",
            promptHi = "________ को कोशिका का बिजलीघर कहा जाता है क्योंकि यह ATP के रूप में ऊर्जा उत्पन्न करता है।",
            expectedAnswer = "Mitochondria",
            explanation = "Mitochondria generate ATP via cellular respiration."
        ),
        TestQuestionItem(
            id = "tb_s7",
            subjectId = "c9_sci",
            subjectName = "Science",
            chapterName = "Cell Organelles",
            format = TestQuestionFormat.MATCH_FOLLOWING,
            difficulty = DifficultyLevel.Medium,
            prompt = "Match each cell organelle to its correct function:",
            promptHi = "प्रत्येक कोशिकांग को उसके सही कार्य से मिलाएँ:",
            matchPairs = listOf(
                "Lysosome" to "Suicide bag / cellular digestion",
                "Ribosome" to "Protein synthesis",
                "Chloroplast" to "Photosynthesis"
            ),
            explanation = "Lysosomes digest worn-out organelles, Ribosomes build proteins, Chloroplasts perform photosynthesis."
        ),
        TestQuestionItem(
            id = "tb_s8",
            subjectId = "c9_sci",
            subjectName = "Science",
            chapterName = "Motion",
            format = TestQuestionFormat.MCQ,
            difficulty = DifficultyLevel.Medium,
            prompt = "The area enclosed under a Velocity–Time graph represents:",
            promptHi = "वेग-समय (v-t) ग्राफ के नीचे का क्षेत्रफल क्या दर्शाता है?",
            options = listOf("Acceleration", "Displacement / Distance", "Force", "Momentum"),
            correctOptionIndex = 1,
            explanation = "Slope of v-t graph gives acceleration, whereas area under v-t graph gives displacement."
        ),
        TestQuestionItem(
            id = "tb_s9",
            subjectId = "c9_sci",
            subjectName = "Science",
            chapterName = "Force and Laws of Motion",
            format = TestQuestionFormat.MCQ,
            difficulty = DifficultyLevel.Hard,
            prompt = "A 4 kg object accelerates at 3 m/s². What net force acts on it?",
            promptHi = "4 किग्रा की वस्तु में 3 m/s² का त्वरण उत्पन्न करने के लिए कितना बल लगेगा?",
            options = listOf("1.33 N", "7 N", "12 N", "0.75 N"),
            correctOptionIndex = 2,
            explanation = "By Newton's Second Law, F = m × a = 4 × 3 = 12 N."
        ),
        TestQuestionItem(
            id = "tb_s10",
            subjectId = "c9_sci",
            subjectName = "Science",
            chapterName = "Gravitation",
            format = TestQuestionFormat.TRUE_FALSE,
            difficulty = DifficultyLevel.Easy,
            prompt = "True or False: The mass of an object on the Moon is 1/6th of its mass on Earth.",
            promptHi = "सत्य या असत्य: चंद्रमा पर किसी वस्तु का द्रव्यमान पृथ्वी के द्रव्यमान का 1/6 होता है।",
            options = listOf("True", "False"),
            correctOptionIndex = 1,
            explanation = "False! WEIGHT becomes 1/6th on the Moon; MASS remains completely constant everywhere."
        ),
        TestQuestionItem(
            id = "tb_s11",
            subjectId = "c9_sci",
            subjectName = "Science",
            chapterName = "Work and Energy",
            format = TestQuestionFormat.ONE_WORD,
            difficulty = DifficultyLevel.Hard,
            prompt = "How many Joules equal 1 kWh? Write in scientific notation like 3.6e6 J or 3600000 J.",
            promptHi = "1 kWh कितने जूल के बराबर होता है?",
            expectedAnswer = "3600000",
            explanation = "1 kWh = 1000 W × 3600 s = 3.6 × 10⁶ J (3600000 J)."
        ),
        TestQuestionItem(
            id = "tb_s12",
            subjectId = "c9_sci",
            subjectName = "Science",
            chapterName = "Sound",
            format = TestQuestionFormat.SHORT_ANSWER,
            difficulty = DifficultyLevel.Medium,
            prompt = "Why is a minimum distance of 17.2 m needed to hear a distinct echo in air at 22°C?",
            promptHi = "22°C पर वायु में स्पष्ट प्रतिध्वनि (Echo) सुनने के लिए 17.2 मीटर न्यूनतम दूरी क्यों आवश्यक है?",
            expectedAnswer = "Persistence of hearing is 0.1 s so 2d = 344 x 0.1 gives d = 17.2 m.",
            explanation = "Human ear retains sound sensation for 0.1 s. Distance = (344 × 0.1)/2 = 17.2 m."
        ),

        // ---- SOCIAL SCIENCE (10 questions) ----
        TestQuestionItem(
            id = "tb_sst1",
            subjectId = "c9_sst",
            subjectName = "Social Science",
            chapterName = "The French Revolution",
            format = TestQuestionFormat.MCQ,
            difficulty = DifficultyLevel.Easy,
            prompt = "Who wrote 'The Social Contract' promoting democratic government based on people's consent?",
            promptHi = "'द सोशल कॉन्ट्रैक्ट' पुस्तक के लेखक कौन थे?",
            options = listOf("Montesquieu", "Jean Jacques Rousseau", "John Locke", "Robespierre"),
            correctOptionIndex = 1,
            explanation = "Rousseau wrote 'The Social Contract'; Montesquieu wrote 'The Spirit of the Laws'."
        ),
        TestQuestionItem(
            id = "tb_sst2",
            subjectId = "c9_sst",
            subjectName = "Social Science",
            chapterName = "India: Size and Location",
            format = TestQuestionFormat.FILL_BLANK,
            difficulty = DifficultyLevel.Easy,
            prompt = "The Standard Meridian of India is ________ East, passing through Mirzapur (UP).",
            promptHi = "भारत की मानक याम्योत्तर रेखा ________ पूर्व है, जो मिर्जापुर (UP) से गुजरती है।",
            expectedAnswer = "82°30'",
            explanation = "82°30'E longitude sets Indian Standard Time (IST = UTC +5:30)."
        ),
        TestQuestionItem(
            id = "tb_sst3",
            subjectId = "c9_sst",
            subjectName = "Social Science",
            chapterName = "Drainage",
            format = TestQuestionFormat.MCQ,
            difficulty = DifficultyLevel.Medium,
            prompt = "Which two major Peninsular rivers flow westwards through rift valleys into the Arabian Sea?",
            promptHi = "प्रायद्वीपीय भारत की कौन-सी दो प्रमुख नदियाँ पश्चिम की ओर भ्रंश घाटी से बहकर अरब सागर में गिरती हैं?",
            options = listOf("Godavari & Krishna", "Mahanadi & Kaveri", "Narmada & Tapi", "Ganga & Yamuna"),
            correctOptionIndex = 2,
            explanation = "Narmada and Tapi are the two major west-flowing Peninsular rivers forming estuaries."
        ),
        TestQuestionItem(
            id = "tb_sst4",
            subjectId = "c9_sst",
            subjectName = "Social Science",
            chapterName = "Constitutional Design",
            format = TestQuestionFormat.TRUE_FALSE,
            difficulty = DifficultyLevel.Easy,
            prompt = "True or False: Dr. B.R. Ambedkar was the Chairman of the Drafting Committee of India's Constitution.",
            promptHi = "सत्य या असत्य: डॉ. बी.आर. अम्बेडकर भारतीय संविधान की प्रारूप समिति के अध्यक्ष थे।",
            options = listOf("True", "False"),
            correctOptionIndex = 0,
            explanation = "Dr. Rajendra Prasad was President of the Constituent Assembly; Dr. Ambedkar chaired the Drafting Committee."
        ),
        TestQuestionItem(
            id = "tb_sst5",
            subjectId = "c9_sst",
            subjectName = "Social Science",
            chapterName = "Nazism and Hitler",
            format = TestQuestionFormat.ONE_WORD,
            difficulty = DifficultyLevel.Medium,
            prompt = "Name the Act passed in March 1933 that gave Hitler absolute dictatorial power in Germany.",
            promptHi = "मार्च 1933 में पारित उस अधिनियम का नाम लिखिए जिसने हिटलर को तानाशाही शक्तियाँ दीं।",
            expectedAnswer = "Enabling Act",
            explanation = "The Enabling Act (3 March 1933) sidelined Parliament and let Hitler rule by decree."
        ),
        TestQuestionItem(
            id = "tb_sst6",
            subjectId = "c9_sst",
            subjectName = "Social Science",
            chapterName = "Russian Revolution",
            format = TestQuestionFormat.MATCH_FOLLOWING,
            difficulty = DifficultyLevel.Hard,
            prompt = "Match each Russian Revolution term with its meaning:",
            promptHi = "रूसी क्रांति से जुड़े शब्दों को उनके सही अर्थ से मिलाएँ:",
            matchPairs = listOf(
                "Kulaks" to "Well-to-do peasants",
                "Kolkhoz" to "Collective farms",
                "Duma" to "Elected Russian Parliament"
            ),
            explanation = "Duma = elected consultative Parliament; Kulaks = rich farmers; Kolkhoz = collective farms under Stalin."
        ),
        TestQuestionItem(
            id = "tb_sst7",
            subjectId = "c9_sst",
            subjectName = "Social Science",
            chapterName = "Economics: Poverty",
            format = TestQuestionFormat.MCQ,
            difficulty = DifficultyLevel.Medium,
            prompt = "MGNREGA (2005) guarantees how many days of wage employment per year to every rural household?",
            promptHi = "मनरेगा (2005) प्रत्येक ग्रामीण परिवार को वर्ष में कितने दिनों के रोजगार की गारंटी देता है?",
            options = listOf("50 days", "100 days", "180 days", "365 days"),
            correctOptionIndex = 1,
            explanation = "MGNREGA provides at least 100 days of guaranteed wage employment every financial year."
        ),
        TestQuestionItem(
            id = "tb_sst8",
            subjectId = "c9_sst",
            subjectName = "Social Science",
            chapterName = "Democratic Rights",
            format = TestQuestionFormat.MCQ,
            difficulty = DifficultyLevel.Medium,
            prompt = "Which Article of the Indian Constitution provides the Right to Constitutional Remedies?",
            promptHi = "भारतीय संविधान का कौन-सा अनुच्छेद संवैधानिक उपचारों का अधिकार प्रदान करता है?",
            options = listOf("Article 14", "Article 19", "Article 21", "Article 32"),
            correctOptionIndex = 3,
            explanation = "Article 32 (called the 'Heart and Soul' by Dr. Ambedkar) empowers citizens to move the Supreme Court."
        ),
        TestQuestionItem(
            id = "tb_sst9",
            subjectId = "c9_sst",
            subjectName = "Social Science",
            chapterName = "People as Resource",
            format = TestQuestionFormat.TRUE_FALSE,
            difficulty = DifficultyLevel.Easy,
            prompt = "True or False: Disguised unemployment is commonly seen in urban IT companies.",
            promptHi = "सत्य या असत्य: प्रच्छन्न बेरोजगारी सामान्यतः शहरी आईटी कंपनियों में देखी जाती है।",
            options = listOf("True", "False"),
            correctOptionIndex = 1,
            explanation = "Disguised unemployment occurs primarily in rural agriculture where more people work than needed."
        ),
        TestQuestionItem(
            id = "tb_sst10",
            subjectId = "c9_sst",
            subjectName = "Social Science",
            chapterName = "Physical Features of India",
            format = TestQuestionFormat.SHORT_ANSWER,
            difficulty = DifficultyLevel.Medium,
            prompt = "Distinguish between Bhangar and Khadar alluvial soils in two points.",
            promptHi = "भांगर और खादर जलोढ़ मिट्टी में दो अंतर बताइए।",
            expectedAnswer = "Bhangar is older less fertile alluvium with kankar nodules; Khadar is newer fertile flood-plain deposits renewed yearly.",
            explanation = "Bhangar sits on higher terraces with kankar; Khadar is renewed every flood season and ideal for intensive agriculture."
        ),

        // ---- ENGLISH (8 questions) ----
        TestQuestionItem(
            id = "tb_e1",
            subjectId = "c9_eng",
            subjectName = "English",
            chapterName = "Beehive: The Fun They Had",
            format = TestQuestionFormat.MCQ,
            difficulty = DifficultyLevel.Easy,
            prompt = "Who wrote the science-fiction story 'The Fun They Had'?",
            promptHi = "'The Fun They Had' कहानी के लेखक कौन हैं?",
            options = listOf("Isaac Asimov", "Ruskin Bond", "Robert Frost", "O. Henry"),
            correctOptionIndex = 0,
            explanation = "Isaac Asimov wrote 'The Fun They Had' set in the year 2157."
        ),
        TestQuestionItem(
            id = "tb_e2",
            subjectId = "c9_eng",
            subjectName = "English",
            chapterName = "Grammar: Subject-Verb",
            format = TestQuestionFormat.FILL_BLANK,
            difficulty = DifficultyLevel.Medium,
            prompt = "Neither the captain nor the players ________ ready for the match yesterday.",
            options = listOf("was", "were", "is", "are").let { emptyList() },
            expectedAnswer = "were",
            explanation = "With 'Neither...nor', the verb agrees with the nearer plural subject 'players' in past tense: 'were'."
        ),
        TestQuestionItem(
            id = "tb_e3",
            subjectId = "c9_eng",
            subjectName = "English",
            chapterName = "Beehive Poetry: The Road Not Taken",
            format = TestQuestionFormat.MCQ,
            difficulty = DifficultyLevel.Easy,
            prompt = "In Robert Frost's 'The Road Not Taken', what do the 'two roads' symbolize?",
            options = listOf("Highways in a city", "Difficult life choices", "Seasons of the year", "Two friends"),
            correctOptionIndex = 1,
            explanation = "The diverging roads in a yellow wood represent life choices that shape our future."
        ),
        TestQuestionItem(
            id = "tb_e4",
            subjectId = "c9_eng",
            subjectName = "English",
            chapterName = "Moments: The Lost Child",
            format = TestQuestionFormat.TRUE_FALSE,
            difficulty = DifficultyLevel.Easy,
            prompt = "True or False: After getting lost, the child gladly accepted sweets and balloons offered by the kind stranger.",
            options = listOf("True", "False"),
            correctOptionIndex = 1,
            explanation = "False! After losing his parents, he refused every attraction and only cried for his mother and father."
        ),
        TestQuestionItem(
            id = "tb_e5",
            subjectId = "c9_eng",
            subjectName = "English",
            chapterName = "Grammar: Modals",
            format = TestQuestionFormat.MCQ,
            difficulty = DifficultyLevel.Medium,
            prompt = "Choose the correct modal: 'You ________ follow the traffic signals to stay safe.'",
            options = listOf("must", "might", "could", "would"),
            correctOptionIndex = 0,
            explanation = "'Must' expresses strong obligation/necessity."
        ),
        TestQuestionItem(
            id = "tb_e6",
            subjectId = "c9_eng",
            subjectName = "English",
            chapterName = "Grammar: Reported Speech",
            format = TestQuestionFormat.ONE_WORD,
            difficulty = DifficultyLevel.Medium,
            prompt = "In indirect speech, 'tomorrow' usually changes to 'the ____ day'. Fill the missing word.",
            expectedAnswer = "next",
            explanation = "'tomorrow' changes to 'the next day' or 'the following day'."
        ),
        TestQuestionItem(
            id = "tb_e7",
            subjectId = "c9_eng",
            subjectName = "English",
            chapterName = "Beehive: My Childhood",
            format = TestQuestionFormat.MCQ,
            difficulty = DifficultyLevel.Easy,
            prompt = "Who was A.P.J. Abdul Kalam's science teacher who invited him to dine at his home?",
            options = listOf("Sivasubramania Iyer", "Ramanadha Sastry", "Jallaluddin", "Lakshmana Sastry"),
            correctOptionIndex = 0,
            explanation = "Sivasubramania Iyer served Kalam dinner himself to break social barriers."
        ),
        TestQuestionItem(
            id = "tb_e8",
            subjectId = "c9_eng",
            subjectName = "English",
            chapterName = "Moments: In the Kingdom of Fools",
            format = TestQuestionFormat.SHORT_ANSWER,
            difficulty = DifficultyLevel.Hard,
            prompt = "How did the Guru save his disciple from execution in the Kingdom of Fools?",
            expectedAnswer = "He tricked the king into believing whoever died first on the new stake would be reborn as the king.",
            explanation = "The Guru and disciple pretended to fight to die first; the foolish king took their place and died instead."
        ),

        // ---- HINDI (6 questions) ----
        TestQuestionItem(
            id = "tb_h1",
            subjectId = "c9_hin",
            subjectName = "Hindi",
            chapterName = "क्षितिज: दो बैलों की कथा",
            format = TestQuestionFormat.MCQ,
            difficulty = DifficultyLevel.Easy,
            prompt = "प्रेमचंद की कहानी 'दो बैलों की कथा' में हीरा और मोती के मालिक का क्या नाम था?",
            options = listOf("गया", "झूरी", "भैरों", "दड़ियल"),
            correctOptionIndex = 1,
            explanation = "हीरा और मोती झूरी काछी के बैल थे, गया झूरी का साला था।"
        ),
        TestQuestionItem(
            id = "tb_h2",
            subjectId = "c9_hin",
            subjectName = "Hindi",
            chapterName = "व्याकरण: अलंकार",
            format = TestQuestionFormat.MCQ,
            difficulty = DifficultyLevel.Medium,
            prompt = "'चारु चंद्र की चंचल किरणें' पंक्ति में किस अलंकार का प्रयोग हुआ है?",
            options = listOf("यमक", "अनुप्रास", "श्लेष", "रूपक"),
            correctOptionIndex = 1,
            explanation = "'च' वर्ण की बार-बार आवृत्ति के कारण यहाँ अनुप्रास अलंकार है।"
        ),
        TestQuestionItem(
            id = "tb_h3",
            subjectId = "c9_hin",
            subjectName = "Hindi",
            chapterName = "व्याकरण: समास",
            format = TestQuestionFormat.ONE_WORD,
            difficulty = DifficultyLevel.Medium,
            prompt = "'पंचवटी' शब्द में कौन-सा समास है? (एक शब्द लिखें)",
            expectedAnswer = "द्विगु",
            explanation = "पहला पद संख्यावाची ('पंच' = पाँच) होने के कारण द्विगु समास है।"
        ),
        TestQuestionItem(
            id = "tb_h4",
            subjectId = "c9_hin",
            subjectName = "Hindi",
            chapterName = "कृतिका: मेरे संग की औरतें",
            format = TestQuestionFormat.TRUE_FALSE,
            difficulty = DifficultyLevel.Easy,
            prompt = "सत्य या असत्य: 'मेरे संग की औरतें' संस्मरण की लेखिका मृदुला गर्ग हैं।",
            options = listOf("True", "False"),
            correctOptionIndex = 0,
            explanation = "सत्य! यह पाठ लेखिका मृदुला गर्ग द्वारा रचित है।"
        ),
        TestQuestionItem(
            id = "tb_h5",
            subjectId = "c9_hin",
            subjectName = "Hindi",
            chapterName = "व्याकरण: उपसर्ग-प्रत्यय",
            format = TestQuestionFormat.FILL_BLANK,
            difficulty = DifficultyLevel.Medium,
            prompt = "'सामाजिक' शब्द 'समाज' मूल शब्द में ______ प्रत्यय जोड़कर बना है।",
            expectedAnswer = "इक",
            explanation = "समाज + इक = सामाजिक।"
        ),
        TestQuestionItem(
            id = "tb_h6",
            subjectId = "c9_hin",
            subjectName = "Hindi",
            chapterName = "क्षितिज: कबीर की साखियाँ",
            format = TestQuestionFormat.SHORT_ANSWER,
            difficulty = DifficultyLevel.Medium,
            prompt = "कबीरदास जी ने 'मानसरोवर' किसका प्रतीक बताया है?",
            expectedAnswer = "हृदय रूपी पवित्र मन का जिसमें भक्ति रूपी मुक्ता मोती चुगते हैं।",
            explanation = "मानसरोवर पवित्र मन का प्रतीक है जहाँ जीवात्मा रूपी हंस भक्ति के मोती चुगता है।"
        ),

        // ---- SANSKRIT (4 questions) ----
        TestQuestionItem(
            id = "tb_san1",
            subjectId = "c9_san",
            subjectName = "Sanskrit",
            chapterName = "भारतीवसन्तगीतिः",
            format = TestQuestionFormat.MCQ,
            difficulty = DifficultyLevel.Easy,
            prompt = "कविः भारतीं किं वादयितुं प्रार्थयते?",
            options = listOf("शङ्खम्", "नवीनां वीणाम्", "मृदङ्गम्", "वेणुम्"),
            correctOptionIndex = 1,
            explanation = "'नवीनामये वाणि! वीणाम् निनादय' — कवि माँ सरस्वती से नवीन वीणा बजाने की प्रार्थना करता है।"
        ),
        TestQuestionItem(
            id = "tb_san2",
            subjectId = "c9_san",
            subjectName = "Sanskrit",
            chapterName = "व्याकरण: सन्धि",
            format = TestQuestionFormat.ONE_WORD,
            difficulty = DifficultyLevel.Medium,
            prompt = "'इति + आदि' का सन्धि-पद लिखिए।",
            expectedAnswer = "इत्यादि",
            explanation = "यण् सन्धि (इ + आ = या) से 'इत्यादि' बनता है।"
        ),
        TestQuestionItem(
            id = "tb_san3",
            subjectId = "c9_san",
            subjectName = "Sanskrit",
            chapterName = "प्रत्यय",
            format = TestQuestionFormat.MCQ,
            difficulty = DifficultyLevel.Medium,
            prompt = "'पठितुम्' पदे कः प्रत्ययः प्रयुक्तः?",
            options = listOf("क्त्वा", "तुमुन्", "ल्यप्", "क्त"),
            correctOptionIndex = 1,
            explanation = "'पठ् + तुमुन् = पठितुम्' (पढ़ने के लिए)।"
        ),
        TestQuestionItem(
            id = "tb_san4",
            subjectId = "c9_san",
            subjectName = "Sanskrit",
            chapterName = "स्वर्णकाकः",
            format = TestQuestionFormat.TRUE_FALSE,
            difficulty = DifficultyLevel.Easy,
            prompt = "सत्य या असत्य: लोभी बालिका को बड़ी मञ्जूषा में से भयंकर कृष्णसर्प मिला।",
            options = listOf("True", "False"),
            correctOptionIndex = 0,
            explanation = "लालची बालिका के अहंकार व लोभ के कारण मञ्जूषा से काला सर्प निकला।"
        ),

        // ---- INFORMATION TECHNOLOGY 402 (4 questions) ----
        TestQuestionItem(
            id = "tb_it1",
            subjectId = "c9_it",
            subjectName = "Information Technology",
            chapterName = "Data Entry & Keyboarding",
            format = TestQuestionFormat.MCQ,
            difficulty = DifficultyLevel.Easy,
            prompt = "Which two Home Row keys have raised tactile bumps for blind finger positioning?",
            options = listOf("A and L", "F and J", "S and K", "D and G"),
            correctOptionIndex = 1,
            explanation = "Index fingers rest on F (left) and J (right), which feature raised ridges."
        ),
        TestQuestionItem(
            id = "tb_it2",
            subjectId = "c9_it",
            subjectName = "Information Technology",
            chapterName = "Digital Documentation",
            format = TestQuestionFormat.ONE_WORD,
            difficulty = DifficultyLevel.Medium,
            prompt = "Which shortcut key opens Find & Replace in LibreOffice Writer?",
            expectedAnswer = "Ctrl+H",
            explanation = "Ctrl+H opens the Find and Replace dialog."
        ),
        TestQuestionItem(
            id = "tb_it3",
            subjectId = "c9_it",
            subjectName = "Information Technology",
            chapterName = "Electronic Spreadsheet",
            format = TestQuestionFormat.MCQ,
            difficulty = DifficultyLevel.Medium,
            prompt = "In Calc, which formula correctly adds cells B2 through B8?",
            options = listOf("ADD(B2:B8)", "=SUM(B2:B8)", "SUM(B2-B8)", "=TOTAL(B2,B8)"),
            correctOptionIndex = 1,
            explanation = "Spreadsheet formulas start with '=' and ranges use a colon ':': =SUM(B2:B8)."
        ),
        TestQuestionItem(
            id = "tb_it4",
            subjectId = "c9_it",
            subjectName = "Information Technology",
            chapterName = "Digital Presentation",
            format = TestQuestionFormat.TRUE_FALSE,
            difficulty = DifficultyLevel.Easy,
            prompt = "True or False: Slide Master allows updating the background or logo on all slides at once.",
            options = listOf("True", "False"),
            correctOptionIndex = 0,
            explanation = "Changes on the Slide Master apply globally across slides using that master."
        )
    )

    fun buildSessionQuestions(
        subjectId: String?,
        difficultyFilter: DifficultyLevel?,
        targetCount: Int,
        adminItems: List<AdminContentItem> = emptyList()
    ): List<TestQuestionItem> {
        val adminMcqs = adminItems
            .filter { it.typeEnum() == AdminItemType.MCQ }
            .map { adm ->
                val subName = Class9ExtendedSubjectsCatalog.allSevenSubjects
                    .firstOrNull { it.id == adm.subjectId }?.name ?: adm.subjectId
                val parts = adm.body.split("|").map { it.trim() }.filter { it.isNotEmpty() }
                val opts = if (parts.size >= 2) parts.take(4) else listOf("Option A: ${adm.subtitle}", "Option B", "Option C", "Option D")
                TestQuestionItem(
                    id = "adm_mcq_${adm.id}",
                    subjectId = adm.subjectId,
                    subjectName = subName,
                    chapterName = "Admin Custom Test",
                    format = TestQuestionFormat.MCQ,
                    difficulty = DifficultyLevel.fromRaw(adm.difficulty),
                    prompt = adm.title,
                    options = opts,
                    correctOptionIndex = 0,
                    explanation = adm.subtitle.ifBlank { adm.body }
                )
            }

        val combined = allQuestions + adminMcqs
        val primaryPool = combined.filter { item ->
            (subjectId == null || subjectId == "ALL" || item.subjectId == subjectId) &&
                (difficultyFilter == null || difficultyFilter == DifficultyLevel.Mixed || item.difficulty == difficultyFilter)
        }.ifEmpty {
            combined.filter { subjectId == null || subjectId == "ALL" || it.subjectId == subjectId }
                .ifEmpty { combined }
        }

        val shuffledPrimary = primaryPool.shuffled()
        if (shuffledPrimary.size >= targetCount) {
            return shuffledPrimary.take(targetCount)
        }
        // Supplement from remaining bank when 40 or 50 Q full-syllabus mock is chosen
        val extraPool = (combined - shuffledPrimary.toSet()).shuffled()
        val fullList = shuffledPrimary + extraPool
        return if (fullList.size >= targetCount) {
            fullList.take(targetCount)
        } else {
            // Ensure requested count is met smoothly
            buildList {
                var i = 0
                while (size < targetCount && fullList.isNotEmpty()) {
                    val base = fullList[i % fullList.size]
                    val copyIdx = i / fullList.size
                    add(
                        if (copyIdx == 0) base else base.copy(id = "${base.id}_r$copyIdx")
                    )
                    i++
                }
            }
        }
    }
}
