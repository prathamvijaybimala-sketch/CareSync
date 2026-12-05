package com.caresync.app.data

import com.caresync.app.domain.ComfortItem
import com.caresync.app.domain.CycleCheckIn
import com.caresync.app.domain.ImportantDate
import com.caresync.app.domain.PartnerProfile
import com.caresync.app.domain.PlayRating
import org.json.JSONArray
import org.json.JSONObject
import java.time.LocalDate

object CareSyncSerializer {

    fun toJson(profile: PartnerProfile): String {
        val root = JSONObject().apply {
            put("schemaVersion", 1)
            put("partnerName", profile.partnerName)
            put("lastPeriodStartIso", profile.lastPeriodStartIso)
            put("configuredCycleLength", profile.configuredCycleLength)
            put("periodDurationDays", profile.periodDurationDays)
            put("periodStartHistory", JSONArray(profile.periodStartHistory))
            put("showFertileWindow", profile.showFertileWindow)
            put("discreetMode", profile.discreetMode)
            put("remindersEnabled", profile.remindersEnabled)
            put("onboardingCompleted", profile.onboardingCompleted)
            put("completedPlayDates", JSONArray(profile.completedPlayDates))
            put("completedPlayIdsToday", JSONArray(profile.completedPlayIdsToday))
            put("lastActiveDateIso", profile.lastActiveDateIso)

            val ratingsObj = JSONObject()
            profile.playRatings.forEach { (id, rating) ->
                ratingsObj.put(id, rating.name)
            }
            put("playRatings", ratingsObj)

            val comfortArr = JSONArray()
            profile.comfortKit.forEach { item ->
                comfortArr.put(
                    JSONObject().apply {
                        put("id", item.id)
                        put("category", item.category)
                        put("label", item.label)
                        put("note", item.note)
                    }
                )
            }
            put("comfortKit", comfortArr)

            val datesArr = JSONArray()
            profile.importantDates.forEach { date ->
                datesArr.put(
                    JSONObject().apply {
                        put("id", date.id)
                        put("title", date.title)
                        put("month", date.month)
                        put("day", date.day)
                        put("category", date.category)
                        put("notes", date.notes)
                    }
                )
            }
            put("importantDates", datesArr)

            val checkInsArr = JSONArray()
            profile.checkIns.forEach { entry ->
                checkInsArr.put(
                    JSONObject().apply {
                        put("dateIso", entry.dateIso)
                        put("moodTag", entry.moodTag)
                        put("note", entry.note)
                    }
                )
            }
            put("checkIns", checkInsArr)
        }
        return root.toString(2)
    }

    fun fromJson(raw: String, fallbackDate: LocalDate = LocalDate.now()): PartnerProfile {
        val obj = JSONObject(raw)

        val history = obj.optJSONArray("periodStartHistory").toStringList()
        val completedDates = obj.optJSONArray("completedPlayDates").toStringList()
        val completedToday = obj.optJSONArray("completedPlayIdsToday").toStringList()

        val ratings = mutableMapOf<String, PlayRating>()
        val ratingsObj = obj.optJSONObject("playRatings")
        if (ratingsObj != null) {
            val keys = ratingsObj.keys()
            while (keys.hasNext()) {
                val key = keys.next()
                val ratingName = ratingsObj.optString(key, PlayRating.NONE.name)
                ratings[key] = runCatching { PlayRating.valueOf(ratingName) }
                    .getOrDefault(PlayRating.NONE)
            }
        }

        val comfortKit = mutableListOf<ComfortItem>()
        val comfortArr = obj.optJSONArray("comfortKit")
        if (comfortArr != null) {
            for (i in 0 until comfortArr.length()) {
                val item = comfortArr.optJSONObject(i) ?: continue
                comfortKit.add(
                    ComfortItem(
                        id = item.optString("id", "c_$i"),
                        category = item.optString("category", "Care"),
                        label = item.optString("label", ""),
                        note = item.optString("note", "")
                    )
                )
            }
        }

        val importantDates = mutableListOf<ImportantDate>()
        val datesArr = obj.optJSONArray("importantDates")
        if (datesArr != null) {
            for (i in 0 until datesArr.length()) {
                val item = datesArr.optJSONObject(i) ?: continue
                importantDates.add(
                    ImportantDate(
                        id = item.optString("id", "d_$i"),
                        title = item.optString("title", "Special Day"),
                        month = item.optInt("month", 1).coerceIn(1, 12),
                        day = item.optInt("day", 1).coerceIn(1, 31),
                        category = item.optString("category", "Milestone"),
                        notes = item.optString("notes", "")
                    )
                )
            }
        }

        val checkIns = mutableListOf<CycleCheckIn>()
        val checkInsArr = obj.optJSONArray("checkIns")
        if (checkInsArr != null) {
            for (i in 0 until checkInsArr.length()) {
                val item = checkInsArr.optJSONObject(i) ?: continue
                checkIns.add(
                    CycleCheckIn(
                        dateIso = item.optString("dateIso", fallbackDate.toString()),
                        moodTag = item.optString("moodTag", "Calm"),
                        note = item.optString("note", "")
                    )
                )
            }
        }

        return PartnerProfile(
            partnerName = obj.optString("partnerName", "Her").ifBlank { "Her" },
            lastPeriodStartIso = obj.optString(
                "lastPeriodStartIso",
                fallbackDate.minusDays(10).toString()
            ),
            configuredCycleLength = obj.optInt("configuredCycleLength", 28).coerceIn(21, 45),
            periodDurationDays = obj.optInt("periodDurationDays", 5).coerceIn(2, 10),
            periodStartHistory = history,
            showFertileWindow = obj.optBoolean("showFertileWindow", true),
            discreetMode = obj.optBoolean("discreetMode", false),
            remindersEnabled = obj.optBoolean("remindersEnabled", true),
            onboardingCompleted = obj.optBoolean("onboardingCompleted", false),
            completedPlayDates = completedDates,
            completedPlayIdsToday = completedToday,
            lastActiveDateIso = obj.optString("lastActiveDateIso", ""),
            playRatings = ratings,
            comfortKit = comfortKit.filter { it.label.isNotBlank() },
            importantDates = importantDates,
            checkIns = checkIns
        )
    }

    private fun JSONArray?.toStringList(): List<String> {
        if (this == null) return emptyList()
        val result = mutableListOf<String>()
        for (i in 0 until length()) {
            val value = optString(i, "")
            if (value.isNotBlank()) result.add(value)
        }
        return result
    }
}
