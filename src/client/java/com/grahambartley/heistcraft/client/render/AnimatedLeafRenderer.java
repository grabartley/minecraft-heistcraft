package com.grahambartley.heistcraft.client.render;

import com.grahambartley.heistcraft.block.AnimatedLeafDoor;
import com.grahambartley.heistcraft.block.BaseDoorBlock;
import com.grahambartley.heistcraft.block.DrawbridgeDoorBlock;
import com.grahambartley.heistcraft.block.VaultDoorBlock;
import com.grahambartley.heistcraft.block.entity.AnimatedLeafBlockEntity;
import com.grahambartley.heistcraft.block.entity.PetDoorBlockEntity;
import com.grahambartley.heistcraft.pet.PetFlapColumn;
import com.grahambartley.heistcraft.structure.DoorStructure;
import com.grahambartley.heistcraft.structure.DoorStructurePlacer;
import com.grahambartley.heistcraft.structure.LeafBand;
import java.util.List;
import java.util.Optional;
import net.minecraft.block.BlockState;
import net.minecraft.block.DoorBlock;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.OverlayTexture;
import net.minecraft.client.render.RenderLayers;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.WorldRenderer;
import net.minecraft.client.render.block.BlockRenderManager;
import net.minecraft.client.render.block.entity.BlockEntityRenderer;
import net.minecraft.client.render.block.entity.BlockEntityRendererFactory;
import net.minecraft.client.render.model.BakedModel;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.registry.Registries;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.random.Random;
import net.minecraft.world.World;

public final class AnimatedLeafRenderer implements BlockEntityRenderer<AnimatedLeafBlockEntity> {

  private static final double HALF_WAY = 0.5;

  private final Random random = Random.create();

  public AnimatedLeafRenderer(final BlockEntityRendererFactory.Context context) {}

  @Override
  public void render(
      final AnimatedLeafBlockEntity entity,
      final float tickDelta,
      final MatrixStack matrices,
      final VertexConsumerProvider consumers,
      final int light,
      final int overlay) {
    final World world = entity.getWorld();
    if (world == null
        || entity.structure().isEmpty()
        || !(entity.getCachedState().getBlock() instanceof BaseDoorBlock block)
        || !(block instanceof AnimatedLeafDoor animated)) {
      return;
    }
    final DoorStructure structure = entity.structure().get();
    final List<LeafSwing> leaves = LeafSwing.of(block, structure);
    final double progress = entity.motion().progressAt(world.getTime() + tickDelta);
    final double tick = world.getTime() + tickDelta;
    final double swing = entity.shownAt(tick);
    final List<LeafBand> bands = animated.bands(structure);
    final BlockRenderManager blocks = MinecraftClient.getInstance().getBlockRenderManager();
    final BlockPos controller = entity.getPos();
    for (int column = 0; column < structure.width(); column++) {
      final LeafSwing leaf = leaves.get(structure.leafOf(column));
      for (int row = 0; row < structure.height(); row++) {
        final double turn = entity.shownAt(LeafBand.indexOf(bands, row), tick);
        final BlockPos closed = structure.posAt(column, row);
        final BlockState state =
            DoorStructurePlacer.stateFor(block, structure, column, row).with(DoorBlock.OPEN, false);
        matrices.push();
        matrices.translate(leaf.pivot().x, leaf.pivot().y, leaf.pivot().z);
        matrices.multiply(leaf.rotationAt(turn));
        matrices.translate(
            closed.getX() - controller.getX() - leaf.pivot().x,
            closed.getY() - controller.getY() - leaf.pivot().y,
            closed.getZ() - controller.getZ() - leaf.pivot().z);
        final BlockPos lit = turn < HALF_WAY ? closed : structure.openPosAt(column, row);
        final VertexConsumer buffer = consumers.getBuffer(RenderLayers.getMovingBlockLayer(state));
        final Optional<BakedModel> piece =
            WholeLeafModels.piece(
                Registries.BLOCK.getId(block).getPath(),
                leaf.width(),
                structure.height(),
                structure.leafLocalIndex(column),
                row,
                state.get(DoorBlock.HINGE));
        if (piece.isPresent()) {
          LeafPieceRenderer.render(world, piece.get(), state, lit, matrices, buffer, random);
        } else {
          blocks
              .getModelRenderer()
              .render(
                  world,
                  blocks.getModel(state),
                  state,
                  lit,
                  matrices,
                  buffer,
                  false,
                  random,
                  state.getRenderingSeed(lit),
                  OverlayTexture.DEFAULT_UV);
        }
        if (entity instanceof PetDoorBlockEntity pet
            && row == 0
            && column == PetFlapColumn.of(structure.width(), structure.facing())) {
          PetFlapRenderer.render(
              state,
              pet.flapDegreesAt(tick),
              matrices,
              consumers,
              WorldRenderer.getLightmapCoordinates(world, lit));
        }
        matrices.pop();
      }
    }
    final int partLight = WorldRenderer.getLightmapCoordinates(world, controller);
    if (block instanceof VaultDoorBlock) {
      VaultPartsRenderer.render(
          structure, leaves, progress, swing, controller, matrices, consumers, partLight);
    }
    if (block instanceof DrawbridgeDoorBlock) {
      DrawbridgeChainRenderer.render(
          structure, leaves.get(0), swing, matrices, consumers, partLight);
    }
  }

  @Override
  public boolean rendersOutsideBoundingBox(final AnimatedLeafBlockEntity entity) {
    return true;
  }
}
