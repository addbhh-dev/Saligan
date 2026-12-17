package com.example.data.content

import com.example.domain.model.CognitiveLevel
import com.example.domain.model.Question
import com.example.domain.model.QuestionDifficulty

object GenEdQuestionsPart3 {
    val questions: List<Question> = listOf(
        // Subject 7: The Contemporary World (top_ge_contemp_world) — 15 items
        Question(
            id = "q_ge_cw01",
            domainId = "dom_ge_c",
            topicId = "top_ge_contemp_world",
            stem = "Which two international financial institutions were established at the 1944 Bretton Woods Conference to stabilize global currencies and fund post-war reconstruction?",
            choices = listOf(
                "WTO and ASEAN Secretariat",
                "IMF and the World Bank",
                "ADB and European Central Bank",
                "UNCTAD and OPEC Cartel"
            ),
            correctIndex = 1,
            rationale = "The 1944 Bretton Woods system created the IMF to oversee exchange rates/balance-of-payments stability and the IBRD (World Bank) for reconstruction and development.",
            difficulty = QuestionDifficulty.BOARD_CHALLENGE,
            referenceHint = "GE.7 Global Economy",
            competencyCode = "GE-CW-01",
            cognitiveLevel = CognitiveLevel.CREATE,
            itemType = "Direct Question"
        ),
        Question(
            id = "q_ge_cw02",
            domainId = "dom_ge_c",
            topicId = "top_ge_contemp_world",
            stem = "Which five Southeast Asian countries signed the 1967 Bangkok Declaration founding ASEAN?",
            choices = listOf(
                "Philippines, Japan, South Korea, Indonesia, Malaysia",
                "Philippines, Indonesia, Malaysia, Singapore, Thailand",
                "Indonesia, Myanmar, Cambodia, Thailand, Singapore",
                "Philippines, Vietnam, Thailand, Laos, Brunei"
            ),
            correctIndex = 1,
            rationale = "Indonesia, Malaysia, the Philippines, Singapore, and Thailand established ASEAN in Bangkok on August 8, 1967.",
            difficulty = QuestionDifficulty.INTERMEDIATE,
            referenceHint = "GE.7 Regionalism",
            competencyCode = "GE-CW-02",
            cognitiveLevel = CognitiveLevel.APPLY,
            itemType = "Direct Question"
        ),
        Question(
            id = "q_ge_cw03",
            domainId = "dom_ge_c",
            topicId = "top_ge_contemp_world",
            stem = "In Manfred Steger's scholarship on globalization, 'globalism' refers primarily to:",
            choices = listOf(
                "Immediate elimination of nation-state borders",
                "The physical migration of ocean species",
                "An ideology linking global trade to free markets",
                "Rejection of multilateral commercial treaties"
            ),
            correctIndex = 2,
            rationale = "Steger distinguishes globalization (the set of social processes) from globalism (the political-economic ideology promoting neoliberal integration).",
            difficulty = QuestionDifficulty.FOUNDATIONAL,
            referenceHint = "GE.7 Theories of Globalization",
            competencyCode = "GE-CW-03",
            cognitiveLevel = CognitiveLevel.REMEMBER,
            itemType = "Incomplete Statement"
        ),
        Question(
            id = "q_ge_cw04",
            domainId = "dom_ge_c",
            topicId = "top_ge_contemp_world",
            stem = "In Immanuel Wallerstein's World-Systems Theory, countries that supply cheap raw materials and low-wage labor to wealthy industrialized nations belong to the:",
            choices = listOf(
                "Global hegemon",
                "Semi-periphery",
                "Core nation",
                "Periphery state"
            ),
            correctIndex = 3,
            rationale = "Wallerstein divides the capitalist world economy into Core (high-tech, capital-intensive), Semi-periphery, and Periphery (raw materials/low-wage labor).",
            difficulty = QuestionDifficulty.INTERMEDIATE,
            referenceHint = "GE.7 Global Stratification",
            competencyCode = "GE-CW-04",
            cognitiveLevel = CognitiveLevel.REMEMBER,
            itemType = "Incomplete Statement"
        ),
        Question(
            id = "q_ge_cw05",
            domainId = "dom_ge_c",
            topicId = "top_ge_contemp_world",
            stem = "How many United Nations Sustainable Development Goals (SDGs) comprise the 2030 Agenda for Sustainable Development?",
            choices = listOf(
                "25",
                "17",
                "12",
                "8"
            ),
            correctIndex = 1,
            rationale = "Adopted by all UN member states in 2015, the 2030 Agenda specifies 17 interconnected SDGs replacing the 8 Millennium Development Goals.",
            difficulty = QuestionDifficulty.FOUNDATIONAL,
            referenceHint = "GE.7 Sustainable Development",
            competencyCode = "GE-CW-05",
            cognitiveLevel = CognitiveLevel.REMEMBER,
            itemType = "Direct Question"
        ),
        Question(
            id = "q_ge_cw06",
            domainId = "dom_ge_c",
            topicId = "top_ge_contemp_world",
            stem = "Which UN principal organ carries primary responsibility for maintaining international peace and security and includes five permanent veto-wielding members?",
            choices = listOf(
                "UN General Assembly",
                "International Court of Justice",
                "UN 15-Member Council (UNSC)",
                "Economic and Social Council"
            ),
            correctIndex = 2,
            rationale = "The UN Security Council (15 members, with P5: US, UK, France, Russia, China) holds binding enforcement authority over peace and sanctions.",
            difficulty = QuestionDifficulty.FOUNDATIONAL,
            referenceHint = "GE.7 Global Governance",
            competencyCode = "GE-CW-06",
            cognitiveLevel = CognitiveLevel.REMEMBER,
            itemType = "Direct Question"
        ),
        Question(
            id = "q_ge_cw07",
            domainId = "dom_ge_c",
            topicId = "top_ge_contemp_world",
            stem = "When global brands like Jollibee or McDonald's adapt their menu items to fit local Filipino tastes (e.g., McSpaghetti or Chickenjoy rice meals), this demonstrates:",
            choices = listOf(
                "Trade protectionism",
                "Economic autarky",
                "Cultural glocalization",
                "Cultural homogenization"
            ),
            correctIndex = 2,
            rationale = "Glocalization blends global business or cultural products with local preferences and traditions.",
            difficulty = QuestionDifficulty.INTERMEDIATE,
            referenceHint = "GE.7 Global Culture",
            competencyCode = "GE-CW-07",
            cognitiveLevel = CognitiveLevel.APPLY,
            itemType = "Incomplete Statement"
        ),
        Question(
            id = "q_ge_cw08",
            domainId = "dom_ge_c",
            topicId = "top_ge_contemp_world",
            stem = "Which sociological concept describes Saskia Sassen's observation of hubs like New York, London, and Tokyo functioning as command centers for global finance and producer services?",
            choices = listOf(
                "Megalopolis decline",
                "World-hub city",
                "Rural-urban continuum",
                "Resource rentier state"
            ),
            correctIndex = 1,
            rationale = "Sassen coined 'Global City' to explain how major metropolitan hubs coordinate transnational capital, legal, and media networks.",
            difficulty = QuestionDifficulty.INTERMEDIATE,
            referenceHint = "GE.7 Global Cities",
            competencyCode = "GE-CW-08",
            cognitiveLevel = CognitiveLevel.UNDERSTAND,
            itemType = "Direct Question"
        ),
        Question(
            id = "q_ge_cw09",
            domainId = "dom_ge_c",
            topicId = "top_ge_contemp_world",
            stem = "A major challenge of large-scale Overseas Filipino Worker (OFW) labor migration—when skilled nurses and engineers leave local communities permanently—is:",
            choices = listOf(
                "Demographic dividend",
                "Brain drain",
                "Tariff escalation",
                "Import substitution"
            ),
            correctIndex = 1,
            rationale = "Brain drain occurs when highly trained professionals emigrate, creating domestic skill shortages despite valuable foreign remittances.",
            difficulty = QuestionDifficulty.INTERMEDIATE,
            referenceHint = "GE.7 Global Migration",
            competencyCode = "GE-CW-09",
            cognitiveLevel = CognitiveLevel.APPLY,
            itemType = "Incomplete Statement"
        ),
        Question(
            id = "q_ge_cw10",
            domainId = "dom_ge_c",
            topicId = "top_ge_contemp_world",
            stem = "Which international agreement adopted in 2015 commits nations to limit global average temperature rise well below 2°C above pre-industrial levels?",
            choices = listOf(
                "Charter of San Francisco",
                "1648 Treaty of Westphalia",
                "2015 Paris Climate Pact",
                "1992 Maastricht Treaty"
            ),
            correctIndex = 2,
            rationale = "The 2015 Paris Climate Agreement sets nationally determined contributions (NDCs) aiming to keep warming under 2°C, pursuing 1.5°C.",
            difficulty = QuestionDifficulty.FOUNDATIONAL,
            referenceHint = "GE.7 Climate Governance",
            competencyCode = "GE-CW-10",
            cognitiveLevel = CognitiveLevel.REMEMBER,
            itemType = "Direct Question"
        ),
        Question(
            id = "q_ge_cw11",
            domainId = "dom_ge_c",
            topicId = "top_ge_contemp_world",
            stem = "What historical 1648 peace settlement is widely cited as the foundation of modern state sovereignty and non-interference in domestic affairs?",
            choices = listOf(
                "Treaty of Westphalia",
                "Congress of Vienna",
                "Yalta Conference",
                "Treaty of Versailles"
            ),
            correctIndex = 0,
            rationale = "The 1648 Peace of Westphalia ended the Thirty Years' War and enshrined territorial state sovereignty.",
            difficulty = QuestionDifficulty.INTERMEDIATE,
            referenceHint = "GE.7 Interstate System",
            competencyCode = "GE-CW-11",
            cognitiveLevel = CognitiveLevel.REMEMBER,
            itemType = "Direct Question"
        ),
        Question(
            id = "q_ge_cw12",
            domainId = "dom_ge_c",
            topicId = "top_ge_contemp_world",
            stem = "The 2016 Arbitral Tribunal ruling under UNCLOS regarding the West Philippine Sea affirmed that:",
            choices = listOf(
                "Historic 'nine-dash line' claims override Exclusive Economic Zones",
                "Artificial islands automatically generate 200-mile territorial seas",
                "The Philippines holds sovereign resource rights in its 200-mile EEZ",
                "UNCLOS maritime provisions apply primarily within the Atlantic Ocean"
            ),
            correctIndex = 2,
            rationale = "The Permanent Court of Arbitration ruled under UNCLOS that historic claims exceeding EEZ entitlements lacked legal basis and upheld Philippine EEZ rights.",
            difficulty = QuestionDifficulty.INTERMEDIATE,
            referenceHint = "GE.7 International Law",
            competencyCode = "GE-CW-12",
            cognitiveLevel = CognitiveLevel.REMEMBER,
            itemType = "Incomplete Statement"
        ),
        Question(
            id = "q_ge_cw13",
            domainId = "dom_ge_c",
            topicId = "top_ge_contemp_world",
            stem = "In demographic transition theory, a rapid drop in death rates while birth rates remain high characterizes which stage?",
            choices = listOf(
                "Stage 5: Population contraction phase",
                "Stage 1: Pre-industrial equilibrium",
                "Stage 4: Low stationary balance",
                "Stage 2: High natural population growth"
            ),
            correctIndex = 3,
            rationale = "Stage 2 sees falling mortality due to sanitation and medicine while fertility stays high, producing rapid natural population increase.",
            difficulty = QuestionDifficulty.INTERMEDIATE,
            referenceHint = "GE.7 Global Demography",
            competencyCode = "GE-CW-13",
            cognitiveLevel = CognitiveLevel.REMEMBER,
            itemType = "Direct Question"
        ),
        Question(
            id = "q_ge_cw14",
            domainId = "dom_ge_c",
            topicId = "top_ge_contemp_world",
            stem = "Which multilateral body succeeded the 1947 GATT accord in 1995 to administer global commercial rules and resolve tariff disputes?",
            choices = listOf(
                "Group of Twenty Summit (G20)",
                "Economic Cooperation Group (OECD)",
                "World Trade Organization (WTO)",
                "Asia-Pacific Economic Cooperation"
            ),
            correctIndex = 2,
            rationale = "The Marrakesh Agreement established the WTO on January 1, 1995, building upon GATT's tariff frameworks with binding dispute settlement.",
            difficulty = QuestionDifficulty.FOUNDATIONAL,
            referenceHint = "GE.7 Global Trade",
            competencyCode = "GE-CW-14",
            cognitiveLevel = CognitiveLevel.REMEMBER,
            itemType = "Direct Question"
        ),
        Question(
            id = "q_ge_cw15",
            domainId = "dom_ge_c",
            topicId = "top_ge_contemp_world",
            stem = "What does 'global citizenship' require beyond holding a passport?",
            choices = listOf(
                "Avoiding local municipal civic participation",
                "Working exclusively for multinational corporations",
                "Renouncing one's national citizenship completely",
                "Upholding shared rights, empathy, and civic duty"
            ),
            correctIndex = 3,
            rationale = "Global citizenship combines local civic commitment with ethical awareness of global interdependence, human dignity, and sustainability.",
            difficulty = QuestionDifficulty.FOUNDATIONAL,
            referenceHint = "GE.7 Global Citizenship",
            competencyCode = "GE-CW-15",
            cognitiveLevel = CognitiveLevel.UNDERSTAND,
            itemType = "Direct Question"
        ),

        // Subject 8: Ethics & Values Education (top_ge_ethics) — 15 items
        Question(
            id = "q_ge_eth01",
            domainId = "dom_ge_b",
            topicId = "top_ge_ethics",
            stem = "Why is an involuntary reflex—such as blinking when dust hits the eye—NOT judged morally in ethics?",
            choices = listOf(
                "It violates classic utilitarian moral calculus",
                "It is an act of man lacking knowledge and will",
                "It inevitably produces positive consequences",
                "It is a fully culpable human act with consent"
            ),
            correctIndex = 1,
            rationale = "Classical ethics distinguishes 'human acts' (deliberate, free, and accountable) from 'acts of man' (involuntary physiological processes).",
            difficulty = QuestionDifficulty.INTERMEDIATE,
            referenceHint = "GE.8 Foundations of Ethics",
            competencyCode = "GE-ETH-01",
            cognitiveLevel = CognitiveLevel.ANALYZE,
            itemType = "Negative"
        ),
        Question(
            id = "q_ge_eth02",
            domainId = "dom_ge_b",
            topicId = "top_ge_ethics",
            stem = "According to Aristotle's Nicomachean Ethics, moral virtue (such as courage) is cultivated as a habit lying at the:",
            choices = listOf(
                "Pursuit of maximum material pleasure",
                "Blind obedience to statutory penalties",
                "Golden Mean between deficiency and excess",
                "Extreme of self-denial"
            ),
            correctIndex = 2,
            rationale = "Aristotle taught that virtue is the rational mean between two vices—for example, courage lies between cowardice and recklessness.",
            difficulty = QuestionDifficulty.FOUNDATIONAL,
            referenceHint = "GE.8 Virtue Ethics",
            competencyCode = "GE-ETH-02",
            cognitiveLevel = CognitiveLevel.REMEMBER,
            itemType = "Incomplete Statement"
        ),
        Question(
            id = "q_ge_eth03",
            domainId = "dom_ge_b",
            topicId = "top_ge_ethics",
            stem = "Immanuel Kant's Categorical Imperative instructs moral agents to act only on maxims that:",
            choices = listOf(
                "Favor close family allies over distant strangers",
                "Satisfy immediate personal emotional desires",
                "Act on universalizable rules respecting humanity",
                "Maximize personal profit when left undetected"
            ),
            correctIndex = 2,
            rationale = "Kant's deontology anchors morality in universalizable duty and absolute respect for rational human dignity.",
            difficulty = QuestionDifficulty.FOUNDATIONAL,
            referenceHint = "GE.8 Deontology",
            competencyCode = "GE-ETH-03",
            cognitiveLevel = CognitiveLevel.REMEMBER,
            itemType = "Incomplete Statement"
        ),
        Question(
            id = "q_ge_eth04",
            domainId = "dom_ge_b",
            topicId = "top_ge_ethics",
            stem = "Which normative theory judges an action right if it produces the greatest happiness (or net benefit) for the greatest number of people?",
            choices = listOf(
                "Ethical egoism",
                "Moral relativism",
                "Divine command theory",
                "Utilitarianism"
            ),
            correctIndex = 3,
            rationale = "Utilitarianism (Jeremy Bentham and John Stuart Mill) evaluates actions by their overall consequences for collective well-being.",
            difficulty = QuestionDifficulty.FOUNDATIONAL,
            referenceHint = "GE.8 Consequentialism",
            competencyCode = "GE-ETH-04",
            cognitiveLevel = CognitiveLevel.REMEMBER,
            itemType = "Direct Question"
        ),
        Question(
            id = "q_ge_eth05",
            domainId = "dom_ge_b",
            topicId = "top_ge_ethics",
            stem = "In Lawrence Kohlberg's theory of moral development, a citizen who obeys traffic laws solely to avoid paying a fine is reasoning at which stage?",
            choices = listOf(
                "Post-conventional (social contract)",
                "Universal ethical principle",
                "Conventional (social order and law)",
                "Pre-conventional (punishment and obedience)"
            ),
            correctIndex = 3,
            rationale = "Pre-conventional reasoning focuses on avoiding punishment or gaining direct personal reward rather than internalizing societal norms.",
            difficulty = QuestionDifficulty.FOUNDATIONAL,
            referenceHint = "GE.8 Moral Development",
            competencyCode = "GE-ETH-05",
            cognitiveLevel = CognitiveLevel.REMEMBER,
            itemType = "Direct Question"
        ),
        Question(
            id = "q_ge_eth06",
            domainId = "dom_ge_b",
            topicId = "top_ge_ethics",
            stem = "What distinguishes cultural relativism from moral absolutism?",
            choices = listOf(
                "Moral judgments vary by cultural context, not one universal code",
                "Moral absolutism denies fundamental universal human rights",
                "Both frameworks claim moral truth changes arbitrarily each hour",
                "Cultural relativism discourages cross-cultural ethical dialogue"
            ),
            correctIndex = 0,
            rationale = "Cultural relativism observes that moral practices vary across societies, though extreme ethical relativism struggles to critique universal human rights abuses.",
            difficulty = QuestionDifficulty.BOARD_CHALLENGE,
            referenceHint = "GE.8 Culture & Ethics",
            competencyCode = "GE-ETH-06",
            cognitiveLevel = CognitiveLevel.ANALYZE,
            itemType = "Direct Question"
        ),
        Question(
            id = "q_ge_eth07",
            domainId = "dom_ge_b",
            topicId = "top_ge_ethics",
            stem = "In St. Thomas Aquinas's Natural Law ethics, what is the first and foundational precept of practical reason?",
            choices = listOf(
                "Every custom is equally valid",
                "Maximize state tax revenue",
                "Pleasure defines moral good",
                "Pursue good and avoid evil"
            ),
            correctIndex = 3,
            rationale = "Aquinas grounded Natural Law in human reason grasping the synderesis rule: pursue good and avoid evil.",
            difficulty = QuestionDifficulty.FOUNDATIONAL,
            referenceHint = "GE.8 Natural Law",
            competencyCode = "GE-ETH-07",
            cognitiveLevel = CognitiveLevel.REMEMBER,
            itemType = "Direct Question"
        ),
        Question(
            id = "q_ge_eth08",
            domainId = "dom_ge_b",
            topicId = "top_ge_ethics",
            stem = "In John Rawls's 'A Theory of Justice,' deciding fair social rules behind a 'Veil of Ignorance' ensures that policymakers:",
            choices = listOf(
                "Favor the wealthiest class intentionally",
                "Restrict foundational personal liberties",
                "Ignore the needs of the least advantaged",
                "Design fair norms blind to future status"
            ),
            correctIndex = 3,
            rationale = "Rawls's Veil of Ignorance promotes justice as fairness because decision-makers protect even the most vulnerable position they might occupy.",
            difficulty = QuestionDifficulty.INTERMEDIATE,
            referenceHint = "GE.8 Justice & Fairness",
            competencyCode = "GE-ETH-08",
            cognitiveLevel = CognitiveLevel.REMEMBER,
            itemType = "Incomplete Statement"
        ),
        Question(
            id = "q_ge_eth09",
            domainId = "dom_ge_b",
            topicId = "top_ge_ethics",
            stem = "Which Filipino value reflects deep inner sensitivity to others' dignity and mutual empathy—sometimes misinterpreted as mere conformity?",
            choices = listOf(
                "Pakikipagkapwa",
                "Mañana habit",
                "Ningas-kugon",
                "Crab mentality"
            ),
            correctIndex = 0,
            rationale = "Virgilio Enriquez showed that Pakikiramdam (shared inner perception) and Pakikipagkapwa express relational care and respect for shared humanity.",
            difficulty = QuestionDifficulty.INTERMEDIATE,
            referenceHint = "GE.8 Filipino Values",
            competencyCode = "GE-ETH-09",
            cognitiveLevel = CognitiveLevel.ANALYZE,
            itemType = "Direct Question"
        ),
        Question(
            id = "q_ge_eth10",
            domainId = "dom_ge_b",
            topicId = "top_ge_ethics",
            stem = "When two valid moral duties collide—for example, keeping a friend's secret versus protecting an innocent person from serious harm—what situation arises?",
            choices = listOf(
                "Ethical dilemma",
                "Legal loophole",
                "Logical tautology",
                "Hedonistic paradox"
            ),
            correctIndex = 0,
            rationale = "A moral dilemma occurs when an agent must choose between two conflicting ethical obligations where fulfilling one overrides the other.",
            difficulty = QuestionDifficulty.BOARD_CHALLENGE,
            referenceHint = "GE.8 Moral Reasoning",
            competencyCode = "GE-ETH-10",
            cognitiveLevel = CognitiveLevel.EVALUATE,
            itemType = "Incomplete Statement"
        ),
        Question(
            id = "q_ge_eth11",
            domainId = "dom_ge_b",
            topicId = "top_ge_ethics",
            stem = "Under the principle of Double Effect, a foreseen harmful side effect may be morally permissible only if:",
            choices = listOf(
                "No external observer discovers the harmful side effect",
                "Economic profit outweighs personal patient safety",
                "The harmful effect is directly intended as the means",
                "The act is good, good is intended, and reason is grave"
            ),
            correctIndex = 3,
            rationale = "The Principle of Double Effect permits an action with both good and bad effects only when the good is intended, the bad is not the means to the good, and proportion holds.",
            difficulty = QuestionDifficulty.INTERMEDIATE,
            referenceHint = "GE.8 Applied Ethics",
            competencyCode = "GE-ETH-11",
            cognitiveLevel = CognitiveLevel.UNDERSTAND,
            itemType = "Incomplete Statement"
        ),
        Question(
            id = "q_ge_eth12",
            domainId = "dom_ge_b",
            topicId = "top_ge_ethics",
            stem = "Which type of conscience accurately judges right from wrong based on sound moral principles and verified facts?",
            choices = listOf(
                "Callous conscience",
                "True/correct conscience",
                "Scrupulous conscience",
                "Lax conscience"
            ),
            correctIndex = 1,
            rationale = "A true (or correct) conscience arrives at sound moral judgments aligned with objective reason and evidence.",
            difficulty = QuestionDifficulty.FOUNDATIONAL,
            referenceHint = "GE.8 Conscience",
            competencyCode = "GE-ETH-12",
            cognitiveLevel = CognitiveLevel.UNDERSTAND,
            itemType = "Direct Question"
        ),
        Question(
            id = "q_ge_eth13",
            domainId = "dom_ge_b",
            topicId = "top_ge_ethics",
            stem = "Why do professional teachers avoid accepting expensive gifts from parents in exchange for higher grades?",
            choices = listOf(
                "Gifts are prohibited across ordinary social settings",
                "Students generally dislike holiday class celebrations",
                "Classroom grades are normally assigned at random",
                "It creates a conflict of interest harming fairness"
            ),
            correctIndex = 3,
            rationale = "Academic integrity and the Code of Ethics prohibit bribery or favors that bias fair student evaluation.",
            difficulty = QuestionDifficulty.INTERMEDIATE,
            referenceHint = "GE.8 Professional Ethics",
            competencyCode = "GE-ETH-13",
            cognitiveLevel = CognitiveLevel.ANALYZE,
            itemType = "Direct Question"
        ),
        Question(
            id = "q_ge_eth14",
            domainId = "dom_ge_b",
            topicId = "top_ge_ethics",
            stem = "In Carol Gilligan's feminist critique of Kohlberg, the 'Ethics of Care' emphasizes:",
            choices = listOf(
                "Empathy and sustaining human relationships",
                "Strict retributive courtroom punishment",
                "Abstract impartiality divorced from bonds",
                "Competitive free-market individualism"
            ),
            correctIndex = 0,
            rationale = "Gilligan highlighted an Ethics of Care grounded in interpersonal responsibility, attentiveness, and compassion alongside rights-based justice.",
            difficulty = QuestionDifficulty.BOARD_CHALLENGE,
            referenceHint = "GE.8 Care Ethics",
            competencyCode = "GE-ETH-14",
            cognitiveLevel = CognitiveLevel.EVALUATE,
            itemType = "Incomplete Statement"
        ),
        Question(
            id = "q_ge_eth15",
            domainId = "dom_ge_b",
            topicId = "top_ge_ethics",
            stem = "Practicing 'Eudaimonia' in Aristotelian ethics means living a life of:",
            choices = listOf(
                "Flourishing via reason and virtue",
                "Detached social isolation",
                "Fleeting sensory amusement",
                "Unquestioning life fatalism"
            ),
            correctIndex = 0,
            rationale = "Eudaimonia refers to deep flourishing and fulfillment realized by exercising reason and virtues across a complete life.",
            difficulty = QuestionDifficulty.FOUNDATIONAL,
            referenceHint = "GE.8 Virtue Ethics",
            competencyCode = "GE-ETH-15",
            cognitiveLevel = CognitiveLevel.REMEMBER,
            itemType = "Incomplete Statement"
        ),

        // Subject 9: Understanding the Self (top_ge_self) — 15 items
        Question(
            id = "q_ge_slf01",
            domainId = "dom_ge_c",
            topicId = "top_ge_self",
            stem = "Which sociologist coined the 'Looking-Glass Self,' proposing that we form our self-concept by imagining how others perceive and judge us?",
            choices = listOf(
                "Sigmund Freud",
                "Charles Cooley",
                "John Locke",
                "B.F. Skinner"
            ),
            correctIndex = 1,
            rationale = "Cooley's Looking-Glass Self states that self-image grows from imagining our appearance to others, imagining their judgment, and feeling pride or shame.",
            difficulty = QuestionDifficulty.FOUNDATIONAL,
            referenceHint = "GE.9 Sociological Self",
            competencyCode = "GE-US-01",
            cognitiveLevel = CognitiveLevel.REMEMBER,
            itemType = "Direct Question"
        ),
        Question(
            id = "q_ge_slf02",
            domainId = "dom_ge_c",
            topicId = "top_ge_self",
            stem = "In Rene Descartes's philosophical inquiry ('Cogito, ergo sum'), what forms the primary proof of the self's existence?",
            choices = listOf(
                "Sensory illusions",
                "Physical stature",
                "Political citizenship",
                "Thinking and doubting"
            ),
            correctIndex = 3,
            rationale = "Descartes argued that even if the senses deceive us, the very act of doubting proves the existence of a thinking mind ('I think, therefore I am').",
            difficulty = QuestionDifficulty.FOUNDATIONAL,
            referenceHint = "GE.9 Philosophical Self",
            competencyCode = "GE-US-02",
            cognitiveLevel = CognitiveLevel.REMEMBER,
            itemType = "Direct Question"
        ),
        Question(
            id = "q_ge_slf03",
            domainId = "dom_ge_c",
            topicId = "top_ge_self",
            stem = "Which humanist psychologist emphasized that psychological health grows when a person's 'Real Self' aligns closely with their 'Ideal Self' (congruence)?",
            choices = listOf(
                "Ivan Pavlov",
                "John Watson",
                "Raymond Cattell",
                "Carl Rogers"
            ),
            correctIndex = 3,
            rationale = "Carl Rogers's person-centered theory links congruence between real self and ideal self—nurtured by unconditional positive regard—to well-being.",
            difficulty = QuestionDifficulty.INTERMEDIATE,
            referenceHint = "GE.9 Psychological Self",
            competencyCode = "GE-US-03",
            cognitiveLevel = CognitiveLevel.APPLY,
            itemType = "Situational"
        ),
        Question(
            id = "q_ge_slf04",
            domainId = "dom_ge_c",
            topicId = "top_ge_self",
            stem = "According to George Herbert Mead, which aspect of the self represents the spontaneous, creative, unsocialized agent before internalizing social expectations?",
            choices = listOf(
                "The Superego",
                "The Persona",
                "The 'I'",
                "The 'Me'"
            ),
            correctIndex = 2,
            rationale = "Mead distinguished the 'Me' (the internalized generalized other and social expectations) from the 'I' (the active, spontaneous response of the self).",
            difficulty = QuestionDifficulty.INTERMEDIATE,
            referenceHint = "GE.9 Symbolic Interactionism",
            competencyCode = "GE-US-04",
            cognitiveLevel = CognitiveLevel.REMEMBER,
            itemType = "Direct Question"
        ),
        Question(
            id = "q_ge_slf05",
            domainId = "dom_ge_c",
            topicId = "top_ge_self",
            stem = "In Albert Bandura's social cognitive theory, a learner's confidence in their capacity to organize and execute actions needed to succeed on the BLEPT is called:",
            choices = listOf(
                "Self-efficacy",
                "Conformity",
                "Learned helplessness",
                "Displacement"
            ),
            correctIndex = 0,
            rationale = "Self-efficacy measures task-specific belief in one's capability to achieve goals, boosting persistence and resilience.",
            difficulty = QuestionDifficulty.FOUNDATIONAL,
            referenceHint = "GE.9 Agentic Self",
            competencyCode = "GE-US-05",
            cognitiveLevel = CognitiveLevel.REMEMBER,
            itemType = "Incomplete Statement"
        ),
        Question(
            id = "q_ge_slf06",
            domainId = "dom_ge_c",
            topicId = "top_ge_self",
            stem = "Which Filipino psychologist founded Sikolohiyang Pilipino and identified 'Kapwa' (shared identity with others) as the core of Filipino personhood?",
            choices = listOf(
                "Prospero Covar",
                "Alfredo Lagmay",
                "Jose Rizal",
                "Virgilio Enriquez"
            ),
            correctIndex = 3,
            rationale = "Dr. Virgilio Enriquez pioneered Sikolohiyang Pilipino, framing Kapwa as recognizing one's shared inner self with others rather than mere external politeness.",
            difficulty = QuestionDifficulty.FOUNDATIONAL,
            referenceHint = "GE.9 Filipino Psychology",
            competencyCode = "GE-US-06",
            cognitiveLevel = CognitiveLevel.REMEMBER,
            itemType = "Direct Question"
        ),
        Question(
            id = "q_ge_slf07",
            domainId = "dom_ge_c",
            topicId = "top_ge_self",
            stem = "In Sigmund Freud's structural model of the psyche, which component mediates realistically between primitive Id impulses and moral Superego standards?",
            choices = listOf(
                "Psychic Libido",
                "Collective unconscious",
                "Rational Ego",
                "Core Archetype"
            ),
            correctIndex = 2,
            rationale = "The Ego operates on the reality principle, balancing the Id's pleasure urges against the Superego's conscience and social constraints.",
            difficulty = QuestionDifficulty.FOUNDATIONAL,
            referenceHint = "GE.9 Psychodynamic Theory",
            competencyCode = "GE-US-07",
            cognitiveLevel = CognitiveLevel.REMEMBER,
            itemType = "Direct Question"
        ),
        Question(
            id = "q_ge_slf08",
            domainId = "dom_ge_c",
            topicId = "top_ge_self",
            stem = "Why did philosopher David Hume compare the mind to a 'theater' or 'bundle of perceptions'?",
            choices = listOf(
                "He saw shifting impressions rather than a fixed 'self'",
                "He wanted citizens to become theatrical stage actors",
                "He rejected empirical observation in human philosophy",
                "He believed the self is an unchanging immortal substance"
            ),
            correctIndex = 0,
            rationale = "Empiricist David Hume contended that introspection reveals only a stream of fleeting perceptions, not an unchanging underlying self.",
            difficulty = QuestionDifficulty.BOARD_CHALLENGE,
            referenceHint = "GE.9 Philosophy of Self",
            competencyCode = "GE-US-08",
            cognitiveLevel = CognitiveLevel.ANALYZE,
            itemType = "Direct Question"
        ),
        Question(
            id = "q_ge_slf09",
            domainId = "dom_ge_c",
            topicId = "top_ge_self",
            stem = "Practicing 'metacognition' while studying for a licensure exam involves:",
            choices = listOf(
                "Skipping practice test answer explanations",
                "Memorizing textbook page numbers verbatim",
                "Rereading textbook notes passively for hours",
                "Planning, monitoring, and adjusting study methods"
            ),
            correctIndex = 3,
            rationale = "Metacognition ('thinking about one's own thinking') pairs self-awareness of knowledge gaps with active self-regulation.",
            difficulty = QuestionDifficulty.FOUNDATIONAL,
            referenceHint = "GE.9 Managing the Self",
            competencyCode = "GE-US-09",
            cognitiveLevel = CognitiveLevel.REMEMBER,
            itemType = "Incomplete Statement"
        ),
        Question(
            id = "q_ge_slf10",
            domainId = "dom_ge_c",
            topicId = "top_ge_self",
            stem = "In Carol Dweck's research, a student who views academic setbacks as signals to refine effort and strategy demonstrates which mindset or belief?",
            choices = listOf(
                "Fatalistic outlook",
                "Growth mindset",
                "External locus belief",
                "Fixed mindset"
            ),
            correctIndex = 1,
            rationale = "A growth mindset treats intelligence and skill as malleable through deliberate effort, feedback, and effective strategies.",
            difficulty = QuestionDifficulty.INTERMEDIATE,
            referenceHint = "GE.9 Learning & Self",
            competencyCode = "GE-US-10",
            cognitiveLevel = CognitiveLevel.ANALYZE,
            itemType = "Situational"
        ),
        Question(
            id = "q_ge_slf11",
            domainId = "dom_ge_c",
            topicId = "top_ge_self",
            stem = "In William James's theory of the self, the 'Material Self' encompasses:",
            choices = listOf(
                "Body, home, clothing, and possessions",
                "Anonymous social media followers",
                "Pure transcendental formal logic",
                "Abstract personal moral beliefs"
            ),
            correctIndex = 0,
            rationale = "William James divided the empirical 'Me' into Material Self (body, family, home, possessions), Social Self, and Spiritual Self.",
            difficulty = QuestionDifficulty.FOUNDATIONAL,
            referenceHint = "GE.9 Material Self",
            competencyCode = "GE-US-11",
            cognitiveLevel = CognitiveLevel.REMEMBER,
            itemType = "Incomplete Statement"
        ),
        Question(
            id = "q_ge_slf12",
            domainId = "dom_ge_c",
            topicId = "top_ge_self",
            stem = "Which term describes the curated version of identity individuals project selectively across social media platforms (Russell Belk / Erving Goffman)?",
            choices = listOf(
                "Civic Egalitarianism",
                "Traditional Animism",
                "Digital / Extended Self",
                "Biological Determinism"
            ),
            correctIndex = 2,
            rationale = "The Digital Self reflects Goffman's dramaturgical front-stage presentation and Belk's extended self across online profiles and artifacts.",
            difficulty = QuestionDifficulty.INTERMEDIATE,
            referenceHint = "GE.9 Digital Self",
            competencyCode = "GE-US-12",
            cognitiveLevel = CognitiveLevel.UNDERSTAND,
            itemType = "Direct Question"
        ),
        Question(
            id = "q_ge_slf13",
            domainId = "dom_ge_c",
            topicId = "top_ge_self",
            stem = "Viktor Frankl's 'Man's Search for Meaning' argues in Logotherapy that humans are fundamentally motivated by:",
            choices = listOf(
                "The will to power",
                "Monetary accumulation",
                "Biological homeostasis",
                "The quest for life purpose"
            ),
            correctIndex = 3,
            rationale = "Frankl observed that finding concrete meaning in work, love, or courageous attitude toward unavoidable suffering sustains human resilience.",
            difficulty = QuestionDifficulty.INTERMEDIATE,
            referenceHint = "GE.9 Spiritual Self",
            competencyCode = "GE-US-13",
            cognitiveLevel = CognitiveLevel.UNDERSTAND,
            itemType = "Incomplete Statement"
        ),
        Question(
            id = "q_ge_slf14",
            domainId = "dom_ge_c",
            topicId = "top_ge_self",
            stem = "According to Richard Lazarus and Susan Folkman, evaluating whether you have enough coping resources to handle a stressful board exam is called:",
            choices = listOf(
                "Secondary appraisal",
                "Sensory adaptation",
                "Habituation",
                "Primary appraisal"
            ),
            correctIndex = 0,
            rationale = "Primary appraisal assesses a stressor's threat/relevance; secondary appraisal evaluates available coping strategies and resources.",
            difficulty = QuestionDifficulty.INTERMEDIATE,
            referenceHint = "GE.9 Stress & Coping",
            competencyCode = "GE-US-14",
            cognitiveLevel = CognitiveLevel.REMEMBER,
            itemType = "Incomplete Statement"
        ),
        Question(
            id = "q_ge_slf15",
            domainId = "dom_ge_c",
            topicId = "top_ge_self",
            stem = "How do Eastern (e.g., Confucian/Taoist) concepts of the self typically differ from Western individualistic perspectives?",
            choices = listOf(
                "Eastern traditions center strictly on legal contracts",
                "Eastern views stress harmony, interdependence, and roles",
                "Eastern traditions reject extended family obligations",
                "Western perspectives forbid personal civic autonomy"
            ),
            correctIndex = 1,
            rationale = "Collectivist Eastern traditions situate the self within harmonious social roles, family duties, and cosmic interdependence.",
            difficulty = QuestionDifficulty.FOUNDATIONAL,
            referenceHint = "GE.9 Eastern & Western Self",
            competencyCode = "GE-US-15",
            cognitiveLevel = CognitiveLevel.REMEMBER,
            itemType = "Direct Question"
        ),

        // Subject 10: Art Appreciation & Life of Rizal (top_ge_art_rizal) — 15 items
        Question(
            id = "q_ge_art01",
            domainId = "dom_ge_b",
            topicId = "top_ge_art_rizal",
            stem = "Which 1956 law authored by Sen. Claro M. Recto and Sen. Jose P. Laurel mandates all Philippine schools, colleges, and universities to teach courses on the life and works of Jose Rizal?",
            choices = listOf(
                "RA 9155 (DepEd Act)",
                "RA 1425 (1956 Act)",
                "RA 7836 (LET Act)",
                "RA 10533 (K-12 Act)"
            ),
            correctIndex = 1,
            rationale = "Republic Act No. 1425, enacted June 12, 1956, requires the study of Rizal's life, 'Noli Me Tangere,' and 'El Filibusterismo' to nurture nationalism.",
            difficulty = QuestionDifficulty.FOUNDATIONAL,
            referenceHint = "GE.10 Rizal Law",
            competencyCode = "GE-RZ-01",
            cognitiveLevel = CognitiveLevel.REMEMBER,
            itemType = "Direct Question"
        ),
        Question(
            id = "q_ge_art02",
            domainId = "dom_ge_c",
            topicId = "top_ge_art_appreciation",
            stem = "Which monumental 1884 canvas by Juan Luna won a First Gold Medal at the Exposición Nacional de Bellas Artes in Madrid?",
            choices = listOf(
                "Christian Virgins to the Populace",
                "The Parisian Life (Luna)",
                "Spoliarium (Juan Luna)",
                "Planting Rice (Amorsolo)"
            ),
            correctIndex = 2,
            rationale = "Juan Luna's 'Spoliarium' won gold while Felix Resurreccion Hidalgo's 'Christian Virgins Exposed to the Populace' won silver in Madrid in 1884.",
            difficulty = QuestionDifficulty.FOUNDATIONAL,
            referenceHint = "GE.10 Philippine Visual Art",
            competencyCode = "GE-AA-01",
            cognitiveLevel = CognitiveLevel.REMEMBER,
            itemType = "Direct Question"
        ),
        Question(
            id = "q_ge_art03",
            domainId = "dom_ge_b",
            topicId = "top_ge_art_rizal",
            stem = "In Rizal's essay 'The Indolence of the Filipinos' (Sobre la Indolencia de los Filipinos), what did he argue was the root cause of apparent Filipino sluggishness under Spain?",
            choices = listOf(
                "Heavy tropical monsoon rainfall",
                "Colonial abuses, polo, and monopolies",
                "Inherent biological inferiority",
                "Excessive formal colonial schooling"
            ),
            correctIndex = 1,
            rationale = "Rizal countered Spanish stereotypes with historical evidence showing pre-colonial Filipinos were industrious until colonial exploitation destroyed incentives.",
            difficulty = QuestionDifficulty.BOARD_CHALLENGE,
            referenceHint = "GE.10 Rizal's Essays",
            competencyCode = "GE-RZ-02",
            cognitiveLevel = CognitiveLevel.ANALYZE,
            itemType = "Direct Question"
        ),
        Question(
            id = "q_ge_art04",
            domainId = "dom_ge_c",
            topicId = "top_ge_art_appreciation",
            stem = "Which Filipino National Artist in Painting is celebrated for luminous rural landscapes and golden sunlight scenes such as 'Planting Rice'?",
            choices = listOf(
                "Vicente Manansala",
                "Fernando Amorsolo",
                "Benedicto Cabrera",
                "Napoleon Abueva"
            ),
            correctIndex = 1,
            rationale = "Fernando Amorsolo, the first Philippine National Artist (1972), mastered chiaroscuro backlighting in idyllic countryside scenes.",
            difficulty = QuestionDifficulty.FOUNDATIONAL,
            referenceHint = "GE.10 Philippine Art",
            competencyCode = "GE-AA-02",
            cognitiveLevel = CognitiveLevel.REMEMBER,
            itemType = "Direct Question"
        ),
        Question(
            id = "q_ge_art05",
            domainId = "dom_ge_c",
            topicId = "top_ge_art_appreciation",
            stem = "Which principle of art design refers to the focal point that draws the viewer's eye first through contrast in size, color, or placement?",
            choices = listOf(
                "Emphasis",
                "Perspective",
                "Hatching",
                "Radial symmetry"
            ),
            correctIndex = 0,
            rationale = "Emphasis creates visual hierarchy by highlighting a dominant center of interest within a composition.",
            difficulty = QuestionDifficulty.BOARD_CHALLENGE,
            referenceHint = "GE.10 Principles of Design",
            competencyCode = "GE-AA-03",
            cognitiveLevel = CognitiveLevel.CREATE,
            itemType = "Direct Question"
        ),
        Question(
            id = "q_ge_art06",
            domainId = "dom_ge_b",
            topicId = "top_ge_art_rizal",
            stem = "Why did Jose Rizal annotate Antonio de Morga's 1609 book 'Sucesos de las Islas Filipinas' while in London?",
            choices = listOf(
                "To prove rich pre-colonial Filipino civilization",
                "To translate Spanish poetry into German",
                "To critique pre-colonial textile weaving",
                "To defend colonial friar estate ownership"
            ),
            correctIndex = 0,
            rationale = "Rizal republished and annotated Morga's 1609 chronicle so Filipinos could reclaim pride in their pre-colonial history and identity.",
            difficulty = QuestionDifficulty.BOARD_CHALLENGE,
            referenceHint = "GE.10 Rizal's Scholarship",
            competencyCode = "GE-RZ-03",
            cognitiveLevel = CognitiveLevel.ANALYZE,
            itemType = "Direct Question"
        ),
        Question(
            id = "q_ge_art07",
            domainId = "dom_ge_c",
            topicId = "top_ge_art_appreciation",
            stem = "Who is recognized as the 'Father of Modern Philippine Sculpture' and creator of the UP Oblation's successor modernist works like the 'Transfiguration' at Eternal Gardens?",
            choices = listOf(
                "Eduardo Castrillo",
                "Napoleon Abueva",
                "Guillermo Tolentino",
                "Jose T. Joya"
            ),
            correctIndex = 1,
            rationale = "Napoleon Abueva pioneered modern sculpture in wood, metal, and stone; Guillermo Tolentino sculpted the classical Bonifacio Monument and UP Oblation.",
            difficulty = QuestionDifficulty.INTERMEDIATE,
            referenceHint = "GE.10 Philippine Sculpture",
            competencyCode = "GE-AA-04",
            cognitiveLevel = CognitiveLevel.APPLY,
            itemType = "Direct Question"
        ),
        Question(
            id = "q_ge_art08",
            domainId = "dom_ge_b",
            topicId = "top_ge_art_rizal",
            stem = "During his four-year exile in Dapitan (1892–1896), how did Jose Rizal serve the local community?",
            choices = listOf(
                "By opening a school, clinic, and waterworks",
                "By joining the Spanish parliamentary Cortes",
                "By leading a naval blockade of Zamboanga",
                "By abandoning medical practice in exile"
            ),
            correctIndex = 0,
            rationale = "Rizal turned his Dapitan exile into a model of civic development: he treated patients free of charge, engineered a waterworks system, and taught youth.",
            difficulty = QuestionDifficulty.INTERMEDIATE,
            referenceHint = "GE.10 Life of Rizal",
            competencyCode = "GE-RZ-04",
            cognitiveLevel = CognitiveLevel.APPLY,
            itemType = "Direct Question"
        ),
        Question(
            id = "q_ge_art09",
            domainId = "dom_ge_c",
            topicId = "top_ge_art_appreciation",
            stem = "In color theory, pairs located directly opposite one another on the color wheel (such as blue and orange or red and green) are called:",
            choices = listOf(
                "Monochromatic tones",
                "Achromatic neutrals",
                "Complementary colors",
                "Analogous colors"
            ),
            correctIndex = 2,
            rationale = "Complementary colors sit opposite each other on the color wheel and create maximum visual contrast when placed side by side.",
            difficulty = QuestionDifficulty.FOUNDATIONAL,
            referenceHint = "GE.10 Elements of Art",
            competencyCode = "GE-AA-05",
            cognitiveLevel = CognitiveLevel.REMEMBER,
            itemType = "Incomplete Statement"
        ),
        Question(
            id = "q_ge_art10",
            domainId = "dom_ge_b",
            topicId = "top_ge_art_rizal",
            stem = "Which civic organization did Jose Rizal establish in Tondo on July 3, 1892 to unite Filipinos for peaceful mutual aid, education, and economic self-reliance?",
            choices = listOf(
                "Indios Bravos Club",
                "Circulo Hispano-Filipino",
                "La Liga Filipina",
                "The Katipunan"
            ),
            correctIndex = 2,
            rationale = "Rizal founded La Liga Filipina shortly after returning to Manila in 1892; his arrest three days later prompted Bonifacio to launch the Katipunan.",
            difficulty = QuestionDifficulty.FOUNDATIONAL,
            referenceHint = "GE.10 Life of Rizal",
            competencyCode = "GE-RZ-05",
            cognitiveLevel = CognitiveLevel.REMEMBER,
            itemType = "Direct Question"
        ),
        Question(
            id = "q_ge_art11",
            domainId = "dom_ge_c",
            topicId = "top_ge_art_appreciation",
            stem = "What indigenous Cordilleran gong ensemble and UNESCO-recognized Maranao percussion instrument exemplify pre-colonial Philippine musical heritage?",
            choices = listOf(
                "Harpsichord and cello",
                "Gangsa and Kulintang",
                "Tuba and brass trumpet",
                "Pipe organ and harp"
            ),
            correctIndex = 1,
            rationale = "Flat bronze gongs (gangsa) in Northern Luzon and bossed bronze gong rows (kulintang) in Mindanao showcase rich Philippine percussion traditions.",
            difficulty = QuestionDifficulty.INTERMEDIATE,
            referenceHint = "GE.10 Indigenous Music",
            competencyCode = "GE-AA-06",
            cognitiveLevel = CognitiveLevel.UNDERSTAND,
            itemType = "Direct Question"
        ),
        Question(
            id = "q_ge_art12",
            domainId = "dom_ge_b",
            topicId = "top_ge_art_rizal",
            stem = "In 'El Filibusterismo,' why does Simoun's violent plot ultimately fail in the eyes of Padre Florentino?",
            choices = listOf(
                "Padre Florentino defended colonial abuses",
                "Basilio betrayed Simoun to foreign sea pirates",
                "Simoun packed insufficient blasting gunpowder",
                "Hate cannot free a nation; virtue and sacrifice do"
            ),
            correctIndex = 3,
            rationale = "Padre Florentino tells the dying Simoun that unjust means driven by personal vengeance corrupt liberation, calling instead on virtuous youth.",
            difficulty = QuestionDifficulty.BOARD_CHALLENGE,
            referenceHint = "GE.10 Rizal's Novels",
            competencyCode = "GE-RZ-06",
            cognitiveLevel = CognitiveLevel.ANALYZE,
            itemType = "Direct Question"
        ),
        Question(
            id = "q_ge_art13",
            domainId = "dom_ge_c",
            topicId = "top_ge_art_appreciation",
            stem = "Which Filipino cubist painter developed 'transparent cubism' depicting market vendors, Jeepneys, and Madonna of the Slums?",
            choices = listOf(
                "Cesar Legaspi",
                "Carlos 'Botong' Francisco",
                "Vicente Manansala",
                "Hernando R. Ocampo"
            ),
            correctIndex = 2,
            rationale = "National Artist Vicente Manansala created transparent cubism, layering translucent planes over everyday Filipino scenes.",
            difficulty = QuestionDifficulty.INTERMEDIATE,
            referenceHint = "GE.10 Modern PH Art",
            competencyCode = "GE-AA-07",
            cognitiveLevel = CognitiveLevel.REMEMBER,
            itemType = "Direct Question"
        ),
        Question(
            id = "q_ge_art14",
            domainId = "dom_ge_b",
            topicId = "top_ge_art_rizal",
            stem = "In 'Mi Ultimo Adios' (My Last Farewell), written hours before his execution on December 30, 1896, Rizal expressed what central sentiment?",
            choices = listOf(
                "Serene love for country and hope for freedom",
                "Bitter regret for studying European medicine",
                "Urgent desire to flee exile for Hong Kong",
                "Appeals to Spain to restore press censorship"
            ),
            correctIndex = 0,
            rationale = "Hidden inside an alcohol stove (cocinilla), Rizal's farewell poem calmly offered his life for his beloved country's dawn.",
            difficulty = QuestionDifficulty.FOUNDATIONAL,
            referenceHint = "GE.10 Rizal's Poetry",
            competencyCode = "GE-RZ-07",
            cognitiveLevel = CognitiveLevel.REMEMBER,
            itemType = "Direct Question"
        ),
        Question(
            id = "q_ge_art15",
            domainId = "dom_ge_c",
            topicId = "top_ge_art_appreciation",
            stem = "Which T'boli traditional woven abaca textile from South Cotabato derives its intricate geometric patterns from sacred dreams bestowed by Fu Dalu?",
            choices = listOf(
                "T'nalak",
                "Hablon",
                "Piña-seda",
                "Inabel"
            ),
            correctIndex = 0,
            rationale = "T'nalak is handwoven from dyed abaca fibers by T'boli dreamweavers such as Gawad sa Manlilikha ng Bayan Lang Dulay.",
            difficulty = QuestionDifficulty.INTERMEDIATE,
            referenceHint = "GE.10 Traditional Crafts",
            competencyCode = "GE-AA-08",
            cognitiveLevel = CognitiveLevel.REMEMBER,
            itemType = "Direct Question"
        )
    )
}
