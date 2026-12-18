package com.grahambartley.heistcraft.explosive;

import com.grahambartley.heistcraft.sound.SoundCue;
import com.grahambartley.heistcraft.sound.SoundPlayer;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.projectile.thrown.ThrownItemEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.stat.Stats;
import net.minecraft.util.Hand;
import net.minecraft.util.TypedActionResult;
import net.minecraft.util.UseAction;
import net.minecraft.world.World;

public abstract class HeldThrowItem extends Item {

  public static final float THROW_SPEED = 0.92f;
  public static final int MAX_HOLD_TICKS = 72_000;
  private static final float THROW_VOLUME = 0.5f;
  private static final float THROW_PITCH = 0.5f;

  protected HeldThrowItem(final Settings settings) {
    super(settings);
  }

  @Override
  public UseAction getUseAction(final ItemStack stack) {
    return UseAction.SPEAR;
  }

  @Override
  public int getMaxUseTime(final ItemStack stack, final LivingEntity user) {
    return MAX_HOLD_TICKS;
  }

  @Override
  public TypedActionResult<ItemStack> use(
      final World world, final PlayerEntity user, final Hand hand) {
    final ItemStack stack = user.getStackInHand(hand);
    user.setCurrentHand(hand);
    if (world instanceof ServerWorld server) {
      onReadied(server, user);
    }
    return TypedActionResult.consume(stack);
  }

  @Override
  public void onStoppedUsing(
      final ItemStack stack, final World world, final LivingEntity user, final int left) {
    final int held = getMaxUseTime(stack, user) - left;
    if (world instanceof ServerWorld server) {
      final ThrownItemEntity thrown = thrown(server, user, stack.copyWithCount(1), held);
      thrown.setVelocity(user, user.getPitch(), user.getYaw(), 0.0f, THROW_SPEED, 0.0f);
      server.spawnEntity(thrown);
      SoundPlayer.shared()
          .at(
              server,
              user.getPos(),
              new SoundCue(
                  SoundEvents.ENTITY_SNOWBALL_THROW,
                  SoundCategory.PLAYERS,
                  THROW_VOLUME,
                  THROW_PITCH,
                  SoundCue.DEFAULT_RADIUS));
    }
    if (user instanceof PlayerEntity player) {
      player.incrementStat(Stats.USED.getOrCreateStat(this));
    }
    stack.decrementUnlessCreative(1, user);
  }

  protected void onReadied(final ServerWorld world, final PlayerEntity user) {}

  protected abstract ThrownItemEntity thrown(
      ServerWorld world, LivingEntity user, ItemStack one, int heldTicks);
}
