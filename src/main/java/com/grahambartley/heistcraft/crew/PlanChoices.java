package com.grahambartley.heistcraft.crew;

import com.grahambartley.heistcraft.vault.site.VaultWay;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import net.minecraft.util.Identifier;
import net.minecraft.util.Uuids;

public record PlanChoices(
    Approach approach,
    VaultWay wayIn,
    VaultWay wayOut,
    Map<UUID, Role> roles,
    List<Identifier> gear) {

  public static final Codec<PlanChoices> CODEC =
      RecordCodecBuilder.create(
          instance ->
              instance
                  .group(
                      Approach.CODEC.fieldOf("approach").forGetter(PlanChoices::approach),
                      VaultWay.CODEC.fieldOf("way_in").forGetter(PlanChoices::wayIn),
                      VaultWay.CODEC.fieldOf("way_out").forGetter(PlanChoices::wayOut),
                      Codec.unboundedMap(Uuids.STRING_CODEC, Role.CODEC)
                          .fieldOf("roles")
                          .forGetter(PlanChoices::roles),
                      Identifier.CODEC.listOf().fieldOf("gear").forGetter(PlanChoices::gear))
                  .apply(instance, PlanChoices::new));

  public PlanChoices {
    roles = Map.copyOf(roles);
    gear = gear.stream().distinct().toList();
  }

  public PlanChoices without(final UUID member) {
    final Map<UUID, Role> kept = new HashMap<>(roles);
    kept.remove(member);
    return new PlanChoices(approach, wayIn, wayOut, kept, gear);
  }
}
