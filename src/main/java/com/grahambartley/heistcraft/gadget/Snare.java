package com.grahambartley.heistcraft.gadget;

import com.grahambartley.heistcraft.protection.AfterProtection;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.damage.DamageSource;

interface Snare {

  float TOUCH = 1.0f;

  void snare(LivingEntity target);

  static void register() {
    AfterProtection.onDamage(
        (target, source, amount) -> {
          if (amount > 0.0f && source.getSource() instanceof Snare snare) {
            snare.snare(target);
            return false;
          }
          return true;
        });
  }

  static void touch(final LivingEntity target, final DamageSource source) {
    target.damage(source, TOUCH);
  }
}
