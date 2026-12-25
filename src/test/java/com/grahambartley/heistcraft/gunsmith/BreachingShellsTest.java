package com.grahambartley.heistcraft.gunsmith;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

import com.grahambartley.heistcraft.MinecraftBootstrapExtension;
import net.minecraft.item.ItemStack;
import net.minecraft.util.math.Vec3d;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.EnumSource;

@ExtendWith(MinecraftBootstrapExtension.class)
class BreachingShellsTest {

  private static final Vec3d MUZZLE = new Vec3d(0.0, 65.5, 0.0);

  @BeforeAll
  static void register() {
    Gunsmithing.register();
  }

  @ParameterizedTest(name = "{0} blocks off")
  @CsvSource({"0.5, true", "3.99, true", "4.01, false", "12, false"})
  @DisplayName("a breaching shell opens a door it hits within 4 blocks of where it was fired")
  void reach(final double blocks, final boolean breaches) {
    assertEquals(
        breaches,
        BreachingShells.breaches(
            new ItemStack(Gunsmithing.round(Round.BREACHING_SHELL)),
            MUZZLE,
            MUZZLE.add(0.0, 0.0, blocks)));
  }

  @ParameterizedTest
  @EnumSource(value = Round.class, names = "BREACHING_SHELL", mode = EnumSource.Mode.EXCLUDE)
  @DisplayName("no other round opens a door")
  void otherRounds(final Round round) {
    assertFalse(
        BreachingShells.breaches(
            new ItemStack(Gunsmithing.round(round)), MUZZLE, MUZZLE.add(0.0, 0.0, 1.0)));
  }

  @Test
  @DisplayName("a shot with no round opens nothing")
  void noRound() {
    assertFalse(BreachingShells.breaches(ItemStack.EMPTY, MUZZLE, MUZZLE));
  }
}
