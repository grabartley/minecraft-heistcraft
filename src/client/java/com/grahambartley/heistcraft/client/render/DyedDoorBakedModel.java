package com.grahambartley.heistcraft.client.render;

import com.grahambartley.heistcraft.dye.DoorDye;
import java.util.EnumMap;
import java.util.Map;
import java.util.function.Supplier;
import net.fabricmc.fabric.api.renderer.v1.model.ForwardingBakedModel;
import net.fabricmc.fabric.api.renderer.v1.render.RenderContext;
import net.minecraft.block.BlockState;
import net.minecraft.client.render.model.BakedModel;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.random.Random;
import net.minecraft.world.BlockRenderView;

public class DyedDoorBakedModel extends ForwardingBakedModel {

  private final Map<DoorDye, BakedModel> byDye;

  public DyedDoorBakedModel(final Map<DoorDye, BakedModel> byDye) {
    if (!byDye.containsKey(DoorDye.UNDYED)) {
      throw new IllegalArgumentException("A dyed door model needs an undyed model to fall back on");
    }
    this.byDye = new EnumMap<>(byDye);
    this.wrapped = byDye.get(DoorDye.UNDYED);
  }

  public BakedModel modelFor(final Object renderData) {
    return renderData instanceof DoorDye dye ? byDye.getOrDefault(dye, wrapped) : wrapped;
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
    modelFor(blockView.getBlockEntityRenderData(pos))
        .emitBlockQuads(blockView, state, pos, randomSupplier, context);
  }
}
