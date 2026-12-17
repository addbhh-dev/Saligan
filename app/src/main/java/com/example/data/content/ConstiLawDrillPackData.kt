package com.example.data.content

import com.example.domain.model.CognitiveLevel
import com.example.domain.model.Question
import com.example.domain.model.QuestionDifficulty

/**
 * 25 High-Frequency Situational and Conceptual Practice Items focused on the
 * 1987 Philippine Constitution, Governance, and Landmark Educational Jurisprudence.
 * Reviewed against BLEPT BPT Resolution No. 11, s. 2025 item-writing standards.
 */
object ConstiLawDrillPackData {
    val questions: List<Question> = listOf(
        // Constitutional Mandates on Education (Article XIV)
        Question(
            id = "q_law01",
            domainId = "dom_ss_f",
            topicId = "top_ph_consti",
            stem = "According to Article XIV, Section 1 of the 1987 Philippine Constitution, what is the supreme mandate of the State regarding education?",
            choices = listOf(
                "Protect citizens' right to accessible quality schooling across levels",
                "Transfer state universities and colleges to private corporate boards",
                "Remove foreign language electives from secondary school curricula",
                "Require uniform tuition charges in public elementary school divisions"
            ),
            correctIndex = 0,
            rationale = "Article XIV Section 1 of the 1987 Constitution explicitly establishes the right of all citizens to accessible, quality education across all levels.",
            difficulty = QuestionDifficulty.FOUNDATIONAL,
            referenceHint = "1987 Constitution Art. XIV §1",
            competencyCode = "SS-GLP-01",
            cognitiveLevel = CognitiveLevel.REMEMBER,
            itemType = "Direct Question"
        ),
        Question(
            id = "q_law02",
            domainId = "dom_ss_f",
            topicId = "top_ph_consti",
            stem = "Under Article XIV, Section 2(2) of the 1987 Constitution, which level of education is explicitly declared compulsory for all children of school age?",
            choices = listOf(
                "Senior High School education",
                "Post-graduate doctoral education",
                "Tertiary bachelor education",
                "Elementary basic education"
            ),
            correctIndex = 3,
            rationale = "Section 2(2) guarantees free public elementary and high school education, while specifying that elementary education is compulsory for all children of school age.",
            difficulty = QuestionDifficulty.FOUNDATIONAL,
            referenceHint = "1987 Constitution Art. XIV §2(2)",
            competencyCode = "SS-GLP-02",
            cognitiveLevel = CognitiveLevel.REMEMBER,
            itemType = "Direct Question"
        ),
        Question(
            id = "q_law03",
            domainId = "dom_ss_f",
            topicId = "top_ph_consti",
            stem = "Under Article XIV, Section 3(3) of the 1987 Constitution, what three conditions govern optional religious instruction in public elementary and high schools?",
            choices = listOf(
                "Universal learner enrollment, municipal funding, and weekend parish sessions",
                "Private denominational supervision, voluntary fees, and off-campus venues",
                "Homeroom teacher delivery, graded report cards, and DepEd subsidy vouchers",
                "Written parental consent, regular class hours, and zero cost to government"
            ),
            correctIndex = 3,
            rationale = "Article XIV Section 3(3) permits optional religious instruction in public schools only with written parental consent, within regular class hours, and without government expense.",
            difficulty = QuestionDifficulty.INTERMEDIATE,
            referenceHint = "1987 Constitution Art. XIV §3(3)",
            competencyCode = "SS-GLP-03",
            cognitiveLevel = CognitiveLevel.REMEMBER,
            itemType = "Direct Question"
        ),
        Question(
            id = "q_law04",
            domainId = "dom_ss_f",
            topicId = "top_ph_consti",
            stem = "Under Article XIV, Section 4(1), what is the minimum Filipino equity ownership required for educational institutions established in the Philippines, other than those established by religious groups or mission boards?",
            choices = listOf(
                "Full 100% ownership by foreign investors",
                "At least 25% owned by Filipino citizens",
                "At least 60% owned by Filipino citizens",
                "Majority 50% ownership by foreign partners"
            ),
            correctIndex = 2,
            rationale = "Article XIV Section 4(1) requires that educational institutions, unless established by religious groups and mission boards, must be owned solely by Filipino citizens or corporations 60% owned by Filipinos.",
            difficulty = QuestionDifficulty.INTERMEDIATE,
            referenceHint = "1987 Constitution Art. XIV §4(1)",
            competencyCode = "SS-GLP-04",
            cognitiveLevel = CognitiveLevel.REMEMBER,
            itemType = "Direct Question"
        ),
        Question(
            id = "q_law05",
            domainId = "dom_ss_f",
            topicId = "top_ph_consti",
            stem = "Under Article XIV, Section 4(3), what tax privilege is granted to non-stock, non-profit educational institutions?",
            choices = listOf(
                "Tax and duty exemption on assets used directly for schooling",
                "Release from observing DepEd minimum learning competencies",
                "Automatic state payroll subsidies for school administrative staff",
                "Waiver of monthly water and electricity utility service charges"
            ),
            correctIndex = 0,
            rationale = "Section 4(3) exempts all revenues and assets of non-stock, non-profit educational institutions from taxes and duties if used actually, directly, and exclusively for education.",
            difficulty = QuestionDifficulty.FOUNDATIONAL,
            referenceHint = "1987 Constitution Art. XIV §4(3)",
            competencyCode = "SS-GLP-05",
            cognitiveLevel = CognitiveLevel.REMEMBER,
            itemType = "Direct Question"
        ),
        Question(
            id = "q_law06",
            domainId = "dom_ss_f",
            topicId = "top_ph_consti",
            stem = "Under landmark Supreme Court jurisprudence (e.g., Garcia v. Faculty Admission Committee; UP v. Ayson), what institutional prerogatives constitute 'academic freedom' under Article XIV, Section 5(2)?",
            choices = listOf(
                "Guaranteeing students passing grades regardless of completed coursework",
                "Determining who teaches, what is taught, how it is taught, and who enters",
                "Shielding state university faculty from civil service anti-graft audits",
                "Operating campus academic facilities without local building safety permits"
            ),
            correctIndex = 1,
            rationale = "Justice Felix Frankfurter's four essential academic freedoms—who may teach, what may be taught, how it shall be taught, and who may be admitted—form the constitutional doctrine of institutional academic freedom.",
            difficulty = QuestionDifficulty.INTERMEDIATE,
            referenceHint = "1987 Constitution Art. XIV §5(2); Garcia v. Faculty Admission Committee",
            competencyCode = "SS-GLP-06",
            cognitiveLevel = CognitiveLevel.REMEMBER,
            itemType = "Direct Question"
        ),
        Question(
            id = "q_law07",
            domainId = "dom_ss_f",
            topicId = "top_ph_consti",
            stem = "Article XIV, Section 5(5) states that the State shall assign the highest budgetary priority to education. How has the Supreme Court interpreted this clause in Guingona v. Carague?",
            choices = listOf(
                "A directory mandate allowing debt service to exceed school funds legally",
                "A mandatory rule voiding national budgets with under 75% school funding",
                "A salary parity clause equating teacher pay with Supreme Court justices",
                "A strict ban preventing local governments from levying education taxes"
            ),
            correctIndex = 0,
            rationale = "In Guingona v. Carague (1991), the Supreme Court ruled that while Section 5(5) establishes education as a paramount national priority, Congress retains legislative discretion in allocating appropriations.",
            difficulty = QuestionDifficulty.BOARD_CHALLENGE,
            referenceHint = "Guingona v. Carague, 196 SCRA 221 (1991)",
            competencyCode = "SS-GLP-07",
            cognitiveLevel = CognitiveLevel.ANALYZE,
            itemType = "Direct Question"
        ),

        // Bill of Rights & Campus Jurisprudence (Article III)
        Question(
            id = "q_law08",
            domainId = "dom_ss_f",
            topicId = "top_ph_consti",
            stem = "In Guzman v. National University (142 SCRA 699), what minimum due process standards must schools observe before expelling or suspending a student?",
            choices = listOf(
                "Verbal warning by the dean followed by local police intervention",
                "Written notice, fair hearing with counsel, and substantial evidence",
                "Majority classroom vote among peers to determine student guilt",
                "Immediate summary dismissal to safeguard institutional reputation"
            ),
            correctIndex = 1,
            rationale = "Guzman v. National University established that student disciplinary proceedings require written notice, fair hearing, right to counsel, and decisions grounded in substantial evidence.",
            difficulty = QuestionDifficulty.INTERMEDIATE,
            referenceHint = "Guzman v. National University, 142 SCRA 699 (1986)",
            competencyCode = "SS-GLP-08",
            cognitiveLevel = CognitiveLevel.REMEMBER,
            itemType = "Direct Question"
        ),
        Question(
            id = "q_law09",
            domainId = "dom_ss_f",
            topicId = "top_ph_consti",
            stem = "In Ebralinag v. Division Superintendent of Schools of Cebu (219 SCRA 747), why did the Supreme Court prohibit expelling Jehovah's Witness students who quietly decline to join the flag ceremony?",
            choices = listOf(
                "Weekly flag assemblies were abolished across public basic education",
                "Public school display of national symbols was ruled unconstitutional",
                "Jehovah's Witness congregations hold diplomatic immunity from state law",
                "Forcing patriotic gestures against conscience violates religious liberty"
            ),
            correctIndex = 3,
            rationale = "In Ebralinag (1993), the Supreme Court held that quiet, non-disruptive refusal to salute the flag out of religious conviction is protected by the constitutional guarantee of religious freedom.",
            difficulty = QuestionDifficulty.BOARD_CHALLENGE,
            referenceHint = "Ebralinag v. Div. Supt. of Schools of Cebu, 219 SCRA 747 (1993)",
            competencyCode = "SS-GLP-09",
            cognitiveLevel = CognitiveLevel.ANALYZE,
            itemType = "Direct Question"
        ),
        Question(
            id = "q_law10",
            domainId = "dom_ss_f",
            topicId = "top_ph_consti",
            stem = "In Social Justice Society v. Dangerous Drugs Board (570 SCRA 410), why did the Supreme Court uphold mandatory random drug testing for secondary and tertiary students?",
            choices = listOf(
                "Students waive constitutional privacy protections upon school enrollment",
                "It acts as a preventive, non-penal measure under in loco parentis",
                "Positive screening outcomes trigger automatic criminal imprisonment",
                "Classroom teachers exercise statutory authority as arresting officers"
            ),
            correctIndex = 1,
            rationale = "The Supreme Court sustained random student drug testing because it serves a protective, rehabilitative health purpose without subjecting minors to criminal prosecution.",
            difficulty = QuestionDifficulty.BOARD_CHALLENGE,
            referenceHint = "SJS v. Dangerous Drugs Board, 570 SCRA 410 (2008)",
            competencyCode = "SS-GLP-10",
            cognitiveLevel = CognitiveLevel.EVALUATE,
            itemType = "Direct Question"
        ),
        Question(
            id = "q_law11",
            domainId = "dom_ss_f",
            topicId = "top_ph_consti",
            stem = "Under the Campus Journalism Act of 1991 (Republic Act No. 7079), how is student editorial independence protected?",
            choices = listOf(
                "Student newspapers are barred from covering civic policy debates",
                "School principals must screen and edit every column before printing",
                "Campus writers cannot be expelled solely over published articles",
                "Campus chief editors are appointed directly by municipal mayors"
            ),
            correctIndex = 2,
            rationale = "Section 7 of RA 7079 explicitly shields student journalists from administrative sanctions or expulsion arising solely from articles published in school newspapers.",
            difficulty = QuestionDifficulty.INTERMEDIATE,
            referenceHint = "RA 7079 §7 (Campus Journalism Act of 1991)",
            competencyCode = "SS-GLP-11",
            cognitiveLevel = CognitiveLevel.APPLY,
            itemType = "Situational"
        ),

        // Branches of Government & Checks and Balances
        Question(
            id = "q_law12",
            domainId = "dom_ss_f",
            topicId = "top_ph_consti",
            stem = "When the President vetoes an entire General Appropriations Bill or specific items therein, what vote of Congress is required to override the presidential veto (Article VI, Section 27)?",
            choices = listOf(
                "Simple majority vote of legislators present",
                "Unanimous concurrence of the Philippine Senate",
                "Two-thirds vote of each House voting separately",
                "Three-fourths vote in a joint Congress session"
            ),
            correctIndex = 2,
            rationale = "Article VI Section 27(1) requires a two-thirds vote of all the members of each House of Congress to override an executive veto.",
            difficulty = QuestionDifficulty.INTERMEDIATE,
            referenceHint = "1987 Constitution Art. VI §27(1)",
            competencyCode = "SS-GLP-12",
            cognitiveLevel = CognitiveLevel.APPLY,
            itemType = "Direct Question"
        ),
        Question(
            id = "q_law13",
            domainId = "dom_ss_f",
            topicId = "top_ph_consti",
            stem = "Under Article VII, Section 18 of the 1987 Constitution, what constitutional safeguards check the President's declaration of Martial Law?",
            choices = listOf(
                "60-day limit, congressional revocation, and Supreme Court factual review",
                "Indefinite duration, suspension of civil courts, and legislative closure",
                "Mandatory prior ratification from international treaty organizations",
                "Automatic dissolution of the judiciary and suspension of the charter"
            ),
            correctIndex = 0,
            rationale = "Article VII Section 18 limits martial law to 60 days, gives Congress revocation authority, and empowers the Supreme Court to review the factual basis upon any citizen petition.",
            difficulty = QuestionDifficulty.BOARD_CHALLENGE,
            referenceHint = "1987 Constitution Art. VII §18",
            competencyCode = "SS-GLP-13",
            cognitiveLevel = CognitiveLevel.EVALUATE,
            itemType = "Direct Question"
        ),
        Question(
            id = "q_law14",
            domainId = "dom_ss_f",
            topicId = "top_ph_consti",
            stem = "Article VIII, Section 1 of the 1987 Constitution introduced the 'expanded concept of judicial review.' What does this expanded power authorize courts to do?",
            choices = listOf(
                "Veto presidential cabinet nominations prior to confirmation",
                "Direct armed forces units during regional peace negotiations",
                "Draft and enact national revenue tax statutes from the bench",
                "Rule on grave abuse of discretion by state branches"
            ),
            correctIndex = 3,
            rationale = "The expanded certiorari jurisdiction under Article VIII Section 1 prevents executive and legislative actions from escaping judicial scrutiny under the guise of 'political questions.'",
            difficulty = QuestionDifficulty.INTERMEDIATE,
            referenceHint = "1987 Constitution Art. VIII §1",
            competencyCode = "SS-GLP-14",
            cognitiveLevel = CognitiveLevel.UNDERSTAND,
            itemType = "Direct Question"
        ),
        Question(
            id = "q_law15",
            domainId = "dom_ss_f",
            topicId = "top_ph_consti",
            stem = "Under separation of powers, which doctrine prevents Congress from transferring its core lawmaking authority to administrative agencies without an adequate statutory standard?",
            choices = listOf(
                "Res judicata finality of judicial judgment",
                "Parens patriae protective state doctrine",
                "Non-delegation rule (potestas delegata)",
                "Jus sanguinis bloodline citizenship rule"
            ),
            correctIndex = 2,
            rationale = "The non-delegation doctrine dictates that delegated power cannot be sub-delegated unless the enabling law provides a complete policy and an intelligible statutory standard.",
            difficulty = QuestionDifficulty.BOARD_CHALLENGE,
            referenceHint = "1987 Constitution Art. VI §1; Constitutional Law",
            competencyCode = "SS-GLP-15",
            cognitiveLevel = CognitiveLevel.APPLY,
            itemType = "Direct Question"
        ),

        // Statutory Laws Governing the Teaching Profession
        Question(
            id = "q_law16",
            domainId = "dom_pe_a",
            topicId = "top_pe_profession",
            stem = "Under Section 10 of RA 4670 (Magna Carta for Public School Teachers), teachers assigned to areas with extreme isolation or hazards are entitled to a special hardship allowance of:",
            choices = listOf(
                "At least 25% of monthly salary",
                "Exactly 50% of the school MOOE fund",
                "A one-time grant of 1,000 pesos",
                "At least 5% of their annual salary"
            ),
            correctIndex = 0,
            rationale = "Section 10 of RA 4670 provides that teachers exposed to hardship or hazardous conditions shall be compensated with an allowance of at least 25% of their monthly salary.",
            difficulty = QuestionDifficulty.FOUNDATIONAL,
            referenceHint = "RA 4670 §10 (Magna Carta for Public School Teachers)",
            competencyCode = "PE-TP-01",
            cognitiveLevel = CognitiveLevel.REMEMBER,
            itemType = "Incomplete Statement"
        ),
        Question(
            id = "q_law17",
            domainId = "dom_pe_a",
            topicId = "top_pe_profession",
            stem = "If a public school teacher renders 8 hours of actual classroom instruction daily due to teacher shortage, how must the extra 2 hours be compensated under Section 14 of RA 4670?",
            choices = listOf(
                "Unpaid compensatory leave credits without wage pay",
                "Automatic withholding deductions on income tax forms",
                "Regular pay plus at least 25% overtime compensation",
                "Formal commendation during the year-end recognition"
            ),
            correctIndex = 2,
            rationale = "Section 14 of RA 4670 mandates that teaching in excess of 6 hours a day shall be compensated with regular pay plus at least a 25% overtime premium.",
            difficulty = QuestionDifficulty.INTERMEDIATE,
            referenceHint = "RA 4670 §14 (Overtime Pay)",
            competencyCode = "PE-TP-02",
            cognitiveLevel = CognitiveLevel.APPLY,
            itemType = "Computation / Data"
        ),
        Question(
            id = "q_law18",
            domainId = "dom_pe_a",
            topicId = "top_pe_profession",
            stem = "Under Section 24 of RA 4670, what study leave privilege may public school teachers receive after seven (7) years of continuous service?",
            choices = listOf(
                "Up to one academic year with 60% monthly salary",
                "Indefinite paid sabbatical without return-service duty",
                "Early unpaid retirement with forfeiture of pension credits",
                "Two weeks of funded observation in a foreign university"
            ),
            correctIndex = 0,
            rationale = "Section 24 of the Magna Carta authorizes study leave for up to one school year with 60% salary after 7 years of continuous teaching service.",
            difficulty = QuestionDifficulty.INTERMEDIATE,
            referenceHint = "RA 4670 §24 (Study Leave)",
            competencyCode = "PE-TP-03",
            cognitiveLevel = CognitiveLevel.APPLY,
            itemType = "Situational"
        ),
        Question(
            id = "q_law19",
            domainId = "dom_pe_a",
            topicId = "top_pe_profession",
            stem = "Under Section 23 of RA 7836 (Philippine Teachers Professionalization Act), which ground authorizes the PRC Board to revoke a teacher's Certificate of Registration and license?",
            choices = listOf(
                "Declining to buy snacks from the school faculty canteen",
                "Gross neglect of duty or conviction for moral turpitude",
                "Casting a ballot for an opposition senatorial candidate",
                "Disagreeing with a chair on an essay grading rubric"
            ),
            correctIndex = 1,
            rationale = "Section 23 of RA 7836 authorizes the PRC Board to revoke or suspend licenses for gross inefficiency, immoral conduct, or conviction of crimes involving moral turpitude.",
            difficulty = QuestionDifficulty.INTERMEDIATE,
            referenceHint = "RA 7836 §23 (Revocation of License)",
            competencyCode = "PE-TP-04",
            cognitiveLevel = CognitiveLevel.UNDERSTAND,
            itemType = "Direct Question"
        ),
        Question(
            id = "q_law20",
            domainId = "dom_pe_a",
            topicId = "top_pe_profession",
            stem = "Under Republic Act No. 9155 (Governance of Basic Education Act of 2001), what is the overarching role of the School Head (Principal)?",
            choices = listOf(
                "Instructional leader and administrative manager under SBM",
                "Political appointee coordinating municipal campaign drives",
                "Regional auditor assigned permanently outside the division",
                "Financial bookkeeper focused strictly on fiscal ledgers"
            ),
            correctIndex = 0,
            rationale = "RA 9155 establishes that the School Head serves as both instructional leader and administrative manager, accountable for learner outcomes under SBM.",
            difficulty = QuestionDifficulty.INTERMEDIATE,
            referenceHint = "RA 9155 §7 (School-Based Management)",
            competencyCode = "PE-TP-05",
            cognitiveLevel = CognitiveLevel.UNDERSTAND,
            itemType = "Direct Question"
        ),
        Question(
            id = "q_law21",
            domainId = "dom_pe_a",
            topicId = "top_pe_profession",
            stem = "Under Republic Act No. 10627 (Anti-Bullying Act of 2013), what is the scope of school authority in addressing bullying incidents?",
            choices = listOf(
                "Physical classroom interiors during scheduled instructional periods",
                "Campus grounds, school transport, official events, and cyberbullying",
                "Public municipal plazas during summer vacation break months",
                "International academic exchange sites outside local jurisdiction"
            ),
            correctIndex = 1,
            rationale = "RA 10627 covers bullying on school grounds, school transport, school-sponsored events, and cyberbullying that compromises learner safety and educational access.",
            difficulty = QuestionDifficulty.INTERMEDIATE,
            referenceHint = "RA 10627 §3 (Anti-Bullying Act of 2013)",
            competencyCode = "PE-TP-06",
            cognitiveLevel = CognitiveLevel.APPLY,
            itemType = "Direct Question"
        ),
        Question(
            id = "q_law22",
            domainId = "dom_pe_a",
            topicId = "top_pe_profession",
            stem = "Under Articles 218 and 219 of the Family Code of the Philippines, what is the liability of school administrators and teachers for damages caused by minor students under their custody?",
            choices = listOf(
                "Limited civil liability restricted to off-campus night incidents",
                "Complete immunity from civil suits because parents hold custody",
                "Automatic capital criminal sanction without civil compensation",
                "Principal and solidary liability unless due diligence is proven"
            ),
            correctIndex = 3,
            rationale = "Articles 218 and 219 of the Family Code establish special parental authority (in loco parentis), making schools and teachers solidarily liable unless they prove due diligence.",
            difficulty = QuestionDifficulty.BOARD_CHALLENGE,
            referenceHint = "Executive Order No. 209 (Family Code) Arts. 218–219",
            competencyCode = "PE-TP-07",
            cognitiveLevel = CognitiveLevel.ANALYZE,
            itemType = "Direct Question"
        ),
        Question(
            id = "q_law23",
            domainId = "dom_pe_a",
            topicId = "top_pe_profession",
            stem = "A teacher forces a Grade 8 student who forgot homework to kneel on coarse rock salt while holding heavy encyclopedias. Under DepEd Order No. 40, s. 2012, this act constitutes:",
            choices = listOf(
                "Reasonable physical endurance conditioning for classroom focus",
                "Lawful civic training for student homework accountability",
                "Prohibited corporal punishment carrying child-abuse liability",
                "Permitted traditional discipline for moral character formation"
            ),
            correctIndex = 2,
            rationale = "DepEd Order 40 s. 2012 and RA 7610 strictly prohibit corporal punishment, degrading penalties, and physical abuse in all public and private schools.",
            difficulty = QuestionDifficulty.INTERMEDIATE,
            referenceHint = "DepEd Order No. 40, s. 2012; RA 7610",
            competencyCode = "PE-TP-08",
            cognitiveLevel = CognitiveLevel.APPLY,
            itemType = "Incomplete Statement"
        ),
        Question(
            id = "q_law24",
            domainId = "dom_pe_a",
            topicId = "top_pe_profession",
            stem = "Under Republic Act No. 11210 (105-Day Expanded Maternity Leave Law), what maternity leave benefit is granted to female public school teachers?",
            choices = listOf(
                "60 calendar days paid at half the regular monthly rate",
                "365 calendar days paid at double the basic salary rate",
                "14 instructional days timed with the semestral break",
                "105 days with full pay plus 30 optional unpaid days"
            ),
            correctIndex = 3,
            rationale = "RA 11210 provides 105 days of fully paid maternity leave for female workers across public and private sectors, with an additional 15 days for solo mothers.",
            difficulty = QuestionDifficulty.FOUNDATIONAL,
            referenceHint = "RA 11210 §3 (Expanded Maternity Leave Law)",
            competencyCode = "PE-TP-09",
            cognitiveLevel = CognitiveLevel.REMEMBER,
            itemType = "Direct Question"
        ),
        Question(
            id = "q_law25",
            domainId = "dom_pe_a",
            topicId = "top_pe_profession",
            stem = "Under the Code of Conduct and Ethical Standards for Public Officials and Employees (RA 6713), what is the annual deadline for public school teachers to file their SALN?",
            choices = listOf(
                "Once every ten years upon rank promotion approval",
                "On or before April 30 covering the prior calendar year",
                "On or before December 31 ahead of the holiday recess",
                "Within sixty days following formal service retirement"
            ),
            correctIndex = 1,
            rationale = "Section 8 of RA 6713 requires all public officials and employees, including state educators, to file their SALN on or before April 30 of every year.",
            difficulty = QuestionDifficulty.INTERMEDIATE,
            referenceHint = "RA 6713 §8 (SALN Filing Deadline)",
            competencyCode = "PE-TP-10",
            cognitiveLevel = CognitiveLevel.REMEMBER,
            itemType = "Direct Question"
        )
    )
}
