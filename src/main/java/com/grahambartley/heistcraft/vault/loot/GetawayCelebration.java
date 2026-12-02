package com.grahambartley.heistcraft.vault.loot;

import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;

public final class GetawayCelebration {

  public static final String MESSAGE_KEY = "heistcraft.vault.getaway";

  private static final int TOTEM_PARTICLES = 40;
  private static final int FIREWORK_PARTICLES = 24;
  private static final double SPREAD = 0.6;
  private static final double TOTEM_SPEED = 0.5;
  private static final double FIREWORK_SPEED = 0.15;

  private GetawayCelebration() {}

  public static void celebrate(final ServerWorld world, final ServerPlayerEntity player) {
    final double x = player.getX();
    final double y = player.getBodyY(0.5);
    final double z = player.getZ();
    world.spawnParticles(
        ParticleTypes.TOTEM_OF_UNDYING,
        x,
        y,
        z,
        TOTEM_PARTICLES,
        SPREAD,
        SPREAD,
        SPREAD,
        TOTEM_SPEED);
    world.spawnParticles(
        ParticleTypes.FIREWORK,
        x,
        y + 1.0,
        z,
        FIREWORK_PARTICLES,
        SPREAD,
        SPREAD,
        SPREAD,
        FIREWORK_SPEED);
    world.playSound(
        null, x, y, z, SoundEvents.UI_TOAST_CHALLENGE_COMPLETE, SoundCategory.PLAYERS, 1.0f, 1.0f);
    world.playSound(
        null,
        x,
        y,
        z,
        SoundEvents.ENTITY_FIREWORK_ROCKET_TWINKLE,
        SoundCategory.PLAYERS,
        1.0f,
        1.0f);
    player.sendMessage(Text.translatable(MESSAGE_KEY), true);
  }
}
