package com.example.data.content

import com.example.domain.model.Question
import com.example.domain.model.QuestionDifficulty

object ProfEdQuestionsData {
    val questions: List<Question> = listOf(
        // Area 1: Child & Adolescent Learners & Learning Principles (top_pe_learning) — 10 items
        Question(
            id = "q_pe01",
            domainId = "dom_prof_ed",
            topicId = "top_pe_learning",
            stem = "Teacher Marco provides guided sentence frames to students who cannot yet write a historical thesis independently, then gradually removes the prompts as they improve. Which Vygotskian concept is applied?",
            choices = listOf(
                "Classical conditioning",
                "Scaffolding within the Zone of Proximal Development",
                "Operant extinction",
                "Sensorimotor assimilation"
            ),
            correctIndex = 1,
            rationale = "Scaffolding adjusts temporary assistance within the learner's Zone of Proximal Development until independent mastery is reached.",
            difficulty = QuestionDifficulty.FOUNDATIONAL,
            referenceHint = "PE.1 Child & Adolescent Learners"
        ),
        Question(
            id = "q_pe_lrn02",
            domainId = "dom_prof_ed",
            topicId = "top_pe_learning",
            stem = "A 9-year-old student recognizes that pouring water from a short wide glass into a tall thin glass does not change the volume of water. Which Piagetian milestone has the child mastered?",
            choices = listOf("Object permanence", "Conservation", "Egocentrism", "Hypothetical-deductive reasoning"),
            correctIndex = 1,
            rationale = "Conservation—understanding that quantity stays invariant despite shape changes—emerges during Piaget's Concrete Operational stage (ages 7–11).",
            difficulty = QuestionDifficulty.FOUNDATIONAL,
            referenceHint = "PE.1 Cognitive Development"
        ),
        Question(
            id = "q_pe_lrn03",
            domainId = "dom_prof_ed",
            topicId = "top_pe_learning",
            stem = "In Erik Erikson's psychosocial stages, high school learners actively exploring career paths, peer belonging, and personal beliefs navigate which crisis?",
            choices = listOf("Trust vs. Mistrust", "Industry vs. Inferiority", "Identity vs. Role Confusion", "Generativity vs. Stagnation"),
            correctIndex = 2,
            rationale = "Adolescents (roughly ages 12–18) work through Identity vs. Role Confusion to forge an integrated sense of self and direction.",
            difficulty = QuestionDifficulty.FOUNDATIONAL,
            referenceHint = "PE.1 Psychosocial Development"
        ),
        Question(
            id = "q_pe_lrn04",
            domainId = "dom_prof_ed",
            topicId = "top_pe_learning",
            stem = "Under Urie Bronfenbrenner's Ecological Systems Theory, active collaboration between a student's parents and homeroom adviser belongs to which system?",
            choices = listOf("Microsystem", "Mesosystem", "Exosystem", "Chronosystem"),
            correctIndex = 1,
            rationale = "The Mesosystem comprises the linkages and interactions between two or more microsystems (such as home and school).",
            difficulty = QuestionDifficulty.INTERMEDIATE,
            referenceHint = "PE.1 Ecological Systems"
        ),
        Question(
            id = "q_pe_lrn05",
            domainId = "dom_prof_ed",
            topicId = "top_pe_learning",
            stem = "Which motor development principle explains why an infant controls head and torso posture before gaining fine finger pincer control?",
            choices = listOf(
                "Cephalocaudal and proximodistal trends",
                "Equilibration",
                "Classical extinction",
                "Schema accommodation"
            ),
            correctIndex = 0,
            rationale = "Motor development progresses head-to-toe (cephalocaudal) and center-outward toward extremities (proximodistal).",
            difficulty = QuestionDifficulty.FOUNDATIONAL,
            referenceHint = "PE.1 Physical Development"
        ),
        Question(
            id = "q_pe_lrn06",
            domainId = "dom_prof_ed",
            topicId = "top_pe_learning",
            stem = "In B.F. Skinner's operant conditioning, a teacher removes an extra weekend worksheet when the whole class completes their group project on time. This is an example of:",
            choices = listOf("Positive punishment", "Negative reinforcement", "Negative punishment", "Positive reinforcement"),
            correctIndex = 1,
            rationale = "Negative reinforcement strengthens a desired behavior by removing an aversive stimulus (the extra worksheet).",
            difficulty = QuestionDifficulty.INTERMEDIATE,
            referenceHint = "PE.1 Behaviorism"
        ),
        Question(
            id = "q_pe_lrn07",
            domainId = "dom_prof_ed",
            topicId = "top_pe_learning",
            stem = "In Jean Piaget's theory, when a learner modifies an existing mental schema because new historical evidence contradicts it, what process occurs?",
            choices = listOf("Assimilation", "Accommodation", "Conditioning", "Imprinting"),
            correctIndex = 1,
            rationale = "Accommodation alters or creates new cognitive schemas when existing schemas cannot fit new experience.",
            difficulty = QuestionDifficulty.FOUNDATIONAL,
            referenceHint = "PE.1 Cognitive Theory"
        ),
        Question(
            id = "q_pe_lrn08",
            domainId = "dom_prof_ed",
            topicId = "top_pe_learning",
            stem = "When designing Grade 9 Araling Panlipunan tasks for students with ADHD, which classroom accommodation is most supportive?",
            choices = listOf(
                "Long 90-minute uninterrupted silent lectures",
                "Chunked instructions, clear visual checklists, and structured movement breaks",
                "Seating near busy hallway windows",
                "Eliminating all formative feedback"
            ),
            correctIndex = 1,
            rationale = "Breaking tasks into concise steps with visual cues and movement breaks supports executive attention without lowering rigor.",
            difficulty = QuestionDifficulty.INTERMEDIATE,
            referenceHint = "PE.1 Inclusive Education"
        ),
        Question(
            id = "q_pe_lrn09",
            domainId = "dom_prof_ed",
            topicId = "top_pe_learning",
            stem = "According to Kohlberg, an adolescent who obeys school rules primarily to earn approval from teachers and fit in with peers reasons at the:",
            choices = listOf("Pre-conventional level", "Conventional level", "Post-conventional level", "Sensorimotor stage"),
            correctIndex = 1,
            rationale = "Conventional morality (Stages 3 and 4) centers on interpersonal approval ('good boy/nice girl') and upholding social order.",
            difficulty = QuestionDifficulty.FOUNDATIONAL,
            referenceHint = "PE.1 Moral Development"
        ),
        Question(
            id = "q_pe_lrn10",
            domainId = "dom_prof_ed",
            topicId = "top_pe_learning",
            stem = "Which law institutionalizes inclusive education services and Child Find systems for learners with disabilities in the Philippines?",
            choices = listOf("RA 11650", "RA 1425", "RA 6713", "RA 3019"),
            correctIndex = 0,
            rationale = "RA 11650 (Instituting a Policy of Inclusion and Services for Learners with Disabilities in Support of Inclusive Education Act) mandates accessible Inclusive Learning Resource Centers.",
            difficulty = QuestionDifficulty.BOARD_CHALLENGE,
            referenceHint = "PE.1 Inclusive Laws"
        ),

        // Area 2: The Teaching Profession & Legal Bases (top_pe_profession) — 10 items
        Question(
            id = "q_pe03",
            domainId = "dom_prof_ed",
            topicId = "top_pe_profession",
            stem = "Which Republic Act is known as the Philippine Teachers Professionalization Act of 1994, mandating the Licensure Examination for Teachers?",
            choices = listOf("RA 4670", "RA 7836", "RA 9155", "RA 10533"),
            correctIndex = 1,
            rationale = "RA 7836 professionalized teaching and placed licensure under the Professional Regulation Commission (PRC); RA 4670 is the Magna Carta for Public School Teachers.",
            difficulty = QuestionDifficulty.FOUNDATIONAL,
            referenceHint = "PE.2 Teaching Profession"
        ),
        Question(
            id = "q_pe_pro02",
            domainId = "dom_prof_ed",
            topicId = "top_pe_profession",
            stem = "Under RA 4670 (Magna Carta for Public School Teachers), what is the maximum number of hours of actual classroom teaching a public school teacher may be required to render daily?",
            choices = listOf("4 hours", "6 hours", "8 hours", "10 hours"),
            correctIndex = 1,
            rationale = "Section 13 of RA 4670 limits actual classroom instruction to not more than 6 hours a day, with remaining hours for preparation and school duties.",
            difficulty = QuestionDifficulty.FOUNDATIONAL,
            referenceHint = "PE.2 Magna Carta (RA 4670)"
        ),
        Question(
            id = "q_pe_pro03",
            domainId = "dom_prof_ed",
            topicId = "top_pe_profession",
            stem = "Under the Code of Ethics for Professional Teachers, how should a teacher handle confidential personal struggles shared by a struggling student?",
            choices = listOf(
                "Post anonymized details on social media for advice",
                "Keep the information strictly confidential unless disclosure is legally required to protect the child's safety",
                "Share it casually in the faculty lounge",
                "Read it aloud as a cautionary tale in class"
            ),
            correctIndex = 1,
            rationale = "Teachers uphold student confidentiality and child protection duties, disclosing sensitive matters only to authorized guidance/protection personnel when safety requires.",
            difficulty = QuestionDifficulty.FOUNDATIONAL,
            referenceHint = "PE.2 Code of Ethics"
        ),
        Question(
            id = "q_pe_pro04",
            domainId = "dom_prof_ed",
            topicId = "top_pe_profession",
            stem = "Which law amended RA 7836 to update BLEPT eligibility and allow special temporary permits in shortage areas?",
            choices = listOf("RA 9293", "RA 7610", "RA 9165", "RA 10912"),
            correctIndex = 0,
            rationale = "RA 9293 amended sections of RA 7836 on qualification requirements, registration without examination guidelines, and special permits.",
            difficulty = QuestionDifficulty.INTERMEDIATE,
            referenceHint = "PE.2 Teacher Licensure"
        ),
        Question(
            id = "q_pe_pro05",
            domainId = "dom_prof_ed",
            topicId = "top_pe_profession",
            stem = "In the Philippine Professional Standards for Teachers (PPST, DepEd Order 42, s. 2017), how many domains define quality teaching?",
            choices = listOf("5 domains", "7 domains", "9 domains", "12 domains"),
            correctIndex = 1,
            rationale = "PPST organizes 37 strands across 7 domains—from Content Knowledge and Pedagogy through Personal Growth and Professional Development.",
            difficulty = QuestionDifficulty.FOUNDATIONAL,
            referenceHint = "PE.2 PPST"
        ),
        Question(
            id = "q_pe_pro06",
            domainId = "dom_prof_ed",
            topicId = "top_pe_profession",
            stem = "Which statute mandates Continuing Professional Development (CPD) units for the renewal of professional licenses, including Licensed Professional Teachers?",
            choices = listOf("RA 10912", "RA 8980", "RA 7722", "RA 10627"),
            correctIndex = 0,
            rationale = "Republic Act 10912 (CPD Act of 2016) promotes ongoing professional upskilling for PRC-regulated professions.",
            difficulty = QuestionDifficulty.INTERMEDIATE,
            referenceHint = "PE.2 Professional Growth"
        ),
        Question(
            id = "q_pe_pro07",
            domainId = "dom_prof_ed",
            topicId = "top_pe_profession",
            stem = "Which act mandates Philippine public and private schools to adopt anti-bullying policies protecting learners from physical, verbal, and cyberbullying?",
            choices = listOf("RA 10627", "RA 7877", "RA 6655", "RA 8525"),
            correctIndex = 0,
            rationale = "RA 10627 (Anti-Bullying Act of 2013) obligates elementary and secondary schools to prevent, investigate, and respond to bullying.",
            difficulty = QuestionDifficulty.FOUNDATIONAL,
            referenceHint = "PE.2 Child Protection"
        ),
        Question(
            id = "q_pe_pro08",
            domainId = "dom_prof_ed",
            topicId = "top_pe_profession",
            stem = "What legal principle places teachers and school heads in the position of responsible parents while learners are under their supervision and instruction?",
            choices = listOf("In loco parentis", "Caveat emptor", "Res ipsa loquitur", "Stare decisis"),
            correctIndex = 0,
            rationale = "Under the Family Code and DepEd Child Protection Policy, educators exercise special parental authority and responsibility (in loco parentis).",
            difficulty = QuestionDifficulty.FOUNDATIONAL,
            referenceHint = "PE.2 Legal Responsibilities"
        ),
        Question(
            id = "q_pe_pro09",
            domainId = "dom_prof_ed",
            topicId = "top_pe_profession",
            stem = "Article XIV, Section 5(5) of the 1987 Constitution directs the State to assign the highest budgetary priority to:",
            choices = listOf("Defense", "Education", "Tourism", "Foreign debt service"),
            correctIndex = 1,
            rationale = "The 1987 Constitution requires the State to assign the highest budgetary priority to education to ensure teaching attracts and retains talent.",
            difficulty = QuestionDifficulty.FOUNDATIONAL,
            referenceHint = "PE.2 Constitutional Mandate"
        ),
        Question(
            id = "q_pe_pro10",
            domainId = "dom_prof_ed",
            topicId = "top_pe_profession",
            stem = "Under RA 9155 (Governance of Basic Education Act of 2001), which level serves as the heart of the formal education system empowered via School-Based Management?",
            choices = listOf("The individual school", "The Senate education committee", "Regional offices only", "Barangay councils"),
            correctIndex = 0,
            rationale = "RA 9155 shifted administrative empowerment to the school and school head through School-Based Management (SBM).",
            difficulty = QuestionDifficulty.INTERMEDIATE,
            referenceHint = "PE.2 Educational Governance"
        ),

        // Area 3: Facilitating Learner-Centered Teaching (top_pe_facilitating) — 10 items
        Question(
            id = "q_pe_fac01",
            domainId = "dom_prof_ed",
            topicId = "top_pe_facilitating",
            stem = "In Howard Gardner's Multiple Intelligences, learners who excel at analyzing primary maps, architectural layouts, and visual charts exhibit strength in:",
            choices = listOf("Bodily-kinesthetic intelligence", "Spatial intelligence", "Intrapersonal intelligence", "Musical intelligence"),
            correctIndex = 1,
            rationale = "Spatial intelligence involves visualizing spatial relationships, maps, diagrams, and mental imagery.",
            difficulty = QuestionDifficulty.FOUNDATIONAL,
            referenceHint = "PE.3 Learning Styles & MI"
        ),
        Question(
            id = "q_pe_fac02",
            domainId = "dom_prof_ed",
            topicId = "top_pe_facilitating",
            stem = "Teacher Elena quietly moves beside two whispering students while continuing her explanation of the 1896 Revolution without halting the lesson. Which Kounin management skill is shown?",
            choices = listOf("Overlapping and proximity control", "Dangling", "Flip-flopping", "Overdwelling"),
            correctIndex = 0,
            rationale = "Overlapping (attending to two issues simultaneously) combined with proximity keeps instructional momentum smooth without disrupting the whole class.",
            difficulty = QuestionDifficulty.INTERMEDIATE,
            referenceHint = "PE.3 Classroom Management"
        ),
        Question(
            id = "q_pe_fac03",
            domainId = "dom_prof_ed",
            topicId = "top_pe_facilitating",
            stem = "Which questioning technique encourages deeper student critical thinking immediately after asking an open-ended question?",
            choices = listOf(
                "Answering the question yourself after 1 second",
                "Providing 3 to 5 seconds of 'wait time' before calling on a learner",
                "Calling only on the front row",
                "Switching immediately to a yes/no recall prompt"
            ),
            correctIndex = 1,
            rationale = "Mary Budd Rowe demonstrated that 3–5 seconds of wait time yields longer, higher-order, evidence-supported student responses.",
            difficulty = QuestionDifficulty.FOUNDATIONAL,
            referenceHint = "PE.3 Art of Questioning"
        ),
        Question(
            id = "q_pe_fac04",
            domainId = "dom_prof_ed",
            topicId = "top_pe_facilitating",
            stem = "In Carol Ann Tomlinson's differentiated instruction framework, letting students demonstrate mastery of the Silk Road via an essay, infographic, or podcast differentiates the:",
            choices = listOf("Content", "Process", "Product", "Learning environment"),
            correctIndex = 2,
            rationale = "Differentiating the product offers varied avenues for students to express and demonstrate what they learned.",
            difficulty = QuestionDifficulty.FOUNDATIONAL,
            referenceHint = "PE.3 Differentiation"
        ),
        Question(
            id = "q_pe_fac05",
            domainId = "dom_prof_ed",
            topicId = "top_pe_facilitating",
            stem = "Which cooperative learning structure assigns each group member to become an 'expert' on one subtopic, teach it in expert groups, and then teach it back to their home team?",
            choices = listOf("Jigsaw", "Round-robin lecture", "Silent reading", "Whole-class dictation"),
            correctIndex = 0,
            rationale = "Elliot Aronson's Jigsaw method builds positive interdependence and individual accountability because every teammate holds an essential piece of the topic.",
            difficulty = QuestionDifficulty.FOUNDATIONAL,
            referenceHint = "PE.3 Cooperative Learning"
        ),
        Question(
            id = "q_pe_fac06",
            domainId = "dom_prof_ed",
            topicId = "top_pe_facilitating",
            stem = "According to David Ausubel, presenting a broad conceptual overview ('advance organizer') before introducing detailed historical treaties helps students primarily by:",
            choices = listOf(
                "Encouraging rote memorization",
                "Connecting new material to existing anchoring ideas in long-term memory (meaningful reception learning)",
                "Replacing primary sources altogether",
                "Eliminating classroom discussion"
            ),
            correctIndex = 1,
            rationale = "Ausubel's advance organizers bridge what learners already know with new conceptual structures for meaningful learning.",
            difficulty = QuestionDifficulty.INTERMEDIATE,
            referenceHint = "PE.3 Cognitive Learning"
        ),
        Question(
            id = "q_pe_fac07",
            domainId = "dom_prof_ed",
            topicId = "top_pe_facilitating",
            stem = "In Albert Bandura's observational learning, which four sequential processes must occur for a learner to imitate a teacher's historical source-analysis method?",
            choices = listOf(
                "Attention, Retention, Motor Reproduction, Motivation",
                "Stimulus, Response, Extinction, Punishment",
                "Encoding, Guessing, Forgetting, Guessing",
                "Recall, Ranking, Grading, Grouping"
            ),
            correctIndex = 0,
            rationale = "Bandura identified Attention, Retention, Reproduction, and Motivation as the four pillars of modeling and social learning.",
            difficulty = QuestionDifficulty.INTERMEDIATE,
            referenceHint = "PE.3 Social Learning"
        ),
        Question(
            id = "q_pe_fac08",
            domainId = "dom_prof_ed",
            topicId = "top_pe_facilitating",
            stem = "Which motivational orientation drives a student who studies Philippine geography purely out of curiosity and satisfaction in understanding maps?",
            choices = listOf("Extrinsic motivation", "Intrinsic motivation", "Avoidance motivation", "Negative transfer"),
            correctIndex = 1,
            rationale = "Intrinsic motivation stems from internal interest, mastery, and enjoyment of the learning activity itself.",
            difficulty = QuestionDifficulty.FOUNDATIONAL,
            referenceHint = "PE.3 Motivation"
        ),
        Question(
            id = "q_pe_fac09",
            domainId = "dom_prof_ed",
            topicId = "top_pe_facilitating",
            stem = "In Robert Gagne's Nine Events of Instruction, showing a puzzling historical political cartoon at the start of class fulfills which first event?",
            choices = listOf("Gaining attention", "Assessing performance", "Providing learning guidance", "Enhancing retention"),
            correctIndex = 0,
            rationale = "Gaining attention hooks curiosity and focuses working memory on the upcoming lesson objective.",
            difficulty = QuestionDifficulty.FOUNDATIONAL,
            referenceHint = "PE.3 Instructional Events"
        ),
        Question(
            id = "q_pe_fac10",
            domainId = "dom_prof_ed",
            topicId = "top_pe_facilitating",
            stem = "What distinguishes problem-based learning (PBL) from traditional lecture-then-worksheet teaching?",
            choices = listOf(
                "PBL begins with an authentic, ill-structured problem that drives collaborative inquiry before direct synthesis",
                "PBL avoids student collaboration",
                "PBL uses only true-or-false drills",
                "PBL gives answers before students ask questions"
            ),
            correctIndex = 0,
            rationale = "Problem-Based Learning starts with a realistic dilemma, motivating students to gather evidence and reason toward defensible solutions.",
            difficulty = QuestionDifficulty.INTERMEDIATE,
            referenceHint = "PE.3 Constructivist Pedagogy"
        ),

        // Area 4: Curriculum Development & Instructional Design (top_pe_curriculum) — 10 items
        Question(
            id = "q_pe_cur01",
            domainId = "dom_prof_ed",
            topicId = "top_pe_curriculum",
            stem = "In Understanding by Design (UbD) by Grant Wiggins and Jay McTighe, what is the FIRST stage of curriculum planning?",
            choices = listOf(
                "Selecting daily classroom games",
                "Identifying desired results (enduring understandings and learning standards)",
                "Ordering textbook worksheets",
                "Computing final report card averages"
            ),
            correctIndex = 1,
            rationale = "Backward design begins by clarifying desired learning results (Stage 1), then determining acceptable evidence (Stage 2), then planning learning experiences (Stage 3).",
            difficulty = QuestionDifficulty.FOUNDATIONAL,
            referenceHint = "PE.4 Curriculum Design"
        ),
        Question(
            id = "q_pe_cur02",
            domainId = "dom_prof_ed",
            topicId = "top_pe_curriculum",
            stem = "How does Hilda Taba's curriculum model differ from Ralph Tyler's rationale?",
            choices = listOf(
                "Taba begins inductively with teachers designing specific teaching-learning units from the grassroots up",
                "Taba forbids teachers from participating in curriculum planning",
                "Tyler uses no educational objectives",
                "Both rely exclusively on national board exams"
            ),
            correctIndex = 0,
            rationale = "Hilda Taba advocated a grassroots, inductive approach starting with classroom teachers piloting units before generalizing across the school.",
            difficulty = QuestionDifficulty.INTERMEDIATE,
            referenceHint = "PE.4 Curriculum Models"
        ),
        Question(
            id = "q_pe_cur03",
            domainId = "dom_prof_ed",
            topicId = "top_pe_curriculum",
            stem = "Which type of curriculum refers to the unwritten norms, routines, and attitudes students absorb from school climate and teacher behavior?",
            choices = listOf("Recommended curriculum", "Written curriculum", "Hidden curriculum", "Taught curriculum"),
            correctIndex = 2,
            rationale = "Allan Glatthorn described the hidden curriculum as implicit social messages conveyed unintentionally by school rules, culture, and interactions.",
            difficulty = QuestionDifficulty.FOUNDATIONAL,
            referenceHint = "PE.4 Types of Curriculum"
        ),
        Question(
            id = "q_pe_cur04",
            domainId = "dom_prof_ed",
            topicId = "top_pe_curriculum",
            stem = "Which Philippine law enacted the K to 12 Enhanced Basic Education Program adding Kindergarten and Grades 11–12 Senior High School?",
            choices = listOf("RA 10157", "RA 10533", "RA 9155", "RA 7796"),
            correctIndex = 1,
            rationale = "RA 10533 (Enhanced Basic Education Act of 2013) institutionalized 13 years of basic education including Kindergarten and Senior High School.",
            difficulty = QuestionDifficulty.FOUNDATIONAL,
            referenceHint = "PE.4 Philippine Curriculum"
        ),
        Question(
            id = "q_pe_cur05",
            domainId = "dom_prof_ed",
            topicId = "top_pe_curriculum",
            stem = "In DepEd's curriculum vocabulary, 'localization' means:",
            choices = listOf(
                "Deleting national competencies from the syllabus",
                "Relating learning content and activities to local community history, culture, and resources",
                "Teaching only in foreign languages",
                "Replacing assessments with field trips"
            ),
            correctIndex = 1,
            rationale = "Localization connects national curriculum standards to local heritage, examples, and realities while maintaining competency mastery.",
            difficulty = QuestionDifficulty.FOUNDATIONAL,
            referenceHint = "PE.4 K-12 & MATATAG"
        ),
        Question(
            id = "q_pe_cur06",
            domainId = "dom_prof_ed",
            topicId = "top_pe_curriculum",
            stem = "In Bloom's Revised Taxonomy (Anderson & Krathwohl), which cognitive process represents the highest level?",
            choices = listOf("Analyzing", "Evaluating", "Creating", "Applying"),
            correctIndex = 2,
            rationale = "Bloom's Revised Taxonomy orders cognitive processes from Remember, Understand, Apply, Analyze, Evaluate, up to Create.",
            difficulty = QuestionDifficulty.FOUNDATIONAL,
            referenceHint = "PE.4 Instructional Objectives"
        ),
        Question(
            id = "q_pe_cur07",
            domainId = "dom_prof_ed",
            topicId = "top_pe_curriculum",
            stem = "When curriculum planners ensure that a Grade 7 Social Studies unit prepares students smoothly for Grade 8 without gaps or needless repetition, they strengthen:",
            choices = listOf("Vertical articulation (continuity)", "Horizontal isolation", "Extracurricular drift", "Null curriculum"),
            correctIndex = 0,
            rationale = "Vertical articulation aligns knowledge and skills sequentially from lower to higher grade levels.",
            difficulty = QuestionDifficulty.INTERMEDIATE,
            referenceHint = "PE.4 Curriculum Organization"
        ),
        Question(
            id = "q_pe_cur08",
            domainId = "dom_prof_ed",
            topicId = "top_pe_curriculum",
            stem = "Which domain of learning objectives (Krathwohl & Bloom) focuses on attitudes, civic appreciation, valuing, and moral commitment?",
            choices = listOf("Cognitive domain", "Affective domain", "Psychomotor domain", "Perceptual-motor domain"),
            correctIndex = 1,
            rationale = "The Affective domain progresses through receiving, responding, valuing, organization, and characterization by a value.",
            difficulty = QuestionDifficulty.FOUNDATIONAL,
            referenceHint = "PE.4 Learning Domains"
        ),
        Question(
            id = "q_pe_cur09",
            domainId = "dom_prof_ed",
            topicId = "top_pe_curriculum",
            stem = "In John Biggs's 'Constructive Alignment,' a lesson plan is aligned when:",
            choices = listOf(
                "Desks are arranged in neat rows",
                "Intended learning outcomes, teaching-learning activities, and assessment tasks directly match one another",
                "All subjects use the same multiple-choice test",
                "Teachers cover every textbook page without pausing"
            ),
            correctIndex = 1,
            rationale = "Constructive alignment ensures students engage in learning activities and assessments that directly elicit the stated learning outcomes.",
            difficulty = QuestionDifficulty.INTERMEDIATE,
            referenceHint = "PE.4 Instructional Alignment"
        ),
        Question(
            id = "q_pe_cur10",
            domainId = "dom_prof_ed",
            topicId = "top_pe_curriculum",
            stem = "Which curriculum reform implemented by DepEd decongested learning competencies to focus on foundational literacy, numeracy, and 21st-century skills?",
            choices = listOf("MATATAG Curriculum", "NSEC 1989", "PROCEED 1983", "Bilingual Policy 1974"),
            correctIndex = 0,
            rationale = "The MATATAG Curriculum streamlined overly crowded competencies to deepen mastery of core skills, values, and peace education.",
            difficulty = QuestionDifficulty.FOUNDATIONAL,
            referenceHint = "PE.4 Curriculum Reforms"
        ),

        // Area 5: Assessment of Learning (top_pe_assessment) — 10 items
        Question(
            id = "q_pe02",
            domainId = "dom_prof_ed",
            topicId = "top_pe_assessment",
            stem = "Why should a teacher prepare a Table of Specifications (TOS) before writing a quarterly examination?",
            choices = listOf(
                "To guarantee every item has four choices",
                "To ensure content validity by aligning test items with instructional time and learning competencies",
                "To make grading strictly norm-referenced",
                "To eliminate the need for item analysis"
            ),
            correctIndex = 1,
            rationale = "A TOS maps topics and cognitive levels proportionally to instructional objectives, establishing content validity.",
            difficulty = QuestionDifficulty.FOUNDATIONAL,
            referenceHint = "PE.5 Assessment of Learning"
        ),
        Question(
            id = "q_pe_asm02",
            domainId = "dom_prof_ed",
            topicId = "top_pe_assessment",
            stem = "An ungraded exit ticket used mid-unit to spot misconceptions and adjust next-day reteaching exemplifies:",
            choices = listOf("Assessment OF learning", "Assessment FOR learning (Formative)", "Normative ranking", "High-stakes summative grading"),
            correctIndex = 1,
            rationale = "Formative assessment (assessment FOR learning) gathers real-time evidence during instruction to guide immediate teaching adjustments.",
            difficulty = QuestionDifficulty.FOUNDATIONAL,
            referenceHint = "PE.5 Purposes of Assessment"
        ),
        Question(
            id = "q_pe_asm03",
            domainId = "dom_prof_ed",
            topicId = "top_pe_assessment",
            stem = "A student reflects on their own practice quiz errors using a checklist to plan what to study next. This is:",
            choices = listOf("Assessment AS learning", "Summative ranking", "Diagnostic placement", "Placement testing"),
            correctIndex = 0,
            rationale = "Assessment AS learning builds learner metacognition as students monitor, evaluate, and regulate their own progress.",
            difficulty = QuestionDifficulty.FOUNDATIONAL,
            referenceHint = "PE.5 Metacognitive Assessment"
        ),
        Question(
            id = "q_pe_asm04",
            domainId = "dom_prof_ed",
            topicId = "top_pe_assessment",
            stem = "In item analysis, 18 of 20 upper-group students answered Question 12 correctly, while only 4 of 20 lower-group students got it right. What is its discrimination index?",
            choices = listOf("+0.70 (very good positive discrimination)", "−0.70", "+0.55", "0.00"),
            correctIndex = 0,
            rationale = "Discrimination Index D = (Ru − Rl) / N_group = (18 − 4) / 20 = 14 / 20 = +0.70, meaning the item strongly distinguishes high achievers.",
            difficulty = QuestionDifficulty.INTERMEDIATE,
            referenceHint = "PE.5 Item Analysis"
        ),
        Question(
            id = "q_pe_asm05",
            domainId = "dom_prof_ed",
            topicId = "top_pe_assessment",
            stem = "What does a negative discrimination index (e.g., D = −0.25) indicate about a multiple-choice test item?",
            choices = listOf(
                "The item is ideally calibrated",
                "More lower-scoring students answered it right than top-scoring students, signaling ambiguity or a miskeyed answer",
                "The item is too easy for everyone",
                "Reliability is 100%"
            ),
            correctIndex = 1,
            rationale = "Negative discrimination flags a flawed item (ambiguous stem, misleading key, or flawed distractor) that must be revised or discarded.",
            difficulty = QuestionDifficulty.INTERMEDIATE,
            referenceHint = "PE.5 Item Analysis"
        ),
        Question(
            id = "q_pe_asm06",
            domainId = "dom_prof_ed",
            topicId = "top_pe_assessment",
            stem = "In DepEd Order No. 8, s. 2015 grading weights for Araling Panlipunan (Grades 1–10), what is the weight of Performance Tasks?",
            choices = listOf("20%", "30%", "50%", "60%"),
            correctIndex = 2,
            rationale = "In Araling Panlipunan (Grades 1–10), Written Work = 30%, Performance Tasks = 50%, and Quarterly Assessment = 20%.",
            difficulty = QuestionDifficulty.BOARD_CHALLENGE,
            referenceHint = "PE.5 DepEd Grading Policy"
        ),
        Question(
            id = "q_pe_asm07",
            domainId = "dom_prof_ed",
            topicId = "top_pe_assessment",
            stem = "Which rubric provides separate scores for distinct criteria (e.g., historical accuracy, evidence, clarity) so learners receive specific diagnostic feedback?",
            choices = listOf("Holistic rubric", "Analytic rubric", "True-false key", "Norm table"),
            correctIndex = 1,
            rationale = "An analytic rubric evaluates each performance dimension separately, giving targeted feedback for improvement.",
            difficulty = QuestionDifficulty.FOUNDATIONAL,
            referenceHint = "PE.5 Authentic Assessment"
        ),
        Question(
            id = "q_pe_asm08",
            domainId = "dom_prof_ed",
            topicId = "top_pe_assessment",
            stem = "Can a test be highly reliable without being valid?",
            choices = listOf(
                "No, reliability guarantees validity",
                "Yes, a bathroom scale consistently reading 5 kg too heavy is reliable (consistent) yet invalid (inaccurate)",
                "Yes, only if it has 100 items",
                "No, because consistency requires content alignment"
            ),
            correctIndex = 1,
            rationale = "Reliability (consistency) is necessary but not sufficient for validity (measuring the intended construct accurately).",
            difficulty = QuestionDifficulty.INTERMEDIATE,
            referenceHint = "PE.5 Psychometrics"
        ),
        Question(
            id = "q_pe_asm09",
            domainId = "dom_prof_ed",
            topicId = "top_pe_assessment",
            stem = "Interpreting a test score against a fixed 75% mastery standard—rather than comparing a examinee's rank against classmates—is:",
            choices = listOf("Norm-referenced interpretation", "Criterion-referenced interpretation", "Ipsative scaling", "Halo effect"),
            correctIndex = 1,
            rationale = "Criterion-referenced assessment measures achievement relative to predetermined standards or competencies (such as BLEPT's 75% passing benchmark).",
            difficulty = QuestionDifficulty.FOUNDATIONAL,
            referenceHint = "PE.5 Score Interpretation"
        ),
        Question(
            id = "q_pe_asm10",
            domainId = "dom_prof_ed",
            topicId = "top_pe_assessment",
            stem = "When grading essay responses, masking student names and scoring Question 1 across all papers before moving to Question 2 minimizes:",
            choices = listOf("Content validity", "Scorer bias and order/halo effects", "Item difficulty", "Standard error"),
            correctIndex = 1,
            rationale = "Blind scoring item-by-item reduces personal expectations and halo carryover from one essay question to the next.",
            difficulty = QuestionDifficulty.INTERMEDIATE,
            referenceHint = "PE.5 Fair Scoring"
        ),

        // Area 6: Technology for Teaching & Learning (top_pe_technology) — 10 items
        Question(
            id = "q_pe_tch01",
            domainId = "dom_prof_ed",
            topicId = "top_pe_technology",
            stem = "In Mishra and Koehler's TPACK framework, what three knowledge domains intersect to enable effective technology-integrated teaching?",
            choices = listOf(
                "Typing, Printing, Coding",
                "Technological, Pedagogical, and Content Knowledge",
                "Testing, Grading, Budgeting",
                "Hardware, Wi-Fi, Bandwidth"
            ),
            correctIndex = 1,
            rationale = "TPACK integrates deep Content Knowledge (what to teach), Pedagogical Knowledge (how to teach), and Technological Knowledge (which digital tools enhance learning).",
            difficulty = QuestionDifficulty.FOUNDATIONAL,
            referenceHint = "PE.6 TPACK"
        ),
        Question(
            id = "q_pe_tch02",
            domainId = "dom_prof_ed",
            topicId = "top_pe_technology",
            stem = "Under Ruben Puentedura's SAMR model, having students type a reflection in a word processor instead of handwriting it without changing the task itself illustrates:",
            choices = listOf("Substitution", "Modification", "Redefinition", "Transformation"),
            correctIndex = 0,
            rationale = "Substitution uses technology as a direct tool substitute with no functional change in the learning task.",
            difficulty = QuestionDifficulty.FOUNDATIONAL,
            referenceHint = "PE.6 SAMR Model"
        ),
        Question(
            id = "q_pe_tch03",
            domainId = "dom_prof_ed",
            topicId = "top_pe_technology",
            stem = "Students collaborate live across partner schools in Cebu and Baguio to co-create an interactive historical timeline documentary with embedded primary audio—impossible without technology. Which SAMR level is this?",
            choices = listOf("Substitution", "Augmentation", "Modification", "Redefinition"),
            correctIndex = 3,
            rationale = "Redefinition creates novel, collaborative, multimodal learning tasks that were previously inconceivable without technology.",
            difficulty = QuestionDifficulty.INTERMEDIATE,
            referenceHint = "PE.6 SAMR Model"
        ),
        Question(
            id = "q_pe_tch04",
            domainId = "dom_prof_ed",
            topicId = "top_pe_technology",
            stem = "In Edgar Dale's Cone of Experience, which band represents the most concrete, multisensory form of learning?",
            choices = listOf("Verbal symbols", "Still pictures", "Direct purposeful experiences", "Educational television"),
            correctIndex = 2,
            rationale = "Direct, purposeful hands-on experiences sit at the concrete base of Dale's Cone, whereas abstract verbal symbols sit at the narrow apex.",
            difficulty = QuestionDifficulty.FOUNDATIONAL,
            referenceHint = "PE.6 Instructional Media"
        ),
        Question(
            id = "q_pe_tch05",
            domainId = "dom_prof_ed",
            topicId = "top_pe_technology",
            stem = "Why should teachers model proper Creative Commons attribution and verify factuality before sharing infographics in class?",
            choices = listOf(
                "To practice digital citizenship, intellectual honesty, and copyright ethics",
                "Because offline media cannot have authors",
                "To avoid using visual aids completely",
                "Because open educational resources ban classroom sharing"
            ),
            correctIndex = 0,
            rationale = "Digital citizenship requires crediting creators fairly, respecting copyright licenses, and verifying information accuracy.",
            difficulty = QuestionDifficulty.FOUNDATIONAL,
            referenceHint = "PE.6 Digital Citizenship"
        ),
        Question(
            id = "q_pe_tch06",
            domainId = "dom_prof_ed",
            topicId = "top_pe_technology",
            stem = "In a flipped classroom model, how is class time typically repurposed?",
            choices = listOf(
                "Students watch short concept videos at home and spend face-to-face class time in active problem-solving and discussion",
                "Teachers lecture twice as long in class and give zero homework",
                "Exams are replaced with unguided browsing",
                "Students teach without any syllabus"
            ),
            correctIndex = 0,
            rationale = "Flipping moves initial direct exposure outside class so in-person time maximizes guided inquiry, coaching, and collaboration.",
            difficulty = QuestionDifficulty.FOUNDATIONAL,
            referenceHint = "PE.6 Blended Learning"
        ),
        Question(
            id = "q_pe_tch07",
            domainId = "dom_prof_ed",
            topicId = "top_pe_technology",
            stem = "Which instructional design model follows the sequence Analyze, Design, Develop, Implement, and Evaluate?",
            choices = listOf("ASSURE", "ADDIE", "SAMR", "KWL"),
            correctIndex = 1,
            rationale = "ADDIE stands for Analyze learners/context, Design objectives, Develop materials, Implement delivery, and Evaluate effectiveness.",
            difficulty = QuestionDifficulty.FOUNDATIONAL,
            referenceHint = "PE.6 Instructional Systems"
        ),
        Question(
            id = "q_pe_tch08",
            domainId = "dom_prof_ed",
            topicId = "top_pe_technology",
            stem = "When teaching in a rural barangay with intermittent electricity and weak cellular signal, which EdTech choice best reflects pedagogical soundness?",
            choices = listOf(
                "Requiring real-time 4K video streaming every morning",
                "Combining low-bandwidth offline resources, printed activity cards, and durable physical manipulatives",
                "Canceling Social Studies altogether",
                "Assuming every student owns a high-end tablet"
            ),
            correctIndex = 1,
            rationale = "Sound instructional technology selection matches context realities, prioritizing equity and offline-resilient learning tools.",
            difficulty = QuestionDifficulty.INTERMEDIATE,
            referenceHint = "PE.6 Equitable EdTech"
        ),
        Question(
            id = "q_pe_tch09",
            domainId = "dom_prof_ed",
            topicId = "top_pe_technology",
            stem = "Under the Data Privacy Act of 2012 (RA 10173), what must a school obtain before publishing photos and full academic scores of minor learners online?",
            choices = listOf(
                "Only a classmate's verbal nod",
                "Informed consent from parents/legal guardians and adherence to data minimization principles",
                "No consent if posted on a weekend",
                "Permission from a social media influencer"
            ),
            correctIndex = 1,
            rationale = "RA 10173 protects learners' sensitive personal data, requiring lawful basis, guardian consent for minors, and safeguarding against unauthorized disclosure.",
            difficulty = QuestionDifficulty.INTERMEDIATE,
            referenceHint = "PE.6 Data Privacy"
        ),
        Question(
            id = "q_pe_tch10",
            domainId = "dom_prof_ed",
            topicId = "top_pe_technology",
            stem = "In the ASSURE instructional planning model, what does the final 'E' stand for?",
            choices = listOf("Enroll students", "Evaluate and revise", "Encrypt files", "Entertain peers"),
            correctIndex = 1,
            rationale = "ASSURE concludes with 'Evaluate and Revise' to assess learner outcomes and improve media/methods for future lessons.",
            difficulty = QuestionDifficulty.FOUNDATIONAL,
            referenceHint = "PE.6 Media Planning"
        )
    )
}
