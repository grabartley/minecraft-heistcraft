package com.grahambartley.heistcraft.vault.kit.gear;

import java.util.Optional;
import net.minecraft.entity.EntityPose;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.Hand;
import net.minecraft.util.TypedActionResult;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.shape.VoxelShape;
import net.minecraft.world.RaycastContext;
import net.minecraft.world.World;

public class GrapplingHookItem extends Item {

  public GrapplingHookItem(final Settings settings) {
    super(settings);
  }

  @Override
  public TypedActionResult<ItemStack> use(
      final World world, final PlayerEntity user, final Hand hand) {
    final ItemStack stack = user.getStackInHand(hand);
    if (!(world instanceof ServerWorld server) || !(user instanceof ServerPlayerEntity player)) {
      return TypedActionResult.consume(stack);
    }
    final Optional<BlockHitResult> edge = aim(server, player);
    final Optional<Vec3d> ledge = edge.flatMap(hit -> ledgeAbove(player, hit.getBlockPos()));
    if (ledge.isEmpty()) {
      player.sendMessage(Text.translatable("heistcraft.grappling_hook.no_edge"), true);
      return TypedActionResult.fail(stack);
    }
    server.spawnEntity(GrappleHookEntity.hook(player, edge.get().getPos(), ledge.get()));
    server.playSound(
        null, player.getBlockPos(), SoundEvents.ITEM_CROSSBOW_SHOOT, SoundCategory.PLAYERS);
    server.playSound(
        null, edge.get().getBlockPos(), SoundEvents.BLOCK_CHAIN_PLACE, SoundCategory.PLAYERS);
    player.getItemCooldownManager().set(this, GrapplePath.COOLDOWN_TICKS);
    stack.damage(1, player, LivingEntity.getSlotForHand(hand));
    return TypedActionResult.success(stack);
  }

  private static Optional<BlockHitResult> aim(
      final ServerWorld world, final ServerPlayerEntity player) {
    final Vec3d eyes = player.getEyePos();
    final Vec3d reach = eyes.add(player.getRotationVec(1.0f).multiply(GrapplePath.RANGE));
    final BlockHitResult hit =
        world.raycast(
            new RaycastContext(
                eyes,
                reach,
                RaycastContext.ShapeType.COLLIDER,
                RaycastContext.FluidHandling.ANY,
                player));
    return hit.getType() == HitResult.Type.BLOCK ? Optional.of(hit) : Optional.empty();
  }

  static Optional<Vec3d> ledgeAbove(final ServerPlayerEntity player, final BlockPos edge) {
    final VoxelShape shape =
        player.getWorld().getBlockState(edge).getCollisionShape(player.getWorld(), edge);
    if (shape.isEmpty()) {
      return Optional.empty();
    }
    final Vec3d top =
        new Vec3d(
            edge.getX() + 0.5, edge.getY() + shape.getMax(Direction.Axis.Y), edge.getZ() + 0.5);
    return roomToStand(player, top) ? Optional.of(top) : Optional.empty();
  }

  static boolean roomToStand(final PlayerEntity player, final Vec3d feet) {
    return player
        .getWorld()
        .isSpaceEmpty(player, player.getDimensions(EntityPose.STANDING).getBoxAt(feet));
  }
}
