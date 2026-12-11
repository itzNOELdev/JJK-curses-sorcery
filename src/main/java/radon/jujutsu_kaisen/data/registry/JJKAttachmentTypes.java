package radon.jujutsu_kaisen.data.registry;


import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;
import radon.jujutsu_kaisen.JujutsuKaisen;
import radon.jujutsu_kaisen.data.capability.IJujutsuCapability;
import radon.jujutsu_kaisen.data.capability.JujutsuCapability;
import radon.jujutsu_kaisen.data.ability.AbilityData;
import radon.jujutsu_kaisen.data.ability.IAbilityData;
import radon.jujutsu_kaisen.data.chant.ChantData;
import radon.jujutsu_kaisen.data.chant.IChantData;
import radon.jujutsu_kaisen.data.contract.ContractData;
import radon.jujutsu_kaisen.data.contract.IContractData;
import radon.jujutsu_kaisen.data.curse_manipulation.CurseManipulationData;
import radon.jujutsu_kaisen.data.curse_manipulation.ICurseManipulationData;
import radon.jujutsu_kaisen.data.cursed_speech.CursedSpeechData;
import radon.jujutsu_kaisen.data.cursed_speech.ICursedSpeechData;
import radon.jujutsu_kaisen.data.idle_transfiguration.IIdleTransfigurationData;
import radon.jujutsu_kaisen.data.idle_transfiguration.IdleTransfigurationData;
import radon.jujutsu_kaisen.data.mimicry.IMimicryData;
import radon.jujutsu_kaisen.data.mimicry.MimicryData;
import radon.jujutsu_kaisen.data.mission.entity.IMissionEntityData;
import radon.jujutsu_kaisen.data.mission.entity.MissionEntityData;
import radon.jujutsu_kaisen.data.mission.level.IMissionLevelData;
import radon.jujutsu_kaisen.data.mission.level.MissionLevelData;
import radon.jujutsu_kaisen.data.projection_sorcery.IProjectionSorceryData;
import radon.jujutsu_kaisen.data.projection_sorcery.ProjectionSorceryData;
import radon.jujutsu_kaisen.data.sorcerer.ISorcererData;
import radon.jujutsu_kaisen.data.sorcerer.SorcererData;
import radon.jujutsu_kaisen.data.stat.ISkillData;
import radon.jujutsu_kaisen.data.stat.SkillData;
import radon.jujutsu_kaisen.data.ten_shadows.ITenShadowsData;
import radon.jujutsu_kaisen.data.ten_shadows.TenShadowsData;

import java.util.function.Supplier;

public class JJKAttachmentTypes {
    public static final DeferredRegister<AttachmentType<?>> ATTACHMENT_TYPES = DeferredRegister.create(NeoForgeRegistries.ATTACHMENT_TYPES, JujutsuKaisen.MOD_ID);

    public static final Supplier<AttachmentType<ISorcererData>> SORCERER = ATTACHMENT_TYPES.register("sorcerer",
            AttachmentType.<ISorcererData>serializable(holder -> new SorcererData((LivingEntity) holder)).copyOnDeath()::build);
    public static final Supplier<AttachmentType<IAbilityData>> ABILITY = ATTACHMENT_TYPES.register("ability",
            AttachmentType.<IAbilityData>serializable(holder -> new AbilityData((LivingEntity) holder)).copyOnDeath()::build);
    public static final Supplier<AttachmentType<IChantData>> CHANT = ATTACHMENT_TYPES.register("chant",
            AttachmentType.<IChantData>serializable(holder -> new ChantData()).copyOnDeath()::build);
    public static final Supplier<AttachmentType<IContractData>> CONTRACT = ATTACHMENT_TYPES.register("contract",
            AttachmentType.<IContractData>serializable(holder -> new ContractData()).copyOnDeath()::build);
    public static final Supplier<AttachmentType<ITenShadowsData>> TEN_SHADOWS = ATTACHMENT_TYPES.register("ten_shadows",
            AttachmentType.<ITenShadowsData>serializable(holder -> new TenShadowsData((LivingEntity) holder)).copyOnDeath()::build);
    public static final Supplier<AttachmentType<ICurseManipulationData>> CURSE_MANIPULATION = ATTACHMENT_TYPES.register("curse_manipulation",
            AttachmentType.<ICurseManipulationData>serializable(holder -> new CurseManipulationData((LivingEntity) holder)).copyOnDeath()::build);
    public static final Supplier<AttachmentType<IProjectionSorceryData>> PROJECTION_SORCERY = ATTACHMENT_TYPES.register("projection_sorcery",
            AttachmentType.<IProjectionSorceryData>serializable(holder -> new ProjectionSorceryData((LivingEntity) holder)).copyOnDeath()::build);
    public static final Supplier<AttachmentType<IIdleTransfigurationData>> IDLE_TRANSFIGURATION = ATTACHMENT_TYPES.register("idle_transfiguration",
            AttachmentType.<IIdleTransfigurationData>serializable(IdleTransfigurationData::new).copyOnDeath()::build);
    public static final Supplier<AttachmentType<IMimicryData>> MIMICRY = ATTACHMENT_TYPES.register("mimicry",
            AttachmentType.<IMimicryData>serializable(holder -> new MimicryData((LivingEntity) holder)).copyOnDeath()::build);
    public static final Supplier<AttachmentType<ICursedSpeechData>> CURSED_SPEECH = ATTACHMENT_TYPES.register("cursed_speech",
            AttachmentType.<ICursedSpeechData>serializable(holder -> new CursedSpeechData()).copyOnDeath()::build);
    public static final Supplier<AttachmentType<ISkillData>> SKILL = ATTACHMENT_TYPES.register("skill",
            AttachmentType.<ISkillData>serializable(holder -> new SkillData()).copyOnDeath()::build);

    public static final Supplier<AttachmentType<IMissionLevelData>> MISSION_LEVEL = ATTACHMENT_TYPES.register("mission_level",
            AttachmentType.<IMissionLevelData>serializable(holder -> new MissionLevelData((Level) holder))::build);
    public static final Supplier<AttachmentType<IMissionEntityData>> MISSION_ENTITY = ATTACHMENT_TYPES.register("mission_entity",
            AttachmentType.<IMissionEntityData>serializable(holder -> new MissionEntityData((LivingEntity) holder)).copyOnDeath()::build);

    // Game time before which Malevolent Shrine will not start another cleave on the holder. Transient so an interrupted
    // cleave (owner died or unloaded before its delayed damage ran) can never leave an entity permanently immune.
    public static final Supplier<AttachmentType<Long>> CLEAVED = ATTACHMENT_TYPES.register("cleaved",
            AttachmentType.builder(holder -> 0L)::build);

    public static final Supplier<AttachmentType<IJujutsuCapability>> CAPABILITY = ATTACHMENT_TYPES.register("capability",
            AttachmentType.builder(holder -> (IJujutsuCapability) new JujutsuCapability((LivingEntity) holder))::build);
}
