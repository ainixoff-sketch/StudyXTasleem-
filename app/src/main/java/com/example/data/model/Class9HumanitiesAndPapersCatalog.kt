package com.example.data.model

object Class9HumanitiesAndPapersCatalog {

    val humanitiesSubjects: List<Class9Subject> = listOf(
        Class9Subject(
            id = "c9_sst",
            name = "Social Science",
            textbookTitle = "NCERT Class 9 History, Geography, Civics & Economics (2026–27)",
            accentHex = 0xFFFFB300,
            chapters = listOf(
                Class9Chapter(
                    id = "c9_sst_h1",
                    number = 1,
                    title = "History: The French Revolution",
                    summary = "Storming of the Bastille (14 July 1789), Three Estates society, Reign of Terror, Declaration of Rights of Man, and abolition of slavery.",
                    teachingLesson = "Step 1: Before 1789, France's Old Regime had 3 Estates — Clergy (1st), Nobility (2nd), and 90% peasants/workers/bourgeoisie (3rd Estate). Only the 3rd Estate paid Taille (direct tax) and Tithe (church tax).\nStep 2: Empty royal treasury + bad harvests (Subsistence Crisis) pushed Louis XVI to summon the Estates-General (5 May 1789). The 3rd Estate walked out, took the Tennis Court Oath, and stormed the Bastille on 14 July 1789.\nStep 3: 1791 Constitution created a Constitutional Monarchy; 1792–94 Jacobin Republic under Robespierre brought the Reign of Terror (guillotine), followed by the Directory and Napoleon (1804).",
                    solvedExample = "Example: Why is 14 July celebrated as Bastille Day in France, and what legacy did the French Revolution leave for the world?\nSolution:\nOn 14 July 1789, angry Parisian citizens demolished the Bastille fortress-prison — the hated symbol of the King's despotic power. Its global legacy includes ideals of Liberty, Equality, Fraternity, human rights, and ending feudalism across Europe and colonies.",
                    keyPoints = listOf(
                        "1st Estate (Clergy) & 2nd Estate (Nobility) paid no direct taxes; 3rd Estate paid Taille & Tithe.",
                        "1791 Constitution made France a Constitutional Monarchy; 1792 declared it a Republic."
                    ),
                    formulas = listOf(
                        "1789: Estates-General & Bastille  |  1793–94: Reign of Terror  |  1804: Napoleon"
                    ),
                    questions = listOf(
                        NcertQuestion(
                            id = "c9_sst_h1_q1",
                            type = NcertQuestionType.EXERCISE,
                            marks = 5,
                            referenceTag = "NCERT History Q1",
                            question = "Describe the circumstances leading to the outbreak of revolutionary protest in France in 1789.",
                            solution = "1. Social Inequality: French society was divided into Three Estates; only the 3rd Estate paid taxes.\n2. Economic Crisis: Empty treasury due to costly wars (American Independence) and extravagant court at Versailles.\n3. Subsistence Crisis: Bad harvests tripled bread prices while wages stagnated.\n4. Role of Philosophers: Locke, Rousseau, and Montesquieu spread ideas of equality and separation of powers.\n5. Immediate Trigger: Voting dispute in Estates-General (5 May 1789) led to Tennis Court Oath and storming of the Bastille on 14 July 1789."
                        ),
                        NcertQuestion(
                            id = "c9_sst_h1_q2",
                            type = NcertQuestionType.EXERCISE,
                            marks = 3,
                            referenceTag = "NCERT History Q3",
                            question = "What was the role of women in the French Revolution and what rights did they gain?",
                            solution = "Women formed political clubs like the Society of Revolutionary and Republican Women, demanding equal political rights. The revolutionary government made schooling compulsory for girls, allowed marriage by free will, legalized divorce, and let women train for jobs and run small businesses (voting rights came later in 1946)."
                        )
                    )
                ),
                Class9Chapter(
                    id = "c9_sst_h2",
                    number = 2,
                    title = "History: Socialism in Europe & Nazism",
                    summary = "1917 Russian Revolution (February & October), Lenin's April Theses, Stalin's collectivisation, and rise of Hitler in Weimar Germany.",
                    teachingLesson = "Step 1: Three political ideologies emerged in 19th-century Europe: Liberals (tolerant, elected parliament, property voting), Radicals (universal adult/women suffrage), and Conservatives (slow change respecting past).\nStep 2: In Russia (1917), February Revolution overthrew Tsar Nicholas II; Lenin returned with 'April Theses' (End WWI, Land to peasants, Nationalize banks) leading to the October Bolshevik Revolution.\nStep 3: In Germany, the Treaty of Versailles (1919) & 1929 Great Depression crippled the Weimar Republic, helping Hitler's Nazi Party pass the Enabling Act (1933) and establish a racist police state.",
                    solvedExample = "Example: Explain Stalin's Collectivisation Programme (1929).\nSolution:\nFacing severe grain shortages in 1927–28, Stalin blamed rich peasants ('kulaks') for hoarding grain. From 1929, all peasants were forced to cultivate in state-controlled collective farms (Kolkhoz) sharing equipment and profits, while resisting farmers were deported or punished.",
                    keyPoints = listOf(
                        "Lenin's April Theses demanded ending the war, transferring land to peasants, and nationalizing banks.",
                        "Treaty of Versailles (1919) imposed heavy war reparations and territorial losses on Germany."
                    ),
                    formulas = listOf(
                        "1917: Russian Revolution  |  1933: Hitler Chancellor & Enabling Act"
                    ),
                    questions = listOf(
                        NcertQuestion(
                            id = "c9_sst_h2_q1",
                            type = NcertQuestionType.EXERCISE,
                            marks = 3,
                            referenceTag = "NCERT History Ch 2",
                            question = "What were the social, economic, and political conditions in Russia before 1905?",
                            solution = "• Political: Autocratic rule of Tsar Nicholas II without parliamentary accountability.\n• Social: 85% population were peasants; nobles and church owned vast estates; workers faced 12–15 hour shifts.\n• Economic: Rapid industrialization in St. Petersburg/Moscow caused overcrowding, low wages, and strikes culminating in Bloody Sunday (1905)."
                        ),
                        NcertQuestion(
                            id = "c9_sst_h2_q2",
                            type = NcertQuestionType.EXERCISE,
                            marks = 5,
                            referenceTag = "NCERT History Ch 3",
                            question = "Explain why the Weimar Republic was fragile and how Hitler rose to dictatorship.",
                            solution = "The Weimar Republic was blamed for signing the humiliating Treaty of Versailles, suffered hyperinflation (1923) and the Great Depression (1929), and had Proportional Representation + Article 48 causing frequent coalition collapses. Hitler promised employment, restored pride, used effective propaganda, became Chancellor (Jan 1933), and passed the Enabling Act (March 1933) sidelining Parliament."
                        )
                    )
                ),
                Class9Chapter(
                    id = "c9_sst_g1",
                    number = 3,
                    title = "Geography: India – Size, Location, Physical Features & Drainage",
                    summary = "82°30'E Standard Meridian, 6 physiographic divisions (Himalayas, Northern Plains, Peninsular Plateau), and Himalayan vs Peninsular rivers.",
                    teachingLesson = "Step 1: India lies entirely in the Northern & Eastern Hemispheres (8°4'N–37°6'N, 68°7'E–97°25'E). Tropic of Cancer (23°30'N) divides India almost equally.\nStep 2: Six Physiographic Divisions: (1) Himalayas (Himadri, Himachal, Shiwalik), (2) Northern Plains (alluvial Bhabar–Terai–Bhangar–Khadar), (3) Peninsular Plateau (Central Highlands & Deccan), (4) Indian Desert, (5) Coastal Plains, (6) Islands (Lakshadweep coral & Andaman-Nicobar volcanic/elevated).\nStep 3: Drainage Systems: Perennial snow-fed Himalayan rivers (Indus, Ganga, Brahmaputra) vs seasonal rain-fed Peninsular rivers.",
                    solvedExample = "Example: Distinguish between Bhangar and Khadar alluvial soils.\nSolution:\n• Bhangar: Older alluvium lying above flood plains; terrace-like with calcareous 'kankar' nodules, less fertile.\n• Khadar: Newer, younger flood-plain deposits renewed almost every year; fine-grained and extremely fertile for intensive farming.",
                    keyPoints = listOf(
                        "India's mainland extends between 8°4'N–37°6'N and 68°7'E–97°25'E; Tropic of Cancer (23°30'N) passes through 8 states.",
                        "Standard Meridian 82°30'E passes through Mirzapur (UP) giving IST (UTC +5:30)."
                    ),
                    formulas = listOf(
                        "Area: 3.28 million sq km (7th largest)  |  Coastline: 7,516.6 km"
                    ),
                    questions = listOf(
                        NcertQuestion(
                            id = "c9_sst_g1_q1",
                            type = NcertQuestionType.EXERCISE,
                            marks = 3,
                            referenceTag = "NCERT Geo Ch 1",
                            question = "Why is 82°30'E selected as the Standard Meridian of India?",
                            solution = "There is a longitudinal extent of nearly 30° from Gujarat (68°7'E) to Arunachal Pradesh (97°25'E), creating a 2-hour local time lag. To ensure uniform time across the country, the central meridian 82°30'E (divisible by 7°30') passing through Mirzapur is adopted as Indian Standard Time."
                        ),
                        NcertQuestion(
                            id = "c9_sst_g1_q2",
                            type = NcertQuestionType.EXERCISE,
                            marks = 3,
                            referenceTag = "NCERT Geo Ch 3",
                            question = "Discuss the significant differences between Himalayan and Peninsular rivers.",
                            solution = "• Himalayan Rivers (Indus, Ganga, Brahmaputra): Perennial (fed by rain + snowmelt), long courses, deep gorges, intense erosion, form meanders and large deltas.\n• Peninsular Rivers (Narmada, Tapi, Godavari, Krishna): Seasonal (rain-fed), shorter and shallower courses, mostly flow eastwards (except Narmada & Tapi flowing into Arabian Sea through rift valleys)."
                        )
                    )
                ),
                Class9Chapter(
                    id = "c9_sst_c1",
                    number = 4,
                    title = "Civics: Democracy, Constitution & Institutions",
                    summary = "Features of democracy, making of the Indian Constitution, Electoral Politics, Parliament/Executive/Judiciary, and Fundamental Rights.",
                    teachingLesson = "Step 1: Democracy requires: (a) major decisions by elected leaders, (b) free & fair elections offering real choice, (c) One Person–One Vote–One Value, and (d) Rule of Law respecting citizen rights.\nStep 2: India's Constituent Assembly (chaired by Dr. Rajendra Prasad; Drafting Committee led by Dr. B.R. Ambedkar) adopted the Constitution on 26 Nov 1949 (enforced 26 Jan 1950).\nStep 3: Three Organs of Government: Legislature (Parliament makes laws), Executive (PM/Cabinet + Civil Servants implement), and Independent Judiciary (Supreme Court & High Courts).",
                    solvedExample = "Example: Why is the Indian Judiciary called independent, and why is Article 32 called the 'Heart and Soul' of the Constitution?\nSolution:\nJudges are appointed without day-to-day political interference, enjoy fixed tenure, and cannot be removed easily except by impeachment. Under Article 32 (Right to Constitutional Remedies), any citizen can directly move the Supreme Court if any Fundamental Right is violated.",
                    keyPoints = listOf(
                        "In a democracy, rulers elected by people make major decisions through free, fair, universal adult franchise.",
                        "Lok Sabha has greater power over Money Bills and Council of Ministers; Supreme Court protects Fundamental Rights."
                    ),
                    formulas = listOf(
                        "6 Fundamental Rights  |  Article 32: Right to Constitutional Remedies"
                    ),
                    questions = listOf(
                        NcertQuestion(
                            id = "c9_sst_c1_q1",
                            type = NcertQuestionType.EXERCISE,
                            marks = 3,
                            referenceTag = "NCERT Civics Ch 1",
                            question = "Why is democracy considered the best form of government? Give three arguments.",
                            solution = "1. Accountable Government: Rulers must answer to citizens and face periodic elections.\n2. Better Decision-Making: Consultation and debate reduce rash, irresponsible decisions.\n3. Enhances Dignity & Peaceful Conflict Resolution: All citizens enjoy political equality regardless of caste, wealth, or gender, and mistakes can be corrected peacefully."
                        ),
                        NcertQuestion(
                            id = "c9_sst_c1_q2",
                            type = NcertQuestionType.COMPETENCY,
                            marks = 3,
                            referenceTag = "NCERT Civics Ch 4",
                            question = "Distinguish between Political Executive and Permanent Executive in India.",
                            solution = "• Political Executive: Elected by people for a specific term (PM and Ministers); takes major policy decisions and is accountable to Parliament.\n• Permanent Executive: Appointed on long-term merit basis (IAS/Civil Servants); provides expert continuity and implements ministers' policies regardless of party changes."
                        )
                    )
                ),
                Class9Chapter(
                    id = "c9_sst_e1",
                    number = 5,
                    title = "Economics: Palampur, People as Resource, Poverty & Food Security",
                    summary = "Four factors of production, human capital formation, disguised vs seasonal unemployment, poverty line, MGNREGA, and PDS buffer stock.",
                    teachingLesson = "Step 1: Production needs 4 factors: Land (natural resources), Labour (physical/mental work), Physical Capital (Fixed tools/machines + Working raw material/money), and Human Capital (knowledge & enterprise).\nStep 2: Investing in Education, Skill Training & Healthcare converts a large population from a liability into an Asset ('Human Capital').\nStep 3: Poverty is multi-dimensional (lack of income, shelter, healthcare, clean water, job security). Food Security ensures food Availability, Accessibility, and Affordability via FCI Buffer Stock + Ration Shops (PDS).",
                    solvedExample = "Example: How can educated unemployment in India be reduced?\nSolution:\n1. Introduce vocational and skill-based education from Class 9 onward.\n2. Promote small-scale manufacturing, agritech, and non-farm rural enterprises.\n3. Encourage entrepreneurship through easy credit so youth become job creators rather than only job seekers.",
                    keyPoints = listOf(
                        "4 Factors of Production: Land, Labour, Physical Capital (fixed & working), and Human Capital.",
                        "Education, training, and healthcare turn population into productive Human Capital."
                    ),
                    formulas = listOf(
                        "Food Security = Availability + Accessibility + Affordability"
                    ),
                    questions = listOf(
                        NcertQuestion(
                            id = "c9_sst_e1_q1",
                            type = NcertQuestionType.EXERCISE,
                            marks = 3,
                            referenceTag = "NCERT Eco Ch 2",
                            question = "What is the difference between disguised unemployment and seasonal unemployment?",
                            solution = "• Disguised Unemployment: More people are engaged in work than actually required (e.g., 8 family members working on a small farm needing only 5); removing extra workers does not lower output.\n• Seasonal Unemployment: People do not find jobs during certain months of the year, common in agriculture between sowing and harvesting seasons."
                        ),
                        NcertQuestion(
                            id = "c9_sst_e1_q2",
                            type = NcertQuestionType.EXERCISE,
                            marks = 3,
                            referenceTag = "NCERT Eco Ch 4",
                            question = "What are Buffer Stock and Minimum Support Price (MSP) in India's Food Security system?",
                            solution = "Buffer Stock is the stock of foodgrains (wheat and rice) procured by the government through the Food Corporation of India (FCI) from surplus-producing states. Farmers are paid a pre-announced Minimum Support Price (MSP) before sowing to incentivize production, and grains are distributed via Ration Shops (PDS) at Issue Price to needy families."
                        )
                    )
                )
            )
        ),
        Class9Subject(
            id = "c9_eng",
            name = "English",
            textbookTitle = "NCERT Class 9 Beehive & Moments + Grammar (2026–27)",
            accentHex = 0xFF9D4EDD,
            chapters = listOf(
                Class9Chapter(
                    id = "c9_eng_1",
                    number = 1,
                    title = "Beehive Prose & Poetry (Selected Classics)",
                    summary = "The Fun They Had, The Sound of Music, A Truly Beautiful Mind, The Road Not Taken, Wind, and Reach for the Top.",
                    teachingLesson = "Step 1: Literature reading strategy — identify Central Theme, Character Traits, and Key Turning Point in each Beehive prose chapter.\nStep 2: In 'The Sound of Music', both Evelyn Glennie (profoundly deaf) and Ustad Bismillah Khan (Shehnai maestro) prove passion conquers physical/social barriers.\nStep 3: For Poetry ('The Road Not Taken', 'Wind', 'Rain on the Roof', 'No Men Are Foreign'), always quote the poetic device (Metaphor, Anaphora, Personification, Alliteration) along with its symbolic meaning in 3–5 mark answers!",
                    solvedExample = "Example: Explain the central idea of Robert Frost's 'The Road Not Taken'.\nSolution:\nStanding before two diverging roads in a yellow wood, the poet chooses the 'less travelled' path. The roads symbolize life's crucial career/moral choices — once chosen, one decision leads to another and shapes our destiny, teaching us to choose thoughtfully and boldly.",
                    keyPoints = listOf(
                        "The Fun They Had contrasts Margie's mechanical robotic schooling (2157) with traditional human classrooms.",
                        "The Road Not Taken highlights how life choices shape one's future irrevocably."
                    ),
                    formulas = listOf(
                        "Poetic Devices: Metaphor, Anaphora, Symbolism, Alliteration"
                    ),
                    questions = listOf(
                        NcertQuestion(
                            id = "c9_eng_1_q1",
                            type = NcertQuestionType.EXERCISE,
                            marks = 3,
                            referenceTag = "Beehive Ch 1",
                            question = "Why did Margie hate school in 'The Fun They Had', and why did she think the old kind of school must have been fun?",
                            solution = "Margie hated her mechanical teacher because it gave her test after test in Geography where her scores worsened until the County Inspector slowed down its geography sector. She felt the old schools must have been fun because all neighborhood kids came together, laughed in the schoolyard, learned the same lessons, and could help one another with homework."
                        ),
                        NcertQuestion(
                            id = "c9_eng_1_q2",
                            type = NcertQuestionType.EXERCISE,
                            marks = 3,
                            referenceTag = "Beehive Poem 2",
                            question = "What message does Subramania Bharati convey through the poem 'Wind'?",
                            solution = "The wind symbolizes life's adversities and challenges. It crushes weak fires and crumbling houses, but makes strong fires roar and flourish. Thus, we must build strong bodies, firm hearts, and resilient character so challenges become our friends."
                        )
                    )
                ),
                Class9Chapter(
                    id = "c9_eng_2",
                    number = 2,
                    title = "Moments Reader & 2026–27 Grammar/Writing",
                    summary = "The Lost Child, The Happy Prince, The Last Leaf, plus Tenses, Modals, Reported Speech & Descriptive Paragraph/Diary Entry.",
                    teachingLesson = "Step 1: 'Moments' supplementary stories teach empathy, sacrifice, and human values ('The Happy Prince', 'The Last Leaf', 'A House Is Not a Home').\nStep 2: Grammar Mastery (10 Marks): Check Subject–Verb Agreement (Neither/Nor takes nearer subject; Each/Everyone takes singular verb), Modals (must = obligation, might = weak possibility), and Reported Speech backshift (is → was, can → could, yesterday → the previous day).\nStep 3: Writing Skills (10 Marks): Keep Diary Entries personal in 1st person past tense with Date, Day, Time & Signature; keep Descriptive Paragraphs vivid with sensory details.",
                    solvedExample = "Example: Edit the error in each line: 'One of my friend (a) have won (b) a scholarship last week.'\nSolution:\n(a) 'friend' → 'friends' (after 'One of + plural noun')\n(b) 'have won' → 'won' ('last week' needs simple past tense, and subject 'One' is singular).",
                    keyPoints = listOf(
                        "In 'The Happy Prince', the statue and the little swallow sacrifice everything out of selfless compassion for the poor.",
                        "Reported Speech converts present tense to past tense when the reporting verb is in the past."
                    ),
                    formulas = listOf(
                        "Diary Format: Date, Day, Time -> Salutation -> Content (1st Person) -> Name"
                    ),
                    questions = listOf(
                        NcertQuestion(
                            id = "c9_eng_2_q1",
                            type = NcertQuestionType.EXERCISE,
                            marks = 3,
                            referenceTag = "Moments Ch 7",
                            question = "How did Behrman save Johnsy's life in 'The Last Leaf'?",
                            solution = "Johnsy believed she would die when the last ivy leaf fell. Despite stormy freezing rain at night, sixty-year-old painter Behrman climbed a ladder and painted a realistic green-and-yellow ivy leaf on the brick wall. Seeing the leaf endure the storm restored Johnsy's will to live, though Behrman caught pneumonia and died creating his masterpiece."
                        ),
                        NcertQuestion(
                            id = "c9_eng_2_q2",
                            type = NcertQuestionType.COMPETENCY,
                            marks = 2,
                            referenceTag = "2026–27 Grammar",
                            question = "Convert into Reported Speech: Riya said to Aarav, \"Have you solved the NCERT sample paper?\"",
                            solution = "Riya asked Aarav if/whether he had solved the NCERT sample paper."
                        )
                    )
                )
            )
        ),
        Class9Subject(
            id = "c9_hin",
            name = "Hindi",
            textbookTitle = "NCERT Class 9 Kshitij, Kritika & Vyakaran (2026–27)",
            accentHex = 0xFFFF5252,
            chapters = listOf(
                Class9Chapter(
                    id = "c9_hin_1",
                    number = 1,
                    title = "क्षितिज गद्य एवं काव्य (Kshitij Part-1)",
                    summary = "दो बैलों की कथा, ल्हासा की ओर, प्रेमचंद के फटे जूते, कबीर की साखियाँ एवं सबद, वाख, सवैये, कैदी और कोकिला।",
                    teachingLesson = "चरण 1 (गद्य खंड): पाठ के मूल उद्देश्य और सामाजिक व्यंग्य को समझें — 'दो बैलों की कथा' (आज़ादी का संघर्ष), 'ल्हासा की ओर' (तिब्बत यात्रा-वृत्तांत), 'प्रेमचंद के फटे जूते' (दिखावे की संस्कृति पर व्यंग्य)।\nचरण 2 (काव्य खंड): भावार्थ लिखते समय कवि का नाम, काव्य-सौंदर्य (भाषा — सधुक्कड़ी/ब्रज/खड़ी बोली) और अलंकार अवश्य लिखें।\nचरण 3: 3-अंक के प्रश्नों में पाठ की मुख्य घटना का स्पष्ट संदर्भ देकर निष्कर्ष लिखें।",
                    solvedExample = "उदाहरण: 'प्रेमचंद के फटे जूते' पाठ में हरिशंकर परसाई ने दिखावे की प्रवृत्ति पर क्या व्यंग्य किया है?\nउत्तर:\nलेखक बताते हैं कि आज समाज में लोग फ़ोटो खिंचवाने या सम्मान पाने के लिए उधार के कोट-जूते पहनकर कृत्रिम दिखावा करते हैं, जबकि भीतर से खोखले हैं। इसके विपरीत प्रेमचंद सहज और ईमानदार थे — उन्होंने फटे जूते में भी अपनी वास्तविकता नहीं छिपाई और समाज की बुराइयों को ठोकर मारकर जूता घिसा लिया।",
                    keyPoints = listOf(
                        "प्रेमचंद की कहानी 'दो बैलों की कथा' (हीरा-मोती) आज़ादी, मित्रता और अन्याय के विरुद्ध संघर्ष का प्रतीक है।",
                        "कबीर की साखियाँ बाह्याडंबरों का विरोध और सच्चे ज्ञान व प्रेम का संदेश देती हैं।"
                    ),
                    formulas = listOf(
                        "अलंकार: अनुप्रास, यमक, श्लेष, उपमा, रूपक, उत्प्रेक्षा, मानवीकरण"
                    ),
                    questions = listOf(
                        NcertQuestion(
                            id = "c9_hin_1_q1",
                            type = NcertQuestionType.EXERCISE,
                            marks = 3,
                            referenceTag = "क्षितिज पाठ 1 प्रश्न 3",
                            question = "दो बैलों की कथा के आधार पर बताइए कि हीरा और मोती ने शोषण के विरुद्ध क्या-क्या कदम उठाए और इससे क्या संदेश मिलता है?",
                            solution = "हीरा और मोती ने गया के घर भूखे-प्यासे रहने और अपमान सहने पर रस्सियाँ तोड़कर विद्रोह किया, साँड़ का मिलकर मुकाबला किया तथा काँजीहौस की दीवार तोड़कर अन्य पशुओं को आज़ाद कराया। इससे संदेश मिलता है कि स्वतंत्रता सहज नहीं मिलती; उसके लिए संगठित होकर बार-बार संघर्ष करना पड़ता है।"
                        ),
                        NcertQuestion(
                            id = "c9_hin_1_q2",
                            type = NcertQuestionType.EXERCISE,
                            marks = 3,
                            referenceTag = "काव्य खंड - कबीर",
                            question = "कबीर ने ईश्वर प्राप्ति के लिए किन प्रचलित विश्वासों का खंडन किया है?",
                            solution = "कबीर ने मंदिर-मस्जिद जाकर कर्मकांड करने, तीर्थयात्रा, योग-वैराग्य और बाहरी आडंबरों का खंडन किया है। उनके अनुसार ईश्वर हर प्राणी की साँसों में (अंतर्मन में) निवास करते हैं और सच्ची भक्ति व प्रेम से ही मिलते हैं।"
                        )
                    )
                ),
                Class9Chapter(
                    id = "c9_hin_2",
                    number = 2,
                    title = "कृतिका एवं हिंदी व्याकरण (2026–27)",
                    summary = "इस जल प्रलय में, मेरे संग की औरतें, रीढ़ की हड्डी तथा उपसर्ग-प्रत्यय, समास, वाक्य-भेद, अलंकार और पत्र/अनुच्छेद लेखन।",
                    teachingLesson = "चरण 1 (कृतिका): तीनों पाठ मानव-मूल्यों पर आधारित हैं — बाढ़ की विभीषिका ('इस जल प्रलय में'), महिलाओं की स्वतंत्र सोच ('मेरे संग की औरतें') और दहेज-विरोधी चेतना ('रीढ़ की हड्डी')।\nचरण 2 (व्याकरण 16 अंक): उपसर्ग शब्द के आगे व प्रत्यय पीछे लगते हैं; समास में विग्रह देखकर भेद पहचानें; अर्थ के आधार पर वाक्य के 8 भेद (विधान, निषेध, प्रश्न, विस्मय, आज्ञा, इच्छा, संदेह, संकेत) याद रखें।\nचरण 3 (लेखन): अनुच्छेद 120 शब्दों में और औपचारिक/अनौपचारिक पत्र सही प्रारूप (सेवा में, विषय, महोदय, भवदीय) में लिखें।",
                    solvedExample = "उदाहरण: निम्नलिखित वाक्यों को निर्देशानुसार बदलिए:\n(क) 'परिश्रमी व्यक्ति अवश्य सफल होता है।' (संदेहवाचक में)\n(ख) 'शायद आज वर्षा हो।' (इच्छावाचक में)\nउत्तर:\n(क) शायद परिश्रमी व्यक्ति सफल हो जाए।\n(ख) ईश्वर करे आज वर्षा हो!",
                    keyPoints = listOf(
                        "'रीढ़ की हड्डी' एकांकी दहेज प्रथा और स्त्री-शिक्षा के प्रति संकीर्ण मानसिकता पर प्रहार करती है।",
                        "समास के मुख्य भेद: अव्ययीभाव, तत्पुरुष, कर्मधारय, द्विगु, द्वंद्व और बहुव्रीहि।"
                    ),
                    formulas = listOf(
                        "उपसर्ग: शब्द के आरंभ में  |  प्रत्यय: शब्द के अंत में"
                    ),
                    questions = listOf(
                        NcertQuestion(
                            id = "c9_hin_2_q1",
                            type = NcertQuestionType.EXERCISE,
                            marks = 3,
                            referenceTag = "कृतिका - रीढ़ की हड्डी",
                            question = "'रीढ़ की हड्डी' एकांकी का मुख्य उद्देश्य क्या है? उमा के चरित्र की विशेषताएँ लिखिए।",
                            solution = "इस एकांकी का उद्देश्य समाज में व्याप्त दहेज प्रथा, लड़का-लड़की में भेदभाव और स्त्रियों को कम आँकने की रूढ़िवादी सोच को उजागर करना है। उमा एक शिक्षित, स्वाभिमानी, निडर और स्पष्टवादी युवती है जो गोपालप्रसाद व शंकर के लालच और पाखंड का साहसपूर्वक विरोध करती है।"
                        ),
                        NcertQuestion(
                            id = "c9_hin_2_q2",
                            type = NcertQuestionType.COMPETENCY,
                            marks = 2,
                            referenceTag = "2026–27 व्याकरण",
                            question = "निम्नलिखित के समास-विग्रह और समास का नाम लिखिए: (क) पंचवटी (ख) माता-पिता",
                            solution = "(क) पंचवटी = पाँच वटों का समूह — द्विगु समास।\n(ख) माता-पिता = माता और पिता — द्वंद्व समास।"
                        )
                    )
                )
            )
        )
    )

