package com.grahambartley.heistcraft.village.theft;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.grahambartley.heistcraft.MinecraftBootstrapExtension;
import com.grahambartley.heistcraft.village.theft.TheftLog.Spot;
import com.grahambartley.heistcraft.village.theft.TheftLog.Theft;
import java.util.UUID;
import net.minecraft.util.math.BlockBox;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.GlobalPos;
import net.minecraft.world.World;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MinecraftBootstrapExtension.class)
class TheftLogTest {

  private static final UUID ANNA = new UUID(0L, 1L);
  private static final Village VILLAGE = new Village(7L, new BlockBox(0, 60, 0, 99, 79, 49));
  private static final Spot CHEST = spot(1);
  private static final Spot OTHER_CHEST = spot(2);

  private static Spot spot(final int x) {
    return new Spot(ANNA, GlobalPos.create(World.OVERWORLD, new BlockPos(x, 64, 0)));
  }

  private static Theft at(final TheftLog log, final Spot spot, final long now) {
    return log.find(spot, now).orElseThrow();
  }

  @Test
  @DisplayName("all that is taken from one chest is one theft until 60 quiet seconds pass")
  void oneTheft() {
    final TheftLog log = new TheftLog();
    log.took(CHEST, VILLAGE, 0);
    assertTrue(at(log, CHEST, 0).blameOnce());
    log.took(CHEST, VILLAGE, 1200);
    assertFalse(at(log, CHEST, 1200).blameOnce());
    log.took(CHEST, VILLAGE, 2400);
    assertFalse(at(log, CHEST, 2400).blameOnce());
    log.took(CHEST, VILLAGE, 3601);
    assertTrue(at(log, CHEST, 3601).blameOnce());
  }

  @Test
  @DisplayName("two chests are two thefts")
  void twoChests() {
    final TheftLog log = new TheftLog();
    log.took(CHEST, VILLAGE, 0);
    log.took(OTHER_CHEST, VILLAGE, 0);
    assertTrue(at(log, CHEST, 0).blameOnce());
    assertTrue(at(log, OTHER_CHEST, 0).blameOnce());
  }

  @Test
  @DisplayName("a masked thief is chased once, and still blamed if their face is seen later")
  void chasedThenBlamed() {
    final TheftLog log = new TheftLog();
    log.took(CHEST, VILLAGE, 0);
    assertTrue(at(log, CHEST, 0).chaseOnce());
    assertFalse(at(log, CHEST, 0).chaseOnce());
    assertTrue(at(log, CHEST, 0).blameOnce());
  }

  @Test
  @DisplayName("putting a mask on after being recognised starts no chase over the same theft")
  void blamedThenMasked() {
    final TheftLog log = new TheftLog();
    log.took(CHEST, VILLAGE, 0);
    assertTrue(at(log, CHEST, 0).blameOnce());
    assertFalse(at(log, CHEST, 0).chaseOnce());
  }
}
