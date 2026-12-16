package com.example.domain.assessment

/**
 * Comprehensive, concept-specific per-choice rationalizations for built-in
 * Social Studies Specialization items (q001–q102).
 * Each entry maps questionId -> 4 explanations aligned to original choice indices 0..3.
 */
internal object BuiltInRationalesSocSci {
    val byQuestionId: Map<String, List<String>> = mapOf(
        "q001" to listOf(
            "Pure date and article memorization reflects an outdated factual-transmission model; recall alone without critical analysis or civic judgment cannot prepare learners for democratic life.",
            "Both the NCSS C3 Framework and DepEd's Araling Panlipunan Curriculum Guide establish civic competence—informed, reasoned, and ethical public participation—as the discipline's core goal.",
            "Social Studies is foundational general civic education for every citizen across professions, not a narrow pre-law or civil-service vocational track.",
            "Economic formulas belong primarily to quantitative microeconomics and macroeconomics; Social Studies integrates history, civics, geography, culture, and economics rather than testing math drills."
        ),
        "q002" to listOf(
            "Citizenship Transmission relies on teacher-led inculcation of dominant values and accepted heritage narratives rather than open student investigation of contested local ordinances.",
            "Chronological Fact Mastery emphasizes sequencing historical dates and events linearly without weighing stakeholder trade-offs or formulating public policy.",
            "Reflective Inquiry (rooted in John Dewey and Shirley Engle) immerses students in identifying value-laden social problems, evaluating competing evidence, and justifying civic decisions.",
            "Positivist Empiricism treats social inquiry as strictly value-neutral statistical hypothesis testing, avoiding normative debate over what public policy a community ought to adopt."
        ),
        "q003" to listOf(
            "Spiral progression (Bruner) revisits foundational concepts like rights and citizenship across Grade 4, Grade 8, and Grade 10, deepening analytical complexity as learners mature cognitively.",
            "Modular fragmentation breaks lessons into disconnected, self-contained packets without intentional vertical continuity or increasing analytical depth across grade levels.",
            "Chronological isolation teaches each historical period once in a single grade and never systematically revisits enduring civic themes across elementary and secondary stages.",
            "Subject-centered tracking separates learners into fixed ability streams rather than organizing how recurring concepts evolve across K to 12 grade levels."
        ),
        "q004" to listOf(
            "Internal criticism evaluates the truthfulness, bias, motive, and logical consistency of a document's claims after its physical authenticity has already been established.",
            "External criticism (lower criticism) tests whether a source is physically genuine and non-forged by inspecting provenance, paper watermarks, iron-gall ink chemistry, and anachronisms.",
            "Hermeneutic triangulation combines interpretive textual readings across sources, which analyzes meaning rather than verifying the physical age of paper and ink.",
            "Oral corroboration cross-checks written claims against spoken testimonies of witnesses, whereas laboratory examination of ink and watermarks inspects material authenticity."
        ),
        "q005" to listOf(
            "Participant observation is an ethnographic fieldwork technique for studying living cultures through immersion, which cannot test the authenticity of an archival legal text.",
            "By uncovering anachronistic Spanish vocabulary and a fabricated 1433 author, William Henry Scott used rigorous historical criticism to prove Jose E. Marco's Code of Kalantiaw was a 20th-century hoax.",
            "Structural functionalism is a sociological theory explaining how institutions maintain social stability, not an evidentiary method for detecting historical forgeries.",
            "Quantitative content sampling counts recurring words or themes in large media corpora rather than verifying physical provenance and linguistic anachronisms."
        ),
        "q006" to listOf(
            "A 2015 textbook is a tertiary or secondary synthesis compiled more than a century after 1898 by authors summarizing earlier historical studies.",
            "Teodoro Agoncillo's classic monograph is a scholarly secondary source written decades later that interprets primary documents from the Malolos period.",
            "The signed 1899 Malolos Constitution and official session minutes are firsthand contemporaneous records produced directly by participants during the Congress itself.",
            "An online encyclopedia entry is a tertiary reference summary digesting existing secondary literature rather than original 1898 archival evidence."
        ),
        "q007" to listOf(
            "Quasi-experimental design manipulates an intervention across non-randomized comparison groups to test causal effects quantitatively, not to interpret lived indigenous rituals.",
            "Ethnography relies on prolonged community immersion and participant observation to uncover shared cultural beliefs, symbols, and local watershed meanings.",
            "Correlational surveys measure statistical associations across standardized questionnaires, lacking the sustained cultural immersion needed to interpret sacred rituals.",
            "Meta-analysis statistically pools quantitative effect sizes from previously published studies rather than conducting original community fieldwork."
        ),
        "q008" to listOf(
            "Triangulation strengthens evidence quality after ethics approval is secured; combining datasets never waives informed consent or institutional ethics oversight.",
            "Methodological triangulation cross-verifies interviews, census figures, and archives so single-method biases cancel out and research conclusions gain stronger credibility and validity.",
            "Triangulation deliberately integrates both qualitative voices (interviews, archives) and quantitative counts (census data) rather than restricting publication to numbers.",
            "Combining archival, interview, and census analysis demands deeper validation work across multiple data streams, typically lengthening rather than shortening fieldwork."
        ),
        "q009" to listOf(
            "Copying constitutional text verbatim produces passive mechanical recall without engaging students in resolving conflicting public values or defending legal arguments.",
            "Oliver and Shaver's Jurisprudential Inquiry Model trains learners to distinguish factual from value disputes and defend policy stances using constitutional and legal principles.",
            "A true-false diagnostic quiz checks baseline recall before reading, whereas Jurisprudential Inquiry centers on structured Socratic dialogue and legal reasoning.",
            "Watching a silent documentary without debate exposes learners to information passively without testing competing public claims or constitutional trade-offs."
        ),
        "q010" to listOf(
            "A Fishbone (Ishikawa) diagram branches multiple root causes—such as currency pegs, short-term foreign debt, and speculative panic—leading clearly into the 1997 crisis effect.",
            "A pie chart displays proportional slices summing to 100% of a static whole at one moment rather than tracing multi-factor historical causality.",
            "An alphabetical glossary matrix sorts vocabulary definitions alphabetically by first letter, offering no causal structure among economic triggers.",
            "A bar histogram plots numerical frequency distributions across continuous intervals rather than mapping qualitative causes and historical effects."
        ),
        "q011" to listOf(
            "A matching-type test of presidential birthdates measures isolated factual memorization rather than a student's ability to corroborate documents and build historical arguments.",
            "A Document-Based Question (DBQ) essay paired with an analytic rubric directly evaluates primary-source corroboration, thesis construction, and criterion-specific historical reasoning.",
            "A speed-reading drill measures decoding fluency and skimming pace on textbook headings without assessing analytical writing or historical evidence use.",
            "Dictating the Preamble checks spelling and verbatim transcription accuracy, offering no measure of evidence-based historical argumentation."
        ),
        "q012" to listOf(
            "'Panahon, Pagpapatuloy at Pagbabago' centers on historical chronology, continuity, and social transformation over time rather than resource allocation.",
            "'Kultura, Pagkakakilanlan at Pagkabansa' explores heritage, shared symbols, arts, and Filipino nationhood rather than economic scarcity and markets.",
            "'Produksyon, Distribusyon at Pagkonsumo' anchors economic literacy across grades, covering scarcity, choice, goods production, market exchange, and sustainable consumption.",
            "'Kapangyarihan, Awtoridad at Pamamahala' examines political institutions, constitutional governance, citizenship rights, and leadership rather than production processes."
        ),
        "q013" to listOf(
            "Dated Saka 822 (900 CE), the copperplate predates Ferdinand Magellan's 1521 arrival and Miguel Lopez de Legazpi's 1565 Spanish settlement by more than six centuries.",
            "Inscribed in Kawi script using Old Malay with Sanskrit and Old Tagalog terms, this 900 CE debt acquittal is the earliest known Philippine written record, proving pre-colonial literacy and Java-Luzon links.",
            "The 1521 blood compact between Magellan and Rajah Humabon in Cebu is recorded in Antonio Pigafetta's chronicle, not on the 10th-century Laguna copperplate.",
            "The Sultanate of Sulu was founded around 1450 CE in Mindanao and followed Islamic governance under the Ruma Bichara, centuries after the 900 CE Luzon document."
        ),
        "q014" to listOf(
            "Pre-colonial nobility belonged to the maginoo or datu class; both aliping namamahay and saguiguilid stood within the dependent or servile social stratum rather than warrior nobility.",
            "Plasencia's chronicle explains that aliping namamahay kept independent homes, families, and property while rendering seasonal tribute, whereas saguiguilid resided inside the master's household.",
            "The Ruma Bichara was the council of datus advising the Sultan of Sulu in Islamic Mindanao; Tagalog barangays governed without a Ruma Bichara, and dependents held no council votes.",
            "Namamahay and saguiguilid were indigenous pre-colonial Tagalog social classifications documented before encomienda labor systems were imposed by Spain."
        ),
        "q015" to listOf(
            "Rajah Sulayman was the Muslim ruler of pre-colonial Maynila along the Pasig River who defended Manila against Martin de Goiti in 1570–1571.",
            "Sayyid Abu Bakr, known as Sultan Sharif ul-Hashim, married Princess Paramisuli and established the Sultanate of Sulu around 1450 CE with the Ruma Bichara advisory council.",
            "Lapu-Lapu was the chieftain of Mactan Island in the Visayas who resisted Ferdinand Magellan in 1521, not an Islamic sultan in 15th-century Sulu.",
            "Sultan Muhammad Dipatuan Kudarat united the Sultanate of Maguindanao in the 17th century against Spanish expeditions, roughly two centuries after Sulu's founding."
        ),
        "q016" to listOf(
            "Alcalde Mayor was a Spanish colonial provincial governor heading a pacified province (alcaldia) and granted the indulto de comercio trading privilege.",
            "Predominantly women and gender-nonconforming specialists, the Visayan babaylan and Tagalog catalonan led healing, sacred rituals, and oral community wisdom before colonization.",
            "Cabeza de Barangay was the colonial-era barrio tax collector appointed under Spanish rule (often a co-opted pre-colonial datu), not a spiritual healer.",
            "Gobernadorcillo was the highest local town executive open to native Filipinos or mestizos in a Spanish colonial pueblo, serving administrative and judicial duties."
        ),
        "q017" to listOf(
            "Manila-Acapulco Galleon tariffs were governed by mercantilist royal decrees and boleta quotas in Manila, unrelated to inland barangay resettlement.",
            "Reduccion relocated scattered barangays into compact pueblos 'bajo el son de la campana' (within earshot of church bells) so friars and officials could tax, govern, and evangelize efficiently.",
            "Forced shipbuilding and timber labor (polo y servicio) expanded under Spanish colonial rule rather than being abolished by reduccion.",
            "Filipino representation in the Spanish Cortes emerged briefly only in the 19th century (beginning with Ventura de los Reyes in 1810), long after early reduccion."
        ),
        "q018" to listOf(
            "Bandala was the compulsory sale of agricultural produce—often rice or quota crops—to the colonial government at artificially low prices or promissory notes.",
            "Polistas could avoid 40 days of unpaid annual construction or shipyard labor by paying the falla, a daily exemption fee of one-and-a-half reales per day.",
            "Situado (real situado) was the annual silver subsidy shipped from New Spain (Mexico) to help finance Spanish colonial administration in Manila.",
            "Boleta was a ticket granting cargo space aboard the Manila-Acapulco Galleon trade, not a labor-exemption tax paid by ordinary polistas."
        ),
        "q019" to listOf(
            "This reverses both movements: ilustrados in Madrid sought peaceful assimilation and Spanish Cortes seats, whereas Andres Bonifacio's Katipunan organized armed separation.",
            "The Propaganda Movement campaigned through essays and newspapers for equal rights and provincial assimilation under Spain; concluding peaceful appeals failed, the KKK pursued full independence via revolution.",
            "Peninsulares were Spaniards born in Spain; the Propaganda Movement was spearheaded by Filipino ilustrados (Rizal, del Pilar, Lopez Jaena) and the KKK by Manila workers and patriots.",
            "La Solidaridad was the organ of the Propaganda Movement edited by Lopez Jaena and del Pilar in Spain; the Katipunan published Kalayaan secretly in Manila in 1896."
        ),
        "q020" to listOf(
            "Marcelo H. del Pilar later succeeded as editor in late 1889 when La Solidaridad relocated from Barcelona to Madrid, writing powerfully under 'Plaridel'.",
            "Renowned orator Graciano Lopez Jaena founded and edited the maiden issue of La Solidaridad in Barcelona on February 15, 1889.",
            "Antonio Luna contributed incisive essays under the pen name 'Taga-ilog' and later commanded revolutionary forces, rather than serving as founding editor.",
            "Mariano Ponce served as managing secretary and prolific contributor ('Tikbalang', 'Naning', 'Kalipulako') supporting La Solidaridad's operations."
        ),
        "q021" to listOf(
            "Emilio Jacinto ('Brains of the Katipunan') authored the Kartilya ng Katipunan and edited Kalayaan during Bonifacio's leadership, before Aguinaldo's Malolos cabinet.",
            "Apolinario Mabini, the 'Brains of the Revolution', wrote El Verdadero Decalogo to anchor civic morality and served as President Aguinaldo's premier adviser.",
            "Felipe Calderon was the jurist who drafted the Malolos Constitution in 1898–1899 and debated Mabini over executive versus legislative supremacy.",
            "Pio Valenzuela was a physician and Katipunan leader dispatched by Bonifacio to consult Jose Rizal in Dapitan in 1896."
        ),
        "q022" to listOf(
            "The Malolos Constitution established a democratic, representative republic grounded in popular sovereignty rather than a hereditary or absolute monarchy.",
            "Felipe Calderon's charter created a strong unicameral Assembly of Representatives superior to the president and—after intense floor debate—affirmed separation of Church and State.",
            "Contrary to keeping friars in power, delegates voted narrowly to separate Church and State and curtailed friar political influence over civil governance.",
            "Title IV of the Malolos Constitution explicitly safeguarded individual property rights alongside due process and freedom of expression."
        ),
        "q023" to listOf(
            "The 1909 Payne-Aldrich Tariff Act established partial free trade between the Philippines and the United States without creating a Filipino Senate or independence pledge.",
            "The 1916 Jones Law (Philippine Autonomy Act) replaced the appointive Philippine Commission with an elected Senate and pledged independence once a stable government existed.",
            "Passed in 1933, the Hare-Hawes-Cutting Act offered a 10-year transition to independence but was rejected by the Philippine Legislature over military-base clauses.",
            "The 1946 Bell Trade Act regulated post-war preferential trade, currency pegging, and Parity Rights after Congress had already fixed July 4, 1946 independence."
        ),
        "q024" to listOf(
            "Sergio Osmena served as Vice President of the Philippine Commonwealth and succeeded Manuel L. Quezon in 1944, rather than presiding over the 1934 convention.",
            "Statesman and jurist Claro M. Recto was elected President of the 1934–1935 Constitutional Convention tasked with drafting the charter required by the Tydings-McDuffie Act.",
            "Manuel A. Roxas served as an influential delegate (among the 'Seven Wise Men') and later became first President of the post-war Third Republic.",
            "Jose Yulo served as Speaker of the National Assembly and Chief Justice during the Commonwealth and wartime years, not convention president."
        ),
        "q025" to listOf(
            "Carlos P. Garcia championed the 'Filipino First' economic policy (1957–1961) to prioritize Filipino enterprises before Macapagal's term.",
            "Ramon Magsaysay (1953–1957) focused on anti-Huk agrarian resettlement (EDCOR) and grassroots barrio development before his death in 1957.",
            "President Diosdado Macapagal issued Proclamation No. 28 in May 1962 shifting Independence Day to June 12 to honor the 1898 Kawit declaration (later codified in RA 4166).",
            "Elpidio Quirino (1948–1953) steered post-war reconstruction and early Cold War diplomacy while Independence Day remained observed on July 4."
        ),
        "q026" to listOf(
            "Filipino women won suffrage earlier in a 1937 Commonwealth plebiscite under the 1935 Constitution, unrelated to post-war US rehabilitation conditions.",
            "Parity Rights forced a 1947 constitutional amendment giving US citizens equal rights with Filipinos to exploit natural resources and run public utilities in exchange for full war-damage funds.",
            "The Central Bank of the Philippines (RA 265) was created in 1948–1949 to manage monetary policy, not via the Bell Trade Act's constitutional rider.",
            "The 1935 Constitution had already been amended in 1940 to restore a bicameral Congress, which remained intact after liberation."
        ),
        "q027" to listOf(
            "MAKAPILI (Makabayang Katipunan ng mga Pilipino) collaborated with Japanese occupation forces against Filipino guerrillas.",
            "HUKBALAHAP (Hukbong Bayan Laban sa Hapon), organized in 1942 in Central Luzon, resisted Japan and later continued as the HMB peasant rebellion under Luis Taruc.",
            "Kalibapi was the single Japanese-sponsored political party operating during the Second Philippine Republic under occupation.",
            "The Sakdalista movement led by Benigno Ramos staged a 1935 agrarian uprising against American-era tenancy and taxation years before World War II."
        ),
        "q028" to listOf(
            "Bail is governed separately under Article III, Section 13 and is denied when evidence of guilt is strong in capital offenses.",
            "Article III, Section 12(1) guarantees Miranda-style custodial rights: remaining silent and having competent, independent counsel preferably of one's own choice.",
            "Philippine criminal procedure operates through bench trials presided over by judges rather than an Anglo-American 12-person citizen jury.",
            "Routine booking steps such as photographing and fingerprinting do not violate custodial interrogation safeguards against coerced confessions."
        ),
        "q029" to listOf(
            "Police Power regulates liberty and property to protect public health, safety, and morals without permanently transferring title or paying compensation.",
            "Eminent Domain authorizes the State to take private property for genuine public use—such as highways or schools—upon payment of just compensation (Art. III, Sec. 9).",
            "Taxation empowers the State to raise revenue equitably from citizens and enterprises to fund public services rather than expropriating specific land parcels.",
            "Judicial Review is the Supreme Court's constitutional duty to invalidate grave abuse of discretion or unconstitutional laws, not a property-taking power."
        ),
        "q030" to listOf(
            "The Supreme Court does not initiate or vote on Articles of Impeachment; the House initiates while the Senate sits as the impeachment court.",
            "Under Article XI, Section 3, the House of Representatives holds exclusive power to initiate impeachment (1/3 vote sends articles directly to trial), and the Senate has sole power to try and convict (2/3 vote).",
            "Neither the Ombudsman nor the Senate initiates impeachment complaints against impeachable national officials.",
            "COMELEC supervises elections and the Sandiganbayan tries lower-level graft cases, whereas Article XI impeachment belongs strictly to Congress."
        ),
        "q031" to listOf(
            "A Writ of Mandamus compels a public official or board to perform a clear ministerial legal duty they unlawfully neglect.",
            "Adopted by the Supreme Court in 2007 (A.M. No. 07-9-12-SC), the Writ of Amparo specifically protects life, liberty, and security against extralegal killings or enforced disappearances.",
            "A Writ of Certiorari corrects grave abuse of discretion amounting to lack or excess of jurisdiction by a lower court or tribunal.",
            "Quo Warranto tests an official's legal title or eligibility to hold public office rather than shielding citizens from enforced disappearance."
        ),
        "q032" to listOf(
            "CHR and the Office of the Ombudsman are independent constitutional bodies under separate Articles (XIII and XI), while NEDA is an executive planning agency.",
            "Article IX designates CSC (civil service merit), COMELEC (elections), and COA (public audit) as the three fiscally autonomous Constitutional Commissions.",
            "DOJ, DILG, and DFA are line departments within the Executive Branch under the President's control and supervision.",
            "Bangko Sentral, SEC, and NBI are statutory financial and investigative agencies created by legislation rather than Article IX."
        ),
        "q033" to listOf(
            "Rather than abolishing barangays, RA 7160 strengthened the barangay as the basic political unit and expanded Katarungang Pambarangay.",
            "The Local Government Code of 1991 devolved health, agriculture, social welfare, and local public works alongside increased National Tax Allotment shares and local taxing powers.",
            "RA 7160 decentralized real property, business, and local revenue powers to provinces, cities, and municipalities instead of centralizing them in Malacanang.",
            "Local chief executives remain democratically elected by constituents for three-year terms, not appointed by the military."
        ),
        "q034" to listOf(
            "Ten percent underrepresents the constitutional party-list seat allocation guaranteed under Article VI, Section 5(2).",
            "Article VI, Section 5(2) mandates that party-list representatives constitute 20% of the total membership of the House of Representatives, ensuring marginalized and underrepresented voice.",
            "One-third is the House vote threshold to transmit an impeachment complaint, not the party-list share of House seats.",
            "Fifty percent of House seats are not reserved for party-lists; roughly 80% come from legislative districts and 20% from party-lists."
        ),
        "q035" to listOf(
            "RA 6657 (Comprehensive Agrarian Reform Law of 1988) extended land redistribution across both public and private agricultural lands regardless of crop.",
            "PD 27 (1972) limited land reform emancipation strictly to tenanted private rice and corn lands.",
            "RA 3844 (1963) abolished share tenancy in favor of agricultural leasehold under President Macapagal without covering all private estates.",
            "RA 8435 (1997) focused on agricultural modernization, irrigation, and competitiveness rather than comprehensive land redistribution."
        ),
        "q036" to listOf(
            "Jovito Salonga was a prominent Senate President and statesman after 1987, not president of the 1986 Constitutional Commission.",
            "Former Supreme Court Justice Cecilia Munoz-Palma presided over the 48-member Constitutional Commission appointed in 1986 to frame the post-EDSA charter.",
            "Ambrosio Padilla served as Vice-President of the 1986 Constitutional Commission alongside Munoz-Palma.",
            "Fr. Joaquin Bernas, S.J., was an influential constitutional scholar and member of the 1986 ConCom, not its presiding officer."
        ),
        "q037" to listOf(
            "Babylon was an authoritarian Mesopotamian monarchy whose laws enforced strict class hierarchies (nobles, commoners, slaves), not universal democracy.",
            "Carved publicly on a basalt stele, Hammurabi's Code established visible, uniform statutory standards so legal punishments became predictable and state-enforced.",
            "Hammurabi's Code regulated and protected slavery as an institution, assigning harsher fines when enslaved persons were harmed or harbored.",
            "Babylonian trade relied largely on weighed barley and silver bullion (shekels); paper currency originated centuries later in Tang/Song China."
        ),
        "q038" to listOf(
            "Chariot warfare reliefs characterize later Mesopotamian and Egyptian monuments, whereas Indus sites show remarkably little militaristic art.",
            "Mohenjo-Daro and Harappa display orthogonal grid streets, standardized kiln-baked brick ratios, public baths, and covered brick-lined drainage connected to homes.",
            "Stepped pyramids and mummified pharaohs belong to Old Kingdom Egypt along the Nile rather than the Indus River basin.",
            "Sanskrit epics belong to later Vedic/Indo-Aryan traditions, while the Indus script remains undeciphered today."
        ),
        "q039" to listOf(
            "The Qin Dynasty later unified China in 221 BCE using harsh Legalism after the Warring States period, centuries after the Shang overthrow.",
            "Upon toppling the Shang around 1046 BCE, Zhou rulers proclaimed Tianming (Mandate of Heaven): Heaven authorizes virtuous kings and transfers rule when rulers grow corrupt.",
            "The Han Dynasty (202 BCE–220 CE) institutionalized Confucian civil service examinations centuries after the Zhou formulated the Mandate of Heaven.",
            "The Ming Dynasty ruled from 1368 to 1644 CE after expelling Mongol rule, millennia after the Shang-Zhou transition."
        ),
        "q040" to listOf(
            "In Periclean Athens, adult freeborn male citizens gathered directly in the Ekklesia to debate and vote on laws, whereas the Philippines is a representative republic electing officials.",
            "Athenian democracy excluded women, metics (resident foreigners), and enslaved people from voting, whereas modern Philippine democracy grants universal adult suffrage.",
            "Prime ministers and parliamentary cabinets belong to modern Westminster parliamentary systems, not ancient Athenian assemblies.",
            "Isegoria—the equal right of citizens to address the Assembly—was a defining pillar of Athenian direct democracy."
        ),
        "q041" to listOf(
            "Emperor Diocletian split the Roman Empire into Eastern and Western administrative halves in 285 CE, more than seven centuries after 450 BCE.",
            "Inscribed on bronze tablets in the Roman Forum around 450 BCE, the Twelve Tables codified Rome's laws publicly so patrician judges could not manipulate unwritten customs against plebeians.",
            "Christianity emerged centuries later in the Roman Empire and was legalized by Constantine's Edict of Milan (313 CE), not banned in 450 BCE.",
            "Julius Caesar introduced the solar Julian calendar in 46 BCE, four centuries after the Twelve Tables."
        ),
        "q042" to listOf(
            "The Assyrians built a militarized Mesopotamian empire writing Akkadian cuneiform on clay tablets rather than a coastal phonetic alphabet.",
            "Phoenician Mediterranean maritime traders developed a compact 22-consonant alphabet around 1050 BCE that Greeks adapted with vowels and passed on to Latin script.",
            "The Hittites of Anatolia were famed for early iron metallurgy and cuneiform treaties with Egypt, not the 22-letter alphabet.",
            "The Achaemenid Persians used Aramaic and Old Persian scripts for imperial administration long after the Phoenician alphabet spread."
        ),
        "q043" to listOf(
            "Rather than retreating into monasteries, Renaissance humanists actively engaged urban civic politics and recovered pagan Greco-Roman classics.",
            "Renaissance Humanism (Petrarch, Erasmus, Pico della Mirandola) revived classical Greek and Roman texts to celebrate human dignity, critical reason, and active civic life.",
            "Wealthy Medici patrons and city-states lavishly funded painters, sculptors, and architects, fueling Renaissance art rather than banning patronage.",
            "Humanists and Reformers embraced vernacular languages—such as Dante's Italian and Luther's German—alongside classical Latin."
        ),
        "q044" to listOf(
            "John Harrison perfected the marine chronometer in the 18th century to determine longitude at sea, centuries after the Renaissance.",
            "Johannes Gutenberg's 1440s movable-type press slashed book costs and spread humanist classics and Martin Luther's Reformation pamphlets across Europe.",
            "Henry Bessemer patented his steelmaking converter in the 1850s during the Second Industrial Revolution.",
            "The magnetic compass originated in Han/Song China and reached medieval Mediterranean sailors well before 1440."
        ),
        "q045" to listOf(
            "In Leviathan (1651), Thomas Hobbes argued for an undivided absolute sovereign to prevent the violent chaos of the state of nature.",
            "Baron de Montesquieu argued in The Spirit of the Laws (1748) that liberty endures only when legislative, executive, and judicial powers are separated and check one another.",
            "Niccolo Machiavelli wrote The Prince (1513) advising Renaissance rulers on pragmatic statecraft and power retention rather than constitutional checks and balances.",
            "Jean-Jacques Rousseau emphasized popular sovereignty and the 'general will' in The Social Contract (1762) rather than tripartite institutional checks."
        ),
        "q046" to listOf(
            "Britain held abundant near-surface coal and iron ore, commercial capital, rising agricultural yields, navigable rivers, and secure property laws.",
            "Far from banning steam engines, British inventors (Newcomen, Watt) and textile entrepreneurs rapidly mechanized coal mining and cotton spinning.",
            "Great Britain is an island nation with extensive ports and coastal shipping—the opposite of a landlocked continent.",
            "Britain's early Statute of Monopolies and patent law protected inventors' commercial returns, encouraging rapid industrial innovation."
        ),
        "q047" to listOf(
            "The 1648 Peace of Westphalia ended Europe's Thirty Years' War and established territorial sovereignty.",
            "Signed in 1919, the Treaty of Versailles forced Germany to accept Article 231 war guilt, pay steep reparations, and surrender colonies and border territories.",
            "The 1494 Treaty of Tordesillas divided newly navigated non-European lands between Spain and Portugal along a meridian.",
            "The 1918 Treaty of Brest-Litovsk was a separate peace signed between Soviet Russia and the Central Powers exiting World War I early."
        ),
        "q048" to listOf(
            "After WWII, Allied powers divided Germany into four occupation zones (eventually East and West Germany), not twelve monarchies.",
            "Proposed in 1947 by US Secretary of State George Marshall, the European Recovery Program injected billions in aid to rebuild Western European economies and deter communist expansion.",
            "The Soviet Union organized the Warsaw Pact in 1955 as a military counter-alliance to NATO, opposite in purpose to the US Marshall Plan.",
            "The Suez Crisis occurred later in 1956 when Egypt nationalized the canal, unrelated to post-war Western European economic recovery."
        ),
        "q049" to listOf(
            "NATO was formed in 1949 as a US-led collective defense pact for North America and Western Europe, directly part of the Western Cold War bloc.",
            "The 1955 Asian-African Bandung Conference championed decolonization and neutrality outside superpower alliances, paving the way for the Non-Aligned Movement (NAM, 1961).",
            "The European Economic Community (1957 Treaty of Rome) integrated Western European trade and customs into what later became the European Union.",
            "The Triple Entente was the pre-World War I alliance uniting Britain, France, and Russia in 1907."
        ),
        "q050" to listOf(
            "Chandragupta Maurya founded the Mauryan Empire around 321 BCE and later abdicated toward Jain asceticism, whereas Ashoka fought the Kalinga War.",
            "Horrified by Kalinga's carnage, Emperor Ashoka embraced Buddhism, promoted ahimsa and social welfare, and carved dharma edicts on stone pillars across India.",
            "Akbar the Great was the 16th-century Mughal Emperor known for religious tolerance (Din-i Ilahi) nearly two millennia after the Mauryas.",
            "Babur founded the Mughal Empire in 1526 CE following the First Battle of Panipat, centuries after Ashoka's reign."
        ),
        "q051" to listOf(
            "The Taj Mahal was commissioned in the 17th century by Mughal Emperor Shah Jahan, more than a thousand years after the Gupta period.",
            "Gupta scholars such as Aryabhata advanced zero as a placeholder, the decimal system, pi estimates, astronomy, medicine, and classical Sanskrit literature (Kalidasa).",
            "Qin Shi Huang unified China in 221 BCE and linked early sections of the Great Wall.",
            "The 1854 Treaty of Kanagawa opened Japanese ports to the United States after Commodore Matthew Perry's arrival."
        ),
        "q052" to listOf(
            "Tokugawa Sakoku isolation lasted from the 1630s until 1853; the 1868 Meiji Restoration dismantled isolation to learn directly from Western powers.",
            "Under the banner 'Fukoku Kyohei' (Enrich the country, strengthen the military), Meiji leaders abolished samurai domains and built modern factories, railways, schools, and a conscript army.",
            "Far from ceding territory, Meiji Japan colonized and integrated Hokkaido as an integral northern frontier.",
            "The Meiji government actively sent students abroad (Iwakura Mission) and hired foreign technical advisers to import modern science and engineering."
        ),
        "q053" to listOf(
            "Brunei (1984), Vietnam (1995), and Laos (1997) joined ASEAN decades after the original 1967 founding.",
            "ASEAN's five founding members—Indonesia, Malaysia, the Philippines (Narciso Ramos), Singapore, and Thailand—signed the Bangkok Declaration on August 8, 1967.",
            "Japan and South Korea are ASEAN+3 dialogue partners, not ASEAN member states.",
            "Cambodia (1999) and Myanmar (1997) joined ASEAN later during its late-1990s expansion to ten Southeast Asian states."
        ),
        "q054" to listOf(
            "Centered at Palembang in Sumatra, the Srivijaya thalassocracy controlled the Strait of Malacca sea lanes and fostered Mahayana Buddhist scholarship across maritime Southeast Asia.",
            "Ayutthaya was a powerful Theravada Buddhist Siamese kingdom founded in mainland Thailand much later in 1351 CE.",
            "The Chola dynasty was a Tamil maritime empire based in southern India that actually raided Srivijaya in 1025 CE.",
            "Joseon was the Confucian Korean dynasty ruled by the Yi family from 1392 to 1897 CE."
        ),
        "q055" to listOf(
            "Realpolitik denotes pragmatic power politics prioritizing national self-interest over moral ideals, associated with Otto von Bismarck.",
            "Mahatma Gandhi united non-violent discipline (Ahimsa) with moral truth-force (Satyagraha) in non-cooperation campaigns such as the 1930 Salt March.",
            "Bushido was the feudal warrior honor code of Japanese samurai emphasizing loyalty and martial duty.",
            "Legalism was an authoritarian Warring States Chinese philosophy advocating strict rewards and harsh punishments."
        ),
        "q056" to listOf(
            "Absolute Location pinpoints an exact global coordinate (e.g., Manila at 14.5995° N, 120.9842° E) rather than neighboring landmarks.",
            "Relative Location describes where a place sits in relation to nearby places, bodies of water, or routes—such as north of Cavite along Manila Bay.",
            "Movement examines how people, goods, ideas, and information flow between regions over time.",
            "A Formal Region shares uniform measurable physical or political traits (like climate zones or provincial borders), not directional descriptions."
        ),
        "q057" to listOf(
            "4:00 AM would place a location roughly 120° West longitude (8 hours behind GMT), not 120° East.",
            "Earth rotates 15° per hour (360° ÷ 24). Traveling east adds 1 hour per 15°: 120° E ÷ 15° = +8 hours ahead of noon GMT, giving 8:00 PM.",
            "12:00 Midnight is 12 hours away from noon, corresponding to 180° longitude near the International Date Line.",
            "6:00 PM is +6 hours ahead of GMT, which corresponds to 90° E longitude (near Dhaka, Bangladesh) rather than 120° E."
        ),
        "q058" to listOf(
            "Greenland lies mostly between 60° N and 83° N inside the Arctic Circle—nowhere near the Equator.",
            "Because Mercator is a conformal cylindrical projection preserving true compass bearings for sailing, meridians stay parallel instead of converging, inflating area sharply toward the poles.",
            "Polar azimuthal projections center directly on a pole; the distortion on standard wall maps comes from Mercator's polar cylindrical stretching.",
            "The enlargement is a mathematical consequence of cylindrical map projection geometry, not intentional political falsification."
        ),
        "q059" to listOf(
            "Baguio and coastal Pangasinan share almost the exact same ~16° N latitude, so distance from the Tropic of Cancer is virtually identical.",
            "Higher elevation reduces air density and temperature by the environmental lapse rate (~6.5°C per 1,000 meters), keeping ~1,500 m Baguio cool year-round.",
            "Both provinces sit on western Luzon and experience strong southwest Habagat monsoon rains and cool northeast Amihan influence.",
            "Both Baguio and Pangasinan lie near 120° E longitude, equally far from the International Date Line around 180°."
        ),
        "q060" to listOf(
            "Divergent boundaries pull plates apart along mid-ocean ridges (like the Mid-Atlantic Ridge) rather than forming deep subduction trenches and explosive island arcs.",
            "Along a convergent subduction zone, the denser oceanic Philippine Sea Plate dives beneath the Eurasian/Sundaland margin, creating deep trenches and active volcanoes.",
            "Transform boundaries slide plates horizontally past one another (like the San Andreas Fault) without generating deep ocean trenches and volcanic chains.",
            "Philippine volcanoes form along active plate margins in the Pacific Ring of Fire, not in an isolated continental desert hotspot."
        ),
        "q061" to listOf(
            "Saluag Island in Sibutu, Tawi-Tawi marks the southernmost territorial point of the Philippine archipelago.",
            "Mavulis (historically Y'ami) Island in Itbayat, Batanes is the northernmost inhabited/garrisoned island of the Philippines.",
            "Siargao Island lies on the eastern Pacific edge of Mindanao in Surigao del Norte, far south of Luzon.",
            "Busuanga lies in the Calamian Islands of northern Palawan along the western West Philippine Sea margin."
        ),
        "q062" to listOf(
            "The Pasig River connects Laguna de Bay to Manila Bay over roughly 25 kilometers in Metro Manila.",
            "The Rio Grande de Mindanao (Pulangi) is the second-longest river system in the Philippines and the longest in Mindanao.",
            "Stretching roughly 505 kilometers northward through the Cagayan Valley across Nueva Vizcaya, Isabela, and Cagayan, the Cagayan River is the Philippines' longest.",
            "The Agusan River is the third-longest Philippine river, draining northeastern Mindanao."
        ),
        "q063" to listOf(
            "Habagat (Southwest Monsoon) blows warm, moisture-laden air from June to October, triggering intense western-seaboard rains and typhoon-enhanced flooding.",
            "Originating from cold Asian high-pressure systems between November and February, Amihan (Northeast Monsoon) brings cool, generally dry breezes across western Luzon.",
            "Trade winds over the Philippines blow from the North Pacific toward the Equator—not across the South Atlantic.",
            "The Harmattan is a dry, dusty West African trade wind blowing from the Sahara toward the Gulf of Guinea."
        ),
        "q064" to listOf(
            "Shielded from winter Amihan by the Cordillera and Sierra Madre yet exposed to summer Habagat, Type I climate has two pronounced seasons: dry Nov–Apr and wet May–Oct.",
            "No dry season with intense Nov–Jan rainfall characterizes Type II climate along eastern coasts (Bicol, Samar, Leyte, Caraga).",
            "Evenly distributed rainfall all year round describes Type IV climate (such as parts of Mindanao and eastern Luzon), not Western Luzon.",
            "The tropical maritime Philippines has no arid desert zones under PAGASA's four Coronas climate types."
        ),
        "q065" to listOf(
            "DOST serves as Vice-Chair for Disaster Prevention and Mitigation (hazard forecasting via PAGASA and PHIVOLCS).",
            "Under RA 10121, DSWD leads Disaster Response—managing relief operations, evacuation centers, and emergency social services.",
            "NEDA leads Disaster Rehabilitation and Recovery, coordinating post-disaster reconstruction and economic planning.",
            "DepEd participates in school safety and continuity of learning rather than acting as one of the four statutory NDRRMC thematic pillar leads (DOST, DILG, DSWD, NEDA)."
        ),
        "q066" to listOf(
            "Hazard refers to the physical typhoon event itself, whereas vulnerability reflects human socioeconomic fragility and structural exposure.",
            "In RA 10121 and UNDRR frameworks, Risk rises steeply when high exposure and structural vulnerability (fragile coastal homes) overwhelm local coping capacity.",
            "Mountainous provinces in Luzon and the Visayas frequently sustain severe typhoon rainfall, landslides, and wind impacts.",
            "Earthquakes, storm surges, floods, and high winds can all devastate poorly built structures."
        ),
        "q067" to listOf(
            "Traveling eastward across the International Date Line (e.g., Manila toward San Francisco) repeats a calendar day by subtracting one day.",
            "Crossing the International Date Line westward from Honolulu (UTC-10) toward Manila (UTC+8) advances the calendar forward by one day (e.g., Tuesday becomes Wednesday).",
            "Time zones shift across longitudes around the globe, requiring a 24-hour date adjustment at the 180° International Date Line.",
            "A single 12-hour shift cannot keep global dates aligned across a 24-hour planetary rotation."
        ),
        "q068" to listOf(
            "The Gobi Desert is a vast cold-winter rain-shadow desert spanning northern China and southern Mongolia.",
            "The Atacama Desert along coastal northern Chile is Earth's driest non-polar desert, much smaller than North Africa's belt.",
            "Covering roughly 9.2 million sq km across North Africa from the Atlantic to the Red Sea, the Sahara is the world's largest hot desert.",
            "The Kalahari is a semi-arid sandy savanna basin located in southern Africa rather than across North Africa."
        ),
        "q069" to listOf(
            "The 1982 UNCLOS codified archipelagic baselines and 200-nautical-mile EEZs, echoed domestically by PD 1599 (1978) and the Philippine Baselines Law (RA 9522).",
            "The 1898 Treaty of Paris drew rectangular colonial cession lines without establishing modern 200-nautical-mile UNCLOS maritime zones.",
            "The 1997 Kyoto Protocol regulated greenhouse gas emissions targets rather than ocean territorial and resource boundaries.",
            "The 1944 Bretton Woods Agreement founded the IMF and World Bank to manage post-WWII international finance."
        ),
        "q070" to listOf(
            "Because continental land heats up and cools down far faster than adjacent oceans, air-pressure gradients reverse seasonally—driving summer onshore Habagat and winter offshore Amihan.",
            "Lunar gravity drives twice-daily ocean tides, not six-month seasonal reversals in continental wind circulation.",
            "Arctic sea-ice melt alters polar albedo gradually over decades rather than causing annual Asian monsoon wind reversals.",
            "Subsea volcanism affects local geology and tsunamis without steering seasonal atmospheric pressure belts."
        ),
        "q071" to listOf(
            "₱800 is the direct accounting revenue gained from Marco's chosen action (tutoring), whereas opportunity cost measures the best alternative given up.",
            "Opportunity cost equals the value of the next best foregone alternative—the ₱650 cafe wage Marco sacrificed by choosing to tutor instead.",
            "Adding ₱800 + ₱650 double-counts mutually exclusive Saturday uses of time; Marco could never collect both amounts simultaneously.",
            "₱150 (₱800 − ₱650) represents the net economic advantage or gain of tutoring over the cafe shift, not the foregone cafe pay itself."
        ),
        "q072" to listOf(
            "Price-elastic demand (|PED| > 1) means buyers cut back quantity sharply—here, a 20% price rise would trigger more than a 20% drop in purchases.",
            "Because |%ΔQd / %ΔP| = 3% / 20% = 0.15 (< 1), coffee purchases respond very weakly to price hikes, defining price-inelastic demand typical of habitual goods.",
            "Unitary elasticity (|PED| = 1) requires percentage quantity changes to match percentage price changes identically (20% drop for a 20% rise).",
            "Perfectly elastic demand (|PED| = ∞) depicts a flat horizontal demand curve where any tiny price increase drives purchases immediately to zero."
        ),
        "q073" to listOf(
            "A market surplus occurs under a binding price FLOOR set above equilibrium, where artificially high prices incentivize sellers to produce more than buyers want.",
            "Setting a legal maximum price below market equilibrium encourages buyers to demand more rice while discouraging farmers/millers from supplying it, producing a shortage.",
            "Because quantity demanded exceeds quantity supplied at the capped price, shortages trigger rationing, hoarding, and longer consumer queues.",
            "Capping retail prices below market equilibrium compresses seller revenues and reduces farm profitability rather than boosting it."
        ),
        "q074" to listOf(
            "Perfect competition involves hundreds of small firms selling identical goods with zero entry barriers and no individual pricing power.",
            "An oligopoly is dominated by a few large, mutually interdependent firms (such as telcos and major airlines) shielded by steep capital and licensing barriers.",
            "Pure monopoly exists when a single seller controls an entire market with no close substitutes (e.g., a local water utility).",
            "Monopsony describes a market dominated by a single buyer (such as one regional hospital hiring all local nurses) rather than a few competing sellers."
        ),
        "q075" to listOf(
            "A retail discount changes the good's own price, causing buyers to move downward along the existing demand curve rather than shifting the curve itself.",
            "Non-price determinants—such as hotter weather preferences and higher household income for normal goods—shift the entire demand curve rightward at every price.",
            "Lower copper input costs decrease production expenses and shift the SUPPLY curve rightward, lowering price and moving along the demand curve.",
            "A factory shutdown shrinks production capacity and shifts the SUPPLY curve leftward rather than expanding consumer demand."
        ),
        "q076" to listOf(
            "Points lying OUTSIDE the bowed Production Possibilities Frontier represent combinations unattainable with current technology and inputs.",
            "A point strictly INSIDE the PPF shows the economy can produce more of both goods without sacrifice—signaling unemployment or idle, inefficiently allocated resources.",
            "Points lying directly ON the PPF boundary represent maximum productive efficiency where every input is fully utilized.",
            "Hyperinflation describes runaway monetary price acceleration, not physical resource underutilization inside a PPF."
        ),
        "q077" to listOf(
            "Gross Domestic Product (GDP) counts only final goods and services produced geographically inside Philippine territory, excluding overseas OFW labor income.",
            "Gross National Income (GNI, formerly GNP) adds net primary factor income earned abroad by Filipinos—including OFW remittances/compensation—to domestic GDP.",
            "The Producer Price Index (PPI) tracks wholesale price inflation received by domestic producers, unrelated to overseas workers' remittances.",
            "Tariff revenue measures customs taxes levied by the Bureau of Customs on imported merchandise rather than household remittance inflows."
        ),
        "q078" to listOf(
            "Expansionary fiscal policy is enacted by Congress and the Executive through higher public spending or tax cuts to stimulate growth, not BSP interest-rate hikes.",
            "Raising central bank policy interest rates shrinks credit growth, encourages saving, and cools excessive aggregate demand—textbook contractionary monetary policy.",
            "Automatic stabilizers (like progressive income taxes and unemployment outlays) adjust automatically with economic cycles without discretionary rate hikes.",
            "Tariff escalation raises customs duties on processed imports to shield domestic industries rather than managing domestic interest rates."
        ),
        "q079" to listOf(
            "Every shopper pays the same statutory 12% VAT rate on covered goods regardless of wealth; the rich do not pay a higher statutory rate.",
            "Because low-income households spend nearly 100% of their earnings on taxed essentials while wealthy families save more, VAT consumes a larger share of poor families' income.",
            "Basic processed goods, utilities, and retail items broadly carry VAT unless specifically exempt (such as raw unprocessed food)—it is not limited to luxury goods.",
            "Corporate net income is taxed under Corporate Income Tax (CREATE Law), whereas VAT is an indirect consumption tax passed along to final buyers."
        ),
        "q080" to listOf(
            "Labor hours per unit measure absolute productivity; comparative advantage hinges on relative trade-offs (opportunity cost), not having the highest labor input.",
            "Ricardo proved both countries gain from trade when each specializes in goods it produces at a lower relative opportunity cost—even if one holds absolute advantage in everything.",
            "Accumulating gold bullion through export surpluses reflects 17th-century Mercantilism rather than Ricardian mutual gains from comparative specialization.",
            "Specialization expands world output precisely so countries can trade surpluses and enjoy higher domestic consumption beyond their isolated PPFs."
        ),
        "q081" to listOf(
            "Perfect income equality across every citizen corresponds to a Gini coefficient of 0.0 (0%), where the Lorenz curve sits squarely on the 45° line of equality.",
            "A Gini coefficient approaching 1.0 (100%) shows extreme concentration of income or wealth in the hands of a tiny elite.",
            "Unemployment rates measure labor-market participation and joblessness rather than income distribution ratios.",
            "Inflation stability is measured by the Consumer Price Index (CPI), not the Lorenz-curve Gini coefficient."
        ),
        "q082" to listOf(
            "Demand-pull inflation results from 'too much money chasing too few goods' due to surging consumer, investment, or government spending.",
            "Spikes in essential production inputs—such as crude oil, freight, and electricity—raise production costs and shift aggregate supply leftward, triggering cost-push inflation.",
            "A deflationary spiral occurs when general price levels fall persistently while consumers delay purchases.",
            "A structural surplus refers to budget or agricultural oversupply causing downward rather than upward price pressure."
        ),
        "q083" to listOf(
            "Real GDP values output using constant base-year prices (via the GDP deflator), removing price inflation to isolate true growth in physical goods and services.",
            "Consumer credit ratios track household debt relative to income rather than adjusting aggregate economic output for inflation.",
            "The Balance of Payments summarizes a country's international trade, remittance, and financial transactions with the rest of the world.",
            "The Gini Index measures income inequality across households rather than real output growth."
        ),
        "q084" to listOf(
            "Keynesian counter-cyclical fiscal policy combats deep recessions by injecting public infrastructure spending and lowering taxes to revive aggregate demand and jobs.",
            "Cutting government spending and raising taxes during a recession are contractionary austerity steps that deepen unemployment and demand shortfalls.",
            "Freezing public payrolls and tightening interest rates shrink aggregate spending further during an economic downturn.",
            "Eliminating unemployment insurance weakens automatic stabilizers and strips purchasing power from laid-off households."
        ),
        "q085" to listOf(
            "Adam Smith's pin factory example showed that dividing complex tasks into specialized steps builds worker dexterity, cuts transition time, and sparks tool innovation.",
            "Adam Smith strongly criticized royal monopolies for restricting efficiency and raising prices; specialization worked through competitive market organization.",
            "Far from banning machinery, Smith noted that focusing on a single repetitive step frequently led workers to invent labor-saving tools and machines.",
            "Smith attacked mercantilist trade barriers and subsidies in Book IV of Wealth of Nations as distortions rather than the source of factory productivity."
        ),
        "q086" to listOf(
            "Ethnocentrism judges other peoples' customs strictly against the observer's own cultural standards, often branding differences as 'primitive' or inferior.",
            "Popularized by Franz Boas, cultural relativism insists on interpreting rituals and beliefs within the community's own cultural meanings and ecological context.",
            "Xenocentrism favors foreign products, lifestyles, or cultures as inherently superior to one's own local heritage.",
            "Cultural lag refers to delayed moral or legal adjustment following rapid technological change, not cross-cultural fieldwork attitudes."
        ),
        "q087" to listOf(
            "Culture shock is personal disorientation felt by an individual entering an unfamiliar culture, rather than society-wide institutional delay behind technology.",
            "William Ogburn defined cultural lag as the mismatch when material technology (like AI) advances faster than non-material norms, school rules, and legal ethics.",
            "Social assimilation describes minority groups gradually adopting the dominant society's language and lifestyle.",
            "Role strain occurs when conflicting demands arise within a single social role (e.g., a teacher torn between grading fairness and administrative pressure)."
        ),
        "q088" to listOf(
            "This reverses Sumner's distinction: folkways carry mild informal disapproval when broken, whereas serious violations of mores often become codified into criminal law.",
            "Sumner distinguished everyday social habits and etiquette (folkways) from deeply held moral norms tied to right and wrong (mores) whose breach triggers moral outrage.",
            "Both folkways and mores operate across family, economic, civic, and religious spheres—neither is confined solely to religion.",
            "Sociology carefully separates folkways, mores, taboos, and laws by the intensity of moral attachment and social sanctions."
        ),
        "q089" to listOf(
            "Structural Functionalism views institutions as cooperative organs working together to preserve social order, shared consensus, and stability.",
            "Derived from Karl Marx, Conflict Theory treats society as an arena of power struggles in which dominant classes shape institutions to protect wealth and privilege.",
            "Symbolic Interactionism zooms in on micro-level everyday face-to-face interactions, gestures, and shared symbols rather than macro class domination.",
            "Rational Choice models explain social outcomes as aggregated calculations of individual self-interest and incentives rather than coercive class power."
        ),
        "q090" to listOf(
            "Cooley emphasized social interaction—specifically perceived feedback from others—as the engine of self-identity, rather than biological heredity alone.",
            "Cooley's 'looking-glass self' builds identity in three steps: imagining how we appear to others, imagining their judgment, and developing self-feelings like pride or shame.",
            "State constitutions define civic rights and legal structures rather than explaining psychological micro-socialization in childhood and daily life.",
            "Macroeconomic inflation affects household purchasing power, not how interpersonal reflections form one's self-concept."
        ),
        "q091" to listOf(
            "Acculturation (or bicultural integration) occurs when migrants selectively adopt host-society language and work customs while preserving core heritage culture and identity.",
            "Total erasure would mean surrendering every trace of Filipino language, cuisine, and kinship ties—opposite to keeping them alive at home.",
            "Ethnocide refers to coercive destruction of a people's culture by a dominant state or force, not voluntary bilingual adaptation.",
            "Participating smoothly in host workplaces and language while honoring home traditions shows dual engagement rather than social isolation."
        ),
        "q092" to listOf(
            "Ningas cogon refers negatively to intense initial enthusiasm that fizzles quickly—not Enriquez's foundational relational virtue.",
            "Virgilio Enriquez established 'Kapwa' (shared identity / shared inner self: 'hindi iba sa akin') as the moral pivot of Sikolohiyang Pilipino.",
            "Colonial mentality describes uncritical preference for foreign culture and goods over indigenous Filipino identity.",
            "Individualism centers on an autonomous, self-contained ego rather than the deeply relational kapwa ethos of Filipino psychology."
        ),
        "q093" to listOf(
            "An executive order from trade authorities cannot bypass indigenous communities' statutory right to decide whether projects enter ancestral domains.",
            "Section 59 of RA 8371 (IPRA) requires genuine Free, Prior, and Informed Consent (FPIC) from the Indigenous Cultural Community, validated by the NCIP.",
            "Congress enacts national legislation; project clearance inside individual ancestral lands is governed by community FPIC rather than a House floor vote.",
            "Foreign investors must comply with IPRA consent procedures; their corporate approval cannot substitute for indigenous community consent."
        ),
        "q094" to listOf(
            "Created under RA 8371 (1997), the National Commission on Indigenous Peoples (NCIP) safeguards IP rights, oversees FPIC, and issues CADTs and CALTs.",
            "The NHCP preserves historical monuments, shrines, and Philippine historical research rather than adjudicating indigenous land titles.",
            "The PSA collects national censuses, civil registration, and economic statistics (inflation, GDP) rather than managing ancestral domain governance.",
            "CHED regulates colleges and universities across higher education, holding no mandate over indigenous domain titles."
        ),
        "q095" to listOf(
            "Bayanihan captures voluntary, unpaid communal solidarity—epitomized by neighbors lifting a nipa hut together or clearing disaster debris as shared duty.",
            "The padrino system refers negatively to patronage favoritism using personal connections to bypass merit in hiring or promotions.",
            "Manana habit describes chronic procrastination ('mamaya na'), delaying responsibilities rather than rallying immediately to help neighbors.",
            "Palakasan describes nepotistic power-brokering where political clout overrides fairness and rules."
        ),
        "q096" to listOf(
            "Wu wei is the Daoist ideal of effortless, unforced alignment with the natural flow of the Dao, not Confucian familial devotion.",
            "In Confucian ethics, Xiao (filial piety) teaches deep respect, care, and loyalty toward parents and ancestors as the training ground for social harmony.",
            "Karma is the Hindu/Buddhist moral law of cause and effect across intentional actions rather than a Confucian term for parental respect.",
            "Nirvana is the Buddhist liberation from craving and the cycle of rebirth (samsara), distinct from Confucian civic-familial ethics."
        ),
        "q097" to listOf(
            "Act Utilitarianism could justify lying if falsifying numbers yielded higher total welfare/funding in that particular case.",
            "Kantian Deontology forbids lying unconditionally under the Categorical Imperative because falsehood cannot be universalized and treats donors or citizens merely as tools.",
            "Ethical Egoism judges choices strictly by whether they maximize the actor's own self-interest rather than universal moral duty.",
            "Social Darwinism misapplies biological survival competition to justify power over vulnerable people rather than honoring universal human dignity."
        ),
        "q098" to listOf(
            "Aristotle treated wealth solely as an instrumental external good—never the definition of moral virtue, which lies in balanced character.",
            "In the Nicomachean Ethics, virtue is the Golden Mean between two vices—excess and deficiency—discerned in context through practical wisdom (phronesis).",
            "Moral virtue requires voluntary, reasoned deliberation and habit rather than mechanical compliance with authoritarian orders.",
            "Unlike strict Stoics, Aristotle held that virtuous people feel the right emotions at the right time and degree rather than suppressing all emotion."
        ),
        "q099" to listOf(
            "Nationalist historian Renato Constantino wrote 'The Miseducation of the Filipino' (1959), critiquing how American colonial schooling alienated Filipinos through English-only instruction.",
            "Gregorio Zaide authored widely used Philippine history textbooks and biographies, not this anti-colonial critique of US education.",
            "Nick Joaquin wrote literary classics and cultural essays (such as Culture and History) rather than 'The Miseducation of the Filipino'.",
            "Carlos Quirino was a distinguished biographer and National Artist for Historical Literature best known for works on Quezon, Rizal, and cartography."
        ),
        "q100" to listOf(
            "Spanish apologists blamed tropical climate or alleged racial laziness—the exact colonial myth Jose Rizal systematically refuted in his 1890 essay.",
            "In La Solidaridad (1890), Rizal cited early chronicles showing pre-colonial industry and proved polo y servicio, galleon monopolies, piracy raids, and insecure property crushed work incentives.",
            "Rizal pointed to pre-colonial metallurgy, shipbuilding, and regional trade as proof of thriving Filipino industriousness before colonization.",
            "Rizal noted vibrant indigenous rice farming and textile production across the islands prior to colonial exploitation and arbitrary exactions."
        ),
        "q101" to listOf(
            "Fascism subordinates individual liberty to an authoritarian nation-state, militarism, and single-party dictatorship.",
            "Classical and Modern Liberalism center legitimate government on individual civil liberties, constitutional limits, rule of law, and consent of the governed.",
            "Feudal Absolutism concentrates unchecked hereditary authority in a monarch and aristocratic estates without popular constitutional rights.",
            "Totalitarianism seeks total state control over public and private life, erasing independent civil society and individual dissent."
        ),
        "q102" to listOf(
            "Issued in 1215 in England, the Magna Carta restricted King John's arbitrary feudal taxation of barons centuries before the 1948 UN charter.",
            "Adopted by the UN General Assembly in Paris on December 10, 1948, the Universal Declaration of Human Rights established the foundational global standard of equal dignity and rights.",
            "GATT (1947) and subsequent Geneva trade rounds governed international tariff reductions rather than global human rights declarations.",
            "The 1957 Treaty of Rome established the European Economic Community; the 1998 Rome Statute later created the International Criminal Court."
        )
    )
}