    val allSubjects: List<Class9Subject> = Class9NcertCatalog.stemSubjects + humanitiesSubjects

    val unitWeightages: List<UnitWeightage> = listOf(
        // Mathematics (80 Theory + 20 Internal)
        UnitWeightage("c9_math", "Mathematics", "Unit I: Number Systems", "Ch 1: Number Systems", 10),
        UnitWeightage("c9_math", "Mathematics", "Unit II: Algebra", "Ch 2 Polynomials, Ch 4 Linear Equations", 20),
        UnitWeightage("c9_math", "Mathematics", "Unit III: Coordinate Geometry", "Ch 3 Coordinate Geometry", 4),
        UnitWeightage("c9_math", "Mathematics", "Unit IV: Geometry", "Ch 5 Euclid, Ch 6 Lines & Angles, Ch 7 Triangles, Ch 8 Quadrilaterals, Ch 9 Circles", 27),
        UnitWeightage("c9_math", "Mathematics", "Unit V: Mensuration", "Ch 10 Heron's Formula, Ch 11 Surface Areas & Volumes", 13),
        UnitWeightage("c9_math", "Mathematics", "Unit VI: Statistics", "Ch 12 Statistics (Bar Graphs, Histograms, Freq. Polygons)", 6),

        // Science (80 Theory + 20 Internal)
        UnitWeightage("c9_sci", "Science", "Unit I: Matter – Its Nature & Behaviour", "Ch 1 Matter, Ch 2 Pure Matter, Ch 3 Atoms & Molecules, Ch 4 Atomic Structure", 25),
        UnitWeightage("c9_sci", "Science", "Unit II: Organisation in the Living World", "Ch 5 Fundamental Unit of Life, Ch 6 Tissues", 22),
        UnitWeightage("c9_sci", "Science", "Unit III: Motion, Force and Work", "Ch 7 Motion, Ch 8 Laws of Motion, Ch 9 Gravitation, Ch 10 Work & Energy, Ch 11 Sound", 27),
        UnitWeightage("c9_sci", "Science", "Unit IV: Food Production", "Ch 12 Improvement in Food Resources", 6),

        // Social Science (80 Theory + 20 Internal)
        UnitWeightage("c9_sst", "Social Science", "Unit I: India & Contemporary World – I (History)", "French Revolution, Socialism/Russia, Nazism, Forest & Pastoralists", 20),
        UnitWeightage("c9_sst", "Social Science", "Unit II: Contemporary India – I (Geography)", "India Size & Location, Physical Features, Drainage, Climate, Vegetation, Population", 20),
        UnitWeightage("c9_sst", "Social Science", "Unit III: Democratic Politics – I (Civics)", "Democracy, Constitutional Design, Electoral Politics, Institutions, Rights", 20),
        UnitWeightage("c9_sst", "Social Science", "Unit IV: Economics", "Palampur, People as Resource, Poverty, Food Security", 20),

        // English & Hindi
        UnitWeightage("c9_eng", "English", "Reading, Writing & Grammar + Literature", "Unseen Passages (20M), Grammar & Writing (20M), Beehive & Moments (40M)", 80),
        UnitWeightage("c9_hin", "Hindi", "अपठित बोध, व्याकरण, पाठ्यपुस्तक एवं लेखन", "अपठित गद्यांश/काव्यांश (14M), व्याकरण (16M), क्षितिज/कृतिका (30M), लेखन (20M)", 80)
    )

