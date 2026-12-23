package com.grahambartley.heistcraft.vault.enemy;

import com.grahambartley.heistcraft.HeistCraft;
import com.grahambartley.heistcraft.sound.EnemySoundEvents;
import com.grahambartley.heistcraft.vault.VaultEvents;
import com.grahambartley.heistcraft.vault.alarm.VaultAudience;
import com.grahambartley.heistcraft.vault.failsafe.ChainSchedule;
import com.grahambartley.heistcraft.vault.failsafe.TreasuryChains;
import com.grahambartley.heistcraft.vault.heat.HeatBand;
import com.grahambartley.heistcraft.vault.heat.HeatSource;
import com.grahambartley.heistcraft.vault.heat.VaultHeat;
import com.grahambartley.heistcraft.vault.seal.VaultWards;
import com.grahambartley.heistcraft.vault.site.VaultSite;
import java.util.List;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.ai.goal.ActiveTargetGoal;
import net.minecraft.entity.ai.goal.LookAroundGoal;
import net.minecraft.entity.ai.goal.RevengeGoal;
import net.minecraft.entity.attribute.DefaultAttributeContainer;
import net.minecraft.entity.attribute.EntityAttribute;
import net.minecraft.entity.attribute.EntityAttributeInstance;
import net.minecraft.entity.attribute.EntityAttributeModifier;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.boss.BossBar;
import net.minecraft.entity.boss.ServerBossBar;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.mob.HostileEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundEvent;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

public final class AuditorEntity extends CountingOrderEntity {

  private static final EnemyStride STRIDE = EnemyStride.of(3.5f);
  private static final Identifier HEALTH_MODIFIER =
      Identifier.of(HeistCraft.MOD_ID, "auditor_stolen_health");
  private static final Identifier DAMAGE_MODIFIER =
      Identifier.of(HeistCraft.MOD_ID, "auditor_stolen_damage");
  private static final int READ_EVERY_TICKS = 20;
  private static final int STAND_DOWN_TICKS = 200;
  private static final int FELL_BELOW_POST = 4;
  private static final double CHASE_SPEED = 1.0;
  private static final int WIND_UP_TICKS = 16;
  private static final int REACT_TICKS = 24;
  private static final byte PHASE_CHANGED = 66;

  private final ServerBossBar bar =
      new ServerBossBar(getDisplayName(), BossBar.Color.YELLOW, BossBar.Style.NOTCHED_10);
  private AuditorPhase phase = AuditorPhase.READING;
  private int unwatched;
  private int reactingUntil;

  public AuditorEntity(final EntityType<? extends AuditorEntity> type, final World world) {
    super(type, world);
    experiencePoints = 60;
  }

  public static DefaultAttributeContainer.Builder attributes() {
    return HostileEntity.createHostileAttributes()
        .add(EntityAttributes.GENERIC_MAX_HEALTH, AuditorScaling.BASE_HEALTH)
        .add(EntityAttributes.GENERIC_MOVEMENT_SPEED, 0.3)
        .add(EntityAttributes.GENERIC_ATTACK_DAMAGE, AuditorScaling.BASE_DAMAGE)
        .add(EntityAttributes.GENERIC_ARMOR, 10.0)
        .add(EntityAttributes.GENERIC_KNOCKBACK_RESISTANCE, 1.0)
        .add(EntityAttributes.GENERIC_FOLLOW_RANGE, 48.0);
  }

  @Override
  protected void initGoals() {
    super.initGoals();
    goalSelector.add(3, new AuditorLevyGoal(this));
    goalSelector.add(4, new WindUpMeleeGoal(this, CHASE_SPEED, WIND_UP_TICKS));
    goalSelector.add(5, searchGoal());
    goalSelector.add(9, new LookAroundGoal(this));
    targetSelector.add(1, new RevengeGoal(this));
    targetSelector.add(
        2, new ActiveTargetGoal<>(this, PlayerEntity.class, 10, false, false, this::huntsOnSight));
  }

  @Override
  public void handleStatus(final byte status) {
    if (status == PHASE_CHANGED) {
      reactingUntil = age + REACT_TICKS;
    } else {
      super.handleStatus(status);
    }
  }

  @Override
  protected boolean cuesReact() {
    return age < reactingUntil;
  }

  public AuditorPhase phase() {
    return phase;
  }

  @Override
  protected void mobTick() {
    super.mobTick();
    bar.setPercent(getHealth() / getMaxHealth());
    if (age % READ_EVERY_TICKS == 0) {
      site().ifPresent(this::readTheRoom);
    }
    final BlockPos post = post();
    if (isStationed() && getBlockY() < post.getY() - FELL_BELOW_POST) {
      refreshPositionAndAngles(post, getYaw(), getPitch());
      getNavigation().stop();
    }
  }

