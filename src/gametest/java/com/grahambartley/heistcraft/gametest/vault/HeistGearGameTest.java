package com.grahambartley.heistcraft.gametest.vault;

import com.grahambartley.heistcraft.HeistCraft;
import com.grahambartley.heistcraft.gametest.ConnectedTestPlayer;
import com.grahambartley.heistcraft.gametest.TestWaits;
import com.grahambartley.heistcraft.hearing.HeardNoises;
import com.grahambartley.heistcraft.lock.LockMetal;
import com.grahambartley.heistcraft.vault.VaultTypes;
import com.grahambartley.heistcraft.vault.enemy.TurnkeyEntity;
import com.grahambartley.heistcraft.vault.enemy.VaultEnemies;
import com.grahambartley.heistcraft.vault.enemy.WalkToNoiseGoal;
import com.grahambartley.heistcraft.vault.heat.HeatBand;
import com.grahambartley.heistcraft.vault.kit.gear.BreachingChargeEntity;
import com.grahambartley.heistcraft.vault.kit.gear.CaltropsEntity;
import com.grahambartley.heistcraft.vault.kit.gear.CaltropsField;
import com.grahambartley.heistcraft.vault.kit.gear.CrowbarItem;
import com.grahambartley.heistcraft.vault.kit.gear.HeistGear;
import com.grahambartley.heistcraft.vault.kit.gear.HeistMaskRecipe;
import com.grahambartley.heistcraft.vault.kit.gear.NoisemakerEntity;
import com.grahambartley.heistcraft.vault.kit.gear.PryTarget;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.stream.LongStream;
import net.fabricmc.fabric.api.gametest.v1.FabricGameTest;
import net.minecraft.block.Blocks;
import net.minecraft.command.argument.EntityAnchorArgumentType;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.MovementType;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.mob.HuskEntity;
import net.minecraft.entity.mob.ZombieEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.DyeItem;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.loot.LootTable;
import net.minecraft.loot.context.LootContextParameterSet;
import net.minecraft.loot.context.LootContextParameters;
import net.minecraft.loot.context.LootContextTypes;
import net.minecraft.recipe.RecipeType;
import net.minecraft.recipe.input.CraftingRecipeInput;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.screen.GenericContainerScreenHandler;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.state.property.Properties;
import net.minecraft.test.GameTest;
import net.minecraft.test.TestContext;
import net.minecraft.util.Hand;
import net.minecraft.util.Identifier;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.GameMode;

public final class HeistGearGameTest implements FabricGameTest {

  private static final String TEMPLATE = VaultTestRig.TEMPLATE;
  private static final String BATCH = "heist-gear";
  private static final BlockPos LEFT = new BlockPos(1, 1, 2);
  private static final BlockPos RIGHT = new BlockPos(7, 1, 2);
  private static final BlockPos MIDDLE = new BlockPos(4, 1, 2);
  private static final BlockPos BOUNDARY_WALL = new BlockPos(2, 1, 1);
  private static final BlockPos SHRUNK_SITE_CORNER = new BlockPos(0, 0, 1);
  private static final int ROLLS = 400;
  private static final int MAX_TICKS_TO_LAND = 40;
  private static final int CALTROPS_BITE_WITHIN = 40;
  private static final List<String> RECIPES =
      List.of(
          "noisemaker",
          "heist_mask",
          "crowbar",
          "glass_cutter",
          "grappling_hook",
          "breaching_charge",
          "caltrops",
          "wax_tablet",
          "wire_kit");

  private static VaultTestRig rig(final TestContext context) {
    return VaultTestRig.build(context, VaultTypes.WAYSTATION, LockMetal.GOLD);
  }

  private static TurnkeyEntity calmGuard(final TestContext context, final VaultTestRig rig) {
    final TurnkeyEntity guard =
        VaultEnemySupport.stationed(context, rig, VaultEnemies.TURNKEY, LEFT);
    guard.setAiDisabled(true);
    return guard;
  }

