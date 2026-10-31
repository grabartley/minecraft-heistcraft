package com.grahambartley.moredoors.camouflage;

import com.grahambartley.moredoors.MoreDoors;
import net.minecraft.block.Block;
import net.minecraft.block.BlockRenderType;
import net.minecraft.block.BlockState;
import net.minecraft.block.DoorBlock;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.registry.tag.TagKey;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.BlockView;

public final class CopyableLooks {

  public static final TagKey<Block> TINTED =
      TagKey.of(RegistryKeys.BLOCK, Identifier.of(MoreDoors.MOD_ID, "camouflage_tinted"));

  private CopyableLooks() {}

  public static boolean allows(
      final BlockState state,
      final BlockView world,
      final BlockPos pos,
      final boolean copiesTinted) {
    return judge(
        state.isOpaqueFullCube(world, pos) && state.isSolidBlock(world, pos),
        state.getRenderType() == BlockRenderType.MODEL && state.getFluidState().isEmpty(),
        state.getLuminance() > 0 || state.hasEmissiveLighting(world, pos),
        state.getBlock() instanceof DoorBlock,
        state.isIn(TINTED),
        copiesTinted);
  }

  public static boolean judge(
      final boolean solidOpaqueCube,
      final boolean drawnFromItsModel,
      final boolean glows,
      final boolean door,
      final boolean tinted,
      final boolean copiesTinted) {
    return solidOpaqueCube && drawnFromItsModel && !glows && !door && (!tinted || copiesTinted);
  }
}
