package radon.jujutsu_kaisen.data.sorcerer;


import net.minecraft.world.clock.WorldClocks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.*;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.players.NameAndId;
import net.minecraft.server.players.PlayerList;
import net.neoforged.neoforge.attachment.AttachmentHolder;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.MapItem;
import net.minecraft.world.level.entity.EntityTypeTest;
import net.minecraft.world.level.saveddata.maps.MapDecorationTypes;
import net.minecraft.world.level.saveddata.maps.MapItemSavedData;
import net.neoforged.neoforge.network.PacketDistributor;
import org.jetbrains.annotations.NotNull;
import radon.jujutsu_kaisen.JJKConstants;
import radon.jujutsu_kaisen.JujutsuKaisen;
import radon.jujutsu_kaisen.ability.Ability;
import radon.jujutsu_kaisen.ability.registry.JJKAbilities;
import radon.jujutsu_kaisen.binding_vow.JJKBindingVows;
import radon.jujutsu_kaisen.chant.ChantHandler;
import radon.jujutsu_kaisen.client.particle.ParticleColors;
import radon.jujutsu_kaisen.config.ConfigHolder;
import radon.jujutsu_kaisen.cursed_technique.CursedTechnique;
import radon.jujutsu_kaisen.cursed_technique.registry.JJKCursedTechniques;
import radon.jujutsu_kaisen.data.ability.IAbilityData;
import radon.jujutsu_kaisen.data.capability.IJujutsuCapability;
import radon.jujutsu_kaisen.data.capability.JujutsuCapabilityHandler;
import radon.jujutsu_kaisen.data.contract.IContractData;
import radon.jujutsu_kaisen.data.curse_manipulation.ICurseManipulationData;
import radon.jujutsu_kaisen.data.mimicry.IMimicryData;
import radon.jujutsu_kaisen.data.stat.ISkillData;
import radon.jujutsu_kaisen.data.stat.Skill;
import radon.jujutsu_kaisen.entity.domain.DomainExpansionEntity;
import radon.jujutsu_kaisen.entity.IDomain;
import radon.jujutsu_kaisen.entity.SimpleDomainEntity;
import radon.jujutsu_kaisen.item.cursed_tool.MimicryKatanaItem;
import radon.jujutsu_kaisen.item.registry.JJKDataComponentTypes;
import radon.jujutsu_kaisen.item.registry.JJKItems;
import radon.jujutsu_kaisen.network.packet.s2c.SyncSorcererDataS2CPacket;
import radon.jujutsu_kaisen.tags.JJKStructureTags;
import radon.jujutsu_kaisen.util.*;
import radon.jujutsu_kaisen.visual.ServerVisualHandler;

import javax.annotation.Nullable;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;

public class SorcererData implements ISorcererData {
    private static final Identifier ATTACK_DAMAGE_MODIFIER = Identifier.fromNamespaceAndPath(JujutsuKaisen.MOD_ID, "sorcerer/attack_damage");
    private static final Identifier ATTACK_SPEED_MODIFIER = Identifier.fromNamespaceAndPath(JujutsuKaisen.MOD_ID, "sorcerer/attack_speed");
    private static final Identifier MOVEMENT_SPEED_MODIFIER = Identifier.fromNamespaceAndPath(JujutsuKaisen.MOD_ID, "sorcerer/movement_speed");
    private static final Identifier HEALTH_MODIFIER = Identifier.fromNamespaceAndPath(JujutsuKaisen.MOD_ID, "sorcerer/health");
    private static final Identifier SCALE_MODIFIER = Identifier.fromNamespaceAndPath(JujutsuKaisen.MOD_ID, "sorcerer/scale");
    private static final int[] EMPTY_INT_ARRAY = new int[0];
    private final Set<Ability> unlocked;
    private final Set<CursedTechnique> additional;
    private final Set<Trait> traits;
    private final Set<SummonData> summons;
    private final LivingEntity owner;
    private boolean initialized;
    private int cursedEnergyColor;
    private int abilityPoints;
    private int skillPoints;
    @Nullable
    private CursedTechnique technique;
    @Nullable
    private CursedTechnique currentAdditional;
    private CursedEnergyNature nature;
    private float experience;
    private float current;
    private float output;
    private float energy;
    private float maxEnergy;
    private float extraEnergy;
    private JujutsuType type;
    private int burnout;
    private int brainDamage;
    private int brainDamageTimer;
    private long lastBlackFlashTime;
    private int fingers;

    public SorcererData(LivingEntity owner) {
        this.owner = owner;

        this.unlocked = new HashSet<>();
        this.additional = new HashSet<>();
        this.traits = EnumSet.noneOf(Trait.class);
        this.summons = new HashSet<>();

        this.nature = CursedEnergyNature.BASIC;

        this.type = JujutsuType.SORCERER;

        this.output = 1.0F;

        this.lastBlackFlashTime = -1;
    }

