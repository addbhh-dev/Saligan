package com.example.data.content

import com.example.domain.model.Question
import com.example.domain.model.QuestionDifficulty

/**
 * 25 High-Frequency Situational and Conceptual Practice Items focused on the
 * 1987 Philippine Constitution, Governance, and Landmark Educational Jurisprudence.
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
                "To protect and promote the right of all citizens to quality education at all levels and take appropriate steps to make such education accessible to all",
                "To privatize all post-secondary state universities and colleges",
                "To mandate tuition fees across all elementary institutions",
                "To eliminate foreign language instruction in all schools"
            ),
            correctIndex = 0,
            rationale = "Article XIV Section 1 of the 1987 Constitution explicitly establishes the right of all citizens to accessible, quality education across all levels.",
            difficulty = QuestionDifficulty.FOUNDATIONAL,
            referenceHint = "1987 Constitution Art. XIV §1"
        ),
        Question(
            id = "q_law02",
            domainId = "dom_ss_f",
            topicId = "top_ph_consti",
            stem = "Under Article XIV, Section 2(2) of the 1987 Constitution, which level of education is explicitly declared compulsory for all children of school age?",
            choices = listOf(
                "Elementary education",
                "Senior High School education",
                "Tertiary bachelor education",
                "Post-graduate doctoral education"
            ),
            correctIndex = 0,
            rationale = "Section 2(2) guarantees free public elementary and high school education, while specifying that elementary education is compulsory for all children of school age.",
            difficulty = QuestionDifficulty.FOUNDATIONAL,
            referenceHint = "1987 Constitution Art. XIV §2(2)"
        ),
        Question(
            id = "q_law03",
            domainId = "dom_ss_f",
            topicId = "top_ph_consti",
            stem = "Under Article XIV, Section 3(3) of the 1987 Constitution, what three strict conditions govern optional religious instruction in public elementary and high schools?",
            choices = listOf(
                "Written consent of parents/guardians, taught within regular class hours by designated instructors, and at no additional cost to the Government",
                "Mandatory attendance for everyone, funded by municipal taxes, and held on Saturday mornings",
                "Administered by homeroom teachers, graded on report cards, and funded by DepEd vouchers",
                "Permitted only in private denominational academies without parent notification"
            ),
            correctIndex = 0,
            rationale = "Article XIV Section 3(3) permits optional religious instruction in public schools only with written parental consent, within regular class hours, and without government expense.",
            difficulty = QuestionDifficulty.INTERMEDIATE,
            referenceHint = "1987 Constitution Art. XIV §3(3)"
        ),
        Question(
            id = "q_law04",
            domainId = "dom_ss_f",
            topicId = "top_ph_consti",
            stem = "Under Article XIV, Section 4(1), what is the minimum Filipino equity ownership required for educational institutions established in the Philippines, other than those established by religious groups or mission boards?",
            choices = listOf(
                "At least sixty percent (60%) owned by Filipino citizens",
                "At least twenty-five percent (25%)",
                "One hundred percent (100%) foreign ownership",
                "Fifty percent (50%) owned by foreign investors"
            ),
            correctIndex = 0,
            rationale = "Article XIV Section 4(1) requires that educational institutions, unless established by religious groups and mission boards, must be owned solely by Filipino citizens or corporations 60% owned by Filipinos.",
            difficulty = QuestionDifficulty.INTERMEDIATE,
            referenceHint = "1987 Constitution Art. XIV §4(1)"
        ),
        Question(
            id = "q_law05",
            domainId = "dom_ss_f",
            topicId = "top_ph_consti",
            stem = "Under Article XIV, Section 4(3), what tax exemption is granted to non-stock, non-profit educational institutions?",
            choices = listOf(
                "Exemption from all taxes and duties on revenues and assets used actually, directly, and exclusively for educational purposes",
                "Exemption from paying water and electrical utility tariffs",
                "Exemption from complying with DepEd minimum learning competencies",
                "Automatic government subsidies for all administrative salaries"
            ),
            correctIndex = 0,
            rationale = "Section 4(3) exempts all revenues and assets of non-stock, non-profit educational institutions from taxes and duties if used actually, directly, and exclusively for education.",
            difficulty = QuestionDifficulty.FOUNDATIONAL,
            referenceHint = "1987 Constitution Art. XIV §4(3)"
        ),
        Question(
            id = "q_law06",
            domainId = "dom_ss_f",
            topicId = "top_ph_consti",
            stem = "Under landmark Supreme Court jurisprudence (e.g., Garcia v. Faculty Admission Committee; UP v. Ayson), what four institutional prerogatives constitute 'academic freedom' under Article XIV, Section 5(2)?",
            choices = listOf(
                "The university's freedom to determine who may teach, what may be taught, how it shall be taught, and who may be admitted to study",
                "The student's right to demand passing grades without completing academic course requirements",
                "The faculty's exemption from civil service anti-graft investigations",
                "The institution's right to operate without building safety permits"
            ),
            correctIndex = 0,
            rationale = "Justice Felix Frankfurter's four essential academic freedoms—who may teach, what may be taught, how it shall be taught, and who may be admitted—form the constitutional doctrine of institutional academic freedom.",
            difficulty = QuestionDifficulty.INTERMEDIATE,
            referenceHint = "1987 Constitution Art. XIV §5(2)"
        ),
        Question(
            id = "q_law07",
            domainId = "dom_ss_f",
            topicId = "top_ph_consti",
            stem = "Article XIV, Section 5(5) states: 'The State shall assign the highest budgetary priority to education and ensure that teaching will attract and retain its rightful share of the best available talents.' How has the Supreme Court interpreted this clause (Guingona v. Carague)?",
            choices = listOf(
                "It is a directory constitutional directive to Congress, meaning debt servicing and emergency appropriations may technically receive higher sums without unconstitutionality",
                "It automatically invalidates any national budget where education does not equal 75% of total appropriations",
                "It forbids local government units from collecting real property education taxes",
                "It mandates identical salaries for teachers and supreme court justices"
            ),
            correctIndex = 0,
            rationale = "In Guingona v. Carague (1991), the Supreme Court ruled that while Section 5(5) establishes education as a paramount national priority, Congress retains legislative discretion in allocating appropriations.",
            difficulty = QuestionDifficulty.BOARD_CHALLENGE,
            referenceHint = "Guingona v. Carague (196 SCRA 221)"
        ),

        // Bill of Rights & Campus Jurisprudence (Article III)
        Question(
            id = "q_law08",
            domainId = "dom_ss_f",
            topicId = "top_ph_consti",
            stem = "In the landmark case Guzman v. National University (142 SCRA 699), what minimum due process standards must schools observe before expelling or suspending a student?",
            choices = listOf(
                "Written notice of charges, opportunity to answer with assistance of counsel, objective hearing, and decision supported by substantial evidence",
                "Immediate summary expulsion without notice to protect school reputation",
                "Verbal reprimand followed by automatic police arrest",
                "Public voting among classmates to determine guilt"
            ),
            correctIndex = 0,
            rationale = "Guzman v. National University established that student disciplinary proceedings require written notice, fair hearing, right to counsel, and decisions grounded in substantial evidence.",
            difficulty = QuestionDifficulty.INTERMEDIATE,
            referenceHint = "Guzman v. National University (1986)"
        ),
        Question(
            id = "q_law09",
            domainId = "dom_ss_f",
            topicId = "top_ph_consti",
            stem = "In Ebralinag v. The Division Superintendent of Schools of Cebu (219 SCRA 747), why did the Supreme Court prohibit schools from expelling Jehovah's Witness students who quietly refuse to salute the flag?",
            choices = listOf(
                "Compelling students to salute the flag against religious conscience violates the Free Exercise of Religion clause of the Bill of Rights",
                "The Philippine flag was declared unconstitutional in public schools",
                "Jehovah's Witnesses were granted sovereign diplomatic immunity",
                "Flag ceremonies were officially banned across all basic schools"
            ),
            correctIndex = 0,
            rationale = "In Ebralinag (1993), the Supreme Court held that quiet, non-disruptive refusal to salute the flag out of religious conviction is protected by the constitutional guarantee of religious freedom.",
            difficulty = QuestionDifficulty.INTERMEDIATE,
            referenceHint = "Ebralinag v. Div. Supt. (1993)"
        ),
        Question(
            id = "q_law10",
            domainId = "dom_ss_f",
            topicId = "top_ph_consti",
            stem = "In Social Justice Society v. Dangerous Drugs Board (570 SCRA 410), why did the Supreme Court uphold mandatory random drug testing for secondary and tertiary students?",
            choices = listOf(
                "Schools stand in loco parentis, and the random test is a non-penal, preventive, and rehabilitative regulatory measure rather than a criminal search",
                "Students surrender all constitutional rights when entering school gates",
                "Every positive test result leads to immediate lifelong imprisonment",
                "Teachers are given statutory powers as police arresting officers"
            ),
            correctIndex = 0,
            rationale = "The Supreme Court sustained random student drug testing because it serves a protective, rehabilitative health purpose without subjecting minors to criminal prosecution.",
            difficulty = QuestionDifficulty.BOARD_CHALLENGE,
            referenceHint = "SJS v. Dangerous Drugs Board (2008)"
        ),
        Question(
            id = "q_law11",
            domainId = "dom_ss_f",
            topicId = "top_ph_consti",
            stem = "Under the Campus Journalism Act of 1991 (Republic Act No. 7079), how is student editorial independence protected?",
            choices = listOf(
                "A student journalist cannot be suspended or expelled solely on the basis of articles written in the student publication",
                "School heads must personally censor and approve every editorial before printing",
                "School publications are prohibited from discussing social issues",
                "Student editors are appointed directly by municipal mayors"
            ),
            correctIndex = 0,
            rationale = "Section 7 of RA 7079 explicitly shields student journalists from administrative sanctions or expulsion arising solely from articles published in school newspapers.",
            difficulty = QuestionDifficulty.FOUNDATIONAL,
            referenceHint = "RA 7079 (Campus Journalism Act)"
        ),

        // Branches of Government & Checks and Balances
        Question(
            id = "q_law12",
            domainId = "dom_ss_f",
            topicId = "top_ph_consti",
            stem = "When the President vetoes an entire General Appropriations Bill or specific items therein, what vote of Congress is required to override the presidential veto (Article VI, Section 27)?",
            choices = listOf(
                "Two-thirds (2/3) vote of all the Members of each House voting separately",
                "Simple majority (50% + 1) of members present",
                "Three-fourths (3/4) vote of a joint session",
                "Unanimous vote of the Senate alone"
            ),
            correctIndex = 0,
            rationale = "Article VI Section 27(1) requires a two-thirds vote of all the members of each House of Congress to override an executive veto.",
            difficulty = QuestionDifficulty.INTERMEDIATE,
            referenceHint = "1987 Constitution Art. VI §27"
        ),
        Question(
            id = "q_law13",
            domainId = "dom_ss_f",
            topicId = "top_ph_consti",
            stem = "Under Article VII, Section 18 of the 1987 Constitution, what are the strict constitutional limitations placed on the President's proclamation of Martial Law?",
            choices = listOf(
                "Maximum duration of 60 days, Congress may revoke the proclamation by majority vote, and the Supreme Court may review the sufficiency of factual basis",
                "Indefinite duration, suspension of all civil courts, and total abolition of Congress",
                "Automatic dissolution of the Supreme Court and suspension of the 1987 Constitution",
                "Requires prior approval from foreign international treaty organizations"
            ),
            correctIndex = 0,
            rationale = "Article VII Section 18 limits martial law to 60 days, gives Congress revocation authority, and empowers the Supreme Court to review the factual basis upon any citizen petition.",
            difficulty = QuestionDifficulty.FOUNDATIONAL,
            referenceHint = "1987 Constitution Art. VII §18"
        ),
        Question(
            id = "q_law14",
            domainId = "dom_ss_f",
            topicId = "top_ph_consti",
            stem = "Article VIII, Section 1 of the 1987 Constitution introduced the 'expanded concept of judicial review.' What does this expanded power authorize courts to do?",
            choices = listOf(
                "To determine whether there has been grave abuse of discretion amounting to lack or excess of jurisdiction on the part of any branch or instrumentality of Government",
                "To draft and enact legislative tax laws directly from the bench",
                "To command military regiments during peace negotiations",
                "To veto presidential administrative appointments before submission"
            ),
            correctIndex = 0,
            rationale = "The expanded certiorari jurisdiction under Article VIII Section 1 prevents executive and legislative actions from escaping judicial scrutiny under the guise of 'political questions.'",
            difficulty = QuestionDifficulty.INTERMEDIATE,
            referenceHint = "1987 Constitution Art. VIII §1"
        ),
        Question(
            id = "q_law15",
            domainId = "dom_ss_f",
            topicId = "top_ph_consti",
            stem = "Under the principle of separation of powers, which doctrine prevents Congress from delegating its core lawmaking power to executive administrative agencies without an adequate statutory standard?",
            choices = listOf(
                "Non-delegation of legislative power (potestas delegata non potest delegari)",
                "Parens patriae",
                "Res judicata",
                "Jus sanguinis"
            ),
            correctIndex = 0,
            rationale = "The non-delegation doctrine dictates that delegated power cannot be sub-delegated unless the enabling law provides a complete policy and an intelligible statutory standard.",
            difficulty = QuestionDifficulty.INTERMEDIATE,
            referenceHint = "Constitutional Law (Separation of Powers)"
        ),

        // Statutory Laws Governing the Teaching Profession
        Question(
            id = "q_law16",
            domainId = "dom_pe_a",
            topicId = "top_pe_profession",
            stem = "Under Section 10 of RA 4670 (Magna Carta for Public School Teachers), teachers assigned to areas with extreme geographical isolation, armed conflict, or hazards are entitled to a hardship allowance of at least:",
            choices = listOf(
                "At least twenty-five percent (25%) of their monthly salary",
                "At least five percent (5%) of their annual salary",
                "A one-time bonus of 1,000 pesos",
                "Fifty percent (50%) of the school operating budget"
            ),
            correctIndex = 0,
            rationale = "Section 10 of RA 4670 provides that teachers exposed to hardship or hazardous conditions shall be compensated with an allowance of at least 25% of their monthly salary.",
            difficulty = QuestionDifficulty.FOUNDATIONAL,
            referenceHint = "RA 4670 §10 (Hardship Allowance)"
        ),
        Question(
            id = "q_law17",
            domainId = "dom_pe_a",
            topicId = "top_pe_profession",
            stem = "If a public school teacher renders 8 hours of actual classroom instruction daily due to severe teacher shortage, how must the additional 2 hours be compensated under Section 14 of RA 4670?",
            choices = listOf(
                "At the regular rate plus an additional compensation of at least twenty-five percent (25%) of their basic pay",
                "With verbal gratitude during the year-end graduation ceremony only",
                "Through mandatory deductions in next month's tax returns",
                "By granting extra vacation leave without financial compensation"
            ),
            correctIndex = 0,
            rationale = "Section 14 of RA 4670 mandates that teaching in excess of 6 hours a day shall be compensated with regular pay plus at least a 25% overtime premium.",
            difficulty = QuestionDifficulty.INTERMEDIATE,
            referenceHint = "RA 4670 §14 (Overtime Pay)"
        ),
        Question(
            id = "q_law18",
            domainId = "dom_pe_a",
            topicId = "top_pe_profession",
            stem = "Under Section 24 of RA 4670, what study leave privilege is granted to public school teachers who have rendered at least seven (7) years of continuous service?",
            choices = listOf(
                "Study leave for a period not exceeding one academic year with at least sixty percent (60%) of monthly salary",
                "Mandatory unpaid retirement with forfeit of all pension credits",
                "Two weeks of observation leave in a foreign international academy",
                "Indefinite paid leave without requirement to return to service"
            ),
            correctIndex = 0,
            rationale = "Section 24 of the Magna Carta authorizes study leave for up to one school year with 60% salary after 7 years of continuous teaching service.",
            difficulty = QuestionDifficulty.INTERMEDIATE,
            referenceHint = "RA 4670 §24 (Study Leave)"
        ),
        Question(
            id = "q_law19",
            domainId = "dom_pe_a",
            topicId = "top_pe_profession",
            stem = "Under Section 23 of RA 7836 (Philippine Teachers Professionalization Act), which of the following is a legal ground for the PRC Board to revoke a teacher's Certificate of Registration and license?",
            choices = listOf(
                "Gross neglect of duty, unprofessional or dishonorable conduct, or conviction by final judgment of a crime involving moral turpitude",
                "Voting for an opposition candidate in a national senatorial election",
                "Refusing to purchase commercial snacks from the faculty canteen",
                "Disagreeing with a department head on a pedagogical essay rubric"
            ),
            correctIndex = 0,
            rationale = "Section 23 of RA 7836 authorizes the PRC Board to revoke or suspend licenses for gross inefficiency, immoral conduct, or conviction of crimes involving moral turpitude.",
            difficulty = QuestionDifficulty.FOUNDATIONAL,
            referenceHint = "RA 7836 §23 (Revocation of License)"
        ),
        Question(
            id = "q_law20",
            domainId = "dom_pe_a",
            topicId = "top_pe_profession",
            stem = "Under Republic Act No. 9155 (Governance of Basic Education Act of 2001), what is the overarching role of the School Head (Principal)?",
            choices = listOf(
                "Both an instructional leader and an administrative manager of the school empowered through School-Based Management",
                "Exclusively a financial bookkeeper without pedagogical oversight",
                "A political appointee tasked with managing municipal campaigns",
                "A regional inspector residing permanently outside the division"
            ),
            correctIndex = 0,
            rationale = "RA 9155 establishes that the School Head serves as both instructional leader and administrative manager, accountable for learner outcomes under SBM.",
            difficulty = QuestionDifficulty.FOUNDATIONAL,
            referenceHint = "RA 9155 §7 (School-Based Management)"
        ),
        Question(
            id = "q_law21",
            domainId = "dom_pe_a",
            topicId = "top_pe_profession",
            stem = "Under Republic Act No. 10627 (Anti-Bullying Act of 2013), what is the geographical scope of school authority in addressing bullying incidents?",
            choices = listOf(
                "On school grounds, on school-sponsored transport, at school-sponsored off-campus activities, and online cyberbullying affecting the school environment",
                "Only inside the physical four walls of the classroom during class hours",
                "Strictly off-campus municipal plazas during summer vacations",
                "Only in international exchange partner institutions"
            ),
            correctIndex = 0,
            rationale = "RA 10627 covers bullying on school grounds, school transport, school-sponsored events, and cyberbullying that compromises learner safety and educational access.",
            difficulty = QuestionDifficulty.FOUNDATIONAL,
            referenceHint = "RA 10627 §3 (Scope of Anti-Bullying Act)"
        ),
        Question(
            id = "q_law22",
            domainId = "dom_pe_a",
            topicId = "top_pe_profession",
            stem = "Under Articles 218 and 219 of the Family Code of the Philippines, what is the nature of liability of school administrators and teachers for damages caused by minor students under their custody?",
            choices = listOf(
                "Principal and solidary liability for damages, unless they prove they exercised the diligence of a good father of a family (diligenza di un buon padre di famiglia)",
                "Zero liability under all circumstances because parents hold sole custody",
                "Criminal liability resulting in automatic death penalty",
                "Liability restricted only to accidents happening after midnight"
            ),
            correctIndex = 0,
            rationale = "Articles 218 and 219 of the Family Code establish special parental authority (in loco parentis), making schools and teachers solidarily liable unless they prove due diligence.",
            difficulty = QuestionDifficulty.INTERMEDIATE,
            referenceHint = "Family Code Arts. 218 & 219"
        ),
        Question(
            id = "q_law23",
            domainId = "dom_pe_a",
            topicId = "top_pe_profession",
            stem = "A teacher forces a Grade 8 student who forgot their homework to kneel on coarse rock salt while holding heavy encyclopedias. Under DepEd Order No. 40, s. 2012, this act constitutes:",
            choices = listOf(
                "Corporal punishment, strictly prohibited as child abuse under DepEd rules and RA 7610, carrying administrative and criminal liability",
                "Acceptable traditional classroom character formation",
                "Reasonable athletic physical conditioning",
                "A lawful civic education consequence"
            ),
            correctIndex = 0,
            rationale = "DepEd Order 40 s. 2012 and RA 7610 strictly prohibit corporal punishment, degrading penalties, and physical abuse in all public and private schools.",
            difficulty = QuestionDifficulty.FOUNDATIONAL,
            referenceHint = "DepEd Order 40, s. 2012 (Child Protection)"
        ),
        Question(
            id = "q_law24",
            domainId = "dom_pe_a",
            topicId = "top_pe_profession",
            stem = "Under Republic Act No. 11210 (105-Day Expanded Maternity Leave Law), how many days of paid maternity leave are granted to female workers, including female public school teachers?",
            choices = listOf(
                "105 days with full pay, with an option to extend for 30 additional days without pay",
                "60 days with partial half-pay only",
                "14 days coinciding with semestral break",
                "365 days with double salary compensation"
            ),
            correctIndex = 0,
            rationale = "RA 11210 provides 105 days of fully paid maternity leave for female workers across public and private sectors, with an additional 15 days for solo mothers.",
            difficulty = QuestionDifficulty.FOUNDATIONAL,
            referenceHint = "RA 11210 §3 (Expanded Maternity Leave)"
        ),
        Question(
            id = "q_law25",
            domainId = "dom_pe_a",
            topicId = "top_pe_profession",
            stem = "Under the Code of Conduct and Ethical Standards for Public Officials and Employees (Republic Act No. 6713), what is the statutory deadline for public school teachers to file their annual Statement of Assets, Liabilities, and Net Worth (SALN)?",
            choices = listOf(
                "On or before April 30 of every year covering the previous calendar year",
                "On December 31 before Christmas break",
                "Once every ten years upon promotion",
                "Only upon resignation or retirement from service"
            ),
            correctIndex = 0,
            rationale = "Section 8 of RA 6713 requires all public officials and employees, including state educators, to file their SALN on or before April 30 of every year.",
            difficulty = QuestionDifficulty.INTERMEDIATE,
            referenceHint = "RA 6713 §8 (SALN Deadline)"
        )
    )
}
