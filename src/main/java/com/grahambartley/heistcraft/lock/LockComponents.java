package com.grahambartley.heistcraft.lock;

import com.grahambartley.heistcraft.HeistCraft;
import com.mojang.serialization.Codec;
import java.util.UUID;
import net.minecraft.component.ComponentType;
import net.minecraft.network.codec.PacketCodecs;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.util.Identifier;
import net.minecraft.util.Uuids;

public final class LockComponents {

  public static final String LOCK_ID_NAME = "lock_id";
  public static final String BUILT_IN_METAL_NAME = "built_in_metal";
  public static final String ALARMED_NAME = "alarmed";
  public static final String PICK_WEAR_NAME = "pick_wear";

  private static volatile ComponentType<UUID> lockId;
  private static volatile ComponentType<LockMetal> builtInMetal;
  private static volatile ComponentType<Boolean> alarmed;
  private static volatile ComponentType<Integer> pickWear;

  private LockComponents() {}

  public static synchronized void register() {
    if (lockId != null) {
      return;
    }
    lockId =
        Registry.register(
            Registries.DATA_COMPONENT_TYPE,
            Identifier.of(HeistCraft.MOD_ID, LOCK_ID_NAME),
            ComponentType.<UUID>builder()
                .codec(Uuids.CODEC)
                .packetCodec(Uuids.PACKET_CODEC)
                .build());
    builtInMetal =
        Registry.register(
            Registries.DATA_COMPONENT_TYPE,
            Identifier.of(HeistCraft.MOD_ID, BUILT_IN_METAL_NAME),
            ComponentType.<LockMetal>builder()
                .codec(LockMetal.CODEC)
                .packetCodec(LockMetal.PACKET_CODEC)
                .build());
    pickWear =
        Registry.register(
            Registries.DATA_COMPONENT_TYPE,
            Identifier.of(HeistCraft.MOD_ID, PICK_WEAR_NAME),
            ComponentType.<Integer>builder()
                .codec(Codec.intRange(0, Integer.MAX_VALUE))
                .packetCodec(PacketCodecs.VAR_INT)
                .build());
    alarmed =
        Registry.register(
            Registries.DATA_COMPONENT_TYPE,
            Identifier.of(HeistCraft.MOD_ID, ALARMED_NAME),
            ComponentType.<Boolean>builder()
                .codec(Codec.BOOL)
                .packetCodec(PacketCodecs.BOOL)
                .build());
  }

  public static ComponentType<Integer> pickWear() {
    if (pickWear == null) {
      throw new IllegalStateException("The pick wear component is not registered yet");
    }
    return pickWear;
  }

  public static ComponentType<Boolean> alarmed() {
    if (alarmed == null) {
      throw new IllegalStateException("The alarmed component is not registered yet");
    }
    return alarmed;
  }

  public static ComponentType<LockMetal> builtInMetal() {
    if (builtInMetal == null) {
      throw new IllegalStateException("The built-in metal component is not registered yet");
    }
    return builtInMetal;
  }

  public static ComponentType<UUID> lockId() {
    if (lockId == null) {
      throw new IllegalStateException("The lock id component is not registered yet");
    }
    return lockId;
  }
}
