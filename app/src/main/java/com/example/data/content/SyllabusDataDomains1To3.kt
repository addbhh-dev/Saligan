package com.example.data.content

import com.example.domain.model.BleptComponent
import com.example.domain.model.KeyTerm
import com.example.domain.model.NoteSection
import com.example.domain.model.StudyNoteContent
import com.example.domain.model.SyllabusDomain
import com.example.domain.model.SyllabusTopic

object SyllabusDataDomains1To3 {
    val domains: List<SyllabusDomain> = listOf(
        SyllabusDomain(
            id = "dom_ss_a",
            code = "A",
            title = "A: Trends & Issues",
            shortTitle = "Trends & Issues",
            tosWeightPercent = 10,
            mockItemCount = 15,
            description = "Contemporary global, regional, and Philippine social issues in Social Studies education (10% of Social Studies • 15 mock items).",
            component = BleptComponent.SOCIAL_STUDIES,
            topics = emptyList()
        ),
        SyllabusDomain(
            id = "dom_ss_b",
            code = "B",
            title = "B: Geography",
            shortTitle = "Geography",
            tosWeightPercent = 15,
            mockItemCount = 23,
            description = "Five Themes of Geography, cartography, Philippine physical/human geography, climate, and RA 10121 DRRM framework (15% of Social Studies • 23 mock items).",
            component = BleptComponent.SOCIAL_STUDIES,
            topics = listOf(
                SyllabusTopic(
                    id = "top_geo_themes",
                    domainId = "dom_ss_b",
                    code = "B.1",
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
                    domainId = "dom_ss_b",
                    code = "B.2",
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
            id = "dom_ss_c",
            code = "C",
            title = "C: Economics",
            shortTitle = "Economics",
            tosWeightPercent = 10,
            mockItemCount = 15,
            description = "Scarcity & choice, supply-demand equilibrium, market structures, GDP/GNP, monetary/fiscal policy, and Philippine taxation (10% of Social Studies • 15 mock items).",
            component = BleptComponent.SOCIAL_STUDIES,
            topics = listOf(
                SyllabusTopic(
                    id = "top_eco_micro",
                    domainId = "dom_ss_c",
                    code = "C.1",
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
                    domainId = "dom_ss_c",
                    code = "C.2",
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
            id = "dom_ss_d",
            code = "D",
            title = "D: History – World & Asian",
            shortTitle = "History – World & Asian",
            tosWeightPercent = 10,
            mockItemCount = 15,
            description = "River valley cradles, Classical Antiquity, Medieval to Modern revolutions, Asian empires, Cold War, and ASEAN (10% of Social Studies • 15 mock items).",
            component = BleptComponent.SOCIAL_STUDIES,
            topics = listOf(
                SyllabusTopic(
                    id = "top_wh_ancient",
                    domainId = "dom_ss_d",
                    code = "D.1",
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
                    domainId = "dom_ss_d",
                    code = "D.2",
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
                    domainId = "dom_ss_d",
                    code = "D.3",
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
