package com.grahambartley.moredoors.compat;

import com.grahambartley.moredoors.gate.GateLevers;
import com.grahambartley.moredoors.keyhole.KeyholeSwitches;
import com.grahambartley.moredoors.knock.Doorbells;
import com.grahambartley.moredoors.lock.LockMetal;
import java.util.function.Function;
import net.minecraft.item.Item;

public record AccessoryItems(Item doorbell, Item gateLever, Function<LockMetal, Item> keyholes) {

  public static AccessoryItems shipped() {
    return new AccessoryItems(Doorbells.item(), GateLevers.item(), KeyholeSwitches::item);
  }

  public Item keyhole(final LockMetal metal) {
    return keyholes.apply(metal);
  }
}
