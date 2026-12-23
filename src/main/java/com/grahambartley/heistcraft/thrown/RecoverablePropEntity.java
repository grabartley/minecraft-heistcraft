package com.grahambartley.heistcraft.thrown;

import com.grahambartley.heistcraft.mixin.ItemEntityAccessor;
import com.grahambartley.heistcraft.mixin.ProjectileOwnerAccessor;
import java.util.Optional;
import java.util.UUID;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.network.packet.s2c.play.ItemPickupAnimationS2CPacket;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.world.World;

public abstract class RecoverablePropEntity extends RangedPropEntity {

  public static final int LEFT_LYING_TICKS = 6000;
  private static final String KEY_CONJURED = "conjured";
  private static final String KEY_LYING = "lying";

  private boolean conjured;
  private int lying;

  protected RecoverablePropEntity(
      final EntityType<? extends RecoverablePropEntity> type, final World world) {
    super(type, world);
  }

  @Override
  protected void leave(final LivingEntity thrower, final ItemStack one) {
    super.leave(thrower, one);
    conjured = thrower.isInCreativeMode();
  }

  protected final int lying() {
    return lying;
  }

  protected boolean mayBeTaken() {
    return stuck();
  }

  @Override
  protected void rest(final ServerWorld world) {
    if (++lying >= LEFT_LYING_TICKS) {
      discard();
    } else if (blockGone(world)) {
      dropAndVanish();
    }
  }

  protected void dropAndVanish() {
    takeBack()
        .map(this::dropStack)
        .ifPresent(
            drop -> ((ItemEntityAccessor) drop).heistCraft$setThrowerUuid(thrower().orElse(null)));
  }

  public final Optional<UUID> thrower() {
    return Optional.ofNullable(((ProjectileOwnerAccessor) this).heistCraft$ownerUuid());
  }

  public final Optional<ItemStack> takeBack() {
    discard();
    return conjured ? Optional.empty() : Optional.of(getStack().copy());
  }

  @Override
  public void onPlayerCollision(final PlayerEntity player) {
    if (!(getWorld() instanceof ServerWorld world)
        || !mayBeTaken()
        || !player.isAlive()
        || player.isSpectator()) {
      return;
    }
    if (conjured
        ? player.isInCreativeMode()
        : player.getInventory().insertStack(getStack().copy())) {
      world
          .getChunkManager()
          .sendToOtherNearbyPlayers(
              this, new ItemPickupAnimationS2CPacket(getId(), player.getId(), 1));
      discard();
    }
  }

  @Override
  public void writeCustomDataToNbt(final NbtCompound nbt) {
    super.writeCustomDataToNbt(nbt);
    nbt.putBoolean(KEY_CONJURED, conjured);
    nbt.putInt(KEY_LYING, lying);
  }

  @Override
  public void readCustomDataFromNbt(final NbtCompound nbt) {
    super.readCustomDataFromNbt(nbt);
    conjured = nbt.getBoolean(KEY_CONJURED);
    lying = nbt.getInt(KEY_LYING);
  }
}
