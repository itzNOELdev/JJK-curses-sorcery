package radon.jujutsu_kaisen.entity.projectile;


import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.item.component.SwingAnimation;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.network.PacketDistributor;
import org.jetbrains.annotations.NotNull;
import radon.jujutsu_kaisen.ExplosionHandler;
import radon.jujutsu_kaisen.ParticleAnimator;
import radon.jujutsu_kaisen.ability.Ability;
import radon.jujutsu_kaisen.ability.registry.JJKAbilities;
import radon.jujutsu_kaisen.client.particle.ParticleColors;
import radon.jujutsu_kaisen.damage.JJKDamageSources;
import radon.jujutsu_kaisen.data.ability.IAbilityData;
import radon.jujutsu_kaisen.data.capability.IJujutsuCapability;
import radon.jujutsu_kaisen.data.capability.JujutsuCapabilityHandler;
import radon.jujutsu_kaisen.entity.HollowPurpleExplosion;
import radon.jujutsu_kaisen.entity.registry.JJKEntities;
import radon.jujutsu_kaisen.network.packet.s2c.SyncAbilityDataS2CPacket;
import radon.jujutsu_kaisen.sound.JJKSounds;
import radon.jujutsu_kaisen.util.EntityUtil;
import radon.jujutsu_kaisen.util.RotationUtil;

public class RedProjectile extends JujutsuProjectile {
    public static final int DELAY = 20;
    private static final double LAUNCH_POWER = 10.0D;
    private static final float EXPLOSIVE_POWER = 5.0F;
    private static final float MAX_EXPLOSION = 15.0F;
    private static final int DURATION = 3 * 20;
    private static final float SPEED = 5.0F;
    private static final float DAMAGE = 20.0F;

    private boolean chanted;

    public RedProjectile(EntityType<? extends Projectile> pType, Level level) {
        super(pType, level);
    }

    public RedProjectile(LivingEntity owner, float power, boolean chanted) {
        super(JJKEntities.RED.get(), owner.level(), owner, power);

        this.chanted = chanted;

        Vec3 look = RotationUtil.getTargetAdjustedLookAngle(owner);
        EntityUtil.offset(this, look, new Vec3(owner.getX(), owner.getEyeY() - (this.getBbHeight() / 2), owner.getZ()).add(look));
    }

    @Override
    protected void addAdditionalSaveData(@NotNull ValueOutput output) {
        super.addAdditionalSaveData(output);

        output.putBoolean("chanted", this.chanted);
    }

    @Override
    protected void readAdditionalSaveData(@NotNull ValueInput input) {
        super.readAdditionalSaveData(input);

        this.chanted = input.getBooleanOr("chanted", false);
    }

    @Override
    protected void onHitEntity(@NotNull EntityHitResult pResult) {
        super.onHitEntity(pResult);

        if (this.level().isClientSide()) return;

        Entity entity = pResult.getEntity();

        if (!(this.getOwner() instanceof LivingEntity owner)) return;

        if (entity == owner) return;

        float factor = 1.0F - (((float) this.getTime() - DELAY) / DURATION);

        if (EntityUtil.hurt(entity, JJKDamageSources.indirectJujutsuAttack(this, owner, JJKAbilities.RED.get()), DAMAGE * factor * this.getPower())) {
            entity.setDeltaMovement(RotationUtil.getTargetAdjustedLookAngle(this).multiply(1.0D, 0.25D, 1.0D).scale(LAUNCH_POWER));
            entity.syncVelocity = true;
        }
    }

    @Override
    protected void onHit(@NotNull HitResult pResult) {
        super.onHit(pResult);

        if (this.level().isClientSide()) return;

        this.playSound(JJKSounds.RED_EXPLOSION.get(), 3.0F, 1.0F);

        if (this.getOwner() instanceof LivingEntity owner) {
            Vec3 offset = new Vec3(this.getX(), this.getY() + (this.getBbHeight() / 2), this.getZ());
            ExplosionHandler.spawn(this.level().dimension(), offset, Math.min(MAX_EXPLOSION, EXPLOSIVE_POWER * this.getPower()), 2 * 20, this.getPower() * 0.1F, owner,
                    JJKDamageSources.indirectJujutsuAttack(this, owner, JJKAbilities.RED.get()), false);
        }
        this.discard();
    }

