package com.grahambartley.heistcraft.plan.board;

import com.grahambartley.heistcraft.crew.Approach;
import com.grahambartley.heistcraft.crew.CrewNotices;
import com.grahambartley.heistcraft.crew.CrewPlan;
import com.grahambartley.heistcraft.crew.Crews;
import com.grahambartley.heistcraft.crew.PlanChoices;
import com.grahambartley.heistcraft.network.PlanAnswerPayload;
import com.grahambartley.heistcraft.network.PlanCommitPayload;
import com.grahambartley.heistcraft.plan.BlueprintText;
import com.grahambartley.heistcraft.plan.PlanText;
import com.grahambartley.heistcraft.plan.follow.PlanRuns;
import com.grahambartley.heistcraft.plan.follow.PlanVisitor;
import com.grahambartley.heistcraft.vault.site.DimensionKey;
import java.util.Optional;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.registry.Registries;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;

public final class PlanCommit {

  private static final double REACH = 4.0;

  private PlanCommit() {}

  public static void register() {
    ServerPlayNetworking.registerGlobalReceiver(
        PlanCommitPayload.ID,
        (payload, context) ->
            answer(context.player(), commit(context.player(), payload.board(), payload.choices())));
  }

  private static void answer(final ServerPlayerEntity player, final Optional<PlanRefusal> refusal) {
    if (ServerPlayNetworking.canSend(player, PlanAnswerPayload.ID)) {
      ServerPlayNetworking.send(player, new PlanAnswerPayload(refusal));
    }
  }

  public static Optional<PlanRefusal> commit(
      final ServerPlayerEntity player, final BlockPos pos, final PlanChoices choices) {
    if (!player.canInteractWithBlockAt(pos, REACH)
        || !(player.getServerWorld().getBlockEntity(pos) instanceof PlanBoardBlockEntity board)) {
      return Optional.of(PlanRefusal.BOARD_EMPTY);
    }
    return OpenPlan.on(player, board)
        .map(
            Optional::of,
            plan -> {
              final Optional<PlanRefusal> refusal = refusalOf(player, plan, choices);
              if (refusal.isEmpty()) {
                keep(player, board, plan, choices);
              }
              return refusal;
            });
  }

  private static Optional<PlanRefusal> refusalOf(
      final ServerPlayerEntity player, final OpenPlan plan, final PlanChoices choices) {
    final Optional<PlanRefusal> unfit =
        PlanCheck.choices(
            plan.crew(), player.getUuid(), choices, plan.waysOffered(), PlanCommit::isPlanGear);
    if (unfit.isPresent()) {
      return unfit;
    }
    if (plan.crewInside()) {
      return Optional.of(PlanRefusal.CREW_INSIDE);
    }
    return choices.approach() == Approach.CON && plan.coverBlown()
        ? Optional.of(PlanRefusal.COVER_BLOWN)
        : Optional.empty();
  }

  private static void keep(
      final ServerPlayerEntity player,
      final PlanBoardBlockEntity board,
      final OpenPlan open,
      final PlanChoices choices) {
    final DimensionKey site = open.binding().site();
    final CrewPlan plan = new CrewPlan(site, open.site().runs(), choices);
    Crews.of(open.server()).change(roster -> roster.commit(player.getUuid(), plan));
    PlanRuns.of(open.server())
        .change(
            book -> {
              book.forget(site, open.crew().id());
              open.crew().members().stream()
                  .filter(member -> open.server().getPlayerManager().getPlayer(member) != null)
                  .map(member -> new PlanVisitor(open.crew().id(), member))
                  .forEach(visitor -> book.seenOutside(site, visitor));
            });
    CrewNotices.announce(
        open.server(),
        open.crew(),
        PlanText.committed(
            player.getDisplayName(), BlueprintText.structure(open.binding()), choices));
    PlanDesk.show(board, true, SoundEvents.UI_CARTOGRAPHY_TABLE_TAKE_RESULT);
  }

  private static boolean isPlanGear(final Identifier id) {
    return Registries.ITEM
        .getOrEmpty(id)
        .filter(item -> item.getDefaultStack().isIn(PlanBoards.GEAR))
        .isPresent();
  }
}
