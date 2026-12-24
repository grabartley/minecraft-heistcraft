package com.grahambartley.heistcraft.skill;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.google.gson.JsonObject;
import com.grahambartley.heistcraft.EnglishText;
import com.grahambartley.heistcraft.MinecraftBootstrapExtension;
import com.grahambartley.shared.skills.api.Power;
import com.grahambartley.shared.skills.api.Skill;
import com.grahambartley.shared.skills.api.SkillData;
import com.grahambartley.shared.skills.api.SkillRank;
import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import net.minecraft.util.Identifier;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

@ExtendWith(MinecraftBootstrapExtension.class)
class SkillNumbersAssetsTest {

  private static final SkillData DATA = ShippedSkills.data();
  private static final String ABSENT = "-";
  private static final int TICKS = 20;

  @ParameterizedTest
  @CsvSource(
      delimiter = ';',
      value = {
        "ghost/light_feet; sprint_heat_cut 0.25 0.5 0.75, safe_fall_blocks 1 2 3",
        "ghost/low_profile; sneak_sight_blocks 7 6 5",
        "ghost/soft_touch; pick_strain_cut 0.1 0.2 0.3",
        "ghost/whistle; whistle_blocks 16, whistle_rest_seconds 60, whistle_look_seconds 5",
        "ghost/quick_crouch; sneak_speed 0.45 0.6",
        "ghost/listen; listen_blocks 20, listen_recent_seconds 2",
        "ghost/slip_away; slip_away_blocks 24, slip_away_awareness 50",
        "ghost/dead_weight; body_carry_speed 0.8 1, body_catch - 1",
        "ghost/blind_spot; blind_spot_sight_blocks 4",
        "ghost/long_night; long_sleep 0.5, ghost_cooldown_cut 0.2",
        "con/straight_face; tell_cut 0.15 0.3 0.45",
        "con/easy_stride; disguise_sprint_tell 5 0",
        "con/light_fingers; pickpocket_seconds 1.6 1.2 0.8, key_impression_seconds 2.5 2 1.5,"
            + " staff_key_always - - 1",
        "con/smooth_talk; smooth_talk_blocks 4, smooth_talk_group_blocks 6, smooth_talk_seconds 20",
        "con/grease_a_palm; grease_blocks 3, grease_price 3, grease_seconds 45",
        "con/belongs_here; guarded_room_tell 4 0",
        "con/give_an_order; order_blocks 8, order_choice_seconds 10, order_spot_blocks 24,"
            + " order_stay_seconds 20",
        "con/quick_change; quick_change_seconds 2",
        "con/surprise_inspection; inspection_blocks 16, inspection_seconds 20",
        "con/nothing_to_see; con_cooldown_cut 0.2",
        "loud/grit; grit_damage_cut 0.1 0.2 0.3",
        "loud/fast_hands; fast_hands_reload_cut 0.1 0.2 0.3, fast_hands_recoil_cut 0.1 0.2 0.3",
        "loud/kick_it_in; kick_blocks 2, kick_reach_blocks 2, kick_damage 4, kick_throw_blocks 3,"
            + " kick_stun_seconds 2",
        "loud/heavy_lifter; heavy_bag_slow 0.05 0, very_heavy_bag_slow 0.15 0.1,"
            + " any_weight_sprint - 1",
        "loud/adrenaline; adrenaline_heal 6, adrenaline_heal_seconds 4, adrenaline_speed_seconds 8",
        "loud/drill_hand; drill_time_cut 0.1 0.2 0.3",
        "loud/first_through_the_door; doorway_seconds 5, doorway_damage 0.25, doorway_aim_cut 0.5",
        "loud/heads_down; duck_blocks 3, duck_seconds 2, duck_rest_seconds 2",
        "loud/showdown; showdown_reload_cut 0.5, showdown_damage_cut 0.25, showdown_extra_seconds 1,"
            + " showdown_most_seconds 20",
        "loud/last_one_standing; last_stand_health 4, last_stand_safe_seconds 2,"
            + " loud_cooldown_cut 0.2"
      })
  @DisplayName("each rank carries the numbers the skill tables give it, and no others")
  void values(final String id, final String numbers) {
    final List<SkillRank> ranks = skill(id).ranks();
    for (int rank = 0; rank < ranks.size(); rank++) {
      assertEquals(expected(numbers, rank), ranks.get(rank).values(), id + " rank " + (rank + 1));
    }
  }

  @ParameterizedTest
  @CsvSource({
    "ghost/listen, 10",
    "ghost/blind_spot, 12",
    "loud/heads_down, 8",
    "loud/showdown, 12",
    "ghost/whistle, 0"
  })
  @DisplayName("a power that lasts says for how long")
  void lasts(final String id, final int seconds) {
    assertEquals(seconds * TICKS, skill(id).power().map(Power::lastTicks).orElseThrow());
  }

  @Test
  @DisplayName("the order's spot must be pointed out in the time the power waits for it")
  void orderChoice() {
    final Skill order = skill("con/give_an_order");
    assertEquals(
        Double.valueOf(order.power().map(Power::choiceTicks).orElseThrow()),
        order.ranks().getFirst().values().get(ShippedSkills.id("order_choice_seconds")) * TICKS);
  }

  @Test
  @DisplayName("no two skills share a number, since a player's skills add up")
  void ownNumbers() {
    final Set<Identifier> taken = new HashSet<>();
    DATA.skills()
        .forEach(
            (id, skill) -> {
              final Set<Identifier> used = new HashSet<>();
              skill.ranks().forEach(rank -> used.addAll(rank.values().keySet()));
              used.forEach(value -> assertTrue(taken.add(value), value + " again in " + id));
            });
  }

  @Test
  @DisplayName("every number has a line of its own, and every line has a number")
  void linesForNumbers() {
    final Set<String> used = new HashSet<>();
    DATA.skills()
        .values()
        .forEach(
            skill ->
                skill
                    .ranks()
                    .forEach(
                        rank ->
                            rank.values()
                                .keySet()
                                .forEach(
                                    value -> used.add(value.toTranslationKey("skill_value")))));
    final Set<String> written = new HashSet<>(EnglishText.shipped().keySet());
    written.removeIf(key -> !key.startsWith("skill_value."));
    assertEquals(used, written);
  }

  @Test
  @DisplayName("every skill is described, with its numbers left to the data")
  void descriptions() {
    final JsonObject english = EnglishText.shipped();
    DATA.skills()
        .keySet()
        .forEach(
            id -> {
              final String key =
                  "skill." + id.getNamespace() + "." + id.getPath().replace('/', '.');
              final String text = english.get(key + ".description").getAsString();
              assertFalse(text.chars().anyMatch(Character::isDigit), key + ": " + text);
            });
  }

  private static Skill skill(final String id) {
    return DATA.skill(ShippedSkills.id(id)).orElseThrow();
  }

  private static Map<Identifier, Double> expected(final String numbers, final int rank) {
    final Map<Identifier, Double> found = new HashMap<>();
    Arrays.stream(numbers.split(", "))
        .map(entry -> entry.split(" "))
        .filter(words -> !words[rank + 1].equals(ABSENT))
        .forEach(words -> found.put(ShippedSkills.id(words[0]), Double.valueOf(words[rank + 1])));
    return found;
  }
}
