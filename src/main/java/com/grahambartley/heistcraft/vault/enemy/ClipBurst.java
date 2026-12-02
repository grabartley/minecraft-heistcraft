package com.grahambartley.heistcraft.vault.enemy;

import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.particle.ItemStackParticleEffect;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.sound.SoundEvent;
import net.minecraft.util.math.random.Random;
import net.minecraft.world.World;

final class ClipBurst {

  private static final double SPREAD = 0.2;
  private static final double LIFT = 0.25;

  private ClipBurst() {}

  static void of(
      final CountingOrderEntity enemy, final Item item, final int count, final SoundEvent sound) {
    of(enemy, item, count, sound, 1.0f, 1.0f);
  }

  static void of(
      final CountingOrderEntity enemy,
      final Item item,
      final int count,
      final SoundEvent sound,
      final float volume,
      final float pitch) {
    final World world = enemy.getWorld();
    final Random random = enemy.getRandom();
    final double y = enemy.getBodyY(0.5);
    final ItemStackParticleEffect effect =
        new ItemStackParticleEffect(ParticleTypes.ITEM, new ItemStack(item));
    for (int particle = 0; particle < count; particle++) {
      world.addParticle(
          effect,
          enemy.getX(),
          y,
          enemy.getZ(),
          (random.nextDouble() - 0.5) * SPREAD,
          random.nextDouble() * LIFT,
          (random.nextDouble() - 0.5) * SPREAD);
    }
    sound(enemy, sound, volume, pitch);
  }

  static void sound(
      final CountingOrderEntity enemy,
      final SoundEvent sound,
      final float volume,
      final float pitch) {
    enemy
        .getWorld()
        .playSound(
            enemy.getX(),
            enemy.getBodyY(0.5),
            enemy.getZ(),
            sound,
            enemy.getSoundCategory(),
            volume,
            pitch,
            false);
  }
}
