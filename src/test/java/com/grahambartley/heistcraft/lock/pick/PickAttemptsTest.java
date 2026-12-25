package com.grahambartley.heistcraft.lock.pick;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import static org.mockito.Mockito.withSettings;

import com.grahambartley.heistcraft.MinecraftBootstrapExtension;
import com.grahambartley.heistcraft.config.PickDurations;
import com.grahambartley.heistcraft.lock.DoorLock;
import com.grahambartley.heistcraft.lock.LockMetal;
import com.grahambartley.heistcraft.skill.SkilledPlayers;
import com.grahambartley.heistcraft.vault.twin.TwinKeyholeBlockEntity;
import com.grahambartley.heistcraft.vault.twin.TwinKeyholes;
import java.util.UUID;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.PlayerManager;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

@ExtendWith(MinecraftBootstrapExtension.class)
class PickAttemptsTest {

  private static final UUID PICKER = UUID.fromString("11111111-2222-3333-4444-555555555555");
  private static final BlockPos ANCHOR = new BlockPos(4, 64, 9);
  private static final PickDurations DURATIONS = new PickDurations(20, 30, 40, 50);

  private final PickAttempts attempts = new PickAttempts();
  private ServerWorld world;
  private ServerPlayerEntity player;

  @BeforeEach
  void standAPlayerAtTheLock() {
    world = mock(ServerWorld.class);
    when(world.getRegistryKey()).thenReturn(World.OVERWORLD);
    player = mock(ServerPlayerEntity.class);
    when(player.getUuid()).thenReturn(PICKER);
    when(player.getWorld()).thenReturn(world);
    when(player.getPos()).thenReturn(Vec3d.ofCenter(ANCHOR));
    SkilledPlayers.teach(player, "ghost/soft_touch", 0);
  }

  private static DoorLock lock(final LockMetal metal) {
    return new DoorLock(UUID.randomUUID(), metal, true);
  }

  private void targetNeeding(final int picks) {
    final BlockEntity target =
        mock(BlockEntity.class, withSettings().extraInterfaces(PickTarget.class));
    when(((PickTarget) target).picksNeeded()).thenReturn(picks);
    when(world.getBlockEntity(ANCHOR)).thenReturn(target);
  }

  private int ticksToPick(final LockMetal metal) {
    assertTrue(attempts.start(player, ANCHOR, lock(metal), DURATIONS));
    return attempts.of(PICKER).orElseThrow().totalTicks();
  }

  @ParameterizedTest
  @CsvSource({"GOLD, 20", "COPPER, 30", "IRON, 40", "DIAMOND, 50"})
  @DisplayName("a door takes one pick of its metal's time")
  void aDoorTakesOnePick(final LockMetal metal, final int ticks) {
    assertEquals(ticks, ticksToPick(metal));
  }

  @ParameterizedTest(name = "Soft Touch {0}, {1}")
  @CsvSource({"1, DIAMOND, 45", "2, DIAMOND, 40", "3, DIAMOND, 35", "3, GOLD, 14"})
  @DisplayName("Soft Touch takes its share off the time a pick needs")
  void softTouchPicksSooner(final int rank, final LockMetal metal, final int ticks) {
    SkilledPlayers.teach(player, "ghost/soft_touch", rank);

    assertEquals(ticks, ticksToPick(metal));
  }

  @ParameterizedTest
  @CsvSource({"GOLD, 1, 20", "GOLD, 2, 40", "DIAMOND, 1, 50", "DIAMOND, 2, 100", "IRON, 3, 120"})
  @DisplayName("a lock that needs several picks takes that many times as long")
  void aLockNeedingSeveralPicksTakesThatManyTimesAsLong(
      final LockMetal metal, final int picks, final int ticks) {
    targetNeeding(picks);

    assertEquals(ticks, ticksToPick(metal));
  }

  @Test
  @DisplayName("a player alone takes two diamond picks to open a twin lock")
  void aTwinLockTakesAPlayerAloneTwoDiamondPicks() {
    TwinKeyholes.register();
    when(world.getBlockEntity(ANCHOR))
        .thenReturn(new TwinKeyholeBlockEntity(ANCHOR, TwinKeyholes.block().getDefaultState()));

    assertEquals(100, ticksToPick(LockMetal.DIAMOND));
  }

  @Test
  @DisplayName("a netherite lock cannot be picked")
  void aNetheriteLockCannotBePicked() {
    assertFalse(attempts.start(player, ANCHOR, lock(LockMetal.NETHERITE), DURATIONS));
    assertTrue(attempts.of(PICKER).isEmpty());
  }

  @Test
  @DisplayName("starting again keeps the attempt already running")
  void startingAgainKeepsTheAttemptAlreadyRunning() {
    ticksToPick(LockMetal.GOLD);

    assertFalse(attempts.start(player, ANCHOR.up(), lock(LockMetal.DIAMOND), DURATIONS));
    assertTrue(attempts.isPickingAt(PICKER, ANCHOR));
    assertFalse(attempts.isPickingAt(PICKER, ANCHOR.up()));
  }

  @Test
  @DisplayName("a player who has left the server loses their attempt")
  void aPlayerWhoLeftLosesTheirAttempt() {
    ticksToPick(LockMetal.GOLD);
    final MinecraftServer server = mock(MinecraftServer.class);
    when(server.getPlayerManager()).thenReturn(mock(PlayerManager.class));

    attempts.tick(server);

    assertTrue(attempts.pickers().isEmpty());
  }
}
