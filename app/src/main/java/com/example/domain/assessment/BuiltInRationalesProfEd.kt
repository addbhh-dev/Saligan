package com.example.domain.assessment

/**
 * Comprehensive, concept-specific per-choice rationalizations for built-in
 * Professional Education items (q_pe01–q_pe_tch10) across all 6 core domains:
 * 1. Child & Adolescent Learners and Learning Principles
 * 2. The Teaching Profession & Legal Bases
 * 3. Facilitating Learner-Centered Teaching
 * 4. Curriculum Development & Instructional Design
 * 5. Assessment of Learning
 * 6. Technology for Teaching & Learning
 */
internal object BuiltInRationalesProfEd {
    val byQuestionId: Map<String, List<String>> = mapOf(
        // Area 1: Child & Adolescent Learners & Learning Principles (10 items)
        "q_pe01" to listOf(
            "Sensorimotor assimilation incorporates sensory objects into reflexive infant schemas (Piaget, ages 0–2), bearing no connection to adolescent essay prompts.",
            "Operant extinction withholds reinforcement to decrease an undesirable learned behavior, which does not provide instructional writing structures.",
            "Vygotsky's Zone of Proximal Development (ZPD) pairs temporary structured assistance (scaffolding) with progressive withdrawal as learners gain independent competence.",
            "Classical conditioning pairs an unconditioned stimulus with an involuntary physiological reflex (Pavlov), not temporary cognitive thesis-writing support."
        ),
        "q_pe_lrn02" to listOf(
            "Object permanence (mastered around 8 months in Piaget's sensorimotor stage) is the realization that physical objects continue to exist when hidden from view.",
            "Egocentrism is the Preoperational inability to view a situation from another person's perspective (e.g., Piaget's Three Mountain task), rather than understanding liquid volume.",
            "Conservation (achieved in Concrete Operations, ages 7–11) is the cognitive understanding that physical quantity or volume stays constant despite perceptual transformations in container shape.",
            "Hypothetical-deductive reasoning develops later during Formal Operations (ages 12+), enabling systematic hypothesis testing and abstract logic rather than concrete liquid conservation."
        ),
        "q_pe_lrn03" to listOf(
            "Industry vs. Inferiority centers on elementary school children (ages 6–12) acquiring academic, social, and physical competencies through schoolwork.",
            "Generativity vs. Stagnation occurs in middle adulthood (ages 40–65) focused on mentoring the next generation and contributing to community welfare.",
            "Trust vs. Mistrust is Erikson's infancy stage (0–18 months) where consistent responsive caregiving fosters psychological security and hope.",
            "Identity vs. Role Confusion (adolescence, ages 12–18) challenges youth to synthesize personal values, career goals, and peer relationships into a coherent self-concept."
        ),
        "q_pe_lrn04" to listOf(
            "The Chronosystem encompasses the temporal dimension—socio-historical events and developmental transitions occurring across the individual's lifespan (e.g., pandemic disruptions or family divorce).",
            "The Microsystem is the direct, face-to-face setting where the learner immediately participates (e.g., just the family home or just the classroom alone).",
            "Bronfenbrenner's Mesosystem encompasses the linkages, communications, and partnerships between two or more of the child's primary microsystems (such as home-school parent-teacher conferences).",
            "The Exosystem involves external settings that indirectly affect the learner without their active participation (e.g., parental workplace conditions or school division policy changes)."
        ),
        "q_pe_lrn05" to listOf(
            "Schema accommodation is the cognitive modification of mental categories to fit contradictory empirical data, rather than physical gross-to-fine motor progression.",
            "Motor control matures from head to foot (cephalocaudal: lifting head before walking) and from torso center outward to distal extremities (proximodistal: swinging whole arms before pincer grasping).",
            "Equilibration is Piaget's internal cognitive mechanism balancing existing schemas with environmental feedback through assimilation and accommodation, not neuromuscular growth.",
            "Classical extinction describes the gradual fading of a conditioned response when the conditioned stimulus is repeatedly presented without reinforcement."
        ),
        "q_pe_lrn06" to listOf(
            "Positive punishment adds an unpleasant stimulus (e.g., assigning detention or extra chores) to suppress an undesirable target behavior.",
            "Negative punishment removes a pleasant privilege (e.g., taking away recess or phone privileges) to decrease an unwanted infraction.",
            "Negative reinforcement strengthens a desired behavior (punctual project completion) by subtracting or removing an aversive stimulus (the demanding weekend worksheet).",
            "Positive reinforcement presents a rewarding stimulus (e.g., praise, bonus points, or badges) following the desired behavior to increase its frequency."
        ),
        "q_pe_lrn07" to listOf(
            "Accommodation alters or restructures existing cognitive schemas because novel contradictory evidence can no longer be reconciled within current mental frameworks.",
            "Conditioning refers to behavioral association of stimuli and responses (classical or operant) rather than internal structural revision of cognitive schema.",
            "Assimilation fits new sensory inputs directly into existing schemas without altering the underlying mental structure (e.g., calling every 4-legged animal a dog).",
            "Imprinting is a rapid, irreversible biological attachment formed during a critical developmental window (Lorenz's ethology), not conceptual schema revision."
        ),
        "q_pe_lrn08" to listOf(
            "Chunking complex multi-step instructions into clear checklists paired with scheduled brief physical breaks accommodates executive attention deficits while maintaining rigorous learning outcomes.",
            "Eliminating formative check-ins leaves students with ADHD disoriented and deprived of the immediate corrective feedback needed for self-regulation.",
            "Seating near high-traffic windows or doorways floods the learner with external visual and auditory distractions, worsening attention fragmentation.",
            "Prolonged unbroken lectures exhaust executive functioning and working memory capacity in learners diagnosed with ADHD, exacerbating off-task frustration."
        ),
        "q_pe_lrn09" to listOf(
            "Post-conventional morality (Stages 5 and 6) grounds ethical judgment in democratic social contracts and universal ethical human rights principles transcending local social approval.",
            "Sensorimotor is Piaget's earliest cognitive stage of infancy (ages 0–2), not a Kohlbergian stage of moral reasoning.",
            "Pre-conventional morality (Stages 1 and 2) bases moral decisions purely on avoiding direct physical punishment or securing reciprocal personal rewards.",
            "Conventional morality (Stages 3 'Good Boy/Nice Girl' and Stage 4 'Law and Order') guides decisions through social conformity, gaining peer/teacher approval, and upholding institutional rules."
        ),
        "q_pe_lrn10" to listOf(
            "Republic Act 11650 mandates inclusive education, establishes Inclusive Learning Resource Centers (ILRCs) in public schools, and institutionalizes multi-agency Child Find systems for learners with disabilities.",
            "Republic Act 3019 is the Anti-Graft and Corrupt Practices Act penalizing bribery and public fiscal malfeasance.",
            "Republic Act 6713 is the Code of Conduct and Ethical Standards for Public Officials and Employees, governing government integrity rather than SPED services.",
            "Republic Act 1425 is the Rizal Law mandating courses on the life, works, and writings of Jose Rizal in all collegiate curricula."
        ),

        // Area 2: The Teaching Profession & Legal Bases (10 items)
        "q_pe03" to listOf(
            "Republic Act 9155 is the Governance of Basic Education Act of 2001, renaming DECS to DepEd and establishing School-Based Management.",
            "Republic Act 4670 is the Magna Carta for Public School Teachers enacted in 1966, providing welfare benefits and working-hour protections.",
            "Republic Act 7836 (Philippine Teachers Professionalization Act of 1994) officially elevated teaching to a regulated profession and transferred licensure testing to the PRC Board for Professional Teachers.",
            "Republic Act 10533 is the Enhanced Basic Education Act of 2013, creating the K to 12 curriculum framework."
        ),
        "q_pe_pro02" to listOf(
            "Four hours represents part-time load or special reduced schedules rather than the statutory regular classroom instruction ceiling under the Magna Carta.",
            "Eight hours represents the total overall civil service working day; requiring all 8 hours in continuous face-to-face classroom teaching directly violates Section 13 of RA 4670.",
            "Ten hours exceeds lawful civil service work durations and would require extraordinary emergency overtime authorization with statutory compensation premiums.",
            "Section 13 of RA 4670 stipulates that any teacher engaged in actual classroom instruction shall not be required to render more than 6 hours of teaching a day, leaving remaining hours for lesson prep and grading."
        ),
        "q_pe_pro03" to listOf(
            "Article VIII of the Code of Ethics and DepEd Child Protection Policy mandate strict confidentiality for student personal disclosures unless legal reporting is required to prevent imminent harm or abuse.",
            "Discussing student emotional vulnerabilities casually in shared teacher breakrooms violates professional boundaries and compromises the child's dignity.",
            "Publishing even anonymized student vulnerabilities on social networks breaches professional ethics, digital child privacy policies, and teacher-student confidentiality.",
            "Singling out a struggling student's private confession as a classroom lesson humiliates the learner and breaches fiduciary trust."
        ),
        "q_pe_pro04" to listOf(
            "Republic Act 9293 amended Sections 15, 26, and 31 of RA 7836, updating educational degree requirements for the BLEPT and authorizing special temporary teaching permits for underserved areas.",
            "Republic Act 10912 is the Continuing Professional Development (CPD) Act of 2016 regulating license renewal credit points.",
            "Republic Act 7610 is the Special Protection of Children Against Child Abuse, Exploitation, and Discrimination Act.",
            "Republic Act 9165 is the Comprehensive Dangerous Drugs Act of 2002 regulating controlled substances and preventive drug education."
        ),
        "q_pe_pro05" to listOf(
            "Twelve domains confuses domain counts with the 12-year K to 12 curriculum sequencing.",
            "The Philippine Professional Standards for Teachers (PPST, DepEd Order 42, s. 2017) defines 7 domains, 37 strands, and 4 career stages (Beginning, Proficient, Highly Proficient, and Distinguished).",
            "Five domains was the structural count in earlier NCBTS frameworks before being expanded to 7 comprehensive domains under the PPST.",
            "Nine domains does not match any official Philippine professional teaching standard framework."
        ),
        "q_pe_pro06" to listOf(
            "Republic Act 10912 (CPD Act of 2016) institutionalized mandatory continuing professional development units for all PRC-regulated professional license renewals, including Professional Teachers.",
            "Republic Act 10627 is the Anti-Bullying Act of 2013 governing campus anti-violence protocols.",
            "Republic Act 8980 is the Early Childhood Care and Development (ECCD) Act promoting integrated early child development programs.",
            "Republic Act 7722 is the Higher Education Act of 1994 which created the Commission on Higher Education (CHED)."
        ),
        "q_pe_pro07" to listOf(
            "Republic Act 6655 is the Free Public Secondary Education Act of 1988 establishing tuition-free high school education.",
            "Republic Act 10627 (Anti-Bullying Act of 2013) mandates all elementary and secondary schools to adopt comprehensive anti-bullying policies addressing physical, verbal, relational, and cyber harassment.",
            "Republic Act 7877 is the Anti-Sexual Harassment Act of 1995 governing workplace and institutional harassment offenses.",
            "Republic Act 8525 is the Adopt-a-School Act of 1998 offering tax incentives for private sector school assistance."
        ),
        "q_pe_pro08" to listOf(
            "Caveat emptor ('buyer beware') is a commercial contract doctrine placing responsibility on buyers to inspect goods before purchase.",
            "Res ipsa loquitur ('the thing speaks for itself') is a tort law doctrine inferring negligence from the very nature of an accident without direct evidence.",
            "In loco parentis ('in place of a parent') establishes that teachers and school administrators exercise special parental authority and custody over minor students during school hours and school-sanctioned events.",
            "Stare decisis is the judicial precedent doctrine obligating courts to follow established rulings of higher courts."
        ),
        "q_pe_pro09" to listOf(
            "Tourism infrastructure receives statutory budget allocations through general appropriations but lacks a constitutional priority mandate.",
            "Article XIV, Section 5(5) of the 1987 Philippine Constitution commands that 'The State shall assign the highest budgetary priority to education' to attract and retain the best available teaching talent.",
            "Automatic debt servicing was practiced under presidential decrees, but the 1987 Constitution explicitly designates education as the supreme budgetary priority.",
            "While national security is essential, the Constitution specifically prioritizes education to guarantee equitable human capital development."
        ),
        "q_pe_pro10" to listOf(
            "Regional offices provide administrative monitoring and policy oversight; RA 9155 shifted operative instructional leadership down to individual schools.",
            "Section 2 of RA 9155 explicitly establishes that the school is the heart of the formal education system where children learn, empowering the school head through School-Based Management (SBM).",
            "Barangay councils are local government units coordinating community safety and assistance rather than managing formal basic education schools.",
            "Congressional oversight committees craft national legislative bills but do not govern day-to-day school-level educational operations."
        ),

        // Area 3: Facilitating Learner-Centered Teaching (10 items)
        "q_pe_fac01" to listOf(
            "Intrapersonal intelligence involves deep self-awareness, metacognitive self-reflection, emotional regulation, and understanding personal goals.",
            "Bodily-kinesthetic intelligence manifests in athletic coordination, tactile dexterity, dance, and physical manipulation of tools.",
            "Musical intelligence involves sensitivity to rhythm, pitch, timbre, melodic contours, and auditory composition.",
            "Visual-spatial intelligence (Howard Gardner) enables learners to perceive, manipulate, and mentally construct graphic representations, maps, diagrams, and architectural layouts."
        ),
        "q_pe_fac02" to listOf(
            "Jacob Kounin's overlapping (attending to two ongoing events at once) and proximity control (moving near restless learners) corrects off-task behavior smoothly without interrupting instructional momentum.",
            "Overdwelling refers to preaching or spending excessive time lecturing students on a minor behavior infraction long after the disruption has ceased.",
            "Flip-flopping happens when a teacher terminates an activity, transitions to another, and then suddenly snaps back to the previous activity.",
            "Dangling occurs when a teacher leaves an instructional thought hanging in mid-air to begin another topic and forgets to complete the first."
        ),
        "q_pe_fac03" to listOf(
            "Instantly reverting to simple yes/no questions lowers cognitive demand and prevents learners from formulating higher-order justifications.",
            "Calling exclusively on front-row volunteers creates an equity gap and encourages off-task disengagement among learners seated in other rows.",
            "Mary Budd Rowe's empirical research demonstrated that extending teacher wait time to 3–5 seconds dramatically increases the length, critical depth, and student-to-student elaboration of answers.",
            "Immediately answering one's own question deprives learners of cognitive processing time and encourages passive teacher-dependence."
        ),
        "q_pe_fac04" to listOf(
            "Product differentiation (Carol Ann Tomlinson) gives students alternative avenues (essays, infographics, or podcasts) to demonstrate and communicate their final mastery.",
            "Learning environment differentiation alters physical room arrangements, lighting, noise levels, and seating zones to support diverse sensory needs.",
            "Process differentiation varies the classroom activities, sense-making strategies, and instructional pathways students use to master concepts.",
            "Content differentiation varies the input materials, reading levels, or conceptual complexity through which students access core knowledge."
        ),
        "q_pe_fac05" to listOf(
            "Elliot Aronson's Jigsaw method assigns each group member a unique subtopic to master in temporary 'expert groups' before returning to teach it to their original home team, ensuring positive interdependence.",
            "Silent individual reading is an independent study activity that does not structure cooperative peer instruction or accountable team synthesis.",
            "Whole-class dictation trains passive auditory transcription without interactive student-led peer teaching or collaborative expertise.",
            "Round-robin lecture is a teacher-dominated monologic presentation offering no specialized peer-teaching or cooperative team interdependence."
        ),
        "q_pe_fac06" to listOf(
            "Conceptual organizers enhance and stimulate rich classroom discussion rather than suppressing interactive dialogue.",
            "David Ausubel's Meaningful Reception Learning posits that advance organizers provide high-level conceptual scaffolding that bridges new information with existing cognitive anchors in long-term memory.",
            "Advance organizers supplement rather than eliminate primary source investigations by providing the historical background necessary to interpret them.",
            "Advance organizers explicitly discourage superficial rote memorization by giving students meaningful conceptual schemas to anchor incoming details."
        ),
        "q_pe_fac07" to listOf(
            "Stimulus, response, extinction, and punishment are behavioral association concepts from Pavlov and Skinner, not Bandura's modeling phases.",
            "Albert Bandura's Social Cognitive Theory requires learners to focus on the model (Attention), encode the behavior in memory (Retention), execute the physical/mental action (Motor Reproduction), and have a compelling reason to perform (Motivation).",
            "Encoding, guessing, and forgetting mischaracterize structured cognitive modeling by reducing social learning to random trial-and-error.",
            "Recall, ranking, and grading describe summative evaluation procedures rather than observational learning processes."
        ),
        "q_pe_fac08" to listOf(
            "Negative transfer occurs when previously learned habits or knowledge interfere with acquiring a new, distinct skill.",
            "Extrinsic motivation is driven by external incentives such as grades, cash awards, teacher praise, or the threat of academic penalties.",
            "Avoidance motivation acts solely to escape a negative consequence, embarrassment, or disciplinary reprimand.",
            "Intrinsic motivation arises from internal psychological satisfaction, genuine intellectual curiosity, and the personal joy of mastering a subject."
        ),
        "q_pe_fac09" to listOf(
            "Gagne's first event of instruction is 'Gaining Attention'—using an intriguing stimulus, provocative cartoon, or unexpected question to focus sensory registers and working memory on the lesson.",
            "Providing learning guidance is the fifth event, where teachers offer hints, scaffolding, and worked examples during instruction.",
            "Enhancing retention and transfer is Gagne's final (ninth) event, helping learners apply newly mastered concepts to novel real-world situations.",
            "Assessing performance is Gagne's eighth instructional event, administered after learners have practiced and received corrective guidance."
        ),
        "q_pe_fac10" to listOf(
            "PBL assesses authentic performance and reasoning rather than restricting evaluation to rote true-or-false objective drills.",
            "Giving out ready-made answers beforehand destroys student inquiry and reverts the lesson to traditional teacher-centered direct instruction.",
            "PBL relies fundamentally on collaborative small-group inquiry, making isolated solitary learning antithetical to its design.",
            "Problem-Based Learning (PBL) anchors instruction in an authentic, messy, ill-structured dilemma, compelling students to formulate hypotheses, research evidence cooperatively, and construct defensible solutions."
        ),

        // Area 4: Curriculum Development & Instructional Design (10 items)
        "q_pe_cur01" to listOf(
            "Computing report card grades occurs after summative evaluations have already been administered at the close of an academic term.",
            "Wiggins and McTighe's Understanding by Design (UbD) begins in Stage 1 with 'Identifying Desired Results'—articulating big ideas, essential questions, and enduring competencies before planning activities.",
            "Procuring commercial materials without prior identification of standards leads to activity-oriented teaching divorced from deep understanding.",
            "Selecting classroom games is an instructional activity planned in Stage 3 (Learning Experiences) only after learning targets and assessment metrics are established."
        ),
        "q_pe_cur02" to listOf(
            "Hilda Taba's grassroots, inductive model empowers classroom teachers to design, pilot, and evaluate specific learning units before administrators generalize them into broader curriculum frameworks.",
            "Tyler's classical deductive rationale places educational objectives as its very first step, followed by selecting learning experiences, organizing them, and evaluation.",
            "Taba strongly opposed top-down mandates, viewing classroom teachers as the primary architects who best understand student learning needs.",
            "Both Taba and Tyler designed comprehensive K–12 curriculum development systems, not narrow national board examination prep outlines."
        ),
        "q_pe_cur03" to listOf(
            "The taught curriculum refers to the actual day-to-day instructional activities, demonstrations, and discussions implemented by teachers in classrooms.",
            "The recommended curriculum is authored by educational scholars, professional organizations, and policy agencies specifying what should ideally be taught.",
            "The written curriculum comprises official syllabus documents, textbooks, course modules, and lesson plans sanctioned by educational authorities.",
            "The hidden (or implicit) curriculum (Allan Glatthorn) consists of unintended lessons, institutional values, unwritten social norms, and authority dynamics absorbed from school climate."
        ),
        "q_pe_cur04" to listOf(
            "Republic Act 9155 is the Governance of Basic Education Act of 2001 restructuring education administration and institutionalizing School-Based Management.",
            "Republic Act 10533 (Enhanced Basic Education Act of 2013) expanded basic education from a 10-year cycle to a 13-year system by mandating Kindergarten and Grades 11–12 Senior High School.",
            "Republic Act 7796 created the Technical Education and Skills Development Authority (TESDA) to manage post-secondary technical-vocational training.",
            "Republic Act 10157 is the Kindergarten Education Act of 2012 making pre-school education mandatory prior to Grade 1 entry."
        ),
        "q_pe_cur05" to listOf(
            "Localization adapts instructional examples to the local context while strictly preserving the national curriculum standards and core competencies.",
            "Localization emphasizes contextualizing content and mother-tongue/bilingual scaffolding rather than mandating foreign linguistic immersion.",
            "Localization means grounding national curriculum competencies in local heritage, community oral histories, regional environmental problems, and indigenous materials.",
            "Localization enriches authentic assessment rather than abandoning objective measurements of academic progress."
        ),
        "q_pe_cur06" to listOf(
            "Evaluating (making judgments based on criteria and standards) was the highest level in the 1956 original taxonomy but occupies the penultimate level in the revised 2001 taxonomy.",
            "Analyzing is the fourth cognitive level in Bloom's Revised Taxonomy, breaking material into constituent parts to examine relationships and organizational principles.",
            "Applying is the third cognitive level, utilizing procedures or principles in novel, concrete problem-solving situations.",
            "In Anderson and Krathwohl's Revised Taxonomy (2001), 'Creating' (generating new products, ideas, syntheses, or alternative solutions) represents the pinnacle of cognitive complexity."
        ),
        "q_pe_cur07" to listOf(
            "Extracurricular drift refers to uncoordinated school activities that detract from core curriculum goals without deliberate pedagogical design.",
            "The null curriculum represents essential topics, perspectives, or historical viewpoints that schools omit and do not teach.",
            "Vertical articulation (continuity) aligns content and developmental skills smoothly from one grade level to the next, preventing cognitive gaps and redundant duplication.",
            "Horizontal integration connects related competencies across different subjects at the same grade level (e.g., linking Grade 7 English literature with Grade 7 Social Studies)."
        ),
        "q_pe_cur08" to listOf(
            "Perceptual-motor refers to sensory processing integrated with physical movement, a sub-dimension of psychomotor coordination.",
            "David Krathwohl's Affective Domain categorizes emotional, moral, and values growth across five levels: Receiving, Responding, Valuing, Organization, and Characterization by a value.",
            "The psychomotor domain (Simpson/Dave/Harrow) develops physical dexterity, motor skills, coordination, and muscular performance.",
            "The cognitive domain (Bloom/Anderson) focuses on mental operations, knowledge recall, comprehension, analysis, and problem-solving reasoning."
        ),
        "q_pe_cur09" to listOf(
            "Rushing through textbook pages without verifying student mastery violates alignment by disconnecting instructional pace from actual learning outcomes.",
            "John Biggs's Constructive Alignment requires tight coherence where Intended Learning Outcomes (ILOs), Teaching and Learning Activities (TLAs), and Assessment Tasks (ATs) mutually mirror and elicit the same cognitive demand.",
            "Desk arrangement reflects physical classroom layout and ergonomics rather than pedagogical alignment of curriculum components.",
            "Applying identical multiple-choice tests across diverse learning domains undermines constructive alignment by ignoring higher-order and practical performance goals."
        ),
        "q_pe_cur10" to listOf(
            "The 1974 Bilingual Education Policy established separate language media for science/math (English) and social studies (Filipino).",
            "The New Secondary Education Curriculum (NSEC 1989) introduced SEDP reforms in the late 1980s rather than contemporary competency decongestion.",
            "The Program for Decentralized Educational Development (PROCEED 1983) targeted elementary education management in the 1980s.",
            "DepEd's MATATAG Curriculum streamlined decongested competencies from over 11,000 to core foundational skills, emphasizing early literacy, numeracy, socio-emotional development, and 21st-century values."
        ),

        // Area 5: Assessment of Learning (10 items)
        "q_pe02" to listOf(
            "A TOS is essential for criterion-referenced and diagnostic tests alike, not just norm-referenced curve grading.",
            "Item analysis is conducted after administering the examination to evaluate difficulty and discrimination; a TOS plans the test before it is written.",
            "A Table of Specifications determines cognitive weighting and content coverage; choice count is determined by test item design conventions.",
            "A Table of Specifications (TOS) maps test items across topics and cognitive levels proportionally to instructional time, establishing the test's content validity."
        ),
        "q_pe_asm02" to listOf(
            "Assessment OF learning is summative, occurring at the conclusion of a unit to assign final grades or determine grade progression.",
            "High-stakes summative evaluations carry major certification or promotion consequences and do not function as daily formative diagnostic exit slips.",
            "Assessment FOR learning (formative assessment) continuously monitors student understanding during the instructional process to identify misconceptions and adjust upcoming lessons.",
            "Normative ranking compares a student's performance against peers on a standardized curve rather than guiding ongoing instructional adjustments."
        ),
        "q_pe_asm03" to listOf(
            "Diagnostic assessment is administered prior to instruction to detect pre-existing deficiencies and guide initial lesson planning.",
            "Placement testing evaluates initial ability to assign students to appropriate course tracks or instructional levels.",
            "Summative ranking compares an individual's final score to a peer group without fostering personal metacognitive self-regulation.",
            "Assessment AS learning positions students as active assessors who reflect on their learning processes, evaluate personal errors, and self-regulate future study habits."
        ),
        "q_pe_asm04" to listOf(
            "The discrimination index D = (Ru − Rl) / N = (18 − 4) / 20 = 14 / 20 = +0.70. Values above +0.40 indicate very good discrimination between high and low achievers.",
            "0.00 indicates zero discrimination, where identical numbers of upper- and lower-group students answer the item correctly.",
            "+0.55 mathematically miscalculates the formula by using an incorrect denominator or subtraction error.",
            "A negative index (−0.70) would mean more lower-group students answered correctly than upper-group students, indicating a deeply flawed question."
        ),
        "q_pe_asm05" to listOf(
            "Test reliability is compromised rather than perfected when individual test items display negative discrimination indices.",
            "A negative discrimination index reveals that lower-scoring students got the item right more often than high-scoring students, signaling ambiguity, misleading trick phrasing, or an erroneous answer key.",
            "A well-calibrated item exhibits a positive discrimination index (typically +0.30 or higher) distinguishing high from low overall performers.",
            "An item that is universally too easy has a high facility index (e.g., 0.95) and near-zero discrimination, not a negative discrimination index."
        ),
        "q_pe_asm06" to listOf(
            "In Araling Panlipunan, 30% is allocated to Written Work, testing factual knowledge, conceptual comprehension, and written analysis.",
            "Under DepEd Order No. 8, s. 2015, Araling Panlipunan (Grades 1–10) assigns 50% of the quarterly grade to Performance Tasks to emphasize authentic civic application and research.",
            "Sixty percent is the Performance Task weighting in subjects like Music, Arts, Physical Education, and Health (MAPEH) and EPP/TLE, not Araling Panlipunan.",
            "In Araling Panlipunan, 20% is the exact weight allocated to Quarterly Examinations, not Performance Tasks."
        ),
        "q_pe_asm07" to listOf(
            "A holistic rubric provides a single overarching score for the entire assignment without breaking down performance into specific sub-skill dimensions.",
            "A true-false key provides binary right/wrong answers for objective testing rather than descriptive scoring criteria for complex authentic work.",
            "An analytic rubric assesses distinct criteria (e.g., historical accuracy, evidence quality, writing mechanics) independently on separate scoring scales, delivering targeted diagnostic feedback.",
            "A norm table compares raw scores against percentile distributions rather than evaluating authentic performance tasks against descriptive benchmarks."
        ),
        "q_pe_asm08" to listOf(
            "A test can produce perfectly consistent scores every time (high reliability) while systematically measuring the wrong construct or suffering from systematic calibration error (low validity).",
            "Reliability (consistency of measurement) is a necessary prerequisite for validity, but reliability alone never guarantees that a test measures what it claims to measure.",
            "Consistency of scores does not ensure that the items align with the intended learning objectives or content domains.",
            "Test length can increase internal consistency reliability, but having 100 irrelevant items does not make an invalid test valid."
        ),
        "q_pe_asm09" to listOf(
            "Ipsative assessment measures an individual's current performance against their own prior personal best rather than an external mastery standard.",
            "Criterion-referenced interpretation evaluates individual performance against an absolute, pre-established standard or mastery cutoff (e.g., achieving the 75% BLEPT benchmark regardless of how others scored).",
            "Norm-referenced interpretation evaluates an examinee's performance in comparison to the performance of a normative peer group (e.g., percentile ranks or stanines).",
            "The halo effect is an evaluative cognitive bias where an instructor's overall impression of a student inflates scores on specific performance tasks."
        ),
        "q_pe_asm10" to listOf(
            "Standard error of measurement relates to test score variability due to random chance, whereas blind grading specifically eliminates subjective scorer prejudice.",
            "Content validity is determined by aligning test blueprints with curriculum objectives, not by masking names during paper scoring.",
            "Item difficulty is an objective psychometric index calculated from student responses, unaffected by blinding procedures during essay grading.",
            "Scoring essay responses blindly item-by-item prevents teacher preconceptions about specific students (halo effect) and fatigue bias from contaminating subsequent item evaluations."
        ),

        // Area 6: Technology for Teaching & Learning (10 items)
        "q_pe_tch01" to listOf(
            "Typing, printing, and coding represent isolated technical mechanics rather than the pedagogical and subject-matter knowledge framework of TPACK.",
            "Mishra and Koehler's TPACK framework conceptualizes effective modern teaching at the intersection of Content Knowledge (CK), Pedagogical Knowledge (PK), and Technological Knowledge (TK).",
            "Testing, grading, and budgeting are administrative assessment and classroom management functions rather than instructional technology integration domains.",
            "Hardware specifications and network infrastructure represent physical equipment rather than cognitive educator knowledge domains."
        ),
        "q_pe_tch02" to listOf(
            "Modification significantly redesigns the classroom task by leveraging digital tool affordances (e.g., peer review tracking with live commentary).",
            "Transformation is the overarching category encompassing the two upper tiers (Modification and Redefinition) rather than a single specific level.",
            "In Ruben Puentedura's SAMR model, Substitution utilizes digital technology as a direct functional replacement with no alteration to the underlying learning task.",
            "Redefinition creates entirely novel learning tasks that were previously impossible without advanced technological capabilities."
        ),
        "q_pe_tch03" to listOf(
            "Redefinition creates entirely new learning experiences—such as real-time inter-island cross-school digital archiving with live audio—that were previously inconceivable without digital tools.",
            "Augmentation uses technology as a direct substitute with functional improvements (such as spellcheck and hyperlinks), but without redefining the core task.",
            "Substitution merely swaps paper for screens with no functional changes in the task structure.",
            "Modification allows significant task redesign, but the resulting work remains within traditional project genres (e.g., an enriched digital essay)."
        ),
        "q_pe_tch04" to listOf(
            "Verbal symbols (written text and spoken words) sit at the very pinnacle of Edgar Dale's Cone of Experience as the most abstract form of learning.",
            "Educational television provides vicarious observational experience without the full tactile manipulation of direct purposeful encounters.",
            "Still pictures provide visual representation but remain intermediate and non-interactive compared to firsthand physical manipulation.",
            "Direct, purposeful experiences form the broad, concrete foundation of Dale's Cone, engaging learners in hands-on multisensory physical interaction with real phenomena."
        ),
        "q_pe_tch05" to listOf(
            "Digital citizenship and academic ethics require educators to model intellectual property respect, honor Creative Commons license conditions, and verify factual veracity before disseminating digital learning media.",
            "Ethical attribution and copyright verification encourage responsible media integration rather than discouraging visual aids.",
            "Open Educational Resources (OER) explicitly encourage sharing and adaptation, provided users honor license terms such as CC-BY attribution.",
            "Offline print media have distinct legal copyright holders and authorship standards identical in principle to digital resources."
        ),
        "q_pe_tch06" to listOf(
            "Flipping minimizes passive teacher lecturing in class rather than doubling monologic presentation time.",
            "Flipped learning relies on structured, deliberate learning tasks rather than aimless unguided web surfing.",
            "The flipped classroom model delivers introductory instructional content asynchronously before class (via videos or readings), reserving valuable face-to-face sessions for active inquiry, debate, and collaborative problem-solving.",
            "Flipped courses follow a rigorous, competency-aligned curriculum where independent pre-class preparation directly feeds into in-class group inquiry."
        ),
        "q_pe_tch07" to listOf(
            "KWL (Know, Want to know, Learned) is an active reading and metacognitive comprehension strategy for learners.",
            "SAMR (Substitution, Augmentation, Modification, Redefinition) is a technology integration hierarchy, not a five-stage instructional systems model.",
            "ASSURE (Analyze learners, State standards, Select strategies, Utilize technology, Require participation, Evaluate) is a classroom-level media model, not the five-phase ADDIE sequence.",
            "ADDIE is the foundational instructional systems design framework consisting of Analyze, Design, Develop, Implement, and Evaluate phases."
        ),
        "q_pe_tch08" to listOf(
            "Assuming uniform access to high-end mobile devices ignores the socioeconomic realities of rural and marginalized student populations.",
            "Canceling core curriculum subjects because of infrastructure hurdles deprives learners of vital social and civic competencies.",
            "Sound educational technology selection emphasizes contextual equity, pairing offline-accessible digital media with durable printed manipulatives to guarantee uninterrupted learning.",
            "Mandating real-time 4K video streams in low-connectivity areas creates insurmountable digital exclusion and violates educational equity."
        ),
        "q_pe_tch09" to listOf(
            "Third-party social media personalities have zero legal authority to authorize the dissemination of minors' confidential student data.",
            "A verbal nod from a peer does not satisfy the legal informed consent standards required for publishing minors' personal educational records.",
            "Statutory privacy protections and parental consent requirements apply universally regardless of the day or time of publication.",
            "Under the Data Privacy Act of 2012 (RA 10173), schools must obtain written informed consent from parents or legal guardians and observe data privacy minimization before publishing minors' identifiable images and academic scores."
        ),
        "q_pe_tch10" to listOf(
            "Enrolling students is an administrative registrar procedure preceding the instructional design process.",
            "Encrypting files is a cybersecurity practice rather than a step in the ASSURE media selection sequence.",
            "In Heinich, Molenda, Russell, and Smaldino's ASSURE model, the final 'E' represents 'Evaluate and Revise'—assessing student learning and determining how media and teaching strategies must be refined.",
            "Entertaining peers trivializes instructional design by substituting amusement for systematic evaluation and curricular revision."
        )
    )
}
