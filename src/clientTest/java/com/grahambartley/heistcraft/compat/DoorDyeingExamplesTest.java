package com.grahambartley.heistcraft.compat;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.grahambartley.heistcraft.MinecraftBootstrapExtension;
import com.grahambartley.heistcraft.registry.DoorKind;
import com.grahambartley.heistcraft.registry.RegisteredDoor;
import java.util.List;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;
import net.minecraft.item.DyeItem;
import net.minecraft.util.DyeColor;
import net.minecraft.util.Identifier;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

@ExtendWith(MinecraftBootstrapExtension.class)
class DoorDyeingExamplesTest {

  private static Function<DyeColor, DyeItem> dyes;
  private static RegisteredDoor stainedGlass;
  private static RegisteredDoor curtain;

  private final RecordingExampleStacks stacks = new RecordingExampleStacks();

  @BeforeAll
  static void buildDoorsAndDyes() {
    dyes = TestDyes.unbound();
    stainedGlass = TestDoors.ofKind(DoorKind.DYED);
    curtain = TestDoors.ofKind(DoorKind.CURTAIN);
  }

  @Test
  @DisplayName("a door that cannot be dyed gets no dyeing examples")
  void anUndyeableDoorGetsNone() {
    assertTrue(
        DoorDyeingExamples.forDoors(List.of(TestDoors.handOpened()), dyes, stacks).isEmpty());
  }

  @Test
  @DisplayName("every dyeable door gets one example for each of the sixteen dyes")
  void everyDyeableDoorGetsOnePerDye() {
    assertEquals(
        32, DoorDyeingExamples.forDoors(List.of(stainedGlass, curtain), dyes, stacks).size());
  }

  @ParameterizedTest
  @EnumSource(DyeColor.class)
  @DisplayName("an example takes the plain door and the dye, and makes the door dyed with it")
  void anExampleMakesTheDoorDyedWithItsDye(final DyeColor color) {
    final CraftingExample example =
        DoorDyeingExamples.forDoors(List.of(stainedGlass), dyes, stacks).get(color.ordinal());

    assertEquals(
        List.of(List.of(stacks.of(stainedGlass.item())), List.of(stacks.of(dyes.apply(color)))),
        example.inputs());
    assertSame(stacks.dyed(stainedGlass.item(), dyes.apply(color)), example.output());
  }

  @Test
  @DisplayName("every example has its own synthetic id in the mod's namespace")
  void everyExampleHasItsOwnId() {
    final List<CraftingExample> examples =
        DoorDyeingExamples.forDoors(List.of(stainedGlass, curtain), dyes, stacks);
    final Set<Identifier> ids =
        examples.stream().map(CraftingExample::id).collect(Collectors.toSet());

    assertEquals(examples.size(), ids.size());
    assertEquals(
        Identifier.of("heistcraft", "/door_dyeing/dyed_door/red"),
        examples.get(DyeColor.RED.ordinal()).id());
  }
}
