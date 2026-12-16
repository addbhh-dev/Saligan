package com.example.data.content

import com.example.domain.model.CommonlyConfusedEntry
import com.example.domain.model.CommonlyConfusedTryIt
import com.example.domain.model.FlashcardItem
import com.example.domain.model.HighYieldTipItem
import com.example.domain.model.KeyTerm
import com.example.domain.model.LessonSourceClaim
import com.example.domain.model.MythFactItem
import com.example.domain.model.RichLessonContent
import com.example.domain.model.RichLessonSection
import com.example.domain.model.RichQuickCheck
import com.example.domain.model.RichSectionType
import com.example.domain.model.SituationalTrap
import com.example.domain.model.UnitKeyFactsTable

object DeepResearchGenEdData {
    val supplements: List<DeepTopicSupplement> = listOf(
        DeepTopicSupplement(
            topicId = "top_ge_comm_lit",
            estimatedMinutes = 18,
            extraTerms = listOf(
                KeyTerm("Field of Experience", "Wilbur Schramm's shared linguistic, cultural, and experiential overlap required for accurate decoding."),
                KeyTerm("Semantic Noise", "Misunderstanding caused by ambiguous diction, unfamiliar jargon, or multiple word denotations."),
                KeyTerm("Halliday's Pragmatics", "Context-sensitive register choices balancing Field (topic), Tenor (relationship), and Mode (channel).")
            ),
            extraBoardTips = listOf(
                "Separate noise types by locus: Physical (static/traffic), Physiological (fatigue/hearing loss), Psychological (bias/anxiety), Semantic (ambiguous terms).",
                "In academic and board-level English stems, prefer cohesive logical transitions and active agency unless objectivity requires passive voice."
            ),
            richContent = RichLessonContent(
                topicId = "top_ge_comm_lit",
                part = "GE-A",
                learningOutcome = "Diagnose communication breakdowns by model, noise locus, register shift, and rhetorical soundness in academic and civic contexts.",
                hook = "Why can two fluent speakers using grammatically flawless English still talk completely past each other? Because grammar governs syntax, whereas communication fails at shared context, power tenor, and unexamined noise.",
                objectives = listOf(
                    "Contrast linear, interactive, and transactional models by feedback latency and mutual role simultaneity.",
                    "Classify communication barriers accurately across semantic, psychological, physiological, and physical loci.",
                    "Select the appropriate Joos speech register and Aristotelian proof for diverse classroom and public audiences."
                ),
                sections = listOf(
                    RichLessonSection(
                        type = RichSectionType.DEFINE,
                        heading = "Structural Architecture of Communication Models & Noise",
                        paragraphs = listOf(
                            "Every communication act transforms an encoded intention across a channel toward a receiver's interpretive frame, yet models differ fundamentally in how they treat causality. Linear models (Aristotle, Shannon-Weaver, Lasswell) model transmission as one-way cause and effect—ideal for mass broadcast analysis but blind to simultaneous listener cues. Interactive models (Wilbur Schramm) introduce delayed feedback loops and a shared 'Field of Experience,' proving that message fidelity scales directly with cultural and lexical overlap.",
                            "Transactional models (Barnlund) replace the sender/receiver binary with simultaneous communicators who co-construct meaning verbally and nonverbally in real time. Within this system, noise is never generic static: physical noise lives in the external environment, physiological noise in bodily impairment, psychological noise in cognitive bias or emotional distress, and semantic noise inside contested word meanings."
                        ),
                        example = "A principal gives a DepEd memo using acronyms ('LAC', 'MOOE', 'IPCRF') to newly hired fresh graduates. Nothing is wrong with audio volume (no physical noise); the breakdown is semantic noise amplified by a mismatch in Schramm's Field of Experience.",
                        quickCheck = RichQuickCheck(
                            question = "A student refuses to listen to a lecture on climate change because she strongly dislikes the speaker's tone toward her hometown. Which noise dominates?",
                            answer = "Psychological noise—prejudice and emotional defensiveness interfere with decoding before the content is even evaluated."
                        )
                    ),
                    RichLessonSection(
                        type = RichSectionType.EXPLAIN,
                        heading = "How Register Shifts & Rhetorical Proofs Drive Persuasion",
                        paragraphs = listOf(
                            "Martin Joos' five registers (Frozen, Formal, Consultative, Casual, Intimate) operate along two axes: social distance and degree of shared presupposition. Frozen register removes improvisation because legal legitimacy depends on verbatim stability (oaths, constitutions). Consultative register expects continuous listener back-channeling ('uh-huh', clarifying questions), making it the default register for teacher-student conferences and clinical intake.",
                            "Persuasive discourse integrates Aristotle's Ethos (earned credibility and goodwill), Pathos (values and felt urgency), and Logos (valid inference from evidence). Analytical failures arise when speakers substitute Pathos for Logos (ad misericordiam) or fake Ethos via credentials unrelated to the claim (appeal to false authority)."
                        ),
                        example = "Moving from 'Section 1, Article XIV mandates...' (Frozen) to 'Notice how the clause protects local languages as auxiliary media' (Consultative) keeps legal authority intact while enabling classroom comprehension.",
                        quickCheck = RichQuickCheck(
                            question = "Why is a parent-teacher conference classified as Consultative rather than Formal?",
                            answer = "Because it relies on two-way diagnostic dialogue, mutual turn-taking, and real-time clarification rather than one-way prepared monologue."
                        )
                    ),
                    RichLessonSection(
                        type = RichSectionType.DISCUSS,
                        heading = "Intercultural Pragmatics: High-Context vs. Low-Context Logic",
                        paragraphs = listOf(
                            "Edward T. Hall's distinction between high-context (implicit, relationship-anchored, face-preserving) and low-context (explicit, rule-bound, direct) cultures explains why Philippine 'pakikiramdam' and indirect refusals can confuse literal Western rubrics. Neither style is defective; competence means code-switching intentionally without losing ethical clarity.",
                            "In multimodal and digital writing, credibility requires verifying primary claims against lateral sources, separating descriptive data from evaluative framing, and avoiding false dichotomy or hasty generalization."
                        ),
                        example = "When a Filipino student says 'Susubukan ko po' with downward gaze, a purely low-context reading hears commitment; a culturally attuned teacher reads polite hesitation requiring supportive scaffolding."
                    ),
                    RichLessonSection(
                        type = RichSectionType.SYNTHESIZE,
                        heading = "Diagnostic Decision Matrix for Purposive Communication",
                        paragraphs = listOf(
                            "Step 1: Identify whether the stem tests transmission mechanics (Model), barrier locus (Noise), social distance (Register), or persuasion validity (Proof/Fallacy). Step 2: Match verbatim cues—simultaneous nonverbal cues point to Transactional; unfamiliar terminology points to Semantic noise; mutually interactive guidance points to Consultative register."
                        ),
                        example = "Board cue: 'Simultaneous encoding and decoding with shared environment' = Barnlund Transactional Model; 'Field of Experience' = Schramm."
                    )
                ),
                commonlyConfused = listOf(
                    CommonlyConfusedEntry(
                        topicId = "top_ge_comm_lit",
                        confusion = "Semantic Noise vs. Psychological Noise",
                        whyRightAnswerIsRight = "Semantic noise is triggered by the words/symbols themselves (jargon, regional idioms, ambiguous phrasing), whereas psychological noise originates inside the listener's attitudes, anger, anxiety, or preconceived bias.",
                        tryIt = CommonlyConfusedTryIt(
                            stem = "During an orientation, a speaker uses the legal phrase 'mutatis mutandis' and several parents miss the policy exception. Which barrier occurred?",
                            choices = listOf(
                                "Psychological noise",
                                "Semantic noise",
                                "Physiological noise",
                                "Physical channel failure"
                            ),
                            answerIndex = 1,
                            rationales = listOf(
                                "There is no emotional prejudice or distraction in the listeners.",
                                "Correct: unfamiliar Latin legal jargon directly distorted symbol decoding.",
                                "No sensory or bodily impairment was involved.",
                                "The room acoustics and channel transmission were intact."
                            )
                        )
                    )
                ),
                myths = listOf(
                    MythFactItem(
                        statement = "Communication is successful whenever the sender speaks clearly and grammatically.",
                        isMyth = true,
                        explanation = "Clear encoding is insufficient if noise, mismatch in Field of Experience, or inappropriate register distorts decoding."
                    ),
                    MythFactItem(
                        statement = "Nonverbal cues often outweigh literal words when the two contradict.",
                        isMyth = false,
                        explanation = "Meta-communication cues (tone, posture, proxemics) signal authentic affective stance and frame how literal words are interpreted."
                    )
                ),
                traps = listOf(
                    SituationalTrap(
                        scenario = "A teacher addresses students in a lively workshop using structured Q&A and immediate follow-up prompts. Students interrupt to clarify terms.",
                        temptingChoice = "Formal register",
                        whyWrong = "Formal register (like graduation addresses) resists interruption and lacks spontaneous listener back-channeling.",
                        cue = "Two-way professional interaction with real-time clarification",
                        bestResponse = "Consultative register"
                    )
                ),
                unitKeyFacts = UnitKeyFactsTable(
                    title = "Communication Models & Registers Matrix",
                    headers = listOf("Concept", "Defining Mechanism", "Board Cue"),
                    rows = listOf(
                        listOf("Shannon-Weaver", "Linear signal + channel noise", "Telephone/radio engineering metaphor"),
                        listOf("Schramm", "Interactive + Field of Experience", "Overlapping background knowledge"),
                        listOf("Barnlund", "Transactional simultaneous cues", "Mutual real-time encoding/decoding"),
                        listOf("Consultative", "Professional two-way dialogue", "Doctor-patient or teacher-student Q&A")
                    )
                ),
                keyPoints = listOf(
                    "Identify noise by source: environment (physical), body (physiological), mind/emotion (psychological), symbol/wording (semantic).",
                    "Aristotle's Ethos-Pathos-Logos balance requires evidence (Logos) before emotional appeal.",
                    "Joos' 5 registers hinge on mutability and listener feedback."
                ),
                mnemonic = "SPPS Noise Check: Sound (Physical), Pulse/Body (Physiological), Prejudice (Psychological), Symbols (Semantic).",
                sources = listOf(
                    LessonSourceClaim("Schramm introduced 'Field of Experience' to explain shared meaning limits.", "Schramm, W. (1954). How Communication Works."),
                    LessonSourceClaim("Joos categorized five English style levels from Frozen to Intimate.", "Joos, M. (1967). The Five Clocks.")
                )
            )
        ),

        DeepTopicSupplement(
            topicId = "top_ge_filipino",
            estimatedMinutes = 18,
            extraTerms = listOf(
                KeyTerm("Ponemang Suprasegmental", "Katangiang tunog gaya ng diin, tono, at antala na nakapagpapabago ng kahulugan kahit pareho ang baybay."),
                KeyTerm("Alomorp", "Pagbabagong anyo ng panlaping morpema batay sa kasunod na tunog (hal. pang-, pam-, pan-)."),
                KeyTerm("Pambansang Lingua Franca", "Wikang nag-uugnay sa iba't ibang rehiyon; pinagtibay ng 1987 Konstitusyon Art. XIV Sek. 6.")
            ),
            extraBoardTips = listOf(
                "Sa asimilasyong ganap, nawawala ang unang ponema ng salitang-ugat (hal. pang + tali -> panali), samantalang sa di-ganap nananatili ito (pang + bansa -> pambansa).",
                "Ihiwalay ang Pokus ng Pandiwa sa Kaganapan: ang pokus ay nakasalalay sa paksang may panandang 'ang/si'."
            ),
            richContent = RichLessonContent(
                topicId = "top_ge_filipino",
                part = "GE-A",
                learningOutcome = "Analyze Filipino phonology, morphophonemic shifts, language varieties, and syntactic focus to resolve grammar and discourse problems logically.",
                hook = "Bakit nag-iiba ang kahulugan ng 'Hindi ako ang pumatay' at 'Hindi, ako ang pumatay' gayong iisa lamang ang mga titik? Dahil sa suprasegmental na antala na nagtatakda ng lohika ng pangungusap.",
                objectives = listOf(
                    "Matukoy ang epekto ng diin, tono, at antala sa kahulugan ng salita at pangungusap.",
                    "Maipaliwanag ang tuntunin sa pagbabagong morpoponemiko (asimilasyon, pagpapalit ng ponema, metatesis).",
                    "Maiugnay ang ebolusyon ng Wikang Pambansa mula 1935 hanggang 1987 Konstitusyon at RA 7104."
                ),
                sections = listOf(
                    RichLessonSection(
                        type = RichSectionType.DEFINE,
                        heading = "Ponolohiya, Suprasegmental at Morpoponemikong Tuntunin",
                        paragraphs = listOf(
                            "Sa estruktura ng Filipino, ang ponema ang pinakamaliit na makabuluhang yunit ng tunog. Hindi sapat ang segmental na katinig at patinig: binabago ng diin (stress), tono/intonasyon, at antala/hinto ang semantikong kahulugan. Halimbawa, ang /BU.hay/ (kapalaran/existence) ay pangngalan, samantalang ang /bu.HAY/ (may hininga) ay pang-uri.",
                            "Sa morpolohiya, hindi basta dinidikit ang panlapi sa salitang-ugat; dumaraan ito sa pagbabagong morpoponemiko upang umangkop sa punto ng artikulasyon. Nagiging 'pam-' ang 'pang-' bago ang /p, b/ (pambayan), 'pan-' bago ang /d, l, r, s, t/ (pansulat), at nananatiling 'pang-' sa iba pang katinig at patinig."
                        ),
                        example = "Asimilasyong di-ganap: pang + bansa = pambansa (nanatili ang /b/). Asimilasyong ganap: pang + pukaw = pamukaw (nawala ang /p/). Metatesis: in + lipad = nilipad (nagpalit ang /l/ at /n/).",
                        quickCheck = RichQuickCheck(
                            question = "Anong uri ng pagbabagong morpoponemiko ang naganap sa 'tawa + han -> tawanan'?",
                            answer = "Pagkakaltas o pagpapalit ng ponema at pagdaragdag—partikular ang pagpapalit ng /h/ sa /n/ sa ilang anyo o alomorpikong padron."
                        )
                    ),
                    RichLessonSection(
                        type = RichSectionType.EXPLAIN,
                        heading = "Mekanismo ng Pokus ng Pandiwa at Barayti ng Wika",
                        paragraphs = listOf(
                            "Ang kaibahan ng Filipino sa Ingles ay ang mayamang sistema ng pokus ng pandiwa. Upang hindi malito sa pagsusuri, hanapin muna ang paksa (simuno) na minamarkahan ng 'ang/si'. Kung ang 'ang' ay gumaganap ng kilos, iyon ay Pokus sa Tagaganap (um-/mag-); kung tumatanggap ng kilos, Pokus sa Layon (-in-/-an); kung kagamitan, Pokus sa Gamit (ipang-); kung dahilan, Pokus sa Sanhi (ika-).",
                            "Sa sosyolinggwistika, huwag pagpalitin ang Dayalek (heograpikal na rehiyon tulad ng Tagalog-Batangas vs. Tagalog-Maynila), Sosyolek (pangkat panlipunan gaya ng bekimon o jargon ng guro), Idyolek (indibidwal na tatak ng pagsasalita gaya ng tono ni Mike Enriquez), at Register (barayting nakabatay sa larangan/sitwasyon)."
                        ),
                        example = "'Pinutol ng tatay ang sanga gamit ang itak.' (Pokus sa Layon: ang sanga). 'Ipinangputol ng tatay ang itak sa sanga.' (Pokus sa Gamit: ang itak).",
                        quickCheck = RichQuickCheck(
                            question = "Kung ang paksa ay pinangyarihan ng kilos ('Pinagdausan ng paligsahan ang plasa'), anong pokus ito?",
                            answer = "Pokus sa Ganapan—ang 'ang plasa' ay nagsasaad ng pook na pinangyarihan ng kilos (panlaping pag-...-an)."
                        )
                    ),
                    RichLessonSection(
                        type = RichSectionType.DISCUSS,
                        heading = "Kasaysayan at Patakarang Pangwika: Tagalog -> Pilipino -> Filipino",
                        paragraphs = listOf(
                            "Ang paglipat ng katawagan ay hindi lamang pangalan kundi ideolohiya. Noong 1937 (Kautusang Tagapagpaganap Blg. 134), Tagalog ang naging batayan ng Wikang Pambansa sa ilalim ni Manuel L. Quezon. Noong 1959 (Kautusang Pangkagawaran Blg. 7), tinawag itong Pilipino upang ihiwalay sa rehiyonal na etnisidad—ngunit naging purista at limitado pa rin sa Tagalog.",
                            "Sa ilalim ng 1987 Konstitusyon (Art. XIV, Sek. 6), itinalaga ang 'Filipino' bilang buhay na wikang pinayayaman ng iba't ibang katutubong wika sa Pilipinas at mga hiram na terminolohiyang teknikal, sa pangangasiwa ng Komisyon sa Wikang Filipino (RA 7104)."
                        ),
                        example = "Kaya tinatanggap sa ortograpiyang Filipino ang mga titik na F, J, V, Z para sa mga katutubong katawagan tulad ng 'vakul' (Ivatan), 'hadji', at 'cañao'."
                    ),
                    RichLessonSection(
                        type = RichSectionType.SYNTHESIZE,
                        heading = "Mabilisang Balangkas sa Pagsusuri ng Aytem sa Filipino",
                        paragraphs = listOf(
                            "Una: Sa gramatika, hanapin ang panandang 'ang/si' bago tukuyin ang pokus. Ikalawa: Sa batas pangwika, iugnay ang 1937 sa Tagalog (Quezon/SWP), 1959 sa Pilipino (Romero), 1987 sa Filipino (Konstitusyon), at 1991 sa KWF (RA 7104). Ikatlo: Suriin ang 'nang' (pangatnig/pang-abay/inuulit na pandiwa) laban sa 'ng' (pantukoy sa layon o pag-aari)."
                        ),
                        example = "Lohika ng NG vs. NANG: 'Kumain nang mabilis (paano?) ang bata ng mangga (ano?).'"
                    )
                ),
                commonlyConfused = listOf(
                    CommonlyConfusedEntry(
                        topicId = "top_ge_filipino",
                        confusion = "Wastong Gamit ng 'ng' vs. 'nang'",
                        whyRightAnswerIsRight = "Ginagamit ang 'nang' bilang pangatnig sa hugnayang sugnay ('nang dumating'), pang-abay na pamaraan ('lumakad nang marahan'), pampalit sa 'na at' / 'upang', at sa inuulit na pandiwa ('takbo nang takbo'). Ang 'ng' naman ay pantukoy sa tuwirang layon, tagaganap ng balintiyak na pandiwa, at nagpapakita ng pagmamay-ari.",
                        tryIt = CommonlyConfusedTryIt(
                            stem = "Piliin ang wastong pangungusap ayon sa Ortograpiyang Pambansa:",
                            choices = listOf(
                                "Sumagot ng mahinahon ang guro nang tanungin ng magulang.",
                                "Sumagot nang mahinahon ang guro nang tanungin ng magulang.",
                                "Sumagot nang mahinahon ang guro ng tanungin nang magulang.",
                                "Sumagot ng mahinahon ang guro ng tanungin ng magulang."
                            ),
                            answerIndex = 1,
                            rationales = listOf(
                                "Ang 'mahinahon' ay naglalarawan kung paano sumagot kaya dapat 'nang'.",
                                "Wasto: 'nang mahinahon' (pang-abay na pamaraan), 'nang tanungin' (kailan/pangatnig), 'ng magulang' (tagaganap).",
                                "Ang 'tanungin' ay nangangailangan ng 'nang', at ang tagaganap ay 'ng magulang'.",
                                "Parehong mali ang paggamit ng 'ng' sa pamaraan at pangatnig."
                            )
                        )
                    )
                ),
                myths = listOf(
                    MythFactItem(
                        statement = "Ang Filipino at Tagalog ay iisa lamang sa lahat ng aspekto ng batas.",
                        isMyth = true,
                        explanation = "Tagalog ang batayan noon ngunit ang Filipino ay konstitusyonal na wikang pambansang bukas sa ambag ng lahat ng wika sa Pilipinas."
                    )
                ),
                traps = listOf(
                    SituationalTrap(
                        scenario = "Tanong: 'Alin sa mga sumusunod ang tumutukoy sa indibidwal na paraan ng pagsasalita ni Noli de Castro o Kris Aquino?'",
                        temptingChoice = "Sosyolek",
                        whyWrong = "Ang sosyolek ay wika ng isang panlipunang pangkat, hindi natatanging tatak ng iisang tao.",
                        cue = "Natatanging personal na estilo o tatak ng indibidwal",
                        bestResponse = "Idyolek"
                    )
                ),
                unitKeyFacts = UnitKeyFactsTable(
                    title = "Kasaysayan at Mahahalagang Batas ng Wikang Pambansa",
                    headers = listOf("Taon / Batas", "Katawagan", "Pangunahing Tadhana"),
                    rows = listOf(
                        listOf("1937 (EO 134)", "Wikang Pambansa (Tagalog)", "Pinili ng Surian ng Wikang Pambansa"),
                        listOf("1959 (DO 7)", "Pilipino", "Pinagtibay ni Kalihim Jose Romero"),
                        listOf("1987 Art. XIV Sek. 6", "Filipino", "Wikang pambansa na nililinang mula sa mga wika sa PH"),
                        listOf("1991 (RA 7104)", "KWF", "Nilikha ang Komisyon sa Wikang Filipino")
                    )
                ),
                mnemonic = "T-P-F Timeline: 1937 Tagalog (Quezon) -> 1959 Pilipino (Romero) -> 1987 Filipino (Konstitusyon).",
                sources = listOf(
                    LessonSourceClaim("Ang wikang pambansa ng Pilipinas ay Filipino (Art. XIV, Sek. 6).", "1987 Konstitusyon ng Republika ng Pilipinas."),
                    LessonSourceClaim("Pamantayan ng Ortograpiyang Pambansa sa panghihiram at morpolohiya.", "Komisyon sa Wikang Filipino (KWF). Manwal sa Masinop na Pagsulat.")
                )
            )
        ),

        DeepTopicSupplement(
            topicId = "top_ge_sci_math",
            estimatedMinutes = 20,
            extraTerms = listOf(
                KeyTerm("Contrapositive", "Logically equivalent conditional statement (~q -> ~p) that always shares the exact truth value of p -> q."),
                KeyTerm("Right-Skewed Distribution", "Distribution where high extreme outliers pull the Mean above the Median (Mean > Median > Mode)."),
                KeyTerm("Empirical Rule (68-95-99.7)", "In a normal bell curve, 68%, 95%, and 99.7% of scores lie within 1, 2, and 3 SDs of the mean.")
            ),
            extraBoardTips = listOf(
                "Never equate the Converse (q -> p) with the original implication (p -> q); only the Contrapositive (~q -> ~p) is logically guaranteed equivalent.",
                "In compound interest, always convert nominal rate r and time t to match compounding frequency n (e.g., quarterly => r/4 and 4t)."
            ),
            richContent = RichLessonContent(
                topicId = "top_ge_sci_math",
                part = "GE-A",
                learningOutcome = "Apply deductive propositional logic, skewed distribution diagnostics, probability, and compound finance equations to solve non-routine quantitative items.",
                hook = "If 9 employees earn ₱20,000 and 1 executive earns ₱500,000, the 'average' salary jumps to ₱68,000—more than triple what 90% of workers actually make. Why did arithmetic accuracy still produce a misleading decision?",
                objectives = listOf(
                    "Distinguish valid logical equivalents (contrapositive) from formal fallacies (converse and inverse).",
                    "Diagnose distribution skewness from the relative order of Mean, Median, and Mode.",
                    "Compute compound growth, conditional probability, and modular arithmetic patterns systematically."
                ),
                sections = listOf(
                    RichLessonSection(
                        type = RichSectionType.DEFINE,
                        heading = "Propositional Logic & Truth-Table Equivalence",
                        paragraphs = listOf(
                            "Quantitative reasoning starts with exact conditional relationships: 'If p, then q' (p -> q) fails ONLY when p is true and q is false. This single counterexample rule lets you evaluate complex policy rules instantly without guesswork.",
                            "From p -> q, three related statements arise: Converse (q -> p), Inverse (~p -> ~q), and Contrapositive (~q -> ~p). Crucially, Converse and Inverse are equivalent to each other—NOT to the original implication. Only the Contrapositive guarantees identical truth values in every possible case."
                        ),
                        example = "Statement: 'If a learner passed LET (p), she holds a bachelor's degree (q).' Contrapositive (TRUE): 'If she lacks a bachelor's degree (~q), she did not pass LET (~p).' Converse (FALSE fallacy): 'If she holds a bachelor's degree, she passed LET.'",
                        quickCheck = RichQuickCheck(
                            question = "When is the conditional 'If x is divisible by 4, then x is even' false?",
                            answer = "Never—every number divisible by 4 (p true) is necessarily even (q true), so no counterexample exists."
                        )
                    ),
                    RichLessonSection(
                        type = RichSectionType.EXPLAIN,
                        heading = "Central Tendency Under Skewness & Standard Deviation",
                        paragraphs = listOf(
                            "The Mean balances every score by distance (sum of deviations = 0), making it algebraically powerful yet fragile against extreme outliers. Because outliers pull the tail, the Mean moves furthest toward the tail, while the Median resists extreme shifts and the Mode remains anchored at the peak.",
                            "In a positively (right) skewed test, most students scored low while a few aced it, producing Mean > Median > Mode. In a negatively (left) skewed mastery test, most students scored high and a few struggled, producing Mean < Median < Mode."
                        ),
                        example = "Class scores: 88, 90, 91, 92, 92, 24. The single 24 outlier pulls the Mean down to 79.5, while the Median stays 90.5—faithfully reflecting typical mastery.",
                        quickCheck = RichQuickCheck(
                            question = "If a BLEPT mock exam has Mean = 64, Median = 71, Mode = 75, how was the test for the cohort?",
                            answer = "Negatively (left) skewed—most examinees clustered at higher scores (71–75), indicating a relatively easy test pulled down by a few low outliers."
                        )
                    ),
                    RichLessonSection(
                        type = RichSectionType.DISCUSS,
                        heading = "Interest Compounding & Real Purchasing Power",
                        paragraphs = listOf(
                            "Simple interest (I = Prt) grows linearly on principal alone, while compound interest A = P(1 + r/n)^(nt) grows exponentially on accumulated interest. Comparing 12% simple vs. 12% compounded monthly over 5 years shows why doubling time follows the Rule of 72 (72 / rate% ≈ years to double)."
                        ),
                        example = "₱10,000 at 8% compounded semi-annually for 2 years: n = 2, rate per period = 4%, periods = 4 -> 10,000 × (1.04)^4 = ₱11,698.59."
                    ),
                    RichLessonSection(
                        type = RichSectionType.SYNTHESIZE,
                        heading = "Quantitative Problem-Solving Workflow",
                        paragraphs = listOf(
                            "1) Check units and periods before plugging into interest or rate formulas. 2) Use Median when income, prices, or scores show skew; use Mean when symmetric and computing combined group averages. 3) Verify logical inference via contrapositive negation rather than intuition."
                        ),
                        example = "In Polya's 4-step problem-solving sequence: Understand the problem -> Devise a plan -> Carry out the plan -> Look back (verify reasonableness)."
                    )
                ),
                commonlyConfused = listOf(
                    CommonlyConfusedEntry(
                        topicId = "top_ge_sci_math",
                        confusion = "Mean vs. Median vs. Mode Selection",
                        whyRightAnswerIsRight = "Use Mean for symmetric interval/ratio data with no outliers, Median for skewed distributions or ordinal ranks, and Mode for categorical/nominal popularity (e.g., most common shoe size or strand).",
                        tryIt = CommonlyConfusedTryIt(
                            stem = "A barangay treasurer wants to report the typical monthly income of 50 households, 47 of which earn ₱12k–₱20k and 3 of which earn ₱450k+. Which measure is most representative?",
                            choices = listOf(
                                "Arithmetic Mean",
                                "Median",
                                "Mode",
                                "Range"
                            ),
                            answerIndex = 1,
                            rationales = listOf(
                                "The 3 extreme high incomes inflate the arithmetic mean far above ₱20k.",
                                "Correct: the Median depends on middle rank order and ignores extreme tail magnitude.",
                                "Continuous incomes rarely repeat identically enough for a meaningful mode.",
                                "Range only reports max minus min spread, not typical central value."
                            )
                        )
                    )
                ),
                myths = listOf(
                    MythFactItem(
                        statement = "If a distribution has a higher standard deviation, it automatically has a higher mean.",
                        isMyth = true,
                        explanation = "Mean measures central location while standard deviation measures dispersion around the mean; they are mathematically independent."
                    )
                ),
                traps = listOf(
                    SituationalTrap(
                        scenario = "Stem: 'If it rains, the field gets wet.' Given: 'The field is wet.' What must be true?",
                        temptingChoice = "It definitely rained.",
                        whyWrong = "Affirming the consequent (q -> p) ignores alternative causes like sprinklers.",
                        cue = "If field is NOT wet -> it did NOT rain",
                        bestResponse = "No definite conclusion about rain can be drawn from the field being wet."
                    )
                ),
                unitKeyFacts = UnitKeyFactsTable(
                    title = "Skewness & Logic Reference Table",
                    headers = listOf("Pattern", "Order / Formula", "Diagnostic Meaning"),
                    rows = listOf(
                        listOf("Symmetric / Normal", "Mean = Median = Mode", "Balanced scores, Empirical rule applies"),
                        listOf("Positive (Right) Skew", "Mean > Median > Mode", "Difficult test; high-score outliers"),
                        listOf("Negative (Left) Skew", "Mean < Median < Mode", "Easy/mastery test; low-score outliers"),
                        listOf("Contrapositive", "~q -> ~p", "Always truth-equivalent to p -> q")
                    )
                ),
                mnemonic = "Mean chases the tail: Tail Right -> Mean Highest; Tail Left -> Mean Lowest.",
                sources = listOf(
                    LessonSourceClaim("Polya formulated the four-step heuristic for mathematical problem solving.", "Polya, G. (1945). How to Solve It. Princeton University Press."),
                    LessonSourceClaim("CHED GEC Mathematics in the Modern World core syllabus on logic, data management, and finance.", "CHED Memorandum Order No. 20, s. 2013.")
                )
            )
        ),

        DeepTopicSupplement(
            topicId = "top_ge_science",
            estimatedMinutes = 18,
            extraTerms = listOf(
                KeyTerm("Photolysis & Calvin Cycle", "Light-dependent reactions split water and generate ATP/NADPH; dark reactions fix CO2 into glucose."),
                KeyTerm("Trophic Efficiency (10%)", "Only roughly 10% of energy passes to the next trophic level; 90% dissipates as metabolic heat."),
                KeyTerm("Ocean Acidification", "Lower ocean pH caused by dissolved excess atmospheric CO2 forming carbonic acid.")
            ),
            extraBoardTips = listOf(
                "Do not confuse Ozone Depletion (UV-B increase due to CFCs destroying stratospheric O3) with Global Warming (infrared heat trapping by CO2, CH4, N2O).",
                "In mitosis, chromosome number stays diploid (2n -> 2n); in meiosis, crossing over creates genetic variation and halves ploidy (2n -> n)."
            ),
            richContent = RichLessonContent(
                topicId = "top_ge_science",
                part = "GE-A",
                learningOutcome = "Reason through cellular bioenergetics, genetic inheritance, ecological energy flow, and Philippine STS ethics from mechanistic first principles.",
                hook = "Why do severe reductions in coral reef plankton threaten human protein supply across Philippine coastal towns? Because marine trophic pyramids lose 90% of available energy at every step upward.",
                objectives = listOf(
                    "Connect cellular organelles and bioenergetic equations (photosynthesis vs. cellular respiration).",
                    "Differentiate atmospheric phenomena (enhanced greenhouse effect vs. stratospheric ozone depletion).",
                    "Evaluate Filipino scientific breakthroughs and bioethical frameworks in biotechnology."
                ),
                sections = listOf(
                    RichLessonSection(
                        type = RichSectionType.DEFINE,
                        heading = "Cellular Bioenergetics & Genetic Information Flow",
                        paragraphs = listOf(
                            "Living systems sustain homeostasis by coupling two complementary reactions: photosynthesis in chloroplasts converts solar photons, water, and CO2 into glucose and O2, while aerobic cellular respiration in mitochondria oxidizes glucose into usable ATP (~30–32 ATP per glucose molecule via glycolysis, Krebs cycle, and oxidative phosphorylation).",
                            "Genetic continuity follows the Central Dogma: DNA replicates semi-conservatively during S phase, transcribes into mRNA inside the nucleus, and translates at ribosomes where tRNA anticodons deliver amino acids. Base pairing (A-T/U, G-C) preserves fidelity while meiosis I crossing-over generates variation."
                        ),
                        example = "If a DNA template strand reads 3'-TAC GGA-5', transcribed mRNA reads 5'-AUG CCU-3', starting translation at AUG (Methionine).",
                        quickCheck = RichQuickCheck(
                            question = "During strenuous exercise without enough oxygen, muscle cells switch from oxidative phosphorylation to what pathway, producing what byproduct?",
                            answer = "Lactic acid fermentation—yielding only 2 net ATP per glucose to keep glycolysis running temporarily."
                        )
                    ),
                    RichLessonSection(
                        type = RichSectionType.EXPLAIN,
                        heading = "Atmospheric Physics: Greenhouse Effect vs. Ozone Depletion",
                        paragraphs = listOf(
                            "Examinees frequently conflate two distinct atmospheric problems. The Enhanced Greenhouse Effect happens in the lower troposphere: polyatomic gases (CO2, methane, nitrous oxide, water vapor) allow incoming short-wave solar light to pass through, then absorb and re-emit outgoing long-wave infrared heat—warming Earth's surface.",
                            "Stratospheric Ozone Depletion happens higher up (15–35 km), where CFC-released chlorine radicals catalytically break down O3 molecules, allowing harmful short-wave UV-B radiation to reach the surface (causing skin cancer and cataracts). The 1987 Montreal Protocol curbed CFCs; the Paris Agreement targets greenhouse gas warming."
                        ),
                        example = "Switching from CFCs to HFCs solved ozone destruction because HFCs lack chlorine—yet many HFCs are potent greenhouse gases, prompting the Kigali Amendment."
                    ),
                    RichLessonSection(
                        type = RichSectionType.DISCUSS,
                        heading = "STS Ethics, Biodiversity & Philippine S&T Contributions",
                        paragraphs = listOf(
                            "Science does not operate in a moral vacuum; STS examines who bears ecological risk and who captures technological benefit. Philippine innovations demonstrate context-driven research: Fe del Mundo's bamboo medical incubator addressed rural off-grid electricity limits; Angel Alcala pioneered no-take marine sanctuaries restoring coral fish biomass; Dioscoro Umali and Eduardo Quisumbing advanced Philippine agriculture and botany.",
                            "In biotechnology (Bt corn, Golden Rice, CRISPR), ethical appraisal weighs biosafety containment and farmer seed sovereignty alongside micronutrient and yield gains."
                        ),
                        example = "Establishing a 20% marine protected sanctuary raises catch yield outside the boundary via 'spillover' of adult fish and larvae."
                    ),
                    RichLessonSection(
                        type = RichSectionType.SYNTHESIZE,
                        heading = "Mechanistic Checklist for Science & STS Items",
                        paragraphs = listOf(
                            "Check scale and mechanism first: UV radiation -> Stratospheric Ozone; Infrared heat trapping -> Greenhouse gases; ATP synthesis -> Mitochondria; 10% energy transfer -> shorter food chains sustain more biomass."
                        ),
                        example = "Falsifiability (Karl Popper) separates science from pseudoscience: a claim is scientific only if conceivable empirical evidence could prove it wrong."
                    )
                ),
                commonlyConfused = listOf(
                    CommonlyConfusedEntry(
                        topicId = "top_ge_science",
                        confusion = "Global Warming vs. Ozone Layer Depletion",
                        whyRightAnswerIsRight = "Global warming involves tropospheric greenhouse gases (CO2, CH4) trapping outgoing infrared heat; ozone depletion involves CFCs destroying stratospheric O3 and letting UV radiation through.",
                        tryIt = CommonlyConfusedTryIt(
                            stem = "Which pairing accurately links the atmospheric issue, primary pollutant, and international treaty?",
                            choices = listOf(
                                "Ozone depletion — Carbon dioxide — Kyoto Protocol",
                                "Global warming — Chlorofluorocarbons — Montreal Protocol",
                                "Ozone depletion — Chlorofluorocarbons — Montreal Protocol",
                                "Acid rain — Methane — Paris Agreement"
                            ),
                            answerIndex = 2,
                            rationales = listOf(
                                "CO2 and Kyoto Protocol govern climate warming, not ozone destruction.",
                                "Montreal Protocol phased out ozone-depleting CFCs.",
                                "Correct: CFCs break down stratospheric O3, which the 1987 Montreal Protocol regulated.",
                                "Acid rain stems mainly from SO2 and NOx, not methane."
                            )
                        )
                    )
                ),
                myths = listOf(
                    MythFactItem(
                        statement = "Evolution claims individuals adapt their own DNA deliberately during a single lifetime to survive.",
                        isMyth = true,
                        explanation = "Natural selection acts on pre-existing heritable variation across generations; individuals do not rewrite their genes on demand."
                    )
                ),
                traps = listOf(
                    SituationalTrap(
                        scenario = "Question asks why large apex predators like Philippine Eagles need vast forest territories compared to herbivores.",
                        temptingChoice = "Apex predators cannot metabolize plant carbohydrates.",
                        whyWrong = "The ecological constraint is thermodynamic energy loss across trophic levels, not mere diet preference.",
                        cue = "10% Trophic Energy Pyramid",
                        bestResponse = "Only ~10% of energy transfers per trophic level, requiring huge primary productivity at the base to support top carnivores."
                    )
                ),
                unitKeyFacts = UnitKeyFactsTable(
                    title = "High-Yield Filipino Scientists & STS Landmarks",
                    headers = listOf("Scientist / Treaty", "Core Contribution", "Focus Area"),
                    rows = listOf(
                        listOf("Fe del Mundo", "Bamboo incubator; pediatric care", "Rural public health"),
                        listOf("Angel Alcala", "Artificial coral reefs & marine reserves", "Marine conservation"),
                        listOf("Eduardo Quisumbing", "Philippine medicinal plants & orchids", "Botany"),
                        listOf("Montreal Protocol", "Phase-out of ozone-depleting CFCs", "Global environmental law")
                    )
                ),
                mnemonic = "CFC = Cuts Ozone (Montreal); CO2/CH4 = Captures Heat (Paris).",
                sources = listOf(
                    LessonSourceClaim("NAST Philippines registry of National Scientists and S&T breakthroughs.", "National Academy of Science and Technology (NAST PH)."),
                    LessonSourceClaim("10% trophic energy transfer governs ecosystem pyramid biomass.", "Odum, E. P. Fundamentals of Ecology.")
                )
            )
        ),

        DeepTopicSupplement(
            topicId = "top_ge_lit",
            estimatedMinutes = 16,
            extraTerms = listOf(
                KeyTerm("In Medias Res", "Narrative technique beginning a story in the middle of crucial action before revealing backstory."),
                KeyTerm("Dramatic Irony", "Audience knows a critical truth that characters inside the scene do not yet realize."),
                KeyTerm("Postcolonial Critique", "Literary lens examining how empire, language, and hybridity shape identity.")
            ),
            extraBoardTips = listOf(
                "Note: Literature is supplementary under current 2025 TOS, yet literary comprehension and Philippine National Artists frequently anchor reading stems."
            ),
            richContent = RichLessonContent(
                topicId = "top_ge_lit",
                part = "GE-A (Supplementary)",
                learningOutcome = "Analyze literary devices, Philippine regional epics, and National Artists' aesthetic arguments beyond surface plot summary.",
                hook = "Why did Paz Marquez Benitez title her 1925 landmark story 'Dead Stars'? Because Alfredo clings to the memory of a passion whose actual spark died years ago—just like starlight still visible after a star collapses.",
                objectives = listOf(
                    "Interpret symbolic motifs and narrative point of view in canonical Philippine texts.",
                    "Distinguish Philippine ethno-epics by region and cultural worldview.",
                    "Contrast stylistic schools of National Artists (Joaquin, Villa, Tiempo, Jose)."
                ),
                sections = listOf(
                    RichLessonSection(
                        type = RichSectionType.DEFINE,
                        heading = "Pre-Colonial Oral Epics & Modernist Turning Points",
                        paragraphs = listOf(
                            "Long before print, Philippine ethnolinguistic communities preserved law, kinship, and cosmology in chanted epics: Ilocano 'Biag ni Lam-ang' (synthesizing pre-colonial heroism with Spanish baptismal motifs), Ifugao 'Hudhud' (sung by women during rice harvest and wakes, UNESCO Masterpiece), and Maranao 'Darangen' (celebrating Bantugan and Lake Lanao aristocratic codes).",
                            "In Philippine English fiction, Paz Marquez Benitez's 'Dead Stars' (1925) marks aesthetic maturity—moving beyond moralistic imitation to psychological realism using subtle objective correlatives."
                        ),
                        example = "In 'May Day Eve', Nick Joaquin's mirror scene contrasts youth's romantic illusion with the bitter disillusionment of colonial-era patriarchy."
                    ),
                    RichLessonSection(
                        type = RichSectionType.EXPLAIN,
                        heading = "Analyzing Devices: Irony, Metaphor, and Point of View",
                        paragraphs = listOf(
                            "Do not confuse situational irony (outcome reverses expectation), verbal irony (saying the opposite of intended meaning), and dramatic irony (audience holds knowledge withheld from a character). Third-person limited POV restricts insight to one consciousness to build suspense or bias."
                        ),
                        example = "In Oedipus Rex or Noli Me Tangere, readers know Crisostomo Ibarra's true allies and enemies before Ibarra himself uncovers Padre Damaso's betrayal—classic dramatic irony."
                    ),
                    RichLessonSection(
                        type = RichSectionType.DISCUSS,
                        heading = "Language Debates in Philippine Literature",
                        paragraphs = listOf(
                            "Writers debated whether English could carry authentic Filipino experience (Jose Garcia Villa's 'art for art's sake' formalism vs. Salvador P. Lopez's proletarian social commitment vs. N.V.M. Gonzalez & Bienvenido Santos' rural/diasporic realism)."
                        ),
                        example = "Villa pioneered 'comma poems' and 'reversed consonance' rhyme, whereas F. Sionil Jose built the five-novel Rosales Saga dissecting agrarian class injustice."
                    ),
                    RichLessonSection(
                        type = RichSectionType.SYNTHESIZE,
                        heading = "Quick Literary Identification Key",
                        paragraphs = listOf(
                            "Identify texts by thematic signature: Hispanic-Filipino memory & baroque prose = Nick Joaquin; Ilocano agrarian epic / Rosales Saga = F. Sionil Jose; expatriate Filipino longing ('Scent of Apples') = Bienvenido Santos."
                        ),
                        example = "Remember Edith Tiempo's 'Bonsai' compresses boundless love into ordinary keepsakes—'all that I love I fold over once'."
                    )
                ),
                commonlyConfused = listOf(
                    CommonlyConfusedEntry(
                        topicId = "top_ge_lit",
                        confusion = "Dramatic Irony vs. Situational Irony",
                        whyRightAnswerIsRight = "Dramatic irony arises from an information gap between the audience and the character; situational irony arises when events turn out opposite to expected outcome for everyone.",
                        tryIt = CommonlyConfusedTryIt(
                            stem = "The reader knows the letter inside the envelope contains a trap, yet the hero smilingly thanks the sender as his savior. What device is used?",
                            choices = listOf("Verbal irony", "Dramatic irony", "Foreshadowing", "Oxymoron"),
                            answerIndex = 1,
                            rationales = listOf(
                                "The hero means his thanks sincerely; he is not speaking sarcastically.",
                                "Correct: the audience knows a crucial danger unknown to the hero.",
                                "The text does not merely hint; it creates tension from asymmetric knowledge.",
                                "No contradictory two-word phrase appears."
                            )
                        )
                    )
                ),
                myths = listOf(
                    MythFactItem(
                        statement = "Pre-colonial Philippines lacked sophisticated literature until European printing arrived.",
                        isMyth = true,
                        explanation = "Rich oral epics (Hudhud, Darangen, Hinilawod, Ulahingan) encoded complex poetic meters, history, and customary law."
                    )
                ),
                unitKeyFacts = UnitKeyFactsTable(
                    title = "Canonical Epics & Authors Matrix",
                    headers = listOf("Work / Author", "Region / Era", "Key Signature"),
                    rows = listOf(
                        listOf("Hudhud", "Ifugao Cordillera", "Harvest/wake chant; Aliguyon"),
                        listOf("Darangen", "Maranao (Lanao)", "17-cycle epic of Prince Bantugan"),
                        listOf("Dead Stars", "Paz Marquez Benitez (1925)", "First modern PH short story in English"),
                        listOf("Rosales Saga", "F. Sionil Jose", "Five-novel critique of class & history")
                    )
                ),
                sources = listOf(
                    LessonSourceClaim("Lumbera & Lumbera chronicle oral traditions through contemporary nationalist literature.", "Lumbera, B. & Lumbera, C. N. Philippine Literature: A History and Anthology.")
                )
            )
        ),

        DeepTopicSupplement(
            topicId = "top_ge_ph_history",
            estimatedMinutes = 18,
            extraTerms = listOf(
                KeyTerm("Pantayong Pananaw", "Zeus Salazar's historiographical approach writing Philippine history from Filipinos to Filipinos in our own categories."),
                KeyTerm("Historia vs. Kasaysayan", "'Saysay' adds lived meaning and community relevance beyond mere chronological record."),
                KeyTerm("CARL / RA 6657", "1988 Comprehensive Agrarian Reform Law expanding land redistribution across agricultural lands.")
            ),
            extraBoardTips = listOf(
                "For primary source controversies (First Mass in Limasawa, Cavite Mutiny, Cry of Rebellion), match each competing account to its eyewitness author and institutional bias."
            ),
            richContent = RichLessonContent(
                topicId = "top_ge_ph_history",
                part = "GE-B",
                learningOutcome = "Apply external and internal historical criticism to resolve Philippine historiographical controversies and constitutional/agrarian turning points.",
                hook = "Two eyewitnesses stood near Cavite in January 1872: Rafael Izquierdo called it a vast treasonous conspiracy, while Trinidad Pardo de Tavera called it a localized labor mutiny exploited by friars. How do historians adjudicate rival primary accounts?",
                objectives = listOf(
                    "Apply external (authenticity) and internal (credibility/bias) criticism to contested Philippine primary sources.",
                    "Compare conflicting accounts of the 1521 First Mass, 1872 Cavite Mutiny, and 1896 Cry of Rebellion.",
                    "Trace constitutional evolution (1899–1987) and Philippine agrarian reform laws."
                ),
                sections = listOf(
                    RichLessonSection(
                        type = RichSectionType.DEFINE,
                        heading = "Historiographical Method: External vs. Internal Criticism",
                        paragraphs = listOf(
                            "History is never raw past events; it is disciplined interpretation built from surviving primary traces (diaries, official decrees, inscriptions, material artifacts) corroborated against secondary synthesis. Before citing any document, historians run two gates.",
                            "External criticism checks physical provenance—ink chemistry, script anachronisms, seals, handwriting—to verify the source is not forged (as William Henry Scott proved in dismantling the fake Code of Kalantiaw). Internal criticism interrogates meaning and reliability: was the writer an eyewitness, what incentives or ideological lenses biased their framing, and do independent witnesses corroborate the claim?"
                        ),
                        example = "Jose Marco's 'Code of Kalantiaw' failed external and internal criticism because Spanish dictionaries, ink dates, and anachronistic Panay folklore exposed it as a 20th-century hoax.",
                        quickCheck = RichQuickCheck(
                            question = "Checking whether a newly discovered Katipunan letter uses 1890s paper watermarked in Manila vs. 1950s wood-pulp paper is an example of?",
                            answer = "External criticism—testing the physical authenticity and provenance of the artifact."
                        )
                    ),
                    RichLessonSection(
                        type = RichSectionType.EXPLAIN,
                        heading = "Four Classic Philippine Historiographical Controversies",
                        paragraphs = listOf(
                            "First Easter Mass (March 31, 1521): NHCP affirmed Limasawa (Southern Leyte) over Butuan based on Antonio Pigafetta's exact coordinates (9°54'N Mazaua), Francisco Albo's logbook of a cross atop a hill overlooking three islands, and coastal bathymetry.",
                            "1872 Cavite Mutiny: Spanish Gov.-Gen. Izquierdo and Jose Montero y Vidal blamed an organized plot tied to secularization to justify executing GOMBURZA; Filipino scholar T.H. Pardo de Tavera and French witness Edmund Plauchut proved it originated from the abolition of tax/polo exemptions for Cavite arsenal workers."
                        ),
                        example = "In the 'Cry of Rebellion' (August 1896), Pio Valenzuela revised his testimony from Balintawak (Aug 26) to Pugad Lawin (Aug 23) while Guillermo Masangkay maintained Balintawak—showing how trauma and shifting political memory require cross-corroboration."
                    ),
                    RichLessonSection(
                        type = RichSectionType.DISCUSS,
                        heading = "Taxation & Agrarian Reform Continuity Across Regimes",
                        paragraphs = listOf(
                            "Agrarian unrest persisted because land concentration survived regime changes: Spanish encomienda/friar estates -> American Friar Lands Act & Tenancy laws -> Magsaysay's NARRA & RA 1199 -> Macapagal's RA 3844 (abolished share tenancy) -> Marcos PD 27 (rice & corn lands only) -> Cory Aquino's RA 6657 (CARL covering all agricultural lands)."
                        ),
                        example = "Comparing PD 27 and RA 6657: PD 27 targeted only rice and corn tenanted farms (7-hectare retention), whereas RA 6657 broadened reform to all public/private agricultural lands (5-hectare retention + 3 per qualified child)."
                    ),
                    RichLessonSection(
                        type = RichSectionType.SYNTHESIZE,
                        heading = "Source-Evaluation Checklist for LET History Stems",
                        paragraphs = listOf(
                            "Always distinguish author vs. document: Pigafetta = Magellan voyage chronicle; Plasencia = Costumbres de los Tagalos; Morga = Sucesos de las Islas Filipinas (annotated by Rizal); Jacinto = Kartilya; Bonifacio = Pag-ibig sa Tinubuang Lupa / Decalogue; Mabini = El Verdadero Decalogo."
                        ),
                        example = "Wait for corroboration cues: 'biased perspective / motive / eyewitness distance' signals Internal Criticism; 'dating / forgery / authorship verification' signals External Criticism."
                    )
                ),
                commonlyConfused = listOf(
                    CommonlyConfusedEntry(
                        topicId = "top_ge_ph_history",
                        confusion = "Kartilya ng Katipunan vs. Bonifacio's Decalogue vs. Mabini's True Decalogue",
                        whyRightAnswerIsRight = "Emilio Jacinto authored the 14-point Kartilya adopted by the Katipunan; Andres Bonifacio stepped aside and authored the shorter 'Katungkulang Gagawin ng mga Z.Ll.B.'; Apolinario Mabini wrote 'El Verdadero Decalogo' during the 1898 Revolution.",
                        tryIt = CommonlyConfusedTryIt(
                            stem = "Which primary text did Emilio Jacinto compose that became the official moral primer of the Katipunan?",
                            choices = listOf(
                                "El Verdadero Decalogo",
                                "Kartilya ng Katipunan",
                                "Dasalan at Tocsohan",
                                "Fray Botod"
                            ),
                            answerIndex = 1,
                            rationales = listOf(
                                "El Verdadero Decalogo was authored by Apolinario Mabini.",
                                "Correct: Jacinto wrote the 14 ethical teachings known as Kartilya ng Katipunan.",
                                "Dasalan at Tocsohan is Marcelo H. del Pilar's satirical work.",
                                "Fray Botod was written by Graciano Lopez Jaena."
                            )
                        )
                    )
                ),
                myths = listOf(
                    MythFactItem(
                        statement = "Primary sources are always objective and error-free because they were written at the time of the event.",
                        isMyth = true,
                        explanation = "Primary sources reflect the author's vantage point, political motive, and social blind spots—which is why internal criticism is mandatory."
                    )
                ),
                unitKeyFacts = UnitKeyFactsTable(
                    title = "Four Philippine Constitutions at a Glance",
                    headers = listOf("Charter", "Architectural Shift", "Key Context"),
                    rows = listOf(
                        listOf("1899 Malolos", "Unicameral legislative supremacy", "First Republic; Felipe Calderon"),
                        listOf("1935 Charter", "Presidential, 10-yr transition", "Commonwealth; Claro M. Recto"),
                        listOf("1973 Charter", "Modified parliamentary + strong exec", "Proclaimed during Martial Law"),
                        listOf("1987 Charter", "Restored checks, Bill of Rights, 6-yr term", "Post-EDSA; Cecilia Munoz-Palma")
                    )
                ),
                mnemonic = "PD 27 = Palay/Rice Only; RA 6657 = Comprehensive All Lands.",
                sources = listOf(
                    LessonSourceClaim("William Henry Scott exposed the Kalantiaw hoax via rigorous documentary tests.", "Scott, W. H. (1984). Prehispanic Source Materials for the Study of Philippine History."),
                    LessonSourceClaim("NHCP panel reaffirmed Limasawa as site of the 1521 First Easter Mass.", "National Historical Commission of the Philippines (NHCP) Mojares Panel Report (2020).")
                )
            )
        ),

        DeepTopicSupplement(
            topicId = "top_ph_precolonial",
            estimatedMinutes = 16,
            extraTerms = listOf(
                KeyTerm("Balangay", "Plank-built lashed-lug pre-colonial watercraft connecting barangays across island trade networks."),
                KeyTerm("Umalohokan", "Town crier announcing enacted barangay laws crafted by the datu with elders."),
                KeyTerm("Ruma Bichara", "Council of aristocratic elders advising the Sultan of Sulu on law, trade, and diplomacy.")
            ),
            extraBoardTips = listOf(
                "Compare Tagalog Maginoo-Maharlika-Timawa-Alipin against Visayan Datu-Timawa-Oripun—both allowed social mobility via marriage, debt payment, or valor."
            ),
            richContent = RichLessonContent(
                topicId = "top_ph_precolonial",
                part = "GE-B",
                learningOutcome = "Explain pre-1521 barangay and sultanate political economies, social mobility, gender roles, and maritime trade literacy.",
                hook = "Why did the Laguna Copperplate Inscription of 900 CE blend Old Malay, Old Javanese, Old Tagalog, and Sanskrit legal words? Because pre-colonial Luzon operated inside a literate Southeast Asian maritime-legal network six centuries before Magellan.",
                objectives = listOf(
                    "Differentiate Tagalog and Visayan social ranks by obligations, property rights, and mobility.",
                    "Analyze Babaylan spiritual-medical authority and Baybayin/Kawi literacy evidence.",
                    "Compare decentralized datu confederacies with centralized Sulu and Maguindanao sultanates."
                ),
                sections = listOf(
                    RichLessonSection(
                        type = RichSectionType.DEFINE,
                        heading = "Barangay Stratification Without Rigid Caste Permanence",
                        paragraphs = listOf(
                            "Early Spanish friars mistakenly equated Filipino 'alipin' with European chattel slavery. William Henry Scott's ethnohistorical analysis reveals an obligation-and-debt reciprocity system where status could shift within one lifetime.",
                            "In Tagalog society, the Maginoo held hereditary prestige (from whom the Datu emerged), Maharlika rendered military and rowing service without paying tribute, and Alipin divided sharply between Aliping Namamahay (owned their house, married freely, could not be sold, owed share-cropping/seasonal service) and Aliping Saguiguilid (unmarried household dependents). In Visayas, Oripun held graded tiers (tumataban, tumarampuk, ayuey)."
                        ),
                        example = "An Aliping Saguiguilid who paid off a war debt or received manumission upon marriage moved upward to Namamahay or Timawa status—impossible under rigid caste slavery.",
                        quickCheck = RichQuickCheck(
                            question = "Which dependent class lived in their own home, held inheritable property, and could not be sold away from their village?",
                            answer = "Aliping Namamahay (corresponding broadly to Visayan tumarampuk/tumataban tiers)."
                        )
                    ),
                    RichLessonSection(
                        type = RichSectionType.EXPLAIN,
                        heading = "Maritime Connectivity, Babaylan Power & Sultanate Statecraft",
                        paragraphs = listOf(
                            "Butuan (gold & Song Dynasty porcelain trade), Mindoro/Ma-i (recorded in Chao Ju-Kua's Chu Fan Chih), and Luzon forged bilateral commerce across China, Champa, Srivijaya, and Majapahit. Within communities, Babaylan (Visayas) / Catalonan (Tagalog) were primarily women (and feminized asog/bayog) wielding diplomatic, agricultural-calendar, and ritual healing authority equal in prestige to the Datu.",
                            "Meanwhile, Sulu (~1450 under Sharif ul-Hashim / Abu Bakr) and Maguindanao (Sharif Kabungsuan) integrated Islamic sharia jurisprudence, adat customary law, and centralized trade taxation across wider multi-island polities."
                        ),
                        example = "The 900 CE Laguna Copperplate Inscription records Namwaran's acquittal of a gold debt before the chief of Tondo and dignitaries from Puliran, Pailah, and Binwangan—proving suprabarangay diplomacy."
                    ),
                    RichLessonSection(
                        type = RichSectionType.DISCUSS,
                        heading = "Why Colonial Bias Distorted Pre-Colonial History",
                        paragraphs = listOf(
                            "Early missionaries viewed indigenous polytheism (Bathala, Kabunian, Laon, anito veneration) and female spiritual leadership as demonic obstacles to reduccion, causing systematic suppression of Babaylan authority and Baybayin palm-leaf manuscripts."
                        ),
                        example = "Pedro Chirino noted widespread Tagalog literacy in Baybayin among both men and women in 1604—contrasting sharply with claims of pre-Hispanic savagery."
                    ),
                    RichLessonSection(
                        type = RichSectionType.SYNTHESIZE,
                        heading = "Comparative Matrix for Pre-1521 Societies",
                        paragraphs = listOf(
                            "Anchor board recall around three pillars: Legal Proof (900 CE Laguna Copperplate, Kawi script), Class Logic (Namamahay owns house vs. Saguiguilid household), and Political Scale (kin-based Barangay confederacy vs. institutionalized Sulu/Maguindanao Sultanate)."
                        ),
                        example = "Trial by ordeal (boiling water, river dive, candle test) coexisted with mediated elder arbitration before the Datu."
                    )
                ),
                commonlyConfused = listOf(
                    CommonlyConfusedEntry(
                        topicId = "top_ph_precolonial",
                        confusion = "Maharlika vs. Timawa vs. Aliping Namamahay",
                        whyRightAnswerIsRight = "In Tagalog social order, Maharlika were noble-freemen rendering military loyalty to the Datu without tribute; in Visayan order, Timawa were freed/commoner warriors; Aliping Namamahay were house-owning dependents owing seasonal labor or harvest shares.",
                        tryIt = CommonlyConfusedTryIt(
                            stem = "Which statement best contrasts Aliping Namamahay with Aliping Saguiguilid?",
                            choices = listOf(
                                "Namamahay served only the Sultan, whereas Saguiguilid served Chinese traders.",
                                "Namamahay owned their own house and property, whereas Saguiguilid lived inside the master's household.",
                                "Namamahay could be sold at any port, whereas Saguiguilid held tax immunity.",
                                "Both terms refer strictly to Visayan warrior nobles."
                            ),
                            answerIndex = 1,
                            rationales = listOf(
                                "Both belong to Tagalog barangay dependence systems, not Sultanate trade hierarchies.",
                                "Correct: 'bahay' (house) cues Namamahay property/household autonomy vs. Saguiguilid domestic residence.",
                                "Saguiguilid, not Namamahay, were vulnerable to transfer.",
                                "Visayan dependents are Oripun, while warriors are Timawa."
                            )
                        )
                    )
                ),
                unitKeyFacts = UnitKeyFactsTable(
                    title = "Pre-Colonial Foundations",
                    headers = listOf("Landmark / Institution", "Date / Script / Founder", "Historical Significance"),
                    rows = listOf(
                        listOf("Laguna Copperplate", "900 CE (Saka 822) • Kawi", "Oldest PH written record; debt acquittal"),
                        listOf("Sultanate of Sulu", "c. 1450 • Sharif ul-Hashim", "Earliest centralized PH Islamic state"),
                        listOf("Sultanate of Maguindanao", "Early 1500s • Kabungsuan", "Controlled Pulangi River valley trade"),
                        listOf("Babaylan / Catalonan", "Pre-colonial communities", "Spiritual, healing & cosmological leaders")
                    )
                ),
                mnemonic = "Namamahay = may BAHAY (sariling tirahan); Saguiguilid = sa GILID ng bahay ng amo.",
                sources = listOf(
                    LessonSourceClaim("Ethnohistorical analysis of Visayan/Tagalog social classes and boats.", "Scott, W. H. (1994). Barangay: Sixteenth-Century Philippine Culture and Society."),
                    LessonSourceClaim("Decipherment of the 900 CE Laguna Copperplate Inscription.", "Postma, A. (1992). The Laguna Copper-Plate Inscription.")
                )
            )
        ),

        DeepTopicSupplement(
            topicId = "top_ph_spanish_rev",
            estimatedMinutes = 20,
            extraTerms = listOf(
                KeyTerm("Inquilino-Kasama System", "Friar-owned hacienda hierarchy where middlemen inquilinos leased land and sublet labor to peasant kasamas."),
                KeyTerm("Secularization Controversy", "Struggle by Filipino diocesan priests (Pelaez, Burgos) against Spanish regular friar parish monopoly."),
                KeyTerm("La Liga Filipina", "Rizal's 1892 civic mutual-aid league whose dissolution split members into Cuerpo de Compromisarios and Katipunan.")
            ),
            extraBoardTips = listOf(
                "Trace the chain reaction cleanly: Opening Manila to World Trade (1834) + Suez Canal (1869) -> Rise of Ilustrado middle class -> Cavite Mutiny & GOMBURZA (1872) -> Propaganda Movement (1880s) -> Katipunan Revolution (1896)."
            ),
            richContent = RichLessonContent(
                topicId = "top_ph_spanish_rev",
                part = "GE-B",
                learningOutcome = "Trace how Spanish colonial extraction, global trade integration, and secularization conflicts catalyzed the shift from reformist Propaganda to armed Katipunan revolution.",
                hook = "Why did the 1896 Revolution erupt decades AFTER Spain lifted trade monopolies and built schools—not during the harshest early centuries? Because 19th-century economic opening created educated Filipino middle classes blocked by colonial racial ceilings.",
                objectives = listOf(
                    "Analyze the economic and social logic of Reduccion, Encomienda, Polo y Servicio, and the Galleon Trade.",
                    "Connect global 19th-century shifts (Suez Canal 1869, Spanish Liberalism) to GOMBURZA and the Propaganda Movement.",
                    "Contrast Propaganda assimilationism against Katipunan separatism and internal Tejeros factionalism."
                ),
                sections = listOf(
                    RichLessonSection(
                        type = RichSectionType.DEFINE,
                        heading = "Mechanisms of Colonial Control & Extraction",
                        paragraphs = listOf(
                            "Spain governed a scattered archipelago with sparse Spanish personnel through three interlocking mechanisms: Reduccion (relocating barangays under church bells for surveillance and tribute collection), Frailocracia (union of Church and State where friars wielded tax, censorship, and local administrative power), and forced economic extractions.",
                            "Polo y Servicio drafted men aged 16–60 for 40 days of unpaid labor (cut to 15 days in 1884) unless they paid the steep 'falla' exemption; Vandala forced farmers to sell quotas of crops to the government at below-market prices often paid in promissory notes. Meanwhile, the Manila-Acapulco Galleon Trade (1565–1815) enriched Manila merchants via Chinese silk-for-Mexican silver arbitrage while neglecting rural infrastructure."
                        ),
                        example = "Opening Manila to world trade (1834) and completing the Suez Canal (1869) slashed Madrid-Manila voyage time from months to ~30 days, letting wealthy native/mestizo agricultural families send sons (Rizal, Lopez Jaena, Luna) to European universities.",
                        quickCheck = RichQuickCheck(
                            question = "What monetary fee allowed male Filipinos to avoid rendering 40-day forced labor under Polo y Servicio?",
                            answer = "The 'falla'—whose high cost meant wealthy elites escaped forced labor while rural peasants bore it disproportionately."
                        )
                    ),
                    RichLessonSection(
                        type = RichSectionType.EXPLAIN,
                        heading = "1872 Watershed -> Propaganda Assimilation -> 1896 Separation",
                        paragraphs = listOf(
                            "When Gov.-Gen. Carlos Maria de la Torre's brief liberal reforms (1869–1871) were reversed by Rafael Izquierdo, the 1872 Cavite Mutiny gave Spanish conservatives a pretext to execute Mariano Gomez, Jose Burgos, and Jacinto Zamora—uniting secularization grievances with nascent national identity.",
                            "The Propaganda Movement (La Solidaridad, 1889–1895) initially sought peaceful assimilation: making the Philippines a regular province of Spain with representation in the Spanish Cortes, press freedom, and expulsion/secularization of friars. When Madrid ignored these reforms and arrested Rizal upon founding La Liga Filipina (July 1892), Andres Bonifacio concluded diplomacy was exhausted and launched the Katipunan for total independence."
                        ),
                        example = "Compare leadership goals: M.H. del Pilar & Lopez Jaena lobbied Spanish parliamentarians in Madrid; Bonifacio & Jacinto organized secret triangular cells ('sistemang tatsulok') among Manila artisans and peasants."
                    ),
                    RichLessonSection(
                        type = RichSectionType.DISCUSS,
                        heading = "Tejeros Factionalism, Biak-na-Bato & the 1899 Malolos Republic",
                        paragraphs = listOf(
                            "Internal tension between Magdalo (Aguinaldo's Cavite elite faction) and Magdiwang (Bonifacio-allied faction) fractured revolutionary unity at the March 1897 Tejeros Convention, where Daniel Tirona's insult led Bonifacio to declare proceedings void via the Acta de Tejeros, ending in Bonifacio's execution.",
                            "Despite the December 1897 Pact of Biak-na-Bato truce, returning exiles proclaimed Independence in Kawit (June 12, 1898; Marcha Nacional Filipina composed by Julian Felipe, lyrics later by Jose Palma) and inaugurated Asia's first democratic constitutional republic in Malolos (Jan 23, 1899)."
                        ),
                        example = "Felipe Calderon's 1899 Malolos Constitution featured a strong unicameral Assembly and Church-State separation (narrowly approved by one vote over Mabini's objections)."
                    ),
                    RichLessonSection(
                        type = RichSectionType.SYNTHESIZE,
                        heading = "Revolutionary Logic & Key Aliases",
                        paragraphs = listOf(
                            "Keep revolutionary pen names and roles razor-sharp: Rizal = Dimasalang / Laong Laan; Del Pilar = Plaridel (editor after Lopez Jaena); Lopez Jaena = Diego Laura (founder of La Solidaridad); Bonifacio = Maypagasa / Agapito Bagumbayan; Jacinto = Pingkian / Dimasilaw; Mabini = Dakilang Lumpo (Brains of the Revolution)."
                        ),
                        example = "Remember 'Diariong Tagalog' (1882) was co-founded by Marcelo H. del Pilar as the first bilingual Spanish-Tagalog nationalist daily."
                    )
                ),
                commonlyConfused = listOf(
                    CommonlyConfusedEntry(
                        topicId = "top_ph_spanish_rev",
                        confusion = "Propaganda Movement Goals vs. Katipunan Goals",
                        whyRightAnswerIsRight = "The Propaganda Movement fought for assimilation—treating the Philippines as a province of Spain with equal civic rights and Cortes seats. The Katipunan fought for complete political separation and sovereign independence.",
                        tryIt = CommonlyConfusedTryIt(
                            stem = "Which objective belonged to the Propaganda Movement rather than the Katipunan?",
                            choices = listOf(
                                "Armed overthrow of Spanish sovereignty in Luzon",
                                "Representation of the Philippines in the Spanish Cortes",
                                "Drafting a sovereign republican constitution in Malolos",
                                "Secret triangular cell recruitment for immediate uprising"
                            ),
                            answerIndex = 1,
                            rationales = listOf(
                                "Armed separation was the Katipunan's goal, not the reformist Propagandists'.",
                                "Correct: Propagandists sought peaceful assimilation and parliamentary representation in Spain.",
                                "Malolos was the First Philippine Republic in 1898–1899.",
                                "Triangular secret recruitment ('tatsulok') belonged to the Katipunan."
                            )
                        )
                    )
                ),
                unitKeyFacts = UnitKeyFactsTable(
                    title = "Colonial to Revolutionary Milestones",
                    headers = listOf("Event / Law", "Date", "Causal Impact"),
                    rows = listOf(
                        listOf("Suez Canal Opening", "1869", "Accelerated Ilustrado travel & liberal ideas"),
                        listOf("GOMBURZA Execution", "Feb 17, 1872", "Galvanized Rizal & secular nationalism"),
                        listOf("Katipunan Founding", "July 7, 1892", "Shift from reformism to armed independence"),
                        listOf("Malolos Republic", "Jan 23, 1899", "First constitutional republic in Asia")
                    )
                ),
                mnemonic = "La Solidaridad Founders/Editors: J-P (Jaena first, Plaridel next) • Brains: Jacinto = Katipunan, Mabini = Revolution.",
                sources = listOf(
                    LessonSourceClaim("Mass-based dynamics of the 1896 Revolution and Tejeros.", "Agoncillo, T. A. (1956). The Revolt of the Masses."),
                    LessonSourceClaim("Reformist objectives and ideological evolution of the Propagandists.", "Schumacher, J. N. (1997). The Propaganda Movement 1880–1895.")
                )
            )
        ),

        DeepTopicSupplement(
            topicId = "top_ph_modern",
            estimatedMinutes = 18,
            extraTerms = listOf(
                KeyTerm("Payne-Aldrich Act (1909)", "Established unequal partial free trade binding Philippine agricultural exports to US tariff dependence."),
                KeyTerm("Parity Rights (1946)", "Forced constitutional amendment tied to Bell Trade Act grants giving Americans equal rights to Philippine resources."),
                KeyTerm("Writ of Habeas Corpus", "Constitutional safeguard against arbitrary arrest—suspended prior to Proclamation 1081 in 1971.")
            ),
            extraBoardTips = listOf(
                "Sequence the US Independence Laws chronologically: Cooper Act (1902 Assembly) -> Jones Law (1916 All-Filipino Senate + Preamble pledge) -> Hare-Hawes-Cutting (1933 OsRox, rejected by Quezon) -> Tydings-McDuffie (1934 10-year Commonwealth)."
            ),
            richContent = RichLessonContent(
                topicId = "top_ph_modern",
                part = "GE-B",
                learningOutcome = "Analyze the legal, economic, and democratic consequences of American tutelage, WWII occupation, post-war dependency, Martial Law, and post-EDSA restoration.",
                hook = "Why did the Philippines gain political independence on July 4, 1946 yet still amend its own 1935 Constitution to grant foreigners equal access to land and mines? Because economic reconstruction aid under the Bell Trade Act was conditioned on 'Parity Rights.'",
                objectives = listOf(
                    "Trace the sequential US organic statutes from Cooper Act (1902) to Tydings-McDuffie (1934).",
                    "Examine post-1946 neo-colonial economic treaties (Bell Trade, Parity, Laurel-Langley) vs. nationalist pushback.",
                    "Evaluate the legal mechanisms and civic resistance behind Martial Law (1972–1981) and EDSA People Power (1986)."
                ),
                sections = listOf(
                    RichLessonSection(
                        type = RichSectionType.DEFINE,
                        heading = "American Tutelage: Political Filipinization vs. Economic Dependency",
                        paragraphs = listOf(
                            "McKinley's 'Benevolent Assimilation' paired counter-insurgency with public schooling (Thomasites, 1901) and incremental legislative participation. The Philippine Organic/Cooper Act (1902) opened the elected Lower House (1907, led by Osmeña and Quezon), while the Jones Law (1916) replaced the appointed Commission with an all-Filipino Senate and pledged independence once a 'stable government' existed.",
                            "Yet tariff policies (Payne-Aldrich 1909, Underwood-Simmons 1913) entrenched dependency on raw sugar, copra, and abaca exports to the US market—explaining why Quezon rejected Hare-Hawes-Cutting (objecting to indefinite US military bases) before securing the Tydings-McDuffie Act (1934)."
                        ),
                        example = "Notice the structural trade-off: US public education raised literacy and civic infrastructure while free-trade dependency delayed domestic industrialization.",
                        quickCheck = RichQuickCheck(
                            question = "Which 1916 US statute explicitly promised Philippine independence upon establishing a stable government and created an all-Filipino Senate?",
                            answer = "The Jones Law (Philippine Autonomy Act of 1916)."
                        )
                    ),
                    RichLessonSection(
                        type = RichSectionType.EXPLAIN,
                        heading = "WWII, Third Republic Reconstruction & Martial Law Governance",
                        paragraphs = listOf(
                            "During Japanese Occupation (1942–1945), the Japanese-sponsored Second Republic (Jose P. Laurel) operated under wartime duress while HUKBALAHAP and USAFFE guerrillas resisted. Post-war liberation left Manila devastated, compelling Congress under Manuel Roxas to accept the Bell Trade Act ($800M rehabilitation contingent on Parity Rights and a pegged ₱2:$1 peso-dollar rate).",
                            "Nationalist pushback emerged under Claro M. Recto and President Carlos P. Garcia ('Filipino First Policy'). On Sept 21, 1972, Ferdinand Marcos cited communist and secessionist threats under Proclamation 1081 to rule by decree, padlocked Congress, and ratified the 1973 Constitution—until the 1983 assassination of Ninoy Aquino and the 1986 snap election fraud triggered the peaceful four-day EDSA revolution."
                        ),
                        example = "Under President Diosdado Macapagal (1962), Philippine Independence Day was officially moved from July 4 back to June 12 to honor the 1898 Kawit declaration."
                    ),
                    RichLessonSection(
                        type = RichSectionType.DISCUSS,
                        heading = "Comparing Post-War Presidential Legacies",
                        paragraphs = listOf(
                            "Board items test distinct institutional hallmarks: Magsaysay created PACD/NARRA and restored HUK trust; Garcia launched Filipino First and austerity; Macapagal pushed RA 3844 (Agricultural Land Reform Code) and Maphilindo; Cory Aquino restored democratic institutions via the 1987 Constitution, CARL (RA 6657), and LGC (RA 7160)."
                        ),
                        example = "Wait closely: Corazon Aquino first governed under a revolutionary 'Freedom Constitution' (Proclamation No. 3) before the Feb 2, 1987 plebiscite."
                    ),
                    RichLessonSection(
                        type = RichSectionType.SYNTHESIZE,
                        heading = "Chronological & Statutory Anchor Table",
                        paragraphs = listOf(
                            "Always connect laws to their exact mechanism: 1902 = Assembly; 1916 = Senate + Independence Promise; 1934 = 10-Yr Commonwealth; 1946 = Bell Trade/Parity; 1972 = Proc. 1081; 1986 = EDSA."
                        ),
                        example = "When asked which president signed the Local Government Code (RA 7160), answer Corazon Aquino (Oct 10, 1991)—authored by Sen. Aquilino Pimentel Jr."
                    )
                ),
                commonlyConfused = listOf(
                    CommonlyConfusedEntry(
                        topicId = "top_ph_modern",
                        confusion = "Hare-Hawes-Cutting Act (1933) vs. Tydings-McDuffie Act (1934)",
                        whyRightAnswerIsRight = "Both were 10-year Commonwealth transition bills, but Hare-Hawes-Cutting (secured by Osmeña-Roxas) was rejected by the Quezon-led Philippine Legislature due to vague military reservation clauses; Tydings-McDuffie slightly revised the bases terms to pass.",
                        tryIt = CommonlyConfusedTryIt(
                            stem = "Which US law actually served as the enabling charter for the 1935 Philippine Commonwealth?",
                            choices = listOf(
                                "Philippine Organic Act of 1902",
                                "Hare-Hawes-Cutting Act",
                                "Tydings-McDuffie Act",
                                "Bell Trade Act"
                            ),
                            answerIndex = 2,
                            rationales = listOf(
                                "The 1902 Cooper Act created the 1907 Philippine Assembly, not the 1935 Commonwealth.",
                                "Hare-Hawes-Cutting was rejected by the Philippine Senate in 1933.",
                                "Correct: Tydings-McDuffie (1934) authorized the 1935 Constitutional Convention and 10-year Commonwealth.",
                                "Bell Trade Act was a 1946 post-war economic rehabilitation law."
                            )
                        )
                    )
                ),
                unitKeyFacts = UnitKeyFactsTable(
                    title = "American Era to Contemporary Statutes",
                    headers = listOf("Statute / Proclamation", "Year", "Core Provision"),
                    rows = listOf(
                        listOf("Cooper Act", "1902", "Bill of Rights + elected Philippine Assembly"),
                        listOf("Jones Law", "1916", "All-Filipino Senate + independence pledge"),
                        listOf("Tydings-McDuffie", "1934", "10-year Commonwealth; 1935 Constitution"),
                        listOf("Proclamation 1081", "1972", "Declared nationwide Martial Law")
                    )
                ),
                mnemonic = "C-J-T Chain: 1902 Cooper (Assembly) -> 1916 Jones (Senate) -> 1934 Tydings (Commonwealth).",
                sources = listOf(
                    LessonSourceClaim("Analysis of post-war parity rights and Philippine economic nationalism.", "Constantino, R. & Constantino, L. R. The Philippines: The Continuing Past.")
                )
            )
        ),

        DeepTopicSupplement(
            topicId = "top_ge_ethics",
            estimatedMinutes = 18,
            extraTerms = listOf(
                KeyTerm("Moral Agent vs. Moral Dilemma", "A genuine moral dilemma traps an agent between two competing duties where choosing either violates the other."),
                KeyTerm("Consequentialism vs. Deontology", "Consequentialism weighs outcomes (utility), while Deontology enforces duties and rights regardless of payoff."),
                KeyTerm("Post-Conventional Level", "Kohlberg's highest reasoning stage grounded in social contract rights and universal ethical principles.")
            ),
            extraBoardTips = listOf(
                "For Kohlberg items, ALWAYS look at the REASON behind the decision—two people can make the same choice at completely different moral stages!"
            ),
            richContent = RichLessonContent(
                topicId = "top_ge_ethics",
                part = "GE-B",
                learningOutcome = "Evaluate moral dilemmas rigorously by separating motivation, duty, character, and outcome across Kohlberg, Kant, Aristotle, and Utilitarianism.",
                hook = "Two teachers refuse to leak an exam: Teacher A refuses because she fears losing her PRC license; Teacher B refuses because cheating violates academic justice for all learners. Same behavior—why does moral psychology rank them worlds apart?",
                objectives = listOf(
                    "Distinguish authentic moral dilemmas from prudential temptations or technical problems.",
                    "Classify reasoning across Kohlberg's six stages based on justification rather than outward action.",
                    "Contrast Virtue Ethics (Aristotle), Deontology (Kant), and Utilitarianism (Mill) on hard classroom cases."
                ),
                sections = listOf(
                    RichLessonSection(
                        type = RichSectionType.DEFINE,
                        heading = "Moral Frameworks: Duty, Utility, and Character",
                        paragraphs = listOf(
                            "Normative ethics answers 'What makes an action right?' through three distinct lenses. Aristotle's Virtue Ethics asks 'What kind of person does this habit form?': moral virtues (courage, temperance, justice) lie at the rational Golden Mean between excess (rashness) and deficiency (cowardice), cultivated via phronesis (practical wisdom) toward eudaimonia (human flourishing).",
                            "Immanuel Kant's Deontology grounds morality in unconditional rational duty—the Categorical Imperative: (1) act only on maxims you can will as universal law without contradiction, and (2) treat humanity always as an end in itself, never merely as a tool. By contrast, Bentham and Mill's Utilitarianism judges acts by aggregate consequences—maximizing net well-being and minimizing suffering."
                        ),
                        example = "Framing one innocent person to stop a riot might maximize short-term utility (Act Utilitarianism), yet Kant strictly forbids it because it uses a person merely as a means.",
                        quickCheck = RichQuickCheck(
                            question = "A teacher grades strictly by merit despite losing popularity, arguing that every educator owes fair evaluation universally. Which framework best fits?",
                            answer = "Kantian Deontology—duty-bound adherence to universalizable justice over personal advantage or popularity."
                        )
                    ),
                    RichLessonSection(
                        type = RichSectionType.EXPLAIN,
                        heading = "Kohlberg's Diagnostic Logic: Reason Over Behavior",
                        paragraphs = listOf(
                            "In Lawrence Kohlberg's Heinz dilemma, moral maturity is NEVER scored by whether Heinz steals the drug—it is scored solely by his justification:",
                            "Pre-Conventional (Self-interest): Stage 1 avoids punishment; Stage 2 trades favors ('what's in it for me?'). Conventional (Social approval/order): Stage 3 seeks 'good boy/girl' approval; Stage 4 upholds fixed rules/law-and-order for social stability. Post-Conventional (Principled ethics): Stage 5 evaluates laws via democratic social contract; Stage 6 appeals to universal conscience and human dignity even against unjust laws."
                        ),
                        example = "'I shouldn't steal because the law exists to keep society safe, even if I sympathize with Heinz' = Stage 4 (Law & Order). 'Saving an irreplaceable human life outranks property rights as a universal principle' = Stage 6."
                    ),
                    RichLessonSection(
                        type = RichSectionType.DISCUSS,
                        heading = "Cultural Relativism vs. Universal Human Rights",
                        paragraphs = listOf(
                            "Ethical inquiry separates descriptive cultural relativism ('cultures hold different customs') from normative relativism ('whatever a group approves is automatically right'). If normative relativism were strictly true, moral reformers like Jose Rizal or anti-apartheid leaders would be 'immoral' simply for disagreeing with dominant law."
                        ),
                        example = "James Rachels argued that even across diverse cultures, universal baseline norms (honesty, protection of infants, prohibition of murder) must exist for any society to survive."
                    ),
                    RichLessonSection(
                        type = RichSectionType.SYNTHESIZE,
                        heading = "Moral Reasoning Protocol for Board Items",
                        paragraphs = listOf(
                            "Step 1: Isolate the rationale ('to avoid jail', 'to keep peace', 'for universal dignity'). Step 2: Match normative cues—'Golden Mean/character' = Aristotle; 'duty/means vs. ends/universal law' = Kant; 'greatest good for greatest number' = Mill/Bentham; 'freedom & authenticity despite angst' = Existentialism."
                        ),
                        example = "In Scott Rae's 7-Step Moral Reasoning Model, gathering facts and identifying ethical issues precedes weighing alternatives and checking conscience."
                    )
                ),
                commonlyConfused = listOf(
                    CommonlyConfusedEntry(
                        topicId = "top_ge_ethics",
                        confusion = "Kohlberg Stage 4 (Law & Order) vs. Stage 6 (Universal Ethical Principles)",
                        whyRightAnswerIsRight = "Stage 4 obeys existing laws because breaking rules threatens social order; Stage 6 prioritizes universal human dignity and justice, knowingly accepting legal penalties when positive law violates moral conscience.",
                        tryIt = CommonlyConfusedTryIt(
                            stem = "A civic teacher peacefully joins an unauthorized march to protest an unconstitutional policy harming indigenous children, accepting arrest willingly. Which Kohlberg stage guides her?",
                            choices = listOf(
                                "Stage 2: Instrumental Relativist",
                                "Stage 3: Interpersonal Concordance",
                                "Stage 4: Law and Order",
                                "Stage 6: Universal Ethical Principles"
                            ),
                            answerIndex = 3,
                            rationales = listOf(
                                "She is not acting for selfish reward.",
                                "Protesting authorities contradicts conformity for peer approval.",
                                "Stage 4 forbids breaking official laws; here she privileges justice over an unjust rule.",
                                "Correct: principled moral conscience prioritizing universal children's rights."
                            )
                        )
                    )
                ),
                unitKeyFacts = UnitKeyFactsTable(
                    title = "Kohlberg Stages & Ethical Frameworks",
                    headers = listOf("Stage / Theory", "Core Criterion", "Diagnostic Cue"),
                    rows = listOf(
                        listOf("Kohlberg 1–2", "Avoid pain / self-reward", "'I'll get caught' / 'You owe me'"),
                        listOf("Kohlberg 3–4", "Approval / obey law", "'What will people think?' / 'It's the rule'"),
                        listOf("Kohlberg 5–6", "Social contract / conscience", "'Rights outrank unjust statutes'"),
                        listOf("Aristotle / Kant / Mill", "Virtue / Duty / Outcome", "Mean / Categorical Imp. / Greatest Good")
                    )
                ),
                mnemonic = "Kohlberg 1-2 = ME, 3-4 = WE/LAW, 5-6 = UNIVERSAL DIGNITY.",
                sources = listOf(
                    LessonSourceClaim("Elements of Moral Philosophy critique of relativism and comparison of Kant, Mill, and Aristotle.", "Rachels, J. The Elements of Moral Philosophy.")
                )
            )
        ),

        DeepTopicSupplement(
            topicId = "top_ge_art_rizal",
            estimatedMinutes = 18,
            extraTerms = listOf(
                KeyTerm("Bayan vs. Nacion", "Rizal's project shifted loyalty from fragmented regionalism toward an imagined national moral community."),
                KeyTerm("Sucesos de las Islas Filipinas", "Antonio de Morga's 1609 chronicle annotated by Rizal (1890) to recover pre-colonial dignity."),
                KeyTerm("Dapitan Civic Model", "Rizal's 1892–1896 exile reforms—school, water system, clinic, cooperative—practicing enlightenment ideals locally.")
            ),
            extraBoardTips = listOf(
                "Separate Noli Me Tangere (Madrid/Berlin, 1887, dedicated to the Fatherland, social cancer diagnosis) from El Filibusterismo (Ghent, 1891, dedicated to GOMBURZA, critique of vengeance)."
            ),
            richContent = RichLessonContent(
                topicId = "top_ge_art_rizal",
                part = "GE-B",
                learningOutcome = "Analyze the philosophical evolution from Rizal's reformist historiography and Noli/Fili social critique to his Dapitan civic praxis and RA 1425 debates.",
                hook = "Why did Simoun's dynamite plot in 'El Filibusterismo' fail not just politically but morally? Through Padre Florentino's closing verdict, Rizal argued that corrupt hatred cannot birth a just republic.",
                objectives = listOf(
                    "Contextualize RA 1425 (1956), the Recto-Laurel compromise, and civic education objectives.",
                    "Compare ideological tensions between Noli Me Tangere (Ibarra vs. Elias) and El Filibusterismo (Simoun vs. Basilio/Padre Florentino).",
                    "Trace Rizal's historical arguments in Morga's Sucesos, 'The Indolence of the Filipinos', and 'The Philippines a Century Hence'."
                ),
                sections = listOf(
                    RichLessonSection(
                        type = RichSectionType.DEFINE,
                        heading = "RA 1425 (Rizal Law) & Civic Purpose",
                        paragraphs = listOf(
                            "Enacted on June 12, 1956 amidst post-war fears of fading nationalism, Republic Act No. 1425 (authored by Claro M. Recto and sponsored by Jose P. Laurel) mandated all public and private schools, colleges, and universities to teach Rizal's life, works, and unexpurgated versions of 'Noli Me Tangere' and 'El Filibusterismo'.",
                            "Strong opposition from Catholic hierarchies argued compulsory unexpurgated reading violated religious conscience. Laurel forged the legislative compromise: unexpurgated editions remained mandatory in collegiate libraries and general courses, while religious exemptions applied strictly to specific college students filing sworn conscientious statements—leaving core study universal."
                        ),
                        example = "Notice how RA 1425 treats Rizal not as a flawless demigod, but as a source of critical civic reflection against colonial dependency and apathy."
                    ),
                    RichLessonSection(
                        type = RichSectionType.EXPLAIN,
                        heading = "From Noli Me Tangere (1887) to El Filibusterismo (1891)",
                        paragraphs = listOf(
                            "In Noli Me Tangere (meaning 'Touch Me Not', John 20:17), Crisostomo Ibarra returns from Europe trusting peaceful assimilation and school-building, while Elias embodies peasant structural suffering and warns reform without dismantling friar-state impunity will fail. Maximo Viola financed Noli's Berlin printing.",
                            "Four years later—after the Calamba agrarian eviction of his own family—Rizal published El Filibusterismo in Ghent (financed by Valentin Ventura) and dedicated it to GOMBURZA. Here Ibarra returns as Simoun, trying to provoke revolution through corruption and vengeance. Yet Padre Florentino rejects violent hatred and tells youth the true sword is intellectual, moral, and civic readiness."
                        ),
                        example = "Key character foil: Elias sacrifices himself urging Basilio to keep studying and never forget those who fell in the night; Simoun weaponizes Basilio's trauma until moral clarity stops the bomb."
                    ),
                    RichLessonSection(
                        type = RichSectionType.DISCUSS,
                        heading = "Rizal as Historian & Social Scientist: Morga & Indolence",
                        paragraphs = listOf(
                            "Before writing Fili, Rizal spent months at the British Museum annotating Antonio de Morga's 1609 'Sucesos de las Islas Filipinas' to prove Filipinos possessed metallurgy, maritime trade, and law before Spanish arrival—and thus Spain's rule had caused civilizational regression rather than uplift.",
                            "In 'Sobre la Indolencia de los Filipinos' (1890), Rizal systematically refuted the racial stereotype of Filipino laziness by identifying structural causes: tropical climate physics, depopulation from galleon/war levies, absence of economic incentives under forced confiscation, and defective education."
                        ),
                        example = "In 'Filipinas Dentro de Cien Años' (1889–1890), Rizal accurately predicted Spain would lose the colony if it refused reforms—and warned that an expansionist United States might step in next."
                    ),
                    RichLessonSection(
                        type = RichSectionType.SYNTHESIZE,
                        heading = "Rizal's Biographic & Literary Verification Guide",
                        paragraphs = listOf(
                            "Lock down core facts without mixing publications: Noli (Berlin 1887, Viola, Fatherland) vs. Fili (Ghent 1891, Ventura, GOMBURZA); Tondo founding of La Liga Filipina (July 3, 1892) -> Dapitan exile (1892–1896) -> Bagumbayan execution (Dec 30, 1896); 'Sa Aking Mga Kabata' authorship is historically disputed by modern scholars (Virgilio Almario, Ambeth Ocampo)."
                        ),
                        example = "Rizal's first formal essay in Diariong Tagalog was 'El Amor Patrio' (1882) under pen name Laong Laan."
                    )
                ),
                commonlyConfused = listOf(
                    CommonlyConfusedEntry(
                        topicId = "top_ge_art_rizal",
                        confusion = "Noli Me Tangere vs. El Filibusterismo Dedications & Patrons",
                        whyRightAnswerIsRight = "Noli (1887, Berlin) was funded by Maximo Viola and dedicated to the suffering Filipino Fatherland ('A Mi Patria'); El Fili (1891, Ghent) was funded by Valentin Ventura and dedicated to the executed priests GOMBURZA.",
                        tryIt = CommonlyConfusedTryIt(
                            stem = "Which pairing accurately describes El Filibusterismo?",
                            choices = listOf(
                                "Published in Berlin (1887), financed by Maximo Viola, dedicated to Maria Clara",
                                "Published in Ghent (1891), financed by Valentin Ventura, dedicated to GOMBURZA",
                                "Published in Madrid (1889), financed by Paciano, dedicated to Blumentritt",
                                "Published in Ghent (1891), financed by Maximo Viola, dedicated to La Liga"
                            ),
                            answerIndex = 1,
                            rationales = listOf(
                                "Berlin 1887 and Maximo Viola belong to Noli Me Tangere.",
                                "Correct: Valentin Ventura funded Ghent printing in 1891; dedicated to Fathers Gomez, Burgos, and Zamora.",
                                "Wrong location, date, and dedication.",
                                "Viola financed Noli, not El Fili."
                            )
                        )
                    )
                ),
                unitKeyFacts = UnitKeyFactsTable(
                    title = "Rizal's Major Works & Analytical Thesis",
                    headers = listOf("Work", "Year / Place", "Central Thesis"),
                    rows = listOf(
                        listOf("Noli Me Tangere", "1887 • Berlin", "Diagnoses colonial social cancer; Elias vs. Ibarra"),
                        listOf("Sucesos Annotations", "1890 • London/Paris", "Proves thriving pre-colonial civilization"),
                        listOf("Indolence of Filipinos", "1890 • La Solidaridad", "Laziness is colonial disincentive, not racial trait"),
                        listOf("El Filibusterismo", "1891 • Ghent", "Warns against vengeful revolution without virtue")
                    )
                ),
                mnemonic = "N-B-V-P (Noli, Berlin, Viola, Patria) vs. F-G-V-G (Fili, Ghent, Ventura, GOMBURZA).",
                sources = listOf(
                    LessonSourceClaim("Text and legislative history of the Rizal Law.", "Republic Act No. 1425 (1956); Laurel-Recto Senate Debates.")
                )
            )
        ),

        DeepTopicSupplement(
            topicId = "top_ge_contemp_world",
            estimatedMinutes = 16,
            extraTerms = listOf(
                KeyTerm("Wallerstein World-Systems", "Global capitalist division across Core (high-tech capital), Semi-Periphery, and Periphery (raw labor/resources)."),
                KeyTerm("Glocalization", "Adapting global products, norms, or media to local cultural contexts (Robertson)."),
                KeyTerm("Westphalian Sovereignty", "State-centric international order recognizing territorial non-interference—challenged by transnational crises.")
            ),
            extraBoardTips = listOf(
                "Separate Bretton Woods trio clearly: IMF = short-term balance-of-payments/currency crises; World Bank = long-term infrastructure & poverty loans; GATT/WTO = trade tariffs & rules."
            ),
            richContent = RichLessonContent(
                topicId = "top_ge_contemp_world",
                part = "GE-C",
                learningOutcome = "Analyze globalization's economic architecture, sovereign trade-offs, ASEAN integration, migration dynamics, and the 2030 UN SDGs.",
                hook = "Why can a financial shock in New York or a semiconductor shortage in Taiwan instantly raise food and transport prices in Manila? Because global supply chains bind local prices to transnational institutions.",
                objectives = listOf(
                    "Differentiate IMF, World Bank, and WTO functions within the post-WWII economic order.",
                    "Compare Global North-South structural inequality using Wallerstein's World-Systems lens.",
                    "Connect Philippine migration (OFW remittances vs. brain drain) to ASEAN pillars and UN SDGs."
                ),
                sections = listOf(
                    RichLessonSection(
                        type = RichSectionType.DEFINE,
                        heading = "Dimensions & Paradoxes of Globalization",
                        paragraphs = listOf(
                            "Manfred Steger defines globalization not merely as borderless commerce, but as the expansion and intensification of social relations and consciousness across world-time and world-space. It operates asymmetrically across economic, political, cultural, and ecological dimensions.",
                            "Cultural homogenization ('McDonaldization') competes against glocalization (e.g., Jollibee adapting global fast-food formats to sweet Filipino flavor profiles and overseas diaspora hubs). Meanwhile, economic integration pulls capital across borders even as labor mobility remains tightly policed by national visas."
                        ),
                        example = "While digital services outsource IT work instantaneously to Manila and Cebu, Filipino nurses still face strict licensing barriers and family separation abroad."
                    ),
                    RichLessonSection(
                        type = RichSectionType.EXPLAIN,
                        heading = "Global Institutions & World-Systems Analysis",
                        paragraphs = listOf(
                            "Immanuel Wallerstein categorizes nations into Core (wealthy, high-value manufacturing/finance), Periphery (raw mineral/agricultural extraction and low-wage labor), and Semi-Periphery (newly industrializing hubs like China, Brazil, or ASEAN manufacturing corridors) that buffer system tensions.",
                            "At the institutional level, the 1944 Bretton Woods system established the IMF (macroeconomic stabilization and emergency liquidity—often with controversial structural adjustment conditions) and World Bank (long-term development projects), later joined by the WTO (1995, enforcing multilateral trade dispute settlement)."
                        ),
                        example = "IMF loans fix acute foreign-exchange shortages, whereas World Bank IBRD/IDA funds roads, irrigation, and school resilience."
                    ),
                    RichLessonSection(
                        type = RichSectionType.DISCUSS,
                        heading = "ASEAN Regionalism, Migration & Climate Justice",
                        paragraphs = listOf(
                            "Unlike the supranational European Union (which shares a single currency and parliament), ASEAN (1967) functions through consensus ('ASEAN Way') and strict non-interference across three community pillars: Political-Security (APSC), Economic (AEC), and Socio-Cultural (ASCC).",
                            "Global South countries like the Philippines contribute minimally to cumulative historical greenhouse emissions yet suffer disproportionate typhoon intensification—driving climate justice demands for Loss and Damage financing under UN frameworks."
                        ),
                        example = "Remittances exceed 8% of Philippine GDP, boosting household education and consumer demand while exposing families to care-drain and host-country geopolitical shocks."
                    ),
                    RichLessonSection(
                        type = RichSectionType.SYNTHESIZE,
                        heading = "Global Systems Quick Discrimination Guide",
                        paragraphs = listOf(
                            "Check institution vs. crisis: Currency reserve crash -> IMF; Rural dam/poverty loan -> World Bank; Tariff dumping dispute -> WTO; 17 Sustainable Goals (2015–2030) -> UN Agenda 2030 (succeeding the 8 MDGs)."
                        ),
                        example = "Remember the 5 founding ASEAN states (1967): Indonesia, Malaysia, Philippines, Singapore, Thailand (later joined by Brunei, Vietnam, Laos, Myanmar, Cambodia)."
                    )
                ),
                commonlyConfused = listOf(
                    CommonlyConfusedEntry(
                        topicId = "top_ge_contemp_world",
                        confusion = "IMF vs. World Bank vs. WTO",
                        whyRightAnswerIsRight = "IMF stabilizes short-term exchange rates and balance of payments; World Bank finances long-term development and poverty reduction projects; WTO regulates trade rules and resolves tariff disputes.",
                        tryIt = CommonlyConfusedTryIt(
                            stem = "Two member states clash over discriminatory agricultural import tariffs. Which international body formally adjudicates this trade dispute?",
                            choices = listOf("International Monetary Fund", "World Bank", "World Trade Organization", "UN Security Council"),
                            answerIndex = 2,
                            rationales = listOf(
                                "IMF handles monetary policy and macro stabilization.",
                                "World Bank provides development financing.",
                                "Correct: WTO administers multilateral trade agreements and dispute resolution.",
                                "Security Council addresses armed threats to peace."
                            )
                        )
                    )
                ),
                unitKeyFacts = UnitKeyFactsTable(
                    title = "Global Governance & Regional Frameworks",
                    headers = listOf("Institution / Model", "Origin", "Distinctive Function"),
                    rows = listOf(
                        listOf("IMF & World Bank", "1944 Bretton Woods", "Monetary stability (IMF) vs. Development loans (WB)"),
                        listOf("ASEAN", "Aug 8, 1967 Bangkok", "APSC, AEC, ASCC consensus regionalism"),
                        listOf("Wallerstein Theory", "World-Systems", "Core, Semi-Periphery, Periphery inequality"),
                        listOf("UN SDGs", "2015–2030", "17 universal sustainability goals")
                    )
                ),
                mnemonic = "IMF = Money stability • World Bank = Building projects • WTO = Trade tariffs.",
                sources = listOf(
                    LessonSourceClaim("Steger's multidimensional taxonomy of globalization.", "Steger, M. B. Globalization: A Very Short Introduction."),
                    LessonSourceClaim("ASEAN Charter and Three Community Pillars.", "ASEAN Secretariat (2007). The ASEAN Charter.")
                )
            )
        ),

        DeepTopicSupplement(
            topicId = "top_ge_self",
            estimatedMinutes = 16,
            extraTerms = listOf(
                KeyTerm("I vs. Me (Mead)", "'Me' internalizes socialized norms and expectations; 'I' is the spontaneous, creative active self responding back."),
                KeyTerm("Self-Discrepancy (Higgins)", "Tension among Actual, Ideal, and Ought selves triggers dejection or agitation when misaligned."),
                KeyTerm("Dweck Growth Mindset", "Belief that intelligence and mastery develop through deliberate effort, feedback, and strategy.")
            ),
            extraBoardTips = listOf(
                "Pair identity thinkers cleanly: Plato/Descartes (Dualism) vs. Locke (Memory continuity) vs. Hume (Bundle of perceptions) vs. Merleau-Ponty (Embodied subjectivity)."
            ),
            richContent = RichLessonContent(
                topicId = "top_ge_self",
                part = "GE-C",
                learningOutcome = "Synthesize philosophical, sociological, psychological, and Filipino Kapwa accounts of identity to support learner mental health and self-regulation.",
                hook = "Why do two students with identical grades experience opposite motivation after failing one quiz? Because 'self' is not a fixed object—it is shaped by social mirrors, mindset beliefs, and emotional regulation.",
                objectives = listOf(
                    "Contrast classical philosophical accounts of selfhood (Rationalism, Empiricism, Phenomenology).",
                    "Apply sociological self-formation (Cooley, Mead) and humanistic congruence (Carl Rogers).",
                    "Integrate Sikolohiyang Pilipino's Kapwa and digital citizenship wellness into teacher practice."
                ),
                sections = listOf(
                    RichLessonSection(
                        type = RichSectionType.DEFINE,
                        heading = "Philosophical Foundations: Mind, Bundle, and Embodied Self",
                        paragraphs = listOf(
                            "Across philosophy, selfhood shifts from substance to process. Rene Descartes ('Cogito, ergo sum') anchored personal identity in a thinking immaterial mind separate from body (Dualism), whereas David Hume found no permanent 'self'—only a rapid bundle of shifting impressions and perceptions.",
                            "Maurice Merleau-Ponty bridged the split through Phenomenology: mind and body are inseparable ('embodied subjectivity'), meaning we perceive and inhabit the world through lived bodily action, not as a ghost inside a machine."
                        ),
                        example = "A teacher suffering chronic sleep deprivation sees emotional impatience rise—demonstrating Merleau-Ponty's insight that bodily fatigue directly restructures conscious judgment."
                    ),
                    RichLessonSection(
                        type = RichSectionType.EXPLAIN,
                        heading = "Social Mirrors & Psychological Congruence",
                        paragraphs = listOf(
                            "Sociologically, identity emerges through interaction. Charles Horton Cooley's 'Looking-Glass Self' runs in three steps: (1) we imagine how we appear to others, (2) we imagine their judgment of that appearance, and (3) we develop pride or shame. George Herbert Mead explained children acquire this via Play Stage (imitating single roles) to Game Stage (coordinating multiple roles under the 'Generalized Other').",
                            "Psychologically, Carl Rogers emphasized unconditional positive regard to close the gap between Real Self and Ideal Self, while Albert Bandura showed Self-Efficacy grows primarily via mastery experiences, vicarious modeling, and social persuasion."
                        ),
                        example = "Praising specific problem-solving strategies rather than fixed labels ('You're smart') strengthens Bandura's self-efficacy and Dweck's growth mindset simultaneously."
                    ),
                    RichLessonSection(
                        type = RichSectionType.DISCUSS,
                        heading = "Filipino Personhood (Loob & Kapwa) & Digital Identity",
                        paragraphs = listOf(
                            "Western individualism treats autonomy as separation, whereas Virgilio Enriquez's Sikolohiyang Pilipino locates authentic Filipino identity inside Kapwa ('shared inner self' uniting self and other). Digital curation (social media personas) often breeds performative comparison unless anchored in metacognitive reflection and healthy boundaries."
                        ),
                        example = "Moving from 'ibang-tao' (outsider transaction) toward 'hindi-ibang-tao' (deep trust and solidarity) transforms classroom belonging."
                    ),
                    RichLessonSection(
                        type = RichSectionType.SYNTHESIZE,
                        heading = "Thinker-to-Concept Discrimination Guide",
                        paragraphs = listOf(
                            "Match cues effortlessly: Looking-Glass = Cooley; Generalized Other / I-Me = Mead; Real vs. Ideal Self = Rogers; Self-Efficacy = Bandura; Kapwa = Enriquez; Metacognition = Flavell."
                        ),
                        example = "Remember Zimmerman's Self-Regulated Learning cycle: Forethought -> Performance -> Self-Reflection."
                    )
                ),
                commonlyConfused = listOf(
                    CommonlyConfusedEntry(
                        topicId = "top_ge_self",
                        confusion = "Self-Esteem vs. Self-Efficacy vs. Metacognition",
                        whyRightAnswerIsRight = "Self-esteem is overall emotional self-worth; self-efficacy is task-specific confidence in one's ability to execute an action; metacognition is monitoring and adjusting one's own thinking strategies.",
                        tryIt = CommonlyConfusedTryIt(
                            stem = "A student says, 'I know I'm worthy as a person, but I still doubt I can pass statistics—so I'll switch from passive rereading to timed practice problems.' Which two concepts appear in order?",
                            choices = listOf(
                                "Low self-efficacy, then metacognition",
                                "High self-esteem, then self-actualization",
                                "Id-ego conflict, then looking-glass self",
                                "Metacognition, then fixed mindset"
                            ),
                            answerIndex = 0,
                            rationales = listOf(
                                "Correct: doubting statistics capability reflects low domain self-efficacy, and switching study strategy reflects metacognitive regulation.",
                                "Self-actualization is broad fulfillment, not strategic study adjustment.",
                                "Neither Freudian defense nor peer mirroring drives this adjustment.",
                                "Switching strategies demonstrates growth-oriented regulation, not fixed mindset."
                            )
                        )
                    )
                ),
                unitKeyFacts = UnitKeyFactsTable(
                    title = "Perspectives on the Self",
                    headers = listOf("Domain", "Key Thinker", "Signature Concept"),
                    rows = listOf(
                        listOf("Philosophy", "Descartes / Merleau-Ponty", "Cogito Dualism vs. Embodied Self"),
                        listOf("Sociology", "Cooley / Mead", "Looking-Glass Self / Generalized Other"),
                        listOf("Psychology", "Rogers / Bandura", "Congruence / Task Self-Efficacy"),
                        listOf("Filipino Psych", "Virgilio Enriquez", "Kapwa (shared identity)")
                    )
                ),
                mnemonic = "C-M-R-B-E: Cooley (Mirror), Mead (Game/Generalized Other), Rogers (Real/Ideal), Bandura (Belief in task), Enriquez (Kapwa).",
                sources = listOf(
                    LessonSourceClaim("Bandura's four sources of self-efficacy.", "Bandura, A. (1997). Self-Efficacy: The Exercise of Control."),
                    LessonSourceClaim("Cooley and Mead's symbolic interactionist accounts of the social self.", "Mead, G. H. (1934). Mind, Self, and Society.")
                )
            )
        ),

        DeepTopicSupplement(
            topicId = "top_ge_art_appreciation",
            estimatedMinutes = 16,
            extraTerms = listOf(
                KeyTerm("Four Planes of Art Analysis", "Alice Guillermo's Basic Semiotic, Iconic, Contextual, and Evaluative planes for reading Philippine art."),
                KeyTerm("Okir / Okkil", "Maranao and Tausug flowing organic geometric carving motif (sarimanok, naga, pako rabong)."),
                KeyTerm("Soulmaking", "Transforming personal chaos, craft, and lived memory into meaningful creative expression.")
            ),
            extraBoardTips = listOf(
                "Separate Philippine National Artists cleanly: Fernando Amorsolo (1st National Artist, 1972, romantic backlit genre), Victorio Edades (Father of Modern PH Painting), Napoleon Abueva (Modern PH Sculpture), Guillermo Tolentino (Classical Monuments)."
            ),
            richContent = RichLessonContent(
                topicId = "top_ge_art_appreciation",
                part = "GE-C",
                learningOutcome = "Apply visual elements, principles of design, semiotic critique, and Philippine indigenous-to-modern art lineages to interpret artworks analytically.",
                hook = "Why did Victorio Edades' 1928 painting 'The Builders'—dark, muscular, distorted laborers—shock Manila audiences trained on Amorsolo's golden rice fields? Because Edades replaced idealized beauty with Modernist truth and structural tension.",
                objectives = listOf(
                    "Distinguish visual elements (line, color, value, texture) from structural principles (balance, contrast, rhythm, proportion).",
                    "Apply Alice Guillermo's four semiotic/contextual planes to read artworks critically.",
                    "Classify Philippine visual masters, sculptors, indigenous gong ensembles, and textile traditions."
                ),
                sections = listOf(
                    RichLessonSection(
                        type = RichSectionType.DEFINE,
                        heading = "Elements vs. Principles of Design & Color Logic",
                        paragraphs = listOf(
                            "Analytic critique separates raw building blocks (Elements: line, shape, form, space, value, color, texture) from how an artist organizes them (Principles: balance, emphasis, movement, pattern, proportion, unity, variety).",
                            "Color relationships govern mood and visual hierarchy: complementary pairs (opposite on the color wheel, e.g., blue/orange) produce peak contrast and focal emphasis; analogous colors (adjacent neighbors) create calm harmony; value (chiaroscuro tint/shade) models three-dimensional volume even without color."
                        ),
                        example = "In Juan Luna's 'Spoliarium', diagonal red gladiator blood against shadowed stone vaults uses chiaroscuro and strong diagonal lines to drive movement and tragic empathy."
                    ),
                    RichLessonSection(
                        type = RichSectionType.EXPLAIN,
                        heading = "Philippine Aesthetic Lineages: Classical, Modern, and Indigenous",
                        paragraphs = listOf(
                            "Philippine sculpture traces two contrasting canons: Guillermo Tolentino's classical Greco-Roman monumentality (Bonifacio Monument, UP Oblation) vs. Napoleon Abueva's versatile Modernism ('Kiss of Judas', hardwood, metal, abstraction).",
                            "In indigenous heritage arts, aesthetics and sacred utility merge: Cordilleran gangsa flat bronze gongs accompany communal rites, Mindanao kulintang bossed gongs structure modal rhythms, T'boli women weave dream-inspired T'nalak abaca cloth (Lang Dulay, GAMABA), and Maranao artisans carve curvilinear Okir motifs."
                        ),
                        example = "Notice GAMABA (Gawad sa Manlilikha ng Bayan / RA 7355) honors living folk/indigenous masters (like Lang Dulay & Magdalena Gamayo), distinct from the Order of National Artists for fine/contemporary arts."
                    ),
                    RichLessonSection(
                        type = RichSectionType.DISCUSS,
                        heading = "Critical Reading Beyond 'I Like It'",
                        paragraphs = listOf(
                            "Art critic Alice Guillermo proposed analyzing artworks across four planes: Semiotic (elements/signifiers), Iconic (subject symbols and gestures), Contextual (social history, patronage, class/colonial tension), and Evaluative (aesthetic craft + humane significance)."
                        ),
                        example = "Luna's 1884 'Spoliarium' didn't merely depict Rome—via the contextual plane, Rizal read the dragged dead gladiators as colonized Filipinos stripped of dignity."
                    ),
                    RichLessonSection(
                        type = RichSectionType.SYNTHESIZE,
                        heading = "Quick Philippine Art & Architecture Identifier",
                        paragraphs = listOf(
                            "Lock down flagship pairings: Spoliarium = Juan Luna; Las Virgenes Cristianas = Felix Resurreccion Hidalgo; Planting Rice / Dalagang Bukid = Amorsolo; The Builders = Edades; Transparent Cubism = Vicente Manansala; San Agustin/Miagao/Paoay/Sta. Maria = 4 UNESCO Philippine Baroque Churches."
                        ),
                        example = "In music classification (Hornbostel-Sachs): Kulintang/Gangsa = Idiophone; Kudyapi = Chordophone; Kubing = Idiophone (jaw harp); Tongali = Aerophone."
                    )
                ),
                commonlyConfused = listOf(
                    CommonlyConfusedEntry(
                        topicId = "top_ge_art_appreciation",
                        confusion = "National Artist vs. GAMABA (Gawad sa Manlilikha ng Bayan)",
                        whyRightAnswerIsRight = "National Artists honor excellence in fine, modern, literary, architectural, and cinema arts; GAMABA (RA 7355) specifically honors traditional folk and indigenous community masters safeguarding living heritage.",
                        tryIt = CommonlyConfusedTryIt(
                            stem = "Lang Dulay of Lake Sebu was celebrated nationally for preserving sacred dream-woven T'nalak abaca ikat. Under which award is she honored?",
                            choices = listOf(
                                "Order of National Artists for Visual Arts",
                                "Gawad sa Manlilikha ng Bayan (GAMABA)",
                                "Palanca Hall of Fame",
                                "National Scientist Award"
                            ),
                            answerIndex = 1,
                            rationales = listOf(
                                "National Artists honors fine/modern studio traditions rather than traditional folk weavers.",
                                "Correct: Lang Dulay is a GAMABA (National Living Treasure) master under RA 7355.",
                                "Palanca awards recognize literary manuscripts.",
                                "National Scientist honors STEM researchers."
                            )
                        )
                    )
                ),
                unitKeyFacts = UnitKeyFactsTable(
                    title = "Philippine Art & Heritage Anchors",
                    headers = listOf("Artist / Tradition", "Movement / Form", "Signature Work"),
                    rows = listOf(
                        listOf("Fernando Amorsolo", "1st National Artist (1972)", "Backlit pastoral light ('Planting Rice')"),
                        listOf("Victorio Edades", "Father of Modern Painting", "'The Builders' (1928)"),
                        listOf("Napoleon Abueva", "Modern Sculpture", "Hardwood, bronze, abstract monuments"),
                        listOf("Lang Dulay (GAMABA)", "T'boli Weaving", "Sacred dream-patterned T'nalak cloth")
                    )
                ),
                mnemonic = "Amorsolo = Light & Rural Idyl • Edades = Modern Grit • Manansala = Transparent Cubism • Abueva = Modern Sculpture.",
                sources = listOf(
                    LessonSourceClaim("Four planes of Philippine art criticism.", "Guillermo, A. (2001). Image to Meaning: Essays on Philippine Art."),
                    LessonSourceClaim("National Living Treasures statutory mandate.", "Republic Act No. 7355 (Manlilikha ng Bayan Act).")
                )
            )
        )
    )
}