    private void updateSummons() {
        if (this.summons.isEmpty() || !(this.owner.level() instanceof ServerLevel level)) return;

        boolean dirty = false;

        Iterator<SummonData> iter = this.summons.iterator();

        while (iter.hasNext()) {
            SummonData data = iter.next();

            if (!level.areEntitiesLoaded(data.getChunkPos())) continue;

            Entity entity = level.getEntity(data.getIdentifier());

            if (entity == null || !entity.isAlive() || entity.isRemoved()) {
                dirty = true;
                iter.remove();
                continue;
            }
            data.setChunkPos(entity.chunkPosition().pack());
        }

        if (dirty && this.owner instanceof ServerPlayer player) {
            PacketDistributor.sendToPlayer(player, new SyncSorcererDataS2CPacket(this.serializeNBT(player.registryAccess())));
        }
    }

    private void updateBrainDamage() {
        if (this.brainDamage == 0) return;

        if (!this.owner.level().isClientSide() && (this.brainDamageTimer % 20 == 0 || !this.owner.hasEffect(MobEffects.NAUSEA))) {
            this.owner.addEffect(new MobEffectInstance(MobEffects.NAUSEA, 10 * 20, this.brainDamage - 1, false, false, false));
        }

        this.brainDamageTimer++;

        if (this.brainDamageTimer >= JJKConstants.DECREASE_BRAIN_DAMAGE_INTERVAL) {
            this.brainDamageTimer = 0;
            this.brainDamage--;

            this.output = this.getMaximumOutput();
        }
    }

    private void checkAdvancements(ServerPlayer player) {
        if (!this.traits.isEmpty()) {
            if (this.traits.contains(Trait.SIX_EYES)) PlayerUtil.giveAdvancement(player, "six_eyes");
            if (this.traits.contains(Trait.HEAVENLY_RESTRICTION_BODY) || this.traits.contains(Trait.HEAVENLY_RESTRICTION_SORCERY))
                PlayerUtil.giveAdvancement(player, "heavenly_restriction");
            if (this.traits.contains(Trait.VESSEL)) PlayerUtil.giveAdvancement(player, "vessel");
            if (this.traits.contains(Trait.PERFECT_BODY))
                PlayerUtil.giveAdvancement(player, "perfect_body");
        }
        if (this.unlocked.contains(JJKAbilities.RCT1.get()))
            PlayerUtil.giveAdvancement(player, "reverse_cursed_technique");
    }

    private void clearModifiers() {
        EntityUtil.removeModifier(this.owner, Attributes.ATTACK_DAMAGE, ATTACK_DAMAGE_MODIFIER);
        EntityUtil.removeModifier(this.owner, Attributes.ATTACK_SPEED, ATTACK_SPEED_MODIFIER);
        EntityUtil.removeModifier(this.owner, Attributes.MOVEMENT_SPEED, MOVEMENT_SPEED_MODIFIER);
        EntityUtil.removeModifier(this.owner, Attributes.MAX_HEALTH, HEALTH_MODIFIER);
        EntityUtil.removeModifier(this.owner, Attributes.SCALE, SCALE_MODIFIER);
    }

    @Override
    public void tick() {
        this.updateSummons();

        this.updateBrainDamage();

        if (this.owner instanceof ServerPlayer player) {
            if (!this.initialized) {
                this.initialized = true;
                this.generate(player);
                this.checkAdvancements(player);
            } else if (player.tickCount % 20 == 0) {
                this.checkAdvancements(player);
            }
        }

        if (this.burnout > 0) {
            this.burnout--;
        }

        float regen = ConfigHolder.SERVER.cursedEnergyRegenerationAmount.get().floatValue();
        if (regen > 0.0F) {
            this.energy = Math.min(this.getMaxEnergy(), this.energy + (regen * (this.owner instanceof Player player ? (player.getFoodData().getFoodLevel() / 20.0F) : 1.0F)));
        }

        if (!this.traits.isEmpty()) {
            // Applying attribute modifiers on server side (synced automatically by AttributeMap)
            if (!this.owner.level().isClientSide()) {
                if (this.traits.contains(Trait.HEAVENLY_RESTRICTION_BODY)) {
                    double damage = this.getBaseOutput() * 3.0D;
                    EntityUtil.applyModifier(this.owner, Attributes.ATTACK_DAMAGE, ATTACK_DAMAGE_MODIFIER, damage, AttributeModifier.Operation.ADD_VALUE);

                    double speed = this.getBaseOutput();
                    EntityUtil.applyModifier(this.owner, Attributes.ATTACK_SPEED, ATTACK_SPEED_MODIFIER, speed, AttributeModifier.Operation.ADD_VALUE);

                    double movement = this.getBaseOutput() * 0.05D;
                    EntityUtil.applyModifier(this.owner, Attributes.MOVEMENT_SPEED, MOVEMENT_SPEED_MODIFIER, Math.min(this.owner.getAttributeBaseValue(Attributes.MOVEMENT_SPEED) * 2, movement), AttributeModifier.Operation.ADD_VALUE);

                    if (this.owner.getHealth() < this.owner.getMaxHealth()) {
                        this.owner.heal(1.0F / 20);
                    }
                } else if (this.traits.contains(Trait.HEAVENLY_RESTRICTION_SORCERY)) {
                    EntityUtil.applyModifier(this.owner, Attributes.ATTACK_DAMAGE, ATTACK_DAMAGE_MODIFIER, 0.5D, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL);
                    EntityUtil.applyModifier(this.owner, Attributes.MOVEMENT_SPEED, MOVEMENT_SPEED_MODIFIER, 0.5D, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL);
                    EntityUtil.applyModifier(this.owner, Attributes.MAX_HEALTH, HEALTH_MODIFIER, -14, AttributeModifier.Operation.ADD_VALUE);
                }

                if (this.traits.contains(Trait.PERFECT_BODY)) {
                    EntityUtil.applyModifier(this.owner, Attributes.SCALE, SCALE_MODIFIER, 0.25F, AttributeModifier.Operation.ADD_MULTIPLIED_BASE);
                }
            }

            if ((this.owner.tickCount % 20 == 0 || !this.owner.hasEffect(MobEffects.NIGHT_VISION))
                    && this.traits.contains(Trait.SIX_EYES)
                    && !this.owner.getItemBySlot(EquipmentSlot.HEAD).is(JJKItems.BLINDFOLD.get())) {
                this.owner.addEffect(new MobEffectInstance(MobEffects.NIGHT_VISION, 220, 0, false, false, false));
            }
        }

        if (this.type == JujutsuType.CURSE) {
            if (this.owner instanceof Player player) {
                player.getFoodData().setFoodLevel(20);
            }
        }
    }

