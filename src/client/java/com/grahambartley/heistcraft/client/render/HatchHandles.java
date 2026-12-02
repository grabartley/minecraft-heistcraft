package com.grahambartley.heistcraft.client.render;

import com.grahambartley.heistcraft.HeistCraft;
import com.grahambartley.heistcraft.hatch.HatchBlock;
import com.grahambartley.heistcraft.hatch.HatchDefinition;
import com.grahambartley.heistcraft.hatch.HatchSwings;
import com.grahambartley.heistcraft.hatch.ModHatches;
import com.grahambartley.heistcraft.structure.DoorStructure;
import java.util.List;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.OverlayTexture;
import net.minecraft.client.render.TexturedRenderLayers;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.registry.Registries;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.RotationAxis;
import net.minecraft.util.math.Vec3d;

public final class HatchHandles {

  private HatchHandles() {}

  public static Identifier modelOf(final String hatch) {
    return Identifier.of(HeistCraft.MOD_ID, "block/mechanism/" + hatch + "_handle");
  }

  public static List<Identifier> all() {
    return ModHatches.DEFINITIONS.stream()
        .filter(definition -> !definition.heavy())
        .map(HatchDefinition::name)
        .map(HatchHandles::modelOf)
        .toList();
  }

  public static Vec3d cellOfHandle(final DoorStructure structure, final int leaf) {
    final Direction columns = leaf == 0 ? structure.facing() : structure.facing().getOpposite();
    final Vec3d hinge =
        Vec3d.of(structure.posAt(structure.hingeColumn(leaf), 0).subtract(structure.origin()));
    return hinge
        .add(Vec3d.of(columns.getVector()).multiply(structure.leafWidth(leaf) - 1))
        .add(
            Vec3d.of(structure.rowDirection().getVector())
                .multiply((structure.height() - 1) / 2.0));
  }

  static void render(
      final HatchBlock block,
      final DoorStructure structure,
      final List<LeafSwing> leaves,
      final double swing,
      final MatrixStack matrices,
      final VertexConsumerProvider consumers,
      final int light) {
    final MinecraftClient client = MinecraftClient.getInstance();
    final var model =
        client.getBakedModelManager().getModel(modelOf(Registries.BLOCK.getId(block).getPath()));
    for (int index = 0; index < leaves.size(); index++) {
      final LeafSwing leaf = leaves.get(index);
      final Direction columns = index == 0 ? structure.facing() : structure.facing().getOpposite();
      final Vec3d cell = cellOfHandle(structure, index);
      matrices.push();
      matrices.translate(leaf.pivot().x, leaf.pivot().y, leaf.pivot().z);
      matrices.multiply(leaf.rotationAt(swing));
      matrices.translate(-leaf.pivot().x, -leaf.pivot().y, -leaf.pivot().z);
      matrices.translate(cell.x + 0.5, cell.y, cell.z + 0.5);
      matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(HatchSwings.yawDegrees(columns)));
      matrices.translate(-0.5, 0.0, -0.5);
      client
          .getBlockRenderManager()
          .getModelRenderer()
          .render(
              matrices.peek(),
              consumers.getBuffer(TexturedRenderLayers.getEntityCutout()),
              null,
              model,
              1.0f,
              1.0f,
              1.0f,
              light,
              OverlayTexture.DEFAULT_UV);
      matrices.pop();
    }
  }
}
