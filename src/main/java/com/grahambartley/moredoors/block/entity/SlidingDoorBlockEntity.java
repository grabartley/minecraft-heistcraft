package com.grahambartley.moredoors.block.entity;

import com.grahambartley.moredoors.structure.DoorStructure;
import com.grahambartley.moredoors.structure.SlideMotion;
import com.grahambartley.moredoors.structure.SlidingPanel;
import java.util.Optional;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.BlockEntityType;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtOps;
import net.minecraft.network.listener.ClientPlayPacketListener;
import net.minecraft.network.packet.Packet;
import net.minecraft.network.packet.s2c.play.BlockEntityUpdateS2CPacket;
import net.minecraft.registry.RegistryWrapper;
import net.minecraft.util.math.BlockPos;

public class SlidingDoorBlockEntity extends BlockEntity {

  static final String STRUCTURE_KEY = "structure";
  static final String MOTION_KEY = "motion";

  private DoorStructure structure;
  private SlideMotion motion = SlideMotion.CLOSED;

  public SlidingDoorBlockEntity(final BlockPos pos, final BlockState state) {
    this(ModBlockEntities.slidingDoor(), pos, state);
  }

  protected SlidingDoorBlockEntity(
      final BlockEntityType<? extends SlidingDoorBlockEntity> type,
      final BlockPos pos,
      final BlockState state) {
    super(type, pos, state);
  }

  public Optional<DoorStructure> structure() {
    return Optional.ofNullable(structure).filter(found -> found.origin().equals(pos));
  }

  private Optional<SlidingPanel> panel() {
    return structure().map(SlidingPanel::of);
  }

  public SlideMotion motion() {
    return motion;
  }

  public double offsetAt(final double tick) {
    return panel().map(found -> found.offset(motion.progressAt(tick))).orElse(0.0);
  }

  public void install(final DoorStructure installed) {
    structure = installed;
    motion = SlideMotion.CLOSED;
    publish();
  }

  public void setMotion(final SlideMotion updated) {
    motion = updated;
    publish();
  }

  protected void publish() {
    markDirty();
    if (world != null) {
      world.updateListeners(pos, getCachedState(), getCachedState(), Block.NOTIFY_LISTENERS);
    }
  }

  @Override
  protected void writeNbt(final NbtCompound nbt, final RegistryWrapper.WrapperLookup registries) {
    super.writeNbt(nbt, registries);
    if (structure != null) {
      DoorStructure.CODEC
          .encodeStart(NbtOps.INSTANCE, structure)
          .result()
          .ifPresent(encoded -> nbt.put(STRUCTURE_KEY, encoded));
    }
    SlideMotion.CODEC
        .encodeStart(NbtOps.INSTANCE, motion)
        .result()
        .ifPresent(encoded -> nbt.put(MOTION_KEY, encoded));
  }

  @Override
  protected void readNbt(final NbtCompound nbt, final RegistryWrapper.WrapperLookup registries) {
    super.readNbt(nbt, registries);
    structure =
        nbt.contains(STRUCTURE_KEY)
            ? DoorStructure.CODEC
                .parse(NbtOps.INSTANCE, nbt.get(STRUCTURE_KEY))
                .result()
                .orElse(null)
            : null;
    motion =
        nbt.contains(MOTION_KEY)
            ? SlideMotion.CODEC
                .parse(NbtOps.INSTANCE, nbt.get(MOTION_KEY))
                .result()
                .orElse(SlideMotion.CLOSED)
            : SlideMotion.CLOSED;
  }

  @Override
  public Packet<ClientPlayPacketListener> toUpdatePacket() {
    return BlockEntityUpdateS2CPacket.create(this);
  }

  @Override
  public NbtCompound toInitialChunkDataNbt(final RegistryWrapper.WrapperLookup registries) {
    return createNbt(registries);
  }
}
