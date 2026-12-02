package com.grahambartley.heistcraft.door;

import static org.junit.jupiter.api.Assertions.assertEquals;

import net.minecraft.util.ActionResult;
import net.minecraft.util.math.BlockPos;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class AutomaticDoorHandlerTest {

  @Test
  @DisplayName("a client never opens an automatic door, the server decides")
  void aClientNeverOpensIt() {
    assertEquals(
        ActionResult.PASS,
        new AutomaticDoorHandler()
            .handle(new DoorInteractionContext(null, BlockPos.ORIGIN, null, null, null)));
  }
}
