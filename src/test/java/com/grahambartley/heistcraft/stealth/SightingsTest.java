package com.grahambartley.heistcraft.stealth;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.UUID;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class SightingsTest {

  private static final UUID COW = new UUID(0, 1);
  private static final UUID ZOMBIE = new UUID(0, 2);
  private static final UUID ALICE = new UUID(0, 3);
  private static final UUID BOB = new UUID(0, 4);

  private final Sightings sightings = new Sightings();

  @Test
  @DisplayName("a sighting belongs to one creature and one player")
  void oneCreatureOnePlayer() {
    sightings.saw(COW, ALICE, 100);
    assertTrue(sightings.sawLately(COW, ALICE, 150));
    assertFalse(sightings.sawLately(ZOMBIE, ALICE, 150));
    assertFalse(sightings.sawLately(COW, BOB, 150));
  }

  @Test
  @DisplayName("seeing the player again starts the 5 seconds again")
  void seeingAgainStartsOver() {
    sightings.saw(COW, ALICE, 100);
    sightings.saw(COW, ALICE, 180);
    assertTrue(sightings.sawLately(COW, ALICE, 280));
    assertFalse(sightings.sawLately(COW, ALICE, 281));
  }

  @Test
  @DisplayName("pruning drops only what is forgotten, and leaves nothing empty behind")
  void prune() {
    sightings.saw(COW, ALICE, 100);
    sightings.saw(ZOMBIE, ALICE, 190);
    sightings.prune(201);
    assertFalse(sightings.sawLately(COW, ALICE, 150));
    assertTrue(sightings.sawLately(ZOMBIE, ALICE, 201));
    sightings.prune(291);
    assertTrue(sightings.isEmpty());
  }

  @Test
  @DisplayName("a creature that is knocked out forgets everyone, and others remember")
  void forgetCreature() {
    sightings.saw(COW, ALICE, 100);
    sightings.saw(COW, BOB, 100);
    sightings.saw(ZOMBIE, ALICE, 100);
    sightings.forgetCreature(COW);
    assertFalse(sightings.sawLately(COW, ALICE, 100));
    assertFalse(sightings.sawLately(COW, BOB, 100));
    assertTrue(sightings.sawLately(ZOMBIE, ALICE, 100));
  }

  @Test
  @DisplayName("a player who leaves is forgotten both as the one seen and as the one who saw")
  void forgetPlayer() {
    sightings.saw(COW, ALICE, 100);
    sightings.saw(ALICE, BOB, 100);
    sightings.saw(COW, BOB, 100);
    sightings.forgetPlayer(ALICE);
    assertFalse(sightings.sawLately(COW, ALICE, 100));
    assertFalse(sightings.sawLately(ALICE, BOB, 100));
    assertTrue(sightings.sawLately(COW, BOB, 100));
  }

  @Test
  @DisplayName("clearing forgets everything")
  void clear() {
    sightings.saw(COW, ALICE, 100);
    sightings.clear();
    assertTrue(sightings.isEmpty());
  }
}
