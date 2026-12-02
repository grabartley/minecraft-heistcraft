package com.grahambartley.heistcraft.advancement;

import com.grahambartley.heistcraft.structure.DoorStructure;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Optional;
import net.minecraft.advancement.criterion.AbstractCriterion;
import net.minecraft.entity.Entity;
import net.minecraft.predicate.entity.EntityPredicate;
import net.minecraft.predicate.entity.LootContextPredicate;
import net.minecraft.server.network.ServerPlayerEntity;

public final class DoorPlacedCriterion extends AbstractCriterion<DoorPlacedCriterion.Conditions> {

  @Override
  public Codec<Conditions> getConditionsCodec() {
    return Conditions.CODEC;
  }

  public void trigger(final Entity player, final DoorStructure placed) {
    if (player instanceof ServerPlayerEntity serverPlayer) {
      trigger(
          serverPlayer,
          conditions -> conditions.matches(placed.width(), placed.height(), placed.isDouble()));
    }
  }

  public record Conditions(
      Optional<LootContextPredicate> player, int minWidth, int minHeight, boolean mustBeDouble)
      implements AbstractCriterion.Conditions {

    public static final Codec<Conditions> CODEC =
        RecordCodecBuilder.create(
            instance ->
                instance
                    .group(
                        EntityPredicate.LOOT_CONTEXT_PREDICATE_CODEC
                            .optionalFieldOf("player")
                            .forGetter(Conditions::player),
                        Codec.INT.optionalFieldOf("min_width", 1).forGetter(Conditions::minWidth),
                        Codec.INT.optionalFieldOf("min_height", 1).forGetter(Conditions::minHeight),
                        Codec.BOOL
                            .optionalFieldOf("must_be_double", false)
                            .forGetter(Conditions::mustBeDouble))
                    .apply(instance, Conditions::new));

    public boolean matches(final int width, final int height, final boolean isDouble) {
      return width >= minWidth && height >= minHeight && (isDouble || !mustBeDouble);
    }
  }
}
