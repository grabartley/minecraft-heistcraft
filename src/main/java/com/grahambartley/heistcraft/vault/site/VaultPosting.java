package com.grahambartley.heistcraft.vault.site;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Optional;

public record VaultPosting(long site, VaultShift shift, boolean calledOut) {

  public static final Codec<VaultPosting> CODEC =
      RecordCodecBuilder.create(
          instance ->
              instance
                  .group(
                      Codec.LONG.fieldOf("site").forGetter(VaultPosting::site),
                      VaultShift.CODEC.fieldOf("shift").forGetter(VaultPosting::shift),
                      Codec.BOOL.fieldOf("called_out").forGetter(VaultPosting::calledOut))
                  .apply(instance, VaultPosting::new));

  public static VaultPosting at(final VaultSite site) {
    return new VaultPosting(site.key(), site.shift(), false);
  }

  public static VaultPosting calledOutAt(final VaultSite site) {
    return new VaultPosting(site.key(), site.shift(), true);
  }

  public VaultPosting asCalledOut() {
    return new VaultPosting(site, shift, true);
  }

  public boolean standsDown(final Optional<VaultSite> home) {
    return home.map(found -> found.run().retired() || isStale(found.shift())).orElse(true);
  }

  private boolean isStale(final VaultShift current) {
    return current.armed() != shift.armed() || (calledOut && current.alarm() != shift.alarm());
  }
}
