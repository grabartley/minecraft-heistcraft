package com.grahambartley.heistcraft.vault.bag;

import com.grahambartley.heistcraft.sound.SoundCue;
import com.grahambartley.heistcraft.sound.SoundPlayer;
import com.grahambartley.heistcraft.thrown.RecoverablePropEntity;
import com.grahambartley.heistcraft.thrown.Reelable;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.sound.SoundEvent;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

public class LootBagEntity extends RecoverablePropEntity implements Reelable {

  public static final double RANGE = 8.0;
  static final float SPEED = 0.8f;
  static final int LEAVES_THE_HAND_TICKS = 20;
  private static final double ARC = 0.03;

  public LootBagEntity(final EntityType<? extends LootBagEntity> type, final World world) {
    super(type, world);
  }

  public static LootBagEntity thrown(
      final World world, final LivingEntity thrower, final ItemStack one) {
    final LootBagEntity bag = new LootBagEntity(LootBags.entity(), world);
    bag.leave(thrower, one);
    return bag;
  }

  @Override
  public void pullFree() {
    loosen();
  }

  @Override
  protected Item getDefaultItem() {
    return LootBags.item();
  }

  @Override
  protected double range() {
    return RANGE;
  }

  @Override
  protected double flightGravity() {
    return ARC;
  }

  @Override
  protected Vec3d spentVelocity(final Vec3d flying) {
    return Vec3d.ZERO;
  }

  @Override
  protected boolean canHit(final Entity entity) {
    return false;
  }

  @Override
  protected boolean mayBeTaken() {
    return true;
  }

  @Override
  public void tick() {
    super.tick();
    if (!getWorld().isClient && !isRemoved() && isInLava()) {
      dropAndVanish();
    }
  }

  @Override
  public void onPlayerCollision(final PlayerEntity player) {
    if (getWorld().isClient || player == getOwner() && age < LEAVES_THE_HAND_TICKS) {
      return;
    }
    super.onPlayerCollision(player);
    if (isRemoved()) {
      sound(SoundEvents.ITEM_ARMOR_EQUIP_LEATHER.value());
    }
  }

  @Override
  protected void onBlockHit(final BlockHitResult hit) {
    super.onBlockHit(hit);
    if (getWorld().isClient) {
      return;
    }
    if (hit.getSide() == Direction.UP) {
      stickTo(hit.getBlockPos(), hit.getPos(), new Vec3d(0.0, 1.0, 0.0));
      sound(SoundEvents.BLOCK_WOOL_FALL);
    } else {
      spend();
    }
  }

  private void sound(final SoundEvent sound) {
    SoundPlayer.shared().at(getWorld(), getPos(), SoundCue.player(sound, 0.8f, 0.8f));
  }
}
