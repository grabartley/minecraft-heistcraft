package com.grahambartley.heistcraft.vault.roll;

import com.grahambartley.heistcraft.mixin.SinglePoolElementAccessor;
import com.grahambartley.heistcraft.mixin.StructurePoolAccessor;
import com.grahambartley.heistcraft.mixin.StructureTemplateAccessor;
import com.mojang.datafixers.util.Pair;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.TreeMap;
import java.util.WeakHashMap;
import net.minecraft.block.BlockState;
import net.minecraft.registry.DynamicRegistryManager;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.state.property.Property;
import net.minecraft.structure.StructureTemplate;
import net.minecraft.structure.StructureTemplateManager;
import net.minecraft.structure.pool.SinglePoolElement;
import net.minecraft.structure.pool.StructurePool;
import net.minecraft.structure.pool.StructurePoolElement;
import net.minecraft.util.Identifier;

public final class InteriorPlans {

  public static final String ROOMS_FOLDER = "vault_rooms/";
  private static final Map<StructureTemplate, RoomSpots> SPOTS =
      Collections.synchronizedMap(new WeakHashMap<>());

  private InteriorPlans() {}

  public static boolean isRoomTemplate(final Identifier template) {
    return template.getPath().startsWith(ROOMS_FOLDER);
  }

  public static Identifier poolOf(final Identifier template) {
    final String path = template.getPath();
    return Identifier.of(template.getNamespace(), path.substring(0, path.lastIndexOf('/')));
  }

  public static String groupOf(final Identifier pool) {
    final String path = pool.getPath();
    return pool.getNamespace() + ":" + path.substring(0, path.lastIndexOf('/'));
  }

  public static InteriorPlan of(
      final DynamicRegistryManager registries,
      final StructureTemplateManager templates,
      final List<Identifier> pools,
      final int boxes) {
    final Registry<StructurePool> registry = registryOf(registries);
    final List<InteriorSocket> sockets = new ArrayList<>();
    for (final Identifier pool : pools) {
      sockets.add(
          new InteriorSocket(pool.toString(), groupOf(pool), variants(registry, templates, pool)));
    }
    return new InteriorPlan(sockets, boxes);
  }

  public static List<SinglePoolElement> elements(
      final DynamicRegistryManager registries, final Identifier pool) {
    return Optional.ofNullable(registryOf(registries).get(pool))
        .map(InteriorPlans::elementsOf)
        .orElse(List.of());
  }

  public static Identifier templateOf(final SinglePoolElement element) {
    return ((SinglePoolElementAccessor) element)
        .heistCraft$location()
        .left()
        .orElseThrow(() -> new IllegalStateException("A room variant must name its template"));
  }

  public static RoomSpots spotsOf(final StructureTemplate template) {
    return SPOTS.computeIfAbsent(template, InteriorPlans::read);
  }

  private static Registry<StructurePool> registryOf(final DynamicRegistryManager registries) {
    return registries.get(RegistryKeys.TEMPLATE_POOL);
  }

  private static List<RoomVariant> variants(
      final Registry<StructurePool> registry,
      final StructureTemplateManager templates,
      final Identifier pool) {
    final StructurePool found = registry.get(pool);
    if (found == null) {
      throw new IllegalStateException("No room pool " + pool);
    }
    final List<RoomVariant> variants = new ArrayList<>();
    for (final SinglePoolElement element : elementsOf(found)) {
      final Identifier template = templateOf(element);
      variants.add(
          new RoomVariant(template.getPath(), spotsOf(templates.getTemplateOrBlank(template))));
    }
    return variants;
  }

  private static List<SinglePoolElement> elementsOf(final StructurePool pool) {
    final List<SinglePoolElement> elements = new ArrayList<>();
    for (final Pair<StructurePoolElement, Integer> entry :
        ((StructurePoolAccessor) pool).heistCraft$elementCounts()) {
      if (entry.getFirst() instanceof SinglePoolElement single) {
        elements.add(single);
      }
    }
    return elements;
  }

  private static RoomSpots read(final StructureTemplate template) {
    final List<StructureTemplate.PalettedBlockInfoList> palettes =
        ((StructureTemplateAccessor) template).heistCraft$blockInfoLists();
    if (palettes.isEmpty()) {
      return RoomSpots.NONE;
    }
    final List<SpotBlock> blocks = new ArrayList<>();
    for (final StructureTemplate.StructureBlockInfo info : palettes.getFirst().getAll()) {
      blocks.add(
          new SpotBlock(
              info.pos(),
              Registries.BLOCK.getId(info.state().getBlock()).toString(),
              properties(info.state())));
    }
    return RoomSpots.of(blocks);
  }

  private static Map<String, String> properties(final BlockState state) {
    final Map<String, String> properties = new TreeMap<>();
    for (final Map.Entry<Property<?>, Comparable<?>> entry : state.getEntries().entrySet()) {
      properties.put(entry.getKey().getName(), name(entry.getKey(), entry.getValue()));
    }
    return properties;
  }

  @SuppressWarnings("unchecked")
  private static <T extends Comparable<T>> String name(
      final Property<T> property, final Comparable<?> value) {
    return property.name((T) value);
  }
}
