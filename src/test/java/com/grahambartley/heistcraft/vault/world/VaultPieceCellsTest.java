package com.grahambartley.heistcraft.vault.world;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.grahambartley.heistcraft.MinecraftBootstrapExtension;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.function.Predicate;
import net.minecraft.SharedConstants;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtHelper;
import net.minecraft.nbt.NbtInt;
import net.minecraft.nbt.NbtList;
import net.minecraft.registry.Registries;
import net.minecraft.structure.StructurePlacementData;
import net.minecraft.structure.StructureTemplate;
import net.minecraft.util.BlockMirror;
import net.minecraft.util.BlockRotation;
import net.minecraft.util.math.BlockBox;
import net.minecraft.util.math.BlockPos;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

@ExtendWith(MinecraftBootstrapExtension.class)
class VaultPieceCellsTest {

  private static final BlockPos ORIGIN = new BlockPos(100, 40, -60);
  private static final List<BlockPos> PLACED =
      List.of(new BlockPos(0, 0, 0), new BlockPos(4, 0, 1), new BlockPos(2, 2, 2));

  @ParameterizedTest
  @EnumSource(BlockRotation.class)
  @DisplayName("undoing a rotation turns it back to none")
  void undo(final BlockRotation rotation) {
    assertEquals(BlockRotation.NONE, rotation.rotate(VaultPieceCells.undo(rotation)));
  }

  @ParameterizedTest
  @EnumSource(BlockRotation.class)
  @DisplayName("a turned piece holds the cells its template placed and no others")
  void placedBy(final BlockRotation rotation) {
    final StructureTemplate template = template();
    final BlockBox box =
        template.calculateBoundingBox(new StructurePlacementData().setRotation(rotation), ORIGIN);
    final Predicate<BlockPos> cells = VaultPieceCells.placedBy(template, ORIGIN, rotation, box);
    final Set<BlockPos> placed = new HashSet<>();
    for (final BlockPos local : PLACED) {
      final BlockPos world =
          StructureTemplate.transformAround(local, BlockMirror.NONE, rotation, BlockPos.ORIGIN)
              .add(ORIGIN);
      placed.add(world);
      assertTrue(cells.test(world), rotation + " should hold " + local + " at " + world);
    }
    BlockPos.stream(box)
        .map(BlockPos::toImmutable)
        .filter(pos -> !placed.contains(pos))
        .forEach(pos -> assertFalse(cells.test(pos), rotation + " should not hold " + pos));
  }

  @Test
  @DisplayName("a cell outside the piece's box is never held")
  void outsideTheBox() {
    final StructureTemplate template = template();
    final BlockBox box = new BlockBox(ORIGIN);
    assertFalse(
        VaultPieceCells.placedBy(template, ORIGIN, BlockRotation.NONE, box)
            .test(ORIGIN.add(4, 0, 1)));
  }

  private static StructureTemplate template() {
    final NbtCompound nbt = new NbtCompound();
    final NbtList size = new NbtList();
    size.add(NbtInt.of(5));
    size.add(NbtInt.of(3));
    size.add(NbtInt.of(3));
    nbt.put("size", size);
    final NbtList palette = new NbtList();
    palette.add(NbtHelper.fromBlockState(net.minecraft.block.Blocks.STONE.getDefaultState()));
    palette.add(NbtHelper.fromBlockState(net.minecraft.block.Blocks.AIR.getDefaultState()));
    nbt.put("palette", palette);
    final NbtList blocks = new NbtList();
    for (int i = 0; i < PLACED.size(); i++) {
      final NbtCompound block = new NbtCompound();
      final NbtList pos = new NbtList();
      pos.add(NbtInt.of(PLACED.get(i).getX()));
      pos.add(NbtInt.of(PLACED.get(i).getY()));
      pos.add(NbtInt.of(PLACED.get(i).getZ()));
      block.put("pos", pos);
      block.putInt("state", i % 2);
      blocks.add(block);
    }
    nbt.put("blocks", blocks);
    nbt.put("entities", new NbtList());
    nbt.putInt("DataVersion", SharedConstants.getGameVersion().getSaveVersion().getId());
    final StructureTemplate template = new StructureTemplate();
    template.readNbt(Registries.BLOCK.getReadOnlyWrapper(), nbt);
    return template;
  }
}
