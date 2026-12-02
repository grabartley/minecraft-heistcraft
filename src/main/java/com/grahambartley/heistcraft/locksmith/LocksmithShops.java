package com.grahambartley.heistcraft.locksmith;

import com.grahambartley.heistcraft.HeistCraft;
import com.grahambartley.heistcraft.config.LocksmithConfig;
import com.grahambartley.heistcraft.config.ServerConfigHolder;
import com.grahambartley.heistcraft.mixin.SinglePoolElementAccessor;
import com.grahambartley.heistcraft.village.VillagePools;
import java.util.Arrays;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.minecraft.registry.DynamicRegistryManager;
import net.minecraft.registry.Registry;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.structure.PoolStructurePiece;
import net.minecraft.structure.pool.SinglePoolElement;
import net.minecraft.structure.pool.StructurePool;
import net.minecraft.structure.pool.StructurePoolElement;
import net.minecraft.structure.processor.StructureProcessorLists;
import net.minecraft.util.Identifier;

public final class LocksmithShops {

  public static final int WEIGHT = 4;

  private static final Set<Identifier> TEMPLATES =
      Arrays.stream(LocksmithShop.values())
          .map(LocksmithShop::template)
          .collect(Collectors.toUnmodifiableSet());

  private LocksmithShops() {}

  public static void register() {
    ServerLifecycleEvents.SERVER_STARTING.register(server -> addTo(server.getRegistryManager()));
  }

  public static List<StructurePoolElement> placeable(
      final List<StructurePoolElement> elements, final List<?> placedSoFar) {
    final LocksmithConfig config = ServerConfigHolder.current().locksmith();
    final boolean placed = placedSoFar.stream().anyMatch(LocksmithShops::isShopPiece);
    if (LocksmithShopRule.mayPlace(
        config.locksmithEnabled(), config.locksmithShopsEnabled(), placed)) {
      return elements;
    }
    return elements.stream().filter(element -> !isShop(element)).toList();
  }

  public static boolean isShop(final StructurePoolElement element) {
    return element instanceof SinglePoolElement single
        && ((SinglePoolElementAccessor) single)
            .heistCraft$location()
            .left()
            .filter(TEMPLATES::contains)
            .isPresent();
  }

  public static boolean isShopPiece(final Object piece) {
    return piece instanceof PoolStructurePiece pool && isShop(pool.getPoolElement());
  }

  private static void addTo(final DynamicRegistryManager registries) {
    final Registry<StructurePool> pools = registries.get(RegistryKeys.TEMPLATE_POOL);
    for (final LocksmithShop shop : LocksmithShop.values()) {
      pools
          .getOrEmpty(shop.houses())
          .ifPresentOrElse(
              pool -> VillagePools.add(pool, element(shop, registries), WEIGHT),
              () -> HeistCraft.LOGGER.warn("No village pool for the {} shop", shop));
    }
  }

  private static StructurePoolElement element(
      final LocksmithShop shop, final DynamicRegistryManager registries) {
    final String template = shop.template().toString();
    if (!shop.mossy()) {
      return StructurePoolElement.ofLegacySingle(template).apply(StructurePool.Projection.RIGID);
    }
    return StructurePoolElement.ofProcessedLegacySingle(
            template,
            registries
                .get(RegistryKeys.PROCESSOR_LIST)
                .entryOf(StructureProcessorLists.MOSSIFY_10_PERCENT))
        .apply(StructurePool.Projection.RIGID);
  }
}