  @GameTest(templateName = TEMPLATE, batchId = "heist-gear-lure-near", tickLimit = 40)
  public void aThrownNoisemakerDrawsACalmGuardWithin16Blocks(final TestContext context) {
    final VaultTestRig rig = rig(context);
    final TurnkeyEntity guard = calmGuard(context, rig);
    final NoisemakerEntity noisemaker =
        context.spawnEntity(HeistGear.noisemakerEntity(), RIGHT.up(2));
    noisemaker.setVelocity(0.0, -0.5, 0.0);
    TestWaits.when(
        context,
        30,
        () -> HeardNoises.of(guard).isPresent(),
        "The guard should hear the noisemaker once it lands",
        () -> {
          context.assertTrue(
              new WalkToNoiseGoal(guard).canStart(), "A calm guard should walk to the noisemaker");
          context.assertTrue(rig.site().run().heat() == 0, "A noisemaker adds no heat");
          rig.finish();
        });
  }

  @GameTest(templateName = TEMPLATE, batchId = "heist-gear-lure-far", tickLimit = 20)
  public void aNoisemakerFartherThan16BlocksGoesUnheard(final TestContext context) {
    final VaultTestRig rig = rig(context);
    final TurnkeyEntity guard = calmGuard(context, rig);
    HeardNoises.lureGuards(context.getWorld(), context.getAbsolutePos(LEFT).west(20));
    context.assertTrue(HeardNoises.of(guard).isEmpty(), "A guard 20 blocks away hears nothing");
    context.assertFalse(new WalkToNoiseGoal(guard).canStart(), "The calm guard stays put");
    rig.finish();
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = 60)
  public void caltropsSlowACreatureThatWalksOnThem(final TestContext context) {
    final CaltropsEntity caltrops = context.spawnEntity(HeistGear.caltropsEntity(), MIDDLE);
    final ZombieEntity zombie = context.spawnEntity(EntityType.ZOMBIE, MIDDLE.east(2));
    zombie.setAiDisabled(true);
    context.waitAndRun(
        10,
        () -> {
          zombie.refreshPositionAndAngles(
              caltrops.getX(), caltrops.getY() + 1.0, caltrops.getZ(), 0.0f, 0.0f);
          zombie.move(MovementType.SELF, new Vec3d(0.0, -2.0, 0.0));
          TestWaits.when(
              context,
              CALTROPS_BITE_WITHIN,
              () -> zombie.hasStatusEffect(StatusEffects.SLOWNESS),
              "A creature standing in caltrops should be slowed",
              () -> {
                context.expectEntityHasEffect(
                    zombie, StatusEffects.SLOWNESS, CaltropsField.SLOWNESS_AMPLIFIER);
                context.complete();
              });
        });
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = 20)
  public void caltropsLeaveACreatureBesideThemAlone(final TestContext context) {
    final CaltropsEntity caltrops = context.spawnEntity(HeistGear.caltropsEntity(), LEFT);
    final ZombieEntity zombie = context.spawnEntity(EntityType.ZOMBIE, LEFT.east(2));
    zombie.setAiDisabled(true);
    zombie.move(MovementType.SELF, new Vec3d(0.0, -2.0, 0.0));
    final Vec3d spawned = caltrops.getPos();
    context.waitAndRun(
        15,
        () -> {
          context.assertTrue(zombie.isOnGround(), "The zombie should stand beside the caltrops");
          context.assertFalse(
              zombie.hasStatusEffect(StatusEffects.SLOWNESS), "Only the 3 by 3 field slows");
          context.assertTrue(
              caltrops.isAlive()
                  && Math.abs(caltrops.getX() - spawned.x) < 0.01
                  && Math.abs(caltrops.getZ() - spawned.z) < 0.01,
              "The caltrops stay where they fell");
          context.complete();
        });
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = 20)
  public void aBreachingChargeWillNotStickToAWallThatIsNotWeak(final TestContext context) {
    context.setBlockState(MIDDLE, Blocks.STONE);
    final PlayerEntity player = context.createMockPlayer(GameMode.SURVIVAL);
    final ItemStack charge = new ItemStack(HeistGear.breachingCharge());
    context.useStackOnBlock(player, charge, MIDDLE, Direction.UP);
    context.assertTrue(charge.getCount() == 1, "The charge should stay in hand");
    context.dontExpectEntity(HeistGear.breachingChargeEntity());
    context.complete();
  }

