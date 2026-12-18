package com.grahambartley.heistcraft.tools.doormodel.cli;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.grahambartley.heistcraft.tools.doormodel.preview.DoorLineup;
import com.grahambartley.heistcraft.tools.doormodel.preview.ModelSwap;
import com.grahambartley.heistcraft.tools.doormodel.preview.Opening;
import com.grahambartley.heistcraft.tools.doormodel.preview.Size;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

class PreviewArgsTest {

  private static String failure(final Runnable call) {
    return assertThrows(UsageException.class, call::run).getMessage();
  }

  private static Args with(final String key, final String value) {
    return Args.parse("previewDoor", "--" + key, value);
  }

  @Test
  void sizesReadsEachWidthByHeight() {
    assertEquals(
        List.of(new Size(1, 2), new Size(3, 3)),
        PreviewArgs.sizes(with("sizes", "1x2, 3x3"), "sizes", "1x1"));
  }

  @Test
  void sizesFallsBackWhenNotGiven() {
    assertEquals(
        List.of(new Size(2, 2), new Size(4, 5)),
        PreviewArgs.sizes(Args.parse("x"), "sizes", "2x2,4x5"));
  }

  @ParameterizedTest
  @ValueSource(strings = {"2", "2x", "ax3", "2x3x4", "0x2", "2x0", "-1x2", "1x2,"})
  void sizesRejectsAnythingButPositiveSizes(final String text) {
    assertEquals(
        "-Psizes takes sizes such as -Psizes=1x2,3x3, not " + text,
        failure(() -> PreviewArgs.sizes(with("sizes", text), "sizes", "1x2,3x3")));
  }

  @Test
  void sizeTakesExactlyOneSize() {
    assertEquals(new Size(2, 3), PreviewArgs.size(with("size", "2x3"), "size", "1x2"));
    assertEquals(
        "-Psize takes one size such as -Psize=1x2, not 2x3,1x2",
        failure(() -> PreviewArgs.size(with("size", "2x3,1x2"), "size", "1x2")));
    assertEquals(
        "-Psize takes one size such as -Psize=1x2, not 0x2",
        failure(() -> PreviewArgs.size(with("size", "0x2"), "size", "1x2")));
  }

  @ParameterizedTest
  @CsvSource({"false, CLOSED", "true, OPEN"})
  void openingReadsTrueOrFalse(final String value, final Opening expected) {
    assertEquals(expected, PreviewArgs.opening(with("open", value), "barn_door", List.of()));
  }

  @Test
  void openingDefaultsToClosed() {
    assertEquals(Opening.CLOSED, PreviewArgs.opening(Args.parse("x"), "barn_door", List.of()));
  }

  @Test
  void upperIsOnlyForTheDutchDoor() {
    assertEquals(
        Opening.UPPER, PreviewArgs.opening(with("open", "upper"), "dutch_door", List.of()));
    assertEquals(
        "-Popen=upper is for dutch_door only.",
        failure(() -> PreviewArgs.opening(with("open", "upper"), "barn_door", List.of())));
  }

  @Test
  void upperNeedsADutchDoorAtLeastTwoBlocksTall() {
    assertEquals(
        Opening.UPPER,
        PreviewArgs.opening(with("open", "upper"), "dutch_door", List.of(new Size(3, 2))));
    assertEquals(
        "-Popen=upper needs a dutch_door at least two blocks tall.",
        failure(
            () ->
                PreviewArgs.opening(
                    with("open", "upper"), "dutch_door", List.of(new Size(3, 2), new Size(1, 1)))));
  }

  @Test
  void openingRejectsOtherWords() {
    assertEquals(
        "-Popen takes true, false or upper, not half",
        failure(() -> PreviewArgs.opening(with("open", "half"), "dutch_door", List.of())));
  }

  @Test
  void dyesAreEmptyWhenNotGiven() {
    assertEquals(List.of(), PreviewArgs.dyes(Args.parse("x"), "barn_door", 3));
  }

  @Test
  void dyesReadOnePerSize() {
    assertEquals(
        List.of("red", "undyed", "light_blue"),
        PreviewArgs.dyes(with("dyes", "red,undyed,light_blue"), "stained_glass_door", 3));
  }

  @Test
  void dyesAreOnlyForTheStainedGlassDoor() {
    assertEquals(
        "-Pdyes is for stained_glass_door only.",
        failure(() -> PreviewArgs.dyes(with("dyes", "red"), "glass_door", 1)));
  }

  @Test
  void dyesRejectAnUnknownDye() {
    assertEquals(
        "-Pdyes takes dyes from [undyed, white, orange, magenta, light_blue, yellow, lime, pink,"
            + " gray, light_gray, cyan, purple, blue, brown, green, red, black], not teal",
        failure(() -> PreviewArgs.dyes(with("dyes", "red,teal"), "stained_glass_door", 2)));
  }

  @Test
  void aBareDyesOptionIsAnUnknownDye() {
    final String message =
        failure(() -> PreviewArgs.dyes(Args.parse("x", "--dyes"), "stained_glass_door", 1));
    assertEquals(", not true", message.substring(message.lastIndexOf(", not")));
  }

  @Test
  void dyesMustMatchTheSizeCount() {
    assertEquals(
        "-Pdyes takes one dye per size: 3 sizes but 2 dyes.",
        failure(() -> PreviewArgs.dyes(with("dyes", "red,blue"), "stained_glass_door", 3)));
  }

  @Test
  void tintIsEmptyWhenNotGiven() {
    assertTrue(PreviewArgs.tint(Args.parse("x")).isEmpty());
  }

  @Test
  void tintReadsRedGreenBlue() {
    assertArrayEquals(
        new int[] {200, 60, 60}, PreviewArgs.tint(with("tint", "200, 60,60")).orElseThrow());
    assertArrayEquals(
        new int[] {0, 255, 0}, PreviewArgs.tint(with("tint", "0,255,0")).orElseThrow());
  }

  @ParameterizedTest
  @ValueSource(strings = {"200,60", "200,60,60,1", "256,0,0", "-1,0,0", "red,0,0", "1,,2"})
  void tintRejectsAnythingButThreeChannels(final String text) {
    assertEquals(
        "-Ptint takes red,green,blue from 0 to 255, such as -Ptint=200,60,60, not " + text,
        failure(() -> PreviewArgs.tint(with("tint", text))));
  }

  @Test
  void entriesAreEmptyWhenNotGiven() {
    assertEquals(List.of(), PreviewArgs.entries(Args.parse("x")));
  }

  @Test
  void entriesReadStylesAndTextureSwaps() {
    assertEquals(
        List.of(
            new DoorLineup.Entry("sandstone_door", ModelSwap.NONE),
            new DoorLineup.Entry(
                "sandstone_door",
                new ModelSwap(
                    null,
                    null,
                    Map.of("minecraft:block/sandstone", "minecraft:block/red_sandstone")))),
        PreviewArgs.entries(
            with("styles", "sandstone_door,sandstone_door=sandstone=red_sandstone")));
  }

  @ParameterizedTest
  @CsvSource({"'a,', ''", "'a, ', ' '", "a=b, a=b", "=b=c, =b=c", "a=b=c=d, a=b=c=d"})
  void entriesRejectABadItem(final String text, final String item) {
    assertEquals(
        "-Pstyles takes styles, each optionally with a texture swap, such as "
            + "-Pstyles=barn_door,sandstone_door=sandstone=red_sandstone, not "
            + item,
        failure(() -> PreviewArgs.entries(with("styles", text))));
  }
}
