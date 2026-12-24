package com.grahambartley.heistcraft.client.render.enemy;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.grahambartley.heistcraft.vault.enemy.EnemyClip;
import java.io.StringReader;
import java.util.List;
import java.util.Map;
import net.minecraft.client.render.entity.animation.Animation;
import net.minecraft.client.render.entity.animation.Keyframe;
import net.minecraft.client.render.entity.animation.Transformation;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

class EnemyClipFileTest {

  private static final float CLOSE = 0.0001f;
  private static final String CLIP =
      """
      {"animations": {
        "walk": {
          "loop": true,
          "animation_length": 1.0,
          "bones": {"whole": {
            "rotation": {
              "0.5": {"post": ["-90", "0", "0"], "lerp_mode": "catmullrom"},
              "0.0": ["0", "0", "0"]
            },
            "position": {"0.0": ["0", "2", "0"]}
          }}
        },
        "death": {
          "loop": "hold_on_last_frame",
          "animation_length": 1.0,
          "bones": {"head": {"rotation": ["0", "45", "0"]}}
        }
      }}
      """;

  private static Map<EnemyClip, Animation> parsed() {
    return EnemyClipFile.parse(new StringReader(CLIP));
  }

  @Test
  void loopingFollowsTheFile() {
    assertTrue(parsed().get(EnemyClip.WALK).looping());
    assertFalse(parsed().get(EnemyClip.DEATH).looping());
  }

  @Test
  void keysAreSortedAndKeepTheirInterpolation() {
    final Keyframe[] keys =
        parsed().get(EnemyClip.WALK).boneAnimations().get("whole").get(0).keyframes();
    assertEquals(0.0f, keys[0].timestamp(), CLOSE);
    assertEquals(0.5f, keys[1].timestamp(), CLOSE);
    assertSame(Transformation.Interpolations.CUBIC, keys[1].interpolation());
    assertEquals((float) -Math.PI / 2.0f, keys[1].target().x(), CLOSE);
  }

  @Test
  void anUpwardMoveBecomesTheGamesNegativeY() {
    final List<Transformation> tracks = parsed().get(EnemyClip.WALK).boneAnimations().get("whole");
    assertEquals(-2.0f, tracks.get(1).keyframes()[0].target().y(), CLOSE);
  }

  @Test
  void aConstantChannelIsOneKey() {
    final Keyframe[] keys =
        parsed().get(EnemyClip.DEATH).boneAnimations().get("head").get(0).keyframes();
    assertEquals(1, keys.length);
    assertEquals((float) Math.PI / 4.0f, keys[0].target().y(), CLOSE);
  }

  @ParameterizedTest
  @ValueSource(strings = {"bailiff", "bellringer"})
  void shippedFilesHaveEveryClipTheEnemyNeeds(final String enemy) {
    final Map<EnemyClip, Animation> clips = EnemyClipFile.read(enemy);
    List.of(
            EnemyClip.IDLE,
            EnemyClip.IDLE_ONE,
            EnemyClip.IDLE_TWO,
            EnemyClip.WALK,
            EnemyClip.ACTION,
            EnemyClip.HIT,
            EnemyClip.DEATH)
        .forEach(clip -> assertTrue(clips.containsKey(clip), clip.clipName()));
  }

  @ParameterizedTest
  @ValueSource(strings = {"turnkey", "bellringer", "clerk", "bailiff", "auditor"})
  void everyGuardCanLieAndBeCarried(final String enemy) {
    final Map<EnemyClip, Animation> clips = EnemyClipFile.read(enemy);
    for (final EnemyClip clip : EnemyClip.values()) {
      if (clip.lies()) {
        assertTrue(clips.containsKey(clip), clip.clipName());
        assertFalse(clips.get(clip).looping(), clip.clipName());
      }
    }
  }

  @ParameterizedTest
  @ValueSource(strings = {"turnkey", "bellringer", "clerk"})
  void everyGuardWithAPocketFeelsItPicked(final String enemy) {
    final Animation clip = EnemyClipFile.read(enemy).get(EnemyClip.PICKPOCKETED);
    assertFalse(clip.looping());
    assertEquals(1.0f, clip.lengthInSeconds(), CLOSE);
  }

  @ParameterizedTest
  @ValueSource(strings = {"bailiff", "bellringer"})
  void aDeathEndsBeforeTheBodyIsRemoved(final String enemy) {
    assertTrue(EnemyClipFile.read(enemy).get(EnemyClip.DEATH).lengthInSeconds() <= 1.0f);
  }

  @Test
  void aMissingFileIsRefused() {
    assertThrows(IllegalStateException.class, () -> EnemyClipFile.read("nobody"));
  }
}
