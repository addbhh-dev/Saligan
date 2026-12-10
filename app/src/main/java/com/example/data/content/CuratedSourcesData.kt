package com.example.data.content

import com.example.domain.model.CuratedSource
import com.example.domain.model.SourceCategory

object CuratedSourcesData {
    val sources: List<CuratedSource> = listOf(
        CuratedSource(
            id = "src_deped_ap_cg",
            domainId = "dom_foundations",
            title = "K to 12 & MATATAG Araling Panlipunan Curriculum Guide",
            authorOrAgency = "Department of Education (DepEd Philippines)",
            yearOrEdition = "2016 / 2023 Revision",
            category = SourceCategory.PEDAGOGY_CURRICULUM,
            summary = "Official Philippine curriculum framework defining the seven core themes, spiral progression, and desired civic outcomes for Grades 1–10 Social Studies.",
            letFocusPoints = listOf(
                "Memorize the 7 core themes of Araling Panlipunan.",
                "Connect learner outcome: mapanuri, mapagmuni, responsable, produktibo, makakalikasan, makatao, makabansa.",
                "Aligns Grade 7 (Asian Studies) to Grade 10 (Contemporary Issues)."
            ),
            citation = "Department of Education. (2023). MATATAG Curriculum: Araling Panlipunan. Pasig City: DepEd."
        ),
        CuratedSource(
            id = "src_ncss_c3",
            domainId = "dom_foundations",
            title = "C3 Framework for Social Studies State Standards",
            authorOrAgency = "National Council for the Social Studies (NCSS)",
            yearOrEdition = "2013",
            category = SourceCategory.PEDAGOGY_CURRICULUM,
            summary = "Inquiry Arc model organizing Social Studies instruction around questioning, disciplinary concepts (civics, economics, geography, history), evidence evaluation, and civic action.",
            letFocusPoints = listOf(
                "Four Dimensions of the Inquiry Arc.",
                "Integrative approach across social science disciplines.",
                "Distinction between primary evidence and civic discourse."
            ),
            citation = "National Council for the Social Studies. (2013). The College, Career, and Civic Life (C3) Framework. Silver Spring, MD: NCSS."
        ),
        CuratedSource(
            id = "src_scott_prehispanic",
            domainId = "dom_ph_history",
            title = "Barangay: Sixteenth-Century Philippine Culture and Society",
            authorOrAgency = "William Henry Scott",
            yearOrEdition = "1994 (Ateneo de Manila Univ. Press)",
            category = SourceCategory.HISTORIOGRAPHY,
            summary = "Landmark ethnohistorical reconstruction of Visayan and Tagalog pre-colonial society, social classes, boats (balangay), religion, and literacy using 16th-century dictionaries.",
            letFocusPoints = listOf(
                "Visayan social strata (Datu, Timawa, Oripun) vs. Tagalog (Maginoo, Maharlika, Alipin).",
                "Role of Babaylan and indigenous maritime trade.",
                "Scott's historical criticism debunking the Code of Kalantiaw."
            ),
            citation = "Scott, W. H. (1994). Barangay: Sixteenth-Century Philippine Culture and Society. Quezon City: ADMU Press."
        ),
        CuratedSource(
            id = "src_agoncillo_revolt",
            domainId = "dom_ph_history",
            title = "The Revolt of the Masses: The Story of Bonifacio and the Katipunan",
            authorOrAgency = "Teodoro A. Agoncillo",
            yearOrEdition = "1956 (UP Press)",
            category = SourceCategory.HISTORIOGRAPHY,
            summary = "Pioneering Filipino-centric historiography interpreting the 1896 Revolution as a mass-driven movement led by Andres Bonifacio and working-class Katipuneros.",
            letFocusPoints = listOf(
                "Shift from colonial historiography to Filipino 'history from below'.",
                "Cry of Pugad Lawin / Balintawak and Tejeros Convention dynamics.",
                "Contrast with reformist Ilustrado leadership."
            ),
            citation = "Agoncillo, T. A. (1956). The Revolt of the Masses. Quezon City: University of the Philippines Press."
        ),
        CuratedSource(
            id = "src_kartilya_jacinto",
            domainId = "dom_ph_history",
            title = "Kartilya ng Katipunan (Teachings of the Katipunan)",
            authorOrAgency = "Emilio Jacinto",
            yearOrEdition = "1896 Primary Text",
            category = SourceCategory.PRIMARY_DOCUMENT,
            summary = "Fourteen ethical and civic principles guiding Katipunan members on equality, honor, defense of the oppressed, and respect for women.",
            letFocusPoints = listOf(
                "Authored by Emilio Jacinto ('Brains of the Katipunan').",
                "Principle of equality regardless of race, status, or education.",
                "Honor (dangal) over self-interest as the mark of true nobility."
            ),
            citation = "Jacinto, E. (1896). Mga Aral nang Katipunan ng mga A.N.B. Manila: Katipunan Press."
        ),
        CuratedSource(
            id = "src_1987_consti",
            domainId = "dom_ph_history",
            title = "The 1987 Constitution of the Republic of the Philippines",
            authorOrAgency = "1986 Constitutional Commission (Official Gazette)",
            yearOrEdition = "Ratified Feb 2, 1987",
            category = SourceCategory.CONSTITUTION_LAW,
            summary = "Fundamental law of the Philippines establishing democratic checks and balances, the Bill of Rights (Art. III), Social Justice (Art. XIII), and independent Commissions.",
            letFocusPoints = listOf(
                "Art. II Declaration of Principles & State Policies.",
                "Art. III Bill of Rights (Due Process, Miranda Rights, Habeas Corpus).",
                "Art. VI–IX Legislative, Executive, Judicial, and Constitutional Commissions."
            ),
            citation = "Republic of the Philippines. (1987). The 1987 Constitution of the Republic of the Philippines. Official Gazette."
        ),
        CuratedSource(
            id = "src_ra7160_lgc",
            domainId = "dom_ph_history",
            title = "Republic Act No. 7160: Local Government Code of 1991",
            authorOrAgency = "Congress of the Philippines (Authored by Sen. Aquilino Pimentel Jr.)",
            yearOrEdition = "1991",
            category = SourceCategory.CONSTITUTION_LAW,
            summary = "Landmark decentralization statute devolving healthcare, agriculture, and basic services to provinces, cities, municipalities, and barangays.",
            letFocusPoints = listOf(
                "Local autonomy and devolution of national functions.",
                "Katarungang Pambarangay (Barangay Justice System) conciliation.",
                "Local revenue generation and National Tax Allotment (IRA)."
            ),
            citation = "Republic Act No. 7160. (1991). An Act Providing for a Local Government Code of 1991. Official Gazette."
        ),
        CuratedSource(
            id = "src_locke_treatise",
            domainId = "dom_world_history",
            title = "Second Treatise of Government",
            authorOrAgency = "John Locke",
            yearOrEdition = "1689",
            category = SourceCategory.PRIMARY_DOCUMENT,
            summary = "Foundational Enlightenment political text arguing for natural rights (life, liberty, property), consent of the governed, and the right of revolution.",
            letFocusPoints = listOf(
                "Social contract theory contrasted with Thomas Hobbes' Leviathan.",
                "Direct influence on US Declaration of Independence and Malolos Constitution."
            ),
            citation = "Locke, J. (1689). Two Treatises of Government. London: Awnsham Churchill."
        ),
        CuratedSource(
            id = "src_asean_bangkok",
            domainId = "dom_world_history",
            title = "The ASEAN Declaration (Bangkok Declaration) & ASEAN Charter",
            authorOrAgency = "Association of Southeast Asian Nations",
            yearOrEdition = "1967 / Charter 2007",
            category = SourceCategory.PRIMARY_DOCUMENT,
            summary = "Founding regional charter signed by Indonesia, Malaysia, Philippines, Singapore, and Thailand promoting regional peace, economic growth, and non-interference.",
            letFocusPoints = listOf(
                "Five founding states & Aug 8, 1967 date.",
                "Three ASEAN Community Pillars (APSC, AEC, ASCC).",
                "Zone of Peace, Freedom and Neutrality (ZOPFAN, 1971)."
            ),
            citation = "ASEAN Secretariat. (1967). The ASEAN Declaration (Bangkok Declaration). Jakarta: ASEAN."
        ),
        CuratedSource(
            id = "src_diamond_guns",
            domainId = "dom_world_history",
            title = "Guns, Germs, and Steel: The Fates of Human Societies",
            authorOrAgency = "Jared Diamond",
            yearOrEdition = "1997",
            category = SourceCategory.HISTORIOGRAPHY,
            summary = "Comparative world history analyzing how biogeography, domesticable crops/animals, and east-west continental axes shaped early state formation.",
            letFocusPoints = listOf(
                "Neolithic Revolution in the Fertile Crescent.",
                "Environmental and geographic factors vs. cultural determinism."
            ),
            citation = "Diamond, J. (1997). Guns, Germs, and Steel. New York: W. W. Norton."
        ),
        CuratedSource(
            id = "src_ra10121_drrm",
            domainId = "dom_geography",
            title = "Republic Act No. 10121: Philippine DRRM Act of 2010",
            authorOrAgency = "NDRRMC / Congress of the Philippines",
            yearOrEdition = "2010",
            category = SourceCategory.CONSTITUTION_LAW,
            summary = "Establishes the National Disaster Risk Reduction and Management Council and shifts Philippine disaster governance toward proactive risk reduction.",
            letFocusPoints = listOf(
                "Four thematic areas and lead agencies (DOST, DILG, DSWD, NEDA).",
                "Role of Local DRRM Councils and Quick Response Funds."
            ),
            citation = "Republic Act No. 10121. (2010). Philippine Disaster Risk Reduction and Management Act of 2010."
        ),
        CuratedSource(
            id = "src_psa_geo_atlas",
            domainId = "dom_geography",
            title = "Philippine Statistical Yearbook & Geohazard Profiles",
            authorOrAgency = "Philippine Statistics Authority (PSA) & NAMRIA",
            yearOrEdition = "Annual Compendium",
            category = SourceCategory.ECONOMIC_GEO_DATA,
            summary = "Authoritative national geographic, demographic, and regional administrative reference covering Philippine regions, islands (7,641), and climate patterns.",
            letFocusPoints = listOf(
                "18 Administrative Regions (including BARMM and Negros Island Region).",
                "Coronas Climate Types I–IV and monsoon cycles (Amihan/Habagat)."
            ),
            citation = "Philippine Statistics Authority. (2024). Philippine Statistical Yearbook. Quezon City: PSA."
        ),
        CuratedSource(
            id = "src_mankiw_econ",
            domainId = "dom_economics",
            title = "Principles of Economics & Philippine Monetary Primers",
            authorOrAgency = "N. Gregory Mankiw & Bangko Sentral ng Pilipinas (BSP)",
            yearOrEdition = "Core Reference",
            category = SourceCategory.ECONOMIC_GEO_DATA,
            summary = "Foundational synthesis of microeconomic equilibrium, elasticity, market structures, GDP accounting, and BSP inflation-targeting monetary policy.",
            letFocusPoints = listOf(
                "Ten Principles of Economics (trade-offs, opportunity cost, incentives).",
                "BSP monetary tools: RRP policy rate, reserve requirement, open market operations."
            ),
            citation = "Mankiw, N. G. (2021). Principles of Economics; Bangko Sentral ng Pilipinas Monetary Policy Primers."
        ),
        CuratedSource(
            id = "src_smith_wealth",
            domainId = "dom_economics",
            title = "An Inquiry into the Nature and Causes of the Wealth of Nations",
            authorOrAgency = "Adam Smith",
            yearOrEdition = "1776",
            category = SourceCategory.PRIMARY_DOCUMENT,
            summary = "Classic founding text of modern economics introducing division of labor, free markets, and the 'invisible hand' of price coordination.",
            letFocusPoints = listOf(
                "Critique of Mercantilism and defense of free trade.",
                "Division of labor (pin factory example) driving productivity."
            ),
            citation = "Smith, A. (1776). The Wealth of Nations. London: W. Strahan and T. Cadell."
        ),
        CuratedSource(
            id = "src_enriquez_sikolohiya",
            domainId = "dom_culture",
            title = "From Colonial to Liberation Psychology: The Philippine Experience",
            authorOrAgency = "Virgilio G. Enriquez",
            yearOrEdition = "1992 (UP Press)",
            category = SourceCategory.HISTORIOGRAPHY,
            summary = "Foundational treatise on Sikolohiyang Pilipino identifying Kapwa (shared identity) as the core value underlying Filipino social interaction.",
            letFocusPoints = listOf(
                "Kapwa as core value; Kagandahang-loob as linking socio-personal value.",
                "Confrontative surface values (Bahala na, Lakas ng loob, Pakikibaka) vs. accommodative ones (Hiya, Utang na loob, Pakikisama)."
            ),
            citation = "Enriquez, V. G. (1992). From Colonial to Liberation Psychology. Quezon City: UP Press."
        ),
        CuratedSource(
            id = "src_ra8371_ipra",
            domainId = "dom_culture",
            title = "Republic Act No. 8371: Indigenous Peoples' Rights Act (IPRA)",
            authorOrAgency = "Congress of the Philippines / NCIP",
            yearOrEdition = "1997",
            category = SourceCategory.CONSTITUTION_LAW,
            summary = "Recognizes, protects, and promotes the rights of Indigenous Cultural Communities (ICCs/IPs) including ancestral domains and FPIC.",
            letFocusPoints = listOf(
                "Four Bundles of Rights under IPRA.",
                "Free, Prior, and Informed Consent (FPIC) requirement and CADT titles."
            ),
            citation = "Republic Act No. 8371. (1997). The Indigenous Peoples' Rights Act of 1997. Official Gazette."
        ),
        CuratedSource(
            id = "src_constantino_miseducation",
            domainId = "dom_philosophy",
            title = "The Miseducation of the Filipino",
            authorOrAgency = "Renato Constantino",
            yearOrEdition = "1959 / 1966 Essay",
            category = SourceCategory.HISTORIOGRAPHY,
            summary = "Influential nationalist critique examining how colonial public education shaped Filipino cultural attitudes, language policy, and economic dependence.",
            letFocusPoints = listOf(
                "Role of education in decolonizing civic consciousness.",
                "Critical lens on Thomasite-era language and textbook framing."
            ),
            citation = "Constantino, R. (1966). The Miseducation of the Filipino. Quezon City: Foundation for Nationalist Studies."
        ),
        CuratedSource(
            id = "src_udhr_1948",
            domainId = "dom_philosophy",
            title = "Universal Declaration of Human Rights (UDHR)",
            authorOrAgency = "United Nations General Assembly",
            yearOrEdition = "Adopted Dec 10, 1948",
            category = SourceCategory.PRIMARY_DOCUMENT,
            summary = "Landmark 30-article international human rights proclamation establishing inherent dignity, civil liberties, and socio-economic protections for all people.",
            letFocusPoints = listOf(
                "December 10 Human Rights Day commemoration.",
                "Distinction between civil/political rights (Arts. 3–21) and economic/social/cultural rights (Arts. 22–27)."
            ),
            citation = "United Nations General Assembly. (1948). Universal Declaration of Human Rights (217 A III)."
        )
    )
}
