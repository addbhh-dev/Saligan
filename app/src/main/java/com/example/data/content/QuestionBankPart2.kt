package com.example.data.content

import com.example.domain.model.Question
import com.example.domain.model.QuestionDifficulty

object QuestionBankPart2 {
    val questions: List<Question> = listOf(
        // Domain 3: Asian & World History (19 questions)
        Question(
            id = "q037",
            domainId = "dom_world_history",
            topicId = "top_wh_ancient",
            stem = "Why is the Code of Hammurabi (c. 1750 BCE) regarded as a milestone in ancient legal history despite its unequal penalties across social classes?",
            choices = listOf(
                "It introduced universal democracy in Babylon",
                "It codified laws in public writing so rules were predictable rather than purely arbitrary",
                "It abolished slavery across the Fertile Crescent",
                "It established paper currency for river trade"
            ),
            correctIndex = 1,
            rationale = "Inscribed on a public basalt stele, Hammurabi's Code made legal standards visible and uniform across the Babylonian Empire, establishing state responsibility for justice.",
            difficulty = QuestionDifficulty.FOUNDATIONAL,
            referenceHint = "Mesopotamian Civilization"
        ),
        Question(
            id = "q038",
            domainId = "dom_world_history",
            topicId = "top_wh_ancient",
            stem = "Which archaeological evidence best proves that Harappa and Mohenjo-Daro of the Indus Valley Civilization possessed centralized municipal planning?",
            choices = listOf(
                "Chariot battle reliefs in stone temples",
                "Grid-patterned streets, standardized baked bricks, and covered drainage systems",
                "Mummified royal tombs inside stepped pyramids",
                "Hundreds of translated epic poems in Sanskrit"
            ),
            correctIndex = 1,
            rationale = "Indus cities featured remarkably uniform brick ratios, orthogonal streets, public granaries, and advanced household-to-street sanitation networks.",
            difficulty = QuestionDifficulty.FOUNDATIONAL,
            referenceHint = "Indus Valley Civilization"
        ),
        Question(
            id = "q039",
            domainId = "dom_world_history",
            topicId = "top_wh_ancient",
            stem = "Which Chinese dynasty introduced the political doctrine of the 'Mandate of Heaven' (Tianming) to justify overthrowing the Shang Dynasty?",
            choices = listOf(
                "Qin Dynasty",
                "Zhou Dynasty",
                "Han Dynasty",
                "Ming Dynasty"
            ),
            correctIndex = 1,
            rationale = "The Zhou rulers articulated the Mandate of Heaven, asserting that heaven grants rulership based on moral virtue and withdraws it from corrupt dynasties.",
            difficulty = QuestionDifficulty.FOUNDATIONAL,
            referenceHint = "Early Chinese History"
        ),
        Question(
            id = "q040",
            domainId = "dom_world_history",
            topicId = "top_wh_ancient",
            stem = "How did Athenian democracy during the Age of Pericles differ from modern Philippine republican democracy?",
            choices = listOf(
                "Athens practiced direct democracy where eligible male citizens voted directly on laws, rather than electing representatives",
                "Athens granted voting rights to women and enslaved residents",
                "Athens was ruled by an elected prime minister and cabinet",
                "Athens prohibited citizens from speaking in the Assembly"
            ),
            correctIndex = 0,
            rationale = "Athenian citizens assembled directly in the Ekklesia to debate and vote on legislation, though citizenship excluded women, metics (resident foreigners), and enslaved people.",
            difficulty = QuestionDifficulty.INTERMEDIATE,
            referenceHint = "Classical Greece"
        ),
        Question(
            id = "q041",
            domainId = "dom_world_history",
            topicId = "top_wh_ancient",
            stem = "What was the historic significance of the Twelve Tables (450 BCE) in the Roman Republic?",
            choices = listOf(
                "They divided the Roman Empire into Eastern and Western halves",
                "They served as Rome's first written law code, protecting plebeians from arbitrary interpretation by patricians",
                "They outlawed Christianity across Mediterranean provinces",
                "They established the Julian calendar"
            ),
            correctIndex = 1,
            rationale = "Plebeians demanded written laws posted in the Forum so patrician magistrates could no longer manipulate unwritten customs.",
            difficulty = QuestionDifficulty.INTERMEDIATE,
            referenceHint = "Roman Republic"
        ),
        Question(
            id = "q042",
            domainId = "dom_world_history",
            topicId = "top_wh_ancient",
            stem = "Which ancient Mediterranean sea-trading people created a 22-consonant phonetic alphabet that became the ancestor of Greek and Latin scripts?",
            choices = listOf(
                "Assyrians",
                "Phoenicians",
                "Hittites",
                "Persians"
            ),
            correctIndex = 1,
            rationale = "Phoenician maritime merchants streamlined writing into a practical phonetic alphabet easily adopted across the Mediterranean world.",
            difficulty = QuestionDifficulty.FOUNDATIONAL,
            referenceHint = "Ancient Near East"
        ),
        Question(
            id = "q043",
            domainId = "dom_world_history",
            topicId = "top_wh_modern",
            stem = "Which intellectual shift most defined Renaissance Humanism in 14th- to 16th-century Europe?",
            choices = listOf(
                "Exclusive focus on monastic isolation and rejection of classical texts",
                "Rediscovery of Greco-Roman literature coupled with emphasis on human dignity, reason, and civic life",
                "Abolition of all artistic patronage in Italian city-states",
                "Prohibition of vernacular languages in printing"
            ),
            correctIndex = 1,
            rationale = "Renaissance humanists (such as Petrarch and Erasmus) revived classical antiquity to celebrate human potential, critical inquiry, and worldly civic engagement.",
            difficulty = QuestionDifficulty.FOUNDATIONAL,
            referenceHint = "Burckhardt / European Renaissance"
        ),
        Question(
            id = "q044",
            domainId = "dom_world_history",
            topicId = "top_wh_modern",
            stem = "Which invention by Johannes Gutenberg around 1440 dramatically accelerated both the Renaissance and the Protestant Reformation?",
            choices = listOf(
                "The marine chronometer",
                "Movable-type printing press",
                "Bessemer steel converter",
                "Magnetic compass"
            ),
            correctIndex = 1,
            rationale = "Gutenberg's movable-type press made books, Bibles, and Martin Luther's pamphlets inexpensive and rapidly distributable across Europe.",
            difficulty = QuestionDifficulty.FOUNDATIONAL,
            referenceHint = "Early Modern Europe"
        ),
        Question(
            id = "q045",
            domainId = "dom_world_history",
            topicId = "top_wh_modern",
            stem = "Which Enlightenment philosopher argued in 'The Spirit of the Laws' (1748) that political liberty is preserved by dividing government into legislative, executive, and judicial powers?",
            choices = listOf(
                "Thomas Hobbes",
                "Baron de Montesquieu",
                "Niccolo Machiavelli",
                "Jean-Jacques Rousseau"
            ),
            correctIndex = 1,
            rationale = "Montesquieu formulated the tripartite separation of powers and checks and balances that directly shaped modern constitutional republics, including the Philippines.",
            difficulty = QuestionDifficulty.FOUNDATIONAL,
            referenceHint = "Enlightenment Political Thought"
        ),
        Question(
            id = "q046",
            domainId = "dom_world_history",
            topicId = "top_wh_modern",
            stem = "Why did the Industrial Revolution originate in 18th-century Great Britain before spreading to continental Europe?",
            choices = listOf(
                "Britain possessed abundant accessible coal and iron, capital from trade, agricultural surplus, and navigable waterways",
                "Britain banned all steam engines in favor of hand looms",
                "Britain had the largest landlocked territory in Europe",
                "Britain prohibited private patent rights"
            ),
            correctIndex = 0,
            rationale = "Britain combined the Agricultural Revolution (enclosure & higher yields), coal/iron deposits, banking capital, colonial markets, and political stability.",
            difficulty = QuestionDifficulty.INTERMEDIATE,
            referenceHint = "Industrial Revolution"
        ),
        Question(
            id = "q047",
            domainId = "dom_world_history",
            topicId = "top_wh_modern",
            stem = "Which 1919 peace treaty imposed heavy reparations, territorial losses, and the 'War Guilt Clause' on Germany after World War I?",
            choices = listOf(
                "Treaty of Westphalia",
                "Treaty of Versailles",
                "Treaty of Tordesillas",
                "Treaty of Brest-Litovsk"
            ),
            correctIndex = 1,
            rationale = "Article 231 of the Treaty of Versailles assigned war guilt and massive reparations to Germany, fueling economic resentment later exploited by the Nazi regime.",
            difficulty = QuestionDifficulty.FOUNDATIONAL,
            referenceHint = "Interwar World History"
        ),
        Question(
            id = "q048",
            domainId = "dom_world_history",
            topicId = "top_wh_modern",
            stem = "What was the strategic purpose of the 1947 Marshall Plan (European Recovery Program) during the early Cold War?",
            choices = listOf(
                "To partition Germany into twelve independent monarchies",
                "To rebuild war-torn Western European economies and deter the spread of communism",
                "To establish the Warsaw Pact military alliance",
                "To close the Suez Canal to European shipping"
            ),
            correctIndex = 1,
            rationale = "US Secretary of State George Marshall proposed billions in economic aid to stabilize Western Europe's democracies and counter Soviet ideological influence.",
            difficulty = QuestionDifficulty.INTERMEDIATE,
            referenceHint = "Cold War Diplomacy"
        ),
        Question(
            id = "q049",
            domainId = "dom_world_history",
            topicId = "top_wh_modern",
            stem = "What historical movement emerged from the 1955 Bandung Conference hosted by Indonesia for newly independent Asian and African states?",
            choices = listOf(
                "North Atlantic Treaty Organization (NATO)",
                "Non-Aligned Movement (NAM)",
                "European Economic Community",
                "Triple Entente"
            ),
            correctIndex = 1,
            rationale = "Leaders at Bandung (including Sukarno, Nehru, Nasser, and Carlos P. Romulo representing the Philippines) advocated decolonization and solidarity outside Cold War superpower blocs, laying the groundwork for NAM (1961).",
            difficulty = QuestionDifficulty.BOARD_CHALLENGE,
            referenceHint = "20th-Century Decolonization"
        ),
        Question(
            id = "q050",
            domainId = "dom_world_history",
            topicId = "top_wh_asia",
            stem = "Following the brutal Kalinga War, which Mauryan Emperor converted to Buddhism and promoted non-violence and moral welfare through stone edicts across India?",
            choices = listOf(
                "Chandragupta Maurya",
                "Ashoka the Great",
                "Akbar the Great",
                "Babur"
            ),
            correctIndex = 1,
            rationale = "Ashoka renounced expansionist conquest after Kalinga, inscribed his Pillars and Rock Edicts with dharma principles, and sent Buddhist missions across Asia.",
            difficulty = QuestionDifficulty.FOUNDATIONAL,
            referenceHint = "Ancient South Asia"
        ),
        Question(
            id = "q051",
            domainId = "dom_world_history",
            topicId = "top_wh_asia",
            stem = "Why is India's Gupta Empire (c. 320–550 CE) celebrated as a Classical Golden Age?",
            choices = listOf(
                "For constructing the Taj Mahal",
                "For breakthroughs in mathematics (concept of zero, decimal system), astronomy, medicine, and Sanskrit literature",
                "For unifying China and building the Great Wall",
                "For signing the Treaty of Kanagawa"
            ),
            correctIndex = 1,
            rationale = "Gupta scholars such as Aryabhata advanced trigonometry, pi approximations, zero as a placeholder, and medical surgery, while Kalidasa enriched Sanskrit drama.",
            difficulty = QuestionDifficulty.INTERMEDIATE,
            referenceHint = "South Asian Civilizations"
        ),
        Question(
            id = "q052",
            domainId = "dom_world_history",
            topicId = "top_wh_asia",
            stem = "How did Japan's Meiji Restoration (1868) respond to the threat of Western imperialism after Commodore Matthew Perry's arrival?",
            choices = listOf(
                "By enforcing stricter Tokugawa isolation (Sakoku)",
                "By abolishing feudal domains and rapidly modernizing industry, military, and education",
                "By ceding Hokkaido to Russia",
                "By banning Western science and technology"
            ),
            correctIndex = 1,
            rationale = "Under the slogan 'Enrich the country, strengthen the armed forces' (Fukoku Kyohei), Meiji reformers industrialized Japan and adopted constitutional governance.",
            difficulty = QuestionDifficulty.FOUNDATIONAL,
            referenceHint = "Modern East Asia"
        ),
        Question(
            id = "q053",
            domainId = "dom_world_history",
            topicId = "top_wh_asia",
            stem = "Which five countries signed the Bangkok Declaration on August 8, 1967 to establish ASEAN?",
            choices = listOf(
                "Philippines, Vietnam, Thailand, Brunei, Laos",
                "Philippines, Indonesia, Malaysia, Singapore, Thailand",
                "Philippines, Japan, South Korea, Indonesia, Malaysia",
                "Thailand, Cambodia, Myanmar, Vietnam, Singapore"
            ),
            correctIndex = 1,
            rationale = "ASEAN was founded in Bangkok in 1967 by Indonesia, Malaysia, the Philippines (represented by Foreign Secretary Narciso Ramos), Singapore, and Thailand.",
            difficulty = QuestionDifficulty.FOUNDATIONAL,
            referenceHint = "ASEAN Bangkok Declaration (1967)"
        ),
        Question(
            id = "q054",
            domainId = "dom_world_history",
            topicId = "top_wh_asia",
            stem = "Which ancient Southeast Asian maritime thalassocracy centered in Sumatra controlled the Strait of Malacca trade routes and patronized Mahayana Buddhism from the 7th to 11th centuries?",
            choices = listOf(
                "Srivijaya",
                "Ayutthaya",
                "Chola",
                "Joseon"
            ),
            correctIndex = 0,
            rationale = "Srivijaya's naval dominance over the Strait of Malacca made it a vital commercial and Buddhist learning hub linking India, China, and the Philippine archipelago.",
            difficulty = QuestionDifficulty.BOARD_CHALLENGE,
            referenceHint = "Classical Southeast Asia"
        ),
        Question(
            id = "q055",
            domainId = "dom_world_history",
            topicId = "top_wh_asia",
            stem = "Which principle of Mahatma Gandhi's leadership combined non-violent resistance with moral truth-force against British colonial rule?",
            choices = listOf(
                "Realpolitik",
                "Satyagraha and Ahimsa",
                "Bushido",
                "Legalism"
            ),
            correctIndex = 1,
            rationale = "Gandhi mobilized millions through Ahimsa (non-violence) and Satyagraha (soul-force/truth-force), notably in the 1930 Salt March.",
            difficulty = QuestionDifficulty.FOUNDATIONAL,
            referenceHint = "Indian Independence Movement"
        ),

        // Domain 4: Geography & DRRM (15 questions)
        Question(
            id = "q056",
            domainId = "dom_geography",
            topicId = "top_geo_themes",
            stem = "A student describes Manila's position as 'north of Cavite and bordering Manila Bay.' Which of the Five Themes of Geography does this represent?",
            choices = listOf(
                "Absolute Location",
                "Relative Location",
                "Movement",
                "Formal Region"
            ),
            correctIndex = 1,
            rationale = "Relative location describes a place in relation to surrounding landmarks or places, whereas absolute location uses exact latitude/longitude coordinates.",
            difficulty = QuestionDifficulty.FOUNDATIONAL,
            referenceHint = "Five Themes of Geography"
        ),
        Question(
            id = "q057",
            domainId = "dom_geography",
            topicId = "top_geo_themes",
            stem = "If it is 12:00 noon at the Prime Meridian (0° longitude), what is the approximate solar time in Manila (121° E longitude, rounded to 120° E)?",
            choices = listOf(
                "4:00 AM",
                "8:00 PM",
                "12:00 Midnight",
                "6:00 PM"
            ),
            correctIndex = 1,
            rationale = "Earth rotates 15° per hour (360° / 24h). 120° E ÷ 15° = +8 hours ahead of GMT/UTC: 12:00 noon + 8 hours = 8:00 PM.",
            difficulty = QuestionDifficulty.INTERMEDIATE,
            referenceHint = "Geographic Grid & Time Zones"
        ),
        Question(
            id = "q058",
            domainId = "dom_geography",
            topicId = "top_geo_themes",
            stem = "Why does Greenland appear nearly as large as Africa on a standard Mercator world map even though Africa is roughly 14 times bigger?",
            choices = listOf(
                "Because Greenland lies on the Equator",
                "Because the Mercator projection preserves angles/direction by stretching landmass area near the poles",
                "Because Africa is drawn using a polar azimuthal grid",
                "Because mapmakers intentionally double Europe's coastline"
            ),
            correctIndex = 1,
            rationale = "Mercator is a conformal cylindrical projection ideal for marine navigation (true compass bearings), but it severely inflates high-latitude areas.",
            difficulty = QuestionDifficulty.INTERMEDIATE,
            referenceHint = "Cartography & Map Projections"
        ),
        Question(
            id = "q059",
            domainId = "dom_geography",
            topicId = "top_geo_themes",
            stem = "Why does Baguio City experience significantly cooler temperatures than nearby coastal Pangasinan despite sharing roughly the same latitude?",
            choices = listOf(
                "Greater distance from the Tropic of Cancer",
                "Higher altitude (~1,500 meters above sea level), where air pressure and temperature drop",
                "Absence of monsoon winds in the Cordillera",
                "Proximity to the International Date Line"
            ),
            correctIndex = 1,
            rationale = "Temperature decreases with elevation by the environmental lapse rate (~6.5°C per 1,000 meters), making elevation a major climatic modifier in the tropics.",
            difficulty = QuestionDifficulty.FOUNDATIONAL,
            referenceHint = "Climatology Basics"
        ),
        Question(
            id = "q060",
            domainId = "dom_geography",
            topicId = "top_geo_themes",
            stem = "The Philippine Trench and the chain of active volcanoes along the archipelago were formed primarily by which type of tectonic plate boundary?",
            choices = listOf(
                "Divergent spreading boundary",
                "Convergent subduction boundary (Philippine Sea Plate subducting beneath the Eurasian/Sundaland Plate)",
                "Transform fault boundary with zero subduction",
                "Hotspot volcanism in an intraplate desert"
            ),
            correctIndex = 1,
            rationale = "Convergent subduction along the Pacific Ring of Fire creates deep oceanic trenches, volcanic arcs, and frequent earthquakes in the Philippines.",
            difficulty = QuestionDifficulty.INTERMEDIATE,
            referenceHint = "PHIVOLCS / Plate Tectonics"
        ),
        Question(
            id = "q061",
            domainId = "dom_geography",
            topicId = "top_geo_ph_drrm",
            stem = "Which island marks the northernmost territorial point of the Philippine archipelago?",
            choices = listOf(
                "Saluag Island, Tawi-Tawi",
                "Mavulis (Y'ami) Island, Batanes",
                "Siargao Island, Surigao del Norte",
                "Busuanga Island, Palawan"
            ),
            correctIndex = 1,
            rationale = "Mavulis (formerly Y'ami) Island in Batanes is the northernmost island of the Philippines, while Saluag Island in Tawi-Tawi is the southernmost.",
            difficulty = QuestionDifficulty.FOUNDATIONAL,
            referenceHint = "Philippine Physical Geography"
        ),
        Question(
            id = "q062",
            domainId = "dom_geography",
            topicId = "top_geo_ph_drrm",
            stem = "Which river is the longest river system in the Philippines, traversing Nueva Vizcaya, Isabela, and Cagayan?",
            choices = listOf(
                "Pasig River",
                "Rio Grande de Mindanao",
                "Cagayan River",
                "Agusan River"
            ),
            correctIndex = 2,
            rationale = "The Cagayan River (~505 km) is the longest river in the Philippines, followed by the Rio Grande de Mindanao and Agusan River.",
            difficulty = QuestionDifficulty.FOUNDATIONAL,
            referenceHint = "Philippine Geography"
        ),
        Question(
            id = "q063",
            domainId = "dom_geography",
            topicId = "top_geo_ph_drrm",
            stem = "Which monsoon wind system brings cool, relatively dry air from Siberia/China to the Philippines from November to February?",
            choices = listOf(
                "Habagat (Southwest Monsoon)",
                "Amihan (Northeast Monsoon)",
                "Trade Winds from the South Atlantic",
                "Harmattan"
            ),
            correctIndex = 1,
            rationale = "Amihan (Northeast Monsoon) dominates from November to February with cool, drier air (except along eastern coasts where orographic lift causes rain), while Habagat brings heavy southwest rains from June to October.",
            difficulty = QuestionDifficulty.FOUNDATIONAL,
            referenceHint = "PAGASA Climate Primers"
        ),
        Question(
            id = "q064",
            domainId = "dom_geography",
            topicId = "top_geo_ph_drrm",
            stem = "Under the Modified Coronas Climate Classification, Western Luzon (including Ilocos and Metro Manila) falls under Type I climate, characterized by:",
            choices = listOf(
                "Two pronounced seasons: dry from November to April and wet during the rest of the year",
                "No dry season with maximum rainfall from November to January",
                "Uniformly distributed rainfall throughout all twelve months",
                "Arid desert conditions year-round"
            ),
            correctIndex = 0,
            rationale = "Type I regions lie on the western side of mountain ranges (shielded from Amihan, exposed to Habagat), creating a distinct dry winter/spring and wet summer/autumn.",
            difficulty = QuestionDifficulty.INTERMEDIATE,
            referenceHint = "PAGASA Coronas Climate Classification"
        ),
        Question(
            id = "q065",
            domainId = "dom_geography",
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
            referenceHint = "NDRRMC / RA 10121"
        ),
        Question(
            id = "q066",
            domainId = "dom_geography",
            topicId = "top_geo_ph_drrm",
            stem = "In disaster risk analysis, why can a Category 4 typhoon cause catastrophic losses in an informal coastal settlement while causing minimal harm in an elevated, well-built community?",
            choices = listOf(
                "Because hazard intensity is identical to vulnerability",
                "Because Disaster Risk is a function of Hazard, Exposure, and Vulnerability/Capacity",
                "Because typhoons never cross mountainous provinces",
                "Because only earthquakes cause structural damage"
            ),
            correctIndex = 1,
            rationale = "Disaster Risk = (Hazard × Exposure × Vulnerability) ÷ Capacity. Weak housing, poverty, and hazard-zone settlement amplify vulnerability even for the same meteorological hazard.",
            difficulty = QuestionDifficulty.INTERMEDIATE,
            referenceHint = "UNDRR / RA 10121 Conceptual Framework"
        ),
        Question(
            id = "q067",
            domainId = "dom_geography",
            topicId = "top_geo_themes",
            stem = "When crossing the International Date Line (approx. 180° longitude) while traveling WESTWARD from Honolulu toward Manila, what happens to the calendar date?",
            choices = listOf(
                "You repeat the same calendar day (subtract one day)",
                "You skip ahead by one calendar day (add one day)",
                "Time stays identical without any date shift",
                "Clocks automatically move back 12 hours only"
            ),
            correctIndex = 1,
            rationale = "Traveling westward across the International Date Line advances the calendar by one day (e.g., Monday becomes Tuesday).",
            difficulty = QuestionDifficulty.BOARD_CHALLENGE,
            referenceHint = "Mathematical Geography"
        ),
        Question(
            id = "q068",
            domainId = "dom_geography",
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
            difficulty = QuestionDifficulty.FOUNDATIONAL,
            referenceHint = "World Physical Geography"
        ),
        Question(
            id = "q069",
            domainId = "dom_geography",
            topicId = "top_geo_ph_drrm",
            stem = "Which law/agency established the Philippine Exclusive Economic Zone (EEZ) extending 200 nautical miles from archipelagic baselines under UNCLOS?",
            choices = listOf(
                "1982 United Nations Convention on the Law of the Sea (UNCLOS) & PD 1599",
                "1898 Treaty of Paris alone",
                "Kyoto Protocol",
                "Bretton Woods Agreement"
            ),
            correctIndex = 0,
            rationale = "UNCLOS (1982) recognizes archipelagic states' baselines and 200-nautical-mile Exclusive Economic Zones, which the Philippines also affirmed domestically under PD 1599 and RA 9522.",
            difficulty = QuestionDifficulty.BOARD_CHALLENGE,
            referenceHint = "UNCLOS & Philippine Maritime Zones"
        ),
        Question(
            id = "q070",
            domainId = "dom_geography",
            topicId = "top_geo_themes",
            stem = "What causes the seasonal reversal of monsoon winds across South and Southeast Asia?",
            choices = listOf(
                "Differential heating and cooling between Asian landmasses and surrounding oceans",
                "Daily tidal pull of the Moon alone",
                "Melting of Arctic sea ice in July",
                "Submarine volcanic eruptions in the Indian Ocean"
            ),
            correctIndex = 0,
            rationale = "Land heats and cools faster than water, reversing seasonal high- and low-pressure systems between Eurasia and the Indian/Pacific Oceans.",
            difficulty = QuestionDifficulty.INTERMEDIATE,
            referenceHint = "Physical Geography & Monsoons"
        )
    )
}
