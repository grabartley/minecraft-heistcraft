package com.grahambartley.heistcraft.vault;

import com.grahambartley.heistcraft.HeistCraft;
import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import io.netty.buffer.ByteBuf;
import java.util.LinkedHashMap;
import java.util.Map;
import net.fabricmc.fabric.api.event.registry.DynamicRegistries;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.registry.Registry;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryWrapper;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.util.Identifier;
import net.minecraft.world.World;

public final class VaultTypes {

  public static final RegistryKey<Registry<VaultType>> REGISTRY =
      RegistryKey.ofRegistry(Identifier.of(HeistCraft.MOD_ID, "vault_type"));

  public static final Codec<RegistryKey<VaultType>> KEY_CODEC =
      Codec.STRING.comapFlatMap(VaultTypes::keyOf, key -> key.getValue().toString());

  public static final PacketCodec<ByteBuf, RegistryKey<VaultType>> KEY_PACKET_CODEC =
      Identifier.PACKET_CODEC.xmap(id -> RegistryKey.of(REGISTRY, id), RegistryKey::getValue);

  private static final String NAME_KEY_PREFIX = "heistcraft.deed.structure.";

  public static final RegistryKey<VaultType> WAYSTATION = key("waystation");
  public static final RegistryKey<VaultType> CUSTOMS_HOUSE = key("customs_house");
  public static final RegistryKey<VaultType> MINT = key("mint");
  public static final RegistryKey<VaultType> BANK = key("bank");
  public static final RegistryKey<VaultType> DEEP_RESERVE = key("deep_reserve");
  public static final RegistryKey<VaultType> BLACK_TREASURY = key("black_treasury");

  private VaultTypes() {}

  public static void register() {
    DynamicRegistries.registerSynced(REGISTRY, VaultType.CODEC);
  }

  public static RegistryKey<VaultType> key(final String path) {
    return RegistryKey.of(REGISTRY, Identifier.of(HeistCraft.MOD_ID, path));
  }

  public static VaultType of(final World world, final RegistryKey<VaultType> key) {
    return of(world.getRegistryManager(), key);
  }

  public static VaultType of(
      final RegistryWrapper.WrapperLookup registries, final RegistryKey<VaultType> key) {
    return registries
        .getWrapperOrThrow(REGISTRY)
        .getOptional(key)
        .map(RegistryEntry::value)
        .orElseThrow(() -> new IllegalStateException("No vault type is named " + key.getValue()));
  }

  public static boolean exists(
      final RegistryWrapper.WrapperLookup registries, final RegistryKey<VaultType> key) {
    return registries.getWrapperOrThrow(REGISTRY).getOptional(key).isPresent();
  }

  public static Map<RegistryKey<VaultType>, VaultType> all(
      final RegistryWrapper.WrapperLookup registries) {
    final Map<RegistryKey<VaultType>, VaultType> found = new LinkedHashMap<>();
    registries
        .getWrapperOrThrow(REGISTRY)
        .streamEntries()
        .forEach(entry -> found.put(entry.registryKey(), entry.value()));
    return found;
  }

  public static String name(final RegistryKey<VaultType> key) {
    return key.getValue().getPath();
  }

  public static String nameKey(final RegistryKey<VaultType> key) {
    final Identifier id = key.getValue();
    return NAME_KEY_PREFIX
        + (HeistCraft.MOD_ID.equals(id.getNamespace()) ? "" : id.getNamespace() + ".")
        + id.getPath();
  }

  public static DataResult<RegistryKey<VaultType>> keyOf(final String id) {
    return Identifier.validate(id.contains(":") ? id : HeistCraft.MOD_ID + ":" + id)
        .map(found -> RegistryKey.of(REGISTRY, found));
  }
}