    @Override
    public boolean isInitialized() {
        return this.initialized;
    }

    @Override
    public void setInitialized(boolean initialized) {
        this.initialized = initialized;
    }

    @Override
    public int getCursedEnergyColor() {
        return this.cursedEnergyColor == 0 ? HelperMethods.getRGB24(ParticleColors.getCursedEnergyColor(this.type)) : this.cursedEnergyColor;
    }

    @Override
    public void setCursedEnergyColor(int color) {
        this.cursedEnergyColor = color;
        ServerVisualHandler.sync(this.owner);
    }

    @Override
    public float getMaximumOutput() {
        return Math.max(0.1F, 1.0F - ((float) this.brainDamage / JJKConstants.MAX_BRAIN_DAMAGE));
    }

    @Override
    public void increaseOutput() {
        this.output = Math.min(this.getMaximumOutput(), this.output + 0.1F);
    }

    @Override
    public void decreaseOutput() {
        this.output = Math.max(0.1F, this.output - 0.1F);
    }

    @Override
    public int getAbilityPoints() {
        return this.abilityPoints;
    }

    @Override
    public void setAbilityPoints(int points) {
        this.abilityPoints = points;
    }

    @Override
    public void addAbilityPoints(int points) {
        this.abilityPoints += points;
    }

    @Override
    public void useAbilityPoints(int count) {
        this.abilityPoints -= count;
    }

    @Override
    public int getSkillPoints() {
        return this.skillPoints;
    }

    @Override
    public void setSkillPoints(int points) {
        this.skillPoints = points;
    }

    @Override
    public void addSkillPoints(int points) {
        this.skillPoints += points;
    }

    @Override
    public void useSkillPoints(int count) {
        this.skillPoints -= count;
    }

    @Override
    public boolean isUnlocked(Ability ability) {
        return this.unlocked.contains(ability);
    }

    @Override
    public Set<Ability> getUnlocked() {
        return this.unlocked;
    }

    @Override
    public void unlock(Ability ability) {
        this.unlocked.add(ability);
    }

    @Override
    public void unlockAll(Set<Ability> abilities) {
        this.unlocked.addAll(abilities);
    }

    @Override
    public float getOutput() {
        return Math.min(this.getMaximumOutput(), this.output);
    }

    @Override
    public float getOutputBoost() {
        float multiplier = 0.0F;

        if (this.hasTrait(Trait.HEAVENLY_RESTRICTION_SORCERY)) multiplier += 0.5F;

        if (this.hasSummonOfClass(DomainExpansionEntity.class)) {
            multiplier += 1.2F;
        } else if (this.hasSummonOfClass(SimpleDomainEntity.class)) {
            multiplier += 1.2F;
        }

        if (this.isInZone()) multiplier += 1.2F;

        return multiplier;
    }

    @Override
    public float getAbilityOutput(Ability ability) {
        return this.getAbilityOutput() * ChantHandler.getOutput(this.owner, ability);
    }

    @Override
    public float getAbilityOutput() {
        return this.getBaseOutput() * this.getOutput() * (1.0F + this.getOutputBoost());
    }

    @Override
    public float getBaseOutput() {
        IJujutsuCapability cap = this.owner.getCapability(JujutsuCapabilityHandler.INSTANCE);

        if (cap == null) return 0.0F;

        ISkillData data = cap.getSkillData();

        int skill = data.getSkill(this.traits.contains(Trait.HEAVENLY_RESTRICTION_BODY) ? Skill.STRENGTH : Skill.OUTPUT);

        return 1.0F + (float) Math.log10(1.0D + skill);
    }

    @Override
    public float getExperience() {
        return this.experience;
    }

    @Override
    public void setExperience(float experience) {
        this.experience = experience;

        ServerVisualHandler.sync(this.owner);
    }

