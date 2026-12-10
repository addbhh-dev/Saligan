package com.example.data.content

import com.example.domain.model.Question
import com.example.domain.model.QuestionDifficulty

object GenEdQuestionsPart3 {
    val questions: List<Question> = listOf(
        // Subject 7: The Contemporary World (top_ge_contemp_world) — 15 items
        Question(
            id = "q_ge_cw01",
            domainId = "dom_gen_ed",
            topicId = "top_ge_contemp_world",
            stem = "Which two international financial institutions were established at the 1944 Bretton Woods Conference to stabilize global currencies and fund post-war reconstruction?",
            choices = listOf(
                "WTO and ASEAN",
                "International Monetary Fund (IMF) and the World Bank",
                "ADB and European Central Bank",
                "UNCTAD and OPEC"
            ),
            correctIndex = 1,
            rationale = "The 1944 Bretton Woods system created the IMF to oversee exchange rates/balance-of-payments stability and the IBRD (World Bank) for reconstruction and development.",
            difficulty = QuestionDifficulty.FOUNDATIONAL,
            referenceHint = "GE.7 Global Economy"
        ),
        Question(
            id = "q_ge_cw02",
            domainId = "dom_gen_ed",
            topicId = "top_ge_contemp_world",
            stem = "Which five Southeast Asian countries signed the 1967 Bangkok Declaration founding ASEAN?",
            choices = listOf(
                "Philippines, Vietnam, Thailand, Laos, Brunei",
                "Philippines, Indonesia, Malaysia, Singapore, Thailand",
                "Philippines, Japan, South Korea, Indonesia, Malaysia",
                "Indonesia, Myanmar, Cambodia, Thailand, Singapore"
            ),
            correctIndex = 1,
            rationale = "Indonesia, Malaysia, the Philippines, Singapore, and Thailand established ASEAN in Bangkok on August 8, 1967.",
            difficulty = QuestionDifficulty.FOUNDATIONAL,
            referenceHint = "GE.7 Regionalism"
        ),
        Question(
            id = "q_ge_cw03",
            domainId = "dom_gen_ed",
            topicId = "top_ge_contemp_world",
            stem = "In Manfred Steger's scholarship on globalization, 'globalism' refers primarily to:",
            choices = listOf(
                "The physical migration of ocean species",
                "An ideology endowing economic globalization with free-market values and norms",
                "Total elimination of nation-state borders",
                "Rejection of international trade treaties"
            ),
            correctIndex = 1,
            rationale = "Steger distinguishes globalization (the set of social processes) from globalism (the political-economic ideology promoting neoliberal integration).",
            difficulty = QuestionDifficulty.INTERMEDIATE,
            referenceHint = "GE.7 Theories of Globalization"
        ),
        Question(
            id = "q_ge_cw04",
            domainId = "dom_gen_ed",
            topicId = "top_ge_contemp_world",
            stem = "In Immanuel Wallerstein's World-Systems Theory, countries that supply cheap raw materials and low-wage labor to wealthy industrialized nations belong to the:",
            choices = listOf("Core", "Semi-periphery", "Periphery", "Hegemon"),
            correctIndex = 2,
            rationale = "Wallerstein divides the capitalist world economy into Core (high-tech, capital-intensive), Semi-periphery, and Periphery (raw materials/low-wage labor).",
            difficulty = QuestionDifficulty.INTERMEDIATE,
            referenceHint = "GE.7 Global Stratification"
        ),
        Question(
            id = "q_ge_cw05",
            domainId = "dom_gen_ed",
            topicId = "top_ge_contemp_world",
            stem = "How many United Nations Sustainable Development Goals (SDGs) comprise the 2030 Agenda for Sustainable Development?",
            choices = listOf("8", "12", "17", "25"),
            correctIndex = 2,
            rationale = "Adopted by all UN member states in 2015, the 2030 Agenda specifies 17 interconnected SDGs replacing the 8 Millennium Development Goals.",
            difficulty = QuestionDifficulty.FOUNDATIONAL,
            referenceHint = "GE.7 Sustainable Development"
        ),
        Question(
            id = "q_ge_cw06",
            domainId = "dom_gen_ed",
            topicId = "top_ge_contemp_world",
            stem = "Which UN principal organ carries primary responsibility for maintaining international peace and security and includes five permanent veto-wielding members?",
            choices = listOf("UN General Assembly", "UN Security Council", "International Court of Justice", "Economic and Social Council"),
            correctIndex = 1,
            rationale = "The UN Security Council (15 members, with P5: US, UK, France, Russia, China) holds binding enforcement authority over peace and sanctions.",
            difficulty = QuestionDifficulty.FOUNDATIONAL,
            referenceHint = "GE.7 Global Governance"
        ),
        Question(
            id = "q_ge_cw07",
            domainId = "dom_gen_ed",
            topicId = "top_ge_contemp_world",
            stem = "When global brands like Jollibee or McDonald's adapt their menu items to fit local Filipino tastes (e.g., McSpaghetti or Chickenjoy rice meals), this demonstrates:",
            choices = listOf("Cultural homogenization", "Glocalization", "Autarky", "Protectionism"),
            correctIndex = 1,
            rationale = "Glocalization blends global business or cultural products with local preferences and traditions.",
            difficulty = QuestionDifficulty.FOUNDATIONAL,
            referenceHint = "GE.7 Global Culture"
        ),
        Question(
            id = "q_ge_cw08",
            domainId = "dom_gen_ed",
            topicId = "top_ge_contemp_world",
            stem = "Which sociological concept describes Saskia Sassen's observation of hubs like New York, London, and Tokyo functioning as command centers for global finance and producer services?",
            choices = listOf("Megalopolis decline", "Global City", "Rural-urban continuum", "Rentier state"),
            correctIndex = 1,
            rationale = "Sassen coined 'Global City' to explain how major metropolitan hubs coordinate transnational capital, legal, and media networks.",
            difficulty = QuestionDifficulty.INTERMEDIATE,
            referenceHint = "GE.7 Global Cities"
        ),
        Question(
            id = "q_ge_cw09",
            domainId = "dom_gen_ed",
            topicId = "top_ge_contemp_world",
            stem = "A major challenge of large-scale Overseas Filipino Worker (OFW) labor migration—when skilled nurses and engineers leave local communities permanently—is:",
            choices = listOf("Import substitution", "Brain drain", "Demographic dividend", "Tariff escalation"),
            correctIndex = 1,
            rationale = "Brain drain occurs when highly trained professionals emigrate, creating domestic skill shortages despite valuable foreign remittances.",
            difficulty = QuestionDifficulty.FOUNDATIONAL,
            referenceHint = "GE.7 Global Migration"
        ),
        Question(
            id = "q_ge_cw10",
            domainId = "dom_gen_ed",
            topicId = "top_ge_contemp_world",
            stem = "Which international agreement adopted in 2015 commits nations to limit global average temperature rise well below 2°C above pre-industrial levels?",
            choices = listOf("Paris Agreement", "Maastricht Treaty", "Treaty of Westphalia", "Charter of San Francisco"),
            correctIndex = 0,
            rationale = "The 2015 Paris Climate Agreement sets nationally determined contributions (NDCs) aiming to keep warming under 2°C, pursuing 1.5°C.",
            difficulty = QuestionDifficulty.FOUNDATIONAL,
            referenceHint = "GE.7 Climate Governance"
        ),
        Question(
            id = "q_ge_cw11",
            domainId = "dom_gen_ed",
            topicId = "top_ge_contemp_world",
            stem = "What historical 1648 peace settlement is widely cited as the foundation of modern state sovereignty and non-interference in domestic affairs?",
            choices = listOf("Congress of Vienna", "Peace of Westphalia", "Treaty of Versailles", "Yalta Conference"),
            correctIndex = 1,
            rationale = "The 1648 Peace of Westphalia ended the Thirty Years' War and enshrined territorial state sovereignty.",
            difficulty = QuestionDifficulty.INTERMEDIATE,
            referenceHint = "GE.7 Interstate System"
        ),
        Question(
            id = "q_ge_cw12",
            domainId = "dom_gen_ed",
            topicId = "top_ge_contemp_world",
            stem = "The 2016 Arbitral Tribunal ruling under UNCLOS regarding the West Philippine Sea affirmed that:",
            choices = listOf(
                "Historic 'nine-dash line' claims override Exclusive Economic Zones",
                "The Philippines holds sovereign rights over resources within its 200-nautical-mile EEZ",
                "UNCLOS applies only to the Atlantic Ocean",
                "Artificial islands automatically generate 200-mile territorial seas"
            ),
            correctIndex = 1,
            rationale = "The Permanent Court of Arbitration ruled under UNCLOS that historic claims exceeding EEZ entitlements lacked legal basis and upheld Philippine EEZ rights.",
            difficulty = QuestionDifficulty.BOARD_CHALLENGE,
            referenceHint = "GE.7 International Law"
        ),
        Question(
            id = "q_ge_cw13",
            domainId = "dom_gen_ed",
            topicId = "top_ge_contemp_world",
            stem = "In demographic transition theory, a rapid drop in death rates while birth rates remain high characterizes which stage?",
            choices = listOf("Stage 1: Pre-industrial equilibrium", "Stage 2: Rapid population growth", "Stage 4: Low stationary", "Stage 5: Population contraction"),
            correctIndex = 1,
            rationale = "Stage 2 sees falling mortality due to sanitation and medicine while fertility stays high, producing rapid natural population increase.",
            difficulty = QuestionDifficulty.INTERMEDIATE,
            referenceHint = "GE.7 Global Demography"
        ),
        Question(
            id = "q_ge_cw14",
            domainId = "dom_gen_ed",
            topicId = "top_ge_contemp_world",
            stem = "Which organization succeeded the General Agreement on Tariffs and Trade (GATT) in 1995 to administer multilateral trade rules and resolve trade disputes?",
            choices = listOf("World Trade Organization (WTO)", "Asia-Pacific Economic Cooperation (APEC)", "OECD", "G20"),
            correctIndex = 0,
            rationale = "The Marrakesh Agreement established the WTO on January 1, 1995, building upon GATT's tariff frameworks with binding dispute settlement.",
            difficulty = QuestionDifficulty.FOUNDATIONAL,
            referenceHint = "GE.7 Global Trade"
        ),
        Question(
            id = "q_ge_cw15",
            domainId = "dom_gen_ed",
            topicId = "top_ge_contemp_world",
            stem = "What does 'global citizenship' require beyond holding a passport?",
            choices = listOf(
                "Renouncing one's national identity completely",
                "Recognizing shared human rights, cross-cultural empathy, and planetary responsibility",
                "Working exclusively for multinational banks",
                "Avoiding local community politics"
            ),
            correctIndex = 1,
            rationale = "Global citizenship combines local civic commitment with ethical awareness of global interdependence, human dignity, and sustainability.",
            difficulty = QuestionDifficulty.FOUNDATIONAL,
            referenceHint = "GE.7 Global Citizenship"
        ),

        // Subject 8: Ethics & Values Education (top_ge_ethics) — 15 items
        Question(
            id = "q_ge_eth01",
            domainId = "dom_gen_ed",
            topicId = "top_ge_ethics",
            stem = "Why is an involuntary reflex—such as blinking when dust hits the eye—NOT judged morally in ethics?",
            choices = listOf(
                "It is a human act done with full deliberation",
                "It is an act of man lacking knowledge, freedom, and voluntariness",
                "It violates utilitarian rules",
                "It always produces positive consequences"
            ),
            correctIndex = 1,
            rationale = "Classical ethics distinguishes 'human acts' (deliberate, free, and accountable) from 'acts of man' (involuntary physiological processes).",
            difficulty = QuestionDifficulty.FOUNDATIONAL,
            referenceHint = "GE.8 Foundations of Ethics"
        ),
        Question(
            id = "q_ge_eth02",
            domainId = "dom_gen_ed",
            topicId = "top_ge_ethics",
            stem = "According to Aristotle's Nicomachean Ethics, moral virtue (such as courage) is cultivated as a habit lying at the:",
            choices = listOf(
                "Extreme of self-denial",
                "Golden Mean between deficiency and excess",
                "Pursuit of maximum material pleasure",
                "Blind obedience to statutory penalties"
            ),
            correctIndex = 1,
            rationale = "Aristotle taught that virtue is the rational mean between two vices—for example, courage lies between cowardice and recklessness.",
            difficulty = QuestionDifficulty.FOUNDATIONAL,
            referenceHint = "GE.8 Virtue Ethics"
        ),
        Question(
            id = "q_ge_eth03",
            domainId = "dom_gen_ed",
            topicId = "top_ge_ethics",
            stem = "Immanuel Kant's Categorical Imperative instructs moral agents to act only on maxims that:",
            choices = listOf(
                "Maximize personal profit when undetected",
                "Can be willed as a universal law while treating humanity always as an end, never merely as a means",
                "Satisfy immediate emotional desires",
                "Favor one's close friends over strangers"
            ),
            correctIndex = 1,
            rationale = "Kant's deontology anchors morality in universalizable duty and absolute respect for rational human dignity.",
            difficulty = QuestionDifficulty.INTERMEDIATE,
            referenceHint = "GE.8 Deontology"
        ),
        Question(
            id = "q_ge_eth04",
            domainId = "dom_gen_ed",
            topicId = "top_ge_ethics",
            stem = "Which normative theory judges an action right if it produces the greatest happiness (or net benefit) for the greatest number of people?",
            choices = listOf("Divine command theory", "Utilitarianism", "Ethical egoism", "Moral relativism"),
            correctIndex = 1,
            rationale = "Utilitarianism (Jeremy Bentham and John Stuart Mill) evaluates actions by their overall consequences for collective well-being.",
            difficulty = QuestionDifficulty.FOUNDATIONAL,
            referenceHint = "GE.8 Consequentialism"
        ),
        Question(
            id = "q_ge_eth05",
            domainId = "dom_gen_ed",
            topicId = "top_ge_ethics",
            stem = "In Lawrence Kohlberg's theory of moral development, a citizen who obeys traffic laws solely to avoid paying a fine is reasoning at which stage?",
            choices = listOf(
                "Pre-conventional (punishment and obedience)",
                "Conventional (social order and law)",
                "Post-conventional (social contract)",
                "Universal ethical principle"
            ),
            correctIndex = 0,
            rationale = "Pre-conventional reasoning focuses on avoiding punishment or gaining direct personal reward rather than internalizing societal norms.",
            difficulty = QuestionDifficulty.FOUNDATIONAL,
            referenceHint = "GE.8 Moral Development"
        ),
        Question(
            id = "q_ge_eth06",
            domainId = "dom_gen_ed",
            topicId = "top_ge_ethics",
            stem = "What distinguishes cultural relativism from moral absolutism?",
            choices = listOf(
                "Cultural relativism holds that moral judgments are shaped by cultural contexts rather than a single universal code",
                "Cultural relativism bans all cross-cultural dialogue",
                "Moral absolutism denies human rights",
                "Both claim truth changes arbitrarily every hour"
            ),
            correctIndex = 0,
            rationale = "Cultural relativism observes that moral practices vary across societies, though extreme ethical relativism struggles to critique universal human rights abuses.",
            difficulty = QuestionDifficulty.INTERMEDIATE,
            referenceHint = "GE.8 Culture & Ethics"
        ),
        Question(
            id = "q_ge_eth07",
            domainId = "dom_gen_ed",
            topicId = "top_ge_ethics",
            stem = "In St. Thomas Aquinas's Natural Law ethics, what is the first and foundational precept of practical reason?",
            choices = listOf(
                "Maximize state tax revenue",
                "Good is to be done and pursued, and evil is to be avoided",
                "Every custom is equally valid",
                "Pleasure alone defines the good"
            ),
            correctIndex = 1,
            rationale = "Aquinas grounded Natural Law in human reason grasping the synderesis rule: pursue good and avoid evil.",
            difficulty = QuestionDifficulty.INTERMEDIATE,
            referenceHint = "GE.8 Natural Law"
        ),
        Question(
            id = "q_ge_eth08",
            domainId = "dom_gen_ed",
            topicId = "top_ge_ethics",
            stem = "In John Rawls's 'A Theory of Justice,' deciding fair social rules behind a 'Veil of Ignorance' ensures that policymakers:",
            choices = listOf(
                "Favor the wealthiest class intentionally",
                "Design impartial institutions without knowing their own future wealth, gender, or status",
                "Ignore the needs of the least advantaged",
                "Abolish all personal liberties"
            ),
            correctIndex = 1,
            rationale = "Rawls's Veil of Ignorance promotes justice as fairness because decision-makers protect even the most vulnerable position they might occupy.",
            difficulty = QuestionDifficulty.BOARD_CHALLENGE,
            referenceHint = "GE.8 Justice & Fairness"
        ),
        Question(
            id = "q_ge_eth09",
            domainId = "dom_gen_ed",
            topicId = "top_ge_ethics",
            stem = "Which Filipino value reflects deep inner sensitivity to others' dignity and mutual empathy—sometimes misinterpreted as mere conformity?",
            choices = listOf("Pakikipagkapwa / Pakikiramdam", "Ningas-kugon", "Mañana habit", "Crab mentality"),
            correctIndex = 0,
            rationale = "Virgilio Enriquez showed that Pakikiramdam (shared inner perception) and Pakikipagkapwa express relational care and respect for shared humanity.",
            difficulty = QuestionDifficulty.FOUNDATIONAL,
            referenceHint = "GE.8 Filipino Values"
        ),
        Question(
            id = "q_ge_eth10",
            domainId = "dom_gen_ed",
            topicId = "top_ge_ethics",
            stem = "When two valid moral duties collide—for example, keeping a friend's secret versus protecting an innocent person from serious harm—you face a:",
            choices = listOf("Legal loophole", "Moral dilemma", "Hedonistic paradox", "Logical tautology"),
            correctIndex = 1,
            rationale = "A moral dilemma occurs when an agent must choose between two conflicting ethical obligations where fulfilling one overrides the other.",
            difficulty = QuestionDifficulty.FOUNDATIONAL,
            referenceHint = "GE.8 Moral Reasoning"
        ),
        Question(
            id = "q_ge_eth11",
            domainId = "dom_gen_ed",
            topicId = "top_ge_ethics",
            stem = "Under the principle of Double Effect, a foreseen harmful side effect may be morally permissible only if:",
            choices = listOf(
                "The evil effect is directly intended as the means to the good",
                "The act itself is morally good or neutral, only the good effect is intended, and there is a proportionately grave reason",
                "No one ever discovers the side effect",
                "Profit outweighs safety"
            ),
            correctIndex = 1,
            rationale = "The Principle of Double Effect permits an action with both good and bad effects only when the good is intended, the bad is not the means to the good, and proportion holds.",
            difficulty = QuestionDifficulty.BOARD_CHALLENGE,
            referenceHint = "GE.8 Applied Ethics"
        ),
        Question(
            id = "q_ge_eth12",
            domainId = "dom_gen_ed",
            topicId = "top_ge_ethics",
            stem = "Which type of conscience accurately judges right from wrong based on sound moral principles and verified facts?",
            choices = listOf("Lax conscience", "Scrupulous conscience", "True/correct conscience", "Callous conscience"),
            correctIndex = 2,
            rationale = "A true (or correct) conscience arrives at sound moral judgments aligned with objective reason and evidence.",
            difficulty = QuestionDifficulty.FOUNDATIONAL,
            referenceHint = "GE.8 Conscience"
        ),
        Question(
            id = "q_ge_eth13",
            domainId = "dom_gen_ed",
            topicId = "top_ge_ethics",
            stem = "Why do professional teachers avoid accepting expensive gifts from parents in exchange for higher grades?",
            choices = listOf(
                "It creates a conflict of interest compromising fairness and integrity",
                "Gifts are always illegal in all social settings",
                "Students dislike holiday celebrations",
                "Grades are assigned randomly"
            ),
            correctIndex = 0,
            rationale = "Academic integrity and the Code of Ethics prohibit bribery or favors that bias fair student evaluation.",
            difficulty = QuestionDifficulty.FOUNDATIONAL,
            referenceHint = "GE.8 Professional Ethics"
        ),
        Question(
            id = "q_ge_eth14",
            domainId = "dom_gen_ed",
            topicId = "top_ge_ethics",
            stem = "In Carol Gilligan's feminist critique of Kohlberg, the 'Ethics of Care' emphasizes:",
            choices = listOf(
                "Abstract impartiality divorced from relationships",
                "Responsiveness, empathy, and sustaining human relationships and responsibilities",
                "Strict retributive punishment",
                "Market competition"
            ),
            correctIndex = 1,
            rationale = "Gilligan highlighted an Ethics of Care grounded in interpersonal responsibility, attentiveness, and compassion alongside rights-based justice.",
            difficulty = QuestionDifficulty.INTERMEDIATE,
            referenceHint = "GE.8 Care Ethics"
        ),
        Question(
            id = "q_ge_eth15",
            domainId = "dom_gen_ed",
            topicId = "top_ge_ethics",
            stem = "Practicing 'Eudaimonia' in Aristotelian ethics means living a life of:",
            choices = listOf(
                "Fleeting sensory amusement",
                "Human flourishing achieved through rational excellence and moral virtue",
                "Social isolation",
                "Unquestioning fatalism"
            ),
            correctIndex = 1,
            rationale = "Eudaimonia refers to deep flourishing and fulfillment realized by exercising reason and virtues across a complete life.",
            difficulty = QuestionDifficulty.INTERMEDIATE,
            referenceHint = "GE.8 Virtue Ethics"
        ),

        // Subject 9: Understanding the Self (top_ge_self) — 15 items
        Question(
            id = "q_ge_slf01",
            domainId = "dom_gen_ed",
            topicId = "top_ge_self",
            stem = "Which sociologist coined the 'Looking-Glass Self,' proposing that we form our self-concept by imagining how others perceive and judge us?",
            choices = listOf("Charles Horton Cooley", "Sigmund Freud", "John Locke", "B.F. Skinner"),
            correctIndex = 0,
            rationale = "Cooley's Looking-Glass Self states that self-image grows from imagining our appearance to others, imagining their judgment, and feeling pride or shame.",
            difficulty = QuestionDifficulty.FOUNDATIONAL,
            referenceHint = "GE.9 Sociological Self"
        ),
        Question(
            id = "q_ge_slf02",
            domainId = "dom_gen_ed",
            topicId = "top_ge_self",
            stem = "In Rene Descartes's philosophical inquiry ('Cogito, ergo sum'), what forms the primary proof of the self's existence?",
            choices = listOf("Sensory illusions", "The act of thinking and doubting", "Political citizenship", "Physical height"),
            correctIndex = 1,
            rationale = "Descartes argued that even if the senses deceive us, the very act of doubting proves the existence of a thinking mind ('I think, therefore I am').",
            difficulty = QuestionDifficulty.FOUNDATIONAL,
            referenceHint = "GE.9 Philosophical Self"
        ),
        Question(
            id = "q_ge_slf03",
            domainId = "dom_gen_ed",
            topicId = "top_ge_self",
            stem = "Which humanist psychologist emphasized that psychological health grows when a person's 'Real Self' aligns closely with their 'Ideal Self' (congruence)?",
            choices = listOf("Carl Rogers", "Ivan Pavlov", "John Watson", "Raymond Cattell"),
            correctIndex = 0,
            rationale = "Carl Rogers's person-centered theory links congruence between real self and ideal self—nurtured by unconditional positive regard—to well-being.",
            difficulty = QuestionDifficulty.FOUNDATIONAL,
            referenceHint = "GE.9 Psychological Self"
        ),
        Question(
            id = "q_ge_slf04",
            domainId = "dom_gen_ed",
            topicId = "top_ge_self",
            stem = "According to George Herbert Mead, which aspect of the self represents the spontaneous, creative, unsocialized agent before internalizing social expectations?",
            choices = listOf("The 'Me'", "The 'I'", "The Superego", "The Persona"),
            correctIndex = 1,
            rationale = "Mead distinguished the 'Me' (the internalized generalized other and social expectations) from the 'I' (the active, spontaneous response of the self).",
            difficulty = QuestionDifficulty.INTERMEDIATE,
            referenceHint = "GE.9 Symbolic Interactionism"
        ),
        Question(
            id = "q_ge_slf05",
            domainId = "dom_gen_ed",
            topicId = "top_ge_self",
            stem = "In Albert Bandura's social cognitive theory, a learner's confidence in their capacity to organize and execute actions needed to succeed on the BLEPT is called:",
            choices = listOf("Self-efficacy", "Learned helplessness", "Displacement", "Conformity"),
            correctIndex = 0,
            rationale = "Self-efficacy measures task-specific belief in one's capability to achieve goals, boosting persistence and resilience.",
            difficulty = QuestionDifficulty.FOUNDATIONAL,
            referenceHint = "GE.9 Agentic Self"
        ),
        Question(
            id = "q_ge_slf06",
            domainId = "dom_gen_ed",
            topicId = "top_ge_self",
            stem = "Which Filipino psychologist founded Sikolohiyang Pilipino and identified 'Kapwa' (shared identity with others) as the core of Filipino personhood?",
            choices = listOf("Virgilio Enriquez", "Jose Rizal", "Alfredo Lagmay", "Prospero Covar"),
            correctIndex = 0,
            rationale = "Dr. Virgilio Enriquez pioneered Sikolohiyang Pilipino, framing Kapwa as recognizing one's shared inner self with others rather than mere external politeness.",
            difficulty = QuestionDifficulty.FOUNDATIONAL,
            referenceHint = "GE.9 Filipino Psychology"
        ),
        Question(
            id = "q_ge_slf07",
            domainId = "dom_gen_ed",
            topicId = "top_ge_self",
            stem = "In Sigmund Freud's structural model of the psyche, which component mediates realistically between primitive Id impulses and moral Superego standards?",
            choices = listOf("Ego", "Libido", "Archetype", "Collective unconscious"),
            correctIndex = 0,
            rationale = "The Ego operates on the reality principle, balancing the Id's pleasure urges against the Superego's conscience and social constraints.",
            difficulty = QuestionDifficulty.FOUNDATIONAL,
            referenceHint = "GE.9 Psychodynamic Theory"
        ),
        Question(
            id = "q_ge_slf08",
            domainId = "dom_gen_ed",
            topicId = "top_ge_self",
            stem = "Why did philosopher David Hume compare the mind to a 'theater' or 'bundle of perceptions'?",
            choices = listOf(
                "He believed the self is an unchanging immortal substance",
                "He argued we only observe shifting impressions and ideas rather than a permanent, fixed 'self'",
                "He wanted everyone to become stage actors",
                "He rejected all empirical observation"
            ),
            correctIndex = 1,
            rationale = "Empiricist David Hume contended that introspection reveals only a stream of fleeting perceptions, not an unchanging underlying self.",
            difficulty = QuestionDifficulty.INTERMEDIATE,
            referenceHint = "GE.9 Philosophy of Self"
        ),
        Question(
            id = "q_ge_slf09",
            domainId = "dom_gen_ed",
            topicId = "top_ge_self",
            stem = "Practicing 'metacognition' while studying for a licensure exam involves:",
            choices = listOf(
                "Rereading notes passively for ten hours",
                "Planning study strategies, monitoring what you understand or miss, and adjusting your review approach",
                "Memorizing only page numbers",
                "Ignoring practice test rationales"
            ),
            correctIndex = 1,
            rationale = "Metacognition ('thinking about one's own thinking') pairs self-awareness of knowledge gaps with active self-regulation.",
            difficulty = QuestionDifficulty.FOUNDATIONAL,
            referenceHint = "GE.9 Managing the Self"
        ),
        Question(
            id = "q_ge_slf10",
            domainId = "dom_gen_ed",
            topicId = "top_ge_self",
            stem = "In Carol Dweck's research, a student who views academic setbacks as signals to refine effort and strategy holds a:",
            choices = listOf("Fixed mindset", "Growth mindset", "Fatalistic worldview", "External locus of control"),
            correctIndex = 1,
            rationale = "A growth mindset treats intelligence and skill as malleable through deliberate effort, feedback, and effective strategies.",
            difficulty = QuestionDifficulty.FOUNDATIONAL,
            referenceHint = "GE.9 Learning & Self"
        ),
        Question(
            id = "q_ge_slf11",
            domainId = "dom_gen_ed",
            topicId = "top_ge_self",
            stem = "In William James's theory of the self, the 'Material Self' encompasses:",
            choices = listOf(
                "Only abstract moral beliefs",
                "One's body, clothing, home, and cherished personal possessions tied to identity",
                "Anonymous social media followers",
                "Pure transcendental logic"
            ),
            correctIndex = 1,
            rationale = "William James divided the empirical 'Me' into Material Self (body, family, home, possessions), Social Self, and Spiritual Self.",
            difficulty = QuestionDifficulty.FOUNDATIONAL,
            referenceHint = "GE.9 Material Self"
        ),
        Question(
            id = "q_ge_slf12",
            domainId = "dom_gen_ed",
            topicId = "top_ge_self",
            stem = "Which term describes the curated version of identity individuals project selectively across social media platforms (Russell Belk / Erving Goffman)?",
            choices = listOf("Digital / Extended Self", "Biological Determinism", "Animism", "Egalitarianism"),
            correctIndex = 0,
            rationale = "The Digital Self reflects Goffman's dramaturgical front-stage presentation and Belk's extended self across online profiles and artifacts.",
            difficulty = QuestionDifficulty.FOUNDATIONAL,
            referenceHint = "GE.9 Digital Self"
        ),
        Question(
            id = "q_ge_slf13",
            domainId = "dom_gen_ed",
            topicId = "top_ge_self",
            stem = "Viktor Frankl's 'Man's Search for Meaning' argues in Logotherapy that humans are fundamentally motivated by:",
            choices = listOf("The will to power", "The will to meaning and purpose", "Biological homeostasis alone", "Monetary accumulation"),
            correctIndex = 1,
            rationale = "Frankl observed that finding concrete meaning in work, love, or courageous attitude toward unavoidable suffering sustains human resilience.",
            difficulty = QuestionDifficulty.INTERMEDIATE,
            referenceHint = "GE.9 Spiritual Self"
        ),
        Question(
            id = "q_ge_slf14",
            domainId = "dom_gen_ed",
            topicId = "top_ge_self",
            stem = "According to Richard Lazarus and Susan Folkman, evaluating whether you have enough coping resources to handle a stressful board exam is called:",
            choices = listOf("Primary appraisal", "Secondary appraisal", "Sensory adaptation", "Habituation"),
            correctIndex = 1,
            rationale = "Primary appraisal assesses a stressor's threat/relevance; secondary appraisal evaluates available coping strategies and resources.",
            difficulty = QuestionDifficulty.BOARD_CHALLENGE,
            referenceHint = "GE.9 Stress & Coping"
        ),
        Question(
            id = "q_ge_slf15",
            domainId = "dom_gen_ed",
            topicId = "top_ge_self",
            stem = "How do Eastern (e.g., Confucian/Taoist) concepts of the self typically differ from Western individualistic perspectives?",
            choices = listOf(
                "Eastern traditions emphasize relational harmony, interdependence, and collective roles",
                "Eastern traditions deny family obligations",
                "Western perspectives forbid personal autonomy",
                "Eastern traditions focus exclusively on legal contracts"
            ),
            correctIndex = 0,
            rationale = "Collectivist Eastern traditions situate the self within harmonious social roles, family duties, and cosmic interdependence.",
            difficulty = QuestionDifficulty.FOUNDATIONAL,
            referenceHint = "GE.9 Eastern & Western Self"
        ),

        // Subject 10: Art Appreciation & Life of Rizal (top_ge_art_rizal) — 15 items
        Question(
            id = "q_ge_art01",
            domainId = "dom_gen_ed",
            topicId = "top_ge_art_rizal",
            stem = "Which 1956 law authored by Sen. Claro M. Recto and Sen. Jose P. Laurel mandates all Philippine schools, colleges, and universities to teach courses on the life and works of Jose Rizal?",
            choices = listOf("RA 1425 (Rizal Law)", "RA 7836", "RA 9155", "RA 10533"),
            correctIndex = 0,
            rationale = "Republic Act No. 1425, enacted June 12, 1956, requires the study of Rizal's life, 'Noli Me Tangere,' and 'El Filibusterismo' to nurture nationalism.",
            difficulty = QuestionDifficulty.FOUNDATIONAL,
            referenceHint = "GE.10 Rizal Law"
        ),
        Question(
            id = "q_ge_art02",
            domainId = "dom_gen_ed",
            topicId = "top_ge_art_rizal",
            stem = "Which monumental 1884 canvas by Juan Luna won a First Gold Medal at the Exposición Nacional de Bellas Artes in Madrid?",
            choices = listOf("Las Virgenes Cristianas Expuestas al Populacho", "Spoliarium", "Planting Rice", "The Parisian Life"),
            correctIndex = 1,
            rationale = "Juan Luna's 'Spoliarium' won gold while Felix Resurreccion Hidalgo's 'Christian Virgins Exposed to the Populace' won silver in Madrid in 1884.",
            difficulty = QuestionDifficulty.FOUNDATIONAL,
            referenceHint = "GE.10 Philippine Visual Art"
        ),
        Question(
            id = "q_ge_art03",
            domainId = "dom_gen_ed",
            topicId = "top_ge_art_rizal",
            stem = "In Rizal's essay 'The Indolence of the Filipinos' (Sobre la Indolencia de los Filipinos), what did he argue was the root cause of apparent Filipino sluggishness under Spain?",
            choices = listOf(
                "Inherent genetic inferiority",
                "Colonial abuses, forced labor (polo), trade monopolies, and lack of incentives for farmers",
                "Tropical rainfall alone",
                "Excessive formal schooling"
            ),
            correctIndex = 1,
            rationale = "Rizal countered Spanish stereotypes with historical evidence showing pre-colonial Filipinos were industrious until colonial exploitation destroyed incentives.",
            difficulty = QuestionDifficulty.INTERMEDIATE,
            referenceHint = "GE.10 Rizal's Essays"
        ),
        Question(
            id = "q_ge_art04",
            domainId = "dom_gen_ed",
            topicId = "top_ge_art_rizal",
            stem = "Which Filipino National Artist in Painting is celebrated for luminous rural landscapes and golden sunlight scenes such as 'Planting Rice'?",
            choices = listOf("Fernando Amorsolo", "Vicente Manansala", "Benedicto Cabrera", "Napoleon Abueva"),
            correctIndex = 0,
            rationale = "Fernando Amorsolo, the first Philippine National Artist (1972), mastered chiaroscuro backlighting in idyllic countryside scenes.",
            difficulty = QuestionDifficulty.FOUNDATIONAL,
            referenceHint = "GE.10 Philippine Art"
        ),
        Question(
            id = "q_ge_art05",
            domainId = "dom_gen_ed",
            topicId = "top_ge_art_rizal",
            stem = "Which principle of art design refers to the focal point that draws the viewer's eye first through contrast in size, color, or placement?",
            choices = listOf("Emphasis", "Radial symmetry", "Hatching", "Perspective"),
            correctIndex = 0,
            rationale = "Emphasis creates visual hierarchy by highlighting a dominant center of interest within a composition.",
            difficulty = QuestionDifficulty.FOUNDATIONAL,
            referenceHint = "GE.10 Principles of Design"
        ),
        Question(
            id = "q_ge_art06",
            domainId = "dom_gen_ed",
            topicId = "top_ge_art_rizal",
            stem = "Why did Jose Rizal annotate Antonio de Morga's 1609 book 'Sucesos de las Islas Filipinas' while in London?",
            choices = listOf(
                "To translate Spanish poetry into German",
                "To demonstrate that Filipinos had a vibrant civilization, trade, and governance even before Spanish conquest",
                "To support friar land ownership",
                "To criticize pre-colonial weaving"
            ),
            correctIndex = 1,
            rationale = "Rizal republished and annotated Morga's 1609 chronicle so Filipinos could reclaim pride in their pre-colonial history and identity.",
            difficulty = QuestionDifficulty.INTERMEDIATE,
            referenceHint = "GE.10 Rizal's Scholarship"
        ),
        Question(
            id = "q_ge_art07",
            domainId = "dom_gen_ed",
            topicId = "top_ge_art_rizal",
            stem = "Who is recognized as the 'Father of Modern Philippine Sculpture' and creator of the UP Oblation's successor modernist works like the 'Transfiguration' at Eternal Gardens?",
            choices = listOf("Guillermo Tolentino", "Napoleon Abueva", "Eduardo Castrillo", "Jose Joya"),
            correctIndex = 1,
            rationale = "Napoleon Abueva pioneered modern sculpture in wood, metal, and stone; Guillermo Tolentino sculpted the classical Bonifacio Monument and UP Oblation.",
            difficulty = QuestionDifficulty.INTERMEDIATE,
            referenceHint = "GE.10 Philippine Sculpture"
        ),
        Question(
            id = "q_ge_art08",
            domainId = "dom_gen_ed",
            topicId = "top_ge_art_rizal",
            stem = "During his four-year exile in Dapitan (1892–1896), how did Jose Rizal serve the local community?",
            choices = listOf(
                "By abandoning medical practice",
                "By founding a school for boys, building a clean water system, practicing ophthalmology, and advancing farming",
                "By leading a naval blockade of Zamboanga",
                "By joining the Spanish Cortes"
            ),
            correctIndex = 1,
            rationale = "Rizal turned his Dapitan exile into a model of civic development: he treated patients free of charge, engineered a waterworks system, and taught youth.",
            difficulty = QuestionDifficulty.FOUNDATIONAL,
            referenceHint = "GE.10 Life of Rizal"
        ),
        Question(
            id = "q_ge_art09",
            domainId = "dom_gen_ed",
            topicId = "top_ge_art_rizal",
            stem = "In color theory, pairs located directly opposite one another on the color wheel (such as blue and orange or red and green) are called:",
            choices = listOf("Analogous colors", "Complementary colors", "Monochromatic tones", "Achromatic neutrals"),
            correctIndex = 1,
            rationale = "Complementary colors sit opposite each other on the color wheel and create maximum visual contrast when placed side by side.",
            difficulty = QuestionDifficulty.FOUNDATIONAL,
            referenceHint = "GE.10 Elements of Art"
        ),
        Question(
            id = "q_ge_art10",
            domainId = "dom_gen_ed",
            topicId = "top_ge_art_rizal",
            stem = "Which civic organization did Jose Rizal establish in Tondo on July 3, 1892 to unite Filipinos for peaceful mutual aid, education, and economic self-reliance?",
            choices = listOf("Katipunan", "La Liga Filipina", "Circulo Hispano-Filipino", "Indios Bravos"),
            correctIndex = 1,
            rationale = "Rizal founded La Liga Filipina shortly after returning to Manila in 1892; his arrest three days later prompted Bonifacio to launch the Katipunan.",
            difficulty = QuestionDifficulty.FOUNDATIONAL,
            referenceHint = "GE.10 Life of Rizal"
        ),
        Question(
            id = "q_ge_art11",
            domainId = "dom_gen_ed",
            topicId = "top_ge_art_rizal",
            stem = "What indigenous Cordilleran gong ensemble and UNESCO-recognized Maranao percussion instrument exemplify pre-colonial Philippine musical heritage?",
            choices = listOf("Harpsichord and cello", "Gangsa (Cordillera) and Kulintang (Mindanao)", "Tuba and trumpet", "Pipe organ and harp"),
            correctIndex = 1,
            rationale = "Flat bronze gongs (gangsa) in Northern Luzon and bossed bronze gong rows (kulintang) in Mindanao showcase rich Philippine percussion traditions.",
            difficulty = QuestionDifficulty.FOUNDATIONAL,
            referenceHint = "GE.10 Indigenous Music"
        ),
        Question(
            id = "q_ge_art12",
            domainId = "dom_gen_ed",
            topicId = "top_ge_art_rizal",
            stem = "In 'El Filibusterismo,' why does Simoun's violent plot ultimately fail in the eyes of Padre Florentino?",
            choices = listOf(
                "Simoun used insufficient gunpowder",
                "Hate and corruption cannot regenerate a nation; true freedom requires moral virtue and sacrifice for the common good",
                "Basilio betrayed Simoun to foreign pirates",
                "Padre Florentino supported colonial tyranny"
            ),
            correctIndex = 1,
            rationale = "Padre Florentino tells the dying Simoun that unjust means driven by personal vengeance corrupt liberation, calling instead on virtuous youth.",
            difficulty = QuestionDifficulty.INTERMEDIATE,
            referenceHint = "GE.10 Rizal's Novels"
        ),
        Question(
            id = "q_ge_art13",
            domainId = "dom_gen_ed",
            topicId = "top_ge_art_rizal",
            stem = "Which Filipino cubist painter developed 'transparent cubism' depicting market vendors, Jeepneys, and Madonna of the Slums?",
            choices = listOf("Vicente Manansala", "Carlos 'Botong' Francisco", "Cesar Legaspi", "Hernando R. Ocampo"),
            correctIndex = 0,
            rationale = "National Artist Vicente Manansala created transparent cubism, layering translucent planes over everyday Filipino scenes.",
            difficulty = QuestionDifficulty.INTERMEDIATE,
            referenceHint = "GE.10 Modern PH Art"
        ),
        Question(
            id = "q_ge_art14",
            domainId = "dom_gen_ed",
            topicId = "top_ge_art_rizal",
            stem = "In 'Mi Ultimo Adios' (My Last Farewell), written hours before his execution on December 30, 1896, Rizal expressed what central sentiment?",
            choices = listOf(
                "Bitter regret for studying medicine",
                "Serene love for the Philippines and hope that future generations will cherish freedom",
                "Appeals to Spain to restore censorship",
                "Desire to flee to Hong Kong"
            ),
            correctIndex = 1,
            rationale = "Hidden inside an alcohol stove (cocinilla), Rizal's farewell poem calmly offered his life for his beloved country's dawn.",
            difficulty = QuestionDifficulty.FOUNDATIONAL,
            referenceHint = "GE.10 Rizal's Poetry"
        ),
        Question(
            id = "q_ge_art15",
            domainId = "dom_gen_ed",
            topicId = "top_ge_art_rizal",
            stem = "Which T'boli traditional woven abaca textile from South Cotabato derives its intricate geometric patterns from sacred dreams bestowed by Fu Dalu?",
            choices = listOf("Inabel", "T'nalak", "Piña-seda", "Hablon"),
            correctIndex = 1,
            rationale = "T'nalak is handwoven from dyed abaca fibers by T'boli dreamweavers such as Gawad sa Manlilikha ng Bayan Lang Dulay.",
            difficulty = QuestionDifficulty.INTERMEDIATE,
            referenceHint = "GE.10 Traditional Crafts"
        )
    )
}
