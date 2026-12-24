package com.grahambartley.heistcraft.wanted;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Optional;
import net.minecraft.util.math.GlobalPos;

public record WantedRecord(
    int level,
    long faded,
    Optional<GlobalPos> raisedAt,
    Optional<WantedLook> look,
    int shed,
    int huntedSeconds) {

  public static final int NONE = 0;
  public static final int KNOWN = 1;
  public static final int NOTORIOUS = 2;
  public static final int HUNTED = 3;

  public static final WantedRecord CLEAN =
      new WantedRecord(NONE, 0L, Optional.empty(), Optional.empty(), 0, 0);

  public static final Codec<WantedRecord> CODEC =
      RecordCodecBuilder.create(
          instance ->
              instance
                  .group(
                      Codec.intRange(NONE, HUNTED).fieldOf("level").forGetter(WantedRecord::level),
                      Codec.LONG.fieldOf("faded").forGetter(WantedRecord::faded),
                      GlobalPos.CODEC
                          .optionalFieldOf("raised_at")
                          .forGetter(WantedRecord::raisedAt),
                      WantedLook.CODEC.optionalFieldOf("look").forGetter(WantedRecord::look),
                      Codec.INT.fieldOf("shed").forGetter(WantedRecord::shed),
                      Codec.INT.fieldOf("hunted_seconds").forGetter(WantedRecord::huntedSeconds))
                  .apply(instance, WantedRecord::new));

  public boolean isKnown() {
    return level >= KNOWN;
  }

  public boolean isNotorious() {
    return level >= NOTORIOUS;
  }

  public WantedRecord seen(final boolean serious, final WantedLook as, final GlobalPos where) {
    final int least = serious ? NOTORIOUS : KNOWN;
    final int next = serious && level >= NOTORIOUS ? HUNTED : Math.max(level, least);
    return identified(next, as, where);
  }

  public WantedRecord ranTheFailsafe(final WantedLook as, final GlobalPos where) {
    return identified(HUNTED, as, where);
  }

  private WantedRecord identified(final int next, final WantedLook as, final GlobalPos where) {
    return new WantedRecord(
        next,
        0L,
        next > level ? Optional.of(where) : raisedAt,
        Optional.of(as),
        shed,
        huntedSeconds);
  }

  public WantedRecord passed(final long ticks, final long ticksPerLevel) {
    WantedRecord record = this;
    long total = faded + ticks;
    while (record.level > NONE && total >= ticksPerLevel) {
      total -= ticksPerLevel;
      record = record.lowered();
    }
    return record.level == NONE
        ? CLEAN
        : new WantedRecord(record.level, total, raisedAt, look, record.shed, record.huntedSeconds);
  }

  public WantedRecord lowered() {
    return level <= KNOWN ? CLEAN : new WantedRecord(level - 1, 0L, raisedAt, look, shed, 0);
  }

  public WantedRecord knownAs(final WantedLook as) {
    return level == NONE
        ? this
        : new WantedRecord(level, faded, raisedAt, Optional.of(as), shed, huntedSeconds);
  }

  public WantedRecord changedInto(final WantedLook worn) {
    final int bit = 1 << level;
    if (level == NONE
        || (shed & bit) != 0
        || !look.map(old -> old.isFooledBy(worn)).orElse(false)) {
      return this;
    }
    return new WantedRecord(level, faded, raisedAt, Optional.of(worn), shed | bit, huntedSeconds)
        .lowered();
  }

  public WantedRecord withHuntedSeconds(final int seconds) {
    return new WantedRecord(level, faded, raisedAt, look, shed, seconds);
  }
}
