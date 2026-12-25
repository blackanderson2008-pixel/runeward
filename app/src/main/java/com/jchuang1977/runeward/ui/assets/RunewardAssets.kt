package com.jchuang1977.runeward.ui.assets

import android.content.Context
import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import com.jchuang1977.runeward.R
import com.jchuang1977.runeward.domain.engine.RunewardEngine
import com.jchuang1977.runeward.domain.model.AchievementId
import com.jchuang1977.runeward.domain.model.CardInstance
import com.jchuang1977.runeward.domain.model.CardType
import com.jchuang1977.runeward.domain.model.Difficulty
import com.jchuang1977.runeward.domain.model.FightState
import com.jchuang1977.runeward.domain.model.FoeKind
import com.jchuang1977.runeward.domain.model.HeroClass
import com.jchuang1977.runeward.domain.model.NodeKind
import com.jchuang1977.runeward.domain.model.PotionId
import com.jchuang1977.runeward.domain.model.RelicId

enum class StatusKind {
    BURN,
    WEAK,
    EXPO,
    MIGHT,
    FORT,
    PYRE
}

object RunewardAssets {

    @DrawableRes
    fun cardArt(id: String): Int = when (id) {
        "strike" -> R.drawable.card_strike
        "guard" -> R.drawable.card_guard
        "ember" -> R.drawable.card_ember
        "cleave" -> R.drawable.card_cleave
        "twin" -> R.drawable.card_twin
        "bash" -> R.drawable.card_bash
        "jab" -> R.drawable.card_jab
        "brace" -> R.drawable.card_brace
        "sidestep" -> R.drawable.card_sidestep
        "insight" -> R.drawable.card_insight
        "surge" -> R.drawable.card_surge
        "hex" -> R.drawable.card_hex
        "inferno" -> R.drawable.card_inferno
        "kindle" -> R.drawable.card_kindle
        "bulwark" -> R.drawable.card_bulwark
        "rage" -> R.drawable.card_rage
        "flurry" -> R.drawable.card_flurry
        "smite" -> R.drawable.card_smite
        "mend" -> R.drawable.card_mend
        "riposte" -> R.drawable.card_riposte
        "blight" -> R.drawable.card_blight
        "reckless" -> R.drawable.card_reckless
        "pyre" -> R.drawable.card_pyre
        "rally" -> R.drawable.card_rally
        "shieldslam" -> R.drawable.card_shieldslam
        "detonate" -> R.drawable.card_detonate
        "bloodpact" -> R.drawable.card_bloodpact
        "bloodlet" -> R.drawable.card_bloodlet
        "momentum" -> R.drawable.card_momentum
        "catalyst" -> R.drawable.card_catalyst
        "aegis" -> R.drawable.card_aegis
        "execute" -> R.drawable.card_execute
        "phantomstep" -> R.drawable.card_phantomstep
        "backstab" -> R.drawable.card_backstab
        "envenom" -> R.drawable.card_envenom
        "starfall" -> R.drawable.card_starfall
        "chronoshift" -> R.drawable.card_chronoshift
        "arcaneflow" -> R.drawable.card_arcaneflow
        "burnscar" -> R.drawable.card_burnscar
        "doubt" -> R.drawable.card_doubt
        else -> R.drawable.card_strike
    }

