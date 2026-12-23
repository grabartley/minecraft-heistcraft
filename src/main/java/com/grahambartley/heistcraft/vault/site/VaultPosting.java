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
    return isOver(home)
        || calledOut && home.filter(found -> found.shift().alarm() != shift.alarm()).isPresent();
  }

  public boolean isOver(final Optional<VaultSite> home) {
    return home.filter(found -> found.active() && found.shift().armed() == shift.armed()).isEmpty();
  }
}
