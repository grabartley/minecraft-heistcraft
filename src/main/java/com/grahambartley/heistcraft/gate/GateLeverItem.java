package com.grahambartley.heistcraft.gate;

import com.grahambartley.heistcraft.block.PortcullisDoorBlock;
import com.grahambartley.heistcraft.config.ServerConfigHolder;
import com.grahambartley.heistcraft.frame.RefusalFeedback;
import com.grahambartley.heistcraft.frame.RefusalReason;
import com.grahambartley.heistcraft.structure.DoorStructure;
import com.grahambartley.heistcraft.structure.DoorStructures;
import java.util.List;
import java.util.Optional;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.BlockItem;
import net.minecraft.item.ItemPlacementContext;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ItemUsageContext;
import net.minecraft.item.tooltip.TooltipType;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Formatting;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.GlobalPos;
import net.minecraft.world.World;

public class GateLeverItem extends BlockItem {

  public static final String LINKED_KEY = "heistcraft.gate_lever.tooltip.linked";
  public static final String UNLINKED_KEY = "heistcraft.gate_lever.tooltip.unlinked";

  public GateLeverItem(final Block block, final Settings settings) {
    super(block, settings);
  }

  @Override
  public ActionResult useOnBlock(final ItemUsageContext context) {
    final PlayerEntity player = context.getPlayer();
    final BlockState target = context.getWorld().getBlockState(context.getBlockPos());
    if (player == null
        || !player.isSneaking()
        || !(target.getBlock() instanceof PortcullisDoorBlock)) {
      return super.useOnBlock(context);
    }
    if (context.getWorld() instanceof ServerWorld world) {
      GateLeverLinking.link(world, context.getBlockPos(), player, context.getStack());
    }
    return ActionResult.SUCCESS;
  }

  @Override
  public ActionResult place(final ItemPlacementContext context) {
    if (!(context.getWorld() instanceof ServerWorld world)) {
      return ActionResult.SUCCESS;
    }
    final Optional<GlobalPos> link = linkOf(context.getStack());
    final Optional<RefusalReason> refusal =
        GateLeverPlacing.refusalFor(
            link,
            world.getRegistryKey(),
            context.getBlockPos(),
            link.map(gate -> cellsOf(world, gate)).orElse(List.of()),
            ServerConfigHolder.current().gateLevers().gateLeverRange());
    if (refusal.isPresent()) {
      RefusalFeedback.give(context.getPlayer(), refusal.get());
      return ActionResult.FAIL;
    }
    return super.place(context);
  }

  @Override
  protected boolean postPlacement(
      final BlockPos pos,
      final World world,
      final PlayerEntity player,
      final ItemStack stack,
      final BlockState state) {
    if (world instanceof ServerWorld server) {
      linkOf(stack).ifPresent(link -> GateLeverStates.install(server, pos, link.pos()));
    }
    return super.postPlacement(pos, world, player, stack, state);
  }

  @Override
  public void appendTooltip(
      final ItemStack stack,
      final TooltipContext context,
      final List<Text> tooltip,
      final TooltipType type) {
    super.appendTooltip(stack, context, tooltip, type);
    tooltip.add(
        linkOf(stack)
            .map(
                link ->
                    (Text)
                        Text.translatable(
                            LINKED_KEY, link.pos().getX(), link.pos().getY(), link.pos().getZ()))
            .orElseGet(() -> Text.translatable(UNLINKED_KEY))
            .copy()
            .formatted(Formatting.GRAY));
  }

  private static Optional<GlobalPos> linkOf(final ItemStack stack) {
    return Optional.ofNullable(stack.get(GateLevers.link()));
  }

  private static List<BlockPos> cellsOf(final ServerWorld world, final GlobalPos gate) {
    return GateLeverStates.isLoaded(world, gate.pos())
        ? DoorStructures.at(world, gate.pos())
            .map(DoorStructure::reservedPositions)
            .orElse(List.of())
        : List.of();
  }
}
