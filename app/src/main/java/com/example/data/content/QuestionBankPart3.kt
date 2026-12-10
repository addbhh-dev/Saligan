package com.example.data.content

import com.example.domain.model.Question
import com.example.domain.model.QuestionDifficulty

object QuestionBankPart3 {
    val questions: List<Question> = listOf(
        // Domain 5: Economics & Development (15 questions)
        Question(
            id = "q071",
            domainId = "dom_economics",
            topicId = "top_eco_micro",
            stem = "Marco decides to spend his Saturday afternoon tutoring a classmate for ₱800 instead of working a part-time cafe shift paying ₱650. What is his opportunity cost of tutoring?",
            choices = listOf(
                "₱800 earned from tutoring",
                "₱650 he gave up from the cafe shift",
                "₱1,450 combined",
                "₱150 net gain"
            ),
            correctIndex = 1,
            rationale = "Opportunity cost is the value of the next best alternative forgone—here, the ₱650 cafe wage Marco gave up by choosing to tutor.",
            difficulty = QuestionDifficulty.FOUNDATIONAL,
            referenceHint = "Basic Economic Concepts"
        ),
        Question(
            id = "q072",
            domainId = "dom_economics",
            topicId = "top_eco_micro",
            stem = "When the price of coffee rises by 20% and consumers reduce their coffee purchases only slightly by 3% because it is a daily habit, coffee demand is:",
            choices = listOf(
                "Price elastic",
                "Price inelastic",
                "Unitary elastic",
                "Perfectly elastic"
            ),
            correctIndex = 1,
            rationale = "When the percentage change in quantity demanded (3%) is smaller than the percentage change in price (20%), PED < 1, indicating price-inelastic demand.",
            difficulty = QuestionDifficulty.INTERMEDIATE,
            referenceHint = "Price Elasticity of Demand"
        ),
        Question(
            id = "q073",
            domainId = "dom_economics",
            topicId = "top_eco_micro",
            stem = "Suppose the government imposes a binding price ceiling on rice BELOW the free-market equilibrium price without increasing supply. What is the predictable result?",
            choices = listOf(
                "A surplus of rice piling up in warehouses",
                "A shortage where quantity demanded exceeds quantity supplied",
                "Zero change in consumer waiting lines",
                "Immediate increase in farm profitability"
            ),
            correctIndex = 1,
            rationale = "A price ceiling set below equilibrium stimulates quantity demanded while discouraging quantity supplied, creating a persistent shortage.",
            difficulty = QuestionDifficulty.INTERMEDIATE,
            referenceHint = "Supply, Demand & Price Controls"
        ),
        Question(
            id = "q074",
            domainId = "dom_economics",
            topicId = "top_eco_micro",
            stem = "Which market structure best characterizes the Philippine telecommunications and commercial airline industries, where a few large firms dominate and closely watch rivals' pricing?",
            choices = listOf(
                "Perfect competition",
                "Oligopoly",
                "Pure monopoly",
                "Monopsony"
            ),
            correctIndex = 1,
            rationale = "An oligopoly features a small number of interdependent dominant firms protected by high barriers to entry (e.g., spectrum, capital, infrastructure).",
            difficulty = QuestionDifficulty.FOUNDATIONAL,
            referenceHint = "Market Structures"
        ),
        Question(
            id = "q075",
            domainId = "dom_economics",
            topicId = "top_eco_micro",
            stem = "Which factor will shift the ENTIRE demand curve for electric fans rightward, rather than merely causing movement along the curve?",
            choices = listOf(
                "A 10% retail discount on electric fans",
                "An intense summer heatwave and rising household incomes",
                "A drop in the wholesale cost of copper wiring",
                "A temporary factory repair shutdown"
            ),
            correctIndex = 1,
            rationale = "Non-price determinants (weather/tastes, income, population, prices of related goods) shift the whole demand curve; a change in the good's own price moves along the existing curve.",
            difficulty = QuestionDifficulty.INTERMEDIATE,
            referenceHint = "Demand Shifters"
        ),
        Question(
            id = "q076",
            domainId = "dom_economics",
            topicId = "top_eco_micro",
            stem = "In a Production Possibilities Frontier (PPF), what does a point lying INSIDE the frontier curve indicate?",
            choices = listOf(
                "Currently unattainable production",
                "Inefficient use of resources or unemployment",
                "Maximum productive efficiency",
                "Hyperinflation"
            ),
            correctIndex = 1,
            rationale = "Points on the PPF reflect full, efficient employment of resources; points inside show underutilization/unemployment; points outside are unattainable with current technology and inputs.",
            difficulty = QuestionDifficulty.FOUNDATIONAL,
            referenceHint = "Production Possibilities Frontier"
        ),
        Question(
            id = "q077",
            domainId = "dom_economics",
            topicId = "top_eco_macro",
            stem = "Remittances sent home by Overseas Filipino Workers (OFWs) from abroad directly contribute to which Philippine macroeconomic indicator?",
            choices = listOf(
                "Gross Domestic Product (GDP) only",
                "Gross National Income (GNI / formerly GNP)",
                "Producer Price Index of domestic oil",
                "Domestic Tariff Revenue"
            ),
            correctIndex = 1,
            rationale = "GDP measures output within Philippine borders; GNI adds net factor income earned by Filipino residents/citizens abroad (including OFW compensation) to GDP.",
            difficulty = QuestionDifficulty.INTERMEDIATE,
            referenceHint = "PSA National Accounts / Macroeconomics"
        ),
        Question(
            id = "q078",
            domainId = "dom_economics",
            topicId = "top_eco_macro",
            stem = "To curb rising demand-pull inflation, the Bangko Sentral ng Pilipinas (BSP) raises its key policy interest rate (RRP). This action is an example of:",
            choices = listOf(
                "Expansionary fiscal policy",
                "Contractionary (tight) monetary policy",
                "Automatic stabilizer taxation",
                "Mercantilist tariff escalation"
            ),
            correctIndex = 1,
            rationale = "Higher central bank policy rates make borrowing more expensive and encourage saving, cooling aggregate demand and inflation—classic contractionary monetary policy.",
            difficulty = QuestionDifficulty.INTERMEDIATE,
            referenceHint = "Bangko Sentral ng Pilipinas"
        ),
        Question(
            id = "q079",
            domainId = "dom_economics",
            topicId = "top_eco_macro",
            stem = "Why is the 12% Value-Added Tax (VAT) on everyday consumer goods often described by economists as 'regressive in effect'?",
            choices = listOf(
                "Rich households pay a higher statutory VAT percentage than poor households",
                "Lower-income households spend a larger share of their income on basic consumption, so VAT takes a bigger percentage of their income",
                "VAT applies only to luxury yachts and jewelry",
                "VAT is collected exclusively on corporate profits"
            ),
            correctIndex = 1,
            rationale = "Although VAT has a flat 12% rate on sales, low-income families consume nearly 100% of their earnings, making the tax burden proportionally heavier relative to their income.",
            difficulty = QuestionDifficulty.BOARD_CHALLENGE,
            referenceHint = "Public Finance & Philippine Taxation"
        ),
        Question(
            id = "q080",
            domainId = "dom_economics",
            topicId = "top_eco_macro",
            stem = "According to David Ricardo's Law of Comparative Advantage, two countries can both benefit from international trade even if one country is more productive in every good, provided each specializes in goods where it has:",
            choices = listOf(
                "The highest absolute labor hours",
                "The lowest opportunity cost",
                "The largest gold reserves",
                "Zero domestic consumption"
            ),
            correctIndex = 1,
            rationale = "Comparative advantage depends on relative opportunity costs, not absolute efficiency; specialization according to lowest opportunity cost expands total world output.",
            difficulty = QuestionDifficulty.INTERMEDIATE,
            referenceHint = "International Trade Theory"
        ),
        Question(
            id = "q081",
            domainId = "dom_economics",
            topicId = "top_eco_macro",
            stem = "What does a Gini coefficient closer to 1.0 (or 100%) indicate about a nation's economy?",
            choices = listOf(
                "Perfect income equality among all citizens",
                "Extreme income inequality where wealth is heavily concentrated",
                "Zero unemployment across all regions",
                "Stable zero-percent inflation"
            ),
            correctIndex = 1,
            rationale = "On the Gini scale, 0 represents complete equality (everyone earns the same) and 1 represents maximum inequality (one person holds all income).",
            difficulty = QuestionDifficulty.FOUNDATIONAL,
            referenceHint = "Development Economics"
        ),
        Question(
            id = "q082",
            domainId = "dom_economics",
            topicId = "top_eco_macro",
            stem = "When global crude oil prices spike sharply, raising transport and electricity costs and forcing firms to hike retail prices, the economy experiences:",
            choices = listOf(
                "Demand-pull inflation",
                "Cost-push inflation",
                "Deflationary spiral",
                "Structural surplus"
            ),
            correctIndex = 1,
            rationale = "Cost-push inflation occurs when rising production inputs (energy, raw materials, wages) shift aggregate supply leftward, raising the price level.",
            difficulty = QuestionDifficulty.FOUNDATIONAL,
            referenceHint = "Inflation Dynamics"
        ),
        Question(
            id = "q083",
            domainId = "dom_economics",
            topicId = "top_eco_macro",
            stem = "Which economic metric adjusts Nominal GDP for price changes over time so economists can measure true growth in physical output?",
            choices = listOf(
                "Real GDP",
                "Consumer Credit Ratio",
                "Balance of Payments",
                "Gini Index"
            ),
            correctIndex = 0,
            rationale = "Real GDP uses constant base-year prices (via the GDP deflator) to strip out inflation and measure genuine output volume.",
            difficulty = QuestionDifficulty.FOUNDATIONAL,
            referenceHint = "Macroeconomic Measurement"
        ),
        Question(
            id = "q084",
            domainId = "dom_economics",
            topicId = "top_eco_macro",
            stem = "Which fiscal policy mix would Keynesian economists recommend to lift an economy out of a severe recession?",
            choices = listOf(
                "Increase public infrastructure spending and cut household/business taxes",
                "Cut public spending and raise personal income taxes",
                "Freeze all government payrolls and raise interest rates",
                "Eliminate all unemployment insurance"
            ),
            correctIndex = 0,
            rationale = "Expansionary fiscal policy boosts aggregate demand during recessions through higher government outlays and lower tax burdens.",
            difficulty = QuestionDifficulty.INTERMEDIATE,
            referenceHint = "Keynesian Macroeconomics"
        ),
        Question(
            id = "q085",
            domainId = "dom_economics",
            topicId = "top_eco_micro",
            stem = "In Adam Smith's 'Wealth of Nations', why did a pin factory with specialized workers produce vastly more pins than artisans working alone?",
            choices = listOf(
                "Division of labor increases dexterity, saves task-switching time, and encourages specialized tools",
                "Royal monopolies eliminated competition",
                "Workers were forbidden from using machinery",
                "Mercantilist tariffs subsidized raw iron"
            ),
            correctIndex = 0,
            rationale = "Smith used the pin factory to demonstrate how specialization and division of labor dramatically multiply productivity.",
            difficulty = QuestionDifficulty.FOUNDATIONAL,
            referenceHint = "Adam Smith (1776)"
        ),

        // Domain 6: Culture, Society, Anthropology & Sociology (10 questions)
        Question(
            id = "q086",
            domainId = "dom_culture",
            topicId = "top_cul_concepts",
            stem = "When an anthropologist studies an indigenous healing ritual by understanding its meaning within the community's worldview rather than labeling it 'primitive,' she is practicing:",
            choices = listOf(
                "Ethnocentrism",
                "Cultural relativism",
                "Xenocentrism",
                "Cultural lag"
            ),
            correctIndex = 1,
            rationale = "Cultural relativism evaluates beliefs and practices in their own cultural context, avoiding biased judgments rooted in the observer's own culture (ethnocentrism).",
            difficulty = QuestionDifficulty.FOUNDATIONAL,
            referenceHint = "Franz Boas / Cultural Anthropology"
        ),
        Question(
            id = "q087",
            domainId = "dom_culture",
            topicId = "top_cul_concepts",
            stem = "Artificial intelligence tools rapidly enter classrooms before schools establish ethical guidelines and academic integrity policies. Sociologist William Ogburn called this gap:",
            choices = listOf(
                "Cultural shock",
                "Cultural lag",
                "Social assimilation",
                "Role strain"
            ),
            correctIndex = 1,
            rationale = "Cultural lag occurs when material culture (technology) changes faster than non-material culture (norms, ethics, institutions, laws).",
            difficulty = QuestionDifficulty.INTERMEDIATE,
            referenceHint = "William Ogburn, Social Change"
        ),
        Question(
            id = "q088",
            domainId = "dom_culture",
            topicId = "top_cul_concepts",
            stem = "How do sociologists distinguish 'mores' from 'folkways'?",
            choices = listOf(
                "Folkways carry severe legal imprisonment; mores are mere table manners",
                "Mores carry strong moral significance tied to right and wrong, whereas folkways are everyday customs and etiquette",
                "Folkways apply only to religious institutions",
                "There is no difference between the two terms"
            ),
            correctIndex = 1,
            rationale = "Coined by William Graham Sumner, folkways are routine social conventions (e.g., dress norms), while mores govern vital moral standards whose violation provokes strong censure.",
            difficulty = QuestionDifficulty.FOUNDATIONAL,
            referenceHint = "Foundations of Sociology"
        ),
        Question(
            id = "q089",
            domainId = "dom_culture",
            topicId = "top_cul_concepts",
            stem = "Which sociological perspective views society as an arena of inequality where dominant groups use institutions to preserve wealth and power?",
            choices = listOf(
                "Structural Functionalism",
                "Conflict Theory",
                "Symbolic Interactionism",
                "Rational Choice Equilibrium"
            ),
            correctIndex = 1,
            rationale = "Rooted in Karl Marx's thought, Conflict Theory emphasizes class struggle, power asymmetries, and structural inequality.",
            difficulty = QuestionDifficulty.FOUNDATIONAL,
            referenceHint = "Sociological Paradigms"
        ),
        Question(
            id = "q090",
            domainId = "dom_culture",
            topicId = "top_cul_concepts",
            stem = "Charles Horton Cooley's concept of the 'looking-glass self' explains that our self-concept develops through:",
            choices = listOf(
                "Genetic inheritance alone",
                "Imagining how we appear to others, interpreting their reactions, and forming self-feelings accordingly",
                "Formal state constitutions",
                "Macroeconomic inflation cycles"
            ),
            correctIndex = 1,
            rationale = "In Symbolic Interactionism, Cooley described how social mirrors—how we perceive others judging us—shape identity during socialization.",
            difficulty = QuestionDifficulty.INTERMEDIATE,
            referenceHint = "Cooley / Symbolic Interactionism"
        ),
        Question(
            id = "q091",
            domainId = "dom_culture",
            topicId = "top_cul_concepts",
            stem = "When a Filipino family immigrates abroad, adopts the host country's language and workplace norms, yet preserves Filipino cuisine, family ties, and traditions at home, this process is best described as:",
            choices = listOf(
                "Acculturation / Integration",
                "Total erasure",
                "Ethnocide",
                "Social isolation"
            ),
            correctIndex = 0,
            rationale = "Acculturation involves selective cultural exchange and adaptation while retaining core heritage identity, unlike complete assimilation.",
            difficulty = QuestionDifficulty.INTERMEDIATE,
            referenceHint = "Cultural Change Processes"
        ),
        Question(
            id = "q092",
            domainId = "dom_culture",
            topicId = "top_cul_ph_ipra",
            stem = "In Virgilio Enriquez's Sikolohiyang Pilipino, what is the core pivotal value that defines shared identity and treating another person as a fellow human being?",
            choices = listOf(
                "Ningas cogon",
                "Kapwa",
                "Colonial mentality",
                "Individualism"
            ),
            correctIndex = 1,
            rationale = "Enriquez identified 'Kapwa' (shared inner self / 'ako at ang iba') as the central moral and relational foundation of Filipino psychology.",
            difficulty = QuestionDifficulty.FOUNDATIONAL,
            referenceHint = "Enriquez, Sikolohiyang Pilipino"
        ),
        Question(
            id = "q093",
            domainId = "dom_culture",
            topicId = "top_cul_ph_ipra",
            stem = "Under RA 8371 (Indigenous Peoples' Rights Act of 1997), what mandatory safeguard must be secured before mining, logging, or infrastructure projects operate inside ancestral domains?",
            choices = listOf(
                "Executive Order from the Department of Trade",
                "Free, Prior, and Informed Consent (FPIC) of the concerned Indigenous Cultural Community",
                "A simple majority vote in the House of Representatives",
                "Approval from foreign investors"
            ),
            correctIndex = 1,
            rationale = "RA 8371 protects indigenous self-governance and ancestral lands by requiring genuine FPIC validated by the National Commission on Indigenous Peoples (NCIP).",
            difficulty = QuestionDifficulty.INTERMEDIATE,
            referenceHint = "RA 8371 (IPRA Law)"
        ),
        Question(
            id = "q094",
            domainId = "dom_culture",
            topicId = "top_cul_ph_ipra",
            stem = "Which government agency is mandated to implement RA 8371 and issue Certificates of Ancestral Domain Title (CADTs)?",
            choices = listOf(
                "National Commission on Indigenous Peoples (NCIP)",
                "National Historical Commission of the Philippines (NHCP)",
                "Philippine Statistics Authority (PSA)",
                "Commission on Higher Education (CHED)"
            ),
            correctIndex = 0,
            rationale = "The NCIP was created under RA 8371 as the primary agency formulating and implementing policies to protect Indigenous Peoples' rights and ancestral domains.",
            difficulty = QuestionDifficulty.FOUNDATIONAL,
            referenceHint = "RA 8371"
        ),
        Question(
            id = "q095",
            domainId = "dom_culture",
            topicId = "top_cul_ph_ipra",
            stem = "Which traditional Filipino community practice reflects voluntary collective cooperation, such as neighbors carrying a house or clearing storm debris together without expecting pay?",
            choices = listOf(
                "Bayanihan",
                "Padrino system",
                "Manana habit",
                "Palakasan"
            ),
            correctIndex = 0,
            rationale = "Bayanihan embodies communal solidarity and mutual help (pagtutulungan) in Filipino civic and rural culture.",
            difficulty = QuestionDifficulty.FOUNDATIONAL,
            referenceHint = "Philippine Cultural Values"
        ),

        // Domain 7: Philosophy, Ethics & Socio-Political Thought (7 questions -> total 102!)
        Question(
            id = "q096",
            domainId = "dom_philosophy",
            topicId = "top_phi_traditions",
            stem = "In Confucian ethics, which virtue refers to deep respect, care, and devotion toward one's parents and ancestors as the root of social harmony?",
            choices = listOf(
                "Wu wei (effortless action)",
                "Xiao (filial piety)",
                "Karma",
                "Nirvana"
            ),
            correctIndex = 1,
            rationale = "Confucius taught that Xiao (filial piety) and Ren (benevolence/humaneness) cultivate moral character within the family, radiating outward into just governance.",
            difficulty = QuestionDifficulty.FOUNDATIONAL,
            referenceHint = "Confucian Analects"
        ),
        Question(
            id = "q097",
            domainId = "dom_philosophy",
            topicId = "top_phi_traditions",
            stem = "A civic leader refuses to falsify disaster relief data even if doing so would win greater short-term funding, arguing that lying violates universal moral duty and human dignity. Which ethical theory guides this decision?",
            choices = listOf(
                "Act Utilitarianism",
                "Kantian Deontology (Categorical Imperative)",
                "Ethical Egoism",
                "Social Darwinism"
            ),
            correctIndex = 1,
            rationale = "Immanuel Kant's deontological ethics insists on duty-based rules that can be universalized and requires treating people as ends in themselves rather than mere instruments.",
            difficulty = QuestionDifficulty.INTERMEDIATE,
            referenceHint = "Kant, Groundwork of the Metaphysics of Morals"
        ),
        Question(
            id = "q098",
            domainId = "dom_philosophy",
            topicId = "top_phi_traditions",
            stem = "How did Aristotle define moral virtue ('Golden Mean') in the Nicomachean Ethics?",
            choices = listOf(
                "Accumulating maximum material wealth",
                "A balanced disposition between two extremes—excess and deficiency—guided by practical wisdom",
                "Blind obedience to authoritarian decrees",
                "Rejecting all emotion in human life"
            ),
            correctIndex = 1,
            rationale = "Aristotle taught that courage is the Golden Mean between cowardice (deficiency) and recklessness (excess), cultivated through habitual practice.",
            difficulty = QuestionDifficulty.INTERMEDIATE,
            referenceHint = "Aristotle, Nicomachean Ethics"
        ),
        Question(
            id = "q099",
            domainId = "dom_philosophy",
            topicId = "top_phi_traditions",
            stem = "Which Filipino historian and essayist wrote 'The Miseducation of the Filipino', arguing that colonial-era schooling alienated Filipinos from their own national realities?",
            choices = listOf(
                "Renato Constantino",
                "Gregorio Zaide",
                "Nick Joaquin",
                "Carlos Quirino"
            ),
            correctIndex = 0,
            rationale = "Renato Constantino's landmark essay 'The Miseducation of the Filipino' examined how American colonial education shaped language, economic attitudes, and dependency.",
            difficulty = QuestionDifficulty.FOUNDATIONAL,
            referenceHint = "Constantino, The Miseducation of the Filipino"
        ),
        Question(
            id = "q100",
            domainId = "dom_philosophy",
            topicId = "top_phi_traditions",
            stem = "In 'The Indolence of the Filipinos' (La Indolencia de los Filipinos), how did Jose Rizal explain low economic productivity under Spanish colonial rule?",
            choices = listOf(
                "As an inherent biological trait of tropical peoples",
                "As a rational response to forced labor, galleon monopolies, banditry, and lack of security for the fruits of one's labor",
                "As a consequence of pre-colonial barangay trade",
                "As proof that Filipinos disliked agriculture"
            ),
            correctIndex = 1,
            rationale = "Rizal marshaled historical evidence showing Filipinos were industrious traders and farmers before colonization, and that colonial abuses—not climate or race—eroded incentives to work.",
            difficulty = QuestionDifficulty.BOARD_CHALLENGE,
            referenceHint = "Jose Rizal, La Solidaridad (1890)"
        ),
        Question(
            id = "q101",
            domainId = "dom_philosophy",
            topicId = "top_phi_ideologies",
            stem = "Which political ideology emphasizes individual civil liberties, constitutional limits on state power, free expression, and consent of the governed?",
            choices = listOf(
                "Fascism",
                "Classical & Modern Liberalism",
                "Feudal Absolutism",
                "Totalitarianism"
            ),
            correctIndex = 1,
            rationale = "Liberalism places individual rights, rule of law, accountable institutions, and constitutional liberty at the center of legitimate political order.",
            difficulty = QuestionDifficulty.FOUNDATIONAL,
            referenceHint = "Political Ideologies"
        ),
        Question(
            id = "q102",
            domainId = "dom_philosophy",
            topicId = "top_phi_ideologies",
            stem = "On December 10, 1948, the United Nations General Assembly adopted which landmark document affirming inherent dignity and equal rights for all human beings?",
            choices = listOf(
                "Magna Carta",
                "Universal Declaration of Human Rights (UDHR)",
                "Geneva Trade Accord",
                "Treaty of Rome"
            ),
            correctIndex = 1,
            rationale = "Adopted in Paris on December 10, 1948 (celebrated annually as Human Rights Day), the UDHR remains the foundational global charter of human rights.",
            difficulty = QuestionDifficulty.FOUNDATIONAL,
            referenceHint = "United Nations UDHR (1948)"
        )
    )
}
