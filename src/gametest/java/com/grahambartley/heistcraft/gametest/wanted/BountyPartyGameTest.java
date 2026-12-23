package com.grahambartley.heistcraft.gametest.wanted;

import com.grahambartley.heistcraft.config.HeistCraftConfig;
import com.grahambartley.heistcraft.config.ServerConfigHolder;
import com.grahambartley.heistcraft.config.ServerConfigService;
import com.grahambartley.heistcraft.gametest.ConnectedTestPlayer;
import com.grahambartley.heistcraft.gametest.vault.VaultTestRig;
import com.grahambartley.heistcraft.vault.enemy.CountingOrderEntity;
import com.grahambartley.heistcraft.vault.enemy.VaultEnemies;
import com.grahambartley.heistcraft.wanted.WantedLevels;
import com.grahambartley.heistcraft.wanted.WantedLook;
import com.grahambartley.heistcraft.wanted.WantedRecord;
import com.grahambartley.heistcraft.wanted.WantedRecords;
import com.grahambartley.heistcraft.wanted.bounty.BountyGround;
import com.grahambartley.heistcraft.wanted.bounty.BountyParties;
import com.grahambartley.heistcraft.wanted.bounty.BountyParty;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.IntStream;
import java.util.stream.Stream;
import net.fabricmc.fabric.api.gametest.v1.FabricGameTest;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.test.GameTest;
import net.minecraft.test.TestContext;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.util.math.GlobalPos;
import net.minecraft.world.Heightmap;
import net.minecraft.world.World;

public final class BountyPartyGameTest implements FabricGameTest {

  private static final String TEMPLATE = VaultTestRig.TEMPLATE;
  private static final BlockPos STAND = new BlockPos(1, 1, 2);
  private static final BlockPos OPEN_COUNTRY = new BlockPos(120_008, 0, 120_008);
  private static final BlockPos NEAR_HOME = new BlockPos(140_008, 0, 140_008);
  private static final int RING_CHUNKS = 7;
  private static final int CHUNKS_PER_TICK = 5;

  private static void whenTicking(
      final TestContext context, final List<ChunkPos> chunks, final Runnable then) {
    final ServerWorld world = context.getWorld();
    for (int at = 0; at < chunks.size(); at++) {
      final ChunkPos chunk = chunks.get(at);
      context.runAtTick(
          1L + at / CHUNKS_PER_TICK, () -> world.setChunkForced(chunk.x, chunk.z, true));
    }
    context.runAtTick(
        2L + chunks.size() / CHUNKS_PER_TICK,
        () -> {
          world
              .getServer()
              .runTasks(
                  () ->
                      chunks.stream()
                          .allMatch(chunk -> world.shouldTickEntity(chunk.getCenterAtY(0))));
          try {
            then.run();
          } finally {
            chunks.forEach(chunk -> world.setChunkForced(chunk.x, chunk.z, false));
          }
        });
  }

  private static List<ChunkPos> chunksAround(final BlockPos middle, final int reach) {
    return ChunkPos.stream(new ChunkPos(middle), reach).toList();
  }

  private static BlockPos ground(final ServerWorld world, final BlockPos column) {
    return world.getTopPosition(Heightmap.Type.MOTION_BLOCKING_NO_LEAVES, column);
  }

  private static ServerPlayerEntity hunted(final TestContext context) {
    final ServerPlayerEntity player =
        ConnectedTestPlayer.join(context).inSurvival().standingAt(context, STAND).player();
    WantedRecords.of(player.getServer())
        .change(
            player.getUuid(),
            record ->
                record.ranTheFailsafe(
                    WantedLook.of(player),
                    GlobalPos.create(World.OVERWORLD, player.getBlockPos())));
    return player;
  }

  private static void standOn(final ServerPlayerEntity player, final BlockPos feet) {
    player.setPosition(feet.toBottomCenterPos());
  }

  private static void seconds(final ServerPlayerEntity player, final int count) {
    IntStream.range(0, count).forEach(second -> BountyParties.second(player.getServer()));
  }

