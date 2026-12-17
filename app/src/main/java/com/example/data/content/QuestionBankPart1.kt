package com.example.data.content

import com.example.domain.model.CognitiveLevel
import com.example.domain.model.Question
import com.example.domain.model.QuestionDifficulty

object QuestionBankPart1 {
    val questions: List<Question> = listOf(
        // Domain 1: Foundations & Pedagogy (12 questions)
        Question(
            id = "q001",
            domainId = "dom_ss_g",
            topicId = "top_fnd_nature",
            stem = "According to the National Council for the Social Studies (NCSS) and the Philippine Araling Panlipunan framework, what is the overarching goal of Social Studies education?",
            choices = listOf(
                "Preparation of students exclusively for careers in law and public administration",
                "Standardized mastery of global economic formulas",
                "Memorization of historical dates and constitutional articles",
                "Promotion of civic competence for active, informed democratic participation"
            ),
            correctIndex = 3,
            rationale = "Both NCSS and DepEd's Araling Panlipunan framework anchor Social Studies on developing civic competence—empowering learners to make informed, reasoned decisions for the public good.",
            difficulty = QuestionDifficulty.FOUNDATIONAL,
            referenceHint = "DepEd Araling Panlipunan CG; NCSS C3 Framework",
            competencyCode = "SS-TA-01",
            cognitiveLevel = CognitiveLevel.REMEMBER,
            itemType = "Direct Question"
        ),
        Question(
            id = "q002",
            domainId = "dom_ss_g",
            topicId = "top_fnd_nature",
            stem = "Teacher Lorna designs a Grade 10 unit where students investigate plastic waste ordinances in their barangay, weigh competing stakeholder arguments, and propose a local policy. Which Social Studies tradition does this best exemplify?",
            choices = listOf(
                "Citizenship Transmission",
                "Positivist Empiricism",
                "Reflective Inquiry",
                "Chronological Fact Mastery"
            ),
            correctIndex = 2,
            rationale = "Reflective Inquiry (rooted in Dewey and Engle) engages learners in analyzing value-laden public issues and formulating reasoned civic decisions rather than passively absorbing facts.",
            difficulty = QuestionDifficulty.BOARD_CHALLENGE,
            referenceHint = "Barr, Barth & Shermis Three Traditions",
            competencyCode = "SS-TA-02",
            cognitiveLevel = CognitiveLevel.CREATE,
            itemType = "Situational"
        ),
        Question(
            id = "q003",
            domainId = "dom_ss_g",
            topicId = "top_fnd_nature",
            stem = "Which curriculum design principle in the Philippine K to 12 Araling Panlipunan curriculum explains why concepts of 'rights and citizenship' appear in Grade 4, Grade 8, and Grade 10 with increasing analytical depth?",
            choices = listOf(
                "Subject-centered tracking",
                "Chronological isolation",
                "Spiral progression",
                "Modular fragmentation"
            ),
            correctIndex = 2,
            rationale = "Spiral progression revisits core concepts repeatedly across grade levels, progressively increasing complexity and cognitive demand.",
            difficulty = QuestionDifficulty.BOARD_CHALLENGE,
            referenceHint = "DepEd K-12 / MATATAG Framework",
            competencyCode = "SS-TA-03",
            cognitiveLevel = CognitiveLevel.CREATE,
            itemType = "Direct Question"
        ),
        Question(
            id = "q004",
            domainId = "dom_ss_h",
            topicId = "top_fnd_research",
            stem = "A historian examines a 19th-century revolutionary letter and checks whether the paper watermark and iron-gall ink match the year 1897. Which step of historical criticism is being performed?",
            choices = listOf(
                "Hermeneutic triangulation",
                "External criticism",
                "Oral corroboration",
                "Internal criticism"
            ),
            correctIndex = 1,
            rationale = "External criticism tests the physical authenticity and provenance of a document (paper, ink, handwriting, anachronisms), whereas internal criticism evaluates the truthfulness of its statements.",
            difficulty = QuestionDifficulty.FOUNDATIONAL,
            referenceHint = "Gottschalk, Understanding History",
            competencyCode = "SS-RS-01",
            cognitiveLevel = CognitiveLevel.REMEMBER,
            itemType = "Direct Question"
        ),
        Question(
            id = "q005",
            domainId = "dom_ss_h",
            topicId = "top_fnd_research",
            stem = "When William Henry Scott examined the supposed 'Code of Kalantiaw' and found references to Spanish-era terms and an author who could not have existed in 1433, he demonstrated:",
            choices = listOf(
                "Historical criticism of forged texts",
                "Structural functionalist sociology",
                "Participant fieldwork observation",
                "Quantitative content text sampling"
            ),
            correctIndex = 0,
            rationale = "Scott's 1968 doctoral dissertation applied rigorous external and internal criticism to prove the Code of Kalantiaw was a 20th-century hoax by Jose E. Marco.",
            difficulty = QuestionDifficulty.INTERMEDIATE,
            referenceHint = "W.H. Scott, Prehispanic Source Materials",
            competencyCode = "SS-RS-02",
            cognitiveLevel = CognitiveLevel.APPLY,
            itemType = "Incomplete Statement"
        ),
        Question(
            id = "q006",
            domainId = "dom_ss_h",
            topicId = "top_fnd_research",
            stem = "Which of the following is classified as a PRIMARY historical source for studying the 1898 Malolos Congress?",
            choices = listOf(
                "Teodoro Agoncillo's 'Malolos: The Crisis of the Republic'",
                "A 2015 high school Philippine History textbook",
                "Original signed 1899 Malolos Constitution and session minutes",
                "An online encyclopedia summary of Emilio Aguinaldo's presidency"
            ),
            correctIndex = 2,
            rationale = "Primary sources are contemporaneous records produced during the period under study—such as official constitutions, legislative minutes, letters, and eyewitness accounts.",
            difficulty = QuestionDifficulty.INTERMEDIATE,
            referenceHint = "Historical Methodology",
            competencyCode = "SS-RS-03",
            cognitiveLevel = CognitiveLevel.APPLY,
            itemType = "Direct Question"
        ),
        Question(
            id = "q007",
            domainId = "dom_ss_h",
            topicId = "top_fnd_research",
            stem = "A researcher lives for six months in an upland farming community to understand how indigenous rituals guide watershed conservation. Which qualitative research design is most appropriate?",
            choices = listOf(
                "Quasi-experimental design",
                "Ethnographic field study",
                "Statistical meta-analysis",
                "Correlational survey study"
            ),
            correctIndex = 1,
            rationale = "Ethnography relies on prolonged immersion and participant observation to interpret the shared cultural patterns and meanings of a community.",
            difficulty = QuestionDifficulty.BOARD_CHALLENGE,
            referenceHint = "Qualitative Social Research",
            competencyCode = "SS-RS-04",
            cognitiveLevel = CognitiveLevel.CREATE,
            itemType = "Best Answer"
        ),
        Question(
            id = "q008",
            domainId = "dom_ss_h",
            topicId = "top_fnd_research",
            stem = "Why do social science researchers use methodological triangulation (combining interviews, census data, and archival records)?",
            choices = listOf(
                "To cross-verify evidence and strengthen credibility",
                "To bypass formal institutional research ethics review",
                "To shorten data collection to a single fieldwork day",
                "To favor quantitative statistics over field narratives"
            ),
            correctIndex = 0,
            rationale = "Triangulation cross-checks data across multiple sources or methods, reducing single-method bias and increasing validity.",
            difficulty = QuestionDifficulty.BOARD_CHALLENGE,
            referenceHint = "Social Science Research Methods",
            competencyCode = "SS-RS-05",
            cognitiveLevel = CognitiveLevel.ANALYZE,
            itemType = "Direct Question"
        ),
        Question(
            id = "q009",
            domainId = "dom_ss_g",
            topicId = "top_fnd_pedagogy",
            stem = "In Oliver and Shaver's Jurisprudential Inquiry Model, students examine a controversial public issue primarily by:",
            choices = listOf(
                "Taking a true-or-false diagnostic quiz prior to reading",
                "Clarifying value conflicts using constitutional principles",
                "Copying constitutional articles verbatim from the board",
                "Watching a silent documentary without follow-up dialogue"
            ),
            correctIndex = 1,
            rationale = "Jurisprudential Inquiry trains students to act like legal scholars—identifying factual vs. value disputes and weighing competing public principles.",
            difficulty = QuestionDifficulty.BOARD_CHALLENGE,
            referenceHint = "Joyce & Weil, Models of Teaching",
            competencyCode = "SS-TA-04",
            cognitiveLevel = CognitiveLevel.APPLY,
            itemType = "Incomplete Statement"
        ),
        Question(
            id = "q010",
            domainId = "dom_ss_g",
            topicId = "top_fnd_pedagogy",
            stem = "Which graphic organizer is BEST suited when an Araling Panlipunan teacher wants Grade 9 students to trace multiple root causes leading to the 1997 Asian Financial Crisis?",
            choices = listOf(
                "Grouped vertical bar histogram",
                "Fishbone (Ishikawa) diagram",
                "Proportional circular pie chart",
                "Alphabetical glossary matrix"
            ),
            correctIndex = 1,
            rationale = "A Fishbone (Ishikawa) diagram visually organizes multiple contributing causes (e.g., currency pegs, short-term debt, speculation) into structured categories leading to an effect.",
            difficulty = QuestionDifficulty.BOARD_CHALLENGE,
            referenceHint = "Visual Thinking in Social Studies",
            competencyCode = "SS-TA-05",
            cognitiveLevel = CognitiveLevel.EVALUATE,
            itemType = "Computation / Data"
        ),
        Question(
            id = "q011",
            domainId = "dom_ss_g",
            topicId = "top_fnd_pedagogy",
            stem = "To assess students' ability to construct evidence-based historical arguments rather than recall isolated trivia, which assessment tool is MOST authentic?",
            choices = listOf(
                "A verbatim dictation exercise of the constitutional Preamble",
                "A 50-item matching-type test on presidential birthdates",
                "A timed speed-reading drill on chapter textbook headings",
                "A Document-Based Question essay with an analytic rubric"
            ),
            correctIndex = 3,
            rationale = "DBQs paired with an analytic rubric require students to corroborate primary sources, synthesize claims, and receive criterion-specific feedback.",
            difficulty = QuestionDifficulty.BOARD_CHALLENGE,
            referenceHint = "Authentic Assessment in AP",
            competencyCode = "SS-TA-06",
            cognitiveLevel = CognitiveLevel.CREATE,
            itemType = "Best Answer"
        ),
        Question(
            id = "q012",
            domainId = "dom_ss_g",
            topicId = "top_fnd_nature",
            stem = "Which of the seven Araling Panlipunan core themes specifically focuses on scarcity, production, distribution, and sustainable resource consumption?",
            choices = listOf(
                "Panahon, Pagpapatuloy at Pagbabago",
                "Produksyon, Distribusyon at Pagkonsumo",
                "Kapangyarihan, Awtoridad at Pamamahala",
                "Kultura, Pagkakakilanlan at Pagkabansa"
            ),
            correctIndex = 1,
            rationale = "'Produksyon, Distribusyon at Pagkonsumo' anchors economic literacy across grade levels in the Araling Panlipunan curriculum.",
            difficulty = QuestionDifficulty.INTERMEDIATE,
            referenceHint = "DepEd Araling Panlipunan CG",
            competencyCode = "SS-TA-07",
            cognitiveLevel = CognitiveLevel.APPLY,
            itemType = "Direct Question"
        ),

        // Domain 2: Philippine History, Government & Constitution (24 questions)
        Question(
            id = "q013",
            domainId = "dom_ge_b",
            topicId = "top_ph_precolonial",
            stem = "What makes the Laguna Copperplate Inscription (dated 900 CE / Saka 822) historically significant to pre-colonial Philippine historiography?",
            choices = listOf(
                "It is the earliest written Spanish decree issued by Legazpi",
                "It records the first blood compact between Magellan and Humabon",
                "It contains the complete constitution of the Sultanate of Sulu",
                "It is the oldest Philippine written record of early trade"
            ),
            correctIndex = 3,
            rationale = "Written in Kawi script using Old Malay with Sanskrit and Old Tagalog terms, the 900 CE Laguna Copperplate Inscription documents an official debt acquittal and proves pre-Hispanic literacy and regional ties.",
            difficulty = QuestionDifficulty.FOUNDATIONAL,
            referenceHint = "Antoon Postma / National Museum of the Philippines",
            competencyCode = "SS-GEN-01",
            cognitiveLevel = CognitiveLevel.REMEMBER,
            itemType = "Direct Question"
        ),
        Question(
            id = "q014",
            domainId = "dom_ge_b",
            topicId = "top_ph_precolonial",
            stem = "In pre-colonial Tagalog society, how did an 'aliping namamahay' differ from an 'aliping saguiguilid'?",
            choices = listOf(
                "Namamahay owned homes and property; saguiguilid lived with masters",
                "Saguiguilid could vote in the Ruma Bichara while namamahay could not",
                "Namamahay were foreign captives; saguiguilid were noble warriors",
                "Namamahay rendered tribute service strictly to Spanish encomenderos"
            ),
            correctIndex = 0,
            rationale = "Aliping namamahay retained their own dwellings, family life, and property rights, serving seasonally or via harvest shares, unlike household-bound aliping saguiguilid.",
            difficulty = QuestionDifficulty.FOUNDATIONAL,
            referenceHint = "W.H. Scott, Barangay; Plasencia's Customs of the Tagalogs",
            competencyCode = "SS-GEN-02",
            cognitiveLevel = CognitiveLevel.REMEMBER,
            itemType = "Direct Question"
        ),
        Question(
            id = "q015",
            domainId = "dom_ge_b",
            topicId = "top_ph_precolonial",
            stem = "Who founded the Sultanate of Sulu around 1450 CE and instituted Islamic political governance supported by the Ruma Bichara?",
            choices = listOf(
                "Sultan Muhammad Kudarat",
                "Datu Lapu-Lapu of Mactan",
                "Sharif ul-Hashim (Abu Bakr)",
                "Rajah Sulayman of Manila"
            ),
            correctIndex = 2,
            rationale = "Sayyid Abu Bakr, honored as Sultan Sharif ul-Hashim, married Paramisuli and established the Sultanate of Sulu around 1450 CE.",
            difficulty = QuestionDifficulty.INTERMEDIATE,
            referenceHint = "Majul, Muslims in the Philippines",
            competencyCode = "SS-GEN-03",
            cognitiveLevel = CognitiveLevel.REMEMBER,
            itemType = "Direct Question"
        ),
        Question(
            id = "q016",
            domainId = "dom_ge_b",
            topicId = "top_ph_precolonial",
            stem = "In early Visayan and Tagalog communities, who served primarily as spiritual leaders, healers, and custodians of oral history?",
            choices = listOf(
                "Alcalde Mayor",
                "Gobernadorcillo",
                "Cabeza de Barangay",
                "Babaylan / Catalonan"
            ),
            correctIndex = 3,
            rationale = "Babaylan (Visayas) and Catalonan (Tagalog)—predominantly women and gender-nonconforming spiritual specialists—held high community prestige as mediators with the spirit world.",
            difficulty = QuestionDifficulty.FOUNDATIONAL,
            referenceHint = "Zeus Salazar / W.H. Scott",
            competencyCode = "SS-GEN-04",
            cognitiveLevel = CognitiveLevel.REMEMBER,
            itemType = "Best Answer"
        ),
        Question(
            id = "q017",
            domainId = "dom_ge_b",
            topicId = "top_ph_spanish_rev",
            stem = "What was the primary administrative purpose of the Spanish policy of 'reduccion' in the Philippine islands?",
            choices = listOf(
                "To grant immediate Filipino representation in the Spanish Cortes",
                "To abolish forced shipyard labor in coastal Tagalog towns",
                "To reduce tariffs on the Manila-Acapulco Galleon Trade",
                "To resettle barangays around church plazas for governance"
            ),
            correctIndex = 3,
            rationale = "Reduccion consolidated dispersed settlements 'bajo el son de la campana' (under the sound of the church bell) into grid-patterned pueblos for taxation, labor, and Christianization.",
            difficulty = QuestionDifficulty.FOUNDATIONAL,
            referenceHint = "Phelan, The Hispanization of the Philippines",
            competencyCode = "SS-GEN-05",
            cognitiveLevel = CognitiveLevel.UNDERSTAND,
            itemType = "Direct Question"
        ),
        Question(
            id = "q018",
            domainId = "dom_ge_b",
            topicId = "top_ph_spanish_rev",
            stem = "During the Spanish colonial era, what payment exempted a male Filipino from the 40-day forced labor known as 'polo y servicio'?",
            choices = listOf(
                "Falla",
                "Bandala",
                "Boleta",
                "Situado"
            ),
            correctIndex = 0,
            rationale = "Polistas could buy exemption from polo y servicio by paying the 'falla' (a daily fee equivalent to one-and-a-half reales per day of service).",
            difficulty = QuestionDifficulty.INTERMEDIATE,
            referenceHint = "Agoncillo, History of the Filipino People",
            competencyCode = "SS-GEN-06",
            cognitiveLevel = CognitiveLevel.APPLY,
            itemType = "Direct Question"
        ),
        Question(
            id = "q019",
            domainId = "dom_ge_b",
            topicId = "top_ph_spanish_rev",
            stem = "How did the Propaganda Movement (1880s–1895) fundamentally differ from the Katipunan (KKK) founded in 1892?",
            choices = listOf(
                "The Propaganda Movement sought armed revolt while the Katipunan favored assimilation",
                "The Katipunan published La Solidaridad in Madrid to lobby colonial reform bills",
                "Both organizations were led primarily by Spanish peninsulares in colonial Manila",
                "The Propaganda Movement sought reforms in Spain; the Katipunan sought independence"
            ),
            correctIndex = 3,
            rationale = "Ilustrados in La Solidaridad advocated assimilation of the Philippines as a regular Spanish province with representation in the Cortes; Bonifacio's KKK concluded Spain would not grant reforms and pursued sovereign independence.",
            difficulty = QuestionDifficulty.FOUNDATIONAL,
            referenceHint = "Schumacher, The Propaganda Movement",
            competencyCode = "SS-GEN-07",
            cognitiveLevel = CognitiveLevel.REMEMBER,
            itemType = "Direct Question"
        ),
        Question(
            id = "q020",
            domainId = "dom_ge_b",
            topicId = "top_ph_spanish_rev",
            stem = "Who served as the first editor of 'La Solidaridad' when it was founded in Barcelona on February 15, 1889?",
            choices = listOf(
                "Antonio Luna",
                "Graciano Lopez Jaena",
                "Marcelo H. del Pilar",
                "Mariano Ponce"
            ),
            correctIndex = 1,
            rationale = "Graciano Lopez Jaena was the founding editor of La Solidaridad in Barcelona before Marcelo H. del Pilar assumed editorship later in 1889 when the paper moved to Madrid.",
            difficulty = QuestionDifficulty.INTERMEDIATE,
            referenceHint = "La Solidaridad Archives",
            competencyCode = "SS-GEN-08",
            cognitiveLevel = CognitiveLevel.APPLY,
            itemType = "Direct Question"
        ),
        Question(
            id = "q021",
            domainId = "dom_ge_b",
            topicId = "top_ph_spanish_rev",
            stem = "Which revolutionary figure authored 'El Verdadero Decalogo' (The True Decalogue) and served as Emilio Aguinaldo's chief political adviser?",
            choices = listOf(
                "Apolinario Mabini",
                "Felipe Calderon",
                "Pio Valenzuela",
                "Emilio Jacinto"
            ),
            correctIndex = 0,
            rationale = "Apolinario Mabini, known as the 'Sublime Paralytic' and 'Brains of the Revolution', wrote El Verdadero Decalogo to ground the revolutionary republic in civic virtue.",
            difficulty = QuestionDifficulty.FOUNDATIONAL,
            referenceHint = "Majul, Apolinario Mabini: Revolutionary",
            competencyCode = "SS-GEN-09",
            cognitiveLevel = CognitiveLevel.REMEMBER,
            itemType = "Direct Question"
        ),
        Question(
            id = "q022",
            domainId = "dom_ge_b",
            topicId = "top_ph_spanish_rev",
            stem = "Which key feature distinguished the 1899 Malolos Constitution drafted primarily by Felipe Calderon?",
            choices = listOf(
                "It retained Spanish friars as ex-officio legislative senators",
                "It abolished private landholding across the Philippine archipelago",
                "It formed a unicameral legislature and separated Church and State",
                "It established an absolute monarchy under Aguinaldo"
            ),
            correctIndex = 2,
            rationale = "The Malolos Constitution instituted a parliamentary-leaning unicameral Assembly of Representatives with strong legislative oversight and narrowly adopted separation of Church and State.",
            difficulty = QuestionDifficulty.BOARD_CHALLENGE,
            referenceHint = "1899 Malolos Constitution",
            competencyCode = "SS-GEN-10",
            cognitiveLevel = CognitiveLevel.ANALYZE,
            itemType = "Best Answer"
        ),
        Question(
            id = "q023",
            domainId = "dom_ge_b",
            topicId = "top_ph_modern",
            stem = "Which 1916 United States statute first formally pledged Philippine independence 'as soon as a stable government can be established therein' and created an all-Filipino Senate?",
            choices = listOf(
                "Payne-Aldrich Tariff Act",
                "Philippine Autonomy Act (Jones)",
                "Hare-Hawes-Cutting Act",
                "Bell Trade Act of 1946"
            ),
            correctIndex = 1,
            rationale = "The Jones Law of 1916 replaced the appointive Philippine Commission with an elected Philippine Senate and articulated America's formal commitment to eventual independence.",
            difficulty = QuestionDifficulty.BOARD_CHALLENGE,
            referenceHint = "Philippine Autonomy Act of 1916",
            competencyCode = "SS-GEN-11",
            cognitiveLevel = CognitiveLevel.CREATE,
            itemType = "Direct Question"
        ),
        Question(
            id = "q024",
            domainId = "dom_ge_b",
            topicId = "top_ph_modern",
            stem = "Who presided over the 1934–1935 Constitutional Convention that drafted the 1935 Philippine Constitution for the Commonwealth?",
            choices = listOf(
                "Sergio Osmena",
                "Jose Yulo",
                "Claro M. Recto",
                "Manuel A. Roxas"
            ),
            correctIndex = 2,
            rationale = "Claro M. Recto was elected President of the 1934 Constitutional Convention convened under the Tydings-McDuffie Act.",
            difficulty = QuestionDifficulty.INTERMEDIATE,
            referenceHint = "1935 Constitution Records",
            competencyCode = "SS-GEN-12",
            cognitiveLevel = CognitiveLevel.REMEMBER,
            itemType = "Direct Question"
        ),
        Question(
            id = "q025",
            domainId = "dom_ge_b",
            topicId = "top_ph_modern",
            stem = "Which post-war Philippine President issued Proclamation No. 28 moving the official celebration of Philippine Independence Day from July 4 to June 12?",
            choices = listOf(
                "Diosdado Macapagal",
                "Elpidio Quirino",
                "Carlos P. Garcia",
                "Ramon Magsaysay"
            ),
            correctIndex = 0,
            rationale = "President Diosdado Macapagal signed Proclamation No. 28 in May 1962 (later codified by RA 4166), recognizing the June 12, 1898 Kawit declaration as the true Philippine Independence Day.",
            difficulty = QuestionDifficulty.INTERMEDIATE,
            referenceHint = "Official Gazette / NHCP",
            competencyCode = "SS-GEN-13",
            cognitiveLevel = CognitiveLevel.APPLY,
            itemType = "Direct Question"
        ),
        Question(
            id = "q026",
            domainId = "dom_ge_b",
            topicId = "top_ph_modern",
            stem = "What controversial provision of the 1946 Bell Trade Act required amending the 1935 Philippine Constitution before full US war rehabilitation funds were released?",
            choices = listOf(
                "Abolition of the bicameral national Congress",
                "Creation of the Philippine Central Bank",
                "Universal suffrage for Filipino women",
                "Parity Rights for American resource access"
            ),
            correctIndex = 3,
            rationale = "The Parity Amendment granted US citizens and corporations equal rights with Filipinos in developing natural resources and operating public utilities until 1974.",
            difficulty = QuestionDifficulty.INTERMEDIATE,
            referenceHint = "Constantino, The Philippines: A Continuing Past",
            competencyCode = "SS-GEN-14",
            cognitiveLevel = CognitiveLevel.REMEMBER,
            itemType = "Direct Question"
        ),
        Question(
            id = "q027",
            domainId = "dom_ge_b",
            topicId = "top_ph_modern",
            stem = "Which anti-Japanese guerrilla movement in Central Luzon later waged an agrarian rebellion against the post-war Third Republic under Luis Taruc?",
            choices = listOf(
                "MAKAPILI",
                "HUKBALAHAP",
                "Kalibapi",
                "Sakdalista"
            ),
            correctIndex = 1,
            rationale = "HUKBALAHAP (Hukbong Bayan Laban sa Hapon), formed in 1942 in Central Luzon, fought Japanese forces and later evolved into the Hukbong Mapagpalaya ng Bayan (HMB).",
            difficulty = QuestionDifficulty.FOUNDATIONAL,
            referenceHint = "Kerkvliet, The Huk Rebellion",
            competencyCode = "SS-GEN-15",
            cognitiveLevel = CognitiveLevel.REMEMBER,
            itemType = "Direct Question"
        ),
        Question(
            id = "q028",
            domainId = "dom_ss_f",
            topicId = "top_ph_consti",
            stem = "Under Article III, Section 12 of the 1987 Philippine Constitution, what right MUST be afforded to any person under custodial investigation?",
            choices = listOf(
                "Exemption from booking photographs or police identification",
                "Right to a criminal trial by a 12-member citizen jury",
                "Right to remain silent and to competent, independent counsel",
                "Immediate release on bail regardless of the charge"
            ),
            correctIndex = 2,
            rationale = "Section 12 guarantees Miranda-type custodial rights: silence, competent and independent counsel, and protection against torture, coercion, or secret detention.",
            difficulty = QuestionDifficulty.INTERMEDIATE,
            referenceHint = "1987 Constitution, Art. III, Sec. 12",
            competencyCode = "SS-GLP-16",
            cognitiveLevel = CognitiveLevel.APPLY,
            itemType = "Direct Question"
        ),
        Question(
            id = "q029",
            domainId = "dom_ss_f",
            topicId = "top_ph_consti",
            stem = "Which inherent power of the State enables the government to take private property for public infrastructure, provided just compensation is paid?",
            choices = listOf(
                "Power of Judicial Review",
                "Inherent Police Power",
                "Power of Eminent Domain",
                "Inherent Power of Taxation"
            ),
            correctIndex = 2,
            rationale = "Eminent domain permits the State to expropriate private property for public use upon payment of just compensation (1987 Constitution, Art. III, Sec. 9).",
            difficulty = QuestionDifficulty.INTERMEDIATE,
            referenceHint = "Cruz, Constitutional Law",
            competencyCode = "SS-GLP-17",
            cognitiveLevel = CognitiveLevel.APPLY,
            itemType = "Direct Question"
        ),
        Question(
            id = "q030",
            domainId = "dom_ss_f",
            topicId = "top_ph_consti",
            stem = "In the Philippine impeachment process under the 1987 Constitution, which chamber holds the exclusive power to initiate cases and which chamber has the sole power to try and decide them?",
            choices = listOf(
                "House initiates by 1/3 vote; Senate convicts by 2/3 vote",
                "Supreme Court initiates charges; House tries the case",
                "Senate initiates articles; Ombudsman conducts the trial",
                "COMELEC initiates petitions; Sandiganbayan tries officials"
            ),
            correctIndex = 0,
            rationale = "Article XI vests the exclusive power to initiate impeachment in the House of Representatives and the sole power to try and decide impeachment cases in the Senate.",
            difficulty = QuestionDifficulty.INTERMEDIATE,
            referenceHint = "1987 Constitution, Art. XI, Sec. 3",
            competencyCode = "SS-GLP-18",
            cognitiveLevel = CognitiveLevel.APPLY,
            itemType = "Direct Question"
        ),
        Question(
            id = "q031",
            domainId = "dom_ss_f",
            topicId = "top_ph_consti",
            stem = "Which judicial remedy developed by the Supreme Court protects a person's right to life, liberty, and security against unlawful acts or omissions such as enforced disappearances?",
            choices = listOf(
                "Writ of Amparo",
                "Writ of Quo Warranto",
                "Writ of Certiorari",
                "Writ of Mandamus"
            ),
            correctIndex = 0,
            rationale = "Promulgated by the Supreme Court in 2007 under its constitutional rule-making power, the Writ of Amparo protects life, liberty, and security; Habeas Data protects privacy of personal information.",
            difficulty = QuestionDifficulty.INTERMEDIATE,
            referenceHint = "A.M. No. 07-9-12-SC (Rule on the Writ of Amparo)",
            competencyCode = "SS-GLP-19",
            cognitiveLevel = CognitiveLevel.APPLY,
            itemType = "Direct Question"
        ),
        Question(
            id = "q032",
            domainId = "dom_ss_f",
            topicId = "top_ph_consti",
            stem = "Which three agencies are designated as independent Constitutional Commissions under Article IX of the 1987 Constitution?",
            choices = listOf(
                "Bangko Sentral, SEC, and National Bureau of Investigation",
                "CHR, Office of the Ombudsman, and NEDA",
                "DOJ, DILG, and Department of Foreign Affairs",
                "CSC, COMELEC, and Commission on Audit (COA)"
            ),
            correctIndex = 3,
            rationale = "Article IX establishes CSC, COMELEC, and COA as independent Constitutional Commissions enjoying fiscal autonomy to safeguard meritocracy, elections, and public funds.",
            difficulty = QuestionDifficulty.BOARD_CHALLENGE,
            referenceHint = "1987 Constitution, Art. IX",
            competencyCode = "SS-GLP-20",
            cognitiveLevel = CognitiveLevel.CREATE,
            itemType = "Direct Question"
        ),
        Question(
            id = "q033",
            domainId = "dom_ss_f",
            topicId = "top_ph_consti",
            stem = "What major governance reform did Republic Act No. 7160 (Local Government Code of 1991) introduce?",
            choices = listOf(
                "Centralization of municipal tax collection under Malacanang",
                "Replacement of elected governors with military appointees",
                "Abolition of barangay councils in chartered urban cities",
                "Devolution of basic services and fiscal autonomy to LGUs"
            ),
            correctIndex = 3,
            rationale = "RA 7160 operationalized Article X's mandate on local autonomy by devolving health, agriculture, social welfare, and environment functions plus local revenue shares to LGUs.",
            difficulty = QuestionDifficulty.INTERMEDIATE,
            referenceHint = "RA 7160 (Local Government Code of 1991)",
            competencyCode = "SS-GLP-21",
            cognitiveLevel = CognitiveLevel.APPLY,
            itemType = "Direct Question"
        ),
        Question(
            id = "q034",
            domainId = "dom_ss_f",
            topicId = "top_ph_consti",
            stem = "Under the 1987 Constitution, what percentage of the total membership of the House of Representatives is allocated to party-list representatives?",
            choices = listOf(
                "50%",
                "33%",
                "20%",
                "10%"
            ),
            correctIndex = 2,
            rationale = "Article VI, Section 5(2) specifies that party-list representatives shall constitute twenty percent (20%) of the total number of representatives, including those under the party-list.",
            difficulty = QuestionDifficulty.INTERMEDIATE,
            referenceHint = "1987 Constitution, Art. VI, Sec. 5",
            competencyCode = "SS-GLP-22",
            cognitiveLevel = CognitiveLevel.APPLY,
            itemType = "Direct Question"
        ),
        Question(
            id = "q035",
            domainId = "dom_ss_f",
            topicId = "top_ph_consti",
            stem = "Which landmark 1988 statute enacted during President Corazon Aquino's administration mandated land redistribution across both public and private agricultural lands?",
            choices = listOf(
                "RA 6657 (Comprehensive Agrarian Reform Law)",
                "RA 3844 (Agricultural Land Reform Code)",
                "PD 27 (Tenant Emancipation Decree)",
                "RA 8435 (Agriculture and Fisheries Modernization Act)"
            ),
            correctIndex = 0,
            rationale = "CARL (RA 6657) expanded agrarian reform beyond rice and corn lands (PD 27) to cover all public and private agricultural lands regardless of crop.",
            difficulty = QuestionDifficulty.INTERMEDIATE,
            referenceHint = "RA 6657 (CARP)",
            competencyCode = "SS-GLP-23",
            cognitiveLevel = CognitiveLevel.UNDERSTAND,
            itemType = "Direct Question"
        ),
        Question(
            id = "q036",
            domainId = "dom_ge_b",
            topicId = "top_ph_modern",
            stem = "Who served as President of the 1986 Constitutional Commission that drafted the 1987 Philippine Constitution?",
            choices = listOf(
                "Jovito Salonga",
                "Cecilia Munoz-Palma",
                "Joaquin Bernas",
                "Ambrosio Padilla"
            ),
            correctIndex = 1,
            rationale = "Former Supreme Court Justice Cecilia Munoz-Palma chaired the 48-member 1986 Constitutional Commission.",
            difficulty = QuestionDifficulty.INTERMEDIATE,
            referenceHint = "Record of the 1986 Constitutional Commission",
            competencyCode = "SS-GEN-16",
            cognitiveLevel = CognitiveLevel.REMEMBER,
            itemType = "Direct Question"
        )
    )
}
