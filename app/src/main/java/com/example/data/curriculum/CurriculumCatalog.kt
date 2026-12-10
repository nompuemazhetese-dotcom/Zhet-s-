package com.example.data.curriculum

import com.example.data.model.EmpowermentTrack
import com.example.data.model.LessonSection
import com.example.data.model.MicroLesson
import com.example.data.model.QuizQuestion

object CurriculumCatalog {

    val dailyQuotes: List<Pair<String, String>> = listOf(
        "Education is the most powerful weapon which you can use to change the world." to "Nelson Mandela",
        "An investment in knowledge pays the best interest." to "Benjamin Franklin",
        "The beautiful thing about learning is that nobody can take it away from you." to "B.B. King",
        "Live as if you were to die tomorrow. Learn as if you were to live forever." to "Mahatma Gandhi",
        "Tell me and I forget. Teach me and I remember. Involve me and I learn." to "Xunzi"
    )

    val tracks: List<EmpowermentTrack> = listOf(
        EmpowermentTrack(
            id = "digital_literacy",
            title = "Digital Literacy & Safety",
            subtitle = "Navigate information critically, protect your identity, and thrive in modern tech.",
            categoryLabel = "Digital Skills",
            lessons = listOf(
                MicroLesson(
                    id = "digital_1",
                    trackId = "digital_literacy",
                    title = "Evaluating Sources Online",
                    durationMinutes = 4,
                    summary = "Learn the SIFT method to verify headlines, data, and claims before sharing.",
                    keyTakeaway = "Stop, Investigate the source, Find better coverage, and Trace claims to the original context.",
                    sections = listOf(
                        LessonSection(
                            heading = "Why Quick Verification Matters",
                            body = "Emotional headlines are engineered for rapid clicks. Taking 30 seconds to verify an author or publication prevents misinformation from shaping your decisions."
                        ),
                        LessonSection(
                            heading = "The Four-Step SIFT Habit",
                            body = "1) Stop before reacting. 2) Investigate the publisher in a new tab. 3) Find independent reporting from trusted outlets. 4) Trace quotes or charts back to the primary dataset."
                        )
                    ),
                    actionChallenge = "Pick one news post you saw today and trace its primary source in under 60 seconds."
                ),
                MicroLesson(
                    id = "digital_2",
                    trackId = "digital_literacy",
                    title = "Password & Privacy Hygiene",
                    durationMinutes = 5,
                    summary = "Build unbreakable account defenses using passphrases and two-factor authentication.",
                    keyTakeaway = "Unique 4-word passphrases paired with authenticator-app 2FA block over 99% of automated account takeovers.",
                    sections = listOf(
                        LessonSection(
                            heading = "Passphrases Beat Complex Short Passwords",
                            body = "Length defeats brute-force guessing far better than tricky symbols. A random four-word phrase like 'cedar-lantern-orbit-plum' is easier to recall and exponentially harder to crack."
                        ),
                        LessonSection(
                            heading = "Layer Your Security",
                            body = "Never reuse your primary email password elsewhere. Turn on app-based two-factor authentication (2FA) or hardware passkeys for banking, email, and cloud drives."
                        )
                    ),
                    actionChallenge = "Upgrade your primary email account to a unique passphrase and verify 2FA is active."
                ),
                MicroLesson(
                    id = "digital_3",
                    trackId = "digital_literacy",
                    title = "Spot Phishing & Social Traps",
                    durationMinutes = 4,
                    summary = "Recognize urgency cues, spoofed domains, and unexpected attachment tricks.",
                    keyTakeaway = "Legitimate institutions never demand urgent password resets or gift-card payments through random links.",
                    sections = listOf(
                        LessonSection(
                            heading = "Red Flags in Messages",
                            body = "Scammers manufacture artificial panic—'Account suspended in 2 hours!'—to bypass your critical thinking. Always inspect the actual sender domain after the '@' symbol."
                        ),
                        LessonSection(
                            heading = "The Safe Verification Rule",
                            body = "Instead of tapping links in SMS or email alerts, open a clean browser or official app directly to check your account status."
                        )
                    ),
                    actionChallenge = "Check your spam folder today and spot three manipulative urgency tactics used in phishing emails."
                )
            ),
            quiz = listOf(
                QuizQuestion(
                    id = "dl_q1",
                    prompt = "What does the 'T' in the SIFT verification method stand for?",
                    options = listOf(
                        "Trust the most shared post",
                        "Trace claims back to their original source",
                        "Tag friends to ask their opinion",
                        "Translate the headline"
                    ),
                    correctIndex = 1,
                    explanation = "Tracing a claim, quote, or chart back to the original study or primary reporting reveals whether it was taken out of context."
                ),
                QuizQuestion(
                    id = "dl_q2",
                    prompt = "Which password strategy provides the strongest everyday protection?",
                    options = listOf(
                        "One short password with two symbols reused everywhere",
                        "Your birthday spelled backwards",
                        "A unique 4-word passphrase per account plus app-based 2FA",
                        "Changing one number at the end of the same password"
                    ),
                    correctIndex = 2,
                    explanation = "Unique length prevents credential stuffing across sites, and app-based 2FA stops attackers even if a password leaks."
                ),
                QuizQuestion(
                    id = "dl_q3",
                    prompt = "You receive an urgent SMS saying your bank account is locked with a login link. What is the safest move?",
                    options = listOf(
                        "Tap the link immediately to unlock it",
                        "Reply STOP to confirm your number",
                        "Ignore the link and open your official banking app directly",
                        "Forward the link to family to test it"
                    ),
                    correctIndex = 2,
                    explanation = "Always navigate independently via the official app or bookmarked URL rather than trusting unsolicited links."
                ),
                QuizQuestion(
                    id = "dl_q4",
                    prompt = "Why do scammers rely heavily on urgent deadlines in emails?",
                    options = listOf(
                        "To help customers save time",
                        "To pressure you into acting before verifying details",
                        "Because email servers delete messages after 1 hour",
                        "To improve spam filter scores"
                    ),
                    correctIndex = 1,
                    explanation = "Artificial urgency triggers fear and rushes you past normal checks like inspecting sender addresses."
                )
            )
        ),
        EmpowermentTrack(
            id = "financial_empowerment",
            title = "Financial Empowerment",
            subtitle = "Master everyday budgeting, compound growth, and smart debt resilience.",
            categoryLabel = "Money Mastery",
            lessons = listOf(
                MicroLesson(
                    id = "finance_1",
                    trackId = "financial_empowerment",
                    title = "The 50/30/20 Clarity Framework",
                    durationMinutes = 5,
                    summary = "Organize any income into Essentials, Intentional Wants, and Future Freedom.",
                    keyTakeaway = "Give every dollar a clear job before the month begins so savings happen first, not last.",
                    sections = listOf(
                        LessonSection(
                            heading = "Three Simple Buckets",
                            body = "Aim to keep essential needs (housing, food, transport, utilities) near 50% of take-home pay, personal enjoyment around 30%, and savings or extra debt payoff at 20%."
                        ),
                        LessonSection(
                            heading = "Pay Yourself First",
                            body = "Automating even a small transfer on payday removes willpower from the equation and steadily builds momentum."
                        )
                    ),
                    actionChallenge = "Write down your top three monthly expenses and calculate what percentage of income they represent."
                ),
                MicroLesson(
                    id = "finance_2",
                    trackId = "financial_empowerment",
                    title = "Compound Interest: Friend or Foe",
                    durationMinutes = 5,
                    summary = "Understand how exponential growth builds wealth—or quietly inflates high-interest debt.",
                    keyTakeaway = "Time and consistency beat size: compounding rewards early savers and punishes revolving credit balances.",
                    sections = listOf(
                        LessonSection(
                            heading = "The Rule of 72",
                            body = "Divide 72 by an annual interest rate to estimate how many years it takes for money (or debt) to double. At 8%, investments double roughly every 9 years; at 24% credit card APR, debt doubles in just 3 years."
                        ),
                        LessonSection(
                            heading = "Breaking High-APR Traps",
                            body = "Paying only minimum balances stretches repayment for years. Directing extra payments toward the highest-APR balance saves the most money fastest."
                        )
                    ),
                    actionChallenge = "Apply the Rule of 72 to one savings account rate and one loan or credit rate you know."
                ),
                MicroLesson(
                    id = "finance_3",
                    trackId = "financial_empowerment",
                    title = "Building an Emergency Buffer",
                    durationMinutes = 4,
                    summary = "Create calm stability against sudden repairs, medical bills, or income dips.",
                    keyTakeaway = "Start with a $500 starter cushion before scaling toward 3–6 months of core essentials.",
                    sections = listOf(
                        LessonSection(
                            heading = "Why Starter Buffers Change Everything",
                            body = "Most financial emergencies are under $1,000. Having a dedicated starter cushion keeps a flat tire or broken appliance from turning into high-interest debt."
                        ),
                        LessonSection(
                            heading = "Keep It Accessible, Not Tempting",
                            body = "Store emergency funds in a separate high-yield savings account—easy to transfer in a crisis, separate from daily spending."
                        )
                    ),
                    actionChallenge = "Define your exact 1-month essential survival number and set a milestone for your starter cushion."
                )
            ),
            quiz = listOf(
                QuizQuestion(
                    id = "fe_q1",
                    prompt = "In the 50/30/20 framework, what belongs in the 20% category?",
                    options = listOf(
                        "Streaming subscriptions and dining out",
                        "Rent and groceries",
                        "Savings, emergency fund, and extra debt payoff",
                        "Impulse shopping"
                    ),
                    correctIndex = 2,
                    explanation = "The 20% bucket is dedicated to building future security—emergency savings, investing, and paying down debt faster."
                ),
                QuizQuestion(
                    id = "fe_q2",
                    prompt = "Using the Rule of 72, roughly how many years does it take money earning 6% annually to double?",
                    options = listOf("6 years", "12 years", "18 years", "24 years"),
                    correctIndex = 1,
                    explanation = "72 divided by 6 equals 12 years."
                ),
                QuizQuestion(
                    id = "fe_q3",
                    prompt = "Which debt repayment strategy saves the most money in interest mathematically?",
                    options = listOf(
                        "Paying only minimum balances",
                        "Paying extra toward the debt with the highest interest rate first",
                        "Ignoring small balances",
                        "Opening new credit cards monthly"
                    ),
                    correctIndex = 1,
                    explanation = "Targeting the highest APR first (the debt avalanche) eliminates the costliest compounding charges fastest."
                ),
                QuizQuestion(
                    id = "fe_q4",
                    prompt = "Where is the best place to keep an emergency fund?",
                    options = listOf(
                        "Locked in a 10-year non-withdrawable bond",
                        "In your everyday checking account",
                        "In a separate liquid savings account",
                        "In volatile speculative assets"
                    ),
                    correctIndex = 2,
                    explanation = "An emergency buffer needs to be safe from market swings and immediately accessible, yet separate from daily spending."
                )
            )
        ),
        EmpowermentTrack(
            id = "communication_leadership",
            title = "Communication & Leadership",
            subtitle = "Speak with clarity, listen deeply, and resolve disagreements constructively.",
            categoryLabel = "Voice & Impact",
            lessons = listOf(
                MicroLesson(
                    id = "comm_1",
                    trackId = "communication_leadership",
                    title = "Active Listening & Mirroring",
                    durationMinutes = 4,
                    summary = "Transform conversations by listening to understand rather than just waiting to reply.",
                    keyTakeaway = "Summarizing the other person's core point in your own words builds immediate trust and prevents misunderstandings.",
                    sections = listOf(
                        LessonSection(
                            heading = "Listen Beyond Words",
                            body = "Put away notifications, maintain calm eye contact, and notice both facts and feelings behind what someone is sharing."
                        ),
                        LessonSection(
                            heading = "The Mirroring Check",
                            body = "Before offering advice, ask: 'So if I'm hearing you right, the biggest challenge is X—did I capture that?' People feel respected when truly heard."
                        )
                    ),
                    actionChallenge = "In your next conversation, summarize the other person's point before sharing your own view."
                ),
                MicroLesson(
                    id = "comm_2",
                    trackId = "communication_leadership",
                    title = "Structuring Persuasive Ideas",
                    durationMinutes = 5,
                    summary = "Use the PREP framework to speak concisely in meetings, interviews, and classrooms.",
                    keyTakeaway = "Point, Reason, Example, Point: lead with your conclusion so listeners stay engaged.",
                    sections = listOf(
                        LessonSection(
                            heading = "Why Structure Calms Nerves",
                            body = "Rambling happens when we search for our main point mid-sentence. Opening with your clear Point anchors your message instantly."
                        ),
                        LessonSection(
                            heading = "PREP in Action",
                            body = "Point: State your recommendation. Reason: Give the strongest 'why'. Example: Share one concrete story or metric. Point: Restate your takeaway cleanly."
                        )
                    ),
                    actionChallenge = "Outline a 45-second update on a current project using Point-Reason-Example-Point."
                ),
                MicroLesson(
                    id = "comm_3",
                    trackId = "communication_leadership",
                    title = "Constructive Feedback & Boundaries",
                    durationMinutes = 4,
                    summary = "Address tough issues without blame using Observation, Impact, and Request.",
                    keyTakeaway = "Focus on specific behaviors and shared goals rather than attacking character.",
                    sections = listOf(
                        LessonSection(
                            heading = "Observation Over Judgment",
                            body = "Instead of 'You're always careless,' say 'In yesterday's report, two figures were missing.' Facts invite problem-solving instead of defensiveness."
                        ),
                        LessonSection(
                            heading = "Pair Impact With a Clear Next Step",
                            body = "Explain the effect ('That delayed our team review') and offer a collaborative request ('Can we add a quick 5-minute check before sending?')."
                        )
                    ),
                    actionChallenge = "Draft one constructive feedback message using Observation -> Impact -> Request."
                )
            ),
            quiz = listOf(
                QuizQuestion(
                    id = "cl_q1",
                    prompt = "What is the main benefit of summarizing someone's point before replying?",
                    options = listOf(
                        "It helps you win every debate",
                        "It proves you listened accurately and builds psychological trust",
                        "It shortens every conversation to 10 seconds",
                        "It avoids having to state your own opinion"
                    ),
                    correctIndex = 1,
                    explanation = "Mirroring confirms mutual understanding and lowers defensiveness before moving into solutions."
                ),
                QuizQuestion(
                    id = "cl_q2",
                    prompt = "In the PREP speaking framework, what comes first?",
                    options = listOf(
                        "A long historical backstory",
                        "Your clear main Point",
                        "An apology for taking time",
                        "Every supporting spreadsheet number"
                    ),
                    correctIndex = 1,
                    explanation = "Leading with your Point lets busy listeners immediately grasp your conclusion and follow your reasoning."
                ),
                QuizQuestion(
                    id = "cl_q3",
                    prompt = "Which feedback phrasing follows the Observation-Impact-Request pattern?",
                    options = listOf(
                        "You never care about deadlines.",
                        "When the slides arrived an hour late, we couldn't rehearse. Could we set a noon cutoff next time?",
                        "Why are you always disorganized?",
                        "Everything was terrible today."
                    ),
                    correctIndex = 1,
                    explanation = "It states a neutral observation, explains the concrete impact, and proposes a clear forward request."
                ),
                QuizQuestion(
                    id = "cl_q4",
                    prompt = "Why should feedback focus on behavior rather than personality labels?",
                    options = listOf(
                        "Behavior can be changed collaboratively; labels trigger defensiveness",
                        "Personality labels take longer to say",
                        "Behavior feedback avoids mentioning facts",
                        "Labels are only for formal emails"
                    ),
                    correctIndex = 0,
                    explanation = "Focusing on observable actions empowers people to adjust specific habits without feeling personally attacked."
                )
            )
        ),
        EmpowermentTrack(
            id = "critical_thinking",
            title = "Critical Thinking & Civic Voice",
            subtitle = "Spot logical traps, weigh evidence fairly, and contribute to your community.",
            categoryLabel = "Reasoning",
            lessons = listOf(
                MicroLesson(
                    id = "crit_1",
                    trackId = "critical_thinking",
                    title = "Spotting Common Logical Fallacies",
                    durationMinutes = 5,
                    summary = "Identify strawman arguments, false dilemmas, and ad hominem distractions.",
                    keyTakeaway = "Evaluate the strength of an argument's evidence, not the volume or personal attacks surrounding it.",
                    sections = listOf(
                        LessonSection(
                            heading = "Three Traps to Watch For",
                            body = "Ad Hominem attacks the person instead of the idea. A Strawman distorts an opponent's view into an easier target. A False Dilemma pretends only two extreme choices exist."
                        ),
                        LessonSection(
                            heading = "Steelmanning Builds Better Thinking",
                            body = "Try articulating the strongest, fairest version of an opposing view before critiquing it—you'll spot weak assumptions faster."
                        )
                    ),
                    actionChallenge = "Notice one false dilemma in a public discussion this week and list two middle-ground alternatives."
                ),
                MicroLesson(
                    id = "crit_2",
                    trackId = "critical_thinking",
                    title = "Correlation vs. Causation",
                    durationMinutes = 4,
                    summary = "Avoid jumping to conclusions when two trends merely move together.",
                    keyTakeaway = "Two events rising together does not prove one caused the other—look for hidden third variables.",
                    sections = listOf(
                        LessonSection(
                            heading = "The Ice Cream & Sunburn Illusion",
                            body = "Ice cream sales and sunburns rise in the same months, not because ice cream causes sunburns, but because warm sunny weather drives both."
                        ),
                        LessonSection(
                            heading = "Questions Good Thinkers Ask",
                            body = "Ask: Could a third factor explain both? What was the sample size? Was there a control group?"
                        )
                    ),
                    actionChallenge = "Examine a 'study shows' headline and check whether it measured correlation or controlled causation."
                ),
                MicroLesson(
                    id = "crit_3",
                    trackId = "critical_thinking",
                    title = "Community Problem Solving",
                    durationMinutes = 4,
                    summary = "Turn local frustrations into constructive civic proposals and action.",
                    keyTakeaway = "Effective civic engagement pairs clear local evidence with practical, coalition-backed solutions.",
                    sections = listOf(
                        LessonSection(
                            heading = "From Complaint to Proposal",
                            body = "Document what is happening, who is affected, what similar communities tried successfully, and one realistic pilot step."
                        ),
                        LessonSection(
                            heading = "Strength in Collaboration",
                            body = "Local libraries, school boards, neighborhood groups, and town halls respond best when voices arrive organized and solution-oriented."
                        )
                    ),
                    actionChallenge = "Write a 3-sentence proposal for one small improvement in your school, workplace, or neighborhood."
                )
            ),
            quiz = listOf(
                QuizQuestion(
                    id = "ct_q1",
                    prompt = "What is a 'strawman' fallacy?",
                    options = listOf(
                        "Using agricultural statistics in a debate",
                        "Misrepresenting someone's argument to make it easier to attack",
                        "Citing peer-reviewed research",
                        "Asking clarifying questions"
                    ),
                    correctIndex = 1,
                    explanation = "A strawman replaces an opponent's real position with an exaggerated caricature."
                ),
                QuizQuestion(
                    id = "ct_q2",
                    prompt = "If two metrics increase together every summer, what should you check before claiming one causes the other?",
                    options = listOf(
                        "Whether a third variable like temperature explains both",
                        "Whether the chart uses bright colors",
                        "Nothing—coincidence proves causation",
                        "Only the most dramatic data point"
                    ),
                    correctIndex = 0,
                    explanation = "Confounding third variables frequently create strong correlations between unrelated outcomes."
                ),
                QuizQuestion(
                    id = "ct_q3",
                    prompt = "What does 'steelmanning' an argument mean?",
                    options = listOf(
                        "Refusing to listen to opposing ideas",
                        "Representing the strongest, most charitable version of another view",
                        "Repeating your own point louder",
                        "Changing topics mid-discussion"
                    ),
                    correctIndex = 1,
                    explanation = "Steelmanning forces genuine comprehension and leads to sharper, fairer reasoning."
                ),
                QuizQuestion(
                    id = "ct_q4",
                    prompt = "Which approach makes civic feedback most actionable for decision-makers?",
                    options = listOf(
                        "Vague frustration without examples",
                        "Specific local evidence paired with a practical pilot solution",
                        "Waiting for someone else to speak up",
                        "Personal insults"
                    ),
                    correctIndex = 1,
                    explanation = "Concrete observations plus realistic proposals help community leaders act quickly."
                )
            )
        ),
        EmpowermentTrack(
            id = "science_career",
            title = "Learning Science & Career Growth",
            subtitle = "Use brain-backed study habits, data literacy, and portfolio storytelling to advance.",
            categoryLabel = "Future Skills",
            lessons = listOf(
                MicroLesson(
                    id = "sci_1",
                    trackId = "science_career",
                    title = "Active Recall & Spaced Repetition",
                    durationMinutes = 5,
                    summary = "Learn twice as fast by testing yourself instead of passively re-reading notes.",
                    keyTakeaway = "Struggling to retrieve an answer from memory strengthens neural pathways far more than highlighting.",
                    sections = listOf(
                        LessonSection(
                            heading = "Why Re-Reading Feels Easy But Fades",
                            body = "Fluency illusion tricks you into mistaking familiarity for mastery. Closing the book and recalling key concepts out loud exposes real gaps immediately."
                        ),
                        LessonSection(
                            heading = "Space Out Your Reviews",
                            body = "Review new flashcards after 1 day, 3 days, 7 days, and 21 days. Each spaced retrieval locks knowledge into long-term memory."
                        )
                    ),
                    actionChallenge = "Create 3 flashcards in your Study Vault from today's lessons and quiz yourself without peeking."
                ),
                MicroLesson(
                    id = "sci_2",
                    trackId = "science_career",
                    title = "Reading Charts & Data Honestly",
                    durationMinutes = 4,
                    summary = "Catch truncated y-axes, missing denominators, and cherry-picked timeframes.",
                    keyTakeaway = "Always check the axis scale, sample size, and baseline before trusting a dramatic graph.",
                    sections = listOf(
                        LessonSection(
                            heading = "The Truncated Axis Trick",
                            body = "Zooming a bar chart y-axis from 97% to 100% makes a tiny 2% difference look like a 300% leap. Always inspect zero baselines and units."
                        ),
                        LessonSection(
                            heading = "Percentages Need Context",
                            body = "'Up 100%' sounds huge—until you discover it moved from 1 case to 2 cases. Look for both relative percentages and absolute numbers."
                        )
                    ),
                    actionChallenge = "Inspect the next chart you see online for its y-axis starting value and total sample size."
                ),
                MicroLesson(
                    id = "sci_3",
                    trackId = "science_career",
                    title = "Crafting Impactful Portfolios & CVs",
                    durationMinutes = 5,
                    summary = "Show measurable outcomes and transferable skills—even without formal job titles.",
                    keyTakeaway = "Frame achievements using Action + Context + Measurable Result instead of listing vague duties.",
                    sections = listOf(
                        LessonSection(
                            heading = "Turn Everyday Projects Into Proof",
                            body = "Volunteer tutoring, community organizing, personal coding builds, or small-business bookkeeping all demonstrate real capability when documented clearly."
                        ),
                        LessonSection(
                            heading = "The Result-First Bullet Formula",
                            body = "Replace 'Helped with workshops' with 'Organized 6 digital literacy workshops for 45 community members, creating step-by-step practice guides.'"
                        )
                    ),
                    actionChallenge = "Rewrite one experience bullet using Action + Context + Measurable Outcome."
                )
            ),
            quiz = listOf(
                QuizQuestion(
                    id = "sc_q1",
                    prompt = "Which study habit builds the strongest long-term memory retention?",
                    options = listOf(
                        "Highlighting entire textbook pages in yellow",
                        "Cramming for 5 hours the night before",
                        "Active recall with spaced repetition across days",
                        "Re-reading the same summary four times in a row"
                    ),
                    correctIndex = 2,
                    explanation = "Retrieving answers from memory over spaced intervals forces your brain to consolidate long-term recall."
                ),
                QuizQuestion(
                    id = "sc_q2",
                    prompt = "How can a bar chart exaggerate a tiny 2% change?",
                    options = listOf(
                        "By starting the y-axis at 95% instead of 0%",
                        "By labeling both axes clearly",
                        "By showing the full sample size",
                        "By using grayscale bars"
                    ),
                    correctIndex = 0,
                    explanation = "Truncating the baseline of a bar chart visually distorts proportional differences."
                ),
                QuizQuestion(
                    id = "sc_q3",
                    prompt = "Why should a portfolio bullet include both an action and a measurable result?",
                    options = listOf(
                        "It makes the resume longer",
                        "It proves tangible impact rather than just listing responsibilities",
                        "It hides missing experience",
                        "It avoids mentioning skills"
                    ),
                    correctIndex = 1,
                    explanation = "Concrete outcomes show employers or mentors what changed because of your effort."
                ),
                QuizQuestion(
                    id = "sc_q4",
                    prompt = "If a headline claims a risk 'doubled by 100%', what key detail should you verify?",
                    options = listOf(
                        "The font size of the article",
                        "The absolute baseline numbers behind the percentage",
                        "The author's favorite color",
                        "How many ads appear on the page"
                    ),
                    correctIndex = 1,
                    explanation = "Relative percentages without absolute numbers can make rare events seem common."
                )
            )
        )
    )

    fun findTrack(trackId: String): EmpowermentTrack? = tracks.firstOrNull { it.id == trackId }

    fun findLesson(lessonId: String): MicroLesson? =
        tracks.asSequence().flatMap { it.lessons.asSequence() }.firstOrNull { it.id == lessonId }
}
