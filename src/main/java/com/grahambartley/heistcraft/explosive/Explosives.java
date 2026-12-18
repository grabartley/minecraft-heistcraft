package com.grahambartley.heistcraft.explosive;

import com.grahambartley.heistcraft.HeistCraft;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import net.minecraft.component.ComponentType;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.SpawnGroup;
import net.minecraft.entity.damage.DamageType;
import net.minecraft.item.Item;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.util.Identifier;
import net.minecraft.util.Uuids;

public final class Explosives {

  public static final int GRENADE_STACK = 16;
  public static final int STICKY_BOMB_STACK = 8;
  public static final String STICKY_BOMB_NAME = "sticky_bomb";
  public static final String DETONATOR_NAME = "detonator";
  public static final RegistryKey<DamageType> SHRAPNEL =
      RegistryKey.of(RegistryKeys.DAMAGE_TYPE, id("shrapnel"));
  private static final int TRACKING_RANGE = 8;

  private static final Map<Grenade, Item> GRENADES = new EnumMap<>(Grenade.class);
  private static volatile Item stickyBomb;
  private static volatile Item detonator;
  private static volatile EntityType<GrenadeEntity> grenadeEntity;
  private static volatile EntityType<StickyBombEntity> stickyBombEntity;
  private static volatile ComponentType<DetonatorLink> detonatorLink;
  private static volatile ComponentType<UUID> linkedDetonator;

  private Explosives() {}

  public static synchronized void register() {
    if (detonator != null) {
      return;
    }
    detonatorLink =
        Registry.register(
            Registries.DATA_COMPONENT_TYPE,
            id("detonator_link"),
            ComponentType.<DetonatorLink>builder()
                .codec(DetonatorLink.CODEC)
                .packetCodec(DetonatorLink.PACKET_CODEC)
                .build());
    linkedDetonator =
        Registry.register(
            Registries.DATA_COMPONENT_TYPE,
            id("linked_detonator"),
            ComponentType.<UUID>builder()
                .codec(Uuids.CODEC)
                .packetCodec(Uuids.PACKET_CODEC)
                .build());
    grenadeEntity =
        entity(
            "grenade",
            EntityType.Builder.<GrenadeEntity>create(GrenadeEntity::new, SpawnGroup.MISC)
                .dimensions(0.25f, 0.25f)
                .maxTrackingRange(TRACKING_RANGE)
                .trackingTickInterval(2));
    stickyBombEntity =
        entity(
            STICKY_BOMB_NAME,
            EntityType.Builder.<StickyBombEntity>create(StickyBombEntity::new, SpawnGroup.MISC)
                .dimensions(0.3f, 0.3f)
                .makeFireImmune()
                .maxTrackingRange(TRACKING_RANGE)
                .trackingTickInterval(1));
    for (final Grenade grenade : Grenade.values()) {
      GRENADES.put(
          grenade,
          item(
              grenade.id(), new GrenadeItem(new Item.Settings().maxCount(GRENADE_STACK), grenade)));
    }
    stickyBomb =
        item(STICKY_BOMB_NAME, new StickyBombItem(new Item.Settings().maxCount(STICKY_BOMB_STACK)));
    detonator = item(DETONATOR_NAME, new DetonatorItem(new Item.Settings().maxCount(1)));
  }

  public static List<Item> all() {
    final List<Item> items = new ArrayList<>();
    for (final Grenade grenade : Grenade.values()) {
      items.add(grenade(grenade));
    }
    items.add(stickyBomb());
    items.add(detonator());
    return List.copyOf(items);
  }

  public static Item grenade(final Grenade grenade) {
    return require(GRENADES.get(grenade));
  }

  public static Optional<Grenade> grenadeOf(final Item item) {
    return item instanceof GrenadeItem grenade ? Optional.of(grenade.grenade()) : Optional.empty();
  }

  public static Item stickyBomb() {
    return require(stickyBomb);
  }

  public static Item detonator() {
    return require(detonator);
  }

  public static EntityType<GrenadeEntity> grenadeEntity() {
    return require(grenadeEntity);
  }

  public static EntityType<StickyBombEntity> stickyBombEntity() {
    return require(stickyBombEntity);
  }

  public static ComponentType<DetonatorLink> detonatorLink() {
    return require(detonatorLink);
  }

  public static ComponentType<UUID> linkedDetonator() {
    return require(linkedDetonator);
  }

  private static <T extends Entity> EntityType<T> entity(
      final String name, final EntityType.Builder<T> builder) {
    return Registry.register(Registries.ENTITY_TYPE, id(name), builder.build(name));
  }

  private static <T extends Item> T item(final String name, final T item) {
    return Registry.register(Registries.ITEM, id(name), item);
  }

  private static Identifier id(final String name) {
    return Identifier.of(HeistCraft.MOD_ID, name);
  }

  private static <T> T require(final T value) {
    if (value == null) {
      throw new IllegalStateException("The explosives are not registered yet");
    }
    return value;
  }
}
