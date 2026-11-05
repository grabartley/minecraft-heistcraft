package com.grahambartley.moredoors.tools.doormodel.hatch;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.grahambartley.moredoors.tools.common.JsonReader;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class HatchSlicerTest {

  private static final String PARTICLE = "minecraft:block/oak_planks";
  private static final String EMPTY_CELL =
      "1090246a51316cbedb8cc586be414b105b3baaf3edc98fdebbee43983c95a6d6";

  @TempDir Path assets;

  private Map<String, String> hashes() throws IOException, NoSuchAlgorithmException {
    final Map<String, String> hashes = new TreeMap<>();
    try (Stream<Path> files = Files.walk(assets)) {
      for (final Path file : files.filter(Files::isRegularFile).toList()) {
        hashes.put(
            assets.relativize(file).toString(),
            HexFormat.of()
                .formatHex(MessageDigest.getInstance("SHA-256").digest(Files.readAllBytes(file))));
      }
    }
    return hashes;
  }

  @Test
  void writesTheSameFilesAsThePythonSlicer() throws IOException, NoSuchAlgorithmException {
    assertEquals(
        17,
        HatchSlicer.slice("oak_hatch", HatchFixture.project(HatchFixture.ALL), assets, PARTICLE));
    final Map<String, String> expected = new TreeMap<>();
    expected.put(
        "blockstates/oak_hatch.json",
        "08526d0de34f65e2743d7980023d4362a32f275e0306956d8f4b5f86aa989b3e");
    expected.put(
        "models/block/oak_hatch_first_first.json",
        "01bb544421ff8253c098d22f3804f8edec139018cdf3d907e0d6c1c03060ce88");
    expected.put(
        "models/block/oak_hatch_first_inner.json",
        "92d464e17e6a3858b4668b4d642b1d7cb9d3a583134276f676114a5bd09f37c3");
    expected.put(
        "models/block/oak_hatch_first_last.json",
        "c9ff93a4d8783a8e28ddde784d669a8261c0cedcd2e79433b7209d448e3dd45e");
    expected.put(
        "models/block/oak_hatch_first_only.json",
        "a330214a95e34626f3e91b314ebbabd82e715d15b07c651074d9d9b07d0da33d");
    expected.put(
        "models/block/oak_hatch_hinge.json",
        "63bf14f415b65774795c3dce214dae1a5f69052c83629510ce3c5f3850efc586");
    expected.put(
        "models/block/oak_hatch_inner_first.json",
        "6fa2f7cb14b5036ff864aa01ede3be482b37a7078eabec8a0438c457acccbed3");
    expected.put(
        "models/block/oak_hatch_inner_inner.json",
        "d77cdef2556093242c0faaf5f636ff8b78311a16cacff83aa4f844de61e0a96b");
    expected.put(
        "models/block/oak_hatch_inner_last.json",
        "605ac2a95f04b2a63a2f3a3ee8caea3781744b9e148195b46e1bbbc9d2087559");
    expected.put(
        "models/block/oak_hatch_inner_only.json",
        "7f07d3efe05b4453962b1df2aad7856c7ee1216790e312d5a7b6120c358399b6");
    expected.put(
        "models/block/oak_hatch_item.json",
        "e6a9a83417d05be321bc1c36953d19b1918f18c72d5643d466339de6a970a394");
    expected.put(
        "models/block/oak_hatch_last_first.json",
        "bcec734bd209b6574a556c9d4b30669ca986ef895e89f28b82eeb8d1f5a59056");
    expected.put(
        "models/block/oak_hatch_last_inner.json",
        "31817a80d25123f50a784f32e9ba403b552bc59ae32dd868b6ae646d97cc2390");
    expected.put(
        "models/block/oak_hatch_last_last.json",
        "bf5e3a63fc815c00413d6f361ed454f4c6044b8bbad6f1c4a13a3cc183716399");
    expected.put("models/block/oak_hatch_last_only.json", EMPTY_CELL);
    expected.put("models/block/oak_hatch_only_first.json", EMPTY_CELL);
    expected.put("models/block/oak_hatch_only_inner.json", EMPTY_CELL);
    expected.put("models/block/oak_hatch_only_last.json", EMPTY_CELL);
    expected.put(
        "models/block/oak_hatch_only_only.json",
        "081bd6c14b93f59efa88d084cc1b835c95eb64b75f1435a174bdcb83209af207");
    expected.put(
        "models/block/mechanism/oak_hatch_handle.json",
        "20a5e25dcc4feaa464e41e8d48a8d852226277713005fcd8fe1bc7b54a22ea14");
    expected.put(
        "models/item/oak_hatch.json",
        "2ac3d0b4ebea20a2c11b13f6aadb6b33211f244aeb87016785feaf6ddb76c56e");
    assertEquals(expected, hashes());
  }

  @Test
  void writesAnEmptyCellAsAModelWithNoElements() throws IOException {
    HatchSlicer.slice("oak_hatch", HatchFixture.project(HatchFixture.ALL), assets, PARTICLE);
    assertEquals(
        "{\"ambientocclusion\":false,\"textures\":{\"particle\":\"minecraft:block/oak_planks\"},"
            + "\"elements\":[]}\n",
        Files.readString(assets.resolve("models/block/oak_hatch_only_first.json")));
  }

  @Test
  void pointsTheItemAtItsOwnModelWithTheHatchDisplay() {
    HatchSlicer.slice("oak_hatch", HatchFixture.project(HatchFixture.ALL), assets, PARTICLE);
    final Map<String, Object> item =
        JsonReader.object(assets.resolve("models/item/oak_hatch.json"));
    assertEquals("more-doors:block/oak_hatch_item", item.get("parent"));
    assertEquals(HatchDisplay.DISPLAY, item.get("display"));
  }

  @Test
  void skipsTheHandleModelWhenNoCubeIsTaggedAsAHandle() {
    final List<String> cubes =
        List.of(HatchFixture.PANEL, HatchFixture.SOLO, HatchFixture.RAIL, HatchFixture.ITEM);
    assertEquals(17, HatchSlicer.slice("oak_hatch", HatchFixture.project(cubes), assets, PARTICLE));
    assertFalse(Files.exists(assets.resolve("models/block/mechanism")));
    assertTrue(Files.exists(assets.resolve("models/block/oak_hatch_hinge.json")));
  }

  @Test
  void writesAnEmptyHingeWhenNoCubeIsTaggedAsARail() throws IOException {
    HatchSlicer.slice(
        "oak_hatch", HatchFixture.project(List.of(HatchFixture.PANEL)), assets, PARTICLE);
    assertEquals(
        "{\"ambientocclusion\":false,\"textures\":{\"particle\":\"minecraft:block/oak_planks\"},"
            + "\"elements\":[]}\n",
        Files.readString(assets.resolve("models/block/oak_hatch_hinge.json")));
  }
}
