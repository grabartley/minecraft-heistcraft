package com.grahambartley.moredoors.block.entity;

import com.grahambartley.moredoors.animation.MotionClips;
import com.grahambartley.moredoors.block.VaultDoorBlock;
import com.grahambartley.moredoors.block.VaultSwing;
import com.grahambartley.moredoors.hatch.VaultHatchBlock;
import com.grahambartley.moredoors.structure.DoorStructure;
import com.grahambartley.moredoors.structure.SlideMotion;
import com.mojang.serialization.Codec;
import java.util.ArrayList;
import java.util.List;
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

public abstract class MovingDoorBlockEntity extends BlockEntity {

  static final String STRUCTURE_KEY = "structure";
  static final String MOTION_KEY = "motion";
  static final String MOTIONS_KEY = "motions";

  private static final Codec<List<SlideMotion>> MOTIONS_CODEC = SlideMotion.CODEC.listOf();

  private DoorStructure structure;
  private List<SlideMotion> motions = List.of(SlideMotion.CLOSED);

  protected MovingDoorBlockEntity(
      final BlockEntityType<? extends MovingDoorBlockEntity> type,
      final BlockPos pos,
      final BlockState state) {
    super(type, pos, state);
  }

  public Optional<DoorStructure> structure() {
    return Optional.ofNullable(structure).filter(found -> found.origin().equals(pos));
  }

  public SlideMotion motion() {
    return motion(0);
  }

  public SlideMotion motion(final int band) {
    return band < motions.size() ? motions.get(band) : SlideMotion.CLOSED;
  }

  public double shownAt(final double tick) {
    return shownAt(0, tick);
  }

  public double shownAt(final int band, final double tick) {
    final Block block = getCachedState().getBlock();
    final double progress = motion(band).progressAt(tick);
    return block instanceof VaultDoorBlock || block instanceof VaultHatchBlock
        ? VaultSwing.leafAt(progress)
        : MotionClips.of(block).fractionAt(progress);
  }

  public void install(final DoorStructure installed) {
    structure = installed;
    motions = List.of(SlideMotion.CLOSED);
    publish();
  }

  public void setMotion(final SlideMotion updated) {
    setMotion(0, updated);
  }

  public void setMotion(final int band, final SlideMotion updated) {
    final List<SlideMotion> next = new ArrayList<>(motions);
    while (next.size() <= band) {
      next.add(SlideMotion.CLOSED);
    }
    next.set(band, updated);
    motions = List.copyOf(next);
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
    MOTIONS_CODEC
        .encodeStart(NbtOps.INSTANCE, motions)
        .result()
        .ifPresent(encoded -> nbt.put(MOTIONS_KEY, encoded));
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
    motions =
        nbt.contains(MOTIONS_KEY)
            ? MOTIONS_CODEC
                .parse(NbtOps.INSTANCE, nbt.get(MOTIONS_KEY))
                .result()
                .orElse(List.of(SlideMotion.CLOSED))
            : List.of(
                SlideMotion.CODEC
                    .parse(NbtOps.INSTANCE, nbt.get(MOTION_KEY))
                    .result()
                    .orElse(SlideMotion.CLOSED));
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