    @Override
    public boolean addExperience(float amount) {
        SorcererGrade previous = SorcererUtil.getGrade(this.experience);

        this.setExperience(this.experience + amount);

        this.current += amount;

        int abilityPoints = Math.round(this.current / ConfigHolder.SERVER.abilityPointInterval.get().floatValue());

        if (abilityPoints > 0) {
            this.abilityPoints += abilityPoints;

            if (!this.owner.level().isClientSide() && this.owner instanceof Player) {
                if (this.owner instanceof ServerPlayer recipient) recipient.sendSystemMessage(Component.translatable(String.format("chat.%s.ability_points", JujutsuKaisen.MOD_ID), abilityPoints));
            }
        }

        int skillPoints = Math.round(this.current / ConfigHolder.SERVER.skillPointInterval.get().floatValue());

        if (skillPoints > 0) {
            this.skillPoints += skillPoints;

            if (!this.owner.level().isClientSide() && this.owner instanceof Player) {
                if (this.owner instanceof ServerPlayer recipient) recipient.sendSystemMessage(Component.translatable(String.format("chat.%s.skill_points", JujutsuKaisen.MOD_ID), skillPoints));
            }
        }

        if (this.current > Math.max(ConfigHolder.SERVER.abilityPointInterval.get().floatValue(), ConfigHolder.SERVER.skillPointInterval.get().floatValue())) {
            this.current = 0.0F;
        }

        SorcererGrade current = SorcererUtil.getGrade(this.experience);

        if (!this.owner.level().isClientSide() && this.owner instanceof Player) {
            if (previous != current) {
                if (this.owner instanceof ServerPlayer recipient) recipient.sendSystemMessage(Component.translatable(String.format("chat.%s.rank_up", JujutsuKaisen.MOD_ID), current.getName()));
            }
        }
        return true;
    }

    @Override
    @Nullable
    public CursedTechnique getTechnique() {
        return this.technique;
    }

    @Override
    public void setTechnique(@Nullable CursedTechnique technique) {
        this.technique = technique;
        ServerVisualHandler.sync(this.owner);
    }

    private Set<CursedTechnique> getMimicryTechniques() {
        Set<CursedTechnique> techniques = new HashSet<>();

        List<ItemStack> stacks = new ArrayList<>();
        stacks.add(this.owner.getItemInHand(InteractionHand.MAIN_HAND));
        stacks.addAll(CuriosUtil.findSlots(this.owner, this.owner.getMainArm() == HumanoidArm.RIGHT ? "right_hand" : "left_hand"));
        stacks.removeIf(ItemStack::isEmpty);

        for (ItemStack stack : stacks) {
            if (!(stack.getItem() instanceof MimicryKatanaItem)) continue;

            CursedTechnique technique = stack.get(JJKDataComponentTypes.CURSED_TECHNIQUE);

            if (technique == null) continue;

            techniques.add(technique);
        }
        return techniques;
    }

    @Override
    public Set<CursedTechnique> getActiveTechniques() {
        IJujutsuCapability cap = this.owner.getCapability(JujutsuCapabilityHandler.INSTANCE);

        if (cap == null) return Set.of();

        IAbilityData abilityData = cap.getAbilityData();
        ICurseManipulationData curseManipulationData = cap.getCurseManipulationData();
        IMimicryData mimicryData = cap.getMimicryData();

        Set<CursedTechnique> techniques = new HashSet<>();

        if (this.technique != null) {
            techniques.add(this.technique);
        }

        if (this.currentAdditional != null) {
            techniques.add(this.currentAdditional);
        }

        if (abilityData.hasToggled(JJKAbilities.RIKA.get())) {
            CursedTechnique copied = mimicryData.getCurrentCopied();

            if (copied != null) {
                techniques.add(copied);
            }
        }

        CursedTechnique absorbed = curseManipulationData.getCurrentAbsorbed();

        if (absorbed != null) {
            techniques.add(absorbed);
        }
        techniques.addAll(this.getMimicryTechniques());

        return techniques;
    }

    @Override
    public Set<CursedTechnique> getTechniques() {
        IJujutsuCapability cap = this.owner.getCapability(JujutsuCapabilityHandler.INSTANCE);

        if (cap == null) return Set.of();

        ICurseManipulationData curseManipulationData = cap.getCurseManipulationData();
        IMimicryData mimicryData = cap.getMimicryData();

        Set<CursedTechnique> techniques = new HashSet<>();

        if (this.technique != null) {
            techniques.add(this.technique);
        }

        techniques.addAll(this.additional);
        techniques.addAll(mimicryData.getCopied());
        techniques.addAll(curseManipulationData.getAbsorbed());
        techniques.addAll(this.getMimicryTechniques());

        return techniques;
    }

    @Override
    public boolean hasTechnique(CursedTechnique technique) {
        return this.getTechniques().contains(technique);
    }

    @Override
    public boolean hasActiveTechnique(CursedTechnique technique) {
        return this.getActiveTechniques().contains(technique);
    }

    @Override
    public CursedEnergyNature getNature() {
        return this.nature;
    }

    @Override
    public void setNature(CursedEnergyNature nature) {
        this.nature = nature;
    }

    @Override
    public boolean hasTrait(Trait trait) {
        return this.traits.contains(trait);
    }

    @Override
    public void addTrait(Trait trait) {
        this.traits.add(trait);
        ServerVisualHandler.sync(this.owner);
    }

    @Override
    public void addTraits(List<Trait> traits) {
        this.traits.addAll(traits);
        ServerVisualHandler.sync(this.owner);
    }

