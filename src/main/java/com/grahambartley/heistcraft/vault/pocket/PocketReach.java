package com.grahambartley.heistcraft.vault.pocket;

import com.grahambartley.heistcraft.downed.Downed;
import com.grahambartley.heistcraft.hold.Reach;
import com.grahambartley.heistcraft.stealth.FibreWireItem;
import com.grahambartley.heistcraft.stealth.Garrotting;
import com.grahambartley.heistcraft.vault.body.BodyCarrying;
import com.grahambartley.heistcraft.vault.body.BodyState;
import com.grahambartley.heistcraft.vault.enemy.CountingOrderEntity;
import com.grahambartley.heistcraft.vault.pocket.PocketRules.Approach;
import com.grahambartley.shared.awareness.api.Gaze;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;

public final class PocketReach {

  private PocketReach() {}

  public static boolean mayStart(final PlayerEntity thief, final Entity entity) {
    return entity instanceof CountingOrderEntity guard
        && canTry(thief, guard)
        && PocketRules.mayStart(approach(thief, guard));
  }

  static boolean mayGoOn(final PlayerEntity thief, final CountingOrderEntity guard) {
    return canTry(thief, guard) && PocketRules.mayGoOn(approach(thief, guard));
  }

  private static boolean canTry(final PlayerEntity thief, final CountingOrderEntity guard) {
    return guard.canBePickpocketed()
        && guard.isAlive()
        && !guard.isRemoved()
        && guard.bodyState() != BodyState.DEAD
        && !guard.isCarried()
        && guard.getWorld() == thief.getWorld()
        && thief.isAlive()
        && !thief.isSpectator()
        && !thief.hasVehicle()
        && !Downed.isDown(thief)
        && !BodyCarrying.isCarrying(thief)
        && !Garrotting.isHeldStill(thief)
        && !thief.isHolding(stack -> stack.getItem() instanceof FibreWireItem);
  }

  private static Approach approach(final PlayerEntity thief, final CountingOrderEntity guard) {
    return new Approach(
        guard.isLying(),
        thief.isSneaking(),
        Reach.gap(thief.getBoundingBox(), guard.getBoundingBox()),
        Gaze.of(guard).yawOffTo(thief.getEyePos()));
  }
}
