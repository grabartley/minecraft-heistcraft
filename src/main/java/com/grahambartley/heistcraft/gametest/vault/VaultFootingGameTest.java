package com.grahambartley.heistcraft.gametest.vault;

import com.grahambartley.heistcraft.gametest.lock.LockTestSupport;
import com.grahambartley.heistcraft.vault.world.VaultColumns;
import com.grahambartley.heistcraft.vault.world.VaultFooting;
import java.util.List;
import java.util.Optional;
import net.fabricmc.fabric.api.gametest.v1.FabricGameTest;
import net.minecraft.block.Blocks;
import net.minecraft.structure.PoolStructurePiece;
import net.minecraft.structure.StructureLiquidSettings;
import net.minecraft.structure.StructurePiece;
import net.minecraft.structure.pool.StructurePool;
import net.minecraft.structure.pool.StructurePoolElement;
import net.minecraft.test.GameTest;
import net.minecraft.test.TestContext;
import net.minecraft.util.BlockRotation;
import net.minecraft.util.math.BlockBox;
import net.minecraft.util.math.BlockPos;

public final class VaultFootingGameTest implements FabricGameTest {

  private static final String TEMPLATE = LockTestSupport.FRAME_TEMPLATE;
  private static final int SEA = 63;
  private static final VaultFooting LAVA =
      new VaultFooting(
          SEA,
          Blocks.LAVA,
          0,
          Optional.of(new VaultFooting.Body(List.of("/landing_"), Optional.empty())));
  private static final VaultColumns OPEN_SEA =
      (x, y, z) -> (y <= SEA ? Blocks.LAVA : Blocks.AIR).getDefaultState();
  private static final VaultColumns SHORE =
      (x, y, z) -> (y <= SEA ? Blocks.NETHERRACK : Blocks.AIR).getDefaultState();

  private static PoolStructurePiece piece(final TestContext context, final String name) {
    return new PoolStructurePiece(
        context.getWorld().getStructureTemplateManager(),
        StructurePoolElement.ofSingle(name).apply(StructurePool.Projection.RIGID),
        new BlockPos(100, 64, 200),
        0,
        BlockRotation.NONE,
        new BlockBox(BlockPos.ORIGIN),
        StructureLiquidSettings.IGNORE_WATERLOGGING);
  }

  @GameTest(templateName = TEMPLATE, tickLimit = 20)
  public void theBodyStandsOverOpenSea(final TestContext context) {
    final List<StructurePiece> pieces =
        List.of(
            piece(context, "heistcraft:vault/test/hall_a"),
            piece(context, "heistcraft:vault/test/landing_a"));
    context.assertTrue(LAVA.carries(pieces, OPEN_SEA), "Open sea carries the body");
    context.assertFalse(LAVA.carries(pieces, SHORE), "Shore under the hall refuses it");
    context.complete();
  }

  @GameTest(templateName = TEMPLATE, tickLimit = 20)
  public void onlyTheShorePiecesMayTouchTheShore(final TestContext context) {
    context.assertTrue(
        LAVA.carries(List.of(piece(context, "heistcraft:vault/test/landing_a")), SHORE),
        "A landing may stand on the shore");
    context.complete();
  }

  @GameTest(templateName = TEMPLATE, tickLimit = 20)
  public void aFootingWithoutABodyCarriesAnything(final TestContext context) {
    final VaultFooting centreOnly = new VaultFooting(SEA, Blocks.LAVA, 0, Optional.empty());
    context.assertTrue(
        centreOnly.carries(List.of(piece(context, "heistcraft:vault/test/hall_a")), SHORE),
        "Only the centre is checked");
    context.complete();
  }
}
