package com.grahambartley.heistcraft.knock;

import com.grahambartley.heistcraft.block.CamouflageDoorBlock;
import com.grahambartley.heistcraft.camouflage.CamouflageLooks;
import com.grahambartley.heistcraft.sound.ModSounds;
import net.minecraft.block.BlockState;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.BlockSoundGroup;
import net.minecraft.sound.SoundEvent;
import net.minecraft.util.math.BlockPos;

public record KnockVoice(SoundEvent sound, float pitchScale) {

  public static final float HOLLOW_PITCH = 0.8f;

  public static KnockVoice at(final ServerWorld world, final BlockPos pos, final BlockState state) {
    if (state.getBlock() instanceof CamouflageDoorBlock) {
      return hollow(CamouflageLooks.lookAt(world, pos).orElse(state).getSoundGroup());
    }
    return new KnockVoice(ModSounds.knock(KnockMaterial.of(state.getSoundGroup())), 1.0f);
  }

  public static KnockVoice hollow(final BlockSoundGroup copied) {
    return new KnockVoice(copied.getHitSound(), copied.getPitch() * HOLLOW_PITCH);
  }

  public float pitchOf(final float rolled) {
    return rolled * pitchScale;
  }
}
