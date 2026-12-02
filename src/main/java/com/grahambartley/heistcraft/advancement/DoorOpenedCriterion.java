package com.grahambartley.heistcraft.advancement;

import com.grahambartley.heistcraft.structure.DoorMotion;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.List;
import java.util.Optional;
import net.minecraft.advancement.criterion.AbstractCriterion;
import net.minecraft.entity.Entity;
import net.minecraft.predicate.entity.EntityPredicate;
import net.minecraft.predicate.entity.LootContextPredicate;
import net.minecraft.server.network.ServerPlayerEntity;

public final class DoorOpenedCriterion extends AbstractCriterion<DoorOpenedCriterion.Conditions> {

  @Override
  public Codec<Conditions> getConditionsCodec() {
    return Conditions.CODEC;
  }

  public void trigger(final Entity player, final DoorMotion motion) {
    if (player instanceof ServerPlayerEntity serverPlayer) {
      trigger(serverPlayer, conditions -> conditions.matches(motion));
    }
  }

  public record Conditions(Optional<LootContextPredicate> player, List<DoorMotion> motions)
      implements AbstractCriterion.Conditions {

    public static final Codec<Conditions> CODEC =
        RecordCodecBuilder.create(
            instance ->
                instance
                    .group(
                        EntityPredicate.LOOT_CONTEXT_PREDICATE_CODEC
                            .optionalFieldOf("player")
                            .forGetter(Conditions::player),
                        DoorMotion.CODEC.listOf().fieldOf("motions").forGetter(Conditions::motions))
                    .apply(instance, Conditions::new));

    public boolean matches(final DoorMotion motion) {
      return motions.contains(motion);
    }
  }
}
