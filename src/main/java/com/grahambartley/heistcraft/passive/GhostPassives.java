package com.grahambartley.heistcraft.passive;

import com.grahambartley.heistcraft.HeistCraft;
import com.grahambartley.shared.skills.api.PlayerSkills;
import com.grahambartley.shared.skills.api.PowerUse;
import com.grahambartley.shared.skills.api.SkillData;
import java.util.List;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.Identifier;
import org.jetbrains.annotations.Nullable;

public final class GhostPassives {

  private static final Identifier BRANCH = id("ghost");
  private static final Identifier SPRINT_HEAT_CUT = id("sprint_heat_cut");
  private static final Identifier SAFE_FALL_BLOCKS = id("safe_fall_blocks");
  private static final Identifier SNEAK_SIGHT_BLOCKS = id("sneak_sight_blocks");
  private static final Identifier PICK_STRAIN_CUT = id("pick_strain_cut");
  private static final Identifier SNEAK_SPEED = id("sneak_speed");
  private static final Identifier BODY_CARRY_SPEED = id("body_carry_speed");
  private static final Identifier BODY_CATCH = id("body_catch");
  private static final Identifier LONG_SLEEP = id("long_sleep");
  private static final Identifier COOLDOWN_CUT = id("ghost_cooldown_cut");

  private GhostPassives() {}

  public static double sprintHeatLeft(final PlayerEntity player) {
    return Cuts.left(PlayerSkills.values(player, SPRINT_HEAT_CUT));
  }

  public static double extraSafeFall(final PlayerEntity player) {
    return PlayerSkills.value(player, SAFE_FALL_BLOCKS);
  }

  public static double sightRange(final PlayerEntity player, final double usual) {
    return player.isSneaking()
        ? Math.min(usual, valueOr(player, SNEAK_SIGHT_BLOCKS, usual))
        : usual;
  }

  public static double pickStrainLeft(final PlayerEntity player) {
    return Cuts.left(PlayerSkills.values(player, PICK_STRAIN_CUT));
  }

  public static double sneakSpeed(final PlayerEntity player, final double usual) {
    return valueOr(player, SNEAK_SPEED, usual);
  }

  public static double bodyCarrySpeed(final PlayerEntity player, final double usual) {
    return valueOr(player, BODY_CARRY_SPEED, usual);
  }

  public static boolean catchesBodies(final PlayerEntity player) {
    return PlayerSkills.value(player, BODY_CATCH) > 0.0;
  }

  public static int ticksDown(@Nullable final Entity by, final int usual) {
    return by instanceof PlayerEntity player
        ? (int) Math.round(usual * (1.0 + PlayerSkills.value(player, LONG_SLEEP)))
        : usual;
  }

  public static List<Double> cooldownCuts(final PlayerEntity player, final PowerUse use) {
    return SkillData.of(player.getWorld())
        .skill(use.skillId())
        .filter(skill -> skill.branch().equals(BRANCH))
        .map(skill -> PlayerSkills.values(player, COOLDOWN_CUT))
        .orElse(List.of());
  }

  private static double valueOr(
      final PlayerEntity player, final Identifier value, final double usual) {
    final List<Double> values = PlayerSkills.values(player, value);
    return values.isEmpty() ? usual : values.getFirst();
  }

  private static Identifier id(final String path) {
    return Identifier.of(HeistCraft.MOD_ID, path);
  }
}
