package com.grahambartley.heistcraft.plan.board;

import com.grahambartley.heistcraft.crew.CrewNotices;
import com.grahambartley.heistcraft.crew.CrewOutcome;
import com.grahambartley.heistcraft.crew.Crews;
import com.grahambartley.heistcraft.network.PlanSheetPayload;
import com.grahambartley.heistcraft.plan.BlueprintItem;
import com.grahambartley.heistcraft.plan.BlueprintRecord;
import com.grahambartley.heistcraft.plan.PlanText;
import com.grahambartley.heistcraft.sound.SoundCue;
import com.grahambartley.heistcraft.sound.SoundPlayer;
import java.util.Optional;
import java.util.UUID;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.item.ItemStack;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundEvent;
import net.minecraft.sound.SoundEvents;

public final class PlanDesk {

  private static final float VOLUME = 0.8f;

  private PlanDesk() {}

  public static void pin(
      final ServerPlayerEntity player, final PlanBoardBlockEntity board, final ItemStack stack) {
    final MinecraftServer server = player.getServerWorld().getServer();
    BlueprintItem.refresh(server, stack);
    final BlueprintRecord record = BlueprintItem.recordOf(stack);
    final Optional<PlanRefusal> refusal = PlanCheck.blueprint(record);
    if (refusal.isPresent()) {
      refuse(player, refusal.get());
      return;
    }
    final Optional<PlanRefusal> noVault = OpenPlan.vaultOf(server, record).left();
    if (noVault.isPresent()) {
      refuse(player, noVault.get());
      return;
    }
    final UUID crew = crewOrNewCrewOf(player);
    board.pin(stack.splitUnlessCreative(1, player), player.getUuid(), crew);
    show(board, true, SoundEvents.ENTITY_ITEM_FRAME_ADD_ITEM);
    open(player, board);
  }

  private static UUID crewOrNewCrewOf(final ServerPlayerEntity player) {
    final Crews crews = Crews.of(player.getServer());
    if (crews.change(roster -> roster.create(player.getUuid())) == CrewOutcome.CREATED) {
      player.sendMessage(CrewNotices.founded(), false);
    }
    return crews.roster().crewOf(player.getUuid()).orElseThrow().id();
  }

  public static void takeBack(final ServerPlayerEntity player, final PlanBoardBlockEntity board) {
    if (board.blueprint().isEmpty()) {
      refuse(player, PlanRefusal.BOARD_EMPTY);
      return;
    }
    if (!pinned(player, board) && OpenPlan.crewSharing(player, board).isEmpty()) {
      refuse(player, PlanRefusal.OTHER_CREW);
      return;
    }
    player.getInventory().offerOrDrop(board.unpin());
    show(board, false, SoundEvents.ENTITY_ITEM_FRAME_REMOVE_ITEM);
  }

  public static void open(final ServerPlayerEntity player, final PlanBoardBlockEntity board) {
    if (pinned(player, board) && OpenPlan.crewOn(player.getServer(), board).isEmpty()) {
      board.handTo(crewOrNewCrewOf(player));
    }
    OpenPlan.on(player, board)
        .ifLeft(refusal -> refuse(player, refusal))
        .ifRight(
            plan -> {
              if (ServerPlayNetworking.canSend(player, PlanSheetPayload.ID)) {
                ServerPlayNetworking.send(
                    player, new PlanSheetPayload(plan.sheetFor(player, board.getPos())));
              }
            });
  }

  private static boolean pinned(final ServerPlayerEntity player, final PlanBoardBlockEntity board) {
    return board.pinnedBy().filter(player.getUuid()::equals).isPresent();
  }

  static void show(
      final PlanBoardBlockEntity board, final boolean planned, final SoundEvent sound) {
    if (board.getWorld() instanceof ServerWorld world) {
      world.setBlockState(
          board.getPos(), board.getCachedState().with(PlanBoardBlock.PLANNED, planned));
      SoundPlayer.shared().atBlock(world, board.getPos(), SoundCue.block(sound, VOLUME, 1.0f));
    }
  }

  private static void refuse(final ServerPlayerEntity player, final PlanRefusal refusal) {
    player.sendMessage(PlanText.refused(refusal), true);
  }
}
