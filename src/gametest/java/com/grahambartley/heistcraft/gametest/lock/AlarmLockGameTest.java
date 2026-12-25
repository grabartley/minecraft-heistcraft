package com.grahambartley.heistcraft.gametest.lock;

import com.grahambartley.heistcraft.alarm.AlarmReach;
import com.grahambartley.heistcraft.config.AlarmConfig;
import com.grahambartley.heistcraft.gametest.AdvancementTestSupport;
import com.grahambartley.heistcraft.gametest.ConnectedTestPlayer;
import com.grahambartley.heistcraft.gametest.DoorTestSupport;
import com.grahambartley.heistcraft.gametest.KnockTestSupport;
import com.grahambartley.heistcraft.keyhole.KeyholeSwitchBlock;
import com.grahambartley.heistcraft.keyhole.KeyholeSwitchBlockEntity;
import com.grahambartley.heistcraft.knock.Doorbells;
import com.grahambartley.heistcraft.lock.AlarmLockRecipe;
import com.grahambartley.heistcraft.lock.DoorLock;
import com.grahambartley.heistcraft.lock.DoorLocks;
import com.grahambartley.heistcraft.lock.LockAlarms;
import com.grahambartley.heistcraft.lock.LockIdentity;
import com.grahambartley.heistcraft.lock.LockItems;
import com.grahambartley.heistcraft.lock.LockMetal;
import com.grahambartley.heistcraft.lock.LockTamper;
import com.grahambartley.heistcraft.lock.LockTamperEvents;
import com.grahambartley.heistcraft.sound.DoorSoundEvents;
import com.grahambartley.heistcraft.sound.ModSounds;
import java.util.List;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.fabricmc.fabric.api.gametest.v1.FabricGameTest;
import net.minecraft.block.Blocks;
import net.minecraft.entity.ItemEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.recipe.book.CraftingRecipeCategory;
import net.minecraft.recipe.input.CraftingRecipeInput;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.test.GameTest;
import net.minecraft.test.TestContext;
import net.minecraft.util.Hand;
import net.minecraft.util.math.BlockPos;

public final class AlarmLockGameTest implements FabricGameTest {

  private static final String BATCH = "alarm-locks";
  private static final String TEMPLATE = LockTestSupport.DOOR_TEMPLATE;
  private static final int TICK_LIMIT = 60;
  private static final BlockPos DOOR = LockTestSupport.LOWER_HALF;
  private static final BlockPos NEARBY = DOOR.south(2);
  private static final BlockPos BEYOND_THE_RADIUS =
      DOOR.south(AlarmConfig.ALARM_RADIUS.defaultValue() + 4);
  private static final String ALARM = DoorSoundEvents.ALARM.getId().toString();
  private static final String CHIME = "heistcraft:" + ModSounds.CHIME_NAME;

  private static BlockPos alarmedDoor(final TestContext context) {
    LockTestSupport.placeVanillaDoor(context, DOOR);
    DoorLocks.put(
        context.getWorld(),
        context.getAbsolutePos(DOOR),
        new DoorLock(LockTestSupport.FIRST, LockMetal.IRON, true, true));
    return context.getAbsolutePos(DOOR);
  }

  private static void tamper(final TestContext context, final BlockPos anchor) {
    LockTamperEvents.TAMPERED
        .invoker()
        .onTampered(
            context.getWorld(),
            anchor,
            LockTamper.SNAPPED,
            context.createMockCreativeServerPlayerInWorld());
  }

  private static CraftingRecipeInput lockAndTumbler(final ItemStack lock) {
    return LockTestSupport.grid(lock, new ItemStack(LockItems.alarmTumbler()));
  }

