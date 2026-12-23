package com.grahambartley.heistcraft.client.pose;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import net.minecraft.client.model.Dilation;
import net.minecraft.client.model.TexturedModelData;
import net.minecraft.client.render.entity.model.PlayerEntityModel;
import net.minecraft.entity.LivingEntity;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class ZiplinePoseTest {

  private static PlayerEntityModel<LivingEntity> model() {
    return new PlayerEntityModel<>(
        TexturedModelData.of(PlayerEntityModel.getTexturedModelData(Dilation.NONE, false), 64, 64)
            .createModel(),
        false);
  }

  @Test
  @DisplayName("a zipline rider holds on with both arms straight up and lets the legs hang")
  void hangs() {
    final PlayerEntityModel<LivingEntity> model = model();
    model.rightLeg.pitch = -1.4f;

    ZiplinePose.applyTo(model, 0.0f);

    assertEquals(Math.PI, model.rightArm.pitch, 0.0001f);
    assertEquals(Math.PI, model.leftArm.pitch, 0.0001f);
    assertTrue(Math.abs(model.rightLeg.pitch) < 0.4f);
    assertTrue(Math.abs(model.leftLeg.pitch) < 0.4f);
  }

  @Test
  @DisplayName("sleeves and trousers follow the limbs they sit on")
  void carriesTheWornLayers() {
    final PlayerEntityModel<LivingEntity> model = model();

    ZiplinePose.applyTo(model, 6.0f);

    assertEquals(model.rightArm.pitch, model.rightSleeve.pitch, 0.0001f);
    assertEquals(model.leftArm.roll, model.leftSleeve.roll, 0.0001f);
    assertEquals(model.rightLeg.pitch, model.rightPants.pitch, 0.0001f);
    assertEquals(model.leftLeg.pitch, model.leftPants.pitch, 0.0001f);
  }
}
