package com.grahambartley.heistcraft.block;

import com.grahambartley.heistcraft.advancement.PetDoorWitnesses;
import com.grahambartley.heistcraft.block.entity.PetDoorBlockEntity;
import com.grahambartley.heistcraft.door.DoorInteractionPipeline;
import com.grahambartley.heistcraft.pet.PetFlapColumn;
import com.grahambartley.heistcraft.pet.PetPassage;
import com.grahambartley.heistcraft.sound.SoundCue;
import com.grahambartley.heistcraft.sound.SoundPlayer;
import com.grahambartley.heistcraft.structure.DoorStructure;
import com.grahambartley.heistcraft.structure.DoorStructures;
import com.mojang.serialization.MapCodec;
import net.minecraft.block.Block;
import net.minecraft.block.BlockSetType;
import net.minecraft.block.BlockState;
import net.minecraft.block.EntityShapeContext;
import net.minecraft.block.ShapeContext;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.entity.Entity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundEvent;
import net.minecraft.sound.SoundEvents;
import net.minecraft.state.StateManager;
import net.minecraft.state.property.EnumProperty;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.math.random.Random;
import net.minecraft.util.shape.VoxelShape;
import net.minecraft.util.shape.VoxelShapes;
import net.minecraft.world.BlockView;
import net.minecraft.world.World;
import net.minecraft.world.WorldAccess;

public class PetDoorBlock extends AnimatedLeafDoorBlock {

  public static final EnumProperty<PetFlap> FLAP = EnumProperty.of("flap", PetFlap.class);
  public static final int FLAP_SETTLE_TICKS = 10;
  public static final float FLAP_VOLUME = 0.6f;
  public static final float FLAP_LOWEST_PITCH = 0.9f;
  public static final float FLAP_PITCH_SPREAD = 0.2f;

  public static final MapCodec<PetDoorBlock> CODEC =
      DoorCodecs.of(createSettingsCodec(), PetDoorBlock::new);

  public PetDoorBlock(final BlockSetType blockSetType, final Settings settings) {
    this(blockSetType, settings, DoorInteractionPipeline.STANDARD);
  }

  public PetDoorBlock(
      final BlockSetType blockSetType,
      final Settings settings,
      final DoorInteractionPipeline interactionPipeline) {
    super(blockSetType, settings, interactionPipeline);
    setDefaultState(getDefaultState().with(FLAP, PetFlap.NONE));
  }

  public static SoundEvent flapSound() {
    return SoundEvents.ITEM_ARMOR_EQUIP_LEATHER.value();
  }

  @Override
  public BlockEntity createBlockEntity(final BlockPos pos, final BlockState state) {
    return isController(state) ? new PetDoorBlockEntity(pos, state) : null;
  }

  private static void swingFlap(
      final ServerWorld world, final BlockPos flap, final boolean open, final boolean forward) {
    DoorStructures.at(world, flap)
        .map(structure -> world.getBlockEntity(structure.origin()))
        .filter(PetDoorBlockEntity.class::isInstance)
        .map(PetDoorBlockEntity.class::cast)
        .ifPresent(entity -> entity.swingFlap(open, forward, world.getTime()));
  }

  @Override
  protected void appendProperties(final StateManager.Builder<Block, BlockState> builder) {
    super.appendProperties(builder);
    builder.add(FLAP);
  }

  @Override
  public MapCodec<? extends PetDoorBlock> getCodec() {
    return CODEC;
  }

  @Override
  public BlockState cellState(
      final BlockState state, final DoorStructure structure, final int column, final int row) {
    final boolean flap =
        row == 0 && column == PetFlapColumn.of(structure.width(), structure.facing());
    return state.with(FLAP, flap ? PetFlap.SHUT : PetFlap.NONE);
  }

  @Override
  protected BlockState keptThroughNeighborUpdate(
      final WorldAccess world, final BlockPos pos, final BlockState updated, final BlockState own) {
    return super.keptThroughNeighborUpdate(world, pos, updated, own).with(FLAP, own.get(FLAP));
  }

  @Override
  protected VoxelShape getCollisionShape(
      final BlockState state,
      final BlockView world,
      final BlockPos pos,
      final ShapeContext context) {
    if (context instanceof EntityShapeContext entityContext
        && entityContext.getEntity() != null
        && PetPassage.passes(state, entityContext.getEntity(), pos)) {
      return VoxelShapes.empty();
    }
    return super.getCollisionShape(state, world, pos, context);
  }

  @Override
  protected void onEntityCollision(
      final BlockState state, final World world, final BlockPos pos, final Entity entity) {
    if (world instanceof ServerWorld serverWorld
        && state.get(FLAP) == PetFlap.SHUT
        && PetPassage.passes(state, entity, pos)) {
      final Vec3d facing = Vec3d.of(state.get(FACING).getVector());
      final double along =
          entity.getVelocity().dotProduct(facing) != 0
              ? entity.getVelocity().dotProduct(facing)
              : Vec3d.ofCenter(pos).subtract(entity.getPos()).dotProduct(facing);
      final BlockPos flap = pos.toImmutable();
      serverWorld.setBlockState(
          flap, state.with(FLAP, PetFlap.swingingWith(along)), Block.NOTIFY_LISTENERS);
      swingFlap(serverWorld, flap, true, along >= 0);
      serverWorld.scheduleBlockTick(flap, this, FLAP_SETTLE_TICKS);
      SoundPlayer.shared()
          .atBlock(
              serverWorld,
              flap,
              SoundCue.block(
                  flapSound(),
                  FLAP_VOLUME,
                  serverWorld.getRandom().nextFloat() * FLAP_PITCH_SPREAD + FLAP_LOWEST_PITCH));
      PetDoorWitnesses.credit(serverWorld, flap);
    }
  }

  @Override
  protected void scheduledTick(
      final BlockState state, final ServerWorld world, final BlockPos pos, final Random random) {
    if (!state.get(FLAP).isSwinging()) {
      super.scheduledTick(state, world, pos, random);
      return;
    }
    if (world
        .getEntitiesByClass(Entity.class, new Box(pos), pet -> PetPassage.passes(state, pet, pos))
        .isEmpty()) {
      world.setBlockState(pos, state.with(FLAP, PetFlap.SHUT), Block.NOTIFY_LISTENERS);
      swingFlap(world, pos, false, true);
    } else {
      world.scheduleBlockTick(pos, this, FLAP_SETTLE_TICKS);
    }
  }
}
