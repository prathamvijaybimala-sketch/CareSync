package com.caresync.app.domain

import java.time.LocalDate

object PartnerContentLibrary {

    val allPlays: List<DailyPlay> = listOf(
        // MENSTRUAL
        DailyPlay(
            id = "m_warm_kit",
            phase = CyclePhase.MENSTRUAL,
            title = "Quietly Prep the Comfort Kit",
            subtitle = "Warmth before she even has to ask",
            detail = "Fill a hot water bottle or charge the heating pad, bring water, and stock her go-to comfort snack within arm's reach.",
            category = PlayCategory.COMFORT,
            estimatedMinutes = 5,
            sampleScript = "Hey, I grabbed your favorite snack and put the kettle on — zero plans tonight unless you want them."
        ),
        DailyPlay(
            id = "m_take_chore",
            phase = CyclePhase.MENSTRUAL,
            title = "Handle One Everyday Friction",
            subtitle = "Dinner, dishes, or errands — solved",
            detail = "Take one recurring decision off her shoulders today (like deciding and ordering dinner) so she doesn't have to spend energy coordinating.",
            category = PlayCategory.GESTURE,
            estimatedMinutes = 15,
            sampleScript = "Don't worry about dinner tonight, I've got it covered. Want something warm and cozy or your usual comfort order?"
        ),
        DailyPlay(
            id = "m_listen_first",
            phase = CyclePhase.MENSTRUAL,
            title = "Ask 'Comfort or Distraction?'",
            subtitle = "Match her vibe without guessing",
            detail = "Sometimes she wants cuddles and empathy; other times she wants to laugh at a dumb show and forget cramps exist. Asking directly feels thoughtful.",
            category = PlayCategory.COMMUNICATION,
            estimatedMinutes = 2,
            sampleScript = "Checking in on you — are we in a cozy quiet-cuddles mood today, or do you want a funny movie distraction?"
        ),
        DailyPlay(
            id = "m_back_rub",
            phase = CyclePhase.MENSTRUAL,
            title = "Offer a 10-Minute Lower-Back Rub",
            subtitle = "Gentle pressure eases tension & cramps",
            detail = "Offer a no-strings-attached shoulder or lower-back massage with warm hands while her favorite show plays in the background.",
            category = PlayCategory.COMFORT,
            estimatedMinutes = 10
        ),

        // FOLLICULAR
        DailyPlay(
            id = "f_new_spot",
            phase = CyclePhase.FOLLICULAR,
            title = "Pitch a Fresh Mini-Adventure",
            subtitle = "Energy is climbing — ride the curiosity wave",
            detail = "Suggest a cafe, walk, or activity you two haven't tried yet. Follicular energy loves novelty and light spontaneity.",
            category = PlayCategory.DATE_NIGHT,
            estimatedMinutes = 10,
            sampleScript = "I found a really cool coffee spot we haven't tried yet — want to go explore it together this weekend?"
        ),
        DailyPlay(
            id = "f_compliment_specific",
            phase = CyclePhase.FOLLICULAR,
            title = "Drop a Specific Compliment",
            subtitle = "Notice something she put effort into",
            detail = "Point out a detail you genuinely appreciate — her laugh, how she handled a tough week, or an outfit choice. Specific beats generic every time.",
            category = PlayCategory.COMMUNICATION,
            estimatedMinutes = 1,
            sampleScript = "Random thought: I really admire how you handled everything this week. You make it look effortless."
        ),
        DailyPlay(
            id = "f_plan_ahead",
            phase = CyclePhase.FOLLICULAR,
            title = "Lock In a Fun Upcoming Plan",
            subtitle = "Give her something exciting to look forward to",
            detail = "Book movie tickets, pick a dinner spot, or sketch out a day trip while her social battery is charging up.",
            category = PlayCategory.PLANNING,
            estimatedMinutes = 10
        ),
        DailyPlay(
            id = "f_cook_together",
            phase = CyclePhase.FOLLICULAR,
            title = "Cook or Make Coffee Together",
            subtitle = "Playful teamwork beats autopilot",
            detail = "Put on a playlist she loves and make something simple side by side — shared novelty creates effortless warmth.",
            category = PlayCategory.GESTURE,
            estimatedMinutes = 25
        ),

        // OVULATION
        DailyPlay(
            id = "o_date_night",
            phase = CyclePhase.OVULATION,
            title = "Elevate Tonight's Date",
            subtitle = "Peak confidence & connection window",
            detail = "Dress up a notch, put phones away during dinner, and give her your undivided attention. Small effort looks huge right now.",
            category = PlayCategory.DATE_NIGHT,
            estimatedMinutes = 15,
            sampleScript = "Let's dress up a little tonight — I want to take you out and have you all to myself."
        ),
        DailyPlay(
            id = "o_deep_talk",
            phase = CyclePhase.OVULATION,
            title = "Start a Dream-Future Conversation",
            subtitle = "High openness & optimism",
            detail = "Ask about a place she wants to travel together or a fun goal for the next few months. Communication flows especially smoothly right now.",
            category = PlayCategory.COMMUNICATION,
            estimatedMinutes = 15,
            sampleScript = "If we could teleport anywhere for a 3-day weekend next month, where are we going first?"
        ),
        DailyPlay(
            id = "o_affection",
            phase = CyclePhase.OVULATION,
            title = "Lead With Playful Affection",
            subtitle = "Hold her hand, linger on hugs",
            detail = "Initiate warmth naturally throughout the day — a surprise hug from behind, a flirty midday text, or walking closer together.",
            category = PlayCategory.GESTURE,
            estimatedMinutes = 3,
            sampleScript = "Still thinking about how good you looked earlier. Can't wait to see you later."
        ),
        DailyPlay(
            id = "o_photo_moment",
            phase = CyclePhase.OVULATION,
            title = "Take a Candid Photo of Her",
            subtitle = "Capture her when she's glowing",
            detail = "Snap a genuinely flattering candid shot without her asking and send it later with a sweet caption.",
            category = PlayCategory.GESTURE,
            estimatedMinutes = 2
        ),

        // LUTEAL
        DailyPlay(
            id = "l_reassurance",
            phase = CyclePhase.LUTEAL,
            title = "Offer Unprompted Reassurance",
            subtitle = "Calm the mental static before it builds",
            detail = "Progesterone rises and stress sensitivity can spike. A warm, clear reminder that you're on her team goes further than fixing anything.",
            category = PlayCategory.COMMUNICATION,
            estimatedMinutes = 2,
            sampleScript = "Just wanted to tell you I love you and I'm always in your corner — even on the heavy or weird days."
        ),
        DailyPlay(
            id = "l_stock_favorites",
            phase = CyclePhase.LUTEAL,
            title = "Pre-Stock Her Comfort Favorites",
            subtitle = "Stay 48 hours ahead of cravings",
            detail = "Check your Comfort Kit list and grab her favorite chocolate, tea, or snacks before the tougher days even arrive.",
            category = PlayCategory.PLANNING,
            estimatedMinutes = 10
        ),
        DailyPlay(
            id = "l_validate_not_fix",
            phase = CyclePhase.LUTEAL,
            title = "Validate Before Problem-Solving",
            subtitle = "Listen like a teammate, not a debugger",
            detail = "If she vents today, try 'That sounds exhausting, I get why you're frustrated' before offering solutions. Never attribute valid feelings to hormones.",
            category = PlayCategory.COMMUNICATION,
            estimatedMinutes = 5,
            sampleScript = "That honestly sounds so draining. I'm glad you told me — do you just want to vent or should we figure it out together?"
        ),
        DailyPlay(
            id = "l_cozy_evening",
            phase = CyclePhase.LUTEAL,
            title = "Protect a Slow Evening Together",
            subtitle = "Skip crowded plans; choose calm",
            detail = "Keep evening plans simple: dim lights, her favorite comfort show, cozy blanket, and no rushing around.",
            category = PlayCategory.COMFORT,
            estimatedMinutes = 10,
            sampleScript = "How about we skip anything hectic tonight and just do takeout, comfy clothes, and your pick of show?"
        )
    )

