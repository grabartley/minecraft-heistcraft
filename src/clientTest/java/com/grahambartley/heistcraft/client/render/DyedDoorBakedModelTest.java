package com.grahambartley.heistcraft.client.render;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;

import com.grahambartley.heistcraft.dye.DoorDye;
import java.util.Map;
import net.minecraft.client.render.model.BakedModel;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class DyedDoorBakedModelTest {

  private final BakedModel undyed = mock(BakedModel.class);
  private final BakedModel red = mock(BakedModel.class);
  private final DyedDoorBakedModel model =
      new DyedDoorBakedModel(Map.of(DoorDye.UNDYED, undyed, DoorDye.RED, red));

  @Test
  @DisplayName("a cell draws the model of the colour its block entity reports")
  void aCellDrawsItsColour() {
    assertSame(red, model.modelFor(DoorDye.RED));
    assertSame(undyed, model.modelFor(DoorDye.UNDYED));
  }

  @Test
  @DisplayName("a cell with no colour data, or a colour with no model, draws undyed")
  void missingDataDrawsUndyed() {
    assertSame(undyed, model.modelFor(null));
    assertSame(undyed, model.modelFor("not a dye"));
    assertSame(undyed, model.modelFor(DoorDye.BLUE));
  }

  @Test
  @DisplayName("it renders through the Fabric renderer so it can read the colour per block")
  void itIsNotAVanillaAdapter() {
    assertFalse(model.isVanillaAdapter());
  }

  @Test
  @DisplayName("it refuses to be built without an undyed model to fall back on")
  void itNeedsAnUndyedModel() {
    assertThrows(
        IllegalArgumentException.class, () -> new DyedDoorBakedModel(Map.of(DoorDye.RED, red)));
  }
}
