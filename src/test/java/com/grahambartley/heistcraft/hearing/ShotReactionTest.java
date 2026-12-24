package com.grahambartley.heistcraft.hearing;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.grahambartley.heistcraft.vault.enemy.BailiffEntity;
import com.grahambartley.heistcraft.vault.enemy.BellringerEntity;
import com.grahambartley.heistcraft.vault.enemy.ClerkEntity;
import com.grahambartley.heistcraft.vault.enemy.TurnkeyEntity;
import java.util.stream.Stream;
import net.minecraft.entity.boss.dragon.EnderDragonEntity;
import net.minecraft.entity.mob.CreeperEntity;
import net.minecraft.entity.mob.EndermanEntity;
import net.minecraft.entity.mob.GhastEntity;
import net.minecraft.entity.mob.HoglinEntity;
import net.minecraft.entity.mob.MagmaCubeEntity;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.mob.PhantomEntity;
import net.minecraft.entity.mob.PillagerEntity;
import net.minecraft.entity.mob.ShulkerEntity;
import net.minecraft.entity.mob.SlimeEntity;
import net.minecraft.entity.mob.ZombieEntity;
import net.minecraft.entity.mob.ZombifiedPiglinEntity;
import net.minecraft.entity.passive.BeeEntity;
import net.minecraft.entity.passive.CowEntity;
import net.minecraft.entity.passive.DolphinEntity;
import net.minecraft.entity.passive.GoatEntity;
import net.minecraft.entity.passive.IronGolemEntity;
import net.minecraft.entity.passive.RabbitEntity;
import net.minecraft.entity.passive.VillagerEntity;
import net.minecraft.entity.passive.WolfEntity;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

class ShotReactionTest {

  static Stream<Arguments> kinds() {
    return Stream.of(
        Arguments.of(TurnkeyEntity.class, ShotReaction.ANSWER),
        Arguments.of(BellringerEntity.class, ShotReaction.ANSWER),
        Arguments.of(BailiffEntity.class, ShotReaction.ANSWER),
        Arguments.of(ClerkEntity.class, ShotReaction.ANSWER),
        Arguments.of(VillagerEntity.class, ShotReaction.HIDE),
        Arguments.of(IronGolemEntity.class, ShotReaction.TURN),
        Arguments.of(CowEntity.class, ShotReaction.BOLT),
        Arguments.of(RabbitEntity.class, ShotReaction.BOLT),
        Arguments.of(GoatEntity.class, ShotReaction.BOLT),
        Arguments.of(ZombieEntity.class, ShotReaction.COME_TO_LOOK),
        Arguments.of(CreeperEntity.class, ShotReaction.COME_TO_LOOK),
        Arguments.of(PillagerEntity.class, ShotReaction.COME_TO_LOOK),
        Arguments.of(HoglinEntity.class, ShotReaction.COME_TO_LOOK),
        Arguments.of(SlimeEntity.class, ShotReaction.COME_TO_LOOK),
        Arguments.of(MagmaCubeEntity.class, ShotReaction.COME_TO_LOOK),
        Arguments.of(PhantomEntity.class, ShotReaction.NONE),
        Arguments.of(GhastEntity.class, ShotReaction.NONE),
        Arguments.of(ShulkerEntity.class, ShotReaction.NONE),
        Arguments.of(EnderDragonEntity.class, ShotReaction.NONE),
        Arguments.of(DolphinEntity.class, ShotReaction.NONE),
        Arguments.of(WolfEntity.class, ShotReaction.NONE),
        Arguments.of(BeeEntity.class, ShotReaction.NONE),
        Arguments.of(EndermanEntity.class, ShotReaction.NONE),
        Arguments.of(ZombifiedPiglinEntity.class, ShotReaction.NONE));
  }

  @ParameterizedTest
  @MethodSource("kinds")
  void eachKindOfMobAnswersInItsOwnWay(
      final Class<? extends MobEntity> mob, final ShotReaction expected) {
    assertEquals(expected, ShotReaction.of(mob));
  }
}
