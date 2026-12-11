package radon.jujutsu_kaisen.entity.curse;


import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.MoveThroughVillageGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.ai.goal.target.OwnerHurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.OwnerHurtTargetGoal;
import net.minecraft.world.entity.ai.targeting.TargetingConditions;
import net.minecraft.world.entity.ai.util.GoalUtils;
import net.minecraft.world.entity.animal.golem.IronGolem;
import net.minecraft.world.entity.npc.villager.AbstractVillager;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.pathfinder.PathType;
import net.minecraft.world.phys.AABB;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import radon.jujutsu_kaisen.VeilHandler;
import radon.jujutsu_kaisen.ability.Summon;
import radon.jujutsu_kaisen.data.capability.IJujutsuCapability;
import radon.jujutsu_kaisen.data.capability.JujutsuCapabilityHandler;
import radon.jujutsu_kaisen.data.sorcerer.ISorcererData;
import radon.jujutsu_kaisen.data.sorcerer.JujutsuType;
import radon.jujutsu_kaisen.data.sorcerer.SorcererGrade;
import radon.jujutsu_kaisen.entity.ICommandable;
import radon.jujutsu_kaisen.entity.ISorcerer;
import radon.jujutsu_kaisen.entity.SummonEntity;
import radon.jujutsu_kaisen.entity.ai.goal.*;
import com.geckolib.animatable.GeoEntity;

public abstract class CursedSpirit extends SummonEntity implements GeoEntity, ISorcerer, ICommandable {
    private static final double HUNGRY_RANGE = 128.0D;
    private static final int HUNGRY_CHANCE = 50;
    private static final int UPDATE_INTERVAL = 5 * 20;
    private static final TargetingConditions HUNGRY_TARGET_CONDITIONS = TargetingConditions.forCombat().range(HUNGRY_RANGE);
    private static final EntityDataAccessor<Boolean> DATA_HIDING = SynchedEntityData.defineId(CursedSpirit.class, EntityDataSerializers.BOOLEAN);
    private boolean hungry;
    private boolean goalsCreated;

    protected CursedSpirit(EntityType<? extends TamableAnimal> pType, Level pLevel) {
        super(pType, pLevel);

        this.setPathfindingMalus(PathType.LEAVES, 0.0F);

        this.setTame(false, false);
    }

    @Override
    protected boolean requiresOwner() {
        return false;
    }

    @Override
    public boolean isPushable() {
        return !this.isHiding() && super.isPushable();
    }

    @Override
    public void addAdditionalSaveData(@NotNull ValueOutput output) {
        super.addAdditionalSaveData(output);

        output.putBoolean("hungry", this.hungry);
    }

    @Override
    public void readAdditionalSaveData(@NotNull ValueInput input) {
        super.readAdditionalSaveData(input);

        this.hungry = input.getBooleanOr("hungry", false);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.@NotNull Builder pBuilder) {
        super.defineSynchedData(pBuilder);

        pBuilder.define(DATA_HIDING, false);
    }

    public boolean isHiding() {
        return this.entityData.get(DATA_HIDING);
    }

    public void setHiding(boolean hiding) {
        this.entityData.set(DATA_HIDING, hiding);
    }

    @Override
    public boolean isPersistenceRequired() {
        return true;
    }

    protected abstract boolean isCustom();

    protected boolean canFly() {
        return false;
    }

    protected boolean targetsCurses() {
        return false;
    }

    protected boolean targetsSorcerers() {
        return true;
    }

    private void createGoals() {
        int target = 1;
        int goal = 1;

        this.goalSelector.addGoal(goal++, new WaterWalkingFloatGoal(this));

        if (this.hasMeleeAttack()) {
            this.goalSelector.addGoal(goal++, new MeleeAttackGoal(this, 1.1D, true));
        }
        this.goalSelector.addGoal(goal++, new SorcererGoal(this));

        if (this.isTame()) {
            this.goalSelector.addGoal(goal++, new BetterFollowOwnerGoal(this, 1.0D, 10.0F, 5.0F, this.canFly()));

            this.targetSelector.addGoal(target++, new OwnerHurtByTargetGoal(this));
            this.targetSelector.addGoal(target, new OwnerHurtTargetGoal(this));
        } else {
            this.targetSelector.addGoal(target++, new HurtByTargetGoal(this, CursedSpirit.class));
            this.targetSelector.addGoal(target++, new NearestAttackableTargetGoal<>(this, IronGolem.class, false));
            this.targetSelector.addGoal(target++, new NearestAttackableTargetGoal<>(this, AbstractVillager.class, false));

            if (this.targetsSorcerers()) {
                this.targetSelector.addGoal(target++, new NearestAttackableSorcererGoal(this, true));
            }
            if (this.targetsCurses()) {
                this.targetSelector.addGoal(target, new NearestAttackableCurseGoal(this, true));
            }
        }
        this.goalSelector.addGoal(goal++, new ChantGoal<>(this));
        this.goalSelector.addGoal(goal, new RandomLookAroundGoal(this));

        if (GoalUtils.hasGroundPathNavigation(this)) {
            this.goalSelector.addGoal(goal, new MoveThroughVillageGoal(this, 1.0D, false, 8, () -> true));
        }
    }