    val playbooks: Map<CyclePhase, PhasePlaybook> = mapOf(
        CyclePhase.MENSTRUAL to PhasePlaybook(
            phase = CyclePhase.MENSTRUAL,
            overview = "Estrogen and progesterone are at their lowest. Fatigue, cramps, or wanting extra stillness are common — warmth and low friction mean everything.",
            whatSheMayFeel = listOf(
                "Lower physical energy and deeper need for sleep",
                "Abdominal cramps, lower-back ache, or headaches",
                "Desire for quiet comfort rather than big social plans"
            ),
            bestMoves = listOf(
                "Bring warmth proactively (tea, heating pad, cozy blanket)",
                "Take over small logistics like dinner decisions and errands",
                "Offer gentle physical comfort without expecting anything back"
            ),
            avoidList = listOf(
                "Scheduling packed, high-energy outings without checking in",
                "Acting grossed out or awkward about period essentials",
                "Minimizing pain or pushing her to 'just push through it'"
            ),
            stockUpChecklist = listOf(
                "Her favorite chocolate or sweet treat",
                "Heating pad or hot water bottle",
                "Preferred pain relief & herbal tea",
                "Hydration / electrolyte drinks"
            )
        ),
        CyclePhase.FOLLICULAR to PhasePlaybook(
            phase = CyclePhase.FOLLICULAR,
            overview = "Estrogen steadily climbs after her period ends. Mental clarity, optimism, and energy typically bounce back — an awesome window for shared adventures.",
            whatSheMayFeel = listOf(
                "Refreshed energy, curiosity, and lighter mood",
                "More motivation for workouts, projects, and outings",
                "Openness to playful banter and trying new places"
            ),
            bestMoves = listOf(
                "Suggest a new cafe, trail, or creative date idea",
                "Plan upcoming trips or fun weekend activities together",
                "Celebrate her ideas and momentum with specific compliments"
            ),
            avoidList = listOf(
                "Letting routine go stale when she's excited to do things",
                "Forgetting to follow through on fun plans you mentioned"
            ),
            stockUpChecklist = listOf(
                "Two fresh date spots saved in Maps",
                "Light snacks or iced coffee run ideas",
                "Tickets or reservations for an upcoming weekend"
            )
        ),
        CyclePhase.OVULATION to PhasePlaybook(
            phase = CyclePhase.OVULATION,
            overview = "Estrogen peaks right around ovulation. Many partners feel their most confident, expressive, and affectionate during these few days.",
            whatSheMayFeel = listOf(
                "High social energy and emotional warmth",
                "Stronger desire for closeness, laughter, and connection",
                "Sharp communication — great time for joyful or future talks"
            ),
            bestMoves = listOf(
                "Plan a memorable date night and put phones on Do Not Disturb",
                "Be vocal with compliments and playful affection",
                "Dream big together about trips, goals, and shared milestones"
            ),
            avoidList = listOf(
                "Being distracted by screens during quality time",
                "Taking her good mood for granted — match her energy!"
            ),
            stockUpChecklist = listOf(
                "A small surprise (single flower, favorite drink, or note)",
                "Dinner reservation or sunset walk plan",
                "Phone charged to take great candid photos of her"
            )
        ),
        CyclePhase.LUTEAL to PhasePlaybook(
            phase = CyclePhase.LUTEAL,
            overview = "Progesterone takes the lead, then dips in the final pre-period days (PMS window). Energy turns inward, stress feels louder, and steady kindness shines brightest.",
            whatSheMayFeel = listOf(
                "Gradually lower social battery and stronger craving for rest",
                "Heightened sensitivity to tone, stress, or feeling unheard",
                "Bloating, sweet/salty cravings, or lighter sleep near the end"
            ),
            bestMoves = listOf(
                "Listen warmly and validate feelings before giving advice",
                "Give unprompted reassurance — remind her she's loved",
                "Pre-stock her Comfort Kit snacks 2-3 days before her period"
            ),
            avoidList = listOf(
                "Ever saying 'Are you just PMSing?' — instant trust breaker",
                "Starting heavy, avoidable arguments late at night when she's tired",
                "Dismissing subtle hints that she's overwhelmed"
            ),
            stockUpChecklist = listOf(
                "Sweet + salty craving combo from her Comfort Kit",
                "Cozy dinner ingredients or delivery ready",
                "Extra patience and warm check-in texts"
            )
        )
    )

