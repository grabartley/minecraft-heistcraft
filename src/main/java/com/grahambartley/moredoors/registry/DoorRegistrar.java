package com.grahambartley.moredoors.registry;

import com.grahambartley.moredoors.block.AnimatedLeafDoorBlock;
import com.grahambartley.moredoors.block.AutomaticDoorBlock;
import com.grahambartley.moredoors.block.BaseDoorBlock;
import com.grahambartley.moredoors.block.BookshelfDoorBlock;
import com.grahambartley.moredoors.block.CamouflageDoorBlock;
import com.grahambartley.moredoors.block.CurtainDoorBlock;
import com.grahambartley.moredoors.block.DrawbridgeDoorBlock;
import com.grahambartley.moredoors.block.DutchDoorBlock;
import com.grahambartley.moredoors.block.DyedDoorBlock;
import com.grahambartley.moredoors.block.PetDoorBlock;
import com.grahambartley.moredoors.block.PortcullisDoorBlock;
import com.grahambartley.moredoors.block.RollerShutterDoorBlock;
import com.grahambartley.moredoors.block.SaloonDoorBlock;
import com.grahambartley.moredoors.block.SlidingDoorBlock;
import com.grahambartley.moredoors.block.VaultDoorBlock;
import com.grahambartley.moredoors.door.DoorInteractionPipeline;
import com.grahambartley.moredoors.item.BaseDoorItem;
import com.grahambartley.moredoors.item.DyedDoorItem;
import com.grahambartley.moredoors.item.SaloonDoorItem;
import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.function.BiFunction;
import net.minecraft.block.AbstractBlock;
import net.minecraft.block.BlockSetType;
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
      case MULTI_BLOCK -> withDoorItem(definition, AnimatedLeafDoorBlock::new);
      case BOOKSHELF -> withDoorItem(definition, BookshelfDoorBlock::new);
      case CAMOUFLAGE -> withDoorItem(definition, CamouflageDoorBlock::new);
      case DUTCH -> withDoorItem(definition, DutchDoorBlock::new);
      case PET -> withDoorItem(definition, PetDoorBlock::new);
      case DYED -> withDoorItem(definition, DyedDoorBlock::new, DyedDoorItem::new);
      case SLIDING -> withDoorItem(definition, SlidingDoorBlock::new);
      case PORTCULLIS -> withDoorItem(definition, PortcullisDoorBlock::new);
      case ROLLER_SHUTTER -> withDoorItem(definition, RollerShutterDoorBlock::new);
      case CURTAIN -> withDoorItem(definition, CurtainDoorBlock::new, DyedDoorItem::new);
      case AUTOMATIC -> withDoorItem(definition, AutomaticDoorBlock::new);
      case VAULT -> withDoorItem(definition, VaultDoorBlock::new);
      case DRAWBRIDGE -> withDoorItem(definition, DrawbridgeDoorBlock::new);
      case SALOON -> {
        final SaloonDoorBlock block =
            new SaloonDoorBlock(
                definition.blockSetType(),
                definition.blockSettings().get(),
                definition.interactionPipeline());
        yield new RegisteredDoor(definition, block, new SaloonDoorItem(block, new Item.Settings()));
      }
    };
  }

  private static RegisteredDoor withDoorItem(
      final DoorDefinition definition, final DoorBlockFactory factory) {
    return withDoorItem(definition, factory, BaseDoorItem::new);
  }

  private static RegisteredDoor withDoorItem(
      final DoorDefinition definition,
      final DoorBlockFactory factory,
      final BiFunction<BaseDoorBlock, Item.Settings, BaseDoorItem> items) {
    final BaseDoorBlock block =
        factory.create(
            definition.blockSetType(),
            definition.blockSettings().get(),
            definition.interactionPipeline());
    return new RegisteredDoor(definition, block, items.apply(block, new Item.Settings()));
  }

  @FunctionalInterface
  private interface DoorBlockFactory {
    BaseDoorBlock create(
        BlockSetType blockSetType,
        AbstractBlock.Settings settings,
        DoorInteractionPipeline interactionPipeline);
  }
}
