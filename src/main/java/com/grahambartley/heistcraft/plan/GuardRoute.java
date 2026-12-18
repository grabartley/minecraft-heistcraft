package com.grahambartley.heistcraft.plan;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.List;
import java.util.UUID;
import net.minecraft.util.Uuids;
import net.minecraft.util.math.BlockPos;

public record GuardRoute(UUID guard, String name, List<BlockPos> stops) {

  public static final Codec<GuardRoute> CODEC =
      RecordCodecBuilder.create(
          instance ->
              instance
                  .group(
                      Uuids.CODEC.fieldOf("guard").forGetter(GuardRoute::guard),
                      Codec.STRING.fieldOf("name").forGetter(GuardRoute::name),
                      BlockPos.CODEC.listOf().fieldOf("stops").forGetter(GuardRoute::stops))
                  .apply(instance, GuardRoute::new));

  public GuardRoute {
    stops = List.copyOf(stops);
  }

  public boolean patrols() {
    return stops.size() > 1;
  }
}
