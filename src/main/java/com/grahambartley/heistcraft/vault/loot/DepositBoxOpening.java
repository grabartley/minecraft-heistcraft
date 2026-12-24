package com.grahambartley.heistcraft.vault.loot;

import com.grahambartley.heistcraft.config.ServerConfigHolder;
import com.grahambartley.heistcraft.vault.clock.HeistClocks;
import com.grahambartley.heistcraft.vault.heat.HeatBand;
import com.grahambartley.heistcraft.vault.seal.VaultWards;
import com.grahambartley.heistcraft.vault.site.VaultRun;
import com.grahambartley.heistcraft.vault.site.VaultSite;
import com.grahambartley.heistcraft.vault.site.VaultSites;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import net.minecraft.block.BlockState;
import net.minecraft.item.ItemStack;
import net.minecraft.screen.SimpleNamedScreenHandlerFactory;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.Text;
import net.minecraft.util.math.BlockPos;

public final class DepositBoxOpening {

  private static final String TITLE_KEY = "container.heistcraft.deposit_box.";
  private static final String NOT_EARNED_KEY = "heistcraft.deposit_box.not_earned";
  private static final String NOTHING_FOR_YOU_KEY = "heistcraft.deposit_box.nothing_for_you";

  private DepositBoxOpening() {}

  public static void open(
      final ServerWorld world,
      final BlockPos pos,
      final BlockState state,
      final ServerPlayerEntity player) {
    if (!(world.getBlockEntity(pos) instanceof DepositBoxBlockEntity box)) {
      return;
    }
    final DepositBoxKind kind = state.get(DepositBoxBlock.KIND);
    if (kind == DepositBoxKind.RESCUE) {
      openRescue(box, kind, player);
      return;
    }
    final Optional<VaultSite> site = VaultSites.of(world).at(pos);
    if (site.isEmpty()) {
      refuse(player, BoxAccess.EMPTY_SHELL);
      return;
    }
    final boolean personal = ServerConfigHolder.current().vaults().perPlayerLoot();
    final UUID owner = PrizeRolling.ownerFor(player);
    final Optional<BoxShare> rolled = box.share(owner);
    final BoxAccess access =
        BoxAccess.judge(viewer(site.get().run(), player, personal && rolled.isPresent()), kind);
    if (access != BoxAccess.OPEN) {
      refuse(player, access);
      return;
    }
    if (!VaultWards.isExempt(player) && BoxPicking.claims(world, pos, player)) {
      return;
    }
    if (personal && kind == DepositBoxKind.CREW && rolled.isEmpty()) {
      openCrewBox(world, site.get(), pos, box, player);
      return;
    }
    final CrewTake take =
        personal && kind.isShared() ? CrewTake.of(site.get().run(), player) : CrewTake.FULL;
    if (!take.earned() && rolled.isEmpty() && !VaultWards.isExempt(player)) {
      player.sendMessage(Text.translatable(NOT_EARNED_KEY, take.secondsLeft()), true);
      return;
    }
    show(
        box,
        rolled.orElseGet(
            () ->
                box.hold(
                    owner, rolled(world, site.get(), box, kind, player, owner, take.percent()))),
        kind,
        player);
  }

  private static List<ItemStack> rolled(
      final ServerWorld world,
      final VaultSite site,
      final DepositBoxBlockEntity box,
      final DepositBoxKind kind,
      final ServerPlayerEntity player,
      final UUID owner,
      final int percent) {
    final BlockPos pos = box.getPos();
    final List<ItemStack> loot =
        new ArrayList<>(VaultLootRoll.roll(world, site, pos, kind, player, owner, percent));
    if (kind == DepositBoxKind.TOP) {
      loot.addAll(PrizeRolling.hold(world, site, box, player).stacks());
    }
    loot.addAll(BonusPool.claim(world, site, pos, kind, player, owner, percent));
    return loot;
  }

  private static void openCrewBox(
      final ServerWorld world,
      final VaultSite site,
      final BlockPos pos,
      final DepositBoxBlockEntity box,
      final ServerPlayerEntity player) {
    if (!CrewBoxRoll.hold(world, site, pos, box, player)) {
      player.sendMessage(Text.translatable(NOTHING_FOR_YOU_KEY), true);
      return;
    }
    show(box, box.share(player.getUuid()).orElseThrow(), DepositBoxKind.CREW, player);
  }

  private static BoxAccess.Viewer viewer(
      final VaultRun run, final ServerPlayerEntity player, final boolean ownRoll) {
    final UUID id = player.getUuid();
    return new BoxAccess.Viewer(
        ownRoll,
        VaultWards.isExempt(player),
        run.retired(),
        run.quietRun(id),
        run.band().atLeast(HeatBand.ALARM));
  }

  private static void openRescue(
      final DepositBoxBlockEntity box, final DepositBoxKind kind, final ServerPlayerEntity player) {
    box.share(player.getUuid())
        .filter(share -> !share.isEmpty())
        .ifPresentOrElse(
            share -> show(box, share, kind, player),
            () -> player.sendMessage(Text.translatable(NOTHING_FOR_YOU_KEY), true));
  }

  private static void show(
      final DepositBoxBlockEntity box,
      final BoxShare share,
      final DepositBoxKind kind,
      final ServerPlayerEntity player) {
    if (kind != DepositBoxKind.RESCUE) {
      HeistClocks.start(player.getServerWorld(), box.getPos(), player);
    }
    BoxTakings.opened(player.getServerWorld(), box.getPos(), kind, player);
    if (share.isEmpty()) {
      BoxTakings.foundEmpty(player.getServerWorld(), box.getPos(), kind, player);
    }
    player.openHandledScreen(
        new SimpleNamedScreenHandlerFactory(
            (syncId, inventory, viewer) ->
                new DepositBoxScreenHandler(syncId, inventory, box, share),
            Text.translatable(TITLE_KEY + kind.asString())));
  }

  private static void refuse(final ServerPlayerEntity player, final BoxAccess access) {
    player.sendMessage(Text.translatable(access.refusalKey()), true);
  }
}