    val scripts: List<CareScript> = listOf(
        CareScript(
            id = "s_m_1",
            phase = CyclePhase.MENSTRUAL,
            situation = "Morning check-in",
            message = "Good morning love. Take today slow — let me know if you need snacks, meds, or just a quiet movie night later.",
            whyItWorks = "Removes pressure early and shows you're already thinking ahead."
        ),
        CareScript(
            id = "s_m_2",
            phase = CyclePhase.MENSTRUAL,
            situation = "When cramps hit hard",
            message = "I hate that you're hurting right now. You don't have to lift a finger tonight — I'll bring your favorites over.",
            whyItWorks = "Empathy first, concrete relief second."
        ),
        CareScript(
            id = "s_f_1",
            phase = CyclePhase.FOLLICULAR,
            situation = "Spontaneous plan",
            message = "Random idea — want to try that new spot this weekend? My treat, just want to hang out with you.",
            whyItWorks = "Matches rising energy with effortless initiative."
        ),
        CareScript(
            id = "s_f_2",
            phase = CyclePhase.FOLLICULAR,
            situation = "Midday hype",
            message = "Hope your day is going awesome. Just randomly proud of you and wanted you to know.",
            whyItWorks = "Zero-agenda encouragement lands deeply."
        ),
        CareScript(
            id = "s_o_1",
            phase = CyclePhase.OVULATION,
            situation = "Date night invite",
            message = "Tonight is officially our night. Dress up if you feel like it — I've got the whole plan handled.",
            whyItWorks = "Decisive planning + warmth = peak memorable moment."
        ),
        CareScript(
            id = "s_o_2",
            phase = CyclePhase.OVULATION,
            situation = "Affectionate text",
            message = "Still not over how lucky I am to be with you. Counting down till I see you later.",
            whyItWorks = "Direct affection amplifies peak connection days."
        ),
        CareScript(
            id = "s_l_1",
            phase = CyclePhase.LUTEAL,
            situation = "When she's stressed",
            message = "Hey, breathe for a sec — you're doing way better than you think. Want to vent to me or want a distraction?",
            whyItWorks = "Validates effort and gives her control over what she needs."
        ),
        CareScript(
            id = "s_l_2",
            phase = CyclePhase.LUTEAL,
            situation = "Quiet reassurance",
            message = "No reason for this text except I love you, I appreciate you, and I'm bringing your favorite snack later.",
            whyItWorks = "Soothes pre-period emotional static before it even starts."
        )
    )