  @GameTest(templateName = TEMPLATE, batchId = "heist-gear-burst", tickLimit = 140)
  public void aBreachingChargeBurstsBreakingNoBlockAndRaisesAlarm(final TestContext context) {
    final VaultTestRig rig = rig(context);
    context.setBlockState(MIDDLE, Blocks.STONE);
    context.setBlockState(MIDDLE.east(), Blocks.GLASS);
    final ServerWorld world = context.getWorld();
    world.spawnEntity(
        BreachingChargeEntity.placedOn(world, context.getAbsolutePos(MIDDLE), Direction.UP, null));
    TestWaits.when(
        context,
        BreachingChargeEntity.FUSE_TICKS + 30,
        () -> rig.site().run().band() == HeatBand.ALARM,
        "The burst should raise heat to alarm",
        () -> {
          context.expectBlock(Blocks.STONE, MIDDLE);
          context.expectBlock(Blocks.GLASS, MIDDLE.east());
          context.dontExpectEntity(HeistGear.breachingChargeEntity());
          rig.finish();
        });
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = 20)
  public void aNoisemakerThatHitsACreatureDropsToTheGroundAndRings(final TestContext context) {
    final ZombieEntity zombie = context.spawnEntity(EntityType.ZOMBIE, MIDDLE);
    zombie.setAiDisabled(true);
    final NoisemakerEntity noisemaker =
        context.spawnEntity(HeistGear.noisemakerEntity(), new Vec3d(1.5, 2.5, 2.5));
    noisemaker.setVelocity(0.8, 0.0, 0.0);
    final double thrownFrom = noisemaker.getX();
    noisemaker.tick();
    context.assertTrue(
        noisemaker.getX() > thrownFrom && !noisemaker.isRinging(),
        "The noisemaker should fly before it strikes, at x " + noisemaker.getX());
    context.assertTrue(
        noisemaker.stuckFacing().isEmpty(), "A noisemaker should not stand while in flight");
    for (int tick = 0; tick < MAX_TICKS_TO_LAND && !hasLanded(noisemaker); tick++) {
      noisemaker.tick();
    }
    context.assertTrue(
        hasLanded(noisemaker),
        "A noisemaker that hits a creature should land and ring, at "
            + noisemaker.getPos()
            + ", ringing: "
            + noisemaker.isRinging());
    BlockPos floor = context.getAbsolutePos(MIDDLE);
    while (context.getWorld().getBlockState(floor).isAir()) {
      floor = floor.down();
    }
    context.assertTrue(
        Math.abs(noisemaker.getY() - (floor.getY() + 1.0)) < 0.01,
        "The noisemaker should rest on the floor, at y " + noisemaker.getY());
    context.assertTrue(
        Math.abs(noisemaker.getX() - zombie.getX()) < zombie.getWidth(),
        "The noisemaker should stop where it struck the creature");
    context.assertTrue(
        noisemaker.getVelocity().horizontalLength() == 0.0,
        "A ringing noisemaker should not slide");
    context.assertTrue(
        noisemaker.stuckFacing().filter(up -> up.y == 1.0).isPresent(),
        "A landed noisemaker should stand upright, facing " + noisemaker.stuckFacing());
    context.killAllEntities();
    context.complete();
  }

  private static boolean hasLanded(final NoisemakerEntity noisemaker) {
    return noisemaker.isRinging() && noisemaker.isOnGround();
  }

