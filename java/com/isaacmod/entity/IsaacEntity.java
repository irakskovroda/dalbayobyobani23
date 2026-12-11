package com.isaacmod.entity;

import com.isaacmod.IsaacMod;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.ai.RangedAttackMob;
import net.minecraft.entity.ai.goal.ActiveTargetGoal;
import net.minecraft.entity.ai.goal.AttackWithOwnerGoal;
import net.minecraft.entity.ai.goal.FollowOwnerGoal;
import net.minecraft.entity.ai.goal.LookAroundGoal;
import net.minecraft.entity.ai.goal.LookAtEntityGoal;
import net.minecraft.entity.ai.goal.ProjectileAttackGoal;
import net.minecraft.entity.ai.goal.RevengeGoal;
import net.minecraft.entity.ai.goal.SitGoal;
import net.minecraft.entity.ai.goal.SwimGoal;
import net.minecraft.entity.ai.goal.TrackOwnerAttackerGoal;
import net.minecraft.entity.ai.goal.WanderAroundFarGoal;
import net.minecraft.entity.attribute.DefaultAttributeContainer;
import net.minecraft.entity.attribute.EntityAttributeInstance;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.data.DataTracker;
import net.minecraft.entity.data.TrackedData;
import net.minecraft.entity.data.TrackedDataHandlerRegistry;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.mob.EndermanEntity;
import net.minecraft.entity.mob.HostileEntity;
import net.minecraft.entity.passive.IronGolemEntity;
import net.minecraft.entity.passive.PassiveEntity;
import net.minecraft.entity.passive.TameableEntity;
import net.minecraft.entity.passive.VillagerEntity;
import net.minecraft.entity.passive.WanderingTraderEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.particle.ParticleEffect;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundEvent;
import net.minecraft.sound.SoundEvents;
import net.minecraft.storage.ReadView;
import net.minecraft.storage.WriteView;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;
import org.jetbrains.annotations.Nullable;

