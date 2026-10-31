package com.grahambartley.moredoors.camouflage;

import com.grahambartley.moredoors.block.CamouflageDoorBlock;
import com.grahambartley.moredoors.config.CamouflageConfig;
import java.util.Optional;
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

  public static Optional<BlockState> lookFor(
      final BlockState target,
      final PlayerEntity player,
      final ItemStack held,
      final CamouflageConfig config) {
    final Optional<BlockState> look = lookIn(held, config);
    return picks(
            target.getBlock() instanceof CamouflageDoorBlock,
            player.isSneaking(),
            !player.isSpectator() && player.canModifyBlocks(),
            config.pickByHand(),
            look.isPresent())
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