  @GameTest(templateName = TEMPLATE, batchId = "heist-gear-burst-blame", tickLimit = 140)
  public void aBreachingChargeHurtsACreatureNearbyInThePlacersName(final TestContext context) {
    final ServerPlayerEntity placer =
        ConnectedTestPlayer.join(context).standingAt(context, RIGHT).player();
    final HuskEntity husk = context.spawnEntity(EntityType.HUSK, MIDDLE.up());
    husk.setAiDisabled(true);
    final ServerWorld world = context.getWorld();
    context.setBlockState(MIDDLE, Blocks.STONE);
    world.spawnEntity(
        BreachingChargeEntity.placedOn(
            world, context.getAbsolutePos(MIDDLE), Direction.UP, placer));
    TestWaits.when(
        context,
        BreachingChargeEntity.FUSE_TICKS + 30,
        () -> husk.getHealth() < husk.getMaxHealth(),
        "The burst should hurt a creature beside it",
        () -> {
          context.assertTrue(
              husk.getRecentDamageSource() != null
                  && husk.getRecentDamageSource().getAttacker() == placer,
              "The player who placed the charge should get the blame");
          context.killAllEntities(HuskEntity.class);
          ConnectedTestPlayer.finish(context, placer);
        });
  }

  @GameTest(templateName = TEMPLATE, batchId = "heist-gear-burst-outside", tickLimit = 140)
  public void aBreachingChargeOnTheOutsideOfAVaultWallRaisesAlarm(final TestContext context) {
    final VaultTestRig rig = rig(context);
    VaultEnemySupport.shrinkBounds(context, rig, SHRUNK_SITE_CORNER, VaultTestRig.WARD_MAX);
    context.setBlockState(BOUNDARY_WALL, Blocks.STONE);
    final ServerWorld world = context.getWorld();
    final BreachingChargeEntity charge =
        BreachingChargeEntity.placedOn(
            world, context.getAbsolutePos(BOUNDARY_WALL), Direction.NORTH, null);
    context.assertTrue(
        !rig.site().bounds().contains(charge.getBlockPos()),
        "The charge should sit outside the vault for this test to mean anything");
    context.assertTrue(
        context.getTestBox().contains(charge.getPos()),
        "The charge should sit inside the test area, where the game keeps entities ticking");
    world.spawnEntity(charge);
    TestWaits.when(
        context,
        BreachingChargeEntity.FUSE_TICKS + 30,
        () -> rig.site().run().band() == HeatBand.ALARM,
        "A charge on the outside face of a vault wall should still raise heat to alarm",
        rig::finish);
  }

  @GameTest(templateName = TEMPLATE, batchId = "heist-gear-lure-arrived", tickLimit = 20)
  public void aGuardForgetsTheNoisemakerOnceHeReachesIt(final TestContext context) {
    final VaultTestRig rig = rig(context);
    final TurnkeyEntity guard = calmGuard(context, rig);
    HeardNoises.lureGuards(context.getWorld(), guard.getBlockPos());
    context.assertTrue(HeardNoises.of(guard).isPresent(), "The guard should hear the noisemaker");
    context.assertFalse(
        new WalkToNoiseGoal(guard).canStart(), "A guard standing on the spot has nothing to check");
    context.assertTrue(HeardNoises.of(guard).isEmpty(), "The guard should forget the noisemaker");
    rig.finish();
  }