import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class IsaacEntity extends TameableEntity implements RangedAttackMob {
    public static final int FLAG_BRIMSTONE = 1 << 0;
    public static final int FLAG_SACRED_HEART = 1 << 1;
    public static final int FLAG_SPOON_BENDER = 1 << 2;
    public static final int FLAG_POLYPHEMUS = 1 << 3;
    public static final int FLAG_SAD_ONION = 1 << 4;
    public static final int FLAG_CRICKETS_HEAD = 1 << 5;
    public static final int FLAG_SCORPIO = 1 << 6;
    public static final int FLAG_HOLY_MANTLE = 1 << 7;
    public static final int FLAG_GROWTH_HORMONES = 1 << 8;
    public static final int FLAG_TECHNOLOGY = 1 << 9;
    public static final int FLAG_TWENTY_TWENTY = 1 << 10;
    public static final int FLAG_CROWN_OF_LIGHT = 1 << 11;
    public static final int FLAG_PENTAGRAM = 1 << 12;
    public static final int FLAG_MUTANT_SPIDER = 1 << 13;
    public static final int FLAG_PYROMANIAC = 1 << 14;
    public static final int FLAG_WAFER = 1 << 15;

    private static final TrackedData<Integer> COSTUMES =
            DataTracker.registerData(IsaacEntity.class, TrackedDataHandlerRegistry.INTEGER);
    private static final TrackedData<Integer> ATTACK_TICKS =
            DataTracker.registerData(IsaacEntity.class, TrackedDataHandlerRegistry.INTEGER);

    private int cryParticleTick = 0;
    private int attackCooldown = 0;

    public IsaacEntity(EntityType<? extends TameableEntity> entityType, World world) {
        super(entityType, world);
    }

    public static DefaultAttributeContainer.Builder createIsaacAttributes() {
        return TameableEntity.createMobAttributes()
                .add(EntityAttributes.MAX_HEALTH, 24.0)
                .add(EntityAttributes.MOVEMENT_SPEED, 0.28)
                .add(EntityAttributes.FOLLOW_RANGE, 24.0)
                .add(EntityAttributes.ATTACK_DAMAGE, 4.0);
    }

    @Override
    protected void initDataTracker(DataTracker.Builder builder) {
        super.initDataTracker(builder);
        builder.add(COSTUMES, 0);
        builder.add(ATTACK_TICKS, 0);
    }

    public int getCostumeFlags() {
        return this.dataTracker.get(COSTUMES);
    }

    public boolean hasFlag(int flag) {
        return (this.dataTracker.get(COSTUMES) & flag) != 0;
    }

    private void setFlag(int flag) {
        this.dataTracker.set(COSTUMES, this.dataTracker.get(COSTUMES) | flag);
    }

    public int getAttackTicks() {
        return this.dataTracker.get(ATTACK_TICKS);
    }

    @Override
    protected void initGoals() {
        this.goalSelector.add(0, new SwimGoal(this));
        this.goalSelector.add(1, new SitGoal(this));
        this.goalSelector.add(2, new ProjectileAttackGoal(this, 1.05, 16, 16.0f));
        this.goalSelector.add(3, new FollowOwnerGoal(this, 1.15, 6.0f, 2.5f));
        this.goalSelector.add(4, new WanderAroundFarGoal(this, 0.85));
        this.goalSelector.add(5, new LookAtEntityGoal(this, PlayerEntity.class, 8.0f));
        this.goalSelector.add(6, new LookAroundGoal(this));

        this.targetSelector.add(1, new TrackOwnerAttackerGoal(this));
        this.targetSelector.add(2, new AttackWithOwnerGoal(this));
        this.targetSelector.add(3, new RevengeGoal(this));
        // Never aggro unprovoked on Endermen!
        this.targetSelector.add(4, new ActiveTargetGoal<>(
                this, HostileEntity.class, 10, true, false,
                (target, world) -> !(target instanceof EndermanEntity)
        ));
    }

    @Override
    public boolean canTarget(LivingEntity target) {
        if (target instanceof VillagerEntity || target instanceof WanderingTraderEntity || target instanceof IronGolemEntity) {
            return false;
        }
        if (this.isTamed() && this.getOwner() == target) {
            return false;
        }
        if (this.isTamed() && target instanceof TameableEntity other && other.isTamed() && other.getOwner() == this.getOwner()) {
            return false;
        }
        if (target instanceof EndermanEntity) {
            boolean provoked = this.getAttacker() == target
                    || (this.getOwner() != null && (this.getOwner().getAttacker() == target || this.getOwner().getAttacking() == target));
            if (!provoked) return false;
        }
        return super.canTarget(target);
    }

    @Override
    public boolean isBreedingItem(ItemStack stack) {
        return false;
    }

    @Override
    @Nullable
    public PassiveEntity createChild(ServerWorld world, PassiveEntity entity) {
        return null;
    }

    @Override
    public void tick() {
        super.tick();
        if (this.attackCooldown > 0) this.attackCooldown--;
        if (!this.getEntityWorld().isClient() && getAttackTicks() > 0) {
            this.dataTracker.set(ATTACK_TICKS, getAttackTicks() - 1);
        }

        if (this.getEntityWorld().isClient()) {
            cryParticleTick++;
            if (cryParticleTick >= 8) {
                cryParticleTick = 0;
                this.getEntityWorld().addParticleClient(
                        hasFlag(FLAG_BRIMSTONE) ? ParticleTypes.CRIMSON_SPORE : ParticleTypes.FALLING_WATER,
                        this.getX() + (this.random.nextDouble() - 0.5) * 0.4,
                        this.getEyeY() - 0.08,
                        this.getZ() + (this.random.nextDouble() - 0.5) * 0.4,
                        0.0, -0.05, 0.0
                );
            }
        } else {
            if (hasFlag(FLAG_HOLY_MANTLE) && this.age % 120 == 0) {
                this.addStatusEffect(new StatusEffectInstance(StatusEffects.RESISTANCE, 140, 0, true, false));
            }
            if (hasFlag(FLAG_WAFER) && this.age % 120 == 0) {
                this.addStatusEffect(new StatusEffectInstance(StatusEffects.RESISTANCE, 140, 0, true, false));
            }
            if (hasFlag(FLAG_PYROMANIAC) && this.isOnFire()) {
                this.extinguish();
            }
        }
    }

    @Override
    public boolean isFireImmune() {
        return hasFlag(FLAG_PYROMANIAC) || super.isFireImmune();
    }

    @Override
    public void shootAt(LivingEntity target, float pullProgress) {
        if (this.attackCooldown > 0 || !canTarget(target)) {
            return;
        }
        int delay = hasFlag(FLAG_SAD_ONION) ? 8 : (hasFlag(FLAG_POLYPHEMUS) ? 20 : 13);
        if (hasFlag(FLAG_MUTANT_SPIDER)) delay += 4;
        this.attackCooldown = delay;
        this.dataTracker.set(ATTACK_TICKS, 10);

        World world = this.getEntityWorld();
        if ((hasFlag(FLAG_BRIMSTONE) || hasFlag(FLAG_TECHNOLOGY)) && world instanceof ServerWorld serverWorld) {
            fireLaserAttack(serverWorld, target);
            return;
        }

        float damage = computeDamage(4.5f);
        boolean homing = hasFlag(FLAG_SACRED_HEART) || hasFlag(FLAG_SPOON_BENDER);
        int shots = hasFlag(FLAG_MUTANT_SPIDER) ? 4 : (hasFlag(FLAG_TWENTY_TWENTY) ? 2 : 1);

        double dx = target.getX() - this.getX();
        double dy = target.getBodyY(0.5) - (this.getEyeY() - 0.1);
        double dz = target.getZ() - this.getZ();
        double distance = Math.sqrt(dx * dx + dz * dz);

        for (int i = 0; i < shots; i++) {
            TearEntity tear = new TearEntity(world, this);
            tear.setTearDamage(damage);
            tear.setHoming(homing);
            tear.setPoisonous(hasFlag(FLAG_SCORPIO));
            tear.setBig(hasFlag(FLAG_POLYPHEMUS));

            float spread = (shots == 1) ? 1.5f : (i - (shots - 1) / 2.0f) * 6.0f;
            Vec3d baseVel = new Vec3d(dx, dy + distance * 0.1, dz).normalize();
            Vec3d rotated = baseVel.rotateY((float) Math.toRadians(spread));
            tear.setVelocity(rotated.x, rotated.y, rotated.z, homing ? 1.5f : 1.4f, homing ? 1.0f : 2.0f);
            world.spawnEntity(tear);
        }

        this.playSound(SoundEvents.ENTITY_SNOWBALL_THROW, 0.9f, hasFlag(FLAG_POLYPHEMUS) ? 0.7f : 1.2f);
    }

    private float computeDamage(float base) {
        float damage = base;
        if (hasFlag(FLAG_SACRED_HEART)) damage += 5.5f;
        if (hasFlag(FLAG_POLYPHEMUS)) damage += 7.0f;
        if (hasFlag(FLAG_PENTAGRAM)) damage += 3.0f;
        if (hasFlag(FLAG_GROWTH_HORMONES)) damage += 2.0f;
        if (hasFlag(FLAG_CROWN_OF_LIGHT) && this.getHealth() >= this.getMaxHealth() * 0.9f) damage *= 1.6f;
        if (hasFlag(FLAG_CRICKETS_HEAD)) damage *= 1.5f;
        return damage;
    }

    private void fireLaserAttack(ServerWorld world, LivingEntity primaryTarget) {
        boolean brim = hasFlag(FLAG_BRIMSTONE);
        boolean synergy = brim && (hasFlag(FLAG_SACRED_HEART) || hasFlag(FLAG_SPOON_BENDER));
        int mode = synergy ? BrimstoneLaserEntity.MODE_SYNERGY : (brim ? BrimstoneLaserEntity.MODE_BRIMSTONE : BrimstoneLaserEntity.MODE_TECH);
        float damage = computeDamage(brim ? (synergy ? 16.0f : 9.0f) : 6.5f);
        float thickness = synergy ? 0.38f : (brim ? 0.28f : 0.14f);

        Vec3d start = new Vec3d(this.getX(), this.getEyeY() - 0.1, this.getZ());
        Vec3d targetPos = new Vec3d(primaryTarget.getX(), primaryTarget.getBodyY(0.5), primaryTarget.getZ());
        Vec3d dir = targetPos.subtract(start).normalize();
        Vec3d end = start.add(dir.multiply(18.0));

        // Spawn real 3D laser entity!
        BrimstoneLaserEntity laser = new BrimstoneLaserEntity(world, start, end, mode, thickness, brim ? 12 : 6);
        world.spawnEntity(laser);

        Set<LivingEntity> hitEntities = new HashSet<>();
        for (double d = 0.5; d <= 18.0; d += 0.5) {
            Vec3d p = start.add(dir.multiply(d));
            Box hitBox = new Box(p.x - 0.7, p.y - 0.7, p.z - 0.7, p.x + 0.7, p.y + 0.7, p.z + 0.7);
            for (LivingEntity e : world.getEntitiesByClass(LivingEntity.class, hitBox, ent -> ent != this && canTarget(ent))) {
                if (hitEntities.add(e)) {
                    applyLaserDamage(world, e, damage, brim);
                }
            }
        }

        if (synergy) {
            Box chainBox = primaryTarget.getBoundingBox().expand(8.0);
            List<LivingEntity> nearby = world.getEntitiesByClass(LivingEntity.class, chainBox,
                    e -> e != this && !hitEntities.contains(e) && canTarget(e)
                            && (e instanceof HostileEntity || e == this.getTarget()));
            nearby.sort(Comparator.comparingDouble(e -> e.squaredDistanceTo(primaryTarget)));

            int chains = 0;
            for (LivingEntity chained : nearby) {
                if (chains >= 3) break;
                chains++;
                Vec3d chainedPos = new Vec3d(chained.getX(), chained.getBodyY(0.5), chained.getZ());
                BrimstoneLaserEntity chainBeam = new BrimstoneLaserEntity(world, targetPos, chainedPos,
                        BrimstoneLaserEntity.MODE_SYNERGY, 0.22f, 10);
                world.spawnEntity(chainBeam);
                applyLaserDamage(world, chained, damage * 0.75f, true);
            }
        }

        this.playSound(brim ? SoundEvents.ENTITY_BLAZE_SHOOT : SoundEvents.ENTITY_GUARDIAN_ATTACK,
                1.0f, synergy ? 0.65f : (brim ? 0.85f : 1.4f));
    }

    private void applyLaserDamage(ServerWorld world, LivingEntity target, float damage, boolean ignite) {
        target.damage(world, this.getDamageSources().indirectMagic(this, this.getOwner() != null ? this.getOwner() : this), damage);
        if (ignite) target.setOnFireFor(2);
        if (hasFlag(FLAG_SCORPIO)) {
            target.addStatusEffect(new StatusEffectInstance(StatusEffects.POISON, 100, 1));
        }
    }

    @Override
    public ActionResult interactMob(PlayerEntity player, Hand hand) {
        ItemStack stack = player.getStackInHand(hand);

        if (!this.isTamed() && stack.isOf(IsaacMod.BIBLE_ITEM)) {
            if (!this.getEntityWorld().isClient()) {
                this.setTamed(true, true);
                this.setOwner(player);
                this.navigation.stop();
                this.setTarget(null);
                this.getEntityWorld().sendEntityStatus(this, (byte) 7);
                this.playSound(SoundEvents.ENTITY_PLAYER_LEVELUP, 0.8f, 1.2f);
                if (!player.getAbilities().creativeMode) stack.decrement(1);
                player.sendMessage(Text.translatable("message.isaacmod.tamed"), true);
            }
            return ActionResult.SUCCESS;
        }

        if (stack.isOf(IsaacMod.RED_HEART_ITEM) || stack.isOf(Items.APPLE) || stack.isOf(Items.GOLDEN_APPLE)) {
            if (this.getHealth() < this.getMaxHealth()) {
                if (!this.getEntityWorld().isClient()) {
                    this.heal(stack.isOf(IsaacMod.RED_HEART_ITEM) ? 8.0f : 4.0f);
                    consumeAndCelebrate(player, stack, ParticleTypes.HEART);
                }
                return ActionResult.SUCCESS;
            }
        }

        if (stack.isOf(IsaacMod.SOUL_HEART_ITEM) || stack.isOf(IsaacMod.GOLDEN_HEART_ITEM)) {
            if (!this.getEntityWorld().isClient()) {
                this.addStatusEffect(new StatusEffectInstance(StatusEffects.ABSORPTION, 1200,
                        stack.isOf(IsaacMod.GOLDEN_HEART_ITEM) ? 2 : 1));
                consumeAndCelebrate(player, stack, ParticleTypes.END_ROD);
            }
            return ActionResult.SUCCESS;
        }

        if (this.isTamed() && this.isOwner(player)) {
            if (tryEquipArtifact(player, stack)) {
                return ActionResult.SUCCESS;
            }
            if (stack.isEmpty()) {
                if (!this.getEntityWorld().isClient()) {
                    this.setSitting(!this.isSitting());
                    this.jumping = false;
                    this.navigation.stop();
                    this.setTarget(null);
                }
                return ActionResult.SUCCESS;
            }
        }

        return super.interactMob(player, hand);
    }

    private boolean tryEquipArtifact(PlayerEntity player, ItemStack stack) {
        int flag = 0;
        ParticleEffect particle = ParticleTypes.ENCHANT;
        String customMsg = null;

        if (stack.isOf(IsaacMod.BRIMSTONE_ITEM)) {
            flag = FLAG_BRIMSTONE;
            particle = ParticleTypes.FLAME;
            customMsg = hasFlag(FLAG_SACRED_HEART) ? "message.isaacmod.synergy_brim_sacred" : "message.isaacmod.artifact_brimstone";
        } else if (stack.isOf(IsaacMod.SACRED_HEART_ITEM)) {
            flag = FLAG_SACRED_HEART;
            particle = ParticleTypes.END_ROD;
            customMsg = hasFlag(FLAG_BRIMSTONE) ? "message.isaacmod.synergy_brim_sacred" : "message.isaacmod.artifact_sacred_heart";
        } else if (stack.isOf(IsaacMod.SPOON_BENDER_ITEM)) { flag = FLAG_SPOON_BENDER; particle = ParticleTypes.WITCH; }
        else if (stack.isOf(IsaacMod.POLYPHEMUS_ITEM)) { flag = FLAG_POLYPHEMUS; }
        else if (stack.isOf(IsaacMod.SAD_ONION_ITEM)) { flag = FLAG_SAD_ONION; particle = ParticleTypes.SPLASH; }
        else if (stack.isOf(IsaacMod.CRICKETS_HEAD_ITEM)) { flag = FLAG_CRICKETS_HEAD; particle = ParticleTypes.CRIT; }
        else if (stack.isOf(IsaacMod.SCORPIO_ITEM)) { flag = FLAG_SCORPIO; particle = ParticleTypes.ITEM_SLIME; }
        else if (stack.isOf(IsaacMod.HOLY_MANTLE_ITEM)) { flag = FLAG_HOLY_MANTLE; particle = ParticleTypes.END_ROD; }
        else if (stack.isOf(IsaacMod.GROWTH_HORMONES_ITEM)) { flag = FLAG_GROWTH_HORMONES; particle = ParticleTypes.HAPPY_VILLAGER; }
        else if (stack.isOf(IsaacMod.TECHNOLOGY_ITEM)) { flag = FLAG_TECHNOLOGY; particle = ParticleTypes.ELECTRIC_SPARK; }
        else if (stack.isOf(IsaacMod.TWENTY_TWENTY_ITEM)) { flag = FLAG_TWENTY_TWENTY; }
        else if (stack.isOf(IsaacMod.CROWN_OF_LIGHT_ITEM)) { flag = FLAG_CROWN_OF_LIGHT; particle = ParticleTypes.END_ROD; }
        else if (stack.isOf(IsaacMod.PENTAGRAM_ITEM)) { flag = FLAG_PENTAGRAM; particle = ParticleTypes.FLAME; }
        else if (stack.isOf(IsaacMod.MUTANT_SPIDER_ITEM)) { flag = FLAG_MUTANT_SPIDER; particle = ParticleTypes.WITCH; }
        else if (stack.isOf(IsaacMod.PYROMANIAC_ITEM)) { flag = FLAG_PYROMANIAC; particle = ParticleTypes.FLAME; }
        else if (stack.isOf(IsaacMod.WAFER_ITEM)) { flag = FLAG_WAFER; particle = ParticleTypes.HEART; }

        if (flag == 0 || hasFlag(flag)) return false;

        if (!this.getEntityWorld().isClient()) {
            setFlag(flag);
            if (flag == FLAG_SACRED_HEART) {
                EntityAttributeInstance hp = this.getAttributeInstance(EntityAttributes.MAX_HEALTH);
                if (hp != null) hp.setBaseValue(hp.getBaseValue() + 12.0);
                this.heal(12.0f);
            } else if (flag == FLAG_GROWTH_HORMONES) {
                EntityAttributeInstance spd = this.getAttributeInstance(EntityAttributes.MOVEMENT_SPEED);
                if (spd != null) spd.setBaseValue(0.36);
            } else if (flag == FLAG_HOLY_MANTLE) {
                this.addStatusEffect(new StatusEffectInstance(StatusEffects.ABSORPTION, 2400, 1));
            }
            consumeAndCelebrate(player, stack, particle);
            if (customMsg != null) {
                player.sendMessage(Text.translatable(customMsg), true);
            } else {
                player.sendMessage(Text.translatable("message.isaacmod.artifact_given", stack.getName()), true);
            }
        }
        return true;
    }

    private void consumeAndCelebrate(PlayerEntity player, ItemStack stack, ParticleEffect particle) {
        if (!player.getAbilities().creativeMode) stack.decrement(1);
        if (this.getEntityWorld() instanceof ServerWorld serverWorld) {
            serverWorld.spawnParticles(particle, this.getX(), this.getY() + 1.1, this.getZ(),
                    14, 0.35, 0.35, 0.35, 0.08);
        }
        this.playSound(SoundEvents.ENTITY_PLAYER_LEVELUP, 0.8f, 1.3f);
    }

    @Override
    protected void writeCustomData(WriteView view) {
        super.writeCustomData(view);
        view.putInt("Costumes", this.dataTracker.get(COSTUMES));
    }

    @Override
    protected void readCustomData(ReadView view) {
        super.readCustomData(view);
        this.dataTracker.set(COSTUMES, view.getInt("Costumes", 0));
    }

    @Override
    protected void dropLoot(ServerWorld world, DamageSource damageSource, boolean causedByPlayer) {
        super.dropLoot(world, damageSource, causedByPlayer);
        this.dropItem(world, IsaacMod.TEAR_ITEM);
        if (this.random.nextFloat() < 0.35f) this.dropItem(world, IsaacMod.RED_HEART_ITEM);
        if (this.random.nextFloat() < 0.08f) this.dropItem(world, IsaacMod.D6_ITEM);
    }

    @Override
    protected SoundEvent getAmbientSound() { return SoundEvents.ENTITY_GHAST_AMBIENT; }
    @Override
    protected SoundEvent getHurtSound(DamageSource source) { return SoundEvents.ENTITY_PLAYER_HURT; }
    @Override
    protected SoundEvent getDeathSound() { return SoundEvents.ENTITY_PLAYER_DEATH; }
}
