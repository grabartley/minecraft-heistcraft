package com.grahambartley.heistcraft.gadget;

import com.grahambartley.heistcraft.gunsmith.Gunsmithing;
import com.grahambartley.heistcraft.gunsmith.Round;
import com.grahambartley.heistcraft.jam.RedstoneJams;
import com.grahambartley.heistcraft.sound.GadgetSoundEvents;
import com.grahambartley.heistcraft.sound.SoundCue;
import com.grahambartley.heistcraft.sound.SoundPlayer;
import java.util.Optional;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

public class JammerDartEntity extends LandingPropEntity {

  private static final double POINT_IN_BLOCK = 0.06;
  private static final int CRACKLES_EVERY_TICKS = 8;
  private static final int SPARKS = 3;
  private static final double SPARK_SPREAD = 0.12;
  private static final double SPARK_SPEED = 0.05;
  private static final int HEARD_WITHIN = 8;

  public JammerDartEntity(final EntityType<? extends JammerDartEntity> type, final World world) {
    super(type, world);
  }

  static JammerDartEntity fired(
      final ServerWorld world, final LivingEntity shooter, final ItemStack one) {
    final JammerDartEntity dart = new JammerDartEntity(Gadgets.jammerDart(), world);
    dart.leave(shooter, one);
    return dart;
  }

  @Override
  protected Item getDefaultItem() {
    return Gunsmithing.round(Round.JAMMER_DART);
  }

  @Override
  public double sunkIn() {
    return POINT_IN_BLOCK;
  }

  @Override
  protected void landed(final ServerWorld world) {
    RedstoneJams.start(
        world, spotBlock(), WORKS_FOR_TICKS, Optional.ofNullable(getOwner()).map(Entity::getUuid));
    SoundPlayer.shared()
        .at(
            world,
            getPos(),
            SoundCue.block(GadgetSoundEvents.JAMMER_ACTIVATE, 0.7f, 1.0f).reaching(HEARD_WITHIN));
  }

  @Override
  protected void work(final ServerWorld world) {
    if (age % CRACKLES_EVERY_TICKS == 0) {
      final Vec3d at = spot();
      world.spawnParticles(
          ParticleTypes.ELECTRIC_SPARK,
          at.x,
          at.y,
          at.z,
          SPARKS,
          SPARK_SPREAD,
          SPARK_SPREAD,
          SPARK_SPREAD,
          SPARK_SPEED);
    }
  }
}
