package com.grahambartley.moredoors.camouflage;

import com.grahambartley.moredoors.network.CamouflageSyncPayload;
import com.grahambartley.moredoors.structure.DoorStructure;
import com.grahambartley.moredoors.structure.DoorStructures;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.function.BiConsumer;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.block.BlockState;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;

public final class CamouflageBroadcaster {

  public static final int MOST_CELLS_IN_ONE_PACKET = 8192;

  private static final CamouflageBroadcaster SHARED = playNetworking();

  private final BiConsumer<ServerPlayerEntity, CamouflageSyncPayload> sender;

  public CamouflageBroadcaster(final BiConsumer<ServerPlayerEntity, CamouflageSyncPayload> sender) {
    this.sender = sender;
  }

  public static CamouflageBroadcaster playNetworking() {
    return new CamouflageBroadcaster(
        (player, payload) -> {
          if (ServerPlayNetworking.canSend(player, CamouflageSyncPayload.ID)) {
            ServerPlayNetworking.send(player, payload);
          }
        });
  }

  public static CamouflageBroadcaster shared() {
    return SHARED;
  }

  public void changed(final ServerWorld world, final CamouflageEntry entry) {
    final CamouflageSyncPayload payload = new CamouflageSyncPayload(false, List.of(entry));
    for (final ServerPlayerEntity player : world.getPlayers()) {
      sender.accept(player, payload);
    }
  }

  public void sendSnapshot(final ServerPlayerEntity player) {
    if (!(player.getWorld() instanceof ServerWorld world)) {
      return;
    }
    final List<CamouflageEntry> entries = new ArrayList<>();
    CamouflageLooks.store(world)
        .snapshot()
        .forEach((origin, looks) -> entryAt(world, origin, looks).ifPresent(entries::add));
    batches(entries, MOST_CELLS_IN_ONE_PACKET).forEach(payload -> sender.accept(player, payload));
  }

  public static List<CamouflageSyncPayload> batches(
      final List<CamouflageEntry> entries, final int mostCells) {
    final List<CamouflageSyncPayload> payloads = new ArrayList<>();
    List<CamouflageEntry> batch = new ArrayList<>();
    int cells = 0;
    for (final CamouflageEntry entry : entries) {
      if (!batch.isEmpty() && cells + entry.cells().size() > mostCells) {
        payloads.add(new CamouflageSyncPayload(payloads.isEmpty(), batch));
        batch = new ArrayList<>();
        cells = 0;
      }
      batch.add(entry);
      cells += entry.cells().size();
    }
    payloads.add(new CamouflageSyncPayload(payloads.isEmpty(), batch));
    return payloads;
  }

  private static Optional<CamouflageEntry> entryAt(
      final ServerWorld world, final BlockPos origin, final LookGrid<BlockState> looks) {
    return DoorStructures.at(world, origin)
        .filter(structure -> fits(structure, looks))
        .map(structure -> entryOf(structure, looks));
  }

  static boolean fits(final DoorStructure structure, final LookGrid<?> looks) {
    return structure.width() == looks.width() && structure.height() == looks.height();
  }

  static CamouflageEntry entryOf(final DoorStructure structure, final LookGrid<BlockState> looks) {
    final List<CamouflageCell> cells = new ArrayList<>(structure.size());
    for (int column = 0; column < structure.width(); column++) {
      for (int row = 0; row < structure.height(); row++) {
        cells.add(
            new CamouflageCell(
                structure.posAt(column, row),
                structure.openPosAt(column, row),
                looks.at(column, row)));
      }
    }
    return new CamouflageEntry(structure.origin(), cells);
  }
}
