package com.grahambartley.heistcraft.wanted;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.grahambartley.heistcraft.MinecraftBootstrapExtension;
import com.grahambartley.heistcraft.wanted.bounty.BountyParty;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.GlobalPos;
import net.minecraft.world.World;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MinecraftBootstrapExtension.class)
class WantedRecordsTest {

  private static final UUID ANNA = UUID.randomUUID();
  private static final UUID BEN = UUID.randomUUID();
  private static final GlobalPos HERE = GlobalPos.create(World.OVERWORLD, BlockPos.ORIGIN);
  private static final WantedLook BARE =
      new WantedLook(Collections.nCopies(4, Identifier.ofVanilla("air")), Optional.empty());

  @Test
  @DisplayName("one player's crimes never touch another player's level")
  void perPlayer() {
    final WantedRecords records = new WantedRecords();
    records.change(ANNA, record -> record.seen(true, BARE, HERE));
    assertEquals(WantedRecord.NOTORIOUS, records.of(ANNA).level());
    assertEquals(WantedRecord.CLEAN, records.of(BEN));
  }

  @Test
  @DisplayName("a player who is no longer wanted is dropped from the list")
  void dropped() {
    final WantedRecords records = new WantedRecords();
    records.change(ANNA, record -> record.seen(false, BARE, HERE));
    assertEquals(Set.of(ANNA), records.wanted());
    records.change(ANNA, WantedRecord::lowered);
    assertEquals(Set.of(), records.wanted());
  }

  @Test
  @DisplayName("a bounty party hunts its own target and nobody else, until it disbands")
  void hunted() {
    final WantedRecords records = new WantedRecords();
    final BountyParty party =
        new BountyParty(UUID.randomUUID(), ANNA, List.of(UUID.randomUUID()), HERE, 0);
    records.keep(party);
    assertTrue(records.isHuntedByAParty(ANNA));
    assertFalse(records.isHuntedByAParty(BEN));
    records.disband(party.id());
    assertFalse(records.isHuntedByAParty(ANNA));
  }

  @Test
  @DisplayName("levels and bounty parties survive a restart")
  void saved() {
    final WantedRecords records = new WantedRecords();
    records.change(ANNA, record -> record.ranTheFailsafe(BARE, HERE));
    final BountyParty party =
        new BountyParty(UUID.randomUUID(), ANNA, List.of(UUID.randomUUID()), HERE, 12);
    records.keep(party);
    final WantedRecords loaded =
        WantedRecords.read(records.writeNbt(new NbtCompound(), null), null);
    assertEquals(records.of(ANNA), loaded.of(ANNA));
    assertEquals(List.of(party), loaded.parties());
    assertTrue(loaded.isHunting(party.id()));
    loaded.disband(party.id());
    assertFalse(loaded.isHunting(party.id()));
  }
}
