package com.grahambartley.heistcraft.skill;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import com.grahambartley.heistcraft.MinecraftBootstrapExtension;
import com.grahambartley.heistcraft.skill.JobPlayers.Ground;
import java.util.List;
import net.minecraft.entity.Entity;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.damage.DamageType;
import net.minecraft.entity.mob.HuskEntity;
import net.minecraft.registry.tag.DamageTypeTags;
import net.minecraft.registry.tag.TagKey;
import net.minecraft.server.network.ServerPlayerEntity;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

@ExtendWith(MinecraftBootstrapExtension.class)
class DamageTakenTest {

  private static final float BLOW = 10.0f;

  private static DamageSource from(final Entity attacker) {
    final DamageSource source = mock(DamageSource.class);
    when(source.getAttacker()).thenReturn(attacker);
    return source;
  }

  @ParameterizedTest(name = "rank {0}, {1}")
  @CsvSource({"0, JOB, 10", "1, JOB, 9", "2, JOB, 8", "3, JOB, 7", "3, HUNTED, 7", "3, WILD, 10"})
  @DisplayName("Grit cuts what a player takes on a job or while hunted, and nowhere else")
  void grit(final int rank, final Ground ground, final float taken) {
    assertEquals(
        taken,
        DamageTaken.afterSkills(
            JobPlayers.knowing("loud/grit", rank, ground), from(mock(HuskEntity.class)), BLOW),
        1e-5f);
  }

  @Test
  @DisplayName("Grit never helps against another player, but does against the player's own blast")
  void betweenPlayers() {
    final ServerPlayerEntity player = JobPlayers.knowing("loud/grit", 3, Ground.JOB);
    assertEquals(BLOW, DamageTaken.afterSkills(player, from(mock(ServerPlayerEntity.class)), BLOW));
    assertEquals(7.0f, DamageTaken.afterSkills(player, from(player), BLOW), 1e-5f);
  }

  @Test
  @DisplayName("Grit does nothing against damage that Resistance does nothing against")
  void unresistible() {
    final ServerPlayerEntity player = JobPlayers.knowing("loud/grit", 3, Ground.JOB);
    for (final TagKey<DamageType> tag :
        List.of(DamageTypeTags.BYPASSES_EFFECTS, DamageTypeTags.BYPASSES_RESISTANCE)) {
      final DamageSource source = from(null);
      when(source.isIn(tag)).thenReturn(true);
      assertEquals(BLOW, DamageTaken.afterSkills(player, source, BLOW), tag.id().toString());
    }
  }

  @Test
  @DisplayName("a mob takes what it is dealt")
  void mobs() {
    assertEquals(BLOW, DamageTaken.afterSkills(mock(HuskEntity.class), from(null), BLOW));
  }
}