    @Override
    public void removeTrait(Trait trait) {
        this.traits.remove(trait);
        ServerVisualHandler.sync(this.owner);
        this.clearModifiers();
    }

    @Override
    public Set<Trait> getTraits() {
        return this.traits;
    }

    @Override
    public void setTraits(Set<Trait> traits) {
        this.traits.clear();
        this.traits.addAll(traits);
        ServerVisualHandler.sync(this.owner);
        this.clearModifiers();
    }

    @Override
    public JujutsuType getType() {
        return this.type;
    }

    @Override
    public void setType(JujutsuType type) {
        this.type = type;
        ServerVisualHandler.sync(this.owner);
    }

    @Override
    public void increaseBrainDamage() {
        this.brainDamage = Math.min(JJKConstants.MAX_BRAIN_DAMAGE, this.brainDamage + 1);
    }

    @Override
    public int getBrainDamage() {
        return this.brainDamage;
    }

    @Override
    public void resetBrainDamage() {
        this.brainDamage = 0;
    }

    @Override
    public int getBurnout() {
        return this.burnout;
    }

    @Override
    public void setBurnout(int duration) {
        this.burnout = duration;
    }

    @Override
    public boolean hasBurnout() {
        return this.burnout > 0;
    }

    @Override
    public void resetBurnout() {
        this.burnout = 0;
    }

    @Override
    public float getEnergy() {
        if (this.traits.contains(Trait.HEAVENLY_RESTRICTION_BODY)) {
            return 0.0F;
        }
        return Math.min(this.getMaxEnergy(), this.energy);
    }

    @Override
    public void setEnergy(float energy) {
        this.energy = energy;
    }

    @Override
    public void addEnergy(float amount) {
        this.energy = Math.min(this.getMaxEnergy(), this.energy + amount);
        ServerVisualHandler.sync(this.owner);
    }

    @Override
    public float getMaxEnergy() {
        if (this.maxEnergy > 0.0F) return this.maxEnergy;

        IJujutsuCapability cap = this.owner.getCapability(JujutsuCapabilityHandler.INSTANCE);

        if (cap == null) return 0.0F;

        IContractData contractData = cap.getContractData();
        ISkillData skillData = cap.getSkillData();

        float amount = ConfigHolder.SERVER.cursedEnergyAmount.get().floatValue() * ((1.0F + (skillData.getSkill(Skill.ENERGY)) * 0.5F));

        amount += this.extraEnergy;

        if (contractData.hasBindingVow(JJKBindingVows.OVERTIME.get())) {
            long time = this.owner.level().clockManager().getInstance(this.owner.level().registryAccess().getOrThrow(WorldClocks.OVERWORLD)).totalTicks();
            boolean night = time >= 13000 && time < 24000;
            amount *= night ? 1.2F : 0.9F;
        }

        if (cap.getSorcererData().hasTrait(Trait.HEAVENLY_RESTRICTION_SORCERY)) amount *= 10.0F;

        return amount;
    }

    @Override
    public void setMaxEnergy(float maxEnergy) {
        this.maxEnergy = maxEnergy;
    }

    @Override
    public void useEnergy(float amount) {
        this.energy -= amount;
    }

    @Override
    public float getExtraEnergy() {
        return this.extraEnergy;
    }

    @Override
    public void addExtraEnergy(float amount) {
        this.extraEnergy += amount;
    }

    @Override
    public void resetExtraEnergy() {
        this.extraEnergy = 0.0F;
    }

    @Override
    public void onBlackFlash() {
        // Second black flash restores output
        if (this.isInZone()) {
            this.burnout = 0;
        }

        this.lastBlackFlashTime = this.owner.level().getGameTime();

        if (this.owner instanceof ServerPlayer player) {
            PlayerUtil.giveAdvancement(player, "black_flash");
        }
    }

    @Override
    public long getLastBlackFlashTime() {
        return this.lastBlackFlashTime;
    }

    @Override
    public void resetBlackFlash() {
        this.lastBlackFlashTime = -1;
    }

    @Override
    public boolean isInZone() {
        return this.lastBlackFlashTime != -1 && ((this.owner.level().getGameTime() - this.lastBlackFlashTime) / 20) < (5 * 60);
    }

    @Override
    public void addSummon(Entity entity) {
        this.summons.add(new SummonData(entity));
    }

    @Override
    public void removeSummon(Entity entity) {
        this.summons.removeIf(data -> data.getIdentifier().equals(entity.getUUID()));
    }

    @Override
    public List<Entity> getSummons() {
        if (!(this.owner.level() instanceof ServerLevel level)) return List.of();

        List<Entity> entities = new ArrayList<>();

        for (SummonData data : this.summons) {
            Entity entity = level.getEntity(data.getIdentifier());

            if (entity == null) continue;

            entities.add(entity);
        }
        return entities;
    }

    @Override
    public <T extends Entity> @Nullable T getSummonByClass(Class<T> clazz) {
        if (!(this.owner.level() instanceof ServerLevel level)) return null;

        EntityTypeTest<Entity, T> test = EntityTypeTest.forClass(clazz);

        for (SummonData data : this.summons) {
            Entity entity = level.getEntity(data.getIdentifier());

            if (entity == null) continue;

            T summon = test.tryCast(entity);

            if (summon != null) {
                return summon;
            }
        }
        return null;
    }

