package com.playereden.sudokutogether

import com.playereden.sudokutogether.core.Appearance
import com.playereden.sudokutogether.core.GridMatesEmote

/**
 * Presentation-only routing. Keep wire IDs and chat validation independent of art.
 * Register a companion only after its complete twelve-expression set is approved.
 * Missing/unsupported companions use the original Fox set on every device.
 */
internal enum class CompanionEmotePack { FOX_V1, OWL_V1, OCTOPUS_V1, HONEYBEE_V1, COW_V1, PIGEON_V1 }

internal fun companionEmotePack(appearance: Appearance): CompanionEmotePack =
    when (appearance.portrait) {
        "woodland_fox" -> CompanionEmotePack.FOX_V1
        "woodland_owl" -> CompanionEmotePack.OWL_V1
        "ocean_octopus" -> CompanionEmotePack.OCTOPUS_V1
        "garden_honeybee" -> CompanionEmotePack.HONEYBEE_V1
        "farm_cow" -> CompanionEmotePack.COW_V1
        "gift_pigeon_friend" -> CompanionEmotePack.PIGEON_V1
        else -> CompanionEmotePack.FOX_V1
    }

/** Optical sizing only: retain the complete transparent canvas without cropping. */
internal fun companionEmoteSizeDp(appearance: Appearance, history: Boolean): Int {
    val compactArt = when (companionEmotePack(appearance)) {
        CompanionEmotePack.OWL_V1, CompanionEmotePack.OCTOPUS_V1 -> true
        else -> false
    }
    return if (history) {
        if (compactArt) 80 else 72
    } else {
        if (compactArt) 56 else 48
    }
}

internal fun companionEmoteDrawable(appearance: Appearance, emote: GridMatesEmote): Int =
    when (companionEmotePack(appearance)) {
        CompanionEmotePack.FOX_V1 -> foxEmoteDrawable(emote)
        CompanionEmotePack.OWL_V1 -> owlEmoteDrawable(emote)
        CompanionEmotePack.OCTOPUS_V1 -> octopusEmoteDrawable(emote)
        CompanionEmotePack.HONEYBEE_V1 -> honeybeeEmoteDrawable(emote)
        CompanionEmotePack.COW_V1 -> cowEmoteDrawable(emote)
        CompanionEmotePack.PIGEON_V1 -> pigeonEmoteDrawable(emote)
    }

/** Stable wire IDs map to the approved, bundled Fox V1 stickers. */
internal fun foxEmoteDrawable(emote: GridMatesEmote): Int = when (emote.id) {
    "happy" -> R.drawable.gm_emote_fox_happy
    "approve" -> R.drawable.gm_emote_fox_approve
    "disapprove" -> R.drawable.gm_emote_fox_disapprove
    "appreciation" -> R.drawable.gm_emote_fox_appreciation
    "thinking" -> R.drawable.gm_emote_fox_thinking
    "celebration" -> R.drawable.gm_emote_fox_celebration
    "oops" -> R.drawable.gm_emote_fox_oops
    "greeting" -> R.drawable.gm_emote_fox_greeting
    "confused" -> R.drawable.gm_emote_fox_confused
    "applause" -> R.drawable.gm_emote_fox_applause
    "break" -> R.drawable.gm_emote_fox_break
    "ready" -> R.drawable.gm_emote_fox_ready
    else -> error("Unmapped GridMates emote")
}

/** Approved Owl V1 artwork; stable wire IDs are unchanged. */
internal fun owlEmoteDrawable(emote: GridMatesEmote): Int = when (emote.id) {
    "happy" -> R.drawable.gm_emote_owl_happy
    "approve" -> R.drawable.gm_emote_owl_approve
    "disapprove" -> R.drawable.gm_emote_owl_disapprove
    "appreciation" -> R.drawable.gm_emote_owl_appreciation
    "thinking" -> R.drawable.gm_emote_owl_thinking
    "celebration" -> R.drawable.gm_emote_owl_celebration
    "oops" -> R.drawable.gm_emote_owl_oops
    "greeting" -> R.drawable.gm_emote_owl_greeting
    "confused" -> R.drawable.gm_emote_owl_confused
    "applause" -> R.drawable.gm_emote_owl_applause
    "break" -> R.drawable.gm_emote_owl_break
    "ready" -> R.drawable.gm_emote_owl_ready
    else -> error("Unmapped GridMates emote")
}


