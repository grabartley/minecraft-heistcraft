package com.grahambartley.heistcraft.client.render.enemy;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;

import java.util.function.Consumer;
import java.util.stream.Stream;
import net.minecraft.client.model.ModelPart;
import net.minecraft.client.model.TexturedModelData;
import org.junit.jupiter.api.Named;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

class CountingOrderModelsTest {

  private static Arguments model(
      final String name, final TexturedModelData data, final Consumer<ModelPart> build) {
    return Arguments.of(Named.of(name, data), build);
  }

  static Stream<Arguments> models() {
    return Stream.of(
        model("turnkey", TurnkeyModel.getTexturedModelData(), TurnkeyModel::new),
        model("bellringer", BellringerModel.getTexturedModelData(), BellringerModel::new),
        model("clerk", ClerkModel.getTexturedModelData(), ClerkModel::new),
        model("bailiff", BailiffModel.getTexturedModelData(), BailiffModel::new),
        model("auditor", AuditorModel.getTexturedModelData(), AuditorModel::new));
  }

  @ParameterizedTest
  @MethodSource("models")
  void everyBoneTheModelNamesExists(final TexturedModelData data, final Consumer<ModelPart> build) {
    assertDoesNotThrow(() -> build.accept(data.createModel()));
  }
}
