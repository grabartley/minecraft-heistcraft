package com.grahambartley.heistcraft.client.render;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.grahambartley.heistcraft.dye.DoorDye;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import net.minecraft.util.Identifier;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

class DyedDoorModelIdsTest {

  private static final String STYLE = "stained_glass_door";

  @Test
  @DisplayName("every colour gets every segment, column, hinge and swing of the door")
  void everyColourGetsEveryPose() {
    final List<Identifier> ids = DyedDoorModelIds.allFor(STYLE);

    assertEquals(DoorDye.values().length * 3 * 4 * 2 * 2, ids.size());
    assertEquals(ids.size(), Set.copyOf(ids).size());
    assertTrue(
        ids.contains(
            Identifier.of("heistcraft", "block/stained_glass_door_red_middle_inner_right_open")));
  }

  @ParameterizedTest
  @EnumSource(DoorDye.class)
  @DisplayName("an undyed model is recoloured to the same pose in the asked colour")
  void anUndyedModelIsRecolouredToTheSamePose(final DoorDye dye) {
    final Identifier undyed =
        Identifier.of("heistcraft", "block/stained_glass_door_undyed_top_last_left_open");

    assertEquals(
        Optional.of(
            Identifier.of(
                "heistcraft",
                "block/stained_glass_door_" + dye.asString() + "_top_last_left_open")),
        DyedDoorModelIds.recoloured(undyed, STYLE, dye));
  }

  @Test
  @DisplayName("a model that is not this style's undyed model is left alone")
  void otherModelsAreLeftAlone() {
    assertEquals(
        Optional.empty(),
        DyedDoorModelIds.recoloured(
            Identifier.of("heistcraft", "block/glass_door_bottom_only_left"), STYLE, DoorDye.RED));
    assertEquals(
        Optional.empty(),
        DyedDoorModelIds.recoloured(
            Identifier.of("minecraft", "block/stained_glass_door_undyed_top_left"),
            STYLE,
            DoorDye.RED));
  }
}
