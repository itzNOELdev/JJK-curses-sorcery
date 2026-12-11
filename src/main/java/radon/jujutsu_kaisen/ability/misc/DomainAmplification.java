package radon.jujutsu_kaisen.ability.misc;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.UUIDUtil;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.level.saveddata.SavedDataType;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.level.LevelEvent;
import radon.jujutsu_kaisen.event.JJKDamageEvent;
import net.neoforged.neoforge.event.tick.LevelTickEvent;
import net.neoforged.neoforge.network.PacketDistributor;
import org.jetbrains.annotations.Nullable;
import radon.jujutsu_kaisen.JujutsuKaisen;
import radon.jujutsu_kaisen.ability.Ability;
import radon.jujutsu_kaisen.ability.IToggled;
import radon.jujutsu_kaisen.ability.MenuType;
import radon.jujutsu_kaisen.ability.Summon;
import radon.jujutsu_kaisen.ability.registry.JJKAbilities;
import radon.jujutsu_kaisen.config.ConfigHolder;
import radon.jujutsu_kaisen.cursed_technique.CursedTechnique;
import radon.jujutsu_kaisen.damage.JJKDamageSources;
import radon.jujutsu_kaisen.data.ability.IAbilityData;
import radon.jujutsu_kaisen.data.capability.IJujutsuCapability;
import radon.jujutsu_kaisen.data.capability.JujutsuCapabilityHandler;
import radon.jujutsu_kaisen.data.sorcerer.ISorcererData;
import radon.jujutsu_kaisen.data.stat.ISkillData;
import radon.jujutsu_kaisen.data.stat.Skill;
import radon.jujutsu_kaisen.network.packet.s2c.SyncAbilityDataS2CPacket;
import radon.jujutsu_kaisen.util.DamageUtil;
import radon.jujutsu_kaisen.util.LegacySavedData;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public class DomainAmplification extends Ability implements IToggled {
    @Override
    public boolean shouldTrigger(PathfinderMob owner, @Nullable LivingEntity target) {
        if (target == null || target.isDeadOrDying()) return false;

        IJujutsuCapability cap = target.getCapability(JujutsuCapabilityHandler.INSTANCE);

        if (cap == null) return false;

        IAbilityData data = cap.getAbilityData();

        if ((data.hasActive(JJKAbilities.INFINITY.get()) || data.hasToggled(JJKAbilities.SOUL_REINFORCEMENT.get())) && owner.distanceTo(target) <= 3.0D)
            return true;

        return owner.getHealth() / owner.getMaxHealth() < 0.5F;
    }

    @Override
    public boolean isTechnique() {
        return false;
    }

    @Override
    public ActivationType getActivationType(LivingEntity owner) {
        return ActivationType.TOGGLED;
    }

    @Override
    public boolean isCursedEnergyColor() {
        return true;
    }

    @Override
    public void run(LivingEntity owner) {

    }

    @Override
    public float getCost(LivingEntity owner) {
        return 0.2F;
    }

    @Override
    public void onEnabled(LivingEntity owner) {

    }

    @Override
    public void onDisabled(LivingEntity owner) {

    }

    @Override
    public MenuType getMenuType(LivingEntity owner) {
        return MenuType.DOMAIN;
    }

    @Nullable
    @Override
    public Ability getParent(LivingEntity owner) {
        IJujutsuCapability cap = owner.getCapability(JujutsuCapabilityHandler.INSTANCE);

        if (cap == null) return null;

        ISorcererData data = cap.getSorcererData();

        CursedTechnique technique = data.getTechnique();
        return technique == null || technique.getDomain() == null ? JJKAbilities.CURSED_ENERGY_FLOW.get() : technique.getDomain();
    }

    @Override
    public boolean isScalable(LivingEntity owner) {
        return false;
    }

    @Override
    public int getPointsCost() {
        return ConfigHolder.SERVER.domainAmplificationCost.get();
    }

    public static class DomainAmplificationData extends SavedData {
        public static final String IDENTIFIER = "domain_amplification_data";
        private static final Identifier ID = Identifier.fromNamespaceAndPath(JujutsuKaisen.MOD_ID, IDENTIFIER);
        private static final Codec<DomainAmplificationData> CODEC = HitsNBT.CODEC.listOf()
                .optionalFieldOf("hits", List.of())
                .xmap(DomainAmplificationData::new, data -> List.copyOf(data.hits.values()))
                .codec();
        private static final SavedDataType<DomainAmplificationData> TYPE = new SavedDataType<>(ID,
                level -> LegacySavedData.load(level, ID, CODEC).orElseGet(DomainAmplificationData::new), level -> CODEC);
        private final Map<UUID, HitsNBT> hits = new HashMap<>();

        public DomainAmplificationData() {
        }

        private DomainAmplificationData(List<HitsNBT> entries) {
            for (HitsNBT entry : entries) {
                this.hits.put(entry.victim(), entry);
            }
        }

        public void hit(LivingEntity attacker, LivingEntity victim) {
            IJujutsuCapability attackerCap = attacker.getCapability(JujutsuCapabilityHandler.INSTANCE);
            IJujutsuCapability victimCap = victim.getCapability(JujutsuCapabilityHandler.INSTANCE);

            if (attackerCap == null || victimCap == null) return;

            if (!this.hits.containsKey(victim.getUUID())) {
                this.hits.put(victim.getUUID(), new HitsNBT(victim.getUUID(), 0, 0));
            }

            ISkillData attackerData = attackerCap.getSkillData();

            int strength = Math.max(1, Math.round(attackerData.getSkill(Skill.OUTPUT) * 0.05F));

            IAbilityData victimAbilityData = victimCap.getAbilityData();
            ISkillData victimSkillData = victimCap.getSkillData();

            int required = Math.max(1, Math.round(victimSkillData.getSkill(Skill.OUTPUT) * 0.5F));

            HitsNBT nbt = this.hits.get(victim.getUUID());

            nbt.hit(strength);

            if (nbt.getHits() >= required) {
                boolean disabled = false;

                for (Ability ability : victimAbilityData.getToggled()) {
                    if (!ability.isTechnique() || ability instanceof Summon<?>) continue;

                    victimAbilityData.disrupt(ability, 20);

                    disabled = true;
                }

                if (disabled) {
                    victim.level().playSound(null, victim.getX(), victim.getY(), victim.getZ(), SoundEvents.GLASS_BREAK, SoundSource.MASTER, 2.0F, 1.0F);

                    if (victim instanceof ServerPlayer player) {
                        PacketDistributor.sendToPlayer(player, new SyncAbilityDataS2CPacket(victimAbilityData.serializeNBT(victim.registryAccess())));
                    }
                }
            }
            this.setDirty();
        }

        public boolean isEmpty() {
            return this.hits.isEmpty();
        }

        public void tick(ServerLevel level) {
            Iterator<HitsNBT> iter = this.hits.values().iterator();

            while (iter.hasNext()) {
                HitsNBT nbt = iter.next();

                int duration = nbt.getDuration();

                if (--duration == 0) {
                    iter.remove();
                    this.setDirty();
                    continue;
                }
                nbt.setDuration(duration);

                if (!(level.getEntity(nbt.victim()) instanceof LivingEntity victim) || victim.isRemoved() || victim.isDeadOrDying()) {
                    iter.remove();
                    this.setDirty();
                }
            }
        }

        private static final class HitsNBT {
            private static final int DURATION = 5 * 20;
            private static final Codec<HitsNBT> CODEC = RecordCodecBuilder.create(instance -> instance.group(
                    UUIDUtil.CODEC.fieldOf("victim").forGetter(HitsNBT::victim),
                    Codec.INT.optionalFieldOf("hits", 0).forGetter(HitsNBT::getHits),
                    Codec.INT.optionalFieldOf("duration", DURATION).forGetter(HitsNBT::getDuration)
            ).apply(instance, HitsNBT::new));

            private final UUID victim;
            private int hits;
            private int duration;

            private HitsNBT(UUID victim, int hits, int duration) {
                this.victim = victim;
                this.hits = hits;
                this.duration = duration;
            }

            public UUID victim() {
                return this.victim;
            }

            public int getHits() {
                return this.hits;
            }

            public int getDuration() {
                return this.duration;
            }

            public void setDuration(int duration) {
                this.duration = duration;
            }

            public void hit(int count) {
                this.hits += count;
                this.duration = DURATION;
            }
        }
    }

    @EventBusSubscriber(modid = JujutsuKaisen.MOD_ID)
    public static class ForgeEvents {
        private static final Map<ResourceKey<Level>, DomainAmplificationData> ACTIVE_STORAGE = new HashMap<>();

        @SubscribeEvent
        public static void onLevelLoad(LevelEvent.Load event) {
            if (!(event.getLevel() instanceof ServerLevel level)) return;

            DomainAmplificationData storage = level.getDataStorage().computeIfAbsent(DomainAmplificationData.TYPE);
            if (!storage.isEmpty()) {
                ACTIVE_STORAGE.put(level.dimension(), storage);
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

            DomainAmplificationData storage = ACTIVE_STORAGE.get(level.dimension());
            if (storage == null) return;

            storage.tick(level);
            if (storage.isEmpty()) {
                ACTIVE_STORAGE.remove(level.dimension());
            }
        }

        @SubscribeEvent
        public static void onLivingAttack(JJKDamageEvent.Attack event) {
            LivingEntity victim = event.getEntity();

            if (victim.level().isClientSide()) return;

            DamageSource source = event.getSource();

            if (!(source.getEntity() instanceof LivingEntity attacker)) return;

            if (!DamageUtil.isMelee(source)) return;

            IJujutsuCapability cap = attacker.getCapability(JujutsuCapabilityHandler.INSTANCE);

            if (cap == null) return;

            IAbilityData data = cap.getAbilityData();

            if (!data.hasToggled(JJKAbilities.DOMAIN_AMPLIFICATION.get())) return;

            DomainAmplificationData storage = ACTIVE_STORAGE.computeIfAbsent(((ServerLevel) victim.level()).dimension(),
                    dim -> ((ServerLevel) victim.level()).getDataStorage().computeIfAbsent(DomainAmplificationData.TYPE));
            storage.hit(attacker, victim);
        }

        @SubscribeEvent
        public static void onLivingHurt(JJKDamageEvent.BeforeArmor event) {
            if (!(event.getSource() instanceof JJKDamageSources.JujutsuDamageSource source)) return;

            LivingEntity victim = event.getEntity();

            IJujutsuCapability cap = victim.getCapability(JujutsuCapabilityHandler.INSTANCE);

            if (cap == null) return;

            IAbilityData data = cap.getAbilityData();

            if (!data.hasToggled(JJKAbilities.DOMAIN_AMPLIFICATION.get())) return;

            Ability ability = source.getAbility();

            if (ability == null) return;

            if (ability.isTechnique()) {
                event.setAmount(event.getAmount() * (ability.getRequirements().contains(JJKAbilities.RCT1.get()) ? 0.75F : 0.25F));
            }
        }
    }
}