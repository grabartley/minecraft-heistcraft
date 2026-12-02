package com.grahambartley.heistcraft.client.lock;

import com.grahambartley.heistcraft.HeistCraft;
import com.grahambartley.heistcraft.lock.LockMetal;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.stream.Stream;
import net.minecraft.util.Identifier;

public final class FittedLockModels {

  private static final String PREFIX = "block/mechanism/lock_";

  private FittedLockModels() {}

  public static Identifier of(final LockMetal metal, final boolean locked) {
    return of(metal, locked, false);
  }

  public static Identifier of(final LockMetal metal, final boolean locked, final boolean alarmed) {
    return Identifier.of(
        HeistCraft.MOD_ID,
        PREFIX
            + metal.name().toLowerCase(Locale.ROOT)
            + (locked ? "_locked" : "_unlocked")
            + (alarmed ? "_alarmed" : ""));
  }

  public static List<Identifier> all() {
    return Arrays.stream(LockMetal.values())
        .flatMap(
            metal ->
                Stream.of(
                    of(metal, true),
                    of(metal, false),
                    of(metal, true, true),
                    of(metal, false, true)))
        .toList();
  }
}
