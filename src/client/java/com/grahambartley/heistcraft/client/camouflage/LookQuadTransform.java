package com.grahambartley.heistcraft.client.camouflage;

import java.util.Optional;
import net.fabricmc.fabric.api.renderer.v1.RendererAccess;
import net.fabricmc.fabric.api.renderer.v1.material.BlendMode;
import net.fabricmc.fabric.api.renderer.v1.material.MaterialFinder;
import net.fabricmc.fabric.api.renderer.v1.mesh.MutableQuadView;
import net.fabricmc.fabric.api.renderer.v1.render.RenderContext;
import net.minecraft.block.BlockState;
import net.minecraft.client.render.RenderLayers;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;

final class LookQuadTransform implements RenderContext.QuadTransform {

  private static final int VERTICES = 4;
  private static final int STRIDE = 8;
  private static final int U = 4;
  private static final int V = 5;

  private final BlendMode blendMode;
  private final MaterialFinder materials = RendererAccess.INSTANCE.getRenderer().materialFinder();
  private final Vec3d offset;
  private final LeafShaper leaf;
  private final int[] vertexData = new int[VERTICES * STRIDE];

  private LookQuadTransform(final BlockState look, final Vec3d offset, final LeafShaper leaf) {
    this.blendMode = BlendMode.fromRenderLayer(RenderLayers.getBlockLayer(look));
    this.offset = offset;
    this.leaf = leaf;
  }

  static LookQuadTransform shut(final BlockState look, final Vec3d offset) {
    return new LookQuadTransform(look, offset, null);
  }

  static LookQuadTransform leaf(final BlockState look, final LeafShaper leaf) {
    return new LookQuadTransform(look, Vec3d.ZERO, leaf);
  }

  @Override
  public boolean transform(final MutableQuadView quad) {
    quad.material(materials.copyFrom(quad.material()).blendMode(blendMode).find());
    if (leaf != null) {
      return shapeIntoLeaf(quad);
    }
    if (!offset.equals(Vec3d.ZERO)) {
      shift(quad);
    }
    return true;
  }

  private void shift(final MutableQuadView quad) {
    for (int vertex = 0; vertex < VERTICES; vertex++) {
      quad.pos(
          vertex,
          quad.x(vertex) + (float) offset.x,
          quad.y(vertex) + (float) offset.y,
          quad.z(vertex) + (float) offset.z);
    }
  }

  private boolean shapeIntoLeaf(final MutableQuadView quad) {
    quad.toVanilla(vertexData, 0);
    final Direction nominal = quad.nominalFace();
    final Optional<LeafShaper.Shaped> shaped = leaf.shape(vertexData, quad.cullFace());
    if (shaped.isEmpty()) {
      return false;
    }
    final int[] data = shaped.get().vertexData();
    for (int vertex = 0; vertex < VERTICES; vertex++) {
      final int at = vertex * STRIDE;
      quad.pos(
          vertex,
          Float.intBitsToFloat(data[at]),
          Float.intBitsToFloat(data[at + 1]),
          Float.intBitsToFloat(data[at + 2]));
      quad.uv(vertex, Float.intBitsToFloat(data[at + U]), Float.intBitsToFloat(data[at + V]));
    }
    quad.cullFace(shaped.get().cullFace());
    quad.nominalFace(nominal == null ? null : leaf.turned(nominal));
    return true;
  }
}