    @StringRes
    fun cardNameRes(id: String): Int = when (id) {
        "strike" -> R.string.card_strike
        "guard" -> R.string.card_guard
        "ember" -> R.string.card_ember
        "cleave" -> R.string.card_cleave
        "twin" -> R.string.card_twin
        "bash" -> R.string.card_bash
        "jab" -> R.string.card_jab
        "brace" -> R.string.card_brace
        "sidestep" -> R.string.card_sidestep
        "insight" -> R.string.card_insight
        "surge" -> R.string.card_surge
        "hex" -> R.string.card_hex
        "inferno" -> R.string.card_inferno
        "kindle" -> R.string.card_kindle
        "bulwark" -> R.string.card_bulwark
        "rage" -> R.string.card_rage
        "flurry" -> R.string.card_flurry
        "smite" -> R.string.card_smite
        "mend" -> R.string.card_mend
        "riposte" -> R.string.card_riposte
        "blight" -> R.string.card_blight
        "reckless" -> R.string.card_reckless
        "pyre" -> R.string.card_pyre
        "rally" -> R.string.card_rally
        "shieldslam" -> R.string.card_shieldslam
        "detonate" -> R.string.card_detonate
        "bloodpact" -> R.string.card_bloodpact
        "bloodlet" -> R.string.card_bloodlet
        "momentum" -> R.string.card_momentum
        "catalyst" -> R.string.card_catalyst
        "aegis" -> R.string.card_aegis
        "execute" -> R.string.card_execute
        "phantomstep" -> R.string.card_phantomstep
        "backstab" -> R.string.card_backstab
        "envenom" -> R.string.card_envenom
        "starfall" -> R.string.card_starfall
        "chronoshift" -> R.string.card_chronoshift
        "arcaneflow" -> R.string.card_arcaneflow
        "burnscar" -> R.string.card_burnscar
        "doubt" -> R.string.card_doubt
        else -> R.string.card_strike
    }

    @DrawableRes
    fun foeArt(kind: FoeKind): Int = when (kind) {
        FoeKind.SLIME -> R.drawable.foe_slime
        FoeKind.RAIDER -> R.drawable.foe_raider
        FoeKind.BATS -> R.drawable.foe_bats
        FoeKind.CULTIST -> R.drawable.foe_cultist
        FoeKind.KNIGHT -> R.drawable.foe_knight
        FoeKind.WITCH -> R.drawable.foe_witch
        FoeKind.GOLEM -> R.drawable.foe_golem
        FoeKind.WRAITH -> R.drawable.foe_wraith
        FoeKind.DRAKE -> R.drawable.foe_drake
        FoeKind.SENTINEL -> R.drawable.foe_sentinel
        FoeKind.KING -> R.drawable.foe_king
        FoeKind.HAG -> R.drawable.foe_hag
        FoeKind.TITAN -> R.drawable.foe_titan
    }

    @StringRes
    fun foeNameRes(kind: FoeKind): Int = when (kind) {
        FoeKind.SLIME -> R.string.foe_slime
        FoeKind.RAIDER -> R.string.foe_raider
        FoeKind.BATS -> R.string.foe_bats
        FoeKind.CULTIST -> R.string.foe_cultist
        FoeKind.KNIGHT -> R.string.foe_knight
        FoeKind.WITCH -> R.string.foe_witch
        FoeKind.GOLEM -> R.string.foe_golem
        FoeKind.WRAITH -> R.string.foe_wraith
        FoeKind.DRAKE -> R.string.foe_drake
        FoeKind.SENTINEL -> R.string.foe_sentinel
        FoeKind.KING -> R.string.foe_king
        FoeKind.HAG -> R.string.foe_hag
        FoeKind.TITAN -> R.string.foe_titan
    }

    @StringRes
    fun foeLoreRes(kind: FoeKind): Int = when (kind) {
        FoeKind.SLIME -> R.string.foe_lore_slime
        FoeKind.RAIDER -> R.string.foe_lore_raider
        FoeKind.BATS -> R.string.foe_lore_bats
        FoeKind.CULTIST -> R.string.foe_lore_cultist
        FoeKind.KNIGHT -> R.string.foe_lore_knight
        FoeKind.WITCH -> R.string.foe_lore_witch
        FoeKind.GOLEM -> R.string.foe_lore_golem
        FoeKind.WRAITH -> R.string.foe_lore_wraith
        FoeKind.DRAKE -> R.string.foe_lore_drake
        FoeKind.SENTINEL -> R.string.foe_lore_sentinel
        FoeKind.KING -> R.string.foe_lore_king
        FoeKind.HAG -> R.string.foe_lore_hag
        FoeKind.TITAN -> R.string.foe_lore_titan
    }

