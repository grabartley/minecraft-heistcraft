package com.grahambartley.heistcraft.gametest.vault;

import com.grahambartley.heistcraft.config.VaultConfig;
import com.grahambartley.heistcraft.gametest.AdvancementTestSupport;
import com.grahambartley.heistcraft.gametest.ConnectedTestPlayer;
import com.grahambartley.heistcraft.gametest.TestSettings;
import com.grahambartley.heistcraft.lock.DoorLock;
import com.grahambartley.heistcraft.lock.DoorLocks;
import com.grahambartley.heistcraft.lock.LockMetal;
import com.grahambartley.heistcraft.vault.VaultTypes;
import com.grahambartley.heistcraft.vault.heat.HeatBand;
import com.grahambartley.heistcraft.vault.kit.ThermalDrillBlock;
import com.grahambartley.heistcraft.vault.kit.ThermalDrillBlockEntity;
import com.grahambartley.heistcraft.vault.kit.ThermalDrilling;
import com.grahambartley.heistcraft.vault.kit.VaultKit;
import java.util.Optional;
import net.fabricmc.fabric.api.gametest.v1.FabricGameTest;
import net.minecraft.block.BlockState;
import net.minecraft.entity.ItemEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.test.GameTest;
import net.minecraft.test.TestContext;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.GameMode;

public final class VaultDrillGameTest implements FabricGameTest {

  private static final String TEMPLATE = VaultTestRig.TEMPLATE;
  private static final String BATCH = "vault-drill";
  private static final int LIMIT = 100;
  private static final BlockPos GUARD = VaultTestRig.OUTSIDE;
  private static final BlockPos NEAR = new BlockPos(5, 1, 2);
  private static final BlockPos FAR = new BlockPos(4, 1, -12);

  private static ServerPlayerEntity holdingADrill(final TestContext context) {
    final ServerPlayerEntity player =
        ConnectedTestPlayer.join(context).inSurvival().standingAt(context, GUARD).player();
    player.setStackInHand(Hand.MAIN_HAND, new ItemStack(VaultKit.thermalDrill()));
    return player;
  }

  private static BlockPos spot(final VaultTestRig rig) {
    return rig.door().origin().north();
  }

  private static ThermalDrillBlockEntity drillOn(
      final TestContext context, final VaultTestRig rig) {
    return (ThermalDrillBlockEntity) context.getWorld().getBlockEntity(spot(rig));
  }

  private static BlockState stateOf(final TestContext context, final VaultTestRig rig) {
    return context.getWorld().getBlockState(spot(rig));
  }

