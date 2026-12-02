package com.grahambartley.heistcraft.client.render;

import static org.junit.jupiter.api.Assertions.assertNotNull;

import java.util.stream.Stream;
import net.minecraft.util.Identifier;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;

class MechanismModelsTest {

  private static Stream<Identifier> models() {
    return MechanismModels.all().stream();
  }

  @ParameterizedTest
  @MethodSource("models")
  @DisplayName("every moving part the renderers draw ships its model")
  void everyPartShipsItsModel(final Identifier model) {
    final String path = "/assets/" + model.getNamespace() + "/models/" + model.getPath() + ".json";
    assertNotNull(MechanismModelsTest.class.getResource(path), "No model at " + path);
  }
}
