package com.example.data.model

enum class NcertQuestionType(val label: String) {
    INTEXT("NCERT Intext"),
    EXERCISE("NCERT Exercise"),
    COMPETENCY("2026–27 Competency"),
    ASSERTION_REASON("Assertion-Reason"),
    LONG_ANSWER("5-Mark HOTS")
}

data class NcertQuestion(
    val id: String,
    val type: NcertQuestionType,
    val marks: Int,
    val referenceTag: String,
    val question: String,
    val solution: String
)

data class Class9Chapter(
    val id: String,
    val number: Int,
    val title: String,
    val summary: String,
    val teachingLesson: String = "",
    val solvedExample: String = "",
    val keyPoints: List<String>,
    val formulas: List<String>,
    val questions: List<NcertQuestion>
)

data class Class9Subject(
    val id: String,
    val name: String,
    val textbookTitle: String,
    val sessionTag: String = "NCERT 2026–27",
    val accentHex: Long,
    val chapters: List<Class9Chapter>
) {
    fun khareTitle(): String = when (id) {
        "c9_math" -> "Khare Maths"
        "c9_sci" -> "Khare Science"
        "c9_sst" -> "Khare SST"
        "c9_eng" -> "Khare English"
        "c9_hin" -> "Khare Hindi"
        else -> "Khare $name"
    }

    fun khareShortName(): String = when (id) {
        "c9_math" -> "Maths"
        "c9_sci" -> "Science"
        "c9_sst" -> "SST"
        "c9_eng" -> "English"
        "c9_hin" -> "Hindi"
        else -> name
    }
}

data class SamplePaperQuestion(
    val id: String,
    val qNumber: String,
    val sectionLabel: String,
    val marks: Int,
    val question: String,
    val options: List<String> = emptyList(),
    val correctOptionIndex: Int? = null,
    val solution: String
)

data class Class9SamplePaper(
    val id: String,
    val subjectId: String,
    val subjectName: String,
    val title: String,
    val setLabel: String,
    val session: String = "2026–27",
    val duration: String = "3 Hours",
    val totalMarks: Int = 80,
    val accentHex: Long,
    val instructions: List<String>,
    val questions: List<SamplePaperQuestion>
)

data class UnitWeightage(
    val subjectId: String,
    val subjectName: String,
    val unitName: String,
    val chaptersCovered: String,
    val theoryMarks: Int,
    val internalMarks: Int = 20
)

object Class9NcertCatalog {

