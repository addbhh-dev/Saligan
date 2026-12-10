package com.example.data.content

import com.example.domain.model.Question
import com.example.domain.model.QuestionDifficulty

object QuestionBankPart1 {
    val questions: List<Question> = listOf(
        // Domain 1: Foundations & Pedagogy (12 questions)
        Question(
            id = "q001",
            domainId = "dom_foundations",
            topicId = "top_fnd_nature",
            stem = "According to the National Council for the Social Studies (NCSS) and the Philippine Araling Panlipunan framework, what is the overarching goal of Social Studies education?",
            choices = listOf(
                "Memorization of historical dates and constitutional articles",
                "Promotion of civic competence for active, informed democratic participation",
                "Preparation of students exclusively for careers in law and public administration",
                "Standardized mastery of global economic formulas"
            ),
            correctIndex = 1,
            rationale = "Both NCSS and DepEd's Araling Panlipunan framework anchor Social Studies on developing civic competence—empowering learners to make informed, reasoned decisions for the public good.",
            difficulty = QuestionDifficulty.FOUNDATIONAL,
            referenceHint = "DepEd Araling Panlipunan CG; NCSS C3 Framework"
        ),
        Question(
            id = "q002",
            domainId = "dom_foundations",
            topicId = "top_fnd_nature",
            stem = "Teacher Lorna designs a Grade 10 unit where students investigate plastic waste ordinances in their barangay, weigh competing stakeholder arguments, and propose a local policy. Which Social Studies tradition does this best exemplify?",
            choices = listOf(
                "Citizenship Transmission",
                "Chronological Fact Mastery",
                "Reflective Inquiry",
                "Positivist Empiricism"
            ),
            correctIndex = 2,
            rationale = "Reflective Inquiry (rooted in Dewey and Engle) engages learners in analyzing value-laden public issues and formulating reasoned civic decisions rather than passively absorbing facts.",
            difficulty = QuestionDifficulty.INTERMEDIATE,
            referenceHint = "Barr, Barth & Shermis Three Traditions"
        ),
        Question(
            id = "q003",
            domainId = "dom_foundations",
            topicId = "top_fnd_nature",
            stem = "Which curriculum design principle in the Philippine K to 12 Araling Panlipunan curriculum explains why concepts of 'rights and citizenship' appear in Grade 4, Grade 8, and Grade 10 with increasing analytical depth?",
            choices = listOf(
                "Spiral progression",
                "Modular fragmentation",
                "Chronological isolation",
                "Subject-centered tracking"
            ),
            correctIndex = 0,
            rationale = "Spiral progression revisits core concepts repeatedly across grade levels, progressively increasing complexity and cognitive demand.",
            difficulty = QuestionDifficulty.FOUNDATIONAL,
            referenceHint = "DepEd K-12 / MATATAG Framework"
        ),
        Question(
            id = "q004",
            domainId = "dom_foundations",
            topicId = "top_fnd_research",
            stem = "A historian examines a 19th-century revolutionary letter and checks whether the paper watermark and iron-gall ink match the year 1897. Which step of historical criticism is being performed?",
            choices = listOf(
                "Internal criticism",
                "External criticism",
                "Hermeneutic triangulation",
                "Oral corroboration"
            ),
            correctIndex = 1,
            rationale = "External criticism tests the physical authenticity and provenance of a document (paper, ink, handwriting, anachronisms), whereas internal criticism evaluates the truthfulness of its statements.",
            difficulty = QuestionDifficulty.FOUNDATIONAL,
            referenceHint = "Gottschalk, Understanding History"
        ),
        Question(
            id = "q005",
            domainId = "dom_foundations",
            topicId = "top_fnd_research",
            stem = "When William Henry Scott examined the supposed 'Code of Kalantiaw' and found references to Spanish-era terms and an author who could not have existed in 1433, he demonstrated:",
            choices = listOf(
                "Participant observation",
                "Historical criticism debunking a forged source",
                "Structural functionalism",
                "Quantitative content sampling"
            ),
            correctIndex = 1,
            rationale = "Scott's 1968 doctoral dissertation applied rigorous external and internal criticism to prove the Code of Kalantiaw was a 20th-century hoax by Jose E. Marco.",
            difficulty = QuestionDifficulty.INTERMEDIATE,
            referenceHint = "W.H. Scott, Prehispanic Source Materials"
        ),
        Question(
            id = "q006",
            domainId = "dom_foundations",
            topicId = "top_fnd_research",
            stem = "Which of the following is classified as a PRIMARY historical source for studying the 1898 Malolos Congress?",
            choices = listOf(
                "A 2015 high school Philippine History textbook",
                "Teodoro Agoncillo's 'Malolos: The Crisis of the Republic'",
                "The original signed copy of the 1899 Malolos Constitution and minutes of sessions",
                "An online encyclopedia summary of Emilio Aguinaldo's presidency"
            ),
            correctIndex = 2,
            rationale = "Primary sources are contemporaneous records produced during the period under study—such as official constitutions, legislative minutes, letters, and eyewitness accounts.",
            difficulty = QuestionDifficulty.FOUNDATIONAL,
            referenceHint = "Historical Methodology"
        ),
        Question(
            id = "q007",
            domainId = "dom_foundations",
            topicId = "top_fnd_research",
            stem = "A researcher lives for six months in an upland farming community to understand how indigenous rituals guide watershed conservation. Which qualitative research design is most appropriate?",
            choices = listOf(
                "Quasi-experimental design",
                "Ethnography",
                "Correlational survey",
                "Meta-analysis"
            ),
            correctIndex = 1,
            rationale = "Ethnography relies on prolonged immersion and participant observation to interpret the shared cultural patterns and meanings of a community.",
            difficulty = QuestionDifficulty.FOUNDATIONAL,
            referenceHint = "Qualitative Social Research"
        ),
        Question(
            id = "q008",
            domainId = "dom_foundations",
            topicId = "top_fnd_research",
            stem = "Why do social science researchers use methodological triangulation (combining interviews, census data, and archival records)?",
            choices = listOf(
                "To eliminate the need for research ethics review",
                "To cross-verify evidence and strengthen the credibility of findings",
                "To ensure only quantitative statistics are published",
                "To shorten fieldwork to a single day"
            ),
            correctIndex = 1,
            rationale = "Triangulation cross-checks data across multiple sources or methods, reducing single-method bias and increasing validity.",
            difficulty = QuestionDifficulty.INTERMEDIATE,
            referenceHint = "Social Science Research Methods"
        ),
        Question(
            id = "q009",
            domainId = "dom_foundations",
            topicId = "top_fnd_pedagogy",
            stem = "In Oliver and Shaver's Jurisprudential Inquiry Model, students examine a controversial public issue primarily by:",
            choices = listOf(
                "Copying constitutional articles verbatim from the board",
                "Clarifying value conflicts and defending positions using constitutional/legal principles",
                "Taking a true-or-false diagnostic quiz prior to reading",
                "Watching a silent documentary without discussion"
            ),
            correctIndex = 1,
            rationale = "Jurisprudential Inquiry trains students to act like legal scholars—identifying factual vs. value disputes and weighing competing public principles.",
            difficulty = QuestionDifficulty.BOARD_CHALLENGE,
            referenceHint = "Joyce & Weil, Models of Teaching"
        ),
        Question(
            id = "q010",
            domainId = "dom_foundations",
            topicId = "top_fnd_pedagogy",
            stem = "Which graphic organizer is BEST suited when an Araling Panlipunan teacher wants Grade 9 students to trace multiple root causes leading to the 1997 Asian Financial Crisis?",
            choices = listOf(
                "Fishbone (Ishikawa) diagram",
                "Pie chart",
                "Alphabetical glossary matrix",
                "Bar histogram"
            ),
            correctIndex = 0,
            rationale = "A Fishbone (Ishikawa) diagram visually organizes multiple contributing causes (e.g., currency pegs, short-term debt, speculation) into structured categories leading to an effect.",
            difficulty = QuestionDifficulty.INTERMEDIATE,
            referenceHint = "Visual Thinking in Social Studies"
        ),
        Question(
            id = "q011",
            domainId = "dom_foundations",
            topicId = "top_fnd_pedagogy",
            stem = "To assess students' ability to construct evidence-based historical arguments rather than recall isolated trivia, which assessment tool is MOST authentic?",
            choices = listOf(
                "A 50-item matching-type test on presidential birthdates",
                "A Document-Based Question (DBQ) essay scored with an analytic rubric",
                "A speed-reading drill on textbook headings",
                "A dictation exercise of the Preamble"
            ),
            correctIndex = 1,
            rationale = "DBQs paired with an analytic rubric require students to corroborate primary sources, synthesize claims, and receive criterion-specific feedback.",
            difficulty = QuestionDifficulty.INTERMEDIATE,
            referenceHint = "Authentic Assessment in AP"
        ),
        Question(
            id = "q012",
            domainId = "dom_foundations",
            topicId = "top_fnd_nature",
            stem = "Which of the seven Araling Panlipunan core themes specifically focuses on scarcity, production, distribution, and sustainable resource consumption?",
            choices = listOf(
                "Panahon, Pagpapatuloy at Pagbabago",
                "Kultura, Pagkakakilanlan at Pagkabansa",
                "Produksyon, Distribusyon at Pagkonsumo",
                "Kapangyarihan, Awtoridad at Pamamahala"
            ),
            correctIndex = 2,
            rationale = "'Produksyon, Distribusyon at Pagkonsumo' anchors economic literacy across grade levels in the Araling Panlipunan curriculum.",
            difficulty = QuestionDifficulty.FOUNDATIONAL,
            referenceHint = "DepEd Araling Panlipunan CG"
        ),

        // Domain 2: Philippine History, Government & Constitution (24 questions)
        Question(
            id = "q013",
            domainId = "dom_ph_history",
            topicId = "top_ph_precolonial",
            stem = "What makes the Laguna Copperplate Inscription (dated 900 CE / Saka 822) historically significant to pre-colonial Philippine historiography?",
            choices = listOf(
                "It is the earliest written Spanish decree issued by Legazpi",
                "It is the oldest known written document in the Philippines, showing early literacy and Southeast Asian legal-trade links",
                "It records the first blood compact between Magellan and Humabon",
                "It contains the complete constitution of the Sultanate of Sulu"
            ),
            correctIndex = 1,
            rationale = "Written in Kawi script using Old Malay with Sanskrit and Old Tagalog terms, the 900 CE Laguna Copperplate Inscription documents an official debt acquittal and proves pre-Hispanic literacy and regional ties.",
            difficulty = QuestionDifficulty.FOUNDATIONAL,
            referenceHint = "Antoon Postma / National Museum of the Philippines"
        ),
        Question(
            id = "q014",
            domainId = "dom_ph_history",
            topicId = "top_ph_precolonial",
            stem = "In pre-colonial Tagalog society, how did an 'aliping namamahay' differ from an 'aliping saguiguilid'?",
            choices = listOf(
                "Namamahay were foreign captives; saguiguilid were noble warriors",
                "Namamahay lived in their own houses and owned property, whereas saguiguilid lived in the master's household",
                "Saguiguilid could vote in the Ruma Bichara while namamahay could not",
                "Namamahay served only Spanish encomenderos"
            ),
            correctIndex = 1,
            rationale = "Aliping namamahay retained their own dwellings, family life, and property rights, serving seasonally or via harvest shares, unlike household-bound aliping saguiguilid.",
            difficulty = QuestionDifficulty.INTERMEDIATE,
            referenceHint = "W.H. Scott, Barangay; Plasencia's Customs of the Tagalogs"
        ),
        Question(
            id = "q015",
            domainId = "dom_ph_history",
            topicId = "top_ph_precolonial",
            stem = "Who founded the Sultanate of Sulu around 1450 CE and instituted Islamic political governance supported by the Ruma Bichara?",
            choices = listOf(
                "Rajah Sulayman",
                "Sharif ul-Hashim (Sayyid Abu Bakr)",
                "Lapu-Lapu",
                "Sultan Kudarat"
            ),
            correctIndex = 1,
            rationale = "Sayyid Abu Bakr, honored as Sultan Sharif ul-Hashim, married Paramisuli and established the Sultanate of Sulu around 1450 CE.",
            difficulty = QuestionDifficulty.INTERMEDIATE,
            referenceHint = "Majul, Muslims in the Philippines"
        ),
        Question(
            id = "q016",
            domainId = "dom_ph_history",
            topicId = "top_ph_precolonial",
            stem = "In early Visayan and Tagalog communities, who served primarily as spiritual leaders, healers, and custodians of oral history?",
            choices = listOf(
                "Alcalde Mayor",
                "Babaylan / Catalonan",
                "Cabeza de Barangay",
                "Gobernadorcillo"
            ),
            correctIndex = 1,
            rationale = "Babaylan (Visayas) and Catalonan (Tagalog)—predominantly women and gender-nonconforming spiritual specialists—held high community prestige as mediators with the spirit world.",
            difficulty = QuestionDifficulty.FOUNDATIONAL,
            referenceHint = "Zeus Salazar / W.H. Scott"
        ),
        Question(
            id = "q017",
            domainId = "dom_ph_history",
            topicId = "top_ph_spanish_rev",
            stem = "What was the primary administrative purpose of the Spanish policy of 'reduccion' in the Philippine islands?",
            choices = listOf(
                "To reduce tariffs on the Manila-Acapulco Galleon Trade",
                "To resettle scattered barangays into compact towns around the church plaza for easier governance and conversion",
                "To abolish forced labor in shipyards",
                "To grant immediate Filipino representation in the Spanish Cortes"
            ),
            correctIndex = 1,
            rationale = "Reduccion consolidated dispersed settlements 'bajo el son de la campana' (under the sound of the church bell) into grid-patterned pueblos for taxation, labor, and Christianization.",
            difficulty = QuestionDifficulty.FOUNDATIONAL,
            referenceHint = "Phelan, The Hispanization of the Philippines"
        ),
        Question(
            id = "q018",
            domainId = "dom_ph_history",
            topicId = "top_ph_spanish_rev",
            stem = "During the Spanish colonial era, what payment exempted a male Filipino from the 40-day forced labor known as 'polo y servicio'?",
            choices = listOf(
                "Bandala",
                "Falla",
                "Situado",
                "Boleta"
            ),
            correctIndex = 1,
            rationale = "Polistas could buy exemption from polo y servicio by paying the 'falla' (a daily fee equivalent to one-and-a-half reales per day of service).",
            difficulty = QuestionDifficulty.FOUNDATIONAL,
            referenceHint = "Agoncillo, History of the Filipino People"
        ),
        Question(
            id = "q019",
            domainId = "dom_ph_history",
            topicId = "top_ph_spanish_rev",
            stem = "How did the Propaganda Movement (1880s–1895) fundamentally differ from the Katipunan (KKK) founded in 1892?",
            choices = listOf(
                "The Propaganda Movement sought total armed separation immediately, while the Katipunan favored Spanish assimilation",
                "The Propaganda Movement campaigned peacefully for assimilation and reforms within Spain, whereas the Katipunan aimed for complete independence through revolution",
                "Both organizations were led solely by Spanish peninsulares",
                "The Katipunan published La Solidaridad in Madrid"
            ),
            correctIndex = 1,
            rationale = "Ilustrados in La Solidaridad advocated assimilation of the Philippines as a regular Spanish province with representation in the Cortes; Bonifacio's KKK concluded Spain would not grant reforms and pursued sovereign independence.",
            difficulty = QuestionDifficulty.INTERMEDIATE,
            referenceHint = "Schumacher, The Propaganda Movement"
        ),
        Question(
            id = "q020",
            domainId = "dom_ph_history",
            topicId = "top_ph_spanish_rev",
            stem = "Who served as the first editor of 'La Solidaridad' when it was founded in Barcelona on February 15, 1889?",
            choices = listOf(
                "Marcelo H. del Pilar",
                "Graciano Lopez Jaena",
                "Antonio Luna",
                "Mariano Ponce"
            ),
            correctIndex = 1,
            rationale = "Graciano Lopez Jaena was the founding editor of La Solidaridad in Barcelona before Marcelo H. del Pilar assumed editorship later in 1889 when the paper moved to Madrid.",
            difficulty = QuestionDifficulty.INTERMEDIATE,
            referenceHint = "La Solidaridad Archives"
        ),
        Question(
            id = "q021",
            domainId = "dom_ph_history",
            topicId = "top_ph_spanish_rev",
            stem = "Which revolutionary figure authored 'El Verdadero Decalogo' (The True Decalogue) and served as Emilio Aguinaldo's chief political adviser?",
            choices = listOf(
                "Emilio Jacinto",
                "Apolinario Mabini",
                "Felipe Calderon",
                "Pio Valenzuela"
            ),
            correctIndex = 1,
            rationale = "Apolinario Mabini, known as the 'Sublime Paralytic' and 'Brains of the Revolution', wrote El Verdadero Decalogo to ground the revolutionary republic in civic virtue.",
            difficulty = QuestionDifficulty.FOUNDATIONAL,
            referenceHint = "Majul, Apolinario Mabini: Revolutionary"
        ),
        Question(
            id = "q022",
            domainId = "dom_ph_history",
            topicId = "top_ph_spanish_rev",
            stem = "Which key feature distinguished the 1899 Malolos Constitution drafted primarily by Felipe Calderon?",
            choices = listOf(
                "It established an absolute monarchy under Aguinaldo",
                "It created a unicameral legislature superior to the executive and recognized separation of Church and State",
                "It retained Spanish friars as ex-officio senators",
                "It banned all forms of private property"
            ),
            correctIndex = 1,
            rationale = "The Malolos Constitution instituted a parliamentary-leaning unicameral Assembly of Representatives with strong legislative oversight and narrowly adopted separation of Church and State.",
            difficulty = QuestionDifficulty.BOARD_CHALLENGE,
            referenceHint = "1899 Malolos Constitution"
        ),
        Question(
            id = "q023",
            domainId = "dom_ph_history",
            topicId = "top_ph_modern",
            stem = "Which 1916 United States statute first formally pledged Philippine independence 'as soon as a stable government can be established therein' and created an all-Filipino Senate?",
            choices = listOf(
                "Payne-Aldrich Tariff Act",
                "Philippine Autonomy Act (Jones Law)",
                "Hare-Hawes-Cutting Act",
                "Bell Trade Act"
            ),
            correctIndex = 1,
            rationale = "The Jones Law of 1916 replaced the appointive Philippine Commission with an elected Philippine Senate and articulated America's formal commitment to eventual independence.",
            difficulty = QuestionDifficulty.INTERMEDIATE,
            referenceHint = "Philippine Autonomy Act of 1916"
        ),
        Question(
            id = "q024",
            domainId = "dom_ph_history",
            topicId = "top_ph_modern",
            stem = "Who presided over the 1934–1935 Constitutional Convention that drafted the 1935 Philippine Constitution for the Commonwealth?",
            choices = listOf(
                "Sergio Osmena",
                "Claro M. Recto",
                "Manuel A. Roxas",
                "Jose Yulo"
            ),
            correctIndex = 1,
            rationale = "Claro M. Recto was elected President of the 1934 Constitutional Convention convened under the Tydings-McDuffie Act.",
            difficulty = QuestionDifficulty.INTERMEDIATE,
            referenceHint = "1935 Constitution Records"
        ),
        Question(
            id = "q025",
            domainId = "dom_ph_history",
            topicId = "top_ph_modern",
            stem = "Which post-war Philippine President issued Proclamation No. 28 moving the official celebration of Philippine Independence Day from July 4 to June 12?",
            choices = listOf(
                "Carlos P. Garcia",
                "Ramon Magsaysay",
                "Diosdado Macapagal",
                "Elpidio Quirino"
            ),
            correctIndex = 2,
            rationale = "President Diosdado Macapagal signed Proclamation No. 28 in May 1962 (later codified by RA 4166), recognizing the June 12, 1898 Kawit declaration as the true Philippine Independence Day.",
            difficulty = QuestionDifficulty.FOUNDATIONAL,
            referenceHint = "Official Gazette / NHCP"
        ),
        Question(
            id = "q026",
            domainId = "dom_ph_history",
            topicId = "top_ph_modern",
            stem = "What controversial provision of the 1946 Bell Trade Act required amending the 1935 Philippine Constitution before full US war rehabilitation funds were released?",
            choices = listOf(
                "Universal suffrage for women",
                "Parity Rights granting Americans equal access to exploit Philippine natural resources",
                "Creation of the Bangko Sentral",
                "Abolition of the bicameral Congress"
            ),
            correctIndex = 1,
            rationale = "The Parity Amendment granted US citizens and corporations equal rights with Filipinos in developing natural resources and operating public utilities until 1974.",
            difficulty = QuestionDifficulty.INTERMEDIATE,
            referenceHint = "Constantino, The Philippines: A Continuing Past"
        ),
        Question(
            id = "q027",
            domainId = "dom_ph_history",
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
            referenceHint = "Kerkvliet, The Huk Rebellion"
        ),
        Question(
            id = "q028",
            domainId = "dom_ph_history",
            topicId = "top_ph_consti",
            stem = "Under Article III, Section 12 of the 1987 Philippine Constitution, what right MUST be afforded to any person under custodial investigation?",
            choices = listOf(
                "Immediate release on bail regardless of the charge",
                "Right to remain silent and to have competent and independent counsel preferably of their own choice",
                "Right to a trial by a 12-member citizen jury",
                "Exemption from fingerprinting or identification"
            ),
            correctIndex = 1,
            rationale = "Section 12 guarantees Miranda-type custodial rights: silence, competent and independent counsel, and protection against torture, coercion, or secret detention.",
            difficulty = QuestionDifficulty.FOUNDATIONAL,
            referenceHint = "1987 Constitution, Art. III, Sec. 12"
        ),
        Question(
            id = "q029",
            domainId = "dom_ph_history",
            topicId = "top_ph_consti",
            stem = "Which inherent power of the State enables the government to take private property for public infrastructure, provided just compensation is paid?",
            choices = listOf(
                "Police Power",
                "Power of Eminent Domain",
                "Power of Taxation",
                "Judicial Review"
            ),
            correctIndex = 1,
            rationale = "Eminent domain permits the State to expropriate private property for public use upon payment of just compensation (1987 Constitution, Art. III, Sec. 9).",
            difficulty = QuestionDifficulty.FOUNDATIONAL,
            referenceHint = "Cruz, Constitutional Law"
        ),
        Question(
            id = "q030",
            domainId = "dom_ph_history",
            topicId = "top_ph_consti",
            stem = "In the Philippine impeachment process under the 1987 Constitution, which chamber holds the exclusive power to initiate cases and which chamber has the sole power to try and decide them?",
            choices = listOf(
                "Supreme Court initiates; House tries",
                "House of Representatives initiates (at least 1/3 vote); Senate tries (2/3 vote to convict)",
                "Senate initiates; Ombudsman tries",
                "COMELEC initiates; Sandiganbayan tries"
            ),
            correctIndex = 1,
            rationale = "Article XI vests the exclusive power to initiate impeachment in the House of Representatives and the sole power to try and decide impeachment cases in the Senate.",
            difficulty = QuestionDifficulty.INTERMEDIATE,
            referenceHint = "1987 Constitution, Art. XI, Sec. 3"
        ),
        Question(
            id = "q031",
            domainId = "dom_ph_history",
            topicId = "top_ph_consti",
            stem = "Which judicial remedy developed by the Supreme Court protects a person's right to life, liberty, and security against unlawful acts or omissions such as enforced disappearances?",
            choices = listOf(
                "Writ of Mandamus",
                "Writ of Amparo",
                "Writ of Certiorari",
                "Writ of Quo Warranto"
            ),
            correctIndex = 1,
            rationale = "Promulgated by the Supreme Court in 2007 under its constitutional rule-making power, the Writ of Amparo protects life, liberty, and security; Habeas Data protects privacy of personal information.",
            difficulty = QuestionDifficulty.INTERMEDIATE,
            referenceHint = "A.M. No. 07-9-12-SC (Rule on the Writ of Amparo)"
        ),
        Question(
            id = "q032",
            domainId = "dom_ph_history",
            topicId = "top_ph_consti",
            stem = "Which three agencies are designated as independent Constitutional Commissions under Article IX of the 1987 Constitution?",
            choices = listOf(
                "CHR, Ombudsman, and NEDA",
                "Civil Service Commission (CSC), Commission on Elections (COMELEC), and Commission on Audit (COA)",
                "DOJ, DILG, and DFA",
                "Bangko Sentral, SEC, and NBI"
            ),
            correctIndex = 1,
            rationale = "Article IX establishes CSC, COMELEC, and COA as independent Constitutional Commissions enjoying fiscal autonomy to safeguard meritocracy, elections, and public funds.",
            difficulty = QuestionDifficulty.FOUNDATIONAL,
            referenceHint = "1987 Constitution, Art. IX"
        ),
        Question(
            id = "q033",
            domainId = "dom_ph_history",
            topicId = "top_ph_consti",
            stem = "What major governance reform did Republic Act No. 7160 (Local Government Code of 1991) introduce?",
            choices = listOf(
                "Abolition of barangay councils in urban cities",
                "Devolution of basic services and increased fiscal autonomy to local government units",
                "Centralization of all municipal tax collection under Malacanang",
                "Replacement of provincial governors with military appointees"
            ),
            correctIndex = 1,
            rationale = "RA 7160 operationalized Article X's mandate on local autonomy by devolving health, agriculture, social welfare, and environment functions plus local revenue shares to LGUs.",
            difficulty = QuestionDifficulty.FOUNDATIONAL,
            referenceHint = "RA 7160 (Local Government Code of 1991)"
        ),
        Question(
            id = "q034",
            domainId = "dom_ph_history",
            topicId = "top_ph_consti",
            stem = "Under the 1987 Constitution, what percentage of the total membership of the House of Representatives is allocated to party-list representatives?",
            choices = listOf(
                "10%",
                "20%",
                "33%",
                "50%"
            ),
            correctIndex = 1,
            rationale = "Article VI, Section 5(2) specifies that party-list representatives shall constitute twenty percent (20%) of the total number of representatives, including those under the party-list.",
            difficulty = QuestionDifficulty.INTERMEDIATE,
            referenceHint = "1987 Constitution, Art. VI, Sec. 5"
        ),
        Question(
            id = "q035",
            domainId = "dom_ph_history",
            topicId = "top_ph_consti",
            stem = "Which landmark 1988 statute enacted during President Corazon Aquino's administration mandated land redistribution across both public and private agricultural lands?",
            choices = listOf(
                "RA 6657 (Comprehensive Agrarian Reform Law)",
                "PD 27 (Tenant Emancipation Decree)",
                "RA 3844 (Agricultural Land Reform Code)",
                "RA 8435 (Agriculture and Fisheries Modernization Act)"
            ),
            correctIndex = 0,
            rationale = "CARL (RA 6657) expanded agrarian reform beyond rice and corn lands (PD 27) to cover all public and private agricultural lands regardless of crop.",
            difficulty = QuestionDifficulty.INTERMEDIATE,
            referenceHint = "RA 6657 (CARP)"
        ),
        Question(
            id = "q036",
            domainId = "dom_ph_history",
            topicId = "top_ph_modern",
            stem = "Who served as President of the 1986 Constitutional Commission that drafted the 1987 Philippine Constitution?",
            choices = listOf(
                "Jovito Salonga",
                "Cecilia Munoz-Palma",
                "Ambrosio Padilla",
                "Joaquin Bernas"
            ),
            correctIndex = 1,
            rationale = "Former Supreme Court Justice Cecilia Munoz-Palma chaired the 48-member 1986 Constitutional Commission.",
            difficulty = QuestionDifficulty.BOARD_CHALLENGE,
            referenceHint = "Record of the 1986 Constitutional Commission"
        )
    )
}
