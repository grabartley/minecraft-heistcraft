package com.grahambartley.heistcraft.gametest.vault;

import com.grahambartley.heistcraft.HeistCraft;
import com.grahambartley.heistcraft.lock.LockMetal;
import com.grahambartley.heistcraft.vault.VaultTypes;
import com.grahambartley.heistcraft.vault.enemy.GuardLures;
import com.grahambartley.heistcraft.vault.enemy.TurnkeyEntity;
import com.grahambartley.heistcraft.vault.enemy.VaultEnemies;
import com.grahambartley.heistcraft.vault.enemy.WalkToNoiseGoal;
import com.grahambartley.heistcraft.vault.heat.HeatBand;
import com.grahambartley.heistcraft.vault.kit.gear.BreachingChargeEntity;
import com.grahambartley.heistcraft.vault.kit.gear.CaltropsEntity;
import com.grahambartley.heistcraft.vault.kit.gear.CaltropsField;
import com.grahambartley.heistcraft.vault.kit.gear.HeistGear;
import com.grahambartley.heistcraft.vault.kit.gear.HeistMaskRecipe;
import com.grahambartley.heistcraft.vault.kit.gear.SaddlebagMount;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.LongStream;
import net.fabricmc.fabric.api.event.player.UseEntityCallback;
import net.fabricmc.fabric.api.gametest.v1.FabricGameTest;
import net.minecraft.block.Blocks;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.MovementType;
import net.minecraft.entity.attribute.EntityAttributeModifier;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.mob.ZombieEntity;
import net.minecraft.entity.passive.AbstractHorseEntity;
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
import net.minecraft.server.world.ServerWorld;
import net.minecraft.test.GameTest;
import net.minecraft.test.TestContext;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.Identifier;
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
  private static final int ROLLS = 400;
  private static final List<String> RECIPES =
      List.of(
          "noisemaker",
          "heist_mask",
          "crowbar",
          "grappling_hook",
          "breaching_charge",
          "caltrops",
          "chest_rig",
          "saddlebags",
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

  @GameTest(templateName = TEMPLATE, batchId = "heist-gear-lure-near", tickLimit = 20)
  public void aNoisemakerDrawsACalmGuardWithin16Blocks(final TestContext context) {
    final VaultTestRig rig = rig(context);
    final TurnkeyEntity guard = calmGuard(context, rig);
    GuardLures.lure(context.getWorld(), context.getAbsolutePos(RIGHT));
    context.assertTrue(GuardLures.of(guard).isPresent(), "The guard should hear the noisemaker");
    context.assertTrue(
        new WalkToNoiseGoal(guard).canStart(), "A calm guard should walk to the noisemaker");
    context.assertTrue(rig.site().run().heat() == 0, "A noisemaker adds no heat");
    rig.finish();
  }

  @GameTest(templateName = TEMPLATE, batchId = "heist-gear-lure-far", tickLimit = 20)
  public void aNoisemakerFartherThan16BlocksGoesUnheard(final TestContext context) {
    final VaultTestRig rig = rig(context);
    final TurnkeyEntity guard = calmGuard(context, rig);
    GuardLures.lure(context.getWorld(), context.getAbsolutePos(LEFT).west(20));
    context.assertTrue(GuardLures.of(guard).isEmpty(), "A guard 20 blocks away hears nothing");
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
        });
    VaultEnemySupport.when(
        context,
        50,
        () -> zombie.hasStatusEffect(StatusEffects.SLOWNESS),
        "A creature standing in caltrops should be slowed",
        () -> {
          context.expectEntityHasEffect(
              zombie, StatusEffects.SLOWNESS, CaltropsField.SLOWNESS_AMPLIFIER);
          context.complete();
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
        BreachingChargeEntity.placedOn(world, context.getAbsolutePos(MIDDLE), Direction.UP));
    VaultEnemySupport.when(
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
  public void aCrowbarStrikesForFive(final TestContext context) {
    final double[] damage = {1.0};
    new ItemStack(HeistGear.crowbar())
        .applyAttributeModifiers(
            EquipmentSlot.MAINHAND,
            (attribute, modifier) -> {
              if (attribute.equals(EntityAttributes.GENERIC_ATTACK_DAMAGE)
                  && modifier.operation() == EntityAttributeModifier.Operation.ADD_VALUE) {
                damage[0] += modifier.value();
              }
            });
    context.assertTrue(damage[0] == 5.0, "A crowbar should strike for 5, not " + damage[0]);
    context.complete();
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = 20)
  public void saddlebagsGoOnASaddledHorseOnly(final TestContext context) {
    final AbstractHorseEntity bare = horse(context, EntityType.HORSE, LEFT, false);
    final AbstractHorseEntity saddled = horse(context, EntityType.HORSE, RIGHT, true);
    final PlayerEntity player = context.createMockPlayer(GameMode.SURVIVAL);
    player.setStackInHand(Hand.MAIN_HAND, new ItemStack(HeistGear.saddlebags(), 2));
    context.assertTrue(use(context, player, bare) == ActionResult.PASS, "No saddle, no bags");
    context.assertTrue(use(context, player, saddled).isAccepted(), "A saddled horse takes them");
    context.assertTrue(
        ((SaddlebagMount) saddled).heistcraft$saddlebags().isOf(HeistGear.saddlebags()),
        "The horse should wear the saddlebags");
    context.assertTrue(
        player.getMainHandStack().getCount() == 1, "One pair of saddlebags leaves the hand");
    context.complete();
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = 20)
  public void aLlamaCannotWearSaddlebags(final TestContext context) {
    final AbstractHorseEntity llama = horse(context, EntityType.LLAMA, MIDDLE, false);
    final PlayerEntity player = context.createMockPlayer(GameMode.SURVIVAL);
    player.setStackInHand(Hand.MAIN_HAND, new ItemStack(HeistGear.saddlebags()));
    context.assertTrue(use(context, player, llama) == ActionResult.PASS, "Llamas are not mounts");
    context.complete();
  }

  @GameTest(templateName = TEMPLATE, batchId = BATCH, tickLimit = 40)
  public void aMuleThatDiesDropsItsSaddlebags(final TestContext context) {
    final AbstractHorseEntity mule = horse(context, EntityType.MULE, MIDDLE, true);
    final PlayerEntity player = context.createMockPlayer(GameMode.SURVIVAL);
    player.setStackInHand(Hand.MAIN_HAND, new ItemStack(HeistGear.saddlebags()));
    use(context, player, mule);
    mule.damage(context.getWorld().getDamageSources().genericKill(), Float.MAX_VALUE);
    context.waitAndRun(
        2,
        () -> {
          context.assertTrue(
              context
                      .getWorld()
                      .getEntitiesByClass(
                          ItemEntity.class,
                          context.getTestBox(),
                          item -> item.getStack().isOf(HeistGear.saddlebags()))
                      .size()
                  == 1,
              "The saddlebags should drop with the mule");
          context.complete();
        });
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

  private static <T extends AbstractHorseEntity> T horse(
      final TestContext context,
      final EntityType<T> type,
      final BlockPos at,
      final boolean saddled) {
    final T horse = context.spawnEntity(type, at);
    horse.setAiDisabled(true);
    horse.setTame(true);
    if (saddled) {
      horse.saddle(new ItemStack(Items.SADDLE), null);
    }
    return horse;
  }

  private static ActionResult use(
      final TestContext context, final PlayerEntity player, final AbstractHorseEntity horse) {
    return UseEntityCallback.EVENT
        .invoker()
        .interact(player, context.getWorld(), Hand.MAIN_HAND, horse, null);
  }
}
