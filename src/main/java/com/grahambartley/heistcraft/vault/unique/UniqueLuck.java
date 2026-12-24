package com.grahambartley.heistcraft.vault.unique;

import com.grahambartley.heistcraft.HeistCraft;
import com.grahambartley.heistcraft.vault.VaultEvents;
import com.grahambartley.heistcraft.vault.VaultType;
import com.grahambartley.heistcraft.vault.loot.DepositBoxBlockEntity;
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

  public static void register() {
    VaultEvents.BOX_TAKEN.register(
        (world, site, player, box, topPrize) -> {
          if (topPrize && world.getBlockEntity(box) instanceof DepositBoxBlockEntity chest) {
            chest
                .prizeShownTo(player.getUuid())
                .ifPresent(prize -> prizeTaken(player, site.type(), prize.unique().isPresent()));
          }
        });
  }

  public static int extraPoints(
      final ServerPlayerEntity player, final RegistryKey<VaultType> vault) {
    return player.getAttachedOrElse(EXTRA, ExtraChances.NONE).in(vault.getValue());
  }

  static void prizeTaken(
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
