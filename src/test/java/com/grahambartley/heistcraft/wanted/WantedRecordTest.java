package com.grahambartley.heistcraft.wanted;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.grahambartley.heistcraft.MinecraftBootstrapExtension;
import java.util.List;
import java.util.Optional;
import net.minecraft.nbt.NbtOps;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.GlobalPos;
import net.minecraft.world.World;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

@ExtendWith(MinecraftBootstrapExtension.class)
class WantedRecordTest {

  private static final long NEED = 48000L;
  private static final GlobalPos HERE = GlobalPos.create(World.OVERWORLD, new BlockPos(10, 64, 10));
  private static final GlobalPos THERE = GlobalPos.create(World.NETHER, new BlockPos(90, 64, 90));
  private static final WantedLook BARE = look("air", "air", "air", "air");
  private static final WantedLook IRON =
      look("iron_helmet", "iron_chestplate", "iron_leggings", "iron_boots");
  private static final WantedLook GOLD =
      look("golden_helmet", "golden_chestplate", "golden_leggings", "golden_boots");

  private static WantedLook look(final String... items) {
    return new WantedLook(
        List.of(items).stream().map(Identifier::ofVanilla).toList(), Optional.empty());
  }

  private static WantedRecord at(final int level) {
    WantedRecord record = WantedRecord.CLEAN;
    if (level == WantedRecord.KNOWN) {
      record = record.seen(false, BARE, HERE);
    } else if (level == WantedRecord.NOTORIOUS) {
      record = record.seen(true, BARE, HERE);
    } else if (level == WantedRecord.HUNTED) {
      record = record.ranTheFailsafe(BARE, HERE);
    }
    assertEquals(level, record.level());
    return record;
  }

  @ParameterizedTest
  @CsvSource({
    "0,false,1",
    "1,false,1",
    "2,false,2",
    "3,false,3",
    "0,true,2",
    "1,true,2",
    "2,true,3",
    "3,true,3"
  })
  @DisplayName(
      "a seen crime makes a player known, and a grave one makes them notorious and then hunted")
  void seenCrimes(final int before, final boolean grave, final int after) {
    assertEquals(after, at(before).seen(grave, IRON, THERE).level());
  }

  @ParameterizedTest
  @CsvSource({"0,false,false", "1,true,false", "2,true,true", "3,true,true"})
  @DisplayName("the Order knows a face from level 1, and a player is notorious from level 2")
  void whatTheOrderMakesOfALevel(final int level, final boolean known, final boolean notorious) {
    assertEquals(known, at(level).isKnown());
    assertEquals(notorious, at(level).isNotorious());
  }

  @ParameterizedTest
  @CsvSource({"0", "1", "2", "3"})
  @DisplayName("a failsafe puts anyone at level 3")
  void failsafe(final int before) {
    assertEquals(WantedRecord.HUNTED, at(before).ranTheFailsafe(IRON, THERE).level());
  }

  @Test
  @DisplayName(
      "each sighting restarts the wait and notes the look, but only a raise moves the place")
  void sightings() {
    final WantedRecord faded = at(1).passed(NEED - 1, NEED);
    final WantedRecord again = faded.seen(false, IRON, THERE);
    assertEquals(0L, again.faded());
    assertEquals(Optional.of(IRON), again.look());
    assertEquals(Optional.of(HERE), again.raisedAt());
    assertEquals(Optional.of(THERE), faded.seen(true, IRON, THERE).raisedAt());
  }

  @ParameterizedTest
  @CsvSource({
    "3,47999,3,47999",
    "3,48000,2,0",
    "3,96001,1,1",
    "3,144000,0,0",
    "3,900000,0,0",
    "1,48000,0,0",
    "0,48000,0,0"
  })
  @DisplayName("a level falls each time the wait passes, and the rest of the time carries over")
  void fades(final int before, final long ticks, final int after, final long left) {
    final WantedRecord record = at(before).passed(ticks, NEED);
    assertEquals(after, record.level());
    assertEquals(left, record.faded());
  }

  @Test
  @DisplayName("a player nobody wants has nothing left on record")
  void clean() {
    assertEquals(WantedRecord.CLEAN, at(1).passed(NEED, NEED));
    assertEquals(WantedRecord.CLEAN, at(1).lowered());
    assertEquals(WantedRecord.CLEAN, WantedRecord.CLEAN.knownAs(IRON));
  }

  @Test
  @DisplayName("losing a level starts a fresh wait and drops the countdown to a bounty party")
  void lowered() {
    final WantedRecord lowered = at(3).passed(100L, NEED).withHuntedSeconds(900).lowered();
    assertEquals(WantedRecord.NOTORIOUS, lowered.level());
    assertEquals(0L, lowered.faded());
    assertEquals(0, lowered.huntedSeconds());
  }

  @Test
  @DisplayName("a change of clothes sheds each level once until the player is clean again")
  void clothesWorkOncePerLevel() {
    final WantedRecord shed = at(2).changedInto(IRON);
    assertEquals(1, shed.level());
    final WantedRecord back = shed.seen(true, IRON, HERE);
    assertEquals(2, back.level());
    assertEquals(back, back.changedInto(GOLD));
    final WantedRecord cleared = shed.changedInto(GOLD);
    assertEquals(WantedRecord.CLEAN, cleared);
    assertEquals(1, cleared.seen(true, GOLD, HERE).changedInto(IRON).level());
  }

  @Test
  @DisplayName("the clothes a player was last known by fool nobody")
  void knownClothesDoNotFool() {
    final WantedRecord known = at(2).knownAs(IRON);
    assertEquals(known, known.changedInto(IRON));
  }

  @Test
  @DisplayName("a record survives being saved")
  void saved() {
    final WantedRecord record =
        at(3).passed(1234L, NEED).changedInto(IRON).passed(5L, NEED).withHuntedSeconds(7);
    final var nbt = WantedRecord.CODEC.encodeStart(NbtOps.INSTANCE, record).getOrThrow();
    assertEquals(record, WantedRecord.CODEC.parse(NbtOps.INSTANCE, nbt).getOrThrow());
  }
}