    @Override
    public <T extends Entity> List<T> getSummonsByClass(Class<T> clazz) {
        if (!(this.owner.level() instanceof ServerLevel level)) return List.of();

        List<T> entities = new ArrayList<>();

        EntityTypeTest<Entity, T> test = EntityTypeTest.forClass(clazz);

        for (SummonData data : this.summons) {
            Entity entity = level.getEntity(data.getIdentifier());

            if (entity == null) continue;

            T summon = test.tryCast(entity);

            if (summon != null) {
                entities.add(summon);
            }
        }
        return entities;
    }

    @Override
    public <T extends Entity> void unsummonByClass(Class<T> clazz) {
        if (!(this.owner.level() instanceof ServerLevel level)) return;

        EntityTypeTest<Entity, T> test = EntityTypeTest.forClass(clazz);

        Iterator<SummonData> iter = this.summons.iterator();

        while (iter.hasNext()) {
            SummonData data = iter.next();

            Entity entity = level.getEntity(data.getIdentifier());

            if (entity == null) continue;

            T summon = test.tryCast(entity);

            if (summon != null) {
                iter.remove();
                summon.discard();
            }
        }
    }

    @Override
    public <T extends Entity> void removeSummonByClass(Class<T> clazz) {
        if (!(this.owner.level() instanceof ServerLevel level)) return;

        EntityTypeTest<Entity, T> test = EntityTypeTest.forClass(clazz);

        Iterator<SummonData> iter = this.summons.iterator();

        while (iter.hasNext()) {
            SummonData data = iter.next();

            Entity entity = level.getEntity(data.getIdentifier());

            if (entity == null) continue;

            T summon = test.tryCast(entity);

            if (summon != null) {
                iter.remove();
            }
        }
    }

    @Override
    public <T extends Entity> boolean hasSummonOfClass(Class<T> clazz) {
        if (!(this.owner.level() instanceof ServerLevel level)) return false;

        EntityTypeTest<Entity, T> test = EntityTypeTest.forClass(clazz);

        for (SummonData data : this.summons) {
            Entity entity = level.getEntity(data.getIdentifier());

            if (entity == null) continue;

            T summon = test.tryCast(entity);

            if (summon != null) {
                return true;
            }
        }
        return false;
    }

    @Override
    public void generate(ServerPlayer owner) {
        this.initialized = true;

        this.technique = null;

        this.nature = CursedEnergyNature.BASIC;

        this.traits.remove(Trait.SIX_EYES);
        this.traits.remove(Trait.HEAVENLY_RESTRICTION_BODY);
        this.traits.remove(Trait.HEAVENLY_RESTRICTION_SORCERY);
        this.traits.remove(Trait.VESSEL);

        Set<CursedTechnique> taken = new HashSet<>();
        Set<Trait> traits = new HashSet<>();

        if (ConfigHolder.SERVER.uniqueTraits.get()) {
            this.readExistingSorcerers(owner, taken, traits);
        }

        if ((!ConfigHolder.SERVER.uniqueTraits.get() || !traits.contains(Trait.HEAVENLY_RESTRICTION_BODY)) &&
                HelperMethods.RANDOM.nextInt(ConfigHolder.SERVER.heavenlyRestrictionRarity.get()) == 0) {
            this.addTrait(Trait.HEAVENLY_RESTRICTION_BODY);
        } else {
            if ((!ConfigHolder.SERVER.uniqueTraits.get() || !traits.contains(Trait.HEAVENLY_RESTRICTION_SORCERY)) &&
                    HelperMethods.RANDOM.nextInt(ConfigHolder.SERVER.heavenlyRestrictionRarity.get()) == 0) {
                this.addTrait(Trait.HEAVENLY_RESTRICTION_SORCERY);
            }

            List<CursedTechnique> unlockable = ConfigHolder.SERVER.getUnlockableTechniques();

            if (ConfigHolder.SERVER.uniqueTechniques.get()) {
                unlockable.removeAll(taken);
            }
            this.technique = unlockable.get(HelperMethods.RANDOM.nextInt(unlockable.size()));

            if (HelperMethods.RANDOM.nextInt(ConfigHolder.SERVER.cursedEnergyNatureRarity.get()) == 0) {
                this.nature = HelperMethods.randomEnum(CursedEnergyNature.class, Set.of(CursedEnergyNature.BASIC));
                if (owner instanceof ServerPlayer recipient) recipient.sendSystemMessage(Component.translatable(String.format("chat.%s.nature", JujutsuKaisen.MOD_ID), this.nature.getName()));
            }
            this.type = HelperMethods.RANDOM.nextInt(ConfigHolder.SERVER.curseRarity.get()) == 0 ? JujutsuType.CURSE : JujutsuType.SORCERER;

            if ((!ConfigHolder.SERVER.uniqueTraits.get() || !traits.contains(Trait.VESSEL)) && this.type == JujutsuType.SORCERER &&
                    HelperMethods.RANDOM.nextInt(ConfigHolder.SERVER.vesselRarity.get()) == 0) {
                this.addTrait(Trait.VESSEL);
            }

            if ((!ConfigHolder.SERVER.uniqueTraits.get() || !traits.contains(Trait.SIX_EYES)) &&
                    HelperMethods.RANDOM.nextInt(ConfigHolder.SERVER.sixEyesRarity.get()) == 0) {
                this.addTrait(Trait.SIX_EYES);
            }

            if (this.technique != null) {
                if (owner instanceof ServerPlayer recipient) recipient.sendSystemMessage(Component.translatable(String.format("chat.%s.technique", JujutsuKaisen.MOD_ID), this.technique.getName()));
            }

            if (this.type == JujutsuType.CURSE) {
                if (owner instanceof ServerPlayer recipient) recipient.sendSystemMessage(Component.translatable(String.format("chat.%s.curse", JujutsuKaisen.MOD_ID)));
            } else {
                if (owner instanceof ServerPlayer recipient) recipient.sendSystemMessage(Component.translatable(String.format("chat.%s.sorcerer", JujutsuKaisen.MOD_ID)));
            }
        }
        this.energy = this.getMaxEnergy();

        ServerLevel level = ((ServerLevel) owner.level());
        BlockPos pos = level.findNearestMapStructure(JJKStructureTags.HAS_SORCERERS, owner.blockPosition(), 100, true);

        if (pos != null) {
            ItemStack stack = MapItem.create(owner.level(), pos.getX(), pos.getZ(), (byte) 2, true, true);
            MapItem.renderBiomePreviewMap(level, stack);
            MapItemSavedData.addTargetDecoration(stack, pos, "+", MapDecorationTypes.RED_X);

            stack.set(DataComponents.CUSTOM_NAME, Component.translatable(String.format("item.%s.headquarters_map", JujutsuKaisen.MOD_ID)));

            owner.addItem(stack);
        }
        PacketDistributor.sendToPlayer(owner, new SyncSorcererDataS2CPacket(this.serializeNBT(owner.registryAccess())));
    }

