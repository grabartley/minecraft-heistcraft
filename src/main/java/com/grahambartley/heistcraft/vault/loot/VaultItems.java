package com.grahambartley.heistcraft.vault.loot;

import com.grahambartley.heistcraft.HeistCraft;
import com.grahambartley.heistcraft.lock.pick.LockpickItem;
import com.grahambartley.heistcraft.vault.deed.DeedItem;
import com.grahambartley.heistcraft.vault.pocket.StaffKeyItem;
import com.grahambartley.heistcraft.vault.relic.SealItem;
import com.grahambartley.heistcraft.vault.relic.SkeletonKeyItem;
import com.grahambartley.heistcraft.vault.relic.SovereignKeyItem;
import com.grahambartley.heistcraft.vault.relic.VaultCrownItem;
import com.grahambartley.heistcraft.vault.relic.WhisperPickItem;
import com.grahambartley.heistcraft.vault.site.SiteRecord;
import java.util.List;
import net.minecraft.component.ComponentType;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.registry.tag.TagKey;
import net.minecraft.util.Identifier;
import net.minecraft.util.Rarity;
import net.minecraft.util.Unit;

public final class VaultItems {

  public static final TagKey<Item> UNIQUES =
      TagKey.of(RegistryKeys.ITEM, Identifier.of(HeistCraft.MOD_ID, "uniques"));

  private static final int SEAL_STACK_SIZE = 16;

  private static ComponentType<Unit> stolen;
  private static ComponentType<SiteRecord> siteRecord;
  private static DeedItem deed;
  private static SealItem seal;
  private static SovereignKeyItem sovereignKey;
  private static SkeletonKeyItem skeletonKey;
  private static StaffKeyItem staffKey;
  private static WhisperPickItem whisperPick;
  private static VaultCrownItem vaultCrown;

  private VaultItems() {}

  public static synchronized void register() {
    if (deed != null) {
      return;
    }
    stolen =
        Registry.register(
            Registries.DATA_COMPONENT_TYPE,
            id("stolen"),
            ComponentType.<Unit>builder()
                .codec(Unit.CODEC)
                .packetCodec(PacketCodec.unit(Unit.INSTANCE))
                .build());
    siteRecord =
        Registry.register(
            Registries.DATA_COMPONENT_TYPE,
            id("deed_record"),
            ComponentType.<SiteRecord>builder()
                .codec(SiteRecord.CODEC)
                .packetCodec(SiteRecord.PACKET_CODEC)
                .build());
    deed =
        item("deed", new DeedItem(new Item.Settings().maxCount(1).rarity(Rarity.RARE).fireproof()));
    seal =
        item(
            "seal",
            new SealItem(
                new Item.Settings().maxCount(SEAL_STACK_SIZE).rarity(Rarity.RARE).fireproof()));
    sovereignKey =
        item(
            "sovereign_key",
            new SovereignKeyItem(new Item.Settings().maxCount(1).rarity(Rarity.EPIC).fireproof()));
    skeletonKey =
        item(
            "skeleton_key",
            new SkeletonKeyItem(new Item.Settings().maxCount(1).rarity(Rarity.EPIC).fireproof()));
    staffKey = item("staff_key", new StaffKeyItem(new Item.Settings().maxCount(1)));
    whisperPick =
        item(
            "whisper_pick",
            new WhisperPickItem(new Item.Settings().rarity(Rarity.EPIC).fireproof()));
    vaultCrown =
        item(
            "vault_crown",
            new VaultCrownItem(new Item.Settings().maxCount(1).rarity(Rarity.EPIC).fireproof()));
  }

  private static <T extends Item> T item(final String name, final T item) {
    return Registry.register(Registries.ITEM, id(name), item);
  }

  private static Identifier id(final String name) {
    return Identifier.of(HeistCraft.MOD_ID, name);
  }

  public static ComponentType<Unit> stolen() {
    return require(stolen);
  }

  public static ComponentType<SiteRecord> siteRecord() {
    return require(siteRecord);
  }

  public static DeedItem deed() {
    return require(deed);
  }

  public static SealItem seal() {
    return require(seal);
  }

  public static SovereignKeyItem sovereignKey() {
    return require(sovereignKey);
  }

  public static SkeletonKeyItem skeletonKey() {
    return require(skeletonKey);
  }

  public static StaffKeyItem staffKey() {
    return require(staffKey);
  }

  public static LockpickItem whisperPick() {
    return require(whisperPick);
  }

  public static VaultCrownItem vaultCrown() {
    return require(vaultCrown);
  }

  public static List<Item> all() {
    return List.of(
        deed(), seal(), sovereignKey(), skeletonKey(), staffKey(), whisperPick(), vaultCrown());
  }

  public static int stolenCount(final PlayerEntity player) {
    return StolenStamp.carriedBy(player);
  }

  private static <T> T require(final T value) {
    if (value == null) {
      throw new IllegalStateException("The vault items are not registered yet");
    }
    return value;
  }
}