  private static Optional<BountyParty> partyAfter(final ServerPlayerEntity player) {
    return WantedRecords.of(player.getServer()).parties().stream()
        .filter(party -> party.target().equals(player.getUuid()))
        .findFirst();
  }

  private static List<Entity> members(final ServerPlayerEntity player, final BountyParty party) {
    return party.members().stream().map(id -> player.getServerWorld().getEntity(id)).toList();
  }

  private static double across(final Entity one, final Entity other) {
    return Math.hypot(one.getX() - other.getX(), one.getZ() - other.getZ());
  }

  private static BountyParty sendHere(final TestContext context, final ServerPlayerEntity player) {
    context.assertTrue(
        BountyParties.sendTo(
            player,
            Stream.of(STAND.east(3), STAND.east(4), STAND.east(5), STAND.east(6))
                .map(context::getAbsolutePos)
                .toList()),
        "A party is sent");
    return partyAfter(player).orElseThrow();
  }

  @GameTest(templateName = TEMPLATE, batchId = "bounty-schedule", tickLimit = 100)
  public void aPartyComesAFullIntervalAfterLevelThree(final TestContext context) {
    whenTicking(
        context,
        chunksAround(OPEN_COUNTRY, RING_CHUNKS),
        () -> {
          final ServerPlayerEntity player = hunted(context);
          standOn(player, ground(context.getWorld(), OPEN_COUNTRY));
          final int interval = ServerConfigHolder.current().wanted().bountyIntervalMinutes() * 60;
          seconds(player, interval - 1);
          context.assertTrue(partyAfter(player).isEmpty(), "A second before the interval ends");
          seconds(player, 1);
          final List<Entity> party = members(player, partyAfter(player).orElseThrow());
          context.assertEquals(
              List.of(
                  VaultEnemies.BAILIFF,
                  VaultEnemies.TURNKEY,
                  VaultEnemies.TURNKEY,
                  VaultEnemies.TURNKEY),
              party.stream().map(Entity::getType).toList(),
              "The party");
          for (final Entity member : party) {
            final double away = across(member, player);
            context.assertTrue(away >= 63.0 && away <= 97.0, "He starts " + away + " blocks away");
            context.assertEquals(
                ground(context.getWorld(), member.getBlockPos()),
                member.getBlockPos(),
                "He stands on the ground");
          }
          party.forEach(Entity::discard);
          ConnectedTestPlayer.finish(context, player);
        });
  }

  @GameTest(templateName = TEMPLATE, batchId = "bounty-home", tickLimit = 100)
  public void noPartyStartsNearWhereThePlayerRespawns(final TestContext context) {
    whenTicking(
        context,
        chunksAround(NEAR_HOME, 1),
        () -> {
          final ServerPlayerEntity player = hunted(context);
          final BlockPos start = ground(context.getWorld(), NEAR_HOME);
          standOn(player, start.west(80));
          final List<EntityType<?>> party = List.of(VaultEnemies.BAILIFF, VaultEnemies.TURNKEY);
          player.setSpawnPoint(World.OVERWORLD, start.east(44), 0.0f, true, false);
          context.assertEquals(
              List.of(), BountyGround.around(player, start, party), "Too close to home");
          player.setSpawnPoint(World.OVERWORLD, start.east(60), 0.0f, true, false);
          context.assertEquals(
              party.size(), BountyGround.around(player, start, party).size(), "Far from home");
          ConnectedTestPlayer.finish(context, player);
        });
  }

  @GameTest(templateName = TEMPLATE, batchId = "bounty-chase", tickLimit = 40)
  public void aPartyGivesUpAMinuteAfterLosingThePlayer(final TestContext context) {
    final ServerPlayerEntity player = hunted(context);
    final BountyParty party = sendHere(context, player);
    final List<Entity> members = members(player, party);
    player.setPosition(player.getPos().add(200.0, 0.0, 0.0));
    seconds(player, 59);
    context.assertTrue(partyAfter(player).isPresent(), "59 seconds away");
    seconds(player, 1);
    context.assertTrue(partyAfter(player).isEmpty(), "60 seconds away");
    context.assertTrue(members.stream().allMatch(Entity::isRemoved), "The party is gone");
    ConnectedTestPlayer.finish(context, player);
  }

