package com.grahambartley.heistcraft.locksmith;

import com.grahambartley.heistcraft.config.ServerConfigHolder;
import java.util.function.BooleanSupplier;
import java.util.function.Predicate;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.world.poi.PointOfInterestType;

public final class LocksmithJobs {

  private LocksmithJobs() {}

  public static Predicate<RegistryEntry<PointOfInterestType>> unemployedSeek(
      final Predicate<RegistryEntry<PointOfInterestType>> vanilla) {
    return seeking(vanilla, () -> ServerConfigHolder.current().locksmith().locksmithEnabled());
  }

  static Predicate<RegistryEntry<PointOfInterestType>> seeking(
      final Predicate<RegistryEntry<PointOfInterestType>> vanilla,
      final BooleanSupplier locksmithEnabled) {
    return site ->
        vanilla.test(site)
            && (!site.matchesKey(Locksmiths.JOB_SITE) || locksmithEnabled.getAsBoolean());
  }
}
