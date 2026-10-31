package com.grahambartley.moredoors.camouflage;

import com.grahambartley.moredoors.config.ServerConfigHolder;
import com.grahambartley.moredoors.lock.DoorLocks;
import com.grahambartley.moredoors.sound.SoundCue;
import com.grahambartley.moredoors.sound.SoundPlayer;
import com.grahambartley.moredoors.structure.DoorStructure;
import com.grahambartley.moredoors.structure.DoorStructures;
import java.util.Optional;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.minecraft.block.BlockState;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.BlockSoundGroup;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

public final class CamouflagePick {

  private CamouflagePick() {}

  public static void register() {
    UseBlockCallback.EVENT.register(CamouflagePick::onUseBlock);
  }

  static ActionResult onUseBlock(
      final PlayerEntity player, final World world, final Hand hand, final BlockHitResult hit) {
    if (!(world instanceof ServerWorld server)) {
      return ActionResult.PASS;
    }
    final BlockPos pos = hit.getBlockPos();
    final Optional<BlockState> look =
        CamouflagePickDecision.lookFor(
            world.getBlockState(pos),
            player,
            player.getStackInHand(hand),
            ServerConfigHolder.current(),
            DoorLocks.at(server, pos));
    final Optional<DoorStructure> structure = DoorStructures.at(server, pos);
    if (look.isEmpty()
        || structure.isEmpty()
        || !world.canPlayerModifyAt(player, pos)
        || !CamouflageLooks.setCell(server, structure.get(), pos, look.get())) {
      return ActionResult.PASS;
    }
    final BlockSoundGroup sounds = look.get().getSoundGroup();
    SoundPlayer.shared()
        .atBlock(
            server,
            pos,
            SoundCue.block(
                sounds.getPlaceSound(),
                (sounds.getVolume() + 1.0f) / 2.0f,
                sounds.getPitch() * 0.8f));
    return ActionResult.SUCCESS;
  }
}
