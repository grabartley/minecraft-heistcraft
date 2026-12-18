package com.grahambartley.heistcraft.gametest.audit;

import java.util.List;
import java.util.Optional;
import java.util.function.Function;
import net.minecraft.registry.Registries;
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
      implements Identity {
    @Override
    public String toString() {
      return name(type) + " " + element + " at " + pos + " turned " + rotation;
    }
  }

  private record Other(StructurePieceType type, BlockBox box) implements Identity {
    @Override
    public String toString() {
      return name(type) + " in " + box;
    }
  }

  private static String name(final StructurePieceType type) {
    return String.valueOf(Registries.STRUCTURE_PIECE.getId(type));
  }

  private final Function<StructurePoolElement, Object> elementKey;

  public BuiltPieces(final Function<StructurePoolElement, Object> elementKey) {
    this.elementKey = elementKey;
  }

  public Optional<String> difference(
      final List<StructurePiece> planned, final List<StructurePiece> built) {
    if (planned.size() != built.size()) {
      return Optional.of("planned " + planned.size() + " pieces, built " + built.size());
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
