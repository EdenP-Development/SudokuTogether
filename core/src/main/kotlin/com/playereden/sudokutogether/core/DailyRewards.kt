package com.playereden.sudokutogether.core

/** Candidate annual collection reward catalog. IDs are stable; art/equip integration is separate. */
data class DailyReward(val id: String, val name: String, val requiredSlots: Int)

object DailyRewards {
    val catalog = listOf(
        DailyReward("daily_first_entry","First Entry",1),
        DailyReward("daily_little_ritual","Little Ritual",7),
        DailyReward("daily_sunlit_days","Sunlit Days",30),
        DailyReward("daily_changing_seasons","Changing Seasons",90),
        DailyReward("daily_half_journey","Half a Journey",180),
        DailyReward("daily_full_circle","A Full Circle",365)
    )

    fun earned(entries: List<DailyCollectionEntry>): List<DailyReward> {
        DailyCollection.validate(entries)
        return catalog.filter { entries.size >= it.requiredSlots }
    }

    fun next(entries: List<DailyCollectionEntry>): DailyReward? {
        DailyCollection.validate(entries)
        return catalog.firstOrNull { entries.size < it.requiredSlots }
    }
}
