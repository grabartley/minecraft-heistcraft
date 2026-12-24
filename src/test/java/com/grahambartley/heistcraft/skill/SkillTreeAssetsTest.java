package com.grahambartley.heistcraft.skill;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.grahambartley.heistcraft.MinecraftBootstrapExtension;
import com.grahambartley.heistcraft.vault.ShippedVaultTypes;
import com.grahambartley.heistcraft.vault.VaultType;
import com.grahambartley.heistcraft.vault.VaultTypes;
import com.grahambartley.shared.skills.api.Power;
import com.grahambartley.shared.skills.api.Skill;
import com.grahambartley.shared.skills.api.SkillBranch;
import com.grahambartley.shared.skills.api.SkillData;
import com.grahambartley.shared.skills.api.SkillRank;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.IntStream;
import java.util.stream.Stream;
import net.minecraft.util.Identifier;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

@ExtendWith(MinecraftBootstrapExtension.class)
class SkillTreeAssetsTest {

  private static final SkillData DATA = ShippedSkills.data();
  private static final Path ASSETS = Path.of("src/main/resources/assets");
  private static final int TICKS = 20;

  @Test
  @DisplayName("the shipped trees break none of the layout rules")
  void noProblems() {
    assertEquals(List.of(), DATA.problems());
  }

  @Test
  @DisplayName("the bands read Ghost, Con, Loud, and all spend the same points")
  void threeTrees() {
    assertEquals(
        List.of("ghost", "con", "loud"),
        DATA.branches().keySet().stream().map(Identifier::getPath).toList());
    DATA.trees()
        .values()
        .forEach(
            tree -> {
              assertEquals(ShippedSkills.id("tricks"), tree.pool());
              assertTrue(tree.condition().isEmpty());
            });
  }

  @ParameterizedTest
  @ValueSource(strings = {"ghost", "con", "loud"})
  @DisplayName("each tree has 10 skills and costs 30 points to fill")
  void costsThirty(final String tree) {
    final List<Skill> skills =
        DATA.skills().values().stream()
            .filter(skill -> skill.branch().equals(ShippedSkills.id(tree)))
            .toList();
    assertEquals(10, skills.size());
    assertEquals(
        30,
        skills.stream().flatMap(skill -> skill.ranks().stream()).mapToInt(SkillRank::cost).sum());
  }

  @ParameterizedTest
  @CsvSource(
      delimiter = ';',
      value = {
        "ghost/light_feet; 1 1 2; ; -1",
        "ghost/low_profile; 1 1 2; ghost/light_feet; -1",
        "ghost/soft_touch; 1 1 2; ghost/light_feet; -1",
        "ghost/whistle; 2; ghost/light_feet; 15",
        "ghost/quick_crouch; 1 1; ghost/low_profile; -1",
        "ghost/listen; 2; ghost/low_profile; 45",
        "ghost/slip_away; 2; ghost/low_profile; 60",
        "ghost/dead_weight; 1 2; ghost/whistle; -1",
        "ghost/blind_spot; 4; ghost/slip_away ghost/dead_weight; 300",
        "ghost/long_night; 3; ghost/blind_spot; -1",
        "con/straight_face; 1 1 2; ; -1",
        "con/easy_stride; 1 1; con/straight_face; -1",
        "con/light_fingers; 1 1 2; con/straight_face; -1",
        "con/smooth_talk; 2; con/straight_face; 45",
        "con/grease_a_palm; 2; con/light_fingers; 60",
        "con/belongs_here; 2 2; con/easy_stride; -1",
        "con/give_an_order; 2; con/smooth_talk; 45",
        "con/quick_change; 3; con/give_an_order; 0",
        "con/surprise_inspection; 4; con/belongs_here con/quick_change; 300",
        "con/nothing_to_see; 3; con/surprise_inspection; -1",
        "loud/grit; 1 1 2; ; -1",
        "loud/fast_hands; 1 1 2; loud/grit; -1",
        "loud/kick_it_in; 2; loud/grit; 15",
        "loud/heavy_lifter; 1 2; loud/grit; -1",
        "loud/adrenaline; 2; loud/grit; 45",
        "loud/drill_hand; 1 1 2; loud/kick_it_in; -1",
        "loud/first_through_the_door; 2; loud/kick_it_in; -1",
        "loud/heads_down; 2; loud/fast_hands; 60",
        "loud/showdown; 4; loud/heads_down loud/first_through_the_door; 300",
        "loud/last_one_standing; 3; loud/showdown; -1"
      })
  @DisplayName("each skill has its costs, its needs and its cooldown")
  void skill(final String id, final String costs, final String needs, final int cooldown) {
    final Skill skill = DATA.skill(ShippedSkills.id(id)).orElseThrow();
    assertEquals(
        words(costs).map(Integer::valueOf).toList(),
        skill.ranks().stream().map(SkillRank::cost).toList());
    assertEquals(
        words(needs).map(ShippedSkills::id).collect(Collectors.toSet()),
        Set.copyOf(skill.requires()));
    assertEquals(cooldown, skill.power().map(Power::cooldownTicks).map(t -> t / TICKS).orElse(-1));
  }

  @Test
  @DisplayName("every icon and emblem is a file of its own")
  void iconsExist() {
    final List<Identifier> icons =
        Stream.concat(
                DATA.skills().values().stream().map(Skill::icon),
                DATA.branches().values().stream().map(SkillBranch::emblem).flatMap(o -> o.stream()))
            .toList();
    assertEquals(33, Set.copyOf(icons).size());
    icons.forEach(
        icon ->
            assertTrue(
                Files.exists(ASSETS.resolve(icon.getNamespace()).resolve(icon.getPath())),
                icon + " is missing"));
  }

  @Test
  @DisplayName("one Waystation pays the first point")
  void firstPoint() {
    assertEquals(
        ShippedVaultTypes.of(VaultTypes.key("waystation")).skillExperience(),
        HeistSkills.CURVE.cost(0));
  }

  @ParameterizedTest
  @CsvSource({"0, 200", "1, 202", "2, 204", "29, 267", "89, 485"})
  @DisplayName("each point costs 1% more than the one before")
  void pointCosts(final int pointsEarned, final int cost) {
    assertEquals(cost, HeistSkills.CURVE.cost(pointsEarned));
  }

  @ParameterizedTest
  @CsvSource({"30, 14", "90, 56"})
  @DisplayName("about 14 average heists fill one tree, and about 56 fill all three")
  void heistsToFill(final int points, final double heists) {
    final double average =
        ShippedVaultTypes.all().values().stream()
            .mapToInt(VaultType::skillExperience)
            .average()
            .orElseThrow();
    final int experience = IntStream.range(0, points).map(HeistSkills.CURVE::cost).sum();
    assertEquals(heists, experience / average, 1.0);
  }

  private static Stream<String> words(final String text) {
    return text == null ? Stream.empty() : Stream.of(text.split(" "));
  }
}
