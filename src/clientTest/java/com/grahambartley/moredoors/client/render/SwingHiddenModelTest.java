package com.grahambartley.moredoors.client.render;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;

import com.grahambartley.moredoors.MinecraftBootstrapExtension;
import java.util.function.Supplier;
import net.fabricmc.fabric.api.renderer.v1.render.RenderContext;
import net.minecraft.client.render.model.BakedModel;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.random.Random;
import net.minecraft.world.BlockRenderView;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MinecraftBootstrapExtension.class)
class SwingHiddenModelTest {

  private static final BlockPos SWINGING = new BlockPos(1, 2, 3);
  private static final BlockPos RESTING = new BlockPos(4, 5, 6);

  private final BakedModel base = mock(BakedModel.class);
  private final SwingHiddenModel model = new SwingHiddenModel(base, SWINGING::equals);
  private final Supplier<Random> random = Random::create;

  @Test
  @DisplayName("it draws through the Fabric renderer so it knows which cell it is drawing")
  void itIsNotAVanillaAdapter() {
    assertFalse(model.isVanillaAdapter());
  }

  @Test
  @DisplayName("a swinging cell draws nothing in the world, a resting one draws as before")
  void onlySwingingCellsAreHidden() {
    final BlockRenderView view = mock(BlockRenderView.class);
    final RenderContext context = mock(RenderContext.class);

    model.emitBlockQuads(view, null, SWINGING, random, context);
    model.emitBlockQuads(view, null, RESTING, random, context);

    verify(base, never()).emitBlockQuads(view, null, SWINGING, random, context);
    verify(base).emitBlockQuads(view, null, RESTING, random, context);
  }

  @Test
  @DisplayName("the swing itself draws the model underneath")
  void unwrappingGivesTheModelUnderneath() {
    assertSame(base, SwingHiddenModel.unwrapped(model));
    assertSame(base, SwingHiddenModel.unwrapped(base));
  }
}
