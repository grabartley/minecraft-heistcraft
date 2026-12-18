package com.grahambartley.heistcraft.gametest.audit;

import java.util.List;
import java.util.Optional;
import java.util.function.Function;
import net.minecraft.structure.PoolStructurePiece;
import net.minecraft.structure.StructurePiece;
import net.minecraft.structure.StructurePieceType;
import net.minecraft.structure.pool.StructurePoolElement;
import net.minecraft.util.BlockRotation;
import net.minecraft.util.math.BlockBox;
import net.minecraft.util.math.BlockPos;

public final class BuiltPieces {

  private sealed interface Identity permits Jigsaw, Other {}

  private record Jigsaw(
      StructurePieceType type, Object element, BlockPos pos, BlockRotation rotation)
      implements Identity {}

  private record Other(StructurePieceType type, BlockBox box) implements Identity {}

  private final Function<StructurePoolElement, Object> elementKey;

  public BuiltPieces(final Function<StructurePoolElement, Object> elementKey) {
    this.elementKey = elementKey;
  }

  public Optional<String> difference(
      final List<StructurePiece> planned, final List<StructurePiece> built) {
    if (planned.size() != built.size()) {
      return Optional.of(
          "planned " + planned.size() + " pieces but " + built.size() + " were built");
    }
    for (int index = 0; index < planned.size(); index++) {
      final Identity wanted = identity(planned.get(index));
      final Identity found = identity(built.get(index));
      if (!wanted.equals(found)) {
        return Optional.of(
            "piece " + index + " was planned as " + wanted + " but built as " + found);
      }
    }
    return Optional.empty();
  }

  private Identity identity(final StructurePiece piece) {
    if (piece instanceof PoolStructurePiece pool) {
      return new Jigsaw(
          piece.getType(),
          elementKey.apply(pool.getPoolElement()),
          pool.getPos(),
          pool.getRotation());
    }
    return new Other(piece.getType(), piece.getBoundingBox());
  }
}
