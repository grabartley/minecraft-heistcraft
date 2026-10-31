package com.grahambartley.moredoors.camouflage;

import com.grahambartley.moredoors.block.CamouflageDoorBlock;
import com.grahambartley.moredoors.config.CamouflageConfig;
import com.grahambartley.moredoors.config.MoreDoorsConfig;
import com.grahambartley.moredoors.lock.DoorLock;
import com.grahambartley.moredoors.lock.KeyAccess;
import java.util.Optional;
import java.util.UUID;
import java.util.function.Predicate;
import net.minecraft.block.BlockState;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.BlockItem;
import net.minecraft.item.ItemStack;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.EmptyBlockView;

public final class CamouflagePickDecision {

  private CamouflagePickDecision() {}

  public static boolean picks(
      final boolean camouflageDoor,
      final boolean sneaking,
      final boolean mayEdit,
      final boolean enabled,
      final boolean copyableInHand) {
    return camouflageDoor && sneaking && mayEdit && enabled && copyableInHand;
  }

  public static boolean lockAllows(
      final Optional<DoorLock> fitted, final boolean locksEnabled, final Predicate<UUID> hasKey) {
    return !locksEnabled
        || fitted.filter(DoorLock::locked).filter(lock -> !hasKey.test(lock.id())).isEmpty();
  }

  public static Optional<BlockState> lookFor(
      final BlockState target,
      final PlayerEntity player,
      final ItemStack held,
      final MoreDoorsConfig config,
      final Optional<DoorLock> fitted) {
    final CamouflageConfig camouflage = config.camouflage();
    final Optional<BlockState> look = lookIn(held, camouflage);
    return picks(
                target.getBlock() instanceof CamouflageDoorBlock,
                player.isSneaking(),
                !player.isSpectator() && player.canModifyBlocks(),
                camouflage.pickByHand(),
                look.isPresent())
            && lockAllows(
                fitted, config.locks().locksEnabled(), id -> KeyAccess.hasAccess(player, id))
        ? look
        : Optional.empty();
  }

  private static Optional<BlockState> lookIn(final ItemStack held, final CamouflageConfig config) {
    if (!(held.getItem() instanceof BlockItem item)) {
      return Optional.empty();
    }
    final BlockState look = item.getBlock().getDefaultState();
    return CopyableLooks.allows(
            look, EmptyBlockView.INSTANCE, BlockPos.ORIGIN, config.copiesTinted())
        ? Optional.of(look)
        : Optional.empty();
  }
}