  private static void moveTo(
      final TestContext context, final ServerPlayerEntity player, final BlockPos relative) {
    final BlockPos to = context.getAbsolutePos(relative);
    player.refreshPositionAndAngles(to.getX() + 0.5, to.getY(), to.getZ() + 0.5, 0.0f, 0.0f);
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = LIMIT)
  public void mountingUsesTheDrillAndRaisesTheAlarm(TestContext context) {
    final VaultTestRig rig = VaultTestRig.build(context, VaultTypes.WAYSTATION, LockMetal.GOLD);
    final ServerPlayerEntity player = holdingADrill(context);

    rig.use(player);

    context.assertTrue(stateOf(context, rig).isOf(VaultKit.drillBlock()), "A drill should mount");
    context.assertTrue(
        stateOf(context, rig).get(ThermalDrillBlock.FACING) == Direction.SOUTH,
        "The drill should face the door");
    context.assertTrue(player.getMainHandStack().isEmpty(), "The item moves onto the door");
    context.assertTrue(rig.site().run().band().atLeast(HeatBand.ALARM), "Heat should reach alarm");
    context.assertTrue(rig.lock().locked(), "The door stays locked until the drill is through");
    context.getWorld().removeBlock(spot(rig), false);
    rig.finish(player);
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = LIMIT)
  public void aSecondDrillIsRefused(TestContext context) {
    final VaultTestRig rig = VaultTestRig.build(context, VaultTypes.WAYSTATION, LockMetal.GOLD);
    final ServerPlayerEntity player = holdingADrill(context);
    rig.use(player);
    final BlockPos other =
        rig.door().positions().stream()
            .filter(cell -> !cell.equals(rig.door().origin()))
            .filter(cell -> cell.getY() == rig.door().origin().getY())
            .findFirst()
            .orElseThrow();
    player.setStackInHand(Hand.MAIN_HAND, new ItemStack(VaultKit.thermalDrill()));
    player.interactionManager.interactBlock(
        player,
        context.getWorld(),
        player.getMainHandStack(),
        Hand.MAIN_HAND,
        new BlockHitResult(Vec3d.ofCenter(other), Direction.NORTH, other, false));

    context.assertTrue(
        !player.getMainHandStack().isEmpty(), "A door that has a drill keeps the second one out");
    context.getWorld().removeBlock(spot(rig), false);
    rig.finish(player);
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = LIMIT)
  public void netheriteRefusesTheDrill(TestContext context) {
    final VaultTestRig rig =
        VaultTestRig.build(context, VaultTypes.BLACK_TREASURY, LockMetal.NETHERITE);
    final ServerPlayerEntity player = holdingADrill(context);

    rig.use(player);

    context.assertFalse(stateOf(context, rig).isOf(VaultKit.drillBlock()), "Nothing mounts");
    context.assertTrue(player.getMainHandStack().isOf(VaultKit.thermalDrill()), "The drill stays");
    context.assertTrue(rig.site().run().band() == HeatBand.QUIET, "A refusal makes no heat");
    context.assertTrue(rig.lock().locked(), "The door stays locked");
    rig.finish(player);
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = LIMIT)
  public void drillEnabledOffRefusesTheDrill(TestContext context) {
    final VaultTestRig rig = VaultTestRig.build(context, VaultTypes.WAYSTATION, LockMetal.GOLD);
    final ServerPlayerEntity player = holdingADrill(context);

    TestSettings.of(VaultConfig.DRILL_ENABLED, false).during(context, () -> rig.use(player));

    context.assertFalse(stateOf(context, rig).isOf(VaultKit.drillBlock()), "Nothing mounts");
    context.assertTrue(player.getMainHandStack().isOf(VaultKit.thermalDrill()), "The drill stays");
    rig.finish(player);
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = LIMIT)
  public void anUndefendedDrillStopsAndResumesWhereItLeftOff(TestContext context) {
    final VaultTestRig rig = VaultTestRig.build(context, VaultTypes.WAYSTATION, LockMetal.GOLD);
    final ServerPlayerEntity player = holdingADrill(context);
    final ServerWorld world = context.getWorld();
    rig.use(player);
    final ThermalDrillBlockEntity drill = drillOn(context, rig);

    ThermalDrilling.second(world, drill);
    final int ran = drill.seconds();
    context.assertTrue(ran > 0, "A guarded drill should run");
    context.assertTrue(stateOf(context, rig).get(ThermalDrillBlock.RUNNING), "It should show it");

    moveTo(context, player, FAR);
    ThermalDrilling.second(world, drill);
    context.assertTrue(drill.seconds() == ran, "An undefended drill should not progress");
    context.assertFalse(stateOf(context, rig).get(ThermalDrillBlock.RUNNING), "It should stop");

    moveTo(context, player, GUARD);
    ThermalDrilling.second(world, drill);
    context.assertTrue(drill.seconds() == ran + 1, "It should resume, not restart");
    context.assertTrue(stateOf(context, rig).get(ThermalDrillBlock.RUNNING), "It should run again");
    context.getWorld().removeBlock(spot(rig), false);
    rig.finish(player);
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = LIMIT)
  public void aDrillIsPutDownToWhoeverMountedItAcrossASave(TestContext context) {
    final VaultTestRig rig = VaultTestRig.build(context, VaultTypes.WAYSTATION, LockMetal.GOLD);
    final ServerPlayerEntity mounter = holdingADrill(context);
    rig.use(mounter);
    final ServerPlayerEntity crewmate =
        ConnectedTestPlayer.join(context).inSurvival().standingAt(context, NEAR).player();
    moveTo(context, mounter, FAR);
    rig.heatTo(0);
    final NbtCompound saved =
        drillOn(context, rig).createNbt(context.getWorld().getRegistryManager());
    final ThermalDrillBlockEntity drill =
        new ThermalDrillBlockEntity(spot(rig), stateOf(context, rig));
    drill.read(saved, context.getWorld().getRegistryManager());

    ThermalDrilling.second(context.getWorld(), drill);

    context.assertEquals(
        Optional.of(mounter.getUuid()), rig.site().run().heatRaisedBy(), "who raised it");
    context.getWorld().removeBlock(spot(rig), false);
    rig.finish(mounter, crewmate);
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = LIMIT)
  public void aCreativePlayerDoesNotDefendADrill(TestContext context) {
    final VaultTestRig rig = VaultTestRig.build(context, VaultTypes.WAYSTATION, LockMetal.GOLD);
    final ServerPlayerEntity player = holdingADrill(context);
    rig.use(player);
    final ThermalDrillBlockEntity drill = drillOn(context, rig);
    final ServerPlayerEntity creative =
        ConnectedTestPlayer.join(context).standingAt(context, NEAR).player();
    creative.changeGameMode(GameMode.CREATIVE);
    moveTo(context, player, FAR);
    final int before = drill.seconds();

    ThermalDrilling.second(context.getWorld(), drill);

    context.assertTrue(drill.seconds() == before, "Only an eligible player counts as a guard");
    context.getWorld().removeBlock(spot(rig), false);
    rig.finish(player, creative);
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = LIMIT)
  public void aDrillSpringsTheLockAndCreditsEveryGuard(TestContext context) {
    final VaultTestRig rig = VaultTestRig.build(context, VaultTypes.WAYSTATION, LockMetal.GOLD);
    final ServerPlayerEntity player = holdingADrill(context);
    final ServerPlayerEntity friend =
        ConnectedTestPlayer.join(context).inSurvival().standingAt(context, NEAR).player();
    final ServerPlayerEntity faraway =
        ConnectedTestPlayer.join(context).inSurvival().standingAt(context, FAR).player();
    rig.use(player);
    final ThermalDrillBlockEntity drill = drillOn(context, rig);
    drill.advanceTo(VaultConfig.DRILL_SECONDS.defaultValue() - 1);

    ThermalDrilling.second(context.getWorld(), drill);

    context.assertFalse(rig.lock().locked(), "The lock should spring");
    context.assertTrue(stateOf(context, rig).isAir(), "The drill burns out on the way through");
    context.assertTrue(
        AdvancementTestSupport.earned(context, player, "loud_and_proud"), "The guard earns it");
    context.assertTrue(
        AdvancementTestSupport.earned(context, friend, "loud_and_proud"), "So does their friend");
    context.assertFalse(
        AdvancementTestSupport.earned(context, faraway, "loud_and_proud"), "Not the absent");
    rig.finish(player, friend, faraway);
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = LIMIT)
  public void aDoorOpenedAnotherWayShedsTheDrillIntact(TestContext context) {
    final VaultTestRig rig = VaultTestRig.build(context, VaultTypes.WAYSTATION, LockMetal.GOLD);
    final ServerPlayerEntity player = holdingADrill(context);
    final ServerWorld world = context.getWorld();
    rig.use(player);
    final BlockPos spot = spot(rig);
    final ThermalDrillBlockEntity drill = drillOn(context, rig);
    final DoorLock lock = rig.lock();
    DoorLocks.put(world, rig.door().origin(), lock.toggled());

    ThermalDrilling.second(world, drill);

    context.assertTrue(world.getBlockState(spot).isAir(), "The drill should fall off");
    context.assertTrue(
        world
                .getEntitiesByClass(
                    ItemEntity.class,
                    new Box(spot).expand(2.0),
                    item -> item.getStack().isOf(VaultKit.thermalDrill()))
                .size()
            == 1,
        "Conservation: exactly one drill comes back");
    world
        .getEntitiesByClass(ItemEntity.class, new Box(spot).expand(2.0), item -> true)
        .forEach(ItemEntity::discard);
    rig.finish(player);
  }
}
