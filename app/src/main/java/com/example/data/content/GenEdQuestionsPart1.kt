package com.example.data.content

import com.example.domain.model.Question
import com.example.domain.model.QuestionDifficulty

object GenEdQuestionsPart1 {
    val questions: List<Question> = listOf(
        // Subject 1: Purposive Communication (top_ge_comm_lit) — 15 items
        Question(
            id = "q_ge01",
            domainId = "dom_gen_ed",
            topicId = "top_ge_comm_lit",
            stem = "Which language register is used in the Preamble of the 1987 Philippine Constitution and national pledges, where wording remains fixed across generations?",
            choices = listOf("Casual register", "Frozen register", "Consultative register", "Intimate register"),
            correctIndex = 1,
            rationale = "Frozen (or static) register uses unchanging ceremonial or legal wording such as constitutions, anthems, and solemn oaths.",
            difficulty = QuestionDifficulty.FOUNDATIONAL,
            referenceHint = "GE.1 Purposive Communication"
        ),
        Question(
            id = "q_ge_comm02",
            domainId = "dom_gen_ed",
            topicId = "top_ge_comm_lit",
            stem = "In Aristotle's rhetorical triangle, a public health doctor citing clinical credentials before explaining vaccine safety appeals primarily to:",
            choices = listOf("Pathos", "Ethos", "Kairos", "Logos"),
            correctIndex = 1,
            rationale = "Ethos persuades an audience by establishing the speaker's credibility, authority, and trustworthiness.",
            difficulty = QuestionDifficulty.FOUNDATIONAL,
            referenceHint = "GE.1 Purposive Communication"
        ),
        Question(
            id = "q_ge_comm03",
            domainId = "dom_gen_ed",
            topicId = "top_ge_comm_lit",
            stem = "A student misunderstands a teacher's feedback because the rubric uses unfamiliar technical jargon. What type of communication barrier occurred?",
            choices = listOf("Physical noise", "Semantic noise", "Physiological noise", "Mechanical noise"),
            correctIndex = 1,
            rationale = "Semantic noise arises when differences in language, vocabulary, or technical jargon obscure the intended meaning.",
            difficulty = QuestionDifficulty.FOUNDATIONAL,
            referenceHint = "GE.1 Purposive Communication"
        ),
        Question(
            id = "q_ge_comm04",
            domainId = "dom_gen_ed",
            topicId = "top_ge_comm_lit",
            stem = "Which communication model emphasizes that sender and receiver overlap through a shared 'field of experience' and exchange roles continuously?",
            choices = listOf("Shannon-Weaver linear model", "Lasswell's one-way formula", "Schramm's interactive/transactional model", "Aristotle's speaker-centered model"),
            correctIndex = 2,
            rationale = "Wilbur Schramm highlighted that communication succeeds when participants share overlapping fields of experience and exchange feedback.",
            difficulty = QuestionDifficulty.INTERMEDIATE,
            referenceHint = "GE.1 Purposive Communication"
        ),
        Question(
            id = "q_ge_comm05",
            domainId = "dom_gen_ed",
            topicId = "top_ge_comm_lit",
            stem = "Which register characterizes a routine consultation between a physician and a patient or a mentor advising an intern?",
            choices = listOf("Intimate", "Consultative", "Frozen", "Oratorical"),
            correctIndex = 1,
            rationale = "Consultative register is semi-formal professional dialogue featuring two-way participation, such as doctor-patient or teacher-student conversations.",
            difficulty = QuestionDifficulty.FOUNDATIONAL,
            referenceHint = "GE.1 Purposive Communication"
        ),
        Question(
            id = "q_ge_comm06",
            domainId = "dom_gen_ed",
            topicId = "top_ge_comm_lit",
            stem = "When evaluating a news article for intercultural bias, noticing that one culture is treated as the default 'normal' standard against which others are judged describes:",
            choices = listOf("Cultural relativism", "Ethnocentrism", "Code-switching", "Pragmatic competence"),
            correctIndex = 1,
            rationale = "Ethnocentrism evaluates other cultures solely through the norms and assumptions of one's own culture.",
            difficulty = QuestionDifficulty.FOUNDATIONAL,
            referenceHint = "GE.1 Purposive Communication"
        ),
        Question(
            id = "q_ge_comm07",
            domainId = "dom_gen_ed",
            topicId = "top_ge_comm_lit",
            stem = "Which part of a formal academic research abstract summarizes the methods, sample, and instruments used?",
            choices = listOf("Rationale", "Methodology", "Recommendations", "Literature gap"),
            correctIndex = 1,
            rationale = "The methodology element of an abstract concisely states the research design, participants, and data-gathering tools.",
            difficulty = QuestionDifficulty.FOUNDATIONAL,
            referenceHint = "GE.1 Academic Writing"
        ),
        Question(
            id = "q_ge_comm08",
            domainId = "dom_gen_ed",
            topicId = "top_ge_comm_lit",
            stem = "In Speech Act Theory (Austin & Searle), saying 'Please close the window because it is raining' performs a request. That intended functional force is the:",
            choices = listOf("Locutionary act", "Illocutionary act", "Perlocutionary act", "Phatic act"),
            correctIndex = 1,
            rationale = "The illocutionary act refers to the speaker's intended communicative purpose (e.g., requesting, promising, apologizing).",
            difficulty = QuestionDifficulty.INTERMEDIATE,
            referenceHint = "GE.1 Pragmatics"
        ),
        Question(
            id = "q_ge_comm09",
            domainId = "dom_gen_ed",
            topicId = "top_ge_comm_lit",
            stem = "In Braj Kachru's Three Concentric Circles of English, the Philippines belongs primarily to which circle due to its colonial history and institutional use of English?",
            choices = listOf("Inner Circle", "Outer Circle", "Expanding Circle", "Marginal Circle"),
            correctIndex = 1,
            rationale = "Outer Circle countries (such as the Philippines, India, and Singapore) use English as an institutionalized second language across law, education, and government.",
            difficulty = QuestionDifficulty.INTERMEDIATE,
            referenceHint = "GE.1 World Englishes"
        ),
        Question(
            id = "q_ge_comm10",
            domainId = "dom_gen_ed",
            topicId = "top_ge_comm_lit",
            stem = "Which cohesive device links sentences cleanly in: 'Field research takes patience. HOWEVER, primary archives reward careful historians'?",
            choices = listOf("Additive conjunction", "Adversative transition", "Temporal marker", "Spatial deixis"),
            correctIndex = 1,
            rationale = "'However' signals contrast between two ideas, functioning as an adversative transitional marker.",
            difficulty = QuestionDifficulty.FOUNDATIONAL,
            referenceHint = "GE.1 Discourse Cohesion"
        ),
        Question(
            id = "q_ge_comm11",
            domainId = "dom_gen_ed",
            topicId = "top_ge_comm_lit",
            stem = "A presenter combines spoken explanation with clean data charts and historical photographs. This communication practice is best described as:",
            choices = listOf("Monolingual delivery", "Multimodal communication", "Intrapersonal reflection", "Glossolalia"),
            correctIndex = 1,
            rationale = "Multimodal communication integrates multiple semiotic modes—linguistic, visual, spatial, and audio—to convey meaning effectively.",
            difficulty = QuestionDifficulty.FOUNDATIONAL,
            referenceHint = "GE.1 Multimodal Literacy"
        ),
        Question(
            id = "q_ge_comm12",
            domainId = "dom_gen_ed",
            topicId = "top_ge_comm_lit",
            stem = "Which sentence correctly observes subject-verb agreement?",
            choices = listOf(
                "Neither the committee chair nor the members was informed.",
                "Each of the student delegates have submitted a brief.",
                "The collection of archival maps is displayed in the hall.",
                "A number of historical artifacts was cataloged yesterday."
            ),
            correctIndex = 2,
            rationale = "The singular head noun 'collection' takes the singular verb 'is'; in 'a number of', plural 'were' is required.",
            difficulty = QuestionDifficulty.INTERMEDIATE,
            referenceHint = "GE.1 Grammar & Usage"
        ),
        Question(
            id = "q_ge_comm13",
            domainId = "dom_gen_ed",
            topicId = "top_ge_comm_lit",
            stem = "What distinguishes paraphrasing from direct quoting in academic writing?",
            choices = listOf(
                "Paraphrasing requires no citation of the original source",
                "Paraphrasing restates the source's idea in the writer's own words and syntax while still citing the author",
                "Paraphrasing only swaps two words using a thesaurus",
                "Paraphrasing must be enclosed in quotation marks"
            ),
            correctIndex = 1,
            rationale = "Authentic paraphrasing expresses the source's meaning in fresh sentence structure and wording and always credits the original author.",
            difficulty = QuestionDifficulty.FOUNDATIONAL,
            referenceHint = "GE.1 Academic Integrity"
        ),
        Question(
            id = "q_ge_comm14",
            domainId = "dom_gen_ed",
            topicId = "top_ge_comm_lit",
            stem = "During an interview, nodding attentively, maintaining appropriate eye contact, and leaning slightly forward demonstrate:",
            choices = listOf("Paralanguage", "Kinesics and active listening", "Chronemics", "Proxemics"),
            correctIndex = 1,
            rationale = "Kinesics covers body movements, posture, and facial expressions that communicate engagement and active listening.",
            difficulty = QuestionDifficulty.FOUNDATIONAL,
            referenceHint = "GE.1 Nonverbal Communication"
        ),
        Question(
            id = "q_ge_comm15",
            domainId = "dom_gen_ed",
            topicId = "top_ge_comm_lit",
            stem = "Which sentence avoids a dangling modifier?",
            choices = listOf(
                "Walking through the museum, the ancient jars amazed the students.",
                "To pass the board exam, consistent review schedules help.",
                "Having verified the census data, the researcher drafted the conclusion.",
                "Exhausted after the drill, the sofa looked inviting."
            ),
            correctIndex = 2,
            rationale = "In option C, the implied subject of 'Having verified the census data' matches the grammatical subject 'the researcher'.",
            difficulty = QuestionDifficulty.BOARD_CHALLENGE,
            referenceHint = "GE.1 Syntax & Clarity"
        ),

        // Subject 2: Malayuning Komunikasyon sa Filipino (top_ge_filipino) — 15 items
        Question(
            id = "q_ge_fil01",
            domainId = "dom_gen_ed",
            topicId = "top_ge_filipino",
            stem = "Ayon sa Artikulo XIV, Seksyon 6 ng 1987 Konstitusyon ng Pilipinas, ano ang pambansang wika ng bansa?",
            choices = listOf("Tagalog", "Pilipino", "Filipino", "Ingles at Tagalog"),
            correctIndex = 2,
            rationale = "Malinaw na nakasaad sa 1987 Konstitusyon (Art. XIV, Sek. 6) na ang wikang pambansa ng Pilipinas ay Filipino.",
            difficulty = QuestionDifficulty.FOUNDATIONAL,
            referenceHint = "GE.2 Konstitusyon at Wika"
        ),
        Question(
            id = "q_ge_fil02",
            domainId = "dom_gen_ed",
            topicId = "top_ge_filipino",
            stem = "Sino ang kinikilalang 'Ama ng Balarilang Tagalog' na sumulat ng Balarila ng Wikang Pambansa?",
            choices = listOf("Manuel L. Quezon", "Lope K. Santos", "Jose Villa Panganiban", "Virgilio Almario"),
            correctIndex = 1,
            rationale = "Si Lope K. Santos ang tinaguriang Ama ng Balarilang Tagalog at may-akda ng Banaag at Sikat.",
            difficulty = QuestionDifficulty.FOUNDATIONAL,
            referenceHint = "GE.2 Kasaysayan ng Wika"
        ),
        Question(
            id = "q_ge_fil03",
            domainId = "dom_gen_ed",
            topicId = "top_ge_filipino",
            stem = "Sa pangungusap na 'Hindi ako ang kumuha ng aklat,' kung nagbago ang kahulugan dahil sa paghinto pagkatapos ng 'Hindi', anong ponemang suprasegmental ang gumagana?",
            choices = listOf("Diin", "Antala o Hinto", "Tono", "Haba"),
            correctIndex = 1,
            rationale = "Ang antala o hinto (juncture) ay saglit na pagtigil sa pagsasalita na nakapagpapalinaw o nakapagpapabago ng kahulugan.",
            difficulty = QuestionDifficulty.FOUNDATIONAL,
            referenceHint = "GE.2 Ponolohiya"
        ),
        Question(
            id = "q_ge_fil04",
            domainId = "dom_gen_ed",
            topicId = "top_ge_filipino",
            stem = "Ang paggamit ng sariling estilo at paraan ng pananalita ng isang brodkaster gaya ni Mike Enriquez o Noli de Castro ay halimbawa ng:",
            choices = listOf("Dayalek", "Sosyolek", "Idyolek", "Pidgin"),
            correctIndex = 2,
            rationale = "Ang idyolek ay ang natatangi o personal na paraan ng pagsasalita ng bawat indibidwal.",
            difficulty = QuestionDifficulty.FOUNDATIONAL,
            referenceHint = "GE.2 Barayti ng Wika"
        ),
        Question(
            id = "q_ge_fil05",
            domainId = "dom_gen_ed",
            topicId = "top_ge_filipino",
            stem = "Aling pagbabagong morpoponemiko ang makikita sa salitang 'pambansa' (mula sa pang- + bansa)?",
            choices = listOf("Metatesis", "Asimilasyong ganap", "Asimilasyong parsyal", "Pagkakaltas ng ponema"),
            correctIndex = 2,
            rationale = "Sa asimilasyong parsyal, ang /ng/ sa pang- ay nagiging /m/ dahil sa kasunod na /b/, kaya nabuo ang 'pambansa' nang nananatili ang salitang-ugat.",
            difficulty = QuestionDifficulty.INTERMEDIATE,
            referenceHint = "GE.2 Morpolohiya"
        ),
        Question(
            id = "q_ge_fil06",
            domainId = "dom_gen_ed",
            topicId = "top_ge_filipino",
            stem = "Alin sa mga sumusunod ang pares minimal na nagpapakita ng pagkakaiba ng kahulugan dahil sa isang ponema?",
            choices = listOf("bahay - tahanan", "pala - bala", "mabilis - matulin", "bata - mag-aaral"),
            correctIndex = 1,
            rationale = "Ang 'pala' at 'bala' ay magkaiba sa isang ponema lamang (/p/ vs /b/) sa magkatulad na kaligiran at may magkaibang kahulugan.",
            difficulty = QuestionDifficulty.INTERMEDIATE,
            referenceHint = "GE.2 Ponolohiya"
        ),
        Question(
            id = "q_ge_fil07",
            domainId = "dom_gen_ed",
            topicId = "top_ge_filipino",
            stem = "Anong tungkulin ng wika ayon kay M.A.K. Halliday ang ginagamit sa pagtatanong at paghahanap ng impormasyon sa pananaliksik?",
            choices = listOf("Instrumental", "Heuristiko", "Regulatori", "Interaksyonal"),
            correctIndex = 1,
            rationale = "Ang tungkuling heuristiko ay ginagamit upang matuto, magtanong, mag-imbestiga, at makakalap ng kaalaman.",
            difficulty = QuestionDifficulty.INTERMEDIATE,
            referenceHint = "GE.2 Tungkulin ng Wika"
        ),
        Question(
            id = "q_ge_fil08",
            domainId = "dom_gen_ed",
            topicId = "top_ge_filipino",
            stem = "Alin ang wastong gamit ng 'nang' sa pangungusap?",
            choices = listOf(
                "Bumili siya nang bagong kwaderno.",
                "Nag-aral siya nang mabuti upang makapasa sa LET.",
                "Kapatid siya nang guro sa Agham Panlipunan.",
                "Punong-puno nang pag-asa ang mga mag-aaral."
            ),
            correctIndex = 1,
            rationale = "Ginagamit ang 'nang' bilang pang-abay na pamamaraan (sumasagot sa tanong na 'paano'), tulad ng 'nang mabuti'.",
            difficulty = QuestionDifficulty.FOUNDATIONAL,
            referenceHint = "GE.2 Wastong Gamit"
        ),
        Question(
            id = "q_ge_fil09",
            domainId = "dom_gen_ed",
            topicId = "top_ge_filipino",
            stem = "Ano ang pokus ng pandiwa sa pangungusap na: 'Ipinangluto ni Tatay ng sinigang ang bagong palayok'?",
            choices = listOf("Pokus sa Tagaganap", "Pokus sa Layon", "Pokus sa Kagamitan (Instrumental)", "Pokus sa Ganapan"),
            correctIndex = 2,
            rationale = "Ang paksa ('ang bagong palayok') ay ginamit na kasangkapan o instrumento sa kilos na 'ipinangluto'.",
            difficulty = QuestionDifficulty.INTERMEDIATE,
            referenceHint = "GE.2 Sintaks"
        ),
        Question(
            id = "q_ge_fil10",
            domainId = "dom_gen_ed",
            topicId = "top_ge_filipino",
            stem = "Aling batas ang lumikha sa Komisyon sa Wikang Filipino (KWF) noong 1991?",
            choices = listOf("Batas Pambansa Blg. 232", "Republic Act 7104", "Executive Order 134", "Proklamasyon Blg. 1041"),
            correctIndex = 1,
            rationale = "Itinatag ng RA 7104 (Agosto 14, 1991) ang Komisyon sa Wikang Filipino bilang tagapagpaunlad ng wikang pambansa at mga katutubong wika.",
            difficulty = QuestionDifficulty.INTERMEDIATE,
            referenceHint = "GE.2 Patakarang Pangwika"
        ),
        Question(
            id = "q_ge_fil11",
            domainId = "dom_gen_ed",
            topicId = "top_ge_filipino",
            stem = "Sa pagsulat ng talumpati, ano ang tawag sa bahaging nag-iiwan ng hamon, buod, o makapangyarihang kaisipan sa mga tagapakinig?",
            choices = listOf("Panimula", "Katawan", "Katapusan o Wakas", "Balangkas"),
            correctIndex = 2,
            rationale = "Ang katapusan ng talumpati ay naglalagom ng pangunahing mensahe at nag-iiwan ng malinaw na panawagan o impresyon.",
            difficulty = QuestionDifficulty.FOUNDATIONAL,
            referenceHint = "GE.2 Retorika"
        ),
        Question(
            id = "q_ge_fil12",
            domainId = "dom_gen_ed",
            topicId = "top_ge_filipino",
            stem = "Anong tayutay ang ginamit sa pahayag na: 'Ang puso niya ay bakal sa katigasan'?",
            choices = listOf("Pagtutulad (Simile)", "Pagwawangis (Metaphor)", "Pagsasatao (Personification)", "Pagmamalabis (Hyperbole)"),
            correctIndex = 1,
            rationale = "Tahasang inihahambing ang puso sa bakal nang walang ginagamit na salitang panulad gaya ng 'tulad ng' o 'parang'.",
            difficulty = QuestionDifficulty.FOUNDATIONAL,
            referenceHint = "GE.2 Tayutay"
        ),
        Question(
            id = "q_ge_fil13",
            domainId = "dom_gen_ed",
            topicId = "top_ge_filipino",
            stem = "Alin sa mga sumusunod ang di-pormal na antas ng wika na karaniwang ginagamit sa kalye o kabataan?",
            choices = listOf("Pampanitikan", "Balbal", "Pambansa", "Teknikal"),
            correctIndex = 1,
            rationale = "Ang balbal (slang) ang pinakamababang antas ng wikang impormal na madalas umuusbong sa usapang kalye at pop culture.",
            difficulty = QuestionDifficulty.FOUNDATIONAL,
            referenceHint = "GE.2 Antas ng Wika"
        ),
        Question(
            id = "q_ge_fil14",
            domainId = "dom_gen_ed",
            topicId = "top_ge_filipino",
            stem = "Kung si Pangulong Manuel L. Quezon ang nagproklama sa Tagalog bilang batayan ng Wikang Pambansa noong 1937, anong kautusan ang nilagdaan niya?",
            choices = listOf("Executive Order No. 134", "Executive Order No. 210", "Batas Komonwelt Blg. 570", "Kautusang Pangkagawaran Blg. 7"),
            correctIndex = 0,
            rationale = "Sa pamamagitan ng Executive Order No. 134 (Disyembre 30, 1937), ipinahayag ni Quezon na Tagalog ang saligan ng wikang pambansa.",
            difficulty = QuestionDifficulty.BOARD_CHALLENGE,
            referenceHint = "GE.2 Kasaysayan ng Wika"
        ),
        Question(
            id = "q_ge_fil15",
            domainId = "dom_gen_ed",
            topicId = "top_ge_filipino",
            stem = "Aling pangungusap ang gumagamit ng wastong ayos ng mga salitang 'din' at 'rin'?",
            choices = listOf(
                "Sasama din ako sa pulong mamaya.",
                "Magbabasa rin siya ng Konstitusyon bukas.",
                "Dumating rin ang mga delegadong guro.",
                "Kumain din ng prutas ang bata sa paaralan."
            ),
            correctIndex = 1,
            rationale = "Ginagamit ang 'rin' kapag nagtatapos sa patinig o malapatinig (/w/, /y/) ang sinusundang salita, gaya ng 'Magbabasa rin'.",
            difficulty = QuestionDifficulty.FOUNDATIONAL,
            referenceHint = "GE.2 Ortograpiya"
        ),

        // Subject 3: Philippine & World Literature (top_ge_lit) — 15 items
        Question(
            id = "q_ge02",
            domainId = "dom_gen_ed",
            topicId = "top_ge_lit",
            stem = "Which landmark 1925 short story by Paz Marquez Benitez is widely recognized as the first modern Filipino short story in English?",
            choices = listOf("Footnote to Youth", "Dead Stars", "How My Brother Leon Brought Home a Wife", "May Day Eve"),
            correctIndex = 1,
            rationale = "Published in 1925 in the Philippine Herald, 'Dead Stars' marked the maturity of Philippine fiction in English.",
            difficulty = QuestionDifficulty.FOUNDATIONAL,
            referenceHint = "GE.3 Philippine Literature"
        ),
        Question(
            id = "q_ge_lit02",
            domainId = "dom_gen_ed",
            topicId = "top_ge_lit",
            stem = "Which Filipino National Artist for Literature wrote 'Footnote to Youth' and pioneered comma poetry under the pen name Doveglion?",
            choices = listOf("Nick Joaquin", "Jose Garcia Villa", "N.V.M. Gonzalez", "Bienvenido Santos"),
            correctIndex = 1,
            rationale = "Jose Garcia Villa ('Doveglion') championed comma poems and wrote the classic cautionary tale 'Footnote to Youth'.",
            difficulty = QuestionDifficulty.FOUNDATIONAL,
            referenceHint = "GE.3 Philippine Literature"
        ),
        Question(
            id = "q_ge_lit03",
            domainId = "dom_gen_ed",
            topicId = "top_ge_lit",
            stem = "Which UNESCO-proclaimed Masterpiece of Oral Heritage is chanted by Ifugao women during rice harvests and wakes?",
            choices = listOf("Biag ni Lam-ang", "Hudhud", "Hinilawod", "Ibalon"),
            correctIndex = 1,
            rationale = "The Ifugao Hudhud chants narrate heroic and ancestral traditions and were inscribed by UNESCO as Intangible Cultural Heritage.",
            difficulty = QuestionDifficulty.FOUNDATIONAL,
            referenceHint = "GE.3 Regional Epics"
        ),
        Question(
            id = "q_ge_lit04",
            domainId = "dom_gen_ed",
            topicId = "top_ge_lit",
            stem = "In Manuel Arguilla's 'How My Brother Leon Brought Home a Wife,' why does Baldo take Maria and Leon along the Waig route instead of the Camino Real?",
            choices = listOf(
                "The Camino Real was flooded by monsoon rains",
                "His father wanted to test whether city-bred Maria could adapt gracefully to rural Ilocano life",
                "Baldo forgot the way back to Nagrebcan",
                "Labang refused to pull the cart on paved roads"
            ),
            correctIndex = 1,
            rationale = "Taking the rugged Waig riverbed quietly tested Maria's character, humility, and acceptance of Leon's rural family life.",
            difficulty = QuestionDifficulty.INTERMEDIATE,
            referenceHint = "GE.3 Philippine Short Fiction"
        ),
        Question(
            id = "q_ge_lit05",
            domainId = "dom_gen_ed",
            topicId = "top_ge_lit",
            stem = "Which five-novel sequence by F. Sionil Jose traces generations of Filipino social inequality from Spanish colonialism to post-war Manila?",
            choices = listOf("The Rosales Saga", "The Bamboo Dancers", "Ginto ang Kayumangging Lupa", "Banaag at Sikat"),
            correctIndex = 0,
            rationale = "F. Sionil Jose's Rosales Saga (Po-on, Tree, My Brother My Executioner, The Pretenders, Mass) chronicles agrarian struggle and moral compromise.",
            difficulty = QuestionDifficulty.INTERMEDIATE,
            referenceHint = "GE.3 Philippine Novels"
        ),
        Question(
            id = "q_ge_lit06",
            domainId = "dom_gen_ed",
            topicId = "top_ge_lit",
            stem = "Who is the Ilocano poet credited with compiling 'Biag ni Lam-ang' in written form during the 17th century?",
            choices = listOf("Pedro Bukaneg", "Francisco Balagtas", "Leona Florentino", "Modesto de Castro"),
            correctIndex = 0,
            rationale = "Blind Ilocano poet Pedro Bukaneg is traditionally celebrated as the Father of Ilocano Literature associated with 'Biag ni Lam-ang'.",
            difficulty = QuestionDifficulty.FOUNDATIONAL,
            referenceHint = "GE.3 Regional Literature"
        ),
        Question(
            id = "q_ge_lit07",
            domainId = "dom_gen_ed",
            topicId = "top_ge_lit",
            stem = "In 'Florante at Laura,' why did Francisco Balagtas set the narrative in the fictional kingdom of Albania rather than the Philippines?",
            choices = listOf(
                "He knew nothing about Philippine geography",
                "To evade Spanish colonial censorship while critiquing tyranny and injustice",
                "To fulfill an official decree from the Governor-General",
                "Because Albania was a Spanish colony in Asia"
            ),
            correctIndex = 1,
            rationale = "Using European awit conventions and an Albanian setting allowed Balagtas to disguise his allegory against colonial oppression.",
            difficulty = QuestionDifficulty.FOUNDATIONAL,
            referenceHint = "GE.3 Spanish-Era Literature"
        ),
        Question(
            id = "q_ge_lit08",
            domainId = "dom_gen_ed",
            topicId = "top_ge_lit",
            stem = "Which Japanese poetic form follows a strict 5-7-5 syllable pattern and traditionally includes a seasonal word (kigo)?",
            choices = listOf("Tanka", "Haiku", "Tanaga", "Sonnet"),
            correctIndex = 1,
            rationale = "A traditional haiku has 17 morae/syllables arranged in 5-7-5 lines and evokes nature via a kigo; tanka uses 5-7-5-7-7.",
            difficulty = QuestionDifficulty.FOUNDATIONAL,
            referenceHint = "GE.3 World Literature"
        ),
        Question(
            id = "q_ge_lit09",
            domainId = "dom_gen_ed",
            topicId = "top_ge_lit",
            stem = "In Homer's 'Odyssey,' what clever alias does Odysseus give the Cyclops Polyphemus so the giant's neighbors will not come to his aid?",
            choices = listOf("Achilles", "Nobody", "Telemachus", "Poseidon"),
            correctIndex = 1,
            rationale = "By calling himself 'Nobody,' Odysseus tricks Polyphemus into shouting that 'Nobody' is hurting him, preventing rescue.",
            difficulty = QuestionDifficulty.FOUNDATIONAL,
            referenceHint = "GE.3 Classical Epics"
        ),
        Question(
            id = "q_ge_lit10",
            domainId = "dom_gen_ed",
            topicId = "top_ge_lit",
            stem = "Which Nigerian author wrote 'Things Fall Apart' (1958) to portray Igbo society and the disruptive impact of European colonialism from an African perspective?",
            choices = listOf("Wole Soyinka", "Chinua Achebe", "Ngugi wa Thiong'o", "Nadine Gordimer"),
            correctIndex = 1,
            rationale = "Chinua Achebe's 'Things Fall Apart' centers on Okonkwo and the Igbo community of Umuofia as a direct response to Eurocentric fiction.",
            difficulty = QuestionDifficulty.INTERMEDIATE,
            referenceHint = "GE.3 Afro-Asian Literature"
        ),
        Question(
            id = "q_ge_lit11",
            domainId = "dom_gen_ed",
            topicId = "top_ge_lit",
            stem = "Which Filipino poet and dramatist wrote the poignant short story 'Scent of Apples' depicting the loneliness of pre-war Filipino immigrants in America?",
            choices = listOf("Carlos Bulosan", "Bienvenido Santos", "Alejandro Roces", "Kerima Polotan Tuvera"),
            correctIndex = 1,
            rationale = "Bienvenido Santos captured the exile and nostalgia of Filipino old-timers in 'Scent of Apples'; Carlos Bulosan wrote 'America Is in the Heart'.",
            difficulty = QuestionDifficulty.INTERMEDIATE,
            referenceHint = "GE.3 Diaspora Literature"
        ),
        Question(
            id = "q_ge_lit12",
            domainId = "dom_gen_ed",
            topicId = "top_ge_lit",
            stem = "Which literary criticism lens examines class struggle, economic power, and exploitation within a text?",
            choices = listOf("Formalism", "Marxist criticism", "Reader-response criticism", "Mythological criticism"),
            correctIndex = 1,
            rationale = "Marxist literary theory analyzes how socioeconomic class relations, ideology, and material wealth shape characters and conflict.",
            difficulty = QuestionDifficulty.FOUNDATIONAL,
            referenceHint = "GE.3 Literary Theory"
        ),
        Question(
            id = "q_ge_lit13",
            domainId = "dom_gen_ed",
            topicId = "top_ge_lit",
            stem = "Who authored 'The Woman Who Had Two Navels' and 'A Portrait of the Artist as Filipino'?",
            choices = listOf("Edith Tiempo", "Nick Joaquin", "Amador Daguio", "Estrella Alfon"),
            correctIndex = 1,
            rationale = "Nick Joaquin (Quijano de Manila) explored Philippine historical memory and cultural hybridity in those landmark works.",
            difficulty = QuestionDifficulty.FOUNDATIONAL,
            referenceHint = "GE.3 Philippine Literature"
        ),
        Question(
            id = "q_ge_lit14",
            domainId = "dom_gen_ed",
            topicId = "top_ge_lit",
            stem = "In Shakespeare's 'Macbeth,' the witches' prophecies and Lady Macbeth's ambition drive Macbeth toward moral ruin. In classical tragedy, Macbeth's fatal flaw (excessive ambition) is called:",
            choices = listOf("Catharsis", "Hamartia", "Anagnorisis", "Deus ex machina"),
            correctIndex = 1,
            rationale = "Hamartia is the tragic hero's fatal flaw or error in judgment that precipitates their downfall.",
            difficulty = QuestionDifficulty.INTERMEDIATE,
            referenceHint = "GE.3 Drama & Tragedy"
        ),
        Question(
            id = "q_ge_lit15",
            domainId = "dom_gen_ed",
            topicId = "top_ge_lit",
            stem = "Which 19th-century Ilocana poet is celebrated as the 'Mother of Philippine Women's Literature'?",
            choices = listOf("Magdalena Jalandoni", "Leona Florentino", "Gregoria de Jesus", "Gliceria Marella"),
            correctIndex = 1,
            rationale = "Leona Florentino of Vigan wrote lyrical poems in Ilocano and Spanish that were exhibited in Paris and Madrid in the late 1880s.",
            difficulty = QuestionDifficulty.BOARD_CHALLENGE,
            referenceHint = "GE.3 Women Writers"
        )
    )
}
