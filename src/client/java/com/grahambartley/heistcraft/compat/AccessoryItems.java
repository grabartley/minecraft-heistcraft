package com.grahambartley.heistcraft.compat;

import com.grahambartley.heistcraft.gate.GateLevers;
import com.grahambartley.heistcraft.keyhole.KeyholeSwitches;
import com.grahambartley.heistcraft.knock.Doorbells;
import com.grahambartley.heistcraft.lock.LockMetal;
import com.grahambartley.heistcraft.locksmith.Locksmiths;
import java.util.function.Function;
import net.minecraft.item.Item;

public record AccessoryItems(
    Item doorbell, Item gateLever, Item locksmithBench, Function<LockMetal, Item> keyholes) {

  public static AccessoryItems shipped() {
    return new AccessoryItems(
        Doorbells.item(), GateLevers.item(), Locksmiths.benchItem(), KeyholeSwitches::item);
  }

  public Item keyhole(final LockMetal metal) {
    return keyholes.apply(metal);
  }
}
