package com.grahambartley.heistcraft.plan.board;

import com.grahambartley.heistcraft.config.ServerConfigHolder;
import com.grahambartley.heistcraft.crew.Crew;
import com.grahambartley.heistcraft.crew.CrewPlan;
import com.grahambartley.heistcraft.crew.CrewViews;
import com.grahambartley.heistcraft.crew.Crews;
import com.grahambartley.heistcraft.plan.BlueprintBinding;
import com.grahambartley.heistcraft.plan.BlueprintItem;
import com.grahambartley.heistcraft.plan.BlueprintRecord;
import com.grahambartley.heistcraft.plan.follow.PlanPresence;
import com.grahambartley.heistcraft.vault.disguise.CoverLedger;
import com.grahambartley.heistcraft.vault.site.VaultSite;
import com.grahambartley.heistcraft.vault.site.VaultWay;
import com.mojang.datafixers.util.Either;
import java.util.List;
import java.util.Optional;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;

public record OpenPlan(
    MinecraftServer server,
    Crew crew,
    BlueprintRecord record,
    BlueprintBinding binding,
    VaultSite site) {

  public static Either<PlanRefusal, OpenPlan> on(
      final ServerPlayerEntity player, final PlanBoardBlockEntity board) {
    if (board.blueprint().isEmpty()) {
      return Either.left(PlanRefusal.BOARD_EMPTY);
    }
    final Optional<Crew> crew = crewSharing(player, board);
    if (crew.isEmpty()) {
      return Either.left(PlanRefusal.OTHER_CREW);
    }
    final MinecraftServer server = player.getServerWorld().getServer();
    BlueprintItem.refresh(server, board.blueprint());
    final BlueprintRecord record = BlueprintItem.recordOf(board.blueprint());
    return vaultOf(server, record)
        .mapRight(
            site -> new OpenPlan(server, crew.get(), record, record.binding().orElseThrow(), site));
  }

  static Either<PlanRefusal, VaultSite> vaultOf(
      final MinecraftServer server, final BlueprintRecord record) {
    final Optional<VaultSite> site = BlueprintItem.siteOf(server, record);
    if (record.outOfDate() || site.isEmpty()) {
      return Either.left(PlanRefusal.OUT_OF_DATE);
    }
    return site.get().active() ? Either.right(site.get()) : Either.left(PlanRefusal.VAULT_RETIRED);
  }

  static Optional<Crew> crewOn(final MinecraftServer server, final PlanBoardBlockEntity board) {
    return board.crew().flatMap(Crews.of(server).roster()::byId);
  }

  static Optional<Crew> crewSharing(
      final ServerPlayerEntity player, final PlanBoardBlockEntity board) {
    return crewOn(player.getServer(), board).filter(crew -> crew.has(player.getUuid()));
  }

  public PlanSheet sheetFor(final ServerPlayerEntity player, final BlockPos pos) {
    return new PlanSheet(
        pos,
        binding.type(),
        crew.leader().equals(player.getUuid()),
        crewInside(),
        bonusAtStake(),
        ServerConfigHolder.current().heists().planBonus(),
        waysOffered(),
        crew.members().stream()
            .map(member -> new PlanSheet.Member(member, CrewViews.nameOf(server, member)))
            .toList(),
        plan().map(CrewPlan::choices));
  }

  List<VaultWay> waysOffered() {
    return PlanCheck.waysOffered(site, record);
  }

  boolean crewInside() {
    return crew.members().stream().anyMatch(member -> PlanPresence.inside(world(), site, member));
  }

  private boolean bonusAtStake() {
    return plan().isPresent()
        && crew.members().stream()
            .map(site.run()::clockOf)
            .flatMap(Optional::stream)
            .anyMatch(clock -> !clock.stopped());
  }

  private Optional<CrewPlan> plan() {
    return crew.planFor(binding.site()).filter(plan -> plan.run() == site.runs());
  }

  boolean coverBlown() {
    final CoverLedger covers = CoverLedger.of(world());
    return crew.members().stream().anyMatch(member -> covers.burned(site.key(), member));
  }

  private ServerWorld world() {
    return server.getWorld(binding.site().dimension());
  }
}
