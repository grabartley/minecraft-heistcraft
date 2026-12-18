package com.grahambartley.heistcraft.vault;

import com.google.gson.JsonParser;
import com.grahambartley.heistcraft.vault.failsafe.VaultFailsafeInstall;
import com.mojang.serialization.JsonOps;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.stream.Stream;
import net.minecraft.registry.RegistryKey;

public final class ShippedVaultTypes {

  private static final Path FOLDER =
      Path.of("src/main/resources/data/heistcraft/heistcraft/vault_type");
  private static final String SUFFIX = ".json";

  static {
    VaultFailsafeInstall.register();
  }

  private ShippedVaultTypes() {}

  public static Map<RegistryKey<VaultType>, VaultType> all() {
    final Map<RegistryKey<VaultType>, VaultType> found = new LinkedHashMap<>();
    try (Stream<Path> files = Files.list(FOLDER)) {
      files
          .filter(file -> file.toString().endsWith(SUFFIX))
          .sorted()
          .forEach(file -> found.put(key(file), read(file)));
    } catch (final IOException e) {
      throw new UncheckedIOException(e);
    }
    return found;
  }

  public static VaultType of(final RegistryKey<VaultType> key) {
    final VaultType type = all().get(key);
    if (type == null) {
      throw new IllegalArgumentException("No shipped vault type is named " + key.getValue());
    }
    return type;
  }

  private static RegistryKey<VaultType> key(final Path file) {
    final String name = file.getFileName().toString();
    return VaultTypes.key(name.substring(0, name.length() - SUFFIX.length()));
  }

  private static VaultType read(final Path file) {
    try {
      return VaultType.CODEC
          .parse(JsonOps.INSTANCE, JsonParser.parseString(Files.readString(file)))
          .getOrThrow();
    } catch (final IOException e) {
      throw new UncheckedIOException(e);
    }
  }
}
