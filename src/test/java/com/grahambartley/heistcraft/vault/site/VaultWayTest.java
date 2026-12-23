package com.grahambartley.heistcraft.vault.site;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.grahambartley.heistcraft.vault.VaultTypes;
import java.util.List;
import net.minecraft.nbt.NbtOps;
import net.minecraft.util.math.BlockBox;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.ChunkPos;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

class VaultWayTest {

  private static final BlockPos DOOR = new BlockPos(0, 1, 0);
  private static final BlockPos OTHER = new BlockPos(7, 1, 7);
  private static final VaultSite SITE =
      VaultSite.fresh(
          new ChunkPos(1, 2), VaultTypes.BANK, new BlockBox(0, 0, 0, 20, 10, 20), List.of(), DOOR);

  @Test
  @DisplayName("every site has its main door, and nothing else until a marker says so")
  void mainOnly() {
    assertEquals(List.of(VaultWay.MAIN), VaultWay.into(SITE));
    assertEquals(List.of(DOOR), VaultWay.MAIN.marks(SITE));
  }

  @ParameterizedTest
  @EnumSource(value = VaultWay.class, names = "MAIN", mode = EnumSource.Mode.EXCLUDE)
  @DisplayName("a marked side way is offered after the main door")
  void sideWay(final VaultWay way) {
    final VaultSite marked = SITE.withFixture(way.marker(), OTHER);

    assertEquals(List.of(VaultWay.MAIN, way), VaultWay.into(marked));
    assertEquals(List.of(OTHER), way.marks(marked));
  }

  @Test
  @DisplayName("a second gate is still the main door")
  void secondGate() {
    final VaultSite marked = SITE.withFixture(VaultWay.MAIN.marker(), OTHER);

    assertEquals(List.of(VaultWay.MAIN), VaultWay.into(marked));
    assertEquals(List.of(DOOR, OTHER), VaultWay.MAIN.marks(marked));
  }

  @ParameterizedTest
  @EnumSource(VaultWay.class)
  @DisplayName("a way survives a save by its name")
  void codec(final VaultWay way) {
    assertEquals(
        way,
        VaultWay.CODEC
            .parse(NbtOps.INSTANCE, VaultWay.CODEC.encodeStart(NbtOps.INSTANCE, way).getOrThrow())
            .getOrThrow());
  }
}