    @DrawableRes
    fun relicIcon(relic: RelicId): Int = when (relic) {
        RelicId.WHETSTONE -> R.drawable.ic_relic_whetstone
        RelicId.OAK -> R.drawable.ic_relic_oak
        RelicId.LANTERN -> R.drawable.ic_relic_lantern
        RelicId.SATCHEL -> R.drawable.ic_relic_satchel
        RelicId.PHOENIX -> R.drawable.ic_relic_phoenix
        RelicId.COAL -> R.drawable.ic_relic_coal
        RelicId.THORN -> R.drawable.ic_relic_thorn
        RelicId.CROWN -> R.drawable.ic_relic_crown
        RelicId.IDOL -> R.drawable.ic_relic_idol
        RelicId.HEXSTONE -> R.drawable.ic_relic_hexstone
        RelicId.OATHBREAKER -> R.drawable.ic_relic_oathbreaker
        RelicId.GREED_CHALICE -> R.drawable.ic_relic_greed_chalice
        RelicId.ETERNAL_VAULT -> R.drawable.ic_relic_eternal_vault
    }

    @StringRes
    fun relicNameRes(relic: RelicId): Int = when (relic) {
        RelicId.WHETSTONE -> R.string.relic_whetstone_name
        RelicId.OAK -> R.string.relic_oak_name
        RelicId.LANTERN -> R.string.relic_lantern_name
        RelicId.SATCHEL -> R.string.relic_satchel_name
        RelicId.PHOENIX -> R.string.relic_phoenix_name
        RelicId.COAL -> R.string.relic_coal_name
        RelicId.THORN -> R.string.relic_thorn_name
        RelicId.CROWN -> R.string.relic_crown_name
        RelicId.IDOL -> R.string.relic_idol_name
        RelicId.HEXSTONE -> R.string.relic_hexstone_name
        RelicId.OATHBREAKER -> R.string.relic_oathbreaker_name
        RelicId.GREED_CHALICE -> R.string.relic_greed_chalice_name
        RelicId.ETERNAL_VAULT -> R.string.relic_eternal_vault_name
    }

    @StringRes
    fun relicDescRes(relic: RelicId): Int = when (relic) {
        RelicId.WHETSTONE -> R.string.relic_whetstone_desc
        RelicId.OAK -> R.string.relic_oak_desc
        RelicId.LANTERN -> R.string.relic_lantern_desc
        RelicId.SATCHEL -> R.string.relic_satchel_desc
        RelicId.PHOENIX -> R.string.relic_phoenix_desc
        RelicId.COAL -> R.string.relic_coal_desc
        RelicId.THORN -> R.string.relic_thorn_desc
        RelicId.CROWN -> R.string.relic_crown_desc
        RelicId.IDOL -> R.string.relic_idol_desc
        RelicId.HEXSTONE -> R.string.relic_hexstone_desc
        RelicId.OATHBREAKER -> R.string.relic_oathbreaker_desc
        RelicId.GREED_CHALICE -> R.string.relic_greed_chalice_desc
        RelicId.ETERNAL_VAULT -> R.string.relic_eternal_vault_desc
    }

    @DrawableRes
    fun heroIcon(hero: HeroClass): Int = when (hero) {
        HeroClass.EMBER_KNIGHT -> R.drawable.ic_hero_knight
        HeroClass.SHADOW_ROGUE -> R.drawable.ic_hero_rogue
        HeroClass.ARCANE_SEER -> R.drawable.ic_hero_seer
    }

    @StringRes
    fun heroNameRes(hero: HeroClass): Int = when (hero) {
        HeroClass.EMBER_KNIGHT -> R.string.hero_knight_name
        HeroClass.SHADOW_ROGUE -> R.string.hero_rogue_name
        HeroClass.ARCANE_SEER -> R.string.hero_seer_name
    }

    @StringRes
    fun heroHintRes(hero: HeroClass): Int = when (hero) {
        HeroClass.EMBER_KNIGHT -> R.string.hero_knight_hint
        HeroClass.SHADOW_ROGUE -> R.string.hero_rogue_hint
        HeroClass.ARCANE_SEER -> R.string.hero_seer_hint
    }

