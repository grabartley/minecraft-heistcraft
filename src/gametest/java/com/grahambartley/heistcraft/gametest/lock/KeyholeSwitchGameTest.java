package com.grahambartley.heistcraft.gametest.lock;

import com.grahambartley.heistcraft.config.SwitchConfig;
import com.grahambartley.heistcraft.gametest.AdvancementTestSupport;
import com.grahambartley.heistcraft.gametest.ConnectedTestPlayer;
import com.grahambartley.heistcraft.gametest.DoorTestSupport;
import com.grahambartley.heistcraft.gametest.RisingTestSupport;
import com.grahambartley.heistcraft.keyhole.KeyholeSwitchBlock;
import com.grahambartley.heistcraft.keyhole.KeyholeSwitchBlockEntity;
import com.grahambartley.heistcraft.keyhole.KeyholeSwitches;
import com.grahambartley.heistcraft.keyhole.KeyholeUse;
import com.grahambartley.heistcraft.lock.LockIdentity;
import com.grahambartley.heistcraft.lock.LockMetal;
import com.grahambartley.heistcraft.structure.DoorStructure;
import com.grahambartley.heistcraft.structure.DoorStructureToggle;
import java.util.List;
import net.fabricmc.fabric.api.gametest.v1.FabricGameTest;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.WallMountedBlock;
import net.minecraft.block.enums.BlockFace;
import net.minecraft.entity.ItemEntity;
import net.minecraft.item.ItemPlacementContext;
import net.minecraft.item.ItemStack;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.test.GameTest;
import net.minecraft.test.TestContext;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;

public final class KeyholeSwitchGameTest implements FabricGameTest {

  private static final String BATCH = "keyholes";
  private static final String TEMPLATE = RisingTestSupport.TEMPLATE;
  private static final int TICK_LIMIT = 200;
  private static final BlockPos PLATE = new BlockPos(2, 1, 6);
  private static final BlockPos PLAYER_SPOT = new BlockPos(4, 1, 6);
  private static final BlockPos SECOND_PLAYER_SPOT = new BlockPos(5, 1, 7);
  private static final int BACKPACK_SLOT = 20;

  static void plate(final TestContext context, final BlockPos pos, final LockMetal metal) {
    context.setBlockState(pos.down(), Blocks.STONE);
    context.setBlockState(
        pos,
        KeyholeSwitches.block(metal)
            .getDefaultState()
            .with(WallMountedBlock.FACE, BlockFace.FLOOR));
  }

  static void use(final TestContext context, final ServerPlayerEntity player, final BlockPos pos) {
    final BlockPos absolute = context.getAbsolutePos(pos);
    KeyholeUse.onUseBlock(
        player,
        context.getWorld(),
        Hand.MAIN_HAND,
        new BlockHitResult(Vec3d.ofCenter(absolute), Direction.UP, absolute, false));
  }

  private static boolean powered(final TestContext context, final BlockPos pos) {
    return context.getBlockState(pos).get(KeyholeSwitchBlock.POWERED);
  }

  private static ItemStack key() {
    return LockTestSupport.key(LockMetal.IRON, LockTestSupport.FIRST);
  }

  private static ItemStack wrongKey() {
    return LockTestSupport.key(LockMetal.IRON, LockTestSupport.SECOND);
  }

