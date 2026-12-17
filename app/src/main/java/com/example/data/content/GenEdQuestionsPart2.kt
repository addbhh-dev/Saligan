package com.example.data.content

import com.example.domain.model.CognitiveLevel
import com.example.domain.model.Question
import com.example.domain.model.QuestionDifficulty

object GenEdQuestionsPart2 {
    val questions: List<Question> = listOf(
        // Subject 4: Mathematics in the Modern World (top_ge_sci_math) — 15 items
        Question(
            id = "q_ge03",
            domainId = "dom_ge_a",
            topicId = "top_ge_sci_math",
            stem = "A class of 25 students scored mostly between 78 and 85 on a quiz, except for one student who scored 12. Which measure of central tendency best represents the typical student score?",
            choices = listOf(
                "Median",
                "Variance",
                "Mean",
                "Range"
            ),
            correctIndex = 0,
            rationale = "The median is resistant to extreme outliers, whereas the mean is pulled downward by the single very low score.",
            difficulty = QuestionDifficulty.INTERMEDIATE,
            referenceHint = "GE.4 Mathematics in the Modern World",
            competencyCode = "SS-GEN-63",
            cognitiveLevel = CognitiveLevel.APPLY,
            itemType = "Computation / Data"
        ),
        Question(
            id = "q_ge_math02",
            domainId = "dom_ge_a",
            topicId = "top_ge_sci_math",
            stem = "What is the next number in the Fibonacci sequence: 1, 1, 2, 3, 5, 8, 13, 21, ___?",
            choices = listOf(
                "29",
                "42",
                "32",
                "34"
            ),
            correctIndex = 3,
            rationale = "In the Fibonacci sequence, each term equals the sum of the two preceding terms: 13 + 21 = 34.",
            difficulty = QuestionDifficulty.FOUNDATIONAL,
            referenceHint = "GE.4 Patterns & Sequences",
            competencyCode = "SS-GEN-64",
            cognitiveLevel = CognitiveLevel.REMEMBER,
            itemType = "Incomplete Statement"
        ),
        Question(
            id = "q_ge_math03",
            domainId = "dom_ge_a",
            topicId = "top_ge_sci_math",
            stem = "If a shirt marked at ₱800 is offered at a 25% discount, how much will a buyer pay?",
            choices = listOf(
                "₱550",
                "₱600",
                "₱625",
                "₱200"
            ),
            correctIndex = 1,
            rationale = "25% of ₱800 is ₱200; ₱800 − ₱200 = ₱600.",
            difficulty = QuestionDifficulty.INTERMEDIATE,
            referenceHint = "GE.4 Consumer Math",
            competencyCode = "SS-GEN-65",
            cognitiveLevel = CognitiveLevel.APPLY,
            itemType = "Computation / Data"
        ),
        Question(
            id = "q_ge_math04",
            domainId = "dom_ge_a",
            topicId = "top_ge_sci_math",
            stem = "How much simple interest does ₱10,000 earn in 3 years at an annual rate of 5%?",
            choices = listOf(
                "₱1,000.00",
                "₱500.00",
                "₱1,576.25",
                "₱1,500.00"
            ),
            correctIndex = 3,
            rationale = "Using I = P × r × t: 10,000 × 0.05 × 3 = ₱1,500.",
            difficulty = QuestionDifficulty.INTERMEDIATE,
            referenceHint = "GE.4 Financial Mathematics",
            competencyCode = "SS-GEN-66",
            cognitiveLevel = CognitiveLevel.APPLY,
            itemType = "Computation / Data"
        ),
        Question(
            id = "q_ge_math05",
            domainId = "dom_ge_a",
            topicId = "top_ge_sci_math",
            stem = "A fair six-sided die is rolled once. What is the probability of rolling an even number greater than 2?",
            choices = listOf(
                "1/6",
                "2/3",
                "1/3",
                "1/2"
            ),
            correctIndex = 2,
            rationale = "Even numbers greater than 2 on a six-sided die are 4 and 6 (2 outcomes out of 6), giving 2/6 = 1/3.",
            difficulty = QuestionDifficulty.FOUNDATIONAL,
            referenceHint = "GE.4 Probability",
            competencyCode = "SS-GEN-67",
            cognitiveLevel = CognitiveLevel.REMEMBER,
            itemType = "Direct Question"
        ),
        Question(
            id = "q_ge_math06",
            domainId = "dom_ge_a",
            topicId = "top_ge_sci_math",
            stem = "In logic, what is the truth value of the conditional statement 'If p, then q' when p is TRUE and q is FALSE?",
            choices = listOf(
                "Undetermined value",
                "Tautological form",
                "Logically true",
                "Logically invalid"
            ),
            correctIndex = 3,
            rationale = "An implication (p -> q) is false only when a true premise leads to a false conclusion.",
            difficulty = QuestionDifficulty.INTERMEDIATE,
            referenceHint = "GE.4 Propositional Logic",
            competencyCode = "SS-GEN-68",
            cognitiveLevel = CognitiveLevel.APPLY,
            itemType = "Direct Question"
        ),
        Question(
            id = "q_ge_math07",
            domainId = "dom_ge_a",
            topicId = "top_ge_sci_math",
            stem = "In how many distinct ways can 4 student finalists be seated in a row of 4 chairs on stage?",
            choices = listOf(
                "12",
                "64",
                "24",
                "16"
            ),
            correctIndex = 2,
            rationale = "The number of linear permutations of 4 distinct objects is 4! = 4 × 3 × 2 × 1 = 24.",
            difficulty = QuestionDifficulty.INTERMEDIATE,
            referenceHint = "GE.4 Counting Principles",
            competencyCode = "SS-GEN-69",
            cognitiveLevel = CognitiveLevel.APPLY,
            itemType = "Situational"
        ),
        Question(
            id = "q_ge_math08",
            domainId = "dom_ge_a",
            topicId = "top_ge_sci_math",
            stem = "A rectangular garden is 12 meters long and 8 meters wide. What is its perimeter?",
            choices = listOf(
                "96 m",
                "40 m",
                "32 m",
                "20 m"
            ),
            correctIndex = 1,
            rationale = "Perimeter = 2(length + width) = 2(12 + 8) = 40 meters.",
            difficulty = QuestionDifficulty.FOUNDATIONAL,
            referenceHint = "GE.4 Measurement",
            competencyCode = "SS-GEN-70",
            cognitiveLevel = CognitiveLevel.REMEMBER,
            itemType = "Computation / Data"
        ),
        Question(
            id = "q_ge_math09",
            domainId = "dom_ge_a",
            topicId = "top_ge_sci_math",
            stem = "For the data set {6, 8, 8, 10, 12, 16}, what is the mode?",
            choices = listOf(
                "8.0",
                "10.0",
                "10.5",
                "9.0"
            ),
            correctIndex = 0,
            rationale = "The mode is the value appearing most frequently in the set; 8 appears twice while all others appear once.",
            difficulty = QuestionDifficulty.FOUNDATIONAL,
            referenceHint = "GE.4 Descriptive Statistics",
            competencyCode = "SS-GEN-71",
            cognitiveLevel = CognitiveLevel.REMEMBER,
            itemType = "Direct Question"
        ),
        Question(
            id = "q_ge_math10",
            domainId = "dom_ge_a",
            topicId = "top_ge_sci_math",
            stem = "According to George Polya's four-step problem-solving process, which step comes immediately AFTER devising a plan?",
            choices = listOf(
                "Looking back and checking",
                "Formulating axioms",
                "Carrying out the plan",
                "Understanding the problem"
            ),
            correctIndex = 2,
            rationale = "Polya's four steps in order are: (1) Understand the problem, (2) Devise a plan, (3) Carry out the plan, and (4) Look back.",
            difficulty = QuestionDifficulty.FOUNDATIONAL,
            referenceHint = "GE.4 Problem Solving",
            competencyCode = "SS-GEN-72",
            cognitiveLevel = CognitiveLevel.REMEMBER,
            itemType = "Situational"
        ),
        Question(
            id = "q_ge_math11",
            domainId = "dom_ge_a",
            topicId = "top_ge_sci_math",
            stem = "Which graph is most appropriate for showing how a barangay's annual budget is divided across education, health, infrastructure, and DRRM?",
            choices = listOf(
                "Scatter plot",
                "Pie chart",
                "Histogram",
                "Line graph"
            ),
            correctIndex = 1,
            rationale = "A pie (circle) chart effectively shows proportional parts of a single whole (100% budget).",
            difficulty = QuestionDifficulty.INTERMEDIATE,
            referenceHint = "GE.4 Data Management",
            competencyCode = "SS-GEN-73",
            cognitiveLevel = CognitiveLevel.APPLY,
            itemType = "Situational"
        ),
        Question(
            id = "q_ge_math12",
            domainId = "dom_ge_a",
            topicId = "top_ge_sci_math",
            stem = "If a car travels 180 kilometers at a constant speed of 60 km/h, how long does the trip take?",
            choices = listOf(
                "3.5 hours",
                "2 hours",
                "2.5 hours",
                "3 hours"
            ),
            correctIndex = 3,
            rationale = "Time = Distance / Speed = 180 / 60 = 3 hours.",
            difficulty = QuestionDifficulty.INTERMEDIATE,
            referenceHint = "GE.4 Rate & Ratio",
            competencyCode = "SS-GEN-74",
            cognitiveLevel = CognitiveLevel.APPLY,
            itemType = "Computation / Data"
        ),
        Question(
            id = "q_ge_math13",
            domainId = "dom_ge_a",
            topicId = "top_ge_sci_math",
            stem = "What is the greatest common divisor (GCD) of 36 and 48?",
            choices = listOf(
                "18",
                "6",
                "12",
                "24"
            ),
            correctIndex = 2,
            rationale = "Prime factorizations are 36 = 2^2 × 3^2 and 48 = 2^4 × 3, so their GCD is 2^2 × 3 = 12.",
            difficulty = QuestionDifficulty.FOUNDATIONAL,
            referenceHint = "GE.4 Number Theory",
            competencyCode = "SS-GEN-75",
            cognitiveLevel = CognitiveLevel.REMEMBER,
            itemType = "Direct Question"
        ),
        Question(
            id = "q_ge_math14",
            domainId = "dom_ge_a",
            topicId = "top_ge_sci_math",
            stem = "Two teachers have the same mean exam score of 82, yet Class A has a standard deviation of 3 while Class B has a standard deviation of 12. Which statement is true?",
            choices = listOf(
                "Class B scores are more tightly clustered around the mean",
                "Standard deviation does not measure spread",
                "Class B has a higher median than Class A",
                "Class A scores are more homogeneous and consistent"
            ),
            correctIndex = 3,
            rationale = "A smaller standard deviation (3 vs. 12) indicates that scores in Class A are packed more closely around the mean.",
            difficulty = QuestionDifficulty.INTERMEDIATE,
            referenceHint = "GE.4 Measures of Dispersion",
            competencyCode = "SS-GEN-76",
            cognitiveLevel = CognitiveLevel.APPLY,
            itemType = "Situational"
        ),
        Question(
            id = "q_ge_math15",
            domainId = "dom_ge_a",
            topicId = "top_ge_sci_math",
            stem = "What is the contrapositive of the statement: 'If a citizen votes, then she participates in democracy'?",
            choices = listOf(
                "If she participates in democracy, then a citizen votes.",
                "A citizen votes whenever she participates in a democratic election.",
                "If she does not participate in democracy, then a citizen does not vote.",
                "If a citizen does not vote, then she does not participate in democracy."
            ),
            correctIndex = 2,
            rationale = "The contrapositive of (p -> q) is (~q -> ~p), which is always logically equivalent to the original conditional statement.",
            difficulty = QuestionDifficulty.BOARD_CHALLENGE,
            referenceHint = "GE.4 Mathematical Logic",
            competencyCode = "SS-GEN-77",
            cognitiveLevel = CognitiveLevel.APPLY,
            itemType = "Situational"
        ),

        // Subject 5: Science, Technology & Society (top_ge_science) — 15 items
        Question(
            id = "q_ge_sci01",
            domainId = "dom_ge_a",
            topicId = "top_ge_science",
            stem = "Which cellular organelle is responsible for producing most of a eukaryotic cell's ATP through aerobic cellular respiration?",
            choices = listOf(
                "Golgi apparatus",
                "Lysosome",
                "Mitochondrion",
                "Ribosome"
            ),
            correctIndex = 2,
            rationale = "Mitochondria convert chemical energy from glucose into ATP through the Krebs cycle and oxidative phosphorylation.",
            difficulty = QuestionDifficulty.INTERMEDIATE,
            referenceHint = "GE.5 Cell Biology",
            competencyCode = "SS-GEN-78",
            cognitiveLevel = CognitiveLevel.APPLY,
            itemType = "Best Answer"
        ),
        Question(
            id = "q_ge_sci02",
            domainId = "dom_ge_a",
            topicId = "top_ge_science",
            stem = "In an ecosystem food pyramid, why is only roughly 10% of energy passed from one trophic level to the next?",
            choices = listOf(
                "Decomposers consume primary consumers during daytime",
                "Herbivores photosynthesize the remaining ninety percent",
                "Producers absorb solar energy without metabolic conversion",
                "Most energy goes to metabolism or escapes as body heat"
            ),
            correctIndex = 3,
            rationale = "Under the 10% rule and the Second Law of Thermodynamics, organisms expend most energy on life processes and dissipate heat.",
            difficulty = QuestionDifficulty.BOARD_CHALLENGE,
            referenceHint = "GE.5 Ecology",
            competencyCode = "SS-GEN-79",
            cognitiveLevel = CognitiveLevel.ANALYZE,
            itemType = "Computation / Data"
        ),
        Question(
            id = "q_ge_sci03",
            domainId = "dom_ge_a",
            topicId = "top_ge_science",
            stem = "Which Filipino scientist and National Scientist invented a bamboo medical incubator and pioneered pediatric infectious disease research in the Philippines?",
            choices = listOf(
                "Dr. Eduardo Quisumbing",
                "Dr. Fe del Mundo",
                "Dr. Julian Banzon",
                "Dr. Gavino Trono"
            ),
            correctIndex = 1,
            rationale = "Dr. Fe del Mundo founded the first pediatric hospital in the Philippines and designed a low-cost bamboo incubator for rural areas.",
            difficulty = QuestionDifficulty.FOUNDATIONAL,
            referenceHint = "GE.5 Philippine S&T",
            competencyCode = "SS-GEN-80",
            cognitiveLevel = CognitiveLevel.REMEMBER,
            itemType = "Direct Question"
        ),
        Question(
            id = "q_ge_sci04",
            domainId = "dom_ge_a",
            topicId = "top_ge_science",
            stem = "What process turns liquid water from oceans and rivers into water vapor in the hydrologic cycle?",
            choices = listOf(
                "Condensation",
                "Infiltration",
                "Evaporation",
                "Precipitation"
            ),
            correctIndex = 2,
            rationale = "Solar heating drives evaporation, changing surface liquid water into atmospheric water vapor.",
            difficulty = QuestionDifficulty.FOUNDATIONAL,
            referenceHint = "GE.5 Earth Science",
            competencyCode = "SS-GEN-81",
            cognitiveLevel = CognitiveLevel.REMEMBER,
            itemType = "Direct Question"
        ),
        Question(
            id = "q_ge_sci05",
            domainId = "dom_ge_a",
            topicId = "top_ge_science",
            stem = "Which greenhouse gas is most strongly linked to fossil fuel combustion and long-term anthropogenic global warming?",
            choices = listOf(
                "Carbon dioxide (CO2)",
                "Neon gas (Ne)",
                "Nitrogen gas (N2)",
                "Argon gas (Ar)"
            ),
            correctIndex = 0,
            rationale = "Carbon dioxide released by coal, oil, and gas combustion traps outgoing infrared heat and drives modern global warming.",
            difficulty = QuestionDifficulty.FOUNDATIONAL,
            referenceHint = "GE.5 Climate Science",
            competencyCode = "SS-GEN-82",
            cognitiveLevel = CognitiveLevel.REMEMBER,
            itemType = "Best Answer"
        ),
        Question(
            id = "q_ge_sci06",
            domainId = "dom_ge_a",
            topicId = "top_ge_science",
            stem = "Which renewable energy source contributes a major share of baseload clean electricity in volcanic regions of the Philippines like Leyte and Albay?",
            choices = listOf(
                "Nuclear fission",
                "Tidal ocean power",
                "Diesel generation",
                "Geothermal power"
            ),
            correctIndex = 3,
            rationale = "Situated along the Pacific Ring of Fire, the Philippines harnesses abundant underground steam for geothermal electricity.",
            difficulty = QuestionDifficulty.FOUNDATIONAL,
            referenceHint = "GE.5 Energy & Environment",
            competencyCode = "SS-GEN-83",
            cognitiveLevel = CognitiveLevel.REMEMBER,
            itemType = "Direct Question"
        ),
        Question(
            id = "q_ge_sci07",
            domainId = "dom_ge_a",
            topicId = "top_ge_science",
            stem = "When two living species benefit mutually—such as nitrogen-fixing Rhizobium bacteria living in legume root nodules—the relationship is:",
            choices = listOf(
                "Mutualism",
                "Commensalism",
                "Parasitism",
                "Predation"
            ),
            correctIndex = 0,
            rationale = "In mutualism, both interacting species gain fitness benefits: bacteria obtain sugars while the plant receives usable nitrogen.",
            difficulty = QuestionDifficulty.INTERMEDIATE,
            referenceHint = "GE.5 Ecological Interactions",
            competencyCode = "SS-GEN-84",
            cognitiveLevel = CognitiveLevel.APPLY,
            itemType = "Incomplete Statement"
        ),
        Question(
            id = "q_ge_sci08",
            domainId = "dom_ge_a",
            topicId = "top_ge_science",
            stem = "Which chemical change occurs in the examples below?",
            choices = listOf(
                "Melting an ice cube in sunlight",
                "Cutting paper into confetti",
                "Dissolving salt in warm water",
                "Iron gate rusting in humid coastal air"
            ),
            correctIndex = 3,
            rationale = "Rusting is oxidation—a chemical reaction between iron, oxygen, and moisture producing a new compound (iron oxide).",
            difficulty = QuestionDifficulty.FOUNDATIONAL,
            referenceHint = "GE.5 Matter & Chemistry",
            competencyCode = "SS-GEN-85",
            cognitiveLevel = CognitiveLevel.REMEMBER,
            itemType = "Direct Question"
        ),
        Question(
            id = "q_ge_sci09",
            domainId = "dom_ge_a",
            topicId = "top_ge_science",
            stem = "In a controlled scientific experiment testing whether a fertilizer speeds plant growth, what is the independent variable?",
            choices = listOf(
                "Specific species of plant seed chosen",
                "Presence or dosage of soil treatment",
                "Height of the plants measured weekly",
                "Sunlight hours kept uniform across pots"
            ),
            correctIndex = 1,
            rationale = "The independent variable is the factor intentionally manipulated by the researcher—here, fertilizer treatment.",
            difficulty = QuestionDifficulty.INTERMEDIATE,
            referenceHint = "GE.5 Scientific Inquiry",
            competencyCode = "SS-GEN-86",
            cognitiveLevel = CognitiveLevel.APPLY,
            itemType = "Direct Question"
        ),
        Question(
            id = "q_ge_sci10",
            domainId = "dom_ge_a",
            topicId = "top_ge_science",
            stem = "What international treaty successfully phased out ozone-depleting chlorofluorocarbons (CFCs)?",
            choices = listOf(
                "Montreal Protocol",
                "Kyoto Protocol",
                "Treaty of Tordesillas",
                "Basel Convention"
            ),
            correctIndex = 0,
            rationale = "Adopted in 1987, the Montreal Protocol on Substances that Deplete the Ozone Layer phased out CFCs globally.",
            difficulty = QuestionDifficulty.FOUNDATIONAL,
            referenceHint = "GE.5 Environmental Policy",
            competencyCode = "SS-GEN-87",
            cognitiveLevel = CognitiveLevel.REMEMBER,
            itemType = "Direct Question"
        ),
        Question(
            id = "q_ge_sci11",
            domainId = "dom_ge_a",
            topicId = "top_ge_science",
            stem = "Which subatomic particle determines the atomic number and chemical identity of an element?",
            choices = listOf(
                "Atomic proton",
                "Valence electron",
                "Nuclear positron",
                "Atomic neutron"
            ),
            correctIndex = 0,
            rationale = "The atomic number equals the number of protons in the nucleus, uniquely defining each chemical element.",
            difficulty = QuestionDifficulty.FOUNDATIONAL,
            referenceHint = "GE.5 Atomic Structure",
            competencyCode = "SS-GEN-88",
            cognitiveLevel = CognitiveLevel.REMEMBER,
            itemType = "Direct Question"
        ),
        Question(
            id = "q_ge_sci12",
            domainId = "dom_ge_a",
            topicId = "top_ge_science",
            stem = "Who is the Filipino marine biologist named National Scientist for establishing community-managed coral reef sanctuaries across the Visayas?",
            choices = listOf(
                "Dr. Bienvenido Nebres",
                "Dr. Gregorio Zara",
                "Dr. Angel Alcala",
                "Dr. Clara Lim-Sylianco"
            ),
            correctIndex = 2,
            rationale = "Dr. Angel Alcala pioneered no-take marine protected areas (like Apo Island) to restore Philippine fisheries and coral reefs.",
            difficulty = QuestionDifficulty.INTERMEDIATE,
            referenceHint = "GE.5 Philippine S&T",
            competencyCode = "SS-GEN-89",
            cognitiveLevel = CognitiveLevel.REMEMBER,
            itemType = "Direct Question"
        ),
        Question(
            id = "q_ge_sci13",
            domainId = "dom_ge_a",
            topicId = "top_ge_science",
            stem = "In Newtonian mechanics, why do passengers lurch forward when a jeepney brakes suddenly?",
            choices = listOf(
                "Gravitational slingshot pull",
                "Conservation of thermal energy",
                "Electrostatic charge repulsion",
                "Inertia (Newton's First Law)"
            ),
            correctIndex = 3,
            rationale = "Newton's First Law states that an object in motion tends to remain in motion at constant velocity unless acted upon by a net external force.",
            difficulty = QuestionDifficulty.INTERMEDIATE,
            referenceHint = "GE.5 Physics",
            competencyCode = "SS-GEN-90",
            cognitiveLevel = CognitiveLevel.ANALYZE,
            itemType = "Situational"
        ),
        Question(
            id = "q_ge_sci14",
            domainId = "dom_ge_a",
            topicId = "top_ge_science",
            stem = "In DNA base pairing, adenine (A) always pairs with thymine (T), and cytosine (C) pairs with:",
            choices = listOf(
                "Guanine (G)",
                "Adenine (A)",
                "Thymine (T)",
                "Uracil (U)"
            ),
            correctIndex = 0,
            rationale = "Complementary DNA strands pair A-T and C-G via hydrogen bonds; uracil replaces thymine in RNA.",
            difficulty = QuestionDifficulty.FOUNDATIONAL,
            referenceHint = "GE.5 Genetics",
            competencyCode = "SS-GEN-91",
            cognitiveLevel = CognitiveLevel.REMEMBER,
            itemType = "Incomplete Statement"
        ),
        Question(
            id = "q_ge_sci15",
            domainId = "dom_ge_a",
            topicId = "top_ge_science",
            stem = "Which Philippine statute mandates source segregation, composting, and barangay materials recovery facilities to reduce landfill refuse?",
            choices = listOf(
                "RA 7586 (NIPAS Law)",
                "RA 9003 (Waste Mgmt Act)",
                "RA 8749 (Clean Air Act)",
                "RA 9275 (Clean Water Act)"
            ),
            correctIndex = 1,
            rationale = "RA 9003 (Ecological Solid Waste Management Act of 2000) requires waste segregation, composting, and barangay Materials Recovery Facilities.",
            difficulty = QuestionDifficulty.INTERMEDIATE,
            referenceHint = "GE.5 STS & Law",
            competencyCode = "SS-GEN-92",
            cognitiveLevel = CognitiveLevel.REMEMBER,
            itemType = "Direct Question"
        ),

        // Subject 6: Readings in Philippine History (top_ge_ph_history) — 15 items
        Question(
            id = "q_ge_his01",
            domainId = "dom_ge_b",
            topicId = "top_ge_ph_history",
            stem = "Why is Antonio Pigafetta's 'First Voyage Around the World' considered a primary source for 1521 Philippine-European contact?",
            choices = listOf(
                "It consists mainly of unverified colonial oral folklore",
                "It was compiled by Spanish historians two centuries later",
                "It is a modern university textbook historical synthesis",
                "He sailed with Magellan and wrote firsthand observations"
            ),
            correctIndex = 3,
            rationale = "Pigafetta served as Magellan's chronicler and kept contemporaneous eyewitness journals of Visayan societies and the 1521 mass.",
            difficulty = QuestionDifficulty.INTERMEDIATE,
            referenceHint = "GE.6 Readings in PH History",
            competencyCode = "GE-PH-01",
            cognitiveLevel = CognitiveLevel.ANALYZE,
            itemType = "Direct Question"
        ),
        Question(
            id = "q_ge_his02",
            domainId = "dom_ge_b",
            topicId = "top_ge_ph_history",
            stem = "Checking the age of ink, paper watermark, and handwriting style of an alleged 16th-century manuscript falls under which type of historical criticism?",
            choices = listOf(
                "Historical presentism",
                "Hermeneutic inference",
                "External criticism",
                "Internal criticism"
            ),
            correctIndex = 2,
            rationale = "External criticism verifies the physical authenticity and origin of a historical document before its contents are interpreted.",
            difficulty = QuestionDifficulty.FOUNDATIONAL,
            referenceHint = "GE.6 Historical Method",
            competencyCode = "GE-PH-02",
            cognitiveLevel = CognitiveLevel.REMEMBER,
            itemType = "Direct Question"
        ),
        Question(
            id = "q_ge_his03",
            domainId = "dom_ge_b",
            topicId = "top_ge_ph_history",
            stem = "In 1968, historian William Henry Scott exposed which purported pre-colonial legal code as a 20th-century forgery?",
            choices = listOf(
                "The Kartilya ng Katipunan",
                "The Code of Kalantiaw",
                "The Laws of Maragtas",
                "The Pact of Biak-na-Bato"
            ),
            correctIndex = 1,
            rationale = "Scott proved in his doctoral study that Jose Marco's 'Code of Kalantiaw' lacked authentic 15th-century historical provenance.",
            difficulty = QuestionDifficulty.INTERMEDIATE,
            referenceHint = "GE.6 Historiography",
            competencyCode = "GE-PH-03",
            cognitiveLevel = CognitiveLevel.REMEMBER,
            itemType = "Direct Question"
        ),
        Question(
            id = "q_ge_his04",
            domainId = "dom_ge_b",
            topicId = "top_ge_ph_history",
            stem = "Which primary document authored by the 'Brains of the Revolution' served as the moral guidebook for 1892 secret-society recruits, affirming human equality regardless of skin color or wealth?",
            choices = listOf(
                "Kartilya ng Katipunan",
                "La Solidaridad",
                "El Verdadero Decalogo",
                "Acta de Tejeros"
            ),
            correctIndex = 0,
            rationale = "Jacinto's 'Kartilya ng Katipunan' set out 14 ethical teachings emphasizing honor, equality, and defense of the oppressed.",
            difficulty = QuestionDifficulty.FOUNDATIONAL,
            referenceHint = "GE.6 1896 Revolution",
            competencyCode = "GE-PH-04",
            cognitiveLevel = CognitiveLevel.REMEMBER,
            itemType = "Direct Question"
        ),
        Question(
            id = "q_ge_his05",
            domainId = "dom_ge_b",
            topicId = "top_ge_ph_history",
            stem = "What landmark 900 CE bronze-like artifact discovered along the Lumban River proved pre-colonial Luzon communities practiced Sanskrit-influenced legal literacy and regional trade?",
            choices = listOf(
                "Manunggul Burial Jar",
                "Laguna Copperplate Inscription",
                "Butuan Silver Paleograph",
                "Calatagan Earthen Pot"
            ),
            correctIndex = 1,
            rationale = "Dated Saka 822 (900 CE), the Laguna Copperplate Inscription records a debt acquittal connecting Tondo, Pila, and Medang (Java).",
            difficulty = QuestionDifficulty.FOUNDATIONAL,
            referenceHint = "GE.6 Pre-Colonial Sources",
            competencyCode = "GE-PH-05",
            cognitiveLevel = CognitiveLevel.REMEMBER,
            itemType = "Direct Question"
        ),
        Question(
            id = "q_ge_his06",
            domainId = "dom_ge_b",
            topicId = "top_ge_ph_history",
            stem = "According to the National Historical Commission of the Philippines (NHCP), where did the First Easter Sunday Mass in the Philippines (March 31, 1521) take place?",
            choices = listOf(
                "Limasawa, Southern Leyte",
                "Manila Bay Coastline",
                "Mactan Island, Cebu",
                "Homonhon Island, Samar"
            ),
            correctIndex = 0,
            rationale = "Multiple NHCP panels reaffirmed Pigafetta's coordinates and Albo's logbook placing Mazaua (First Mass) at Limasawa Island.",
            difficulty = QuestionDifficulty.FOUNDATIONAL,
            referenceHint = "GE.6 Historical Controversies",
            competencyCode = "GE-PH-06",
            cognitiveLevel = CognitiveLevel.REMEMBER,
            itemType = "Direct Question"
        ),
        Question(
            id = "q_ge_his07",
            domainId = "dom_ge_b",
            topicId = "top_ge_ph_history",
            stem = "How did the 1872 Cavite Mutiny and the execution of Gomburza shape Philippine nationalism?",
            choices = listOf(
                "It ended the Manila-Acapulco Galleon Trade route",
                "It awakened secular clergy and inspired Ilustrados",
                "It transferred Luzon to British colonial governance",
                "It halted reformist essays written abroad"
            ),
            correctIndex = 1,
            rationale = "The martyrdom of Fathers Gomez, Burgos, and Zamora catalyzed Filipino nationalist consciousness and led Rizal to dedicate 'El Filibusterismo' to them.",
            difficulty = QuestionDifficulty.FOUNDATIONAL,
            referenceHint = "GE.6 Nationalism",
            competencyCode = "GE-PH-07",
            cognitiveLevel = CognitiveLevel.REMEMBER,
            itemType = "Direct Question"
        ),
        Question(
            id = "q_ge_his08",
            domainId = "dom_ge_b",
            topicId = "top_ge_ph_history",
            stem = "Who drafted the 'Act of Proclamation of Independence of the Filipino People' read at Kawit, Cavite on June 12, 1898?",
            choices = listOf(
                "Felipe G. Calderon",
                "Ambrosio R. Bautista",
                "Apolinario Mabini",
                "Pedro A. Paterno"
            ),
            correctIndex = 1,
            rationale = "Ambrosio Rianzares Bautista wrote and read the Acta de la Proclamacion de Independencia; Felipe Calderon drafted the Malolos Constitution.",
            difficulty = QuestionDifficulty.INTERMEDIATE,
            referenceHint = "GE.6 Independence",
            competencyCode = "GE-PH-08",
            cognitiveLevel = CognitiveLevel.REMEMBER,
            itemType = "Direct Question"
        ),
        Question(
            id = "q_ge_his09",
            domainId = "dom_ge_b",
            topicId = "top_ge_ph_history",
            stem = "Which Philippine Constitution established a unicameral Batasang Pambansa under a modified parliamentary system?",
            choices = listOf(
                "1899 Malolos Constitution",
                "1935 Constitution",
                "1973 Constitution",
                "1987 Constitution"
            ),
            correctIndex = 2,
            rationale = "The 1973 Constitution shifted government structure to a parliamentary-style system with a Prime Minister and Batasang Pambansa.",
            difficulty = QuestionDifficulty.FOUNDATIONAL,
            referenceHint = "GE.6 Constitutional History",
            competencyCode = "GE-PH-09",
            cognitiveLevel = CognitiveLevel.REMEMBER,
            itemType = "Direct Question"
        ),
        Question(
            id = "q_ge_his10",
            domainId = "dom_ge_b",
            topicId = "top_ge_ph_history",
            stem = "Which 1988 agrarian reform law expanded land redistribution to all public and private agricultural lands regardless of crop?",
            choices = listOf(
                "Payne-Aldrich Act",
                "RA 3844 (Land Code)",
                "PD 27 (Tenant Act)",
                "RA 6657 (CARL 1988)"
            ),
            correctIndex = 3,
            rationale = "Republic Act 6657 (Comprehensive Agrarian Reform Law of 1988) covered all agricultural lands, widening PD 27's rice/corn scope.",
            difficulty = QuestionDifficulty.INTERMEDIATE,
            referenceHint = "GE.6 Agrarian Reform",
            competencyCode = "GE-PH-10",
            cognitiveLevel = CognitiveLevel.REMEMBER,
            itemType = "Direct Question"
        ),
        Question(
            id = "q_ge_his11",
            domainId = "dom_ge_b",
            topicId = "top_ge_ph_history",
            stem = "What event in August 1896 marked the open defiance of Katipuneros tearing their cedulas personales to launch the Revolution?",
            choices = listOf(
                "Cry of Pugad Lawin",
                "Pact of Biak-na-Bato",
                "Tejeros Convention",
                "Battle of Tirad Pass"
            ),
            correctIndex = 0,
            rationale = "Tearing cedulas (colonial residence tax certificates) symbolized breaking allegiance to Spanish rule at the start of the 1896 Revolution.",
            difficulty = QuestionDifficulty.FOUNDATIONAL,
            referenceHint = "GE.6 1896 Revolution",
            competencyCode = "GE-PH-11",
            cognitiveLevel = CognitiveLevel.REMEMBER,
            itemType = "Direct Question"
        ),
        Question(
            id = "q_ge_his12",
            domainId = "dom_ge_b",
            topicId = "top_ge_ph_history",
            stem = "Who led the longest anti-Spanish revolt in Philippine history (85 years in Bohol, 1744–1829)?",
            choices = listOf(
                "Diego Silang",
                "Babaylan Tamblot",
                "Francisco Dagohoy",
                "Hermano Pule"
            ),
            correctIndex = 2,
            rationale = "Francisco Dagohoy launched the Bohol rebellion in 1744 after a Spanish friar denied his brother a Christian burial.",
            difficulty = QuestionDifficulty.FOUNDATIONAL,
            referenceHint = "GE.6 Early Revolts",
            competencyCode = "GE-PH-12",
            cognitiveLevel = CognitiveLevel.REMEMBER,
            itemType = "Direct Question"
        ),
        Question(
            id = "q_ge_his13",
            domainId = "dom_ge_b",
            topicId = "top_ge_ph_history",
            stem = "Which 1934 U.S. law established the 10-year Philippine Commonwealth transition toward full independence on July 4, 1946?",
            choices = listOf(
                "Hare-Hawes-Cutting Act",
                "Tydings-McDuffie Act",
                "Jones Law of 1916",
                "Philippine Organic Act of 1902"
            ),
            correctIndex = 1,
            rationale = "Secured by Manuel L. Quezon's mission, the Tydings-McDuffie Act (1934) provided for drafting the 1935 Constitution and the Commonwealth.",
            difficulty = QuestionDifficulty.FOUNDATIONAL,
            referenceHint = "GE.6 American Period",
            competencyCode = "GE-PH-13",
            cognitiveLevel = CognitiveLevel.REMEMBER,
            itemType = "Direct Question"
        ),
        Question(
            id = "q_ge_his14",
            domainId = "dom_ge_b",
            topicId = "top_ge_ph_history",
            stem = "Under the 1987 Constitution, what principle guarantees that no Filipino citizen's property or liberty may be taken without notice and fair hearing?",
            choices = listOf(
                "Eminent domain",
                "Due process of law",
                "Police power",
                "Sovereign immunity"
            ),
            correctIndex = 1,
            rationale = "Article III, Section 1 guarantees due process and equal protection of the laws against arbitrary deprivation of life, liberty, or property.",
            difficulty = QuestionDifficulty.INTERMEDIATE,
            referenceHint = "GE.6 1987 Constitution",
            competencyCode = "GE-PH-14",
            cognitiveLevel = CognitiveLevel.UNDERSTAND,
            itemType = "Direct Question"
        ),
        Question(
            id = "q_ge_his15",
            domainId = "dom_ge_b",
            topicId = "top_ge_ph_history",
            stem = "During the 1986 EDSA People Power Revolution, millions of Filipinos peacefully restored democracy using non-violent civil resistance along which avenue?",
            choices = listOf(
                "Epifanio de los Santos",
                "Commonwealth Avenue",
                "Taft Avenue Manila",
                "Roxas Boulevard"
            ),
            correctIndex = 0,
            rationale = "Citizens linked arms along Epifanio de los Santos Avenue (EDSA) from February 22–25, 1986, ending the Marcos dictatorship peacefully.",
            difficulty = QuestionDifficulty.INTERMEDIATE,
            referenceHint = "GE.6 Contemporary PH History",
            competencyCode = "GE-PH-15",
            cognitiveLevel = CognitiveLevel.APPLY,
            itemType = "Direct Question"
        )
    )
}
