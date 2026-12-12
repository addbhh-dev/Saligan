package com.example.data.content

import com.example.domain.model.BleptComponent
import com.example.domain.model.KeyTerm
import com.example.domain.model.NoteSection
import com.example.domain.model.StudyNoteContent
import com.example.domain.model.SyllabusDomain
import com.example.domain.model.SyllabusTopic

object SyllabusDataDomains4To7 {
    val domains: List<SyllabusDomain> = listOf(
        SyllabusDomain(
            id = "dom_ss_e",
            code = "E",
            title = "E: Socio-Cultural Anthropology",
            shortTitle = "Socio-Cultural Anthropology",
            tosWeightPercent = 20,
            mockItemCount = 30,
            description = "Elements of culture, socialization, Filipino values, Indigenous Peoples (IPRA), and Eastern/Western/Filipino socio-political thought (20% of Social Studies • 30 mock items).",
            component = BleptComponent.SOCIAL_STUDIES,
            topics = listOf(
                SyllabusTopic(
                    id = "top_cul_concepts",
                    domainId = "dom_ss_e",
                    code = "E.1",
                    title = "Culture, Socialization & Social Institutions",
                    summary = "Cultural relativism vs. ethnocentrism, folkways/mores/laws, looking-glass self, and sociological paradigms.",
                    estimatedMinutes = 12,
                    studyNotes = StudyNoteContent(
                        overview = "Sociology and anthropology explain how shared symbols, norms, and institutions shape human behavior, identity, and social order.",
                        sections = listOf(
                            NoteSection(
                                heading = "Norms & Cultural Perspectives",
                                bulletPoints = listOf(
                                    "Folkways vs. Mores vs. Laws: Folkways are everyday customs (manners); mores carry moral weight; laws are formally codified sanctions.",
                                    "Ethnocentrism vs. Cultural Relativism: Judging another culture by one's own standards vs. understanding a culture within its own context.",
                                    "Xenocentrism: Preferring foreign cultures and products over one's own (colonial mentality)."
                                )
                            ),
                            NoteSection(
                                heading = "Sociological Theories",
                                bulletPoints = listOf(
                                    "Structural Functionalism (Durkheim, Parsons): Society as an interrelated system maintaining stability (manifest vs. latent functions).",
                                    "Conflict Theory (Marx): Social order shaped by power struggles and inequality between classes.",
                                    "Symbolic Interactionism (Mead, Cooley): Micro-level focus on meanings built through everyday symbols and 'looking-glass self'."
                                )
                            )
                        )
                    ),
                    keyTerms = listOf(
                        KeyTerm("Cultural Lag", "William Ogburn's concept where material technology advances faster than non-material norms and laws."),
                        KeyTerm("Cultural Relativism", "Evaluating beliefs and practices according to the culture's own context rather than outside bias."),
                        KeyTerm("Social Stratification", "Structured ranking of social groups by wealth, power, and prestige.")
                    ),
                    boardTips = listOf(
                        "Distinguish 'Acculturation' (adopting traits while retaining core identity) from 'Assimilation' (full absorption into the dominant culture).",
                        "Cooley = 'Looking-glass self'; Mead = 'Generalized Other'; Merton = 'Manifest & Latent Functions'."
                    )
                ),
                SyllabusTopic(
                    id = "top_cul_ph_ipra",
                    domainId = "dom_ss_e",
                    code = "E.2",
                    title = "Filipino Values & Indigenous Peoples (IPRA)",
                    summary = "Kapwa (Enriquez), Hiya, Utang na Loob, Bayanihan, and RA 8371 (Indigenous Peoples' Rights Act).",
                    estimatedMinutes = 12,
                    studyNotes = StudyNoteContent(
                        overview = "Sikolohiyang Pilipino (pioneered by Virgilio Enriquez) reframed Filipino psychology around 'Kapwa' (shared identity), while RA 8371 (IPRA of 1997) recognizes Indigenous Cultural Communities' ancestral domain rights.",
                        sections = listOf(
                            NoteSection(
                                heading = "Core Filipino Values",
                                bulletPoints = listOf(
                                    "Kapwa: Core value of shared inner self—treating others as fellow human beings rather than mere outsiders.",
                                    "Bayanihan: Communal solidarity and mutual aid during crises or shared labor.",
                                    "Pakikisama vs. Pakikipagkapwa: Surface-level group harmony vs. deep ethical solidarity."
                                )
                            ),
                            NoteSection(
                                heading = "IPRA Law (RA 8371)",
                                bulletPoints = listOf(
                                    "Four Bundles of Rights: Ancestral Domains/Lands, Self-Governance & Empowerment, Social Justice & Human Rights, Cultural Integrity.",
                                    "FPIC (Free, Prior, and Informed Consent): Mandatory consent process before projects enter ancestral domains; overseen by NCIP."
                                )
                            )
                        )
                    ),
                    keyTerms = listOf(
                        KeyTerm("Kapwa", "Central concept of Filipino social psychology meaning shared identity between self and others."),
                        KeyTerm("FPIC", "Free, Prior, and Informed Consent required from Indigenous Cultural Communities under RA 8371."),
                        KeyTerm("CADT", "Certificate of Ancestral Domain Title recognizing indigenous communal ownership.")
                    ),
                    boardTips = listOf(
                        "Virgilio Enriquez is the Father of Sikolohiyang Pilipino; remember 'Kapwa' is the core pivotal value.",
                        "NCIP (National Commission on Indigenous Peoples) is the implementing agency of RA 8371."
                    )
                ),
                SyllabusTopic(
                    id = "top_phi_traditions",
                    domainId = "dom_ss_e",
                    code = "E.3",
                    title = "Eastern, Western & Filipino Socio-Political Thinkers",
                    summary = "Confucianism, Buddhism, Plato/Aristotle, Utilitarianism, Kantian ethics, and Filipino reformist & revolutionary thought.",
                    estimatedMinutes = 13,
                    studyNotes = StudyNoteContent(
                        overview = "Social Studies links civic action with enduring moral and political philosophies—from Asian ethical harmony to Enlightenment constitutionalism and Filipino anti-colonial thinkers.",
                        sections = listOf(
                            NoteSection(
                                heading = "Global Ethical Traditions",
                                bulletPoints = listOf(
                                    "Confucianism: Filial piety (Xiao), benevolence (Ren), and moral governance by example.",
                                    "Aristotle (Virtue Ethics): Eudaimonia achieved through the 'Golden Mean' between excess and deficiency.",
                                    "Kant (Deontology): Categorical Imperative—act only on maxims you can will as universal law; treat persons as ends, never merely means.",
                                    "Bentham & Mill (Utilitarianism): Greatest happiness for the greatest number."
                                )
                            ),
                            NoteSection(
                                heading = "Filipino Thinkers",
                                bulletPoints = listOf(
                                    "Jose Rizal: Emphasized civic education, moral regeneration, and historical consciousness ('The Indolence of the Filipinos').",
                                    "Apolinario Mabini: 'True Decalogue'—anchored independence in reason, civic virtue, and rule of law.",
                                    "Renato Constantino: 'Miseducation of the Filipino'—critiqued colonial consciousness and championed nationalist historiography."
                                )
                            )
                        )
                    ),
                    keyTerms = listOf(
                        KeyTerm("Categorical Imperative", "Kant's universal moral rule requiring duty-based ethics and human dignity."),
                        KeyTerm("Utilitarianism", "Consequentialist ethic judging actions by their capacity to maximize overall well-being."),
                        KeyTerm("Ren & Xiao", "Confucian virtues of humaneness and filial respect.")
                    ),
                    boardTips = listOf(
                        "Match ethics quickly: Duty/Universal Law = Kant; Consequences/Greatest Good = Mill/Bentham; Character/Golden Mean = Aristotle.",
                        "Remember Renato Constantino wrote 'The Miseducation of the Filipino' and Teodoro Agoncillo wrote 'The Revolt of the Masses'."
                    )
                )
            )
        ),
        SyllabusDomain(
            id = "dom_ss_f",
            code = "F",
            title = "F: Governance, Laws & Politics",
            shortTitle = "Governance, Laws & Politics",
            tosWeightPercent = 15,
            mockItemCount = 22,
            description = "1987 Constitution, Bill of Rights, separation of powers, RA 7160, CARL, political ideologies, and human rights frameworks (15% of Social Studies • 22 mock items).",
            component = BleptComponent.SOCIAL_STUDIES,
            topics = listOf(
                SyllabusTopic(
                    id = "top_ph_consti",
                    domainId = "dom_ss_f",
                    code = "F.1",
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
                ),
                SyllabusTopic(
                    id = "top_phi_ideologies",
                    domainId = "dom_ss_f",
                    code = "F.2",
                    title = "Political Ideologies & Human Rights Frameworks",
                    summary = "Liberalism, Conservatism, Socialism, Nationalism, UDHR (1948), and democratic citizenship.",
                    estimatedMinutes = 11,
                    studyNotes = StudyNoteContent(
                        overview = "Understanding modern political ideologies and international human rights charters equips Social Studies teachers to guide learners through contemporary civic debates.",
                        sections = listOf(
                            NoteSection(
                                heading = "Major Ideologies",
                                bulletPoints = listOf(
                                    "Liberalism: Individual liberty, rule of law, consent of the governed, and civil rights.",
                                    "Conservatism: Preservation of established traditions, gradual reform, and social order.",
                                    "Socialism / Social Democracy: Collective welfare, equitable wealth distribution, and strong public safety nets.",
                                    "Fascism: Authoritarian ultranationalism, suppression of dissent, and subordination of individual rights to the state."
                                )
                            ),
                            NoteSection(
                                heading = "Human Rights Milestones",
                                bulletPoints = listOf(
                                    "UDHR (Dec 10, 1948): Universal Declaration of Human Rights adopted by the UN General Assembly (chaired by Eleanor Roosevelt).",
                                    "Three Generations of Rights: 1st (Civil & Political), 2nd (Economic, Social & Cultural), 3rd (Solidarity/Environmental/Peace)."
                                )
                            )
                        )
                    ),
                    keyTerms = listOf(
                        KeyTerm("UDHR (1948)", "Milestone UN declaration affirming universal civil, political, economic, and social rights."),
                        KeyTerm("Rule of Law", "Principle that all citizens and officials are equally accountable under publicly promulgated laws.")
                    ),
                    boardTips = listOf(
                        "December 10 is Human Rights Day—commemorating the adoption of the UDHR in 1948.",
                        "The Philippines is a founding signatory to the UDHR, with Carlos P. Romulo actively contributing to UN human rights diplomacy."
                    )
                )
            )
        ),
        SyllabusDomain(
            id = "dom_ss_g",
            code = "G",
            title = "G: Teaching Approaches in Social Studies",
            shortTitle = "Teaching Approaches",
            tosWeightPercent = 10,
            mockItemCount = 15,
            description = "Nature of Social Studies, MATATAG & K-12 Araling Panlipunan frameworks, instructional strategies, and authentic assessment (10% of Social Studies • 15 mock items).",
            component = BleptComponent.SOCIAL_STUDIES,
            topics = listOf(
                SyllabusTopic(
                    id = "top_fnd_nature",
                    domainId = "dom_ss_g",
                    code = "G.1",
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
                    id = "top_fnd_pedagogy",
                    domainId = "dom_ss_g",
                    code = "G.2",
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
            id = "dom_ss_h",
            code = "H",
            title = "H: Research",
            shortTitle = "Research",
            tosWeightPercent = 10,
            mockItemCount = 15,
            description = "Social science research designs, ethnographic fieldwork, historical criticism (external & internal), and primary source analysis (10% of Social Studies • 15 mock items).",
            component = BleptComponent.SOCIAL_STUDIES,
            topics = listOf(
                SyllabusTopic(
                    id = "top_fnd_research",
                    domainId = "dom_ss_h",
                    code = "H.1",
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
                )
            )
        )
    )
}
