package com.grahambartley.heistcraft.gametest.vault;

import com.grahambartley.heistcraft.gametest.ConnectedTestPlayer;
import com.grahambartley.heistcraft.gametest.TestWaits;
import com.grahambartley.heistcraft.lock.LockFeedback;
import com.grahambartley.heistcraft.lock.LockItems;
import com.grahambartley.heistcraft.lock.LockMetal;
import com.grahambartley.heistcraft.vault.VaultTypes;
import com.grahambartley.heistcraft.vault.enemy.TurnkeyEntity;
import com.grahambartley.heistcraft.vault.enemy.VaultEnemies;
import com.grahambartley.heistcraft.vault.failsafe.VaultRestoration;
import com.grahambartley.heistcraft.vault.failsafe.VaultRestores;
import com.grahambartley.heistcraft.vault.heat.HeatSource;
import com.grahambartley.heistcraft.vault.heat.VaultSculkCreep;
import com.grahambartley.heistcraft.vault.kit.gear.HeistGear;
import com.grahambartley.heistcraft.vault.kit.gear.NoisemakerEntity;
import com.grahambartley.heistcraft.vault.loot.VaultItems;
import com.grahambartley.heistcraft.vault.seal.VaultWards;
import com.grahambartley.heistcraft.vault.site.VaultFixture;
import net.fabricmc.fabric.api.gametest.v1.FabricGameTest;
import net.minecraft.block.Blocks;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.projectile.thrown.SnowballEntity;
import net.minecraft.entity.vehicle.MinecartEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.test.GameTest;
import net.minecraft.test.TestContext;
import net.minecraft.util.Hand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.GameMode;
import net.minecraft.world.event.GameEvent;

public final class VaultSculkGameTest implements FabricGameTest {

  private static final String BATCH = "vault-sculk";
  private static final String TEMPLATE = VaultTestRig.TEMPLATE;
  private static final int LIMIT = 100;
  private static final int HEARD_TICKS = 30;
  private static final int SENSOR_RESET_TICKS = 70;
  private static final BlockPos SENSOR = new BlockPos(6, 1, 2);
  private static final BlockPos NOISE = new BlockPos(2, 1, 2);
  private static final BlockPos CATALYST = new BlockPos(1, 0, 0);
  private static final BlockPos FIXTURE_ROW = new BlockPos(1, 0, -1);

  private static VaultTestRig reserve(final TestContext context) {
    final VaultTestRig rig =
        VaultTestRig.build(context, VaultTypes.DEEP_RESERVE, LockMetal.DIAMOND);
    context.setBlockState(SENSOR, Blocks.SCULK_SENSOR);
    return rig;
  }

