package com.grahambartley.moredoors.client.render;

import java.util.List;
import net.minecraft.block.BlockState;
import net.minecraft.client.render.model.BakedModel;
import net.minecraft.client.render.model.BakedQuad;
import net.minecraft.client.render.model.json.ModelOverrideList;
import net.minecraft.client.render.model.json.ModelTransformation;
import net.minecraft.client.texture.Sprite;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.random.Random;

public record ClippedModel(BakedModel model, float low, float high) implements BakedModel {

  @Override
  public List<BakedQuad> getQuads(
      final BlockState state, final Direction face, final Random random) {
    return model.getQuads(state, face, random).stream()
        .flatMap(
            quad ->
                QuadClip.clip(quad.getVertexData(), low, high)
                    .map(
                        data ->
                            new BakedQuad(
                                data,
                                quad.getColorIndex(),
                                quad.getFace(),
                                quad.getSprite(),
                                quad.hasShade()))
                    .stream())
        .toList();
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
