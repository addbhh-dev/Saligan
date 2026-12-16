package com.example.data.content

import com.example.domain.model.CommonlyConfusedEntry
import com.example.domain.model.CommonlyConfusedTryIt
import com.example.domain.model.KeyTerm
import com.example.domain.model.LessonSourceClaim
import com.example.domain.model.MythFactItem
import com.example.domain.model.RichLessonContent
import com.example.domain.model.RichLessonSection
import com.example.domain.model.RichQuickCheck
import com.example.domain.model.RichSectionType
import com.example.domain.model.SituationalTrap
import com.example.domain.model.UnitKeyFactsTable

object DeepResearchSocStudData {
    val supplements: List<DeepTopicSupplement> = listOf(
        DeepTopicSupplement(
            topicId = "dom_ss_a",
            estimatedMinutes = 20,
            enrichedSummary = "Analytic synthesis of contemporary global & Philippine issues: West Philippine Sea UNCLOS jurisprudence, BARMM peace architecture, climate justice, demographic dividend, and AI/disinformation resilience.",
            extraTerms = listOf(
                KeyTerm("UNCLOS 200-NM EEZ", "Exclusive Economic Zone granting sovereign rights over seabed and marine resources (2016 PCA Arbitral Award)."),
                KeyTerm("RA 11054 (BOL)", "Bangsamoro Organic Law (2018) creating the parliamentary BARMM region anchored on asymmetric autonomy."),
                KeyTerm("Demographic Dividend", "Economic growth acceleration when falling fertility creates a large working-age population relative to dependents.")
            ),
            extraBoardTips = listOf(
                "Remember the 2016 PCA Hague Arbitral Award invalidated China's 'nine-dash line' under UNCLOS and affirmed Philippine sovereign EEZ rights over Mischief Reef, Ayungin Shoal, and Scarborough traditional fishing access."
            ),
            richContent = RichLessonContent(
                topicId = "dom_ss_a",
                part = "Specialization A",
                learningOutcome = "Analyze contemporary Philippine and global structural issues by tracing legal frameworks, institutional incentives, and competing policy trade-offs.",
                hook = "Why do coastal fisherfolk in Zambales, parliamentary elections in Cotabato, and fact-checking workshops in Manila all appear inside Social Studies 'Trends & Issues'? Because modern citizenship connects geopolitics, autonomy, ecology, and media ecosystems.",
                objectives = listOf(
                    "Interpret the 2016 South China Sea Arbitral Award under UNCLOS maritime zones (Territorial Sea vs. EEZ).",
                    "Trace the institutional shift from ARMM to parliamentary BARMM under the Bangsamoro Organic Law (RA 11054).",
                    "Evaluate Philippine demographic transition, climate Loss & Damage justice, and AI-era information resilience."
                ),
                sections = listOf(
                    RichLessonSection(
                        type = RichSectionType.DEFINE,
                        heading = "Geopolitics & Maritime Law: West Philippine Sea Under UNCLOS",
                        paragraphs = listOf(
                            "Under the 1982 UN Convention on the Law of the Sea (UNCLOS), maritime entitlements flow from measured baselines: 12 nautical miles = Territorial Sea (full sovereignty over airspace & seabed); 24 NM = Contiguous Zone; 200 NM = Exclusive Economic Zone (EEZ — exclusive economic rights over fisheries, oil, and artificial islands while preserving foreign freedom of navigation).",
                            "In July 2016, the Permanent Court of Arbitration in The Hague ruled unanimously in favor of the Philippines: historical 'nine-dash line' claims cannot override UNCLOS, high-tide rocks (like Itu Aba) generate 12-NM seas rather than 200-NM EEZs, and low-tide elevations like Mischief Reef and Second Thomas Shoal belong to the Philippine continental shelf/EEZ."
                        ),
                        example = "Notice the exact distinction: Territorial Sea = sovereignty (12 NM); EEZ = sovereign RESOURCE/economic rights (200 NM)—requiring peaceful international navigation."
                    ),
                    RichLessonSection(
                        type = RichSectionType.EXPLAIN,
                        heading = "Peace Governance (BARMM) & Demographic Transition",
                        paragraphs = listOf(
                            "Signed under the 2014 Comprehensive Agreement on the Bangsamoro and enacted via RA 11054 (2018 Bangsamoro Organic Law), BARMM replaced ARMM with an asymmetric parliamentary-ministerial regional government featuring fiscal block grants (5% of national internal revenue) and recognition of ancestral Moro/non-Moro indigenous identity.",
                            "Demographically, the Philippines is entering a window of Demographic Dividend: declining birth rates paired with a large working-age bulge (15–64) can accelerate per-capita wealth ONLY if matched by STEM/vocational education, manufacturing jobs, and health investments—otherwise underemployment exports human capital abroad."
                        ),
                        example = "Compare Dependency Ratios: when child and elderly shares fall relative to workers, savings and human capital per child rise."
                    ),
                    RichLessonSection(
                        type = RichSectionType.DISCUSS,
                        heading = "Climate Justice, AI Governance & Platform Disinformation",
                        paragraphs = listOf(
                            "Under the Paris Agreement and COP Loss & Damage Fund (hosted on its board by the Philippines), climate-vulnerable nations argue historical industrial emitters bear 'Common But Differentiated Responsibilities' (CBDR).",
                            "Domestically, rapid generative AI and algorithmic social feeds challenge electoral integrity and historical truth—requiring Social Studies classrooms to bridge UN SDG 16 (Peace, Justice & Strong Institutions) with rigorous lateral source verification."
                        ),
                        example = "Just Transition ensures green energy shifts retrain coal/jeepney workers rather than dumping decarbonization costs onto low-income families."
                    ),
                    RichLessonSection(
                        type = RichSectionType.SYNTHESIZE,
                        heading = "Trends & Issues Synthesis Guide",
                        paragraphs = listOf(
                            "Link issue -> statute/treaty: WPS Maritime Zones = UNCLOS (12 NM Terr. Sea / 200 NM EEZ) + 2016 PCA Ruling; Bangsamoro Parliamentary Autonomy = RA 11054 (BOL); Climate equity principle = CBDR (Paris/Loss & Damage)."
                        ),
                        example = "Never confuse ASEAN's non-binding consensus diplomacy with UNCLOS binding treaty arbitration."
                    )
                ),
                commonlyConfused = listOf(
                    CommonlyConfusedEntry(
                        topicId = "dom_ss_a",
                        confusion = "12-NM Territorial Sea vs. 200-NM Exclusive Economic Zone (EEZ)",
                        whyRightAnswerIsRight = "A state holds full territorial sovereignty (airspace, innocent passage rules) up to 12 nautical miles, whereas from 12 to 200 nautical miles (EEZ) it holds exclusive rights to explore/exploit marine and seabed resources while foreign ships retain navigation freedom.",
                        tryIt = CommonlyConfusedTryIt(
                            stem = "Under UNCLOS and the 2016 Arbitral Ruling, why may foreign commercial cargo ships still sail peacefully through the Philippines' 200-NM EEZ despite Philippine resource sovereignty?",
                            choices = listOf(
                                "Because the 200-NM EEZ grants zero economic rights to coastal states",
                                "Because the EEZ protects resource rights while preserving international freedom of navigation",
                                "Because UNCLOS sets territorial sovereignty out to 200 nautical miles",
                                "Because arbitral awards apply only to Atlantic states"
                            ),
                            answerIndex = 1,
                            rationales = listOf(
                                "Coastal states hold exclusive fishing, mineral, and energy rights inside their EEZ.",
                                "Correct: EEZ balances coastal resource rights with high-seas freedom of navigation and overflight.",
                                "Full territorial sovereignty ends at 12 nautical miles.",
                                "UNCLOS and the 2016 PCA award bind ratifying Pacific and Asian signatories alike."
                            )
                        )
                    )
                ),
                unitKeyFacts = UnitKeyFactsTable(
                    title = "Contemporary Issues & Legal Milestones",
                    headers = listOf("Issue", "Legal / Analytical Anchor", "Core Takeaway"),
                    rows = listOf(
                        listOf("West Philippine Sea", "UNCLOS & 2016 PCA Award", "Invalidated 9-dash line; upheld 200-NM EEZ"),
                        listOf("Bangsamoro Peace", "RA 11054 (2018 BOL)", "Asymmetric parliamentary autonomy + block grant"),
                        listOf("Climate Justice", "UNFCCC CBDR / Loss & Damage", "Differentiated responsibility for vulnerable states"),
                        listOf("Demographics", "Age-structure transition", "Dividend needs jobs + education investment")
                    )
                ),
                mnemonic = "12 NM = Full Sovereignty; 200 NM = Economic Resources (EEZ) + Open Navigation.",
                sources = listOf(
                    LessonSourceClaim("South China Sea Arbitration Award on maritime entitlements and EEZ rights.", "Permanent Court of Arbitration (PCA Case No. 2013-19, July 12, 2016)."),
                    LessonSourceClaim("Parliamentary governance structure and fiscal block grants in BARMM.", "Republic Act No. 11054 (Bangsamoro Organic Law, 2018).")
                )
            )
        ),

        DeepTopicSupplement(
            topicId = "top_geo_themes",
            estimatedMinutes = 18,
            extraTerms = listOf(
                KeyTerm("Formal vs. Functional vs. Perceptual Region", "Formal = shared measurable trait (BARMM/Luzon); Functional = hub-and-spoke network (Metro Manila commuter zone); Perceptual = vernacular cultural image ('Bible Belt' or 'Ilocandia')."),
                KeyTerm("Orographic Effect", "Moist ocean winds rising up windward mountains cool & drop heavy rain, leaving a dry 'rain shadow' leeward."),
                KeyTerm("Azimuthal vs. Conic vs. Cylindrical Maps", "Azimuthal = polar accuracy; Conic = mid-latitude belt accuracy; Cylindrical (Mercator) = rhumb-line direction.")
            ),
            richContent = RichLessonContent(
                topicId = "top_geo_themes",
                part = "Specialization B",
                learningOutcome = "Analyze spatial distribution, time-zone geometry, map projection trade-offs, plate boundaries, and climatic lapse/orographic mechanisms.",
                hook = "Why does Baguio average ~18°C while San Fernando, La Union—just 40 kilometers away at the same latitude—swelters at 32°C? Geography explains temperature not by Equator distance alone, but by atmospheric lapse rate and mountain relief.",
                objectives = listOf(
                    "Classify real-world spatial scenarios accurately across the Five Themes and three Region types.",
                    "Compute solar time differences and International Date Line day shifts using 15° meridian bands.",
                    "Explain map projection distortions and physical climate determinants (latitude, altitude, continentality, currents)."
                ),
                sections = listOf(
                    RichLessonSection(
                        type = RichSectionType.DEFINE,
                        heading = "Spatial Framework: Five Themes & Three Region Types",
                        paragraphs = listOf(
                            "Geography asks 'Where is it, WHY is it there, and why does it matter?' through MR. HELP: Movement (diffusion of people, goods, remittances, ideas), Region (Formal = uniform physical/political boundary; Functional/Nodal = connected by transit/media hub; Vernacular/Perceptual = cultural mental map), Human-Environment Interaction (adapting via terraces vs. modifying via dams), Location (Absolute coordinates vs. Relative strategic ties), and Place (physical + cultural character).",
                            "Grid math runs strictly geometrically: 360° ÷ 24 hours = 15° longitude per hour. Moving EAST adds +1 hour per 15°; moving WEST subtracts -1 hour. Crossing the 180° International Date Line eastward SUBTRACTS a calendar day (Tuesday -> Monday), while crossing westward ADDS a day."
                        ),
                        example = "Manila (120°E, 12:00 PM) vs. London (0°, Prime Meridian): 120° ÷ 15° = 8 hours west of Manila -> 4:00 AM in London."
                    ),
                    RichLessonSection(
                        type = RichSectionType.EXPLAIN,
                        heading = "Cartographic Trade-Offs & Physical Climate Drivers",
                        paragraphs = listOf(
                            "Because a 3D sphere cannot flatten onto a 2D map without tearing or stretching, cartographers trade among Area, Shape, Distance, and Direction: Mercator preserves true compass angles (Conformal) for sea navigation yet massively exaggerates polar areas (Greenland looks equal to Africa, though Africa is 14× larger!); Peters/Gall preserves true area proportions while distorting shape; Robinson compromises both visually.",
                            "Climatically, LOW-MACER drives local weather: Latitude (solar angle), Ocean currents, Wind belts (ITCZ/monsoons), Mountain barriers (orographic rainfall on Sierra Madre windward slopes vs. Cagayan Valley leeward shelter), Altitude (~6.5°C drop per 1,000m), and Continentality."
                        ),
                        example = "When northeast Amihan hits the Sierra Madre cordillera, Aurora gets intense rains (windward) while western Ilocos stays sunny and dry (rain shadow)."
                    ),
                    RichLessonSection(
                        type = RichSectionType.DISCUSS,
                        heading = "Tectonic Hazards & Anthropocene Modification",
                        paragraphs = listOf(
                            "Subduction along the Philippine Trench (Philippine Sea Plate diving beneath the Sunda/Eurasian margin) generates deep earthquakes and calc-alkaline volcanoes (Mayon, Taal, Pinatubo), while transform slip along the Philippine Fault Zone produces shallow destructive quakes."
                        ),
                        example = "Comparing convergent subduction (trench + explosive arc volcanoes) with divergent rifting (Mid-Atlantic Ridge) and transform strike-slip (San Andreas / Marikina Valley Fault)."
                    ),
                    RichLessonSection(
                        type = RichSectionType.SYNTHESIZE,
                        heading = "Geography Calculation & Concept Checklist",
                        paragraphs = listOf(
                            "Check longitude math: East = Add hours; West = Subtract hours; IDL Westbound = +1 day. Check projection cues: Direction/Marine navigation = Mercator; Equal land size = Equal-Area/Peters; Balanced classroom atlas = Robinson."
                        ),
                        example = "If two towns lie on the same latitude yet differ sharply in rainfall, check Altitude and Windward vs. Leeward mountain position first."
                    )
                ),
                commonlyConfused = listOf(
                    CommonlyConfusedEntry(
                        topicId = "top_geo_themes",
                        confusion = "Formal Region vs. Functional Region",
                        whyRightAnswerIsRight = "A Formal Region shares a uniform measurable physical or political feature throughout (e.g., BARMM boundaries or Tropical Monsoon climate belt); a Functional Region is organized around a central node/hub connected by flows (e.g., Metro Manila delivery or LRT commuter corridor).",
                        tryIt = CommonlyConfusedTryIt(
                            stem = "An urban geographer maps the daily commuter zone radiating out from Cebu City's port and business center into surrounding towns. Which region type is she mapping?",
                            choices = listOf("Formal region", "Functional (Nodal) region", "Perceptual region", "Tectonic region"),
                            answerIndex = 1,
                            rationales = listOf(
                                "Formal regions share uniform internal traits rather than hub-and-spoke movement.",
                                "Correct: commuter circulation anchored on a central business node defines a Functional region.",
                                "Perceptual regions exist as informal cultural identity maps.",
                                "Tectonic refers to lithosphere plates, not human regions."
                            )
                        )
                    )
                ),
                unitKeyFacts = UnitKeyFactsTable(
                    title = "Cartography & Earth Processes",
                    headers = listOf("Concept", "Mechanism / Distortion", "Example"),
                    rows = listOf(
                        listOf("Mercator", "Preserves angle; inflates poles", "Marine compass navigation"),
                        listOf("Robinson", "Compromise projection", "General textbook world atlases"),
                        listOf("Orographic Rain", "Windward uplift cools & condenses", "Eastern Luzon rain vs. western dry"),
                        listOf("Subduction Zone", "Oceanic plate sinks -> trench/volcano", "Philippine Trench & Mt. Mayon")
                    )
                ),
                mnemonic = "15° = 1 Hr (East Add, West Subtract) • Orographic = Windward Wet, Leeward Shadow.",
                sources = listOf(
                    LessonSourceClaim("Five Themes of Geography taxonomy.", "NCGE / AAG Joint Committee on Geographic Education (1984)."),
                    LessonSourceClaim("Environmental lapse rate (~6.5°C/km) and orographic precipitation.", "Strahler, A. Introducing Physical Geography.")
                )
            )
        ),

        DeepTopicSupplement(
            topicId = "top_geo_ph_drrm",
            estimatedMinutes = 18,
            extraTerms = listOf(
                KeyTerm("Disaster Risk Formula", "Risk = (Hazard × Exposure × Vulnerability) ÷ Capacity — showing disaster is NEVER purely 'natural'."),
                KeyTerm("Coronas Types I–IV", "Philippine rainfall regimes: Type I (two pronounced seasons), Type II (no dry season, max rain Nov–Jan), Type III (short dry), Type IV (even year-round)."),
                KeyTerm("BDRRMC / LDRRMC", "Local calamity allocation under RA 10121: 5% of estimated LGU revenue (70% preparedness/mitigation + 30% Quick Response Fund).")
            ),
            richContent = RichLessonContent(
                topicId = "top_geo_ph_drrm",
                part = "Specialization B",
                learningOutcome = "Apply the Disaster Risk equation, Coronas climate mechanics, Philippine archipelagic geography, and RA 10121 statutory mandates to local resilience decisions.",
                hook = "Why can an identical Category 4 typhoon inflict catastrophic casualties in one coastal municipality while causing minimal loss next door? Because Hazard alone does not cause disaster—Vulnerability and Capacity decide survival.",
                objectives = listOf(
                    "Break down Risk = (Hazard × Exposure × Vulnerability) / Capacity to evaluate DRRM interventions.",
                    "Map Philippine physical extremes, 18 administrative regions (including NIR & BARMM), and Coronas Types I–IV.",
                    "Match RA 10121's four thematic pillars, lead Vice-Chairs, and 70/30 LGU calamity budget split accurately."
                ),
                sections = listOf(
                    RichLessonSection(
                        type = RichSectionType.DEFINE,
                        heading = "Hazard Is Natural; Disaster Is Structural (Risk Equation)",
                        paragraphs = listOf(
                            "RA 10121 (Philippine Disaster Risk Reduction and Management Act of 2010) dismantled old reactive 'relief-only' governance under PD 1566. Under modern DRRM logic, a typhoon or fault rupture is only a Hazard. When informal housing sits on unstable riverbanks (high Exposure) without warning sirens or reinforced roofs (high Vulnerability) and zero evacuation planning (low Capacity), Risk escalates into Disaster.",
                            "Therefore, restoring mangroves (mitigation), relocating out of no-build zones (exposure reduction), and drills/early warning (capacity) shrink disaster impact even when typhoon intensity remains constant."
                        ),
                        example = "Giving cash relief after mudslides saves lives temporarily (Response); planting deep-rooted vetiver/forest buffers and enforcing hazard zoning beforehand prevents casualties (Prevention & Mitigation)."
                    ),
                    RichLessonSection(
                        type = RichSectionType.EXPLAIN,
                        heading = "Coronas Climate Types & Archipelagic Profile",
                        paragraphs = listOf(
                            "Modified Coronas Classification splits the Philippines by monsoon interaction with mountain spines: Type I (Western Luzon, Mindoro, Negros Occidental — two pronounced seasons: dry Nov–Apr, wet May–Oct under Habagat); Type II (Eastern seaboard Bicol, Samar, Surigao — no dry season, heavy Amihan winter rains Nov–Jan); Type III (not very pronounced, short 1–3 month dry, Cagayan/Cebu); Type IV (rainfall evenly distributed year-round, e.g., Batanes/Davao).",
                            "Key geographic anchors: 7,641 islands (NAMRIA count); northernmost Y'ami/Mavulis (Batanes), southernmost Saluag/Sitangkai (Tawi-Tawi); longest river Cagayan River; largest river basin Mindanao/Cotabato or Cagayan; largest lake Laguna de Bay; deepest Philippine Trench (Galathea/Emden Deep); highest peak Mt. Apo (2,954 m); 18 Regions including BARMM and newly re-established Negros Island Region (NIR, RA 12000)."
                        ),
                        example = "Because Sierra Madre blocks Amihan winds, Infanta (Quezon, Type II/IV) gets flooded in December while Ilocos Sur (Type I) experiences peak drought."
                    ),
                    RichLessonSection(
                        type = RichSectionType.DISCUSS,
                        heading = "RA 10121 Four Pillars & LGU Fund Mechanics",
                        paragraphs = listOf(
                            "NDRRMC is chaired by the Secretary of National Defense (DND), supported by four Vice-Chair pillars: (1) Prevention & Mitigation = DOST (science/PAGASA/PHIVOLCS); (2) Preparedness = DILG (drills, local ordinances); (3) Response = DSWD (evacuation camps, relief); (4) Rehabilitation & Recovery = NEDA (rebuilding economy & infra).",
                            "Crucially, RA 10121 mandates LGUs set aside at least 5% of estimated regular revenue as LDRRMF: 70% MUST fund proactive mitigation, preparedness, and training upfront, while 30% stays in reserve as Quick Response Fund (QRF) released ONLY upon declaration of State of Calamity."
                        ),
                        example = "Spending all 100% of the calamity fund only on post-typhoon rice packs violates RA 10121's proactive 70/30 allocation rule."
                    ),
                    RichLessonSection(
                        type = RichSectionType.SYNTHESIZE,
                        heading = "DRRM Rapid Recall Anchor",
                        paragraphs = listOf(
                            "DOST = Predict/Mitigate • DILG = Drill/Prepare • DSWD = Shelter/Respond • NEDA = Rebuild/Recover. And Coronas I = Dry & Wet distinct (West); II = No dry + Eastern rain max (East)."
                        ),
                        example = "Project NOAH and PAGASA Tropical Cyclone Wind Signals (TCWS #1–#5) sit inside DOST's Prevention & Mitigation pillar."
                    )
                ),
                commonlyConfused = listOf(
                    CommonlyConfusedEntry(
                        topicId = "top_geo_ph_drrm",
                        confusion = "Coronas Climate Type I vs. Type II",
                        whyRightAnswerIsRight = "Type I (western coasts like Ilocos, Metro Manila, Zambales) has TWO pronounced seasons—distinctly dry Nov–Apr and wet May–Oct; Type II (eastern coasts facing the Pacific like Catanduanes, Samar, Surigao) has NO dry season at all and intense winter rainfall.",
                        tryIt = CommonlyConfusedTryIt(
                            stem = "An agricultural planner in Legazpi/Samar notes there is no distinct dry season and peak heavy rains occur from November to January. Which Coronas Climate Type is this?",
                            choices = listOf("Type I", "Type II", "Type III", "Type IV"),
                            answerIndex = 1,
                            rationales = listOf(
                                "Type I has a clear 6-month dry season from November to April.",
                                "Correct: eastern Pacific coastal areas show Type II (no dry season, pronounced Nov–Jan maximum rainfall).",
                                "Type III has a short dry season of 1–3 months.",
                                "Type IV exhibits evenly distributed rainfall without a sharp Nov–Jan peak."
                            )
                        )
                    )
                ),
                unitKeyFacts = UnitKeyFactsTable(
                    title = "RA 10121 Pillars & Climate Anchors",
                    headers = listOf("Pillar / Monsoons", "Lead Agency / Months", "Function / Character"),
                    rows = listOf(
                        listOf("Prevention & Mitigation", "DOST", "Hazard maps, PAGASA, PHIVOLCS, flood retrofits"),
                        listOf("Preparedness", "DILG", "LDRRMO capacity, drills, early evacuation plans"),
                        listOf("Response", "DSWD", "Food packs, camp management, rescue relief"),
                        listOf("Rehab & Recovery", "NEDA", "Build-back-better livelihood & infra planning")
                    )
                ),
                mnemonic = "DOST-DILG-DSWD-NEDA (Do Drills, Shelter, New-build) • 70% Proactive / 30% Quick Response.",
                sources = listOf(
                    LessonSourceClaim("Institutional structure, thematic vice-chairs, and 5% LDRRMF allocation.", "Republic Act No. 10121 (Philippine DRRM Act of 2010)."),
                    LessonSourceClaim("Philippine climate types and archipelagic island count.", "PAGASA Coronas Classification & NAMRIA.")
                )
            )
        ),

        DeepTopicSupplement(
            topicId = "top_eco_micro",
            estimatedMinutes = 20,
            extraTerms = listOf(
                KeyTerm("Quantity Demanded vs. Demand Shift", "Price change moves ALONG the fixed curve (Delta Qd); income, substitutes, tastes, or expectations SHIFT the entire curve (Delta D)."),
                KeyTerm("Marginal Utility & Law of Diminishing Returns", "Adding extra variable inputs to a fixed input eventually yields smaller incremental output gains."),
                KeyTerm("Binding Price Floor vs. Ceiling", "Binding Ceiling (below Pe) causes Excess Demand (Shortage); Binding Floor (above Pe) causes Excess Supply (Surplus).")
            ),
            richContent = RichLessonContent(
                topicId = "top_eco_micro",
                part = "Specialization C",
                learningOutcome = "Predict market equilibrium shifts, price elasticity tax/revenue incidence, price control distortions, and firm behavior across the four market structures.",
                hook = "If government imposes a ₱35/kg legal Price Ceiling on rice when market equilibrium sits at ₱55/kg, why do shelves empty into black-market hoarding instead of feeding everyone cheaply? Microeconomics proves price caps create quantity shortages.",
                objectives = listOf(
                    "Distinguish movements along a curve (price-induced) from whole-curve shifts (non-price determinants).",
                    "Predict total revenue effects of price hikes using Price Elasticity of Demand (Inelastic vs. Elastic).",
                    "Contrast welfare distortions under binding Price Ceilings vs. Floors and compare the 4 Market Structures."
                ),
                sections = listOf(
                    RichLessonSection(
                        type = RichSectionType.DEFINE,
                        heading = "Scarcity, PPF Trade-Offs & Demand/Supply Equilibrium Mechanics",
                        paragraphs = listOf(
                            "Every society faces unlimited desires under finite resources, forcing choices along the Production Possibilities Frontier (PPF): points ON the curve reflect productive efficiency; points INSIDE indicate unemployment or waste; points OUTSIDE require technological innovation or trade. Opportunity cost equals the slope—what must be sacrificed per extra unit gained.",
                            "Equilibrium clears where Quantity Demanded = Quantity Supplied. Crucially, do NOT confuse a change in Quantity Demanded (movement along the curve solely due to own price) with a change in Demand (shift of the entire curve caused by TRIBES: Tastes, Related goods [substitutes/complements], Income [normal vs. inferior goods!], Buyers count, Expectations)."
                        ),
                        example = "If typhoon destroys rice harvests, Supply shifts LEFT -> higher price -> causing a movement UP along the fixed Demand curve (lower Quantity Demanded), NOT a leftward shift in Demand!"
                    ),
                    RichLessonSection(
                        type = RichSectionType.EXPLAIN,
                        heading = "Elasticity & Total Revenue + Price Control Logic",
                        paragraphs = listOf(
                            "Price Elasticity of Demand (Ed = %ΔQd / %ΔP) determines pricing power: for Inelastic necessities with few substitutes (rice, insulin, electricity, |Ed| < 1), raising price causes only a tiny % drop in quantity—so Total Revenue (P × Q) RISES! For Elastic luxuries with close substitutes (|Ed| > 1), raising price drives buyers elsewhere—so Total Revenue FALLS.",
                            "When lawmakers freeze prices: a Binding Price Ceiling must be set BELOW equilibrium (Pmax < Pe -> Qd > Qs -> Shortage & rationing/black markets). A Binding Price Floor (like minimum wage above equilibrium) must be set ABOVE equilibrium (Pmin > Pe -> Qs > Qd -> Surplus / potential unemployment if set too steep)."
                        ),
                        example = "Setting a minimum wage floor BELOW current market wage is non-binding and changes nothing; setting it ABOVE market wage creates labor surplus (Qs > Qd)."
                    ),
                    RichLessonSection(
                        type = RichSectionType.DISCUSS,
                        heading = "Market Power Spectrum: Perfect Competition to Monopoly",
                        paragraphs = listOf(
                            "Firms differ along entry barriers, seller count, and product differentiation: Perfect Competition (identical farm commodities, zero barriers, horizontal demand = Price Taker where P = MR = MC); Monopolistic Competition (many milk tea/clothing brands competing via branding/product differentiation); Oligopoly (few giant telecom/oil firms using strategic game theory/interdependence); Monopoly (single natural utility with steep barriers, restricting output below social optimum creating Deadweight Loss)."
                        ),
                        example = "Negative externalities (factory river pollution) occur when market prices exclude social costs—justifying Pigouvian pollution taxes."
                    ),
                    RichLessonSection(
                        type = RichSectionType.SYNTHESIZE,
                        heading = "Microeconomic Analysis Step-by-Step",
                        paragraphs = listOf(
                            "Step 1: Own Price changed? Move ALONG curve. Non-price factor (income, input cost, weather)? SHIFT curve. Step 2: Substitute vs. Complement—if coffee price rises, demand for tea (substitute) shifts RIGHT, while demand for coffee creamer (complement) shifts LEFT. Step 3: Ceiling Below = Shortage; Floor Above = Surplus."
                        ),
                        example = "For an Inferior Good (like instant noodles when household income doubles), higher income shifts demand LEFT."
                    )
                ),
                commonlyConfused = listOf(
                    CommonlyConfusedEntry(
                        topicId = "top_eco_micro",
                        confusion = "Price Ceiling vs. Price Floor Effects",
                        whyRightAnswerIsRight = "A Price Ceiling caps price BELOW equilibrium (helping buyers legally pay less, yet causing shortages as Qd > Qs); a Price Floor props price ABOVE equilibrium (helping sellers/workers receive more, yet causing surpluses as Qs > Qd).",
                        tryIt = CommonlyConfusedTryIt(
                            stem = "Suppose the equilibrium price of palay is ₱22/kg, and government mandates farmers cannot be paid less than ₱28/kg. What market condition results?",
                            choices = listOf(
                                "A binding price ceiling causing a palay shortage",
                                "A binding price floor causing a palay surplus",
                                "Non-binding regulation leaving market price at ₱22",
                                "An automatic leftward shift in farmer income"
                            ),
                            answerIndex = 1,
                            rationales = listOf(
                                "Minimum prices are floors, not ceilings.",
                                "Correct: ₱28 sits above ₱22 equilibrium, acting as a binding floor where Qs exceeds Qd (surplus requiring government buffer buying).",
                                "Because ₱28 exceeds equilibrium ₱22, it actively binds market trades.",
                                "Floors seek to protect seller prices rather than reducing equilibrium value."
                            )
                        )
                    )
                ),
                unitKeyFacts = UnitKeyFactsTable(
                    title = "Microeconomic Equilibrium & Elasticity Table",
                    headers = listOf("Rule / Structure", "Condition", "Predicted Outcome"),
                    rows = listOf(
                        listOf("Inelastic Good (|Ed|<1)", "Price rises 10%", "Qd falls <10% -> Total Revenue RISES"),
                        listOf("Binding Price Ceiling", "Pmax < Equilibrium", "Qd > Qs -> Persistent Shortage"),
                        listOf("Binding Price Floor", "Pmin > Equilibrium", "Qs > Qd -> Persistent Surplus"),
                        listOf("Oligopoly", "Few dominant firms", "Strategic interdependence & barriers")
                    )
                ),
                mnemonic = "Ceiling = Below = Shortage (C-B-S); Floor = Above = Surplus (F-A-S).",
                sources = listOf(
                    LessonSourceClaim("Ten Principles, elasticity revenue tests, and market structures.", "Mankiw, N. G. Principles of Economics."),
                    LessonSourceClaim("Division of labor and price mechanism coordination.", "Smith, A. (1776). The Wealth of Nations.")
                )
            )
        ),

        DeepTopicSupplement(
            topicId = "top_eco_macro",
            estimatedMinutes = 20,
            extraTerms = listOf(
                KeyTerm("GDP vs. GNI (formerly GNP)", "GDP tracks domestic geography (inside PH borders); GNI tracks citizen/resident ownership (GDP + Net Factor Income from Abroad)."),
                KeyTerm("Keynesian Multiplier", "1 / (1 - MPC); each peso of autonomous spending circulates through incomes to amplify aggregate GDP."),
                KeyTerm("TRAIN Law (RA 10963)", "Lowered personal income taxes for workers while raising excise taxes on fuel, sugary drinks, and vehicles.")
            ),
            richContent = RichLessonContent(
                topicId = "top_eco_macro",
                part = "Specialization C",
                learningOutcome = "Analyze national income accounting, inflation causes, unemployment types, BSP monetary policy vs. fiscal tools, and progressive/regressive tax incidence.",
                hook = "If an overseas Filipino nurse earns ₱1.8M in London while a Japanese factory produces ₱500M of cars in Laguna, which figure enters Philippine GDP and which enters Philippine GNI?",
                objectives = listOf(
                    "Calculate GDP via Expenditure Approach (C+I+G+(X-M)) and distinguish domestic borders (GDP) from national factor income (GNI).",
                    "Differentiate Frictional, Structural, and Cyclical unemployment alongside Demand-Pull vs. Cost-Push inflation.",
                    "Predict aggregate output and interest rates under Expansionary vs. Contractionary Monetary (BSP) and Fiscal policies."
                ),
                sections = listOf(
                    RichLessonSection(
                        type = RichSectionType.DEFINE,
                        heading = "National Income Accounting: GDP Borders vs. GNI Residency",
                        paragraphs = listOf(
                            "Gross Domestic Product (GDP = C + I + G + [X - M]) captures market value of all FINAL goods and services produced within Philippine borders in a period—excluding intermediate inputs (to avoid double counting wheat + flour + bread!), used/second-hand resales, purely financial stock transfers, and unpaid home chores.",
                            "Gross National Income (GNI = GDP + Net Primary Income from Abroad) adjusts by geography vs. residency: remittances/income earned by Filipino OFWs abroad add to Philippine GNI (not GDP), while profits repatriated by foreign-owned factories inside Cavite add to Philippine GDP (and subtract from GNI)."
                        ),
                        example = "Using Real GDP (adjusted for inflation via GDP Deflator) rather than Nominal GDP prevents mistaking mere price inflation for actual production growth."
                    ),
                    RichLessonSection(
                        type = RichSectionType.EXPLAIN,
                        heading = "Monetary Tools (BSP) vs. Fiscal Policy (Congress/DOF)",
                        paragraphs = listOf(
                            "To stabilize business cycles, macroeconomic managers deploy two toolkits. Fiscal Policy (Congress + DBM/DOF) alters Government Spending (G) and Taxes (T): during a recession, Expansionary Fiscal Policy increases G and cuts T to stimulate Aggregate Demand; during overheating inflation, Contractionary Fiscal Policy trims G or raises T.",
                            "Monetary Policy (Bangko Sentral ng Pilipinas under RA 7653 / RA 11211) steers liquidity via three levers: (1) Policy Interest Rate (Reverse Repurchase / RRP rate—raising rates cools borrowing & inflation); (2) Reserve Requirement Ratio (RRR—cutting RRR lets banks lend more); (3) Open Market Operations (BSP buys bonds to inject cash = expansionary; sells bonds to absorb cash = contractionary)."
                        ),
                        example = "If rice and oil shocks trigger Cost-Push Stagflation (falling output + rising prices), expansionary stimulus worsens inflation while hiking interest rates deepens recession—creating a classic central bank dilemma."
                    ),
                    RichLessonSection(
                        type = RichSectionType.DISCUSS,
                        heading = "Unemployment Taxonomy & Philippine Tax Incidence",
                        paragraphs = listOf(
                            "Not all joblessness has one cure: Frictional (voluntary job-switching/fresh graduates), Structural (skills mismatch from automation/AI requiring retraining), and Cyclical (recession layoffs needing macro demand stimulus).",
                            "Tax equity examines burden vs. income: Progressive taxes take a larger % from higher earners (income tax under TRAIN brackets); Proportional takes a flat %; Regressive taxes consume a higher % of poor households' budgets (such as 12% VAT on daily groceries or fuel excise)."
                        ),
                        example = "Note David Ricardo's Comparative Advantage: even if Country A is absolutely better at making both rice and microchips, both nations gain by specializing in whichever good carries the lower domestic opportunity cost."
                    ),
                    RichLessonSection(
                        type = RichSectionType.SYNTHESIZE,
                        heading = "Macro Policy Quick Decision Matrix",
                        paragraphs = listOf(
                            "Match crisis -> tool: Recession -> Cut RRR / Buy bonds / Lower RRP / Raise Gov't spending; Inflation -> Raise RRP / Sell bonds / Raise RRR / Cut spending; Skills obsolescence -> Structural retraining."
                        ),
                        example = "Lorenz Curve bowed far from the 45° line = High Gini Coefficient (near 1.0) = Severe income inequality."
                    )
                ),
                commonlyConfused = listOf(
                    CommonlyConfusedEntry(
                        topicId = "top_eco_macro",
                        confusion = "Expansionary vs. Contractionary Open Market Operations (BSP Buying vs. Selling Bonds)",
                        whyRightAnswerIsRight = "When BSP BUYS government securities from banks, cash flows OUT from BSP into banks (increasing money supply -> Expansionary); when BSP SELLS securities, banks pay cash INTO BSP (draining liquidity -> Contractionary).",
                        tryIt = CommonlyConfusedTryIt(
                            stem = "To fight surging demand-pull inflation, Bangko Sentral ng Pilipinas wants to tighten money supply and raise borrowing costs. Which combination works together contractionarily?",
                            choices = listOf(
                                "Lower RRP policy rate and buy government bonds",
                                "Raise RRP policy rate and sell government securities",
                                "Lower Reserve Requirement Ratio and cut taxes",
                                "Buy government bonds and increase government spending"
                            ),
                            answerIndex = 1,
                            rationales = listOf(
                                "Lower rates and buying bonds inject liquidity, accelerating inflation.",
                                "Correct: higher policy rates discourage credit and selling bonds drains bank reserves.",
                                "Cutting RRR and cutting taxes are both expansionary.",
                                "Both actions stimulate aggregate demand further."
                            )
                        )
                    )
                ),
                unitKeyFacts = UnitKeyFactsTable(
                    title = "Macroeconomic Tools & Accounting",
                    headers = listOf("Indicator / Tool", "Expansionary Move", "Contractionary Move"),
                    rows = listOf(
                        listOf("BSP Policy Rate (RRP)", "Lower interest rate", "Raise interest rate"),
                        listOf("Reserve Ratio (RRR)", "Lower reserve %", "Raise reserve %"),
                        listOf("Open Market Ops", "BSP BUYS bonds (+cash)", "BSP SELLS bonds (-cash)"),
                        listOf("Fiscal (G & T)", "Raise spending / Cut tax", "Cut spending / Raise tax")
                    )
                ),
                mnemonic = "GDP = Domestic Borders • GNI = Global Nationals • BSP Buys = Boosts money.",
                sources = listOf(
                    LessonSourceClaim("Monetary policy mandate and open-market instruments of BSP.", "Republic Act No. 7653 & No. 11211 (New Central Bank Act)."),
                    LessonSourceClaim("GDP accounting, Keynesian multiplier, and comparative advantage.", "Mankiw, N. G. Macroeconomics / Principles of Economics.")
                )
            )
        ),

        DeepTopicSupplement(
            topicId = "top_wh_ancient",
            estimatedMinutes = 18,
            extraTerms = listOf(
                KeyTerm("Neolithic Revolution", "Transition from nomadic foraging to sedentary agriculture (~10,000 BCE), creating grain surpluses, specialization, and urban states."),
                KeyTerm("Mandate of Heaven (Tianming)", "Zhou Chinese doctrine linking dynastic rule to moral justice—authorizing overthrow if disasters expose corrupt kings."),
                KeyTerm("Pax Romana", "200-year Roman Mediterranean stability (Augustus to Marcus Aurelius) enabling law, aqueducts, roads, and early Christian spread.")
            ),
            richContent = RichLessonContent(
                topicId = "top_wh_ancient",
                part = "Specialization D",
                learningOutcome = "Explain the ecological-geographic foundations of early river-valley states and trace how classical Mediterranean law, philosophy, and religion shaped governance.",
                hook = "Why did the Code of Hammurabi assign lighter fines when a noble injured a commoner than when he injured a fellow noble? Early written law did not invent modern equality—it codified state authority over private blood feuds.",
                objectives = listOf(
                    "Connect Neolithic agriculture to urbanization, writing, and centralized river governance across 4 cradles.",
                    "Compare Mesopotamian, Egyptian, Indus, and Shang/Zhou institutional legacies.",
                    "Contrast Athenian direct democracy and Greek philosophy against Roman Republican law and imperial expansion."
                ),
                sections = listOf(
                    RichLessonSection(
                        type = RichSectionType.DEFINE,
                        heading = "How River Hydrology Shaped Four Early States",
                        paragraphs = listOf(
                            "Every early civilization solved a distinct river problem: Mesopotamia's Tigris and Euphrates flooded unpredictably, encouraging defensive city-states (Ur, Uruk), pessimism in the Epic of Gilgamesh, cuneiform clay tablets, base-60 math, and Hammurabi's written retributive code ('lex talionis'). By contrast, Egypt's Nile flooded cyclically and deserts insulated it—fostering unified divine pharaohs, optimism, hieroglyphics, and solar calendars.",
                            "Harappa and Mohenjo-Daro in the Indus Valley showcased remarkable municipal sewer grids and standardized weights, while China's Huang He ('Yellow River') fostered centralized Zhou kingship justified by the cyclical Mandate of Heaven."
                        ),
                        example = "Jared Diamond argued the Fertile Crescent's east-west latitude axis accelerated crop diffusion faster than north-south continents."
                    ),
                    RichLessonSection(
                        type = RichSectionType.EXPLAIN,
                        heading = "Classical Greece & Rome: Democracy, Reason & Written Law",
                        paragraphs = listOf(
                            "Mountainous Greek geography fragmented city-states (poleis). Athens pioneered Direct Democracy (excluding women, metics, and enslaved persons) under Cleisthenes and Pericles, while Sparta built a militaristic dual-king oligarchy. Greek inquiry shifted explanation from myth (mythos) toward reason (logos): Socrates (elenchus questioning), Plato ('Republic' philosopher-kings), Aristotle (empirical logic & Golden Mean).",
                            "Rome scaled governance across an empire via Representative institutions (Senate + Tribunes of the Plebs), the Twelve Tables (written plebeian protection), civil engineering (aqueducts/roads), and Justinian's Corpus Juris Civilis—the bedrock of modern civil-law codes including the Philippines'."
                        ),
                        example = "Notice: Athens practiced DIRECT democracy (citizens voted in person in the Ecclesia); the Roman Republic practiced REPRESENTATIVE democracy."
                    ),
                    RichLessonSection(
                        type = RichSectionType.DISCUSS,
                        heading = "Axial Age Traditions & Cultural Synthesis",
                        paragraphs = listOf(
                            "Between 800 and 200 BCE, parallel moral revolutions reframed ethics worldwide: Confucianism (social harmony via Li/Ren) and Daoism (Wu-wei natural flow) in China; Siddhartha Gautama's Buddhism (Four Noble Truths & Eightfold Path rejecting caste); Hebrew ethical monotheism; and Greek rational philosophy—followed by Alexander the Great's Hellenistic fusion."
                        ),
                        example = "Under Ashoka after the Battle of Kalinga, Mauryan imperial statecraft pivoted from conquest to Dharma edicts and Buddhism."
                    ),
                    RichLessonSection(
                        type = RichSectionType.SYNTHESIZE,
                        heading = "Ancient Civilization Matching Matrix",
                        paragraphs = listOf(
                            "Lock down flagship pairings: Sumerians = Cuneiform/Wheel; Babylon = Hammurabi; Phoenicians = Consonantal Alphabet; Lydia = Coined Money; Athens = Direct Democracy; Rome = Twelve Tables / Republic."
                        ),
                        example = "Philippine civil law traditions trace indirectly through Spanish law back to Roman Justinian codification."
                    )
                ),
                commonlyConfused = listOf(
                    CommonlyConfusedEntry(
                        topicId = "top_wh_ancient",
                        confusion = "Athenian Direct Democracy vs. Roman Representative Republic",
                        whyRightAnswerIsRight = "In Classical Athens, adult male citizens voted directly on legislation in the Assembly (Ecclesia); in the Roman Republic, citizens elected magistrates and tribunes to legislate and guard plebeian rights on their behalf.",
                        tryIt = CommonlyConfusedTryIt(
                            stem = "Which legal milestone first forced Roman patrician judges to publish laws visibly in the Forum so plebeians could invoke equal written protections?",
                            choices = listOf("Code of Hammurabi", "Twelve Tables", "Magna Carta", "Mandate of Heaven"),
                            answerIndex = 1,
                            rationales = listOf(
                                "Hammurabi's Code was ancient Babylonian, not Roman.",
                                "Correct: the Law of the Twelve Tables (450 BCE) codified Roman civil rights publicly.",
                                "Magna Carta was medieval English (1215 CE).",
                                "Mandate of Heaven was Zhou Chinese political doctrine."
                            )
                        )
                    )
                ),
                unitKeyFacts = UnitKeyFactsTable(
                    title = "Cradles & Classical Contributions",
                    headers = listOf("Civilization", "River / Region", "Enduring Contribution"),
                    rows = listOf(
                        listOf("Sumer / Babylon", "Tigris–Euphrates", "Cuneiform, wheel, Hammurabi's Code"),
                        listOf("Ancient Egypt", "Nile", "Solar calendar, papyrus, unified state"),
                        listOf("Indus / China", "Indus / Huang He", "Urban drainage / Mandate of Heaven"),
                        listOf("Greece / Rome", "Mediterranean", "Direct democracy / Twelve Tables & civil law")
                    )
                ),
                mnemonic = "TIGRIS-Cuneiform • NILE-Hieroglyphs • INDUS-Drains • HUANG HE-Mandate.",
                sources = listOf(
                    LessonSourceClaim("Biogeography of early Neolithic domestication.", "Diamond, J. (1997). Guns, Germs, and Steel."),
                    LessonSourceClaim("Classical Roman law and Athenian civic structures.", "Spielvogel, J. Western Civilization.")
                )
            )
        ),

        DeepTopicSupplement(
            topicId = "top_wh_modern",
            estimatedMinutes = 18,
            extraTerms = listOf(
                KeyTerm("Treaty of Westphalia (1648)", "Ended the Thirty Years' War and birthed modern territorial state sovereignty & non-interference."),
                KeyTerm("MAIN Causes of WWI", "Militarism, Alliances (Triple Entente vs. Central), Imperialism, Nationalism—ignited at Sarajevo (1914)."),
                KeyTerm("Bipolarity & Proxy Wars", "Cold War stalemate (1947–1991) between US (NATO) and USSR (Warsaw Pact) fought indirectly in Korea, Vietnam, and Angola.")
            ),
            richContent = RichLessonContent(
                topicId = "top_wh_modern",
                part = "Specialization D",
                learningOutcome = "Trace how Renaissance humanism, Enlightenment contracts, industrialization, and total war reshaped sovereign nation-states from 1350 to the post-Cold War world.",
                hook = "Why did the same Enlightenment thinkers championing 'All Men Are Created Equal' inspire Haitian enslaved revolutionaries while Western empires simultaneously scrambled to colonize Asia and Africa? Unpacking modern history reveals tension between liberty at home and empire abroad.",
                objectives = listOf(
                    "Link Renaissance Humanism, Reformation print diffusion, and the Scientific Revolution to secular inquiry.",
                    "Contrast Hobbes, Locke, Montesquieu, and Rousseau on sovereignty, rights, and constitutional design.",
                    "Analyze Industrialization, WWI's punitive Versailles settlement, WWII totalitarianism, and Cold War decolonization."
                ),
                sections = listOf(
                    RichLessonSection(
                        type = RichSectionType.DEFINE,
                        heading = "Intellectual Watersheds: Renaissance -> Reformation -> Enlightenment",
                        paragraphs = listOf(
                            "Italian Renaissance humanists (Petrarch, Erasmus, Leonardo, Michelangelo) shifted intellectual focus from scholastic dogma toward civic agency and classical antiquity, amplified exponentially by Gutenberg's movable type (~1450). That print revolution let Martin Luther's 95 Theses (1517) challenge papal indulgences and translate Scripture into vernacular tongues.",
                            "The Scientific Revolution (Copernicus, Galileo, Newton) established empirical falsification, inspiring Enlightenment philosophers: John Locke grounded natural rights (Life, Liberty, Property) and right of revolution; Montesquieu split government into 3 branches ('Spirit of the Laws'); Rousseau defined sovereignty in the General Will."
                        ),
                        example = "Both the US Constitution and the 1899 Philippine Malolos Charter draw directly on Locke's consent of the governed and Montesquieu's tripartite checks."
                    ),
                    RichLessonSection(
                        type = RichSectionType.EXPLAIN,
                        heading = "Industrial Capitalism, Imperialism & World Wars",
                        paragraphs = listOf(
                            "Britain's Agricultural Revolution + Enclosure + coal/iron reserves + James Watt's steam engine sparked the Industrial Revolution (c. 1760), shifting labor from cottages to wage factories—triggering both urban wealth and Marx's socialist critique ('Communist Manifesto', 1848). Demand for raw rubber, minerals, and captive markets drove 'New Imperialism' across Africa (Berlin Conference 1884–85) and Asia.",
                            "Entangling alliances turned the 1914 Sarajevo assassination into WWI. The punitive 1919 Treaty of Versailles burdened Weimar Germany with reparations and war guilt, incubating economic collapse and Hitler's fascism—leading to WWII (1939–1945), the Holocaust, Nuremberg trials, and the founding of the United Nations (1945)."
                        ),
                        example = "Notice how Versailles sowed instability rather than durable peace—motivating post-WWII leaders to build the Marshall Plan and UN instead."
                    ),
                    RichLessonSection(
                        type = RichSectionType.DISCUSS,
                        heading = "Cold War Containment & Non-Aligned Decolonization",
                        paragraphs = listOf(
                            "US Containment (Truman Doctrine, Marshall Plan, NATO) clashed against Soviet expansion (Warsaw Pact, Sputnik) through nuclear deterrence (MAD) and proxy wars. Simultaneously, colonized nations across Asia and Africa asserted sovereignty at the 1955 Bandung Conference—forging the Non-Aligned Movement."
                        ),
                        example = "Mikhail Gorbachev's Glasnost (political openness) and Perestroika (economic restructuring) accelerated the 1991 dissolution of the USSR."
                    ),
                    RichLessonSection(
                        type = RichSectionType.SYNTHESIZE,
                        heading = "Modern World History Synthesis Key",
                        paragraphs = listOf(
                            "Anchor authors cleanly: Prince = Machiavelli; Leviathan = Hobbes; Two Treatises = Locke; Spirit of the Laws = Montesquieu; Social Contract = Rousseau; Wealth of Nations = Adam Smith; Das Kapital = Karl Marx."
                        ),
                        example = "1945 San Francisco UN Founding: Carlos P. Romulo represented the Philippine Commonwealth as a vocal champion of colonized peoples' self-determination."
                    )
                ),
                commonlyConfused = listOf(
                    CommonlyConfusedEntry(
                        topicId = "top_wh_modern",
                        confusion = "Thomas Hobbes vs. John Locke (Social Contract)",
                        whyRightAnswerIsRight = "Both used social contract theory, yet Hobbes ('Leviathan') viewed human nature as chaotic ('solitary, poor, nasty, brutish, short') requiring an ABSOLUTE sovereign ruler; Locke ('Second Treatise') argued citizens possess inalienable natural rights and may OVERTHROW an abusive government.",
                        tryIt = CommonlyConfusedTryIt(
                            stem = "Which Enlightenment philosopher asserted that government is a fiduciary trust protecting Life, Liberty, and Property—forfeited if the ruler becomes tyrannical?",
                            choices = listOf("Thomas Hobbes", "John Locke", "Niccolo Machiavelli", "Otto von Bismarck"),
                            answerIndex = 1,
                            rationales = listOf(
                                "Hobbes defended undivided absolute monarchy to avoid anarchy.",
                                "Correct: John Locke articulated natural rights and the legitimate right of revolution.",
                                "Machiavelli analyzed realist statecraft in Renaissance Italy.",
                                "Bismarck was 19th-century German Realpolitik chancellor."
                            )
                        )
                    )
                ),
                unitKeyFacts = UnitKeyFactsTable(
                    title = "Enlightenment & 20th-Century Milestones",
                    headers = listOf("Era / Treaty", "Key Figure / Event", "Structural Consequence"),
                    rows = listOf(
                        listOf("Reformation (1517)", "Martin Luther", "Vernacular literacy & religious pluralism"),
                        listOf("Enlightenment", "Locke & Montesquieu", "Natural rights + Separation of Powers"),
                        listOf("Versailles (1919)", "WWI settlement", "German reparations -> fueled WWII"),
                        listOf("Bandung (1955)", "Afro-Asian summit", "Launched Non-Aligned decolonization solidarity")
                    )
                ),
                mnemonic = "Hobbes = Absolute Peace; Locke = Liberty & Rights; Montesquieu = 3 Branches.",
                sources = listOf(
                    LessonSourceClaim("Natural rights and conditional political consent.", "Locke, J. (1689). Second Treatise of Government."),
                    LessonSourceClaim("Industrial transformation and 20th-century bipolar world history.", "Hobsbawm, E. The Age of Extremes.")
                )
            )
        ),

        DeepTopicSupplement(
            topicId = "top_wh_asia",
            estimatedMinutes = 18,
            extraTerms = listOf(
                KeyTerm("Indianization / Mandala Polities", "Voluntary cultural adaptation of Sanskrit statecraft, epics, and trade models across early Southeast Asian kingdoms (Majapahit, Angkor, Srivijaya)."),
                KeyTerm("Meiji Restoration (1868)", "Japan's rapid state-directed modernization ('Rich Country, Strong Army') avoiding Western colonization."),
                KeyTerm("ZOPFAN (1971) & ASEAN Charter (2007)", "Southeast Asian neutrality pledge and legal charter binding ASEAN's 3 pillars.")
            ),
            richContent = RichLessonContent(
                topicId = "top_wh_asia",
                part = "Specialization D",
                learningOutcome = "Analyze Asian civilizational continuity, contrasting Meiji modernization vs. Qing stagnation, anti-colonial nationalism, and ASEAN's distinctive consensus architecture.",
                hook = "Why did Japan defeat Russia in 1905 and avoid colonization while Qing China suffered 'unequal treaties' after the Opium Wars? Comparing Meiji institutional reform vs. Qing resistance uncovers the structural logic of modernization.",
                objectives = listOf(
                    "Contrast Mauryan/Gupta India, Tang/Song China, and classical Southeast Asian maritime kingdoms (Srivijaya, Majapahit, Angkor).",
                    "Compare Meiji Japan's elite industrialization against Qing China's self-strengthening failures and India's Satyagraha.",
                    "Evaluate ASEAN's three pillars, founding 1967 signatories, and 'ASEAN Way' consensus trade-offs."
                ),
                sections = listOf(
                    RichLessonSection(
                        type = RichSectionType.DEFINE,
                        heading = "Asian Golden Ages & Southeast Asian Maritime Crossroads",
                        paragraphs = listOf(
                            "South Asia produced the Mauryan Empire (Ashoka's edicts) and the Gupta Golden Age (decimal system, concept of zero, Aryabhata astronomy, Kalidasa Sanskrit drama), later blended with Persianate architecture under the Mughals (Akbar's syncretism; Shah Jahan's Taj Mahal).",
                            "East Asia scaled bureaucracy via China's Qin standardization, Han Silk Road + Civil Service Merit Exams (Confucian classics), Tang poetry, and Song printing/magnetic compass/paper money. Meanwhile, Southeast Asia thrived on monsoon spice trade via thalassocratic Srivijaya (Sumatra, Mahayana trade hub), Javanese Majapahit, and hydraulic Khmer Angkor Wat."
                        ),
                        example = "Notice: 'Indianization' in Southeast Asia was driven by trade invitation and localized adaptation—NOT Indian military conquest!"
                    ),
                    RichLessonSection(
                        type = RichSectionType.EXPLAIN,
                        heading = "Divergent Responses to Western Imperialism",
                        paragraphs = listOf(
                            "When Western steamships forced open Asian ports (1839–42 Opium Wars/Treaty of Nanjing in China; Commodore Perry 1853 in Tokugawa Japan), outcomes diverged sharply. Qing rulers resisted deep institutional overhaul until Sun Yat-sen's 1911 Revolution (Three Principles: Nationalism, Democracy, People's Livelihood).",
                            "By contrast, Japan's 1868 Meiji Restoration dismantled feudal samurai privileges, abolished internal tariffs, built national railways/schools, and drafted a constitutional monarchy—becoming Asia's first industrial power. In India, Mahatma Gandhi fused spiritual ahimsa (non-violence) and satyagraha (truth-force civil disobedience like the 1930 Salt March) to mobilize mass decolonization."
                        ),
                        example = "Remember the 3-way regional contrast: Meiji Japan = top-down industrial defensive modernization; Sun Yat-sen China = republican overthrow; Gandhi India = moral mass non-cooperation."
                    ),
                    RichLessonSection(
                        type = RichSectionType.DISCUSS,
                        heading = "ASEAN Regionalism & 'The ASEAN Way'",
                        paragraphs = listOf(
                            "Born amid Cold War tensions on August 8, 1967 via the Bangkok Declaration (signed by Narciso Ramos for PH, Adam Malik for ID, Tun Abdul Razak for MY, S. Rajaratnam for SG, Thanat Khoman for TH), ASEAN prioritizes Musyawarah/Mufakat (consultation & consensus) and strict non-interference in domestic affairs.",
                            "In 2015 ASEAN launched three integrated Community pillars: Political-Security (APSC), Economic (AEC — single market/production base), and Socio-Cultural (ASCC)."
                        ),
                        example = "Consensus prevents superpower proxy splits yet slows rapid collective enforcement on regional crises like Myanmar or South China Sea codes."
                    ),
                    RichLessonSection(
                        type = RichSectionType.SYNTHESIZE,
                        heading = "Asian History & ASEAN Quick Anchor",
                        paragraphs = listOf(
                            "Keep Asian pillars crisp: Gupta = Zero; Han = Silk Road + Exams; Tang/Song = Compass/Printing/Gunpowder; Meiji = 1868 Modernization; 1967 ASEAN Founding 5 = PH, ID, MY, SG, TH (with Timor-Leste advancing as 11th)."
                        ),
                        example = "Philippine signatory to the 1967 Bangkok Declaration: Foreign Affairs Sec. Narciso Ramos."
                    )
                ),
                commonlyConfused = listOf(
                    CommonlyConfusedEntry(
                        topicId = "top_wh_asia",
                        confusion = "Three ASEAN Community Pillars vs. Original Founding Members",
                        whyRightAnswerIsRight = "ASEAN has 5 founding states (1967: ID, MY, PH, SG, TH), expanded to 10 (plus BN, VN, LA, MM, KH), organized structurally around THREE pillars: APSC (Political-Security), AEC (Economic), and ASCC (Socio-Cultural).",
                        tryIt = CommonlyConfusedTryIt(
                            stem = "Which Southeast Asian state was NOT among the five original signatories of the 1967 Bangkok Declaration founding ASEAN?",
                            choices = listOf("Singapore", "Thailand", "Vietnam", "Malaysia"),
                            answerIndex = 2,
                            rationales = listOf(
                                "Singapore (S. Rajaratnam) was an original 1967 founder.",
                                "Thailand (Thanat Khoman) hosted and signed the 1967 Bangkok Declaration.",
                                "Correct: Vietnam joined ASEAN in 1995; the 1967 founders were Indonesia, Malaysia, Philippines, Singapore, and Thailand.",
                                "Malaysia (Tun Abdul Razak) was an original 1967 founder."
                            )
                        )
                    )
                ),
                unitKeyFacts = UnitKeyFactsTable(
                    title = "Asian Civilizations & Regionalism",
                    headers = listOf("Empire / Event", "Time / Founder", "Historical Milestone"),
                    rows = listOf(
                        listOf("Gupta Empire", "c. 320–550 CE", "Indian Golden Age: decimal zero, astronomy"),
                        listOf("Han & Song China", "202 BCE / 960 CE", "Silk Road, Civil Service, Compass, Movable Type"),
                        listOf("Meiji Restoration", "1868 Japan", "Rapid abolition of feudalism & industrialization"),
                        listOf("ASEAN Founding", "Aug 8, 1967", "PH, ID, MY, SG, TH (Narciso Ramos for PH)")
                    )
                ),
                mnemonic = "1967 ASEAN Five: P-I-M-S-T (Philippines, Indonesia, Malaysia, Singapore, Thailand).",
                sources = listOf(
                    LessonSourceClaim("Bangkok Declaration text and ASEAN Community Pillars.", "ASEAN Secretariat (1967 / 2015)."),
                    LessonSourceClaim("Comparative Asian statecraft and Indianized Southeast Asian polities.", "Osborne, M. Southeast Asia: An Introductory History.")
                )
            )
        ),

        DeepTopicSupplement(
            topicId = "top_cul_concepts",
            estimatedMinutes = 18,
            extraTerms = listOf(
                KeyTerm("Sapir-Whorf Hypothesis", "Linguistic relativity arguing language categories shape how speakers perceive time, color, and social relations."),
                KeyTerm("Merton's Strain Theory", "Anomie arises when culturally celebrated goals (wealth) exceed institutionalized legitimate access—producing Conformity, Innovation, Ritualism, Retreatism, or Rebellion."),
                KeyTerm("Acculturation vs. Assimilation vs. Amalgamation", "Acculturation retains core identity while adopting traits; Assimilation absorbs into dominant group; Amalgamation blends biological/cultural groups.")
            ),
            richContent = RichLessonContent(
                topicId = "top_cul_concepts",
                part = "Specialization E",
                learningOutcome = "Diagnose cultural norms, structural inequality, sociological paradigms, and acculturation vs. assimilation using precise anthropological and sociological theory.",
                hook = "Why do Robert Merton's 'Innovators' still chase the exact same material wealth society celebrates, yet resort to illicit means? Because cultural goals and institutional opportunities fell out of alignment.",
                objectives = listOf(
                    "Classify behavioral expectations cleanly across Folkways, Mores, Taboos, and Codified Laws.",
                    "Apply Structural Functionalism (Manifest/Latent), Conflict Theory, and Symbolic Interactionism to social institutions.",
                    "Contrast Ethnocentrism, Xenocentrism, Cultural Relativism, Cultural Lag, Acculturation, and Assimilation."
                ),
                sections = listOf(
                    RichLessonSection(
                        type = RichSectionType.DEFINE,
                        heading = "Normative Strength & Cultural Orientations",
                        paragraphs = listOf(
                            "William Graham Sumner ranked norms by moral sanction intensity: Folkways (everyday etiquette like 'po/opo' or fork placement—breaking feels rude, not evil); Mores (deep moral/ethical imperatives like honesty or fidelity—violation brings moral outrage); Taboos (visceral sacred prohibitions like incest); and Laws (state-codified rules enforced by courts).",
                            "In cultural appraisal, Ethnocentrism treats one's own group as superior yardstick; Xenocentrism treats foreign products/accents as inherently superior (colonial mentality); Cultural Relativism is the methodological discipline of understanding a practice inside its own cultural logic BEFORE passing moral judgment."
                        ),
                        example = "William Ogburn's 'Cultural Lag' explains why AI deepfakes and drone surveillance appear decades before legislatures pass digital privacy laws—material culture outpaces non-material norms."
                    ),
                    RichLessonSection(
                        type = RichSectionType.EXPLAIN,
                        heading = "Three Macro-to-Micro Sociological Paradigms",
                        paragraphs = listOf(
                            "Structural Functionalism (Durkheim, Parsons, Merton) asks how an institution stabilizes society—distinguishing Manifest Functions (intended, e.g., schools teach reading) from Latent Functions (unintended side effects, e.g., peer networks, marriage markets, childcare) and Dysfunctions.",
                            "Conflict Theory (Marx, Weber, Mills) exposes whose class or power interest institutions serve—viewing tracking, credentials, and media narratives as tools preserving privilege. Symbolic Interactionism (Cooley, Mead, Goffman's Dramaturgy—Front Stage vs. Back Stage) examines how face-to-face symbols negotiate shared reality."
                        ),
                        example = "Asking 'What happens to a college diploma's prestige when every worker holds one?' reflects Conflict Theory (credential inflation); asking 'Why do families gather at wakes?' reflects Functionalism (grief solidarity)."
                    ),
                    RichLessonSection(
                        type = RichSectionType.DISCUSS,
                        heading = "Culture Change: Diffusion, Acculturation & Assimilation",
                        paragraphs = listOf(
                            "Acculturation occurs when minorities adopt dominant language/tools while keeping heritage festivals, cuisine, and kinship values (additive). Assimilation completely erases minority language/identity into the dominant mainstream (subtractive). Amalgamation occurs via intermarriage creating a new hybrid synthesis."
                        ),
                        example = "Filipino-Chinese communities speaking Mandarin/Hokkien alongside Tagalog/English while celebrating Lunar New Year + Noche Buena exemplify bicultural Acculturation."
                    ),
                    RichLessonSection(
                        type = RichSectionType.SYNTHESIZE,
                        heading = "Sociology & Anthropology Discrimination Key",
                        paragraphs = listOf(
                            "Match theorist to hallmark: Sumner = Folkways/Mores; Ogburn = Cultural Lag; Merton = Manifest/Latent & Strain Anomie; Goffman = Dramaturgy; Bourdieu = Cultural/Social Capital; Durkheim = Mechanical vs. Organic Solidarity."
                        ),
                        example = "Remember Max Weber added Status (prestige) and Party (political power) to Marx's economic Class!"
                    )
                ),
                commonlyConfused = listOf(
                    CommonlyConfusedEntry(
                        topicId = "top_cul_concepts",
                        confusion = "Acculturation vs. Assimilation vs. Enculturation",
                        whyRightAnswerIsRight = "Enculturation is learning one's OWN birth culture from infancy; Acculturation is adopting external traits from another culture while retaining one's core identity; Assimilation is losing original heritage to merge completely into the dominant culture.",
                        tryIt = CommonlyConfusedTryIt(
                            stem = "An immigrant community learns English for workplace mobility while preserving its indigenous mother tongue, traditional weddings, and culinary heritage at home. Which process does this demonstrate?",
                            choices = listOf("Forced assimilation", "Acculturation", "Xenocentrism", "Cultural lag"),
                            answerIndex = 1,
                            rationales = listOf(
                                "Assimilation entails abandoning original heritage identity.",
                                "Correct: adopting host-culture tools alongside keeping heritage identity is Acculturation.",
                                "Xenocentrism assumes automatic superiority of foreign culture.",
                                "Cultural lag tracks tech vs. norm timing gaps."
                            )
                        )
                    )
                ),
                unitKeyFacts = UnitKeyFactsTable(
                    title = "Sociological Norms & Paradigms",
                    headers = listOf("Term / Theorist", "Core Distinction", "Board Example"),
                    rows = listOf(
                        listOf("Folkways vs. Mores", "Etiquette vs. Moral code", "Table manners vs. marital fidelity"),
                        listOf("Cultural Lag (Ogburn)", "Material > Non-material pace", "Biotech cloning ahead of bioethics law"),
                        listOf("Merton Functions", "Manifest vs. Latent", "Degree learning vs. alumni networking"),
                        listOf("Durkheim Solidarity", "Mechanical vs. Organic", "Traditional likeness vs. modern specialization")
                    )
                ),
                mnemonic = "ENculturation = Native birth • ACculturation = Add second culture • ASsimilation = Absorbed.",
                sources = listOf(
                    LessonSourceClaim("Manifest/Latent functions and anomie strain typology.", "Merton, R. K. (1968). Social Theory and Social Structure."),
                    LessonSourceClaim("Folkways and moral sanction gradations.", "Sumner, W. G. (1906). Folkways.")
                )
            )
        ),

        DeepTopicSupplement(
            topicId = "top_cul_ph_ipra",
            estimatedMinutes = 18,
            extraTerms = listOf(
                KeyTerm("Kapwa & Kagandahang-Loob", "Enriquez's core shared-identity value linked via shared humanity (Kagandahang-loob) to surface norms."),
                KeyTerm("Accommodative vs. Confrontative Values", "Enriquez proved colonial writers misread 'Bahala na' as fatalism—it actually means determined courage under uncertainty."),
                KeyTerm("CADT vs. CALT (RA 8371)", "CADT recognizes communal Indigenous Cultural Community ancestral domains; CALT recognizes individual/clan ancestral lands.")
            ),
            richContent = RichLessonContent(
                topicId = "top_cul_ph_ipra",
                part = "Specialization E",
                learningOutcome = "Analyze Sikolohiyang Pilipino's indigenous value hierarchy and apply RA 8371 (IPRA)'s Four Bundles of Rights, FPIC, and CADT safeguards accurately.",
                hook = "Why did Virgilio Enriquez challenge American psychologists who labeled Filipino 'Bahala na' as passive fatalism and 'Hiya' as weak shame? Because colonial translations ignored Kapwa as the moral core.",
                objectives = listOf(
                    "Reconstruct Enriquez's full value architecture separating Accommodative from Confrontative surface values.",
                    "Apply RA 8371 (IPRA 1997) Four Bundles of Rights, FPIC, CADT/CALT, and NCIP mandates.",
                    "Distinguish colonial reductionism from authentic Kapwa-centered civic solidarity."
                ),
                sections = listOf(
                    RichLessonSection(
                        type = RichSectionType.DEFINE,
                        heading = "Sikolohiyang Pilipino: Kapwa as Pivotal Core Value",
                        paragraphs = listOf(
                            "Pioneered by UP psychologist Virgilio Enriquez in the 1970s, Sikolohiyang Pilipino ('Filipino Psychology') exposed how Western clinical tests stripped Filipino behavior of relational context. At the foundation sits KAPWA (the unity of 'self' and 'other'—shared inner humanity), bridged to surface interactions via Pakiramdam (shared inner perception) and Kagandahang-Loob (shared nobility/generosity).",
                            "Enriquez sorted surface values into two poles: Colonial-emphasized Accommodative values (Hiya = propriety/sense of dignity, NOT mere cowardice; Utang na loob = gratitude; Pakikisama = smooth harmony) and neglected Confrontative values (Bahala na = risk-taking courage/determination; Lakas ng loob = inner guts; Pakikibaka = collective struggle against injustice)."
                        ),
                        example = "'Pakikisama' yields for surface harmony (e.g., going along with a clique); 'Pakikipagkapwa' risks speaking honest truth out of deep moral solidarity."
                    ),
                    RichLessonSection(
                        type = RichSectionType.EXPLAIN,
                        heading = "Indigenous Peoples' Rights Act (RA 8371 / IPRA 1997)",
                        paragraphs = listOf(
                            "Enacted in 1997 under the 1987 Constitution Art. II Sec. 22 & Art. XII Sec. 5, IPRA broke centuries of colonial 'Regalian Doctrine' land dispossession by recognizing native title to ancestral lands held since time immemorial.",
                            "IPRA guarantees Four Bundles of Rights overseen by the National Commission on Indigenous Peoples (NCIP): (1) Ancestral Domains & Lands (CADT communal / CALT clan titles), (2) Self-Governance & Empowerment (customary justice/tribal governance), (3) Social Justice & Human Rights, and (4) Cultural Integrity (indigenous knowledge & heritage protection). Crucially, mining, logging, or dams inside ancestral territories CANNOT proceed without FPIC (Free, Prior, and Informed Consent)."
                        ),
                        example = "If a hydro dam promises huge provincial GDP yet skips genuine elder consultation or manipulates signatures inside an ancestral domain, it violates RA 8371's mandatory FPIC."
                    ),
                    RichLessonSection(
                        type = RichSectionType.DISCUSS,
                        heading = "Balancing National Development & Indigenous Sovereignty",
                        paragraphs = listOf(
                            "Supreme Court jurisprudence (Cruz v. Secretary of DENR, 2000) upheld IPRA's constitutionality, affirming indigenous communal stewardship of biodiversity and watersheds alongside state natural resource stewardship."
                        ),
                        example = "DepEd's Indigenous Peoples Education (IPEd) Framework (DO 62, s. 2011) embeds mother-tongue and elders' ecological wisdom directly into local curricula."
                    ),
                    RichLessonSection(
                        type = RichSectionType.SYNTHESIZE,
                        heading = "Sikolohiyang Pilipino & IPRA Diagnostic Key",
                        paragraphs = listOf(
                            "Core value = Kapwa; Linking socio-personal value = Kagandahang-loob; Pivotal interpersonal skill = Pakiramdam; IPRA agency = NCIP; Consent rule = FPIC; Communal Domain Title = CADT."
                        ),
                        example = "Remember the 8 interaction levels in Sikolohiyang Pilipino climb from 'ibang-tao' (Pakikitungo -> Pakikipagpalagayang-loob) up to 'hindi-ibang-tao' peak: Pakikiisa (oneness)."
                    )
                ),
                commonlyConfused = listOf(
                    CommonlyConfusedEntry(
                        topicId = "top_cul_ph_ipra",
                        confusion = "CADT vs. CALT vs. FPIC under RA 8371",
                        whyRightAnswerIsRight = "CADT certifies communal ownership over an entire Ancestral Domain (watersheds, forests, hunting grounds); CALT certifies individual/family ownership over an Ancestral Land; FPIC is the mandatory consent process before outsiders implement projects inside those domains.",
                        tryIt = CommonlyConfusedTryIt(
                            stem = "Before a renewable energy firm surveys geothermal wells inside a Mangyan ancestral domain in Mindoro, what legal safeguard under RA 8371 must it secure through the NCIP?",
                            choices = listOf(
                                "Certificate of Ancestral Land Transfer",
                                "Free, Prior, and Informed Consent (FPIC)",
                                "Expropriation via Eminent Domain",
                                "Municipal Barangay Clearance only"
                            ),
                            answerIndex = 1,
                            rationales = listOf(
                                "CALT is an ownership title issued to families, not a project consultation clearance.",
                                "Correct: RA 8371 requires Free, Prior, and Informed Consent from the ICC/IP community verified by NCIP.",
                                "IPRA protects ancestral domains from unilateral bypassing without FPIC.",
                                "Barangay clearance cannot substitute for statutory FPIC under IPRA."
                            )
                        )
                    )
                ),
                unitKeyFacts = UnitKeyFactsTable(
                    title = "Kapwa & IPRA Reference Table",
                    headers = listOf("Concept / Statute", "Author / Agency", "Core Meaning"),
                    rows = listOf(
                        listOf("Kapwa", "Virgilio Enriquez", "Shared identity uniting self and other"),
                        listOf("Bahala na (Confrontative)", "Sikolohiyang Pilipino", "Active courage & resilience under uncertainty"),
                        listOf("RA 8371 (IPRA, 1997)", "NCIP", "4 Bundles of Rights; native title over domains"),
                        listOf("FPIC & CADT", "IPRA Mechanism", "Mandatory informed consent + communal title")
                    )
                ),
                mnemonic = "K-P-K: Kapwa (Core), Pakiramdam (Pivotal skill), Kagandahang-loob (Linking value) • IPRA = 4 Bundles + FPIC + NCIP.",
                sources = listOf(
                    LessonSourceClaim("Kapwa core architecture and accommodative vs. confrontative values.", "Enriquez, V. G. (1992). From Colonial to Liberation Psychology."),
                    LessonSourceClaim("Four bundles of indigenous rights, CADT, and FPIC.", "Republic Act No. 8371 (Indigenous Peoples' Rights Act of 1997).")
                )
            )
        ),

        DeepTopicSupplement(
            topicId = "top_phi_traditions",
            estimatedMinutes = 18,
            extraTerms = listOf(
                KeyTerm("Categorical vs. Hypothetical Imperative", "Hypothetical depends on selfish desires ('If you want praise, be honest'); Categorical commands universal duty unconditionally."),
                KeyTerm("Existentialism (Sartre)", "'Existence precedes essence'—humans have no pre-fixed script; we define meaning via free authentic choices."),
                KeyTerm("Filipino Nationalist Historiography", "Rizal, Mabini, Recto, Agoncillo, and Constantino centering Filipino dignity against colonial dependency.")
            ),
            richContent = RichLessonContent(
                topicId = "top_phi_traditions",
                part = "Specialization E",
                learningOutcome = "Compare Eastern wisdom, Western normative ethics, and Filipino civic philosophy to adjudicate moral-political conflicts cleanly.",
                hook = "If Confucius prioritizes filial duty, Kant prioritizes universal duty, and Mill maximizes aggregate happiness, how would each judge a mayor bending zoning rules to feed his starving neighborhood?",
                objectives = listOf(
                    "Contrast Confucianism, Daoism, Hinduism, and Buddhism on moral order, duty, and liberation.",
                    "Apply Virtue Ethics, Kantian Deontology, Utilitarianism, and Existentialism to civic dilemmas.",
                    "Synthesize Filipino socio-political thought from Rizal and Mabini to Recto and Constantino."
                ),
                sections = listOf(
                    RichLessonSection(
                        type = RichSectionType.DEFINE,
                        heading = "Eastern Moral Traditions: Harmony, Duty & Detachment",
                        paragraphs = listOf(
                            "Eastern philosophies anchor ethics in relational or cosmic alignment rather than isolated rights. Confucianism cultivates Ren (humaneness/benevolence), Li (proper ritual order), and Xiao (filial piety), holding rulers morally accountable by personal example. Daoism (Laozi) urges Wu-wei—effortless harmony with natural flow rather than coercive over-engineering.",
                            "South Asian traditions trace moral consequence across Samsara: Hinduism links Dharma (moral duty by stage of life) and Karma toward Moksha; Buddhism diagnoses Dukkha (suffering driven by craving/attachment) curable via the Eightfold Path toward Nirvana."
                        ),
                        example = "In Confucian statecraft, if a government relies purely on harsh legal fear (Legalism) without moral integrity, subjects dodge rules rather than becoming virtuous."
                    ),
                    RichLessonSection(
                        type = RichSectionType.EXPLAIN,
                        heading = "Western Political & Ethical Pillars",
                        paragraphs = listOf(
                            "Western reasoning spans four major axes: (1) Classical Perfectionism (Plato's philosopher-king justice; Aristotle's Golden Mean & 'man is by nature a political animal'); (2) Deontology (Kant's Categorical Imperative forbidding treating people as mere tools); (3) Consequentialism (Bentham's hedonic quantity vs. Mill's qualitative higher pleasures); (4) Existentialism (Sartre & Kierkegaard—radical freedom and personal responsibility without excuses)."
                        ),
                        example = "Bentham argued pushpin equals poetry if pleasure quantity matches; John Stuart Mill replied 'Better to be Socrates dissatisfied than a fool satisfied' (qualitative Utilitarianism)."
                    ),
                    RichLessonSection(
                        type = RichSectionType.DISCUSS,
                        heading = "Filipino Social & Anti-Colonial Philosophy",
                        paragraphs = listOf(
                            "Filipino thinkers wove Enlightenment constitutionalism into anti-colonial struggle: Rizal prioritized education and civic conscience ('No tyrants where there are no slaves'); Mabini's 'True Decalogue' wedded love of God, reason, and national honor; Jacinto's Kartilya defined nobility by moral integrity across class & gender; Claro M. Recto and Renato Constantino later diagnosed how economic dependency and colonial schooling ('Miseducation of the Filipino') perpetuate mental subordination."
                        ),
                        example = "Recto warned that formal political independence without economic and foreign-policy independence leaves a nation vulnerable to neo-colonial leverage."
                    ),
                    RichLessonSection(
                        type = RichSectionType.SYNTHESIZE,
                        heading = "Philosophical Alignment Matrix",
                        paragraphs = listOf(
                            "Identify thinkers fast: Golden Mean = Aristotle; Universalizable Duty = Kant; Greatest Happiness = Mill/Bentham; Existence Precedes Essence = Sartre; Filial Piety & Ren = Confucius; Wu-wei = Laozi; Miseducation = Constantino."
                        ),
                        example = "Rawls' 'Veil of Ignorance' asks lawmakers to design fair social rules without knowing whether they'll be born rich, poor, or disabled."
                    )
                ),
                commonlyConfused = listOf(
                    CommonlyConfusedEntry(
                        topicId = "top_phi_traditions",
                        confusion = "Kantian Deontology vs. Utilitarianism",
                        whyRightAnswerIsRight = "Kantian Deontology evaluates the intrinsic moral duty and universalizability of an act regardless of results; Utilitarianism evaluates solely whether the act produces the greatest net happiness over suffering for the greatest number.",
                        tryIt = CommonlyConfusedTryIt(
                            stem = "A city council opposes demolishing one innocent family's ancestral home without lawful consent, arguing no public park benefit justifies violating an individual's basic dignity as a mere means. This reflects:",
                            choices = listOf("Act Utilitarianism", "Kantian Deontology", "Legalism", "Social Darwinism"),
                            answerIndex = 1,
                            rationales = listOf(
                                "Utilitarianism would support sacrificing one household if net park happiness were greater.",
                                "Correct: Kant's Humanity Formulation forbids treating individuals merely as means to others' ends.",
                                "Legalism prioritizes strict state power and obedience.",
                                "Social Darwinism justifies survival of the stronger."
                            )
                        )
                    )
                ),
                unitKeyFacts = UnitKeyFactsTable(
                    title = "Eastern, Western & Filipino Thinkers",
                    headers = listOf("Tradition", "Key Thinker", "Foundational Concept"),
                    rows = listOf(
                        listOf("Chinese Ethics", "Confucius / Laozi", "Ren & Xiao / Wu-wei harmony"),
                        listOf("Western Virtue/Duty", "Aristotle / Kant", "Golden Mean / Categorical Imperative"),
                        listOf("Consequence / Justice", "Mill / John Rawls", "Greatest Good / Veil of Ignorance"),
                        listOf("Filipino Thought", "Mabini / Constantino", "True Decalogue / Miseducation critique")
                    )
                ),
                mnemonic = "Aristotle = Habit/Mean • Kant = Duty/No Tools • Mill = Outcome Happiness • Rawls = Blindfolded Fairness.",
                sources = listOf(
                    LessonSourceClaim("Critique of colonial consciousness in Philippine education.", "Constantino, R. (1966). The Miseducation of the Filipino."),
                    LessonSourceClaim("Justice as Fairness and the Veil of Ignorance.", "Rawls, J. (1971). A Theory of Justice.")
                )
            )
        ),

        DeepTopicSupplement(
            topicId = "top_ph_consti",
            estimatedMinutes = 22,
            extraTerms = listOf(
                KeyTerm("Three Inherent Powers of State", "Police Power (general welfare), Eminent Domain (taking property for public use + just compensation), Taxation (revenue)."),
                KeyTerm("Bill of Rights Writs", "Habeas Corpus (unlawful detention), Amparo (life/liberty/security threats), Habeas Data (privacy of gathered personal info), Kalikasan (environmental protection)."),
                KeyTerm("Section 12 vs. Section 17 (Art. III)", "Sec. 12 = Miranda Rights during custodial investigation; Sec. 17 = Privilege against self-incrimination in all proceedings.")
            ),
            extraBoardTips = listOf(
                "Memorize Impeachment mechanics: House initiates (1/3 vote of all members); Senate tries and convicts (2/3 vote of all Senators) -> Presided over by Chief Justice ONLY when the President is on trial!"
            ),
            richContent = RichLessonContent(
                topicId = "top_ph_consti",
                part = "Specialization F",
                learningOutcome = "Apply 1987 Constitutional provisions, Bill of Rights protections, separation-of-powers checks, and RA 7160 LGU devolution to concrete legal scenarios.",
                hook = "If police stop a motorist for a traffic violation without formal arrest, must they immediately read Miranda Rights? Knowing EXACTLY when Art. III Sec. 12 triggers distinguishes real constitutional analysis from guesswork.",
                objectives = listOf(
                    "Distinguish Police Power, Eminent Domain, and Taxation alongside Art. III due process and Miranda triggers.",
                    "Trace Legislative, Executive, Judicial, and Independent Commission checks and impeachment rules.",
                    "Apply RA 7160 (Local Government Code of 1991) devolution, Katarungang Pambarangay, and fiscal autonomy."
                ),
                sections = listOf(
                    RichLessonSection(
                        type = RichSectionType.DEFINE,
                        heading = "State Architecture, Inherent Powers & Article III Bill of Rights",
                        paragraphs = listOf(
                            "Ratified on February 2, 1987 by a Commission led by Cecilia Munoz-Palma, the 1987 Constitution prevents another authoritarian concentration of power. Sovereignty rests on three Inherent State Powers (need no constitutional grant, only constitutional limits): Police Power (most pervasive—regulating behavior for health, morals, safety, e.g., seatbelt/smoking bans without compensation), Eminent Domain (expropriating private land for public roads/hospitals upon paying Just Compensation), and Taxation (uniform, equitable public revenue).",
                            "Article III protects individuals against STATE (not purely private!) abuse: Due Process (Substantive = fair law; Procedural = notice & hearing), Search Warrants (Sec. 2—issued ONLY by a judge upon probable cause personally determined!), Custodial Miranda Rights (Sec. 12—right to remain silent and to competent, independent counsel once questioning focuses on a specific suspect in custody), and Ban on Ex Post Facto Laws & Bills of Attainder."
                        ),
                        example = "Notice: Only a JUDGE can issue a search or arrest warrant (Sec. 2), except valid warrantless arrests (in flagrante delicto, hot pursuit, escaped prisoner)."
                    ),
                    RichLessonSection(
                        type = RichSectionType.EXPLAIN,
                        heading = "Three Branches, Checks & Balances, and Independent Commissions",
                        paragraphs = listOf(
                            "Legislative (Art. VI): Bicameral Congress—24 Senators (max 2 consecutive 6-year terms) and District/Party-List Representatives (max 3 consecutive 3-year terms; Party-List = 20% of House). Bills require 3 separate-day readings (unless President certifies urgency). Presidential veto can be overridden by 2/3 vote of each House separately.",
                            "Executive (Art. VII): President (single 6-year term; NO reelection unless Vice President succeeded for <= 4 years); martial law limited to 60 days—Congress can revoke by majority vote jointly AND Supreme Court can review factual sufficiency! Judicial (Art. VIII): 15-member Supreme Court wielding Judicial Review over 'grave abuse of discretion amounting to lack or excess of jurisdiction.' Constitutional Commissions (Art. IX): CSC, COMELEC, COA."
                        ),
                        example = "Remember Impeachment officials (Art. XI): President, VP, SC Justices, Constitutional Commissioners, and Ombudsman (NOT Senators, Representatives, or Cabinet Secretaries!)."
                    ),
                    RichLessonSection(
                        type = RichSectionType.DISCUSS,
                        heading = "Decentralization: RA 7160 (Local Government Code) & Social Justice",
                        paragraphs = listOf(
                            "Authored by Aquilino Pimentel Jr. in 1991, RA 7160 devolved basic health, agricultural extension, and local public works to Provinces, Cities, Municipalities, and Barangays, strengthened fiscal autonomy via National Tax Allotment (Mandanas-Garcia ruling expanded base to all national taxes!), and empowered Lupon Tagapamayapa (Katarungang Pambarangay) conciliation before court filing."
                        ),
                        example = "Under RA 7160, local legislative ordinances are enacted by Sangguniang Bayan/Panlungsod/Panlalawigan and reviewed by higher Sanggunian or DILG/Courts."
                    ),
                    RichLessonSection(
                        type = RichSectionType.SYNTHESIZE,
                        heading = "Constitutional & Special Laws Decision Matrix",
                        paragraphs = listOf(
                            "Quick checks: Judge issues warrant (Art. III Sec. 2); President 1×6yr term; Martial law max 60 days w/o Congress extension; House impeaches (1/3) -> Senate convicts (2/3); Writ of Kalikasan = cross-province/city environmental damage; Writ of Amparo = life/liberty/security."
                        ),
                        example = "Never forget: Party-List seats comprise 20% of the total House of Representatives membership (Banat v. COMELEC)."
                    )
                ),
                commonlyConfused = listOf(
                    CommonlyConfusedEntry(
                        topicId = "top_ph_consti",
                        confusion = "Police Power vs. Eminent Domain vs. Taxation",
                        whyRightAnswerIsRight = "Police Power restricts or destroys harmful property/conduct for public safety WITHOUT financial compensation; Eminent Domain takes useful private property for public projects WITH Just Compensation; Taxation raises money for general public expenses.",
                        tryIt = CommonlyConfusedTryIt(
                            stem = "To widen a national highway, the DPWH acquires two meters of a homeowner's front yard and pays fair market value after negotiation. Which inherent power was exercised?",
                            choices = listOf("Police Power", "Power of Eminent Domain", "Power of Taxation", "Executive Veto Power"),
                            answerIndex = 1,
                            rationales = listOf(
                                "Police Power regulates property for welfare without paying compensation for taken title.",
                                "Correct: taking private land for public highway use coupled with Just Compensation is Eminent Domain (Art. III Sec. 9).",
                                "Taxation collects money rather than taking real estate title.",
                                "Veto power checks legislation."
                            )
                        )
                    )
                ),
                unitKeyFacts = UnitKeyFactsTable(
                    title = "1987 Constitution Quick Specs",
                    headers = listOf("Provision / Writ", "Threshold / Term", "Key Rule"),
                    rows = listOf(
                        listOf("President / Senators", "1×6 yr / 2×6 yr max", "Martial law capped at 60 days w/o Congress"),
                        listOf("Impeachment", "House 1/3 -> Senate 2/3", "Pres, VP, SC, ConComs, Ombudsman"),
                        listOf("Constitutional Writs", "Amparo / Data / Kalikasan", "Security / Data privacy / Cross-LGU ecology"),
                        listOf("RA 7160 (LGC 1991)", "Devolution & NTA", "Katarungang Pambarangay + local autonomy")
                    )
                ),
                mnemonic = "Impeach = 1/3 House charges, 2/3 Senate tries • 3 Inherent Powers = PET (Police, Eminent, Tax).",
                sources = listOf(
                    LessonSourceClaim("Full constitutional provisions on Bill of Rights, branches, and commissions.", "1987 Constitution of the Republic of the Philippines (Arts. II–XI)."),
                    LessonSourceClaim("Devolution, Katarungang Pambarangay, and LGU governance.", "Republic Act No. 7160 (Local Government Code of 1991).")
                )
            )
        ),

        DeepTopicSupplement(
            topicId = "top_phi_ideologies",
            estimatedMinutes = 16,
            extraTerms = listOf(
                KeyTerm("Three Generations of Human Rights", "1st Gen = Blue/Civil-Political (ICCPR); 2nd Gen = Red/Economic-Social-Cultural (ICESCR); 3rd Gen = Green/Collective Solidarity & Clean Environment."),
                KeyTerm("Classical vs. Modern Liberalism", "Classical protects negative liberty (minimal laissez-faire state); Modern supports social safety nets to realize positive opportunity."),
                KeyTerm("Social Democracy vs. Communism", "Social Democracy blends multiparty democracy + market economy + welfare state; Communism seeks stateless collective ownership.")
            ),
            richContent = RichLessonContent(
                topicId = "top_phi_ideologies",
                part = "Specialization F",
                learningOutcome = "Differentiate political ideologies by their stance on liberty, state intervention, tradition, and rights, and apply UDHR's three generations of human rights.",
                hook = "Why do both Libertarians and Social Democrats call themselves 'Liberals' yet clash fiercely on minimum wage and public healthcare? Distinguishing Negative Liberty from Positive Liberty unlocks modern politics.",
                objectives = listOf(
                    "Compare Conservatism, Classical/Modern Liberalism, Socialism, Social Democracy, and Fascism systematically.",
                    "Classify civil, socio-economic, and environmental solidarity claims across Karel Vasak's Three Generations of Rights.",
                    "Connect the 1948 UDHR (ICCPR + ICESCR) to the 1987 Philippine Bill of Rights and Social Justice Article XIII."
                ),
                sections = listOf(
                    RichLessonSection(
                        type = RichSectionType.DEFINE,
                        heading = "Ideological Spectrum: Liberty, Tradition, Equality & State Power",
                        paragraphs = listOf(
                            "Political ideologies differ on how they balance Liberty, Equality, and Order: Classical Liberalism champions individual civil freedoms, rule of law, and free-market laissez-faire ('freedom FROM interference' = Negative Liberty); Modern Liberalism/Social Democracy adds public education, healthcare, and labor protections ('freedom TO flourish' = Positive Liberty).",
                            "Conservatism (Edmund Burke) distrusts radical utopian breaks, guarding inherited moral institutions, family stability, and gradual reform. Socialism prioritizes collective public ownership or egalitarian redistribution. Fascism sits completely outside democratic pluralism: ultranationalist, militaristic, authoritarian leader cult suppressing dissent and individual rights."
                        ),
                        example = "Note Anarchism rejects coercive state hierarchy altogether, whereas Totalitarianism expands state control over private conscience, media, and associations."
                    ),
                    RichLessonSection(
                        type = RichSectionType.EXPLAIN,
                        heading = "International Human Rights & Three Generations (UDHR 1948)",
                        paragraphs = listOf(
                            "Adopted on December 10, 1948 under Eleanor Roosevelt's chairmanship (with Carlos P. Romulo actively shaping phrasing), the Universal Declaration of Human Rights together with the 1966 ICCPR and ICESCR forms the International Bill of Human Rights.",
                            "Karel Vasak classified rights across three generations: 1st Generation (Civil & Political — free speech, fair trial, vote, life); 2nd Generation (Economic, Social & Cultural — living wage, education, healthcare, housing); 3rd Generation (Collective/Solidarity — right to peace, self-determination, clean sustainable environment)."
                        ),
                        example = "The 1987 Philippine Constitution mirrors all three: Art. III Bill of Rights (1st Gen), Art. XIII Social Justice & Art. XIV Education (2nd Gen), and Art. II Sec. 16 Balanced & Healthful Ecology (3rd Gen — enforced in Oposa v. Factoran!)."
                    ),
                    RichLessonSection(
                        type = RichSectionType.DISCUSS,
                        heading = "Civic vs. Ethnic Nationalism",
                        paragraphs = listOf(
                            "Civic nationalism binds diverse citizens around shared constitutional principles and equal rights regardless of ethnicity, whereas ethnic/exclusionary nationalism restricts belonging by blood, religion, or ancestral origin."
                        ),
                        example = "Jose Rizal and Apolinario Mabini championed constitutional civic nationalism anchored on human dignity rather than racial exclusion."
                    ),
                    RichLessonSection(
                        type = RichSectionType.SYNTHESIZE,
                        heading = "Ideologies & Rights Quick Reference",
                        paragraphs = listOf(
                            "Lock down core pairs: Dec 10, 1948 = UDHR; 1st Gen = Speech/Vote/Trial; 2nd Gen = Health/Work/School; 3rd Gen = Environment/Peace; Burke = Conservatism; Mussolini/Hitler = Fascism."
                        ),
                        example = "In Oposa v. Factoran (1993), Philippine Supreme Court recognized 'intergenerational responsibility' for the 3rd-generation right to a balanced ecology."
                    )
                ),
                commonlyConfused = listOf(
                    CommonlyConfusedEntry(
                        topicId = "top_phi_ideologies",
                        confusion = "1st-Generation Civil/Political Rights vs. 2nd-Generation Socio-Economic Rights",
                        whyRightAnswerIsRight = "1st-Generation rights guard individual freedom from state abuse (free press, habeas corpus, voting); 2nd-Generation rights oblige state action to secure basic human welfare (public education, fair wages, healthcare).",
                        tryIt = CommonlyConfusedTryIt(
                            stem = "Article XIV of the 1987 Constitution mandates accessible quality public education at all levels. In human rights classification, this represents a:",
                            choices = listOf(
                                "First-generation civil liberty",
                                "Second-generation economic, social, and cultural right",
                                "Third-generation maritime treaty",
                                "Fascist corporate mandate"
                            ),
                            answerIndex = 1,
                            rationales = listOf(
                                "1st-Gen rights focus on speech, trial, and voting liberties.",
                                "Correct: education, health, and livelihood belong to 2nd-Generation socio-economic/cultural rights under ICESCR.",
                                "Maritime rules belong to UNCLOS, not education rights.",
                                "Fascism subordinates rights to totalitarian state control."
                            )
                        )
                    )
                ),
                unitKeyFacts = UnitKeyFactsTable(
                    title = "Ideologies & Human Rights Matrix",
                    headers = listOf("Concept / Generation", "Core Priority", "Representative Anchor"),
                    rows = listOf(
                        listOf("Liberalism", "Individual rights & rule of law", "Locke, Mill, constitutional liberty"),
                        listOf("Conservatism", "Tradition & gradual reform", "Edmund Burke"),
                        listOf("1st Gen Rights (ICCPR)", "Civil & political freedom", "Speech, fair trial, suffrage"),
                        listOf("2nd & 3rd Gen Rights", "Welfare / Solidarity & ecology", "Education & health / Oposa ecology")
                    )
                ),
                mnemonic = "Rights 1-2-3: 1 = Liberty (Vote/Speak); 2 = Livelihood/Learn; 3 = Shared World (Peace/Ecology).",
                sources = listOf(
                    LessonSourceClaim("30 articles establishing universal human dignity and freedoms.", "UN General Assembly (1948). Universal Declaration of Human Rights."),
                    LessonSourceClaim("Intergenerational standing for a balanced and healthful ecology.", "Oposa v. Factoran, G.R. No. 101083 (1993).")
                )
            )
        ),

        DeepTopicSupplement(
            topicId = "top_fnd_nature",
            estimatedMinutes = 18,
            extraTerms = listOf(
                KeyTerm("Barth's Three Traditions", "Citizenship Transmission (shared values), Social Science (disciplinary inquiry), Reflective Inquiry (analyzing civic value conflicts)."),
                KeyTerm("NCSS C3 Inquiry Arc", "D1 Developing Questions -> D2 Applying Disciplinary Concepts (Civics, Econ, Geo, History) -> D3 Evaluating Evidence -> D4 Communicating & Taking Civic Action."),
                KeyTerm("MATATAG AP Core Goal", "Makahubog ng mamamayang mapanuri, mapagmuni, responsable, produktibo, makakalikasan, makatao, at makabansa.")
            ),
            richContent = RichLessonContent(
                topicId = "top_fnd_nature",
                part = "Specialization G",
                learningOutcome = "Align Araling Panlipunan lesson goals across Barr-Barth-Shermis traditions, the NCSS C3 Inquiry Arc, and the 7 DepEd MATATAG core themes.",
                hook = "If an Araling Panlipunan class memorizes all 18 Philippine administrative regions and capital cities perfectly, why can graduates still fail Social Studies' central purpose? Because facts without civic reasoning miss Civic Competence.",
                objectives = listOf(
                    "Contrast Citizenship Transmission, Social Science Discipline, and Reflective Inquiry traditions.",
                    "Apply the 4 Dimensions of the NCSS C3 Framework to transform passive content into civic inquiry.",
                    "Connect DepEd's 7 Araling Panlipunan Themes and spiral progression across Grades 1–10."
                ),
                sections = listOf(
                    RichLessonSection(
                        type = RichSectionType.DEFINE,
                        heading = "Ultimate Purpose & Three Competing Traditions of Social Studies",
                        paragraphs = listOf(
                            "Whereas individual social sciences (Economics, History, Anthropology) focus on scholarly research within separate silos, Social Studies integrates them alongside Humanities for one overarching aim: Civic Competence—equipping young citizens to make informed, ethical decisions for the public good.",
                            "Barr, Barth, and Shermis mapped three enduring curriculum traditions: (1) Citizenship Transmission (passing down core national heritage, constitutional loyalty, and values); (2) Social Science Tradition (training learners to use historians' primary sourcing, economists' cost-benefit models, and geographers' spatial maps); and (3) Reflective Inquiry (Dewey & Engle—confronting unresolved social dilemmas using evidence and moral reasoning)."
                        ),
                        example = "Notice: the best AP lessons weave ALL three—honoring civic heritage (Transmission), verifying archival evidence (Social Science), and debating modern policy trade-offs (Reflective Inquiry)."
                    ),
                    RichLessonSection(
                        type = RichSectionType.EXPLAIN,
                        heading = "The NCSS C3 Inquiry Arc & DepEd 7 Core Themes",
                        paragraphs = listOf(
                            "The C3 (College, Career, and Civic Life) Framework structures every unit around four Inquiry Arc dimensions: Dimension 1 (Compelling & Supporting Questions), Dimension 2 (Disciplinary Lenses: Civics, Economics, Geography, History), Dimension 3 (Gathering & Evaluating Sources), and Dimension 4 (Communicating Conclusions & Taking Informed Civic Action).",
                            "DepEd Philippines organizes Araling Panlipunan around seven recurring themes: (1) Tao, Lipunan at Kapaligiran; (2) Panahon, Pagpapatuloy at Pagbabago; (3) Kultura, Pagkakakilanlan at Pagkabansa; (4) Karapatan, Pananagutan at Pagkamamamayan; (5) Kapangyarihan, Awtoridad at Pamamahala; (6) Produksyon, Distribusyon at Pagkonsumo; (7) Ugnayang Panrehiyon at Pandaigdig."
                        ),
                        example = "In Grade 7–10 progression: Gr 7 = Philippines in Southeast Asia (MATATAG shift!); Gr 8 = World History; Gr 9 = Economics; Gr 10 = Contemporary Issues."
                    ),
                    RichLessonSection(
                        type = RichSectionType.DISCUSS,
                        heading = "Spiral Progression & Interdisciplinary Integration",
                        paragraphs = listOf(
                            "Bruner's Spiral Progression revisits themes like 'Karapatan at Pamamahala' from family rules (Grade 1) -> barangay LGU (Grade 3) -> 1987 Constitution (Grade 6/10) with rising analytical depth—avoiding both shallow repetition and disconnected trivia."
                        ),
                        example = "Analyzing Barangay flood budgeting integrates Theme 1 (Environment), Theme 5 (Governance), and Theme 6 (Resource Allocation) seamlessly."
                    ),
                    RichLessonSection(
                        type = RichSectionType.SYNTHESIZE,
                        heading = "AP Curriculum Decision Rules",
                        paragraphs = listOf(
                            "Ultimate goal = Civic Competence / Pagkamamamayan; Controversial value resolution = Reflective Inquiry; Thinking like a historian/economist = Social Science approach; Taking public action after source evaluation = C3 Dimension 4."
                        ),
                        example = "Under MATATAG AP Grade 7, Philippines is studied interactively WITHIN Southeast Asia rather than isolated from ASEAN neighbors."
                    )
                ),
                commonlyConfused = listOf(
                    CommonlyConfusedEntry(
                        topicId = "top_fnd_nature",
                        confusion = "Social Science Tradition vs. Reflective Inquiry Tradition",
                        whyRightAnswerIsRight = "Social Science Tradition emphasizes mastering the specific methods and conceptual structures of history, economics, or geography; Reflective Inquiry engages learners directly in evaluating controversial public value conflicts and deciding civic action.",
                        tryIt = CommonlyConfusedTryIt(
                            stem = "Grade 10 students gather conflicting fiscal data, evaluate stakeholder testimonies, and deliberate whether their municipality should prioritize flood seawalls or public clinic expansion. Which Social Studies tradition dominates?",
                            choices = listOf(
                                "Citizenship Transmission",
                                "Reflective Inquiry",
                                "Rote Chronological Recall",
                                "Pure Ethnographic Immersion"
                            ),
                            answerIndex = 1,
                            rationales = listOf(
                                "Transmission focuses on instilling pre-defined civic consensus values rather than deliberating live public trade-offs.",
                                "Correct: analyzing conflicting evidence to resolve a controversial public decision defines Reflective Inquiry.",
                                "No rote date memorization is involved.",
                                "They are evaluating fiscal and stakeholder evidence for policy choice."
                            )
                        )
                    )
                ),
                unitKeyFacts = UnitKeyFactsTable(
                    title = "Social Studies Curriculum Foundations",
                    headers = listOf("Framework", "Core Elements", "Civic Purpose"),
                    rows = listOf(
                        listOf("Barr-Barth-Shermis", "Transmission / SocSci / Reflective", "Aligns heritage, method, and dilemma inquiry"),
                        listOf("NCSS C3 Arc", "D1 Question -> D2 Tools -> D3 Proof -> D4 Action", "Turns passive recall into civic agency"),
                        listOf("DepEd 7 Themes", "Env, Time, Culture, Rights, Power, Econ, Global", "Spiral continuity across Grades 1–10"),
                        listOf("Ultimate Goal", "Civic Competence", "Mapanuri, makatao, makabansa citizenship")
                    )
                ),
                mnemonic = "C3 Arc: Question -> Disciplines -> Evidence -> Civic Action.",
                sources = listOf(
                    LessonSourceClaim("Seven core themes and citizen outcomes in Philippine Araling Panlipunan.", "DepEd MATATAG Araling Panlipunan Curriculum Guide (2023)."),
                    LessonSourceClaim("Four Dimensions of the C3 Inquiry Arc.", "NCSS (2013). C3 Framework for Social Studies State Standards.")
                )
            )
        ),

        DeepTopicSupplement(
            topicId = "top_fnd_pedagogy",
            estimatedMinutes = 18,
            extraTerms = listOf(
                KeyTerm("Document-Based Question (DBQ)", "Analyzing primary texts, maps, and political cartoons to defend an evidence-based historical claim."),
                KeyTerm("Concept Attainment (Bruner)", "Presenting positive 'Yes' examples and negative 'No' non-examples so learners induce a concept's critical attributes."),
                KeyTerm("Jurisprudential Inquiry", "Oliver & Shaver's Socratic model weighing competing constitutional rights in public policy controversies.")
            ),
            richContent = RichLessonContent(
                topicId = "top_fnd_pedagogy",
                part = "Specialization G",
                learningOutcome = "Select high-impact Social Studies teaching strategies (DBQ, Jurisprudential Inquiry, Concept Attainment, Simulations) and match rubrics to civic competencies.",
                hook = "Why do students forget 90% of historical definitions after Friday's quiz yet vividly recall constitutional rights two years after arguing a mock Supreme Court case? Authentic cognitive transfer comes from active disciplinary reasoning.",
                objectives = listOf(
                    "Design Concept Attainment, Jurisprudential Inquiry, DBQ sourcing, and Civic Simulation lessons.",
                    "Match Graphic Organizers (Fishbone, Chronological Timeline, Triple Venn, KWL) to exact thinking skills.",
                    "Select Analytic vs. Holistic rubrics, portfolios, and performance tasks for Social Studies assessment."
                ),
                sections = listOf(
                    RichLessonSection(
                        type = RichSectionType.DEFINE,
                        heading = "Disciplinary Models: Concept Attainment, DBQ & Jurisprudential Inquiry",
                        paragraphs = listOf(
                            "Social Studies pedagogy shifts students from memorizing textbook summaries to performing authentic inquiry. In Jerome Bruner's Concept Attainment, the teacher shows positive examples ('Republic') and negative counterexamples ('Absolute Monarchy') until learners identify the defining attributes themselves—preventing superficial confusion between democracy, republic, and monarchy.",
                            "In Historical Inquiry / DBQ (Wineburg's SCIM-C / Sourcing-Contextualization-Corroboration), students compare rival primary documents (e.g., Aguinaldo's Kawit manifesto vs. Mabini's cautions) to synthesize an argued thesis. In Oliver & Shaver's Jurisprudential Inquiry, learners debate live public controversies (e.g., curfew vs. youth liberty) through constitutional tests."
                        ),
                        example = "Giving students a 19th-century political cartoon plus two newspaper editorials to corroborate who caused the 1872 strike builds authentic historical literacy."
                    ),
                    RichLessonSection(
                        type = RichSectionType.EXPLAIN,
                        heading = "Matching Graphic Organizers & Simulations to Cognitive Goals",
                        paragraphs = listOf(
                            "Each graphic organizer targets a distinct analytical operation: Venn Diagram -> compare & contrast similarities/differences; Cause-Effect / Ishikawa Fishbone -> multi-factor historical causality; Chronological Timeline -> sequence & continuity/change; Concept Map -> hierarchical semantic links; K-W-L -> activating prior knowledge before inquiry.",
                            "Structured Academic Controversy (SAC) differs from adversarial debate: teams MUST argue BOTH sides of a civic dilemma first before dropping roles to craft a consensus compromise—maximizing empathy and evidence balance."
                        ),
                        example = "Using a Fishbone organizer for the 1896 Revolution separates economic (friar lands), political (no Cortes seats), and catalytic (1872 GOMBURZA) roots cleanly."
                    ),
                    RichLessonSection(
                        type = RichSectionType.DISCUSS,
                        heading = "Authentic Performance Tasks & Rubric Selection",
                        paragraphs = listOf(
                            "Because AP competencies target civic reasoning, Authentic Assessments (GRASPS: Goal, Role, Audience, Situation, Product, Standards) test real transfer—drafting a Barangay DRRM policy brief, curating an exhibit, or moderating a public hearing. Analytic rubrics score Evidence, Reasoning, Perspective, and Clarity separately for targeted coaching; Holistic rubrics speed high-volume sorting."
                        ),
                        example = "Analytic rubrics tell a student 'Your historical sourcing was strong (4/4), but your counterargument reasoning needs rebuttal evidence (2/4).'"
                    ),
                    RichLessonSection(
                        type = RichSectionType.SYNTHESIZE,
                        heading = "AP Strategy & Organizer Selection Guide",
                        paragraphs = listOf(
                            "Compare-contrast = Venn; Sequence/Periodization = Timeline; Multi-root causality = Fishbone; Legal/value debate = Jurisprudential Inquiry; Switching sides to build consensus = Structured Academic Controversy (SAC); Primary text argument = DBQ."
                        ),
                        example = "Never pick passive lecture when a scenario asks how to cultivate critical historical thinking or democratic empathy."
                    )
                ),
                commonlyConfused = listOf(
                    CommonlyConfusedEntry(
                        topicId = "top_fnd_pedagogy",
                        confusion = "Adversarial Debate vs. Structured Academic Controversy (SAC)",
                        whyRightAnswerIsRight = "In traditional debate, students stay locked onto one assigned side trying to 'win'; in Structured Academic Controversy (Johnson & Johnson), pairs argue Side A, THEN switch to argue Side B, and finally drop advocacy to forge an evidence-based consensus.",
                        tryIt = CommonlyConfusedTryIt(
                            stem = "An AP teacher wants learners to understand BOTH environmental protection AND fisherfolk livelihood before drafting a joint municipal ordinance, avoiding rigid 'winner-take-all' hostility. Which strategy fits best?",
                            choices = listOf(
                                "Dictated textbook outline",
                                "Structured Academic Controversy (SAC)",
                                "True-or-false flash drill",
                                "Individual silent worksheet"
                            ),
                            answerIndex = 1,
                            rationales = listOf(
                                "Outlining fails to build perspective-taking or negotiation.",
                                "Correct: SAC mandates switching sides and negotiating evidence-based synthesis.",
                                "Flash drills recall isolated facts rather than resolving policy trade-offs.",
                                "Solo worksheets miss dialogic consensus-building."
                            )
                        )
                    )
                ),
                unitKeyFacts = UnitKeyFactsTable(
                    title = "Social Studies Pedagogical Toolkit",
                    headers = listOf("Strategy / Tool", "Cognitive Operation", "Best Scenario"),
                    rows = listOf(
                        listOf("DBQ Sourcing", "Corroborate primary bias & proof", "Conflicting eyewitness historical accounts"),
                        listOf("Jurisprudential Inquiry", "Weigh constitutional rights", "Freedom of press vs. public order dilemma"),
                        listOf("Concept Attainment", "Yes/No examples -> attributes", "Distinguishing federal vs. unitary states"),
                        listOf("Analytic Rubric", "Criterion-by-criterion scoring", "Diagnostic coaching on essays & policy briefs")
                    )
                ),
                mnemonic = "Venn = Compare • Fishbone = Causes • SAC = Switch sides then Synthesize • DBQ = Documents Prove.",
                sources = listOf(
                    LessonSourceClaim("Jurisprudential inquiry model for teaching public issues.", "Oliver, D. & Shaver, J. Teaching Public Issues in the High School."),
                    LessonSourceClaim("Sourcing, contextualization, and corroboration in historical reading.", "Wineburg, S. Historical Thinking and Other Unnatural Acts.")
                )
            )
        ),

        DeepTopicSupplement(
            topicId = "top_fnd_research",
            estimatedMinutes = 18,
            extraTerms = listOf(
                KeyTerm("Quasi-Experimental vs. True Experimental", "True Experimental uses RANDOM assignment to control/treatment groups; Quasi-Experimental uses intact preexisting groups (e.g., two existing sections)."),
                KeyTerm("Phenomenology vs. Ethnography vs. Case Study", "Phenomenology = lived essence of an event; Ethnography = culture of a community via immersion; Case Study = bounded deep unit analysis."),
                KeyTerm("Grounded Theory (Glaser & Strauss)", "Inductively building a brand-new conceptual theory directly FROM systematically coded qualitative field data.")
            ),
            richContent = RichLessonContent(
                topicId = "top_fnd_research",
                part = "Specialization H",
                learningOutcome = "Select valid quantitative, qualitative, mixed-method, and historical research designs while guarding against sampling bias, ethics breaches, and source forgery.",
                hook = "Why did a historian expose the famous 'Code of Kalantiaw' without ever traveling back to 1433 CE? Because anachronistic vocabulary, missing pre-colonial provenance, and 20th-century ink exposed forgery under External and Internal Criticism.",
                objectives = listOf(
                    "Execute External Criticism (authenticity/provenance) and Internal Criticism (bias/credibility/corroboration) on historical records.",
                    "Distinguish True Experimental, Quasi-Experimental, Correlational, Phenomenology, Ethnography, Grounded Theory, and Case Study designs.",
                    "Select probability vs. non-probability sampling and safeguard research ethics (anonymity, consent, avoiding plagiarism)."
                ),
                sections = listOf(
                    RichLessonSection(
                        type = RichSectionType.DEFINE,
                        heading = "Historiographical Criticism: Authenticity Before Credibility",
                        paragraphs = listOf(
                            "Historical methodology follows a strict two-step sequence: FIRST run External Criticism (Lower Criticism) to test physical authenticity—paper chemistry, watermark age, paleography/script style, anachronistic words, chain of provenance—asking 'Is this document genuine or forged?' A forged document must be rejected immediately regardless of how dramatic its contents sound.",
                            "SECOND run Internal Criticism (Higher Criticism) on authentic documents to test credibility of claims—asking 'Did the author observe this firsthand or hear rumors? What political/religious motive skewed their reporting? Do independent contemporaneous witnesses corroborate it?'"
                        ),
                        example = "Even if a 19th-century Spanish governor's official diary is 100% physically authentic (passes External), its boast that rebel casualties totaled 5,000 against 2 soldiers fails Internal Criticism without independent corroboration."
                    ),
                    RichLessonSection(
                        type = RichSectionType.EXPLAIN,
                        heading = "Quantitative vs. Qualitative Designs & Sampling Logic",
                        paragraphs = listOf(
                            "Quantitative designs test numerical relationships: Correlational measures statistical association (r between -1 and +1—remember Correlation ≠ Causation!); True Experimental establishes causality using Random Assignment + Manipulation; Quasi-Experimental manipulates an intervention across intact pre-existing classes lacking random assignment.",
                            "Qualitative designs explore meaning: Ethnography immerses inside a cultural group (participant observation); Phenomenology uncovers the shared essence of a lived experience (e.g., survivor resilience after super-typhoons); Case Study investigates one bounded entity deeply; Grounded Theory constructs inductive theory bottom-up from coded interviews."
                        ),
                        example = "Testing 'Do higher study hours predict higher LET scores?' without intervening = Correlational; assigning intact Section A vs. Section B to different AP modules = Quasi-Experimental."
                    ),
                    RichLessonSection(
                        type = RichSectionType.DISCUSS,
                        heading = "Sampling Precision & Methodological Triangulation",
                        paragraphs = listOf(
                            "Probability sampling (Simple Random, Stratified—proportional subgroup representation, Cluster—random barangays/schools) supports statistical generalization; Non-probability sampling (Purposive—information-rich experts, Snowball—hard-to-reach populations) fits qualitative depth. Combining qualitative narratives with quantitative surveys via Mixed Methods (Creswell) offsets each method's blind spots."
                        ),
                        example = "Studying indigenous upland elders' oral conservation lore calls for Purposive + Snowball sampling rather than random telephone surveys."
                    ),
                    RichLessonSection(
                        type = RichSectionType.SYNTHESIZE,
                        heading = "Research Design Selection Matrix",
                        paragraphs = listOf(
                            "Identify design cues: Physical forgery/ink = External Criticism; Author bias/corroboration = Internal Criticism; Intact classes = Quasi-Experimental; Cultural immersion = Ethnography; Essence of lived trauma = Phenomenology; Build new theory from data = Grounded Theory."
                        ),
                        example = "Ethical triad: Informed Consent, Anonymity/Confidentiality, and Non-maleficence (protecting vulnerable participants)."
                    )
                ),
                commonlyConfused = listOf(
                    CommonlyConfusedEntry(
                        topicId = "top_fnd_research",
                        confusion = "Ethnography vs. Phenomenology vs. Case Study",
                        whyRightAnswerIsRight = "Ethnography investigates the shared customs, norms, and beliefs of an entire cultural group via immersive fieldwork; Phenomenology captures the deep lived meaning of a shared human experience across individuals; Case Study examines one specific bounded entity (a school, program, or leader) using multiple data sources.",
                        tryIt = CommonlyConfusedTryIt(
                            stem = "A social science researcher spends eight months living in an upland Cordilleran village, participating in harvest rituals and learning local kinship terms to describe the community's cultural world. Which design is this?",
                            choices = listOf("Quasi-experimental study", "Ethnography", "Correlational design", "True experimental trial"),
                            answerIndex = 1,
                            rationales = listOf(
                                "No experimental intervention or control group was imposed.",
                                "Correct: prolonged immersive participant observation of a culture's shared patterns defines Ethnography.",
                                "The researcher is not testing numerical variable correlation.",
                                "No random assignment or manipulation occurred."
                            )
                        )
                    )
                ),
                unitKeyFacts = UnitKeyFactsTable(
                    title = "Historical & Social Science Research Matrix",
                    headers = listOf("Design / Gate", "Core Focus", "Key Method / Rule"),
                    rows = listOf(
                        listOf("External Criticism", "Physical authenticity", "Ink, paper, script, provenance checks"),
                        listOf("Internal Criticism", "Content credibility", "Author bias, proximity, corroboration"),
                        listOf("Quasi-Experimental", "Causal test w/ intact groups", "Pre/post test without random assignment"),
                        listOf("Phenomenology / Ethnography", "Lived essence / Culture", "In-depth interviews / Participant observation")
                    )
                ),
                mnemonic = "EXternal = EXterior artifact; INternal = INside truth • Intact classes = Quasi; Culture = Ethnography.",
                sources = listOf(
                    LessonSourceClaim("Qualitative, quantitative, and mixed-methods research design typology.", "Creswell, J. W. Research Design: Qualitative, Quantitative, and Mixed Methods Approaches."),
                    LessonSourceClaim("Two-gate external and internal historical criticism.", "Gottschalk, L. Understanding History.")
                )
            )
        )
    )
}
