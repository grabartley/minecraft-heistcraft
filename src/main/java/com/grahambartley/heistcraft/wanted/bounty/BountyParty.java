package com.grahambartley.heistcraft.wanted.bounty;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.List;
import java.util.UUID;
import net.minecraft.util.Uuids;
import net.minecraft.util.math.GlobalPos;

public record BountyParty(
    UUID id, UUID target, List<UUID> members, GlobalPos lastSeen, int secondsAway) {

  public static final double GIVES_UP_BEYOND = 160.0;
  public static final int GIVES_UP_AFTER_SECONDS = 60;

  public static final Codec<BountyParty> CODEC =
      RecordCodecBuilder.create(
          instance ->
              instance
                  .group(
                      Uuids.INT_STREAM_CODEC.fieldOf("id").forGetter(BountyParty::id),
                      Uuids.INT_STREAM_CODEC.fieldOf("target").forGetter(BountyParty::target),
                      Uuids.INT_STREAM_CODEC
                          .listOf()
                          .fieldOf("members")
                          .forGetter(BountyParty::members),
                      GlobalPos.CODEC.fieldOf("last_seen").forGetter(BountyParty::lastSeen),
                      Codec.INT.fieldOf("seconds_away").forGetter(BountyParty::secondsAway))
                  .apply(instance, BountyParty::new));

  public BountyParty {
    members = List.copyOf(members);
  }

  public BountyParty without(final UUID member) {
    return new BountyParty(
        id,
        target,
        members.stream().filter(other -> !other.equals(member)).toList(),
        lastSeen,
        secondsAway);
  }

  public BountyParty seenAt(final GlobalPos where) {
    return new BountyParty(id, target, members, where, secondsAway);
  }

  public BountyParty second(final boolean near) {
    return new BountyParty(id, target, members, lastSeen, near ? 0 : secondsAway + 1);
  }

  public boolean hasGivenUp() {
    return members.isEmpty() || secondsAway >= GIVES_UP_AFTER_SECONDS;
  }
}