  private static AlarmLockRecipe recipe() {
    return new AlarmLockRecipe(CraftingRecipeCategory.MISC);
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = TICK_LIMIT)
  public void onlyPlayersInsideTheRadiusHearAnAlarm(TestContext context) {
    final BlockPos anchor = alarmedDoor(context);
    final ConnectedTestPlayer near = KnockTestSupport.listener(context, NEARBY);
    final ConnectedTestPlayer far = KnockTestSupport.listener(context, BEYOND_THE_RADIUS);

    tamper(context, anchor);

    context.assertTrue(
        KnockTestSupport.soundsHeardAt(context, near, DOOR).contains(ALARM),
        "A player in range should hear it, got " + near.receivedSounds());
    context.assertFalse(
        KnockTestSupport.soundsHeardAt(context, far, DOOR).contains(ALARM),
        "A player out of range should not");
    far.close();
    near.close();
    context.complete();
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = TICK_LIMIT)
  public void aSecondPlayerTamperingDuringTheCooldownRingsNothing(TestContext context) {
    final BlockPos anchor = alarmedDoor(context);
    final ConnectedTestPlayer first = KnockTestSupport.listener(context, NEARBY);
    final ConnectedTestPlayer second = KnockTestSupport.listener(context, NEARBY.east());

    tamper(context, anchor);
    tamper(context, anchor);

    context.runAtTick(
        5L,
        () -> {
          tamper(context, anchor);
          for (final ConnectedTestPlayer listener : List.of(first, second)) {
            context.assertTrue(
                KnockTestSupport.soundsHeardAt(context, listener, DOOR).stream()
                        .filter(ALARM::equals)
                        .count()
                    == 1,
                "One bell inside the cooldown, got " + listener.receivedSounds());
          }
          second.close();
          first.close();
          context.complete();
        });
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = TICK_LIMIT)
  public void aPlainLockStaysSilent(TestContext context) {
    LockTestSupport.placeVanillaDoor(context, DOOR);
    LockTestSupport.fit(context, DOOR, true);
    final ConnectedTestPlayer near = KnockTestSupport.listener(context, NEARBY);

    tamper(context, context.getAbsolutePos(DOOR));

    context.assertFalse(
        KnockTestSupport.soundsHeardAt(context, near, DOOR).contains(ALARM),
        "A plain lock should not ring");
    near.close();
    context.complete();
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = TICK_LIMIT)
  public void aSwitchWithTheSameKeyPulsesAndNoOtherDoes(TestContext context) {
    final BlockPos anchor = alarmedDoor(context);
    final BlockPos same = new BlockPos(0, 1, 0);
    final BlockPos other = new BlockPos(4, 1, 0);
    KeyholeSwitchGameTest.plate(context, same, LockMetal.IRON);
    KeyholeSwitchGameTest.plate(context, other, LockMetal.IRON);
    context.<KeyholeSwitchBlockEntity>getBlockEntity(same).bind(LockTestSupport.FIRST);
    context.<KeyholeSwitchBlockEntity>getBlockEntity(other).bind(LockTestSupport.SECOND);

    tamper(context, anchor);

    context.assertTrue(
        context.getBlockState(same).get(KeyholeSwitchBlock.POWERED), "The same key should pulse");
    context.assertFalse(
        context.getBlockState(other).get(KeyholeSwitchBlock.POWERED), "Another key should not");
    context.complete();
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = TICK_LIMIT)
  public void aSwitchOutsideTheRadiusIsNotFound(TestContext context) {
    final BlockPos anchor = alarmedDoor(context);
    final BlockPos plate = new BlockPos(0, 1, 0);
    KeyholeSwitchGameTest.plate(context, plate, LockMetal.IRON);
    context.<KeyholeSwitchBlockEntity>getBlockEntity(plate).bind(LockTestSupport.FIRST);

    context.assertTrue(
        AlarmReach.keyholesNear(context.getWorld(), anchor, LockTestSupport.FIRST, 1).isEmpty(),
        "A switch outside the radius should be left alone");
    context.assertTrue(
        AlarmReach.keyholesNear(context.getWorld(), anchor, LockTestSupport.FIRST, 8).size() == 1,
        "A switch inside it should be found");
    context.complete();
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = TICK_LIMIT)
  public void aDoorbellInReachRingsWithTheAlarm(TestContext context) {
    final BlockPos anchor = alarmedDoor(context);
    final BlockPos wall = new BlockPos(0, 1, 2);
    final BlockPos bell = wall.south();
    context.setBlockState(wall, Blocks.STONE);
    context.setBlockState(bell, Doorbells.block().getDefaultState());
    final ConnectedTestPlayer near = KnockTestSupport.listener(context, NEARBY);

    tamper(context, anchor);

    context.assertTrue(
        KnockTestSupport.soundsHeardAt(context, near, bell).contains(CHIME),
        "The doorbell should ring, got " + near.receivedSounds());
    near.close();
    context.complete();
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = TICK_LIMIT)
  public void aKeyCarrierHearingItEarnsSecurityTheatreAndOthersDoNot(TestContext context) {
    final BlockPos anchor = alarmedDoor(context);
    final ServerPlayerEntity holder = AdvancementTestSupport.survivorAt(context, NEARBY);
    final ServerPlayerEntity stranger = AdvancementTestSupport.survivorAt(context, NEARBY.east());
    holder.getInventory().setStack(9, LockTestSupport.key(LockMetal.IRON, LockTestSupport.FIRST));

    tamper(context, anchor);

    context.assertTrue(
        AdvancementTestSupport.earned(context, holder, "security_theatre"),
        "The key carrier should earn it");
    context.assertFalse(
        AdvancementTestSupport.earned(context, stranger, "security_theatre"),
        "A stranger should not");
    context.getWorld().getServer().getPlayerManager().remove(stranger);
    ConnectedTestPlayer.finish(context, holder);
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = TICK_LIMIT)
  public void craftingKeepsTheIdAndMetalAndKeysStillOpenTheDoor(TestContext context) {
    final ItemStack lock = LockTestSupport.lock(LockMetal.GOLD, LockTestSupport.FIRST);
    final CraftingRecipeInput grid = lockAndTumbler(lock);

    context.assertTrue(recipe().matches(grid, context.getWorld()), "A lock and tumbler match");
    final ItemStack alarmed = recipe().craft(grid, context.getWorld().getRegistryManager());

    context.assertTrue(alarmed.isOf(LockItems.lock(LockMetal.GOLD)), "The metal should be kept");
    context.assertTrue(alarmed.getCount() == 1, "One lock in, one lock out");
    context.assertTrue(LockAlarms.isFitted(alarmed), "The result should be alarmed");
    context.assertTrue(LockIdentity.matches(alarmed, LockTestSupport.FIRST), "The id should stay");
    context.assertTrue(
        DoorLock.unlockedFrom(alarmed).alarmed(), "A fitted lock should carry the alarm");
    context.complete();
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = TICK_LIMIT)
  public void anAlarmedLockTakesNoSecondTumblerAndNothingElseMatches(TestContext context) {
    final ItemStack plain = LockTestSupport.lock(LockMetal.GOLD, LockTestSupport.FIRST);
    final ItemStack alarmed = plain.copy();
    LockAlarms.fit(alarmed);

    context.assertFalse(
        recipe().matches(lockAndTumbler(alarmed), context.getWorld()), "One tumbler per lock");
    context.assertFalse(
        recipe()
            .matches(
                LockTestSupport.grid(
                    plain,
                    new ItemStack(LockItems.alarmTumbler()),
                    new ItemStack(LockItems.alarmTumbler())),
                context.getWorld()),
        "Two tumblers should not match");
    context.assertFalse(
        recipe()
            .matches(
                LockTestSupport.grid(plain, new ItemStack(LockItems.lockpick())),
                context.getWorld()),
        "A pick should not match");
    context.complete();
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = TICK_LIMIT)
  public void fittingAnAlarmedLockEarnsTripWireAndABrokenDoorGivesItBack(TestContext context) {
    LockTestSupport.placeVanillaDoor(context, DOOR);
    final ServerPlayerEntity player = AdvancementTestSupport.survivorAt(context, NEARBY);
    final ItemStack lock = LockTestSupport.lock(LockMetal.IRON, LockTestSupport.FIRST);
    LockAlarms.fit(lock);
    player.setStackInHand(Hand.MAIN_HAND, lock);

    UseBlockCallback.EVENT
        .invoker()
        .interact(player, context.getWorld(), Hand.MAIN_HAND, DoorTestSupport.hitOn(context, DOOR));

    context.assertTrue(
        AdvancementTestSupport.earned(context, player, "trip_wire"),
        "Fitting an alarmed lock should earn Trip Wire");
    final BlockPos anchor = context.getAbsolutePos(DOOR);
    context.assertTrue(
        DoorLocks.at(context.getWorld(), anchor).filter(DoorLock::alarmed).isPresent(),
        "The fitted lock should be alarmed");

    context.getWorld().breakBlock(anchor, true);

    context.assertTrue(
        context
            .getWorld()
            .getEntitiesByClass(ItemEntity.class, context.getTestBox(), item -> true)
            .stream()
            .anyMatch(drop -> LockAlarms.isFitted(drop.getStack())),
        "The lock should drop still alarmed");
    context.killAllEntities(ItemEntity.class);
    ConnectedTestPlayer.finish(context, player);
  }
}
