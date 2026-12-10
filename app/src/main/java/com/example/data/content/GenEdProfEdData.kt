package com.example.data.content

import com.example.domain.model.BleptComponent
import com.example.domain.model.KeyTerm
import com.example.domain.model.NoteSection
import com.example.domain.model.Question
import com.example.domain.model.StudyNoteContent
import com.example.domain.model.SyllabusDomain
import com.example.domain.model.SyllabusTopic

object GenEdProfEdData {
    val genEdDomain = SyllabusDomain(
        id = "dom_gen_ed",
        code = "GE",
        title = "General Education Core (20% BLEPT Share)",
        shortTitle = "General Education",
        tosWeightPercent = 20,
        description = "10 PRC General Education TOS subjects: Purposive Communication, Filipino, Literature, Mathematics, Science & Tech, PH History, Contemporary World, Ethics, Understanding the Self, and Art & Rizal.",
        component = BleptComponent.GENERAL_EDUCATION,
        topics = listOf(
            SyllabusTopic(
                id = "top_ge_comm_lit",
                domainId = "dom_gen_ed",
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
                domainId = "dom_gen_ed",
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
                id = "top_ge_lit",
                domainId = "dom_gen_ed",
                code = "GE.3",
                title = "Philippine & World Literature",
                summary = "Canonical Filipino writers, regional epics, literary devices, and major world literary traditions.",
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
                )
            ),
            SyllabusTopic(
                id = "top_ge_sci_math",
                domainId = "dom_gen_ed",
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
                domainId = "dom_gen_ed",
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
                id = "top_ge_ph_history",
                domainId = "dom_gen_ed",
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
                id = "top_ge_contemp_world",
                domainId = "dom_gen_ed",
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
                id = "top_ge_ethics",
                domainId = "dom_gen_ed",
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
                id = "top_ge_self",
                domainId = "dom_gen_ed",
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
                id = "top_ge_art_rizal",
                domainId = "dom_gen_ed",
                code = "GE.10",
                title = "Art Appreciation & Life of Rizal",
                summary = "Elements and principles of art, Philippine heritage forms, RA 1425 (Rizal Law), and Rizal's writings.",
                estimatedMinutes = 10,
                studyNotes = StudyNoteContent(
                    overview = "Connects aesthetic literacy across Philippine visual/performing arts with Jose Rizal's civic and literary legacy under RA 1425.",
                    sections = listOf(
                        NoteSection(
                            heading = "Art & Rizal Essentials",
                            bulletPoints = listOf(
                                "RA 1425 (Rizal Law, 1956): Mandates teaching Rizal's life, works, and writings (Noli & Fili) in schools.",
                                "Visual Arts: Line, shape, color, texture, balance, contrast, and Juan Luna's Spoliarium.",
                                "Rizal Essays: 'The Indolence of the Filipinos' and 'The Philippines a Century Hence'."
                            )
                        )
                    )
                ),
                keyTerms = listOf(
                    KeyTerm("RA 1425", "1956 statute authored by Claro M. Recto and Jose P. Laurel requiring courses on Jose Rizal."),
                    KeyTerm("Chiaroscuro", "Artistic contrast between light and dark to model three-dimensional depth.")
                ),
                boardTips = listOf(
                    "Distinguish Juan Luna (Spoliarium, gold medal in 1884 Madrid Exposition) from Felix Resurreccion Hidalgo (Christian Virgins, silver)."
                )
            )
        )
    )

    val profEdDomain = SyllabusDomain(
        id = "dom_prof_ed",
        code = "PE",
        title = "Professional Education Core (40% BLEPT Share)",
        shortTitle = "Professional Education",
        tosWeightPercent = 40,
        description = "Child & Adolescent Learners, Teaching Profession, Facilitating Learning, Curriculum, Assessment of Learning, and EdTech.",
        component = BleptComponent.PROFESSIONAL_EDUCATION,
        topics = listOf(
            SyllabusTopic(
                id = "top_pe_learning",
                domainId = "dom_prof_ed",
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
                id = "top_pe_profession",
                domainId = "dom_prof_ed",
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
            SyllabusTopic(
                id = "top_pe_facilitating",
                domainId = "dom_prof_ed",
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
            SyllabusTopic(
                id = "top_pe_curriculum",
                domainId = "dom_prof_ed",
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
                id = "top_pe_assessment",
                domainId = "dom_prof_ed",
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
            ),
            SyllabusTopic(
                id = "top_pe_technology",
                domainId = "dom_prof_ed",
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
