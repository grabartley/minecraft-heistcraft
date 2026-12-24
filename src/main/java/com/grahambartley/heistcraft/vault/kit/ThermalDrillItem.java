package com.grahambartley.heistcraft.vault.kit;

import com.grahambartley.heistcraft.config.ServerConfigHolder;
import com.grahambartley.heistcraft.lock.DoorLock;
import com.grahambartley.heistcraft.lock.DoorLocks;
import com.grahambartley.heistcraft.sound.KitSoundEvents;
import com.grahambartley.heistcraft.sound.SoundCue;
import com.grahambartley.heistcraft.sound.SoundPlayer;
import com.grahambartley.heistcraft.structure.DoorStructure;
import com.grahambartley.heistcraft.structure.DoorStructures;
import com.grahambartley.heistcraft.vault.clock.HeistClocks;
import com.grahambartley.heistcraft.vault.heat.HeatBand;
import com.grahambartley.heistcraft.vault.heat.HeatSource;
import com.grahambartley.heistcraft.vault.heat.VaultHeat;
import com.grahambartley.heistcraft.vault.relic.SealedDoorTool;
import com.grahambartley.heistcraft.vault.site.VaultSite;
import com.grahambartley.heistcraft.vault.site.VaultSites;
import java.util.Optional;
import net.minecraft.block.BlockState;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;

public final class ThermalDrillItem extends Item implements SealedDoorTool {

  private static final String TURNED_OFF_KEY = "heistcraft.thermal_drill.disabled";
  private static final String NETHERITE_KEY = "heistcraft.thermal_drill.netherite";
  private static final String NO_ROOM_KEY = "heistcraft.thermal_drill.no_room";
  private static final String ALREADY_KEY = "heistcraft.thermal_drill.already_mounted";
  private static final float VOLUME = 1.0f;
  private static final float PITCH = 1.0f;

  public ThermalDrillItem(final Settings settings) {
    super(settings);
  }

  @Override
  public ActionResult useOnSealedDoor(
      final ServerWorld world,
      final BlockPos anchor,
      final ServerPlayerEntity player,
      final ItemStack held,
      final BlockHitResult hit) {
    final Optional<DoorLock> lock = DoorLocks.store(world).get(anchor).filter(DoorLock::locked);
    if (lock.isEmpty()) {
      return ActionResult.PASS;
    }
    final boolean enabled = ServerConfigHolder.current().vaults().drillEnabled();
    switch (DrillRules.verdict(enabled, lock.get().metal())) {
      case TURNED_OFF -> player.sendMessage(Text.translatable(TURNED_OFF_KEY), true);
      case NETHERITE -> player.sendMessage(Text.translatable(NETHERITE_KEY), true);
      case MOUNT -> mount(world, anchor, player, held, hit);
    }
    return ActionResult.SUCCESS;
  }

  private static void mount(
      final ServerWorld world,
      final BlockPos anchor,
      final ServerPlayerEntity player,
      final ItemStack held,
      final BlockHitResult hit) {
    final Direction side = hit.getSide();
    final BlockPos spot = hit.getBlockPos().offset(side);
    final Optional<VaultSite> site = VaultSites.of(world).activeAt(anchor);
    if (site.isEmpty() || !side.getAxis().isHorizontal() || !roomAt(world, spot)) {
      player.sendMessage(Text.translatable(NO_ROOM_KEY), true);
      return;
    }
    if (alreadyDrilled(world, anchor)) {
      player.sendMessage(Text.translatable(ALREADY_KEY), true);
      return;
    }
    world.setBlockState(
        spot,
        VaultKit.drillBlock()
            .getDefaultState()
            .with(ThermalDrillBlock.FACING, side.getOpposite())
            .with(ThermalDrillBlock.RUNNING, true));
    if (world.getBlockEntity(spot) instanceof ThermalDrillBlockEntity drill) {
      drill.mountedBy(player.getUuid(), anchor);
    }
    held.decrementUnlessCreative(1, player);
    HeistClocks.start(world, anchor, player);
    VaultHeat.raiseToBand(world, site.get(), HeatBand.ALARM, HeatSource.DRILL.by(player));
    SoundPlayer.shared()
        .atBlock(world, spot, SoundCue.block(KitSoundEvents.DRILL_MOUNT, VOLUME, PITCH));
  }

  private static boolean roomAt(final ServerWorld world, final BlockPos spot) {
    final BlockState state = world.getBlockState(spot);
    return state.isReplaceable();
  }

  private static boolean alreadyDrilled(final ServerWorld world, final BlockPos anchor) {
    return DoorStructures.at(world, anchor).stream()
        .map(DoorStructure::positions)
        .flatMap(positions -> positions.stream())
        .flatMap(cell -> Direction.Type.HORIZONTAL.stream().map(cell::offset))
        .anyMatch(cell -> world.getBlockState(cell).isOf(VaultKit.drillBlock()));
  }
}
