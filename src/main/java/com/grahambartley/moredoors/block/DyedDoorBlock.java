package com.grahambartley.moredoors.block;

import com.grahambartley.moredoors.block.entity.DyedDoorBlockEntity;
import com.grahambartley.moredoors.door.DoorInteractionPipeline;
import com.grahambartley.moredoors.dye.DoorDye;
import com.grahambartley.moredoors.structure.DoorStructure;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.block.BlockEntityProvider;
import net.minecraft.block.BlockSetType;
import net.minecraft.block.BlockState;
import net.minecraft.block.DoorBlock;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.item.ItemStack;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.BlockView;

public class DyedDoorBlock extends BaseDoorBlock implements BlockEntityProvider {

  public static final MapCodec<DyedDoorBlock> CODEC =
      RecordCodecBuilder.mapCodec(
          instance ->
              instance
                  .group(
                      BlockSetType.CODEC
                          .fieldOf("block_set_type")
                          .forGetter(DoorBlock::getBlockSetType),
                      createSettingsCodec())
                  .apply(instance, DyedDoorBlock::new));

  public DyedDoorBlock(final BlockSetType blockSetType, final Settings settings) {
    this(blockSetType, settings, DoorInteractionPipeline.STANDARD);
  }

  public DyedDoorBlock(
      final BlockSetType blockSetType,
      final Settings settings,
      final DoorInteractionPipeline interactionPipeline) {
    super(blockSetType, settings, interactionPipeline);
  }

  @Override
  public MapCodec<? extends DyedDoorBlock> getCodec() {
    return CODEC;
  }

  @Override
  public BlockEntity createBlockEntity(final BlockPos pos, final BlockState state) {
    return new DyedDoorBlockEntity(pos, state);
  }

  public static DoorDye dyeAt(final BlockView world, final BlockPos pos) {
    return world.getBlockEntity(pos) instanceof DyedDoorBlockEntity entity
        ? entity.dye()
        : DoorDye.UNDYED;
  }

  public static DoorDye dyeOf(final ItemStack stack) {
    return DoorDye.of(stack.get(DataComponentTypes.BASE_COLOR));
  }

  @Override
  public void applyItem(
      final ServerWorld world, final DoorStructure structure, final ItemStack stack) {
    paint(world, structure, dyeOf(stack));
  }

  @Override
  public void onCellsArranged(final ServerWorld world, final DoorStructure structure) {
    paint(world, structure, dyeAt(world, structure.origin()));
  }

  private static void paint(
      final ServerWorld world, final DoorStructure structure, final DoorDye dye) {
    for (final BlockPos pos : structure.reservedPositions()) {
      if (world.getBlockEntity(pos) instanceof DyedDoorBlockEntity entity) {
        entity.setDye(dye);
      }
    }
  }

  @Override
  public ItemStack droppedStack(final BlockView world, final BlockPos pos, final BlockState state) {
    final ItemStack stack = super.droppedStack(world, pos, state);
    dyeAt(world, pos).color().ifPresent(color -> stack.set(DataComponentTypes.BASE_COLOR, color));
    return stack;
  }
}