  private void readTheRoom(final VaultSite site) {
    final ServerWorld world = (ServerWorld) getWorld();
    final List<ServerPlayerEntity> players =
        VaultAudience.of(world, site).stream().filter(p -> !VaultWards.isExempt(p)).toList();
    showBarTo(players);
    if (players.isEmpty()) {
      standDownAfterWaiting();
      return;
    }
    unwatched = 0;
    final int stolen = players.stream().mapToInt(StolenGoods.installed()::carriedBy).sum();
    rescale(stolen, players.size());
    enter(AuditorPhase.of(getHealth() / getMaxHealth()), world, site);
    TreasuryChains.cutNextIfDue(
        world,
        site,
        ChainSchedule.cutsDue(getHealth() / getMaxHealth(), TreasuryChains.count(site)));
  }

  private void standDownAfterWaiting() {
    unwatched += READ_EVERY_TICKS;
    if (unwatched >= STAND_DOWN_TICKS) {
      setHealth(getMaxHealth());
      phase = AuditorPhase.READING;
      setTarget(null);
    }
  }

  private void rescale(final int stolen, final int players) {
    final double fraction = getHealth() / getMaxHealth();
    apply(
        EntityAttributes.GENERIC_MAX_HEALTH,
        HEALTH_MODIFIER,
        AuditorScaling.bonusHealth(stolen, players));
    apply(
        EntityAttributes.GENERIC_ATTACK_DAMAGE,
        DAMAGE_MODIFIER,
        AuditorScaling.bonusDamage(stolen));
    setHealth((float) (fraction * getMaxHealth()));
  }

  private void apply(
      final RegistryEntry<EntityAttribute> attribute, final Identifier id, final double bonus) {
    final EntityAttributeInstance instance = getAttributeInstance(attribute);
    if (instance != null) {
      instance.overwritePersistentModifier(
          new EntityAttributeModifier(id, bonus, EntityAttributeModifier.Operation.ADD_VALUE));
    }
  }

  private void enter(final AuditorPhase next, final ServerWorld world, final VaultSite site) {
    if (next.ordinal() <= phase.ordinal()) {
      return;
    }
    phase = next;
    playSound(EnemySoundEvents.AUDITOR_PHASE, 3.0f, 1.0f);
    world.sendEntityStatus(this, PHASE_CHANGED);
    VaultHeat.raiseToBand(
        world,
        site,
        next == AuditorPhase.FORECLOSURE ? HeatBand.FAILSAFE : HeatBand.ALARM,
        HeatSource.AUDITOR);
  }

  @Override
  public void onDeath(final DamageSource source) {
    super.onDeath(source);
    bar.clearPlayers();
    if (getWorld() instanceof ServerWorld world) {
      site().ifPresent(site -> settle(world, site));
    }
  }

  private void settle(final ServerWorld world, final VaultSite site) {
    TreasuryChains.cutAll(world, site);
    VaultAudience.of(world, site).stream()
        .filter(player -> !VaultWards.isExempt(player))
        .forEach(
            player -> VaultEvents.AUDITOR_DEFEATED.invoker().onPlayerAtSite(world, site, player));
  }

  @Override
  public void setCustomName(final Text name) {
    super.setCustomName(name);
    bar.setName(getDisplayName());
  }

  private void showBarTo(final List<ServerPlayerEntity> players) {
    List.copyOf(bar.getPlayers()).stream()
        .filter(watching -> !players.contains(watching))
        .forEach(bar::removePlayer);
    players.forEach(bar::addPlayer);
  }

  @Override
  public void remove(final RemovalReason reason) {
    super.remove(reason);
    bar.clearPlayers();
  }

  public boolean isShownTo(final ServerPlayerEntity player) {
    return bar.getPlayers().contains(player);
  }

  @Override
  protected SoundEvent getAmbientSound() {
    return EnemySoundEvents.AUDITOR_AMBIENT;
  }

  @Override
  protected SoundEvent getHurtSound(final DamageSource source) {
    return EnemySoundEvents.AUDITOR_HURT;
  }

  @Override
  protected SoundEvent getDeathSound() {
    return EnemySoundEvents.AUDITOR_DEATH;
  }

  @Override
  protected String enemyName() {
    return "auditor";
  }

  @Override
  public EnemyStride stride() {
    return STRIDE;
  }
}
