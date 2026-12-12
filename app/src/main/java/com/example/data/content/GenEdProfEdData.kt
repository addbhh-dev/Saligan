package com.example.data.content

import com.example.domain.model.BleptComponent
import com.example.domain.model.KeyTerm
import com.example.domain.model.NoteSection
import com.example.domain.model.Question
import com.example.domain.model.StudyNoteContent
import com.example.domain.model.SyllabusDomain
import com.example.domain.model.SyllabusTopic

object GenEdProfEdData {
    private fun comingSoonTopic(
        id: String,
        domainId: String,
        code: String,
        title: String
    ): SyllabusTopic = SyllabusTopic(
        id = id,
        domainId = domainId,
        code = code,
        title = title,
        summary = "Content coming soon — aligned with PRC Board Res. No. 11 & No. 20 s. 2025.",
        estimatedMinutes = 0,
        studyNotes = StudyNoteContent(
            overview = "Content coming soon. Study notes and practice items for this new 2025 LEPT TOS topic will be added in an upcoming update.",
            sections = emptyList()
        ),
        keyTerms = emptyList(),
        boardTips = emptyList(),
        isComingSoon = true
    )

    val genEdDomains: List<SyllabusDomain> = listOf(
        SyllabusDomain(
            id = "dom_ge_a",
            code = "GE-A",
            title = "GE-A: Intellectual Competencies",
            shortTitle = "Intellectual Competencies",
            tosWeightPercent = 40,
            mockItemCount = 60,
            description = "Purposive Communication, Malayuning Komunikasyon sa Filipino, Mathematics in the Modern World, Science, Technology & Society (40% of Gen Ed • 60 mock items).",
            component = BleptComponent.GENERAL_EDUCATION,
            topics = listOf(
                SyllabusTopic(
                    id = "top_ge_comm_lit",
                    domainId = "dom_ge_a",
                    code = "GE.1",
                    title = "Purposive Communication",
                    summary = "Communication models, registers, intercultural communication, academic writing, and multimodal presentations.",
                    estimatedMinutes = 10,
                    studyNotes = StudyNoteContent(
                        overview = "Purposive Communication develops clear, ethical, and context-sensitive English communication across academic, civic, and workplace settings.",
                        sections = listOf(
                            NoteSection(
                                heading = "Registers & Models",
                                bulletPoints = listOf(
                                    "Registers: Frozen (Constitution/oaths), Formal (speeches), Consultative (teacher-student), Casual (peers), Intimate.",
                                    "Rhetorical Appeals (Aristotle): Ethos (credibility), Pathos (emotion), Logos (logic and evidence).",
                                    "Shannon-Weaver vs. Schramm: Linear transmission with noise vs. interactive field of experience."
                                )
                            )
                        )
                    ),
                    keyTerms = listOf(
                        KeyTerm("Ethos", "Persuasive appeal grounded in the speaker's credibility and moral character."),
                        KeyTerm("Frozen Register", "Static, formal language rarely altered, such as legal oaths or constitutional preambles.")
                    ),
                    boardTips = listOf(
                        "Match communication barriers carefully: semantic noise (jargon/ambiguous words) vs. psychological noise (prejudice/stress)."
                    )
                ),
                SyllabusTopic(
                    id = "top_ge_filipino",
                    domainId = "dom_ge_a",
                    code = "GE.2",
                    title = "Malayuning Komunikasyon sa Filipino",
                    summary = "Kasaysayan ng wikang pambansa, ponolohiya, morpolohiya, sintaks, pananaliksik, at akademikong Filipino.",
                    estimatedMinutes = 10,
                    studyNotes = StudyNoteContent(
                        overview = "Pinatutunayan ng 1987 Konstitusyon (Art. XIV, Sek. 6) ang Filipino bilang wikang pambansa at katuwang ng Ingles bilang wikang opisyal.",
                        sections = listOf(
                            NoteSection(
                                heading = "Batayang Kaalaman sa Wika",
                                bulletPoints = listOf(
                                    "1987 Konstitusyon Art. XIV Sek. 6: Ang wikang pambansa ng Pilipinas ay Filipino.",
                                    "Ponemang Suprasegmental: Diin, tono/intonasyon, at antala/hinto na nagpapabago ng kahulugan.",
                                    "Barayti ng Wika: Dayalek (rehiyon), Sosyolek (pangkat panlipunan), Idyolek (sariling estilo)."
                                )
                            )
                        )
                    ),
                    keyTerms = listOf(
                        KeyTerm("Morpema", "Pinakamaliit na yunit ng salita na may kahulugan (salitang-ugat, panlapi, o ponema)."),
                        KeyTerm("Pormalismo", "Pagpapahalaga sa anyo, estruktura, at paggamit ng wika sa akda.")
                    ),
                    boardTips = listOf(
                        "Alalahanin sina Lope K. Santos (Balarila), Manuel L. Quezon (Ama ng Wikang Pambansa), at Komisyon sa Wikang Filipino (RA 7104)."
                    )
                ),
                SyllabusTopic(
                    id = "top_ge_sci_math",
                    domainId = "dom_ge_a",
                    code = "GE.4",
                    title = "Mathematics in the Modern World",
                    summary = "Patterns, logic, problem solving, descriptive statistics, probability, and personal finance numeracy.",
                    estimatedMinutes = 10,
                    studyNotes = StudyNoteContent(
                        overview = "Modern quantitative literacy equips teachers to analyze patterns, interpret classroom and civic statistics, and evaluate financial math.",
                        sections = listOf(
                            NoteSection(
                                heading = "Statistics, Logic & Finance",
                                bulletPoints = listOf(
                                    "Measures of Central Tendency: Mean (sensitive to outliers), Median (robust midpoint), Mode (most frequent).",
                                    "Fibonacci Sequence: Each term equals the sum of the two preceding terms (1, 1, 2, 3, 5, 8, ...).",
                                    "Simple vs. Compound Interest: I = Prt vs. A = P(1 + r/n)^(nt)."
                                )
                            )
                        )
                    ),
                    keyTerms = listOf(
                        KeyTerm("Median", "Middle score in an ordered distribution, resistant to extreme outliers."),
                        KeyTerm("Standard Deviation", "Measure of how widely data values spread out around the mean.")
                    ),
                    boardTips = listOf(
                        "When test scores contain extreme outliers, prefer the Median over the Mean."
                    )
                ),
                SyllabusTopic(
                    id = "top_ge_science",
                    domainId = "dom_ge_a",
                    code = "GE.5",
                    title = "Science, Technology & Society",
                    summary = "Scientific inquiry, ecosystems, climate change, biotechnology, renewable energy, and Philippine S&T milestones.",
                    estimatedMinutes = 10,
                    studyNotes = StudyNoteContent(
                        overview = "STS examines how scientific discovery and technological innovation interact with human values, ecosystems, and national development.",
                        sections = listOf(
                            NoteSection(
                                heading = "Core Scientific Concepts",
                                bulletPoints = listOf(
                                    "Cell Biology & Genetics: Mitochondria (ATP synthesis), photosynthesis (chloroplast), DNA base pairing (A-T, C-G).",
                                    "Climate & Ecology: Enhanced greenhouse effect, carbon cycle, biodiversity conservation.",
                                    "Philippine Scientists: Fe del Mundo (incubator), Angel Alcala (coral reef sanctuaries), Eduardo Quisumbing (botany)."
                                )
                            )
                        )
                    ),
                    keyTerms = listOf(
                        KeyTerm("Homeostasis", "Ability of an organism to maintain stable internal physiological conditions."),
                        KeyTerm("Hypothesis", "Testable, falsifiable scientific explanation subject to empirical verification.")
                    ),
                    boardTips = listOf(
                        "Distinguish global warming (long-term rise in Earth's mean temperature) from ozone depletion (stratospheric CFC breakdown)."
                    )
                ),
                SyllabusTopic(
                    id = "top_ge_lit",
                    domainId = "dom_ge_a",
                    code = "GE.3",
                    title = "Philippine & World Literature",
                    summary = "Supplementary – not in current TOS. Canonical Filipino writers, regional epics, literary devices, and world traditions.",
                    estimatedMinutes = 10,
                    studyNotes = StudyNoteContent(
                        overview = "Literature reflects collective human memory, social critique, and cultural heritage from pre-colonial oral epics to modern fiction.",
                        sections = listOf(
                            NoteSection(
                                heading = "Philippine & World Milestones",
                                bulletPoints = listOf(
                                    "Dead Stars (Paz Marquez Benitez, 1925): First modern Filipino short story in English.",
                                    "Nick Joaquin: 'May Day Eve' and 'The Woman Who Had Two Navels' exploring Hispanic-Filipino memory.",
                                    "Oral Epics: Biag ni Lam-ang (Ilocano), Hudhud (Ifugao), Darangen (Maranao)."
                                )
                            )
                        )
                    ),
                    keyTerms = listOf(
                        KeyTerm("Foreshadowing", "Narrative hints or clues suggesting events that will occur later in the plot."),
                        KeyTerm("Local Color", "Use of regional setting, dialect, and customs to ground fiction authentically.")
                    ),
                    boardTips = listOf(
                        "Know National Artists for Literature: Nick Joaquin, F. Sionil Jose, Jose Garcia Villa, Virgilio Almario, and Edith Tiempo."
                    ),
                    isSupplementary = true
                )
            )
        ),
        SyllabusDomain(
            id = "dom_ge_b",
            code = "GE-B",
            title = "GE-B: Personal & Civic Responsibilities",
            shortTitle = "Personal & Civic Responsibilities",
            tosWeightPercent = 30,
            mockItemCount = 45,
            description = "Readings in Philippine History, Pre-colonial to Contemporary Republics, Ethics, and The Life and Works of Rizal (30% of Gen Ed • 45 mock items).",
            component = BleptComponent.GENERAL_EDUCATION,
            topics = listOf(
                SyllabusTopic(
                    id = "top_ge_ph_history",
                    domainId = "dom_ge_b",
                    code = "GE.6",
                    title = "Readings in Philippine History",
                    summary = "Primary source criticism, pre-colonial society, Propaganda & Revolution, constitutionalism, and agrarian reform.",
                    estimatedMinutes = 10,
                    studyNotes = StudyNoteContent(
                        overview = "Readings in Philippine History foregrounds primary eyewitness documents, multiperspectivity, and historical criticism.",
                        sections = listOf(
                            NoteSection(
                                heading = "Key Primary Sources & Laws",
                                bulletPoints = listOf(
                                    "Antonio Pigafetta's Chronicle: Primary eyewitness record of Magellan's 1521 expedition and First Mass at Limasawa.",
                                    "Kartilya ng Katipunan (Emilio Jacinto): Moral and civic code of equality and honor.",
                                    "Constitutions: 1899 Malolos, 1935 Commonwealth, 1973 Parliamentary, 1987 Freedom/Democratic."
                                )
                            )
                        )
                    ),
                    keyTerms = listOf(
                        KeyTerm("External Criticism", "Testing the physical authenticity and provenance of a historical document."),
                        KeyTerm("Internal Criticism", "Evaluating the truthfulness, bias, and credibility of a document's content.")
                    ),
                    boardTips = listOf(
                        "Emilio Jacinto wrote the Kartilya ng Katipunan, while Andres Bonifacio authored the Decalogue."
                    )
                ),
                SyllabusTopic(
                    id = "top_ph_precolonial",
                    domainId = "dom_ge_b",
                    code = "GE-B.2",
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
                    domainId = "dom_ge_b",
                    code = "GE-B.3",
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
                    domainId = "dom_ge_b",
                    code = "GE-B.4",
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
                    id = "top_ge_ethics",
                    domainId = "dom_ge_b",
                    code = "GE.8",
                    title = "Ethics & Values Education",
                    summary = "Moral dilemmas, Kohlberg's stages, Aristotle's virtue ethics, Kantian deontology, and utilitarianism.",
                    estimatedMinutes = 10,
                    studyNotes = StudyNoteContent(
                        overview = "Ethics equips future educators to reason carefully through moral dilemmas, professional duties, and civic justice.",
                        sections = listOf(
                            NoteSection(
                                heading = "Normative Ethical Frameworks",
                                bulletPoints = listOf(
                                    "Virtue Ethics (Aristotle): Character cultivation and the Golden Mean between excess and deficiency.",
                                    "Deontology (Immanuel Kant): Categorical Imperative—duty and treating humanity never merely as a means.",
                                    "Utilitarianism (Bentham & Mill): Greatest happiness for the greatest number."
                                )
                            )
                        )
                    ),
                    keyTerms = listOf(
                        KeyTerm("Categorical Imperative", "Kant's unconditional moral law binding on all rational beings regardless of consequences."),
                        KeyTerm("Moral Dilemma", "Situation requiring a choice between conflicting moral imperatives.")
                    ),
                    boardTips = listOf(
                        "Post-conventional morality in Kohlberg focuses on universal ethical principles and human rights beyond mere law-following."
                    )
                ),
                SyllabusTopic(
                    id = "top_ge_art_rizal",
                    domainId = "dom_ge_b",
                    code = "GE.10",
                    title = "The Life and Works of Rizal",
                    summary = "RA 1425 (Rizal Law), Noli Me Tangere, El Filibusterismo, Rizal's annotations of Morga, Dapitan exile, and Mi Ultimo Adios.",
                    estimatedMinutes = 10,
                    studyNotes = StudyNoteContent(
                        overview = "Explores Jose Rizal's civic philosophy, literary legacy, and historical scholarship mandated by Republic Act No. 1425.",
                        sections = listOf(
                            NoteSection(
                                heading = "Rizal Law, Writings & Civic Legacy",
                                bulletPoints = listOf(
                                    "RA 1425 (Rizal Law, 1956): Sponsored by Claro M. Recto and Jose P. Laurel, mandating study of Rizal's life, 'Noli Me Tangere', and 'El Filibusterismo'.",
                                    "Historical Scholarship & Essays: Annotated Antonio de Morga's 'Sucesos de las Islas Filipinas'; authored 'The Indolence of the Filipinos' and 'The Philippines a Century Hence'.",
                                    "La Liga Filipina (July 3, 1892) & Dapitan Exile (1892–1896): Civic mutual-aid league, community waterworks, free eye clinic, and farewell poem 'Mi Ultimo Adios'."
                                )
                            )
                        )
                    ),
                    keyTerms = listOf(
                        KeyTerm("RA 1425", "1956 statute authored by Claro M. Recto and Jose P. Laurel requiring courses on Jose Rizal."),
                        KeyTerm("La Liga Filipina", "Peaceful civic organization founded by Rizal in Tondo on July 3, 1892 promoting mutual aid and education.")
                    ),
                    boardTips = listOf(
                        "Padre Florentino's closing speech to Simoun in 'El Filibusterismo' underscores that noble ends cannot be won through corrupt, vengeful means."
                    )
                )
            )
        ),
        SyllabusDomain(
            id = "dom_ge_c",
            code = "GE-C",
            title = "GE-C: Practical Skills Development",
            shortTitle = "Practical Skills Development",
            tosWeightPercent = 30,
            mockItemCount = 45,
            description = "The Contemporary World, Understanding the Self, and Art Appreciation (30% of Gen Ed • 45 mock items).",
            component = BleptComponent.GENERAL_EDUCATION,
            topics = listOf(
                SyllabusTopic(
                    id = "top_ge_contemp_world",
                    domainId = "dom_ge_c",
                    code = "GE.7",
                    title = "The Contemporary World",
                    summary = "Globalization, global governance, ASEAN integration, international migration, and Sustainable Development Goals.",
                    estimatedMinutes = 10,
                    studyNotes = StudyNoteContent(
                        overview = "The Contemporary World analyzes economic, political, cultural, and ecological interconnectedness across borders.",
                        sections = listOf(
                            NoteSection(
                                heading = "Global Systems & Institutions",
                                bulletPoints = listOf(
                                    "Bretton Woods Institutions: IMF (monetary stability) and World Bank (reconstruction and development loans).",
                                    "ASEAN (1967 Bangkok Declaration): Regional cooperation across Political-Security, Economic, and Socio-Cultural pillars.",
                                    "UN SDGs (2030 Agenda): 17 global goals balancing poverty eradication, climate action, and human dignity."
                                )
                            )
                        )
                    ),
                    keyTerms = listOf(
                        KeyTerm("Globalization", "Intensification of worldwide social, economic, and cultural relations across borders."),
                        KeyTerm("Global North-South Divide", "Socioeconomic and political disparities between industrialized and developing nations.")
                    ),
                    boardTips = listOf(
                        "Remember the 5 founding ASEAN members (1967): Philippines, Indonesia, Malaysia, Singapore, Thailand."
                    )
                ),
                SyllabusTopic(
                    id = "top_ge_self",
                    domainId = "dom_ge_c",
                    code = "GE.9",
                    title = "Understanding the Self",
                    summary = "Philosophical, sociological, anthropological, psychological, and digital dimensions of identity and well-being.",
                    estimatedMinutes = 10,
                    studyNotes = StudyNoteContent(
                        overview = "Understanding the Self integrates philosophy, sociology, psychology, and Filipino personhood (Kapwa) to nurture holistic identity.",
                        sections = listOf(
                            NoteSection(
                                heading = "Perspectives on the Self",
                                bulletPoints = listOf(
                                    "Mead & Cooley: Social self formed via role-taking and the Looking-Glass Self.",
                                    "Carl Rogers: Congruence between Real Self and Ideal Self fosters self-actualization.",
                                    "Sikolohiyang Pilipino (Virgilio Enriquez): Kapwa (shared identity) as core Filipino value."
                                )
                            )
                        )
                    ),
                    keyTerms = listOf(
                        KeyTerm("Self-Efficacy", "Albert Bandura's concept of one's belief in capability to execute behaviors needed for success."),
                        KeyTerm("Metacognition", "Awareness and regulation of one's own thinking and learning processes.")
                    ),
                    boardTips = listOf(
                        "Connect Looking-Glass Self to Charles Horton Cooley and 'I' vs. 'Me' to George Herbert Mead."
                    )
                ),
                SyllabusTopic(
                    id = "top_ge_art_appreciation",
                    domainId = "dom_ge_c",
                    code = "GE.11",
                    title = "Art Appreciation",
                    summary = "Elements and principles of design, color theory, Philippine visual arts, modern sculpture, indigenous music, and woven crafts.",
                    estimatedMinutes = 10,
                    studyNotes = StudyNoteContent(
                        overview = "Builds aesthetic literacy across visual elements, design principles, Philippine painters and sculptors, indigenous gong ensembles, and living heritage crafts.",
                        sections = listOf(
                            NoteSection(
                                heading = "Elements, Principles & Philippine Heritage Arts",
                                bulletPoints = listOf(
                                    "Elements & Design Principles: Line, shape, value, color theory (complementary colors opposite on the wheel), emphasis, balance, and contrast.",
                                    "Philippine Masters: Juan Luna ('Spoliarium'), Fernando Amorsolo (backlit rural landscapes like 'Planting Rice'), Vicente Manansala (transparent cubism), and Napoleon Abueva (Father of Modern Philippine Sculpture).",
                                    "Indigenous Music & Textiles: Cordilleran gangsa and Mindanao kulintang gongs; T'boli T'nalak dream-woven abaca cloth."
                                )
                            )
                        )
                    ),
                    keyTerms = listOf(
                        KeyTerm("Chiaroscuro", "Artistic contrast between light and dark to model three-dimensional depth."),
                        KeyTerm("Complementary Colors", "Color pairs located directly opposite one another on the color wheel for maximum contrast."),
                        KeyTerm("T'nalak", "Traditional T'boli handwoven abaca textile from South Cotabato patterned after sacred dreams.")
                    ),
                    boardTips = listOf(
                        "Distinguish Juan Luna (Spoliarium, gold medal in 1884 Madrid Exposition) from Felix Resurreccion Hidalgo (Christian Virgins, silver).",
                        "Guillermo Tolentino sculpted classical monuments (Bonifacio Monument, UP Oblation), whereas Napoleon Abueva pioneered Modern Philippine Sculpture."
                    )
                )
            )
        )
    )

