package com.example.domain.assessment

/**
 * Comprehensive per-choice rationalizations for High-Frequency BLEPT Drill Packs:
 * 1. PPST Domains 1 to 7 Situational Classroom Scenarios (q_ppst01–q_ppst25)
 * 2. 1987 Philippine Constitution, Governance & Educational Jurisprudence (q_law01–q_law25)
 */
internal object BuiltInRationalesHighFrequencyPacks {
    val byQuestionId: Map<String, List<String>> = mapOf(
        // PPST Domain 1: Content Knowledge & Pedagogy
        "q_ppst01" to listOf(
            "Strand 1.1 explicitly directs teachers to apply expansive content knowledge across learning areas by linking historical vulcanism in Araling Panlipunan to geological tectonic boundary science.",
            "Strand 1.6 addresses mother-tongue and national language mediums of instruction rather than thematic interdisciplinary content integration.",
            "Strand 1.3 governs digital technology and media integration rather than interdisciplinary curriculum content synthesis.",
            "Strand 1.4 targets numeracy and literacy strategies rather than interdisciplinary science-history content mapping."
        ),
        "q_ppst02" to listOf(
            "Strand 4.4 involves peer collaboration within Learning Action Cells rather than reviewing empirical reading intervention research.",
            "Strand 2.1 focuses on physical and psychological safety in the physical classroom rather than applying educational cognitive research.",
            "Strand 6.2 covers parent and stakeholder community engagement rather than cognitive research-based reading interventions.",
            "Strand 1.2 requires educators to employ research-backed pedagogical models—such as Palincsar and Brown's reciprocal teaching—to elevate literacy outcomes."
        ),
        "q_ppst03" to listOf(
            "Strand 3.5 governs Indigenous Peoples Education (IPEd) frameworks rather than digital archival literacy.",
            "Strand 1.3 guides educators to harness digital archives and ICT resources critically, modeling information security and historical verification skills.",
            "Strand 5.3 covers reporting student progress rather than utilizing digital ICT repositories.",
            "Strand 7.1 centers on personal teaching philosophy rather than digital primary source evaluation."
        ),
        "q_ppst04" to listOf(
            "Strand 6.4 covers complying with institutional school policies rather than developing student numeracy skills.",
            "Strand 7.2 emphasizes personal professionalism and dignity rather than mathematical problem-solving in social studies.",
            "Strand 2.3 governs classroom layout and group movement rather than statistical numeracy instruction.",
            "Strand 1.4 directs teachers to embed quantitative numeracy (calculating dependency ratios and inflation indices) directly within social science literacy tasks."
        ),
        "q_ppst05" to listOf(
            "Strand 4.1 governs curriculum planning rather than real-time interactive questioning strategies.",
            "Strand 1.5 mandates employing probing Socratic questioning that prompts students to analyze stakeholder trade-offs and justify higher-order arguments.",
            "Strand 2.5 emphasizes purposeful learning goals rather than higher-order inquiry questioning techniques.",
            "Strand 5.1 focuses on assessment instrument design rather than in-class Socratic dialogue."
        ),

        // PPST Domain 2: Learning Environment
        "q_ppst06" to listOf(
            "Strand 4.5 deals with learning resources and materials rather than discussion safety norms.",
            "Strand 7.4 covers joining external professional teacher organizations rather than maintaining classroom emotional security.",
            "Strand 1.6 governs language policy rather than protecting psychological safety during classroom discussions.",
            "Strand 2.1 establishes physical and psychological safety, ensuring high-stakes policy debates remain intellectually rigorous without degenerating into personal harassment."
        ),
        "q_ppst07" to listOf(
            "Strand 5.2 covers evaluating numerical assessment data rather than fostering fair group participation dynamics.",
            "Strand 2.2 obligates teachers to dismantle gender stereotyping and ensure all learners enjoy equal leadership and intellectual participation.",
            "Strand 6.1 addresses community partnerships rather than internal classroom gender dynamics.",
            "Strand 3.4 addresses disaster-displaced learners rather than promoting classroom gender equity."
        ),
        "q_ppst08" to listOf(
            "Strand 1.2 involves educational research rather than managing physical station transitions.",
            "Strand 4.3 addresses curriculum relevance rather than managing classroom movement and routines.",
            "Strand 2.3 centers on structuring classroom routines, physical zones, and timely transitions to maximize active time-on-task.",
            "Strand 6.3 relates to professional ethics rather than organizing instructional learning stations."
        ),
        "q_ppst09" to listOf(
            "Strand 2.6 and DepEd Order 40, s. 2012 require positive, non-violent discipline that preserves child dignity through constructive problem-solving.",
            "Strand 2.4 promotes purposeful learner participation rather than managing disciplinary infractions.",
            "Strand 5.4 addresses grade reporting rather than constructive behavioral discipline.",
            "Strand 7.2 covers personal dignity as an educator rather than administering non-punitive student behavioral interventions."
        ),

        // PPST Domain 3: Diversity of Learners
        "q_ppst10" to listOf(
            "Strand 4.2 covers curriculum competency alignment rather than differentiated sensory materials.",
            "Strand 1.1 focuses on content mastery rather than multi-tier differentiated reading adaptations.",
            "Strand 3.1 requires teachers to adapt materials to accommodate varied reading proficiencies, learning paces, and sensory needs.",
            "Strand 6.4 concerns administrative compliance rather than addressing student learning pace diversity."
        ),
        "q_ppst11" to listOf(
            "Strand 3.5 mandates integrating Indigenous Knowledge Systems and Practices (IKSPs) into curricula to respect ancestral cultural governance.",
            "Strand 2.1 covers physical safety rather than cultural responsiveness to indigenous communities.",
            "Strand 5.1 covers test construction rather than culturally contextualized IPEd content.",
            "Strand 7.5 concerns career promotions rather than indigenous pedagogical inclusion."
        ),
        "q_ppst12" to listOf(
            "Strand 1.3 addresses digital technology rather than inclusive learning accommodations.",
            "Strand 6.3 covers ethical conflicts of interest rather than special education rights under RA 11650.",
            "Strand 3.3 and RA 11650 mandate providing reasonable accommodations (graphic aids, individualized pacing) for learners with identified learning disabilities.",
            "Strand 4.4 relates to teacher collaboration rather than individualized student learning adjustments."
        ),
        "q_ppst13" to listOf(
            "Strand 5.3 involves comparative grading curves rather than humanitarian learning support.",
            "Strand 3.4 directs educators to deploy trauma-informed psychosocial support and flexible catch-up modules for disaster-displaced children.",
            "Strand 7.1 covers personal philosophy rather than emergency educational response in evacuation centers.",
            "Strand 2.3 manages permanent classroom furniture rather than emergency displacement interventions."
        ),

        // PPST Domain 4: Curriculum and Planning
        "q_ppst14" to listOf(
            "Strand 4.2 obligates teachers to map daily classroom outcomes directly against prescribed curriculum competencies to prevent aimless activity planning.",
            "Strand 7.4 concerns external professional networks rather than lesson planning coherence.",
            "Strand 3.2 addresses cultural background diversity rather than statutory syllabus alignment.",
            "Strand 6.1 deals with community events rather than aligning daily logs to national curriculum standards."
        ),
        "q_ppst15" to listOf(
            "Strand 4.4 underscores teacher collaboration within Learning Action Cells (LAC) to share best practices, co-design thematic units, and elevate instructional delivery.",
            "Strand 5.4 covers communicating with registrars rather than collaborative peer curriculum co-design.",
            "Strand 2.1 deals with emergency school security rather than collaborative professional lesson design.",
            "Strand 3.3 addresses clinical special education rather than general teacher peer planning sessions."
        ),
        "q_ppst16" to listOf(
            "Strand 1.6 concerns language mediums rather than curating local primary source materials.",
            "Strand 4.5 directs teachers to enrich lessons by selecting and developing contextualized local learning resources beyond standardized textbooks.",
            "Strand 7.2 involves professional decorum rather than developing localized learning materials.",
            "Strand 5.2 deals with score monitoring rather than instructional resource curation."
        ),
        "q_ppst17" to listOf(
            "Administrative registrars manage official records rather than pedagogical vertical curriculum continuity.",
            "Under DepEd Order 42, s. 2017, Career Stage 3 (Highly Proficient Teacher) exhibits sophisticated mastery in vertical curriculum articulation across grade levels and mentors peers.",
            "Pre-service internship describes undergraduate teacher training rather than cross-grade curriculum articulation leadership.",
            "Career Stage 1 (Beginning Teacher) operates with foundational competence but still requires regular mentor scaffolding."
        ),

        // PPST Domain 5: Assessment and Reporting
        "q_ppst18" to listOf(
            "Strand 6.2 covers parent volunteer coordination rather than classroom diagnostic assessment.",
            "Strand 4.5 deals with learning resources rather than gathering pre-instruction student understanding data.",
            "Strand 5.1 guides teachers in using diagnostic pre-assessments to detect misconceptions and calibrate upcoming lesson pacing accordingly.",
            "Strand 2.6 concerns classroom discipline rather than administering diagnostic entry checks."
        ),
        "q_ppst19" to listOf(
            "Strand 3.4 relates to emergency crisis interventions rather than rubric-based essay feedback.",
            "Strand 5.3 requires providing descriptive, criterion-aligned feedback that identifies specific evidentiary weaknesses and guides student self-correction.",
            "Strand 1.1 concerns content delivery rather than individual student formative assessment feedback.",
            "Strand 7.1 involves philosophical self-reflection rather than student-facing formative feedback."
        ),
        "q_ppst20" to listOf(
            "Strand 5.4 mandates transparent, constructive reporting of learner progress and qualitative competencies during formal parent-teacher conferences.",
            "Strand 6.4 relates to municipal law compliance rather than communicating student growth data.",
            "Strand 4.1 involves school procurement rather than parent-teacher academic communication.",
            "Strand 2.2 covers classroom gender equity rather than reporting assessment progress to parents."
        ),
        "q_ppst21" to listOf(
            "Strand 3.1 covers learner diversity rather than modifying instructional strategy based on test analytics.",
            "Strand 1.3 addresses educational technology rather than data-driven pedagogical remediation.",
            "Strand 7.3 concerns broader self-reflection rather than targeted classroom data-driven reteaching.",
            "Strand 5.5 requires educators to evaluate test item performance critically and modify teaching strategies when student comprehension falters."
        ),

        // PPST Domain 6: Community Linkages & Professional Engagement
        "q_ppst22" to listOf(
            "Strand 5.2 covers grading calculations rather than community experiential learning.",
            "Strand 2.5 covers classroom purposefulness rather than external community partnerships.",
            "Strand 6.1 charges teachers with establishing authentic learning partnerships that utilize community agricultural resources as active instructional spaces.",
            "Strand 4.2 concerns national curriculum standards rather than local community agricultural linkages."
        ),
        "q_ppst23" to listOf(
            "Postponing receipt of funds does not cure the unethical conflict of interest created by private tutoring arrangements.",
            "Parental waivers cannot override statutory ethical prohibitions set forth in the Code of Ethics for Professional Teachers.",
            "Tutoring any enrolled students for compensation constitutes professional misconduct regardless of class rank.",
            "Article VIII Section 5 of the Code of Ethics and Strand 6.3 strictly bar teachers from tutoring their own enrolled students for compensation to eliminate conflicting financial interests and grading bias."
        ),

        // PPST Domain 7: Personal Growth & Professional Development
        "q_ppst24" to listOf(
            "Strand 3.4 concerns disaster response rather than pedagogical action research sharing.",
            "Strand 1.6 deals with medium of instruction rather than teacher professional research and dissemination.",
            "Strand 7.3 highlights reflective practitioner research, conducting classroom action research and disseminating findings to uplift peer instructional competence.",
            "Strand 5.1 deals with test design rather than presenting empirical classroom action research."
        ),
        "q_ppst25" to listOf(
            "Strand 4.5 concerns teaching resources rather than annual teacher performance review targets.",
            "Strand 6.4 concerns municipal ordinance compliance rather than the RPMS-PPST teacher appraisal system.",
            "Strand 2.3 governs classroom physical management rather than personal career growth planning.",
            "Strand 7.5 requires educators to establish concrete professional development plans aligned with self-assessment and official IPCRF performance indicators."
        ),

        // Constitutional Law: Article XIV & Education Mandates
        "q_law01" to listOf(
            "Article XIV Section 1 of the 1987 Constitution establishes that the State must protect and promote the fundamental right of all citizens to accessible, quality education at all levels.",
            "The Constitution promotes public education rather than privatizing state tertiary universities and colleges.",
            "The Constitution encourages multilingualism and regional languages alongside English and Filipino rather than abolishing foreign languages.",
            "Article XIV Section 2 explicitly mandates free public elementary and high school education rather than imposing mandatory tuition fees."
        ),
        "q_law02" to listOf(
            "While high school is free under the Constitution, elementary education carries the explicit constitutional mandate of being compulsory.",
            "Post-graduate doctoral education is voluntary professional specialization rather than compulsory basic education.",
            "Tertiary higher education is optional and governed by separate admission standards under Republic Act 10931.",
            "Article XIV Section 2(2) explicitly provides that elementary education is compulsory for all children of school age."
        ),
        "q_law03" to listOf(
            "Religious classes cannot be made mandatory nor funded by municipal government tax appropriations.",
            "Section 3(3) specifically addresses public schools; private sectarian academies operate under their own private governing charters.",
            "Homeroom teachers cannot be compelled to teach religion, and religious grades cannot affect official academic rankings.",
            "Article XIV Section 3(3) allows optional religion in public schools only with written parental consent, within regular class hours, and without government cost."
        ),
        "q_law04" to listOf(
            "Total foreign ownership of basic and higher educational institutions is unconstitutional in the Philippines.",
            "Twenty-five percent falls far below the 60% constitutional Filipino capital threshold.",
            "Article XIV Section 4(1) requires that educational institutions must be owned solely by Filipino citizens or corporations at least 60% owned by Filipinos, excluding mission boards.",
            "Fifty percent foreign equity violates the 60% Filipino ownership rule mandated by Section 4(1)."
        ),
        "q_law05" to listOf(
            "Article XIV Section 4(3) explicitly exempts all revenues and assets of non-stock, non-profit schools from taxes and duties if used actually, directly, and exclusively for education.",
            "Tax exemptions do not exempt private non-profit schools from meeting mandatory DepEd/CHED curriculum standards.",
            "Tax exemption status does not create an automatic state obligation to fund private administrative payrolls.",
            "Non-profit schools are not exempt from standard commercial utility consumption rates."
        ),
        "q_law06" to listOf(
            "Academic freedom belongs to the institution and faculty, not an entitlement for students to demand passing grades without merit.",
            "Justice Frankfurter's four essential freedoms—who may teach, what may be taught, how it shall be taught, and who may be admitted—form the bedrock of institutional academic freedom.",
            "Academic freedom does not immunize public university personnel from statutory civil service and anti-graft laws.",
            "Universities must strictly comply with national building and fire safety codes regardless of academic freedom."
        ),
        "q_law07" to listOf(
            "In Guingona v. Carague (1991), the Supreme Court ruled that Section 5(5) is a directory priority mandate that does not deprive Congress of legislative discretion in handling national debt servicing.",
            "The Constitution does not specify a 75% mechanical mathematical quota for education in the national budget.",
            "The Constitution does not mandate parity between teacher salaries and judicial salaries.",
            "Local governments are authorized to collect the Special Education Fund (SEF) real property tax under the Local Government Code."
        ),

        // Bill of Rights & Landmark Jurisprudence
        "q_law08" to listOf(
            "Verbal reprimands followed by police custody without formal charges constitute arbitrary administrative abuse.",
            "Guzman v. National University established four minimum requirements for student disciplinary due process: written charges, right to answer with counsel, fair hearing, and substantial evidence.",
            "Classroom peer voting violates fundamental procedural due process and objective disciplinary adjudication standards.",
            "Summary expulsion without written notice or hearing directly violates procedural due process under the Bill of Rights."
        ),
        "q_law09" to listOf(
            "Flag ceremonies remain mandatory in schools under RA 8491, with quiet accommodation for religious objectors.",
            "The national flag remains a constitutional symbol; the Court protected individual conscience, not dishonor to the flag.",
            "Exemption from the flag salute is rooted in religious freedom under the Bill of Rights, not foreign diplomatic immunity.",
            "In Ebralinag v. Division Superintendent (1993), the Supreme Court ruled that compelling religious minorities to salute the flag under threat of expulsion violates the Free Exercise Clause."
        ),
        "q_law10" to listOf(
            "Minors retain constitutional rights inside schools, subject to reasonable school regulatory authority.",
            "In SJS v. Dangerous Drugs Board (2008), the Supreme Court sustained random drug testing in schools because it is a non-criminal, regulatory, and rehabilitative health intervention.",
            "Random student drug testing is confidential and diagnostic; it does not trigger criminal imprisonment.",
            "Educators are civil servants and academic personnel, not armed criminal arresting officers."
        ),
        "q_law11" to listOf(
            "Student newspapers possess statutory autonomy to discuss social, national, and campus public issues.",
            "Prior administrative censorship by school heads is contrary to the editorial freedom guaranteed by RA 7079.",
            "Section 7 of the Campus Journalism Act of 1991 (RA 7079) explicitly protects student writers from administrative expulsion or suspension based on published articles.",
            "Student editors are selected through competitive examination, not appointed by municipal mayors."
        ),

        // Branches of Government & Checks and Balances
        "q_law12" to listOf(
            "A simple majority is insufficient to override an executive veto under Article VI Section 27.",
            "The Senate alone cannot override an executive veto; both the Senate and the House of Representatives must vote.",
            "Article VI Section 27(1) of the 1987 Constitution requires a two-thirds vote of all the members of each House voting separately to override a presidential veto.",
            "Three-fourths vote in joint session is required for proposing constitutional revisions via Constituent Assembly, not veto overrides."
        ),
        "q_law13" to listOf(
            "Article VII Section 18 limits martial law to 60 days, empowers Congress to revoke it by majority vote, and authorizes Supreme Court review of its factual basis.",
            "Martial law under the 1987 Constitution does not suspend civil courts, nor does it dissolve Congress.",
            "Proclaiming martial law is an executive constitutional power that does not require foreign clearance.",
            "The 1987 Constitution explicitly guarantees that the Supreme Court and Constitution remain operative during martial law."
        ),
        "q_law14" to listOf(
            "Appointing officials is an executive power reviewed by the Commission on Appointments, not directly by courts.",
            "Military command belongs exclusively to the President as Commander-in-Chief, not to the judiciary.",
            "Courts interpret laws and adjudicate cases; drafting tax legislation belongs exclusively to the legislative branch.",
            "Article VIII Section 1 grants courts the expanded power to determine whether any governmental branch committed grave abuse of discretion amounting to lack or excess of jurisdiction."
        ),
        "q_law15" to listOf(
            "Res judicata is a civil procedural bar against relitigating settled lawsuits, not a separation of powers principle.",
            "Parens patriae refers to the state's protective role over minors and incapacitated persons, not legislative delegation.",
            "The non-delegation doctrine (potestas delegata non potest delegari) bars Congress from surrendering lawmaking authority without an intelligible statutory standard.",
            "Jus sanguinis is a citizenship principle by bloodline, having no connection to delegated administrative rule-making."
        ),

        // Statutory Laws on Teaching & Civil Service
        "q_law16" to listOf(
            "Section 10 of RA 4670 (Magna Carta) provides that teachers assigned to hardship or hazardous areas must receive a monthly hardship allowance of at least 25% of their basic pay.",
            "Hardship allowances are computed against the individual teacher's basic salary, not the total school operational budget.",
            "A nominal token bonus violates the statutory monthly percentage entitlement provided by RA 4670.",
            "Five percent falls substantially below the 25% minimum statutory threshold mandated by Section 10."
        ),
        "q_law17" to listOf(
            "Mandating unpaid service violates Section 14, which explicitly requires monetary overtime remuneration.",
            "Compensating extra teaching hours through payroll tax penalties is an unlawful distortion of employee rights.",
            "Section 14 of RA 4670 dictates that teaching in excess of 6 hours daily shall be paid at the regular rate plus an overtime premium of at least 25% of basic salary.",
            "Verbal gratitude without financial compensation violates statutory labor protections guaranteed by the Magna Carta."
        ),
        "q_law18" to listOf(
            "Section 24 of RA 4670 grants teachers with at least 7 years of continuous service study leave for up to one school year with at least 60% of basic salary.",
            "Study leave under RA 4670 requires service return agreements and does not grant indefinite unbonded leave.",
            "Continuous service entitles teachers to study leave privileges rather than involuntary retirement.",
            "Two weeks of observation leave does not fulfill the one-year study leave entitlement granted by Section 24."
        ),
        "q_law19" to listOf(
            "Refusing to buy cafeteria items is an ordinary personal choice unrelated to professional licensure fitness.",
            "Section 23 of RA 7836 authorizes the Board for Professional Teachers to revoke or suspend licenses for unprofessional conduct, gross incompetence, or crimes involving moral turpitude.",
            "Voting for political candidates is a constitutional democratic right that can never justify license revocation.",
            "Academic pedagogical debates among colleagues do not constitute legal grounds for professional license revocation."
        ),
        "q_law20" to listOf(
            "Republic Act 9155 establishes that the School Head functions as both the primary instructional leader and administrative manager under School-Based Management.",
            "Public school principals are career civil servants prohibited from engaging in partisan political management.",
            "RA 9155 anchors school leadership directly at the local campus rather than through remote regional inspection.",
            "School heads are instructional coaches and academic mentors, not mere clerical bookkeepers."
        ),
        "q_law21" to listOf(
            "Restricting anti-bullying jurisdiction solely to physical classrooms during class hours contradicts Section 3 of RA 10627.",
            "RA 10627 covers bullying on campus, on school buses, at school-sponsored off-campus events, and online cyberbullying that impacts the school environment.",
            "Bullying policies protect learners across school programs, not solely off-campus summer activities.",
            "RA 10627 applies to all Philippine elementary and secondary schools, not just international programs."
        ),
        "q_law22" to listOf(
            "Custodial supervision and liability apply during school hours and authorized school activities, not solely after midnight.",
            "Teachers exercise special parental authority (in loco parentis) and bear legal liability when supervising students.",
            "Civil damages under the Family Code do not impose criminal death penalties.",
            "Articles 218 and 219 of the Family Code make schools, administrators, and teachers principally and solidarily liable for damages unless they prove due diligence of a good father of a family."
        ),
        "q_law23" to listOf(
            "Kneeling on salt carries zero athletic conditioning value and constitutes degrading physical abuse.",
            "Administering painful physical penalties directly violates Philippine child protection and anti-abuse laws.",
            "DepEd Order 40, s. 2012 strictly prohibits corporal punishment, subjecting perpetrators to administrative child abuse charges and criminal prosecution under RA 7610.",
            "Physical torture like kneeling on salt is classified as unlawful corporal punishment, never acceptable character training."
        ),
        "q_law24" to listOf(
            "Sixty days was the obsolete maternity leave duration under the old Labor Code before RA 11210 expanded it to 105 days.",
            "RA 11210 grants 105 days of full salary, not a 365-day double compensation benefit.",
            "Maternity leave cannot be reduced to 14 days nor tied to school vacation calendars.",
            "Republic Act 11210 provides 105 days of fully paid maternity leave for female employees, with an optional 30 days unpaid extension."
        ),
        "q_law25" to listOf(
            "SALN declarations must be submitted annually rather than once a decade upon promotion.",
            "Section 8 of Republic Act 6713 mandates all public officials and employees, including state teachers, to file their annual SALN on or before April 30.",
            "December 31 is the close of the calendar accounting year; the filing deadline is April 30 of the succeeding year.",
            "Public servants must file upon assumption, annually by April 30, and upon separation from service."
        )
    )
}