    val stemSubjects: List<Class9Subject> = listOf(
        Class9Subject(
            id = "c9_math",
            name = "Mathematics",
            textbookTitle = "NCERT Class 9 Ganit / Mathematics (2026–27)",
            accentHex = 0xFF00E5FF,
            chapters = listOf(
                Class9Chapter(
                    id = "c9_m1",
                    number = 1,
                    title = "Number Systems",
                    summary = "Rational & irrational numbers, decimal expansions, representing √x on number line, laws of exponents, and rationalizing denominators.",
                    teachingLesson = "Step 1: Natural (N), Whole (W), Integers (Z), and Rational numbers (p/q, q ≠ 0) form the rational family.\nStep 2: Numbers like √2, √3, π cannot be written as p/q and have non-terminating, non-recurring decimals — together Rationals + Irrationals form Real Numbers (R).\nStep 3: To convert repeating decimal 0.ab̅ into p/q, multiply by 10^k (where k = repeating digits) and subtract to cancel the repeating tail.\nStep 4: To rationalize 1/(√a - √b), multiply top & bottom by conjugate (√a + √b) so denominator becomes a - b.",
                    solvedExample = "Example: Rationalize and simplify (√5 + √3) / (√5 - √3).\nSolution:\nMultiply numerator & denominator by conjugate (√5 + √3):\n= (√5 + √3)² / [(√5)² - (√3)²]\n= (5 + 3 + 2√15) / (5 - 3)\n= (8 + 2√15) / 2 = 4 + √15.",
                    keyPoints = listOf(
                        "Every rational number has either a terminating or non-terminating recurring decimal expansion.",
                        "An irrational number has a non-terminating, non-recurring decimal expansion (e.g., √2, √3, π).",
                        "Sum or product of a non-zero rational and an irrational number is always irrational."
                    ),
                    formulas = listOf(
                        "a^m · a^n = a^(m+n)   |   (a^m)^n = a^(mn)",
                        "a^(-n) = 1 / a^n   |   a^(p/q) = (q√a)^p",
                        "Rationalization: 1 / (√a + √b) = (√a - √b) / (a - b)"
                    ),
                    questions = listOf(
                        NcertQuestion(
                            id = "c9_m1_q1",
                            type = NcertQuestionType.EXERCISE,
                            marks = 2,
                            referenceTag = "Ex 1.1 Q2",
                            question = "Find six rational numbers between 3 and 4.",
                            solution = "Write 3 and 4 with denominator (6 + 1) = 7:\n3 = 21/7 and 4 = 28/7.\nTherefore, six rational numbers between 3 and 4 are:\n22/7, 23/7, 24/7, 25/7, 26/7, and 27/7."
                        ),
                        NcertQuestion(
                            id = "c9_m1_q2",
                            type = NcertQuestionType.EXERCISE,
                            marks = 3,
                            referenceTag = "Ex 1.3 Q3",
                            question = "Express 0.4777... (0.47̅) in the form p/q, where p and q are integers and q ≠ 0.",
                            solution = "Let x = 0.4777...\nMultiply by 10: 10x = 4.777...\nMultiply by 100: 100x = 47.777...\nSubtracting: 100x - 10x = 47.777... - 4.777...\n90x = 43  ⇒  x = 43/90."
                        ),
                        NcertQuestion(
                            id = "c9_m1_q3",
                            type = NcertQuestionType.EXERCISE,
                            marks = 3,
                            referenceTag = "Ex 1.4 Q5",
                            question = "Rationalize the denominator of 1 / (√7 - √6).",
                            solution = "Multiply numerator and denominator by conjugate (√7 + √6):\n= (√7 + √6) / [(√7 - √6)(√7 + √6)]\nUsing (a - b)(a + b) = a² - b²:\n= (√7 + √6) / (7 - 6) = √7 + √6."
                        ),
                        NcertQuestion(
                            id = "c9_m1_q4",
                            type = NcertQuestionType.COMPETENCY,
                            marks = 2,
                            referenceTag = "Ex 1.5 + 2026–27",
                            question = "Simplify: (125)^(-1/3) × (16)^(3/4).",
                            solution = "125 = 5³ ⇒ (5³)^(-1/3) = 5^(-1) = 1/5.\n16 = 2⁴ ⇒ (2⁴)^(3/4) = 2³ = 8.\nProduct = (1/5) × 8 = 8/5 = 1.6."
                        )
                    )
                ),
                Class9Chapter(
                    id = "c9_m2",
                    number = 2,
                    title = "Polynomials",
                    summary = "Degree of polynomials, zeroes of a polynomial, Factor Theorem, factorizing quadratics/cubics, and standard algebraic identities.",
                    teachingLesson = "Step 1: A polynomial p(x) has whole-number powers of x only (no x^(-1) or √x). The highest power with non-zero coefficient is its Degree.\nStep 2: A zero of p(x) is a value 'a' where p(a) = 0. Linear polynomials have 1 zero; quadratics have at most 2.\nStep 3: Factor Theorem: (x - a) divides p(x) cleanly iff p(a) = 0.\nStep 4: Split middle term for ax² + bx + c by finding two integers whose sum = b and product = a·c, and memorize all 8 NCERT algebraic identities.",
                    solvedExample = "Example: Expand (3a - 2b + c)² and factorize 8x³ + 27y³.\nSolution:\n1) Using (x + y + z)² = x² + y² + z² + 2xy + 2yz + 2zx:\n= 9a² + 4b² + c² - 12ab - 4bc + 6ca.\n2) 8x³ + 27y³ = (2x)³ + (3y)³ = (2x + 3y)(4x² - 6xy + 9y²).",
                    keyPoints = listOf(
                        "A polynomial in one variable x has non-negative integer exponents of x only.",
                        "Factor Theorem: (x - a) is a factor of p(x) if and only if p(a) = 0.",
                        "If a + b + c = 0, then a³ + b³ + c³ = 3abc."
                    ),
                    formulas = listOf(
                        "(x + y + z)² = x² + y² + z² + 2xy + 2yz + 2zx",
                        "(x ± y)³ = x³ ± y³ ± 3xy(x ± y)",
                        "x³ + y³ = (x + y)(x² - xy + y²)",
                        "x³ + y³ + z³ - 3xyz = (x + y + z)(x² + y² + z² - xy - yz - zx)"
                    ),
                    questions = listOf(
                        NcertQuestion(
                            id = "c9_m2_q1",
                            type = NcertQuestionType.EXERCISE,
                            marks = 3,
                            referenceTag = "Ex 2.3 Q3",
                            question = "Find the value of k if (x - 1) is a factor of p(x) = kx² - √2x + 1.",
                            solution = "By Factor Theorem, since (x - 1) is a factor, p(1) = 0.\np(1) = k(1)² - √2(1) + 1 = 0\n⇒ k - √2 + 1 = 0\n⇒ k = √2 - 1."
                        ),
                        NcertQuestion(
                            id = "c9_m2_q2",
                            type = NcertQuestionType.EXERCISE,
                            marks = 3,
                            referenceTag = "Ex 2.4 Q14",
                            question = "Without actually calculating the cubes, find the value of (-12)³ + (7)³ + (5)³.",
                            solution = "Let a = -12, b = 7, c = 5.\nCheck a + b + c = -12 + 7 + 5 = 0.\nSince a + b + c = 0, we know a³ + b³ + c³ = 3abc.\n= 3 × (-12) × 7 × 5 = -1260."
                        ),
                        NcertQuestion(
                            id = "c9_m2_q3",
                            type = NcertQuestionType.LONG_ANSWER,
                            marks = 4,
                            referenceTag = "Ex 2.4 Q12",
                            question = "Verify that x³ + y³ + z³ - 3xyz = ½(x + y + z)[(x - y)² + (y - z)² + (z - x)²].",
                            solution = "RHS = ½(x + y + z)[(x² - 2xy + y²) + (y² - 2yz + z²) + (z² - 2zx + x²)]\n= ½(x + y + z)[2x² + 2y² + 2z² - 2xy - 2yz - 2zx]\n= (x + y + z)(x² + y² + z² - xy - yz - zx)\n= x³ + y³ + z³ - 3xyz = LHS. Hence verified."
                        )
                    )
                ),
                Class9Chapter(
                    id = "c9_m3",
                    number = 3,
                    title = "Coordinate Geometry",
                    summary = "Cartesian system, x-coordinate (abscissa), y-coordinate (ordinate), quadrants (+,+), (-,+), (-,-), (+,-) and plotting points.",
                    teachingLesson = "Step 1: Two perpendicular number lines — horizontal X-axis and vertical Y-axis — meet at Origin O(0, 0).\nStep 2: Every point is written as an ordered pair (x, y) where x (abscissa) = perpendicular distance from Y-axis, and y (ordinate) = perpendicular distance from X-axis.\nStep 3: Quadrant signs move anti-clockwise: Q1 (+,+), Q2 (-,+), Q3 (-,-), Q4 (+,-). Points on axes have one coordinate equal to 0.",
                    solvedExample = "Example: Write the perpendicular distance of P(-5, 7) from the x-axis and y-axis, and state its quadrant.\nSolution:\n• x = -5 (negative), y = +7 (positive) ⇒ Quadrant II.\n• Distance from x-axis = |y| = 7 units.\n• Distance from y-axis = |x| = |-5| = 5 units.",
                    keyPoints = listOf(
                        "Origin O has coordinates (0, 0).",
                        "Any point on the x-axis has form (x, 0); on the y-axis has form (0, y).",
                        "Signs in Quadrants I, II, III, IV are (+,+), (-,+), (-,-), (+,-)."
                    ),
                    formulas = listOf(
                        "Distance of point (x, y) from y-axis = |x| (abscissa)",
                        "Distance of point (x, y) from x-axis = |y| (ordinate)"
                    ),
                    questions = listOf(
                        NcertQuestion(
                            id = "c9_m3_q1",
                            type = NcertQuestionType.EXERCISE,
                            marks = 2,
                            referenceTag = "Ex 3.3 Q1",
                            question = "In which quadrant or on which axis do (-2, 4), (3, -1), (-1, 0), and (-3, -5) lie?",
                            solution = "• (-2, 4): x < 0, y > 0 ⇒ Quadrant II\n• (3, -1): x > 0, y < 0 ⇒ Quadrant IV\n• (-1, 0): y = 0 ⇒ Negative X-axis\n• (-3, -5): x < 0, y < 0 ⇒ Quadrant III."
                        )
                    )
                ),
                Class9Chapter(
                    id = "c9_m4",
                    number = 4,
                    title = "Linear Equations in Two Variables",
                    summary = "Writing ax + by + c = 0, identifying coefficients a, b, c, and finding infinitely many solutions.",
                    teachingLesson = "Step 1: Any equation expressible as ax + by + c = 0 (where a, b, c are real and a, b not both 0) is a linear equation in two variables.\nStep 2: Unlike 1-variable equations (1 unique root), 2-variable linear equations represent straight lines and have infinitely many (x, y) solutions.\nStep 3: To find solutions quickly, substitute x = 0, 1, 2 and solve for y (or vice versa).",
                    solvedExample = "Example: Express 3y = 2x - 5 in standard form ax + by + c = 0 and find two solutions.\nSolution:\nStandard form: 2x - 3y - 5 = 0 ⇒ a = 2, b = -3, c = -5.\n• Put x = 1: 2(1) - 3y = 5 ⇒ -3y = 3 ⇒ y = -1 ⇒ (1, -1).\n• Put x = 4: 2(4) - 3y = 5 ⇒ -3y = -3 ⇒ y = 1 ⇒ (4, 1).",
                    keyPoints = listOf(
                        "A linear equation in two variables ax + by + c = 0 has infinitely many solutions.",
                        "Every solution (x, y) represents a point on the straight line."
                    ),
                    formulas = listOf(
                        "Standard Form: ax + by + c = 0 (a, b not both zero)"
                    ),
                    questions = listOf(
                        NcertQuestion(
                            id = "c9_m4_q1",
                            type = NcertQuestionType.EXERCISE,
                            marks = 2,
                            referenceTag = "Ex 4.2 Q4",
                            question = "Find the value of k, if x = 2, y = 1 is a solution of the equation 2x + 3y = k.",
                            solution = "Substitute x = 2 and y = 1 into 2x + 3y = k:\n2(2) + 3(1) = k\n4 + 3 = k  ⇒  k = 7."
                        ),
                        NcertQuestion(
                            id = "c9_m4_q2",
                            type = NcertQuestionType.EXERCISE,
                            marks = 3,
                            referenceTag = "Ex 4.1 Q1",
                            question = "The cost of a notebook is twice the cost of a pen. Write a linear equation in two variables to represent this statement.",
                            solution = "Let cost of a notebook = ₹x and cost of a pen = ₹y.\nGiven: Cost of notebook = 2 × Cost of pen\n⇒ x = 2y  ⇒  x - 2y = 0."
                        )
                    )
                ),
                Class9Chapter(
                    id = "c9_m5",
                    number = 5,
                    title = "Introduction to Euclid's Geometry",
                    summary = "Euclid's definitions, 7 common axioms, and 5 geometrical postulates including parallel fifth postulate.",
                    teachingLesson = "Step 1: Euclid organized geometry logically from Undefined Terms (point, line, plane) → Definitions → Axioms (universal truths across math) → Postulates (geometry-specific assumptions) → Theorems.\nStep 2: Key Axioms: Equals added/subtracted to equals remain equal; things equal to the same thing are equal to one another.\nStep 3: Postulate 5 explains parallel lines: if interior angles on same side of a transversal sum to < 180°, the two lines eventually intersect on that side.",
                    solvedExample = "Example: If AB = CD and point B lies on AC such that AB = BC, show AC = 2·CD.\nSolution:\nAC = AB + BC = AB + AB = 2·AB.\nSince AB = CD (Given), by Euclid's Axiom 1, AC = 2·CD.",
                    keyPoints = listOf(
                        "Things which are equal to the same thing are equal to one another (Axiom 1).",
                        "The whole is greater than the part (Axiom 5).",
                        "A terminated line can be produced indefinitely (Postulate 2)."
                    ),
                    formulas = listOf(
                        "If AC = BC and A–C–B are collinear, then AC = ½ AB"
                    ),
                    questions = listOf(
                        NcertQuestion(
                            id = "c9_m5_q1",
                            type = NcertQuestionType.EXERCISE,
                            marks = 3,
                            referenceTag = "Ex 5.1 Q4",
                            question = "If a point C lies between two points A and B such that AC = BC, then prove that AC = ½ AB.",
                            solution = "Given AC = BC.\nAdding AC to both sides (Euclid's Axiom 2: if equals are added to equals, wholes are equal):\nAC + AC = BC + AC\nSince C lies between A and B, BC + AC = AB.\n⇒ 2AC = AB  ⇒  AC = ½ AB. Hence proved."
                        )
                    )
                ),
                Class9Chapter(
                    id = "c9_m6",
                    number = 6,
                    title = "Lines and Angles",
                    summary = "Linear pair axiom, vertically opposite angles, parallel lines cut by a transversal (alternate interior & co-interior angles).",
                    teachingLesson = "Step 1: Adjacent angles on a straight line form a Linear Pair (sum = 180°). When two lines cross, vertically opposite angles are always equal.\nStep 2: When a transversal cuts two parallel lines:\n• Corresponding angles are equal.\n• Alternate interior angles are equal.\n• Co-interior (consecutive interior) angles add up to 180°.\nStep 3: For bent-line problems (zig-zag), draw an auxiliary parallel line through the vertex!",
                    solvedExample = "Example: Two supplementary angles differ by 34°. Find both angles.\nSolution:\nLet smaller angle = x, larger = x + 34°.\nx + (x + 34°) = 180° ⇒ 2x = 146° ⇒ x = 73°.\nAngles are 73° and 107°.",
                    keyPoints = listOf(
                        "Linear Pair: Sum of adjacent angles on a straight line is 180°.",
                        "Vertically opposite angles formed by two intersecting lines are equal.",
                        "If a transversal intersects parallel lines, co-interior angles are supplementary (180°)."
                    ),
                    formulas = listOf(
                        "∠1 + ∠2 = 180° (Linear Pair)",
                        "Corresponding Angles Equal ⇔ Lines Parallel"
                    ),
                    questions = listOf(
                        NcertQuestion(
                            id = "c9_m6_q1",
                            type = NcertQuestionType.EXERCISE,
                            marks = 3,
                            referenceTag = "Ex 6.2 Q4",
                            question = "If PQ || ST, ∠PQR = 110° and ∠RST = 130°, find ∠QRS.",
                            solution = "Draw a line XY parallel to ST through R (so XY || PQ || ST).\nCo-interior angles with PQ: ∠PQR + ∠QRX = 180° ⇒ 110° + ∠QRX = 180° ⇒ ∠QRX = 70°.\nCo-interior angles with ST: ∠RST + ∠SRY = 180° ⇒ 130° + ∠SRY = 180° ⇒ ∠SRY = 50°.\nOn straight line XY: 70° + ∠QRS + 50° = 180° ⇒ ∠QRS = 60°."
                        )
                    )
                ),
                Class9Chapter(
                    id = "c9_m7",
                    number = 7,
                    title = "Triangles",
                    summary = "Congruence rules (SAS, ASA, AAS, SSS, RHS) and properties of isosceles triangles.",
                    teachingLesson = "Step 1: Two triangles are congruent (≅) if all corresponding sides and angles match identically.\nStep 2: 5 Valid Congruence Tests: SAS (included angle!), ASA, AAS, SSS, and RHS (Right angle–Hypotenuse–Side).\nStep 3: Beware — AAA and SSA do NOT prove congruence.\nStep 4: Once ΔABC ≅ ΔDEF is proven, all remaining parts become equal by CPCT (Corresponding Parts of Congruent Triangles).",
                    solvedExample = "Example: In ΔABC, AB = AC and AD ⊥ BC. Prove D is the mid-point of BC.\nSolution:\nIn right ΔADB and ΔADC:\n1. ∠ADB = ∠ADC = 90° (AD ⊥ BC)\n2. Hypotenuse AB = AC (Given)\n3. AD = AD (Common)\nBy RHS congruence, ΔADB ≅ ΔADC ⇒ BD = DC (CPCT). Thus D bisects BC.",
                    keyPoints = listOf(
                        "Angles opposite to equal sides of an isosceles triangle are equal.",
                        "Sides opposite to equal angles of a triangle are equal.",
                        "ASA, SAS, AAS, SSS, RHS establish congruence; SSA is NOT a valid rule."
                    ),
                    formulas = listOf(
                        "ΔABC ≅ ΔDEF by SAS / ASA / AAS / SSS / RHS"
                    ),
                    questions = listOf(
                        NcertQuestion(
                            id = "c9_m7_q1",
                            type = NcertQuestionType.LONG_ANSWER,
                            marks = 4,
                            referenceTag = "Theorem 7.2",
                            question = "Prove that angles opposite to equal sides of an isosceles triangle are equal.",
                            solution = "Given: ΔABC with AB = AC.\nConstruction: Draw the angle bisector AD of ∠A meeting BC at D.\nProof: In ΔBAD and ΔCAD:\n1. AB = AC (Given)\n2. ∠BAD = ∠CAD (By construction)\n3. AD = AD (Common side)\nBy SAS congruence rule, ΔBAD ≅ ΔCAD.\nTherefore, ∠B = ∠C (by CPCT). Hence proved."
                        )
                    )
                ),
                Class9Chapter(
                    id = "c9_m8",
                    number = 8,
                    title = "Quadrilaterals",
                    summary = "Properties of a parallelogram, diagonals bisecting each other, and the Mid-point Theorem & its converse.",
                    teachingLesson = "Step 1: A parallelogram has opposite sides parallel & equal, opposite angles equal, and diagonals bisecting each other.\nStep 2: Special parallelograms: Rectangle (one angle 90°, diagonals equal), Rhombus (all sides equal, diagonals bisect at 90°), Square (both).\nStep 3: Mid-point Theorem (very important for 4–5M proofs): Joining mid-points of two sides of a triangle gives a segment parallel to and half the length of the 3rd side.",
                    solvedExample = "Example: Angles of a quadrilateral are in ratio 3 : 5 : 9 : 13. Find all four angles.\nSolution:\n3x + 5x + 9x + 13x = 360° ⇒ 30x = 360° ⇒ x = 12°.\nAngles: 36°, 60°, 108°, and 156°.",
                    keyPoints = listOf(
                        "A diagonal divides a parallelogram into two congruent triangles.",
                        "Mid-point Theorem: Line segment joining mid-points of two sides of a triangle is parallel to and half of the third side.",
                        "Diagonals of a rhombus bisect each other at 90°."
                    ),
                    formulas = listOf(
                        "Mid-point Theorem: EF || BC and EF = ½ BC"
                    ),
                    questions = listOf(
                        NcertQuestion(
                            id = "c9_m8_q1",
                            type = NcertQuestionType.EXERCISE,
                            marks = 3,
                            referenceTag = "Ex 8.1 Q1",
                            question = "If the diagonals of a parallelogram are equal, then show that it is a rectangle.",
                            solution = "Let ABCD be a parallelogram with AC = BD.\nIn ΔABC and ΔDCB:\n1. AB = DC (Opposite sides of ||gm)\n2. BC = CB (Common)\n3. AC = DB (Given)\nBy SSS, ΔABC ≅ ΔDCB ⇒ ∠ABC = ∠DCB (CPCT).\nSince AB || DC, ∠ABC + ∠DCB = 180° ⇒ 2∠ABC = 180° ⇒ ∠ABC = 90°.\nA parallelogram with one 90° angle is a rectangle."
                        ),
                        NcertQuestion(
                            id = "c9_m8_q2",
                            type = NcertQuestionType.LONG_ANSWER,
                            marks = 4,
                            referenceTag = "Ex 8.2 Q1",
                            question = "ABCD is a quadrilateral in which P, Q, R, S are mid-points of sides AB, BC, CD, DA. Show that PQRS is a parallelogram.",
                            solution = "Join diagonal AC.\nIn ΔDAC, S and R are mid-points of DA and DC ⇒ by Mid-point Theorem, SR || AC and SR = ½ AC.\nIn ΔBAC, P and Q are mid-points of AB and BC ⇒ PQ || AC and PQ = ½ AC.\nThus PQ || SR and PQ = SR. Since one pair of opposite sides is equal and parallel, PQRS is a parallelogram."
                        )
                    )
                ),
                Class9Chapter(
                    id = "c9_m9",
                    number = 9,
                    title = "Circles",
                    summary = "Chords and angles subtended at center, perpendicular from center bisects chord, and cyclic quadrilateral theorem.",
                    teachingLesson = "Step 1: Equal chords subtend equal angles at the center and are equidistant from the center.\nStep 2: Perpendicular drawn from center O to a chord AB always bisects AB (AM = MB).\nStep 3: Central Angle Theorem: Angle at center = 2 × angle on remaining arc (∠AOB = 2∠ACB). Angle in a semicircle = 90°.\nStep 4: Cyclic Quadrilateral: If all 4 vertices lie on a circle, opposite angles sum to 180°.",
                    solvedExample = "Example: A chord of length 16 cm is at a distance of 6 cm from the center. Find the radius of the circle.\nSolution:\nPerpendicular OM from center bisects chord AB ⇒ AM = 16/2 = 8 cm, OM = 6 cm.\nIn right ΔOMA: r² = OM² + AM² = 6² + 8² = 36 + 64 = 100 ⇒ r = 10 cm.",
                    keyPoints = listOf(
                        "Angle subtended by an arc at the center is double the angle subtended at any remaining part of the circle.",
                        "Angles in the same segment of a circle are equal; angle in a semicircle is 90°.",
                        "Opposite angles of a cyclic quadrilateral sum to 180°."
                    ),
                    formulas = listOf(
                        "∠AOB = 2 ∠ACB",
                        "Cyclic Quadrilateral: ∠A + ∠C = 180°, ∠B + ∠D = 180°"
                    ),
                    questions = listOf(
                        NcertQuestion(
                            id = "c9_m9_q1",
                            type = NcertQuestionType.EXERCISE,
                            marks = 3,
                            referenceTag = "Ex 9.3 Q5",
                            question = "A, B, C, D are four points on a circle. AC and BD intersect at E such that ∠BEC = 130° and ∠ECD = 20°. Find ∠BAC.",
                            solution = "On straight line BD: ∠DEC + ∠BEC = 180° ⇒ ∠DEC = 180° - 130° = 50°.\nIn ΔDEC, by angle sum property: ∠EDC + ∠DEC + ∠ECD = 180°\n⇒ ∠EDC + 50° + 20° = 180° ⇒ ∠EDC = 110°.\nAngles in the same segment are equal: ∠BAC = ∠BDC = ∠EDC = 110°."
                        )
                    )
                ),
                Class9Chapter(
                    id = "c9_m10",
                    number = 10,
                    title = "Heron's Formula",
                    summary = "Finding area of any triangle using its three sides a, b, c via semi-perimeter s.",
                    teachingLesson = "Step 1: When height is unknown and only three sides a, b, c of a triangle are given, use Heron's Formula.\nStep 2: First find semi-perimeter s = (a + b + c) / 2.\nStep 3: Compute Area = √[s(s - a)(s - b)(s - c)].\nStep 4: Pro Tip — don't multiply big numbers first! Factor inside the square root into pairs (like 30 × 30) so you pull roots out effortlessly.",
                    solvedExample = "Example: Find the area of a triangle with sides 13 cm, 14 cm, and 15 cm.\nSolution:\ns = (13 + 14 + 15) / 2 = 42 / 2 = 21 cm.\nArea = √[21(21 - 13)(21 - 14)(21 - 15)] = √[21 × 8 × 7 × 6]\n= √[(7×3) × (4×2) × 7 × (3×2)] = 7 × 3 × 2 × 2 = 84 cm².",
                    keyPoints = listOf(
                        "Semi-perimeter s = (a + b + c) / 2.",
                        "For an equilateral triangle of side a, Area = (√3 / 4) a²."
                    ),
                    formulas = listOf(
                        "s = (a + b + c) / 2",
                        "Area = √[s(s - a)(s - b)(s - c)]"
                    ),
                    questions = listOf(
                        NcertQuestion(
                            id = "c9_m10_q1",
                            type = NcertQuestionType.EXERCISE,
                            marks = 3,
                            referenceTag = "Ex 10.1 Q1",
                            question = "A traffic signal board 'SCHOOL AHEAD' is an equilateral triangle with side 'a'. Find its area using Heron's formula if its perimeter is 180 cm.",
                            solution = "Perimeter = 3a = 180 cm ⇒ a = 60 cm.\nSemi-perimeter s = 180 / 2 = 90 cm.\nArea = √[90(90 - 60)(90 - 60)(90 - 60)]\n= √[90 × 30 × 30 × 30] = √[3 × 30 × 30 × 30 × 30]\n= 30 × 30 × √3 = 900√3 cm²."
                        )
                    )
                ),
                Class9Chapter(
                    id = "c9_m11",
                    number = 11,
                    title = "Surface Areas and Volumes",
                    summary = "2026–27 Rationalized NCERT focus: Right circular cone, sphere, and hemisphere surface areas and volumes.",
                    teachingLesson = "Step 1: In the 2026–27 rationalized NCERT syllabus, focus intensely on Cones, Spheres, and Hemispheres.\nStep 2: Cone has radius r, vertical height h, and slant height l = √(r² + h²). Painted canvas/tent area uses CSA = πrl.\nStep 3: Sphere has no flat face, so SA = 4πr² and V = (4/3)πr³.\nStep 4: Hemisphere cut in half exposes a flat circular base (πr²), so CSA = 2πr² while TSA = 3πr²!",
                    solvedExample = "Example: Find the volume of a right circular cone of radius 6 cm and slant height 10 cm. (π = 3.14)\nSolution:\nh = √(l² - r²) = √(10² - 6²) = √(100 - 36) = √64 = 8 cm.\nVolume = (1/3)πr²h = (1/3) × 3.14 × 36 × 8 = 3.14 × 96 = 301.44 cm³.",
                    keyPoints = listOf(
                        "Slant height of a cone l = √(r² + h²).",
                        "Volume of cone is 1/3 the volume of a cylinder of same radius and height.",
                        "A hemisphere has Curved Surface Area 2πr² and Total Surface Area 3πr²."
                    ),
                    formulas = listOf(
                        "Cone: l = √(r² + h²), CSA = πrl, TSA = πr(l + r), V = (1/3)πr²h",
                        "Sphere: SA = 4πr², V = (4/3)πr³",
                        "Hemisphere: CSA = 2πr², TSA = 3πr², V = (2/3)πr³"
                    ),
                    questions = listOf(
                        NcertQuestion(
                            id = "c9_m11_q1",
                            type = NcertQuestionType.EXERCISE,
                            marks = 3,
                            referenceTag = "Ex 11.1 Q3",
                            question = "Curved surface area of a cone is 308 cm² and its slant height is 14 cm. Find (i) radius of base and (ii) total surface area.",
                            solution = "(i) CSA = πrl ⇒ 308 = (22/7) × r × 14 = 44r ⇒ r = 308/44 = 7 cm.\n(ii) TSA = πr(l + r) = (22/7) × 7 × (14 + 7) = 22 × 21 = 462 cm²."
                        ),
                        NcertQuestion(
                            id = "c9_m11_q2",
                            type = NcertQuestionType.COMPETENCY,
                            marks = 3,
                            referenceTag = "Ex 11.4 + 2026–27",
                            question = "A hemispherical dome of radius 3.5 m is to be painted on its outer surface. Find the curved surface area and volume of air inside it. (π = 22/7)",
                            solution = "Outer CSA = 2πr² = 2 × (22/7) × 3.5 × 3.5 = 77 m².\nVolume of air = (2/3)πr³ = (2/3) × (22/7) × 3.5 × 3.5 × 3.5 = 89.83 m³."
                        )
                    )
                ),
                Class9Chapter(
                    id = "c9_m12",
                    number = 12,
                    title = "Statistics",
                    summary = "Graphical representation of data using bar graphs, histograms (equal & varying class widths), and frequency polygons.",
                    teachingLesson = "Step 1: Bar graphs have gaps between bars (discrete categories); Histograms have NO gaps (continuous class intervals).\nStep 2: Watch out for UNEQUAL class widths in exams! When widths vary, height must be scaled proportionally: Adjusted Height = (Frequency / Class Width) × Minimum Width.\nStep 3: Frequency Polygons join the mid-points (Class Marks = (Lower + Upper)/2) of consecutive classes, anchored at 0-frequency imaginary classes on both ends.",
                    solvedExample = "Example: Class intervals 10–15 (freq 7) and 15–30 (freq 15) are plotted in a histogram. Find the adjusted height for 15–30.\nSolution:\nMinimum class width = 15 - 10 = 5.\nWidth of 15–30 = 30 - 15 = 15.\nAdjusted Height = (15 / 15) × 5 = 5 units.",
                    keyPoints = listOf(
                        "For histograms with unequal class intervals, adjust height using: Adjusted Frequency = (Frequency / Class Width) × Minimum Class Width.",
                        "Class Mark = (Upper Limit + Lower Limit) / 2 is plotted for frequency polygons."
                    ),
                    formulas = listOf(
                        "Class Mark = (Lower Limit + Upper Limit) / 2",
                        "Adjusted Height = (Frequency / Width) × Min Width"
                    ),
                    questions = listOf(
                        NcertQuestion(
                            id = "c9_m12_q1",
                            type = NcertQuestionType.COMPETENCY,
                            marks = 2,
                            referenceTag = "Ex 12.1 + 2026–27",
                            question = "In a histogram, a class interval 20–30 has width 10 and frequency 15, while the minimum class width is 5. What adjusted rectangle height is plotted?",
                            solution = "Adjusted height = (Frequency / Class Width) × Minimum Class Width\n= (15 / 10) × 5 = 7.5 units."
                        )
                    )
                )
            )
        ),
        Class9Subject(
            id = "c9_sci",
            name = "Science",
            textbookTitle = "NCERT Class 9 Science / Vigyan (2026–27)",
            accentHex = 0xFF10B981,
            chapters = listOf(
                Class9Chapter(
                    id = "c9_s1",
                    number = 1,
                    title = "Matter in Our Surroundings",
                    summary = "Physical nature of matter, states (solid/liquid/gas), latent heat, evaporation cooling, and Kelvin–Celsius scale.",
                    teachingLesson = "Step 1: Matter is made of tiny particles with spaces between them, continuous motion (kinetic energy), and mutual attraction.\nStep 2: Solids have max force & fixed shape; Gases have max kinetic energy & compressibility.\nStep 3: During melting or boiling, temperature stays constant because supplied heat becomes Latent Heat (hidden energy breaking intermolecular bonds).\nStep 4: Evaporation happens below boiling point at the surface; higher surface area, temperature, wind speed, and LOWER humidity speed it up.",
                    solvedExample = "Example: Why does water kept in an earthen pot (matka) become cool during summer?\nSolution:\nAn earthen pot has tiny microscopic pores. Water seeps through these pores to the outer surface and evaporates using latent heat of vaporization drawn from the water inside, lowering the water's temperature.",
                    keyPoints = listOf(
                        "Evaporation is a surface phenomenon that causes cooling because high-energy particles escape.",
                        "Latent heat of fusion/vaporization changes state without changing temperature."
                    ),
                    formulas = listOf(
                        "T(K) = t(°C) + 273.15  (≈ t + 273)"
                    ),
                    questions = listOf(
                        NcertQuestion(
                            id = "c9_s1_q1",
                            type = NcertQuestionType.INTEXT,
                            marks = 2,
                            referenceTag = "NCERT Intext Q3",
                            question = "Why does our palm feel cold when we put some acetone, petrol, or perfume on it?",
                            solution = "Particles of acetone or perfume absorb thermal energy from our palm and surrounding air to overcome intermolecular forces and evaporate rapidly, leaving a cooling sensation on the palm."
                        ),
                        NcertQuestion(
                            id = "c9_s1_q2",
                            type = NcertQuestionType.EXERCISE,
                            marks = 2,
                            referenceTag = "Ex Q1",
                            question = "Convert 293 K and 470 K into Celsius scale, and 25°C into Kelvin.",
                            solution = "• 293 K = 293 - 273 = 20°C\n• 470 K = 470 - 273 = 197°C\n• 25°C = 25 + 273 = 298 K."
                        )
                    )
                ),
                Class9Chapter(
                    id = "c9_s2",
                    number = 2,
                    title = "Is Matter Around Us Pure?",
                    summary = "Mixtures vs compounds, true solutions, colloids (Tyndall effect), suspensions, concentration %, and physical vs chemical changes.",
                    teachingLesson = "Step 1: Pure substances (Elements & Compounds) have a single kind of particle and fixed composition; Mixtures retain individual properties.\nStep 2: Particle size decides mixture type: True Solution (< 1 nm, transparent, no Tyndall effect), Colloid (1–1000 nm, looks uniform, scatters light = Tyndall effect), Suspension (> 1000 nm, settles down).\nStep 3: Mass % = (Solute / (Solute + Solvent)) × 100 — remember denominator is TOTAL SOLUTION mass, not just solvent!",
                    solvedExample = "Example: Classify brass, milk, muddy water, and baking soda into solution, colloid, suspension, or compound.\nSolution:\n• Brass = Solid Solution (Alloy)\n• Milk = Colloid (Emulsion, shows Tyndall effect)\n• Muddy water = Suspension\n• Baking soda (NaHCO₃) = Compound.",
                    keyPoints = listOf(
                        "Colloids look homogeneous to the naked eye but scatter a beam of light (Tyndall effect).",
                        "Compounds have fixed composition and properties different from constituent elements."
                    ),
                    formulas = listOf(
                        "Mass by mass % = (Mass of Solute / Mass of Solution) × 100"
                    ),
                    questions = listOf(
                        NcertQuestion(
                            id = "c9_s2_q1",
                            type = NcertQuestionType.INTEXT,
                            marks = 3,
                            referenceTag = "NCERT Intext Num",
                            question = "A solution contains 40 g of common salt in 320 g of water. Calculate the concentration in terms of mass by mass percentage.",
                            solution = "Mass of solute (salt) = 40 g\nMass of solvent (water) = 320 g\nMass of solution = 40 + 320 = 360 g\nMass % = (40 / 360) × 100 = 11.11%."
                        )
                    )
                ),
                Class9Chapter(
                    id = "c9_s3",
                    number = 3,
                    title = "Atoms and Molecules",
                    summary = "Law of Conservation of Mass, Law of Constant Proportions, Dalton's atomic theory, chemical formulae, and molecular/formula unit mass.",
                    teachingLesson = "Step 1: Lavoisier's Law of Conservation of Mass: Total Mass of Reactants = Total Mass of Products.\nStep 2: Proust's Law of Constant Proportions: A pure compound always contains the same elements combined in a fixed mass ratio.\nStep 3: Writing Formulae (Criss-Cross Method): Write symbols with ion charges/valencies, cross-multiply magnitudes, and simplify to lowest ratio (e.g., Ca²⁺ + O²⁻ → CaO, Al³⁺ + SO₄²⁻ → Al₂(SO₄)₃).",
                    solvedExample = "Example: In a reaction, 5.3 g of sodium carbonate reacted with 6 g of acetic acid to form 2.2 g CO₂, 0.9 g water, and sodium acetate. Find mass of sodium acetate.\nSolution:\nTotal reactants = 5.3 + 6 = 11.3 g.\nBy Conservation of Mass: 2.2 + 0.9 + m = 11.3 ⇒ m = 11.3 - 3.1 = 8.2 g.",
                    keyPoints = listOf(
                        "Matter is neither created nor destroyed in a chemical reaction.",
                        "Water always has H : O mass ratio = 1 : 8 regardless of source."
                    ),
                    formulas = listOf(
                        "Molecular Mass = Σ(Atomic mass × Number of atoms)"
                    ),
                    questions = listOf(
                        NcertQuestion(
                            id = "c9_s3_q1",
                            type = NcertQuestionType.EXERCISE,
                            marks = 3,
                            referenceTag = "Ex Q4",
                            question = "Write the chemical formulae of: (a) Magnesium chloride (b) Calcium oxide (c) Aluminium chloride.",
                            solution = "(a) Mg²⁺ and Cl⁻ ⇒ Criss-cross valencies ⇒ MgCl₂\n(b) Ca²⁺ and O²⁻ ⇒ Simplify 2:2 to 1:1 ⇒ CaO\n(c) Al³⁺ and Cl⁻ ⇒ Criss-cross ⇒ AlCl₃."
                        ),
                        NcertQuestion(
                            id = "c9_s3_q2",
                            type = NcertQuestionType.EXERCISE,
                            marks = 2,
                            referenceTag = "Ex Q6",
                            question = "Calculate the molecular mass of HNO₃ and CaCl₂. (H=1, N=14, O=16, Ca=40, Cl=35.5)",
                            solution = "• HNO₃ = 1 + 14 + (3 × 16) = 63 u\n• CaCl₂ = 40 + (2 × 35.5) = 111 u."
                        )
                    )
                ),
                Class9Chapter(
                    id = "c9_s4",
                    number = 4,
                    title = "Structure of the Atom",
                    summary = "Subatomic particles (e⁻, p⁺, n⁰), Thomson, Rutherford's gold foil & Bohr's 2n² shell model, valency, isotopes & isobars.",
                    teachingLesson = "Step 1: Thomson discovered electrons; Goldstein discovered canal rays (protons); Chadwick discovered neutrons.\nStep 2: Rutherford's Alpha-particle gold foil experiment proved atoms are mostly empty space with a tiny, dense, positively charged Nucleus.\nStep 3: Bohr's Energy Shells (K=1, L=2, M=3, N=4) fill by 2n² (2, 8, 18...), keeping ≤ 8 electrons in the outermost shell.\nStep 4: Valency = outer electrons (if ≤ 4) or (8 - outer electrons) (if > 4).",
                    solvedExample = "Example: Element Z = 17 (Chlorine). Write its configuration, valency, and two applications of isotopes.\nSolution:\n• Configuration: K=2, L=8, M=7.\n• Valency: 8 - 7 = 1 (needs 1 electron to complete octet).\n• Isotope uses: U-235 in nuclear reactors, Co-60 in cancer treatment, I-131 for goitre.",
                    keyPoints = listOf(
                        "Maximum electrons in nth shell = 2n² (K=2, L=8, M=18); outermost shell holds max 8.",
                        "Isotopes have same atomic number Z but different mass number A (e.g., Cl-35 & Cl-37)."
                    ),
                    formulas = listOf(
                        "Mass Number A = Protons (Z) + Neutrons (n)",
                        "Max electrons in shell = 2n²"
                    ),
                    questions = listOf(
                        NcertQuestion(
                            id = "c9_s4_q1",
                            type = NcertQuestionType.EXERCISE,
                            marks = 3,
                            referenceTag = "Ex Q11",
                            question = "The average atomic mass of a sample of element X is 16.2 u. What are the percentages of isotopes ₁₆⁸X and ₁₈⁸X in the sample?",
                            solution = "Let % of ¹⁶X = p%, then % of ¹⁸X = (100 - p)%.\n[16p + 18(100 - p)] / 100 = 16.2\n16p + 1800 - 18p = 1620\n-2p = -180 ⇒ p = 90%.\nThus, ¹⁶X = 90% and ¹⁸X = 10%."
                        )
                    )
                ),
                Class9Chapter(
                    id = "c9_s5",
                    number = 5,
                    title = "The Fundamental Unit of Life",
                    summary = "Cell theory, osmosis (hypotonic/isotonic/hypertonic), prokaryotic vs eukaryotic cells, mitochondria, plastids, ER, Golgi, lysosomes.",
                    teachingLesson = "Step 1: Robert Hooke coined 'cell' (1665); Schleiden, Schwann & Virchow gave Cell Theory ('all cells arise from pre-existing cells').\nStep 2: Osmosis moves water across a semi-permeable plasma membrane from higher to lower water concentration.\nStep 3: Know key organelles: Nucleus (control center + DNA), RER (protein synthesis via ribosomes), SER (lipid synthesis + detox), Golgi (packaging/lysosome formation), Mitochondria (ATP powerhouse), Plastids (chloroplasts in plants).",
                    solvedExample = "Example: Differentiate Prokaryotic and Eukaryotic cells on 3 key points.\nSolution:\n1. Size: Prokaryotes are small (1–10 µm); Eukaryotes are larger (5–100 µm).\n2. Nucleus: Prokaryotes have undefined nucleoid (no nuclear membrane); Eukaryotes have true membrane-bound nucleus.\n3. Organelles: Membrane-bound organelles absent in prokaryotes, present in eukaryotes.",
                    keyPoints = listOf(
                        "Mitochondria ('powerhouse of the cell') synthesize ATP and have their own DNA & ribosomes.",
                        "Lysosomes contain digestive enzymes and are called 'suicide bags' of the cell."
                    ),
                    formulas = listOf(
                        "ATP = Energy currency of the cell"
                    ),
                    questions = listOf(
                        NcertQuestion(
                            id = "c9_s5_q1",
                            type = NcertQuestionType.INTEXT,
                            marks = 3,
                            referenceTag = "NCERT Intext",
                            question = "What happens when an animal cell and a plant cell are placed in a hypotonic solution?",
                            solution = "Water enters both cells by endosmosis. The animal cell swells and may burst because it lacks a cell wall. The plant cell swells and becomes turgid, but the rigid cellulose cell wall exerts an equal wall pressure preventing it from bursting."
                        )
                    )
                ),
                Class9Chapter(
                    id = "c9_s6",
                    number = 6,
                    title = "Tissues",
                    summary = "Plant meristematic & permanent tissues (parenchyma, collenchyma, sclerenchyma, xylem, phloem) and animal tissues.",
                    teachingLesson = "Step 1: A Tissue is a group of similar cells performing a specific function. Plants need supportive/dead tissues because they are stationary; animals need living energy-using tissues for movement.\nStep 2: Plant Meristems divide actively (Apical = height, Lateral = girth, Intercalary = nodes).\nStep 3: Animal Tissues fall into 4 classes: Epithelial (protective covering), Connective (blood, bone, cartilage, tendon, ligament), Muscular (striated/smooth/cardiac), and Nervous (neurons).",
                    solvedExample = "Example: Distinguish between Tendon and Ligament, and between Xylem and Phloem.\nSolution:\n• Tendon connects muscle to bone (fibrous, limited flexibility); Ligament connects bone to bone (very elastic).\n• Xylem transports water & minerals upwards (mostly dead); Phloem transports food both up & down (mostly living).",
                    keyPoints = listOf(
                        "Apical meristem increases length; lateral meristem (cambium) increases girth.",
                        "Xylem conducts water/minerals unidirectionally; Phloem transports food bidirectionally."
                    ),
                    formulas = listOf(
                        "Neuron = Structural & functional unit of nervous tissue"
                    ),
                    questions = listOf(
                        NcertQuestion(
                            id = "c9_s6_q1",
                            type = NcertQuestionType.EXERCISE,
                            marks = 3,
                            referenceTag = "Ex Q4",
                            question = "Differentiate between parenchyma, collenchyma, and sclerenchyma on the basis of cell wall.",
                            solution = "• Parenchyma: Thin cellulose cell wall, living cells, loosely packed (storage/photosynthesis).\n• Collenchyma: Living cells with irregular thickening of cellulose/pectin at corners (flexibility).\n• Sclerenchyma: Dead cells with uniformly thick lignified walls and no intercellular spaces (mechanical strength)."
                        )
                    )
                ),
                Class9Chapter(
                    id = "c9_s7",
                    number = 7,
                    title = "Motion",
                    summary = "Distance vs displacement, uniform/non-uniform acceleration, graphical derivation of v=u+at, s=ut+½at², v²-u²=2as, uniform circular motion.",
                    teachingLesson = "Step 1: Distance is scalar (total path ≥ 0); Displacement is vector (shortest straight path, can be 0 even if distance > 0).\nStep 2: Always convert km/h to m/s by multiplying by 5/18 before using equations of motion!\nStep 3: Graphs: Slope of Distance–Time = Speed; Slope of Velocity–Time = Acceleration; Area under Velocity–Time = Displacement.\nStep 4: Uniform Circular Motion is ALWAYS accelerated because velocity direction changes continuously at every point.",
                    solvedExample = "Example: A train accelerates uniformly from 36 km/h to 72 km/h in 5 s. Find acceleration and distance covered.\nSolution:\nu = 36 × 5/18 = 10 m/s; v = 72 × 5/18 = 20 m/s; t = 5 s.\n• a = (v - u)/t = (20 - 10)/5 = 2 m/s².\n• s = ut + ½at² = 10(5) + ½(2)(25) = 50 + 25 = 75 m.",
                    keyPoints = listOf(
                        "Slope of distance-time graph gives speed; slope of velocity-time graph gives acceleration.",
                        "Area under velocity-time graph gives displacement."
                    ),
                    formulas = listOf(
                        "v = u + at",
                        "s = ut + ½at²",
                        "v² - u² = 2as   |   v_circ = 2πr / t"
                    ),
                    questions = listOf(
                        NcertQuestion(
                            id = "c9_s7_q1",
                            type = NcertQuestionType.INTEXT,
                            marks = 3,
                            referenceTag = "NCERT Ex 7.4",
                            question = "A bus starting from rest moves with a uniform acceleration of 0.1 m/s² for 2 minutes. Find (a) the speed acquired and (b) the distance travelled.",
                            solution = "u = 0, a = 0.1 m/s², t = 2 min = 120 s.\n(a) v = u + at = 0 + 0.1 × 120 = 12 m/s.\n(b) s = ut + ½at² = 0 + ½ × 0.1 × (120)² = 0.05 × 14400 = 720 m."
                        )
                    )
                ),
                Class9Chapter(
                    id = "c9_s8",
                    number = 8,
                    title = "Force and Laws of Motion",
                    summary = "Balanced/unbalanced forces, Newton's three laws of motion, inertia & mass, momentum p=mv, and recoil velocity.",
                    teachingLesson = "Step 1: First Law (Inertia): Objects resist any change in state of rest or uniform motion; greater mass = greater inertia.\nStep 2: Second Law: Force equals rate of change of momentum: F = m(v - u)/t = ma. Increasing impact time (e.g., fielder pulling hands back) lowers force!\nStep 3: Third Law: Every action has an equal and opposite reaction acting on TWO DIFFERENT bodies (so they never cancel each other).",
                    solvedExample = "Example: A bullet of mass 20 g is horizontally fired with velocity 150 m/s from a pistol of mass 2 kg. Find recoil velocity of the pistol.\nSolution:\nm₁ = 0.02 kg, v₁ = 150 m/s; m₂ = 2 kg, v₂ = ? (initial momentum = 0).\nBy Conservation of Momentum: m₁v₁ + m₂v₂ = 0\n0.02(150) + 2v₂ = 0 ⇒ 3 + 2v₂ = 0 ⇒ v₂ = -1.5 m/s (opposite direction).",
                    keyPoints = listOf(
                        "Inertia depends directly on mass of an object.",
                        "F = ma (1 Newton = 1 kg·m/s²).",
                        "Action and reaction act on two DIFFERENT bodies."
                    ),
                    formulas = listOf(
                        "p = mv   |   F = m(v - u)/t = ma",
                        "m₁u₁ + m₂u₂ = m₁v₁ + m₂v₂"
                    ),
                    questions = listOf(
                        NcertQuestion(
                            id = "c9_s8_q1",
                            type = NcertQuestionType.EXERCISE,
                            marks = 3,
                            referenceTag = "Ex Q11",
                            question = "A hockey ball of mass 200 g travelling at 10 m/s is struck by a hockey stick so as to return along its original path with velocity 5 m/s. Calculate the magnitude of change in momentum.",
                            solution = "m = 200 g = 0.2 kg, u = +10 m/s, v = -5 m/s (opposite direction).\nΔp = mv - mu = m(v - u) = 0.2 × (-5 - 10) = 0.2 × (-15) = -3 kg·m/s.\nMagnitude of change in momentum = 3 kg·m/s."
                        )
                    )
                ),
                Class9Chapter(
                    id = "c9_s9",
                    number = 9,
                    title = "Gravitation",
                    summary = "Universal Law of Gravitation, acceleration due to gravity g=9.8 m/s², mass vs weight (W_moon = 1/6 W_earth), thrust, pressure & buoyancy.",
                    teachingLesson = "Step 1: Every two masses attract each other with F = GMm/r². Doubling distance makes force 1/4th.\nStep 2: Acceleration due to gravity g = GM/R² ≈ 9.8 m/s² is independent of the falling object's mass!\nStep 3: Mass (kg) is constant everywhere; Weight W = mg (Newton) changes with g (Moon weight = 1/6 Earth weight).\nStep 4: Pressure = Thrust / Area — smaller contact area produces larger pressure; Archimedes' Principle explains why ships float.",
                    solvedExample = "Example: A wooden block of mass 5 kg has dimensions 40 cm × 20 cm × 10 cm. Find maximum and minimum pressure it exerts on a table (g = 10 m/s²).\nSolution:\nThrust = mg = 5 × 10 = 50 N.\n• Min Area = 0.20 × 0.10 = 0.02 m² ⇒ Max Pressure = 50 / 0.02 = 2500 Pa.\n• Max Area = 0.40 × 0.20 = 0.08 m² ⇒ Min Pressure = 50 / 0.08 = 625 Pa.",
                    keyPoints = listOf(
                        "Mass remains constant everywhere; Weight (W = mg) changes with g.",
                        "Archimedes' Principle: Upward buoyant force equals weight of fluid displaced."
                    ),
                    formulas = listOf(
                        "F = G·M·m / r²  (G = 6.67 × 10⁻¹¹ N·m²/kg²)",
                        "g = GM / R² ≈ 9.8 m/s²   |   W_moon = (1/6) W_earth"
                    ),
                    questions = listOf(
                        NcertQuestion(
                            id = "c9_s9_q1",
                            type = NcertQuestionType.EXERCISE,
                            marks = 3,
                            referenceTag = "Ex Q13",
                            question = "A ball is thrown vertically upwards with a velocity of 49 m/s. Calculate (i) maximum height and (ii) total time taken to return to earth's surface. (g = 9.8 m/s²)",
                            solution = "u = 49 m/s, v = 0 at max height, g = -9.8 m/s².\n(i) v² - u² = 2gs ⇒ 0 - 49² = 2(-9.8)h ⇒ h = 2401 / 19.6 = 122.5 m.\n(ii) Time to ascend t = (v - u)/g = -49 / -9.8 = 5 s.\nTotal time = 2 × 5 = 10 s."
                        )
                    )
                ),
                Class9Chapter(
                    id = "c9_s10",
                    number = 10,
                    title = "Work and Energy",
                    summary = "Scientific definition of work, positive/negative/zero work, Kinetic Energy, Potential Energy, Law of Conservation of Energy, Power & kWh.",
                    teachingLesson = "Step 1: Scientific work occurs ONLY when a force acts AND the object has displacement along the force direction (W = F·s·cosθ).\nStep 2: Work = 0 when displacement = 0 (pushing a wall) OR force ⊥ displacement (coolie walking horizontally with load on head).\nStep 3: Mechanical Energy = KE (½mv²) + PE (mgh) stays conserved during free fall.\nStep 4: Commercial unit of electricity is 1 kWh (1 'unit') = 3.6 × 10⁶ Joules.",
                    solvedExample = "Example: A boy of mass 50 kg runs up a staircase of 45 steps in 9 s. If height of each step is 15 cm, find his power (g = 10 m/s²).\nSolution:\nTotal height h = 45 × 0.15 = 6.75 m.\nWork done = mgh = 50 × 10 × 6.75 = 3375 J.\nPower P = W / t = 3375 / 9 = 375 W.",
                    keyPoints = listOf(
                        "Work done is zero when displacement is zero or force is perpendicular to displacement (e.g., centripetal force).",
                        "1 kWh = 1000 W × 3600 s = 3.6 × 10⁶ Joules."
                    ),
                    formulas = listOf(
                        "W = F·s·cosθ   |   KE = ½mv²   |   PE = mgh",
                        "Power P = W / t   |   1 kWh = 3.6 × 10⁶ J"
                    ),
                    questions = listOf(
                        NcertQuestion(
                            id = "c9_s10_q1",
                            type = NcertQuestionType.EXERCISE,
                            marks = 3,
                            referenceTag = "Ex Q14",
                            question = "An electric heater is rated 1500 W. How much energy does it use in 10 hours (in kWh and Joules)?",
                            solution = "Power P = 1500 W = 1.5 kW, Time t = 10 h.\nEnergy = P × t = 1.5 kW × 10 h = 15 kWh (15 units).\nIn Joules: 15 × 3.6 × 10⁶ J = 5.4 × 10⁷ J."
                        )
                    )
                ),
                Class9Chapter(
                    id = "c9_s11",
                    number = 11,
                    title = "Sound",
                    summary = "Production and propagation of longitudinal waves, compression/rarefaction, v = λν, reflection of sound, echo (≥17.2 m), reverberation & ultrasound.",
                    teachingLesson = "Step 1: Sound is a mechanical longitudinal wave produced by vibrating objects; it needs a medium (cannot travel in vacuum!).\nStep 2: Wave relations: Speed v = λν (wavelength × frequency), Frequency ν = 1/T. Loudness depends on Amplitude; Pitch depends on Frequency.\nStep 3: Our brain retains sound for 0.1 s (persistence of hearing), so a distinct echo needs distance ≥ (344 × 0.1)/2 = 17.2 m.\nStep 4: Ultrasound (> 20 kHz) is used in SONAR, echocardiography, and cleaning narrow parts.",
                    solvedExample = "Example: A sound wave has frequency 2 kHz and wavelength 35 cm. How long will it take to travel 1.5 km?\nSolution:\nν = 2000 Hz, λ = 0.35 m ⇒ Speed v = λν = 0.35 × 2000 = 700 m/s.\nTime t = Distance / Speed = 1500 / 700 ≈ 2.14 s.",
                    keyPoints = listOf(
                        "Human audible range is 20 Hz to 20,000 Hz (20 kHz).",
                        "Minimum distance for distinct echo in air at 22°C (v = 344 m/s) is 17.2 m."
                    ),
                    formulas = listOf(
                        "v = λ × ν   |   T = 1 / ν",
                        "Echo distance d = (v × t) / 2"
                    ),
                    questions = listOf(
                        NcertQuestion(
                            id = "c9_s11_q1",
                            type = NcertQuestionType.INTEXT,
                            marks = 3,
                            referenceTag = "NCERT Intext Num",
                            question = "A person clapped his hands near a cliff and heard the echo after 2 s. What is the distance of the cliff from the person if speed of sound v is 346 m/s?",
                            solution = "Total distance travelled by sound = 2d = v × t.\n2d = 346 × 2 = 692 m\n⇒ d = 692 / 2 = 346 m."
                        )
                    )
                ),
                Class9Chapter(
                    id = "c9_s12",
                    number = 12,
                    title = "Improvement in Food Resources",
                    summary = "Crop variety improvement, nutrient management (manure vs fertilizers), Kharif vs Rabi crops, irrigation, cropping patterns, and animal husbandry.",
                    teachingLesson = "Step 1: Three pillars of crop yield improvement: Crop Variety Improvement (hybridization/GM for high yield & biotic/abiotic resistance), Crop Production Management (nutrients, irrigation, cropping patterns), and Crop Protection Management.\nStep 2: Cropping Patterns: Mixed cropping (2 crops together for insurance), Inter-cropping (alternating rows like Soybean + Maize), Crop rotation (growing legumes like pea to restore Nitrogen).\nStep 3: Animal Husbandry covers Dairy cattle (Bos indicus/taurus), Poultry (layers vs broilers), Marine/Inland Fisheries (composite fish culture), and Apiculture (Italian bee Apis mellifera).",
                    solvedExample = "Example: Why is Composite Fish Culture practiced, and what problem does it face & how is it solved?\nSolution:\n5–6 compatible fish species with different feeding zones (Catla = surface, Rohu = middle, Mrigal = bottom) share one pond without competing for food, boosting yield. Many fish breed only during monsoon; this is solved by hormonal stimulation to produce pure fish seed year-round.",
                    keyPoints = listOf(
                        "Kharif (June–Oct): Paddy, Soybean, Maize. Rabi (Nov–Apr): Wheat, Gram, Mustard.",
                        "Mixed cropping minimizes risk; Intercropping & Crop rotation maximize yield and soil fertility."
                    ),
                    formulas = listOf(
                        "Macronutrients (6): N, P, K, Ca, Mg, S",
                        "Micronutrients (7): Fe, Mn, B, Zn, Cu, Mo, Cl"
                    ),
                    questions = listOf(
                        NcertQuestion(
                            id = "c9_s12_q1",
                            type = NcertQuestionType.EXERCISE,
                            marks = 3,
                            referenceTag = "Ex Q4",
                            question = "Compare the use of manure and fertilizers in maintaining soil fertility.",
                            solution = "• Manure: Organic matter prepared by decomposition; enriches soil with humus, improves water-holding capacity of sandy soil and drainage of clayey soil, slow acting and eco-friendly.\n• Fertilizers: Commercially produced plant nutrients (NPK); nutrient-specific and fast-acting for high yield, but excess use harms soil microbes and causes water pollution."
                        )
                    )
                )
            )
        )
    )
}
