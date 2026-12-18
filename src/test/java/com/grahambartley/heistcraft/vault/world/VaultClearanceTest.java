package com.grahambartley.heistcraft.vault.world;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import com.grahambartley.heistcraft.MinecraftBootstrapExtension;
import java.util.List;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.structure.StructureSet;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.world.gen.chunk.placement.RandomSpreadStructurePlacement;
import net.minecraft.world.gen.chunk.placement.SpreadType;
import net.minecraft.world.gen.chunk.placement.StructurePlacement.ExclusionZone;
import net.minecraft.world.gen.chunk.placement.StructurePlacementCalculator;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

@ExtendWith(MinecraftBootstrapExtension.class)
class VaultClearanceTest {

  private static final long SEED = 1234L;
  private static final RandomSpreadStructurePlacement TOWNS =
      new RandomSpreadStructurePlacement(34, 8, SpreadType.LINEAR, 10387312);
  private static final RegistryEntry<StructureSet> TOWN_SET =
      RegistryEntry.of(new StructureSet(List.of(), TOWNS));

  private static StructurePlacementCalculator calculator() {
    final StructurePlacementCalculator calculator = mock(StructurePlacementCalculator.class);
    when(calculator.getStructureSeed()).thenReturn(SEED);
    when(calculator.canGenerate(any(), anyInt(), anyInt(), anyInt())).thenCallRealMethod();
    return calculator;
  }

  @ParameterizedTest
  @CsvSource({"0,0,4,false", "4,4,4,false", "-4,3,4,false", "5,0,4,true", "0,-5,4,true"})
  @DisplayName("a site within the zone's chunk count of a town start is turned away")
  void townNearby(final int dx, final int dz, final int chunks, final boolean clear) {
    final ChunkPos town = TOWNS.getStartChunk(SEED, 340, 340);
    final ChunkPos site = new ChunkPos(town.x + dx, town.z + dz);
    assertEquals(
        clear,
        VaultClearance.isClearOf(List.of(new ExclusionZone(TOWN_SET, chunks)), calculator(), site));
  }

  @ParameterizedTest
  @CsvSource({"0,0", "3,-2"})
  @DisplayName("a site with no zones is always clear")
  void noZones(final int dx, final int dz) {
    final ChunkPos town = TOWNS.getStartChunk(SEED, 340, 340);
    assertTrue(
        VaultClearance.isClearOf(List.of(), calculator(), new ChunkPos(town.x + dx, town.z + dz)));
  }
}
