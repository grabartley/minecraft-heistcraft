package com.grahambartley.heistcraft.vault.enemy;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.grahambartley.heistcraft.vault.body.BodyState;
import java.util.EnumSet;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.MethodSource;

class ClipChooserTest {

  private static final Optional<EnemyClip> GESTURE = Optional.of(EnemyClip.IDLE_ONE);

  private static EnemyCues cues(
      final boolean dead,
      final boolean hurt,
      final boolean windingUp,
      final boolean acting,
      final boolean running,
      final boolean moving) {
    return new EnemyCues(
        dead ? BodyState.DEAD : BodyState.UP,
        false,
        hurt,
        windingUp,
        acting,
        false,
        false,
        running,
        moving);
  }

  static Stream<Arguments> cases() {
    return Stream.of(
        Arguments.of(
            cues(false, false, false, false, false, false),
            EnumSet.of(EnemyClip.IDLE, EnemyClip.IDLE_ONE)),
        Arguments.of(cues(false, false, false, false, false, true), EnumSet.of(EnemyClip.WALK)),
        Arguments.of(cues(false, false, false, false, true, true), EnumSet.of(EnemyClip.RUN)),
        Arguments.of(
            cues(false, false, true, false, false, false),
            EnumSet.of(EnemyClip.IDLE, EnemyClip.WINDUP)),
        Arguments.of(
            cues(false, false, true, true, false, false),
            EnumSet.of(EnemyClip.IDLE, EnemyClip.ACTION)),
        Arguments.of(
            cues(false, true, false, false, false, true),
            EnumSet.of(EnemyClip.WALK, EnemyClip.HIT)),
        Arguments.of(cues(true, true, true, true, true, true), EnumSet.of(EnemyClip.DEATH)));
  }

  @ParameterizedTest
  @MethodSource("cases")
  void cuesPickTheClips(final EnemyCues cues, final Set<EnemyClip> expected) {
    assertEquals(expected, ClipChooser.playing(cues, GESTURE));
  }

  @Test
  void aPickedPocketIsFeltWhileHeWalks() {
    final EnemyCues cues =
        new EnemyCues(BodyState.UP, false, false, false, false, false, true, false, true);
    assertEquals(
        EnumSet.of(EnemyClip.WALK, EnemyClip.PICKPOCKETED), ClipChooser.playing(cues, GESTURE));
  }

  @ParameterizedTest
  @CsvSource({
    "ASLEEP,false,SLEEPING",
    "KNOCKED_OUT,false,KNOCKED_OUT",
    "DEAD,false,DEATH",
    "ASLEEP,true,CARRIED",
    "KNOCKED_OUT,true,CARRIED",
    "DEAD,true,CARRIED"
  })
  void aBodyLiesAsItFellUnlessCarried(
      final BodyState body, final boolean carried, final EnemyClip expected) {
    final EnemyCues cues = new EnemyCues(body, carried, true, true, true, true, true, true, true);
    assertEquals(EnumSet.of(expected), ClipChooser.playing(cues, GESTURE));
  }
}
