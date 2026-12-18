package com.grahambartley.heistcraft.client.render;

import com.grahambartley.heistcraft.block.BaseDoorBlock;
import com.grahambartley.heistcraft.block.DoorModelTurn;
import com.grahambartley.heistcraft.dye.DoorDye;
import com.grahambartley.heistcraft.structure.DoorStructure;
import java.util.Optional;
import net.minecraft.block.BlockState;
import net.minecraft.block.DoorBlock;
import net.minecraft.block.enums.DoorHinge;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.OverlayTexture;
import net.minecraft.client.render.RenderLayers;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.WorldRenderer;
import net.minecraft.client.render.block.BlockRenderManager;
import net.minecraft.client.render.model.BakedModel;
import net.minecraft.client.render.model.BakedQuad;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.registry.Registries;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.RotationAxis;
import net.minecraft.util.math.random.Random;
import net.minecraft.world.World;

public final class LeafPieceRenderer {

  private static final float CENTRE = 0.5f;
  private static final Direction[] NO_SIDE = {null};

  private LeafPieceRenderer() {}

  public static void cell(
      final World world,
      final BaseDoorBlock block,
      final DoorStructure structure,
      final int column,
      final int row,
      final boolean flap,
      final DoorDye dye,
      final BlockState state,
      final BlockPos lit,
      final MatrixStack matrices,
      final VertexConsumerProvider consumers,
      final Random random) {
    final VertexConsumer buffer = consumers.getBuffer(RenderLayers.getMovingBlockLayer(state));
    final String style = Registries.BLOCK.getId(block).getPath();
    final int leafWidth = structure.leafWidth(structure.leafOf(column));
    final int local = structure.leafLocalIndex(column);
    final DoorHinge hinge = state.get(DoorBlock.HINGE);
    final Optional<BakedModel> piece =
        flap
            ? WholeLeafModels.flapPiece(style, leafWidth, structure.height(), local, hinge, dye)
            : WholeLeafModels.piece(style, leafWidth, structure.height(), local, row, hinge, dye);
    if (piece.isPresent()) {
      render(world, piece.get(), state, lit, matrices, buffer, random);
      return;
    }
    final BlockRenderManager blocks = MinecraftClient.getInstance().getBlockRenderManager();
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

  private static void render(
      final World world,
      final BakedModel piece,
      final BlockState state,
      final BlockPos lit,
      final MatrixStack matrices,
      final VertexConsumer buffer,
      final Random random) {
    final int degrees = (int) DoorModelTurn.degrees(state.get(DoorBlock.FACING));
    final int light = WorldRenderer.getLightmapCoordinates(world, lit);
    matrices.push();
    matrices.translate(CENTRE, 0.0f, CENTRE);
    matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(-degrees));
    matrices.translate(-CENTRE, 0.0f, -CENTRE);
    final MatrixStack.Entry entry = matrices.peek();
    draw(world, piece, state, NO_SIDE, lit, degrees, light, entry, buffer, random);
    draw(world, piece, state, Direction.values(), lit, degrees, light, entry, buffer, random);
    matrices.pop();
  }

  private static void draw(
      final World world,
      final BakedModel piece,
      final BlockState state,
      final Direction[] sides,
      final BlockPos lit,
      final int degrees,
      final int light,
      final MatrixStack.Entry entry,
      final VertexConsumer buffer,
      final Random random) {
    for (final Direction side : sides) {
      for (final BakedQuad quad : piece.getQuads(state, side, random)) {
        final float shade =
            world.getBrightness(LeafShade.turned(quad.getFace(), degrees), quad.hasShade());
        final int tint =
            quad.hasColor()
                ? MinecraftClient.getInstance()
                    .getBlockColors()
                    .getColor(state, world, lit, quad.getColorIndex())
                : LeafShade.WHITE;
        buffer.quad(
            entry,
            quad,
            shade * LeafShade.channel(tint, LeafShade.RED),
            shade * LeafShade.channel(tint, LeafShade.GREEN),
            shade * LeafShade.channel(tint, LeafShade.BLUE),
            1.0f,
            light,
            OverlayTexture.DEFAULT_UV);
      }
    }
  }
}
