package com.grahambartley.moredoors.lock;

import com.grahambartley.moredoors.MoreDoors;
import java.util.UUID;
import net.minecraft.component.ComponentType;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.util.Identifier;
import net.minecraft.util.Uuids;

public final class LockComponents {

  public static final String LOCK_ID_NAME = "lock_id";
  public static final String BUILT_IN_METAL_NAME = "built_in_metal";

  private static volatile ComponentType<UUID> lockId;
  private static volatile ComponentType<LockMetal> builtInMetal;

  private LockComponents() {}

  public static synchronized void register() {
    if (lockId != null) {
      return;
    }
    lockId =
        Registry.register(
            Registries.DATA_COMPONENT_TYPE,
            Identifier.of(MoreDoors.MOD_ID, LOCK_ID_NAME),
            ComponentType.<UUID>builder()
                .codec(Uuids.CODEC)
                .packetCodec(Uuids.PACKET_CODEC)
                .build());
    builtInMetal =
        Registry.register(
            Registries.DATA_COMPONENT_TYPE,
            Identifier.of(MoreDoors.MOD_ID, BUILT_IN_METAL_NAME),
            ComponentType.<LockMetal>builder()
                .codec(LockMetal.CODEC)
                .packetCodec(LockMetal.PACKET_CODEC)
                .build());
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
