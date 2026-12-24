package com.grahambartley.heistcraft.hearing;

import com.grahambartley.heistcraft.vault.enemy.CountingOrderEntity;
import net.minecraft.entity.mob.Angerable;
import net.minecraft.entity.mob.HoglinEntity;
import net.minecraft.entity.mob.HostileEntity;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.mob.Monster;
import net.minecraft.entity.mob.SlimeEntity;
import net.minecraft.entity.passive.DolphinEntity;
import net.minecraft.entity.passive.IronGolemEntity;
import net.minecraft.entity.passive.VillagerEntity;

public enum ShotReaction {
  ANSWER,
  HIDE,
  TURN,
  COME_TO_LOOK,
  BOLT,
  NONE;

  public static ShotReaction of(final Class<? extends MobEntity> mob) {
    if (CountingOrderEntity.class.isAssignableFrom(mob)) {
      return ANSWER;
    }
    if (VillagerEntity.class.isAssignableFrom(mob)) {
      return HIDE;
    }
    if (IronGolemEntity.class.isAssignableFrom(mob)) {
      return TURN;
    }
    if (Angerable.class.isAssignableFrom(mob) || DolphinEntity.class.isAssignableFrom(mob)) {
      return NONE;
    }
    if (!Monster.class.isAssignableFrom(mob)) {
      return BOLT;
    }
    return getsAbout(mob) ? COME_TO_LOOK : NONE;
  }

  private static boolean getsAbout(final Class<? extends MobEntity> monster) {
    return HostileEntity.class.isAssignableFrom(monster)
        || HoglinEntity.class.isAssignableFrom(monster)
        || SlimeEntity.class.isAssignableFrom(monster);
  }
}
