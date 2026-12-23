package com.grahambartley.heistcraft.crew;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.grahambartley.heistcraft.gametest.crew.CrewPlans;
import com.grahambartley.heistcraft.vault.site.DimensionKey;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtList;
import net.minecraft.nbt.NbtOps;
import net.minecraft.world.World;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class CrewTest {

  private static final UUID ID = new UUID(9, 9);
  private static final UUID ADA = new UUID(0, 1);
  private static final UUID BEN = new UUID(0, 2);
  private static final UUID CAL = new UUID(0, 3);
  private static final DimensionKey BANK = new DimensionKey(World.NETHER, 3L);

  @Test
  @DisplayName("a crew has at least one member")
  void neverEmpty() {
    assertThrows(IllegalArgumentException.class, () -> new Crew(ID, List.of(), Set.of(), Map.of()));
  }

  @Test
  @DisplayName("the first member leads")
  void firstLeads() {
    assertEquals(ADA, Crew.founded(ID, ADA).withMember(BEN).leader());
  }

  @Test
  @DisplayName("the last member out leaves nothing behind")
  void lastOut() {
    assertEquals(Optional.empty(), Crew.founded(ID, ADA).without(ADA));
  }

  @Test
  @DisplayName("joining clears the invite")
  void joiningClearsInvite() {
    final Crew crew = Crew.founded(ID, ADA).withInvite(BEN).withInvite(CAL).withMember(BEN);

    assertEquals(Set.of(CAL), crew.invited());
  }

  @Test
  @DisplayName("a crew and its plans survive a save")
  void codecRoundTrip() {
    final Crew crew =
        Crew.founded(ID, ADA)
            .withMember(BEN)
            .withInvite(CAL)
            .withPlan(CrewPlans.withRoles(BANK, Map.of(ADA, Role.MASTERMIND, BEN, Role.LOCKSMITH)));

    final Crew read =
        Crew.CODEC
            .parse(NbtOps.INSTANCE, Crew.CODEC.encodeStart(NbtOps.INSTANCE, crew).getOrThrow())
            .getOrThrow();

    assertEquals(crew, read);
    assertEquals(List.of(ADA, BEN), read.members());
    assertTrue(read.planFor(BANK).isPresent());
  }

  @Test
  @DisplayName("withdrawing an invite keeps the others")
  void withdrawInvite() {
    final Crew crew = Crew.founded(ID, ADA).withInvite(BEN).withInvite(CAL).withoutInvite(BEN);

    assertEquals(Set.of(CAL), crew.invited());
  }

  @Test
  @DisplayName("a saved crew with no members fails to read instead of throwing")
  void emptySaveIsAnError() {
    final NbtCompound saved =
        (NbtCompound) Crew.CODEC.encodeStart(NbtOps.INSTANCE, Crew.founded(ID, ADA)).getOrThrow();
    saved.put("members", new NbtList());

    assertTrue(Crew.CODEC.parse(NbtOps.INSTANCE, saved).error().isPresent());
  }
}
