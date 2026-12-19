package com.grahambartley.heistcraft.vault.world;

import com.grahambartley.heistcraft.mixin.SinglePoolElementAccessor;
import com.grahambartley.heistcraft.vault.roll.InteriorPlan;
import com.grahambartley.heistcraft.vault.roll.InteriorPlans;
import com.grahambartley.heistcraft.vault.roll.InteriorRoll;
import com.grahambartley.heistcraft.vault.roll.RolledSpotsProcessor;
import com.grahambartley.heistcraft.vault.roll.RoomPick;
import com.grahambartley.heistcraft.vault.roll.RoomVariant;
import com.grahambartley.heistcraft.vault.site.VaultSocket;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import net.minecraft.registry.DynamicRegistryManager;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.structure.PoolStructurePiece;
import net.minecraft.structure.StructureLiquidSettings;
import net.minecraft.structure.StructurePiece;
import net.minecraft.structure.StructureTemplateManager;
import net.minecraft.structure.pool.SinglePoolElement;
import net.minecraft.structure.pool.StructurePoolElement;
import net.minecraft.structure.processor.StructureProcessor;
import net.minecraft.structure.processor.StructureProcessorList;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockBox;
import net.minecraft.util.math.BlockPos;

public final class InteriorWorldgen {

  private static final Comparator<PoolStructurePiece> SOCKET_ORDER =
      Comparator.comparing((PoolStructurePiece piece) -> poolOf(piece).toString())
          .thenComparingInt(piece -> piece.getBoundingBox().getMinX())
          .thenComparingInt(piece -> piece.getBoundingBox().getMinY())
          .thenComparingInt(piece -> piece.getBoundingBox().getMinZ());

  private InteriorWorldgen() {}

  public record Rolled(PoolStructurePiece piece, Identifier template, RoomPick pick) {}

  public static List<PoolStructurePiece> socketsOf(final List<StructurePiece> pieces) {
    final List<PoolStructurePiece> sockets = new ArrayList<>();
    for (final StructurePiece piece : pieces) {
      roomTemplate(piece).ifPresent(template -> sockets.add((PoolStructurePiece) piece));
    }
    sockets.sort(SOCKET_ORDER);
    return sockets;
  }

  public static List<StructurePiece> rolled(
      final List<StructurePiece> pieces,
      final DynamicRegistryManager registries,
      final StructureTemplateManager templates,
      final StructureLiquidSettings liquids,
      final int boxes,
      final long seed) {
    final List<PoolStructurePiece> sockets = socketsOf(pieces);
    if (sockets.isEmpty()) {
      return pieces;
    }
    final List<Rolled> rolled = roll(sockets, registries, templates, boxes, seed);
    final List<StructurePiece> swapped = new ArrayList<>(pieces);
    for (final Rolled room : rolled) {
      swapped.set(
          swapped.indexOf(room.piece()),
          rebuilt(
              room.piece(),
              room.template(),
              room.pick().cleared(),
              registries,
              templates,
              liquids));
    }
    return swapped;
  }

  public static List<Rolled> roll(
      final List<PoolStructurePiece> sockets,
      final DynamicRegistryManager registries,
      final StructureTemplateManager templates,
      final int boxes,
      final long seed) {
    final List<Identifier> pools = sockets.stream().map(InteriorWorldgen::poolOf).toList();
    final InteriorPlan plan = InteriorPlans.of(registries, templates, pools, boxes);
    final List<RoomPick> picks = InteriorRoll.roll(plan, seed);
    final List<Rolled> rolled = new ArrayList<>();
    for (int index = 0; index < sockets.size(); index++) {
      final RoomVariant variant =
          plan.sockets().get(index).variants().get(picks.get(index).variant());
      rolled.add(
          new Rolled(
              sockets.get(index),
              Identifier.of(pools.get(index).getNamespace(), variant.template()),
              picks.get(index)));
    }
    return rolled;
  }

  public static PoolStructurePiece rebuilt(
      final PoolStructurePiece socket,
      final Identifier template,
      final List<BlockPos> cleared,
      final DynamicRegistryManager registries,
      final StructureTemplateManager templates,
      final StructureLiquidSettings liquids) {
    final SinglePoolElement element = rolledElement(poolOf(socket), template, cleared, registries);
    final BlockBox box = element.getBoundingBox(templates, socket.getPos(), socket.getRotation());
    if (!box.equals(socket.getBoundingBox())) {
      throw new IllegalStateException(
          template + " does not fill its socket " + socket.getBoundingBox() + " exactly");
    }
    return new PoolStructurePiece(
        templates,
        element,
        socket.getPos(),
        socket.getGroundLevelDelta(),
        socket.getRotation(),
        box,
        liquids);
  }

  public static SinglePoolElement rolledElement(
      final Identifier pool,
      final Identifier template,
      final List<BlockPos> cleared,
      final DynamicRegistryManager registries) {
    final SinglePoolElement base = elementOf(registries, pool, template);
    final List<StructureProcessor> processors =
        new ArrayList<>(
            ((SinglePoolElementAccessor) base).heistCraft$processors().value().getList());
    processors.add(new RolledSpotsProcessor(cleared));
    return StructurePoolElement.ofProcessedSingle(
            template.toString(), RegistryEntry.of(new StructureProcessorList(processors)))
        .apply(base.getProjection());
  }

  public static List<VaultSocket> siteSockets(
      final List<StructurePiece> children, final StructureLiquidSettings liquids) {
    if (children.isEmpty()) {
      return List.of();
    }
    final BlockBox first = children.getFirst().getBoundingBox();
    final BlockPos pivot =
        new BlockPos(first.getCenter().getX(), first.getMinY(), first.getCenter().getZ());
    final List<VaultSocket> sockets = new ArrayList<>();
    for (final PoolStructurePiece piece : socketsOf(children)) {
      sockets.add(
          new VaultSocket(
              poolOf(piece),
              roomTemplate(piece).orElseThrow(),
              piece.getPos(),
              piece.getRotation(),
              piece.getBoundingBox(),
              pivot,
              liquids,
              clearedBy(piece)));
    }
    return sockets;
  }

  private static List<BlockPos> clearedBy(final PoolStructurePiece piece) {
    return ((SinglePoolElementAccessor) piece.getPoolElement())
        .heistCraft$processors().value().getList().stream()
            .filter(RolledSpotsProcessor.class::isInstance)
            .map(RolledSpotsProcessor.class::cast)
            .findFirst()
            .map(RolledSpotsProcessor::cleared)
            .orElse(List.of());
  }

  public static Identifier poolOf(final PoolStructurePiece piece) {
    return InteriorPlans.poolOf(roomTemplate(piece).orElseThrow());
  }

  public static Optional<Identifier> roomTemplate(final StructurePiece piece) {
    return piece instanceof PoolStructurePiece pool
            && pool.getPoolElement() instanceof SinglePoolElement single
        ? ((SinglePoolElementAccessor) single)
            .heistCraft$location()
            .left()
            .filter(InteriorPlans::isRoomTemplate)
        : Optional.empty();
  }

  private static SinglePoolElement elementOf(
      final DynamicRegistryManager registries, final Identifier pool, final Identifier template) {
    return InteriorPlans.elements(registries, pool).stream()
        .filter(element -> InteriorPlans.templateOf(element).equals(template))
        .findFirst()
        .orElseThrow(() -> new IllegalStateException(template + " is not in " + pool));
  }
}
