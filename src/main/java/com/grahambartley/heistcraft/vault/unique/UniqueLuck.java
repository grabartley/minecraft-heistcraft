package com.grahambartley.heistcraft.vault.unique;

import com.grahambartley.heistcraft.HeistCraft;
import com.grahambartley.heistcraft.vault.VaultType;
import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.minecraft.registry.RegistryKey;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.Identifier;

public final class UniqueLuck {

  private static final AttachmentType<ExtraChances> EXTRA =
      AttachmentRegistry.create(
          Identifier.of(HeistCraft.MOD_ID, "unique_chances"),
          builder -> builder.persistent(ExtraChances.CODEC).copyOnDeath());

  private UniqueLuck() {}

  public static void register() {}

  public static int extraPoints(
      final ServerPlayerEntity player, final RegistryKey<VaultType> vault) {
    return player.getAttachedOrElse(EXTRA, ExtraChances.NONE).in(vault.getValue());
  }

  public static void prizeTaken(
      final ServerPlayerEntity player,
      final RegistryKey<VaultType> vault,
      final boolean foundUnique) {
    player.setAttached(
        EXTRA,
        player
            .getAttachedOrElse(EXTRA, ExtraChances.NONE)
            .afterPrize(vault.getValue(), foundUnique));
  }
}