    val profEdDomains: List<SyllabusDomain> = listOf(
        SyllabusDomain(
            id = "dom_pe_a",
            code = "PE-A",
            title = "PE-A: The Teaching Profession",
            shortTitle = "The Teaching Profession",
            tosWeightPercent = 15,
            mockItemCount = 23,
            description = "The Teaching Profession & Legal Bases, plus Teacher, Community, School Culture & Organizational Leadership (15% of Prof Ed • 23 mock items).",
            component = BleptComponent.PROFESSIONAL_EDUCATION,
            topics = listOf(
                SyllabusTopic(
                    id = "top_pe_profession",
                    domainId = "dom_pe_a",
                    code = "PE.2",
                    title = "The Teaching Profession & Legal Bases",
                    summary = "RA 7836, RA 4670 Magna Carta, Code of Ethics for Professional Teachers, and PPST Career Stages.",
                    estimatedMinutes = 11,
                    studyNotes = StudyNoteContent(
                        overview = "Covers legal protections, ethical standards, and professional competencies expected of licensed Filipino teachers.",
                        sections = listOf(
                            NoteSection(
                                heading = "Core Laws & Ethics",
                                bulletPoints = listOf(
                                    "RA 7836: Philippine Teachers Professionalization Act of 1994.",
                                    "RA 4670: Magna Carta for Public School Teachers (study leave, academic freedom, 6 hours actual teaching).",
                                    "PPST (DepEd Order 42, s. 2017): 7 Domains across Beginning, Proficient, Highly Proficient, Distinguished stages."
                                )
                            )
                        )
                    ),
                    keyTerms = listOf(
                        KeyTerm("RA 7836", "Law professionalizing teaching and establishing the Licensure Examination for Teachers under PRC."),
                        KeyTerm("In Loco Parentis", "Legal responsibility of teachers to act with prudent parental care over learners.")
                    ),
                    boardTips = listOf(
                        "Under RA 4670, teachers engaged in actual classroom instruction are not required to render more than 6 hours of actual teaching a day."
                    )
                ),
                comingSoonTopic(
                    id = "top_pe_community_leadership",
                    domainId = "dom_pe_a",
                    code = "PE.7",
                    title = "The Teacher and the Community, School Culture & Organizational Leadership"
                )
            )
        ),
        SyllabusDomain(
            id = "dom_pe_b",
            code = "PE-B",
            title = "PE-B: Curriculum, Methods & EdTech",
            shortTitle = "Curriculum, Methods & EdTech",
            tosWeightPercent = 30,
            mockItemCount = 45,
            description = "Curriculum Development & Instructional Design, Technology for Teaching & Learning, and Teaching Approaches, Methods & Strategies (30% of Prof Ed • 45 mock items).",
            component = BleptComponent.PROFESSIONAL_EDUCATION,
            topics = listOf(
                SyllabusTopic(
                    id = "top_pe_curriculum",
                    domainId = "dom_pe_b",
                    code = "PE.4",
                    title = "Curriculum Development & Instructional Design",
                    summary = "Tyler, Taba, Understanding by Design (UbD), MATATAG/K-12 reform, and constructive alignment.",
                    estimatedMinutes = 11,
                    studyNotes = StudyNoteContent(
                        overview = "Covers curriculum foundations, backward design, and national basic education reforms (RA 10533 and MATATAG).",
                        sections = listOf(
                            NoteSection(
                                heading = "Curriculum Models & Reforms",
                                bulletPoints = listOf(
                                    "Ralph Tyler (Top-Down) vs. Hilda Taba (Grassroots Teacher-Led) curriculum development.",
                                    "Understanding by Design (Wiggins & McTighe): Desired Results -> Assessment Evidence -> Learning Plan.",
                                    "RA 10533: Enhanced Basic Education Act (K to 12) establishing MTB-MLE and Senior High School."
                                )
                            )
                        )
                    ),
                    keyTerms = listOf(
                        KeyTerm("Hidden Curriculum", "Unwritten values, norms, and attitudes conveyed unintentionally through school culture."),
                        KeyTerm("Backward Design", "Planning instruction starting from desired learning outcomes and evidence before activities.")
                    ),
                    boardTips = listOf(
                        "Remember Hilda Taba's grassroots approach (teachers participate in designing units first) vs. Tyler's deductive rationale."
                    )
                ),
                SyllabusTopic(
                    id = "top_pe_technology",
                    domainId = "dom_pe_b",
                    code = "PE.6",
                    title = "Technology for Teaching & Learning",
                    summary = "TPACK, SAMR model, Dale's Cone of Experience, OERs, digital citizenship, and ethical ICT integration.",
                    estimatedMinutes = 10,
                    studyNotes = StudyNoteContent(
                        overview = "Equips educators to integrate digital and non-digital instructional media purposefully using TPACK and SAMR.",
                        sections = listOf(
                            NoteSection(
                                heading = "EdTech Frameworks",
                                bulletPoints = listOf(
                                    "TPACK: Intersection of Technological, Pedagogical, and Content Knowledge.",
                                    "SAMR (Puentedura): Substitution, Augmentation (Enhancement); Modification, Redefinition (Transformation).",
                                    "Dale's Cone of Experience: Direct purposeful experiences at the concrete base; verbal symbols at the abstract apex."
                                )
                            )
                        )
                    ),
                    keyTerms = listOf(
                        KeyTerm("TPACK", "Framework describing effective teaching at the intersection of content, pedagogy, and technology."),
                        KeyTerm("Redefinition", "SAMR level where technology enables new tasks previously inconceivable without tech.")
                    ),
                    boardTips = listOf(
                        "Edgar Dale's Cone of Experience warns against viewing levels as rigid rankings—balance concrete and abstract media."
                    )
                ),
                comingSoonTopic(
                    id = "top_pe_methods",
                    domainId = "dom_pe_b",
                    code = "PE.8",
                    title = "Teaching Approaches, Methods & Strategies"
                )
            )
        ),
        SyllabusDomain(
            id = "dom_pe_c",
            code = "PE-C",
            title = "PE-C: Child & Adolescent Learners",
            shortTitle = "Child & Adolescent Learners",
            tosWeightPercent = 20,
            mockItemCount = 30,
            description = "Child & Adolescent Learners, Facilitating Learner-Centered Teaching, Special & Inclusive Education, and New Literacies (20% of Prof Ed • 30 mock items).",
            component = BleptComponent.PROFESSIONAL_EDUCATION,
            topics = listOf(
                SyllabusTopic(
                    id = "top_pe_learning",
                    domainId = "dom_pe_c",
                    code = "PE.1",
                    title = "Child & Adolescent Learners & Learning Principles",
                    summary = "Piaget, Vygotsky (ZPD), Erikson, Kohlberg, Bronfenbrenner, and developmental milestones.",
                    estimatedMinutes = 12,
                    studyNotes = StudyNoteContent(
                        overview = "Examines physical, cognitive, socio-emotional, and moral development across childhood and adolescence.",
                        sections = listOf(
                            NoteSection(
                                heading = "Developmental Theorists",
                                bulletPoints = listOf(
                                    "Vygotsky (Sociocultural): Zone of Proximal Development (ZPD) bridged through scaffolding.",
                                    "Piaget (Cognitive): Sensorimotor, Preoperational, Concrete Operational, Formal Operational.",
                                    "Erikson (Psychosocial): 8 life stages including Identity vs. Role Confusion in adolescence."
                                )
                            )
                        )
                    ),
                    keyTerms = listOf(
                        KeyTerm("Scaffolding", "Temporary instructional support adjusted as the learner gains independence within their ZPD."),
                        KeyTerm("Object Permanence", "Sensorimotor understanding that objects continue to exist even when unseen.")
                    ),
                    boardTips = listOf(
                        "Connect ZPD and Scaffolding to Vygotsky, conservation to Piaget's Concrete Operational stage, and Identity vs. Role Confusion to Erikson."
                    )
                ),
                SyllabusTopic(
                    id = "top_pe_facilitating",
                    domainId = "dom_pe_c",
                    code = "PE.3",
                    title = "Facilitating Learner-Centered Teaching",
                    summary = "Constructivism, metacognition, multiple intelligences, differentiation, and classroom management.",
                    estimatedMinutes = 11,
                    studyNotes = StudyNoteContent(
                        overview = "Translates cognitive, behavioral, and constructivist psychology into differentiated, learner-centered instruction.",
                        sections = listOf(
                            NoteSection(
                                heading = "Instructional Approaches",
                                bulletPoints = listOf(
                                    "Howard Gardner: Multiple Intelligences (linguistic, logical, spatial, bodily-kinesthetic, musical, interpersonal, intrapersonal, naturalist).",
                                    "Kounin's Classroom Management: Withitness, overlapping, momentum, and smoothness.",
                                    "Gagne's Nine Events of Instruction: Gaining attention through enhancing retention and transfer."
                                )
                            )
                        )
                    ),
                    keyTerms = listOf(
                        KeyTerm("Withitness", "Jacob Kounin's term for a teacher's constant awareness of everything happening in the classroom."),
                        KeyTerm("Differentiated Instruction", "Tailoring content, process, and product to diverse learner readiness and profiles.")
                    ),
                    boardTips = listOf(
                        "Jacob Kounin coined 'withitness' and 'ripple effect' in preventive classroom management."
                    )
                ),
                comingSoonTopic(
                    id = "top_pe_inclusive_ed",
                    domainId = "dom_pe_c",
                    code = "PE.9",
                    title = "Foundations of Special & Inclusive Education"
                ),
                comingSoonTopic(
                    id = "top_pe_new_literacies",
                    domainId = "dom_pe_c",
                    code = "PE.10",
                    title = "Building & Enhancing New Literacies Across the Curriculum"
                )
            )
        ),
        SyllabusDomain(
            id = "dom_pe_d",
            code = "PE-D",
            title = "PE-D: Assessment of Learning",
            shortTitle = "Assessment of Learning",
            tosWeightPercent = 15,
            mockItemCount = 22,
            description = "Formative/summative/diagnostic assessment, Table of Specifications, item analysis, rubrics, and DepEd grading (15% of Prof Ed • 22 mock items).",
            component = BleptComponent.PROFESSIONAL_EDUCATION,
            topics = listOf(
                SyllabusTopic(
                    id = "top_pe_assessment",
                    domainId = "dom_pe_d",
                    code = "PE.5",
                    title = "Assessment of Learning",
                    summary = "Formative/summative/diagnostic, TOS, item difficulty & discrimination indices, rubrics, and DepEd grading.",
                    estimatedMinutes = 12,
                    studyNotes = StudyNoteContent(
                        overview = "Sound assessment aligns learning objectives, instruction, valid test construction, and fair DepEd grading.",
                        sections = listOf(
                            NoteSection(
                                heading = "Measurement & Grading",
                                bulletPoints = listOf(
                                    "Assessment FOR (Formative), OF (Summative), and AS (Metacognitive self-monitoring) Learning.",
                                    "Validity vs. Reliability: Validity measures what it intends to measure; Reliability yields consistent scores.",
                                    "Discrimination Index: Positive value indicates upper group outperformed lower group."
                                )
                            )
                        )
                    ),
                    keyTerms = listOf(
                        KeyTerm("Content Validity", "Degree to which a test represents the entire Table of Specifications."),
                        KeyTerm("Criterion-Referenced", "Interpreting a student's score against fixed learning standards rather than classmates.")
                    ),
                    boardTips = listOf(
                        "A Table of Specifications (TOS) primarily ensures Content Validity."
                    )
                )
            )
        ),
        SyllabusDomain(
            id = "dom_pe_e",
            code = "PE-E",
            title = "PE-E: Field Study, Teaching Internship & Action Research",
            shortTitle = "Field Study & Internship",
            tosWeightPercent = 20,
            mockItemCount = 30,
            description = "Field Study observations, Teaching Internship practice, and Classroom-Based Action Research (20% of Prof Ed • 30 mock items).",
            component = BleptComponent.PROFESSIONAL_EDUCATION,
            topics = listOf(
                comingSoonTopic(
                    id = "top_pe_field_study",
                    domainId = "dom_pe_e",
                    code = "PE.11",
                    title = "Field Study Observations & Learning Environments"
                ),
                comingSoonTopic(
                    id = "top_pe_internship",
                    domainId = "dom_pe_e",
                    code = "PE.12",
                    title = "Teaching Internship & Classroom Practice"
                ),
                comingSoonTopic(
                    id = "top_pe_action_research",
                    domainId = "dom_pe_e",
                    code = "PE.13",
                    title = "Classroom-Based Action Research"
                )
            )
        )
    )

    val questions: List<Question> by lazy {
        GenEdQuestionsPart1.questions +
            GenEdQuestionsPart2.questions +
            GenEdQuestionsPart3.questions +
            ProfEdQuestionsData.questions
    }
}
