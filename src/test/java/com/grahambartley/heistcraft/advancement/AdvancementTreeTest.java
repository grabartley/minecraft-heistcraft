package com.grahambartley.heistcraft.advancement;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.grahambartley.heistcraft.MinecraftBootstrapExtension;
import com.grahambartley.heistcraft.registry.DoorDefinition;
import com.grahambartley.heistcraft.registry.ModDoors;
import java.io.IOException;
import java.io.Reader;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MinecraftBootstrapExtension.class)
class AdvancementTreeTest {

  private static final Path ADVANCEMENTS =
      Path.of("src/main/resources/data/heistcraft/advancement");
  private static final int LONGEST_CHAIN = 3;
  private static final int FEWEST_BRANCHES = 9;
  private static final Set<String> HIDDEN =
      Set.of(
          "did_you_try_the_key",
          "nothing_to_see_here",
          "snap_decision",
          "nice_try",
          "ding_dong_ditch",
          "mind_the_gap",
          "security_theatre",
          "casing_the_joint",
          "smooth_criminal",
          "loud_and_proud",
          "bank_job",
          "swim_for_it",
          "the_floor_is_lava",
          "quiet_as_a_mouse",
          "tax_evasion",
          "home_sweet_vault",
          "tricks_of_the_trade",
          "master_of_the_craft");

  private static final Map<String, JsonObject> TREE = new TreeMap<>();

  @BeforeAll
  static void read() throws IOException {
    try (Stream<Path> files = Files.list(ADVANCEMENTS)) {
      for (final Path file : files.filter(path -> path.toString().endsWith(".json")).toList()) {
        try (Reader reader = Files.newBufferedReader(file)) {
          TREE.put(
              file.getFileName().toString().replace(".json", ""),
              JsonParser.parseReader(reader).getAsJsonObject());
        }
      }
    }
  }

  private static String parentOf(final String name) {
    return TREE.get(name).get("parent").getAsString().replace("heistcraft:", "");
  }

  private static int stepsFromTheRoot(final String name) {
    return name.equals("root") ? 0 : 1 + stepsFromTheRoot(parentOf(name));
  }

  private static JsonObject displayOf(final String name) {
    return TREE.get(name).getAsJsonObject("display");
  }

  @Test
  @DisplayName("no chain runs past three steps from the root")
  void noChainRunsPastThreeSteps() {
    for (final String name : TREE.keySet()) {
      assertTrue(stepsFromTheRoot(name) <= LONGEST_CHAIN, name + " sits too deep in the tree");
    }
  }

  @Test
  @DisplayName("at least nine branches start from the root")
  void atLeastNineBranchesStartFromTheRoot() {
    final long branches =
        TREE.keySet().stream().filter(name -> stepsFromTheRoot(name) == 1).count();

    assertTrue(branches >= FEWEST_BRANCHES, "Only " + branches + " branches");
  }

  @Test
  @DisplayName("the vault branch hangs from Casing The Joint")
  void theVaultBranchHangsFromCasingTheJoint() {
    assertEquals("root", parentOf("casing_the_joint"));
    for (final String name :
        List.of(
            "smooth_criminal",
            "loud_and_proud",
            "bank_job",
            "swim_for_it",
            "the_floor_is_lava",
            "quiet_as_a_mouse",
            "tax_evasion",
            "home_sweet_vault",
            "tricks_of_the_trade",
            "master_of_the_craft")) {
      assertEquals("casing_the_joint", parentOf(name), name);
    }
  }

  @Test
  @DisplayName("only the secret advancements are hidden")
  void onlyTheSecretOnesAreHidden() {
    final Set<String> hidden =
        TREE.keySet().stream()
            .filter(
                name ->
                    displayOf(name).has("hidden") && displayOf(name).get("hidden").getAsBoolean())
            .collect(Collectors.toSet());

    assertEquals(HIDDEN, hidden);
  }

  @Test
  @DisplayName("the root is silent and carries the blueprint background")
  void theRootIsSilentAndCarriesTheBackground() {
    final JsonObject root = displayOf("root");

    assertFalse(root.get("show_toast").getAsBoolean());
    assertFalse(root.get("announce_to_chat").getAsBoolean());
    assertEquals(
        "heistcraft:textures/gui/advancements/backgrounds/locksmith_blueprint.png",
        root.get("background").getAsString());
  }

  @Test
  @DisplayName("every icon is one of the mod's own items")
  void everyIconIsOneOfTheModsOwnItems() {
    for (final String name : TREE.keySet()) {
      final String icon = displayOf(name).getAsJsonObject("icon").get("id").getAsString();
      assertTrue(icon.startsWith("heistcraft:"), name + " shows " + icon);
    }
  }

  @Test
  @DisplayName("no file grants a reward, because the settings decide the experience")
  void rewardsAreLeftToTheSettings() {
    for (final Map.Entry<String, JsonObject> advancement : TREE.entrySet()) {
      assertFalse(advancement.getValue().has("rewards"), advancement.getKey());
    }
  }

  @Test
  @DisplayName("Door Hoarder is a challenge that asks for every door style as its own step")
  void doorHoarderAsksForEveryStyle() {
    final JsonObject hoarder = TREE.get("door_hoarder");
    final Set<String> styles =
        ModDoors.DEFINITIONS.stream().map(DoorDefinition::name).collect(Collectors.toSet());

    assertEquals("challenge", displayOf("door_hoarder").get("frame").getAsString());
    assertEquals(styles, hoarder.getAsJsonObject("criteria").keySet());
    assertEquals(styles.size(), hoarder.getAsJsonArray("requirements").size());
  }
}
