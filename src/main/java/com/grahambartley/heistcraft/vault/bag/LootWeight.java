package com.grahambartley.heistcraft.vault.bag;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.item.Item;
import net.minecraft.registry.RegistryCodecs;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.registry.entry.RegistryEntryList;

public record LootWeight(RegistryEntryList<Item> items, int weight) {

  public static final Codec<LootWeight> CODEC =
      RecordCodecBuilder.create(
          instance ->
              instance
                  .group(
                      RegistryCodecs.entryList(RegistryKeys.ITEM)
                          .fieldOf("items")
                          .forGetter(LootWeight::items),
                      Codec.intRange(1, BagLoad.CAPACITY)
                          .fieldOf("weight")
                          .forGetter(LootWeight::weight))
                  .apply(instance, LootWeight::new));
}
