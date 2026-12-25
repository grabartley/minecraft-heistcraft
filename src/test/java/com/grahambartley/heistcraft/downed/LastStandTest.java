package com.grahambartley.heistcraft.downed;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyFloat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.grahambartley.heistcraft.MinecraftBootstrapExtension;
import com.grahambartley.heistcraft.skill.JobPlayers;
import com.grahambartley.heistcraft.skill.JobPlayers.Ground;
import com.grahambartley.heistcraft.skill.SkilledPlayers;
import com.grahambartley.heistcraft.vault.site.DimensionKey;
import com.grahambartley.heistcraft.vault.site.HeistDeeds;
import com.grahambartley.heistcraft.vault.site.VaultSites;
import java.util.Optional;
import net.minecraft.entity.Entity;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.mob.HuskEntity;
import net.minecraft.registry.tag.DamageTypeTags;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

@ExtendWith(MinecraftBootstrapExtension.class)
class LastStandTest {

  private static final BleedOut BLEEDING =
      BleedOut.start(false, new DimensionKey(World.OVERWORLD, 0L), Optional.empty());

  private static ServerPlayerEntity player(final int rank, final Ground ground) {
    final ServerPlayerEntity player = JobPlayers.knowing("loud/last_one_standing", rank, ground);
    when(player.getPos()).thenReturn(Vec3d.ZERO);
    return player;
  }

  private static DamageSource from(final Entity attacker) {
    final DamageSource source = mock(DamageSource.class);
    when(source.getAttacker()).thenReturn(attacker);
    return source;
  }

  private static HeistDeeds deeds(final ServerPlayerEntity player) {
    return VaultSites.of(player.getServerWorld()).all().stream()
        .findFirst()
        .orElseThrow()
        .run()
        .deedsOf(player.getUuid());
  }

  @Test
  @DisplayName("a killing blow leaves the player on 4 health once a run, and is no down")
  void oncePerRun() {
    final ServerPlayerEntity player = player(1, Ground.JOB);
    assertTrue(LastStand.takes(player, from(mock(HuskEntity.class))));
    verify(player).setHealth(4.0f);
    assertEquals(HeistDeeds.NONE.withLastStand(), deeds(player));
    assertTrue(deeds(player).unhurt());
    assertFalse(LastStand.takes(player, from(mock(HuskEntity.class))));
    verify(player).setHealth(anyFloat());
  }

  @ParameterizedTest(name = "rank {0}, {1}")
  @CsvSource({"0, JOB", "1, HUNTED", "1, WILD"})
  @DisplayName("without the skill, or outside a ward, the blow lands")
  void lands(final int rank, final Ground ground) {
    final ServerPlayerEntity player = player(rank, ground);
    assertFalse(LastStand.takes(player, from(null)));
    verify(player, never()).setHealth(anyFloat());
    assertEquals(HeistDeeds.NONE, deeds(player));
  }

  @Test
  @DisplayName("another player, the void and a kill command still kill, and use nothing up")
  void neverStopped() {
    final ServerPlayerEntity player = player(1, Ground.JOB);
    final DamageSource theVoid = from(null);
    when(theVoid.isIn(DamageTypeTags.BYPASSES_INVULNERABILITY)).thenReturn(true);
    assertFalse(LastStand.takes(player, theVoid));
    assertFalse(LastStand.takes(player, from(mock(ServerPlayerEntity.class))));
    assertEquals(HeistDeeds.NONE, deeds(player));
  }

  @Test
  @DisplayName("a player who is already down is not stood up, and keeps their one use")
  void alreadyDown() {
    final ServerPlayerEntity player = player(1, Ground.JOB);
    when(player.getAttached(any())).thenReturn(BLEEDING);
    assertFalse(LastStand.takes(player, from(mock(HuskEntity.class))));
    verify(player, never()).setHealth(anyFloat());
    assertEquals(HeistDeeds.NONE, deeds(player));
  }

  @ParameterizedTest(name = "{0} ticks on")
  @CsvSource({"0, true", "39, true", "40, false"})
  @DisplayName("nothing hurts the player for two seconds, but players, the void and a kill command")
  void safeForTwoSeconds(final long ticks, final boolean safe) {
    final ServerPlayerEntity player = SkilledPlayers.remembering(player(1, Ground.JOB));
    LastStand.takes(player, from(mock(HuskEntity.class)));
    when(player.getWorld().getTime()).thenReturn(ticks);
    final DamageSource theVoid = from(null);
    when(theVoid.isIn(DamageTypeTags.BYPASSES_INVULNERABILITY)).thenReturn(true);
    assertEquals(safe, LastStand.spares(player, from(mock(HuskEntity.class))));
    assertFalse(LastStand.spares(player, from(mock(ServerPlayerEntity.class))));
    assertFalse(LastStand.spares(player, theVoid));
  }

  @Test
  @DisplayName("a mob never stands")
  void mobs() {
    assertFalse(LastStand.takes(mock(HuskEntity.class), from(null)));
  }
}