    @StringRes
    fun achievementNameRes(ach: AchievementId): Int = when (ach) {
        AchievementId.FIRST_VICTORY -> R.string.ach_first_victory_name
        AchievementId.MINIMALIST -> R.string.ach_minimalist_name
        AchievementId.UNTOUCHABLE_BOSS -> R.string.ach_untouchable_boss_name
        AchievementId.ONE_PUNCH -> R.string.ach_one_punch_name
        AchievementId.ENDLESS_WALKER -> R.string.ach_endless_walker_name
        AchievementId.DAILY_CONQUEROR -> R.string.ach_daily_conqueror_name
        AchievementId.ASCENSION_5 -> R.string.ach_ascension_5_name
        AchievementId.ALL_HEROES -> R.string.ach_all_heroes_name
        AchievementId.SLAYER_100 -> R.string.ach_slayer_100_name
        AchievementId.CURSE_BREAKER -> R.string.ach_curse_breaker_name
    }

    @StringRes
    fun achievementDescRes(ach: AchievementId): Int = when (ach) {
        AchievementId.FIRST_VICTORY -> R.string.ach_first_victory_desc
        AchievementId.MINIMALIST -> R.string.ach_minimalist_desc
        AchievementId.UNTOUCHABLE_BOSS -> R.string.ach_untouchable_boss_desc
        AchievementId.ONE_PUNCH -> R.string.ach_one_punch_desc
        AchievementId.ENDLESS_WALKER -> R.string.ach_endless_walker_desc
        AchievementId.DAILY_CONQUEROR -> R.string.ach_daily_conqueror_desc
        AchievementId.ASCENSION_5 -> R.string.ach_ascension_5_desc
        AchievementId.ALL_HEROES -> R.string.ach_all_heroes_desc
        AchievementId.SLAYER_100 -> R.string.ach_slayer_100_desc
        AchievementId.CURSE_BREAKER -> R.string.ach_curse_breaker_desc
    }

    @DrawableRes
    fun potionIcon(potion: PotionId): Int = when (potion) {
        PotionId.FIRE -> R.drawable.ic_potion_fire
        PotionId.BLOCK -> R.drawable.ic_potion_block
        PotionId.MIGHT -> R.drawable.ic_potion_might
        PotionId.SWIFT -> R.drawable.ic_potion_swift
        PotionId.VITAL -> R.drawable.ic_potion_vital
    }

    @StringRes
    fun potionNameRes(potion: PotionId): Int = when (potion) {
        PotionId.FIRE -> R.string.potion_fire_name
        PotionId.BLOCK -> R.string.potion_block_name
        PotionId.MIGHT -> R.string.potion_might_name
        PotionId.SWIFT -> R.string.potion_swift_name
        PotionId.VITAL -> R.string.potion_vital_name
    }

    @StringRes
    fun potionDescRes(potion: PotionId): Int = when (potion) {
        PotionId.FIRE -> R.string.potion_fire_desc
        PotionId.BLOCK -> R.string.potion_block_desc
        PotionId.MIGHT -> R.string.potion_might_desc
        PotionId.SWIFT -> R.string.potion_swift_desc
        PotionId.VITAL -> R.string.potion_vital_desc
    }

    @DrawableRes
    fun nodeIcon(kind: NodeKind): Int = when (kind) {
        NodeKind.FIGHT -> R.drawable.ic_node_fight
        NodeKind.ELITE -> R.drawable.ic_node_elite
        NodeKind.REST -> R.drawable.ic_node_rest
        NodeKind.SHOP -> R.drawable.ic_node_shop
        NodeKind.CHEST -> R.drawable.ic_node_chest
        NodeKind.EVENT -> R.drawable.ic_node_event
        NodeKind.BOSS -> R.drawable.ic_node_boss
    }

    @StringRes
    fun nodeNameRes(kind: NodeKind): Int = when (kind) {
        NodeKind.FIGHT -> R.string.node_fight
        NodeKind.ELITE -> R.string.node_elite
        NodeKind.REST -> R.string.node_rest
        NodeKind.SHOP -> R.string.node_shop
        NodeKind.CHEST -> R.string.node_chest
        NodeKind.EVENT -> R.string.node_event
        NodeKind.BOSS -> R.string.node_boss
    }

