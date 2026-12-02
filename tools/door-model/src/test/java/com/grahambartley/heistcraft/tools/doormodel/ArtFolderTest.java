package com.grahambartley.heistcraft.tools.doormodel;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.nio.file.Path;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class ArtFolderTest {

  @TempDir Path home;
  private String realHome;

  @BeforeEach
  void pointHomeAtATempFolder() {
    realHome = System.getProperty("user.home");
    System.setProperty("user.home", home.toString());
  }

  @AfterEach
  void restoreHome() {
    System.setProperty("user.home", realHome);
  }

  @Test
  void rootIsTheHeistCraftFolderUnderBlockbenchInHome() {
    assertEquals(home.resolve("blockbench/more_doors"), ArtFolder.root());
  }

  @Test
  void projectIsNamedAfterItsStyleInItsOwnFolder() {
    assertEquals(
        home.resolve("blockbench/more_doors/barn_door/barn_door.bbmodel"),
        ArtFolder.project("barn_door"));
  }

  @Test
  void previewLivesInThePreviewsFolder() {
    assertEquals(
        home.resolve("blockbench/more_doors/previews/lineup.bbmodel"), ArtFolder.preview("lineup"));
  }

  @Test
  void vanillaIsTheUnpackedAssetsFolder() {
    assertEquals(home.resolve("blockbench/more_doors/vanilla/assets"), ArtFolder.vanilla());
  }
}
