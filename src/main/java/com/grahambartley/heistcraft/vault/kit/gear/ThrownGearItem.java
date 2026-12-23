package com.grahambartley.heistcraft.vault.kit.gear;

import com.grahambartley.heistcraft.item.Throws;
import java.util.function.BiFunction;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.projectile.thrown.ThrownItemEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.Hand;
import net.minecraft.util.TypedActionResult;
import net.minecraft.world.World;

public class ThrownGearItem extends Item {

  private static final float THROW_SPEED = 1.5f;
  private static final float THROW_SPREAD = 1.0f;
  private static final float THROW_PITCH = 0.4f;
  private static final float PITCH_SPREAD = 0.4f;
  private static final float LOWEST_PITCH = 0.8f;

  private final BiFunction<World, LivingEntity, ThrownItemEntity> thrown;

  public ThrownGearItem(
      final Settings settings, final BiFunction<World, LivingEntity, ThrownItemEntity> thrown) {
    super(settings);
    this.thrown = thrown;
  }

  @Override
  public TypedActionResult<ItemStack> use(
      final World world, final PlayerEntity user, final Hand hand) {
    final ItemStack stack = user.getStackInHand(hand);
    Throws.launch(
        world,
        user,
        stack,
        THROW_SPEED,
        THROW_SPREAD,
        Throws.toss(THROW_PITCH / (world.getRandom().nextFloat() * PITCH_SPREAD + LOWEST_PITCH)),
        one -> {
          final ThrownItemEntity entity = thrown.apply(world, user);
          entity.setItem(one);
          return entity;
        });
    return TypedActionResult.success(stack, world.isClient());
  }
}
