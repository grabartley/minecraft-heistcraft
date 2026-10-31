package com.grahambartley.moredoors.gate;

import com.grahambartley.moredoors.frame.RefusalFeedback;
import com.grahambartley.moredoors.frame.RefusalReason;
import com.grahambartley.moredoors.sound.DoorSoundEvents;
import com.grahambartley.moredoors.sound.SoundCue;
import com.grahambartley.moredoors.sound.SoundPlayer;
import com.grahambartley.moredoors.structure.DoorStructure;
import com.grahambartley.moredoors.structure.DoorStructures;
import java.util.Optional;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.Text;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.GlobalPos;

public final class GateLeverLinking {

  public static final String LINKED_KEY = "more-doors.gate_lever.linked";
  public static final float VOLUME = 0.7f;
  public static final float PITCH = 1.0f;

  private GateLeverLinking() {}

  public static void link(
      final ServerWorld world,
      final BlockPos clicked,
      final PlayerEntity player,
      final ItemStack stack) {
    final Optional<DoorStructure> gate = DoorStructures.at(world, clicked);
    if (gate.isEmpty()) {
      RefusalFeedback.give(player, RefusalReason.GATE_MISSING);
      return;
    }
    stack.set(GateLevers.link(), GlobalPos.create(world.getRegistryKey(), gate.get().origin()));
    player.sendMessage(Text.translatable(LINKED_KEY), true);
    SoundPlayer.shared()
        .atBlock(world, clicked, SoundCue.block(DoorSoundEvents.GATE_LEVER_LINK, VOLUME, PITCH));
  }
}
