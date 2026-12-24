package com.grahambartley.heistcraft.vault.site;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;
import net.minecraft.util.Uuids;

public record PickedPocket(Set<UUID> robbers, boolean keyGone) {

  public static final PickedPocket UNTOUCHED = new PickedPocket(Set.of(), false);

  public static final Codec<PickedPocket> CODEC =
      RecordCodecBuilder.create(
          instance ->
              instance
                  .group(
                      Uuids.SET_CODEC.fieldOf("robbers").forGetter(PickedPocket::robbers),
                      Codec.BOOL
                          .optionalFieldOf("key_gone", false)
                          .forGetter(PickedPocket::keyGone))
                  .apply(instance, PickedPocket::new));

  public PickedPocket {
    robbers = Set.copyOf(robbers);
  }

  public boolean robbedBy(final UUID player) {
    return robbers.contains(player);
  }

  public PickedPocket withRobber(final UUID player, final boolean tookKey) {
    final Set<UUID> grown = new HashSet<>(robbers);
    grown.add(player);
    return new PickedPocket(grown, keyGone || tookKey);
  }
}
