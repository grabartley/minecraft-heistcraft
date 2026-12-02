package com.grahambartley.heistcraft.door;

import com.grahambartley.heistcraft.block.AnimatedLeafDoorBlock;
import com.grahambartley.heistcraft.block.SaloonDoorBlock;
import com.grahambartley.heistcraft.block.entity.DyedCell;
import com.grahambartley.heistcraft.block.entity.MovingDoorBlockEntity;
import com.grahambartley.heistcraft.block.entity.SaloonDoorBlockEntity;
import com.grahambartley.heistcraft.structure.DoorStructure;
import com.grahambartley.heistcraft.structure.DoorStructureToggle;
import com.grahambartley.heistcraft.structure.DoorStructures;
import com.grahambartley.heistcraft.structure.LeafBand;
import com.grahambartley.heistcraft.structure.SlideMotion;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Predicate;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerChunkEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.block.BlockState;
import net.minecraft.block.DoorBlock;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.enums.DoubleBlockHalf;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.util.math.ChunkSectionPos;
import net.minecraft.world.chunk.ChunkSection;
import net.minecraft.world.chunk.WorldChunk;

public final class DoorEntityAdoption {

  private static final int SECTION_SIZE = 16;
  private static final Predicate<BlockState> ADOPTABLE =
      state ->
          state.getBlock() instanceof AnimatedLeafDoorBlock
              || state.getBlock() instanceof SaloonDoorBlock;

  private DoorEntityAdoption() {}

  private record Waiting(ServerWorld world, ChunkPos chunk) {}

  public static void register() {
    final List<Waiting> waiting = new ArrayList<>();
    ServerChunkEvents.CHUNK_LOAD.register(
        (world, chunk) -> {
          if (holdsADoor(chunk)) {
            waiting.add(new Waiting(world, chunk.getPos()));
          }
        });
    ServerTickEvents.END_WORLD_TICK.register(
        world -> {
          final List<Waiting> due = waiting.stream().filter(it -> it.world() == world).toList();
          waiting.removeAll(due);
          due.stream()
              .filter(it -> world.isChunkLoaded(it.chunk().x, it.chunk().z))
              .forEach(it -> adoptIn(world, world.getChunk(it.chunk().x, it.chunk().z)));
        });
    ServerLifecycleEvents.SERVER_STOPPED.register(server -> waiting.clear());
  }

  private static boolean holdsADoor(final WorldChunk chunk) {
    for (final ChunkSection section : chunk.getSectionArray()) {
      if (!section.isEmpty() && section.hasAny(ADOPTABLE)) {
        return true;
      }
    }
    return false;
  }

  public static void adoptIn(final ServerWorld world, final WorldChunk chunk) {
    final ChunkSection[] sections = chunk.getSectionArray();
    for (int index = 0; index < sections.length; index++) {
      if (sections[index].isEmpty() || !sections[index].hasAny(ADOPTABLE)) {
        continue;
      }
      final int bottomY = ChunkSectionPos.getBlockCoord(chunk.sectionIndexToCoord(index));
      for (int y = 0; y < SECTION_SIZE; y++) {
        for (int z = 0; z < SECTION_SIZE; z++) {
          for (int x = 0; x < SECTION_SIZE; x++) {
            final BlockState state = sections[index].getBlockState(x, y, z);
            if (ADOPTABLE.test(state)) {
              adopt(world, chunk.getPos().getBlockPos(x, bottomY + y, z), state);
            }
          }
        }
      }
    }
  }

  private static void adopt(final ServerWorld world, final BlockPos pos, final BlockState state) {
    if (state.getBlock() instanceof SaloonDoorBlock) {
      if (state.get(DoorBlock.HALF) == DoubleBlockHalf.LOWER
          && world.getBlockEntity(pos) instanceof SaloonDoorBlockEntity entity) {
        entity.adoptResting(state.get(SaloonDoorBlock.SWING));
      }
      return;
    }
    DoorStructures.at(world, pos)
        .filter(structure -> structure.origin().equals(pos))
        .ifPresent(
            structure -> adoptLeaf(world, structure, (AnimatedLeafDoorBlock) state.getBlock()));
  }

  private static boolean replaceWithMovingEntity(
      final ServerWorld world, final DoorStructure structure, final AnimatedLeafDoorBlock leaf) {
    final BlockPos origin = structure.origin();
    final BlockEntity old = world.getBlockEntity(origin);
    final BlockEntity fresh = leaf.createBlockEntity(origin, world.getBlockState(origin));
    if (!(fresh instanceof MovingDoorBlockEntity)) {
      return false;
    }
    world.removeBlockEntity(origin);
    world.addBlockEntity(fresh);
    if (old instanceof DyedCell dyed && fresh instanceof DyedCell repainted) {
      repainted.setDye(dyed.dye());
    }
    return true;
  }

  private static void adoptLeaf(
      final ServerWorld world, final DoorStructure structure, final AnimatedLeafDoorBlock leaf) {
    if (world.getBlockEntity(structure.origin()) instanceof MovingDoorBlockEntity entity
        ? entity.structure().isEmpty()
        : replaceWithMovingEntity(world, structure, leaf)) {
      final MovingDoorBlockEntity entity =
          (MovingDoorBlockEntity) world.getBlockEntity(structure.origin());
      entity.install(structure);
      final List<LeafBand> bands = leaf.bands(structure);
      for (int band = 0; band < bands.size(); band++) {
        entity.setMotion(
            band,
            SlideMotion.resting(
                DoorStructureToggle.isRowOpen(world, structure, bands.get(band).firstRow())));
      }
    }
  }
}
