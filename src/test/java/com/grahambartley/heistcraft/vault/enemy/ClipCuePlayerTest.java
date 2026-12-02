package com.grahambartley.heistcraft.vault.enemy;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class ClipCuePlayerTest {

  private static final EnemyStride STRIDE = EnemyStride.of(4.0f);
  private static final List<EnemyCue> STEP = List.of(EnemyCue.FOOTSTEP);
  private static final ClipCueTrack WALK =
      new ClipCueTrack(1.0f, true, List.of(new TimedCue(0.5f, EnemyCue.FOOTSTEP)));
  private static final ClipCueTrack DEATH =
      new ClipCueTrack(1.0f, false, List.of(new TimedCue(0.0f, EnemyCue.COIN_SCATTER)));

  private final ClipCuePlayer player =
      new ClipCuePlayer(Map.of(EnemyClip.WALK, WALK, EnemyClip.DEATH, DEATH));

  private List<EnemyCue> walked(final float limbPosition) {
    return player.tick(Map.of(EnemyClip.WALK, 0), limbPosition, STRIDE);
  }

  @Test
  @DisplayName("walk cues follow the stride and fire on the keyframe, once")
  void walkFollowsTheStride() {
    assertEquals(List.of(), walked(1.0f));
    assertEquals(List.of(), walked(1.5f));
    assertEquals(STEP, walked(2.5f));
    assertEquals(List.of(), walked(3.0f));
    assertEquals(STEP, walked(6.5f));
  }

  @Test
  @DisplayName("standing still fires nothing however much time passes")
  void standingStill() {
    walked(1.0f);
    assertEquals(List.of(), walked(1.0f));
  }

  @Test
  @DisplayName("resuming a walk past a key does not fire it")
  void resumingDoesNotFire() {
    assertEquals(List.of(), walked(2.5f));
  }

  @Test
  @DisplayName("a one shot fires its first key on the tick it starts and never again")
  void oneShot() {
    final Map<EnemyClip, Integer> dying = Map.of(EnemyClip.DEATH, 0);
    assertEquals(List.of(EnemyCue.COIN_SCATTER), player.tick(dying, 0.0f, STRIDE));
    assertEquals(List.of(), player.tick(Map.of(EnemyClip.DEATH, 40), 0.0f, STRIDE));
  }

  @Test
  @DisplayName("a clip that stopped fires its first key again when it restarts")
  void restarting() {
    final Map<EnemyClip, Integer> dying = Map.of(EnemyClip.DEATH, 0);
    player.tick(dying, 0.0f, STRIDE);
    player.tick(Map.of(), 0.0f, STRIDE);
    assertEquals(List.of(EnemyCue.COIN_SCATTER), player.tick(dying, 0.0f, STRIDE));
  }

  @Test
  @DisplayName("a clip with no track fires nothing")
  void noTrack() {
    assertEquals(List.of(), player.tick(Map.of(EnemyClip.IDLE, 5), 0.0f, STRIDE));
  }
}