  @GameTest(templateName = TEMPLATE, batchId = "heist-gear-caltrops-life", tickLimit = 1240)
  public void caltropsCrumbleAfterAMinute(final TestContext context) {
    final CaltropsEntity caltrops = context.spawnEntity(HeistGear.caltropsEntity(), MIDDLE);
    context.waitAndRun(
        1180,
        () -> {
          context.assertTrue(caltrops.isAlive(), "Caltrops should last a minute");
          TestWaits.when(
              context,
              40,
              () -> caltrops.isRemoved(),
              "Caltrops should be gone after a minute",
              context::complete);
        });
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = 20)
  public void aCrowbarHeldOnAGrateForFourSecondsPriesItOpen(final TestContext context) {
    context.setBlockState(MIDDLE, Blocks.IRON_TRAPDOOR);
    final ServerPlayerEntity player = prier(context);
    CrowbarItem.startPrying(
        player, Hand.MAIN_HAND, context.getAbsolutePos(MIDDLE), PryTarget.SEWER_GRATE);
    hold(player, 79);
    context.assertFalse(
        context.getBlockState(MIDDLE).get(Properties.OPEN), "The grate holds until 4 seconds");
    context.assertTrue(player.isUsingItem(), "The player should still be prying");
    hold(player, 1);
    context.assertTrue(
        context.getBlockState(MIDDLE).get(Properties.OPEN), "The grate opens at 4 seconds");
    context.assertFalse(player.isUsingItem(), "Prying ends once the grate opens");
    ConnectedTestPlayer.finish(context, player);
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = 20)
  public void aCrowbarHeldOnACrateForOneSecondBreaksIt(final TestContext context) {
    context.setBlockState(MIDDLE, Blocks.BARREL);
    final ServerPlayerEntity player = prier(context);
    CrowbarItem.startPrying(
        player, Hand.MAIN_HAND, context.getAbsolutePos(MIDDLE), PryTarget.SUPPLY_CRATE);
    hold(player, 19);
    context.expectBlock(Blocks.BARREL, MIDDLE);
    hold(player, 1);
    context.expectBlock(Blocks.AIR, MIDDLE);
    ConnectedTestPlayer.finish(context, player);
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = 20)
  public void aCrowbarRightClickOnABarrelThatIsNoCrateOpensTheBarrel(final TestContext context) {
    context.setBlockState(MIDDLE, Blocks.BARREL);
    final ServerPlayerEntity player = prier(context);
    final BlockPos barrel = context.getAbsolutePos(MIDDLE);
    player.interactionManager.interactBlock(
        player,
        context.getWorld(),
        player.getMainHandStack(),
        Hand.MAIN_HAND,
        new BlockHitResult(Vec3d.ofCenter(barrel), Direction.UP, barrel, false));
    context.assertFalse(player.isUsingItem(), "A barrel outside the crate tag is not pried");
    context.assertTrue(
        player.currentScreenHandler instanceof GenericContainerScreenHandler,
        "The barrel should open as it would for any other item");
    player.closeHandledScreen();
    context.expectBlock(Blocks.BARREL, MIDDLE);
    ConnectedTestPlayer.finish(context, player);
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = 20)
  public void lookingAwayFromTheGrateStopsThePry(final TestContext context) {
    context.setBlockState(MIDDLE, Blocks.IRON_TRAPDOOR);
    final ServerPlayerEntity player = prier(context);
    CrowbarItem.startPrying(
        player, Hand.MAIN_HAND, context.getAbsolutePos(MIDDLE), PryTarget.SEWER_GRATE);
    hold(player, 40);
    player.lookAt(
        EntityAnchorArgumentType.EntityAnchor.EYES,
        Vec3d.ofCenter(context.getAbsolutePos(LEFT.west(3).up(3))));
    hold(player, 80);
    context.assertFalse(player.isUsingItem(), "Looking away should stop the pry");
    context.assertFalse(
        context.getBlockState(MIDDLE).get(Properties.OPEN), "The grate should stay shut");
    ConnectedTestPlayer.finish(context, player);
  }

  private static ServerPlayerEntity prier(final TestContext context) {
    context.setBlockState(LEFT.down(), Blocks.STONE);
    final ServerPlayerEntity player =
        ConnectedTestPlayer.join(context).inSurvival().standingAt(context, LEFT).player();
    player.setStackInHand(Hand.MAIN_HAND, new ItemStack(HeistGear.crowbar()));
    player.lookAt(
        EntityAnchorArgumentType.EntityAnchor.EYES,
        Vec3d.ofBottomCenter(context.getAbsolutePos(MIDDLE)).add(0.0, 0.1, 0.0));
    return player;
  }

