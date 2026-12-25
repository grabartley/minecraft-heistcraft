package com.grahambartley.heistcraft.gunsmith;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.grahambartley.heistcraft.MinecraftBootstrapExtension;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.item.Item;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

@ExtendWith(MinecraftBootstrapExtension.class)
class GunModTest {

  @ParameterizedTest
  @EnumSource(GunMod.class)
  @DisplayName("a mod's id names it, and no other id does")
  void isId(final GunMod mod) {
    assertTrue(GunMod.isId(mod.id()));
    assertFalse(GunMod.isId(mod.id() + "_"));
  }

  @ParameterizedTest
  @EnumSource(GunMod.class)
  @DisplayName("no mod stacks, and only the two suppressors that still work wear out")
  void settings(final GunMod mod) {
    Gunsmithing.register();
    final Item item = Gunsmithing.mod(mod);
    assertEquals(1, item.getMaxCount());
    assertEquals(
        mod == GunMod.SUPPRESSOR || mod == GunMod.HEAVY_SUPPRESSOR,
        item.getComponents().contains(DataComponentTypes.MAX_DAMAGE));
  }
}
