package com.grahambartley.heistcraft.camouflage;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.grahambartley.heistcraft.MinecraftBootstrapExtension;
import com.grahambartley.heistcraft.network.CamouflageSyncPayload;
import com.grahambartley.heistcraft.structure.DoorStructure;
import java.util.Collections;
import java.util.List;
import net.minecraft.block.AbstractBlock;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MinecraftBootstrapExtension.class)
class CamouflageBroadcasterTest {

  private static BlockState someBlock() {
    return new Block(AbstractBlock.Settings.create()).getDefaultState();
  }

  private static CamouflageEntry entryOfCells(final int x, final int cells) {
    final BlockPos pos = new BlockPos(x, 0, 0);
    return new CamouflageEntry(
        pos, Collections.nCopies(cells, new CamouflageCell(pos, pos, someBlock())));
  }

  @Test
  @DisplayName("an empty world still tells a joining client to forget what it knew")
  void anEmptySnapshotStillReplaces() {
    final List<CamouflageSyncPayload> payloads = CamouflageBroadcaster.batches(List.of(), 10);

    assertEquals(1, payloads.size());
    assertTrue(payloads.get(0).replacesEverything());
    assertTrue(payloads.get(0).entries().isEmpty());
  }

  @Test
  @DisplayName("a big world splits, and only the first packet wipes the client")
  void onlyTheFirstBatchReplaces() {
    final List<CamouflageSyncPayload> payloads =
        CamouflageBroadcaster.batches(
            List.of(entryOfCells(1, 6), entryOfCells(2, 6), entryOfCells(3, 6)), 10);

    assertEquals(3, payloads.size());
    assertTrue(payloads.get(0).replacesEverything());
    assertFalse(payloads.get(1).replacesEverything());
    assertFalse(payloads.get(2).replacesEverything());
  }

  @Test
  @DisplayName("every cell knows where it stands shut and open, and the hinge column stays put")
  void cellsKnowBothPositions() {
    final DoorStructure door = new DoorStructure(BlockPos.ORIGIN, Direction.NORTH, 2, 2, 2);
    final BlockState stone = someBlock();
    final BlockState bricks = someBlock();

    final CamouflageEntry entry =
        CamouflageBroadcaster.entryOf(
            door, new LookGrid<>(2, 2, List.of(stone, stone, bricks, bricks)));

    final CamouflageCell hinge = entry.cells().get(0);
    final CamouflageCell free = entry.cells().get(2);
    assertEquals(hinge.closed(), hinge.open());
    assertEquals(new BlockPos(1, 0, 0), free.closed());
    assertEquals(new BlockPos(0, 0, -1), free.open());
    assertEquals(bricks, free.look());
  }
}
