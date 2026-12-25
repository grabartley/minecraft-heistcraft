package com.grahambartley.heistcraft.skill;

import com.grahambartley.heistcraft.passive.LoudPassives;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.registry.tag.DamageTypeTags;
import net.minecraft.server.network.ServerPlayerEntity;

public final class DamageTaken {

  private DamageTaken() {}

  public static float afterSkills(
      final LivingEntity victim, final DamageSource source, final float amount) {
    return victim instanceof ServerPlayerEntity player
            && resistible(source)
            && !SkillGround.betweenPlayers(source.getAttacker(), player)
            && SkillGround.allows(player)
        ? (float) (amount * LoudPassives.damageTakenLeft(player))
        : amount;
  }

  static boolean resistible(final DamageSource source) {
    return !source.isIn(DamageTypeTags.BYPASSES_EFFECTS)
        && !source.isIn(DamageTypeTags.BYPASSES_RESISTANCE);
  }
}
