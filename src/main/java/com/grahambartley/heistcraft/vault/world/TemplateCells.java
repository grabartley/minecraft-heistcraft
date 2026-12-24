package com.grahambartley.heistcraft.vault.world;

import com.grahambartley.heistcraft.HeistCraft;
import com.grahambartley.heistcraft.mixin.StructureTemplateAccessor;
import com.grahambartley.heistcraft.vault.alarm.VaultShutterBlock;
import com.grahambartley.heistcraft.vault.seal.SealedDoorSeedBlock;
import com.grahambartley.heistcraft.vault.seal.SideDoorSeedBlock;
import com.grahambartley.heistcraft.vault.seal.VaultMarkerBlock;
import com.grahambartley.heistcraft.vault.site.VaultFixture;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.DoorBlock;
import net.minecraft.block.FenceBlock;
import net.minecraft.block.FenceGateBlock;
import net.minecraft.block.JigsawBlock;
import net.minecraft.block.PaneBlock;
import net.minecraft.block.TrapdoorBlock;
import net.minecraft.block.WallBlock;
import net.minecraft.block.entity.JigsawBlockEntity;
import net.minecraft.command.argument.BlockArgumentParser;
import net.minecraft.registry.Registries;
import net.minecraft.structure.StructureTemplate;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.EmptyBlockView;

final class TemplateCells implements RoomFill.Cells {

  private static final int SIDE_DOOR_HEIGHT = 2;

  private final Map<BlockPos, BlockState> states = new HashMap<>();
  private final Set<BlockPos> doorways = new HashSet<>();
  private final List<BlockPos> insides = new ArrayList<>();

  private TemplateCells(final StructureTemplate template) {
    final List<StructureTemplate.PalettedBlockInfoList> palettes =
        ((StructureTemplateAccessor) template).heistCraft$blockInfoLists();
    if (!palettes.isEmpty()) {
      palettes.getFirst().getAll().forEach(this::read);
    }
  }

  static List<Set<BlockPos>> staffRooms(final StructureTemplate template) {
    final TemplateCells cells = new TemplateCells(template);
    final List<Set<BlockPos>> rooms = new ArrayList<>();
    for (final BlockPos inside : cells.insides) {
      if (rooms.stream().noneMatch(room -> room.contains(inside))) {
        RoomFill.from(cells, inside)
            .ifPresentOrElse(
                rooms::add,
                () ->
                    HeistCraft.LOGGER.warn(
                        "The staff room at {} in a vault piece is not closed off", inside));
      }
    }
    return rooms;
  }

  private void read(final StructureTemplate.StructureBlockInfo info) {
    placed(info).ifPresent(state -> put(info.pos().toImmutable(), state));
  }

  private void put(final BlockPos pos, final BlockState state) {
    states.put(pos, state);
    if (state.getBlock() instanceof SealedDoorSeedBlock) {
      final Direction facing = state.get(SealedDoorSeedBlock.FACING);
      doorway(
          pos,
          facing.rotateYClockwise(),
          state.get(SealedDoorSeedBlock.WIDTH),
          state.get(SealedDoorSeedBlock.HEIGHT));
      insides.add(pos.offset(facing));
    } else if (state.getBlock() instanceof SideDoorSeedBlock) {
      doorway(pos, state.get(SideDoorSeedBlock.FACING).rotateYClockwise(), 1, SIDE_DOOR_HEIGHT);
    } else if (state.getBlock() instanceof VaultMarkerBlock
        && state.get(VaultMarkerBlock.KIND) == VaultFixture.BARRACKS) {
      insides.add(pos);
    }
  }

  private void doorway(
      final BlockPos seed, final Direction span, final int width, final int height) {
    for (int across = 0; across < width; across++) {
      for (int up = 0; up < height; up++) {
        doorways.add(seed.offset(span, across).up(up));
      }
    }
  }

  private static Optional<BlockState> placed(final StructureTemplate.StructureBlockInfo info) {
    if (!(info.state().getBlock() instanceof JigsawBlock) || info.nbt() == null) {
      return Optional.of(info.state());
    }
    try {
      return Optional.of(
          BlockArgumentParser.block(
                  Registries.BLOCK.getReadOnlyWrapper(),
                  info.nbt().getString(JigsawBlockEntity.FINAL_STATE_KEY),
                  true)
              .blockState());
    } catch (final CommandSyntaxException broken) {
      HeistCraft.LOGGER.warn(
          "The jigsaw at {} in a vault piece names no block: {}", info.pos(), broken.getMessage());
      return Optional.empty();
    }
  }

  @Override
  public boolean holds(final BlockPos pos) {
    return states.containsKey(pos);
  }

  @Override
  public boolean isDoorway(final BlockPos pos) {
    final Block block = at(pos).getBlock();
    return doorways.contains(pos)
        || block instanceof DoorBlock
        || block instanceof VaultShutterBlock;
  }

  @Override
  public boolean isScreen(final BlockPos pos) {
    final Block block = at(pos).getBlock();
    return block instanceof TrapdoorBlock
        || block instanceof FenceGateBlock
        || block instanceof FenceBlock
        || block instanceof WallBlock
        || block instanceof PaneBlock;
  }

  @Override
  public boolean hasWallOn(final BlockPos pos, final Direction side) {
    return at(pos).isSideSolidFullSquare(EmptyBlockView.INSTANCE, BlockPos.ORIGIN, side);
  }

  private BlockState at(final BlockPos pos) {
    return states.getOrDefault(pos, Blocks.AIR.getDefaultState());
  }
}
