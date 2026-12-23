package com.grahambartley.heistcraft.gadget;

import com.grahambartley.heistcraft.awareness.GuardSight;
import com.grahambartley.heistcraft.awareness.HeistWatchers;
import com.grahambartley.heistcraft.explosive.GrenadeTargets;
import com.grahambartley.heistcraft.gunsmith.Gunsmithing;
import com.grahambartley.heistcraft.gunsmith.Round;
import com.grahambartley.heistcraft.sound.GadgetSoundEvents;
import com.grahambartley.heistcraft.sound.SoundCue;
import com.grahambartley.heistcraft.sound.SoundPlayer;
import com.grahambartley.heistcraft.stealth.StealthTargets;
import com.grahambartley.heistcraft.stun.Stuns;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.LightBlock;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.fluid.Fluids;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtHelper;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

public class FlareEntity extends LandingPropEntity {

  public static final double GLOW_WITHIN = 6.0;
  public static final double DAZZLES_WITHIN = 8.0;
  public static final int DAZZLED_TICKS = 40;
  private static final int LIGHT_LEVEL = 15;
  private static final int REFRESH_TICKS = 10;
  private static final int GLOW_TICKS = 20;
  private static final double SMOKE_SPREAD = 0.04;
  private static final double SMOKE_SPEED = 0.02;
  private static final int HEARD_WITHIN = 24;
  private static final String KEY_LIT = "lit";

  private final Set<UUID> dazzled = new HashSet<>();
  private Optional<BlockPos> lit = Optional.empty();

  public FlareEntity(final EntityType<? extends FlareEntity> type, final World world) {
    super(type, world);
  }

  static FlareEntity fired(
      final ServerWorld world, final LivingEntity shooter, final ItemStack one) {
    final FlareEntity flare = new FlareEntity(Gadgets.flare(), world);
    flare.leave(shooter, one);
    return flare;
  }

  @Override
  protected Item getDefaultItem() {
    return Gunsmithing.round(Round.FLARE);
  }

  @Override
  protected void landed(final ServerWorld world) {
    SoundPlayer.shared()
        .at(
            world,
            getPos(),
            SoundCue.block(GadgetSoundEvents.FLARE_BURN, 1.0f, 1.0f).reaching(HEARD_WITHIN));
    shine(world);
  }

  @Override
  public void tick() {
    super.tick();
    if (getWorld().isClient) {
      getWorld()
          .addParticle(
              ParticleTypes.SMALL_FLAME,
              getX(),
              getY() + SMOKE_SPREAD,
              getZ(),
              random.nextGaussian() * SMOKE_SPEED,
              SMOKE_SPEED,
              random.nextGaussian() * SMOKE_SPEED);
    }
  }

  @Override
  protected void work(final ServerWorld world) {
    if (age % REFRESH_TICKS == 0) {
      shine(world);
      glow(world);
      final Vec3d at = spot();
      world.spawnParticles(
          ParticleTypes.CAMPFIRE_COSY_SMOKE,
          at.x,
          at.y,
          at.z,
          1,
          SMOKE_SPREAD,
          SMOKE_SPREAD,
          SMOKE_SPREAD,
          SMOKE_SPEED);
    }
    dazzle(world);
  }

  private void shine(final ServerWorld world) {
    final Direction outward = Direction.getFacing(facing().x, facing().y, facing().z);
    final Optional<BlockPos> spot =
        FlareSpot.of(spotBlock(), outward, pos -> isMine(world, pos) || holdsLight(world, pos));
    if (!spot.equals(lit)) {
      putOut(world);
    }
    spot.filter(pos -> !isMine(world, pos))
        .ifPresent(
            pos ->
                world.setBlockState(
                    pos,
                    Blocks.LIGHT
                        .getDefaultState()
                        .with(LightBlock.LEVEL_15, LIGHT_LEVEL)
                        .with(LightBlock.WATERLOGGED, !world.getBlockState(pos).isAir())));
    lit = spot;
  }

  private boolean isMine(final ServerWorld world, final BlockPos pos) {
    return lit.filter(pos::equals).isPresent() && world.getBlockState(pos).isOf(Blocks.LIGHT);
  }

  private static boolean holdsLight(final ServerWorld world, final BlockPos pos) {
    final BlockState there = world.getBlockState(pos);
    return there.isAir() || there.isOf(Blocks.WATER) && there.getFluidState().isOf(Fluids.WATER);
  }

  private void putOut(final ServerWorld world) {
    lit.ifPresent(
        spot -> {
          final BlockState there = world.getBlockState(spot);
          if (there.isOf(Blocks.LIGHT)) {
            world.setBlockState(spot, there.getFluidState().getBlockState());
          }
        });
    lit = Optional.empty();
  }

  private void glow(final ServerWorld world) {
    for (final LivingEntity creature : near(world, GLOW_WITHIN)) {
      if (!(creature instanceof PlayerEntity player)
          || GrenadeTargets.affects(world, ownerUuid(), player)) {
        creature.addStatusEffect(
            new StatusEffectInstance(StatusEffects.GLOWING, GLOW_TICKS, 0, true, false));
      }
    }
  }

  private void dazzle(final ServerWorld world) {
    for (final LivingEntity creature : near(world, DAZZLES_WITHIN)) {
      if (creature instanceof MobEntity mob
          && !dazzled.contains(mob.getUuid())
          && HeistWatchers.isWatcher(mob)
          && GuardSight.sees(mob, spot(), DAZZLES_WITHIN)) {
        dazzled.add(mob.getUuid());
        Stuns.blind(mob, DAZZLED_TICKS);
      }
    }
  }

  private List<LivingEntity> near(final ServerWorld world, final double within) {
    return world.getEntitiesByClass(
        LivingEntity.class,
        Box.of(getPos(), 2 * within, 2 * within, 2 * within),
        creature ->
            creature.isAlive()
                && StealthTargets.creature(creature)
                && creature.getBoundingBox().squaredMagnitude(getPos()) <= within * within);
  }

  private UUID ownerUuid() {
    final Entity owner = getOwner();
    return owner == null ? null : owner.getUuid();
  }

  @Override
  public void remove(final RemovalReason reason) {
    if (reason.shouldDestroy() && getWorld() instanceof ServerWorld world) {
      putOut(world);
    }
    super.remove(reason);
  }

  @Override
  public void writeCustomDataToNbt(final NbtCompound nbt) {
    super.writeCustomDataToNbt(nbt);
    lit.ifPresent(spot -> nbt.put(KEY_LIT, NbtHelper.fromBlockPos(spot)));
  }

  @Override
  public void readCustomDataFromNbt(final NbtCompound nbt) {
    super.readCustomDataFromNbt(nbt);
    lit = NbtHelper.toBlockPos(nbt, KEY_LIT);
  }
}
