package com.example.data.content

import com.example.domain.model.CognitiveLevel
import com.example.domain.model.Question
import com.example.domain.model.QuestionDifficulty

/**
 * 25 High-Frequency Situational Classroom Practice Items aligned with the
 * Philippine Professional Standards for Teachers (PPST, DepEd Order 42, s. 2017)
 * across Domains 1 to 7 and Career Stages.
 * Reviewed against BLEPT BPT Resolution No. 11, s. 2025 item-writing standards.
 */
object PpstDrillPackData {
    val questions: List<Question> = listOf(
        // Domain 1: Content Knowledge and Pedagogy
        Question(
            id = "q_ppst01",
            domainId = "dom_pe_a",
            topicId = "top_pe_profession",
            stem = "Teacher Aris links a Grade 9 Araling Panlipunan unit on volcanic eruptions in the Pacific Ring of Fire directly with the students' Earth Science unit on plate tectonics. Which PPST Domain 1 strand is exemplified?",
            choices = listOf(
                "Strand 1.1: Content knowledge across curriculum areas",
                "Strand 1.6: Mother Tongue, Filipino, and English in teaching",
                "Strand 1.3: Positive use of ICT in classroom instruction",
                "Strand 1.4: Strategies for promoting literacy and numeracy"
            ),
            correctIndex = 0,
            rationale = "PPST Strand 1.1 focuses on applying deep content knowledge to make meaningful interdisciplinary connections across curriculum learning areas.",
            difficulty = QuestionDifficulty.BOARD_CHALLENGE,
            referenceHint = "DepEd Order No. 42, s. 2017 (PPST Strand 1.1)",
            competencyCode = "PE-TP-11",
            cognitiveLevel = CognitiveLevel.APPLY,
            itemType = "Situational"
        ),
        Question(
            id = "q_ppst02",
            domainId = "dom_pe_a",
            topicId = "top_pe_profession",
            stem = "Before introducing an expository text, Teacher Mia reviews empirical educational studies showing that reciprocal teaching improves reading comprehension among struggling adolescent readers. Applying this evidence demonstrates:",
            choices = listOf(
                "Strand 4.4: Professional collaboration to enrich instruction",
                "Strand 2.1: Learner safety and classroom security practices",
                "Strand 6.2: Engagement of parents and wider school community",
                "Strand 1.2: Research-based teaching and learning principles"
            ),
            correctIndex = 3,
            rationale = "Strand 1.2 requires teachers to ground instructional practices in robust educational research and evidence-based learning principles.",
            difficulty = QuestionDifficulty.INTERMEDIATE,
            referenceHint = "DepEd Order No. 42, s. 2017 (PPST Strand 1.2)",
            competencyCode = "PE-TP-12",
            cognitiveLevel = CognitiveLevel.APPLY,
            itemType = "Incomplete Statement"
        ),
        Question(
            id = "q_ppst03",
            domainId = "dom_pe_b",
            topicId = "top_pe_technology",
            stem = "In a hybrid Social Studies class, Teacher Ken guides students in evaluating digital primary sources from the National Historical Commission online archives, emphasizing data verification and digital footprint ethics. This aligns with:",
            choices = listOf(
                "Strand 3.5: Teaching learners from indigenous groups",
                "Strand 1.3: Positive use of ICT in teaching",
                "Strand 5.3: Feedback to improve learner outcomes",
                "Strand 7.1: Philosophy of teaching in practice"
            ),
            correctIndex = 1,
            rationale = "Strand 1.3 emphasizes the ethical, secure, and critical use of digital technologies to enrich student learning and critical research skills.",
            difficulty = QuestionDifficulty.INTERMEDIATE,
            referenceHint = "DepEd Order No. 42, s. 2017 (PPST Strand 1.3)",
            competencyCode = "PE-CME-01",
            cognitiveLevel = CognitiveLevel.APPLY,
            itemType = "Incomplete Statement"
        ),
        Question(
            id = "q_ppst04",
            domainId = "dom_pe_a",
            topicId = "top_pe_profession",
            stem = "When teaching economic development, Teacher Grace has students compute dependency ratios and inflation indices from Philippine Statistics Authority tables before writing an essay. Which strand is highlighted?",
            choices = listOf(
                "Strand 6.4: School policies and procedures",
                "Strand 7.2: Dignity of teaching as a profession",
                "Strand 2.3: Management of classroom structure",
                "Strand 1.4: Literacy and numeracy strategies"
            ),
            correctIndex = 3,
            rationale = "Strand 1.4 mandates employing targeted pedagogical strategies to develop both literacy and numeracy across all subject specializations.",
            difficulty = QuestionDifficulty.BOARD_CHALLENGE,
            referenceHint = "DepEd Order No. 42, s. 2017 (PPST Strand 1.4)",
            competencyCode = "PE-TP-13",
            cognitiveLevel = CognitiveLevel.APPLY,
            itemType = "Situational"
        ),
        Question(
            id = "q_ppst05",
            domainId = "dom_pe_c",
            topicId = "top_pe_facilitating",
            stem = "Rather than accepting simple recall answers, a teacher asks probing follow-up questions: 'What evidence justifies that economic policy?' and 'How would marginalized workers be affected?' This best reflects:",
            choices = listOf(
                "Strand 4.1: Planning and management of teaching process",
                "Strand 1.5: Critical and creative thinking strategies",
                "Strand 2.5: Promotion of purposive learning engagement",
                "Strand 5.1: Design and use of diagnostic assessment"
            ),
            correctIndex = 1,
            rationale = "Strand 1.5 directs educators to employ higher-order questioning techniques that challenge students to analyze, evaluate, and synthesize knowledge.",
            difficulty = QuestionDifficulty.BOARD_CHALLENGE,
            referenceHint = "DepEd Order No. 42, s. 2017 (PPST Strand 1.5)",
            competencyCode = "PE-LL-01",
            cognitiveLevel = CognitiveLevel.APPLY,
            itemType = "Incomplete Statement"
        ),

        // Domain 2: Learning Environment
        Question(
            id = "q_ppst06",
            domainId = "dom_pe_c",
            topicId = "top_pe_facilitating",
            stem = "During a heated classroom debate on agrarian reform, Teacher Joel enforces agreed-upon discussion norms that prohibit ad hominem attacks and protect vulnerable speakers. Which PPST Domain 2 strand is satisfied?",
            choices = listOf(
                "Strand 4.5: Teaching and learning resources",
                "Strand 7.4: Professional links with colleagues",
                "Strand 1.6: Language medium of instruction",
                "Strand 2.1: Learner safety and security"
            ),
            correctIndex = 3,
            rationale = "Strand 2.1 requires teachers to maintain physical, psychological, and emotional safety so learners feel secure to share diverse viewpoints.",
            difficulty = QuestionDifficulty.INTERMEDIATE,
            referenceHint = "DepEd Order No. 42, s. 2017 (PPST Strand 2.1)",
            competencyCode = "PE-LL-02",
            cognitiveLevel = CognitiveLevel.APPLY,
            itemType = "Situational"
        ),
        Question(
            id = "q_ppst07",
            domainId = "dom_pe_c",
            topicId = "top_pe_facilitating",
            stem = "Teacher Sarah notices that male students dominate small-group discussions while female students perform secretarial transcription. She intervenes by rotating leadership roles systematically. This advances:",
            choices = listOf(
                "Strand 5.2: Monitoring and evaluation of progress",
                "Strand 2.2: Fair learning environment for learners",
                "Strand 6.1: Learning environments responsive to community",
                "Strand 3.4: Learners in difficult circumstances"
            ),
            correctIndex = 1,
            rationale = "Strand 2.2 obligates teachers to provide an equitable learning environment free from gender stereotyping and bias.",
            difficulty = QuestionDifficulty.BOARD_CHALLENGE,
            referenceHint = "DepEd Order No. 42, s. 2017 (PPST Strand 2.2)",
            competencyCode = "PE-LL-03",
            cognitiveLevel = CognitiveLevel.APPLY,
            itemType = "Incomplete Statement"
        ),
        Question(
            id = "q_ppst08",
            domainId = "dom_pe_c",
            topicId = "top_pe_facilitating",
            stem = "To maximize active engagement, Teacher Bryan establishes distinct learning stations with clearly timed signals, smooth transitions, and assigned student roles. This practices:",
            choices = listOf(
                "Strand 1.2: Research-based knowledge of teaching principles",
                "Strand 4.3: Relevance and responsiveness of learning programs",
                "Strand 2.3: Management of classroom structure and activities",
                "Strand 6.3: Professional ethics in educational practice"
            ),
            correctIndex = 2,
            rationale = "Strand 2.3 centers on designing and managing organized classroom structures, group activities, and seamless instructional transitions.",
            difficulty = QuestionDifficulty.INTERMEDIATE,
            referenceHint = "DepEd Order No. 42, s. 2017 (PPST Strand 2.3)",
            competencyCode = "PE-LL-04",
            cognitiveLevel = CognitiveLevel.APPLY,
            itemType = "Incomplete Statement"
        ),
        Question(
            id = "q_ppst09",
            domainId = "dom_pe_c",
            topicId = "top_pe_facilitating",
            stem = "Under DepEd Order No. 40, s. 2012 (Child Protection Policy), a teacher addressing a chronically disruptive student uses private conferencing and restorative agreements rather than public humiliation. This exemplifies:",
            choices = listOf(
                "Strand 2.6: Positive and non-violent learner behavior management",
                "Strand 2.4: Support for active learner participation in tasks",
                "Strand 5.4: Communication of learner needs and progress reports",
                "Strand 7.2: Dignity of teaching as an ethical profession"
            ),
            correctIndex = 0,
            rationale = "Strand 2.6 mandates constructive, non-violent discipline strategies that preserve child dignity and encourage self-regulation under DepEd Child Protection rules.",
            difficulty = QuestionDifficulty.INTERMEDIATE,
            referenceHint = "DepEd Order No. 42, s. 2017 (PPST Strand 2.6); DO 40, s. 2012",
            competencyCode = "PE-LL-05",
            cognitiveLevel = CognitiveLevel.APPLY,
            itemType = "Incomplete Statement"
        ),

        // Domain 3: Diversity of Learners
        Question(
            id = "q_ppst10",
            domainId = "dom_pe_c",
            topicId = "top_pe_learning",
            stem = "When designing a unit on Philippine geography, Teacher Dan prepares reading materials at varying Lexile levels and provides audio-described topographical maps. This responds to:",
            choices = listOf(
                "Strand 4.2: Outcomes aligned with curriculum standards",
                "Strand 1.1: Content knowledge across curriculum areas",
                "Strand 3.1: Learners' needs, strengths, and interests",
                "Strand 6.4: School policies and administrative rules"
            ),
            correctIndex = 2,
            rationale = "Strand 3.1 requires teachers to differentiate learning experiences according to students' varied abilities, background knowledge, and sensory modalities.",
            difficulty = QuestionDifficulty.INTERMEDIATE,
            referenceHint = "DepEd Order No. 42, s. 2017 (PPST Strand 3.1)",
            competencyCode = "PE-LL-06",
            cognitiveLevel = CognitiveLevel.APPLY,
            itemType = "Incomplete Statement"
        ),
        Question(
            id = "q_ppst11",
            domainId = "dom_pe_c",
            topicId = "top_pe_learning",
            stem = "In an inclusive school in Bukidnon, a teacher integrates Talaandig indigenous customary governance systems into the Araling Panlipunan curriculum alongside state laws. This satisfies:",
            choices = listOf(
                "Strand 3.5: Teaching learners from native groups",
                "Strand 2.1: Maintaining learner safety and security",
                "Strand 5.1: Designing diagnostic assessment strategies",
                "Strand 7.5: Setting professional development goals"
            ),
            correctIndex = 0,
            rationale = "Strand 3.5 requires designing culturally responsive curricula that honor and integrate indigenous knowledge systems and practices (IKSPs).",
            difficulty = QuestionDifficulty.INTERMEDIATE,
            referenceHint = "DepEd Order No. 42, s. 2017 (PPST Strand 3.5)",
            competencyCode = "PE-LL-07",
            cognitiveLevel = CognitiveLevel.APPLY,
            itemType = "Incomplete Statement"
        ),
        Question(
            id = "q_ppst12",
            domainId = "dom_pe_c",
            topicId = "top_pe_learning",
            stem = "A public school accommodates a Grade 7 student diagnosed with severe dyscalculia by allowing graphic calculation aids and oral rationale explanations under an Individualized Education Plan (IEP). This fulfills:",
            choices = listOf(
                "Strand 1.3: Positive integration of ICT in instruction",
                "Strand 6.3: Professional ethics and stakeholder conduct",
                "Strand 3.3: Learners with disabilities and talents",
                "Strand 4.4: Professional collaboration to enrich practice"
            ),
            correctIndex = 2,
            rationale = "Strand 3.3 and RA 11650 direct teachers to implement reasonable accommodations and differentiated assessment strategies for learners with disabilities.",
            difficulty = QuestionDifficulty.BOARD_CHALLENGE,
            referenceHint = "DepEd Order No. 42, s. 2017 (PPST Strand 3.3); RA 11650",
            competencyCode = "PE-LL-08",
            cognitiveLevel = CognitiveLevel.APPLY,
            itemType = "Incomplete Statement"
        ),
        Question(
            id = "q_ppst13",
            domainId = "dom_pe_c",
            topicId = "top_pe_learning",
            stem = "Following a devastating typhoon that displaced 40 families to a municipal gymnasium, a teacher designs psychosocial support sessions and modular activity kits. This demonstrates:",
            choices = listOf(
                "Strand 5.3: Constructive feedback to improve learning",
                "Strand 3.4: Learners in difficult circumstances and crises",
                "Strand 7.1: Personal philosophy of classroom teaching",
                "Strand 2.3: Management of physical classroom structures"
            ),
            correctIndex = 1,
            rationale = "Strand 3.4 mandates deploying adaptive, trauma-informed learning interventions for students facing displacement, disasters, or emergency crises.",
            difficulty = QuestionDifficulty.BOARD_CHALLENGE,
            referenceHint = "DepEd Order No. 42, s. 2017 (PPST Strand 3.4)",
            competencyCode = "PE-LL-09",
            cognitiveLevel = CognitiveLevel.CREATE,
            itemType = "Incomplete Statement"
        ),

        // Domain 4: Curriculum and Planning
        Question(
            id = "q_ppst14",
            domainId = "dom_pe_b",
            topicId = "top_pe_curriculum",
            stem = "When preparing a Daily Lesson Log (DLL), Teacher Leah ensures that the day's cognitive activities, formative checks, and homework directly trace back to the DepEd MATATAG curriculum competency guide. This aligns with:",
            choices = listOf(
                "Strand 4.2: Learning outcomes aligned with competencies",
                "Strand 7.4: Professional links with teaching colleagues",
                "Strand 3.2: Learners' linguistic and cultural backgrounds",
                "Strand 6.1: Learning environments tied to community context"
            ),
            correctIndex = 0,
            rationale = "Strand 4.2 requires teachers to align daily learning outcomes explicitly with official prescribed curriculum competencies.",
            difficulty = QuestionDifficulty.INTERMEDIATE,
            referenceHint = "DepEd Order No. 42, s. 2017 (PPST Strand 4.2)",
            competencyCode = "PE-CME-02",
            cognitiveLevel = CognitiveLevel.APPLY,
            itemType = "Incomplete Statement"
        ),
        Question(
            id = "q_ppst15",
            domainId = "dom_pe_b",
            topicId = "top_pe_curriculum",
            stem = "In a school-based Learning Action Cell (LAC), Social Studies teachers co-plan an interdisciplinary lesson plan combining local oral history with regional geographic mapping. This activity reflects:",
            choices = listOf(
                "Strand 4.4: Professional collaboration to enrich practice",
                "Strand 5.4: Communication of learner progress to parents",
                "Strand 2.1: Learner safety and school security routines",
                "Strand 3.3: Learners with disabilities and giftedness"
            ),
            correctIndex = 0,
            rationale = "Strand 4.4 highlights teacher collaboration through peer observation, LAC sessions, and co-planning to enhance instructional delivery.",
            difficulty = QuestionDifficulty.BOARD_CHALLENGE,
            referenceHint = "DepEd Order No. 42, s. 2017 (PPST Strand 4.4); DO 35, s. 2016",
            competencyCode = "PE-CME-03",
            cognitiveLevel = CognitiveLevel.APPLY,
            itemType = "Incomplete Statement"
        ),
        Question(
            id = "q_ppst16",
            domainId = "dom_pe_b",
            topicId = "top_pe_curriculum",
            stem = "Instead of relying solely on commercial textbooks, Teacher Mark curates primary documents, municipal tax maps, and indigenous artifacts to contextualize a local history lesson. This satisfies:",
            choices = listOf(
                "Strand 1.6: Mother Tongue, Filipino, and English usage",
                "Strand 4.5: Teaching and learning resources including ICT",
                "Strand 7.2: Dignity of teaching as a noble profession",
                "Strand 5.2: Monitoring and evaluation of learner progress"
            ),
            correctIndex = 1,
            rationale = "Strand 4.5 directs teachers to select, develop, and contextualize diverse teaching resources to meaningfully support learning goals.",
            difficulty = QuestionDifficulty.BOARD_CHALLENGE,
            referenceHint = "DepEd Order No. 42, s. 2017 (PPST Strand 4.5)",
            competencyCode = "PE-CME-04",
            cognitiveLevel = CognitiveLevel.CREATE,
            itemType = "Incomplete Statement"
        ),
        Question(
            id = "q_ppst17",
            domainId = "dom_pe_b",
            topicId = "top_pe_curriculum",
            stem = "A Master Teacher designs a sequential learning progression that bridges Grade 7 introductory Asian geography smoothly into Grade 8 World History without gaps. In PPST Career Stages, this reflects:",
            choices = listOf(
                "Administrative registrar auditing school enrollment files",
                "Career Stage 3: Highly Proficient Teacher mentoring peers",
                "Pre-service teacher intern observing cooperating classes",
                "Career Stage 1: Beginning Teacher requiring guided support"
            ),
            correctIndex = 1,
            rationale = "Under the PPST Career Stages, Highly Proficient Teachers (Career Stage 3) exhibit mastery in curriculum planning and mentor colleagues across grade levels.",
            difficulty = QuestionDifficulty.BOARD_CHALLENGE,
            referenceHint = "DepEd Order No. 42, s. 2017 (PPST Career Stages)",
            competencyCode = "PE-CME-05",
            cognitiveLevel = CognitiveLevel.ANALYZE,
            itemType = "Incomplete Statement"
        ),

        // Domain 5: Assessment and Reporting
        Question(
            id = "q_ppst18",
            domainId = "dom_pe_d",
            topicId = "top_pe_assessment",
            stem = "Before starting a unit on the Philippine Constitution, Teacher Carla conducts an ungraded baseline poll to uncover student misconceptions about the separation of powers. This exemplifies:",
            choices = listOf(
                "Strand 6.2: Engagement of parents in school activities",
                "Strand 4.5: Contextualized teaching and learning materials",
                "Strand 5.1: Diagnostic and formative assessment strategies",
                "Strand 2.6: Positive management of learner behavior"
            ),
            correctIndex = 2,
            rationale = "Strand 5.1 guides teachers in employing diagnostic and formative assessments to identify entry knowledge and tailor instructional pacing.",
            difficulty = QuestionDifficulty.INTERMEDIATE,
            referenceHint = "DepEd Order No. 42, s. 2017 (PPST Strand 5.1)",
            competencyCode = "PE-AS-01",
            cognitiveLevel = CognitiveLevel.APPLY,
            itemType = "Incomplete Statement"
        ),
        Question(
            id = "q_ppst19",
            domainId = "dom_pe_d",
            topicId = "top_pe_assessment",
            stem = "After grading a draft historical essay, Teacher Victor returns rubrics with specific marginal comments pointing out unsupported claims and suggesting archival counter-evidence. This illustrates:",
            choices = listOf(
                "Strand 3.4: Learners in difficult circumstances",
                "Strand 5.3: Feedback to improve student learning",
                "Strand 1.1: Content knowledge across disciplines",
                "Strand 7.1: Personal philosophy of education"
            ),
            correctIndex = 1,
            rationale = "Strand 5.3 emphasizes providing timely, substantive, and descriptive feedback that empowers students to monitor and revise their own work.",
            difficulty = QuestionDifficulty.INTERMEDIATE,
            referenceHint = "DepEd Order No. 42, s. 2017 (PPST Strand 5.3)",
            competencyCode = "PE-AS-02",
            cognitiveLevel = CognitiveLevel.APPLY,
            itemType = "Incomplete Statement"
        ),
        Question(
            id = "q_ppst20",
            domainId = "dom_pe_d",
            topicId = "top_pe_assessment",
            stem = "During quarterly Parent-Teacher Conferences (PTC), Teacher Nina presents student portfolios alongside objective rubrics, explaining growth areas constructively rather than merely reading numerical grades. This honors:",
            choices = listOf(
                "Strand 5.4: Communicating learner progress to stakeholders",
                "Strand 6.4: Complying with school policies and procedures",
                "Strand 4.1: Planning the teaching and learning process",
                "Strand 2.2: Maintaining a fair learning environment"
            ),
            correctIndex = 0,
            rationale = "Strand 5.4 requires regular, transparent, and constructive communication of student learning data to parents and guardians.",
            difficulty = QuestionDifficulty.BOARD_CHALLENGE,
            referenceHint = "DepEd Order No. 42, s. 2017 (PPST Strand 5.4)",
            competencyCode = "PE-AS-03",
            cognitiveLevel = CognitiveLevel.APPLY,
            itemType = "Incomplete Statement"
        ),
        Question(
            id = "q_ppst21",
            domainId = "dom_pe_d",
            topicId = "top_pe_assessment",
            stem = "Upon discovering that 65% of students failed items assessing the distinction between monetary and fiscal policy, Teacher Leo reteaches the concept using a simulation game before administering the summative exam. This reflects:",
            choices = listOf(
                "Strand 3.1: Addressing learner interests and strengths",
                "Strand 1.3: Positive integration of ICT in lessons",
                "Strand 7.3: Professional reflection on teaching habits",
                "Strand 5.5: Using assessment data to enhance practice"
            ),
            correctIndex = 3,
            rationale = "Strand 5.5 directs teachers to analyze assessment results critically to diagnose pedagogical gaps and adjust subsequent instruction.",
            difficulty = QuestionDifficulty.BOARD_CHALLENGE,
            referenceHint = "DepEd Order No. 42, s. 2017 (PPST Strand 5.5)",
            competencyCode = "PE-AS-04",
            cognitiveLevel = CognitiveLevel.EVALUATE,
            itemType = "Computation / Data"
        ),

        // Domain 6: Community Linkages and Professional Engagement
        Question(
            id = "q_ppst22",
            domainId = "dom_pe_a",
            topicId = "top_pe_profession",
            stem = "Teacher Rose partners with the local barangay agricultural council to establish an organic school-community garden that serves as an open-air laboratory for Economics students. This fulfills:",
            choices = listOf(
                "Strand 5.2: Monitoring and evaluation of test results",
                "Strand 2.5: Promotion of purposive classroom learning",
                "Strand 6.1: Learning environments tied to local context",
                "Strand 4.2: Alignment with national curriculum outcomes"
            ),
            correctIndex = 2,
            rationale = "Strand 6.1 requires educators to build learning opportunities that connect classroom concepts directly to community resources and realities.",
            difficulty = QuestionDifficulty.INTERMEDIATE,
            referenceHint = "DepEd Order No. 42, s. 2017 (PPST Strand 6.1)",
            competencyCode = "PE-TP-14",
            cognitiveLevel = CognitiveLevel.APPLY,
            itemType = "Incomplete Statement"
        ),
        Question(
            id = "q_ppst23",
            domainId = "dom_pe_a",
            topicId = "top_pe_profession",
            stem = "A private tutor offers Teacher Dan a 20% commission for every failing student he refers from his regular public school classes. Under the Code of Ethics and PPST Domain 6, what must Teacher Dan do?",
            choices = listOf(
                "Accept the referral fee once quarterly grades are submitted",
                "Accept the arrangement after parents sign a written waiver",
                "Refer struggling learners privately without school records",
                "Refuse the referral offer and provide free remediation"
            ),
            correctIndex = 3,
            rationale = "Strand 6.3 and Article VIII Section 5 of the Code of Ethics prohibit teachers from tutoring for compensation learners under their official classroom care.",
            difficulty = QuestionDifficulty.BOARD_CHALLENGE,
            referenceHint = "Code of Ethics Art. VIII §5; PPST Strand 6.3",
            competencyCode = "PE-TP-15",
            cognitiveLevel = CognitiveLevel.EVALUATE,
            itemType = "Computation / Data"
        ),

        // Domain 7: Personal Growth and Professional Development
        Question(
            id = "q_ppst24",
            domainId = "dom_pe_a",
            topicId = "top_pe_profession",
            stem = "After conducting a classroom action research study on gamified vocabulary drills, Teacher Camille shares her findings during an inter-school symposium to help peer teachers. This exemplifies:",
            choices = listOf(
                "Strand 3.4: Support for learners in emergencies",
                "Strand 1.6: Mother Tongue and bilingual instruction",
                "Strand 7.3: Professional reflection and peer learning",
                "Strand 5.1: Design of classroom diagnostic tests"
            ),
            correctIndex = 2,
            rationale = "Strand 7.3 highlights reflective practice, classroom action research, and sharing professional learning to elevate instructional quality across peers.",
            difficulty = QuestionDifficulty.BOARD_CHALLENGE,
            referenceHint = "DepEd Order No. 42, s. 2017 (PPST Strand 7.3)",
            competencyCode = "PE-TP-16",
            cognitiveLevel = CognitiveLevel.APPLY,
            itemType = "Incomplete Statement"
        ),
        Question(
            id = "q_ppst25",
            domainId = "dom_pe_a",
            topicId = "top_pe_profession",
            stem = "Under the Results-Based Performance Management System (RPMS-PPST), a Proficient Teacher completes her annual Individual Performance Commitment and Review Form (IPCRF) and formulates a targeted career plan. This aligns with:",
            choices = listOf(
                "Strand 4.5: Teaching and learning resources",
                "Strand 6.4: School policies and procedures",
                "Strand 2.3: Management of classroom spaces",
                "Strand 7.5: Professional development goals"
            ),
            correctIndex = 3,
            rationale = "Strand 7.5 requires educators to set personal professional development goals based on self-assessment, IPCRF indicators, and continuous learning.",
            difficulty = QuestionDifficulty.INTERMEDIATE,
            referenceHint = "DepEd Order No. 42, s. 2017 (PPST Strand 7.5)",
            competencyCode = "PE-TP-17",
            cognitiveLevel = CognitiveLevel.APPLY,
            itemType = "Incomplete Statement"
        )
    )
}
