package com.grahambartley.heistcraft.crew;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import java.util.Set;
import net.minecraft.item.Item;
import net.minecraft.registry.tag.TagKey;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class RoleKitTest {

  private static final TagKey<Item> PICKS = Role.kitTag("locksmith_picks");
  private static final TagKey<Item> EARS = Role.kitTag("locksmith_ears");
  private static final TagKey<Item> ARMOUR = Role.kitTag("muscle_armour");

  @Test
  @DisplayName("a carried kit needs every part somewhere in the inventory")
  void carriedNeedsEveryPart() {
    final RoleKit kit = new RoleKit.Carried(List.of(PICKS, EARS));

    assertTrue(kit.heldBy(Set.of(PICKS, EARS)::contains, tag -> 0));
    assertFalse(kit.heldBy(Set.of(PICKS)::contains, tag -> 0));
    assertFalse(kit.heldBy(Set.<TagKey<Item>>of()::contains, tag -> 0));
  }

  @Test
  @DisplayName("a worn kit counts the pieces worn, not carried")
  void wornCountsPieces() {
    final RoleKit kit = new RoleKit.Worn(ARMOUR, 3);

    assertTrue(kit.heldBy(tag -> true, tag -> tag.equals(ARMOUR) ? 3 : 0));
    assertTrue(kit.heldBy(tag -> false, tag -> 4));
    assertFalse(kit.heldBy(tag -> true, tag -> 2));
  }
}
