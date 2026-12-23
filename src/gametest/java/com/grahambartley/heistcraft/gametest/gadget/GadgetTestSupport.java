package com.grahambartley.heistcraft.gametest.gadget;

import com.grahambartley.heistcraft.gametest.ConnectedTestPlayer;
import com.grahambartley.heistcraft.gametest.gunsmith.FirearmTestSupport;
import com.grahambartley.heistcraft.gunsmith.Firearm;
import com.grahambartley.heistcraft.gunsmith.Gunsmithing;
import com.grahambartley.heistcraft.gunsmith.Round;
import java.util.List;
import net.minecraft.entity.Entity;
import net.minecraft.entity.ItemEntity;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.test.TestContext;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;

final class GadgetTestSupport {

  static final int FLIGHT = 20;
  static final BlockPos ACROSS_THE_PAD = new BlockPos(4, 1, 7);

  private GadgetTestSupport() {}

  static ServerPlayerEntity survivor(final TestContext context) {
    return ConnectedTestPlayer.join(context, "gadget-shooter")
        .inSurvival()
        .standingAt(context, FirearmTestSupport.SHOOTER)
        .player();
  }

  static void fireAt(
      final TestContext context,
      final ServerPlayerEntity shooter,
      final Firearm gun,
      final Entity target,
      final Runnable then) {
    FirearmTestSupport.drawThenFire(
        context,
        shooter,
        FirearmTestSupport.loaded(gun),
        () -> target.getBoundingBox().getCenter(),
        then);
  }

  static void fireAt(
      final TestContext context,
      final ServerPlayerEntity shooter,
      final Firearm gun,
      final BlockPos target,
      final Runnable then) {
    FirearmTestSupport.drawThenFire(
        context,
        shooter,
        FirearmTestSupport.loaded(gun),
        () -> context.getAbsolute(Vec3d.ofCenter(target)),
        then);
  }

  static <E extends Entity> List<E> flying(final TestContext context, final Class<E> type) {
    return context
        .getWorld()
        .getEntitiesByClass(type, context.getTestBox().expand(1.0), Entity::isAlive);
  }

  static int lying(final TestContext context, final Round round) {
    return (int)
        flying(context, ItemEntity.class).stream()
            .filter(drop -> drop.getStack().isOf(Gunsmithing.round(round)))
            .count();
  }
}
