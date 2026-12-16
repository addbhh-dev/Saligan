package com.example.data.content

import com.example.domain.model.CommonlyConfusedEntry
import com.example.domain.model.CommonlyConfusedTryIt
import com.example.domain.model.KeyTerm
import com.example.domain.model.LessonSourceClaim
import com.example.domain.model.MythFactItem
import com.example.domain.model.RichLessonContent
import com.example.domain.model.RichLessonSection
import com.example.domain.model.RichQuickCheck
import com.example.domain.model.RichSectionType
import com.example.domain.model.SituationalTrap
import com.example.domain.model.UnitKeyFactsTable

object DeepResearchProfEdData {
    val supplements: List<DeepTopicSupplement> = listOf(
        DeepTopicSupplement(
            topicId = "top_pe_profession",
            estimatedMinutes = 18,
            extraTerms = listOf(
                KeyTerm("RA 7836", "Philippine Teachers Professionalization Act (1994) placing licensure and the Board for Professional Teachers under PRC."),
                KeyTerm("RA 9293", "2004 amendment updating LET eligibility, 18-unit education earners, and refresher rules for teachers inactive 5+ years."),
                KeyTerm("RA 10912 (CPD Law)", "Continuing Professional Development mandate requiring lifelong upskilling tied to PPST career growth.")
            ),
            extraBoardTips = listOf(
                "Separate RA 4670 (6 hours actual classroom teaching max; 25% additional compensation up to 8 hours) from Code of Ethics (Art. VIII on learner dignity: never monetize tutoring your own assigned students)."
            ),
            richContent = RichLessonContent(
                topicId = "top_pe_profession",
                part = "PE-A",
                learningOutcome = "Analyze Philippine teacher statutes, PRC Code of Ethics dilemmas, and PPST career progression to resolve real legal-ethical classroom cases.",
                hook = "May a high school teacher offer paid after-school tutorial sessions to struggling learners inside her own advisory class if parents voluntarily pay? The Code of Ethics says NO—understanding WHY prevents common board exam traps.",
                objectives = listOf(
                    "Distinguish statutory entitlements under RA 4670 (Magna Carta) from licensure mandates under RA 7836 and RA 9293.",
                    "Resolve ethical conflicts involving learner assessment, gift-giving, and tutoring using PRC Code of Ethics Articles II–XI.",
                    "Map teaching evidence across PPST's 7 Domains and 4 Career Stages (Beginning to Distinguished)."
                ),
                sections = listOf(
                    RichLessonSection(
                        type = RichSectionType.DEFINE,
                        heading = "Statutory Pillars: RA 4670, RA 7836, RA 9293 & Batas Pambansa 232",
                        paragraphs = listOf(
                            "Philippine teacher governance balances social protection with professional accountability. BP 232 (Education Act of 1982) codifies academic freedom, school community rights, and free expression within lawful limits. RA 4670 (1966 Magna Carta for Public School Teachers) safeguards tenure after probationary status, limits actual teaching to 6 hours/day (with at least 25% extra pay if exceeding 6 up to 8 hours), grants special hardship allowances (25% of monthly salary in hazard/isolated areas), and provides study leave up to one year after 7 years of service (at 60% salary).",
                            "RA 7836 (1994) professionalized teaching via PRC-administered LET examinations, later amended by RA 9293 (2004) allowing special permittees and requiring teachers who have not practiced for 5 consecutive years to complete 12 units of education courses (6 pedagogy + 6 content) before returning."
                        ),
                        example = "A teacher transferred mid-school-year solely because of union activism violates RA 4670's security against arbitrary transfer without due notice and consent (barring bona fide exigency).",
                        quickCheck = RichQuickCheck(
                            question = "After how many years of public school service can a teacher qualify for a 1-year study leave with 60% pay under RA 4670?",
                            answer = "At least 7 years of continuous service (Section 24 of RA 4670)."
                        )
                    ),
                    RichLessonSection(
                        type = RichSectionType.EXPLAIN,
                        heading = "Code of Ethics Logic: Resolving Real Fiduciary Conflicts",
                        paragraphs = listOf(
                            "The Code of Ethics for Professional Teachers (PRC Res. 435, s. 1997) treats teachers as fiduciaries wielding asymmetric power over learners. Article VIII forbids accepting favors/gifts in exchange for grades, prohibits corporal punishment, and strictly bars charging tutorial fees to one's own students because doing so creates a conflict of interest to withhold regular instruction.",
                            "Article II places the teacher as civic trustee ('non-partisan' in campaigning while free to vote and discuss public issues objectively); Article IV obligates continuous growth; Article V governs collegial loyalty (never undermine a colleague's reputation to parents, and claim credit strictly for one's own work)."
                        ),
                        example = "If a teacher falls in love with a legal-age senior student, Art. VIII Sec. 7 allows the relationship ONLY if the teacher exercises the utmost professional discretion to avoid scandal, favoritism, or abuse of grading power."
                    ),
                    RichLessonSection(
                        type = RichSectionType.DISCUSS,
                        heading = "PPST (DO 42, s. 2017) & Philosophical Alignments",
                        paragraphs = listOf(
                            "The Philippine Professional Standards for Teachers tracks 7 Domains (Content & Pedagogy, Learning Environment, Diversity of Learners, Curriculum & Planning, Assessment & Reporting, Community Linkages, Personal/Professional Growth) across four career stages: Beginning (Stage 1, new LET passers), Proficient (Stage 2, independent practice), Highly Proficient (Stage 3, mentoring peers), and Distinguished (Stage 4, national/system leadership)."
                        ),
                        example = "RPMS-PPST portfolios evaluate classroom observable indicators (COIs) and non-observable indicators (NCOIs) rather than seniority alone."
                    ),
                    RichLessonSection(
                        type = RichSectionType.SYNTHESIZE,
                        heading = "Legal & Ethical Resolution Checklist",
                        paragraphs = listOf(
                            "Ask 3 questions on every Prof Ed ethics scenario: (1) Whose right or welfare is primary? (Always the learner under 'in loco parentis' and Child Protection Policy DO 40, s. 2012). (2) Does money, gift, or authority compromise objective grading? (3) Which formal grievance channel honors collegial dignity before public escalation?"
                        ),
                        example = "Never leak confidential grades or learner psychological records on social media—violates both Code of Ethics and Data Privacy Act (RA 10173)."
                    )
                ),
                commonlyConfused = listOf(
                    CommonlyConfusedEntry(
                        topicId = "top_pe_profession",
                        confusion = "RA 7836 vs. RA 9293 vs. RA 4670",
                        whyRightAnswerIsRight = "RA 4670 (1966) governs working conditions, 6-hour teaching load, and welfare of public teachers; RA 7836 (1994) created the PRC Board & LET licensure; RA 9293 (2004) amended 7836 on 18-unit qualifiers, special permits, and 5-year inactive refresher units.",
                        tryIt = CommonlyConfusedTryIt(
                            stem = "Teacher Elena passed LET in 2014, worked in corporate HR for 8 years, and now applies to teach in public senior high school. What statutory rule applies?",
                            choices = listOf(
                                "She must retake the entire LET from scratch under RA 7836.",
                                "She must take 12 units of refresher courses (6 pedagogy, 6 content) under RA 9293.",
                                "She receives immediate study leave with 60% pay under RA 4670.",
                                "She skips all refresher requirements because licenses never need refresher units."
                            ),
                            answerIndex = 1,
                            rationales = listOf(
                                "Passing LET is lifetime licensure; she does not retake LET.",
                                "Correct: RA 9293 requires 12 refresher units for licensed teachers who have not practiced for the past 5 consecutive years.",
                                "Study leave under RA 4670 applies after 7 years of active teaching service.",
                                "RA 9293 specifically imposes the 5-year inactivity refresher rule."
                            )
                        )
                    )
                ),
                myths = listOf(
                    MythFactItem(
                        statement = "Teachers cannot accept any voluntary tutoring job anywhere outside class.",
                        isMyth = true,
                        explanation = "Teachers may tutor learners NOT under their own class/grading authority, provided it does not conflict with official school hours or duties."
                    )
                ),
                unitKeyFacts = UnitKeyFactsTable(
                    title = "Core Teacher Statutes Matrix",
                    headers = listOf("Statute / Order", "Year", "Primary Guarantee / Rule"),
                    rows = listOf(
                        listOf("RA 4670", "1966", "6-hr teaching limit; 25% OT/hazard pay; 7-yr study leave"),
                        listOf("BP 232", "1982", "Rights & duties of parents, students, teachers, schools"),
                        listOf("RA 7836 / 9293", "1994 / 2004", "PRC LET licensure & 5-yr inactive refresher rule"),
                        listOf("DO 42, s. 2017", "2017", "PPST 7 Domains × 4 Career Stages")
                    )
                ),
                mnemonic = "4670 = Teacher Welfare (6 hrs, 7 yrs, 25%); 7836/9293 = PRC Licensure; DO 42 = PPST.",
                sources = listOf(
                    LessonSourceClaim("Public school teachers' workload, leave, and compensation safeguards.", "Republic Act No. 4670 (Magna Carta for Public School Teachers)."),
                    LessonSourceClaim("Fiduciary duties across state, community, colleagues, and learners.", "PRC Board for Professional Teachers Res. No. 435, s. 1997 (Code of Ethics).")
                )
            )
        ),

        DeepTopicSupplement(
            topicId = "top_pe_community_leadership",
            estimatedMinutes = 18,
            enrichedSummary = "Sociological theories of education, School-Based Management (RA 9155), Brigada Eskwela, transformative leadership, and toxic vs. collaborative school culture.",
            extraTerms = listOf(
                KeyTerm("School-Based Management (SBM)", "Decentralized governance under RA 9155 empowering principals, teachers, parents, and LGUs via School Improvement Plans (SIP)."),
                KeyTerm("Transformational Leadership", "Inspiring shared moral vision and intrinsic teacher commitment beyond mere compliance (Bass & Burns)."),
                KeyTerm("Social Capital", "Networks of mutual trust and reciprocity among school, family, and barangay partners (Coleman & Putnam).")
            ),
            extraBoardTips = listOf(
                "In RA 9155 (Governance of Basic Education Act of 2001), the School Head is BOTH instructional leader AND administrative manager.",
                "Distinguish Functionalism (shared norms/order) vs. Conflict Theory (hidden sorting/reproduction) vs. Symbolic Interactionism (teacher expectations/Pygmalion effect)."
            ),
            richContent = RichLessonContent(
                topicId = "top_pe_community_leadership",
                part = "PE-A",
                learningOutcome = "Analyze how school culture, sociological power structures, SBM governance (RA 9155), and leadership styles determine school improvement outcomes.",
                hook = "Why do two public schools with identical DepEd MOOE budgets achieve dramatically different dropout and literacy rates? Because organizational culture and principal-community leadership either amplify trust or breed defensive isolation.",
                objectives = listOf(
                    "Compare Structural Functionalism, Conflict Theory (hidden curriculum/reproduction), and Symbolic Interactionism in schooling.",
                    "Apply RA 9155 (SBM, SIP/AIP) and Article III of the Code of Ethics to school-community partnerships.",
                    "Contrast Transformational, Transactional, Servant, and Situational Leadership (Hersey-Blanchard) in school crises."
                ),
                sections = listOf(
                    RichLessonSection(
                        type = RichSectionType.DEFINE,
                        heading = "Three Sociological Lenses on Schools & Society",
                        paragraphs = listOf(
                            "Structural Functionalism (Durkheim, Parsons) treats school as a stabilizing organ transmitting shared civic norms, social sorting by merit, and occupational readiness. Conflict Theory (Marx, Bowles & Gintis, Bourdieu) challenges that benign view: through 'cultural capital' and tracking, schools often reproduce existing socioeconomic hierarchies unless consciously interrupted.",
                            "Symbolic Interactionism zooms into daily classroom micro-interactions: Rosenthal & Jacobson's Pygmalion (self-fulfilling prophecy) Effect proves that subtle teacher labels ('slow section' vs. 'honors') alter wait time, questioning depth, and eventual student performance."
                        ),
                        example = "Assigning struggling readers permanently to low-expectation worksheets (Conflict/Interactionist critique) lowers self-efficacy, whereas heterogenous peer mentoring expands social capital."
                    ),
                    RichLessonSection(
                        type = RichSectionType.EXPLAIN,
                        heading = "RA 9155 & School-Based Management (SBM) Mechanics",
                        paragraphs = listOf(
                            "Enacted in 2001, Republic Act No. 9155 shifted authority from centralized Manila bureaucracy down to the school as the frontline unit of change. It elevated the School Head as BOTH administrative manager (budgeting MOOE transparently with the School Governing Council) and instructional leader (mentoring teachers through LAC sessions).",
                            "Community partnerships operate through Shared Governance: PTAs (DO 54, s. 2009), School Governing Councils (SGCs), Adopt-a-School (RA 8525 giving tax incentives to private donors), and Brigada Eskwela—all aligned under a multi-year School Improvement Plan (SIP)."
                        ),
                        example = "Under RA 8525, private companies donating laboratory equipment or classroom repairs receive tax deductions, whereas PTAs cannot impose mandatory non-voluntary fees on indigent learners."
                    ),
                    RichLessonSection(
                        type = RichSectionType.DISCUSS,
                        heading = "Leadership Styles & Toxic vs. Professional Learning Cultures",
                        paragraphs = listOf(
                            "Transactional leadership exchanges rewards/compliance for routine tasks (useful for deadline paperwork), whereas Transformational leadership elevates purpose, intellectual stimulation, and collaborative ownership. Hersey & Blanchard's Situational Leadership adjusts directive vs. supportive behavior to staff maturity/readiness.",
                            "Deal & Peterson contrast toxic school cultures (blaming learners, clique silos, cynicism toward PD) against collaborative Professional Learning Communities (PLCs/DepEd LACs under DO 35, s. 2016) where teachers co-analyze student work openly."
                        ),
                        example = "When onboarding fresh graduates, a Situational Leader uses high direction + high support (Coaching), transitioning to low direction (Delegating) with master teachers."
                    ),
                    RichLessonSection(
                        type = RichSectionType.SYNTHESIZE,
                        heading = "Governance & Leadership Decision Rules",
                        paragraphs = listOf(
                            "Anchor board cues: Instructional + Admin Leader = RA 9155; Private sector school tax-incentive partnership = RA 8525 (Adopt-a-School); Community-based DepEd teacher PD = Learning Action Cells (LACs); Self-fulfilling expectation = Pygmalion/Interactionism."
                        ),
                        example = "Under Code of Ethics Art. III, teachers act as civic facilitators and must study local customs respectfully rather than imposing elitist condescension."
                    )
                ),
                commonlyConfused = listOf(
                    CommonlyConfusedEntry(
                        topicId = "top_pe_community_leadership",
                        confusion = "Transformational Leadership vs. Transactional Leadership vs. Servant Leadership",
                        whyRightAnswerIsRight = "Transactional leadership motivates via contingent rewards and compliance; Transformational leadership inspires collective innovation and higher moral purpose; Servant leadership prioritizes developing and empowering followers' welfare first.",
                        tryIt = CommonlyConfusedTryIt(
                            stem = "A new principal notices teachers only submit lesson plans to avoid memos. She forms Learning Action Cells, invites shared curriculum decision-making, and inspires pride in turning the school into a literacy hub. Which style is this?",
                            choices = listOf("Laissez-faire", "Transactional", "Transformational", "Autocratic"),
                            answerIndex = 2,
                            rationales = listOf(
                                "She actively guides and builds collaborative capacity rather than stepping back.",
                                "Transactional focuses on compliance/reward exchanges rather than shared vision.",
                                "Correct: Transformational leadership builds intrinsic commitment, shared vision, and capacity.",
                                "Autocratic centralizes orders without collaborative empowerment."
                            )
                        )
                    )
                ),
                myths = listOf(
                    MythFactItem(
                        statement = "A principal's main statutory role under RA 9155 is purely financial and administrative paperwork.",
                        isMyth = true,
                        explanation = "RA 9155 explicitly designates the School Head as BOTH an instructional leader and an administrative manager."
                    )
                ),
                unitKeyFacts = UnitKeyFactsTable(
                    title = "School Governance & Leadership Laws",
                    headers = listOf("Law / Framework", "Focus", "Operational Mechanism"),
                    rows = listOf(
                        listOf("RA 9155 (2001)", "Governance of Basic Ed", "SBM; School Head = instructional + admin leader"),
                        listOf("RA 8525 (1998)", "Adopt-a-School", "Tax incentives for private partners aiding public schools"),
                        listOf("DO 35, s. 2016", "Learning Action Cells", "School-based collaborative teacher PD"),
                        listOf("Hersey-Blanchard", "Situational Leadership", "Matches leadership style to follower readiness")
                    )
                ),
                mnemonic = "RA 9155 = SBM Dual Head (Instructional + Admin); RA 8525 = Adopt-a-School.",
                sources = listOf(
                    LessonSourceClaim("Decentralized shared governance framework empowering school heads and communities.", "Republic Act No. 9155 (Governance of Basic Education Act of 2001)."),
                    LessonSourceClaim("Effects of teacher expectations on student intellectual gains.", "Rosenthal, R. & Jacobson, L. Pygmalion in the Classroom.")
                )
            )
        ),

        DeepTopicSupplement(
            topicId = "top_pe_curriculum",
            estimatedMinutes = 18,
            extraTerms = listOf(
                KeyTerm("Constructive Alignment", "John Biggs' principle ensuring learning outcomes, teaching activities, and assessments test the exact same cognitive verb."),
                KeyTerm("Curriculum Types (Glatthorn)", "Recommended, Written, Taught, Supported, Assessed, Learned, and Hidden curricula."),
                KeyTerm("MATATAG Curriculum (2023)", "DepEd reform decongesting learning competencies ~70% to focus deeply on literacy, numeracy, and values.")
            ),
            extraBoardTips = listOf(
                "Separate Tyler (4-step deductive objectives-first rationale) from Taba (grassroots inductive 7-step model starting with teacher diagnosis of learner needs)."
            ),
            richContent = RichLessonContent(
                topicId = "top_pe_curriculum",
                part = "PE-B",
                learningOutcome = "Diagnose curriculum alignment gaps across Tyler, Taba, UbD, Glatthorn's seven curricula, and Philippine K-12 / MATATAG reforms.",
                hook = "Why can a written DepEd curriculum guide look world-class on paper yet leave Grade 4 learners unable to comprehend simple texts? Because the Written, Taught, Assessed, and Hidden curricula fractured out of alignment.",
                objectives = listOf(
                    "Contrast Ralph Tyler's linear administrative rationale with Hilda Taba's grassroots inductive model.",
                    "Apply Wiggins & McTighe's Backward Design (UbD) and Biggs' Constructive Alignment to unit planning.",
                    "Track Glatthorn's seven curricula and Philippine reforms from RBEC to RA 10533 and MATATAG."
                ),
                sections = listOf(
                    RichLessonSection(
                        type = RichSectionType.DEFINE,
                        heading = "Curriculum Models: Deductive (Tyler) vs. Inductive (Taba) vs. UbD",
                        paragraphs = listOf(
                            "Ralph Tyler's Rationale (1949) anchors curriculum in four sequential questions: Purpose (objectives), Learning Experiences, Organization, and Evaluation. Administrators often apply it top-down.",
                            "Hilda Taba (1962) inverted that hierarchy: because teachers know learners firsthand, curriculum must grow bottom-up (grassroots model) beginning with diagnosing learner needs -> formulating objectives -> selecting/organizing content & activities -> designing evaluation. Meanwhile, Grant Wiggins & Jay McTighe's Understanding by Design (UbD) plans backward: Stage 1 Desired Enduring Understandings -> Stage 2 Acceptable Performance Evidence -> Stage 3 Learning Activities—preventing activity-driven busywork."
                        ),
                        example = "If a teacher chooses a fun diorama craft FIRST and only afterward writes 'Students will explain climate causes,' she violated UbD Stage 2->3 alignment."
                    ),
                    RichLessonSection(
                        type = RichSectionType.EXPLAIN,
                        heading = "Glatthorn's Seven Curricula & Curriculum Alignment",
                        paragraphs = listOf(
                            "Allan Glatthorn exposed why educational reforms misfire by distinguishing seven layers: Recommended (CHED/DepEd/UNESCO policy), Written (syllabi/CGs), Taught (actual classroom delivery), Supported (textbooks, labs, ICT), Assessed (quizzes, NAT), Learned (what students actually internalize—the most crucial layer), and Hidden (implicit norms conveyed by grading, discipline, and gender seating).",
                            "Vertical articulation aligns progression across grade levels (spiral progression in RA 10533), while horizontal articulation coordinates concepts across subjects within the same grade."
                        ),
                        example = "If a science syllabus emphasizes inquiry ('design an experiment') while quarterly exams test only textbook definitions, Assessed Curriculum overrides Taught Curriculum—causing students to cram definitions instead of experimenting."
                    ),
                    RichLessonSection(
                        type = RichSectionType.DISCUSS,
                        heading = "RA 10533 (K–12) to MATATAG Curriculum Decongestion",
                        paragraphs = listOf(
                            "RA 10533 (Enhanced Basic Education Act of 2013) introduced universal Kindergarten, 6-year elementary, 4-year JHS, 2-year SHS, and Mother Tongue-Based Multilingual Education (MTB-MLE). However, international benchmarks (PISA 2018/2022) revealed overcrowded competencies—prompting DepEd's MATATAG Curriculum (2023) to decongest competencies (~70% reduction), restore dedicated Reading & Mathematics foundation in Key Stage 1, and introduce Good Manners and Right Conduct (GMRC) under RA 11476."
                        ),
                        example = "Decongesting competencies gives teachers mastery time for higher-order inquiry instead of racing superficially through overloaded lists."
                    ),
                    RichLessonSection(
                        type = RichSectionType.SYNTHESIZE,
                        heading = "Curriculum Decision Rules",
                        paragraphs = listOf(
                            "Board mapping: Grassroots/teachers-first = Taba; Four basic questions = Tyler; Evidence BEFORE activities = UbD; Unintended values/norms = Hidden Curriculum; Grade-to-grade deepening = Spiral Progression."
                        ),
                        example = "Saylor, Alexander & Lewis, and Oliva stress continuous curriculum evaluation feeding back into goal revision."
                    )
                ),
                commonlyConfused = listOf(
                    CommonlyConfusedEntry(
                        topicId = "top_pe_curriculum",
                        confusion = "Hidden Curriculum vs. Null Curriculum",
                        whyRightAnswerIsRight = "Hidden curriculum consists of unintended norms, biases, and attitudes learners absorb from school routines; Null curriculum (Eisner) is what schools deliberately or systematically omit from teaching (e.g., local indigenous history).",
                        tryIt = CommonlyConfusedTryIt(
                            stem = "A school teaches European history thoroughly but leaves out local Muslim Mindanao history entirely. Elliot Eisner calls the omitted content part of the:",
                            choices = listOf("Hidden curriculum", "Null curriculum", "Supported curriculum", "Assessed curriculum"),
                            answerIndex = 1,
                            rationales = listOf(
                                "Hidden curriculum refers to implicit norms conveyed by school culture.",
                                "Correct: Null curriculum refers to what students do not have the opportunity to learn because it is omitted.",
                                "Supported refers to physical resources and books.",
                                "Assessed refers to tested items."
                            )
                        )
                    )
                ),
                unitKeyFacts = UnitKeyFactsTable(
                    title = "Curriculum Models & Philippine Reforms",
                    headers = listOf("Theorist / Act", "Core Principle", "Distinguishing Feature"),
                    rows = listOf(
                        listOf("Ralph Tyler", "Objectives-driven", "4 Questions; deductive/linear"),
                        listOf("Hilda Taba", "Grassroots inductive", "Starts with diagnosing learner needs"),
                        listOf("Wiggins & McTighe", "Backward Design (UbD)", "Outcomes -> Assessment -> Instruction"),
                        listOf("RA 10533 / MATATAG", "K-12 -> Decongested", "Spiral progression -> Deep foundational literacy")
                    )
                ),
                mnemonic = "Taba = Teacher Bottom-Up • UbD = Outcomes, Evidence, Plan • Null = Not taught.",
                sources = listOf(
                    LessonSourceClaim("Tyler's four-question curriculum rationale.", "Tyler, R. W. (1949). Basic Principles of Curriculum and Instruction."),
                    LessonSourceClaim("Backward Design three-stage instructional alignment.", "Wiggins, G. & McTighe, J. Understanding by Design.")
                )
            )
        ),

        DeepTopicSupplement(
            topicId = "top_pe_technology",
            estimatedMinutes = 16,
            extraTerms = listOf(
                KeyTerm("TPACK (Mishra & Koehler)", "Synthesizing Content (CK), Pedagogy (PK), and Technology (TK) rather than bolting tech onto poor pedagogy."),
                KeyTerm("ASSURE Model", "Smaldino's 6-step instructional media plan: Analyze learners, State standards, Select/Utilize/Require, Evaluate."),
                KeyTerm("Universal Design for Learning (UDL)", "Designing multiple means of Engagement, Representation, and Action/Expression from the start.")
            ),
            extraBoardTips = listOf(
                "Separate SAMR Enhancement (Substitution/Augmentation = same task, better tool) from Transformation (Modification/Redefinition = redesigned or previously impossible task).",
                "Remember Edgar Dale's Cone of Experience: the percentages often circulated online ('10% read, 90% do') were NEVER authored by Dale and are rejected in scholarly EdTech!"
            ),
            richContent = RichLessonContent(
                topicId = "top_pe_technology",
                part = "PE-B",
                learningOutcome = "Evaluate instructional media decisions using TPACK, SAMR transformation thresholds, Dale's Cone, ASSURE, and copyright/digital citizenship ethics.",
                hook = "If a teacher converts a printed multiple-choice worksheet into a PDF inside Google Classroom without changing the task at all, did learning transform? SAMR proves digital formats alone only hit Substitution.",
                objectives = listOf(
                    "Diagnose TPACK alignment gaps where technology or pedagogy breaks down despite strong content mastery.",
                    "Classify ICT tasks rigorously across SAMR's Enhancement vs. Transformation levels.",
                    "Apply Dale's Cone of Experience, ASSURE, and Creative Commons/Fair Use rules for educational media."
                ),
                sections = listOf(
                    RichLessonSection(
                        type = RichSectionType.DEFINE,
                        heading = "TPACK Architecture & SAMR Transformation Threshold",
                        paragraphs = listOf(
                            "Mishra & Koehler built TPACK atop Shulman's PCK to show that effective EdTech lives at the intersection of Content Knowledge (what), Pedagogical Knowledge (how learners learn), and Technological Knowledge (which affordances amplify inquiry). Using animated slides to drill rote memorization is strong TK + weak PK.",
                            "Ruben Puentedura's SAMR distinguishes Enhancement from Transformation: Substitution replaces paper with digital unchanged; Augmentation adds functional upgrades (auto-grading, spellcheck); Modification significantly redesigns peer feedback or workflow; Redefinition enables tasks previously inconceivable (e.g., classes collaborating live across continents to co-author a bilingual local history archive)."
                        ),
                        example = "Replacing printed quizzes with Google Forms auto-feedback = Augmentation; having students produce an interactive geotagged GIS heritage map reviewed globally = Redefinition."
                    ),
                    RichLessonSection(
                        type = RichSectionType.EXPLAIN,
                        heading = "Edgar Dale's Cone of Experience & ASSURE Design",
                        paragraphs = listOf(
                            "Edgar Dale organized instructional media along a continuum from concrete direct purposeful experiences (bottom) through contrived models, dramatized role-plays, demonstrations, exhibits, audio/visual media, up to abstract visual and verbal symbols (top). Contrary to viral myths, Dale did NOT attach fake recall percentages and did NOT ban abstract reading—expert instruction spirals flexibly between concrete anchors and abstract symbols based on learner readiness (Bruner's Enactive -> Iconic -> Symbolic).",
                            "ASSURE operationalizes media integration: Analyze learners -> State objectives -> Select/modify media -> Utilize media (preview + prepare environment!) -> Require learner participation -> Evaluate & revise."
                        ),
                        example = "Before showing a historical documentary in class, 'Utilize Media' requires previewing the clip first and preparing guiding prompts so viewing stays active rather than passive."
                    ),
                    RichLessonSection(
                        type = RichSectionType.DISCUSS,
                        heading = "Digital Citizenship, Data Privacy & RA 8293 Fair Use",
                        paragraphs = listOf(
                            "Responsible ICT use respects Intellectual Property (RA 8293 Fair Use for non-profit teaching critique vs. Creative Commons licenses like CC-BY-SA/NC) and Data Privacy (RA 10173 protecting learner grades, biometrics, and photos from unauthorized posting)."
                        ),
                        example = "Sharing a screenshot of failing student scores in a public Facebook post violates RA 10173 privacy even if intended to motivate parents."
                    ),
                    RichLessonSection(
                        type = RichSectionType.SYNTHESIZE,
                        heading = "EdTech Discrimination Matrix",
                        paragraphs = listOf(
                            "Check the task redesign: No functional change = Substitution; Functional improvement = Augmentation; Task redesigned = Modification; Previously impossible = Redefinition; Physical scaled replica (globe/heart) = Contrived Experience."
                        ),
                        example = "Virtual labs when real chemicals are hazardous exemplify Contrived Experiences—safe, accessible, high-agency substitutes."
                    )
                ),
                commonlyConfused = listOf(
                    CommonlyConfusedEntry(
                        topicId = "top_pe_technology",
                        confusion = "SAMR Augmentation vs. Modification",
                        whyRightAnswerIsRight = "Augmentation adds functional conveniences (instant check, voice notes, hyperlinks) to essentially the same original assignment, whereas Modification substantially redesigns the task structure around collaboration, multimedia synthesis, or iterative critique.",
                        tryIt = CommonlyConfusedTryIt(
                            stem = "Instead of writing solo essays on climate change, students use a shared cloud document to weave interactive charts, record audio explanations, and critique peers' arguments in real time before final revision. Which SAMR level is this?",
                            choices = listOf("Substitution", "Augmentation", "Modification", "Redefinition"),
                            answerIndex = 2,
                            rationales = listOf(
                                "The task has changed dramatically beyond typing on a screen.",
                                "Features go far beyond simple convenience enhancements on a solo essay.",
                                "Correct: collaborative multimedia integration and live peer critique fundamentally redesign the original essay task.",
                                "A collaborative multimedia doc does not create an altogether impossible global medium like VR field immersion or cross-continent live projects."
                            )
                        )
                    )
                ),
                myths = listOf(
                    MythFactItem(
                        statement = "Edgar Dale proved people remember 10% of what they read and 90% of what they do.",
                        isMyth = true,
                        explanation = "Dale explicitly warned against reading his Cone as a hierarchy of value or memory percentages; those numbers were fabricated decades later."
                    )
                ),
                unitKeyFacts = UnitKeyFactsTable(
                    title = "EdTech Frameworks & Media",
                    headers = listOf("Framework", "Core Elements", "Instructional Rule"),
                    rows = listOf(
                        listOf("TPACK", "Content + Pedagogy + Tech", "Align tool to pedagogical method, not novelty"),
                        listOf("SAMR", "S-A (Enhance) / M-R (Transform)", "Aim for M/R when deepening authentic inquiry"),
                        listOf("Dale's Cone", "Enactive -> Iconic -> Symbolic", "Pair concrete demos with abstract concepts"),
                        listOf("ASSURE", "Analyze -> State -> Select -> Utilize -> Require -> Evaluate", "Always preview media & require active engagement")
                    )
                ),
                mnemonic = "SAMR: S/A = Same task upgraded; M/R = Meaningful redesign / Revolutionary task.",
                sources = listOf(
                    LessonSourceClaim("TPACK framework integrating technology into pedagogical content knowledge.", "Mishra, P. & Koehler, M. J. (2006). Teachers College Record."),
                    LessonSourceClaim("Cone of Experience qualitative continuum from concrete to abstract.", "Dale, E. (1969). Audiovisual Methods in Teaching.")
                )
            )
        ),

        DeepTopicSupplement(
            topicId = "top_pe_methods",
            estimatedMinutes = 18,
            enrichedSummary = "Deductive vs. inductive instruction, 5E/7E inquiry, cooperative learning structures (Jigsaw, Think-Pair-Share), questioning wait-time, and Kounin management.",
            extraTerms = listOf(
                KeyTerm("Inductive Method", "Guiding learners from concrete examples and patterns to discover and articulate the general rule themselves."),
                KeyTerm("Rowe's Wait Time (3–5s)", "Pausing 3–5 seconds after asking a higher-order question boosts answer length, logic, and voluntary participation."),
                KeyTerm("Positive Interdependence", "Johnson & Johnson rule where group success requires every member's distinct contribution—preventing free-riding.")
            ),
            extraBoardTips = listOf(
                "Choose Inductive / Discovery for deeper concept retention when time permits; choose Deductive / Direct Instruction for safety procedures, foundational skills, or tight time.",
                "For questioning traps: never call a student's name BEFORE asking the question (causes others to tune out); state the question -> pause 3-5 seconds -> call on a student."
            ),
            richContent = RichLessonContent(
                topicId = "top_pe_methods",
                part = "PE-B",
                learningOutcome = "Select optimal teaching approaches (inductive, deductive, inquiry, problem-based, cooperative) and questioning techniques tailored to lesson objectives.",
                hook = "Why do group activities frequently collapse into one conscientious student doing all the work while three teammates coast? Because ordinary 'group work' lacks Positive Interdependence and Individual Accountability.",
                objectives = listOf(
                    "Compare Deductive (rule -> examples) and Inductive (examples -> rule) methods across cognitive depth and time efficiency.",
                    "Design Johnson & Johnson cooperative structures (Jigsaw, STAD, Think-Pair-Share) that prevent social loafing.",
                    "Apply effective questioning sequences (Wait-Time I & II, probing, redirecting) and Rosenshine's direct instruction."
                ),
                sections = listOf(
                    RichLessonSection(
                        type = RichSectionType.DEFINE,
                        heading = "Approaches, Methods, Strategies & Techniques Hierarchy",
                        paragraphs = listOf(
                            "Educational design flows from philosophy down to classroom moves: Approach (overarching belief, e.g., Constructivist or Learner-Centered) -> Method (systematic procedural sequence, e.g., Inductive, Problem-Based, 5E Inquiry) -> Strategy (long-arc orchestration choosing groupings and pacing) -> Technique (specific micro-act like Think-Pair-Share, Wait-Time, or Exit Ticket).",
                            "Deductive teaching states rules/formulas upfront and practices applications—fast and clean for explicit skills or lab safety. Inductive teaching presents multiple concrete cases so learners infer the unifying principle—slower initially, yet powerfully builds transfer and conceptual ownership."
                        ),
                        example = "Giving five triangles' angle sums and letting learners discover they always equal 180° = Inductive; stating the Triangle Sum Theorem first and solving x = Deductive."
                    ),
                    RichLessonSection(
                        type = RichSectionType.EXPLAIN,
                        heading = "5E Inquiry, Cooperative Learning & Probing Questions",
                        paragraphs = listOf(
                            "Bybee's 5E Instructional Model structures inquiry logically: Engage (hook/prior ideas) -> Explore (hands-on data before definitions!) -> Explain (learners articulate patterns, teacher refines terms) -> Elaborate (apply to novel problem) -> Evaluate (formative/summative mastery). Notice Explore MUST precede formal definitions.",
                            "Cooperative learning works only with two non-negotiable pillars: Positive Interdependence (one can't succeed unless all do—e.g., Jigsaw expert pieces) and Individual Accountability (each student is still quizzed or presents individually). During whole-class questioning, Mary Budd Rowe showed extending Wait-Time to 3–5 seconds dramatically increases speculative, evidence-backed responses."
                        ),
                        example = "In Jigsaw, Student A masters Climate Type I, B masters Type II, C masters Type III, D masters Type IV; each must teach their home group before an individual quiz."
                    ),
                    RichLessonSection(
                        type = RichSectionType.DISCUSS,
                        heading = "Matching Methods to Lesson Intent (No One-Size-Fits-All)",
                        paragraphs = listOf(
                            "Beginner learners tackling complex unfamiliar procedures need worked examples and guided practice (Rosenshine / Cognitive Load Theory) before open discovery; otherwise working memory overloads. Conversely, once foundational schemas exist, Problem-Based Learning (PBL) and Socratic seminars build evaluative judgment."
                        ),
                        example = "Teaching lab microscope safety via unstructured discovery risks broken lenses and frustration; Explicit Modeling + Guided Practice fits safety best."
                    ),
                    RichLessonSection(
                        type = RichSectionType.SYNTHESIZE,
                        heading = "Instructional Selection Heuristic",
                        paragraphs = listOf(
                            "Read the objective verb: 'Formulate a rule from observations' = Inductive / 5E; 'Execute multi-step equation accurately' = Direct/Explicit Modeling (I Do, We Do, You Do); 'Resolve authentic community dilemma' = Problem-Based Learning; 'Prevent free-riding in teams' = Jigsaw + Individual Accountability."
                        ),
                        example = "Never name the respondent before finishing the question—keep the entire class cognitively engaged during the 3–5 second pause."
                    )
                ),
                commonlyConfused = listOf(
                    CommonlyConfusedEntry(
                        topicId = "top_pe_methods",
                        confusion = "Inductive Method vs. Deductive Method",
                        whyRightAnswerIsRight = "Inductive moves from Specific Cases -> General Principle (learner-discovered); Deductive moves from General Rule -> Specific Examples (teacher-stated then practiced).",
                        tryIt = CommonlyConfusedTryIt(
                            stem = "A Social Studies teacher asks groups to compare tariffs, wages, and factory jobs across three historical case studies before asking students to formulate an economic principle of protectionism. Which method is this?",
                            choices = listOf("Deductive method", "Inductive method", "Expository lecture", "Drill-and-practice"),
                            answerIndex = 1,
                            rationales = listOf(
                                "Deductive starts by stating the protectionism principle upfront.",
                                "Correct: learners examine specific cases first to infer the general principle.",
                                "Students actively infer rather than passively listening to an exposition.",
                                "No repetitive skill drill is occurring."
                            )
                        )
                    )
                ),
                unitKeyFacts = UnitKeyFactsTable(
                    title = "High-Yield Teaching Strategies",
                    headers = listOf("Method / Model", "Flow / Rule", "Best Classroom Fit"),
                    rows = listOf(
                        listOf("5E Model", "Engage-Explore-Explain-Elaborate-Evaluate", "Science & Social inquiry before formal jargon"),
                        listOf("Jigsaw", "Expert groups -> Teach home group", "Large multi-part readings + accountability"),
                        listOf("Explicit / Direct", "I Do -> We Do -> You Do", "Foundational literacy, math, safety skills"),
                        listOf("Wait Time", "Pause 3–5s post-question", "HOTS answers & broader equity")
                    )
                ),
                mnemonic = "INductive = INto the rule (specific -> general); DEductive = DEscend from the rule (general -> specific).",
                sources = listOf(
                    LessonSourceClaim("Positive interdependence and individual accountability in cooperative learning.", "Johnson, D. W. & Johnson, R. T. Learning Together and Alone."),
                    LessonSourceClaim("Effects of 3–5 second wait-time on cognitive complexity.", "Rowe, M. B. (1986). Journal of Teacher Education.")
                )
            )
        ),

        DeepTopicSupplement(
            topicId = "top_pe_learning",
            estimatedMinutes = 20,
            extraTerms = listOf(
                KeyTerm("Equilibration (Piaget)", "Cognitive balance restored via Assimilation (fitting new info into existing schema) or Accommodation (modifying schema)."),
                KeyTerm("More Knowledgeable Other (MKO)", "Peer, teacher, or tool providing targeted scaffolding inside Vygotsky's Zone of Proximal Development."),
                KeyTerm("Bronfenbrenner Chronosystem", "Historical/life-course timing shifts (e.g., pandemic schooling, family divorce) reshaping ecological development.")
            ),
            extraBoardTips = listOf(
                "Piaget vs. Vygotsky core contrast: Piaget claims individual maturation drives learning & language reflects thought; Vygotsky claims social interaction & private speech drive cognitive development!"
            ),
            richContent = RichLessonContent(
                topicId = "top_pe_learning",
                part = "PE-C",
                learningOutcome = "Diagnose developmental readiness, cognitive conflict, psychosocial crises, and ecological contexts across Piaget, Vygotsky, Erikson, Freud, and Bronfenbrenner.",
                hook = "Why do Grade 2 pupils insist a tall thin glass holds 'more water' than a wide short glass even after watching you pour the exact same beaker back and forth? Not lack of attention—preoperational centration blocks conservation.",
                objectives = listOf(
                    "Pinpoint Piagetian cognitive limits (egocentrism, centration, conservation, hypothetico-deductive reasoning) by stage.",
                    "Apply Vygotsky's ZPD, Private Speech, and gradual release of scaffolding.",
                    "Connect Erikson's psychosocial crises and Bronfenbrenner's nested ecological systems to classroom interventions."
                ),
                sections = listOf(
                    RichLessonSection(
                        type = RichSectionType.DEFINE,
                        heading = "Piaget's Adaptation Engine & Four Developmental Stages",
                        paragraphs = listOf(
                            "Jean Piaget explained intelligence as biological adaptation through schemas: Assimilation interprets new experience using an existing schema (calling a zebra a 'horse'), while Accommodation restructures the schema when mismatch causes disequilibrium (creating 'zebra').",
                            "Stages progress qualitatively: Sensorimotor (0–2: object permanence, deferred imitation); Preoperational (2–7: symbolic play, egocentrism, animism, centration, irreversibility); Concrete Operational (7–11: conservation of mass/volume, reversibility, seriation, class inclusion—anchored in tangible objects); Formal Operational (11+: abstract propositions, combinatorics, hypothetico-deductive 'what if' reasoning)."
                        ),
                        example = "Asking 8-year-olds to analyze abstract sarcasm or purely hypothetical political treaties fails because Concrete Operational reasoning needs tangible examples before pure abstraction."
                    ),
                    RichLessonSection(
                        type = RichSectionType.EXPLAIN,
                        heading = "Vygotsky's Sociocultural Mechanism vs. Erikson's Identity Tasks",
                        paragraphs = listOf(
                            "Lev Vygotsky argued higher mental functions appear twice: first socially between people (interpsychological), then internalized inside the child (intrapsychological). Notice how Piaget dismissed toddlers talking aloud to themselves as 'egocentric speech,' whereas Vygotsky proved Private Speech is self-regulation scaffolding that later turns silent as Inner Speech.",
                            "Erik Erikson traced 8 lifelong psychosocial tensions: Trust vs. Mistrust (infancy), Autonomy vs. Shame (toddler), Initiative vs. Guilt (preschool), Industry vs. Inferiority (elementary—vital for academic competence!), Identity vs. Role Confusion (adolescence—exploring values/vocation), and Intimacy/Generativity/Integrity in adulthood."
                        ),
                        example = "Comparing elementary vs. high school traps: Elementary failure breeds 'Inferiority' (Industry vs. Inferiority); high school identity drift breeds 'Role Confusion'."
                    ),
                    RichLessonSection(
                        type = RichSectionType.DISCUSS,
                        heading = "Bronfenbrenner's Bioecological Systems",
                        paragraphs = listOf(
                            "Urie Bronfenbrenner placed learners inside five nested spheres: Microsystem (direct face-to-face family, classroom, peers), Mesosystem (links BETWEEN microsystems—such as parent-teacher conferences), Exosystem (settings affecting the child indirectly, like a parent's overtime shift or school board budget), Macrosystem (cultural values, laws, socioeconomic ideology), and Chronosystem (socio-historical shifts like COVID-19 remote learning)."
                        ),
                        example = "A parent losing a factory job (Exosystem) increases home stress (Microsystem) and lowers homework support unless teacher-parent coordination (Mesosystem) buffers it."
                    ),
                    RichLessonSection(
                        type = RichSectionType.SYNTHESIZE,
                        heading = "Developmental Diagnostic Decision Guide",
                        paragraphs = listOf(
                            "Match board scenarios cleanly: Water beaker / clay ball volume = Concrete Operational Conservation; Private speech helping puzzle focus = Vygotsky; Parent-teacher relationship = Mesosystem; Parent workplace schedule = Exosystem; Grade 4 mastery pride = Industry vs. Inferiority."
                        ),
                        example = "Remember Chomsky's LAD (Language Acquisition Device) explains rapid universal grammar acquisition, whereas Skinner relied strictly on operant reinforcement."
                    )
                ),
                commonlyConfused = listOf(
                    CommonlyConfusedEntry(
                        topicId = "top_pe_learning",
                        confusion = "Bronfenbrenner Mesosystem vs. Exosystem",
                        whyRightAnswerIsRight = "Mesosystem is the direct connection BETWEEN two immediate settings the learner actively participates in (e.g., parents talking to teacher); Exosystem is an external setting the learner does NOT enter directly that still impacts them (e.g., parent's workplace policy or DepEd division memo).",
                        tryIt = CommonlyConfusedTryIt(
                            stem = "A Grade 5 boy struggles in class because his mother's hospital moved her to permanent night shifts, leaving nobody home for evening study. Under Bronfenbrenner, the hospital schedule policy belongs to the:",
                            choices = listOf("Microsystem", "Mesosystem", "Exosystem", "Macrosystem"),
                            answerIndex = 2,
                            rationales = listOf(
                                "The boy does not directly participate inside the hospital workplace.",
                                "Mesosystem connects two settings the boy inhabits (e.g., home + school).",
                                "Correct: the mother's workplace does not include the child directly yet shapes his home microsystem.",
                                "Macrosystem refers to broad cultural beliefs and national laws."
                            )
                        )
                    )
                ),
                unitKeyFacts = UnitKeyFactsTable(
                    title = "Child & Adolescent Theorists Matrix",
                    headers = listOf("Theorist", "School-Age Stage / System", "Classroom Implication"),
                    rows = listOf(
                        listOf("Piaget", "Pre-op -> Concrete -> Formal", "Wait for reversibility before abstract algebra"),
                        listOf("Vygotsky", "ZPD + Scaffolding + Private Speech", "Fade hints gradually as mastery grows"),
                        listOf("Erikson", "Industry vs. Inferiority (6–12)", "Give achievable mastery wins & fair feedback"),
                        listOf("Bronfenbrenner", "Micro -> Meso -> Exo -> Macro -> Chrono", "Build strong parent-teacher Mesosystem ties")
                    )
                ),
                mnemonic = "Piaget = Biology & Stages; Vygotsky = Culture & ZPD; Mesosystem = Meeting of two Micros.",
                sources = listOf(
                    LessonSourceClaim("Zone of Proximal Development and inner speech internalization.", "Vygotsky, L. S. (1978). Mind in Society."),
                    LessonSourceClaim("Bioecological systems model of human development.", "Bronfenbrenner, U. The Ecology of Human Development.")
                )
            )
        ),

        DeepTopicSupplement(
            topicId = "top_pe_facilitating",
            estimatedMinutes = 18,
            extraTerms = listOf(
                KeyTerm("Reinforcement vs. Punishment", "Positive/Negative refers to ADDING or REMOVING a stimulus; Reinforcement ALWAYS increases behavior, Punishment decreases it."),
                KeyTerm("Cognitive Load (Sweller)", "Working memory capacity is narrow; strip extraneous clutter and pace intrinsic load via worked examples."),
                KeyTerm("Self-Determination Theory", "Deci & Ryan: intrinsic motivation thrives when Autonomy, Competence, and Relatedness are met.")
            ),
            extraBoardTips = listOf(
                "Operant Conditioning 2x2 Trap: Negative Reinforcement is NOT punishment! Removing an aversive chore or exempting quizzes when homework reaches 95% INCREASES study behavior = Negative Reinforcement."
            ),
            richContent = RichLessonContent(
                topicId = "top_pe_facilitating",
                part = "PE-C",
                learningOutcome = "Apply behaviorist, cognitive-information-processing, constructivist, and motivation theories alongside Kounin's management mechanics to maximize learner engagement.",
                hook = "If a teacher exempts students with 95%+ attendance from taking the final short quiz, is that 'negative punishment' or 'negative reinforcement'? Mastering the exact direction of behavior prevents the #1 Prof Ed trap.",
                objectives = listOf(
                    "Classify operant contingencies (Positive/Negative Reinforcement vs. Punishment) and reinforcement schedules cleanly.",
                    "Design instruction around Working Memory limits, Dual Coding, Schema Theory, and Gagne's 9 Events.",
                    "Diagnose classroom discipline patterns using Jacob Kounin's preventive techniques."
                ),
                sections = listOf(
                    RichLessonSection(
                        type = RichSectionType.DEFINE,
                        heading = "Operant Conditioning Matrix & Reinforcement Schedules",
                        paragraphs = listOf(
                            "In B.F. Skinner's operant framework, NEVER interpret 'Positive' as 'good' or 'Negative' as 'bad'. Treat them like algebraic signs: Positive = ADD a stimulus; Negative = SUBTRACT/REMOVE a stimulus. Then check behavior effect: Reinforcement = behavior INCREASES; Punishment = behavior DECREASES.",
                            "Schedule durability matters just as much: Continuous reinforcement teaches new habits fastest, whereas Variable Ratio (unpredictable number of responses, like randomized cold-calling or authentic praise) produces the highest response rate and greatest resistance to extinction."
                        ),
                        example = "Giving extra chores (add aversive) to stop tardiness = Positive Punishment. Removing phone privileges (take away pleasant) = Negative Punishment. Dropping lowest quiz after 5 days of on-time work (remove unpleasant) to boost punctuality = Negative Reinforcement."
                    ),
                    RichLessonSection(
                        type = RichSectionType.EXPLAIN,
                        heading = "Information Processing, Gagne's 9 Events & Transfer",
                        paragraphs = listOf(
                            "Cognitive Information Processing moves input from fleeting Sensory Register (attention filter!) -> limited Working Memory (~4–7 chunks) -> organized Long-Term Memory (Episodic events, Semantic networks, Procedural skills). Because Working Memory bottlenecks easily, Allan Paivio's Dual Coding recommends pairing concise visuals with narration rather than dense text + simultaneous reading.",
                            "Gagne's Nine Events map directly onto this memory pipeline: Gain Attention -> Inform Objectives -> Stimulate Recall of Prior Knowledge -> Present Content -> Provide Learning Guidance -> Elicit Performance -> Provide Feedback -> Assess -> Enhance Retention & Transfer."
                        ),
                        example = "Teaching vocabulary with an illustration and short spoken example engages Dual Coding, reducing cognitive load compared to 10-line dictionary paragraphs."
                    ),
                    RichLessonSection(
                        type = RichSectionType.DISCUSS,
                        heading = "Preventive Classroom Management (Kounin) & Intrinsic Motivation",
                        paragraphs = listOf(
                            "Jacob Kounin proved effective teachers prevent disruption not by harsh punishments, but by instructional pacing: Withitness (eyes in the back of the head—spotting off-task behavior early and targeting the right instigator), Overlapping (handling two tasks simultaneously without halting instruction), Momentum (brisk flow avoiding 'overdwelling'), and Smoothness (clean transitions avoiding 'flip-flopping' or 'thrusts').",
                            "Meanwhile, Deci & Ryan warn that over-relying on extrinsic stickers for already-enjoyed activities can trigger the Overjustification Effect, undermining intrinsic motivation unless feedback affirms genuine Competence and Autonomy."
                        ),
                        example = "Notice Kounin's 'Ripple Effect': correcting one student calmly and fairly visibly improves nearby peers' focus; humiliating a student creates resentment ripples."
                    ),
                    RichLessonSection(
                        type = RichSectionType.SYNTHESIZE,
                        heading = "Learning Theory Quick Diagnostic Key",
                        paragraphs = listOf(
                            "Check the mechanism: Stimulus-response pairing/involuntary reflex = Pavlov Classical; Consequence strengthens behavior = Skinner Operant; Observational modeling = Bandura; Insight 'Aha!' holistic pattern = Gestalt/Kohler; Meaning built actively on prior schema = Bruner/Piaget Constructivism."
                        ),
                        example = "Bandura's Bobo doll proved learning can occur observationally without immediate physical performance or external reward (latent/vicarious reinforcement)."
                    )
                ),
                commonlyConfused = listOf(
                    CommonlyConfusedEntry(
                        topicId = "top_pe_facilitating",
                        confusion = "Negative Reinforcement vs. Punishment",
                        whyRightAnswerIsRight = "Negative Reinforcement REMOVES an unpleasant obligation or stressor in order to STRENGTHEN desirable behavior; Punishment (Positive or Negative) always aims to WEAKEN or suppress unwanted behavior.",
                        tryIt = CommonlyConfusedTryIt(
                            stem = "Whenever students complete all practice modules cleanly by Thursday, the teacher cancels Friday's tedious review worksheet, and on-time completion climbs steadily. This is:",
                            choices = listOf(
                                "Positive Punishment",
                                "Negative Punishment",
                                "Positive Reinforcement",
                                "Negative Reinforcement"
                            ),
                            answerIndex = 3,
                            rationales = listOf(
                                "Nothing is added and completion behavior increased.",
                                "Homework completion increased, not decreased.",
                                "A tedious worksheet was subtracted, not added.",
                                "Correct: removing an aversive task (-) successfully increased desired submission behavior (Reinforcement)."
                            )
                        )
                    )
                ),
                unitKeyFacts = UnitKeyFactsTable(
                    title = "Behaviorism, Cognition & Kounin Matrix",
                    headers = listOf("Concept", "Sign / Focus", "Classroom Example"),
                    rows = listOf(
                        listOf("Negative Reinforcement", "(-) Stimulus, (+) Behavior", "Exempting tedious drill for 90% mastery"),
                        listOf("Negative Punishment", "(-) Stimulus, (-) Behavior", "Removing recess minutes for pushing"),
                        listOf("Withitness", "Awareness & timing", "Catching the real instigator immediately"),
                        listOf("Overlapping", "Multitasking calmly", "Handing hall pass while sustaining lesson flow")
                    )
                ),
                mnemonic = "+/- = Add/Remove Stimulus • R = Behavior Rises • P = Behavior Plummets.",
                sources = listOf(
                    LessonSourceClaim("Preventive classroom momentum, withitness, and overlapping.", "Kounin, J. S. (1970). Discipline and Group Management in Classrooms."),
                    LessonSourceClaim("Nine Events of Instruction grounded in cognitive processing.", "Gagne, R. M. The Conditions of Learning.")
                )
            )
        ),

        DeepTopicSupplement(
            topicId = "top_pe_inclusive_ed",
            estimatedMinutes = 18,
            enrichedSummary = "RA 11650 (Inclusive Education), DepEd Child Find, Individualized Education Program (IEP), UDL, SLD/ASD/ADHD accommodations, and IDEA principles.",
            extraTerms = listOf(
                KeyTerm("RA 11650 (2022)", "Institutes inclusive learning policies, Child Find, ILRCs, and individualized plans for all Learners with Disabilities."),
                KeyTerm("Least Restrictive Environment (LRE)", "Educating learners with disabilities alongside peers in regular classrooms to the maximum appropriate extent."),
                KeyTerm("Accommodation vs. Modification", "Accommodation alters HOW a student accesses or shows learning without lowering standards; Modification alters WHAT curriculum expectations apply.")
            ),
            extraBoardTips = listOf(
                "Separate RA 7277 (Magna Carta for Disabled Persons), RA 9442 (amended anti-ridicule & 20% discounts), and RA 11650 (2022 Inclusive Education Act creating ILRCs nationwide)."
            ),
            richContent = RichLessonContent(
                topicId = "top_pe_inclusive_ed",
                part = "PE-C",
                learningOutcome = "Apply RA 11650, Least Restrictive Environment, UDL, and diagnostic accommodations (not watered-down expectations) to support diverse and exceptional learners.",
                hook = "Does giving a student with dyslexia extra reading time and audio-recorded text count as unfair advantage—or lowering passing standards? Neither: separating Accommodation from Modification protects both equity and rigor.",
                objectives = listOf(
                    "Interpret Philippine disability and inclusive education statutes (RA 7277, RA 9442, RA 11650).",
                    "Differentiate Accommodations from Modifications and Integration from true Inclusion.",
                    "Design targeted UDL and IEP strategies for Dyslexia, Dyscalculia, ADHD, ASD, and Gifted/Talented learners."
                ),
                sections = listOf(
                    RichLessonSection(
                        type = RichSectionType.DEFINE,
                        heading = "Mainstreaming vs. Integration vs. Full Inclusion (RA 11650)",
                        paragraphs = listOf(
                            "Exclusion keeps marginalized children out; Segregation isolates them in separate SPED schools regardless of capacity; Integration places them inside a regular classroom expecting the child to adapt unassisted; True Inclusion redesigns classroom pedagogy, architecture, and support systems (UDL + IEP) so every learner belongs and thrives.",
                            "In the Philippines, Republic Act No. 11650 (Instituting a Policy of Inclusion and Services for Learners with Disabilities in Support of Inclusive Education, 2022) mandates free Child Find screening, Inclusive Learning Resource Centers (ILRCs) in every city/municipality, and multi-disciplinary Individualized Education Plans (IEPs)."
                        ),
                        example = "Accepting a blind student into Grade 6 yet refusing Braille handouts or screen readers is Integration, NOT Inclusion."
                    ),
                    RichLessonSection(
                        type = RichSectionType.EXPLAIN,
                        heading = "Accommodation vs. Modification & Specific Exceptionalities",
                        paragraphs = listOf(
                            "Accommodations change delivery, format, setting, or timing while keeping the exact grade-level learning standard intact (e.g., large-print font, quiet testing carrel, speech-to-text, extended time). Modifications change the actual cognitive target or mastery expectation (e.g., testing 5 core words instead of 20 literary analysis items under an IEP).",
                            "Specific conditions demand precision: Specific Learning Disabilities (Dyslexia = phonological decoding; Dyscalculia = number sense; Dysgraphia = motor/written expression) involve average-to-high intelligence paired with localized processing gaps—never intellectual disability! Autism Spectrum Disorder (ASD) benefits from predictable visual schedules and clear sensory supports; ADHD improves with chunked directions, movement breaks, and visual timers."
                        ),
                        example = "For gifted/talented learners, use Enrichment (depth & open-ended complexity) or Acceleration—NEVER assign extra busywork of problems they already mastered."
                    ),
                    RichLessonSection(
                        type = RichSectionType.DISCUSS,
                        heading = "People-First Language & Universal Design for Learning",
                        paragraphs = listOf(
                            "UDL builds flexibility in upfront across three brain networks: Engagement (the 'why'—student choice & relevance), Representation (the 'what'—visuals + audio + tactile models), and Action/Expression (the 'how'—oral, drawn, typed, or built responses). Meanwhile, People-First Language ('learner with autism', 'child with visual impairment') affirms humanity ahead of diagnosis."
                        ),
                        example = "Providing captioned videos and visual graphic organizers helps learners with hearing loss, ELLs, and distracted peers simultaneously—proving UDL lifts all learners."
                    ),
                    RichLessonSection(
                        type = RichSectionType.SYNTHESIZE,
                        heading = "Inclusive Education Legal & Pedagogical Decision Key",
                        paragraphs = listOf(
                            "Verify two questions: (1) Does this preserve the grade-level standard? Yes = Accommodation; No = Modification. (2) Which law applies? 2022 ILRCs/Child Find = RA 11650; Anti-public ridicule = RA 9442; Accessibility curb cuts/ramps = BP 344."
                        ),
                        example = "RA 11510 also institutionalized the Alternative Learning System (ALS) for out-of-school youth and adults."
                    )
                ),
                commonlyConfused = listOf(
                    CommonlyConfusedEntry(
                        topicId = "top_pe_inclusive_ed",
                        confusion = "Accommodation vs. Modification",
                        whyRightAnswerIsRight = "An Accommodation removes a format or timing barrier while assessing the EXACT same learning standard; a Modification lowers or changes the actual curriculum expectation or mastery standard.",
                        tryIt = CommonlyConfusedTryIt(
                            stem = "A Grade 7 learner with dysgraphia masters Social Studies concepts orally and is permitted to submit an audio-recorded analysis graded on the exact same historical-evidence rubric as her peers. This is:",
                            choices = listOf(
                                "Curriculum modification",
                                "Instructional accommodation",
                                "Segregated pull-out track",
                                "Grade-level exemption"
                            ),
                            answerIndex = 1,
                            rationales = listOf(
                                "The historical-evidence standard and rubric were NOT reduced or altered.",
                                "Correct: changing expression mode from handwriting to audio removes the motor barrier while maintaining identical standards.",
                                "She remains integrated under the regular classroom rubric.",
                                "She completed the full performance requirement."
                            )
                        )
                    )
                ),
                unitKeyFacts = UnitKeyFactsTable(
                    title = "Inclusive Education Laws & Support Matrix",
                    headers = listOf("Statute / Concept", "Key Provision", "Practical Example"),
                    rows = listOf(
                        listOf("RA 11650 (2022)", "Inclusive Education Act", "Child Find + ILRCs + IEP teams"),
                        listOf("BP 344", "Accessibility Law", "Ramps, tactile paving, accessible restrooms"),
                        listOf("RA 9442", "Amended Magna Carta PWD", "Prohibits public ridicule; 20% discount"),
                        listOf("UDL", "Three proactive networks", "Captioned clips + flexible response choices")
                    )
                ),
                mnemonic = "Accommodation = Access changes (same bar); Modification = Mastery bar changes.",
                sources = listOf(
                    LessonSourceClaim("Establishment of ILRCs and inclusive education mandates for learners with disabilities.", "Republic Act No. 11650 (2022)."),
                    LessonSourceClaim("Universal Design for Learning (UDL) guidelines.", "CAST (2018). Universal Design for Learning Guidelines version 2.2.")
                )
            )
        ),

        DeepTopicSupplement(
            topicId = "top_pe_new_literacies",
            estimatedMinutes = 16,
            enrichedSummary = "21st-century literacies: Media & Information Literacy (lateral reading), Financial, Ecological, Multicultural, Digital, and Arts/Creative literacy across subjects.",
            extraTerms = listOf(
                KeyTerm("Lateral Reading", "Wineburg's fact-checking habit of opening new tabs to verify a source's credibility rather than trusting its own 'About' page."),
                KeyTerm("Transliteracy", "Ability to read, write, evaluate, and communicate fluidly across print, visual, audio, interactive, and social platforms."),
                KeyTerm("Eco-Literacy (Fritjof Capra)", "Understanding interdependence, cyclical waste-free design, and systems thinking to sustain ecosystems.")
            ),
            extraBoardTips = listOf(
                "Separate UNESCO's Media & Information Literacy (MIL) pillars cleanly: Access -> Evaluate critically -> Create & Share ethically (never skip source verification)."
            ),
            richContent = RichLessonContent(
                topicId = "top_pe_new_literacies",
                part = "PE-C",
                learningOutcome = "Embed media verification, ecological systems thinking, financial prudence, and multicultural empathy across all subject curricula.",
                hook = "Why do even university honors students fail to spot disguised corporate or partisan websites when evaluating online sources? Because they read 'vertically' down a polished page instead of 'laterally' across independent evidence.",
                objectives = listOf(
                    "Contrast traditional print decoding with dynamic 21st-century multimodal and critical literacies.",
                    "Apply Stanford History Education Group's 'Lateral Reading' protocol to combat misinformation and deepfakes.",
                    "Integrate Financial, Ecological, Multicultural, and Social-Emotional literacies into ordinary lesson tasks."
                ),
                sections = listOf(
                    RichLessonSection(
                        type = RichSectionType.DEFINE,
                        heading = "Evolution of Literacy: Functional -> Critical -> Multimodal",
                        paragraphs = listOf(
                            "21st-century schooling expands literacy beyond phonetic reading and arithmetic into seven interlocking domains: (1) Globalization & Multicultural Literacy (perspective-taking without stereotyping), (2) Social Literacy (empathy, conflict mediation, civic dialogue), (3) Media & Information Literacy (MIL), (4) Financial Literacy (needs vs. wants, compound debt, inflation), (5) Cyber/Digital Literacy (privacy, algorithmic bias, deepfake detection), (6) Eco-Literacy, and (7) Arts & Creative Literacy.",
                            "Crucially, 'Across the Curriculum' means these literacies are NOT isolated standalone subjects—a math teacher embeds financial compound-interest evaluation, while a history teacher embeds MIL source verification."
                        ),
                        example = "Comparing grocery inflation vs. nominal wage growth in Grade 8 Math integrates quantitative competence with genuine Financial Literacy."
                    ),
                    RichLessonSection(
                        type = RichSectionType.EXPLAIN,
                        heading = "How Critical Media Verification Actually Works",
                        paragraphs = listOf(
                            "Sam Wineburg's research showed novices stay trapped inside a dubious webpage inspecting logos and '.org' domains (vertical reading), whereas professional fact-checkers immediately leave the site, open search tabs, check funding, ownership, and independent corroboration (Lateral Reading).",
                            "Students must also recognize Algorithmic Filter Bubbles and Confirmation Bias: engagement-driven feeds amplify outrage rather than truth, demanding intentional source triangulation and lateral pausing before sharing."
                        ),
                        example = "Seeing a dramatic viral historical quote? Step 1: Open a separate tab to search the exact quote alongside primary archives before sharing or quoting it in class."
                    ),
                    RichLessonSection(
                        type = RichSectionType.DISCUSS,
                        heading = "Eco-Literacy & Multicultural Humility Without Tokenism",
                        paragraphs = listOf(
                            "Multicultural literacy (James Banks) goes beyond superficial 'food, fiesta, costume' heroes-and-holidays add-ons toward Transformative & Social Action approaches where learners examine diverse viewpoints and structural fairness.",
                            "Similarly, David Orr and Fritjof Capra argue true Eco-Literacy shifts from isolated recycling projects toward understanding watershed interdependence, carrying capacity, and regenerative stewardship."
                        ),
                        example = "Asking learners to investigate how upstream plastic pollution affects downstream fisherfolk incomes unites Geography, Economics, and Eco-Literacy."
                    ),
                    RichLessonSection(
                        type = RichSectionType.SYNTHESIZE,
                        heading = "Curriculum Integration Blueprint",
                        paragraphs = listOf(
                            "Test every new-literacy item on authenticity: Does the task teach critical source verification (MIL)? Real budget trade-offs (Financial)? Interdependent stewardship (Eco)? Deep perspective-taking beyond stereotypes (Multicultural)?"
                        ),
                        example = "Lateral Reading Rule: Who is behind the info? What is the evidence? What do other credible sources say?"
                    )
                ),
                commonlyConfused = listOf(
                    CommonlyConfusedEntry(
                        topicId = "top_pe_new_literacies",
                        confusion = "Vertical Reading vs. Lateral Reading",
                        whyRightAnswerIsRight = "Vertical reading evaluates a webpage solely by its own visual polish, domain suffix (.org), and About page; Lateral reading leaves the page immediately to verify who funds or corroborates it across independent sources.",
                        tryIt = CommonlyConfusedTryIt(
                            stem = "To check a medical nutrition blog's trustworthiness, a student ignores its flashy citations, opens three new browser tabs, and researches the sponsoring foundation and peer-reviewed consensus. This strategy is:",
                            choices = listOf("Vertical scanning", "Lateral reading", "Passive skimming", "Confirmation bias"),
                            answerIndex = 1,
                            rationales = listOf(
                                "Vertical reading stays inside the same site judging layout or self-claims.",
                                "Correct: cross-checking authority externally across independent tabs is Lateral Reading.",
                                "The student is actively investigating, not skimming.",
                                "Seeking independent peer-reviewed consensus counters confirmation bias."
                            )
                        )
                    )
                ),
                unitKeyFacts = UnitKeyFactsTable(
                    title = "Seven New Literacies Integration Matrix",
                    headers = listOf("Literacy Domain", "Core Skill", "Curriculum Integration"),
                    rows = listOf(
                        listOf("Media & Cyber (MIL)", "Lateral reading; privacy", "Audit claims & funding before citing"),
                        listOf("Financial", "Budgeting, interest, risk", "Compare loan APRs vs. compounding"),
                        listOf("Ecological", "Systems interdependence", "Trace local watershed & waste cycles"),
                        listOf("Multicultural", "Banks' Transformative level", "Analyze history from marginalized voices")
                    )
                ),
                mnemonic = "Don't trust a page's polish—Go LATERAL (Who owns it? What's the proof? Who corroborates?).",
                sources = listOf(
                    LessonSourceClaim("Civic online reasoning and lateral reading research.", "Wineburg, S. & McGrew, S. (2017). Lateral Reading: Reading Less and Learning More."),
                    LessonSourceClaim("Four levels of multicultural curriculum integration.", "Banks, J. A. An Introduction to Multicultural Education.")
                )
            )
        ),

        DeepTopicSupplement(
            topicId = "top_pe_assessment",
            estimatedMinutes = 20,
            enrichedSummary = "Formative/summative/diagnostic assessment, TOS content validity, difficulty & discrimination indices, DepEd DO 8 s. 2015 grading weights, and authentic rubrics.",
            extraTerms = listOf(
                KeyTerm("Difficulty Index (p)", "Proportion of learners answering an item correctly (Upper+Lower)/Total; optimal range 0.20–0.80 (~0.50 ideal)."),
                KeyTerm("Discrimination Index (D)", "(RU - RL) / (N/2); D >= +0.30 shows high-scoring students clearly outperformed low scorers; negative D signals flawed/ambiguous key."),
                KeyTerm("DO 8, s. 2015 Weights", "DepEd grading pillars: Written Works (WW), Performance Tasks (PT — heaviest weight!), and Quarterly Assessment (QA).")
            ),
            extraBoardTips = listOf(
                "Memorize DO 8, s. 2015 Performance Task shares: 50% for Languages/AP/EsP; 40% for Science/Math; 60% for MAPEH/EPP-TLE!"
            ),
            richContent = RichLessonContent(
                topicId = "top_pe_assessment",
                part = "PE-D",
                learningOutcome = "Compute and interpret item difficulty/discrimination indices, Table of Specifications alignment, DepEd grading weights, and rubric validity cleanly.",
                hook = "If 85% of the lowest-scoring students answered Item #14 correctly while only 40% of top-scoring students got it right, why MUST the teacher inspect the test key before recording grades?",
                objectives = listOf(
                    "Contrast Assessment FOR (formative), OF (summative), and AS (metacognitive self-monitoring) learning.",
                    "Calculate and interpret Item Difficulty (p) and Discrimination Index (D) to retain, revise, or discard test items.",
                    "Apply Validity vs. Reliability rules, TOS allocation, and DepEd DO 8, s. 2015 grading weights."
                ),
                sections = listOf(
                    RichLessonSection(
                        type = RichSectionType.DEFINE,
                        heading = "Validity, Reliability & The Three Assessment Purposes",
                        paragraphs = listOf(
                            "Assessment reliability means score consistency across time or raters (a bathroom scale consistently reading +3 kg wrong is reliable yet INVALID!). Validity means an instrument actually measures its intended learning construct. Critically: high reliability is necessary for validity, but NEVER guarantees validity. A Table of Specifications (TOS) is the premier tool protecting Content Validity by allocating test items proportionally to instructional hours and cognitive Bloom levels.",
                            "Earl's triad separates roles cleanly: Assessment FOR learning (diagnostic/formative quizzes guiding teacher reteaching ungraded), Assessment OF learning (graded summative proof at unit end), and Assessment AS learning (learners tracking their own rubric checklists and error patterns metacognitively)."
                        ),
                        example = "A Biology test written in obscure Shakespearean prose lacks Construct Validity for Biology because it actually tests advanced archaic reading comprehension."
                    ),
                    RichLessonSection(
                        type = RichSectionType.EXPLAIN,
                        heading = "Item Analysis Math: Difficulty (p) & Discrimination (D)",
                        paragraphs = listOf(
                            "Using the top 27% (Upper Group, U) and bottom 27% (Lower Group, L) of examinees, where N_g is the count in ONE group:",
                            "Difficulty Index p = (RU + RL) / (2 × N_g). Low p (< 0.20) = Too Difficult; High p (> 0.80) = Too Easy; Moderate (0.20–0.80) = Optimal! Discrimination Index D = (RU - RL) / N_g. Positive D >= 0.30 = Good discriminator; D near 0 = Zero discrimination; Negative D (< 0) = Defective/miskeyed item because bottom scorers picked the keyed answer more often than top scorers (Discard or Revise immediately!)."
                        ),
                        example = "Given 10 upper students (8 right) and 10 lower students (3 right): p = (8+3)/20 = 0.55 (Moderate/Ideal); D = (8-3)/10 = +0.50 (Very Good item -> RETAIN)."
                    ),
                    RichLessonSection(
                        type = RichSectionType.DISCUSS,
                        heading = "Authentic Assessment, Rubrics & DepEd DO 8, s. 2015",
                        paragraphs = listOf(
                            "Multiple-choice excels at efficient coverage; Performance Tasks (role-plays, science labs, policy briefs) capture higher-order transfer. Analytic rubrics score each criterion independently (best for formative feedback), whereas Holistic rubrics assign one overall judgment (best for fast summative sorting).",
                            "Under DepEd Order No. 8, s. 2015, Performance Tasks carry the largest weight across all subjects: AP/English/Filipino/EsP (WW 30%, PT 50%, QA 20%); Science/Math (WW 40%, PT 40%, QA 20%); MAPEH/TLE (WW 20%, PT 60%, QA 20%). Passing initial transmuted grade is 75 (equivalent to 60% raw cutoff)."
                        ),
                        example = "Notice: Quarterly Assessment is ALWAYS 20% across Grades 1–10 core subjects—only WW and PT trade shares based on performance intensity!"
                    ),
                    RichLessonSection(
                        type = RichSectionType.SYNTHESIZE,
                        heading = "Measurement & Grading Diagnostic Rules",
                        paragraphs = listOf(
                            "1) Negative D? Discard/revise (key may be wrong or distractor tricks careful thinkers). 2) Criterion-referenced compares against fixed mastery benchmarks; Norm-referenced ranks peers on percentile curves. 3) Floor grade in DepEd K-12 report cards is 60% even if raw score was 0%."
                        ),
                        example = "Checking a distractor: any plausible option chosen by 0 examinees fails as an effective distractor and needs revision."
                    )
                ),
                commonlyConfused = listOf(
                    CommonlyConfusedEntry(
                        topicId = "top_pe_assessment",
                        confusion = "High Difficulty Index Value vs. 'Hard' Item",
                        whyRightAnswerIsRight = "Difficulty Index (p) measures the PROPORTION WHO GOT IT RIGHT—so p = 0.90 means 90% answered correctly (VERY EASY item), whereas p = 0.15 means only 15% answered correctly (VERY DIFFICULT item)!",
                        tryIt = CommonlyConfusedTryIt(
                            stem = "Item #7 has a Difficulty Index p = 0.18 and a Discrimination Index D = -0.15. How should the teacher evaluate Item #7?",
                            choices = listOf(
                                "Easy item with strong positive discrimination -> Retain",
                                "Very difficult item with negative discrimination -> Discard or radically revise",
                                "Moderately difficult item -> Keep only for honors sections",
                                "Ideal item because low p always guarantees high rigor"
                            ),
                            answerIndex = 1,
                            rationales = listOf(
                                "p = 0.18 means only 18% got it right (very hard), and D is negative.",
                                "Correct: <20% got it right AND lower scorers outperformed top scorers (negative D), signaling a defective or misleading item.",
                                "p = 0.18 is below the 0.20–0.80 moderate band.",
                                "Negative D invalidates the item regardless of difficulty."
                            )
                        )
                    )
                ),
                unitKeyFacts = UnitKeyFactsTable(
                    title = "Item Analysis & DepEd Grading Benchmarks",
                    headers = listOf("Metric / Subject", "Formula / Weights", "Decision Rule"),
                    rows = listOf(
                        listOf("Difficulty Index (p)", "(RU + RL) / (2 × Ng)", "0.20–0.80 retain; >0.80 easy; <0.20 hard"),
                        listOf("Discrimination (D)", "(RU - RL) / Ng", ">=0.30 very good; <=0 discard/revise"),
                        listOf("DO 8 Lang / AP / EsP", "WW 30% • PT 50% • QA 20%", "Performance Tasks dominate"),
                        listOf("DO 8 Sci / Math", "WW 40% • PT 40% • QA 20%", "Balanced WW & PT; QA always 20%")
                    )
                ),
                mnemonic = "Big p = Easy (Percent who Passed) • Negative D = Defective key (Dump or Diagnose).",
                sources = listOf(
                    LessonSourceClaim("Policy guidelines on classroom assessment for K to 12.", "DepEd Order No. 8, s. 2015."),
                    LessonSourceClaim("Classical test theory item difficulty and discrimination rules.", "Miller, Linn, & Gronlund. Measurement and Assessment in Teaching.")
                )
            )
        ),

        DeepTopicSupplement(
            topicId = "top_pe_field_study",
            estimatedMinutes = 16,
            enrichedSummary = "Guided observation protocols (FS 1 & FS 2), school-home ecological audit, classroom routine mapping, physical/psychological safety, and reflective journaling.",
            extraTerms = listOf(
                KeyTerm("Field Study 1 vs. FS 2", "FS 1 focuses on structured classroom observation; FS 2 shifts to guided participation, micro-assisting, and action research framing."),
                KeyTerm("Anecdotal Record", "Factual, non-judgmental written snapshot of an observed student behavior stripped of premature labels."),
                KeyTerm("Psychosocial Environment", "Emotional climate, clear rules, fairness, and respect under PPST Domain 2 (Learning Environment).")
            ),
            extraBoardTips = listOf(
                "In Field Study observation items, ALWAYS separate objective observable data ('Pedro turned around 4 times in 10 minutes') from subjective bias ('Pedro is lazy')."
            ),
            richContent = RichLessonContent(
                topicId = "top_pe_field_study",
                part = "PE-E",
                learningOutcome = "Conduct objective classroom observations linking physical layout, transitions, learner diversity, and DepEd routines to PPST Domains 1–7.",
                hook = "Two student observers watch the same noisy Grade 7 class: Observer A writes 'The class is unruly and undisciplined'; Observer B writes 'Transition between group work and board recap took 6 minutes with no clear signal.' Which note helps redesign teaching?",
                objectives = listOf(
                    "Distinguish objective behavioral observation logs from premature evaluative judgments during FS 1.",
                    "Audit physical, psychosocial, and digital classroom environments using PPST Domain 2 indicators.",
                    "Bridge observation (FS 1) into scaffolded classroom participation and problem identification (FS 2)."
                ),
                sections = listOf(
                    RichLessonSection(
                        type = RichSectionType.DEFINE,
                        heading = "FS 1 & FS 2 Architecture Within the Pre-Service Continuum",
                        paragraphs = listOf(
                            "Under CHED CMO 74–80 s. 2017, Field Study is not passive 'free time' at the back of the room—it is disciplined clinical inquiry structured around PPST Beginning Teacher Indicators. Field Study 1 trains observational sharpness: learner developmental behavior, classroom management routines, physical ergonomics, curriculum alignment, and assessment practices.",
                            "Field Study 2 advances from spectator to Participation and Teaching Assistantship: checking attendance/materials, assisting small-group scaffolding, drafting learning activity sheets, and identifying an authentic instructional gap suitable for Classroom-Based Action Research."
                        ),
                        example = "In FS 1, mapping seating vs. teacher questioning patterns often reveals 'action zone' bias where back-row and corner learners receive fewer HOTS questions."
                    ),
                    RichLessonSection(
                        type = RichSectionType.EXPLAIN,
                        heading = "Observation Instruments & Objective Anecdotal Recording",
                        paragraphs = listOf(
                            "Professional observers separate Observation (sensory fact: 'Teacher gave 1.2s wait time before answering herself') from Inference ('Learners hesitate because wait time is short') and Reflection ('I will count 4 silent seconds in my demo'). Tools include observation checklists, tally/time-sampling sheets, seating-interaction sociograms, and anecdotal logs.",
                            "Notice ethical confidentiality: Field Study observers NEVER post identifiable student faces, raw test scores, or personal struggles on social media portfolios—even to showcase teaching pride (RA 10173 & DepEd Child Protection Policy DO 40, s. 2012)."
                        ),
                        example = "Using a 5-column classroom tally proves 80% of teacher prompts were recall-level ('What year?')—delivering concrete data for FS 2 micro-teaching improvement."
                    ),
                    RichLessonSection(
                        type = RichSectionType.DISCUSS,
                        heading = "Auditing Physical & Psychosocial Safety",
                        paragraphs = listOf(
                            "A safe environment (PPST Domain 2) balances physical readiness (clear aisle flow, sightlines, lighting, hazard-free science storage, DRRM exit routes) with psychological safety (non-humiliating error correction, predictable transition signals, anti-bullying vigilance)."
                        ),
                        example = "Cluttered desks blocking teacher proximity directly undermine Kounin's 'withitness' and slow group transitions."
                    ),
                    RichLessonSection(
                        type = RichSectionType.SYNTHESIZE,
                        heading = "Field Study Decision Protocol",
                        paragraphs = listOf(
                            "Observe fact first -> Verify pattern against PPST Domain -> Guard learner privacy -> Formulate actionable FS 2 hypothesis."
                        ),
                        example = "FS 1 = Guided Observation; FS 2 = Guided Participation + Action Research proposal."
                    )
                ),
                commonlyConfused = listOf(
                    CommonlyConfusedEntry(
                        topicId = "top_pe_field_study",
                        confusion = "Objective Observation vs. Judgmental Inference",
                        whyRightAnswerIsRight = "An observation records verifiable behavior, frequency, or dialogue without mind-reading; an inference interprets intent or diagnoses cause.",
                        tryIt = CommonlyConfusedTryIt(
                            stem = "Which Field Study anecdotal entry exemplifies objective professional observation?",
                            choices = listOf(
                                "Carlo is disrespectful and hates Social Studies.",
                                "Carlo kept his notebook closed for 15 minutes and whispered to his seatmate three times during reading.",
                                "Carlo clearly suffers from severe laziness caused by poor parenting.",
                                "Carlo will probably fail the quarter unless disciplined."
                            ),
                            answerIndex = 1,
                            rationales = listOf(
                                "'Disrespectful' and 'hates' assume unverified internal attitudes.",
                                "Correct: states measurable duration and observable actions without premature labeling.",
                                "Makes unsupported psychological and family accusations.",
                                "Speculates rather than recording classroom evidence."
                            )
                        )
                    )
                ),
                unitKeyFacts = UnitKeyFactsTable(
                    title = "Field Study Observation Matrix",
                    headers = listOf("Phase / Tool", "Primary Focus", "Ethical Rule"),
                    rows = listOf(
                        listOf("FS 1", "Systematic observation of environment & learners", "Fact before interpretation"),
                        listOf("FS 2", "Teaching assistantship & problem scoping", "Under Cooperating Teacher guidance"),
                        listOf("Anecdotal Record", "Time-stamped factual snapshot", "No labels; keep learner names anonymized"),
                        listOf("Sociogram / Tally", "Wait-time & equity mapping", "Use data constructively in reflection")
                    )
                ),
                mnemonic = "O-I-R Loop: Observe Facts -> Infer Pattern -> Reflect Improvement (Protect Privacy!).",
                sources = listOf(
                    LessonSourceClaim("Experiential learning progression across Field Study 1–2 and Teaching Internship.", "CHED-DepEd Joint Memorandum Order & CMO 74–80, s. 2017."),
                    LessonSourceClaim("Child Protection Policy prohibiting humiliation and safeguarding learner dignity.", "DepEd Order No. 40, s. 2012.")
                )
            )
        ),

        DeepTopicSupplement(
            topicId = "top_pe_internship",
            estimatedMinutes = 16,
            enrichedSummary = "Pre-service Teaching Internship (RA 7722 / CMO 104, s. 2017), Cooperating Teacher mentorship, Detailed Lesson Plan (DLP vs. DLL), post-conference, and portfolio synthesis.",
            extraTerms = listOf(
                KeyTerm("DLP vs. DLL", "Detailed Lesson Plan writes out teacher-student dialogue & scaffolds (required for new/intern teachers); Daily Lesson Log is condensed weekly format."),
                KeyTerm("Pre- & Post-Observation Conference", "Mentoring cycle aligning lesson goals upfront and debriefing evidence-based adjustments afterward."),
                KeyTerm("Gradual Release of Autonomy", "Moving from team-teaching with the Cooperating Teacher to full solo classroom management and final demo.")
            ),
            extraBoardTips = listOf(
                "When an intern faces a serious behavioral or parent dispute, ALWAYS escalate transparently to the Cooperating Teacher / Principal—never handle formal parent sanctions or corporal punishment unilaterally!"
            ),
            richContent = RichLessonContent(
                topicId = "top_pe_internship",
                part = "PE-E",
                learningOutcome = "Navigate pre-service teaching internship responsibilities, DLP instructional coherence, Cooperating Teacher debriefs, and crisis referral protocols.",
                hook = "Your first solo demonstration lesson runs 12 minutes behind schedule right before the Evaluation phase. Do you rush the quiz in the hallway after the bell, skip Formative Feedback, or adjust dynamically to protect core mastery?",
                objectives = listOf(
                    "Contrast Detailed Lesson Plans (DLP) against Daily Lesson Logs (DLL) under DepEd Order 42, s. 2016.",
                    "Apply Cooperating Teacher mentoring feedback via the Pre-Conference -> Observation -> Post-Conference cycle.",
                    "Handle internship classroom emergencies, pacing slippage, and ethical parent-communication boundaries safely."
                ),
                sections = listOf(
                    RichLessonSection(
                        type = RichSectionType.DEFINE,
                        heading = "Internship Architecture, DLP Alignment & Clinical Supervision",
                        paragraphs = listOf(
                            "Teaching Internship represents the 360-hour clinical capstone connecting academic theory to sustained solo responsibility under a Cooperating Teacher (CT) and College Supervisor. Under DepEd Order No. 42, s. 2016, new teachers (< 1 year) and interns prepare Detailed Lesson Plans (DLPs) scripting explicit questions, transitions, differentiated scaffolds, and formative checks—building internal automaticity before graduating to weekly Daily Lesson Logs (DLLs).",
                            "Clinical supervision follows Goldhammer's cycle: Pre-Observation Conference (agreeing on target PPST indicators) -> Classroom Observation (collecting verbatim evidence) -> Post-Observation Conference (reflective self-evaluation first, followed by actionable coaching—never public reprimand in front of learners)."
                        ),
                        example = "Every DLP objective must span Cognitive, Psychomotor/Skill, and Affective values cleanly aligned to Evaluation items at the end of the same period."
                    ),
                    RichLessonSection(
                        type = RichSectionType.EXPLAIN,
                        heading = "Managing Real-Time Pacing & Professional Boundaries",
                        paragraphs = listOf(
                            "Pacing breakdowns happen most often during over-long motivational hooks or unmanaged group reporting. Expert interns trim redundant examples mid-lesson to guarantee dedicated time for Synthesis and Exit Evaluation rather than cutting assessment off completely.",
                            "Professionally, an intern acts under the Cooperating Teacher's legal supervision: serious bullying disclosures, suspected abuse (DO 40, s. 2012), failing quarter grades, or angry parent confrontations require immediate documentation and co-handling with the CT and Guidance Counselor."
                        ),
                        example = "If two groups repeat the exact same points during presentation, pivot to 'Share only one new insight not yet mentioned' to reclaim 8 minutes for formative mastery checks."
                    ),
                    RichLessonSection(
                        type = RichSectionType.DISCUSS,
                        heading = "Reflective Portfolio & PPST Evidence Curation",
                        paragraphs = listOf(
                            "An authentic Teaching Portfolio curates annotated artifacts proving growth across all 7 PPST domains—graded sample rubrics, revised lesson plans showing how CT critique fixed a weak transition, and action-oriented self-reflections rather than mere decorative scrapbooking."
                        ),
                        example = "Including both 'Lesson Plan Draft 1' and 'Revised Draft 2 after formative quiz misfire' demonstrates true reflective clinical growth."
                    ),
                    RichLessonSection(
                        type = RichSectionType.SYNTHESIZE,
                        heading = "Internship Crisis & Supervision Decision Checklist",
                        paragraphs = listOf(
                            "Protect instructional alignment (Never skip Assessment!) -> Receive feedback non-defensively -> Document & refer child-protection or legal parent matters immediately through Cooperating Teacher -> Curate annotated PPST growth artifacts."
                        ),
                        example = "DO 42, s. 2016: DLP for beginners/interns (<1 yr experience); DLL for experienced teachers (1+ yr)."
                    )
                ),
                commonlyConfused = listOf(
                    CommonlyConfusedEntry(
                        topicId = "top_pe_internship",
                        confusion = "Detailed Lesson Plan (DLP) vs. Daily Lesson Log (DLL)",
                        whyRightAnswerIsRight = "Under DepEd Order 42, s. 2016, DLP is a comprehensive day-by-day scripted plan required for newly hired teachers (<1 yr) and practice teachers, whereas DLL is a condensed weekly matrix permitted for teachers with at least 1 year of experience.",
                        tryIt = CommonlyConfusedTryIt(
                            stem = "Under DepEd Order No. 42, s. 2016, why are pre-service teaching interns required to write Detailed Lesson Plans rather than Daily Lesson Logs?",
                            choices = listOf(
                                "Because DLLs are illegal in public secondary schools",
                                "Because detailed scripting builds pedagogical foresight, questioning precision, and pacing mastery",
                                "Because DLPs eliminate the need for Cooperating Teacher observation",
                                "Because DLLs omit all learning competencies and references"
                            ),
                            answerIndex = 1,
                            rationales = listOf(
                                "DLLs are valid and standard for experienced DepEd teachers.",
                                "Correct: explicit scripting trains novices to anticipate misconceptions, transitions, and formative checks.",
                                "Observation remains central regardless of lesson format.",
                                "DLLs retain competencies, references, and weekly procedures."
                            )
                        )
                    )
                ),
                unitKeyFacts = UnitKeyFactsTable(
                    title = "Teaching Internship Protocols",
                    headers = listOf("Element", "Guiding Policy / Model", "Key Practice"),
                    rows = listOf(
                        listOf("Lesson Planning", "DO 42, s. 2016", "DLP for <1 yr & interns; DLL for 1+ yr"),
                        listOf("Supervision", "Clinical Cycle", "Pre-Conf -> Observation -> Post-Conf"),
                        listOf("Child Safety", "DO 40, s. 2012", "Zero corporal punishment; refer via CT/Guidance"),
                        listOf("Portfolio", "PPST Domains 1–7", "Annotated growth artifacts + self-reflections")
                    )
                ),
                mnemonic = "DO 42, s. 2016: Novice/Intern = Detailed (DLP); Veteran (1+ yr) = Log (DLL).",
                sources = listOf(
                    LessonSourceClaim("Policy guidelines on daily lesson preparation (DLP vs. DLL).", "DepEd Order No. 42, s. 2016."),
                    LessonSourceClaim("Clinical supervision and pre-service internship mentoring standards.", "CHED CMO 104, s. 2017 & Goldhammer Clinical Supervision.")
                )
            )
        ),

        DeepTopicSupplement(
            topicId = "top_pe_action_research",
            estimatedMinutes = 18,
            enrichedSummary = "Classroom-Based Action Research (DO 16, s. 2017): Kurt Lewin's Plan-Act-Observe-Reflect spiral, problem scoping, ethical consent, and data triangulation.",
            extraTerms = listOf(
                KeyTerm("Plan-Act-Observe-Reflect", "Kurt Lewin / Kemmis & McTaggart iterative cyclical spiral driving practical classroom intervention."),
                KeyTerm("DepEd BERF (DO 16, s. 2017)", "Basic Education Research Fund & Research Management Guidelines standardizing classroom action research."),
                KeyTerm("Triangulation", "Cross-verifying findings across 3+ evidence streams (e.g., pre/post scores, student work, observation logs).")
            ),
            extraBoardTips = listOf(
                "Distinguish Basic/Pure Research (generalizable universal theory across populations) from Action Research (localized, immediate cyclic improvement inside YOUR classroom/school)!"
            ),
            richContent = RichLessonContent(
                topicId = "top_pe_action_research",
                part = "PE-E",
                learningOutcome = "Design valid, ethical Classroom-Based Action Research proposals grounded in DepEd DO 16, s. 2017, cyclical refinement, and triangulated mixed evidence.",
                hook = "Why doesn't a teacher need a randomized sample of 2,000 Filipino schools before testing whether peer-scaffolded concept maps improve Grade 8 Science comprehension in her own Section Rizal? Because Action Research prioritizes local transformation over universal generalization.",
                objectives = listOf(
                    "Contrast Action Research against Formal Basic Research by purpose, setting, sampling, and generalizability.",
                    "Sequence the Action Research spiral (Plan -> Act -> Observe -> Reflect) and DepEd DO 16, s. 2017 components.",
                    "Apply research ethics (parental consent/assent, anonymity, non-coercion) and mixed-method triangulation."
                ),
                sections = listOf(
                    RichLessonSection(
                        type = RichSectionType.DEFINE,
                        heading = "Action Research vs. Basic Research: Distinct Epistemologies",
                        paragraphs = listOf(
                            "Coined by Kurt Lewin and adapted into education by Stephen Kemmis and Lawrence Stenhouse, Action Research empowers practicing teachers as reflective researchers inside their own classrooms. Unlike Basic Research (testing abstract theories across large random samples for broad external validity), Action Research solves an immediate, localized pedagogical puzzle—like 'How can Graphic-Novel Primary Sources boost Grade 10 historical empathy?'",
                            "Rather than terminating after one test, Action Research runs iteratively: Identify gap -> Plan intervention -> Act (implement cycle 1) -> Observe (collect pre/post tests + field notes + student artifacts) -> Reflect & Revise for Cycle 2."
                        ),
                        example = "Purposive whole-class sampling in one's own advisory section is completely valid for Action Research—random national sampling is neither feasible nor required."
                    ),
                    RichLessonSection(
                        type = RichSectionType.EXPLAIN,
                        heading = "DepEd Research Management Guidelines (DO 16, s. 2017)",
                        paragraphs = listOf(
                            "DepEd Order No. 16, s. 2017 aligns teacher proposals under the Basic Education Research Agenda (Teaching & Learning, Child Protection, HRD, Governance) with a disciplined structure: Context & Rationale -> Innovation/Intervention/Strategy -> Action Research Questions -> Research Methods (Participants, Data Gathering, Plan for Data Analysis) -> Workplan & Cost Estimates -> References.",
                            "Crucially, strong Action Research triangulates quantitative metrics (pre-test/post-test gain scores, attendance counts, rubric averages) with qualitative evidence (focus group reflections, exit slips, learner artifacts) so numbers reveal HOW MUCH changed and words explain WHY."
                        ),
                        example = "If an intervention raises quiz scores only slightly yet observation notes show struggling readers ran out of time, Cycle 2 adjusts pacing—impossible without qualitative observation."
                    ),
                    RichLessonSection(
                        type = RichSectionType.DISCUSS,
                        heading = "Ethics With Minor Learners & Data Integrity",
                        paragraphs = listOf(
                            "Because participants are minors under the teacher's grading authority, ethics demands Informed Parental Consent PLUS Student Assent, strictly separating study participation from quarter grades (no penalty for opting out of research sharing), and coding transcripts with pseudonyms ('Learner A')."
                        ),
                        example = "Never withhold standard required DepEd instruction from a 'control group' solely to look dramatic on a post-test—offer ethical waitlist or staggered crossover."
                    ),
                    RichLessonSection(
                        type = RichSectionType.SYNTHESIZE,
                        heading = "Action Research Rapid Decision Table",
                        paragraphs = listOf(
                            "Verify three anchors: Cyclical loop = Plan-Act-Observe-Reflect (Lewin/Kemmis); Local immediate classroom problem = Action Research; DepEd BERF policy = DO 16, s. 2017; Cross-checking test scores + interviews + logs = Triangulation."
                        ),
                        example = "An Action Research question begins with practical agency: 'How does [Strategy X] improve [Specific Learner Outcome Y] among [My Class Z]?'"
                    )
                ),
                commonlyConfused = listOf(
                    CommonlyConfusedEntry(
                        topicId = "top_pe_action_research",
                        confusion = "Action Research vs. Applied/Basic Experimental Research",
                        whyRightAnswerIsRight = "Action Research is conducted BY practitioners inside their own local classroom through iterative Plan-Act-Observe-Reflect cycles aimed at immediate improvement; Basic/Formal Experimental Research seeks universal generalizable theory across representative external samples.",
                        tryIt = CommonlyConfusedTryIt(
                            stem = "Teacher Mia implements a 4-week guided reading log in her own Grade 4 class, analyzes quiz gains and student journals, refines the prompt sheet, and runs a second 4-week cycle. Which best describes her work?",
                            choices = listOf(
                                "National longitudinal basic research",
                                "Classroom-based Action Research",
                                "Historical archival criticism",
                                "Double-blind clinical trial"
                            ),
                            answerIndex = 1,
                            rationales = listOf(
                                "She studies her own single classroom over short iterative cycles rather than national theory.",
                                "Correct: iterative practitioner inquiry using mixed local evidence to improve teaching directly.",
                                "She investigates live teaching practice, not past documents.",
                                "She is knowingly implementing her own pedagogical intervention."
                            )
                        )
                    )
                ),
                unitKeyFacts = UnitKeyFactsTable(
                    title = "Action Research Spiral & Policy Reference",
                    headers = listOf("Phase / Policy", "Action", "Output"),
                    rows = listOf(
                        listOf("1. Plan", "Diagnose baseline & craft intervention", "DO 16 s. 2017 Proposal + Consent"),
                        listOf("2. Act", "Implement strategy in class", "Lesson plans & learner artifacts"),
                        listOf("3. Observe", "Collect mixed data (pre/post + notes)", "Triangulated evidence set"),
                        listOf("4. Reflect", "Evaluate impact & revise Cycle 2", "Policy brief / LAC sharing")
                    )
                ),
                mnemonic = "P-A-O-R Spiral (Plan, Act, Observe, Reflect) • Local classroom + Iterative = Action Research.",
                sources = listOf(
                    LessonSourceClaim("Research management guidelines and BERF action research structure.", "DepEd Order No. 16, s. 2017."),
                    LessonSourceClaim("Action research spiral of planning, acting, observing, and reflecting.", "Kemmis, S. & McTaggart, R. The Action Research Planner.")
                )
            )
        )
    )
}