    @Override
    public int getFingers() {
        return this.fingers;
    }

    @Override
    public void setFingers(int count) {
        this.fingers = count;
    }

    @Override
    public void addFingers(int count) {
        this.fingers += count;
    }

    @Override
    public void addAdditional(CursedTechnique technique) {
        this.additional.add(technique);
    }

    @Override
    public void removeAdditional(CursedTechnique technique) {
        if (this.currentAdditional == technique) {
            this.currentAdditional = null;
            ServerVisualHandler.sync(this.owner);
        }
        this.additional.remove(technique);
    }

    @Override
    public boolean hasAdditional(CursedTechnique technique) {
        return this.additional.contains(technique);
    }

    @Override
    @Nullable
    public CursedTechnique getCurrentAdditional() {
        return this.currentAdditional;
    }

    @Override
    public void setCurrentAdditional(@Nullable CursedTechnique technique) {
        this.currentAdditional = this.currentAdditional == technique ? null : technique;
        ServerVisualHandler.sync(this.owner);
    }

    @Override
    public Set<CursedTechnique> getAdditional() {
        return this.additional;
    }

    private void readExistingSorcerers(ServerPlayer player, Set<CursedTechnique> taken, Set<Trait> traits) {
        PlayerList players = player.level().getServer().getPlayerList();
        Set<UUID> online = new HashSet<>();
        online.add(player.getUUID());

        for (ServerPlayer other : players.getPlayers()) {
            if (!online.add(other.getUUID())) continue;

            IJujutsuCapability capability = other.getCapability(JujutsuCapabilityHandler.INSTANCE);
            if (capability == null) continue;

            ISorcererData data = capability.getSorcererData();
            taken.addAll(data.getActiveTechniques());
            traits.addAll(data.getTraits());
        }

        Path directory = players.getPlayerIo().getPlayerDir().toPath();
        try (var files = Files.list(directory)) {
            for (Path file : files.toList()) {
                String filename = file.getFileName().toString();
                if (!filename.endsWith(".dat")) continue;

                UUID id;
                try {
                    id = UUID.fromString(filename.substring(0, filename.length() - 4));
                } catch (IllegalArgumentException ignored) {
                    continue;
                }
                if (online.contains(id)) continue;

                players.loadPlayerData(new NameAndId(id, id.toString())).ifPresent(saved -> {
                    CompoundTag attachment = saved.getCompoundOrEmpty(AttachmentHolder.ATTACHMENTS_NBT_KEY);
                    attachment.getCompound(JujutsuKaisen.MOD_ID + ":sorcerer").ifPresent(tag -> {
                        if (tag.contains("technique")) {
                            CursedTechnique main = JJKCursedTechniques.getValue(Identifier.parse(tag.getStringOr("technique", "")));
                            if (main != null) taken.add(main);
                        }
                        if (tag.contains("current_additional")) {
                            CursedTechnique currentAdd = JJKCursedTechniques.getValue(Identifier.parse(tag.getStringOr("current_additional", "")));
                            if (currentAdd != null) taken.add(currentAdd);
                        }
                        for (Tag entry : tag.getListOrEmpty("additional")) {
                            CursedTechnique add = JJKCursedTechniques.getValue(Identifier.parse(entry.asString().orElseThrow()));
                            if (add != null) taken.add(add);
                        }
                        for (int ordinal : tag.getIntArray("traits").orElse(EMPTY_INT_ARRAY)) {
                            traits.add(Trait.values()[ordinal]);
                        }
                    });
                });
            }
        } catch (IOException e) {
            throw new UncheckedIOException("Could not read JJK player data in " + directory, e);
        }
    }

