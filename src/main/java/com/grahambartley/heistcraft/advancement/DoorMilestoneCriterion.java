package com.grahambartley.heistcraft.advancement;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Optional;
import net.minecraft.advancement.criterion.AbstractCriterion;
import net.minecraft.entity.Entity;
import net.minecraft.predicate.entity.EntityPredicate;
import net.minecraft.predicate.entity.LootContextPredicate;
import net.minecraft.server.network.ServerPlayerEntity;

public final class DoorMilestoneCriterion
    extends AbstractCriterion<DoorMilestoneCriterion.Conditions> {

  @Override
  public Codec<Conditions> getConditionsCodec() {
    return Conditions.CODEC;
  }

  public void trigger(final Entity player, final DoorMilestone milestone) {
    if (player instanceof ServerPlayerEntity serverPlayer) {
      trigger(serverPlayer, conditions -> conditions.matches(milestone));
    }
  }

  public record Conditions(Optional<LootContextPredicate> player, DoorMilestone milestone)
      implements AbstractCriterion.Conditions {

    public static final Codec<Conditions> CODEC =
        RecordCodecBuilder.create(
            instance ->
                instance
                    .group(
                        EntityPredicate.LOOT_CONTEXT_PREDICATE_CODEC
                            .optionalFieldOf("player")
                            .forGetter(Conditions::player),
                        DoorMilestone.CODEC.fieldOf("milestone").forGetter(Conditions::milestone))
                    .apply(instance, Conditions::new));

    public boolean matches(final DoorMilestone reached) {
      return milestone == reached;
    }
  }
}
