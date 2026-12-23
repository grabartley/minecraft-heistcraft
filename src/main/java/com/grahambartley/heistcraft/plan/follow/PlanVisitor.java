package com.grahambartley.heistcraft.plan.follow;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.UUID;
import net.minecraft.util.Uuids;

public record PlanVisitor(UUID crew, UUID player) {

  public static final Codec<PlanVisitor> CODEC =
      RecordCodecBuilder.create(
          instance ->
              instance
                  .group(
                      Uuids.CODEC.fieldOf("crew").forGetter(PlanVisitor::crew),
                      Uuids.CODEC.fieldOf("player").forGetter(PlanVisitor::player))
                  .apply(instance, PlanVisitor::new));
}