  private static ServerPlayerEntity picker(final TestContext context, final ItemStack pick) {
    final ServerPlayerEntity player =
        ConnectedTestPlayer.join(context)
            .inSurvival()
            .standingAt(context, VaultTestRig.OUTSIDE)
            .player();
    player.setStackInHand(Hand.MAIN_HAND, pick);
    return player;
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = LIMIT)
  public void aPlayersNoiseAtASensorRaisesHeat(TestContext context) {
    final VaultTestRig rig = reserve(context);
    final ServerPlayerEntity player = picker(context, ItemStack.EMPTY);
    context.waitAndRun(
        2,
        () -> {
          context
              .getWorld()
              .emitGameEvent(player, GameEvent.BLOCK_ACTIVATE, context.getAbsolutePos(NOISE));
          context.waitAndRun(
              HEARD_TICKS,
              () -> {
                context.assertTrue(
                    rig.site().run().heat() == HeatSource.SCULK_NOISE.heat(),
                    "Heat should rise by one noise, got " + rig.site().run().heat());
                rig.finish(player);
              });
        });
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = LIMIT)
  public void aNoiseWithNoPlayerBehindItStaysQuiet(TestContext context) {
    final VaultTestRig rig = reserve(context);
    context.waitAndRun(
        2,
        () -> {
          context
              .getWorld()
              .emitGameEvent(null, GameEvent.BLOCK_ACTIVATE, context.getAbsolutePos(NOISE));
          context.waitAndRun(
              HEARD_TICKS,
              () -> {
                context.assertTrue(rig.site().run().heat() == 0, "A quiet Reserve stays quiet");
                rig.finish();
              });
        });
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = LIMIT)
  public void aGuardsNoiseStaysQuiet(TestContext context) {
    final VaultTestRig rig = reserve(context);
    final TurnkeyEntity turnkey =
        VaultEnemySupport.stationed(context, rig, VaultEnemies.TURNKEY, NOISE);
    turnkey.setAiDisabled(true);
    context.waitAndRun(
        2,
        () -> {
          context
              .getWorld()
              .emitGameEvent(turnkey, GameEvent.BLOCK_ACTIVATE, context.getAbsolutePos(NOISE));
          context.waitAndRun(
              HEARD_TICKS,
              () -> {
                context.assertTrue(rig.site().run().heat() == 0, "A guard is not a noise");
                turnkey.discard();
                rig.finish();
              });
        });
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = LIMIT * 2)
  public void aPlayerInAMinecartIsHeard(TestContext context) {
    final VaultTestRig rig = reserve(context);
    final ServerPlayerEntity player = picker(context, ItemStack.EMPTY);
    final MinecartEntity cart = context.spawnEntity(EntityType.MINECART, NOISE);
    player.startRiding(cart, true);
    context.waitAndRun(
        SENSOR_RESET_TICKS,
        () -> {
          rig.heatTo(0);
          context
              .getWorld()
              .emitGameEvent(cart, GameEvent.BLOCK_ACTIVATE, context.getAbsolutePos(NOISE));
          context.waitAndRun(
              HEARD_TICKS,
              () -> {
                context.assertTrue(rig.site().run().heat() > 0, "A rider should be heard");
                player.stopRiding();
                cart.discard();
                rig.finish(player);
              });
        });
  }

