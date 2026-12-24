package com.grahambartley.heistcraft.village.theft;

import com.grahambartley.heistcraft.time.GameDays;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.function.UnaryOperator;
import net.minecraft.util.Uuids;

public record VillageRecord(Village village, long golemRest, Map<UUID, Grudge> grudges) {

  public static final Codec<VillageRecord> CODEC =
      RecordCodecBuilder.create(
          instance ->
              instance
                  .group(
                      Village.CODEC.fieldOf("village").forGetter(VillageRecord::village),
                      Codec.LONG.fieldOf("golem_rest").forGetter(VillageRecord::golemRest),
                      Codec.unboundedMap(Uuids.STRING_CODEC, Grudge.CODEC)
                          .fieldOf("grudges")
                          .forGetter(VillageRecord::grudges))
                  .apply(instance, VillageRecord::new));

  public VillageRecord {
    grudges = Map.copyOf(grudges);
  }

  public static VillageRecord of(final Village village) {
    return new VillageRecord(village, 0L, Map.of());
  }

  public Grudge against(final UUID player) {
    return grudges.getOrDefault(player, Grudge.NONE);
  }

  public VillageRecord change(final UUID player, final UnaryOperator<Grudge> change) {
    final Map<UUID, Grudge> changed = new HashMap<>(grudges);
    changed.put(player, change.apply(against(player)));
    return new VillageRecord(village, golemRest, changed);
  }

  public VillageRecord forgetting(final UUID player) {
    final Map<UUID, Grudge> left = new HashMap<>(grudges);
    left.remove(player);
    return new VillageRecord(village, golemRest, left);
  }

  public VillageRecord passed(final long ticks, final int fadePerDay) {
    final Map<UUID, Grudge> faded = new HashMap<>();
    grudges.forEach((player, grudge) -> faded.put(player, grudge.passed(ticks, fadePerDay)));
    return new VillageRecord(village, Math.max(0L, golemRest - ticks), faded);
  }

  public boolean golemMayCome() {
    return golemRest == 0L;
  }

  public VillageRecord golemCame() {
    return new VillageRecord(village, GameDays.TICKS_PER_DAY, grudges);
  }

  public boolean isBlank() {
    return golemRest == 0L && grudges.isEmpty();
  }
}
