package com.grahambartley.heistcraft.fence;

import com.grahambartley.heistcraft.HeistCraft;
import com.grahambartley.heistcraft.config.HeistCraftConfig;
import com.grahambartley.heistcraft.config.ServerConfigHolder;
import com.grahambartley.heistcraft.mixin.SinglePoolElementAccessor;
import com.grahambartley.heistcraft.village.VillagePools;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.minecraft.registry.DynamicRegistryManager;
import net.minecraft.registry.Registry;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.structure.PoolStructurePiece;
import net.minecraft.structure.StructurePiece;
import net.minecraft.structure.StructureStart;
import net.minecraft.structure.pool.SinglePoolElement;
import net.minecraft.structure.pool.StructurePool;
import net.minecraft.structure.pool.StructurePoolElement;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.Box;
import net.minecraft.util.shape.VoxelShape;
import net.minecraft.util.shape.VoxelShapes;

public final class Hideouts {

  private static final int WEIGHT = 1;
  private static final int ROWS_UNDERGROUND = 8;

  private static final Set<Identifier> TEMPLATES =
      Arrays.stream(Hideout.values())
          .map(Hideout::template)
          .collect(Collectors.toUnmodifiableSet());

  private Hideouts() {}

  public static void register() {
    ServerLifecycleEvents.SERVER_STARTING.register(server -> addTo(server.getRegistryManager()));
  }

  public static boolean enabled() {
    final HeistCraftConfig config = ServerConfigHolder.current();
    return HideoutRule.enabled(config.vaults().vaultsEnabled(), config.fence().fenceEnabled());
  }

  public static List<StructurePoolElement> placeable(
      final List<StructurePoolElement> elements, final List<?> placedSoFar) {
    final List<StructurePoolElement> hideouts =
        elements.stream().filter(Hideouts::isHideout).toList();
    if (hideouts.isEmpty()) {
      return elements;
    }
    final List<StructurePoolElement> others =
        elements.stream().filter(element -> !isHideout(element)).toList();
    if (!wanted(placedSoFar)) {
      return others;
    }
    final List<StructurePoolElement> hideoutFirst = new ArrayList<>(hideouts);
    hideoutFirst.addAll(others);
    return hideoutFirst;
  }

  public static VoxelShape spaceNeeded(
      final StructurePoolElement element, final VoxelShape wholePiece) {
    if (!isHideout(element)) {
      return wholePiece;
    }
    final Box box = wholePiece.getBoundingBox();
    return VoxelShapes.cuboid(box.withMinY(box.minY + ROWS_UNDERGROUND));
  }

  public static boolean isHideout(final StructurePoolElement element) {
    return element instanceof SinglePoolElement single
        && ((SinglePoolElementAccessor) single)
            .heistCraft$location()
            .left()
            .filter(TEMPLATES::contains)
            .isPresent();
  }

  public static boolean isHideoutPiece(final Object piece) {
    return piece instanceof PoolStructurePiece pool && isHideout(pool.getPoolElement());
  }

  public static boolean heldBy(final StructureStart start) {
    return start.getChildren().stream().anyMatch(Hideouts::isHideoutPiece);
  }

  private static boolean wanted(final List<?> placedSoFar) {
    if (!enabled()
        || placedSoFar.stream().anyMatch(Hideouts::isHideoutPiece)
        || !(placedSoFar.getFirst() instanceof StructurePiece start)) {
      return false;
    }
    return HideoutRule.rolls(
        ServerConfigHolder.current().fence().hideoutChance(),
        start.getBoundingBox().getMinX(),
        start.getBoundingBox().getMinZ());
  }

  private static void addTo(final DynamicRegistryManager registries) {
    final Registry<StructurePool> pools = registries.get(RegistryKeys.TEMPLATE_POOL);
    for (final Hideout hideout : Hideout.values()) {
      pools
          .getOrEmpty(hideout.houses())
          .ifPresentOrElse(
              pool -> VillagePools.add(pool, element(hideout), WEIGHT),
              () -> HeistCraft.LOGGER.warn("No village pool for the {} hideout", hideout));
    }
  }

  private static StructurePoolElement element(final Hideout hideout) {
    return StructurePoolElement.ofSingle(hideout.template().toString())
        .apply(StructurePool.Projection.RIGID);
  }
}
