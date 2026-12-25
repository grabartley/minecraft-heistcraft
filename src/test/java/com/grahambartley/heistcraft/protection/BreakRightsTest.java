package com.grahambartley.heistcraft.protection;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.grahambartley.heistcraft.MinecraftBootstrapExtension;
import java.util.List;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.GameMode;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

@ExtendWith(MinecraftBootstrapExtension.class)
class BreakRightsTest {

  private static final BlockPos DOOR = new BlockPos(3, 64, 3);

  @BeforeEach
  @AfterEach
  void reset() {
    TestBreakers.reset();
  }

  private static void claim(final boolean claimed) {
    if (claimed) {
      TestBreakers.claim(DOOR);
    }
  }

  private static ServerWorld world(final ServerPlayerEntity player, final boolean open) {
    return open ? TestBreakers.worldLetting(player, DOOR) : TestBreakers.worldLetting(player);
  }

  @ParameterizedTest(name = "{0}, ground open to them {1}: {2}")
  @CsvSource({
    "SURVIVAL, true, true",
    "CREATIVE, true, true",
    "ADVENTURE, true, false",
    "SPECTATOR, true, false",
    "SURVIVAL, false, false",
    "CREATIVE, false, false"
  })
  @DisplayName("a player breaks a block their game mode and the ground both let them break")
  void rights(final GameMode mode, final boolean open, final boolean allowed) {
    final ServerPlayerEntity player = TestBreakers.playing(mode);
    assertEquals(allowed, BreakRights.has(world(player, open), player, DOOR));
  }

  @ParameterizedTest(name = "claimed by another mod {0}")
  @ValueSource(booleans = {false, true})
  @DisplayName("starting to break a block asks every mod, and says so when one refuses")
  void starting(final boolean refused) {
    claim(refused);
    final ServerPlayerEntity player = TestBreakers.playing(GameMode.SURVIVAL);
    assertEquals(!refused, BreakRights.startBreaking(world(player, true), player, DOOR));
    assertEquals(
        refused
            ? List.of(TestBreakers.ASKED, TestBreakers.NOT_BROKEN)
            : List.of(TestBreakers.ASKED),
        TestBreakers.heardByOtherMods());
  }

  @ParameterizedTest(name = "claimed by another mod {0}")
  @ValueSource(booleans = {false, true})
  @DisplayName("asking whether a player could break a block always ends with it not broken")
  void asking(final boolean refused) {
    claim(refused);
    final ServerPlayerEntity player = TestBreakers.playing(GameMode.SURVIVAL);
    assertEquals(!refused, BreakRights.couldBreak(world(player, true), player, DOOR));
    assertEquals(
        List.of(TestBreakers.ASKED, TestBreakers.NOT_BROKEN), TestBreakers.heardByOtherMods());
  }

  @ParameterizedTest
  @CsvSource({"ADVENTURE, true", "SURVIVAL, false"})
  @DisplayName("no mod is asked about a block the player has no right to break")
  void noRight(final GameMode mode, final boolean open) {
    final ServerPlayerEntity player = TestBreakers.playing(mode);
    assertEquals(false, BreakRights.couldBreak(world(player, open), player, DOOR));
    assertEquals(List.of(), TestBreakers.heardByOtherMods());
  }
}
