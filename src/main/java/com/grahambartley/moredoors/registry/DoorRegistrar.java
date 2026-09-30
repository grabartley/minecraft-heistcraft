package com.grahambartley.moredoors.registry;

import com.grahambartley.moredoors.block.BaseDoorBlock;
import com.grahambartley.moredoors.block.PortcullisDoorBlock;
import com.grahambartley.moredoors.block.RollerShutterDoorBlock;
import com.grahambartley.moredoors.block.SaloonDoorBlock;
import com.grahambartley.moredoors.block.SlidingDoorBlock;
import com.grahambartley.moredoors.item.BaseDoorItem;
import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import net.minecraft.item.Item;
import net.minecraft.item.TallBlockItem;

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

    final RegisteredDoor door = build(definition);
    registrations.registerBlock(definition.id(), door.block());
    registrations.registerItem(definition.id(), door.item());
    registered.add(door);
    return door;
  }

  public List<RegisteredDoor> registerAll(final Collection<DoorDefinition> definitions) {
    return definitions.stream().map(this::register).toList();
  }

  public List<RegisteredDoor> registered() {
    return List.copyOf(registered);
  }

  private static RegisteredDoor build(final DoorDefinition definition) {
    return switch (definition.kind()) {
      case MULTI_BLOCK -> {
        final BaseDoorBlock block =
            new BaseDoorBlock(
                definition.blockSetType(),
                definition.blockSettings().get(),
                definition.interactionPipeline());
        yield new RegisteredDoor(definition, block, new BaseDoorItem(block, new Item.Settings()));
      }
      case SLIDING -> {
        final SlidingDoorBlock block =
            new SlidingDoorBlock(
                definition.blockSetType(),
                definition.blockSettings().get(),
                definition.interactionPipeline());
        yield new RegisteredDoor(definition, block, new BaseDoorItem(block, new Item.Settings()));
      }
      case PORTCULLIS -> {
        final PortcullisDoorBlock block =
            new PortcullisDoorBlock(
                definition.blockSetType(),
                definition.blockSettings().get(),
                definition.interactionPipeline());
        yield new RegisteredDoor(definition, block, new BaseDoorItem(block, new Item.Settings()));
      }
      case ROLLER_SHUTTER -> {
        final RollerShutterDoorBlock block =
            new RollerShutterDoorBlock(
                definition.blockSetType(),
                definition.blockSettings().get(),
                definition.interactionPipeline());
        yield new RegisteredDoor(definition, block, new BaseDoorItem(block, new Item.Settings()));
      }
      case SALOON -> {
        final SaloonDoorBlock block =
            new SaloonDoorBlock(
                definition.blockSetType(),
                definition.blockSettings().get(),
                definition.interactionPipeline());
        yield new RegisteredDoor(definition, block, new TallBlockItem(block, new Item.Settings()));
      }
    };
  }
}