/** Approved Octopus V1 artwork; stable wire IDs are unchanged. */
internal fun octopusEmoteDrawable(emote: GridMatesEmote): Int = when (emote.id) {
    "happy" -> R.drawable.gm_emote_octopus_happy
    "approve" -> R.drawable.gm_emote_octopus_approve
    "disapprove" -> R.drawable.gm_emote_octopus_disapprove
    "appreciation" -> R.drawable.gm_emote_octopus_appreciation
    "thinking" -> R.drawable.gm_emote_octopus_thinking
    "celebration" -> R.drawable.gm_emote_octopus_celebration
    "oops" -> R.drawable.gm_emote_octopus_oops
    "greeting" -> R.drawable.gm_emote_octopus_greeting
    "confused" -> R.drawable.gm_emote_octopus_confused
    "applause" -> R.drawable.gm_emote_octopus_applause
    "break" -> R.drawable.gm_emote_octopus_break
    "ready" -> R.drawable.gm_emote_octopus_ready
    else -> error("Unmapped GridMates emote")
}

/** Approved Honeybee V1 artwork; stable wire IDs are unchanged. */
internal fun honeybeeEmoteDrawable(emote: GridMatesEmote): Int = when (emote.id) {
    "happy" -> R.drawable.gm_emote_honeybee_happy
    "approve" -> R.drawable.gm_emote_honeybee_approve
    "disapprove" -> R.drawable.gm_emote_honeybee_disapprove
    "appreciation" -> R.drawable.gm_emote_honeybee_appreciation
    "thinking" -> R.drawable.gm_emote_honeybee_thinking
    "celebration" -> R.drawable.gm_emote_honeybee_celebration
    "oops" -> R.drawable.gm_emote_honeybee_oops
    "greeting" -> R.drawable.gm_emote_honeybee_greeting
    "confused" -> R.drawable.gm_emote_honeybee_confused
    "applause" -> R.drawable.gm_emote_honeybee_applause
    "break" -> R.drawable.gm_emote_honeybee_break
    "ready" -> R.drawable.gm_emote_honeybee_ready
    else -> error("Unmapped GridMates emote")
}

/** Approved Cow V1 artwork; stable wire IDs are unchanged. */
internal fun cowEmoteDrawable(emote: GridMatesEmote): Int = when (emote.id) {
    "happy" -> R.drawable.gm_emote_cow_happy
    "approve" -> R.drawable.gm_emote_cow_approve
    "disapprove" -> R.drawable.gm_emote_cow_disapprove
    "appreciation" -> R.drawable.gm_emote_cow_appreciation
    "thinking" -> R.drawable.gm_emote_cow_thinking
    "celebration" -> R.drawable.gm_emote_cow_celebration
    "oops" -> R.drawable.gm_emote_cow_oops
    "greeting" -> R.drawable.gm_emote_cow_greeting
    "confused" -> R.drawable.gm_emote_cow_confused
    "applause" -> R.drawable.gm_emote_cow_applause
    "break" -> R.drawable.gm_emote_cow_break
    "ready" -> R.drawable.gm_emote_cow_ready
    else -> error("Unmapped GridMates emote")
}


/** Owner-approved Little Coo V1; existing semantic wire IDs are unchanged. */
internal fun pigeonEmoteDrawable(emote: GridMatesEmote): Int = when (emote.id) {
    "happy" -> R.drawable.gm_emote_pigeon_happy
    "approve" -> R.drawable.gm_emote_pigeon_approve
    "disapprove" -> R.drawable.gm_emote_pigeon_disapprove
    "appreciation" -> R.drawable.gm_emote_pigeon_appreciation
    "thinking" -> R.drawable.gm_emote_pigeon_thinking
    "celebration" -> R.drawable.gm_emote_pigeon_celebration
    "oops" -> R.drawable.gm_emote_pigeon_oops
    "greeting" -> R.drawable.gm_emote_pigeon_greeting
    "confused" -> R.drawable.gm_emote_pigeon_confused
    "applause" -> R.drawable.gm_emote_pigeon_applause
    "break" -> R.drawable.gm_emote_pigeon_break
    "ready" -> R.drawable.gm_emote_pigeon_ready
    else -> error("Unmapped GridMates emote")
}
