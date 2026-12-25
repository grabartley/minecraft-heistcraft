package com.grahambartley.heistcraft.vault.site;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.mojang.serialization.JsonOps;
import java.util.Set;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class HeistDeedsTest {

  private static final BlockPos NEAR = new BlockPos(1, 2, 3);
  private static final BlockPos FAR = new BlockPos(4, 5, 6);
  private static final Identifier CROWN = Identifier.of("heistcraft", "vault_crown");
  private static final Identifier KEY = Identifier.of("heistcraft", "skeleton_key");
  private static final HeistDeeds BUSY =
      new HeistDeeds(Set.of(NEAR), Set.of(CROWN), 7, true, true, 2, 1, 50, true, true, true);

  @Test
  @DisplayName("each thing a player does adds to its own count and leaves the rest alone")
  void addsUp() {
    assertEquals(
        BUSY,
        HeistDeeds.NONE
            .withBox(NEAR)
            .withUniques(Set.of(CROWN))
            .withEmeralds(3)
            .withEmeralds(4)
            .asLoud()
            .asDisguised()
            .withDown()
            .withDown()
            .withDeath()
            .withSkillExperience(50)
            .withDepositBoxOpened()
            .withCoverBlown()
            .withLastStand());
  }

  @Test
  @DisplayName("the same box or unique counts once")
  void countsOnce() {
    assertEquals(BUSY, BUSY.withBox(NEAR).withUniques(Set.of(CROWN)));
    assertEquals(Set.of(NEAR, FAR), BUSY.withBox(FAR).boxes());
    assertEquals(Set.of(CROWN, KEY), BUSY.withUniques(Set.of(KEY)).uniques());
  }

  @Test
  @DisplayName("a player is unhurt until they go down or die")
  void unhurt() {
    assertTrue(HeistDeeds.NONE.unhurt());
    assertFalse(HeistDeeds.NONE.withDown().unhurt());
    assertFalse(HeistDeeds.NONE.withDeath().unhurt());
  }

  @Test
  @DisplayName("settling clears only the emeralds, and dropping the approach only the approach")
  void clears() {
    assertEquals(
        new HeistDeeds(Set.of(NEAR), Set.of(CROWN), 0, true, true, 2, 1, 50, true, true, true),
        BUSY.withEmeraldsSettled());
    assertEquals(
        new HeistDeeds(Set.of(NEAR), Set.of(CROWN), 7, false, false, 2, 1, 50, true, true, true),
        BUSY.withoutApproach());
  }

  @Test
  @DisplayName("the record survives a save")
  void codec() {
    assertEquals(
        BUSY,
        HeistDeeds.CODEC
            .parse(
                JsonOps.INSTANCE, HeistDeeds.CODEC.encodeStart(JsonOps.INSTANCE, BUSY).getOrThrow())
            .getOrThrow());
  }
}
