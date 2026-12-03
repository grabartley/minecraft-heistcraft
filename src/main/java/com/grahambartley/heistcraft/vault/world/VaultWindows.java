package com.grahambartley.heistcraft.vault.world;

import com.grahambartley.heistcraft.mixin.SinglePoolElementAccessor;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.block.PaneBlock;
import net.minecraft.registry.Registries;
import net.minecraft.structure.PoolStructurePiece;
import net.minecraft.structure.StructurePiece;
import net.minecraft.structure.StructurePlacementData;
import net.minecraft.structure.StructureTemplate;
import net.minecraft.structure.StructureTemplateManager;
import net.minecraft.structure.pool.SinglePoolElement;
import net.minecraft.util.math.BlockBox;
import net.minecraft.util.math.BlockPos;

public final class VaultWindows {

  private static List<Block> panes;

  private VaultWindows() {}

  private static List<Block> panes() {
    if (panes == null) {
      panes = Registries.BLOCK.stream().filter(VaultWindows::isWindow).toList();
    }
    return panes;
  }

  static boolean isWindow(final Block block) {
    return block instanceof PaneBlock && block != Blocks.IRON_BARS;
  }

  public static List<BlockPos> near(
      final List<StructurePiece> pieces,
      final StructureTemplateManager templates,
      final BlockBox area) {
    final List<BlockPos> windows = new ArrayList<>();
    for (final StructurePiece piece : pieces) {
      if (piece instanceof PoolStructurePiece pool
          && pool.getPoolElement() instanceof SinglePoolElement single
          && pool.getBoundingBox().intersects(area)) {
        final StructureTemplate template =
            ((SinglePoolElementAccessor) single)
                .heistCraft$location()
                .map(templates::getTemplateOrBlank, found -> found);
        final StructurePlacementData turned =
            new StructurePlacementData().setRotation(pool.getRotation());
        for (final Block pane : panes()) {
          template
              .getInfosForBlock(pool.getPos(), turned, pane)
              .forEach(info -> windows.add(info.pos()));
        }
      }
    }
    return windows;
  }
}
