package com.grahambartley.moredoors.client.render.enemy;

import com.grahambartley.moredoors.vault.enemy.CountingOrderEntity;
import com.grahambartley.moredoors.vault.enemy.EnemyAnimations;
import com.grahambartley.moredoors.vault.enemy.EnemyClip;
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
  private final float walkLimbs;
  private final float runLimbs;

  protected ClipEnemyModel(
      final ModelPart root, final String enemy, final float walkLimbs, final float runLimbs) {
    super(root, root.getChild(WHOLE));
    clips = EnemyClipFile.read(enemy);
    this.walkLimbs = walkLimbs;
    this.runLimbs = runLimbs;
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
  protected final void gait(final float limbAngle, final float limbDistance) {}

  @Override
  protected final void pose(
      final T entity, final float limbAngle, final float limbDistance, final float age) {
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
                    limbAngle,
                    clip == EnemyClip.RUN ? runLimbs : walkLimbs,
                    animation.lengthInSeconds())
                : animations.state(clip).getTimeRunning();
        AnimationHelper.animate(this, animation, time, weight, scratch);
      }
    }
  }
}
