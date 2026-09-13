package com.grahambartley.moredoors.door;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.grahambartley.moredoors.MinecraftBootstrapExtension;
import com.grahambartley.moredoors.registry.DoorSettings;
import net.minecraft.block.BlockSetType;
import net.minecraft.block.BlockState;
import net.minecraft.block.DoorBlock;
import net.minecraft.block.MapColor;
import net.minecraft.util.ActionResult;
import net.minecraft.util.math.BlockPos;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MinecraftBootstrapExtension.class)
class SaloonSwingHandlerTest {

  private static final SaloonSwingHandler HANDLER = new SaloonSwingHandler();

  private static ActionResult handle(final BlockState state) {
    return HANDLER.handle(new DoorInteractionContext(null, BlockPos.ORIGIN, state, null, null));
  }

  @Test
  @DisplayName("a door that is not a saloon door is passed on, so it keeps its own behaviour")
  void aDoorThatIsNotASaloonDoorIsPassedOn() {
    final DoorBlock plain =
        new DoorBlock(
            BlockSetType.OAK,
            DoorSettings.wood(MapColor.OAK_TAN, DoorSettings.WOOD_STRENGTH).get()) {};

    assertEquals(ActionResult.PASS, handle(plain.getDefaultState()));
  }

  @Test
  @DisplayName("a saloon leaf no hand can open is passed on rather than swung by a bare hand")
  void aHandProofSaloonLeafIsPassedOn() {
    final com.grahambartley.moredoors.block.SaloonDoorBlock handProof =
        new com.grahambartley.moredoors.block.SaloonDoorBlock(
            BlockSetType.IRON, DoorSettings.metal(MapColor.IRON_GRAY).get());

    assertEquals(ActionResult.PASS, handle(handProof.getDefaultState()));
  }
}
