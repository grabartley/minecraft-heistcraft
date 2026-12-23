package com.grahambartley.heistcraft.plan.board;

import com.grahambartley.heistcraft.config.ServerConfigHolder;
import com.grahambartley.heistcraft.crew.Approach;
import com.grahambartley.heistcraft.crew.Crew;
import com.grahambartley.heistcraft.crew.CrewNotices;
import com.grahambartley.heistcraft.crew.CrewOutcome;
import com.grahambartley.heistcraft.crew.CrewPlan;
import com.grahambartley.heistcraft.crew.CrewViews;
import com.grahambartley.heistcraft.crew.Crews;
import com.grahambartley.heistcraft.crew.PlanChoices;
import com.grahambartley.heistcraft.network.PlanAnswerPayload;
import com.grahambartley.heistcraft.network.PlanCommitPayload;
import com.grahambartley.heistcraft.network.PlanSheetPayload;
import com.grahambartley.heistcraft.plan.BlueprintBinding;
import com.grahambartley.heistcraft.plan.BlueprintItem;
import com.grahambartley.heistcraft.plan.BlueprintRecord;
import com.grahambartley.heistcraft.plan.BlueprintText;
import com.grahambartley.heistcraft.plan.PlanText;
import com.grahambartley.heistcraft.plan.follow.PlanPresence;
import com.grahambartley.heistcraft.plan.follow.PlanRuns;
import com.grahambartley.heistcraft.plan.follow.PlanVisitor;
import com.grahambartley.heistcraft.sound.SoundCue;
import com.grahambartley.heistcraft.sound.SoundPlayer;
import com.grahambartley.heistcraft.vault.disguise.CoverLedger;
import com.grahambartley.heistcraft.vault.site.VaultSite;
import java.util.Optional;
import java.util.UUID;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.Registries;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundEvent;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;

public final class PlanDesk {

  public static final double REACH = 4.0;

  private static final float VOLUME = 0.8f;

  private PlanDesk() {}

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
    if (BlueprintItem.siteOf(server, record).isEmpty()) {
      refuse(player, PlanRefusal.OUT_OF_DATE);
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
    if (!pinned(player, board) && crewSharing(player, board).isEmpty()) {
      refuse(player, PlanRefusal.OTHER_CREW);
      return;
    }
    player.getInventory().offerOrDrop(board.unpin());
    show(board, false, SoundEvents.ENTITY_ITEM_FRAME_REMOVE_ITEM);
  }

  public static void open(final ServerPlayerEntity player, final PlanBoardBlockEntity board) {
    if (pinned(player, board) && crewOn(player.getServer(), board).isEmpty()) {
      board.handTo(crewOrNewCrewOf(player));
    }
    final Desk desk = deskFor(player, board);
    if (desk.refusal().isPresent()) {
      refuse(player, desk.refusal().get());
      return;
    }
    if (ServerPlayNetworking.canSend(player, PlanSheetPayload.ID)) {
      ServerPlayNetworking.send(
          player, new PlanSheetPayload(sheetFor(player, board.getPos(), desk)));
    }
  }

  public static Optional<PlanRefusal> commit(
      final ServerPlayerEntity player, final BlockPos pos, final PlanChoices choices) {
    if (!player.canInteractWithBlockAt(pos, REACH)
        || !(player.getServerWorld().getBlockEntity(pos) instanceof PlanBoardBlockEntity board)) {
      return Optional.of(PlanRefusal.BOARD_EMPTY);
    }
    final Desk desk = deskFor(player, board);
    final Optional<PlanRefusal> refusal =
        desk.refusal()
            .or(
                () ->
                    PlanCheck.choices(
                        desk.crew(),
                        player.getUuid(),
                        choices,
                        PlanCheck.waysOffered(desk.site(), desk.record()),
                        PlanDesk::isPlanGear))
            .or(
                () ->
                    crewInside(player.getServerWorld().getServer(), desk)
                        ? Optional.of(PlanRefusal.CREW_INSIDE)
                        : Optional.empty())
            .or(
                () ->
                    choices.approach() == Approach.CON
                            && coverBlown(player.getServerWorld().getServer(), desk)
                        ? Optional.of(PlanRefusal.COVER_BLOWN)
                        : Optional.empty());
    if (refusal.isPresent()) {
      return refusal;
    }
    final MinecraftServer server = player.getServerWorld().getServer();
    final BlueprintBinding binding = desk.record().binding().orElseThrow();
    final CrewPlan plan = new CrewPlan(binding.site(), desk.site().runs(), choices);
    Crews.of(server).change(roster -> roster.commit(player.getUuid(), plan));
    PlanRuns.of(server)
        .change(
            book -> {
              book.forget(binding.site(), desk.crew().id());
              desk.crew().members().stream()
                  .filter(member -> server.getPlayerManager().getPlayer(member) != null)
                  .map(member -> new PlanVisitor(desk.crew().id(), member))
                  .forEach(visitor -> book.seenOutside(binding.site(), visitor));
            });
    CrewNotices.announce(
        server,
        desk.crew(),
        PlanText.committed(player.getDisplayName(), BlueprintText.structure(binding), choices));
    show(board, true, SoundEvents.UI_CARTOGRAPHY_TABLE_TAKE_RESULT);
    return Optional.empty();
  }

