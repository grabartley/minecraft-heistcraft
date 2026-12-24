package com.grahambartley.heistcraft.vault.kit.glass;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.grahambartley.heistcraft.MinecraftBootstrapExtension;
import com.grahambartley.heistcraft.hatch.ModHatches;
import com.grahambartley.heistcraft.registry.ModDoors;
import com.grahambartley.heistcraft.vault.seal.VaultBlocks;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MinecraftBootstrapExtension.class)
class GlassCutRulesTest {

  private static final int MUSEUM_GLASS_TICKS = 160;

  private static final class Case implements CuttableGlass {

    @Override
    public int ticksToCutGlass(final BlockState state) {
      return MUSEUM_GLASS_TICKS;
    }

    @Override
    public boolean cutGlassOpen(
        final ServerWorld world,
        final BlockPos pos,
        final BlockState state,
        final ServerPlayerEntity cutter) {
      return true;
    }
  }

  private static int ticks(final Block block, final boolean taggedGlass) {
    return GlassCutRules.ticksFor(block, block.getDefaultState(), taggedGlass);
  }

  @Test
  @DisplayName("glass takes 2 seconds and a cutter has 32 uses")
  void glassTakesTwoSeconds() {
    assertEquals(40, ticks(Blocks.GLASS, true));
    assertEquals(40, ticks(Blocks.RED_STAINED_GLASS_PANE, true));
    assertEquals(32, GlassCutRules.USES);
  }

  @Test
  @DisplayName("a block that is not tagged as glass is not cut")
  void otherBlocksAreNotCut() {
    assertEquals(0, ticks(Blocks.STONE, false));
    assertEquals(0, ticks(Blocks.GLOWSTONE, false));
  }

  @Test
  @DisplayName("shell, doors and hatches are never cut, even when a pack tags them as glass")
  void shellDoorsAndHatchesAreNeverCut() {
    VaultBlocks.shells().forEach(block -> assertEquals(0, ticks(block, true)));
    ModDoors.doors().forEach(door -> assertEquals(0, ticks(door.block(), true)));
    ModHatches.hatches().forEach(hatch -> assertEquals(0, ticks(hatch.block(), true)));
    assertEquals(0, ticks(Blocks.OAK_DOOR, true));
    assertEquals(0, ticks(Blocks.OAK_TRAPDOOR, true));
  }

  @Test
  @DisplayName("glass that cannot be mined is not cut, unless the block says how")
  void unbreakableGlassIsNotCut() {
    assertEquals(0, ticks(Blocks.BEDROCK, true));
    assertEquals(
        MUSEUM_GLASS_TICKS,
        GlassCutRules.ticksFor(new Case(), Blocks.BEDROCK.getDefaultState(), true));
  }

  @Test
  @DisplayName("a block with its own glass sets its own time")
  void aBlockWithItsOwnGlassSetsItsTime() {
    assertEquals(
        MUSEUM_GLASS_TICKS,
        GlassCutRules.ticksFor(new Case(), Blocks.STONE.getDefaultState(), false));
  }
}
