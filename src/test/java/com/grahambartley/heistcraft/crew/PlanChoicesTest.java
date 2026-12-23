package com.grahambartley.heistcraft.crew;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.grahambartley.heistcraft.vault.site.VaultWay;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import net.minecraft.nbt.NbtOps;
import net.minecraft.util.Identifier;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class PlanChoicesTest {

  private static final UUID ADA = new UUID(0, 1);
  private static final UUID BEN = new UUID(0, 2);
  private static final Identifier ROPE = Identifier.of("heistcraft", "grappling_hook");
  private static final Identifier DRILL = Identifier.of("heistcraft", "drill");
  private static final PlanChoices CHOICES =
      new PlanChoices(
          Approach.CON,
          VaultWay.VENT,
          VaultWay.MAIN,
          Map.of(ADA, Role.MASTERMIND, BEN, Role.MUSCLE),
          List.of(ROPE, DRILL, ROPE));

  @Test
  @DisplayName("gear is listed once each, in the order it was picked")
  void gearIsDistinct() {
    assertEquals(List.of(ROPE, DRILL), CHOICES.gear());
  }

  @Test
  @DisplayName("a member who goes takes their role and nothing else")
  void without() {
    assertEquals(
        new PlanChoices(
            Approach.CON,
            VaultWay.VENT,
            VaultWay.MAIN,
            Map.of(BEN, Role.MUSCLE),
            List.of(ROPE, DRILL)),
        CHOICES.without(ADA));
  }

  @Test
  @DisplayName("the choices survive a save")
  void codec() {
    assertEquals(
        CHOICES,
        PlanChoices.CODEC
            .parse(
                NbtOps.INSTANCE,
                PlanChoices.CODEC.encodeStart(NbtOps.INSTANCE, CHOICES).getOrThrow())
            .getOrThrow());
  }
}
