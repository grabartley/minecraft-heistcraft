package com.grahambartley.heistcraft.vault.unique;

import com.grahambartley.heistcraft.config.VaultConfig;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.List;
import java.util.Optional;
import java.util.function.Predicate;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.random.Random;

public record VaultUniques(int chance, List<Find> finds) {

  private static final int CERTAIN = 100;

  public static final Codec<VaultUniques> CODEC =
      RecordCodecBuilder.create(
          instance ->
              instance
                  .group(
                      Codec.intRange(0, CERTAIN).fieldOf("chance").forGetter(VaultUniques::chance),
                      Find.CODEC
                          .listOf(1, Integer.MAX_VALUE)
                          .fieldOf("finds")
                          .forGetter(VaultUniques::finds))
                  .apply(instance, VaultUniques::new));

  public Optional<Identifier> roll(
      final Random random,
      final int extraPoints,
      final VaultConfig config,
      final Predicate<Identifier> exists) {
    final List<Find> open =
        finds.stream().filter(find -> find.allowed(config) && exists.test(find.item())).toList();
    if (open.isEmpty() || random.nextInt(CERTAIN) >= chance + extraPoints) {
      return Optional.empty();
    }
    int pick = random.nextInt(open.stream().mapToInt(Find::weight).sum());
    for (final Find find : open) {
      pick -= find.weight();
      if (pick < 0) {
        return Optional.of(find.item());
      }
    }
    throw new IllegalStateException("A pick is always below the total weight");
  }

  public record Find(Identifier item, UniqueRarity rarity, Optional<UniqueSetting> setting) {

    static final Codec<Find> CODEC =
        RecordCodecBuilder.create(
            instance ->
                instance
                    .group(
                        Identifier.CODEC.fieldOf("item").forGetter(Find::item),
                        UniqueRarity.CODEC.fieldOf("rarity").forGetter(Find::rarity),
                        UniqueSetting.CODEC.optionalFieldOf("setting").forGetter(Find::setting))
                    .apply(instance, Find::new));

    int weight() {
      return rarity.weight();
    }

    boolean allowed(final VaultConfig config) {
      return setting.map(found -> found.on(config)).orElse(true);
    }
  }
}
