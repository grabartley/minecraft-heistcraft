package com.grahambartley.heistcraft.vault.enemy;

import com.grahambartley.heistcraft.HeistCraft;
import net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.SpawnGroup;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.util.Identifier;

public final class VaultEnemies {

  private static final float ILLAGER_WIDTH = 0.6f;
  private static final float ILLAGER_HEIGHT = 1.95f;
  private static final int TRACKING_RANGE = 8;

  public static final EntityType<TurnkeyEntity> TURNKEY =
      EntityType.Builder.create(TurnkeyEntity::new, SpawnGroup.MONSTER)
          .dimensions(ILLAGER_WIDTH, ILLAGER_HEIGHT)
          .makeFireImmune()
          .maxTrackingRange(TRACKING_RANGE)
          .build("turnkey");
  public static final EntityType<BellringerEntity> BELLRINGER =
      EntityType.Builder.create(BellringerEntity::new, SpawnGroup.MONSTER)
          .dimensions(ILLAGER_WIDTH, ILLAGER_HEIGHT)
          .makeFireImmune()
          .maxTrackingRange(TRACKING_RANGE)
          .build("bellringer");
  public static final EntityType<ClerkEntity> CLERK =
      EntityType.Builder.create(ClerkEntity::new, SpawnGroup.MONSTER)
          .dimensions(ILLAGER_WIDTH, 1.7f)
          .makeFireImmune()
          .maxTrackingRange(TRACKING_RANGE)
          .build("clerk");
  public static final EntityType<BailiffEntity> BAILIFF =
      EntityType.Builder.create(BailiffEntity::new, SpawnGroup.MONSTER)
          .dimensions(0.95f, 1.95f)
          .makeFireImmune()
          .maxTrackingRange(TRACKING_RANGE)
          .build("bailiff");
  public static final EntityType<AuditorEntity> AUDITOR =
      EntityType.Builder.create(AuditorEntity::new, SpawnGroup.MONSTER)
          .dimensions(1.1f, 3.0f)
          .makeFireImmune()
          .maxTrackingRange(TRACKING_RANGE * 2)
          .build("auditor");

  private VaultEnemies() {}

  public static void register() {
    registered("turnkey", TURNKEY);
    registered("bellringer", BELLRINGER);
    registered("clerk", CLERK);
    registered("bailiff", BAILIFF);
    registered("auditor", AUDITOR);
    FabricDefaultAttributeRegistry.register(TURNKEY, TurnkeyEntity.attributes());
    FabricDefaultAttributeRegistry.register(BELLRINGER, BellringerEntity.attributes());
    FabricDefaultAttributeRegistry.register(CLERK, ClerkEntity.attributes());
    FabricDefaultAttributeRegistry.register(BAILIFF, BailiffEntity.attributes());
    FabricDefaultAttributeRegistry.register(AUDITOR, AuditorEntity.attributes());
  }

  private static void registered(final String name, final EntityType<?> type) {
    Registry.register(Registries.ENTITY_TYPE, Identifier.of(HeistCraft.MOD_ID, name), type);
  }
}