    val dateIdeas: List<DateIdea> = listOf(
        DateIdea("d_m_1", CyclePhase.MENSTRUAL, "Blanket Fort & Comfort Rewatch", "Her favorite nostalgia movie, warm drinks, and zero need to get dressed up.", "Free", "Cozy"),
        DateIdea("d_m_2", CyclePhase.MENSTRUAL, "Takeout Picnic in Bed", "Order her exact comfort meal + dessert and handle all cleanup yourself.", "$", "Low-Key"),
        DateIdea("d_f_1", CyclePhase.FOLLICULAR, "New Cafe + Bookstore Wander", "Grab iced coffees at a spot you've never visited and pick a book for each other.", "$", "Active"),
        DateIdea("d_f_2", CyclePhase.FOLLICULAR, "Sunset Drive & Street Food", "Windows down, her playlist on aux, and a spontaneous stop for snacks.", "$", "Playful"),
        DateIdea("d_o_1", CyclePhase.OVULATION, "Dressed-Up Dinner + Dessert Walk", "Pick a lively restaurant with great ambiance, then walk somewhere for gelato or coffee.", "$$", "Vibrant"),
        DateIdea("d_o_2", CyclePhase.OVULATION, "Golden Hour Photo Walk", "Explore a scenic park or lakeside spot and take great photos together.", "Free", "Social"),
        DateIdea("d_l_1", CyclePhase.LUTEAL, "Home-Cooked Pasta & Candlelight", "Cook a simple warm meal at home so she gets restaurant vibes without the crowd.", "$", "Calm"),
        DateIdea("d_l_2", CyclePhase.LUTEAL, "Late-Night Dessert Run", "Quick pajama drive to grab ice cream or hot chocolate and chat in the car.", "$", "Gentle")
    )

    val comfortPresets: List<ComfortItem> = listOf(
        ComfortItem("preset_choc", "Snack", "Dark Chocolate", "70% cocoa or her go-to bar"),
        ComfortItem("preset_heat", "Relief", "Heating Pad", "Warm & ready for cramps"),
        ComfortItem("preset_drink", "Drink", "Warm Chai / Herbal Tea", "Ginger or chamomile"),
        ComfortItem("preset_icecream", "Snack", "Favorite Ice Cream", "Emergency freezer stash"),
        ComfortItem("preset_meds", "Relief", "Preferred Pain Relief", "Always check her brand first"),
        ComfortItem("preset_cuddles", "Care", "Quiet Cuddles & Back Rub", "No phones, low lights"),
        ComfortItem("preset_fries", "Snack", "Salty Craving Order", "Fries, chips, or comfort takeout"),
        ComfortItem("preset_space", "Care", "Guilt-Free Quiet Time", "Let her nap or unwind solo")
    )

    fun playsForPhase(
        phase: CyclePhase,
        ratings: Map<String, PlayRating> = emptyMap()
    ): List<DailyPlay> {
        return allPlays
            .filter { it.phase == phase }
            .sortedByDescending { play ->
                when (ratings[play.id] ?: PlayRating.NONE) {
                    PlayRating.LOVED -> 2
                    PlayRating.NONE -> 1
                    PlayRating.SKIPPED -> 0
                }
            }
    }

    fun featuredPlayForDate(
        phase: CyclePhase,
        date: LocalDate,
        ratings: Map<String, PlayRating> = emptyMap()
    ): DailyPlay {
        val ranked = playsForPhase(phase, ratings)
        val preferred = ranked.filter { ratings[it.id] != PlayRating.SKIPPED }.ifEmpty { ranked }
        val index = (date.dayOfYear % preferred.size).coerceIn(0, preferred.lastIndex)
        return preferred[index]
    }

    fun playbookFor(phase: CyclePhase): PhasePlaybook {
        return playbooks.getValue(phase)
    }

    fun scriptsFor(phase: CyclePhase): List<CareScript> = scripts.filter { it.phase == phase }

    fun dateIdeasFor(phase: CyclePhase): List<DateIdea> = dateIdeas.filter { it.phase == phase }
}
