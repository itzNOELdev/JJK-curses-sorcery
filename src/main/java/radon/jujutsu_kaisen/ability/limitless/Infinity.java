package radon.jujutsu_kaisen.ability.limitless;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.UUIDUtil;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.level.saveddata.SavedDataType;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.ProjectileImpactEvent;
import net.neoforged.neoforge.event.level.LevelEvent;
import radon.jujutsu_kaisen.event.JJKDamageEvent;
import net.neoforged.neoforge.event.tick.EntityTickEvent;
import net.neoforged.neoforge.event.tick.LevelTickEvent;
import org.jetbrains.annotations.Nullable;
import radon.jujutsu_kaisen.JujutsuKaisen;
import radon.jujutsu_kaisen.ability.*;
import radon.jujutsu_kaisen.ability.registry.JJKAbilities;
import radon.jujutsu_kaisen.data.ability.IAbilityData;
import radon.jujutsu_kaisen.data.capability.IJujutsuCapability;
import radon.jujutsu_kaisen.data.capability.JujutsuCapabilityHandler;
import radon.jujutsu_kaisen.data.sorcerer.ISorcererData;
import radon.jujutsu_kaisen.data.sorcerer.Trait;
import radon.jujutsu_kaisen.util.DamageUtil;
import radon.jujutsu_kaisen.util.LegacySavedData;
import radon.jujutsu_kaisen.util.EntityUtil;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public class Infinity extends Ability implements IToggled, IChanneled, IDurationable, IAdditionalAdaptation {
    private static final double SLOWING_FACTOR = 0.0001D;
    private static final double RANGE = 3.0D;

    @Override
    public boolean isScalable(LivingEntity owner) {
        return false;
    }

    @Override
    public boolean shouldTrigger(PathfinderMob owner, @Nullable LivingEntity target) {
        return true;
    }

    @Override
    public ActivationType getActivationType(LivingEntity owner) {
        IJujutsuCapability cap = owner.getCapability(JujutsuCapabilityHandler.INSTANCE);

        if (cap == null) return ActivationType.CHANNELED;

        ISorcererData data = cap.getSorcererData();

        return data.hasTrait(Trait.SIX_EYES) ? ActivationType.TOGGLED : ActivationType.CHANNELED;
    }

    @Override
    public void run(LivingEntity owner) {

    }

    @Override
    public float getCost(LivingEntity owner) {
        return 0.4F;
    }

    @Override
    public void onEnabled(LivingEntity owner) {

    }

    @Override
    public void onDisabled(LivingEntity owner) {

    }

    @Override
    public int getCooldown() {
        return 5 * 20;
    }

    @Override
    public MenuType getMenuType(LivingEntity owner) {
        return this.getActivationType(owner) == ActivationType.CHANNELED ? MenuType.MELEE : MenuType.RADIAL;
    }

    @Override
    public boolean shouldLog(LivingEntity owner) {
        return true;
    }

    @Override
    public int getAdditional() {
        return 1;
    }

    public static class FrozenProjectileData extends SavedData {
        public static final String IDENTIFIER = "frozen_projectile_data";
        private static final Identifier ID = Identifier.fromNamespaceAndPath(JujutsuKaisen.MOD_ID, IDENTIFIER);
        private static final Codec<FrozenProjectileData> CODEC = FrozenProjectileNBT.CODEC.listOf()
                .optionalFieldOf("frozen", List.of())
                .xmap(FrozenProjectileData::new, data -> List.copyOf(data.frozen.values()))
                .codec();
        private static final SavedDataType<FrozenProjectileData> TYPE = new SavedDataType<>(ID,
                level -> LegacySavedData.load(level, ID, CODEC).orElseGet(FrozenProjectileData::new), level -> CODEC);
        private final Map<UUID, FrozenProjectileNBT> frozen = new HashMap<>();

        public FrozenProjectileData() {
        }

        private FrozenProjectileData(List<FrozenProjectileNBT> entries) {
            for (FrozenProjectileNBT entry : entries) {
                this.frozen.put(entry.target(), entry);
            }
        }

        public boolean isEmpty() {
            return this.frozen.isEmpty();
        }

        public void add(LivingEntity source, Entity target) {
            if (!this.frozen.containsKey(target.getUUID())) {
                this.frozen.put(target.getUUID(), new FrozenProjectileNBT(source.getUUID(), target.getUUID(), target.getDeltaMovement()));
                this.setDirty();
            }
        }

        public void tick(ServerLevel level) {
            Iterator<FrozenProjectileNBT> iter = this.frozen.values().iterator();

            while (iter.hasNext()) {
                FrozenProjectileNBT nbt = iter.next();

                Entity target = level.getEntity(nbt.target());

                if (!(level.getEntity(nbt.source()) instanceof LivingEntity owner) || owner.isDeadOrDying()) {
                    if (target != null) {
                        target.setDeltaMovement(nbt.movement());
                        target.syncVelocity = true;
                    }
                    iter.remove();
                    this.setDirty();
                    continue;
                }

                IJujutsuCapability cap = owner.getCapability(JujutsuCapabilityHandler.INSTANCE);

                if (cap == null) return;

                IAbilityData data = cap.getAbilityData();

                if (target == null) {
                    iter.remove();
                    this.setDirty();
                    continue;
                }

                Vec3 forward = target.getLookAngle();

                Vec3 start = owner.position().add(forward.scale(owner.getBbWidth() / 2.0F));
                Vec3 end = target.position().add(forward.scale(-target.getBbWidth() / 2.0F));
                float dx = (float) (start.x - end.x);
                float dy = (float) (start.y - end.y);
                float dz = (float) (start.z - end.z);
                float distance = (float) Math.sqrt(dx * dx + dy * dy + dz * dz);

                if (data.hasActive(JJKAbilities.INFINITY.get()) && distance <= RANGE) {
                    Vec3 original = nbt.movement();
                    target.setDeltaMovement(original.scale(Math.min(SLOWING_FACTOR, distance * SLOWING_FACTOR)));
                    target.syncVelocity = true;
                } else {
                    target.setDeltaMovement(nbt.movement());
                    target.syncVelocity = true;
                    iter.remove();
                    this.setDirty();
                }
            }
        }

        private record FrozenProjectileNBT(UUID source, UUID target, Vec3 movement) {
            private static final Codec<FrozenProjectileNBT> CODEC = RecordCodecBuilder.create(instance -> instance.group(
                    UUIDUtil.CODEC.fieldOf("source").forGetter(FrozenProjectileNBT::source),
                    UUIDUtil.CODEC.fieldOf("target").forGetter(FrozenProjectileNBT::target),
                    Codec.DOUBLE.optionalFieldOf("movement_x", 0.0).forGetter(entry -> entry.movement().x),
                    Codec.DOUBLE.optionalFieldOf("movement_y", 0.0).forGetter(entry -> entry.movement().y),
                    Codec.DOUBLE.optionalFieldOf("movement_z", 0.0).forGetter(entry -> entry.movement().z)
            ).apply(instance, (source, target, x, y, z) -> new FrozenProjectileNBT(source, target, new Vec3(x, y, z))));
        }
    }

    @EventBusSubscriber(modid = JujutsuKaisen.MOD_ID)
    public static class ForgeEvents {
        private static final Map<ResourceKey<Level>, FrozenProjectileData> ACTIVE_STORAGE = new HashMap<>();

        private static FrozenProjectileData getStorage(ServerLevel level) {
            return ACTIVE_STORAGE.computeIfAbsent(level.dimension(),
                    dim -> level.getDataStorage().computeIfAbsent(FrozenProjectileData.TYPE));
        }

        @SubscribeEvent
        public static void onLevelLoad(LevelEvent.Load event) {
            if (!(event.getLevel() instanceof ServerLevel level)) return;

            FrozenProjectileData data = level.getDataStorage().computeIfAbsent(FrozenProjectileData.TYPE);
            if (!data.isEmpty()) {
                ACTIVE_STORAGE.put(level.dimension(), data);
            }
        }

        @SubscribeEvent
        public static void onLevelUnload(LevelEvent.Unload event) {
            if (!(event.getLevel() instanceof ServerLevel level)) return;

            ACTIVE_STORAGE.remove(level.dimension());
        }

        @SubscribeEvent
        public static void onLevelTickPre(LevelTickEvent.Pre event) {
            if (!(event.getLevel() instanceof ServerLevel level)) return;

            FrozenProjectileData data = ACTIVE_STORAGE.get(level.dimension());
            if (data == null) return;

            data.tick(level);
            if (data.isEmpty()) {
                ACTIVE_STORAGE.remove(level.dimension());
            }
        }

        @SubscribeEvent
        public static void onProjectileImpact(ProjectileImpactEvent event) {
            if (!(event.getRayTraceResult() instanceof EntityHitResult hit)) return;
            if (!(hit.getEntity() instanceof LivingEntity owner)) return;
            if (!(owner.level() instanceof ServerLevel level)) return;

            IJujutsuCapability cap = owner.getCapability(JujutsuCapabilityHandler.INSTANCE);

            if (cap == null) return;

            IAbilityData data = cap.getAbilityData();

            if (!data.hasActive(JJKAbilities.INFINITY.get())) return;

            Projectile projectile = event.getProjectile();

            if (!DamageUtil.isBlockable(owner, projectile)) return;

            FrozenProjectileData storage = getStorage(level);

            storage.add(owner, projectile);

            event.setCanceled(true);
        }

        @SubscribeEvent
        public static void onEntityTickPre(EntityTickEvent.Pre event) {
            if (!(event.getEntity() instanceof LivingEntity owner)) return;

            if (!(owner.level() instanceof ServerLevel level)) return;

            IJujutsuCapability cap = owner.getCapability(JujutsuCapabilityHandler.INSTANCE);

            if (cap == null) return;

            IAbilityData data = cap.getAbilityData();

            if (!data.hasActive(JJKAbilities.INFINITY.get())) return;

            FrozenProjectileData storage = null;

            for (Entity entity : EntityUtil.getTouchableEntities(Entity.class, owner.level(), owner, owner.getBoundingBox().inflate(RANGE))) {
                if (entity.getDeltaMovement().lengthSqr() <= 1.0E-7D) continue;
                if (entity instanceof Projectile projectile && !DamageUtil.isBlockable(owner, projectile)) continue;

                if (storage == null) {
                    storage = getStorage(level);
                }
                storage.add(owner, entity);
            }
        }

        // Has fire before WeaponEventHandler::onLivingAttackLow
        @SubscribeEvent(priority = EventPriority.LOW)
        public static void onLivingAttack(JJKDamageEvent.Attack event) {
            LivingEntity victim = event.getEntity();

            if (victim.level().isClientSide()) return;

            IJujutsuCapability victimCap = victim.getCapability(JujutsuCapabilityHandler.INSTANCE);

            if (victimCap == null) return;

            IAbilityData victimData = victimCap.getAbilityData();

            if (!victimData.hasActive(JJKAbilities.INFINITY.get())) return;

            DamageSource source = event.getSource();

            if (!DamageUtil.isBlockable(victim, source)) return;

            event.setCanceled(true);

            // We don't want to play the sound in-case it's a stopped projectile
            if (!(source.getDirectEntity() instanceof Projectile)) {
                if (source.getEntity() instanceof LivingEntity attacker) {
                    IJujutsuCapability attackerCap = attacker.getCapability(JujutsuCapabilityHandler.INSTANCE);

                    if (attackerCap != null) {
                        IAbilityData attackerData = attackerCap.getAbilityData();

                        if (attackerData.hasToggled(JJKAbilities.DOMAIN_AMPLIFICATION.get())) {
                            victim.level().playSound(null, victim.getX(), victim.getY(), victim.getZ(), SoundEvents.AMETHYST_BLOCK_BREAK, SoundSource.MASTER, 1.0F, 1.0F);
                            return;
                        }
                    }
                }
                victim.level().playSound(null, victim.getX(), victim.getY(), victim.getZ(), SoundEvents.AMETHYST_BLOCK_PLACE, SoundSource.MASTER, 1.0F, 1.0F);
            }
        }
    }
}