  private void throwSnowball(final TestContext context, final ServerPlayerEntity owner) {
    final SnowballEntity snowball = context.spawnEntity(EntityType.SNOWBALL, NOISE.up(2));
    snowball.setOwner(owner);
    snowball.setVelocity(0.0, -0.5, 0.0);
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = LIMIT)
  public void aThrownSnowballIsAPlayersDistraction(TestContext context) {
    final VaultTestRig rig = reserve(context);
    final ServerPlayerEntity player = picker(context, ItemStack.EMPTY);
    context.waitAndRun(
        2,
        () -> {
          throwSnowball(context, player);
          context.waitAndRun(
              HEARD_TICKS,
              () -> {
                context.assertTrue(rig.site().run().heat() > 0, "A snowball should be heard");
                rig.finish(player);
              });
        });
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = LIMIT)
  public void aThrownNoisemakerIsNotHeardBySculk(TestContext context) {
    final VaultTestRig rig = reserve(context);
    final ServerPlayerEntity player = picker(context, ItemStack.EMPTY);
    context.waitAndRun(
        2,
        () -> {
          final NoisemakerEntity noisemaker =
              context.spawnEntity(HeistGear.noisemakerEntity(), NOISE.up(2));
          noisemaker.setOwner(player);
          noisemaker.setVelocity(0.0, -0.5, 0.0);
          context.waitAndRun(
              HEARD_TICKS,
              () -> {
                context.assertTrue(noisemaker.isRinging(), "The noisemaker should have landed");
                context.assertTrue(rig.site().run().heat() == 0, "A noisemaker adds no heat");
                rig.finish(player);
              });
        });
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = LIMIT)
  public void aSnowballFromNobodyStaysQuiet(TestContext context) {
    final VaultTestRig rig = reserve(context);
    context.waitAndRun(
        2,
        () -> {
          throwSnowball(context, null);
          context.waitAndRun(
              HEARD_TICKS,
              () -> {
                context.assertTrue(rig.site().run().heat() == 0, "Nobody threw it");
                rig.finish();
              });
        });
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = LIMIT)
  public void aPicksScrapeIsHeardByTheSensor(TestContext context) {
    final VaultTestRig rig = reserve(context);
    final ServerPlayerEntity player = picker(context, new ItemStack(LockItems.lockpick()));
    context.waitAndRun(
        2,
        () -> {
          LockFeedback.scrape(context.getWorld(), rig.door().origin(), player);
          context.waitAndRun(
              HEARD_TICKS,
              () -> {
                context.assertTrue(rig.site().run().heat() > 0, "A scrape should be heard");
                rig.finish(player);
              });
        });
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = LIMIT)
  public void theWhisperPickMakesNothingForASensorToHear(TestContext context) {
    final VaultTestRig rig = reserve(context);
    final ServerPlayerEntity player = picker(context, new ItemStack(VaultItems.whisperPick()));
    context.waitAndRun(
        2,
        () -> {
          LockFeedback.scrape(context.getWorld(), rig.door().origin(), player);
          context.waitAndRun(
              HEARD_TICKS,
              () -> {
                context.assertTrue(rig.site().run().heat() == 0, "A whisper should not be heard");
                rig.finish(player);
              });
        });
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = LIMIT)
  public void sculkCreepsTowardTheNoiseAndGoesWhenTheRoomReArms(TestContext context) {
    final VaultTestRig rig = reserve(context);
    final ServerWorld world = context.getWorld();
    context.setBlockState(CATALYST, Blocks.SCULK_CATALYST);
    for (int z = 1; z <= 3; z++) {
      context.setBlockState(new BlockPos(1, 0, z), Blocks.DEEPSLATE_TILES);
    }
    context.setBlockState(FIXTURE_ROW, Blocks.REDSTONE_LAMP);
    rig.with(VaultFixture.CATALYST, CATALYST);
    final BlockPos noise = context.getAbsolutePos(new BlockPos(1, 0, 3));
    VaultSculkCreep.grow(world, noise);
    context.expectBlock(Blocks.SCULK, new BlockPos(1, 0, 1));
    context.expectBlock(Blocks.DEEPSLATE_TILES, new BlockPos(1, 0, 2));
    VaultSculkCreep.grow(world, noise);
    context.expectBlock(Blocks.SCULK, new BlockPos(1, 0, 2));
    VaultSculkCreep.grow(world, context.getAbsolutePos(new BlockPos(0, 0, 0).add(1, 0, -3)));
    context.expectBlock(Blocks.REDSTONE_LAMP, FIXTURE_ROW);
    final long key = rig.site().key();
    VaultRestoration.rearm(world, rig.site());
    TestWaits.when(
        context,
        LIMIT / 2,
        () ->
            VaultRestores.of(world).jobs().stream()
                .noneMatch(job -> job.site() == key && !job.chunks().isEmpty()),
        "The re-arm should walk the whole site",
        () -> {
          context.expectBlock(Blocks.DEEPSLATE_TILES, new BlockPos(1, 0, 1));
          context.expectBlock(Blocks.DEEPSLATE_TILES, new BlockPos(1, 0, 2));
          rig.finish();
        });
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = LIMIT)
  public void aCreativePlayerIsNotHeard(TestContext context) {
    final VaultTestRig rig = reserve(context);
    final ServerPlayerEntity player =
        ConnectedTestPlayer.join(context).standingAt(context, VaultTestRig.OUTSIDE).player();
    player.changeGameMode(GameMode.CREATIVE);
    context.assertTrue(VaultWards.isExempt(player), "The test needs a creative player");
    context.waitAndRun(
        2,
        () -> {
          context
              .getWorld()
              .emitGameEvent(player, GameEvent.BLOCK_ACTIVATE, context.getAbsolutePos(NOISE));
          context.waitAndRun(
              HEARD_TICKS,
              () -> {
                context.assertTrue(rig.site().run().heat() == 0, "Creative stays unheard");
                rig.finish(player);
              });
        });
  }
}
