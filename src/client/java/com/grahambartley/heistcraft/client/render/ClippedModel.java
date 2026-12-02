package com.grahambartley.heistcraft.client.render;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import net.minecraft.block.BlockState;
import net.minecraft.client.render.model.BakedModel;
import net.minecraft.client.render.model.BakedQuad;
import net.minecraft.client.render.model.json.ModelOverrideList;
import net.minecraft.client.render.model.json.ModelTransformation;
import net.minecraft.client.texture.Sprite;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.random.Random;

public final class ClippedModel implements BakedModel {

  private final BakedModel model;
  private final CellCut cellCut;
  private final Map<Optional<Direction>, List<BakedQuad>> cut = new HashMap<>();

  public ClippedModel(final BakedModel model, final CellCut cellCut) {
    this.model = model;
    this.cellCut = cellCut;
  }

  @Override
  public List<BakedQuad> getQuads(
      final BlockState state, final Direction face, final Random random) {
    return cut.computeIfAbsent(
        Optional.ofNullable(face), side -> cutQuads(model.getQuads(state, face, random)));
  }

  private List<BakedQuad> cutQuads(final List<BakedQuad> quads) {
    final List<BakedQuad> kept = new ArrayList<>(quads.size());
    for (final BakedQuad quad : quads) {
      cutQuad(quad).ifPresent(kept::add);
    }
    return List.copyOf(kept);
  }

  private Optional<BakedQuad> cutQuad(final BakedQuad quad) {
    Optional<int[]> data = Optional.of(quad.getVertexData());
    for (final Direction.Axis axis : Direction.Axis.values()) {
      final float low = (float) cellCut.min(axis);
      final float high = (float) cellCut.max(axis);
      if (data.isEmpty() || (low == 0.0f && high == 1.0f)) {
        continue;
      }
      final Direction face = quad.getFace();
      if (face == Direction.from(axis, Direction.AxisDirection.NEGATIVE) && low > 0.0f) {
        data = data.map(vertices -> QuadClip.movedTo(vertices, axis, low));
      } else if (face == Direction.from(axis, Direction.AxisDirection.POSITIVE) && high < 1.0f) {
        data = data.map(vertices -> QuadClip.movedTo(vertices, axis, high));
      } else {
        data = data.flatMap(vertices -> QuadClip.clip(vertices, axis, low, high));
      }
    }
    return data.map(vertices -> withData(quad, vertices));
  }

  private static BakedQuad withData(final BakedQuad quad, final int[] data) {
    return new BakedQuad(
        data, quad.getColorIndex(), quad.getFace(), quad.getSprite(), quad.hasShade());
  }

  @Override
  public boolean useAmbientOcclusion() {
    return model.useAmbientOcclusion();
  }

  @Override
  public boolean hasDepth() {
    return model.hasDepth();
  }

  @Override
  public boolean isSideLit() {
    return model.isSideLit();
  }

  @Override
  public boolean isBuiltin() {
    return model.isBuiltin();
  }

  @Override
  public Sprite getParticleSprite() {
    return model.getParticleSprite();
  }

  @Override
  public ModelTransformation getTransformation() {
    return model.getTransformation();
  }

  @Override
  public ModelOverrideList getOverrides() {
    return model.getOverrides();
  }
}
