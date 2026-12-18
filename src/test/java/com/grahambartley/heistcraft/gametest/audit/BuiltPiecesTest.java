package com.grahambartley.heistcraft.gametest.audit;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.grahambartley.heistcraft.MinecraftBootstrapExtension;
import java.util.List;
import java.util.Optional;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.structure.PoolStructurePiece;
import net.minecraft.structure.StructureContext;
import net.minecraft.structure.StructureLiquidSettings;
import net.minecraft.structure.StructurePiece;
import net.minecraft.structure.StructurePieceType;
import net.minecraft.structure.pool.EmptyPoolElement;
import net.minecraft.structure.pool.ListPoolElement;
import net.minecraft.structure.pool.StructurePool;
import net.minecraft.structure.pool.StructurePoolElement;
import net.minecraft.util.BlockRotation;
import net.minecraft.util.math.BlockBox;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.util.math.random.Random;
import net.minecraft.world.StructureWorldAccess;
import net.minecraft.world.gen.StructureAccessor;
import net.minecraft.world.gen.chunk.ChunkGenerator;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MinecraftBootstrapExtension.class)
class BuiltPiecesTest {

  private static final BuiltPieces PIECES = new BuiltPieces(Object::toString);
  private static final BlockPos AT = new BlockPos(10, 64, 20);
  private static final StructurePoolElement NESTED =
      new ListPoolElement(List.of(EmptyPoolElement.INSTANCE), StructurePool.Projection.RIGID);

  private static PoolStructurePiece jigsaw(
      final StructurePoolElement element,
      final BlockPos pos,
      final BlockRotation rotation,
      final int height) {
    return new PoolStructurePiece(
        null,
        element,
        pos,
        0,
        rotation,
        new BlockBox(
            pos.getX(),
            pos.getY(),
            pos.getZ(),
            pos.getX() + 4,
            pos.getY() + height,
            pos.getZ() + 4),
        StructureLiquidSettings.APPLY_WATERLOGGING);
  }

  private static StructurePiece other(final BlockBox box) {
    return other(StructurePieceType.MINESHAFT_ROOM, box);
  }

  private static StructurePiece other(final StructurePieceType type, final BlockBox box) {
    return new StructurePiece(type, 0, box) {
      @Override
      protected void writeNbt(final StructureContext context, final NbtCompound nbt) {}

      @Override
      public void generate(
          final StructureWorldAccess world,
          final StructureAccessor structures,
          final ChunkGenerator generator,
          final Random random,
          final BlockBox chunkBox,
          final ChunkPos chunk,
          final BlockPos pivot) {}
    };
  }

  @Test
  @DisplayName("the same pieces match, even when a jigsaw piece's box has grown")
  void sameJigsawPiecesMatchWhateverTheirBox() {
    assertEquals(
        Optional.empty(),
        PIECES.difference(
            List.of(jigsaw(NESTED, AT, BlockRotation.NONE, 18)),
            List.of(jigsaw(NESTED, AT, BlockRotation.NONE, 1))));
  }

  @Test
  @DisplayName("a jigsaw piece built somewhere else is a difference")
  void aMovedPieceDiffers() {
    assertTrue(
        PIECES
            .difference(
                List.of(jigsaw(NESTED, AT, BlockRotation.NONE, 1)),
                List.of(jigsaw(NESTED, AT.up(), BlockRotation.NONE, 1)))
            .isPresent());
  }

  @Test
  @DisplayName("a jigsaw piece built turned another way is a difference")
  void aRotatedPieceDiffers() {
    assertTrue(
        PIECES
            .difference(
                List.of(jigsaw(NESTED, AT, BlockRotation.NONE, 1)),
                List.of(jigsaw(NESTED, AT, BlockRotation.CLOCKWISE_90, 1)))
            .isPresent());
  }

  @Test
  @DisplayName("a jigsaw piece built from another element is a difference")
  void aDifferentElementDiffers() {
    assertTrue(
        PIECES
            .difference(
                List.of(jigsaw(NESTED, AT, BlockRotation.NONE, 1)),
                List.of(jigsaw(EmptyPoolElement.INSTANCE, AT, BlockRotation.NONE, 1)))
            .isPresent());
  }

  @Test
  @DisplayName("a missing piece is a difference that names both counts")
  void aMissingPieceDiffers() {
    assertEquals(
        Optional.of("planned 2 pieces, built 1"),
        PIECES.difference(
            List.of(
                jigsaw(NESTED, AT, BlockRotation.NONE, 1),
                jigsaw(NESTED, AT.east(8), BlockRotation.NONE, 1)),
            List.of(jigsaw(NESTED, AT, BlockRotation.NONE, 1))));
  }

  @Test
  @DisplayName("a piece that is not a jigsaw piece is compared by its box")
  void otherPiecesCompareByBox() {
    final BlockBox box = new BlockBox(0, 0, 0, 4, 4, 4);

    assertEquals(Optional.empty(), PIECES.difference(List.of(other(box)), List.of(other(box))));
    assertTrue(
        PIECES.difference(List.of(other(box)), List.of(other(box.offset(0, 1, 0)))).isPresent());
  }

  @Test
  @DisplayName("two pieces with the same box but different types differ")
  void otherPiecesOfDifferentTypesDiffer() {
    final BlockBox box = new BlockBox(0, 0, 0, 4, 4, 4);

    assertTrue(
        PIECES
            .difference(
                List.of(other(box)), List.of(other(StructurePieceType.MINESHAFT_CORRIDOR, box)))
            .isPresent());
  }

  @Test
  @DisplayName("a jigsaw piece never matches a piece that is not one")
  void aJigsawPieceNeverMatchesAnotherKind() {
    final StructurePiece jigsaw = jigsaw(NESTED, AT, BlockRotation.NONE, 1);

    assertTrue(
        PIECES.difference(List.of(jigsaw), List.of(other(jigsaw.getBoundingBox()))).isPresent());
  }
}
