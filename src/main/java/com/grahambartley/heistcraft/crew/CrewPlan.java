package com.grahambartley.heistcraft.crew;

import com.grahambartley.heistcraft.vault.site.DimensionKey;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;
import net.minecraft.util.Uuids;

public record CrewPlan(DimensionKey site, Map<UUID, Role> roles) {

  public static final Codec<CrewPlan> CODEC =
      RecordCodecBuilder.create(
          instance ->
              instance
                  .group(
                      DimensionKey.CODEC.fieldOf("site").forGetter(CrewPlan::site),
                      Codec.unboundedMap(Uuids.STRING_CODEC, Role.CODEC)
                          .fieldOf("roles")
                          .forGetter(CrewPlan::roles))
                  .apply(instance, CrewPlan::new));

  public CrewPlan {
    roles = Map.copyOf(roles);
  }

  public Optional<Role> roleOf(final UUID member) {
    return Optional.ofNullable(roles.get(member));
  }

  public CrewPlan without(final UUID member) {
    return new CrewPlan(
        site,
        roles.entrySet().stream()
            .filter(entry -> !entry.getKey().equals(member))
            .collect(Collectors.toMap(Map.Entry::getKey, Map.Entry::getValue)));
  }
}
