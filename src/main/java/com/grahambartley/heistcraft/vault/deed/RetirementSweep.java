package com.grahambartley.heistcraft.vault.deed;

import com.grahambartley.heistcraft.vault.loot.DepositBoxBlock;
import com.grahambartley.heistcraft.vault.loot.DepositBoxBlockEntity;
import com.grahambartley.heistcraft.vault.loot.DepositBoxKind;
import com.grahambartley.heistcraft.vault.loot.RescueBoxes;
import com.grahambartley.heistcraft.vault.seal.SealedDoors;
import com.grahambartley.heistcraft.vault.seal.ShellBlock;
import com.grahambartley.heistcraft.vault.site.VaultSite;
import com.grahambartley.heistcraft.vault.twin.TwinKeyholeBlock;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockBox;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.util.math.ChunkSectionPos;
import net.minecraft.world.chunk.ChunkSection;
import net.minecraft.world.chunk.WorldChunk;

final class RetirementSweep {

  private static final int SECTION_SIZE = 16;

  private RetirementSweep() {}

  static void sweep(
      final ServerWorld world,
      final WorldChunk chunk,
      final VaultSite site,
      final Optional<UUID> owner) {
    for (final BlockPos pos : cellsToChange(chunk, site.bounds())) {
      change(world, pos, site, owner);
    }
  }

  private static List<BlockPos> cellsToChange(final WorldChunk chunk, final BlockBox bounds) {
    final List<BlockPos> cells = new ArrayList<>();
    final ChunkSection[] sections = chunk.getSectionArray();
    final ChunkPos pos = chunk.getPos();
    for (int index = 0; index < sections.length; index++) {
      final ChunkSection section = sections[index];
      if (section.isEmpty() || !section.hasAny(RetirementSweep::retires)) {
        continue;
      }
      final int baseY = ChunkSectionPos.getBlockCoord(chunk.sectionIndexToCoord(index));
      for (int y = 0; y < SECTION_SIZE; y++) {
        for (int z = 0; z < SECTION_SIZE; z++) {
          for (int x = 0; x < SECTION_SIZE; x++) {
            final BlockPos cell = new BlockPos(pos.getStartX() + x, baseY + y, pos.getStartZ() + z);
            if (retires(section.getBlockState(x, y, z)) && bounds.contains(cell)) {
              cells.add(cell);
            }
          }
        }
      }
    }
    return cells;
  }

  private static boolean retires(final BlockState state) {
    return SealedDoors.isVaultProof(state)
        || (state.getBlock() instanceof DepositBoxBlock
            && state.get(DepositBoxBlock.KIND) != DepositBoxKind.RESCUE)
        || state.getBlock() instanceof TwinKeyholeBlock;
  }

  private static void change(
      final ServerWorld world,
      final BlockPos pos,
      final VaultSite site,
      final Optional<UUID> owner) {
    final BlockState state = world.getBlockState(pos);
    if (state.getBlock() instanceof ShellBlock shell) {
      world.setBlockState(pos, shell.plain().getDefaultState(), Block.NOTIFY_LISTENERS);
    } else if (SealedDoors.isSealed(state)) {
      DoorRetirement.retire(world, pos, site, owner);
    } else if (state.getBlock() instanceof DepositBoxBlock) {
      removeBox(world, pos, site);
    } else if (state.getBlock() instanceof TwinKeyholeBlock) {
      world.setBlockState(pos, Blocks.AIR.getDefaultState());
    }
  }

  private static void removeBox(final ServerWorld world, final BlockPos pos, final VaultSite site) {
    if (world.getBlockEntity(pos) instanceof DepositBoxBlockEntity box) {
      RescueBoxes.depositLeftovers(world, site, box);
    }
    world.setBlockState(pos, Blocks.AIR.getDefaultState());
  }
}
