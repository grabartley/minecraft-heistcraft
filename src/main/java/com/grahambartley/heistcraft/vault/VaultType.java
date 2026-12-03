package com.grahambartley.heistcraft.vault;

import com.grahambartley.heistcraft.config.VaultConfig;
import com.grahambartley.heistcraft.lock.LockMetal;
import com.mojang.serialization.Codec;
import java.util.List;
import java.util.Optional;
import net.minecraft.util.StringIdentifiable;

public enum VaultType implements StringIdentifiable {
  WAYSTATION("waystation", List.of(LockMetal.GOLD)),
  CUSTOMS_HOUSE("customs_house", List.of(LockMetal.COPPER)),
  MINT("mint", List.of(LockMetal.IRON)),
  BANK("bank", List.of(LockMetal.GOLD, LockMetal.IRON, LockMetal.DIAMOND)),
  DEEP_RESERVE("deep_reserve", List.of(LockMetal.DIAMOND)),
  BLACK_TREASURY("black_treasury", List.of(LockMetal.NETHERITE));

  public static final Codec<VaultType> CODEC = StringIdentifiable.createCodec(VaultType::values);

  private final String id;
  private final List<LockMetal> metals;

  VaultType(final String id, final List<LockMetal> metals) {
    this.id = id;
    this.metals = metals;
  }

  public String id() {
    return id;
  }

  public List<LockMetal> metals() {
    return metals;
  }

  public LockMetal topMetal() {
    return metals.getLast();
  }

  @Override
  public String asString() {
    return id;
  }

  public static Optional<VaultType> named(final String id) {
    for (final VaultType type : values()) {
      if (type.id.equals(id)) {
        return Optional.of(type);
      }
    }
    return Optional.empty();
  }

  public boolean generates(final VaultConfig config) {
    if (!config.vaultsEnabled()) {
      return false;
    }
    return switch (this) {
      case WAYSTATION -> config.waystationEnabled();
      case CUSTOMS_HOUSE -> config.customsHouseEnabled();
      case MINT -> config.mintEnabled();
      case BANK -> config.bankEnabled();
      case DEEP_RESERVE -> config.deepReserveEnabled();
      case BLACK_TREASURY ->
          config.blackTreasuryEnabled() && (config.deepReserveEnabled() || config.bankEnabled());
    };
  }

  public int rarityPercent(final VaultConfig config) {
    return switch (this) {
      case WAYSTATION -> config.waystationRarity();
      case CUSTOMS_HOUSE -> config.customsHouseRarity();
      case MINT -> config.mintRarity();
      case BANK -> config.bankRarity();
      case DEEP_RESERVE -> config.deepReserveRarity();
      case BLACK_TREASURY -> config.blackTreasuryRarity();
    };
  }
}
