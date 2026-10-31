package com.grahambartley.moredoors.hatch;

import com.grahambartley.moredoors.registry.DoorRegistrations;
import com.grahambartley.moredoors.registry.DoorSettings;
import com.grahambartley.moredoors.registry.MinecraftDoorRegistrations;
import java.util.List;
import net.minecraft.block.BlockSetType;
import net.minecraft.block.MapColor;
import net.minecraft.item.Item;

public final class ModHatches {

  public static final List<HatchDefinition> DEFINITIONS =
      List.of(
          HatchDefinition.of(
              "oak_hatch",
              BlockSetType.OAK,
              DoorSettings.wood(MapColor.OAK_TAN, DoorSettings.WOOD_STRENGTH)));

  private static List<RegisteredHatch> hatches = List.of();

  private ModHatches() {}

  public static void register() {
    register(new MinecraftDoorRegistrations());
  }

  public static void register(final DoorRegistrations registrations) {
    hatches = DEFINITIONS.stream().map(definition -> build(definition, registrations)).toList();
  }

  private static RegisteredHatch build(
      final HatchDefinition definition, final DoorRegistrations registrations) {
    final HatchBlock block =
        new HatchBlock(
            definition.blockSetType(), definition.swingTicks(), definition.blockSettings().get());
    final HatchItem item = new HatchItem(block, new Item.Settings());
    registrations.registerBlock(definition.id(), block);
    registrations.registerItem(definition.id(), item);
    return new RegisteredHatch(definition, block, item);
  }

  public static List<RegisteredHatch> hatches() {
    return hatches;
  }
}
