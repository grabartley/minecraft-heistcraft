package com.grahambartley.heistcraft.passive;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.when;

import com.grahambartley.heistcraft.MinecraftBootstrapExtension;
import com.grahambartley.heistcraft.skill.SkilledPlayers;
import net.minecraft.entity.attribute.EntityAttributeInstance;
import net.minecraft.entity.attribute.EntityAttributeModifier;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.Identifier;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

@ExtendWith(MinecraftBootstrapExtension.class)
class GhostMovementTest {

  private static final Identifier SWIFT_SNEAK = Identifier.ofVanilla("enchantment.swift_sneak");
  private static final double SWIFT_SNEAK_PER_LEVEL = 0.15;

  private final EntityAttributeInstance sneaking =
      new EntityAttributeInstance(EntityAttributes.PLAYER_SNEAKING_SPEED, changed -> {});
  private final EntityAttributeInstance safeFall =
      new EntityAttributeInstance(EntityAttributes.GENERIC_SAFE_FALL_DISTANCE, changed -> {});

  private ServerPlayerEntity player(final String skill, final int rank) {
    final ServerPlayerEntity player = SkilledPlayers.knowing(skill, rank);
    when(player.getAttributeInstance(EntityAttributes.PLAYER_SNEAKING_SPEED)).thenReturn(sneaking);
    when(player.getAttributeInstance(EntityAttributes.GENERIC_SAFE_FALL_DISTANCE))
        .thenReturn(safeFall);
    return player;
  }

  @ParameterizedTest(name = "Quick Crouch {0}, Swift Sneak {1}")
  @CsvSource({
    "0, 0, 0.3",
    "1, 0, 0.45",
    "2, 0, 0.6",
    "0, 3, 0.75",
    "1, 3, 0.9",
    "2, 2, 0.9",
    "2, 3, 1"
  })
  @DisplayName("Quick Crouch and Swift Sneak add up to walking speed and no further")
  void sneakSpeed(final int rank, final int swiftSneak, final double speed) {
    if (swiftSneak > 0) {
      sneaking.addTemporaryModifier(
          new EntityAttributeModifier(
              SWIFT_SNEAK,
              SWIFT_SNEAK_PER_LEVEL * swiftSneak,
              EntityAttributeModifier.Operation.ADD_VALUE));
    }
    GhostMovement.refresh(player("ghost/quick_crouch", rank));
    assertEquals(speed, sneaking.getValue(), 1e-6);
  }

  @ParameterizedTest(name = "rank {0}")
  @CsvSource({"0, 3", "1, 4", "2, 5", "3, 6"})
  @DisplayName("Light Feet adds its blocks to the fall a player walks away from")
  void safeFall(final int rank, final double blocks) {
    GhostMovement.refresh(player("ghost/light_feet", rank));
    assertEquals(blocks, safeFall.getValue());
  }

  @ParameterizedTest(name = "from rank {0} to rank {1}")
  @CsvSource({"0, 3, 6", "1, 2, 5", "3, 0, 3"})
  @DisplayName("a rank learned or forgotten counts from the next tick")
  void changesRank(final int before, final int after, final double blocks) {
    final ServerPlayerEntity player = player("ghost/light_feet", before);
    GhostMovement.refresh(player);
    GhostMovement.refresh(player);
    SkilledPlayers.teach(player, "ghost/light_feet", after);
    GhostMovement.refresh(player);
    assertEquals(blocks, safeFall.getValue());
  }
}
