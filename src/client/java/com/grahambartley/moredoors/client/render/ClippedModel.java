package com.grahambartley.moredoors.client.render;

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
  private final float low;
  private final float high;
  private final Map<Optional<Direction>, List<BakedQuad>> cut = new HashMap<>();

  public ClippedModel(final BakedModel model, final float low, final float high) {
    if (low < 0.0f || high > 1.0f || low >= high) {
      throw new IllegalArgumentException("A cut from " + low + " to " + high + " keeps nothing");
    }
    this.model = model;
    this.low = low;
    this.high = high;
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
      if (quad.getFace() == Direction.DOWN && low > 0.0f) {
        kept.add(withData(quad, QuadClip.movedTo(quad.getVertexData(), low)));
      } else if (quad.getFace() == Direction.UP && high < 1.0f) {
        kept.add(withData(quad, QuadClip.movedTo(quad.getVertexData(), high)));
      } else {
        QuadClip.clip(quad.getVertexData(), low, high)
            .ifPresent(data -> kept.add(withData(quad, data)));
      }
    }
    return List.copyOf(kept);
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
