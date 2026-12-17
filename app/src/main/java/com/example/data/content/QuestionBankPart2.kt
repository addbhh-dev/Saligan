package com.example.data.content

import com.example.domain.model.CognitiveLevel
import com.example.domain.model.Question
import com.example.domain.model.QuestionDifficulty

object QuestionBankPart2 {
    val questions: List<Question> = listOf(
        // Domain 3: Asian & World History (19 questions)
        Question(
            id = "q037",
            domainId = "dom_ss_d",
            topicId = "top_wh_ancient",
            stem = "Why is the Code of Hammurabi (c. 1750 BCE) regarded as a milestone in ancient legal history despite its unequal penalties across social classes?",
            choices = listOf(
                "It abolished debt slavery across the Fertile Crescent",
                "It established standardized paper currency for river trade",
                "It introduced universal democratic suffrage in Babylon",
                "It codified written public laws to curb arbitrary rule"
            ),
            correctIndex = 3,
            rationale = "Inscribed on a public basalt stele, Hammurabi's Code made legal standards visible and uniform across the Babylonian Empire, establishing state responsibility for justice.",
            difficulty = QuestionDifficulty.INTERMEDIATE,
            referenceHint = "Mesopotamian Civilization",
            competencyCode = "SS-HS-01",
            cognitiveLevel = CognitiveLevel.ANALYZE,
            itemType = "Direct Question"
        ),
        Question(
            id = "q038",
            domainId = "dom_ss_d",
            topicId = "top_wh_ancient",
            stem = "Which archaeological evidence best proves that Harappa and Mohenjo-Daro of the Indus Valley Civilization possessed centralized municipal planning?",
            choices = listOf(
                "Mummified royal tombs inside stepped stone pyramids",
                "Hundreds of translated epic poems written in Sanskrit",
                "Grid streets, standard baked bricks, and drainage",
                "Chariot battle reliefs carved in stone temples"
            ),
            correctIndex = 2,
            rationale = "Indus cities featured remarkably uniform brick ratios, orthogonal streets, public granaries, and advanced household-to-street sanitation networks.",
            difficulty = QuestionDifficulty.BOARD_CHALLENGE,
            referenceHint = "Indus Valley Civilization",
            competencyCode = "SS-HS-02",
            cognitiveLevel = CognitiveLevel.EVALUATE,
            itemType = "Best Answer"
        ),
        Question(
            id = "q039",
            domainId = "dom_ss_d",
            topicId = "top_wh_ancient",
            stem = "Which Chinese dynasty introduced the political doctrine of the 'Mandate of Heaven' (Tianming) to justify overthrowing the Shang Dynasty?",
            choices = listOf(
                "Ming Dynasty",
                "Zhou Dynasty",
                "Han Dynasty",
                "Qin Dynasty"
            ),
            correctIndex = 1,
            rationale = "The Zhou rulers articulated the Mandate of Heaven, asserting that heaven grants rulership based on moral virtue and withdraws it from corrupt dynasties.",
            difficulty = QuestionDifficulty.BOARD_CHALLENGE,
            referenceHint = "Early Chinese History",
            competencyCode = "SS-HS-03",
            cognitiveLevel = CognitiveLevel.EVALUATE,
            itemType = "Direct Question"
        ),
        Question(
            id = "q040",
            domainId = "dom_ss_d",
            topicId = "top_wh_ancient",
            stem = "How did Athenian democracy during the Age of Pericles differ from modern Philippine republican democracy?",
            choices = listOf(
                "Athens extended full voting rights to women and enslaved residents",
                "Athens was governed by an elected prime minister and cabinet",
                "Athens barred ordinary citizens from speaking in the Assembly",
                "Eligible male citizens voted directly on laws in assembly"
            ),
            correctIndex = 3,
            rationale = "Athenian citizens assembled directly in the Ekklesia to debate and vote on legislation, though citizenship excluded women, metics (resident foreigners), and enslaved people.",
            difficulty = QuestionDifficulty.INTERMEDIATE,
            referenceHint = "Classical Greece",
            competencyCode = "SS-HS-04",
            cognitiveLevel = CognitiveLevel.APPLY,
            itemType = "Direct Question"
        ),
        Question(
            id = "q041",
            domainId = "dom_ss_d",
            topicId = "top_wh_ancient",
            stem = "What was the historic significance of the Twelve Tables (450 BCE) in the Roman Republic?",
            choices = listOf(
                "They formed Rome's first written law code protecting plebeians",
                "They outlawed early Christianity across Mediterranean provinces",
                "They established the solar Julian calendar across Roman towns",
                "They divided the Roman Empire into Eastern and Western halves"
            ),
            correctIndex = 0,
            rationale = "Plebeians demanded written laws posted in the Forum so patrician magistrates could no longer manipulate unwritten customs.",
            difficulty = QuestionDifficulty.INTERMEDIATE,
            referenceHint = "Roman Republic",
            competencyCode = "SS-HS-05",
            cognitiveLevel = CognitiveLevel.UNDERSTAND,
            itemType = "Direct Question"
        ),
        Question(
            id = "q042",
            domainId = "dom_ss_d",
            topicId = "top_wh_ancient",
            stem = "Which ancient Mediterranean sea-trading people created a 22-consonant phonetic alphabet that became the ancestor of Greek and Latin scripts?",
            choices = listOf(
                "Assyrians",
                "Persians",
                "Phoenicians",
                "Hittites"
            ),
            correctIndex = 2,
            rationale = "Phoenician maritime merchants streamlined writing into a practical phonetic alphabet easily adopted across the Mediterranean world.",
            difficulty = QuestionDifficulty.INTERMEDIATE,
            referenceHint = "Ancient Near East",
            competencyCode = "SS-HS-06",
            cognitiveLevel = CognitiveLevel.APPLY,
            itemType = "Direct Question"
        ),
        Question(
            id = "q043",
            domainId = "dom_ss_d",
            topicId = "top_wh_modern",
            stem = "Which intellectual shift most defined Renaissance Humanism in 14th- to 16th-century Europe?",
            choices = listOf(
                "Prohibition of regional vernacular languages in printed books",
                "Revival of Greco-Roman learning emphasizing reason and dignity",
                "Suppression of civic artistic patronage in Italian city-states",
                "Focus on monastic isolation and rejection of classical texts"
            ),
            correctIndex = 1,
            rationale = "Renaissance humanists (such as Petrarch and Erasmus) revived classical antiquity to celebrate human potential, critical inquiry, and worldly civic engagement.",
            difficulty = QuestionDifficulty.FOUNDATIONAL,
            referenceHint = "Burckhardt / European Renaissance",
            competencyCode = "SS-HS-07",
            cognitiveLevel = CognitiveLevel.UNDERSTAND,
            itemType = "Best Answer"
        ),
        Question(
            id = "q044",
            domainId = "dom_ss_d",
            topicId = "top_wh_modern",
            stem = "Which invention by Johannes Gutenberg around 1440 dramatically accelerated both the Renaissance and the Protestant Reformation?",
            choices = listOf(
                "Movable-type printing press",
                "The marine chronometer",
                "Magnetic compass",
                "Bessemer steel converter"
            ),
            correctIndex = 0,
            rationale = "Gutenberg's movable-type press made books, Bibles, and Martin Luther's pamphlets inexpensive and rapidly distributable across Europe.",
            difficulty = QuestionDifficulty.INTERMEDIATE,
            referenceHint = "Early Modern Europe",
            competencyCode = "SS-HS-08",
            cognitiveLevel = CognitiveLevel.APPLY,
            itemType = "Direct Question"
        ),
        Question(
            id = "q045",
            domainId = "dom_ss_d",
            topicId = "top_wh_modern",
            stem = "Which Enlightenment philosopher argued in 'The Spirit of the Laws' (1748) that political liberty is preserved by dividing government into legislative, executive, and judicial powers?",
            choices = listOf(
                "Baron de Montesquieu",
                "Thomas Hobbes",
                "Niccolo Machiavelli",
                "Jean-Jacques Rousseau"
            ),
            correctIndex = 0,
            rationale = "Montesquieu formulated the tripartite separation of powers and checks and balances that directly shaped modern constitutional republics, including the Philippines.",
            difficulty = QuestionDifficulty.INTERMEDIATE,
            referenceHint = "Enlightenment Political Thought",
            competencyCode = "SS-HS-09",
            cognitiveLevel = CognitiveLevel.APPLY,
            itemType = "Direct Question"
        ),
        Question(
            id = "q046",
            domainId = "dom_ss_d",
            topicId = "top_wh_modern",
            stem = "Why did the Industrial Revolution originate in 18th-century Great Britain before spreading to continental Europe?",
            choices = listOf(
                "Possession of the largest landlocked territory across Europe",
                "Accessible coal and iron, trade capital, and navigable rivers",
                "Strict prohibition of steam engines in favor of hand looms",
                "Complete abolition of private inventor patent protections"
            ),
            correctIndex = 1,
            rationale = "Britain combined the Agricultural Revolution (enclosure & higher yields), coal/iron deposits, banking capital, colonial markets, and political stability.",
            difficulty = QuestionDifficulty.BOARD_CHALLENGE,
            referenceHint = "Industrial Revolution",
            competencyCode = "SS-HS-10",
            cognitiveLevel = CognitiveLevel.ANALYZE,
            itemType = "Direct Question"
        ),
        Question(
            id = "q047",
            domainId = "dom_ss_d",
            topicId = "top_wh_modern",
            stem = "Which 1919 peace treaty imposed heavy reparations, territorial losses, and the 'War Guilt Clause' on Germany after World War I?",
            choices = listOf(
                "Treaty of Tordesillas",
                "Treaty of Brest-Litovsk",
                "Treaty of Westphalia",
                "Treaty of Versailles"
            ),
            correctIndex = 3,
            rationale = "Article 231 of the Treaty of Versailles assigned war guilt and massive reparations to Germany, fueling economic resentment later exploited by the Nazi regime.",
            difficulty = QuestionDifficulty.INTERMEDIATE,
            referenceHint = "Interwar World History",
            competencyCode = "SS-HS-11",
            cognitiveLevel = CognitiveLevel.APPLY,
            itemType = "Situational"
        ),
        Question(
            id = "q048",
            domainId = "dom_ss_d",
            topicId = "top_wh_modern",
            stem = "What was the strategic purpose of the 1947 Marshall Plan (European Recovery Program) during the early Cold War?",
            choices = listOf(
                "To close the Suez Canal to Western European shipping",
                "To partition Germany into twelve independent monarchies",
                "To rebuild Western European economies and curb communism",
                "To establish the Soviet-led Warsaw Pact military alliance"
            ),
            correctIndex = 2,
            rationale = "US Secretary of State George Marshall proposed billions in economic aid to stabilize Western Europe's democracies and counter Soviet ideological influence.",
            difficulty = QuestionDifficulty.INTERMEDIATE,
            referenceHint = "Cold War Diplomacy",
            competencyCode = "SS-HS-12",
            cognitiveLevel = CognitiveLevel.UNDERSTAND,
            itemType = "Direct Question"
        ),
        Question(
            id = "q049",
            domainId = "dom_ss_d",
            topicId = "top_wh_modern",
            stem = "What historical movement emerged from the 1955 Bandung Conference hosted by Indonesia for newly independent Asian and African states?",
            choices = listOf(
                "European Economic Community (EEC)",
                "Non-Aligned Nations Bloc (NAM)",
                "Triple Entente Alliance of 1907",
                "North Atlantic Treaty Organization (NATO)"
            ),
            correctIndex = 1,
            rationale = "Leaders at Bandung (including Sukarno, Nehru, Nasser, and Carlos P. Romulo representing the Philippines) advocated decolonization and solidarity outside Cold War superpower blocs, laying the groundwork for NAM (1961).",
            difficulty = QuestionDifficulty.BOARD_CHALLENGE,
            referenceHint = "20th-Century Decolonization",
            competencyCode = "SS-HS-13",
            cognitiveLevel = CognitiveLevel.APPLY,
            itemType = "Direct Question"
        ),
        Question(
            id = "q050",
            domainId = "dom_ss_d",
            topicId = "top_wh_asia",
            stem = "Following the brutal Kalinga War, which Mauryan Emperor converted to Buddhism and promoted non-violence and moral welfare through stone edicts across India?",
            choices = listOf(
                "Zahir ud-Din Babur",
                "Chandragupta Maurya",
                "Emperor Ashoka Maurya",
                "Emperor Akbar Mughal"
            ),
            correctIndex = 2,
            rationale = "Ashoka renounced expansionist conquest after Kalinga, inscribed his Pillars and Rock Edicts with dharma principles, and sent Buddhist missions across Asia.",
            difficulty = QuestionDifficulty.INTERMEDIATE,
            referenceHint = "Ancient South Asia",
            competencyCode = "SS-GEN-17",
            cognitiveLevel = CognitiveLevel.APPLY,
            itemType = "Direct Question"
        ),
        Question(
            id = "q051",
            domainId = "dom_ss_d",
            topicId = "top_wh_asia",
            stem = "Why is India's Gupta Empire (c. 320–550 CE) celebrated as a Classical Golden Age?",
            choices = listOf(
                "Breakthroughs in zero, decimals, medicine, and Sanskrit",
                "Signing the maritime trade Treaty of Kanagawa",
                "Unifying imperial China and extending the Great Wall",
                "Constructing the marble Taj Mahal mausoleum"
            ),
            correctIndex = 0,
            rationale = "Gupta scholars such as Aryabhata advanced trigonometry, pi approximations, zero as a placeholder, and medical surgery, while Kalidasa enriched Sanskrit drama.",
            difficulty = QuestionDifficulty.BOARD_CHALLENGE,
            referenceHint = "South Asian Civilizations",
            competencyCode = "SS-GEN-18",
            cognitiveLevel = CognitiveLevel.ANALYZE,
            itemType = "Direct Question"
        ),
        Question(
            id = "q052",
            domainId = "dom_ss_d",
            topicId = "top_wh_asia",
            stem = "How did Japan's Meiji Restoration (1868) respond to the threat of Western imperialism after Commodore Matthew Perry's arrival?",
            choices = listOf(
                "Ceding the northern island of Hokkaido to Imperial Russia",
                "Banning Western scientific texts and industrial machinery",
                "Enforcing stricter Tokugawa maritime isolation (Sakoku)",
                "Abolishing feudal domains and modernizing industry and schools"
            ),
            correctIndex = 3,
            rationale = "Under the slogan 'Enrich the country, strengthen the armed forces' (Fukoku Kyohei), Meiji reformers industrialized Japan and adopted constitutional governance.",
            difficulty = QuestionDifficulty.INTERMEDIATE,
            referenceHint = "Modern East Asia",
            competencyCode = "SS-GEN-19",
            cognitiveLevel = CognitiveLevel.APPLY,
            itemType = "Situational"
        ),
        Question(
            id = "q053",
            domainId = "dom_ss_d",
            topicId = "top_wh_asia",
            stem = "Which five countries signed the Bangkok Declaration on August 8, 1967 to establish ASEAN?",
            choices = listOf(
                "Philippines, Japan, South Korea, Indonesia, Malaysia",
                "Thailand, Cambodia, Myanmar, Vietnam, Singapore",
                "Philippines, Indonesia, Malaysia, Singapore, Thailand",
                "Philippines, Vietnam, Thailand, Brunei, Laos"
            ),
            correctIndex = 2,
            rationale = "ASEAN was founded in Bangkok in 1967 by Indonesia, Malaysia, the Philippines (represented by Foreign Secretary Narciso Ramos), Singapore, and Thailand.",
            difficulty = QuestionDifficulty.INTERMEDIATE,
            referenceHint = "ASEAN Bangkok Declaration (1967)",
            competencyCode = "SS-GEN-20",
            cognitiveLevel = CognitiveLevel.APPLY,
            itemType = "Direct Question"
        ),
        Question(
            id = "q054",
            domainId = "dom_ss_d",
            topicId = "top_wh_asia",
            stem = "Which ancient Southeast Asian maritime thalassocracy centered in Sumatra controlled the Strait of Malacca trade routes and patronized Mahayana Buddhism from the 7th to 11th centuries?",
            choices = listOf(
                "Joseon",
                "Ayutthaya",
                "Chola",
                "Srivijaya"
            ),
            correctIndex = 3,
            rationale = "Srivijaya's naval dominance over the Strait of Malacca made it a vital commercial and Buddhist learning hub linking India, China, and the Philippine archipelago.",
            difficulty = QuestionDifficulty.BOARD_CHALLENGE,
            referenceHint = "Classical Southeast Asia",
            competencyCode = "SS-GEN-21",
            cognitiveLevel = CognitiveLevel.APPLY,
            itemType = "Direct Question"
        ),
        Question(
            id = "q055",
            domainId = "dom_ss_d",
            topicId = "top_wh_asia",
            stem = "Which principle of Mahatma Gandhi's leadership combined non-violent resistance with moral truth-force against British colonial rule?",
            choices = listOf(
                "Diplomatic Realpolitik",
                "Satyagraha and Ahimsa",
                "Qin Dynasty Legalism",
                "Samurai Bushido Code"
            ),
            correctIndex = 1,
            rationale = "Gandhi mobilized millions through Ahimsa (non-violence) and Satyagraha (soul-force/truth-force), notably in the 1930 Salt March.",
            difficulty = QuestionDifficulty.INTERMEDIATE,
            referenceHint = "Indian Independence Movement",
            competencyCode = "SS-GEN-22",
            cognitiveLevel = CognitiveLevel.UNDERSTAND,
            itemType = "Direct Question"
        ),

        // Domain 4: Geography & DRRM (15 questions)
        Question(
            id = "q056",
            domainId = "dom_ss_b",
            topicId = "top_geo_themes",
            stem = "A student describes Manila's position as 'north of Cavite and bordering Manila Bay.' Which of the Five Themes of Geography does this represent?",
            choices = listOf(
                "Relative Location",
                "Spatial Movement",
                "Absolute Location",
                "Formal Region"
            ),
            correctIndex = 0,
            rationale = "Relative location describes a place in relation to surrounding landmarks or places, whereas absolute location uses exact latitude/longitude coordinates.",
            difficulty = QuestionDifficulty.INTERMEDIATE,
            referenceHint = "Five Themes of Geography",
            competencyCode = "SS-GEN-23",
            cognitiveLevel = CognitiveLevel.APPLY,
            itemType = "Situational"
        ),
        Question(
            id = "q057",
            domainId = "dom_ss_b",
            topicId = "top_geo_themes",
            stem = "If it is 12:00 noon at the Prime Meridian (0° longitude), what is the approximate solar time in Manila (121° E longitude, rounded to 120° E)?",
            choices = listOf(
                "6:00 PM",
                "12:00 Midnight",
                "4:00 AM",
                "8:00 PM"
            ),
            correctIndex = 3,
            rationale = "Earth rotates 15° per hour (360° / 24h). 120° E ÷ 15° = +8 hours ahead of GMT/UTC: 12:00 noon + 8 hours = 8:00 PM.",
            difficulty = QuestionDifficulty.INTERMEDIATE,
            referenceHint = "Geographic Grid & Time Zones",
            competencyCode = "SS-GEN-24",
            cognitiveLevel = CognitiveLevel.APPLY,
            itemType = "Direct Question"
        ),
        Question(
            id = "q058",
            domainId = "dom_ss_b",
            topicId = "top_geo_themes",
            stem = "Why does Greenland appear nearly as large as Africa on a standard Mercator world map even though Africa is roughly 14 times bigger?",
            choices = listOf(
                "Because mapmakers intentionally double Europe's coastline",
                "Because Greenland lies near the geographic Equator",
                "Because Africa is drawn using a polar azimuthal grid",
                "Because preserving angles stretches polar landmass areas"
            ),
            correctIndex = 3,
            rationale = "Mercator is a conformal cylindrical projection ideal for marine navigation (true compass bearings), but it severely inflates high-latitude areas.",
            difficulty = QuestionDifficulty.BOARD_CHALLENGE,
            referenceHint = "Cartography & Map Projections",
            competencyCode = "SS-GEN-25",
            cognitiveLevel = CognitiveLevel.ANALYZE,
            itemType = "Direct Question"
        ),
        Question(
            id = "q059",
            domainId = "dom_ss_b",
            topicId = "top_geo_themes",
            stem = "Why does Baguio City experience significantly cooler temperatures than nearby coastal Pangasinan despite sharing roughly the same latitude?",
            choices = listOf(
                "Higher elevation (~1,500 m) lowering air temperature",
                "Proximity to the Pacific International Date Line",
                "Greater distance from the northern Tropic of Cancer",
                "Absence of seasonal monsoon winds in the Cordillera"
            ),
            correctIndex = 0,
            rationale = "Temperature decreases with elevation by the environmental lapse rate (~6.5°C per 1,000 meters), making elevation a major climatic modifier in the tropics.",
            difficulty = QuestionDifficulty.INTERMEDIATE,
            referenceHint = "Climatology Basics",
            competencyCode = "SS-GEN-26",
            cognitiveLevel = CognitiveLevel.ANALYZE,
            itemType = "Direct Question"
        ),
        Question(
            id = "q060",
            domainId = "dom_ss_b",
            topicId = "top_geo_themes",
            stem = "The Philippine Trench and the chain of active volcanoes along the archipelago were formed primarily by which type of tectonic plate boundary?",
            choices = listOf(
                "Transform strike-slip fault zone",
                "Intraplate continental hotspot zone",
                "Divergent oceanic spreading zone",
                "Convergent oceanic subduction zone"
            ),
            correctIndex = 3,
            rationale = "Convergent subduction along the Pacific Ring of Fire creates deep oceanic trenches, volcanic arcs, and frequent earthquakes in the Philippines.",
            difficulty = QuestionDifficulty.INTERMEDIATE,
            referenceHint = "PHIVOLCS / Plate Tectonics",
            competencyCode = "SS-GEN-27",
            cognitiveLevel = CognitiveLevel.APPLY,
            itemType = "Best Answer"
        ),
        Question(
            id = "q061",
            domainId = "dom_ss_b",
            topicId = "top_geo_ph_drrm",
            stem = "Which island marks the northernmost territorial point of the Philippine archipelago?",
            choices = listOf(
                "Saluag Island, Tawi-Tawi",
                "Siargao Island, Surigao del Norte",
                "Mavulis (Y'ami) Island, Batanes",
                "Busuanga Island, Palawan"
            ),
            correctIndex = 2,
            rationale = "Mavulis (formerly Y'ami) Island in Batanes is the northernmost island of the Philippines, while Saluag Island in Tawi-Tawi is the southernmost.",
            difficulty = QuestionDifficulty.INTERMEDIATE,
            referenceHint = "Philippine Physical Geography",
            competencyCode = "SS-GG-01",
            cognitiveLevel = CognitiveLevel.APPLY,
            itemType = "Best Answer"
        ),
        Question(
            id = "q062",
            domainId = "dom_ss_b",
            topicId = "top_geo_ph_drrm",
            stem = "Which river is the longest river system in the Philippines, draining the fertile valleys of Region II in northern Luzon?",
            choices = listOf(
                "Pasig River Basin",
                "Rio Grande de Mindanao",
                "Rio Grande de Cagayan",
                "Agusan River Basin"
            ),
            correctIndex = 2,
            rationale = "The Cagayan River (~505 km) is the longest river in the Philippines, followed by the Rio Grande de Mindanao and Agusan River.",
            difficulty = QuestionDifficulty.INTERMEDIATE,
            referenceHint = "Philippine Geography",
            competencyCode = "SS-GG-02",
            cognitiveLevel = CognitiveLevel.APPLY,
            itemType = "Direct Question"
        ),
        Question(
            id = "q063",
            domainId = "dom_ss_b",
            topicId = "top_geo_ph_drrm",
            stem = "Which monsoon wind system brings cool, relatively dry air from Siberia/China to the Philippines from November to February?",
            choices = listOf(
                "Habagat (Southwest Monsoon)",
                "Harmattan (West African Wind)",
                "Trade Winds from the Atlantic",
                "Amihan (Northeast Monsoon)"
            ),
            correctIndex = 3,
            rationale = "Amihan (Northeast Monsoon) dominates from November to February with cool, drier air (except along eastern coasts where orographic lift causes rain), while Habagat brings heavy southwest rains from June to October.",
            difficulty = QuestionDifficulty.INTERMEDIATE,
            referenceHint = "PAGASA Climate Primers",
            competencyCode = "SS-GG-03",
            cognitiveLevel = CognitiveLevel.APPLY,
            itemType = "Direct Question"
        ),
        Question(
            id = "q064",
            domainId = "dom_ss_b",
            topicId = "top_geo_ph_drrm",
            stem = "Under the Modified Coronas Climate Classification, Western Luzon (including Ilocos and Metro Manila) falls under Type I climate, characterized by:",
            choices = listOf(
                "No dry season with peak rains from November to January",
                "Arid desert climate with scarce annual precipitation",
                "Two pronounced seasons: dry Nov–Apr and wet May–Oct",
                "Evenly distributed rainfall across the twelve-month cycle"
            ),
            correctIndex = 2,
            rationale = "Type I regions lie on the western side of mountain ranges (shielded from Amihan, exposed to Habagat), creating a distinct dry winter/spring and wet summer/autumn.",
            difficulty = QuestionDifficulty.INTERMEDIATE,
            referenceHint = "PAGASA Coronas Climate Classification",
            competencyCode = "SS-GG-04",
            cognitiveLevel = CognitiveLevel.APPLY,
            itemType = "Incomplete Statement"
        ),
        Question(
            id = "q065",
            domainId = "dom_ss_b",
            topicId = "top_geo_ph_drrm",
            stem = "Under RA 10121 (Philippine DRRM Act of 2010), which national agency leads the thematic pillar of 'Disaster Response'?",
            choices = listOf(
                "Department of Science and Technology (DOST)",
                "Department of Social Welfare and Development (DSWD)",
                "National Economic and Development Authority (NEDA)",
                "Department of Education (DepEd)"
            ),
            correctIndex = 1,
            rationale = "RA 10121 assigns: DOST (Prevention & Mitigation), DILG (Preparedness), DSWD (Response), and NEDA (Rehabilitation & Recovery).",
            difficulty = QuestionDifficulty.INTERMEDIATE,
            referenceHint = "NDRRMC / RA 10121",
            competencyCode = "SS-GG-05",
            cognitiveLevel = CognitiveLevel.APPLY,
            itemType = "Direct Question"
        ),
        Question(
            id = "q066",
            domainId = "dom_ss_b",
            topicId = "top_geo_ph_drrm",
            stem = "In disaster risk analysis, why can a Category 4 typhoon cause catastrophic losses in an informal coastal settlement while causing minimal harm in an elevated, well-built community?",
            choices = listOf(
                "Because seismic earthquakes cause structural damage most",
                "Because risk combines hazard, exposure, and vulnerability",
                "Because hazard intensity is identical to vulnerability",
                "Because tropical typhoons rarely cross mountain provinces"
            ),
            correctIndex = 1,
            rationale = "Disaster Risk = (Hazard × Exposure × Vulnerability) ÷ Capacity. Weak housing, poverty, and hazard-zone settlement amplify vulnerability even for the same meteorological hazard.",
            difficulty = QuestionDifficulty.BOARD_CHALLENGE,
            referenceHint = "UNDRR / RA 10121 Conceptual Framework",
            competencyCode = "SS-GG-06",
            cognitiveLevel = CognitiveLevel.ANALYZE,
            itemType = "Direct Question"
        ),
        Question(
            id = "q067",
            domainId = "dom_ss_b",
            topicId = "top_geo_themes",
            stem = "When crossing the International Date Line (approx. 180° longitude) while traveling WESTWARD from Honolulu toward Manila, what happens to the calendar date?",
            choices = listOf(
                "You advance forward by one calendar day (add one day)",
                "You repeat the same calendar day (subtract one day)",
                "Clocks automatically adjust backward by twelve hours",
                "Local time stays identical without any calendar shift"
            ),
            correctIndex = 0,
            rationale = "Traveling westward across the International Date Line advances the calendar by one day (e.g., Monday becomes Tuesday).",
            difficulty = QuestionDifficulty.BOARD_CHALLENGE,
            referenceHint = "Mathematical Geography",
            competencyCode = "SS-GEN-28",
            cognitiveLevel = CognitiveLevel.APPLY,
            itemType = "Direct Question"
        ),
        Question(
            id = "q068",
            domainId = "dom_ss_b",
            topicId = "top_geo_themes",
            stem = "Which desert is the largest hot desert in the world, stretching across North Africa from the Atlantic Ocean to the Red Sea?",
            choices = listOf(
                "Gobi Desert",
                "Atacama Desert",
                "Sahara Desert",
                "Kalahari Desert"
            ),
            correctIndex = 2,
            rationale = "The Sahara covers roughly 9.2 million sq km across North Africa, making it Earth's largest hot desert (Antarctica and the Arctic are larger cold deserts).",
            difficulty = QuestionDifficulty.INTERMEDIATE,
            referenceHint = "World Physical Geography",
            competencyCode = "SS-GEN-29",
            cognitiveLevel = CognitiveLevel.APPLY,
            itemType = "Direct Question"
        ),
        Question(
            id = "q069",
            domainId = "dom_ss_b",
            topicId = "top_geo_ph_drrm",
            stem = "Which law/agency established the Philippine Exclusive Economic Zone (EEZ) extending 200 nautical miles from archipelagic baselines under UNCLOS?",
            choices = listOf(
                "1898 Treaty of Paris territorial lines",
                "1982 Law of the Sea Treaty and PD 1599",
                "1944 Bretton Woods Monetary Agreement",
                "1997 Kyoto Climate Emissions Protocol"
            ),
            correctIndex = 1,
            rationale = "UNCLOS (1982) recognizes archipelagic states' baselines and 200-nautical-mile Exclusive Economic Zones, which the Philippines also affirmed domestically under PD 1599 and RA 9522.",
            difficulty = QuestionDifficulty.BOARD_CHALLENGE,
            referenceHint = "UNCLOS & Philippine Maritime Zones",
            competencyCode = "SS-GG-07",
            cognitiveLevel = CognitiveLevel.APPLY,
            itemType = "Direct Question"
        ),
        Question(
            id = "q070",
            domainId = "dom_ss_b",
            topicId = "top_geo_themes",
            stem = "What causes the seasonal reversal of monsoon winds across South and Southeast Asia?",
            choices = listOf(
                "Differential heating of Asian landmasses and nearby oceans",
                "Seasonal melting of Arctic sea ice during summer months",
                "Daily gravitational tidal pull of the Moon on coastlines",
                "Submarine volcanic eruptions across the Indian Ocean basin"
            ),
            correctIndex = 0,
            rationale = "Land heats and cools faster than water, reversing seasonal high- and low-pressure systems between Eurasia and the Indian/Pacific Oceans.",
            difficulty = QuestionDifficulty.BOARD_CHALLENGE,
            referenceHint = "Physical Geography & Monsoons",
            competencyCode = "SS-GEN-30",
            cognitiveLevel = CognitiveLevel.ANALYZE,
            itemType = "Direct Question"
        )
    )
}