    @DrawableRes
    fun statusIcon(status: StatusKind): Int = when (status) {
        StatusKind.BURN -> R.drawable.ic_stat_burn
        StatusKind.WEAK -> R.drawable.ic_stat_weak
        StatusKind.EXPO -> R.drawable.ic_stat_expo
        StatusKind.MIGHT -> R.drawable.ic_stat_might
        StatusKind.FORT -> R.drawable.ic_stat_fort
        StatusKind.PYRE -> R.drawable.ic_stat_pyre
    }

    @StringRes
    fun statusNameRes(status: StatusKind): Int = when (status) {
        StatusKind.BURN -> R.string.stat_burn_name
        StatusKind.WEAK -> R.string.stat_weak_name
        StatusKind.EXPO -> R.string.stat_expo_name
        StatusKind.MIGHT -> R.string.stat_might_name
        StatusKind.FORT -> R.string.stat_fort_name
        StatusKind.PYRE -> R.string.stat_pyre_name
    }

    @StringRes
    fun statusDescRes(status: StatusKind): Int = when (status) {
        StatusKind.BURN -> R.string.stat_burn_desc
        StatusKind.WEAK -> R.string.stat_weak_desc
        StatusKind.EXPO -> R.string.stat_expo_desc
        StatusKind.MIGHT -> R.string.stat_might_desc
        StatusKind.FORT -> R.string.stat_fort_desc
        StatusKind.PYRE -> R.string.stat_pyre_desc
    }

    @DrawableRes
    fun cardTypeIcon(type: CardType): Int = when (type) {
        CardType.ATK -> R.drawable.ic_sword_atk
        CardType.SKL -> R.drawable.ic_shield
        CardType.POW -> R.drawable.ic_power_star
        CardType.CURSE -> R.drawable.ic_node_elite
    }

    @StringRes
    fun cardTypeRes(type: CardType): Int = when (type) {
        CardType.ATK -> R.string.card_type_atk
        CardType.SKL -> R.string.card_type_skl
        CardType.POW -> R.string.card_type_pow
        CardType.CURSE -> R.string.card_type_curse
    }

    @DrawableRes
    fun actBackground(act: Int): Int = when (act % 3) {
        0 -> R.drawable.bg_act_1
        1 -> R.drawable.bg_act_2
        else -> R.drawable.bg_act_3
    }

    @StringRes
    fun actNameRes(act: Int): Int = when (act % 3) {
        0 -> R.string.act_name_1
        1 -> R.string.act_name_2
        else -> R.string.act_name_3
    }

    @StringRes
    fun diffNameRes(diff: Difficulty): Int = when (diff) {
        Difficulty.EASY -> R.string.diff_easy
        Difficulty.NORMAL -> R.string.diff_normal
        Difficulty.HARD -> R.string.diff_hard
    }

    @StringRes
    fun diffHintRes(diff: Difficulty): Int = when (diff) {
        Difficulty.EASY -> R.string.diff_easy_hint
        Difficulty.NORMAL -> R.string.diff_normal_hint
        Difficulty.HARD -> R.string.diff_hard_hint
    }

    data class EffectLineDisplay(
        val text: String,
        val isBoosted: Boolean = false,
        val isWeakened: Boolean = false
    )

