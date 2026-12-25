package com.grahambartley.heistcraft.passive;

import static com.grahambartley.heistcraft.passive.SkillValues.id;
import static com.grahambartley.heistcraft.passive.SkillValues.valueOr;

import com.grahambartley.shared.skills.api.PlayerSkills;
import com.grahambartley.shared.skills.api.PowerUse;
import java.util.List;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.Identifier;

public final class LoudPassives {

  private static final Identifier BRANCH = id("loud");
  private static final Identifier DAMAGE_CUT = id("grit_damage_cut");
  private static final Identifier RELOAD_CUT = id("fast_hands_reload_cut");
  private static final Identifier RECOIL_CUT = id("fast_hands_recoil_cut");
  private static final Identifier HEAVY_BAG_SLOW = id("heavy_bag_slow");
  private static final Identifier VERY_HEAVY_BAG_SLOW = id("very_heavy_bag_slow");
  private static final Identifier ANY_WEIGHT_SPRINT = id("any_weight_sprint");
  private static final Identifier DRILL_TIME_CUT = id("drill_time_cut");
  private static final Identifier DOORWAY_SECONDS = id("doorway_seconds");
  private static final Identifier DOORWAY_DAMAGE = id("doorway_damage");
  private static final Identifier DOORWAY_AIM_CUT = id("doorway_aim_cut");
  private static final Identifier LAST_STAND_HEALTH = id("last_stand_health");
  private static final Identifier LAST_STAND_SAFE_SECONDS = id("last_stand_safe_seconds");
  private static final Identifier COOLDOWN_CUT = id("loud_cooldown_cut");

  private LoudPassives() {}

  public static double damageTakenLeft(final PlayerEntity player) {
    return Cuts.left(PlayerSkills.values(player, DAMAGE_CUT));
  }

  public static double reloadTimeLeft(final PlayerEntity player) {
    return Cuts.left(PlayerSkills.values(player, RELOAD_CUT));
  }

  public static double recoilLeft(final PlayerEntity player) {
    return Cuts.left(PlayerSkills.values(player, RECOIL_CUT));
  }

  public static double heavyBagSlow(final PlayerEntity player, final double usual) {
    return valueOr(player, HEAVY_BAG_SLOW, usual);
  }

  public static double veryHeavyBagSlow(final PlayerEntity player, final double usual) {
    return valueOr(player, VERY_HEAVY_BAG_SLOW, usual);
  }

  public static boolean sprintsAtAnyWeight(final PlayerEntity player) {
    return PlayerSkills.value(player, ANY_WEIGHT_SPRINT) > 0.0;
  }

  public static double drillTimeLeft(final PlayerEntity player) {
    return Cuts.left(PlayerSkills.values(player, DRILL_TIME_CUT));
  }

  public static int doorwayTicks(final PlayerEntity player) {
    return ticks(player, DOORWAY_SECONDS);
  }

  public static double doorwayDamage(final PlayerEntity player) {
    return 1.0 + PlayerSkills.value(player, DOORWAY_DAMAGE);
  }

  public static double doorwayAimTimeLeft(final PlayerEntity player) {
    return Cuts.left(PlayerSkills.values(player, DOORWAY_AIM_CUT));
  }

  public static float lastStandHealth(final PlayerEntity player) {
    return (float) PlayerSkills.value(player, LAST_STAND_HEALTH);
  }

  public static int lastStandSafeTicks(final PlayerEntity player) {
    return ticks(player, LAST_STAND_SAFE_SECONDS);
  }

  public static List<Double> cooldownCuts(final PlayerEntity player, final PowerUse use) {
    return SkillValues.cooldownCuts(player, use, BRANCH, COOLDOWN_CUT);
  }

  private static int ticks(final PlayerEntity player, final Identifier seconds) {
    return SkillValues.ticks(PlayerSkills.value(player, seconds));
  }
}