    @Override
    public boolean canAttack(@NotNull LivingEntity pTarget) {
        if (!super.canAttack(pTarget)) return false;

        if (!this.isTame()) return true;

        if (pTarget == this.getOwner()) return false;

        if (!(pTarget instanceof TamableAnimal)) return true;

        while (pTarget instanceof TamableAnimal tamable1) {
            if (!(tamable1.getOwner() instanceof TamableAnimal tamable2)) break;

            pTarget = tamable2;
        }
        return ((TamableAnimal) pTarget).getOwner() != this.getOwner() || ((TamableAnimal) pTarget).isTame() != this.isTame();
    }

    @Override
    protected void actuallyHurt(ServerLevel level, @NotNull DamageSource pDamageSource, float pDamageAmount) {
        super.actuallyHurt(level, pDamageSource, pDamageAmount);

        if (!this.isTame() && pDamageSource.getEntity() instanceof LivingEntity attacker && this.canAttack(attacker) && attacker != this) {
            this.setTarget(attacker);
        }
    }

    @Override
    public boolean fireImmune() {
        return true;
    }

    @Override
    public boolean isNoAi() {
        return super.isNoAi() || this.isHiding();
    }

    @Override
    public boolean isInvulnerableTo(ServerLevel level, @NotNull DamageSource pSource) {
        return this.isHiding() || super.isInvulnerableTo(level, pSource);
    }

    @Override
    public boolean isPickable() {
        return !this.isHiding() && super.isPickable();
    }

    @Override
    public boolean canBeCollidedWith(@Nullable Entity other) {
        return !this.isHiding() && super.canBeCollidedWith(other);
    }

    @Override
    public boolean shouldRender(double pX, double pY, double pZ) {
        return !this.isHiding() && super.shouldRender(pX, pY, pZ);
    }

    @Override
    public boolean canBeSeenAsEnemy() {
        return !this.isHiding() && super.canBeSeenAsEnemy();
    }

    private void update() {
        if (this.isTame()) return;

        if (this.getGrade().ordinal() >= SorcererGrade.SEMI_GRADE_1.ordinal()) return;

        if (this.getTime() % UPDATE_INTERVAL != 0) return;

        this.setHiding(this.getTarget() == null && !VeilHandler.isInsideBarrier(((ServerLevel) this.level()), this.blockPosition()));

        if (!this.isHiding()) return;

        if (this.random.nextInt(HUNGRY_CHANCE) == 0) this.hungry = true;

        if (!this.hungry) return;

        AABB bounds = this.getBoundingBox().inflate(HUNGRY_RANGE, 4.0D, HUNGRY_RANGE);

        LivingEntity target = ((ServerLevel) this.level())
                .getNearestEntity(
                        this.level().getEntitiesOfClass(LivingEntity.class, bounds, entity -> {
                            if (entity == this || entity.isRemoved() || !entity.isAlive()) return false;
                            if (entity instanceof AbstractVillager) return true;

                            IJujutsuCapability cap = entity.getCapability(JujutsuCapabilityHandler.INSTANCE);
                            if (cap == null) return false;

                            return cap.getSorcererData().getType() == JujutsuType.SORCERER;
                        }),
                        HUNGRY_TARGET_CONDITIONS,
                        this,
                        this.getX(),
                        this.getEyeY(),
                        this.getZ()
                );

        if (target != null) {
            this.setTarget(target);
        } else if (this.hungry) {
            this.hungry = false;
        }
    }

    @Override
    public void tick() {
        super.tick();

        if (this.isTame()) {
            LivingEntity target = this.getTarget();
            this.setOrderedToSit(target != null && !target.isRemoved() && !target.isDeadOrDying());
        }

        if (!this.level().isClientSide()) {
            this.update();
        }
    }

    @Override
    public JujutsuType getJujutsuType() {
        return JujutsuType.CURSE;
    }

    @Override
    public boolean canChangeTarget() {
        return this.isTame();
    }

    @Override
    public void changeTarget(LivingEntity target) {
        this.setTarget(target);
    }

    @Override
    public void onAddedToLevel() {
        super.onAddedToLevel();

        if (!this.level().isClientSide()) {
            if (!this.goalsCreated && !this.isCustom()) {
                this.goalsCreated = true;
                this.createGoals();
            }
            this.update();
        }
    }

    @Override
    public Summon<?> getAbility() {
        return null;
    }
}