  private static void bind(final TestContext context, final ServerPlayerEntity player) {
    player.setStackInHand(Hand.MAIN_HAND, key());
    use(context, player, PLATE);
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = TICK_LIMIT)
  public void anUnboundPlateGivesNoSignalAndTheFirstKeyBindsItForGood(TestContext context) {
    plate(context, PLATE, LockMetal.IRON);
    final ServerPlayerEntity player = AdvancementTestSupport.survivorAt(context, PLAYER_SPOT);

    use(context, player, PLATE);
    context.assertFalse(powered(context, PLATE), "An empty hand should do nothing");

    bind(context, player);
    context.assertFalse(powered(context, PLATE), "Binding should give no signal");

    player.setStackInHand(Hand.MAIN_HAND, wrongKey());
    use(context, player, PLATE);
    final KeyholeSwitchBlockEntity entity = context.getBlockEntity(PLATE);
    context.assertTrue(
        entity.lockId().filter(LockTestSupport.FIRST::equals).isPresent(),
        "A second key should not rebind it");
    context.assertFalse(powered(context, PLATE), "A second key should give no signal");
    ConnectedTestPlayer.finish(context, player);
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = TICK_LIMIT)
  public void twoPlayersWithKeysAtOnceBindItToTheFirst(TestContext context) {
    plate(context, PLATE, LockMetal.IRON);
    final ServerPlayerEntity first = AdvancementTestSupport.survivorAt(context, PLAYER_SPOT);
    final ServerPlayerEntity second =
        AdvancementTestSupport.survivorAt(context, SECOND_PLAYER_SPOT);
    first.setStackInHand(Hand.MAIN_HAND, key());
    second.setStackInHand(Hand.MAIN_HAND, wrongKey());

    use(context, first, PLATE);
    use(context, second, PLATE);

    final KeyholeSwitchBlockEntity entity = context.getBlockEntity(PLATE);
    context.assertTrue(
        entity.lockId().filter(LockTestSupport.FIRST::equals).isPresent(), "First key wins");
    context.getWorld().getServer().getPlayerManager().remove(second);
    ConnectedTestPlayer.finish(context, first);
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = TICK_LIMIT)
  public void aPortcullisOpensForASecondPlayersKeyThenCloses(TestContext context) {
    final DoorStructure gate = RisingTestSupport.place(context, RisingTestSupport.PORTCULLIS, 1, 2);
    final BlockPos beside = DoorTestSupport.relative(context, gate.origin()).south();
    plate(context, beside, LockMetal.IRON);
    final ServerPlayerEntity binder = AdvancementTestSupport.survivorAt(context, PLAYER_SPOT);
    final ServerPlayerEntity opener =
        AdvancementTestSupport.survivorAt(context, SECOND_PLAYER_SPOT);
    binder.setStackInHand(Hand.MAIN_HAND, key());
    use(context, binder, beside);
    opener.getInventory().setStack(BACKPACK_SLOT, key());

    use(context, opener, beside);

    context.assertTrue(
        DoorStructureToggle.isOpen(context.getWorld(), gate), "A pulse should raise the gate");
    context.assertTrue(
        AdvancementTestSupport.earned(context, opener, "turn_the_key"),
        "The player who used the switch should earn Turn The Key");
    context.runAtTick(
        SwitchConfig.KEYHOLE_PULSE_TICKS.defaultValue() + 6L,
        () -> {
          context.assertFalse(powered(context, beside), "The pulse should end");
          context.assertFalse(
              DoorStructureToggle.isOpen(context.getWorld(), gate), "The gate should come down");
          context.getWorld().getServer().getPlayerManager().remove(binder);
          ConnectedTestPlayer.finish(context, opener);
        });
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = TICK_LIMIT)
  public void aKeyThatDoesNotMatchDoesNothingFromAnySlot(TestContext context) {
    plate(context, PLATE, LockMetal.IRON);
    final ServerPlayerEntity player = AdvancementTestSupport.survivorAt(context, PLAYER_SPOT);
    bind(context, player);
    player.setStackInHand(Hand.MAIN_HAND, ItemStack.EMPTY);

    player.getInventory().setStack(BACKPACK_SLOT, wrongKey());
    use(context, player, PLATE);
    context.assertFalse(powered(context, PLATE), "The wrong key should rattle");

    player.getInventory().setStack(BACKPACK_SLOT, LockTestSupport.keyring(wrongKey()));
    use(context, player, PLATE);
    context.assertFalse(powered(context, PLATE), "The wrong keyring should rattle");

    player.getInventory().setStack(BACKPACK_SLOT, LockTestSupport.keyring(key()));
    use(context, player, PLATE);
    context.assertTrue(powered(context, PLATE), "The right key on a ring should pulse");
    ConnectedTestPlayer.finish(context, player);
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = TICK_LIMIT)
  public void sneakingLatchesOnThenOffAndAPulseDoesNotUndoIt(TestContext context) {
    plate(context, PLATE, LockMetal.IRON);
    final ServerPlayerEntity player = AdvancementTestSupport.survivorAt(context, PLAYER_SPOT);
    bind(context, player);

    player.setSneaking(true);
    use(context, player, PLATE);
    context.assertTrue(powered(context, PLATE), "Sneaking with the key should latch on");

    context.runAtTick(
        SwitchConfig.KEYHOLE_PULSE_TICKS.defaultValue() + 4L,
        () -> {
          context.assertTrue(powered(context, PLATE), "A latch has no time limit");
          use(context, player, PLATE);
          context.assertFalse(powered(context, PLATE), "A second latch should turn it off");
          ConnectedTestPlayer.finish(context, player);
        });
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = TICK_LIMIT)
  public void twoPlayersLatchingInOneTickFlipItOnce(TestContext context) {
    plate(context, PLATE, LockMetal.IRON);
    final ServerPlayerEntity first = AdvancementTestSupport.survivorAt(context, PLAYER_SPOT);
    final ServerPlayerEntity second =
        AdvancementTestSupport.survivorAt(context, SECOND_PLAYER_SPOT);
    bind(context, first);
    second.setStackInHand(Hand.MAIN_HAND, key());
    first.setSneaking(true);
    second.setSneaking(true);

    use(context, first, PLATE);
    use(context, second, PLATE);

    context.assertTrue(powered(context, PLATE), "One flip should win, not cancel");
    context.getWorld().getServer().getPlayerManager().remove(second);
    ConnectedTestPlayer.finish(context, first);
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = TICK_LIMIT)
  public void breakingAndPlacingAgainKeepsTheBindingAndConservesThePlate(TestContext context) {
    plate(context, PLATE, LockMetal.IRON);
    final ServerPlayerEntity player = AdvancementTestSupport.survivorAt(context, PLAYER_SPOT);
    bind(context, player);

    context.getWorld().breakBlock(context.getAbsolutePos(PLATE), true);

    final List<ItemEntity> drops =
        context.getWorld().getEntitiesByClass(ItemEntity.class, context.getTestBox(), item -> true);
    context.assertTrue(drops.size() == 1, "One drop expected, got " + drops);
    final ItemStack plate = drops.get(0).getStack().copy();
    context.assertTrue(
        plate.isOf(KeyholeSwitches.item(LockMetal.IRON)) && plate.getCount() == 1,
        "One plate back, got " + plate);
    context.assertTrue(LockIdentity.matches(plate, LockTestSupport.FIRST), "It should stay bound");
    context.killAllEntities(ItemEntity.class);

    player.setStackInHand(Hand.MAIN_HAND, plate);
    final BlockPos support = context.getAbsolutePos(PLATE.down());
    KeyholeSwitches.item(LockMetal.IRON)
        .place(
            new ItemPlacementContext(
                player,
                Hand.MAIN_HAND,
                plate,
                new BlockHitResult(Vec3d.ofCenter(support.up()), Direction.UP, support, false)));

    final KeyholeSwitchBlockEntity entity = context.getBlockEntity(PLATE);
    context.assertTrue(
        entity.lockId().filter(LockTestSupport.FIRST::equals).isPresent(),
        "A placed plate should still be bound");
    context.assertTrue(plate.isEmpty(), "Placing should use the plate up");
    final BlockState state = context.getBlockState(PLATE);
    context.assertFalse(state.get(KeyholeSwitchBlock.POWERED), "A placed plate starts off");
    ConnectedTestPlayer.finish(context, player);
  }
}
