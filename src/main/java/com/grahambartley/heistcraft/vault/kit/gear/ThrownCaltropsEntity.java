package com.grahambartley.heistcraft.vault.kit.gear;

import com.grahambartley.heistcraft.thrown.ThrownPropEntity;
import java.util.Optional;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.item.Item;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

public class ThrownCaltropsEntity extends ThrownPropEntity {

  public ThrownCaltropsEntity(
      final EntityType<? extends ThrownCaltropsEntity> type, final World world) {
    super(type, world);
  }

  public ThrownCaltropsEntity(final World world, final LivingEntity thrower) {
    super(HeistGear.thrownCaltropsEntity(), thrower, world);
  }

  @Override
  protected Item getDefaultItem() {
    return HeistGear.caltrops();
  }

  @Override
  public void tick() {
    super.tick();
    spinSinceLastTick(false);
  }

  @Override
  public boolean liesOnItsSide() {
    return false;
  }

  @Override
  public Optional<Vec3d> stuckFacing() {
    return Optional.empty();
  }

  @Override
  protected void onCollision(final HitResult hit) {
    super.onCollision(hit);
    if (!getWorld().isClient) {
      final Vec3d at = hit.getPos();
      final CaltropsEntity field = new CaltropsEntity(HeistGear.caltropsEntity(), getWorld());
      field.setPosition(at.x, at.y, at.z);
      getWorld().spawnEntity(field);
      discard();
    }
  }
}
