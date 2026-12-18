package com.grahambartley.heistcraft.plan;

import com.grahambartley.heistcraft.HeistCraft;
import net.minecraft.component.ComponentType;
import net.minecraft.item.Item;
import net.minecraft.network.codec.PacketCodecs;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.util.Identifier;

public final class Blueprints {

  private static ComponentType<BlueprintRecord> record;
  private static BlueprintItem blueprint;

  private Blueprints() {}

  public static synchronized void register() {
    if (blueprint != null) {
      return;
    }
    record =
        Registry.register(
            Registries.DATA_COMPONENT_TYPE,
            id("blueprint"),
            ComponentType.<BlueprintRecord>builder()
                .codec(BlueprintRecord.CODEC)
                .packetCodec(PacketCodecs.registryCodec(BlueprintRecord.CODEC))
                .build());
    blueprint =
        Registry.register(
            Registries.ITEM,
            id("blueprint"),
            new BlueprintItem(
                new Item.Settings().maxCount(1).component(record, BlueprintRecord.BLANK)));
  }

  public static void registerBehaviour() {
    BlueprintCasing.register();
    GuardMarking.register();
  }

  public static ComponentType<BlueprintRecord> record() {
    return require(record);
  }

  public static BlueprintItem blueprint() {
    return require(blueprint);
  }

  private static Identifier id(final String name) {
    return Identifier.of(HeistCraft.MOD_ID, name);
  }

  private static <T> T require(final T value) {
    if (value == null) {
      throw new IllegalStateException("The blueprint is not registered yet");
    }
    return value;
  }
}