    fun cardEffectLines(
        context: Context,
        card: CardInstance,
        fight: FightState? = null,
        targetIndex: Int? = null,
        relics: List<RelicId> = emptyList()
    ): List<EffectLineDisplay> {
        val def = RunewardEngine.effectiveCard(card)
        val out = mutableListOf<EffectLineDisplay>()
        if (def.dmgFromBlock) {
            if (fight != null) {
                val shown = RunewardEngine.previewCardDamage(fight, card, targetIndex)
                out.add(
                    EffectLineDisplay(
                        text = context.getString(R.string.fx_dmg_from_block, shown),
                        isBoosted = shown > 0
                    )
                )
            } else {
                out.add(EffectLineDisplay(context.getString(R.string.fx_dmg_from_block_base)))
            }
        }
        if (def.dmg > 0) {
            val shownDmg = if (fight != null) {
                RunewardEngine.previewCardDamage(fight, card, targetIndex)
            } else {
                def.dmg
            }
            val line = when {
                def.aoe && def.hits > 1 -> context.getString(R.string.fx_dmg_aoe_multi, shownDmg, def.hits)
                def.aoe -> context.getString(R.string.fx_dmg_aoe, shownDmg)
                def.hits > 1 -> context.getString(R.string.fx_dmg_multi, shownDmg, def.hits)
                else -> context.getString(R.string.fx_dmg, shownDmg)
            }
            out.add(
                EffectLineDisplay(
                    text = line,
                    isBoosted = fight != null && shownDmg > def.dmg,
                    isWeakened = fight != null && shownDmg < def.dmg
                )
            )
        }
        if (def.blk > 0) out.add(EffectLineDisplay(context.getString(R.string.fx_blk, def.blk)))
        if (def.retainBlock) out.add(EffectLineDisplay(context.getString(R.string.fx_retain_block)))
        if (def.doubleBurn) out.add(EffectLineDisplay(context.getString(R.string.fx_double_burn)))
        if (def.triggerBurn) out.add(EffectLineDisplay(context.getString(R.string.fx_trigger_burn), isBoosted = true))
        if (def.burnBonusDmg > 0) out.add(EffectLineDisplay(context.getString(R.string.fx_burn_bonus, def.burnBonusDmg)))
        if (def.executeDouble) out.add(EffectLineDisplay(context.getString(R.string.fx_execute_double)))
        if (def.bloodPact > 0) out.add(EffectLineDisplay(context.getString(R.string.fx_blood_pact, def.bloodPact)))
        if (def.momentumBlk > 0) out.add(EffectLineDisplay(context.getString(R.string.fx_momentum, def.momentumBlk)))
        if (def.envenom > 0) out.add(EffectLineDisplay(context.getString(R.string.fx_envenom, def.envenom)))
        if (def.arcaneFlow > 0) out.add(EffectLineDisplay(context.getString(R.string.fx_arcane_flow, def.arcaneFlow, def.arcaneFlow * 3)))
        if (def.unplayable) out.add(EffectLineDisplay(context.getString(R.string.card_unplayable_tag), isWeakened = true))
        if (def.endTurnBurnSelf > 0) out.add(EffectLineDisplay(context.getString(R.string.fx_end_turn_burn, def.endTurnBurnSelf), isWeakened = true))
        if (def.burn > 0) {
            val shownBurn = RunewardEngine.previewCardBurn(relics, card)
            val burnText = if (def.aoe) {
                context.getString(R.string.fx_burn_aoe, shownBurn)
            } else {
                context.getString(R.string.fx_burn, shownBurn)
            }
            out.add(
                EffectLineDisplay(
                    text = burnText,
                    isBoosted = shownBurn > def.burn
                )
            )
        }
        if (def.weak > 0) {
            out.add(
                EffectLineDisplay(
                    if (def.aoe) context.getString(R.string.fx_weak_aoe, def.weak)
                    else context.getString(R.string.fx_weak, def.weak)
                )
            )
        }
        if (def.expo > 0) out.add(EffectLineDisplay(context.getString(R.string.fx_expo, def.expo)))
        if (def.draw > 0) out.add(EffectLineDisplay(context.getString(R.string.fx_draw, def.draw)))
        if (def.en > 0) out.add(EffectLineDisplay(context.getString(R.string.fx_en, def.en)))
        if (def.heal > 0) out.add(EffectLineDisplay(context.getString(R.string.fx_heal, def.heal)))
        if (def.selfDmg > 0) out.add(EffectLineDisplay(context.getString(R.string.fx_self, def.selfDmg)))
        if (def.might > 0) out.add(EffectLineDisplay(context.getString(R.string.fx_might, def.might)))
        if (def.fort > 0) out.add(EffectLineDisplay(context.getString(R.string.fx_fort, def.fort)))
        if (def.pyre > 0) out.add(EffectLineDisplay(context.getString(R.string.fx_pyre, def.pyre)))
        return out
    }
}
