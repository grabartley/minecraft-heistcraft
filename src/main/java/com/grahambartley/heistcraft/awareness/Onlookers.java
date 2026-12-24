package com.grahambartley.heistcraft.awareness;

import com.grahambartley.heistcraft.vault.enemy.CountingOrderEntity;
import net.minecraft.entity.Entity;
import net.minecraft.entity.passive.IronGolemEntity;
import net.minecraft.entity.passive.VillagerEntity;

public enum Onlookers {
  ORDER {
    @Override
    public boolean canInclude(final Entity entity) {
      return entity instanceof CountingOrderEntity;
    }
  },
  VILLAGE {
    @Override
    public boolean canInclude(final Entity entity) {
      return entity instanceof IronGolemEntity || entity instanceof VillagerEntity;
    }
  };

  public abstract boolean canInclude(Entity entity);

  public boolean include(final Entity entity) {
    return entity.isAlive()
        && canInclude(entity)
        && !(entity instanceof VillagerEntity villager && villager.isSleeping());
  }
}
