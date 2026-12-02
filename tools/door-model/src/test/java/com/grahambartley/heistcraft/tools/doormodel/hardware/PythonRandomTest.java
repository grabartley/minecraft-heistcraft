package com.grahambartley.heistcraft.tools.doormodel.hardware;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.IntStream;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

class PythonRandomTest {

  @Test
  void randomMatchesCpythonForSeedSeven() {
    final PythonRandom rng = new PythonRandom(7);
    final List<Double> values = IntStream.range(0, 5).mapToObj(i -> rng.random()).toList();
    assertEquals(
        List.of(
            0.32383276483316237,
            0.15084917392450192,
            0.6509344730398537,
            0.07243628666754276,
            0.5358820043066892),
        values);
  }

  @Test
  void keepsMatchingCpythonAfterTheStateIsTwisted() {
    final PythonRandom rng = new PythonRandom(7);
    for (int i = 0; i < 700; i++) {
      rng.random();
    }
    assertEquals(0.33805157034346633, rng.random());
  }

  @ParameterizedTest
  @CsvSource({
    "0, 0.8444218515250481",
    "-7, 0.32383276483316237",
    "1099511627781, 0.5043802970418443"
  })
  void seedsLikeCpython(final long seed, final double first) {
    assertEquals(first, new PythonRandom(seed).random());
  }

  @ParameterizedTest
  @CsvSource({"0, 3255389356", "1099511627781, 1153647273"})
  void getrandbitsAfterOneRandomMatchesCpython(final long seed, final long bits) {
    final PythonRandom rng = new PythonRandom(seed);
    rng.random();
    assertEquals(bits, Integer.toUnsignedLong(rng.getrandbits(32)));
  }

  @Test
  void getrandbitsTakesTheTopBitsOfEachWord() {
    final PythonRandom rng = new PythonRandom(7);
    final List<Long> values = new ArrayList<>();
    for (final int k : new int[] {1, 8, 16, 31, 32}) {
      values.add(Integer.toUnsignedLong(rng.getrandbits(k)));
    }
    assertEquals(List.of(0L, 242L, 9886L, 847876999L, 2795742288L), values);
  }

  @ParameterizedTest
  @ValueSource(ints = {0, -1, 33})
  void getrandbitsRejectsWidthsOutsideOneToThirtyTwo(final int k) {
    final PythonRandom rng = new PythonRandom(7);
    assertThrows(IllegalArgumentException.class, () -> rng.getrandbits(k));
  }

  @Test
  void randbelowMatchesCpython() {
    final PythonRandom rng = new PythonRandom(7);
    final List<Integer> values = new ArrayList<>();
    for (final int n : new int[] {1, 2, 5, 10, 1000}) {
      values.add(rng.randbelow(n));
    }
    assertEquals(List.of(0, 0, 3, 0, 74), values);
  }

  @Test
  void choiceMatchesCpython() {
    final PythonRandom rng = new PythonRandom(7);
    final List<String> items = List.of("a", "b", "c", "d", "e");
    final StringBuilder picks = new StringBuilder();
    for (int i = 0; i < 10; i++) {
      picks.append(rng.choice(items));
    }
    assertEquals("cbdaaeacea", picks.toString());
  }

  @Test
  void choiceOfNothingFails() {
    final PythonRandom rng = new PythonRandom(7);
    assertThrows(IllegalArgumentException.class, () -> rng.choice(List.of()));
  }
}
