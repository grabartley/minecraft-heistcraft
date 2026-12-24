package com.grahambartley.heistcraft.gunsmith;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

class RoundTest {

  private static final Path AMMO = Path.of("src/main/resources/data/heistcraft/gun_ammo");

  @Test
  @DisplayName("each kind of round has one standard round, listed first")
  void oneStandardPerKind() {
    assertEquals(Round.PISTOL, Round.of(RoundKind.PISTOL).get(0));
    assertEquals(Round.RIFLE, Round.of(RoundKind.RIFLE).get(0));
    assertEquals(Round.SHELL, Round.of(RoundKind.SHELL).get(0));
    assertEquals(Round.SLEEP_DART, Round.of(RoundKind.DART).get(0));
    for (final RoundKind kind : RoundKind.values()) {
      final long expected = kind == RoundKind.GAS ? 0 : 1;
      assertEquals(expected, Round.of(kind).stream().filter(Round::standard).count());
    }
  }

  @Test
  @DisplayName("the PRD's variants exist for each kind of round")
  void variantsPerKind() {
    assertEquals(
        List.of(
            Round.PISTOL,
            Round.SUBSONIC_PISTOL,
            Round.HOLLOW_POINT_PISTOL,
            Round.RUBBER_PISTOL,
            Round.SILVER_PISTOL),
        Round.of(RoundKind.PISTOL));
    assertEquals(6, Round.of(RoundKind.RIFLE).size());
    assertEquals(
        List.of(Round.SHELL, Round.RUBBER_SHELL, Round.BREACHING_SHELL, Round.SILVER_SHELL),
        Round.of(RoundKind.SHELL));
    assertEquals(List.of(Round.SLEEP_DART), Round.of(RoundKind.DART));
    assertEquals(List.of(Round.JAMMER_DART), Round.of(RoundKind.JAMMER_DART));
    assertEquals(List.of(Round.NET), Round.of(RoundKind.NET));
    assertEquals(List.of(Round.HARPOON), Round.of(RoundKind.HARPOON));
    assertEquals(List.of(Round.PAINT_PELLET), Round.of(RoundKind.PAINT));
    assertEquals(List.of(Round.FLARE), Round.of(RoundKind.FLARE));
  }

  @Test
  @DisplayName("the gas launcher has no round of its own, since it throws sleep gas grenades")
  void gasHasNoRound() {
    assertEquals(List.of(), Round.of(RoundKind.GAS));
  }

  @ParameterizedTest
  @EnumSource(Round.class)
  @DisplayName("exactly the silver rounds are silver, and their name says so")
  void silver(final Round round) {
    assertEquals(round.id().startsWith("silver_"), round.silver());
  }

  @ParameterizedTest
  @EnumSource(Round.class)
  @DisplayName("exactly the hollow points are hollow points, and their name says so")
  void hollowPoint(final Round round) {
    assertEquals(round.id().startsWith("hollow_point_"), round.hollowPoint());
  }

  @ParameterizedTest
  @EnumSource(Round.class)
  @DisplayName("every round id ends with its kind's word")
  void ids(final Round round) {
    final String suffix =
        switch (round.kind()) {
          case SHELL -> "_shell";
          case DART, JAMMER_DART -> "_dart";
          case NET -> "net";
          case HARPOON -> "harpoon";
          case PAINT -> "_pellet";
          case FLARE -> "flare";
          default -> "_round";
        };
    assertTrue(round.id().endsWith(suffix));
  }

  @Test
  @DisplayName("a breaching shell is heard at 80 blocks, whatever gun fires it")
  void breachingShellCarries() throws IOException {
    final String id = Round.BREACHING_SHELL.id();
    final JsonObject ammo =
        JsonParser.parseString(Files.readString(AMMO.resolve(id + ".json"), StandardCharsets.UTF_8))
            .getAsJsonObject();
    assertEquals("heistcraft:" + id, ammo.get("items").getAsString());
    assertEquals(
        80, ammo.getAsJsonObject("changes").getAsJsonObject("heard_at").get("set").getAsInt());
  }
}
