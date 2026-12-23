package com.grahambartley.heistcraft.movement;

import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.attribute.EntityAttributeInstance;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.util.Identifier;

public final class SpeedModifiers {

  private SpeedModifiers() {}

  public static boolean has(final LivingEntity entity, final Identifier modifier) {
    if (entity.getAttributes() == null) {
      return false;
    }
    final EntityAttributeInstance speed =
        entity.getAttributeInstance(EntityAttributes.GENERIC_MOVEMENT_SPEED);
    return speed != null && speed.hasModifier(modifier);
  }
}