  private static void hold(final ServerPlayerEntity player, final int ticks) {
    for (int tick = 0; tick < ticks; tick++) {
      player.playerTick();
    }
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = 20)
  public void aPlayerHoldingACrowbarStrikesForFive(final TestContext context) {
    final ServerPlayerEntity player =
        ConnectedTestPlayer.join(context).inSurvival().standingAt(context, LEFT).player();
    player.setStackInHand(Hand.MAIN_HAND, new ItemStack(HeistGear.crowbar()));
    player.playerTick();
    final double damage = player.getAttributeValue(EntityAttributes.GENERIC_ATTACK_DAMAGE);
    context.assertTrue(damage == 5.0, "A crowbar should strike for 5, not " + damage);
    ConnectedTestPlayer.finish(context, player);
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = 20)
  public void aCrowbarPriesATrapdoorOpenWithoutBreakingIt(final TestContext context) {
    context.setBlockState(MIDDLE, Blocks.IRON_TRAPDOOR);
    final ServerPlayerEntity player =
        ConnectedTestPlayer.join(context).inSurvival().standingAt(context, LEFT).player();
    CrowbarItem.pry(
        context.getWorld(), context.getAbsolutePos(MIDDLE), player, PryTarget.SEWER_GRATE);
    context.checkBlockState(
        MIDDLE,
        state -> state.isOf(Blocks.IRON_TRAPDOOR) && state.get(Properties.OPEN),
        () -> "The trapdoor should be pried open in place");
    ConnectedTestPlayer.finish(context, player);
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = 20)
  public void aCrowbarPriesABarrelApartAndItDrops(final TestContext context) {
    context.setBlockState(MIDDLE, Blocks.BARREL);
    final ServerPlayerEntity player =
        ConnectedTestPlayer.join(context).inSurvival().standingAt(context, LEFT).player();
    CrowbarItem.pry(
        context.getWorld(), context.getAbsolutePos(MIDDLE), player, PryTarget.SUPPLY_CRATE);
    context.expectBlock(Blocks.AIR, MIDDLE);
    context.expectItemAt(Items.BARREL, MIDDLE, 1.0);
    ConnectedTestPlayer.finish(context, player);
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = 20)
  public void aBreachingChargeOpensTheWholeWeakWallAndNothingElse(final TestContext context) {
    context.setBlockState(MIDDLE, Blocks.CRACKED_STONE_BRICKS);
    context.setBlockState(MIDDLE.up(), Blocks.CRACKED_STONE_BRICKS);
    context.setBlockState(MIDDLE.east(), Blocks.STONE_BRICKS);
    final Set<BlockPos> opened =
        BreachingChargeEntity.openWall(
            context.getWorld(),
            context.getAbsolutePos(MIDDLE),
            state -> state.isOf(Blocks.CRACKED_STONE_BRICKS),
            null);
    context.assertTrue(opened.size() == 2, "Both weak blocks should open, not " + opened.size());
    context.expectBlock(Blocks.AIR, MIDDLE);
    context.expectBlock(Blocks.AIR, MIDDLE.up());
    context.expectBlock(Blocks.STONE_BRICKS, MIDDLE.east());
    context.complete();
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = 20)
  public void everyGearRecipeLoads(final TestContext context) {
    final var recipes = context.getWorld().getRecipeManager();
    for (final String name : RECIPES) {
      context.assertTrue(
          recipes.get(Identifier.of(HeistCraft.MOD_ID, name)).isPresent(),
          "Missing recipe " + name);
    }
    context.complete();
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = 20)
  public void threeIronIngotsInALineMakeACrowbar(final TestContext context) {
    final ItemStack made =
        craft(
            context,
            Items.AIR,
            Items.AIR,
            Items.IRON_INGOT,
            Items.AIR,
            Items.IRON_INGOT,
            Items.AIR,
            Items.IRON_INGOT,
            Items.AIR,
            Items.AIR);
    context.assertTrue(made.isOf(HeistGear.crowbar()), "Expected a crowbar, got " + made);
    context.complete();
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = 20)
  public void aCrossbowATripwireHookAndFourStringMakeAGrapplingHook(final TestContext context) {
    final ItemStack made =
        craft(
            context,
            Items.CROSSBOW,
            Items.TRIPWIRE_HOOK,
            Items.STRING,
            Items.STRING,
            Items.STRING,
            Items.STRING,
            Items.AIR,
            Items.AIR,
            Items.AIR);
    context.assertTrue(
        made.isOf(HeistGear.grapplingHook()), "Expected a grappling hook, got " + made);
    context.assertEquals(made.getCount(), 1, "hooks made");
    context.complete();
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = 20)
  public void leatherAndADyeMakeADyedMask(final TestContext context) {
    final ItemStack made =
        craft(
            context,
            Items.LEATHER,
            Items.LEATHER,
            Items.LEATHER,
            Items.BLACK_DYE,
            Items.AIR,
            Items.AIR,
            Items.AIR,
            Items.AIR,
            Items.AIR);
    context.assertTrue(made.isOf(HeistGear.heistMask()), "Expected a heist mask, got " + made);
    context.assertTrue(
        made.contains(DataComponentTypes.DYED_COLOR), "The mask should take the dye's colour");
    context.assertTrue(
        ItemStack.areItemsAndComponentsEqual(
            made, HeistMaskRecipe.maskDyed((DyeItem) Items.BLACK_DYE)),
        "It should match a mask dyed black");
    context.complete();
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = 40)
  public void aKilledTurnkeyOrClerkDropsAUniformAQuarterOfTheTime(final TestContext context) {
    for (final String name : List.of("turnkey", "clerk")) {
      final long uniforms = uniformsDropped(context, name);
      context.assertTrue(
          uniforms > ROLLS / 6 && uniforms < ROLLS / 3,
          name + " dropped " + uniforms + " uniforms in " + ROLLS + " kills");
    }
    context.complete();
  }

