package com.grahambartley.heistcraft.client.render;

import com.grahambartley.heistcraft.block.DoorModelTurn;
import com.grahambartley.heistcraft.block.SlidingDoorBlock;
import com.grahambartley.heistcraft.block.entity.DyedCell;
import com.grahambartley.heistcraft.block.entity.SlidingDoorBlockEntity;
import com.grahambartley.heistcraft.client.registry.DyedDoorTints;
import com.grahambartley.heistcraft.dye.DoorDye;
import com.grahambartley.heistcraft.structure.DoorStructure;
import java.util.Optional;
import net.minecraft.block.BlockState;
import net.minecraft.block.enums.DoorHinge;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.RenderLayers;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.block.entity.BlockEntityRenderer;
import net.minecraft.client.render.block.entity.BlockEntityRendererFactory;
import net.minecraft.client.render.model.BakedModel;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.registry.Registries;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.random.Random;
import net.minecraft.world.World;

public final class SlidingDoorRenderer implements BlockEntityRenderer<SlidingDoorBlockEntity> {

  private static final int CUT_MODELS_KEPT = 256;

  private final ClippedModels clippedModels = new ClippedModels(CUT_MODELS_KEPT);
  private final Random random = Random.create();

  public SlidingDoorRenderer(final BlockEntityRendererFactory.Context context) {}

  @Override
  public void render(
      final SlidingDoorBlockEntity entity,
      final float tickDelta,
      final MatrixStack matrices,
      final VertexConsumerProvider consumers,
      final int light,
      final int overlay) {
    final World world = entity.getWorld();
    if (world == null
        || entity.structure().isEmpty()
        || !(entity.getCachedState().getBlock() instanceof SlidingDoorBlock door)) {
      return;
    }
    final DoorStructure structure = entity.structure().get();
    final String style = Registries.BLOCK.getId(door).getPath();
    final int turn = (int) DoorModelTurn.alongWidth(structure.widthDirection());
    final BlockPos controller = entity.getPos();
    for (final PanelPiece piece :
        PanelPieces.of(structure, entity.offsetAt(world.getTime() + tickDelta), door.headDepth())) {
      final BlockPos pos = structure.posAt(piece.column(), piece.row());
      final BlockState state = world.getBlockState(pos);
      if (state.getBlock() instanceof SlidingDoorBlock) {
        final Optional<BakedModel> whole =
            WholeLeafModels.piece(
                style,
                structure.width(),
                structure.height(),
                piece.column(),
                piece.row(),
                DoorHinge.LEFT,
                DoorDye.UNDYED);
        final int degrees = whole.isPresent() ? turn : 0;
        final BakedModel model =
            clippedModels.cut(
                whole.orElseGet(
                    () -> MinecraftClient.getInstance().getBlockRenderManager().getModel(state)),
                piece.cut().inModelTurned(degrees));
        final int tint = tintOf(world, pos, piece);
        matrices.push();
        matrices.translate(
            pos.getX() - controller.getX() + piece.shift().getX(),
            pos.getY() - controller.getY() + piece.shift().getY(),
            pos.getZ() - controller.getZ() + piece.shift().getZ());
        LeafPieceRenderer.render(
            world,
            model,
            state,
            pos,
            degrees,
            index -> tint,
            matrices,
            consumers.getBuffer(RenderLayers.getMovingBlockLayer(state)),
            random);
        matrices.pop();
      }
    }
  }

  private static int tintOf(final World world, final BlockPos pos, final PanelPiece piece) {
    return !piece.fixed() && world.getBlockEntity(pos) instanceof DyedCell cell
        ? DyedDoorTints.blockTint(cell.dye())
        : DyedDoorTints.UNTINTED;
  }

  @Override
  public boolean rendersOutsideBoundingBox(final SlidingDoorBlockEntity entity) {
    return true;
  }
}
