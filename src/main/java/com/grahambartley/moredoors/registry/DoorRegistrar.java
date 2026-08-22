package com.grahambartley.moredoors.registry;

import com.grahambartley.moredoors.block.BaseDoorBlock;
import com.grahambartley.moredoors.item.BaseDoorItem;
import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import net.minecraft.item.Item;

public final class DoorRegistrar {

  private final DoorRegistrations registrations;
  private final List<RegisteredDoor> registered = new ArrayList<>();
  private final Set<String> names = new LinkedHashSet<>();

  public DoorRegistrar(final DoorRegistrations registrations) {
    if (registrations == null) {
      throw new IllegalArgumentException("A registrar needs somewhere to register doors");
    }
    this.registrations = registrations;
  }

  public RegisteredDoor register(final DoorDefinition definition) {
    if (!names.add(definition.name())) {
      throw new IllegalArgumentException("Door " + definition.name() + " is already registered");
    }

    final BaseDoorBlock block =
        new BaseDoorBlock(
            definition.blockSetType(),
            definition.blockSettings().get(),
            definition.interactionPipeline());
    final BaseDoorItem item = new BaseDoorItem(block, new Item.Settings());

    registrations.registerBlock(definition.id(), block);
    registrations.registerItem(definition.id(), item);

    final RegisteredDoor door = new RegisteredDoor(definition, block, item);
    registered.add(door);
    return door;
  }

  public List<RegisteredDoor> registerAll(final Collection<DoorDefinition> definitions) {
    return definitions.stream().map(this::register).toList();
  }

  public List<RegisteredDoor> registered() {
    return List.copyOf(registered);
  }
}
