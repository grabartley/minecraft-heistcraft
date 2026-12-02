package com.grahambartley.heistcraft.client.lock;

import com.grahambartley.heistcraft.attachment.AttachmentHolders;
import com.grahambartley.heistcraft.config.HeistCraftConfig;
import com.grahambartley.heistcraft.lock.DoorLock;
import com.grahambartley.heistcraft.lock.KeyAccess;
import com.grahambartley.heistcraft.lock.LockFitting;
import com.grahambartley.heistcraft.lock.LockOutcome;
import com.grahambartley.heistcraft.lock.LockUseDecision;
import com.grahambartley.heistcraft.lock.TrapdoorLocks;
import java.util.Optional;
import java.util.UUID;
import java.util.function.BiPredicate;
import java.util.function.Supplier;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.minecraft.block.BlockState;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.world.World;

public final class ClientLockUse implements UseBlockCallback {

  private final ClientDoorLocks locks;
  private final Supplier<HeistCraftConfig> config;
  private final BiPredicate<ItemStack, UUID> keyFits;

  public ClientLockUse(final ClientDoorLocks locks, final Supplier<HeistCraftConfig> config) {
    this(locks, config, KeyAccess::grantsAccess);
  }

  public ClientLockUse(
      final ClientDoorLocks locks,
      final Supplier<HeistCraftConfig> config,
      final BiPredicate<ItemStack, UUID> keyFits) {
    this.locks = locks;
    this.config = config;
    this.keyFits = keyFits;
  }

  @Override
  public ActionResult interact(
      final PlayerEntity player, final World world, final Hand hand, final BlockHitResult hit) {
    if (!world.isClient() || hand != Hand.MAIN_HAND) {
      return ActionResult.PASS;
    }
    final BlockState state = world.getBlockState(hit.getBlockPos());
    if (!AttachmentHolders.holds(state.getBlock())) {
      return ActionResult.PASS;
    }
    final Optional<DoorLock> fitted = locks.guarding(hit.getBlockPos());
    final ItemStack held = player.getStackInHand(hand);
    final LockOutcome expected =
        LockUseDecision.decide(
            held,
            fitted,
            LockFitting.of(state, config.get()),
            KeyAccess.isKey(held),
            fitted.filter(lock -> keyFits.test(held, lock.id())).isPresent(),
            TrapdoorLocks.rulesFor(config.get(), state));
    return expected == LockOutcome.PASS ? ActionResult.PASS : ActionResult.SUCCESS;
  }
}
