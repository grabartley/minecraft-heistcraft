package com.grahambartley.heistcraft.skill;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;

import com.grahambartley.heistcraft.MinecraftBootstrapExtension;
import net.minecraft.entity.mob.HuskEntity;
import net.minecraft.server.network.ServerPlayerEntity;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

@ExtendWith(MinecraftBootstrapExtension.class)
class SkillGroundTest {

  @ParameterizedTest
  @CsvSource({"JOB, true, true", "HUNTED, true, false", "WILD, false, false"})
  @DisplayName("skills change damage in a ward or while a bounty party hunts that player")
  void ground(final JobPlayers.Ground ground, final boolean allowed, final boolean onAJob) {
    final ServerPlayerEntity player = JobPlayers.knowing("loud/grit", 1, ground);
    assertEquals(allowed, SkillGround.allows(player));
    assertEquals(onAJob, SkillGround.onAJob(player));
  }

  @Test
  @DisplayName("only a hit from one player on another is between players")
  void betweenPlayers() {
    final ServerPlayerEntity anna = mock(ServerPlayerEntity.class);
    final ServerPlayerEntity ben = mock(ServerPlayerEntity.class);
    final HuskEntity husk = mock(HuskEntity.class);
    assertTrue(SkillGround.betweenPlayers(anna, ben));
    assertFalse(SkillGround.betweenPlayers(anna, anna));
    assertFalse(SkillGround.betweenPlayers(anna, husk));
    assertFalse(SkillGround.betweenPlayers(husk, ben));
    assertFalse(SkillGround.betweenPlayers(null, ben));
  }
}
