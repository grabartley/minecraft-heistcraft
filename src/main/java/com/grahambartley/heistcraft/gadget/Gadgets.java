package com.grahambartley.heistcraft.gadget;

import com.grahambartley.heistcraft.HeistCraft;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.SpawnGroup;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.util.Identifier;

public final class Gadgets {

  private static final int TRACKING_RANGE = 8;
  private static final float SMALL = 0.25f;
  private static final float NET_SIZE = 0.6f;

  private static volatile EntityType<JammerDartEntity> jammerDart;
  private static volatile EntityType<FlareEntity> flare;
  private static volatile EntityType<NetEntity> net;
  private static volatile EntityType<HarpoonEntity> harpoon;
  private static volatile EntityType<ZiplineRideEntity> ziplineRide;

  private Gadgets() {}

  public static synchronized void register() {
    if (jammerDart != null) {
      return;
    }
    flare = entity("flare", thrown(FlareEntity::new, SMALL).makeFireImmune());
    net = entity("net", thrown(NetEntity::new, NET_SIZE));
    harpoon = entity("harpoon", thrown(HarpoonEntity::new, SMALL));
    ziplineRide = entity("zipline_ride", thrown(ZiplineRideEntity::new, SMALL).disableSaving());
    jammerDart = entity("jammer_dart", thrown(JammerDartEntity::new, SMALL));
  }

  public static void registerBehaviour() {
    GadgetLaunches.register();
    Snare.register();
    PaintPellets.register();
  }

  public static EntityType<JammerDartEntity> jammerDart() {
    return require(jammerDart);
  }

  public static EntityType<FlareEntity> flare() {
    return require(flare);
  }

  public static EntityType<NetEntity> net() {
    return require(net);
  }

  public static EntityType<HarpoonEntity> harpoon() {
    return require(harpoon);
  }

  public static EntityType<ZiplineRideEntity> ziplineRide() {
    return require(ziplineRide);
  }

  private static <T extends Entity> EntityType.Builder<T> thrown(
      final EntityType.EntityFactory<T> factory, final float size) {
    return EntityType.Builder.create(factory, SpawnGroup.MISC)
        .dimensions(size, size)
        .maxTrackingRange(TRACKING_RANGE)
        .trackingTickInterval(1);
  }

  private static <T extends Entity> EntityType<T> entity(
      final String name, final EntityType.Builder<T> builder) {
    return Registry.register(
        Registries.ENTITY_TYPE, Identifier.of(HeistCraft.MOD_ID, name), builder.build(name));
  }

  private static <T> T require(final T value) {
    if (value == null) {
      throw new IllegalStateException("The gadget guns are not registered yet");
    }
    return value;
  }
}
