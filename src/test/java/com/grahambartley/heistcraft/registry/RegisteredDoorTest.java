package com.grahambartley.heistcraft.registry;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.grahambartley.heistcraft.MinecraftBootstrapExtension;
import com.grahambartley.heistcraft.block.AnimatedLeafDoorBlock;
import com.grahambartley.heistcraft.block.BaseDoorBlock;
import com.grahambartley.heistcraft.item.BaseDoorItem;
import net.minecraft.block.AbstractBlock;
import net.minecraft.block.BlockSetType;
import net.minecraft.item.Item;
import net.minecraft.util.Identifier;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MinecraftBootstrapExtension.class)
class RegisteredDoorTest {

  private static final DoorDefinition DEFINITION =
      DoorDefinition.of("glass_door", BlockSetType.OAK, AbstractBlock.Settings::create);

  private static RegisteredDoor registeredDoor() {
    final BaseDoorBlock block =
        new AnimatedLeafDoorBlock(BlockSetType.OAK, AbstractBlock.Settings.create());
    return new RegisteredDoor(DEFINITION, block, new BaseDoorItem(block, new Item.Settings()));
  }

  @Test
  @DisplayName("a registered door answers with the identifier and name of its definition")
  void reportsTheIdentityOfItsDefinition() {
    final RegisteredDoor door = registeredDoor();

    assertEquals(Identifier.of("heistcraft", "glass_door"), door.id());
    assertEquals("glass_door", door.name());
    assertSame(DEFINITION, door.definition());
  }

  @Test
  @DisplayName("a door missing its definition, block, or item is refused")
  void refusesIncompleteDoors() {
    final BaseDoorBlock block =
        new AnimatedLeafDoorBlock(BlockSetType.OAK, AbstractBlock.Settings.create());
    final BaseDoorItem item = new BaseDoorItem(block, new Item.Settings());

    assertThrows(IllegalArgumentException.class, () -> new RegisteredDoor(null, block, item));
    assertThrows(IllegalArgumentException.class, () -> new RegisteredDoor(DEFINITION, null, item));
    assertThrows(IllegalArgumentException.class, () -> new RegisteredDoor(DEFINITION, block, null));
  }
}
