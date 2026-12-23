package com.grahambartley.heistcraft.vault.bag;

import com.grahambartley.heistcraft.HeistCraft;
import com.grahambartley.shared.menus.api.ItemStore;
import java.util.stream.IntStream;
import java.util.stream.Stream;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.SpawnGroup;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.registry.RegistryWrapper;
import net.minecraft.util.Identifier;

public final class LootBags {

  public static final String NAME = "loot_bag";
  private static final float WIDTH = 0.6f;
  private static final float HEIGHT = 0.6f;
  private static final int TRACKING_RANGE = 8;

  private static LootBagItem item;
  private static EntityType<LootBagEntity> entity;

  private LootBags() {}

  public static synchronized void register() {
    if (item != null) {
      return;
    }
    LootWeights.register();
    final Identifier id = Identifier.of(HeistCraft.MOD_ID, NAME);
    entity =
        Registry.register(
            Registries.ENTITY_TYPE,
            id,
            EntityType.Builder.<LootBagEntity>create(LootBagEntity::new, SpawnGroup.MISC)
                .dimensions(WIDTH, HEIGHT)
                .maxTrackingRange(TRACKING_RANGE)
                .trackingTickInterval(1)
                .build(NAME));
    item = Registry.register(Registries.ITEM, id, new LootBagItem(new Item.Settings().maxCount(1)));
  }

  public static void registerBehaviour() {
    BagBurden.register();
  }

  public static LootBagItem item() {
    return require(item);
  }

  public static EntityType<LootBagEntity> entity() {
    return require(entity);
  }

  public static boolean isBag(final ItemStack stack) {
    return stack.isOf(item());
  }

  public static Stream<ItemStack> carriedBy(final PlayerEntity player) {
    final PlayerInventory inventory = player.getInventory();
    return IntStream.range(0, inventory.size())
        .mapToObj(inventory::getStack)
        .filter(LootBags::isBag);
  }

  static ItemStore store(final RegistryWrapper.WrapperLookup registries) {
    return new ItemStore(
        (held, incoming) ->
            incoming.contains(DataComponentTypes.BUNDLE_CONTENTS)
                ? 0
                : BagLoad.roomFor(
                    LootWeights.of(registries, held),
                    LootWeights.each(registries, incoming),
                    incoming.getCount()));
  }

  private static <T> T require(final T value) {
    if (value == null) {
      throw new IllegalStateException("The loot bag is not registered yet");
    }
    return value;
  }
}
