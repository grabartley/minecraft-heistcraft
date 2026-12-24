package com.grahambartley.heistcraft.vault.kit.glass;

import com.grahambartley.heistcraft.block.StructureBlock;
import com.grahambartley.heistcraft.vault.seal.ShellBlock;
import net.fabricmc.fabric.api.tag.convention.v2.ConventionalBlockTags;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.DoorBlock;
import net.minecraft.block.TrapdoorBlock;

public final class GlassCutRules {

  public static final int GLASS_TICKS = 40;
  public static final int USES = 32;
  static final int NOT_CUTTABLE = 0;

  private GlassCutRules() {}

  public static int ticksFor(final BlockState state) {
    return ticksFor(
        state,
        state.isIn(ConventionalBlockTags.GLASS_BLOCKS)
            || state.isIn(ConventionalBlockTags.GLASS_PANES));
  }

  static int ticksFor(final BlockState state, final boolean taggedGlass) {
    final Block block = state.getBlock();
    if (neverCut(block)) {
      return NOT_CUTTABLE;
    }
    if (block instanceof CuttableGlass glass) {
      return glass.ticksToCutGlass(state);
    }
    return taggedGlass && block.getHardness() >= 0.0f ? GLASS_TICKS : NOT_CUTTABLE;
  }

  public static boolean cuts(final BlockState state) {
    return ticksFor(state) > NOT_CUTTABLE;
  }

  private static boolean neverCut(final Block block) {
    return block instanceof ShellBlock
        || block instanceof DoorBlock
        || block instanceof TrapdoorBlock
        || block instanceof StructureBlock;
  }
}
