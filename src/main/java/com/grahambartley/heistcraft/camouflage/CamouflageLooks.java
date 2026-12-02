package com.grahambartley.heistcraft.camouflage;

import com.grahambartley.heistcraft.attachment.DoorAttachmentRegistry;
import com.grahambartley.heistcraft.attachment.DoorAttachmentStore;
import com.grahambartley.heistcraft.attachment.DoorAttachmentType;
import com.grahambartley.heistcraft.attachment.DoorAttachments;
import com.grahambartley.heistcraft.structure.DoorStructure;
import com.grahambartley.heistcraft.structure.DoorStructures;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Optional;
import net.minecraft.block.BlockState;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;

public final class CamouflageLooks {

  public static final Codec<LookGrid<BlockState>> CODEC =
      RecordCodecBuilder.create(
          instance ->
              instance
                  .group(
                      Codec.INT.fieldOf("width").forGetter(LookGrid::width),
                      Codec.INT.fieldOf("height").forGetter(LookGrid::height),
                      BlockState.CODEC.listOf().fieldOf("cells").forGetter(LookGrid::cells))
                  .apply(instance, LookGrid::new));

  public static final DoorAttachmentType<LookGrid<BlockState>> TYPE =
      new DoorAttachmentType<>("camouflage_look", CODEC);

  private CamouflageLooks() {}

  public static void register() {
    DoorAttachmentRegistry.shared().register(TYPE, new CamouflageLookListener());
  }

  public static DoorAttachmentStore<LookGrid<BlockState>> store(final ServerWorld world) {
    return DoorAttachments.of(world, TYPE);
  }

  public static Optional<BlockState> lookAt(final ServerWorld world, final BlockPos pos) {
    return DoorStructures.at(world, pos)
        .flatMap(
            structure ->
                store(world)
                    .get(structure.origin())
                    .filter(looks -> CamouflageBroadcaster.fits(structure, looks))
                    .flatMap(looks -> lookOf(structure, looks, pos)));
  }

  private static Optional<BlockState> lookOf(
      final DoorStructure structure, final LookGrid<BlockState> looks, final BlockPos pos) {
    return CellOf.pos(structure, pos).map(cell -> looks.at(cell.column(), cell.row()));
  }

  public static void put(
      final ServerWorld world, final DoorStructure structure, final LookGrid<BlockState> looks) {
    store(world).attach(structure.origin(), looks);
    CamouflageBroadcaster.shared().changed(world, CamouflageBroadcaster.entryOf(structure, looks));
  }

  public static boolean setCell(
      final ServerWorld world,
      final DoorStructure structure,
      final BlockPos pos,
      final BlockState look) {
    final Optional<CellOf> cell = CellOf.pos(structure, pos);
    final Optional<LookGrid<BlockState>> looks =
        store(world)
            .get(structure.origin())
            .filter(known -> CamouflageBroadcaster.fits(structure, known));
    if (cell.isEmpty() || looks.isEmpty()) {
      return false;
    }
    put(world, structure, looks.get().with(cell.get().column(), cell.get().row(), look));
    return true;
  }
}
