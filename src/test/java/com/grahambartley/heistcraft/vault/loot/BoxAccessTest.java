package com.grahambartley.heistcraft.vault.loot;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.stream.Stream;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

class BoxAccessTest {

  private static BoxAccess.Viewer viewer(
      final boolean rolled,
      final boolean exempt,
      final boolean retired,
      final boolean share,
      final boolean run,
      final boolean clean) {
    return new BoxAccess.Viewer(rolled, exempt, retired, share, run, clean, false);
  }

  private static BoxAccess.Viewer atAlarm(final boolean rolled, final boolean exempt) {
    return new BoxAccess.Viewer(rolled, exempt, false, false, false, false, true);
  }

  static Stream<Arguments> cases() {
    return Stream.of(
        Arguments.of(
            viewer(false, false, false, false, false, false),
            DepositBoxKind.ORDINARY,
            BoxAccess.OPEN),
        Arguments.of(
            viewer(true, false, true, true, false, false), DepositBoxKind.ORDINARY, BoxAccess.OPEN),
        Arguments.of(
            viewer(false, false, true, false, false, false),
            DepositBoxKind.ORDINARY,
            BoxAccess.EMPTY_SHELL),
        Arguments.of(
            viewer(false, false, false, true, false, false),
            DepositBoxKind.TOP,
            BoxAccess.SHARE_SPENT),
        Arguments.of(
            viewer(false, false, false, true, true, false),
            DepositBoxKind.ORDINARY,
            BoxAccess.OPEN),
        Arguments.of(
            viewer(false, false, false, true, true, false),
            DepositBoxKind.BONUS,
            BoxAccess.NEEDS_CLEAN_RUN),
        Arguments.of(
            viewer(false, false, false, true, true, true), DepositBoxKind.BONUS, BoxAccess.OPEN),
        Arguments.of(
            viewer(false, true, false, false, false, false), DepositBoxKind.BONUS, BoxAccess.OPEN),
        Arguments.of(
            viewer(false, false, false, false, false, false),
            DepositBoxKind.LOCKER,
            BoxAccess.LOCKER_SHUT),
        Arguments.of(
            viewer(true, false, false, false, false, false),
            DepositBoxKind.LOCKER,
            BoxAccess.LOCKER_SHUT),
        Arguments.of(atAlarm(false, false), DepositBoxKind.LOCKER, BoxAccess.OPEN),
        Arguments.of(atAlarm(true, false), DepositBoxKind.LOCKER, BoxAccess.OPEN),
        Arguments.of(
            viewer(false, true, false, false, false, false), DepositBoxKind.LOCKER, BoxAccess.OPEN),
        Arguments.of(atAlarm(false, false), DepositBoxKind.ORDINARY, BoxAccess.OPEN));
  }

  @ParameterizedTest
  @MethodSource("cases")
  void decidesWhoSeesABox(
      final BoxAccess.Viewer viewer, final DepositBoxKind kind, final BoxAccess expected) {
    assertEquals(expected, BoxAccess.judge(viewer, kind));
  }
}
