package com.grahambartley.heistcraft.gametest.stealth;

import com.grahambartley.heistcraft.gametest.ConnectedTestPlayer;
import com.grahambartley.heistcraft.stealth.ThrowingKnifeEntity;
import java.util.List;
import java.util.function.Predicate;
import net.fabricmc.fabric.api.event.player.UseEntityCallback;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.test.TestContext;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.math.BlockPos;

final class StealthTestSupport {

  static final BlockPos ATTACKER = new BlockPos(4, 1, 2);
  static final BlockPos VICTIM = new BlockPos(4, 1, 4);
  static final float BACK_TURNED = 0.0f;
  static final float FACING_THE_ATTACKER = 180.0f;
  static final float ROOMY_HEALTH = 100.0f;
  static final int SWING_READY = 30;
  static final int STRUGGLE_TICKS = 40;

  private StealthTestSupport() {}

  static ServerPlayerEntity attacker(final TestContext context, final Item weapon) {
    final ServerPlayerEntity attacker =
        ConnectedTestPlayer.join(context, "stealth-attacker")
            .inSurvival()
            .standingAt(context, ATTACKER)
            .player();
    attacker.setStackInHand(Hand.MAIN_HAND, new ItemStack(weapon));
    context.runAtEveryTick(
        () -> {
          if (!attacker.isRemoved()) {
            attacker.playerTick();
          }
        });
    return attacker;
  }

  static <M extends MobEntity> M roomy(
      final TestContext context, final EntityType<M> type, final float yaw) {
    final M mob = context.spawnEntity(type, VICTIM);
    mob.setAiDisabled(true);
    mob.getAttributeInstance(EntityAttributes.GENERIC_MAX_HEALTH).setBaseValue(ROOMY_HEALTH);
    mob.setHealth(ROOMY_HEALTH);
    turn(mob, yaw);
    return mob;
  }

  static void turn(final LivingEntity entity, final float yaw) {
    entity.setYaw(yaw);
    entity.setBodyYaw(yaw);
    entity.setHeadYaw(yaw);
  }

  static ActionResult pullWire(final ServerPlayerEntity attacker, final LivingEntity victim) {
    return UseEntityCallback.EVENT
        .invoker()
        .interact(attacker, attacker.getWorld(), Hand.MAIN_HAND, victim, null);
  }

  static List<ThrowingKnifeEntity> knives(final TestContext context) {
    return context
        .getWorld()
        .getEntitiesByClass(
            ThrowingKnifeEntity.class, context.getTestBox().expand(0.0, 30.0, 0.0), knife -> true);
  }

  static int lying(final TestContext context, final Item item) {
    return count(context, item, drop -> true);
  }

  static int landed(final TestContext context, final Item item) {
    return count(context, item, ItemEntity::isOnGround);
  }

  private static int count(
      final TestContext context, final Item item, final Predicate<ItemEntity> which) {
    return context
        .getWorld()
        .getEntitiesByClass(
            ItemEntity.class,
            context.getTestBox().expand(1.0),
            drop -> drop.getStack().isOf(item) && which.test(drop))
        .stream()
        .mapToInt(drop -> drop.getStack().getCount())
        .sum();
  }
}