    val samplePapers: List<Class9SamplePaper> = listOf(
        Class9SamplePaper(
            id = "sp_math_2026_1",
            subjectId = "c9_math",
            subjectName = "Mathematics",
            title = "Class 9 Mathematics Sample Paper — 2026–27 (Set 1)",
            setLabel = "CBSE/NCERT 2026–27",
            accentHex = 0xFF00E5FF,
            instructions = listOf(
                "Max Marks: 80 | Time: 3 Hours | 50% Competency-Based Pattern.",
                "Sec A: MCQs & Assertion-Reason (1M) | Sec B: Very Short (2M) | Sec C: Short (3M) | Sec D: Long (5M) | Sec E: Case-Based (4M)."
            ),
            questions = listOf(
                SamplePaperQuestion(
                    id = "spm1_q1",
                    qNumber = "Q1",
                    sectionLabel = "Section A (MCQ)",
                    marks = 1,
                    question = "Which of the following is an irrational number?",
                    options = listOf("√(4/9)", "√12 / √3", "√7", "√81"),
                    correctOptionIndex = 2,
                    solution = "√(4/9) = 2/3, √12/√3 = √4 = 2, √81 = 9 are rational. √7 has non-terminating non-recurring decimal, so √7 is irrational."
                ),
                SamplePaperQuestion(
                    id = "spm1_q2",
                    qNumber = "Q2",
                    sectionLabel = "Section A (MCQ)",
                    marks = 1,
                    question = "The degree of the polynomial 4x⁴ + 0x⁵ - 3x² + 7 is:",
                    options = listOf("5", "4", "2", "0"),
                    correctOptionIndex = 1,
                    solution = "Since the coefficient of x⁵ is 0, the highest power with a non-zero coefficient is 4."
                ),
                SamplePaperQuestion(
                    id = "spm1_q3",
                    qNumber = "Q3",
                    sectionLabel = "Section A (MCQ)",
                    marks = 1,
                    question = "In a triangle, if the angles are in the ratio 2 : 3 : 4, the largest angle is:",
                    options = listOf("40°", "60°", "80°", "90°"),
                    correctOptionIndex = 2,
                    solution = "2x + 3x + 4x = 180° ⇒ 9x = 180° ⇒ x = 20°. Largest angle = 4 × 20° = 80°."
                ),
                SamplePaperQuestion(
                    id = "spm1_q4",
                    qNumber = "Q4",
                    sectionLabel = "Section A (Assertion-Reason)",
                    marks = 1,
                    question = "Assertion (A): Point (0, -7) lies on the negative y-axis.\nReason (R): Every point on the y-axis has its x-coordinate equal to 0.",
                    options = listOf(
                        "Both A and R are true, and R is the correct explanation of A",
                        "Both A and R are true, but R is NOT the correct explanation of A",
                        "A is true, but R is false",
                        "A is false, but R is true"
                    ),
                    correctOptionIndex = 0,
                    solution = "Since x = 0 and y = -7 < 0, (0, -7) lies on the negative y-axis. Both A and R are true and R explains A."
                ),
                SamplePaperQuestion(
                    id = "spm1_q5",
                    qNumber = "Q5",
                    sectionLabel = "Section B (Very Short)",
                    marks = 2,
                    question = "Factorize: 12x² - 7x + 1.",
                    solution = "Split middle term (-4 and -3, product = 12):\n12x² - 4x - 3x + 1 = 4x(3x - 1) - 1(3x - 1) = (3x - 1)(4x - 1)."
                ),
                SamplePaperQuestion(
                    id = "spm1_q6",
                    qNumber = "Q6",
                    sectionLabel = "Section C (Short Answer)",
                    marks = 3,
                    question = "Find the area of a triangle whose sides are 18 cm, 24 cm, and 30 cm using Heron's formula.",
                    solution = "s = (18 + 24 + 30) / 2 = 36 cm.\nArea = √[36(36 - 18)(36 - 24)(36 - 30)]\n= √(36 × 18 × 12 × 6) = √(36 × 36 × 36) = 6 × 36 = 216 cm²."
                ),
                SamplePaperQuestion(
                    id = "spm1_q7",
                    qNumber = "Q7",
                    sectionLabel = "Section D (Long Answer)",
                    marks = 5,
                    question = "A conical tent is 10 m high and the radius of its base is 24 m. Find: (i) slant height of the tent, (ii) cost of the canvas required to make the tent, if the cost of 1 m² canvas is ₹70.",
                    solution = "(i) l = √(r² + h²) = √(24² + 10²) = √(576 + 100) = √676 = 26 m.\n(ii) CSA of cone = πrl = (22/7) × 24 × 26 m².\nTotal Cost = (22/7) × 24 × 26 × 70 = 22 × 24 × 26 × 10 = ₹1,37,280."
                ),
                SamplePaperQuestion(
                    id = "spm1_q8",
                    qNumber = "Q8",
                    sectionLabel = "Section E (Case-Based 2026–27)",
                    marks = 4,
                    question = "Case Study: Three friends Ananya, Kabir, and Meera sit on a circular park boundary of radius 20 m at points A, B, C such that AB = BC = AC. Center of circle is O.\n(a) Find ∠AOB (1M). (b) What is the measure of ∠ACB (1M)? (c) Find the distance AB between Ananya and Kabir (2M).",
                    solution = "(a) Since chord AB = BC = AC, the 3 equal chords subtend equal angles at center: ∠AOB = 360°/3 = 120°.\n(b) ∠ACB = ½ ∠AOB = 60° (equilateral triangle angle).\n(c) Draw OM ⊥ AB. In right ΔOMB, ∠OBM = 30°, OB = 20 m ⇒ cos 30° = BM / 20 ⇒ BM = 10√3 m ⇒ AB = 2 BM = 20√3 m."
                )
            )
        ),
        Class9SamplePaper(
            id = "sp_math_2026_2",
            subjectId = "c9_math",
            subjectName = "Mathematics",
            title = "Class 9 Mathematics Practice Paper — 2026–27 (Set 2)",
            setLabel = "Competency Set 2",
            accentHex = 0xFF00E5FF,
            instructions = listOf(
                "Focuses on high-weightage Algebra, Circles, Congruence & Surface Area problems for 2026–27."
            ),
            questions = listOf(
                SamplePaperQuestion(
                    id = "spm2_q1",
                    qNumber = "Q1",
                    sectionLabel = "Section A (MCQ)",
                    marks = 1,
                    question = "If x + 1/x = 4, then x² + 1/x² equals:",
                    options = listOf("16", "14", "18", "12"),
                    correctOptionIndex = 1,
                    solution = "Squaring both sides: x² + 2(x)(1/x) + 1/x² = 16 ⇒ x² + 1/x² = 16 - 2 = 14."
                ),
                SamplePaperQuestion(
                    id = "spm2_q2",
                    qNumber = "Q2",
                    sectionLabel = "Section A (MCQ)",
                    marks = 1,
                    question = "The ratio of the volume of a cone and a cylinder of the same base radius and same height is:",
                    options = listOf("1 : 1", "3 : 1", "1 : 3", "2 : 3"),
                    correctOptionIndex = 2,
                    solution = "V_cone / V_cylinder = [(1/3)πr²h] / [πr²h] = 1 : 3."
                ),
                SamplePaperQuestion(
                    id = "spm2_q3",
                    qNumber = "Q3",
                    sectionLabel = "Section C (Short Answer)",
                    marks = 3,
                    question = "Factorize: 27x³ + y³ + z³ - 9xyz.",
                    solution = "Rewrite as (3x)³ + y³ + z³ - 3(3x)(y)(z).\nUsing a³ + b³ + c³ - 3abc = (a + b + c)(a² + b² + c² - ab - bc - ca):\n= (3x + y + z)(9x² + y² + z² - 3xy - yz - 3zx)."
                ),
                SamplePaperQuestion(
                    id = "spm2_q4",
                    qNumber = "Q4",
                    sectionLabel = "Section D (Long Answer)",
                    marks = 5,
                    question = "A dome of a building is in the form of a hemisphere. From inside, it was whitewashed at a cost of ₹4989.60 at ₹20 per m². Find (i) inner surface area of the dome and (ii) volume of air inside the dome.",
                    solution = "(i) Inner CSA = Total Cost / Rate = 4989.60 / 20 = 249.48 m².\n(ii) 2πr² = 249.48 ⇒ r² = (249.48 × 7) / 44 = 39.69 ⇒ r = 6.3 m.\nVolume = (2/3)πr³ = (2/3) × (22/7) × 6.3 × 6.3 × 6.3 = 523.91 m³."
                )
            )
        ),
        Class9SamplePaper(
            id = "sp_sci_2026_1",
            subjectId = "c9_sci",
            subjectName = "Science",
            title = "Class 9 Science Sample Paper — 2026–27 (Set 1)",
            setLabel = "CBSE/NCERT 2026–27",
            accentHex = 0xFF10B981,
            instructions = listOf(
                "Max Marks: 80 | Time: 3 Hours | Physics, Chemistry & Biology integrated.",
                "Includes 2026–27 Assertion-Reason and Real-World Case-Based questions."
            ),
            questions = listOf(
                SamplePaperQuestion(
                    id = "sps1_q1",
                    qNumber = "Q1",
                    sectionLabel = "Section A (MCQ)",
                    marks = 1,
                    question = "Which of the following will show the Tyndall effect?",
                    options = listOf("Salt solution", "Copper sulphate solution", "Milk and Starch solution", "Sugar solution"),
                    correctOptionIndex = 2,
                    solution = "Milk and starch solutions are colloids whose particles are large enough to scatter a beam of light (Tyndall effect)."
                ),
                SamplePaperQuestion(
                    id = "sps1_q2",
                    qNumber = "Q2",
                    sectionLabel = "Section A (MCQ)",
                    marks = 1,
                    question = "Which cell organelle plays a crucial role in detoxifying many poisons and drugs in vertebrate liver cells?",
                    options = listOf("Golgi apparatus", "Smooth Endoplasmic Reticulum (SER)", "Lysosomes", "Ribosomes"),
                    correctOptionIndex = 1,
                    solution = "Smooth Endoplasmic Reticulum (SER) in liver cells detoxifies poisons and drugs and synthesizes lipids."
                ),
                SamplePaperQuestion(
                    id = "sps1_q3",
                    qNumber = "Q3",
                    sectionLabel = "Section A (MCQ)",
                    marks = 1,
                    question = "The numerical ratio of displacement to distance for a moving object is:",
                    options = listOf("Always less than 1", "Always equal to 1", "Equal to or less than 1", "Always greater than 1"),
                    correctOptionIndex = 2,
                    solution = "Displacement is the shortest path between initial and final positions, so |Displacement| ≤ Distance, making the ratio ≤ 1."
                ),
                SamplePaperQuestion(
                    id = "sps1_q4",
                    qNumber = "Q4",
                    sectionLabel = "Section A (Assertion-Reason)",
                    marks = 1,
                    question = "Assertion (A): A quick collision between two bodies is more violent than a slow collision even when initial and final velocities are identical.\nReason (R): Rate of change of momentum is greater in a quick collision.",
                    options = listOf(
                        "Both A and R are true, and R is the correct explanation of A",
                        "Both A and R are true, but R is NOT the correct explanation of A",
                        "A is true, but R is false",
                        "A is false, but R is true"
                    ),
                    correctOptionIndex = 0,
                    solution = "By Newton's 2nd Law, F = Δp / Δt. Smaller collision time Δt produces a much larger impact force F."
                ),
                SamplePaperQuestion(
                    id = "sps1_q5",
                    qNumber = "Q5",
                    sectionLabel = "Section B (Very Short)",
                    marks = 2,
                    question = "An atom has 13 protons, 14 neutrons, and 13 electrons. Find its atomic number, mass number, electronic configuration, and valency.",
                    solution = "• Atomic Number Z = 13 (Aluminium)\n• Mass Number A = 13 + 14 = 27\n• Electronic Configuration = 2, 8, 3\n• Valency = 3 (loses 3 valence electrons to attain octet)."
                ),
                SamplePaperQuestion(
                    id = "sps1_q6",
                    qNumber = "Q6",
                    sectionLabel = "Section C (Short Answer)",
                    marks = 3,
                    question = "Calculate the work required to be done to stop a car of 1500 kg moving at a velocity of 60 km/h.",
                    solution = "u = 60 km/h = 60 × (5/18) = 50/3 m/s; v = 0.\nWork required = Change in KE = ½mv² - ½mu² = 0 - ½ × 1500 × (50/3)²\n= -750 × (2500 / 9) = -208333.33 J.\nMagnitude of work done = 2.08 × 10⁵ J."
                ),
                SamplePaperQuestion(
                    id = "sps1_q7",
                    qNumber = "Q7",
                    sectionLabel = "Section E (Case-Based 2026–27)",
                    marks = 4,
                    question = "Case Study: A ship sends an ultrasound signal from its SONAR down to the seabed and receives the echo after 3.42 s. Speed of sound in seawater is 1531 m/s.\n(a) Expand SONAR (1M). (b) Why is ultrasound used in SONAR (1M)? (c) Calculate the depth of the sea (2M).",
                    solution = "(a) Sound Navigation And Ranging.\n(b) Ultrasound (> 20 kHz) travels long distances in water with high directionality and minimal spreading/diffraction.\n(c) 2d = v × t ⇒ d = (1531 × 3.42) / 2 = 2618 m (approx 2.62 km)."
                )
            )
        ),
        Class9SamplePaper(
            id = "sp_sst_2026_1",
            subjectId = "c9_sst",
            subjectName = "Social Science",
            title = "Class 9 Social Science Sample Paper — 2026–27",
            setLabel = "CBSE/NCERT 2026–27",
            accentHex = 0xFFFFB300,
            instructions = listOf(
                "Max Marks: 80 | Equal 20-mark weightage across History, Geography, Civics & Economics."
            ),
            questions = listOf(
                SamplePaperQuestion(
                    id = "spsst_q1",
                    qNumber = "Q1",
                    sectionLabel = "Section A (MCQ)",
                    marks = 1,
                    question = "Which philosopher proposed the division of power within the government between legislative, executive, and judiciary in 'The Spirit of the Laws'?",
                    options = listOf("John Locke", "Jean Jacques Rousseau", "Montesquieu", "Voltaire"),
                    correctOptionIndex = 2,
                    solution = "Montesquieu proposed the separation of powers in 'The Spirit of the Laws'."
                ),
                SamplePaperQuestion(
                    id = "spsst_q2",
                    qNumber = "Q2",
                    sectionLabel = "Section A (MCQ)",
                    marks = 1,
                    question = "Which river is known as 'Dakshin Ganga' because of its length and large drainage basin?",
                    options = listOf("Krishna", "Kaveri", "Godavari", "Mahanadi"),
                    correctOptionIndex = 2,
                    solution = "Godavari (~1500 km) is the largest Peninsular river and is called Dakshin Ganga."
                ),
                SamplePaperQuestion(
                    id = "spsst_q3",
                    qNumber = "Q3",
                    sectionLabel = "Section A (MCQ)",
                    marks = 1,
                    question = "Who appoints the Chief Election Commissioner (CEC) of India?",
                    options = listOf("Prime Minister directly", "President of India", "Chief Justice of India", "Lok Sabha Speaker"),
                    correctOptionIndex = 1,
                    solution = "The Chief Election Commissioner is appointed by the President of India and enjoys independence similar to a Supreme Court judge."
                ),
                SamplePaperQuestion(
                    id = "spsst_q4",
                    qNumber = "Q4",
                    sectionLabel = "Section D (Long Answer)",
                    marks = 5,
                    question = "Explain the major causes of poverty in India and describe any two anti-poverty government programmes.",
                    solution = "Causes: Historical low growth under colonial rule, rapid population growth, unequal land distribution, lack of non-farm jobs, and socio-cultural debt.\nProgrammes:\n1. MGNREGA (2005): Guarantees 100 days of wage employment per year to every rural household.\n2. PMRY / PMGAY: Provides self-employment loans and subsidized foodgrains (Antyodaya Anna Yojana) to poorest families."
                )
            )
        ),
        Class9SamplePaper(
            id = "sp_eng_2026_1",
            subjectId = "c9_eng",
            subjectName = "English",
            title = "Class 9 English Lang & Lit Sample Paper — 2026–27",
            setLabel = "CBSE/NCERT 2026–27",
            accentHex = 0xFF9D4EDD,
            instructions = listOf(
                "Max Marks: 80 | Section A Reading (20M), Section B Writing & Grammar (20M), Section C Literature (40M)."
            ),
            questions = listOf(
                SamplePaperQuestion(
                    id = "speng_q1",
                    qNumber = "Q1",
                    sectionLabel = "Section B (Grammar MCQ)",
                    marks = 1,
                    question = "Neither the teacher nor the students _______ present at the science exhibition yesterday.",
                    options = listOf("was", "were", "is", "has been"),
                    correctOptionIndex = 1,
                    solution = "With 'Neither...nor', the verb agrees with the nearer subject ('students' = plural) and 'yesterday' indicates past tense: 'were'."
                ),
                SamplePaperQuestion(
                    id = "speng_q2",
                    qNumber = "Q2",
                    sectionLabel = "Section B (Grammar MCQ)",
                    marks = 1,
                    question = "Identify the error and choose the correction: 'She did not knew the solution to the quadratic equation.'",
                    options = listOf("did -> does", "knew -> know", "solution -> solutions", "to -> for"),
                    correctOptionIndex = 1,
                    solution = "After 'did not', always use the base V1 form of the verb: 'know'."
                ),
                SamplePaperQuestion(
                    id = "speng_q3",
                    qNumber = "Q3",
                    sectionLabel = "Section C (Literature Short)",
                    marks = 3,
                    question = "How did Evelyn Glennie overcome her profound deafness to become a world-renowned percussionist?",
                    solution = "Encouraged by percussionist Ron Forbes, Evelyn learned to sense musical notes as vibrations through different parts of her body—from her fingertips and hair to her bare feet on wooden stages—achieving top honors at the Royal Academy of Music."
                )
            )
        ),
        Class9SamplePaper(
            id = "sp_hin_2026_1",
            subjectId = "c9_hin",
            subjectName = "Hindi",
            title = "Class 9 Hindi (Course A) Sample Paper — 2026–27",
            setLabel = "CBSE/NCERT 2026–27",
            accentHex = 0xFFFF5252,
            instructions = listOf(
                "पूर्णांक: 80 | समय: 3 घंटे | अपठित बोध, व्यावहारिक व्याकरण, क्षितिज-कृतिका और रचनात्मक लेखन।"
            ),
            questions = listOf(
                SamplePaperQuestion(
                    id = "sphin_q1",
                    qNumber = "प्र.1",
                    sectionLabel = "खंड ख (व्याकरण MCQ)",
                    marks = 1,
                    question = "'अत्यधिक' शब्द में प्रयुक्त उपसर्ग और मूल शब्द कौन-सा है?",
                    options = listOf("अ + त्यधिक", "अति + अधिक", "अत + अधिक", "अत्य + अधिक"),
                    correctOptionIndex = 1,
                    solution = "यण संधि के नियम से 'अति + अधिक = अत्यधिक' बनता है, अतः उपसर्ग 'अति' है।"
                ),
                SamplePaperQuestion(
                    id = "sphin_q2",
                    qNumber = "प्र.2",
                    sectionLabel = "खंड ख (व्याकरण MCQ)",
                    marks = 1,
                    question = "'काली घटा का घमंड घटा' पंक्ति में कौन-सा अलंकार है?",
                    options = listOf("अनुप्रास", "उपमा", "यमक", "रूपक"),
                    correctOptionIndex = 2,
                    solution = "यहाँ 'घटा' शब्द दो बार आया है और दोनों बार अर्थ भिन्न है (बादल / कम होना), अतः यमक अलंकार है।"
                ),
                SamplePaperQuestion(
                    id = "sphin_q3",
                    qNumber = "प्र.3",
                    sectionLabel = "खंड ग (पाठ्यपुस्तक)",
                    marks = 3,
                    question = "रसखान अगले जन्म में ग्वाल, पशु, पक्षी और पत्थर के रूप में भी ब्रजभूमि से क्यों जुड़े रहना चाहते हैं?",
                    solution = "रसखान श्रीकृष्ण के अनन्य भक्त हैं। वे कृष्ण की प्रत्येक लीला, गायों, कदम के वृक्ष और गोवर्धन पर्वत के सान्निध्य में रहना चाहते हैं ताकि हर जन्म में कृष्ण-प्रेम का सुख प्राप्त कर सकें।"
                )
            )
        )
    )
}
