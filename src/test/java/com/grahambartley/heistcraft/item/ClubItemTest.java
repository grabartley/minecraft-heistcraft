package com.grahambartley.heistcraft.item;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.grahambartley.heistcraft.MinecraftBootstrapExtension;
import com.grahambartley.heistcraft.stealth.StealthWeapons;
import com.grahambartley.heistcraft.vault.kit.gear.HeistGear;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.entity.attribute.EntityAttribute;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.item.Item;
import net.minecraft.registry.entry.RegistryEntry;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MinecraftBootstrapExtension.class)
class ClubItemTest {

  private static final double BARE_HAND_DAMAGE = 1.0;
  private static final double BARE_HAND_SPEED = 4.0;

  @BeforeAll
  static void register() {
    HeistGear.register();
    StealthWeapons.register();
  }

  private static double inHand(
      final Item club, final RegistryEntry<EntityAttribute> attribute, final double bare) {
    return bare
        + club.getComponents().get(DataComponentTypes.ATTRIBUTE_MODIFIERS).modifiers().stream()
            .filter(entry -> entry.attribute().equals(attribute))
            .mapToDouble(entry -> entry.modifier().value())
            .sum();
  }

  @Test
  @DisplayName("a cosh in the hand hits for 3")
  void coshDamage() {
    assertEquals(
        3.0,
        inHand(StealthWeapons.cosh(), EntityAttributes.GENERIC_ATTACK_DAMAGE, BARE_HAND_DAMAGE),
        1.0e-6);
  }

  @Test
  @DisplayName("a cosh swings 1.6 times a second")
  void coshSpeed() {
    assertEquals(
        1.6,
        inHand(StealthWeapons.cosh(), EntityAttributes.GENERIC_ATTACK_SPEED, BARE_HAND_SPEED),
        1.0e-6);
  }
}
