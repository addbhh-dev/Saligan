package com.example.data.content

import com.example.domain.model.CognitiveLevel
import com.example.domain.model.Question
import com.example.domain.model.QuestionDifficulty

object QuestionBankPart3 {
    val questions: List<Question> = listOf(
        // Domain 5: Economics & Development (15 questions)
        Question(
            id = "q071",
            domainId = "dom_ss_c",
            topicId = "top_eco_micro",
            stem = "Marco decides to spend his Saturday afternoon tutoring a classmate for ₱800 instead of working a part-time cafe shift paying ₱650. What is his opportunity cost of tutoring?",
            choices = listOf(
                "₱150 net hourly gain",
                "₱1,450 combined gross cash",
                "₱800 earned from tutoring",
                "₱650 forgone cafe earnings"
            ),
            correctIndex = 3,
            rationale = "Opportunity cost is the value of the next best alternative forgone—here, the ₱650 cafe wage Marco gave up by choosing to tutor.",
            difficulty = QuestionDifficulty.INTERMEDIATE,
            referenceHint = "Basic Economic Concepts",
            competencyCode = "SS-EC-01",
            cognitiveLevel = CognitiveLevel.APPLY,
            itemType = "Computation / Data"
        ),
        Question(
            id = "q072",
            domainId = "dom_ss_c",
            topicId = "top_eco_micro",
            stem = "When the price of coffee rises by 20% and consumers reduce their coffee purchases only slightly by 3% because it is a daily habit, coffee demand is:",
            choices = listOf(
                "Unitary elastic",
                "Price elastic",
                "Perfectly elastic",
                "Price inelastic"
            ),
            correctIndex = 3,
            rationale = "When the percentage change in quantity demanded (3%) is smaller than the percentage change in price (20%), PED < 1, indicating price-inelastic demand.",
            difficulty = QuestionDifficulty.BOARD_CHALLENGE,
            referenceHint = "Price Elasticity of Demand",
            competencyCode = "SS-EC-02",
            cognitiveLevel = CognitiveLevel.ANALYZE,
            itemType = "Computation / Data"
        ),
        Question(
            id = "q073",
            domainId = "dom_ss_c",
            topicId = "top_eco_micro",
            stem = "Suppose the government imposes a binding price ceiling on rice BELOW the free-market equilibrium price without increasing supply. What is the predictable result?",
            choices = listOf(
                "A market surplus piling up in warehouses",
                "Zero change in consumer waiting lines",
                "A market shortage with excess demand",
                "Immediate rise in farm profitability"
            ),
            correctIndex = 2,
            rationale = "A price ceiling set below equilibrium stimulates quantity demanded while discouraging quantity supplied, creating a persistent shortage.",
            difficulty = QuestionDifficulty.INTERMEDIATE,
            referenceHint = "Supply, Demand & Price Controls",
            competencyCode = "SS-EC-03",
            cognitiveLevel = CognitiveLevel.APPLY,
            itemType = "Situational"
        ),
        Question(
            id = "q074",
            domainId = "dom_ss_c",
            topicId = "top_eco_micro",
            stem = "Which market structure best characterizes the Philippine telecommunications and commercial airline industries, where a few large firms dominate and closely watch rivals' pricing?",
            choices = listOf(
                "Oligopoly market",
                "Pure monopoly",
                "Perfect competition",
                "Monopsony market"
            ),
            correctIndex = 0,
            rationale = "An oligopoly features a small number of interdependent dominant firms protected by high barriers to entry (e.g., spectrum, capital, infrastructure).",
            difficulty = QuestionDifficulty.BOARD_CHALLENGE,
            referenceHint = "Market Structures",
            competencyCode = "SS-EC-04",
            cognitiveLevel = CognitiveLevel.EVALUATE,
            itemType = "Best Answer"
        ),
        Question(
            id = "q075",
            domainId = "dom_ss_c",
            topicId = "top_eco_micro",
            stem = "Which factor will shift the ENTIRE demand curve for electric fans rightward, rather than merely causing movement along the curve?",
            choices = listOf(
                "A drop in the wholesale cost of copper wiring",
                "A temporary factory repair shutdown",
                "A 10% retail discount on electric fans",
                "An intense summer heatwave and rising household incomes"
            ),
            correctIndex = 3,
            rationale = "Non-price determinants (weather/tastes, income, population, prices of related goods) shift the whole demand curve; a change in the good's own price moves along the existing curve.",
            difficulty = QuestionDifficulty.INTERMEDIATE,
            referenceHint = "Demand Shifters",
            competencyCode = "SS-EC-05",
            cognitiveLevel = CognitiveLevel.APPLY,
            itemType = "Direct Question"
        ),
        Question(
            id = "q076",
            domainId = "dom_ss_c",
            topicId = "top_eco_micro",
            stem = "In a Production Possibilities Frontier (PPF), what does a point lying INSIDE the frontier curve indicate?",
            choices = listOf(
                "Underused resources or unemployment",
                "Maximum productive output efficiency",
                "Currently unattainable production",
                "Rapid macroeconomic hyperinflation"
            ),
            correctIndex = 0,
            rationale = "Points on the PPF reflect full, efficient employment of resources; points inside show underutilization/unemployment; points outside are unattainable with current technology and inputs.",
            difficulty = QuestionDifficulty.FOUNDATIONAL,
            referenceHint = "Production Possibilities Frontier",
            competencyCode = "SS-EC-06",
            cognitiveLevel = CognitiveLevel.UNDERSTAND,
            itemType = "Direct Question"
        ),
        Question(
            id = "q077",
            domainId = "dom_ss_c",
            topicId = "top_eco_macro",
            stem = "Remittances sent home by Overseas Filipino Workers (OFWs) from abroad directly contribute to which Philippine macroeconomic indicator?",
            choices = listOf(
                "Domestic Customs Tariff Revenue",
                "Gross National Income (GNI / GNP)",
                "Gross Domestic Product (GDP)",
                "Producer Price Index for crude oil"
            ),
            correctIndex = 1,
            rationale = "GDP measures output within Philippine borders; GNI adds net factor income earned by Filipino residents/citizens abroad (including OFW compensation) to GDP.",
            difficulty = QuestionDifficulty.INTERMEDIATE,
            referenceHint = "PSA National Accounts / Macroeconomics",
            competencyCode = "SS-EC-07",
            cognitiveLevel = CognitiveLevel.APPLY,
            itemType = "Direct Question"
        ),
        Question(
            id = "q078",
            domainId = "dom_ss_c",
            topicId = "top_eco_macro",
            stem = "To curb rising demand-pull inflation, the Bangko Sentral ng Pilipinas (BSP) raises its key policy interest rate (RRP). This action is an example of:",
            choices = listOf(
                "Expansionary fiscal policy",
                "Automatic stabilizer taxation",
                "Contractionary (tight) monetary policy",
                "Mercantilist tariff escalation"
            ),
            correctIndex = 2,
            rationale = "Higher central bank policy rates make borrowing more expensive and encourage saving, cooling aggregate demand and inflation—classic contractionary monetary policy.",
            difficulty = QuestionDifficulty.INTERMEDIATE,
            referenceHint = "Bangko Sentral ng Pilipinas",
            competencyCode = "SS-EC-08",
            cognitiveLevel = CognitiveLevel.APPLY,
            itemType = "Incomplete Statement"
        ),
        Question(
            id = "q079",
            domainId = "dom_ss_c",
            topicId = "top_eco_macro",
            stem = "Why is the 12% Value-Added Tax (VAT) on everyday consumer goods often described by economists as 'regressive in effect'?",
            choices = listOf(
                "Lower-income families spend a larger income share on taxed staples",
                "VAT is collected strictly on corporate investment dividends",
                "VAT is assessed primarily on imported luxury yachts and jewelry",
                "Wealthier households pay a higher statutory VAT rate than poor ones"
            ),
            correctIndex = 0,
            rationale = "Although VAT has a flat 12% rate on sales, low-income families consume nearly 100% of their earnings, making the tax burden proportionally heavier relative to their income.",
            difficulty = QuestionDifficulty.BOARD_CHALLENGE,
            referenceHint = "Public Finance & Philippine Taxation",
            competencyCode = "SS-EC-09",
            cognitiveLevel = CognitiveLevel.APPLY,
            itemType = "Computation / Data"
        ),
        Question(
            id = "q080",
            domainId = "dom_ss_c",
            topicId = "top_eco_macro",
            stem = "According to David Ricardo's Law of Comparative Advantage, two countries can both benefit from international trade even if one country is more productive in every good, provided each specializes in goods where it has:",
            choices = listOf(
                "Zero domestic consumption",
                "The lowest opportunity cost",
                "The largest gold reserves",
                "The highest absolute labor hours"
            ),
            correctIndex = 1,
            rationale = "Comparative advantage depends on relative opportunity costs, not absolute efficiency; specialization according to lowest opportunity cost expands total world output.",
            difficulty = QuestionDifficulty.BOARD_CHALLENGE,
            referenceHint = "International Trade Theory",
            competencyCode = "SS-EC-10",
            cognitiveLevel = CognitiveLevel.APPLY,
            itemType = "Incomplete Statement"
        ),
        Question(
            id = "q081",
            domainId = "dom_ss_c",
            topicId = "top_eco_macro",
            stem = "What does a Gini coefficient closer to 1.0 (or 100%) indicate about a nation's economy?",
            choices = listOf(
                "Stable zero-percent annual price inflation",
                "Extreme income inequality and wealth gap",
                "Zero unemployment across local regions",
                "Perfect income equality across citizens"
            ),
            correctIndex = 1,
            rationale = "On the Gini scale, 0 represents complete equality (everyone earns the same) and 1 represents maximum inequality (one person holds all income).",
            difficulty = QuestionDifficulty.FOUNDATIONAL,
            referenceHint = "Development Economics",
            competencyCode = "SS-EC-11",
            cognitiveLevel = CognitiveLevel.UNDERSTAND,
            itemType = "Computation / Data"
        ),
        Question(
            id = "q082",
            domainId = "dom_ss_c",
            topicId = "top_eco_macro",
            stem = "When global crude oil prices spike sharply, raising transport and electricity costs and forcing firms to hike retail prices, the economy experiences:",
            choices = listOf(
                "Demand-pull inflation",
                "Deflationary spiral",
                "Cost-push inflation",
                "Structural surplus"
            ),
            correctIndex = 2,
            rationale = "Cost-push inflation occurs when rising production inputs (energy, raw materials, wages) shift aggregate supply leftward, raising the price level.",
            difficulty = QuestionDifficulty.INTERMEDIATE,
            referenceHint = "Inflation Dynamics",
            competencyCode = "SS-EC-12",
            cognitiveLevel = CognitiveLevel.APPLY,
            itemType = "Incomplete Statement"
        ),
        Question(
            id = "q083",
            domainId = "dom_ss_c",
            topicId = "top_eco_macro",
            stem = "Which economic metric adjusts Nominal GDP for price changes over time so economists can measure true growth in physical output?",
            choices = listOf(
                "Real GDP Index",
                "Consumer Credit Ratio",
                "Balance of Payments",
                "Gini Wealth Index"
            ),
            correctIndex = 0,
            rationale = "Real GDP uses constant base-year prices (via the GDP deflator) to strip out inflation and measure genuine output volume.",
            difficulty = QuestionDifficulty.INTERMEDIATE,
            referenceHint = "Macroeconomic Measurement",
            competencyCode = "SS-EC-13",
            cognitiveLevel = CognitiveLevel.APPLY,
            itemType = "Direct Question"
        ),
        Question(
            id = "q084",
            domainId = "dom_ss_c",
            topicId = "top_eco_macro",
            stem = "Which fiscal policy mix would Keynesian economists recommend to lift an economy out of a severe recession?",
            choices = listOf(
                "Expand infrastructure spending and lower taxes",
                "Suspend state unemployment insurance disbursements",
                "Cut public spending and raise personal income taxes",
                "Freeze government payrolls and raise interest rates"
            ),
            correctIndex = 0,
            rationale = "Expansionary fiscal policy boosts aggregate demand during recessions through higher government outlays and lower tax burdens.",
            difficulty = QuestionDifficulty.INTERMEDIATE,
            referenceHint = "Keynesian Macroeconomics",
            competencyCode = "SS-EC-14",
            cognitiveLevel = CognitiveLevel.APPLY,
            itemType = "Direct Question"
        ),
        Question(
            id = "q085",
            domainId = "dom_ss_c",
            topicId = "top_eco_micro",
            stem = "In Adam Smith's 'Wealth of Nations', why did a pin factory with specialized workers produce vastly more pins than artisans working alone?",
            choices = listOf(
                "Factory laborers were barred from using machinery",
                "Task division builds dexterity and saves switching time",
                "Mercantilist tariffs subsidized imported raw iron ore",
                "Royal guild monopolies eliminated market competition"
            ),
            correctIndex = 1,
            rationale = "Smith used the pin factory to demonstrate how specialization and division of labor dramatically multiply productivity.",
            difficulty = QuestionDifficulty.INTERMEDIATE,
            referenceHint = "Adam Smith (1776)",
            competencyCode = "SS-EC-15",
            cognitiveLevel = CognitiveLevel.APPLY,
            itemType = "Direct Question"
        ),

        // Domain 6: Culture, Society, Anthropology & Sociology (10 questions)
        Question(
            id = "q086",
            domainId = "dom_ss_e",
            topicId = "top_cul_concepts",
            stem = "When an anthropologist studies an indigenous healing ritual by understanding its meaning within the community's worldview rather than labeling it 'primitive,' she is practicing:",
            choices = listOf(
                "Cultural relativism",
                "Ethnocentrism",
                "Xenocentrism",
                "Cultural lag"
            ),
            correctIndex = 0,
            rationale = "Cultural relativism evaluates beliefs and practices in their own cultural context, avoiding biased judgments rooted in the observer's own culture (ethnocentrism).",
            difficulty = QuestionDifficulty.INTERMEDIATE,
            referenceHint = "Franz Boas / Cultural Anthropology",
            competencyCode = "SS-GEN-31",
            cognitiveLevel = CognitiveLevel.UNDERSTAND,
            itemType = "Incomplete Statement"
        ),
        Question(
            id = "q087",
            domainId = "dom_ss_e",
            topicId = "top_cul_concepts",
            stem = "Artificial intelligence tools rapidly enter classrooms before schools establish ethical guidelines and academic integrity policies. Sociologist William Ogburn called this gap:",
            choices = listOf(
                "Role strain",
                "Social assimilation",
                "Cultural shock",
                "Cultural lag"
            ),
            correctIndex = 3,
            rationale = "Cultural lag occurs when material culture (technology) changes faster than non-material culture (norms, ethics, institutions, laws).",
            difficulty = QuestionDifficulty.INTERMEDIATE,
            referenceHint = "William Ogburn, Social Change",
            competencyCode = "SS-GEN-32",
            cognitiveLevel = CognitiveLevel.APPLY,
            itemType = "Incomplete Statement"
        ),
        Question(
            id = "q088",
            domainId = "dom_ss_e",
            topicId = "top_cul_concepts",
            stem = "How do sociologists distinguish 'mores' from 'folkways'?",
            choices = listOf(
                "Folkways carry severe legal prison terms; mores are table manners",
                "Mores carry strong moral weight; folkways are everyday etiquette",
                "Folkways govern formal religious ceremonies and temple rituals",
                "Sociologists treat both terms as interchangeable social norms"
            ),
            correctIndex = 1,
            rationale = "Coined by William Graham Sumner, folkways are routine social conventions (e.g., dress norms), while mores govern vital moral standards whose violation provokes strong censure.",
            difficulty = QuestionDifficulty.INTERMEDIATE,
            referenceHint = "Foundations of Sociology",
            competencyCode = "SS-GEN-33",
            cognitiveLevel = CognitiveLevel.APPLY,
            itemType = "Direct Question"
        ),
        Question(
            id = "q089",
            domainId = "dom_ss_e",
            topicId = "top_cul_concepts",
            stem = "Which sociological perspective views society as an arena of inequality where dominant groups use institutions to preserve wealth and power?",
            choices = listOf(
                "Structural Functionalism",
                "Rational Choice Equilibrium",
                "Conflict Theory",
                "Symbolic Interactionism"
            ),
            correctIndex = 2,
            rationale = "Rooted in Karl Marx's thought, Conflict Theory emphasizes class struggle, power asymmetries, and structural inequality.",
            difficulty = QuestionDifficulty.INTERMEDIATE,
            referenceHint = "Sociological Paradigms",
            competencyCode = "SS-GEN-34",
            cognitiveLevel = CognitiveLevel.APPLY,
            itemType = "Direct Question"
        ),
        Question(
            id = "q090",
            domainId = "dom_ss_e",
            topicId = "top_cul_concepts",
            stem = "Charles Horton Cooley's concept of the 'looking-glass self' explains that our self-concept develops through:",
            choices = listOf(
                "Biological genetic inheritance",
                "Formal written state constitutions",
                "Imagining others' judgments of us",
                "Macroeconomic business cycles"
            ),
            correctIndex = 2,
            rationale = "In Symbolic Interactionism, Cooley described how social mirrors—how we perceive others judging us—shape identity during socialization.",
            difficulty = QuestionDifficulty.INTERMEDIATE,
            referenceHint = "Cooley / Symbolic Interactionism",
            competencyCode = "SS-GEN-35",
            cognitiveLevel = CognitiveLevel.APPLY,
            itemType = "Incomplete Statement"
        ),
        Question(
            id = "q091",
            domainId = "dom_ss_e",
            topicId = "top_cul_concepts",
            stem = "When a Filipino family immigrates abroad, adopts the host country's language and workplace norms, yet preserves Filipino cuisine, family ties, and traditions at home, this process is best described as:",
            choices = listOf(
                "Acculturation / Integration",
                "Complete social isolation",
                "Systematic ethnocide",
                "Total cultural erasure"
            ),
            correctIndex = 0,
            rationale = "Acculturation involves selective cultural exchange and adaptation while retaining core heritage identity, unlike complete assimilation.",
            difficulty = QuestionDifficulty.BOARD_CHALLENGE,
            referenceHint = "Cultural Change Processes",
            competencyCode = "SS-GEN-36",
            cognitiveLevel = CognitiveLevel.APPLY,
            itemType = "Incomplete Statement"
        ),
        Question(
            id = "q092",
            domainId = "dom_ss_e",
            topicId = "top_cul_ph_ipra",
            stem = "In Virgilio Enriquez's Sikolohiyang Pilipino, what is the core pivotal value that defines shared identity and treating another person as a fellow human being?",
            choices = listOf(
                "Colonial mentality",
                "Radical individualism",
                "Ningas cogon",
                "Kapwa ethos"
            ),
            correctIndex = 3,
            rationale = "Enriquez identified 'Kapwa' (shared inner self / 'ako at ang iba') as the central moral and relational foundation of Filipino psychology.",
            difficulty = QuestionDifficulty.INTERMEDIATE,
            referenceHint = "Enriquez, Sikolohiyang Pilipino",
            competencyCode = "SS-GEN-37",
            cognitiveLevel = CognitiveLevel.UNDERSTAND,
            itemType = "Direct Question"
        ),
        Question(
            id = "q093",
            domainId = "dom_ss_e",
            topicId = "top_cul_ph_ipra",
            stem = "Under RA 8371 (Indigenous Peoples' Rights Act of 1997), what mandatory safeguard must be secured before mining, logging, or infrastructure projects operate inside ancestral domains?",
            choices = listOf(
                "Executive Order from the Department of Trade",
                "Direct endorsement from foreign mining investors",
                "Free, Prior, and Informed Consent (FPIC) of ICCs",
                "A simple majority vote in the House of Representatives"
            ),
            correctIndex = 2,
            rationale = "RA 8371 protects indigenous self-governance and ancestral lands by requiring genuine FPIC validated by the National Commission on Indigenous Peoples (NCIP).",
            difficulty = QuestionDifficulty.INTERMEDIATE,
            referenceHint = "RA 8371 (IPRA Law)",
            competencyCode = "SS-GEN-38",
            cognitiveLevel = CognitiveLevel.UNDERSTAND,
            itemType = "Direct Question"
        ),
        Question(
            id = "q094",
            domainId = "dom_ss_e",
            topicId = "top_cul_ph_ipra",
            stem = "Which government agency is mandated to implement RA 8371 and issue Certificates of Ancestral Domain Title (CADTs)?",
            choices = listOf(
                "Commission on Higher Education (CHED)",
                "National Historical Commission of the Philippines (NHCP)",
                "National Commission on Indigenous Peoples (NCIP)",
                "Philippine Statistics Authority (PSA)"
            ),
            correctIndex = 2,
            rationale = "The NCIP was created under RA 8371 as the primary agency formulating and implementing policies to protect Indigenous Peoples' rights and ancestral domains.",
            difficulty = QuestionDifficulty.INTERMEDIATE,
            referenceHint = "RA 8371",
            competencyCode = "SS-GEN-39",
            cognitiveLevel = CognitiveLevel.APPLY,
            itemType = "Direct Question"
        ),
        Question(
            id = "q095",
            domainId = "dom_ss_e",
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
            difficulty = QuestionDifficulty.INTERMEDIATE,
            referenceHint = "Philippine Cultural Values",
            competencyCode = "SS-GEN-40",
            cognitiveLevel = CognitiveLevel.APPLY,
            itemType = "Direct Question"
        ),

        // Domain 7: Philosophy, Ethics & Socio-Political Thought (7 questions -> total 102!)
        Question(
            id = "q096",
            domainId = "dom_ss_e",
            topicId = "top_phi_traditions",
            stem = "In Confucian ethics, which virtue refers to deep respect, care, and devotion toward one's parents and ancestors as the root of social harmony?",
            choices = listOf(
                "Nirvana (liberation)",
                "Karma (moral causation)",
                "Xiao (filial piety)",
                "Wu wei (effortless action)"
            ),
            correctIndex = 2,
            rationale = "Confucius taught that Xiao (filial piety) and Ren (benevolence/humaneness) cultivate moral character within the family, radiating outward into just governance.",
            difficulty = QuestionDifficulty.INTERMEDIATE,
            referenceHint = "Confucian Analects",
            competencyCode = "SS-GEN-41",
            cognitiveLevel = CognitiveLevel.APPLY,
            itemType = "Direct Question"
        ),
        Question(
            id = "q097",
            domainId = "dom_ss_e",
            topicId = "top_phi_traditions",
            stem = "A civic leader refuses to falsify disaster relief data even if doing so would win greater short-term funding, arguing that lying violates universal moral duty and human dignity. Which ethical theory guides this decision?",
            choices = listOf(
                "Social Darwinism",
                "Kantian Deontology",
                "Ethical Egoism",
                "Act Utilitarianism"
            ),
            correctIndex = 1,
            rationale = "Immanuel Kant's deontological ethics insists on duty-based rules that can be universalized and requires treating people as ends in themselves rather than mere instruments.",
            difficulty = QuestionDifficulty.BOARD_CHALLENGE,
            referenceHint = "Kant, Groundwork of the Metaphysics of Morals",
            competencyCode = "SS-GEN-42",
            cognitiveLevel = CognitiveLevel.EVALUATE,
            itemType = "Direct Question"
        ),
        Question(
            id = "q098",
            domainId = "dom_ss_e",
            topicId = "top_phi_traditions",
            stem = "How did Aristotle define moral virtue ('Golden Mean') in the Nicomachean Ethics?",
            choices = listOf(
                "Suppressing human emotion in daily conduct",
                "Accumulating maximum material wealth",
                "Unquestioning obedience to state decrees",
                "A reasoned mean between excess and deficiency"
            ),
            correctIndex = 3,
            rationale = "Aristotle taught that courage is the Golden Mean between cowardice (deficiency) and recklessness (excess), cultivated through habitual practice.",
            difficulty = QuestionDifficulty.INTERMEDIATE,
            referenceHint = "Aristotle, Nicomachean Ethics",
            competencyCode = "SS-GEN-43",
            cognitiveLevel = CognitiveLevel.APPLY,
            itemType = "Direct Question"
        ),
        Question(
            id = "q099",
            domainId = "dom_ss_e",
            topicId = "top_phi_traditions",
            stem = "Which Filipino historian and essayist wrote 'The Miseducation of the Filipino', arguing that colonial-era schooling alienated Filipinos from their own national realities?",
            choices = listOf(
                "Carlos Quirino",
                "Nick Joaquin",
                "Gregorio Zaide",
                "Renato Constantino"
            ),
            correctIndex = 3,
            rationale = "Renato Constantino's landmark essay 'The Miseducation of the Filipino' examined how American colonial education shaped language, economic attitudes, and dependency.",
            difficulty = QuestionDifficulty.INTERMEDIATE,
            referenceHint = "Constantino, The Miseducation of the Filipino",
            competencyCode = "SS-GEN-44",
            cognitiveLevel = CognitiveLevel.APPLY,
            itemType = "Situational"
        ),
        Question(
            id = "q100",
            domainId = "dom_ss_e",
            topicId = "top_phi_traditions",
            stem = "In 'The Indolence of the Filipinos' (La Indolencia de los Filipinos), how did Jose Rizal explain low economic productivity under Spanish colonial rule?",
            choices = listOf(
                "Clear historical evidence that Filipinos disliked agriculture",
                "A rational response to forced labor, monopolies, and insecurity",
                "A direct consequence of pre-colonial barangay trade routes",
                "An inherent biological trait of tropical island peoples"
            ),
            correctIndex = 1,
            rationale = "Rizal marshaled historical evidence showing Filipinos were industrious traders and farmers before colonization, and that colonial abuses—not climate or race—eroded incentives to work.",
            difficulty = QuestionDifficulty.BOARD_CHALLENGE,
            referenceHint = "Jose Rizal, La Solidaridad (1890)",
            competencyCode = "SS-GEN-45",
            cognitiveLevel = CognitiveLevel.APPLY,
            itemType = "Direct Question"
        ),
        Question(
            id = "q101",
            domainId = "dom_ss_f",
            topicId = "top_phi_ideologies",
            stem = "Which political ideology emphasizes individual civil liberties, constitutional limits on state power, free expression, and consent of the governed?",
            choices = listOf(
                "Authoritarian Fascism",
                "State Totalitarianism",
                "Feudal Absolutism",
                "Classical Liberalism"
            ),
            correctIndex = 3,
            rationale = "Liberalism places individual rights, rule of law, accountable institutions, and constitutional liberty at the center of legitimate political order.",
            difficulty = QuestionDifficulty.INTERMEDIATE,
            referenceHint = "Political Ideologies",
            competencyCode = "SS-GEN-46",
            cognitiveLevel = CognitiveLevel.APPLY,
            itemType = "Direct Question"
        ),
        Question(
            id = "q102",
            domainId = "dom_ss_f",
            topicId = "top_phi_ideologies",
            stem = "On December 10, 1948, the United Nations General Assembly adopted which landmark document affirming inherent dignity and equal rights for all human beings?",
            choices = listOf(
                "Geneva Trade Accord",
                "1948 UN Declaration (UDHR)",
                "1215 Magna Carta",
                "1957 Treaty of Rome"
            ),
            correctIndex = 1,
            rationale = "Adopted in Paris on December 10, 1948 (celebrated annually as Human Rights Day), the UDHR remains the foundational global charter of human rights.",
            difficulty = QuestionDifficulty.INTERMEDIATE,
            referenceHint = "United Nations UDHR (1948)",
            competencyCode = "SS-GEN-47",
            cognitiveLevel = CognitiveLevel.APPLY,
            itemType = "Direct Question"
        )
    )
}
