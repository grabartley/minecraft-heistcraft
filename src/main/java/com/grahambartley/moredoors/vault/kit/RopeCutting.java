package com.grahambartley.moredoors.vault.kit;

import com.grahambartley.moredoors.sound.KitSoundEvents;
import com.grahambartley.moredoors.sound.SoundCue;
import com.grahambartley.moredoors.sound.SoundPlayer;
import com.grahambartley.moredoors.vault.alarm.BellPullBlock;
import com.grahambartley.moredoors.vault.alarm.VaultBells;
import com.grahambartley.moredoors.vault.site.VaultFixture;
import com.grahambartley.moredoors.vault.site.VaultSite;
import com.grahambartley.moredoors.vault.site.VaultSites;
import java.util.Optional;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

public final class RopeCutting {

  private static final String CUT_KEY = "more-doors.rope_cutters.cut";
  private static final String ALREADY_KEY = "more-doors.rope_cutters.already_cut";
  private static final String NOT_A_VAULT_KEY = "more-doors.rope_cutters.not_a_vault";
  private static final float VOLUME = 0.8f;
  private static final float PITCH = 1.0f;

  private RopeCutting() {}

  static void register() {
    UseBlockCallback.EVENT.register(RopeCutting::onUseBlock);
  }

  private static ActionResult onUseBlock(
      final PlayerEntity player, final World world, final Hand hand, final BlockHitResult hit) {
    final ItemStack held = player.getStackInHand(hand);
    if (!held.isOf(VaultKit.ropeCutters())
        || !(world.getBlockState(hit.getBlockPos()).getBlock() instanceof BellPullBlock)) {
      return ActionResult.PASS;
    }
    if (world instanceof ServerWorld server && player instanceof ServerPlayerEntity cutter) {
      cut(server, hit.getBlockPos(), cutter, held, hand);
    }
    return ActionResult.SUCCESS;
  }

  private static void cut(
      final ServerWorld world,
      final BlockPos pull,
      final ServerPlayerEntity cutter,
      final ItemStack cutters,
      final Hand hand) {
    final VaultSites sites = VaultSites.of(world);
    final Optional<VaultSite> site =
        sites
            .at(pull)
            .filter(
                found ->
                    !found.run().retired()
                        && found.fixtures(VaultFixture.BELL_PULL).contains(pull));
    final Optional<BlockPos> bell = site.flatMap(found -> VaultBells.bellOf(found, pull));
    if (bell.isEmpty()) {
      cutter.sendMessage(Text.translatable(NOT_A_VAULT_KEY), true);
      return;
    }
    if (VaultBells.isPullCut(site.get(), pull)) {
      cutter.sendMessage(Text.translatable(ALREADY_KEY), true);
      return;
    }
    VaultBells.matchPulls(
        world, sites.updateRun(site.get().key(), run -> run.withCutBell(bell.get())));
    cutters.damage(1, cutter, LivingEntity.getSlotForHand(hand));
    SoundPlayer.shared()
        .atBlock(world, pull, SoundCue.block(KitSoundEvents.ROPE_CUT, VOLUME, PITCH));
    cutter.sendMessage(Text.translatable(CUT_KEY), true);
  }
}
