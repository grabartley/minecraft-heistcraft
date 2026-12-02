package com.grahambartley.heistcraft.client.render.enemy;

import com.grahambartley.heistcraft.vault.enemy.CountingOrderEntity;
import com.grahambartley.heistcraft.vault.enemy.EnemyAnimations;
import com.grahambartley.heistcraft.vault.enemy.EnemyClip;
import com.grahambartley.heistcraft.vault.enemy.StrideClock;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import net.minecraft.client.model.ModelData;
import net.minecraft.client.model.ModelPart;
import net.minecraft.client.model.ModelPartBuilder;
import net.minecraft.client.model.ModelPartData;
import net.minecraft.client.model.ModelTransform;
import net.minecraft.client.render.entity.animation.Animation;
import net.minecraft.client.render.entity.animation.AnimationHelper;
import net.minecraft.util.math.MathHelper;
import org.joml.Vector3f;

public abstract class ClipEnemyModel<T extends CountingOrderEntity> extends CountingOrderModel<T> {

  private static final String WHOLE = "whole";
  private static final float FEET_HEIGHT = 24.0f;

  private final Vector3f scratch = new Vector3f();
  private final Map<String, Optional<ModelPart>> bones = new HashMap<>();
  private final Map<EnemyClip, Animation> clips;

  protected ClipEnemyModel(final ModelPart root, final String enemy) {
    super(root, root.getChild(WHOLE));
    clips = EnemyClipFile.read(enemy);
  }

  public static ModelPartData wholeBody(final ModelData data) {
    return data.getRoot()
        .addChild(WHOLE, ModelPartBuilder.create(), ModelTransform.pivot(0.0f, FEET_HEIGHT, 0.0f));
  }

  @Override
  public final boolean authorsItsDeath() {
    return true;
  }

  @Override
  public final Optional<ModelPart> getChild(final String name) {
    return bones.computeIfAbsent(name, super::getChild);
  }

  @Override
  protected final void pose(
      final T entity, final float limbAngle, final float limbDistance, final float age) {
    ambient(age);
    final EnemyAnimations animations = entity.animations();
    final float partialTick = MathHelper.fractionalPart(age);
    for (final Map.Entry<EnemyClip, Animation> entry : clips.entrySet()) {
      final EnemyClip clip = entry.getKey();
      final float weight = animations.weight(clip, partialTick);
      if (weight > 0.0f) {
        final Animation animation = entry.getValue();
        animations.state(clip).update(age, 1.0f);
        final long time =
            clip.followsFeet()
                ? StrideClock.millis(
                    limbAngle, entity.stride().limbs(clip), animation.lengthInSeconds())
                : animations.state(clip).getTimeRunning();
        AnimationHelper.animate(this, animation, time, weight, scratch);
      }
    }
  }

  protected void ambient(final float age) {}
}
