package com.grahambartley.heistcraft.wanted.bounty;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.grahambartley.heistcraft.MinecraftBootstrapExtension;
import java.util.List;
import java.util.UUID;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.GlobalPos;
import net.minecraft.world.World;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MinecraftBootstrapExtension.class)
class BountyPartyTest {

  private static final UUID ONE = UUID.randomUUID();
  private static final UUID TWO = UUID.randomUUID();

  private static BountyParty party() {
    return new BountyParty(
        UUID.randomUUID(),
        UUID.randomUUID(),
        List.of(ONE, TWO),
        GlobalPos.create(World.OVERWORLD, BlockPos.ORIGIN),
        0);
  }

  private static BountyParty awayFor(final BountyParty party, final int seconds) {
    BountyParty after = party;
    for (int second = 0; second < seconds; second++) {
      after = after.second(false);
    }
    return after;
  }

  @Test
  @DisplayName("a party gives up after its target has been away for 60 seconds")
  void givesUp() {
    assertFalse(awayFor(party(), 59).hasGivenUp());
    assertTrue(awayFor(party(), 60).hasGivenUp());
  }

  @Test
  @DisplayName("a target who comes back near starts the wait again")
  void comingBack() {
    final BountyParty back = awayFor(party(), 59).second(true);
    assertEquals(0, back.secondsAway());
    assertFalse(awayFor(back, 59).hasGivenUp());
  }

  @Test
  @DisplayName("a party is over when its last member is gone")
  void lastMember() {
    final BountyParty one = party().without(TWO);
    assertEquals(List.of(ONE), one.members());
    assertFalse(one.hasGivenUp());
    assertTrue(one.without(ONE).hasGivenUp());
  }
}
