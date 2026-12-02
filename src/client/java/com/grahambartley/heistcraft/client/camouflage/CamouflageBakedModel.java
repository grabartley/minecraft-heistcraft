package com.grahambartley.heistcraft.client.camouflage;

import com.grahambartley.heistcraft.block.CamouflageDoorBlock;
import java.util.Optional;
import java.util.function.Supplier;
import net.fabricmc.fabric.api.renderer.v1.model.ForwardingBakedModel;
import net.fabricmc.fabric.api.renderer.v1.render.RenderContext;
import net.minecraft.block.BlockState;
import net.minecraft.block.DoorBlock;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.model.BakedModel;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.random.Random;
import net.minecraft.world.BlockRenderView;

public final class CamouflageBakedModel extends ForwardingBakedModel {

  private final ClientCamouflage looks;

  public CamouflageBakedModel(final BakedModel base, final ClientCamouflage looks) {
    this.wrapped = base;
    this.looks = looks;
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
    final Optional<ClientCamouflage.Cell> cell = looks.at(pos);
    if (cell.isEmpty() || !(state.getBlock() instanceof CamouflageDoorBlock)) {
      super.emitBlockQuads(blockView, state, pos, randomSupplier, context);
      return;
    }
    final BlockState look = cell.get().look();
    context.pushTransform(transformFor(blockView, state, pos, look));
    MinecraftClient.getInstance()
        .getBlockRenderManager()
        .getModel(look)
        .emitBlockQuads(
            blockView, look, pos, seededAs(randomSupplier, look, cell.get().closed()), context);
    context.popTransform();
  }

  private static LookQuadTransform transformFor(
      final BlockRenderView blockView,
      final BlockState state,
      final BlockPos pos,
      final BlockState look) {
    return state.get(DoorBlock.OPEN)
        ? LookQuadTransform.leaf(
            look,
            new LeafShaper(
                state.get(DoorBlock.FACING),
                state.get(DoorBlock.HINGE),
                (float) CamouflageDoorBlock.LEAF_THICKNESS))
        : LookQuadTransform.shut(look, look.getModelOffset(blockView, pos));
  }

  static Supplier<Random> seededAs(
      final Supplier<Random> randomSupplier, final BlockState look, final BlockPos closed) {
    return () -> {
      final Random random = randomSupplier.get();
      random.setSeed(look.getRenderingSeed(closed));
      return random;
    };
  }
}
