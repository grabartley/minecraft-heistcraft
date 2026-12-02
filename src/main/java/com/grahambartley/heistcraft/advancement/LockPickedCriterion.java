package com.grahambartley.heistcraft.advancement;

import com.grahambartley.heistcraft.lock.LockMetal;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Optional;
import net.minecraft.advancement.criterion.AbstractCriterion;
import net.minecraft.entity.Entity;
import net.minecraft.predicate.entity.EntityPredicate;
import net.minecraft.predicate.entity.LootContextPredicate;
import net.minecraft.server.network.ServerPlayerEntity;

public final class LockPickedCriterion extends AbstractCriterion<LockPickedCriterion.Conditions> {

  @Override
  public Codec<Conditions> getConditionsCodec() {
    return Conditions.CODEC;
  }

  public void trigger(final Entity player, final LockMetal metal) {
    if (player instanceof ServerPlayerEntity serverPlayer) {
      trigger(serverPlayer, conditions -> conditions.matches(metal));
    }
  }

  public record Conditions(Optional<LootContextPredicate> player, Optional<LockMetal> metal)
      implements AbstractCriterion.Conditions {

    public static final Codec<Conditions> CODEC =
        RecordCodecBuilder.create(
            instance ->
                instance
                    .group(
                        EntityPredicate.LOOT_CONTEXT_PREDICATE_CODEC
                            .optionalFieldOf("player")
                            .forGetter(Conditions::player),
                        LockMetal.CODEC.optionalFieldOf("metal").forGetter(Conditions::metal))
                    .apply(instance, Conditions::new));

    public boolean matches(final LockMetal picked) {
      return metal.map(wanted -> wanted == picked).orElse(true);
    }
  }
}
