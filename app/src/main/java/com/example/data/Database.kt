package com.example.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@Database(entities = [Handout::class, Question::class, QuizStats::class, ForumPost::class, StudyPlanItem::class], version = 4, exportSchema = false)
abstract class AppDatabase : RoomDatabase() {
    abstract fun handoutDao(): HandoutDao
    abstract fun questionDao(): QuestionDao
    abstract fun quizStatsDao(): QuizStatsDao
    abstract fun forumDao(): ForumDao
    abstract fun studyPlanDao(): StudyPlanDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context, scope: CoroutineScope): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "cle_prep_database"
                )
                .fallbackToDestructiveMigration()
                .addCallback(AppDatabaseCallback(scope))
                .build()
                INSTANCE = instance
                instance
            }
        }
    }

    private class AppDatabaseCallback(
        private val scope: CoroutineScope
    ) : RoomDatabase.Callback() {
        override fun onCreate(db: SupportSQLiteDatabase) {
            super.onCreate(db)
            INSTANCE?.let { database ->
                scope.launch(Dispatchers.IO) {
                    populateInitialData(
                        database.handoutDao(),
                        database.questionDao(),
                        database.quizStatsDao(),
                        database.forumDao(),
                        database.studyPlanDao()
                    )
                }
            }
        }

        suspend fun populateInitialData(
            handoutDao: HandoutDao,
            questionDao: QuestionDao,
            quizStatsDao: QuizStatsDao,
            forumDao: ForumDao,
            studyPlanDao: StudyPlanDao
        ) {
            // Populate initial stats
            quizStatsDao.insertQuizStats(QuizStats(id = 1, correctCount = 0, totalAnswered = 0))

            // Populate 30-day study plan
            studyPlanDao.insertStudyPlanItems(listOf(
                // Criminal Law (Days 1-5)
                StudyPlanItem(
                    dayName = "Day 1",
                    subjectArea = "Criminal Law",
                    topicTitle = "CLJ 1: Intro to PCJS",
                    taskDescription = "Study the Five Pillars of the Philippine Criminal Justice System (PCJS). Memorize the roles and primary gatekeepers of each pillar."
                ),
                StudyPlanItem(
                    dayName = "Day 2",
                    subjectArea = "Criminal Law",
                    topicTitle = "CLJ 2: Human Rights & Bill of Rights",
                    taskDescription = "Review Article III of the Philippine Constitution. Focus on the rights of the accused, Miranda rights, and exclusionary rules."
                ),
                StudyPlanItem(
                    dayName = "Day 3",
                    subjectArea = "Criminal Law",
                    topicTitle = "CLJ 3: Criminal Law Book I",
                    taskDescription = "Master the concepts of felonies (dolo and culpa), stages of execution (attempted, frustrated, consummated), and circumstances affecting liability (justifying, exempting)."
                ),
                StudyPlanItem(
                    dayName = "Day 4",
                    subjectArea = "Criminal Law",
                    topicTitle = "CLJ 4: Criminal Law Book II",
                    taskDescription = "Review major felonies under the RPC: crimes against persons, property, national security, and public interest."
                ),
                StudyPlanItem(
                    dayName = "Day 5",
                    subjectArea = "Criminal Law",
                    topicTitle = "CLJ 5 & 6: Evidence & Criminal Procedure",
                    taskDescription = "Study admissibility of evidence, the Best Evidence Rule, hearsay exceptions, and the steps from arrest to prosecution."
                ),

                // Law Enforcement Administration (Days 6-10)
                StudyPlanItem(
                    dayName = "Day 6",
                    subjectArea = "Law Enforcement",
                    topicTitle = "LEA 1: PNP Organization & Mandate",
                    taskDescription = "Read RA 6975 and RA 8551. Focus on the PNP command structure, the role of NAPOLCOM, and the civilian-in-character mandate."
                ),
                StudyPlanItem(
                    dayName = "Day 7",
                    subjectArea = "Law Enforcement",
                    topicTitle = "LEA 2: Comparative Police Systems",
                    taskDescription = "Compare policing systems across ASEAN and global organizations (INTERPOL, ASEANAPOL). Master decentralized vs. centralized structures."
                ),
                StudyPlanItem(
                    dayName = "Day 8",
                    subjectArea = "Law Enforcement",
                    topicTitle = "LEA 3: Industrial Security & Intelligence",
                    taskDescription = "Review types of security (physical, document, personnel), barrier heights, security guard licensing, and basic police intelligence cycles."
                ),
                StudyPlanItem(
                    dayName = "Day 9",
                    subjectArea = "Law Enforcement",
                    topicTitle = "LEA 4: Patrol Operation & Tactics",
                    taskDescription = "Study patrol as the 'backbone' of PNP operations. Memorize the types of patrol (foot, mobile, motorcycle, bicycle) and response times."
                ),
                StudyPlanItem(
                    dayName = "Day 10",
                    subjectArea = "Law Enforcement",
                    topicTitle = "LEA 5 & 6: Police Administration & Records",
                    taskDescription = "Learn police personnel management, career progress, promotional guidelines, and records systems (criminal vs. administrative files)."
                ),

                // Crime Detection and Investigation (Days 11-15)
                StudyPlanItem(
                    dayName = "Day 11",
                    subjectArea = "Crime Investigation",
                    topicTitle = "CDI 1: Fundamentals of Investigation",
                    taskDescription = "Learn the three I's of investigation (Information, Interview/Interrogation, Instrumentation) and the cardinal 5W1H questions."
                ),
                StudyPlanItem(
                    dayName = "Day 12",
                    subjectArea = "Crime Investigation",
                    topicTitle = "CDI 2: Homicide & Special Investigations",
                    taskDescription = "Review crime scene preservation, the golden rule of investigation, death classifications, and identifying signs of murder vs. suicide."
                ),
                StudyPlanItem(
                    dayName = "Day 13",
                    subjectArea = "Crime Investigation",
                    topicTitle = "CDI 3: Traffic Management & Land Transport",
                    taskDescription = "Master traffic laws (RA 4136), traffic signs, accident reconstruction, and the roles of LTO and PNP Highway Patrol Group (HPG)."
                ),
                StudyPlanItem(
                    dayName = "Day 14",
                    subjectArea = "Crime Investigation",
                    topicTitle = "CDI 4: Arson Investigation",
                    taskDescription = "Study fire chemistry (Fire Tetrahedron), fire behavior, origins and accelerants, and the Fire Code of the Philippines."
                ),
                StudyPlanItem(
                    dayName = "Day 15",
                    subjectArea = "Crime Investigation",
                    topicTitle = "CDI 5: Drug Control & Chain of Custody",
                    taskDescription = "Review RA 9165. Focus on Section 21: drug seizure, marking, photography, witness requirements, and chemical testing timelines."
                ),

                // Forensic Science (Days 16-20)
                StudyPlanItem(
                    dayName = "Day 16",
                    subjectArea = "Forensic Science",
                    topicTitle = "FORENSIC 1: Forensic Chemistry & Toxicology",
                    taskDescription = "Study blood testing (Kastle-Meyer, Takayama), DNA, gunpowder residue tests (Paraffin), and poison detection."
                ),
                StudyPlanItem(
                    dayName = "Day 17",
                    subjectArea = "Forensic Science",
                    topicTitle = "FORENSIC 2: Personal Identification",
                    taskDescription = "Master Dactyloscopy. Learn the three dogmas of fingerprints, core vs. delta, loop/whorl classification, and Galton points."
                ),
                StudyPlanItem(
                    dayName = "Day 18",
                    subjectArea = "Forensic Science",
                    topicTitle = "FORENSIC 3: Forensic Photography",
                    taskDescription = "Learn basic camera controls (shutter speed, aperture, ISO), lighting types, and crime scene photography procedures."
                ),
                StudyPlanItem(
                    dayName = "Day 19",
                    subjectArea = "Forensic Science",
                    topicTitle = "FORENSIC 4: Questioned Documents",
                    taskDescription = "Study handwriting characteristics, forged signatures, ink age determination, paper watermark analysis, and typewriters."
                ),
                StudyPlanItem(
                    dayName = "Day 20",
                    subjectArea = "Forensic Science",
                    topicTitle = "FORENSIC 5 & 6: Polygraphy & Ballistics",
                    taskDescription = "Review lie detector parameters (breathing, blood pressure, sweat). Study interior/exterior ballistics and matching firing pin markings."
                ),

                // Corrections (Days 21-25)
                StudyPlanItem(
                    dayName = "Day 21",
                    subjectArea = "Corrections",
                    topicTitle = "CA 1: Institutional Corrections",
                    taskDescription = "Understand the jurisdiction divide: BuCor (DOJ) for national prisoners (>3 years) vs. BJMP (DILG) for local jails (<3 years)."
                ),
                StudyPlanItem(
                    dayName = "Day 22",
                    subjectArea = "Corrections",
                    topicTitle = "CA 2: Non-Institutional Corrections",
                    taskDescription = "Master the Probation Law (PD 968). Know eligibility requirements, disqualifications, and the role of the BPP in parole."
                ),
                StudyPlanItem(
                    dayName = "Day 23",
                    subjectArea = "Corrections",
                    topicTitle = "CA 3: Therapeutic Community & Rehab",
                    taskDescription = "Study behavior management, emotional rehabilitation, and community reintegration methods in Philippine penal facilities."
                ),
                StudyPlanItem(
                    dayName = "Day 24",
                    subjectArea = "Corrections",
                    topicTitle = "CA Jail Rules & Inmate Classifications",
                    taskDescription = "Review inmate security levels (Maximum, Medium, Minimum security) and the rights and privileges of detainees."
                ),
                StudyPlanItem(
                    dayName = "Day 25",
                    subjectArea = "Corrections",
                    topicTitle = "CA Clemenency, Parole, & Amnesty",
                    taskDescription = "Learn the distinctions between Executive Clemency, Absolute Pardon, Commutation of Sentence, and Amnesty."
                ),

                // Criminology (Days 26-30)
                StudyPlanItem(
                    dayName = "Day 26",
                    subjectArea = "Criminology",
                    topicTitle = "CRIM 1: Intro to Criminology",
                    taskDescription = "Study the nature of criminology (social science, dynamic, nationalistic, applied) and crime classification indexes."
                ),
                StudyPlanItem(
                    dayName = "Day 27",
                    subjectArea = "Criminology",
                    topicTitle = "CRIM 2: Theories of Crime Causation",
                    taskDescription = "Master Classical vs. Positivist schools. Read Lombroso's biological theories and Sutherland's Differential Association theory."
                ),
                StudyPlanItem(
                    dayName = "Day 28",
                    subjectArea = "Criminology",
                    topicTitle = "CRIM 3: Human Behavior & Victimology",
                    taskDescription = "Study psychopathology of crime, defense mechanisms, and victim-precipitation theories of crime."
                ),
                StudyPlanItem(
                    dayName = "Day 29",
                    subjectArea = "Criminology",
                    topicTitle = "CRIM 4: Ethics, Values & Code of Conduct",
                    taskDescription = "Read the Law Enforcement Code of Ethics and the PNP Professional Conduct and Ethical Standards (RA 6713)."
                ),
                StudyPlanItem(
                    dayName = "Day 30",
                    subjectArea = "Criminology",
                    topicTitle = "CRIM 5 & 6: Juvenile Justice & ADR",
                    taskDescription = "Review RA 9344 and RA 10630. Focus on the absolute exemption age (15) and determining discernment. Study Katarungang Pambarangay."
                )
            ))

            // Populate some initial engaging study forum posts
            forumDao.insertForumPosts(listOf(
                ForumPost(
                    subjectArea = "General",
                    username = "Jayhad Inog Suraik",
                    avatarColor = 0xFFC5A059.toInt(), // GoldAccent
                    messageText = "Welcome to the CLE Prep Study Group and Community Forum! Feel free to post questions here, discuss handouts, or review tricky board questions together.",
                    isUser = false,
                    timestamp = System.currentTimeMillis() - 1000 * 60 * 60 * 4 // 4 hours ago
                ),
                ForumPost(
                    subjectArea = "General",
                    username = "Enzo_Crim",
                    avatarColor = 0xFF2196F3.toInt(),
                    messageText = "Salamat, Sir Jayhad! Sobrang laking tulong nito sa review ko lalo na't offline pwedeng magamit kahit nasa byahe.",
                    isUser = false,
                    timestamp = System.currentTimeMillis() - 1000 * 60 * 60 * 3 // 3 hours ago
                ),
                ForumPost(
                    subjectArea = "Criminal Law",
                    username = "Sgt_Cardo",
                    avatarColor = 0xFF4CAF50.toInt(),
                    messageText = "Guys, question lang. Sa Article 11 (Self-defense), strictly kailangan ba na mauna yung unlawful aggression bago ka lumaban para maging justified? O pwede kahit threat pa lang?",
                    isUser = false,
                    timestamp = System.currentTimeMillis() - 1000 * 60 * 30 // 30 mins ago
                ),
                ForumPost(
                    subjectArea = "Criminal Law",
                    username = "Dalisay_Reviewer",
                    avatarColor = 0xFF9C27B0.toInt(),
                    messageText = "Sgt_Cardo, yes! Unlawful aggression must be real, actual, and imminent. A mere threatening attitude or posture is not enough. Without actual unlawful aggression, there is no self-defense to speak of.",
                    isUser = false,
                    timestamp = System.currentTimeMillis() - 1000 * 60 * 25 // 25 mins ago
                ),
                ForumPost(
                    subjectArea = "Criminal Law",
                    username = "Ma'am_Reyes",
                    avatarColor = 0xFFE91E63.toInt(),
                    messageText = "Let's test your understanding of Article 11! Here's a practice board question for today. Answer it below:",
                    isUser = false,
                    timestamp = System.currentTimeMillis() - 1000 * 60 * 20, // 20 mins ago
                    isQuestion = true,
                    optionA = "Justifying circumstance",
                    optionB = "Exempting circumstance",
                    optionC = "Mitigating circumstance",
                    optionD = "Alternative circumstance",
                    correctOption = "A",
                    explanation = "Self-defense under Article 11 of the Revised Penal Code is a justifying circumstance. It means the act is completely lawful and no criminal or civil liability is incurred."
                ),
                ForumPost(
                    subjectArea = "Criminology",
                    username = "Enzo_Crim",
                    avatarColor = 0xFF2196F3.toInt(),
                    messageText = "Who is considered the 'Father of Modern Criminology' because of his biological theories and positing of Atavistic anomalies?",
                    isUser = false,
                    timestamp = System.currentTimeMillis() - 1000 * 60 * 18, // 18 mins ago
                    isQuestion = true,
                    optionA = "Jeremy Bentham",
                    optionB = "Cesare Lombroso",
                    optionC = "Edwin Sutherland",
                    optionD = "Cesare Beccaria",
                    correctOption = "B",
                    explanation = "Cesare Lombroso is widely regarded as the Father of Modern Criminology. He founded the Italian School of Positivist Criminology and proposed that criminals have distinct biological anomalies (Atavism)."
                ),
                ForumPost(
                    subjectArea = "Law Enforcement",
                    username = "Future_Patrolman",
                    avatarColor = 0xFFFF9800.toInt(),
                    messageText = "Always remember RA 6975: PNP is national in scope and civilian in character. Perfect board exam question topic!",
                    isUser = false,
                    timestamp = System.currentTimeMillis() - 1000 * 60 * 15 // 15 mins ago
                )
            ))


            // Populate Handouts
            handoutDao.insertHandouts(listOf(
                // Criminal Law
                Handout(
                    subjectArea = "Criminal Law",
                    title = "The Five Pillars of PCJS",
                    subTopic = "CLJ 1: Intro to PCJS",
                    content = """
                        The Philippine Criminal Justice System (PCJS) consists of 5 Pillars that work sequentially to maintain peace and order:
                        
                        1. LAW ENFORCEMENT PILLAR:
                        The "first gatekeeper." Tasked with crime prevention, arrest of offenders, and initial evidence gathering. Main agencies: Philippine National Police (PNP), National Bureau of Investigation (NBI).
                        
                        2. PROSECUTION PILLAR:
                        Evaluates the police findings to determine if there is "probable cause" to file a formal case in court. Conducts Preliminary Investigation. Main agency: National Prosecution Service (NPS) under DOJ.
                        
                        3. COURT PILLAR:
                        The arbiter of justice. Determines guilt or innocence beyond reasonable doubt. Main agency: Judiciary (MTC, RTC, Court of Appeals, Supreme Court).
                        
                        4. PENOLOGY / CORRECTIONS PILLAR:
                        Rehabilitates convicted offenders to prepare them for community reintegration. Main agencies: BuCor (DOJ), BJMP (DILG).
                        
                        5. COMMUNITY PILLAR:
                        The most important pillar. Handles crime prevention, reintegration of reformed offenders, and basic dispute resolution through Barangay Justice (Katarungang Pambarangay).
                    """.trimIndent(),
                    source = "Official CLE Syllabus"
                ),
                Handout(
                    subjectArea = "Criminal Law",
                    title = "Revised Penal Code Book I: Fundamental Concepts & Felonies",
                    subTopic = "CLJ 3: Criminal Law Book 1",
                    content = """
                        The Revised Penal Code (RPC - Act No. 3815) Book I governs criminal liability, penalties, and felony definitions.
                        
                        KEY CONCEPTS IN BOOK I:
                        1. Felonies (Delitos): Acts and omissions punishable by law. They are committed either by dolo (deceit/intent) or culpa (fault/negligence).
                        2. Criminal Liability: Incurred by any person committing a felony, even if the wrong done be different from that which he intended (Praeter intentionem, Aberratio ictus, or Error in personae).
                        
                        CIRCUMSTANCES AFFECTING LIABILITY:
                        - Justifying Circumstances (Article 11): No crime, no civil liability. E.g., Self-defense (requires: unlawful aggression, reasonable necessity of means used, and lack of sufficient provocation).
                        - Exempting Circumstances (Article 12): No crime, but civil liability remains. E.g., Insanity, minority (under RA 9344 as amended by RA 10630).
                        - Mitigating Circumstances (Article 13): Reduces the penalty. E.g., Voluntary surrender, passion or obfuscation.
                        - Aggravating Circumstances (Article 14): Increases the penalty. E.g., Treachery (alevosia), nighttime, dwelling.
                        - Alternative Circumstances (Article 15): May mitigate or aggravate depending on the situation. E.g., Relationship, intoxication, degree of instruction.
                    """.trimIndent(),
                    source = "Official RPC"
                ),
                Handout(
                    subjectArea = "Criminal Law",
                    title = "Rules of Admissibility & Hearsay Exceptions",
                    subTopic = "CLJ 5: Evidence",
                    content = """
                        Evidence is the means, sanctioned by the Rules of Court, of ascertaining in a judicial proceeding the truth respecting a matter of fact.
                        
                        ADMISSIBILITY RULES:
                        For evidence to be admissible, it must be:
                        1. Relevant: It has such a relation to the fact in issue as to induce belief in its existence or non-existence.
                        2. Competent: It is not excluded by the law or the Rules of Court (e.g. exclusionary rule under the Bill of Rights).
                        
                        KEY EVIDENCE RULES:
                        - Best Evidence Rule (Original Document Rule): When the subject of inquiry is the contents of a document, no evidence shall be admissible other than the original document itself, with specific exceptions.
                        - Hearsay Rule: A witness can testify only to those facts which he knows of his personal knowledge. Hearsay evidence is generally inadmissible.
                        - Exceptions to Hearsay: Dying Declarations (made under consciousness of impending death), Res Gestae (statements made while a startling occurrence is taking place or immediately after), Declarations Against Interest.
                    """.trimIndent(),
                    source = "Rules of Court"
                ),

                // Law Enforcement
                Handout(
                    subjectArea = "Law Enforcement",
                    title = "PNP Organization & Constitutional Mandate",
                    subTopic = "LEA 1: Law Enforcement Administration",
                    content = """
                        The Philippine National Police (PNP) was established under Republic Act No. 6975, as amended by RA 8551 and RA 9708.
                        
                        KEY CONSTITUTIONAL & STATUTORY BASIS:
                        - Mandate: The State shall establish and maintain one police force, which shall be national in scope and civilian in character, to be administered and controlled by a national police commission.
                        - National in Scope: Operates nationwide with unified command.
                        - Civilian in Character: Distinct from military. Personnel are civil servants.
                        
                        SUPERVISION AND CONTROL:
                        - National Police Commission (NAPOLCOM): Exercises administrative control and operational supervision over the PNP.
                        - DILG: The NAPOLCOM is an agency attached to the Department of the Interior and Local Government (DILG) for policy and program coordination.
                    """.trimIndent(),
                    source = "RA 6975 & RA 8551"
                ),
                Handout(
                    subjectArea = "Law Enforcement",
                    title = "Patrol Tactics and Backbone of Police Operations",
                    subTopic = "LEA 4: Patrol Operation & Planning",
                    content = """
                        Patrol is universally referred to as the "backbone of the police organization" because it is the primary line of defense and has continuous public contact.
                        
                        PATROL TACTICS & METHODS:
                        1. Foot Patrol: Maximum community contact, high visibility in dense areas, but low speed.
                        2. Mobile (Vehicle) Patrol: High mobility, rapid response, and large area coverage.
                        3. Bicycle Patrol: Silent, highly maneuverable, and eco-friendly. Ideal for parks and malls.
                        4. Motorcycle Patrol: Excellent for heavy traffic congested areas.
                        
                        OBJECTIVES OF PATROL:
                        - Crime Prevention (proactive)
                        - Crime Suppression (reactive)
                        - Enhancing community security and public relations.
                        - Rapid response to emergency calls.
                    """.trimIndent(),
                    source = "PNP Patrol Manual"
                ),

                // Crime Investigation
                Handout(
                    subjectArea = "Crime Investigation",
                    title = "Fundamentals & the Three I's of Investigation",
                    subTopic = "CDI 1: Fundamentals of Investigation",
                    content = """
                        Criminal Investigation is a systematic search for truth, aimed at identifying, locating, and gathering evidence to prove the guilt of the perpetrator.
                        
                        THE THREE I'S OF INVESTIGATION:
                        1. Information: The facts, data, and testimonies gathered from files, records, or people.
                        2. Interview and Interrogation:
                           - Interview: The simple, friendly questioning of cooperative witnesses or victims.
                           - Interrogation: The rigorous, tactical questioning of hostile witnesses or suspects.
                        3. Instrumentation: The application of instrument/scientific methods (Forensic Chemistry, Physics, Medicine, Dactyloscopy) to solve cases.
                        
                        CARDINAL POINTS OF INVESTIGATION (5W1H):
                        - What crime was committed?
                        - Who committed it?
                        - Where was it committed?
                        - When was it committed?
                        - Why was it committed?
                        - How was it committed?
                    """.trimIndent(),
                    source = "CIDG Handbook"
                ),
                Handout(
                    subjectArea = "Crime Investigation",
                    title = "RA 9165: Comprehensive Dangerous Drugs Act",
                    subTopic = "CDI 7: Vice & Drug Control",
                    content = """
                        Republic Act No. 9165 governs the prevention, control, and prosecution of drug-related offenses in the Philippines.
                        
                        CRITICAL REVIEWS:
                        - Section 21 (Chain of Custody Rule): The apprehending team having initial custody and control of the dangerous drugs shall, immediately after seizure and confiscation, physically inventory and photograph the same in the presence of:
                          1. The accused or their representative/counsel.
                          2. An elected public official.
                          3. A representative of the National Prosecution Service (DOJ) OR the media.
                        - Failure to strictly follow Chain of Custody may compromise the integrity of evidence and lead to acquittal, unless justified under reasonable grounds.
                    """.trimIndent(),
                    source = "RA 9165 as amended"
                ),

                // Forensic Science
                Handout(
                    subjectArea = "Forensic Science",
                    title = "Dactyloscopy Laws & Pattern Identifications",
                    subTopic = "FORENSIC 2: Personal Identification",
                    content = """
                        Dactyloscopy is the study of fingerprints as a method of personal identification.
                        
                        DOGMAS OF FINGERPRINTS:
                        1. Constancy (Perpetuity): Fingerprint ridges are formed in the 3rd to 4th month of fetal life and do not change from birth until decomposition of the body.
                        2. Individuality: No two persons have identical ridge characteristics (Galton details).
                        3. Infallibility: Fingerprints cannot be forged or successfully duplicated.
                        
                        FINGERPRINT PATTERNS:
                        - Arches (5%): Plain Arch, Tented Arch. No deltas.
                        - Loops (60%): Radial Loop (flows toward thumb/radius), Ulnar Loop (flows toward little finger/ulna). 1 delta.
                        - Whorls (35%): Plain Whorl, Central Pocket Loop Whorl, Double Loop Whorl, Accidental Whorl. 2 or more deltas.
                    """.trimIndent(),
                    source = "Forensics Manual"
                ),
                Handout(
                    subjectArea = "Forensic Science",
                    title = "Forensic Ballistics & Firearms",
                    subTopic = "FORENSIC 6: Forensic Ballistics",
                    content = """
                        Forensic Ballistics is the science of analyzing firearms, bullets, and powder residues to solve crimes.
                        
                        DIVISIONS OF BALLISTICS:
                        1. Internal Ballistics: Motion of projectile inside the barrel.
                        2. External Ballistics: Motion of projectile from leaving the muzzle to hitting the target.
                        3. Terminal Ballistics: Behavior of projectile upon hitting the target.
                        4. Forensic Ballistics: Matching of bullets/shells to specific firearms.
                        
                        CLASS VS. INDIVIDUAL CHARACTERISTICS:
                        - Class Characteristics: Determined before manufacture. E.g., Bore diameter, caliber, direction of twist (rifling), number of lands and grooves.
                        - Individual Characteristics: Random imperfections inside the barrel left by manufacturing cutters or wear. E.g., Microscopic striations (scratch marks) left on bullets as they scrape along lands and grooves.
                    """.trimIndent(),
                    source = "Forensics Handbook"
                ),

                // Corrections
                Handout(
                    subjectArea = "Corrections",
                    title = "BuCor vs. BJMP: Jurisdictions",
                    subTopic = "CA 1: Institutional Corrections",
                    content = """
                        The Philippine correctional system has a dual structure split between administrative departments:
                        
                        1. INSTITUTIONAL CORRECTIONS (Prisons):
                        - Bureau of Corrections (BuCor): Under DOJ. Manages national penitentiaries (such as New Bilibid Prison, CIW, Iwahig Prison and Penal Farm). Jurisdictions: Holds offenders sentenced to more than 3 years (national prisoners).
                        
                        2. INSTITUTIONAL CORRECTIONS (Jails):
                        - Bureau of Jail Management and Penology (BJMP): Under DILG. Manages city, municipal, and district jails. Jurisdictions: Holds detainees awaiting trial, and prisoners sentenced to 3 years or less.
                        - Provincial Jails: Under provincial governments, holding local offenders.
                    """.trimIndent(),
                    source = "Penology Coursebook"
                ),
                Handout(
                    subjectArea = "Corrections",
                    title = "Probation Law of 1976 (PD 968) Requirements",
                    subTopic = "CA 2: Non-Institutional Corrections",
                    content = """
                        Non-institutional corrections deal with community-based rehabilitation, allowing qualified offenders to serve sentences outside prison.
                        
                        PROBATION (PD 968):
                        - Definition: A disposition under which a convicted defendant is released by the court subject to conditions instead of being sent to prison.
                        - Eligibility: First-time offenders sentenced to not more than 6 years. Must file application within the period for perfecting an appeal.
                        
                        PAROLE:
                        - Definition: The conditional release of a prisoner after serving the minimum period of their indeterminate sentence, under supervision.
                        - Authority: Granted by the Board of Pardons and Parole (BPP), not the courts.
                    """.trimIndent(),
                    source = "PD 968"
                ),

                // Criminology
                Handout(
                    subjectArea = "Criminology",
                    title = "Criminology Schools: Classical vs. Positivist",
                    subTopic = "CRIM 2: Theories of Crime Causation",
                    content = """
                        Criminological theories explain why people commit crimes, evolving through distinct scientific paradigms:
                        
                        1. CLASSICAL SCHOOL (Beccaria & Bentham):
                        Assumes humans possess absolute free will, act rationally, and seek pleasure while avoiding pain (utilitarianism/hedonism). Punishment must be swift, certain, and proportionate to deter crime.
                        
                        2. NEOCLASSICAL SCHOOL:
                        Modifies classical views by admitting exceptions where free will is compromised, such as for children, insane persons, or under extreme stress.
                        
                        3. POSITIVIST SCHOOL (Lombroso, Ferri, Garofalo):
                        Rejects free will. Asserts behavior is determined by biological, psychological, or sociological factors (determinism). Cesare Lombroso (Father of Criminology) proposed the "Atavistic" born-criminal concept based on physical anomalies.
                    """.trimIndent(),
                    source = "Theory of Crime"
                ),
                Handout(
                    subjectArea = "Criminology",
                    title = "RA 9344: Juvenile Justice and Welfare Act",
                    subTopic = "CRIM 5: Juvenile Delinquency",
                    content = """
                        Republic Act No. 9344 (amended by RA 10630) establishes the juvenile justice framework for Children in Conflict with the Law (CICL).
                        
                        AGE OF CRIMINAL RESPONSIBILITY:
                        - 15 years old or under: Absolute exemption from criminal liability. The child is subjected to an intervention program.
                        - Above 15 but below 18 years old: Exempt from criminal liability and subjected to intervention, UNLESS they acted with "discernment". If they acted with discernment, they undergo diversion or formal court proceedings.
                        
                        DETERMINATION OF DISCERNMENT:
                        Discernment is the mental capacity to understand the difference between right and wrong and evaluate its consequences. Determined by social workers, psychologists, and the court.
                    """.trimIndent(),
                    source = "RA 9344 as amended"
                )
            ))

            // Populate Questions
            questionDao.insertQuestions(listOf(
                Question(
                    subjectArea = "Criminal Law",
                    questionText = "Which of the following is an exempting circumstance under Article 12 of the Revised Penal Code of the Philippines?",
                    optionA = "Self-defense in defense of one's property",
                    optionB = "Insanity, unless acting during a lucid interval",
                    optionC = "Voluntary surrender to authorities",
                    optionD = "Intoxication when not habitual or intentional",
                    correctOption = "B",
                    explanation = "Under Article 12, paragraph 1 of the RPC, an insane person is exempt from criminal liability unless they acted during a lucid interval. Self-defense is a justifying circumstance (Article 11), voluntary surrender is mitigating (Article 13), and intoxication can be mitigating or aggravating (Article 15).",
                    source = "Jayhad Inog Suraik"
                ),
                Question(
                    subjectArea = "Criminal Law",
                    questionText = "What is the term for a crime that is committed when the offender performs all acts of execution which would produce the felony as a consequence, but which, nevertheless, do not produce it by reason of causes independent of the will of the perpetrator?",
                    optionA = "Attempted Felony",
                    optionB = "Frustrated Felony",
                    optionC = "Consummated Felony",
                    optionD = "Conspiracy",
                    correctOption = "B",
                    explanation = "Under Article 6 of the RPC, a felony is frustrated when the offender performs all acts of execution which should produce the felony as a consequence but which, nevertheless, do not produce it by reason of causes independent of the will of the perpetrator.",
                    source = "CLE Board Exam 2024"
                ),
                Question(
                    subjectArea = "Law Enforcement",
                    questionText = "Which statutory law reorganizes and professionalizes the Philippine National Police, setting higher educational requirements for officers?",
                    optionA = "Republic Act No. 6975",
                    optionB = "Republic Act No. 8551",
                    optionC = "Republic Act No. 9708",
                    optionD = "Republic Act No. 4864",
                    correctOption = "B",
                    explanation = "Republic Act No. 8551 is the 'Philippine National Police Reform and Reorganization Act of 1998', which modified and professionalized the PNP, establishing stringent standards and rank adjustments.",
                    source = "Board Exam Prep"
                ),
                Question(
                    subjectArea = "Law Enforcement",
                    questionText = "What unit is universally referred to as the 'backbone' of any modern police organization due to its constant contact with the public?",
                    optionA = "Criminal Investigation Unit",
                    optionB = "Patrol Division",
                    optionC = "Intelligence and Security Division",
                    optionD = "Community Relations Office",
                    correctOption = "B",
                    explanation = "The Patrol Division is considered the backbone of police operations because patrol officers are the first line of defense, visible in the community, and respond immediately to ongoing crimes and emergency calls.",
                    source = "Official PNP Guide"
                ),
                Question(
                    subjectArea = "Crime Investigation",
                    questionText = "Under Article III, Section 12 of the Philippine Constitution (Miranda Rights), what is the status of any confession obtained without the presence of a competent counsel?",
                    optionA = "Admissible if the suspect signed a waiver",
                    optionB = "Inadmissible in evidence under any circumstances unless verified by a judge",
                    optionC = "Inadmissible in evidence (known as the 'fruit of the poisonous tree')",
                    optionD = "Fully admissible if the crime is grave",
                    correctOption = "C",
                    explanation = "The Constitution mandates that any confession or admission obtained in violation of the right to counsel, or under torture, force, or intimidation, is inadmissible in evidence for any purpose (exclusionary rule).",
                    source = "Jayhad Inog Suraik"
                ),
                Question(
                    subjectArea = "Crime Investigation",
                    questionText = "Which investigator role is responsible for securing, defining, and isolating the immediate scene of a crime upon arrival?",
                    optionA = "Crime Scene Photographer",
                    optionB = "Evidence Custodian",
                    optionC = "First Responder",
                    optionD = "Lead Detective",
                    correctOption = "C",
                    explanation = "The First Responder (often patrol officers arriving first) has the immediate responsibility to save lives, arrest suspects if possible, and secure and isolate the crime scene to prevent contamination.",
                    source = "CLE Syllabus"
                ),
                Question(
                    subjectArea = "Forensic Science",
                    questionText = "In fingerprint analysis, what is the term for the core point and outer triangular point of a loop or whorl pattern, which are used to perform ridge counting and tracing?",
                    optionA = "Core and Delta",
                    optionB = "Apex and Ridge End",
                    optionC = "Triradius and Loop",
                    optionD = "Bifurcation and Enclosure",
                    correctOption = "A",
                    explanation = "The core is the approximate center of the fingerprint pattern, and the delta is the triangular shape found at or in front of the point of divergence of the type lines. These are crucial landmarks in Henry classification.",
                    source = "National Forensic Institute"
                ),
                Question(
                    subjectArea = "Forensic Science",
                    questionText = "Which division of forensic ballistics deals with the examination of the attributes of the bullet while it is in flight, such as air resistance, gravity, and trajectory?",
                    optionA = "Internal Ballistics",
                    optionB = "External Ballistics",
                    optionC = "Terminal Ballistics",
                    optionD = "Transition Ballistics",
                    correctOption = "B",
                    explanation = "External ballistics studies the motion of the projectile (bullet) from the moment it leaves the gun barrel muzzle until it hits the target. This includes factors like velocity, wind drift, and gravity.",
                    source = "Forensics Handbook"
                ),
                Question(
                    subjectArea = "Corrections",
                    questionText = "Which administrative agency is placed under the Department of Justice (DOJ) and is tasked with managing national prisons and rehabilitating inmates serving long-term sentences?",
                    optionA = "Bureau of Jail Management and Penology (BJMP)",
                    optionB = "Bureau of Corrections (BuCor)",
                    optionC = "Board of Pardons and Parole (BPP)",
                    optionD = "Provincial Jail Authority",
                    correctOption = "B",
                    explanation = "The Bureau of Corrections (BuCor) is under the DOJ and manages national penitentiaries (such as the New Bilibid Prison) for inmates sentenced to more than 3 years. Jails for short-term and detention are managed by BJMP under DILG.",
                    source = "Penology Coursebook"
                ),
                Question(
                    subjectArea = "Corrections",
                    questionText = "What is the main legal distinction between Probation and Parole in the Philippine criminal justice system?",
                    optionA = "Probation is administrative, whereas Parole is judicial.",
                    optionB = "Probation is granted before serving any prison term, whereas Parole is granted after serving the minimum sentence.",
                    optionC = "Probation is for minor crimes only, whereas Parole is for life imprisonment.",
                    optionD = "There is no legal difference.",
                    correctOption = "B",
                    explanation = "Probation is a disposition under which a convicted defendant is released by the court subject to conditions *instead* of going to prison. Parole is the conditional release of a prisoner *after* they have served the minimum period of their indeterminate prison sentence.",
                    source = "BPP Reviewer"
                ),
                Question(
                    subjectArea = "Criminology",
                    questionText = "Who is widely acclaimed as the 'Father of Modern Criminology' for his empirical study of criminals and his theory that criminals are 'born' with atavistic features?",
                    optionA = "Jeremy Bentham",
                    optionB = "Cesare Beccaria",
                    optionC = "Cesare Lombroso",
                    optionD = "Edwin Sutherland",
                    correctOption = "C",
                    explanation = "Cesare Lombroso (an Italian physician) is called the Father of Modern Criminology. He founded the Positivist School, proposing that criminology should study the criminal rather than the crime, and argued crime is biological.",
                    source = "Theoretical Criminology"
                ),
                Question(
                    subjectArea = "Criminology",
                    questionText = "Which theory, formulated by Edwin Sutherland, asserts that criminal behavior is learned through social interaction and communication with intimate personal groups?",
                    optionA = "Social Disorganization Theory",
                    optionB = "Differential Association Theory",
                    optionC = "Anomie Theory",
                    optionD = "Neutralization Theory",
                    correctOption = "B",
                    explanation = "Differential Association Theory states that through interactions with others, individuals learn the values, attitudes, techniques, and motives for criminal behavior. It was developed by Edwin Sutherland.",
                    source = "Sociology of Crime"
                )
            ))
        }
    }
}
