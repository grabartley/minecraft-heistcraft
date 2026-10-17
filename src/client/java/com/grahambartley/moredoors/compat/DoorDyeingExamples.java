package com.grahambartley.moredoors.compat;

import com.grahambartley.moredoors.dye.DoorDyeRecipes;
import com.grahambartley.moredoors.item.DyedDoorItem;
import com.grahambartley.moredoors.registry.RegisteredDoor;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;
import net.minecraft.item.DyeItem;
import net.minecraft.util.DyeColor;

public final class DoorDyeingExamples {

  private DoorDyeingExamples() {}

  public static List<CraftingExample> forDoors(
      final List<RegisteredDoor> doors,
      final Function<DyeColor, DyeItem> dyes,
      final ExampleStacks stacks) {
    final List<CraftingExample> examples = new ArrayList<>();
    for (final RegisteredDoor door : doors) {
      if (!(door.item() instanceof DyedDoorItem)) {
        continue;
      }
      for (final DyeColor color : DyeColor.values()) {
        final DyeItem dye = dyes.apply(color);
        examples.add(
            new CraftingExample(
                CraftingExample.syntheticId(
                    DoorDyeRecipes.DYEING_NAME, door.name(), color.getName()),
                List.of(List.of(stacks.of(door.item())), List.of(stacks.of(dye))),
                stacks.dyed(door.item(), dye)));
      }
    }
    return List.copyOf(examples);
  }
}
