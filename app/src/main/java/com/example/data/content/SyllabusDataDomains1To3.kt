package com.example.data.content

import com.example.domain.model.KeyTerm
import com.example.domain.model.NoteSection
import com.example.domain.model.StudyNoteContent
import com.example.domain.model.SyllabusDomain
import com.example.domain.model.SyllabusTopic

object SyllabusDataDomains1To3 {
    val domains: List<SyllabusDomain> = listOf(
        SyllabusDomain(
            id = "dom_foundations",
            code = "D1",
            title = "Foundations, Trends & Pedagogy in Social Studies",
            shortTitle = "Foundations & Teaching",
            tosWeightPercent = 12,
            description = "Nature of Social Studies, MATATAG & K-12 Araling Panlipunan frameworks, research methods, and authentic assessment.",
            topics = listOf(
                SyllabusTopic(
                    id = "top_fnd_nature",
                    domainId = "dom_foundations",
                    code = "1.1",
                    title = "Nature, Scope & Curriculum Frameworks",
                    summary = "Evolution of Social Studies from NCSS integrative goals to the Philippine K-12 and MATATAG Araling Panlipunan curriculum.",
                    estimatedMinutes = 12,
                    studyNotes = StudyNoteContent(
                        overview = "Social Studies integrates the social sciences and humanities to promote civic competence. In the Philippines, Araling Panlipunan uses a spiral progression approach anchored on developing a 'mapanuri, mapagmuni, responsable, produktibo, makakalikasan, makatao, at makabansa' citizen.",
                        sections = listOf(
                            NoteSection(
                                heading = "NCSS & Core Perspectives",
                                bulletPoints = listOf(
                                    "Citizenship Transmission: Passing down shared democratic heritage, civic duties, and constitutional ideals.",
                                    "Social Science Approach: Training learners to think like historians, economists, geographers, and sociologists using inquiry.",
                                    "Reflective Inquiry: Engaging learners in analyzing value conflicts and controversial public issues (John Dewey & Shirley Engle)."
                                )
                            ),
                            NoteSection(
                                heading = "Philippine Araling Panlipunan Themes",
                                bulletPoints = listOf(
                                    "Tao, Lipunan at Kapaligiran; Panahon, Pagpapatuloy at Pagbabago; Kultura, Pagkakakilanlan at Pagkabansa.",
                                    "Karapatan, Pananagutan at Pagkamamamayan; Kapangyarihan, Awtoridad at Pamamahala.",
                                    "Produksyon, Distribusyon at Pagkonsumo; Ugnayang Panrehiyon at Pandaigdig."
                                )
                            )
                        )
                    ),
                    keyTerms = listOf(
                        KeyTerm("Civic Competence", "The knowledge, intellectual processes, and democratic dispositions required of students to be active, engaged citizens."),
                        KeyTerm("Spiral Progression", "Revisiting foundational concepts across grade levels with increasing depth and analytical complexity."),
                        KeyTerm("Integrative Approach", "Blending history, geography, civics, economics, and culture around unifying civic themes.")
                    ),
                    boardTips = listOf(
                        "When a LET question asks for the ultimate goal of Araling Panlipunan, look for 'civic competence' or 'pagiging mabuting mamamayan'.",
                        "Distinguish Reflective Inquiry (problem-solving social issues) from Citizenship Transmission (inculcating core heritage/values)."
                    )
                ),
                SyllabusTopic(
                    id = "top_fnd_research",
                    domainId = "dom_foundations",
                    code = "1.2",
                    title = "Social Science Research & Historiography",
                    summary = "Quantitative vs. qualitative designs, ethnographic fieldwork, historical criticism (external & internal), and primary sources.",
                    estimatedMinutes = 14,
                    studyNotes = StudyNoteContent(
                        overview = "Social Studies educators evaluate evidence rigorously. In historical research, external criticism checks authenticity of the source, whereas internal criticism tests the credibility and accuracy of its content.",
                        sections = listOf(
                            NoteSection(
                                heading = "Historical Criticism",
                                bulletPoints = listOf(
                                    "External Criticism (Authenticity): Examines paper age, ink, handwriting, provenance, and anachronisms to verify a document is not forged.",
                                    "Internal Criticism (Credibility): Evaluates author bias, eyewitness proximity, corroboration, and consistency of claims.",
                                    "Primary vs. Secondary Sources: Diaries, treaties, artifacts, and census records are primary; textbooks and biographies are secondary."
                                )
                            ),
                            NoteSection(
                                heading = "Qualitative & Quantitative Designs",
                                bulletPoints = listOf(
                                    "Ethnography: Immersive participant observation studying a cultural group's norms and lived meanings.",
                                    "Phenomenology: Exploring the essence of lived human experiences around a shared event.",
                                    "Correlational vs. Experimental: Correlational measures association without manipulation; experimental tests causation with control groups."
                                )
                            )
                        )
                    ),
                    keyTerms = listOf(
                        KeyTerm("External Criticism", "Testing the physical genuineness and authorship of a historical artifact or document."),
                        KeyTerm("Internal Criticism", "Evaluating the truthfulness, bias, and reliability of the statements inside a verified source."),
                        KeyTerm("Triangulation", "Using multiple methods, sources, or investigators to cross-check findings and strengthen validity.")
                    ),
                    boardTips = listOf(
                        "Remember the mnemonic: EXternal = EXterior/physical genuineness; INternal = INformation/meaning credibility.",
                        "William Henry Scott's debunking of the Code of Kalantiaw is the classic Philippine example of historical criticism."
                    )
                ),
                SyllabusTopic(
                    id = "top_fnd_pedagogy",
                    domainId = "dom_foundations",
                    code = "1.3",
                    title = "Instructional Strategies & Authentic Assessment",
                    summary = "Inquiry-based learning, role-play, issue-centered instruction, graphic organizers, and performance-based rubrics.",
                    estimatedMinutes = 11,
                    studyNotes = StudyNoteContent(
                        overview = "Effective Social Studies teaching moves away from rote memorization of dates toward concept attainment, document-based inquiry, civic simulations, and performance tasks.",
                        sections = listOf(
                            NoteSection(
                                heading = "High-Impact Strategies",
                                bulletPoints = listOf(
                                    "Jurisprudential Inquiry (Oliver & Shaver): Students examine legal/ethical dilemmas using constitutional principles and structured debate.",
                                    "Document-Based Question (DBQ): Analyzing primary excerpts, political cartoons, and maps to construct historical arguments.",
                                    "Graphic Organizers: Timelines for chronology, Venn diagrams for compare-contrast, Cause-Effect fishbone maps."
                                )
                            ),
                            NoteSection(
                                heading = "Assessment in Social Studies",
                                bulletPoints = listOf(
                                    "Authentic Assessment: Mock trials, community action plans, policy briefs, and portfolio reflections.",
                                    "Holistic vs. Analytic Rubrics: Analytic breaks down criteria (e.g., evidence, reasoning, clarity) for diagnostic feedback."
                                )
                            )
                        )
                    ),
                    keyTerms = listOf(
                        KeyTerm("Jurisprudential Inquiry", "Teaching model where students analyze public policy controversies through legal and ethical reasoning."),
                        KeyTerm("Analytic Rubric", "Scoring tool that evaluates separate dimensions of a performance task individually.")
                    ),
                    boardTips = listOf(
                        "If a scenario shows students analyzing conflicting primary sources to form a thesis, choose 'Historical Inquiry / DBQ' over lecture.",
                        "Role-playing a Senate hearing or Barangay assembly builds civic empathy and procedural knowledge simultaneously."
                    )
                )
            )
        ),
        SyllabusDomain(
            id = "dom_ph_history",
            code = "D2",
            title = "Philippine History, Government & Constitution",
            shortTitle = "PH History & Gov",
            tosWeightPercent = 24,
            description = "Pre-colonial societies through contemporary republics, plus the 1987 Constitution, governance, and agrarian/local laws.",
            topics = listOf(
                SyllabusTopic(
                    id = "top_ph_precolonial",
                    domainId = "dom_ph_history",
                    code = "2.1",
                    title = "Pre-Colonial Philippines & Maritime Networks",
                    summary = "Barangay governance, social stratification, Babaylan leadership, Laguna Copperplate Inscription, and Mindanao sultanates.",
                    estimatedMinutes = 15,
                    studyNotes = StudyNoteContent(
                        overview = "Long before 1521, Philippine communities were interconnected via maritime trade with China, Champa, Srivijaya, and Majapahit. Society centered on the barangay (30–100 families) led by a Datu, while Sulu and Maguindanao established centralized Islamic sultanates.",
                        sections = listOf(
                            NoteSection(
                                heading = "Social Structure & Governance",
                                bulletPoints = listOf(
                                    "Tagalog Classes: Maginoo (nobles/datu), Maharlika (warrior-freemen), Timawa (commoners in Visayas), Alipin (Namamahay with property vs. Saguiguilid living in master's household).",
                                    "Visayan Classes: Datu, Timawa, Oripun (tumataban, tumarampuk, ayuey).",
                                    "Spiritual & Cultural Leadership: Babaylan (Visayas) / Catalonan (Tagalog) were predominantly female shamans, healers, and keepers of oral lore."
                                )
                            ),
                            NoteSection(
                                heading = "Early Records & Sultanates",
                                bulletPoints = listOf(
                                    "Laguna Copperplate Inscription (900 CE / Saka 822): Oldest known written document in the Philippines, written in Kawi script recording debt acquittal.",
                                    "Sultanate of Sulu (c. 1450): Founded by Sharif ul-Hashim (Abu Bakr), organizing governance under the Ruma Bichara council.",
                                    "Sultanate of Maguindanao: Consolidated by Sharif Muhammad Kabungsuan in the early 16th century."
                                )
                            )
                        )
                    ),
                    keyTerms = listOf(
                        KeyTerm("Sanduguan", "Blood compact ritual sealing friendship, alliance, or peace between datus or foreign leaders."),
                        KeyTerm("Aliping Namamahay", "Dependent class owning their own house and serving the master seasonally or through harvest shares."),
                        KeyTerm("Laguna Copperplate", "900 CE Kawi-script metal plate proving early legal literacy and Southeast Asian diplomatic ties.")
                    ),
                    boardTips = listOf(
                        "Distinguish Aliping Namamahay (has own house/property, cannot be sold) from Aliping Saguiguilid (household dependent).",
                        "Never confuse Sulu's founder (Sharif ul-Hashim / Abu Bakr) with Maguindanao's (Sharif Kabungsuan) or the earlier missionary Makhdum Karim."
                    )
                ),
                SyllabusTopic(
                    id = "top_ph_spanish_rev",
                    domainId = "dom_ph_history",
                    code = "2.2",
                    title = "Spanish Rule, Propaganda & the 1896 Revolution",
                    summary = "Reduccion, Galleon Trade, secularization, Cavite Mutiny, La Solidaridad, Katipunan, and the Malolos Republic.",
                    estimatedMinutes = 18,
                    studyNotes = StudyNoteContent(
                        overview = "Spanish colonization reshaped settlement via reduccion ('bajo el son de la campana') and economic extraction via polo y servicio, vandala, and the Manila-Acapulco Galleon Trade (1565–1815). Rising ilustrado consciousness and grassroots Katipunan mobilization culminated in Asia's first constitutional republic.",
                        sections = listOf(
                            NoteSection(
                                heading = "Colonial Institutions",
                                bulletPoints = listOf(
                                    "Reduccion: Resettling scattered barangays into compact pueblos around the church plaza.",
                                    "Encomienda & Tribute: Royal grant to collect tribute (replaced later by direct taxation and cedula personal in 1884).",
                                    "Polo y Servicio: 40-day forced labor (reduced to 15 days in 1884) for men aged 16–60; exemption paid via falla."
                                )
                            ),
                            NoteSection(
                                heading = "Propaganda to Malolos Republic",
                                bulletPoints = listOf(
                                    "1872 Watershed: Cavite Mutiny & execution of GOMBURZA (Gomez, Burgos, Zamora) awakened Filipino nationalism.",
                                    "Propaganda Movement: Reformist, assimilationist campaign in Spain via La Solidaridad (Lopez Jaena, M.H. del Pilar, Jose Rizal).",
                                    "Katipunan (KKK, July 7, 1892): Founded by Bonifacio, Plata, Diwa, Diaz, Arellano; Emilio Jacinto wrote the Kartilya ng Katipunan.",
                                    "First Philippine Republic: Declaration of Independence in Kawit (June 12, 1898); Malolos Congress drafted the 1899 Constitution under Felipe Calderon."
                                )
                            )
                        )
                    ),
                    keyTerms = listOf(
                        KeyTerm("Secularization", "Movement led by Fr. Pedro Pelaez and Fr. Jose Burgos to transfer parishes from Spanish friars to Filipino secular priests."),
                        KeyTerm("Kartilya ng Katipunan", "Moral and civic primer of the KKK authored by Emilio Jacinto ('Brains of the Katipunan')."),
                        KeyTerm("Pact of Biak-na-Bato", "1897 truce mediated by Pedro Paterno between Aguinaldo and Governor-General Primo de Rivera.")
                    ),
                    boardTips = listOf(
                        "Distinguish Propaganda goals (assimilation as a province of Spain, representation in Cortes) from Katipunan goals (total separation/independence).",
                        "Apolinario Mabini is 'Brains of the Revolution' (El Verdadero Decalogo), while Emilio Jacinto is 'Brains of the Katipunan'."
                    )
                ),
                SyllabusTopic(
                    id = "top_ph_modern",
                    domainId = "dom_ph_history",
                    code = "2.3",
                    title = "American Era, Commonwealth, WWII & Contemporary Republics",
                    summary = "Benevolent Assimilation, Jones Law, Tydings-McDuffie, Commonwealth, Japanese Occupation, Martial Law & EDSA People Power.",
                    estimatedMinutes = 16,
                    studyNotes = StudyNoteContent(
                        overview = "Following the Treaty of Paris (1898) and the Philippine-American War, the US established civil government via the Schurman & Taft Commissions, gradual Filipinization (Jones Law 1916), and the 10-year Commonwealth transition under Manuel L. Quezon.",
                        sections = listOf(
                            NoteSection(
                                heading = "Transition to Independence & War",
                                bulletPoints = listOf(
                                    "Philippine Organic Act (1902): Created the bicameral system with an elected Philippine Assembly (1907).",
                                    "Jones Law (1916): Promised independence once a stable government was established; created an all-Filipino Senate.",
                                    "Tydings-McDuffie Act (1934): Established the 10-year Commonwealth (1935 Constitution, Claro M. Recto as Convention President).",
                                    "Japanese Occupation (1942–1945): Second Republic under Jose P. Laurel; HUKBALAHAP guerrilla resistance led by Luis Taruc."
                                )
                            ),
                            NoteSection(
                                heading = "Post-War Republic to Contemporary Era",
                                bulletPoints = listOf(
                                    "July 4, 1946: Third Republic inaugurated under Manuel Roxas; marked by Bell Trade Act (Parity Rights) and US Military Bases Agreement.",
                                    "Proclamation 1081 (Sept 21, 1972): Placed the Philippines under Martial Law; 1973 Constitution shifted toward parliamentary-authoritarian rule.",
                                    "1986 EDSA People Power: Peaceful civic uprising restoring democracy under Corazon Aquino and the 1987 Freedom/Constitutional framework."
                                )
                            )
                        )
                    ),
                    keyTerms = listOf(
                        KeyTerm("Parity Rights", "1946 amendment granting US citizens equal rights with Filipinos to exploit Philippine natural resources."),
                        KeyTerm("Filipino First Policy", "President Carlos P. Garcia's nationalist economic policy prioritizing Filipino-owned enterprises."),
                        KeyTerm("EDSA People Power", "1986 non-violent revolution that toppled authoritarian rule and restored constitutional democracy.")
                    ),
                    boardTips = listOf(
                        "Match Presidents to signature laws: Magsaysay (NARRA, Golden Age of Barrios), Macapagal (Agricultural Land Reform Code RA 3844 & June 12 Independence Day change), Ramos (Philippines 2000 & Social Reform Agenda)."
                    )
                ),
                SyllabusTopic(
                    id = "top_ph_consti",
                    domainId = "dom_ph_history",
                    code = "2.4",
                    title = "1987 Constitution, Governance & Special Laws",
                    summary = "Bill of Rights, Three Branches, Checks and Balances, Constitutional Commissions, RA 7160 (LGC), and CARL.",
                    estimatedMinutes = 17,
                    studyNotes = StudyNoteContent(
                        overview = "The 1987 Constitution (ratified Feb 2, 1987; drafted by the 1986 Constitutional Commission headed by Cecilia Munoz-Palma) safeguards democratic checks and balances, social justice, and human rights.",
                        sections = listOf(
                            NoteSection(
                                heading = "Core Constitutional Architecture",
                                bulletPoints = listOf(
                                    "Article II (State Principles): Civilian supremacy over the military; independent foreign policy; nuclear-free principle.",
                                    "Article III (Bill of Rights): Due process, equal protection, Miranda rights (Sec. 12), writ of habeas corpus, freedom of speech & press.",
                                    "Article VI–VIII (Separation of Powers): Bicameral Congress (24 Senators, District & Party-List Reps), President (single 6-year term), Supreme Court (15 Justices with judicial review)."
                                )
                            ),
                            NoteSection(
                                heading = "Constitutional Commissions & Key Statutes",
                                bulletPoints = listOf(
                                    "Three Independent Commissions (Art. IX): CSC (Civil Service), COMELEC (Elections), COA (Audit).",
                                    "Local Government Code of 1991 (RA 7160): Devolution of basic services and National Tax Allotment (formerly IRA) to LGUs.",
                                    "CARL (RA 6657): Comprehensive Agrarian Reform Law enacted under Corazon Aquino."
                                )
                            )
                        )
                    ),
                    keyTerms = listOf(
                        KeyTerm("Writ of Amparo", "Protective judicial remedy available to any person whose right to life, liberty, and security is violated or threatened."),
                        KeyTerm("Writ of Habeas Data", "Remedy protecting a person's right to privacy in life, liberty, or security regarding unlawfully gathered data."),
                        KeyTerm("Party-List System", "Constitutional mechanism allocating 20% of House seats to marginalized and underrepresented sectors.")
                    ),
                    boardTips = listOf(
                        "Memorize the 3 Inherent Powers of the State: Police Power (public welfare), Eminent Domain (taking private property for public use with just compensation), and Taxation.",
                        "Remember: Impeachment is initiated by the House of Representatives (1/3 vote) and tried by the Senate (2/3 vote to convict)."
                    )
                )
            )
        ),
        SyllabusDomain(
            id = "dom_world_history",
            code = "D3",
            title = "Asian & World History and Civilizations",
            shortTitle = "Asian & World History",
            tosWeightPercent = 18,
            description = "River valley cradles, Classical Antiquity, Medieval to Modern revolutions, Asian empires, Cold War, and ASEAN.",
            topics = listOf(
                SyllabusTopic(
                    id = "top_wh_ancient",
                    domainId = "dom_world_history",
                    code = "3.1",
                    title = "River Valley & Classical Civilizations",
                    summary = "Mesopotamia, Egypt, Indus, Shang China, Classical Greece & Rome, and enduring contributions to law, science, and governance.",
                    estimatedMinutes = 14,
                    studyNotes = StudyNoteContent(
                        overview = "Early civilizations flourished along fertile river valleys where irrigation fostered agricultural surplus, urbanization, specialized labor, and written law codes.",
                        sections = listOf(
                            NoteSection(
                                heading = "Four Cradles of Civilization",
                                bulletPoints = listOf(
                                    "Mesopotamia (Tigris-Euphrates): Sumerians invented cuneiform, the wheel, and ziggurats; Babylonians produced the Code of Hammurabi ('lex talionis').",
                                    "Egypt (Nile): Unified under pharaohs; hieroglyphics, papyrus, solar calendar, and monumental pyramids.",
                                    "Indus Valley (Indus River): Mohenjo-Daro & Harappa featured advanced urban grid planning and drainage systems.",
                                    "China (Huang He / Yellow River): Shang oracle bones; Zhou introduced the Mandate of Heaven (Tianming)."
                                )
                            ),
                            NoteSection(
                                heading = "Classical Mediterranean",
                                bulletPoints = listOf(
                                    "Greece: Athens pioneered direct democracy (Pericles) and philosophy (Socrates, Plato, Aristotle); Sparta built a militaristic oligarchy.",
                                    "Rome: Republic introduced representative institutions, Twelve Tables of Roman Law, engineering (aqueducts), and Pax Romana."
                                )
                            )
                        )
                    ),
                    keyTerms = listOf(
                        KeyTerm("Mandate of Heaven", "Zhou doctrine asserting that a ruler's legitimacy depends on moral virtue and just governance."),
                        KeyTerm("Code of Hammurabi", "Ancient Babylonian legal code famous for written, class-stratified retributive justice."),
                        KeyTerm("Hellenism", "Fusion of Greek, Persian, Egyptian, and Indian cultures spread by Alexander the Great's conquests.")
                    ),
                    boardTips = listOf(
                        "Connect inventions cleanly: Sumerians = Cuneiform/Wheel; Phoenicians = Alphabet/Purple Dye; Lydians = Coined Money.",
                        "In Roman law, the 'Twelve Tables' were the first written codification protecting plebeians from arbitrary patrician rulings."
                    )
                ),
                SyllabusTopic(
                    id = "top_wh_modern",
                    domainId = "dom_world_history",
                    code = "3.2",
                    title = "Renaissance, Revolutions & Global Conflicts",
                    summary = "Humanism, Reformation, Scientific Revolution, Enlightenment, Industrialization, WWI/WWII, and the Cold War.",
                    estimatedMinutes = 15,
                    studyNotes = StudyNoteContent(
                        overview = "Between 1350 and 1991, Europe and the wider world shifted from feudal agrarian orders toward secular humanism, constitutional republics, industrial capitalism, total wars, and ideological bipolarity.",
                        sections = listOf(
                            NoteSection(
                                heading = "Intellectual & Political Shifts",
                                bulletPoints = listOf(
                                    "Renaissance: Revival of Greco-Roman classics in Italy (Petrarch, Da Vinci, Michelangelo); shift toward secular humanism.",
                                    "Reformation: Martin Luther's 95 Theses (1517) challenged indulgences, sparking Protestantism and the Catholic Counter-Reformation.",
                                    "Enlightenment: Locke (natural rights), Montesquieu (separation of powers), Rousseau (social contract), Voltaire (free speech)."
                                )
                            ),
                            NoteSection(
                                heading = "Industrialization to Cold War",
                                bulletPoints = listOf(
                                    "Industrial Revolution: Began in Britain due to coal/iron, enclosure movement, capital, and steam power (James Watt).",
                                    "WWI (1914–1918): Driven by MAIN causes (Militarism, Alliances, Imperialism, Nationalism); ended by Treaty of Versailles.",
                                    "Cold War (1947–1991): US-led NATO vs. Soviet-led Warsaw Pact; proxy wars in Korea & Vietnam; ended with USSR dissolution."
                                )
                            )
                        )
                    ),
                    keyTerms = listOf(
                        KeyTerm("Mercantilism", "Early modern economic doctrine measuring national wealth by bullion reserves and favorable trade balance."),
                        KeyTerm("Separation of Powers", "Montesquieu's model dividing government into legislative, executive, and judicial branches."),
                        KeyTerm("Containment", "US Cold War strategy (George Kennan) aimed at preventing the spread of communism.")
                    ),
                    boardTips = listOf(
                        "Always link Montesquieu to 'The Spirit of the Laws' (Separation of Powers) and John Locke to 'Natural Rights' (Life, Liberty, Property).",
                        "Know the 1955 Bandung Conference—it birthed the Non-Aligned Movement during the Cold War."
                    )
                ),
                SyllabusTopic(
                    id = "top_wh_asia",
                    domainId = "dom_world_history",
                    code = "3.3",
                    title = "Asian Civilizations, Decolonization & ASEAN",
                    summary = "Indian & Chinese dynasties, Meiji Restoration, Asian nationalism, and ASEAN's role in Southeast Asian regionalism.",
                    estimatedMinutes = 14,
                    studyNotes = StudyNoteContent(
                        overview = "Asia's historical trajectory blends ancient philosophical traditions, Silk Road exchanges, resistance to Western imperialism, rapid modernization (e.g., Meiji Japan), and post-colonial regional cooperation via ASEAN.",
                        sections = listOf(
                            NoteSection(
                                heading = "East & South Asia Milestones",
                                bulletPoints = listOf(
                                    "India: Mauryan Empire (Ashoka spread Buddhism), Gupta Golden Age (concept of zero), Mughal Empire (Taj Mahal under Shah Jahan).",
                                    "China: Qin Shi Huang unified China & standardized script; Han opened the Silk Road; Tang/Song advanced printing, compass, gunpowder.",
                                    "Japan: Tokugawa Sakoku (isolation) ended by Commodore Perry (1853); Meiji Restoration (1868) rapidly industrialized Japan."
                                )
                            ),
                            NoteSection(
                                heading = "Southeast Asia & ASEAN",
                                bulletPoints = listOf(
                                    "Pre-colonial Kingdoms: Angkor (Cambodia), Srivijaya (Sumatra), Majapahit (Java), Pagan (Myanmar).",
                                    "ASEAN (Aug 8, 1967): Founded in Bangkok by Philippines, Indonesia, Malaysia, Singapore, and Thailand; now 10+ member states.",
                                    "Three ASEAN Pillars: Political-Security Community (APSC), Economic Community (AEC), Socio-Cultural Community (ASCC)."
                                )
                            )
                        )
                    ),
                    keyTerms = listOf(
                        KeyTerm("Meiji Restoration", "1868 political revolution returning power to Emperor Meiji and transforming Japan into a modern industrial power."),
                        KeyTerm("Bangkok Declaration", "1967 founding document of ASEAN signed by the five original Southeast Asian nations."),
                        KeyTerm("Ahimsa & Satyagraha", "Mahatma Gandhi's principles of non-violence and truth-force in India's independence struggle.")
                    ),
                    boardTips = listOf(
                        "Memorize the 5 original ASEAN founders: Indonesia, Malaysia, Philippines, Singapore, Thailand (1967 Bangkok Declaration).",
                        "For the Philippines, Narciso Ramos signed the Bangkok Declaration on August 8, 1967."
                    )
                )
            )
        )
    )
}