    private void spawnParticles() {
        float time = this.getTime();
        Vec3 center = new Vec3(this.getX(), this.getY() + (this.getBbHeight() / 2), this.getZ());
        float radius = 0.25F;
        float factor = Math.min(1.0F, time / DELAY);
        int count = Math.round(radius * factor * 64);

        ParticleAnimator.sphere(this.level(), center, () -> 0.0F, () -> radius * factor,
                () -> radius * factor * 0.25F, count, 1.0F, true, true, 5, ParticleColors.LIGHT_RED);

        ParticleAnimator.ring(this.level(), center, count / 2, radius * 1.5F * factor, (time * 0.5F) % 360.0F,
                90.0F, 0.0F, 45.0F, ParticleColors.LIGHT_RED, radius * 1.5F * factor * 0.05F);
        ParticleAnimator.ring(this.level(), center, count / 2, radius * 1.5F * factor, 180.0F + ((time * 0.5F) % 180.0F),
                90.0F, 0.0F, -45.0F, ParticleColors.LIGHT_RED, radius * 1.5F * factor * 0.05F);

        ParticleAnimator.ring(this.level(), center, count / 2, radius * 1.5F * factor, 180.0F + ((time * 0.5F) % 180.0F),
                0.0F, 0.0F, 45.0F, ParticleColors.LIGHT_RED, radius * 1.5F * factor * 0.1F);
        ParticleAnimator.ring(this.level(), center, count / 2, radius * 1.5F * factor, (time * 0.5F) % 360.0F,
                0.0F, 0.0F, -45.0F, ParticleColors.LIGHT_RED, radius * 1.5F * factor * 0.05F);

        ParticleAnimator.ring(this.level(), center, count / 2, radius * 1.5F * factor, (time * 0.5F) % 360.0F,
                90.0F, 90.0F, 45.0F, ParticleColors.LIGHT_RED, radius * 1.5F * factor * 0.05F);
        ParticleAnimator.ring(this.level(), center, count / 2, radius * 1.5F * factor, 180.0F + ((time * 0.5F) % 180.0F),
                90.0F, 90.0F, -45.0F, ParticleColors.LIGHT_RED, radius * 1.5F * factor * 0.05F);

        ParticleAnimator.ring(this.level(), center, count / 2, radius * 1.5F * factor, 180.0F + ((time * 0.5F) % 180.0F),
                0.0F, 90.0F, 45.0F, ParticleColors.LIGHT_RED, radius * 1.5F * factor * 0.05F);
        ParticleAnimator.ring(this.level(), center, count / 2, radius * 1.5F * factor, (time * 0.5F) % 360.0F,
                0.0F, 90.0F, -45.0F, ParticleColors.LIGHT_RED, radius * 1.5F * factor * 0.05F);
    }

    @Override
    public void tick() {
        super.tick();

        if (this.level().isClientSide()) {
            this.spawnParticles();
        }

        if (!(this.getOwner() instanceof LivingEntity owner)) return;

        if (this.getTime() < DELAY) {
            if (this.getTime() % 5 == 0) {
                owner.swing(InteractionHand.MAIN_HAND, SwingAnimation.DEFAULT, false);
            }
            Vec3 look = RotationUtil.getTargetAdjustedLookAngle(owner);
            EntityUtil.offset(this, look, new Vec3(owner.getX(), owner.getEyeY() - (this.getBbHeight() / 2), owner.getZ()).add(look));
        } else if (this.getTime() >= DURATION) {
            this.discard();
        } else if (this.getTime() >= DELAY) {
            if (!this.level().isClientSide()) {
                if (this.chanted) {
                    IJujutsuCapability cap = owner.getCapability(JujutsuCapabilityHandler.INSTANCE);

                    if (cap == null) return;

                    IAbilityData data = cap.getAbilityData();

                    for (BlueProjectile blue : this.level().getEntitiesOfClass(BlueProjectile.class, this.getBoundingBox().expandTowards(this.getDeltaMovement()))) {
                        if (!(owner instanceof Player player) || !player.getAbilities().instabuild) {
                            if (JJKAbilities.HOLLOW_PURPLE.get().getStatus(owner) != Ability.Status.SUCCESS) {
                                continue;
                            }
                            data.addCooldown(JJKAbilities.HOLLOW_PURPLE.get());
                        }

                        if (owner instanceof ServerPlayer player) {
                            PacketDistributor.sendToPlayer(player, new SyncAbilityDataS2CPacket(data.serializeNBT(player.registryAccess())));
                        }
                        HollowPurpleExplosion explosion = new HollowPurpleExplosion(owner,
                                this.getPower(), blue.position().add(0.0D, blue.getBbHeight() / 2, 0.0D));
                        this.level().addFreshEntity(explosion);

                        blue.discard();
                        this.discard();

                        break;
                    }
                }
            }

            if (this.getTime() == DELAY) {
                this.setDeltaMovement(RotationUtil.getTargetAdjustedLookAngle(owner).scale(SPEED));
            }
        }
    }
}
