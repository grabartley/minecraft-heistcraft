package com.grahambartley.heistcraft.vault.loot;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.grahambartley.heistcraft.MinecraftBootstrapExtension;
import com.grahambartley.heistcraft.registry.DoorStyleResources;
import com.grahambartley.heistcraft.registry.ModelFiles;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.block.AbstractBlock;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.world.EmptyBlockView;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

@ExtendWith(MinecraftBootstrapExtension.class)
class DepositBoxBlockTest {

  private static final double PIXELS = 16;
  private static final double MIDDLE = 8;
  private static final double CLOSE = 1.0e-6;
  private static final DepositBoxBlock BLOCK =
      new DepositBoxBlock(AbstractBlock.Settings.create().nonOpaque());

  @ParameterizedTest(name = "{0}")
  @EnumSource(DepositBoxKind.class)
  @DisplayName("a shut box is outlined as tightly as its model allows, whichever way it faces")
  void outlineFitsTheModel(final DepositBoxKind kind) throws IOException {
    double reach = 0;
    double height = 0;
    for (final JsonObject cube : cubesOfShut(kind)) {
      for (final String corner : List.of("from", "to")) {
        final List<Double> at =
            cube.getAsJsonArray(corner).asList().stream().map(JsonElement::getAsDouble).toList();
        reach = Math.max(reach, Math.abs(at.get(0) - MIDDLE));
        reach = Math.max(reach, Math.abs(at.get(2) - MIDDLE));
        height = Math.max(height, at.get(1));
      }
    }
    for (final Direction facing : Direction.Type.HORIZONTAL) {
      final Box outline =
          BLOCK
              .getDefaultState()
              .with(DepositBoxBlock.KIND, kind)
              .with(DepositBoxBlock.FACING, facing)
              .getOutlineShape(EmptyBlockView.INSTANCE, BlockPos.ORIGIN)
              .getBoundingBox();
      assertEquals((MIDDLE - reach) / PIXELS, outline.minX, CLOSE);
      assertEquals((MIDDLE - reach) / PIXELS, outline.minZ, CLOSE);
      assertEquals((MIDDLE + reach) / PIXELS, outline.maxX, CLOSE);
      assertEquals((MIDDLE + reach) / PIXELS, outline.maxZ, CLOSE);
      assertEquals(0, outline.minY, CLOSE);
      assertEquals(height / PIXELS, outline.maxY, CLOSE);
    }
  }

  private static List<JsonObject> cubesOfShut(final DepositBoxKind kind) throws IOException {
    final List<JsonObject> cubes = new ArrayList<>();
    for (final JsonElement element :
        ModelFiles.modelAt(
                DoorStyleResources.RESOURCE_ROOT.resolve(
                    "assets/heistcraft/blockstates/deposit_box.json"))
            .getAsJsonArray("multipart")) {
      final JsonObject part = element.getAsJsonObject();
      final JsonObject when = part.getAsJsonObject("when");
      if (when.has("kind")
          && kind.asString().equals(when.get("kind").getAsString())
          && !(when.has("open") && when.get("open").getAsBoolean())) {
        cubes.addAll(
            ModelFiles.cubesDrawnBy(part.getAsJsonObject("apply").get("model").getAsString()));
      }
    }
    assertFalse(cubes.isEmpty());
    return cubes;
  }
}
