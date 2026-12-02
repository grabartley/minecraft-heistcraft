package com.grahambartley.heistcraft.registry;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.grahambartley.heistcraft.MinecraftBootstrapExtension;
import com.grahambartley.heistcraft.block.AnimatedLeafDoorBlock;
import com.grahambartley.heistcraft.block.BaseDoorBlock;
import com.grahambartley.heistcraft.item.BaseDoorItem;
import java.util.List;
import net.minecraft.block.AbstractBlock;
import net.minecraft.block.BlockSetType;
import net.minecraft.item.Item;
import net.minecraft.util.Identifier;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MinecraftBootstrapExtension.class)
class DoorItemGroupTest {

  private static RegisteredDoor doorNamed(final String name) {
    final DoorDefinition definition =
        DoorDefinition.of(name, BlockSetType.OAK, AbstractBlock.Settings::create);
    final BaseDoorBlock block =
        new AnimatedLeafDoorBlock(BlockSetType.OAK, AbstractBlock.Settings.create());
    return new RegisteredDoor(definition, block, new BaseDoorItem(block, new Item.Settings()));
  }

  @Test
  @DisplayName("the tab lives in the mod's own namespace with a translated name")
  void isIdentifiedInTheModNamespace() {
    assertEquals(Identifier.of("heistcraft", "doors"), DoorItemGroup.ID);
    assertEquals(DoorItemGroup.ID, DoorItemGroup.KEY.getValue());
    assertEquals("itemGroup.heistcraft.doors", DoorItemGroup.TRANSLATION_KEY);
  }

  @Test
  @DisplayName("every registered door appears in the tab, in registration order")
  void listsEveryDoorInOrder() {
    final List<RegisteredDoor> doors =
        List.of(doorNamed("oak_door"), doorNamed("spruce_door"), doorNamed("iron_door"));

    assertEquals(
        doors.stream().map(RegisteredDoor::item).toList(), DoorItemGroup.entries(doors, List.of()));
  }

  @Test
  @DisplayName("a tab with no doors yet is empty rather than showing a placeholder entry")
  void listsNothingWhenNoStylesAreRegistered() {
    assertTrue(DoorItemGroup.entries(List.of(), List.of()).isEmpty());
  }

  @Test
  @DisplayName("items that are not doors are listed after every door")
  void listsExtraItemsAfterTheDoors() {
    final List<RegisteredDoor> doors = List.of(doorNamed("oak_door"));
    final Item keyring = new Item(new Item.Settings());

    final List<Item> entries = DoorItemGroup.entries(doors, List.of(keyring));

    assertEquals(2, entries.size());
    assertSame(doors.get(0).item(), entries.get(0));
    assertSame(keyring, entries.get(1));
  }

  @Test
  @DisplayName("the tab takes its icon from the first door the mod registers")
  void iconIsTheFirstRegisteredDoor() {
    final List<RegisteredDoor> doors = List.of(doorNamed("glass_door"), doorNamed("oak_door"));

    assertSame(doors.get(0).item(), DoorItemGroup.firstDoorItem(doors).orElseThrow());
  }

  @Test
  @DisplayName("with no styles registered there is no door to take an icon from")
  void hasNoIconDoorWhileTheModShipsNoStyles() {
    assertTrue(DoorItemGroup.firstDoorItem(List.of()).isEmpty());
  }
}
