package com.grahambartley.heistcraft.registry;

import static com.grahambartley.heistcraft.registry.ModelFiles.cubesDrawnBy;
import static com.grahambartley.heistcraft.registry.ModelFiles.modelAt;
import static org.junit.jupiter.api.Assertions.assertFalse;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import java.io.IOException;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

class DepositBoxAssetsTest {

  @Test
  @DisplayName("every model the deposit box draws is there, down to the shape it is built on")
  void depositBoxModelsExist() throws IOException {
    for (final JsonElement part :
        modelAt(
                DoorStyleResources.RESOURCE_ROOT.resolve(
                    "assets/heistcraft/blockstates/deposit_box.json"))
            .getAsJsonArray("multipart")) {
      final JsonObject drawn = part.getAsJsonObject().getAsJsonObject("apply");
      assertFalse(cubesDrawnBy(drawn.get("model").getAsString()).isEmpty(), drawn::toString);
    }
  }

  @ParameterizedTest(name = "{0}")
  @ValueSource(strings = {"iron", "gold", "copper", "diamond", "netherite"})
  @DisplayName("the prize chest has its body and both lids in each metal")
  void prizeChestComesInEveryMetal(final String metal) throws IOException {
    for (final String part : List.of("prize_chest_", "prize_chest_lid_", "prize_chest_lid_open_")) {
      assertFalse(cubesDrawnBy("heistcraft:block/" + part + metal).isEmpty(), part + metal);
    }
  }
}
