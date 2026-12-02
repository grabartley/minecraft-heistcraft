package com.grahambartley.heistcraft.client.camouflage;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.grahambartley.heistcraft.MinecraftBootstrapExtension;
import com.grahambartley.heistcraft.camouflage.CamouflageCell;
import com.grahambartley.heistcraft.camouflage.CamouflageEntry;
import java.util.List;
import java.util.Set;
import net.minecraft.block.AbstractBlock;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.util.math.BlockPos;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MinecraftBootstrapExtension.class)
class ClientCamouflageTest {

  private static final BlockPos ORIGIN = new BlockPos(1, 2, 3);
  private static final BlockPos SHUT = ORIGIN.east();
  private static final BlockPos OPEN = ORIGIN.north();

  private final BlockState bricks = new Block(AbstractBlock.Settings.create()).getDefaultState();
  private final BlockState oak = new Block(AbstractBlock.Settings.create()).getDefaultState();
  private final ClientCamouflage looks = new ClientCamouflage();

  private CamouflageEntry door(final BlockState look) {
    return new CamouflageEntry(
        ORIGIN,
        List.of(new CamouflageCell(ORIGIN, ORIGIN, look), new CamouflageCell(SHUT, OPEN, look)));
  }

  @Test
  @DisplayName("a cell is found where it stands shut and where it stands open")
  void aCellIsFoundInBothPoses() {
    looks.receive(true, List.of(door(bricks)));

    assertSame(bricks, looks.at(SHUT).orElseThrow().look());
    assertSame(bricks, looks.at(OPEN).orElseThrow().look());
    assertEquals(SHUT, looks.at(OPEN).orElseThrow().closed());
  }

  @Test
  @DisplayName("receiving a door asks for every cell of it to be redrawn, shut and open")
  void receivingRebuildsEveryCell() {
    assertEquals(Set.of(ORIGIN, SHUT, OPEN), looks.receive(false, List.of(door(bricks))));
  }

  @Test
  @DisplayName("a change replaces the door's look")
  void aChangeReplaces() {
    looks.receive(false, List.of(door(bricks)));

    looks.receive(false, List.of(door(oak)));

    assertSame(oak, looks.at(SHUT).orElseThrow().look());
  }

  @Test
  @DisplayName("a removal forgets the door and still redraws its cells")
  void aRemovalRebuilds() {
    looks.receive(false, List.of(door(bricks)));

    final Set<BlockPos> rebuilt = looks.receive(false, List.of(CamouflageEntry.removed(ORIGIN)));

    assertTrue(looks.at(SHUT).isEmpty());
    assertEquals(Set.of(ORIGIN, SHUT, OPEN), rebuilt);
  }

  @Test
  @DisplayName("a snapshot drops doors it does not name and redraws them")
  void aSnapshotDropsTheRest() {
    looks.receive(false, List.of(door(bricks)));

    final Set<BlockPos> rebuilt = looks.receive(true, List.of());

    assertTrue(looks.at(SHUT).isEmpty());
    assertEquals(Set.of(ORIGIN, SHUT, OPEN), rebuilt);
  }

  @Test
  @DisplayName("clearing on disconnect forgets everything")
  void clearingForgets() {
    looks.receive(false, List.of(door(bricks)));

    looks.clear();

    assertTrue(looks.at(ORIGIN).isEmpty());
  }
}
