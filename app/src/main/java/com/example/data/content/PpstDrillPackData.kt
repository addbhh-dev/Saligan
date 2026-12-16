package com.example.data.content

import com.example.domain.model.Question
import com.example.domain.model.QuestionDifficulty

/**
 * 25 High-Frequency Situational Classroom Practice Items aligned with the
 * Philippine Professional Standards for Teachers (PPST, DepEd Order 42, s. 2017)
 * across Domains 1 to 7 and Career Stages.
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
                "Strand 1.1: Content knowledge and its application within and across curriculum teaching areas",
                "Strand 1.3: Positive use of ICT in teaching and learning",
                "Strand 1.6: Mother Tongue, Filipino, and English in teaching and learning",
                "Strand 1.4: Strategies for promoting literacy alone"
            ),
            correctIndex = 0,
            rationale = "PPST Strand 1.1 focuses on applying deep content knowledge to make meaningful interdisciplinary connections across curriculum learning areas.",
            difficulty = QuestionDifficulty.INTERMEDIATE,
            referenceHint = "PPST Domain 1 (DepEd Order 42, s. 2017)"
        ),
        Question(
            id = "q_ppst02",
            domainId = "dom_pe_a",
            topicId = "top_pe_profession",
            stem = "Before introducing an expository text, Teacher Mia reviews empirical educational research demonstrating that reciprocal teaching improves reading comprehension among struggling adolescent readers. Applying this evidence demonstrates:",
            choices = listOf(
                "Strand 1.2: Research-based knowledge and principles of teaching and learning",
                "Strand 2.1: Learner safety and security",
                "Strand 4.4: Professional collaboration with external donors",
                "Strand 6.2: Engagement of parents and the wider school community"
            ),
            correctIndex = 0,
            rationale = "Strand 1.2 requires teachers to ground instructional practices in robust educational research and evidence-based learning principles.",
            difficulty = QuestionDifficulty.FOUNDATIONAL,
            referenceHint = "PPST Domain 1 (Research-Based Pedagogy)"
        ),
        Question(
            id = "q_ppst03",
            domainId = "dom_pe_b",
            topicId = "top_pe_technology",
            stem = "In a hybrid Social Studies class, Teacher Ken guides students in evaluating digital primary sources from the National Historical Commission online archives, emphasizing data verification and digital footprint ethics. This aligns with:",
            choices = listOf(
                "Strand 1.3: Positive use of ICT",
                "Strand 3.5: Indigenous Peoples education",
                "Strand 5.3: Reporting summative grades to registrars",
                "Strand 7.1: Personal philosophy of isolated teaching"
            ),
            correctIndex = 0,
            rationale = "Strand 1.3 emphasizes the ethical, secure, and critical use of digital technologies to enrich student learning and critical research skills.",
            difficulty = QuestionDifficulty.FOUNDATIONAL,
            referenceHint = "PPST Domain 1 (Positive Use of ICT)"
        ),
        Question(
            id = "q_ppst04",
            domainId = "dom_pe_a",
            topicId = "top_pe_profession",
            stem = "When teaching economic development, Teacher Grace has students compute dependency ratios and inflation indices from Philippine Statistics Authority tables before writing an essay. Which strand is highlighted?",
            choices = listOf(
                "Strand 1.4: Strategies for promoting literacy and numeracy",
                "Strand 2.3: Management of classroom furniture layout",
                "Strand 6.4: School policies and procedures",
                "Strand 7.2: Dignity of teaching as a profession"
            ),
            correctIndex = 0,
            rationale = "Strand 1.4 mandates employing targeted pedagogical strategies to develop both literacy and numeracy across all subject specializations.",
            difficulty = QuestionDifficulty.INTERMEDIATE,
            referenceHint = "PPST Domain 1 (Literacy & Numeracy)"
        ),
        Question(
            id = "q_ppst05",
            domainId = "dom_pe_c",
            topicId = "top_pe_facilitating",
            stem = "Rather than accepting simple recall answers, a teacher asks probing follow-up questions: 'What evidence justifies that economic policy?' and 'How would marginalized workers be affected?' This best reflects:",
            choices = listOf(
                "Strand 1.5: Strategies for developing critical and creative thinking, as well as other higher-order thinking skills",
                "Strand 2.5: Promotion of purposive rote drill",
                "Strand 4.1: Ordering commercial textbooks",
                "Strand 5.1: Multiple-choice answer key construction"
            ),
            correctIndex = 0,
            rationale = "Strand 1.5 directs educators to employ higher-order questioning techniques that challenge students to analyze, evaluate, and synthesize knowledge.",
            difficulty = QuestionDifficulty.FOUNDATIONAL,
            referenceHint = "PPST Domain 1 (HOTS & Questioning)"
        ),

        // Domain 2: Learning Environment
        Question(
            id = "q_ppst06",
            domainId = "dom_pe_c",
            topicId = "top_pe_facilitating",
            stem = "During a heated classroom debate on agrarian reform, Teacher Joel enforces agreed-upon discussion norms that prohibit ad hominem attacks and protect vulnerable speakers. Which PPST Domain 2 strand is satisfied?",
            choices = listOf(
                "Strand 2.1: Learner safety and security",
                "Strand 1.6: Language medium policy",
                "Strand 4.5: Teaching and learning resources",
                "Strand 7.4: Professional networks"
            ),
            correctIndex = 0,
            rationale = "Strand 2.1 requires teachers to maintain physical, psychological, and emotional safety so learners feel secure to share diverse viewpoints.",
            difficulty = QuestionDifficulty.FOUNDATIONAL,
            referenceHint = "PPST Domain 2 (Learner Safety)"
        ),
        Question(
            id = "q_ppst07",
            domainId = "dom_pe_c",
            topicId = "top_pe_facilitating",
            stem = "Teacher Sarah notices that male students dominate small-group discussions while female students perform secretarial transcription. She intervenes by rotating leadership roles systematically. This advances:",
            choices = listOf(
                "Strand 2.2: Fair learning environment",
                "Strand 3.4: Learners in difficult circumstances",
                "Strand 5.2: Monitoring numerical score averages",
                "Strand 6.1: Community engagement with local businesses"
            ),
            correctIndex = 0,
            rationale = "Strand 2.2 obligates teachers to provide an equitable learning environment free from gender stereotyping and bias.",
            difficulty = QuestionDifficulty.INTERMEDIATE,
            referenceHint = "PPST Domain 2 (Fair Learning Environment)"
        ),
        Question(
            id = "q_ppst08",
            domainId = "dom_pe_c",
            topicId = "top_pe_facilitating",
            stem = "To maximize active engagement, Teacher Bryan establishes distinct learning stations with clearly timed signals, smooth transitions, and assigned student roles. This practices:",
            choices = listOf(
                "Strand 2.3: Management of classroom structure and activities",
                "Strand 1.2: Rote educational memorization",
                "Strand 4.3: Community curriculum adaptation",
                "Strand 6.3: Code of Ethics enforcement"
            ),
            correctIndex = 0,
            rationale = "Strand 2.3 centers on designing and managing organized classroom structures, group activities, and seamless instructional transitions.",
            difficulty = QuestionDifficulty.FOUNDATIONAL,
            referenceHint = "PPST Domain 2 (Classroom Management)"
        ),
        Question(
            id = "q_ppst09",
            domainId = "dom_pe_c",
            topicId = "top_pe_facilitating",
            stem = "Under DepEd Order No. 40, s. 2012 (Child Protection Policy), a teacher addressing a chronically disruptive student uses private conferencing and restorative agreements rather than public humiliation or physical tasks. This exemplifies:",
            choices = listOf(
                "Strand 2.6: Management of learner behavior through positive and non-violent discipline",
                "Strand 2.4: Elimination of all classroom rules",
                "Strand 5.4: Automatic zero grade assignment",
                "Strand 7.2: Surrendering authority to peer tribunals"
            ),
            correctIndex = 0,
            rationale = "Strand 2.6 mandates constructive, non-violent discipline strategies that preserve child dignity and encourage self-regulation under DepEd Child Protection rules.",
            difficulty = QuestionDifficulty.FOUNDATIONAL,
            referenceHint = "PPST Domain 2 (Positive Discipline)"
        ),

        // Domain 3: Diversity of Learners
        Question(
            id = "q_ppst10",
            domainId = "dom_pe_c",
            topicId = "top_pe_learning",
            stem = "When designing a unit on Philippine geography, Teacher Dan prepares reading materials at varying Lexile levels and provides audio-described topographical maps. This responds to:",
            choices = listOf(
                "Strand 3.1: Learners' gender, needs, strengths, interests, and experiences",
                "Strand 1.1: Memorizing provincial capital names",
                "Strand 4.2: Writing summative board exam items",
                "Strand 6.4: Filing annual civil service asset statements"
            ),
            correctIndex = 0,
            rationale = "Strand 3.1 requires teachers to differentiate learning experiences according to students' varied abilities, background knowledge, and sensory modalities.",
            difficulty = QuestionDifficulty.FOUNDATIONAL,
            referenceHint = "PPST Domain 3 (Learner Diversity)"
        ),
        Question(
            id = "q_ppst11",
            domainId = "dom_pe_c",
            topicId = "top_pe_learning",
            stem = "In an inclusive school in Bukidnon, a teacher integrates Talaandig indigenous customary governance systems into the Araling Panlipunan curriculum alongside state laws. This satisfies:",
            choices = listOf(
                "Strand 3.5: Teaching learners from indigenous groups (IPEd)",
                "Strand 2.1: Classroom physical evacuation drills",
                "Strand 5.1: Standardized multiple-choice test banking",
                "Strand 7.5: Filing promotion application paperwork"
            ),
            correctIndex = 0,
            rationale = "Strand 3.5 requires designing culturally responsive curricula that honor and integrate indigenous knowledge systems and practices (IKSPs).",
            difficulty = QuestionDifficulty.INTERMEDIATE,
            referenceHint = "PPST Domain 3 (Indigenous Education)"
        ),
        Question(
            id = "q_ppst12",
            domainId = "dom_pe_c",
            topicId = "top_pe_learning",
            stem = "A public school accommodates a Grade 7 student diagnosed with severe dyscalculia by allowing graphic calculation aids and oral rationale explanations under an Individualized Education Plan (IEP). This fulfills:",
            choices = listOf(
                "Strand 3.3: Learners with disabilities, giftedness, and talents (RA 11650)",
                "Strand 1.3: Social media account setup",
                "Strand 4.4: Soliciting private commercial sponsorships",
                "Strand 6.3: Partisan political endorsement"
            ),
            correctIndex = 0,
            rationale = "Strand 3.3 and RA 11650 direct teachers to implement reasonable accommodations and differentiated assessment strategies for learners with disabilities.",
            difficulty = QuestionDifficulty.INTERMEDIATE,
            referenceHint = "PPST Domain 3 (Learners with Disabilities)"
        ),
        Question(
            id = "q_ppst13",
            domainId = "dom_pe_c",
            topicId = "top_pe_learning",
            stem = "Following a devastating typhoon that displaced 40 families to a municipal gymnasium, a teacher designs psychosocial support sessions and modular activity kits. This demonstrates:",
            choices = listOf(
                "Strand 3.4: Learners in difficult circumstances, including displacement, disasters, and armed conflict",
                "Strand 2.3: Permanent classroom furniture arrangement",
                "Strand 5.3: Ranking students on a bell curve",
                "Strand 7.1: Isolated teacher scholarship study"
            ),
            correctIndex = 0,
            rationale = "Strand 3.4 mandates deploying adaptive, trauma-informed learning interventions for students facing displacement, disasters, or emergency crises.",
            difficulty = QuestionDifficulty.FOUNDATIONAL,
            referenceHint = "PPST Domain 3 (Difficult Circumstances)"
        ),

        // Domain 4: Curriculum and Planning
        Question(
            id = "q_ppst14",
            domainId = "dom_pe_b",
            topicId = "top_pe_curriculum",
            stem = "When preparing a Daily Lesson Log (DLL), Teacher Leah ensures that the day's cognitive activities, formative checks, and homework directly trace back to the DepEd MATATAG curriculum competency guide. This aligns with:",
            choices = listOf(
                "Strand 4.2: Learning outcomes aligned with learning competencies",
                "Strand 3.2: Native language immersion drills",
                "Strand 6.1: Community fiesta planning",
                "Strand 7.4: International conference attending"
            ),
            correctIndex = 0,
            rationale = "Strand 4.2 requires teachers to align daily learning outcomes explicitly with official prescribed curriculum competencies.",
            difficulty = QuestionDifficulty.FOUNDATIONAL,
            referenceHint = "PPST Domain 4 (Curriculum Alignment)"
        ),
        Question(
            id = "q_ppst15",
            domainId = "dom_pe_b",
            topicId = "top_pe_curriculum",
            stem = "In a school-based Learning Action Cell (LAC), Social Studies teachers co-plan an interdisciplinary lesson plan combining local oral history with regional geographic mapping. This activity reflects:",
            choices = listOf(
                "Strand 4.4: Professional collaboration to enrich teaching practice",
                "Strand 2.1: Lockout drills during class hours",
                "Strand 3.3: Pure special education diagnosis",
                "Strand 5.4: Mailing report cards to district supervisors"
            ),
            correctIndex = 0,
            rationale = "Strand 4.4 highlights teacher collaboration through peer observation, LAC sessions, and co-planning to enhance instructional delivery.",
            difficulty = QuestionDifficulty.INTERMEDIATE,
            referenceHint = "PPST Domain 4 (Professional Collaboration / LAC)"
        ),
        Question(
            id = "q_ppst16",
            domainId = "dom_pe_b",
            topicId = "top_pe_curriculum",
            stem = "Instead of relying exclusively on outdated commercial textbooks, Teacher Mark curates primary documents, municipal tax maps, and indigenous artifacts to contextualize a local history lesson. This satisfies:",
            choices = listOf(
                "Strand 4.5: Teaching and learning resources including ICT",
                "Strand 1.6: Exclusive English monolingualism",
                "Strand 5.2: Secret grade record keeping",
                "Strand 7.2: Professional dress code maintenance"
            ),
            correctIndex = 0,
            rationale = "Strand 4.5 directs teachers to select, develop, and contextualize diverse teaching resources to meaningfully support learning goals.",
            difficulty = QuestionDifficulty.FOUNDATIONAL,
            referenceHint = "PPST Domain 4 (Instructional Resources)"
        ),
        Question(
            id = "q_ppst17",
            domainId = "dom_pe_b",
            topicId = "top_pe_curriculum",
            stem = "A Master Teacher designs a sequential learning progression that bridges Grade 7 introductory Asian geography smoothly into Grade 8 World History without gaps. In PPST Career Stages, this reflects:",
            choices = listOf(
                "Career Stage 3 (Highly Proficient Teacher) modeling curriculum sequencing across grade levels",
                "Career Stage 1 (Beginning Teacher) requiring daily script supervision",
                "Pre-service student intern observation practice",
                "Administrative clerk auditing attendance registers"
            ),
            correctIndex = 0,
            rationale = "Under the PPST Career Stages, Highly Proficient Teachers (Career Stage 3) exhibit mastery in curriculum planning and mentor colleagues across grade levels.",
            difficulty = QuestionDifficulty.BOARD_CHALLENGE,
            referenceHint = "PPST Career Stages (DepEd Order 42, s. 2017)"
        ),

        // Domain 5: Assessment and Reporting
        Question(
            id = "q_ppst18",
            domainId = "dom_pe_d",
            topicId = "top_pe_assessment",
            stem = "Before starting a unit on the Philippine Constitution, Teacher Carla conducts an ungraded baseline poll to uncover student misconceptions about the separation of powers. This exemplifies:",
            choices = listOf(
                "Strand 5.1: Design, selection, organization, and use of diagnostic and formative assessment",
                "Strand 2.6: Administering punitive detention",
                "Strand 4.5: Purchasing commercial textbooks",
                "Strand 6.2: Inviting parents to clean classrooms"
            ),
            correctIndex = 0,
            rationale = "Strand 5.1 guides teachers in employing diagnostic and formative assessments to identify entry knowledge and tailor instructional pacing.",
            difficulty = QuestionDifficulty.FOUNDATIONAL,
            referenceHint = "PPST Domain 5 (Diagnostic Assessment)"
        ),
        Question(
            id = "q_ppst19",
            domainId = "dom_pe_d",
            topicId = "top_pe_assessment",
            stem = "After grading a draft historical essay, Teacher Victor returns rubrics with specific marginal comments pointing out unsupported claims and suggesting archival counter-evidence. This illustrates:",
            choices = listOf(
                "Strand 5.3: Feedback to improve learning",
                "Strand 1.1: General lecturing without grading",
                "Strand 3.4: Emergency disaster relief",
                "Strand 7.1: Isolated teacher philosophical reflection"
            ),
            correctIndex = 0,
            rationale = "Strand 5.3 emphasizes providing timely, substantive, and descriptive feedback that empowers students to monitor and revise their own work.",
            difficulty = QuestionDifficulty.FOUNDATIONAL,
            referenceHint = "PPST Domain 5 (Descriptive Feedback)"
        ),
        Question(
            id = "q_ppst20",
            domainId = "dom_pe_d",
            topicId = "top_pe_assessment",
            stem = "During quarterly Parent-Teacher Conferences (PTC), Teacher Nina presents student portfolios alongside objective rubrics, explaining growth areas constructively rather than merely reading numerical grades. This honors:",
            choices = listOf(
                "Strand 5.4: Communication of learner needs, progress, and achievement to key stakeholders",
                "Strand 2.2: Gender isolation in seating arrangements",
                "Strand 4.1: Ordering school cafeteria supplies",
                "Strand 6.4: Enforcing municipal curfew ordinances"
            ),
            correctIndex = 0,
            rationale = "Strand 5.4 requires regular, transparent, and constructive communication of student learning data to parents and guardians.",
            difficulty = QuestionDifficulty.INTERMEDIATE,
            referenceHint = "PPST Domain 5 (Reporting Progress)"
        ),
        Question(
            id = "q_ppst21",
            domainId = "dom_pe_d",
            topicId = "top_pe_assessment",
            stem = "Upon discovering that 65% of students failed items assessing the distinction between monetary and fiscal policy, Teacher Leo reteaches the concept using a simulation game before administering the summative exam. This reflects:",
            choices = listOf(
                "Strand 5.5: Use of assessment data to enhance teaching and learning practice",
                "Strand 1.3: Ignoring test scores to stay on schedule",
                "Strand 3.1: Blaming student aptitude for poor results",
                "Strand 7.3: Abandoning the curriculum entirely"
            ),
            correctIndex = 0,
            rationale = "Strand 5.5 directs teachers to analyze assessment results critically to diagnose pedagogical gaps and adjust subsequent instruction.",
            difficulty = QuestionDifficulty.FOUNDATIONAL,
            referenceHint = "PPST Domain 5 (Data-Driven Instruction)"
        ),

        // Domain 6: Community Linkages and Professional Engagement
        Question(
            id = "q_ppst22",
            domainId = "dom_pe_a",
            topicId = "top_pe_profession",
            stem = "Teacher Rose partners with the local barangay agricultural council to establish an organic school-community garden that serves as an open-air laboratory for Economics students. This fulfills:",
            choices = listOf(
                "Strand 6.1: Establishment of learning environments that are responsive to community contexts",
                "Strand 2.5: Isolating school activities behind locked gates",
                "Strand 4.2: Writing national standardized tests",
                "Strand 5.2: Calculating class grade averages"
            ),
            correctIndex = 0,
            rationale = "Strand 6.1 requires educators to build learning opportunities that connect classroom concepts directly to community resources and realities.",
            difficulty = QuestionDifficulty.FOUNDATIONAL,
            referenceHint = "PPST Domain 6 (Community Linkages)"
        ),
        Question(
            id = "q_ppst23",
            domainId = "dom_pe_a",
            topicId = "top_pe_profession",
            stem = "A private tutor offers Teacher Dan a 20% commission for every failing student he refers from his regular public school classes. Under the Code of Ethics and PPST Domain 6, what must Teacher Dan do?",
            choices = listOf(
                "Firmly refuse, as Article VIII, Section 5 of the Code of Ethics strictly prohibits teachers from accepting remuneration for tutoring their own enrolled students",
                "Accept the commission if paid after the semester ends",
                "Accept provided the students' parents sign an informal waiver",
                "Refer only the bottom five students to remain discreet"
            ),
            correctIndex = 0,
            rationale = "Strand 6.3 and Article VIII Section 5 of the Code of Ethics prohibit teachers from tutoring for compensation learners under their official classroom care.",
            difficulty = QuestionDifficulty.INTERMEDIATE,
            referenceHint = "PPST Domain 6 & Code of Ethics"
        ),

        // Domain 7: Personal Growth and Professional Development
        Question(
            id = "q_ppst24",
            domainId = "dom_pe_a",
            topicId = "top_pe_profession",
            stem = "After conducting a classroom action research study on gamified vocabulary drills, Teacher Camille shares her findings during an inter-school symposium to help peer teachers. This exemplifies:",
            choices = listOf(
                "Strand 7.3: Professional reflection and learning to improve practice",
                "Strand 1.6: Exclusive mother-tongue prohibition",
                "Strand 3.4: Relief goods distribution",
                "Strand 5.1: Constructing final exam answer keys"
            ),
            correctIndex = 0,
            rationale = "Strand 7.3 highlights reflective practice, classroom action research, and sharing professional learning to elevate instructional quality across peers.",
            difficulty = QuestionDifficulty.FOUNDATIONAL,
            referenceHint = "PPST Domain 7 (Reflective Practice)"
        ),
        Question(
            id = "q_ppst25",
            domainId = "dom_pe_a",
            topicId = "top_pe_profession",
            stem = "Under the Results-Based Performance Management System (RPMS-PPST), a Proficient Teacher completes her annual Individual Performance Commitment and Review Form (IPCRF) and formulates a targeted Professional Development Plan. This aligns with:",
            choices = listOf(
                "Strand 7.5: Professional development goals",
                "Strand 2.3: Cleaning classroom blackboards",
                "Strand 4.5: Ordering textbook cartons",
                "Strand 6.4: Enforcing municipal traffic codes"
            ),
            correctIndex = 0,
            rationale = "Strand 7.5 requires educators to set personal professional development goals based on self-assessment, IPCRF indicators, and continuous learning.",
            difficulty = QuestionDifficulty.FOUNDATIONAL,
            referenceHint = "PPST Domain 7 (Professional Development Goals)"
        )
    )
}
