package com.grahambartley.heistcraft.vault.world;

import com.grahambartley.heistcraft.mixin.SinglePoolElementAccessor;
import com.grahambartley.heistcraft.mixin.StructureTemplateAccessor;
import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import it.unimi.dsi.fastutil.longs.LongSet;
import java.util.Collections;
import java.util.Map;
import java.util.WeakHashMap;
import java.util.function.Predicate;
import net.minecraft.structure.PoolStructurePiece;
import net.minecraft.structure.StructurePiece;
import net.minecraft.structure.StructureTemplate;
import net.minecraft.structure.StructureTemplateManager;
import net.minecraft.structure.pool.SinglePoolElement;
import net.minecraft.util.BlockMirror;
import net.minecraft.util.BlockRotation;
import net.minecraft.util.math.BlockBox;
import net.minecraft.util.math.BlockPos;

public final class VaultPieceCells {

  private static final Map<StructureTemplate, LongSet> TEMPLATE_CELLS =
      Collections.synchronizedMap(new WeakHashMap<>());

  private VaultPieceCells() {}

  public static Predicate<BlockPos> of(
      final StructurePiece piece,
      final StructureTemplateManager templates,
      final VaultColumns terrain) {
    if (piece instanceof VaultSteps steps) {
      return steps::holds;
    }
    if (piece instanceof VaultBasin basin) {
      return basin.cells(terrain);
    }
    if (piece instanceof PoolStructurePiece pool
        && pool.getPoolElement() instanceof SinglePoolElement single) {
      return placedBy(
          templateOf(single, templates), pool.getPos(), pool.getRotation(), pool.getBoundingBox());
    }
    return pos -> false;
  }

  static StructureTemplate templateOf(
      final SinglePoolElement single, final StructureTemplateManager templates) {
    return ((SinglePoolElementAccessor) single)
        .heistCraft$location()
        .map(templates::getTemplateOrBlank, found -> found);
  }

  static Predicate<BlockPos> placedBy(
      final StructureTemplate template,
      final BlockPos origin,
      final BlockRotation rotation,
      final BlockBox box) {
    final LongSet cells = TEMPLATE_CELLS.computeIfAbsent(template, VaultPieceCells::cellsOf);
    final BlockRotation back = undo(rotation);
    return pos ->
        box.contains(pos)
            && cells.contains(
                StructureTemplate.transformAround(
                        pos.subtract(origin), BlockMirror.NONE, back, BlockPos.ORIGIN)
                    .asLong());
  }

  static BlockRotation undo(final BlockRotation rotation) {
    for (final BlockRotation back : BlockRotation.values()) {
      if (rotation.rotate(back) == BlockRotation.NONE) {
        return back;
      }
    }
    throw new IllegalStateException("No rotation undoes " + rotation);
  }

  private static LongSet cellsOf(final StructureTemplate template) {
    final LongSet cells = new LongOpenHashSet();
    for (final StructureTemplate.PalettedBlockInfoList palette :
        ((StructureTemplateAccessor) template).heistCraft$blockInfoLists()) {
      palette.getAll().forEach(info -> cells.add(info.pos().asLong()));
    }
    return cells;
  }
}