  private static long uniformsDropped(final TestContext context, final String name) {
    final ServerWorld world = context.getWorld();
    final TurnkeyEntity victim = context.spawnEntity(VaultEnemies.TURNKEY, MIDDLE);
    victim.setAiDisabled(true);
    final LootTable table =
        world
            .getServer()
            .getReloadableRegistries()
            .getLootTable(
                RegistryKey.of(
                    RegistryKeys.LOOT_TABLE, Identifier.of(HeistCraft.MOD_ID, "entities/" + name)));
    final LootContextParameterSet params =
        new LootContextParameterSet.Builder(world)
            .add(LootContextParameters.THIS_ENTITY, victim)
            .add(LootContextParameters.ORIGIN, victim.getPos())
            .add(LootContextParameters.DAMAGE_SOURCE, world.getDamageSources().generic())
            .build(LootContextTypes.ENTITY);
    final long dropped =
        LongStream.range(0, ROLLS)
            .filter(
                seed ->
                    table.generateLoot(params, seed).stream()
                        .anyMatch(stack -> stack.isOf(HeistGear.uniform())))
            .count();
    victim.discard();
    return dropped;
  }

  private static ItemStack craft(final TestContext context, final Item... grid) {
    final List<ItemStack> stacks = new ArrayList<>();
    for (final Item item : grid) {
      stacks.add(new ItemStack(item));
    }
    final CraftingRecipeInput input = CraftingRecipeInput.create(3, 3, stacks);
    final ServerWorld world = context.getWorld();
    return world
        .getRecipeManager()
        .getFirstMatch(RecipeType.CRAFTING, input, world)
        .map(recipe -> recipe.value().craft(input, world.getRegistryManager()))
        .orElse(ItemStack.EMPTY);
  }
}
