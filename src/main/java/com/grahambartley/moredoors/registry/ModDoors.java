package com.grahambartley.moredoors.registry;

import java.util.List;

public final class ModDoors {

  public static final List<DoorDefinition> DEFINITIONS = List.of();

  private static List<RegisteredDoor> doors = List.of();

  private ModDoors() {}

  public static void register() {
    register(new MinecraftDoorRegistrations());
  }

  public static void register(final DoorRegistrations registrations) {
    doors = new DoorRegistrar(registrations).registerAll(DEFINITIONS);
  }

  public static List<RegisteredDoor> doors() {
    return doors;
  }
}
