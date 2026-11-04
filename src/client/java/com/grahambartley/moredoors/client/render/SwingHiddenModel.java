package com.grahambartley.moredoors.client.render;

import java.util.function.Predicate;
import java.util.function.Supplier;
import net.fabricmc.fabric.api.renderer.v1.model.ForwardingBakedModel;
import net.fabricmc.fabric.api.renderer.v1.render.RenderContext;
import net.minecraft.block.BlockState;
import net.minecraft.client.render.model.BakedModel;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.random.Random;
import net.minecraft.world.BlockRenderView;

public final class SwingHiddenModel extends ForwardingBakedModel {

  private final Predicate<BlockPos> swinging;

  public SwingHiddenModel(final BakedModel base, final Predicate<BlockPos> swinging) {
    this.wrapped = base;
    this.swinging = swinging;
  }

  public static BakedModel unwrapped(final BakedModel model) {
    return model instanceof SwingHiddenModel hidden ? hidden.wrapped : model;
  }

  @Override
  public boolean isVanillaAdapter() {
    return false;
  }

  @Override
  public void emitBlockQuads(
      final BlockRenderView blockView,
      final BlockState state,
      final BlockPos pos,
      final Supplier<Random> randomSupplier,
      final RenderContext context) {
    if (!swinging.test(pos)) {
      super.emitBlockQuads(blockView, state, pos, randomSupplier, context);
    }
  }
}