  public static PlanSheet sheetFor(
      final ServerPlayerEntity player, final PlanBoardBlockEntity board) {
    return sheetFor(player, board.getPos(), deskFor(player, board));
  }

  private static PlanSheet sheetFor(
      final ServerPlayerEntity player, final BlockPos pos, final Desk desk) {
    final MinecraftServer server = player.getServerWorld().getServer();
    final BlueprintBinding binding = desk.record().binding().orElseThrow();
    return new PlanSheet(
        pos,
        binding.type(),
        desk.crew().leader().equals(player.getUuid()),
        crewInside(server, desk),
        PlanRuns.of(server).book().holdsTake(binding.site(), desk.crew().id()),
        ServerConfigHolder.current().heists().planBonus(),
        PlanCheck.waysOffered(desk.site(), desk.record()),
        desk.crew().members().stream()
            .map(member -> new PlanSheet.Member(member, CrewViews.nameOf(server, member)))
            .toList(),
        desk.crew()
            .planFor(binding.site())
            .filter(plan -> plan.run() == desk.site().runs())
            .map(CrewPlan::choices));
  }

  private static Desk deskFor(final ServerPlayerEntity player, final PlanBoardBlockEntity board) {
    if (board.blueprint().isEmpty()) {
      return Desk.refused(PlanRefusal.BOARD_EMPTY);
    }
    final Optional<Crew> crew = crewSharing(player, board);
    if (crew.isEmpty()) {
      return Desk.refused(PlanRefusal.OTHER_CREW);
    }
    final MinecraftServer server = player.getServerWorld().getServer();
    BlueprintItem.refresh(server, board.blueprint());
    final BlueprintRecord record = BlueprintItem.recordOf(board.blueprint());
    final Optional<VaultSite> site = BlueprintItem.siteOf(server, record);
    if (record.outOfDate() || site.isEmpty()) {
      return Desk.refused(PlanRefusal.OUT_OF_DATE);
    }
    return new Desk(Optional.empty(), crew.get(), record, site.get());
  }

  private static boolean crewInside(final MinecraftServer server, final Desk desk) {
    final ServerWorld world =
        server.getWorld(desk.record().binding().orElseThrow().site().dimension());
    return desk.crew().members().stream()
        .anyMatch(member -> PlanPresence.inside(world, desk.site(), member));
  }

  private static boolean coverBlown(final MinecraftServer server, final Desk desk) {
    final CoverLedger covers =
        CoverLedger.of(server.getWorld(desk.record().binding().orElseThrow().site().dimension()));
    return desk.crew().members().stream()
        .anyMatch(member -> covers.burned(desk.site().key(), member));
  }

  private static boolean pinned(final ServerPlayerEntity player, final PlanBoardBlockEntity board) {
    return board.pinnedBy().filter(player.getUuid()::equals).isPresent();
  }

  private static Optional<Crew> crewOn(
      final MinecraftServer server, final PlanBoardBlockEntity board) {
    return board.crew().flatMap(Crews.of(server).roster()::byId);
  }

  private static Optional<Crew> crewSharing(
      final ServerPlayerEntity player, final PlanBoardBlockEntity board) {
    return crewOn(player.getServer(), board).filter(crew -> crew.has(player.getUuid()));
  }

  private static boolean isPlanGear(final Identifier id) {
    return Registries.ITEM
        .getOrEmpty(id)
        .filter(item -> item.getDefaultStack().isIn(PlanBoards.GEAR))
        .isPresent();
  }

  private static void show(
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

  private record Desk(
      Optional<PlanRefusal> refusal, Crew crew, BlueprintRecord record, VaultSite site) {

    private static Desk refused(final PlanRefusal refusal) {
      return new Desk(Optional.of(refusal), null, null, null);
    }
  }
}