  @GameTest(templateName = TEMPLATE, batchId = "bounty-chase-again", tickLimit = 40)
  public void comingBackInTimeKeepsThePartyOnTheHunt(final TestContext context) {
    final ServerPlayerEntity player = hunted(context);
    final List<Entity> members = members(player, sendHere(context, player));
    player.setPosition(player.getPos().add(200.0, 0.0, 0.0));
    seconds(player, 59);
    player.setPosition(player.getPos().add(-200.0, 0.0, 0.0));
    seconds(player, 1);
    player.setPosition(player.getPos().add(200.0, 0.0, 0.0));
    seconds(player, 59);
    context.assertTrue(partyAfter(player).isPresent(), "The minute starts again");
    members.forEach(Entity::discard);
    ConnectedTestPlayer.finish(context, player);
  }

  @GameTest(templateName = TEMPLATE, batchId = "bounty-off", tickLimit = 40)
  public void turningPartiesOffEndsOnlyTheParties(final TestContext context) {
    final ServerPlayerEntity player = hunted(context);
    final List<Entity> members = members(player, sendHere(context, player));
    final WantedRecords records = WantedRecords.of(player.getServer());
    seconds(player, 1);
    context.assertEquals(1, records.of(player.getUuid()).huntedSeconds(), "The next is on its way");
    final ServerConfigService service = ServerConfigHolder.service().orElseThrow();
    final HeistCraftConfig config = service.get();
    try {
      service.update(config.withWanted(config.wanted().withBountyPartiesEnabled(false)));
      seconds(player, 5);
      context.assertTrue(members.stream().allMatch(Entity::isRemoved), "The party is gone");
      context.assertEquals(WantedRecord.HUNTED, WantedLevels.of(player), "The level stays");
      context.assertEquals(
          1, records.of(player.getUuid()).huntedSeconds(), "No other party gets closer");
    } finally {
      service.update(config);
    }
    ConnectedTestPlayer.finish(context, player);
  }

  @GameTest(templateName = TEMPLATE, batchId = "bounty-stragglers", tickLimit = 40)
  public void aGuardWhosePartyIsOverVanishesWhenHeLoads(final TestContext context) {
    final ServerWorld world = context.getWorld();
    final CountingOrderEntity straggler = VaultEnemies.TURNKEY.create(world);
    straggler.setAiDisabled(true);
    straggler.joinBountyParty(UUID.randomUUID(), UUID.randomUUID());
    straggler.refreshPositionAndAngles(context.getAbsolutePos(STAND), 0.0f, 0.0f);
    final CountingOrderEntity guard = context.spawnEntity(VaultEnemies.TURNKEY, STAND.east(3));
    guard.setAiDisabled(true);
    context.assertTrue(world.spawnEntity(straggler), "He loads");
    BountyParties.second(world.getServer());
    context.assertTrue(straggler.isRemoved(), "He is gone");
    context.assertFalse(guard.isRemoved(), "An ordinary guard stays");
    context.complete();
  }

  @GameTest(templateName = TEMPLATE, batchId = "bounty-bodies", tickLimit = 40)
  public void aKilledHunterLeavesThePartyButHisBodyStays(final TestContext context) {
    final ServerPlayerEntity player = hunted(context);
    final CountingOrderEntity killed =
        (CountingOrderEntity) members(player, sendHere(context, player)).getFirst();
    killed.damage(killed.getDamageSources().generic(), Float.MAX_VALUE);
    context.assertFalse(
        partyAfter(player).orElseThrow().members().contains(killed.getUuid()),
        "He is off the party's list");
    context.assertTrue(killed.bountyParty().isEmpty(), "He hunts no more");
    context.assertFalse(killed.isRemoved(), "His body stays");
    ConnectedTestPlayer.finish(context, player);
  }
}
