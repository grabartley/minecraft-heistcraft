package com.grahambartley.moredoors.art;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

class PaletteSpriteTest {

  @TempDir Path workspace;

  private static List<Arguments> colourForms() {
    return List.of(
        Arguments.of("# a = FF0000", 0xFFFF0000, "six digit hex is opaque"),
        Arguments.of("# a = #FF0000", 0xFFFF0000, "a leading hash is stripped"),
        Arguments.of("# a = FF0000 warm red", 0xFFFF0000, "a trailing reader note is ignored"),
        Arguments.of("# a = FF000080", 0x80FF0000, "eight digit hex carries its alpha"),
        Arguments.of("# a = 00FF0000", 0x0000FF00, "a zero alpha survives parsing"));
  }

  @ParameterizedTest(name = "{2}")
  @MethodSource("colourForms")
  void paletteValuesParseIntoArgb(String paletteLine, int expected, String form)
      throws IOException {
    PaletteSprite sprite = write(paletteLine, "# canvas = 1", "a");
    assertEquals(expected, sprite.pixelAt(0, 0), form);
  }

  @Test
  void aCanvasDirectiveSetsTheDeclaredSize() throws IOException {
    assertEquals(2, write("# a = FF0000", "# canvas = 2", "aa", "aa").canvas());
  }

  @Test
  void aSourceWithoutACanvasDirectiveDefaultsToSixteen() throws IOException {
    String[] art = blank(16);
    String[] lines = new String[art.length + 1];
    lines[0] = "# a = FF0000";
    System.arraycopy(art, 0, lines, 1, art.length);
    assertEquals(16, write(lines).canvas());
  }

  @Test
  void commentLinesWithoutAnAssignmentAreIgnored() throws IOException {
    PaletteSprite sprite = write("# a note about the art", "# a = FF0000", "# canvas = 1", "a");
    assertEquals(List.of("a"), sprite.rows());
  }

  @Test
  void dotAndSpaceAreTransparentWithoutBeingDeclared() throws IOException {
    PaletteSprite sprite = write("# canvas = 2", "..", "..");
    assertTrue(sprite.declares('.'), "a dot is always transparent");
    assertTrue(sprite.declares(' '), "a space is always transparent");
    assertEquals(PaletteSprite.TRANSPARENT, sprite.pixelAt(0, 0));
  }

  @Test
  void aShortRowIsTransparentPastItsEnd() throws IOException {
    PaletteSprite sprite = write("# a = FF0000", "# canvas = 2", "a", "aa");
    assertEquals(PaletteSprite.TRANSPARENT, sprite.pixelAt(1, 0), "past the end of a short row");
  }

  @Test
  void anUndeclaredCharacterIsNotDeclared() throws IOException {
    assertFalse(write("# a = FF0000", "# canvas = 1", "a").declares('z'));
  }

  @Test
  void aRowCountThatDisagreesWithTheCanvasIsRefused() {
    assertThrows(IllegalArgumentException.class, () -> write("# a = FF0000", "# canvas = 2", "aa"));
  }

  @Test
  void aRowWiderThanTheCanvasIsRefused() {
    assertThrows(IllegalArgumentException.class, () -> write("# a = FF0000", "# canvas = 1", "aa"));
  }

  @Test
  void anUndeclaredCharacterInTheArtIsRefused() {
    assertThrows(IllegalArgumentException.class, () -> write("# a = FF0000", "# canvas = 1", "z"));
  }

  @Test
  void aDoubledHashPrefixIsStripped() throws IOException {
    assertEquals(0xFFFF0000, write("## a = FF0000", "# canvas = 1", "a").pixelAt(0, 0));
  }

  @Test
  void aTabSeparatedReaderNoteIsIgnored() throws IOException {
    assertEquals(0xFFFF0000, write("# a = FF0000\twarm red", "# canvas = 1", "a").pixelAt(0, 0));
  }

  @Test
  void trailingBlankLinesAreNotArtRows() throws IOException {
    assertEquals(1, write("# a = FF0000", "# canvas = 1", "a", "", "  ").rows().size());
  }

  @Test
  void aSpaceAfterTheValuesHashIsStripped() throws IOException {
    assertEquals(0xFFFF0000, write("# a = # FF0000", "# canvas = 1", "a").pixelAt(0, 0));
  }

  @Test
  void aSignedHexValueIsRefusedRatherThanCoerced() {
    assertThrows(IllegalArgumentException.class, () -> write("# a = -FFFFF", "# canvas = 1", "a"));
  }

  @Test
  void aNonPositiveCanvasIsRefused() {
    assertThrows(IllegalArgumentException.class, () -> write("# a = FF0000", "# canvas = 0"));
  }

  @Test
  void aCanvasThatIsNotAWholeNumberIsRefused() {
    assertThrows(IllegalArgumentException.class, () -> write("# a = FF0000", "# canvas = wide"));
  }

  @Test
  void aMultiCharacterPaletteKeyIsRefused() {
    assertThrows(IllegalArgumentException.class, () -> write("# ab = FF0000", "# canvas = 1", "a"));
  }

  @Test
  void aPaletteValueOfTheWrongLengthIsRefused() {
    assertThrows(IllegalArgumentException.class, () -> write("# a = FF00", "# canvas = 1", "a"));
  }

  private static String[] blank(int rows) {
    String[] art = new String[rows];
    java.util.Arrays.fill(art, ".");
    return art;
  }

  private PaletteSprite write(String... lines) throws IOException {
    Path source = workspace.resolve("sample.sprite.txt");
    Files.write(source, List.of(lines), StandardCharsets.UTF_8);
    return PaletteSprite.parse(source);
  }
}
