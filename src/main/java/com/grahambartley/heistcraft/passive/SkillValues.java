package com.grahambartley.heistcraft.passive;

import com.grahambartley.heistcraft.HeistCraft;
import com.grahambartley.shared.skills.api.PlayerSkills;
import com.grahambartley.shared.skills.api.PowerUse;
import com.grahambartley.shared.skills.api.SkillData;
import java.util.List;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.Identifier;

final class SkillValues {

  private static final double TICKS_PER_SECOND = 20.0;

  private SkillValues() {}

  static double valueOr(final PlayerEntity player, final Identifier value, final double usual) {
    final List<Double> values = PlayerSkills.values(player, value);
    return values.isEmpty() ? usual : values.getFirst();
  }

  static int ticksOr(final PlayerEntity player, final Identifier seconds, final int usual) {
    return ticks(valueOr(player, seconds, usual / TICKS_PER_SECOND));
  }

  static int ticks(final double seconds) {
    return (int) Math.round(seconds * TICKS_PER_SECOND);
  }

  static List<Double> cooldownCuts(
      final PlayerEntity player,
      final PowerUse use,
      final Identifier branch,
      final Identifier cut) {
    return SkillData.of(player.getWorld())
        .skill(use.skillId())
        .filter(skill -> skill.branch().equals(branch))
        .map(skill -> PlayerSkills.values(player, cut))
        .orElse(List.of());
  }

  static Identifier id(final String path) {
    return Identifier.of(HeistCraft.MOD_ID, path);
  }
}
