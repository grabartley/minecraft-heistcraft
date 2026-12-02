package com.grahambartley.heistcraft.structure;

import com.grahambartley.heistcraft.attachment.DoorAttachmentRegistry;
import com.grahambartley.heistcraft.attachment.DoorAttachmentStore;
import com.grahambartley.heistcraft.attachment.DoorAttachmentType;
import java.util.List;
import java.util.Optional;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.PersistentState;

public final class DoorStructures {

  public static final DoorAttachmentType<DoorStructureLink> TYPE =
      new DoorAttachmentType<>("multi_block_door", DoorStructureLink.CODEC);

  private static final PersistentState.Type<DoorAttachmentStore<DoorStructureLink>>
      PERSISTENT_TYPE = DoorAttachmentStore.persistentStateType(TYPE);

  private DoorStructures() {}

  public static void register() {
    DoorAttachmentRegistry.shared().register(TYPE, new DoorStructureBreakListener());
  }

  public static DoorAttachmentStore<DoorStructureLink> store(final ServerWorld world) {
    return world.getPersistentStateManager().getOrCreate(PERSISTENT_TYPE, TYPE.savedDataId());
  }

  public static Optional<DoorStructure> at(final ServerWorld world, final BlockPos pos) {
    return resolve(store(world), pos);
  }

  public static Optional<DoorStructure> resolve(
      final DoorAttachmentStore<DoorStructureLink> store, final BlockPos pos) {
    return store
        .get(pos)
        .flatMap(
            link ->
                switch (link) {
                  case DoorStructureLink.Controller controller ->
                      Optional.of(controller.structure());
                  case DoorStructureLink.Member member -> controllerStructure(store, member);
                });
  }

  private static Optional<DoorStructure> controllerStructure(
      final DoorAttachmentStore<DoorStructureLink> store, final DoorStructureLink.Member member) {
    return store
        .get(member.controller())
        .filter(DoorStructureLink.Controller.class::isInstance)
        .map(link -> ((DoorStructureLink.Controller) link).structure());
  }

  public static void attach(final ServerWorld world, final DoorStructure structure) {
    attachAt(world, structure, structure.positions());
  }

  public static void attachAt(
      final ServerWorld world, final DoorStructure structure, final List<BlockPos> positions) {
    final DoorAttachmentStore<DoorStructureLink> store = store(world);
    final BlockPos controller = structure.origin();
    for (final BlockPos pos : structure.reservedPositions()) {
      store.detach(pos);
    }
    store.attach(controller, new DoorStructureLink.Controller(structure));
    for (final BlockPos pos : positions) {
      if (!pos.equals(controller)) {
        store.attach(pos, new DoorStructureLink.Member(controller));
      }
    }
  }

  public static void detach(final ServerWorld world, final DoorStructure structure) {
    final DoorAttachmentStore<DoorStructureLink> store = store(world);
    for (final BlockPos pos : structure.reservedPositions()) {
      store.detach(pos);
    }
  }
}
