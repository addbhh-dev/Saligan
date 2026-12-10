package com.example.data.content

import com.example.domain.model.KeyTerm
import com.example.domain.model.NoteSection
import com.example.domain.model.StudyNoteContent
import com.example.domain.model.SyllabusDomain
import com.example.domain.model.SyllabusTopic

object SyllabusDataDomains4To7 {
    val domains: List<SyllabusDomain> = listOf(
        SyllabusDomain(
            id = "dom_geography",
            code = "D4",
            title = "Geography, Places, Environment & DRRM",
            shortTitle = "Geography & DRRM",
            tosWeightPercent = 14,
            description = "Five Themes of Geography, cartography, Philippine physical/human geography, climate, and RA 10121 DRRM framework.",
            topics = listOf(
                SyllabusTopic(
                    id = "top_geo_themes",
                    domainId = "dom_geography",
                    code = "4.1",
                    title = "Themes, Cartography & Earth Systems",
                    summary = "Five Themes of Geography, latitude/longitude, map projections, plate tectonics, and Koppen climate zones.",
                    estimatedMinutes = 13,
                    studyNotes = StudyNoteContent(
                        overview = "Geography bridges physical Earth processes and human spatial organization. Mastering spatial coordinates, map projection trade-offs, and climatic determinants is essential for LET Social Studies.",
                        sections = listOf(
                            NoteSection(
                                heading = "Five Themes & Spatial Tools",
                                bulletPoints = listOf(
                                    "Five Themes (MR. HELP): Movement, Region, Human-Environment Interaction, Location (Absolute vs. Relative), Place.",
                                    "Grid Coordinates: Latitude (parallels, 0° Equator to 90° N/S) measures north-south; Longitude (meridians, 0° Prime Meridian to 180°) determines time zones (15° = 1 hour).",
                                    "Map Projections: Mercator preserves direction/shape for navigation but distorts polar area (Greenland looks huge); Robinson balances size and shape."
                                )
                            ),
                            NoteSection(
                                heading = "Physical Processes",
                                bulletPoints = listOf(
                                    "Plate Tectonics: Convergent boundaries form trenches and volcanic arcs (Philippine Trench); divergent boundaries form mid-ocean ridges.",
                                    "Tropical Climate Factors: Altitude lowers temperature (~6.5°C per 1,000 m), explaining why Baguio is cooler than Manila."
                                )
                            )
                        )
                    ),
                    keyTerms = listOf(
                        KeyTerm("Absolute Location", "Exact position on Earth defined by latitude and longitude coordinates."),
                        KeyTerm("International Date Line", "Roughly along 180° longitude where crossing changes the calendar date by one day."),
                        KeyTerm("Mercator Projection", "Conformal cylindrical projection useful for marine navigation despite inflating high-latitude areas.")
                    ),
                    boardTips = listOf(
                        "Time zone calculation tip: Every 15° east = +1 hour; every 15° west = -1 hour.",
                        "When asked why Mercator maps make Greenland look larger than Africa, answer 'area distortion at high latitudes'."
                    )
                ),
                SyllabusTopic(
                    id = "top_geo_ph_drrm",
                    domainId = "dom_geography",
                    code = "4.2",
                    title = "Philippine Archipelago & Disaster Risk Reduction",
                    summary = "Philippine regions, Pacific Ring of Fire, Coronas climate types, and RA 10121 (PDRRM Act).",
                    estimatedMinutes = 13,
                    studyNotes = StudyNoteContent(
                        overview = "Composed of 7,641 islands situated along the Pacific Ring of Fire and Typhoon Belt, the Philippines has diverse archipelagic ecosystems and a comprehensive legal framework for Disaster Risk Reduction and Management.",
                        sections = listOf(
                            NoteSection(
                                heading = "Philippine Physical & Regional Profile",
                                bulletPoints = listOf(
                                    "Extreme Points: Y'ami / Mavulis Island (North, Batanes) to Saluag Island (South, Tawi-Tawi); Mt. Apo (2,954 m) is the highest peak.",
                                    "Longest River & Largest Lake: Cagayan River (longest), Laguna de Bay (largest lake).",
                                    "Monsoons: Amihan (Northeast, cool/dry, Nov–Feb) and Habagat (Southwest, warm/rainy, June–Oct)."
                                )
                            ),
                            NoteSection(
                                heading = "Disaster Risk Reduction (RA 10121)",
                                bulletPoints = listOf(
                                    "Four Thematic Pillars: Prevention & Mitigation (DOST), Preparedness (DILG), Response (DSWD), Rehabilitation & Recovery (NEDA).",
                                    "Community-Based DRRM: Shifts focus from reactive relief to proactive hazard mapping and local resilience."
                                )
                            )
                        )
                    ),
                    keyTerms = listOf(
                        KeyTerm("Amihan", "Cool, dry Northeast Monsoon prevailing in the Philippines from November to February."),
                        KeyTerm("Habagat", "Warm, moisture-laden Southwest Monsoon bringing heavy rains from June to October."),
                        KeyTerm("RA 10121", "Philippine Disaster Risk Reduction and Management Act of 2010 establishing NDRRMC.")
                    ),
                    boardTips = listOf(
                        "Memorize the 4 DRRM lead agencies: Mitigation = DOST; Preparedness = DILG; Response = DSWD; Recovery = NEDA.",
                        "Coronas Climate Types: Type I (two pronounced seasons, Western Luzon) vs. Type II (no dry season, pronounced rainfall Nov–Jan, Eastern coast)."
                    )
                )
            )
        ),
        SyllabusDomain(
            id = "dom_economics",
            code = "D5",
            title = "Economics, Trade & Sustainable Development",
            shortTitle = "Economics",
            tosWeightPercent = 14,
            description = "Scarcity & choice, supply-demand equilibrium, market structures, GDP/GNP, monetary/fiscal policy, and Philippine taxation.",
            topics = listOf(
                SyllabusTopic(
                    id = "top_eco_micro",
                    domainId = "dom_economics",
                    code = "5.1",
                    title = "Scarcity, Supply-Demand & Market Structures",
                    summary = "Opportunity cost, PPF, laws of supply & demand, elasticity, and perfect vs. imperfect competition.",
                    estimatedMinutes = 14,
                    studyNotes = StudyNoteContent(
                        overview = "Economics studies how societies allocate scarce resources among competing ends. Every economic choice carries an opportunity cost—the value of the next best forgone alternative.",
                        sections = listOf(
                            NoteSection(
                                heading = "Microeconomic Core Principles",
                                bulletPoints = listOf(
                                    "Law of Demand: Ceteris paribus, as price rises, quantity demanded falls (inverse relationship).",
                                    "Law of Supply: Ceteris paribus, as price rises, quantity supplied rises (direct relationship).",
                                    "Price Elasticity: Necessities like rice and insulin are price inelastic; luxury items are price elastic."
                                )
                            ),
                            NoteSection(
                                heading = "Four Market Structures",
                                bulletPoints = listOf(
                                    "Perfect Competition: Many sellers, identical products, price takers (e.g., agricultural produce in open markets).",
                                    "Monopolistic Competition: Many sellers, differentiated products (e.g., milk tea shops, clothing brands).",
                                    "Oligopoly: Few dominant firms with high barriers and mutual interdependence (e.g., telecoms, oil refining).",
                                    "Monopoly: Single seller with no close substitutes (e.g., local water/electric distribution utilities)."
                                )
                            )
                        )
                    ),
                    keyTerms = listOf(
                        KeyTerm("Opportunity Cost", "The value of the next best alternative given up when making an economic decision."),
                        KeyTerm("Ceteris Paribus", "Latin phrase meaning 'all other factors held constant' used in economic modeling."),
                        KeyTerm("Price Ceiling", "Legally mandated maximum price set below equilibrium, often causing shortages if binding.")
                    ),
                    boardTips = listOf(
                        "Distinguish 'change in quantity demanded' (movement along the curve due to price) from 'change in demand' (shift of the entire curve due to income, taste, etc.).",
                        "A binding price floor (e.g., minimum wage above equilibrium) creates a surplus."
                    )
                ),
                SyllabusTopic(
                    id = "top_eco_macro",
                    domainId = "dom_economics",
                    code = "5.2",
                    title = "Macroeconomics, BSP Monetary Policy & Taxation",
                    summary = "GDP vs. GNI, inflation, BSP monetary tools, fiscal policy, comparative advantage, and Philippine tax reforms.",
                    estimatedMinutes = 15,
                    studyNotes = StudyNoteContent(
                        overview = "Macroeconomics examines aggregate output, price stability, employment, and trade. In the Philippines, Bangko Sentral ng Pilipinas (BSP) steers monetary policy while Congress and DOF manage fiscal policy.",
                        sections = listOf(
                            NoteSection(
                                heading = "National Income & Inflation",
                                bulletPoints = listOf(
                                    "GDP (Gross Domestic Product): Total market value of final goods/services produced WITHIN Philippine borders (C + I + G + (X - M)).",
                                    "GNI (formerly GNP): GDP plus net factor income from abroad (e.g., OFW remittances/income).",
                                    "Inflation Types: Demand-pull ('too much money chasing too few goods') vs. Cost-push (rising input/oil/wage costs)."
                                )
                            ),
                            NoteSection(
                                heading = "Fiscal vs. Monetary Policy",
                                bulletPoints = listOf(
                                    "Fiscal Policy (Gov't Spending & Taxes): Expansionary (cut taxes/raise spending during recession); Contractionary (raise taxes/cut spending to tame inflation).",
                                    "Monetary Policy (BSP): Open Market Operations, Reserve Requirement Ratio, and Policy Interest Rate (RRP).",
                                    "Progressive vs. Regressive Tax: Income tax is progressive (higher rate for higher earners); VAT (12%) is regressive in burden relative to income."
                                )
                            )
                        )
                    ),
                    keyTerms = listOf(
                        KeyTerm("Comparative Advantage", "David Ricardo's principle that nations gain from trade by specializing in goods with lower opportunity cost."),
                        KeyTerm("Gini Coefficient", "Statistical measure (0 to 1) of income inequality within a population."),
                        KeyTerm("Progressive Tax", "Tax system where the marginal tax rate increases as taxable income rises.")
                    ),
                    boardTips = listOf(
                        "Remember: OFW remittances boost GNI (citizen/resident factor income), while foreign factories inside Laguna boost Philippine GDP.",
                        "When BSP raises interest rates or reserve requirements, it is practicing contractionary monetary policy to curb inflation."
                    )
                )
            )
        ),
        SyllabusDomain(
            id = "dom_culture",
            code = "D6",
            title = "Culture, Society, Anthropology & Sociology",
            shortTitle = "Culture & Society",
            tosWeightPercent = 10,
            description = "Elements of culture, socialization, social institutions, Filipino values, Indigenous Peoples (IPRA), and social change.",
            topics = listOf(
                SyllabusTopic(
                    id = "top_cul_concepts",
                    domainId = "dom_culture",
                    code = "6.1",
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
                    domainId = "dom_culture",
                    code = "6.2",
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
                )
            )
        ),
        SyllabusDomain(
            id = "dom_philosophy",
            code = "D7",
            title = "Philosophy, Ethics & Socio-Political Thought",
            shortTitle = "Philosophy & Ethics",
            tosWeightPercent = 8,
            description = "Eastern & Western ethical traditions, Filipino socio-political thinkers, political ideologies, and human rights.",
            topics = listOf(
                SyllabusTopic(
                    id = "top_phi_traditions",
                    domainId = "dom_philosophy",
                    code = "7.1",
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
                ),
                SyllabusTopic(
                    id = "top_phi_ideologies",
                    domainId = "dom_philosophy",
                    code = "7.2",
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
        )
    )
}
