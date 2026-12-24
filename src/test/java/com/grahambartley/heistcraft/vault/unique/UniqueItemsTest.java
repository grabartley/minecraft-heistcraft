package com.grahambartley.heistcraft.vault.unique;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.grahambartley.heistcraft.MinecraftBootstrapExtension;
import com.grahambartley.heistcraft.vault.kit.gear.HeistGear;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import net.minecraft.item.ArmorItem;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.registry.Registries;
import net.minecraft.util.Rarity;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MinecraftBootstrapExtension.class)
class UniqueItemsTest {

  private static final Path DYEABLE =
      Path.of("src/main/resources/data/minecraft/tags/item/dyeable.json");

  @BeforeAll
  static void register() {
    HeistGear.register();
    UniqueItems.register();
  }

  private static void assertWearsLike(final Item expected, final Item actual) {
    final ArmorItem wanted = (ArmorItem) expected;
    final ArmorItem worn = (ArmorItem) actual;
    assertEquals(wanted.getSlotType(), worn.getSlotType());
    assertEquals(wanted.getProtection(), worn.getProtection());
    assertEquals(wanted.getToughness(), worn.getToughness());
    assertEquals(new ItemStack(expected).getMaxDamage(), new ItemStack(actual).getMaxDamage());
  }

  @Test
  @DisplayName("each worn unique gives the armour and lasts as long as the piece it stands in for")
  void armour() {
    assertWearsLike(Items.LEATHER_HELMET, UniqueItems.tollKeepersCap());
    assertWearsLike(Items.LEATHER_CHESTPLATE, UniqueItems.harbourMastersCoat());
    assertWearsLike(Items.LEATHER_CHESTPLATE, UniqueItems.bankersWaistcoat());
    assertWearsLike(HeistGear.heistMask(), UniqueItems.reserveMask());
  }

  @Test
  @DisplayName("every unique has the epic colour and stacks to one")
  void rarity() {
    for (final Item unique : UniqueItems.all()) {
      final ItemStack stack = new ItemStack(unique);
      assertEquals(Rarity.EPIC, stack.getRarity());
      assertEquals(1, stack.getMaxCount());
    }
  }

  @Test
  @DisplayName("the cap, the coat and the waistcoat can be dyed")
  void dyeable() throws IOException {
    final String tag = Files.readString(DYEABLE);
    for (final Item unique :
        List.of(
            UniqueItems.tollKeepersCap(),
            UniqueItems.harbourMastersCoat(),
            UniqueItems.bankersWaistcoat())) {
      assertTrue(tag.contains("\"" + Registries.ITEM.getId(unique) + "\""));
    }
  }
}