    @Override
    public CompoundTag serializeNBT(HolderLookup.@NotNull Provider provider) {
        CompoundTag nbt = new CompoundTag();
        nbt.putBoolean("initialized", this.initialized);
        nbt.putInt("cursed_energy_color", this.cursedEnergyColor);
        nbt.putInt("ability_points", this.abilityPoints);
        nbt.putInt("skill_points", this.skillPoints);

        if (this.technique != null) {
            nbt.putString("technique", JJKCursedTechniques.getKey(this.technique).toString());
        }

        ListTag additionalTag = new ListTag();

        for (CursedTechnique technique : this.additional) {
            additionalTag.add(StringTag.valueOf(JJKCursedTechniques.getKey(technique).toString()));
        }
        nbt.put("additional", additionalTag);

        if (this.currentAdditional != null) {
            nbt.putString("current_additional", JJKCursedTechniques.getKey(this.currentAdditional).toString());
        }
        nbt.putInt("nature", this.nature.ordinal());
        nbt.putFloat("experience", this.experience);
        nbt.putFloat("current", this.current);
        nbt.putFloat("output", this.output);
        nbt.putFloat("energy", this.energy);
        nbt.putFloat("max_energy", this.maxEnergy);
        nbt.putFloat("extra_energy", this.extraEnergy);
        nbt.putInt("type", this.type.ordinal());
        nbt.putInt("burnout", this.burnout);
        nbt.putInt("brain_damage", this.brainDamage);
        nbt.putInt("brain_damage_timer", this.brainDamageTimer);
        nbt.putLong("last_black_flash_time", this.lastBlackFlashTime);
        nbt.putInt("fingers", this.fingers);

        ListTag unlockedTag = new ListTag();

        for (Ability ability : this.unlocked) {
            Identifier key = JJKAbilities.getKey(ability);

            if (key == null) continue;

            unlockedTag.add(StringTag.valueOf(key.toString()));
        }
        nbt.put("unlocked", unlockedTag);

        int[] traitOrdinals = new int[this.traits.size()];
        int traitIdx = 0;
        for (Trait trait : this.traits) {
            traitOrdinals[traitIdx++] = trait.ordinal();
        }
        nbt.putIntArray("traits", traitOrdinals);

        ListTag summonsTag = new ListTag();

        for (SummonData data : this.summons) {
            summonsTag.add(data.serializeNBT());
        }
        nbt.put("summons", summonsTag);

        return nbt;
    }

    @Override
    public void deserializeNBT(HolderLookup.@NotNull Provider provider, CompoundTag nbt) {
        this.initialized = nbt.getBooleanOr("initialized", false);

        this.cursedEnergyColor = nbt.getIntOr("cursed_energy_color", 0);

        this.abilityPoints = nbt.getIntOr("ability_points", 0);
        this.skillPoints = nbt.getIntOr("skill_points", 0);

        if (nbt.contains("technique")) {
            this.technique = JJKCursedTechniques.getValue(Identifier.parse(nbt.getStringOr("technique", "")));
        }

        for (Tag tag : nbt.getListOrEmpty("additional")) {
            this.additional.add(JJKCursedTechniques.getValue(Identifier.parse(tag.asString().orElseThrow())));
        }

        if (nbt.contains("current_additional")) {
            this.currentAdditional = JJKCursedTechniques.getValue(Identifier.parse(nbt.getStringOr("current_additional", "")));
        }
        this.nature = CursedEnergyNature.values()[nbt.getIntOr("nature", 0)];
        this.experience = nbt.getFloatOr("experience", 0.0F);
        this.current = nbt.getFloatOr("current", 0.0F);
        this.output = nbt.getFloatOr("output", 0.0F);
        this.energy = nbt.getFloatOr("energy", 0.0F);
        this.maxEnergy = nbt.getFloatOr("max_energy", 0.0F);
        this.extraEnergy = nbt.getFloatOr("extra_energy", 0.0F);
        this.type = JujutsuType.values()[nbt.getIntOr("type", 0)];
        this.burnout = nbt.getIntOr("burnout", 0);
        this.brainDamage = nbt.getIntOr("brain_damage", 0);
        this.brainDamageTimer = nbt.getIntOr("brain_damage_timer", 0);
        this.lastBlackFlashTime = nbt.getLongOr("last_black_flash_time", 0L);
        this.fingers = nbt.getIntOr("fingers", 0);

        this.unlocked.clear();

        for (Tag tag : nbt.getListOrEmpty("unlocked")) {
            this.unlocked.add(JJKAbilities.getValue(Identifier.parse(tag.asString().orElseThrow())));
        }

        this.traits.clear();

        for (int ordinal : nbt.getIntArray("traits").orElse(EMPTY_INT_ARRAY)) {
            this.traits.add(Trait.values()[ordinal]);
        }

        this.summons.clear();

        for (Tag tag : nbt.getListOrEmpty("summons")) {
            this.summons.add(new SummonData((CompoundTag) tag));
        }
    }
}
