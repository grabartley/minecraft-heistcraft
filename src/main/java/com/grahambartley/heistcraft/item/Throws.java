package com.grahambartley.heistcraft.item;

import com.grahambartley.heistcraft.sound.SoundCue;
import com.grahambartley.heistcraft.sound.SoundPlayer;
import java.util.function.Function;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.projectile.thrown.ThrownItemEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.sound.SoundEvents;
import net.minecraft.stat.Stats;
import net.minecraft.world.World;

public final class Throws {

  private static final float THROW_VOLUME = 0.5f;

  private Throws() {}

  public static SoundCue toss(final float pitch) {
    return SoundCue.player(SoundEvents.ENTITY_SNOWBALL_THROW, THROW_VOLUME, pitch);
  }

  public static void launch(
      final World world,
      final LivingEntity user,
      final ItemStack stack,
      final float speed,
      final float spread,
      final SoundCue sound,
      final Function<ItemStack, ThrownItemEntity> thrown) {
    if (user instanceof PlayerEntity player) {
      SoundPlayer.shared().atEntity(player, sound);
      player.incrementStat(Stats.USED.getOrCreateStat(stack.getItem()));
    } else {
      SoundPlayer.shared().at(world, user.getPos(), sound);
    }
    if (!world.isClient) {
      final ThrownItemEntity entity = thrown.apply(stack.copyWithCount(1));
      entity.setVelocity(user, user.getPitch(), user.getYaw(), 0.0f, speed, spread);
      world.spawnEntity(entity);
    }
    stack.decrementUnlessCreative(1, user);
  }
}
