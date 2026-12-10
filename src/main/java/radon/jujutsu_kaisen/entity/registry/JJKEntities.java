package radon.jujutsu_kaisen.entity.registry;


import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.SpawnPlacementTypes;
import net.minecraft.world.level.levelgen.Heightmap;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent;
import net.neoforged.neoforge.event.entity.RegisterSpawnPlacementsEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import radon.jujutsu_kaisen.JujutsuKaisen;
import radon.jujutsu_kaisen.entity.*;
import radon.jujutsu_kaisen.entity.curse.*;
import radon.jujutsu_kaisen.entity.domain.*;
import radon.jujutsu_kaisen.entity.domain.ClosedDomainExpansionEntity;
import radon.jujutsu_kaisen.entity.effect.*;
import radon.jujutsu_kaisen.entity.idle_transfiguration.PolymorphicSoulIsomerEntity;
import radon.jujutsu_kaisen.entity.idle_transfiguration.TransfiguredSoulLargeEntity;
import radon.jujutsu_kaisen.entity.idle_transfiguration.TransfiguredSoulNormalEntity;
import radon.jujutsu_kaisen.entity.idle_transfiguration.TransfiguredSoulSmallEntity;
import radon.jujutsu_kaisen.entity.projectile.*;
import radon.jujutsu_kaisen.entity.sorcerer.*;
import radon.jujutsu_kaisen.entity.ten_shadows.*;

@EventBusSubscriber(modid = JujutsuKaisen.MOD_ID)
public class JJKEntities {
    public static DeferredRegister<EntityType<?>> ENTITIES = DeferredRegister.create(Registries.ENTITY_TYPE, JujutsuKaisen.MOD_ID);

    public static DeferredHolder<EntityType<?>, EntityType<ClosedDomainExpansionEntity>> CLOSED_DOMAIN_EXPANSION = ENTITIES.register("closed_domain_expansion", id ->
            EntityType.Builder.<ClosedDomainExpansionEntity>of(ClosedDomainExpansionEntity::new, MobCategory.MISC)
                    .fireImmune()
                    .build(ResourceKey.create(Registries.ENTITY_TYPE, id)));
    public static DeferredHolder<EntityType<?>, EntityType<AuthenticMutualLoveEntity>> AUTHENTIC_MUTUAL_LOVE = ENTITIES.register("authentic_mutual_love", id ->
            EntityType.Builder.<AuthenticMutualLoveEntity>of(AuthenticMutualLoveEntity::new, MobCategory.MISC)
                    .fireImmune()
                    .build(ResourceKey.create(Registries.ENTITY_TYPE, id)));
    public static DeferredHolder<EntityType<?>, EntityType<MalevolentShrineEntity>> MALEVOLENT_SHRINE = ENTITIES.register("malevolent_shrine", id ->
            EntityType.Builder.<MalevolentShrineEntity>of(MalevolentShrineEntity::new, MobCategory.MISC)
                    .sized(8.4F, 9.6F)
                    .fireImmune()
                    .build(ResourceKey.create(Registries.ENTITY_TYPE, id)));

    public static DeferredHolder<EntityType<?>, EntityType<ChimeraShadowGardenEntity>> CHIMERA_SHADOW_GARDEN = ENTITIES.register("chimera_shadow_garden", id ->
            EntityType.Builder.<ChimeraShadowGardenEntity>of(ChimeraShadowGardenEntity::new, MobCategory.MISC)
                    .sized(3.0F, 4.0F)
                    .fireImmune()
                    .build(ResourceKey.create(Registries.ENTITY_TYPE, id)));

    public static DeferredHolder<EntityType<?>, EntityType<VeilEntity>> VEIL = ENTITIES.register("veil", id ->
            EntityType.Builder.<VeilEntity>of(VeilEntity::new, MobCategory.MISC)
                    .build(ResourceKey.create(Registries.ENTITY_TYPE, id)));

    public static DeferredHolder<EntityType<?>, EntityType<JogoEntity>> JOGO = ENTITIES.register("jogo", id ->
            EntityType.Builder.of(JogoEntity::new, MobCategory.CREATURE)
                    .sized(0.9F, 1.9F)
                    .build(ResourceKey.create(Registries.ENTITY_TYPE, id)));
    public static DeferredHolder<EntityType<?>, EntityType<JogoatEntity>> JOGOAT = ENTITIES.register("jogoat", id ->
            EntityType.Builder.of(JogoatEntity::new, MobCategory.CREATURE)
                    .sized(0.6F, 2.0F)
                    .build(ResourceKey.create(Registries.ENTITY_TYPE, id)));
    public static DeferredHolder<EntityType<?>, EntityType<DagonEntity>> DAGON = ENTITIES.register("dagon", id ->
            EntityType.Builder.of(DagonEntity::new, MobCategory.CREATURE)
                    .sized(1.4F, 3.0F)
                    .build(ResourceKey.create(Registries.ENTITY_TYPE, id)));
    public static DeferredHolder<EntityType<?>, EntityType<HanamiEntity>> HANAMI = ENTITIES.register("hanami", id ->
            EntityType.Builder.of(HanamiEntity::new, MobCategory.CREATURE)
                    .sized(1.4F, 3.0F)
                    .build(ResourceKey.create(Registries.ENTITY_TYPE, id)));

    public static DeferredHolder<EntityType<?>, EntityType<RugbyFieldCurseEntity>> RUGBY_FIELD_CURSE = ENTITIES.register("rugby_field_curse", id ->
            EntityType.Builder.of(RugbyFieldCurseEntity::new, MobCategory.CREATURE)
                    .sized(2.0F, 1.8F)
                    .build(ResourceKey.create(Registries.ENTITY_TYPE, id)));
    public static DeferredHolder<EntityType<?>, EntityType<FishCurseEntity>> FISH_CURSE = ENTITIES.register("fish_curse", id ->
            EntityType.Builder.<FishCurseEntity>of(FishCurseEntity::new, MobCategory.CREATURE)
                    .sized(0.5F, 0.5F)
                    .build(ResourceKey.create(Registries.ENTITY_TYPE, id)));
    public static DeferredHolder<EntityType<?>, EntityType<CyclopsCurseEntity>> CYCLOPS_CURSE = ENTITIES.register("cyclops_curse", id ->
            EntityType.Builder.of(CyclopsCurseEntity::new, MobCategory.CREATURE)
                    .sized(1.6F, 6.0F)
                    .build(ResourceKey.create(Registries.ENTITY_TYPE, id)));
    public static DeferredHolder<EntityType<?>, EntityType<KuchisakeOnnaEntity>> KUCHISAKE_ONNA = ENTITIES.register("kuchisake_onna", id ->
            EntityType.Builder.of(KuchisakeOnnaEntity::new, MobCategory.CREATURE)
                    .build(ResourceKey.create(Registries.ENTITY_TYPE, id)));
    public static DeferredHolder<EntityType<?>, EntityType<ZombaCurseEntity>> ZOMBA_CURSE = ENTITIES.register("zomba_curse", id ->
            EntityType.Builder.of(ZombaCurseEntity::new, MobCategory.CREATURE)
                    .sized(1.2F, 2.0F)
                    .build(ResourceKey.create(Registries.ENTITY_TYPE, id)));
    public static DeferredHolder<EntityType<?>, EntityType<WormCurseEntity>> WORM_CURSE = ENTITIES.register("worm_curse", id ->
            EntityType.Builder.of(WormCurseEntity::new, MobCategory.CREATURE)
                    .sized(1.1875F, 1.0F)
                    .build(ResourceKey.create(Registries.ENTITY_TYPE, id)));
    public static DeferredHolder<EntityType<?>, EntityType<FelineCurseEntity>> FELINE_CURSE = ENTITIES.register("feline_curse", id ->
            EntityType.Builder.<FelineCurseEntity>of(FelineCurseEntity::new, MobCategory.CREATURE)
                    .sized(1.6F, 1.8F)
                    .build(ResourceKey.create(Registries.ENTITY_TYPE, id)));
    public static DeferredHolder<EntityType<?>, EntityType<FuglyCurseEntity>> FUGLY_CURSE = ENTITIES.register("fugly_curse", id ->
            EntityType.Builder.of(FuglyCurseEntity::new, MobCategory.CREATURE)
                    .sized(1.6F, 2.4F)
                    .build(ResourceKey.create(Registries.ENTITY_TYPE, id)));
    public static DeferredHolder<EntityType<?>, EntityType<BirdCurseEntity>> BIRD_CURSE = ENTITIES.register("bird_curse", id ->
            EntityType.Builder.of(BirdCurseEntity::new, MobCategory.CREATURE)
                    .sized(1.0F, 1.0F)
                    .build(ResourceKey.create(Registries.ENTITY_TYPE, id)));
    public static DeferredHolder<EntityType<?>, EntityType<FingerBearerEntity>> FINGER_BEARER = ENTITIES.register("finger_bearer", id ->
            EntityType.Builder.of(FingerBearerEntity::new, MobCategory.CREATURE)
                    .sized(1.4F, 3.0F)
                    .build(ResourceKey.create(Registries.ENTITY_TYPE, id)));
    public static DeferredHolder<EntityType<?>, EntityType<RainbowDragonEntity>> RAINBOW_DRAGON = ENTITIES.register("rainbow_dragon", id ->
            EntityType.Builder.of(RainbowDragonEntity::new, MobCategory.CREATURE)
                    .sized(1.5F, 1.125F)
                    .build(ResourceKey.create(Registries.ENTITY_TYPE, id)));
    public static DeferredHolder<EntityType<?>, EntityType<DinoCurseEntity>> DINO_CURSE = ENTITIES.register("dino_curse", id ->
            EntityType.Builder.of(DinoCurseEntity::new, MobCategory.CREATURE)
                    .sized(4.0F, 3.6F)
                    .build(ResourceKey.create(Registries.ENTITY_TYPE, id)));
    public static DeferredHolder<EntityType<?>, EntityType<KoGuyEntity>> KO_GUY = ENTITIES.register("ko_guy", id ->
            EntityType.Builder.of(KoGuyEntity::new, MobCategory.CREATURE)
                    .sized(2.0F, 2.6F)
                    .build(ResourceKey.create(Registries.ENTITY_TYPE, id)));
    public static DeferredHolder<EntityType<?>, EntityType<AbsorbedPlayerEntity>> ABSORBED_PLAYER = ENTITIES.register("absorbed_player", id ->
            EntityType.Builder.of(AbsorbedPlayerEntity::new, MobCategory.MISC)
                    .build(ResourceKey.create(Registries.ENTITY_TYPE, id)));

    public static DeferredHolder<EntityType<?>, EntityType<SukunaEntity>> SUKUNA = ENTITIES.register("sukuna", id ->
            EntityType.Builder.<SukunaEntity>of(SukunaEntity::new, MobCategory.AMBIENT)
                    .build(ResourceKey.create(Registries.ENTITY_TYPE, id)));
    public static DeferredHolder<EntityType<?>, EntityType<HeianSukunaEntity>> HEIAN_SUKUNA = ENTITIES.register("heian_sukuna", id ->
            EntityType.Builder.<HeianSukunaEntity>of(HeianSukunaEntity::new, MobCategory.MISC)
                    .sized(1.0F, 2.9F)
                    .build(ResourceKey.create(Registries.ENTITY_TYPE, id)));

    public static DeferredHolder<EntityType<?>, EntityType<TojiFushiguroEntity>> TOJI_FUSHIGURO = ENTITIES.register("toji_fushiguro", id ->
            EntityType.Builder.of(TojiFushiguroEntity::new, MobCategory.AMBIENT)
                    .build(ResourceKey.create(Registries.ENTITY_TYPE, id)));
    public static DeferredHolder<EntityType<?>, EntityType<SatoruGojoEntity>> SATORU_GOJO = ENTITIES.register("satoru_gojo", id ->
            EntityType.Builder.of(SatoruGojoEntity::new, MobCategory.AMBIENT)
                    .build(ResourceKey.create(Registries.ENTITY_TYPE, id)));
    public static DeferredHolder<EntityType<?>, EntityType<YutaOkkotsuEntity>> YUTA_OKKOTSU = ENTITIES.register("yuta_okkotsu", id ->
            EntityType.Builder.of(YutaOkkotsuEntity::new, MobCategory.AMBIENT)
                    .build(ResourceKey.create(Registries.ENTITY_TYPE, id)));
    public static DeferredHolder<EntityType<?>, EntityType<MegumiFushiguroEntity>> MEGUMI_FUSHIGURO = ENTITIES.register("megumi_fushiguro", id ->
            EntityType.Builder.of(MegumiFushiguroEntity::new, MobCategory.AMBIENT)
                    .build(ResourceKey.create(Registries.ENTITY_TYPE, id)));
    public static DeferredHolder<EntityType<?>, EntityType<YujiItadoriEntity>> YUJI_ITADORI = ENTITIES.register("yuji_itadori", id ->
            EntityType.Builder.of(YujiItadoriEntity::new, MobCategory.AMBIENT)
                    .build(ResourceKey.create(Registries.ENTITY_TYPE, id)));
    public static DeferredHolder<EntityType<?>, EntityType<TogeInumakiEntity>> TOGE_INUMAKI = ENTITIES.register("toge_inumaki", id ->
            EntityType.Builder.of(TogeInumakiEntity::new, MobCategory.AMBIENT)
                    .build(ResourceKey.create(Registries.ENTITY_TYPE, id)));
    public static DeferredHolder<EntityType<?>, EntityType<SuguruGetoEntity>> SUGURU_GETO = ENTITIES.register("suguru_geto", id ->
            EntityType.Builder.of(SuguruGetoEntity::new, MobCategory.AMBIENT)
                    .build(ResourceKey.create(Registries.ENTITY_TYPE, id)));
    public static DeferredHolder<EntityType<?>, EntityType<NaoyaZeninEntity>> NAOYA_ZENIN = ENTITIES.register("naoya_zenin", id ->
            EntityType.Builder.of(NaoyaZeninEntity::new, MobCategory.AMBIENT)
                    .build(ResourceKey.create(Registries.ENTITY_TYPE, id)));
    public static DeferredHolder<EntityType<?>, EntityType<HajimeKashimoEntity>> HAJIME_KASHIMO = ENTITIES.register("hajime_kashimo", id ->
            EntityType.Builder.of(HajimeKashimoEntity::new, MobCategory.AMBIENT)
                    .build(ResourceKey.create(Registries.ENTITY_TYPE, id)));
    public static DeferredHolder<EntityType<?>, EntityType<MakiZeninEntity>> MAKI_ZENIN = ENTITIES.register("maki_zenin", id ->
            EntityType.Builder.of(MakiZeninEntity::new, MobCategory.AMBIENT)
                    .build(ResourceKey.create(Registries.ENTITY_TYPE, id)));
    public static DeferredHolder<EntityType<?>, EntityType<AoiTodoEntity>> AOI_TODO = ENTITIES.register("aoi_todo", id ->
            EntityType.Builder.of(AoiTodoEntity::new, MobCategory.AMBIENT)
                    .build(ResourceKey.create(Registries.ENTITY_TYPE, id)));
    public static DeferredHolder<EntityType<?>, EntityType<MiwaKasumiEntity>> MIWA_KASUMI = ENTITIES.register("miwa_kasumi", id ->
            EntityType.Builder.of(MiwaKasumiEntity::new, MobCategory.AMBIENT)
                    .build(ResourceKey.create(Registries.ENTITY_TYPE, id)));
    public static DeferredHolder<EntityType<?>, EntityType<WindowEntity>> WINDOW = ENTITIES.register("window", id ->
            EntityType.Builder.of(WindowEntity::new, MobCategory.AMBIENT)
                    .build(ResourceKey.create(Registries.ENTITY_TYPE, id)));


    public static DeferredHolder<EntityType<?>, EntityType<RikaEntity>> RIKA = ENTITIES.register("rika", id ->
            EntityType.Builder.<RikaEntity>of(RikaEntity::new, MobCategory.MISC)
                    .sized(1.4F, 3.4F)
                    .build(ResourceKey.create(Registries.ENTITY_TYPE, id)));

    public static DeferredHolder<EntityType<?>, EntityType<MahoragaEntity>> MAHORAGA = ENTITIES.register("mahoraga", id ->
            EntityType.Builder.<MahoragaEntity>of(MahoragaEntity::new, MobCategory.MISC)
                    .sized(1.4F, 5.6F)
                    .build(ResourceKey.create(Registries.ENTITY_TYPE, id)));
    public static DeferredHolder<EntityType<?>, EntityType<DivineDogWhiteEntity>> DIVINE_DOG_WHITE = ENTITIES.register("divine_dog_white", id ->
            EntityType.Builder.<DivineDogWhiteEntity>of(DivineDogWhiteEntity::new, MobCategory.MISC)
                    .sized(0.8F, 1.3F)
                    .build(ResourceKey.create(Registries.ENTITY_TYPE, id)));
    public static DeferredHolder<EntityType<?>, EntityType<DivineDogBlackEntity>> DIVINE_DOG_BLACK = ENTITIES.register("divine_dog_black", id ->
            EntityType.Builder.<DivineDogBlackEntity>of(DivineDogBlackEntity::new, MobCategory.MISC)
                    .sized(0.8F, 1.3F)
                    .build(ResourceKey.create(Registries.ENTITY_TYPE, id)));
    public static DeferredHolder<EntityType<?>, EntityType<DivineDogTotalityEntity>> DIVINE_DOG_TOTALITY = ENTITIES.register("divine_dog_totality", id ->
            EntityType.Builder.<DivineDogTotalityEntity>of(DivineDogTotalityEntity::new, MobCategory.MISC)
                    .sized(1.6F, 2.6F)
                    .build(ResourceKey.create(Registries.ENTITY_TYPE, id)));
    public static DeferredHolder<EntityType<?>, EntityType<ToadEntity>> TOAD = ENTITIES.register("toad", id ->
            EntityType.Builder.<ToadEntity>of(ToadEntity::new, MobCategory.MISC)
                    .sized(0.8F, 1.2F)
                    .build(ResourceKey.create(Registries.ENTITY_TYPE, id)));
    public static DeferredHolder<EntityType<?>, EntityType<ToadFusionEntity>> TOAD_FUSION = ENTITIES.register("toad_fusion", id ->
            EntityType.Builder.<ToadFusionEntity>of(ToadFusionEntity::new, MobCategory.MISC)
                    .sized(0.8F, 1.2F)
                    .build(ResourceKey.create(Registries.ENTITY_TYPE, id)));
    public static DeferredHolder<EntityType<?>, EntityType<ToadTongueProjectile>> TOAD_TONGUE = ENTITIES.register("toad_tongue", id ->
            EntityType.Builder.<ToadTongueProjectile>of(ToadTongueProjectile::new, MobCategory.MISC)
                    .sized(1.0F, 1.0F)
                    .build(ResourceKey.create(Registries.ENTITY_TYPE, id)));
    public static DeferredHolder<EntityType<?>, EntityType<RabbitEscapeEntity>> RABBIT_ESCAPE = ENTITIES.register("rabbit_escape", id ->
            EntityType.Builder.<RabbitEscapeEntity>of(RabbitEscapeEntity::new, MobCategory.MISC)
                    .sized(0.4F, 0.5F)
                    .build(ResourceKey.create(Registries.ENTITY_TYPE, id)));
    public static DeferredHolder<EntityType<?>, EntityType<NueEntity>> NUE = ENTITIES.register("nue", id ->
            EntityType.Builder.<NueEntity>of(NueEntity::new, MobCategory.MISC)
                    .sized(0.9F, 2.6F)
                    .build(ResourceKey.create(Registries.ENTITY_TYPE, id)));
    public static DeferredHolder<EntityType<?>, EntityType<NueTotalityEntity>> NUE_TOTALITY = ENTITIES.register("nue_totality", id ->
            EntityType.Builder.<NueTotalityEntity>of(NueTotalityEntity::new, MobCategory.MISC)
                    .sized(4.0F, 10.0F)
                    .build(ResourceKey.create(Registries.ENTITY_TYPE, id)));
    public static DeferredHolder<EntityType<?>, EntityType<GreatSerpentEntity>> GREAT_SERPENT = ENTITIES.register("great_serpent", id ->
            EntityType.Builder.<GreatSerpentEntity>of(GreatSerpentEntity::new, MobCategory.MISC)
                    .sized(1.4375F, 0.8125F)
                    .build(ResourceKey.create(Registries.ENTITY_TYPE, id)));
    public static DeferredHolder<EntityType<?>, EntityType<MaxElephantEntity>> MAX_ELEPHANT = ENTITIES.register("max_elephant", id ->
            EntityType.Builder.<MaxElephantEntity>of(MaxElephantEntity::new, MobCategory.MISC)
                    .sized(3.8F, 3.6F)
                    .build(ResourceKey.create(Registries.ENTITY_TYPE, id)));
    public static DeferredHolder<EntityType<?>, EntityType<TranquilDeerEntity>> TRANQUIL_DEER = ENTITIES.register("tranquil_deer", id ->
            EntityType.Builder.<TranquilDeerEntity>of(TranquilDeerEntity::new, MobCategory.MISC)
                    .sized(3.0F, 3.6F)
                    .build(ResourceKey.create(Registries.ENTITY_TYPE, id)));
    public static DeferredHolder<EntityType<?>, EntityType<PiercingBullEntity>> PIERCING_BULL = ENTITIES.register("piercing_bull", id ->
            EntityType.Builder.<PiercingBullEntity>of(PiercingBullEntity::new, MobCategory.MISC)
                    .sized(2.0F, 1.8F)
                    .build(ResourceKey.create(Registries.ENTITY_TYPE, id)));
    public static DeferredHolder<EntityType<?>, EntityType<AgitoEntity>> AGITO = ENTITIES.register("agito", id ->
            EntityType.Builder.<AgitoEntity>of(AgitoEntity::new, MobCategory.MISC)
                    .sized(1.6F, 4.0F)
                    .build(ResourceKey.create(Registries.ENTITY_TYPE, id)));

    public static DeferredHolder<EntityType<?>, EntityType<TransfiguredSoulSmallEntity>> TRANSFIGURED_SOUL_SMALL = ENTITIES.register("transfigured_soul_small", id ->
            EntityType.Builder.<TransfiguredSoulSmallEntity>of(TransfiguredSoulSmallEntity::new, MobCategory.MISC)
                    .sized(0.6F, 1.2F)
                    .build(ResourceKey.create(Registries.ENTITY_TYPE, id)));
    public static DeferredHolder<EntityType<?>, EntityType<TransfiguredSoulNormalEntity>> TRANSFIGURED_SOUL_NORMAL = ENTITIES.register("transfigured_soul_normal", id ->
            EntityType.Builder.<TransfiguredSoulNormalEntity>of(TransfiguredSoulNormalEntity::new, MobCategory.MISC)
                    .build(ResourceKey.create(Registries.ENTITY_TYPE, id)));
    public static DeferredHolder<EntityType<?>, EntityType<TransfiguredSoulLargeEntity>> TRANSFIGURED_SOUL_LARGE = ENTITIES.register("transfigured_soul_large", id ->
            EntityType.Builder.<TransfiguredSoulLargeEntity>of(TransfiguredSoulLargeEntity::new, MobCategory.MISC)
                    .sized(1.4F, 2.7F)
                    .build(ResourceKey.create(Registries.ENTITY_TYPE, id)));
    public static DeferredHolder<EntityType<?>, EntityType<PolymorphicSoulIsomerEntity>> POLYMORPHIC_SOUL_ISOMER = ENTITIES.register("polymorphic_soul_isomer", id ->
            EntityType.Builder.<PolymorphicSoulIsomerEntity>of(PolymorphicSoulIsomerEntity::new, MobCategory.MISC)
                    .build(ResourceKey.create(Registries.ENTITY_TYPE, id)));


    public static DeferredHolder<EntityType<?>, EntityType<SimpleDomainEntity>> SIMPLE_DOMAIN = ENTITIES.register("simple_domain", id ->
            EntityType.Builder.<SimpleDomainEntity>of(SimpleDomainEntity::new, MobCategory.MISC)
                    .sized(SimpleDomainEntity.RADIUS, SimpleDomainEntity.RADIUS)
                    .build(ResourceKey.create(Registries.ENTITY_TYPE, id)));
    public static DeferredHolder<EntityType<?>, EntityType<RedProjectile>> RED = ENTITIES.register("red", id ->
            EntityType.Builder.<RedProjectile>of(RedProjectile::new, MobCategory.MISC)
                    .sized(0.5F, 0.5F)
                    .build(ResourceKey.create(Registries.ENTITY_TYPE, id)));
    public static DeferredHolder<EntityType<?>, EntityType<BlueProjectile>> BLUE = ENTITIES.register("blue", id ->
            EntityType.Builder.<BlueProjectile>of(BlueProjectile::new, MobCategory.MISC)
                    .build(ResourceKey.create(Registries.ENTITY_TYPE, id)));
    public static DeferredHolder<EntityType<?>, EntityType<HollowPurpleProjectile>> HOLLOW_PURPLE = ENTITIES.register("hollow_purple", id ->
            EntityType.Builder.<HollowPurpleProjectile>of(HollowPurpleProjectile::new, MobCategory.MISC)
                    .build(ResourceKey.create(Registries.ENTITY_TYPE, id)));
    public static DeferredHolder<EntityType<?>, EntityType<HollowPurpleExplosion>> HOLLOW_PURPLE_EXPLOSION = ENTITIES.register("hollow_purple_explosion", id ->
            EntityType.Builder.<HollowPurpleExplosion>of(HollowPurpleExplosion::new, MobCategory.MISC)
                    .build(ResourceKey.create(Registries.ENTITY_TYPE, id)));
    public static DeferredHolder<EntityType<?>, EntityType<DismantleProjectile>> DISMANTLE = ENTITIES.register("dismantle", id ->
            EntityType.Builder.<DismantleProjectile>of(DismantleProjectile::new, MobCategory.MISC)
                    .sized(1.0F, 1.0F)
                    .build(ResourceKey.create(Registries.ENTITY_TYPE, id)));
    public static DeferredHolder<EntityType<?>, EntityType<BigDismantleProjectile>> BIG_DISMANTLE = ENTITIES.register("big_dismantle", id ->
            EntityType.Builder.<BigDismantleProjectile>of(BigDismantleProjectile::new, MobCategory.MISC)
                    .sized(1.0F, 1.0F)
                    .build(ResourceKey.create(Registries.ENTITY_TYPE, id)));
    public static DeferredHolder<EntityType<?>, EntityType<WorldSlashProjectile>> WORLD_SLASH = ENTITIES.register("world_slash", id ->
            EntityType.Builder.<WorldSlashProjectile>of(WorldSlashProjectile::new, MobCategory.MISC)
                    .sized(1.0F, 1.0F)
                    .build(ResourceKey.create(Registries.ENTITY_TYPE, id)));
    public static DeferredHolder<EntityType<?>, EntityType<FireArrowProjectile>> FIRE_ARROW = ENTITIES.register("fire_arrow", id ->
            EntityType.Builder.<FireArrowProjectile>of(FireArrowProjectile::new, MobCategory.MISC)
                    .sized(0.5F, 0.5F)
                    .build(ResourceKey.create(Registries.ENTITY_TYPE, id)));
    public static DeferredHolder<EntityType<?>, EntityType<PureLoveBeamEntity>> PURE_LOVE = ENTITIES.register("pure_love", id ->
            EntityType.Builder.<PureLoveBeamEntity>of(PureLoveBeamEntity::new, MobCategory.MISC)
                    .sized(0.5F, 0.5F)
                    .build(ResourceKey.create(Registries.ENTITY_TYPE, id)));
    public static DeferredHolder<EntityType<?>, EntityType<EmberInsectProjectile>> EMBER_INSECT = ENTITIES.register("ember_insect", id ->
            EntityType.Builder.<EmberInsectProjectile>of(EmberInsectProjectile::new, MobCategory.MISC)
                    .sized(0.1F, 0.1F)
                    .build(ResourceKey.create(Registries.ENTITY_TYPE, id)));
    public static DeferredHolder<EntityType<?>, EntityType<EmberInsectFlightEntity>> EMBER_INSECT_FLIGHT = ENTITIES.register("ember_insect_flight", id ->
            EntityType.Builder.<EmberInsectFlightEntity>of(EmberInsectFlightEntity::new, MobCategory.MISC)
                    .sized(1.0F, 0.2F)
                    .build(ResourceKey.create(Registries.ENTITY_TYPE, id)));
    public static DeferredHolder<EntityType<?>, EntityType<VolcanoEntity>> VOLCANO = ENTITIES.register("volcano", id ->
            EntityType.Builder.<VolcanoEntity>of(VolcanoEntity::new, MobCategory.MISC)
                    .sized(1.0F, 1.0F)
                    .build(ResourceKey.create(Registries.ENTITY_TYPE, id)));
    public static DeferredHolder<EntityType<?>, EntityType<MeteorEntity>> METEOR = ENTITIES.register("meteor", id ->
            EntityType.Builder.<MeteorEntity>of(MeteorEntity::new, MobCategory.MISC)
                    .build(ResourceKey.create(Registries.ENTITY_TYPE, id)));
    public static DeferredHolder<EntityType<?>, EntityType<ThrownChainProjectile>> THROWN_CHAIN = ENTITIES.register("throw_chain", id ->
            EntityType.Builder.<ThrownChainProjectile>of(ThrownChainProjectile::new, MobCategory.MISC)
                    .sized(0.5F, 0.5F)
                    .build(ResourceKey.create(Registries.ENTITY_TYPE, id)));
    public static DeferredHolder<EntityType<?>, EntityType<ScissorEntity>> SCISSOR = ENTITIES.register("scissor", id ->
            EntityType.Builder.<ScissorEntity>of(ScissorEntity::new, MobCategory.MISC)
                    .sized(1.0F, 1.0F)
                    .build(ResourceKey.create(Registries.ENTITY_TYPE, id)));
    public static DeferredHolder<EntityType<?>, EntityType<FireballProjectile>> FIREBALL = ENTITIES.register("fireball", id ->
            EntityType.Builder.<FireballProjectile>of(FireballProjectile::new, MobCategory.MISC)
                    .sized(0.5F, 0.5F)
                    .build(ResourceKey.create(Registries.ENTITY_TYPE, id)));
    public static DeferredHolder<EntityType<?>, EntityType<PiercingWaterEntity>> PIERCING_WATER = ENTITIES.register("piercing_water", id ->
            EntityType.Builder.<PiercingWaterEntity>of(PiercingWaterEntity::new, MobCategory.MISC)
                    .sized(0.5F, 0.5F)
                    .build(ResourceKey.create(Registries.ENTITY_TYPE, id)));
    public static DeferredHolder<EntityType<?>, EntityType<JujutsuLightningEntity>> JUJUTSU_LIGHTNING = ENTITIES.register("jujutsu_lightning", id ->
            EntityType.Builder.<JujutsuLightningEntity>of(JujutsuLightningEntity::new, MobCategory.MISC)
                    .build(ResourceKey.create(Registries.ENTITY_TYPE, id)));
    public static DeferredHolder<EntityType<?>, EntityType<SkyStrikeEntity>> SKY_STRIKE = ENTITIES.register("sky_strike", id ->
            EntityType.Builder.<SkyStrikeEntity>of(SkyStrikeEntity::new, MobCategory.MISC)
                    .sized(0.5F, 0.5F)
                    .build(ResourceKey.create(Registries.ENTITY_TYPE, id)));
    public static DeferredHolder<EntityType<?>, EntityType<MaximumUzumakiProjectile>> MAXIMUM_UZUMAKI = ENTITIES.register("maximum_uzumaki", id ->
            EntityType.Builder.<MaximumUzumakiProjectile>of(MaximumUzumakiProjectile::new, MobCategory.MISC)
                    .sized(2.0F, 2.0F)
                    .build(ResourceKey.create(Registries.ENTITY_TYPE, id)));
    public static DeferredHolder<EntityType<?>, EntityType<MiniUzumakiProjectile>> MINI_UZUMAKI = ENTITIES.register("mini_uzumaki", id ->
            EntityType.Builder.<MiniUzumakiProjectile>of(MiniUzumakiProjectile::new, MobCategory.MISC)
                    .sized(0.5F, 0.5F)
                    .build(ResourceKey.create(Registries.ENTITY_TYPE, id)));
    public static DeferredHolder<EntityType<?>, EntityType<WaterballEntity>> WATERBALL = ENTITIES.register("waterball", id ->
            EntityType.Builder.<WaterballEntity>of(WaterballEntity::new, MobCategory.MISC)
                    .sized(0.5F, 0.5F)
                    .build(ResourceKey.create(Registries.ENTITY_TYPE, id)));
    public static DeferredHolder<EntityType<?>, EntityType<EelShikigamiProjectile>> EEL_SHIKIGAMI = ENTITIES.register("eel_shikigami", id ->
            EntityType.Builder.<EelShikigamiProjectile>of(EelShikigamiProjectile::new, MobCategory.MISC)
                    .sized(1.0F, 1.0F)
                    .build(ResourceKey.create(Registries.ENTITY_TYPE, id)));
    public static DeferredHolder<EntityType<?>, EntityType<PiranhaShikigamiProjectile>> PIRANHA_SHIKIGAMI = ENTITIES.register("piranha_shikigami", id ->
            EntityType.Builder.<PiranhaShikigamiProjectile>of(PiranhaShikigamiProjectile::new, MobCategory.MISC)
                    .sized(0.5F, 0.5F)
                    .build(ResourceKey.create(Registries.ENTITY_TYPE, id)));
    public static DeferredHolder<EntityType<?>, EntityType<SharkShikigamiProjectile>> SHARK_SHIKIGAMI = ENTITIES.register("shark_shikigami", id ->
            EntityType.Builder.<SharkShikigamiProjectile>of(SharkShikigamiProjectile::new, MobCategory.MISC)
                    .sized(1.0F, 1.0F)
                    .build(ResourceKey.create(Registries.ENTITY_TYPE, id)));
    public static DeferredHolder<EntityType<?>, EntityType<WaterTorrentEntity>> WATER_TORRENT = ENTITIES.register("water_torrent", id ->
            EntityType.Builder.<WaterTorrentEntity>of(WaterTorrentEntity::new, MobCategory.MISC)
                    .sized(0.5F, 0.5F)
                    .build(ResourceKey.create(Registries.ENTITY_TYPE, id)));
    public static DeferredHolder<EntityType<?>, EntityType<ForestSpikeEntity>> FOREST_SPIKE = ENTITIES.register("forest_spike", id ->
            EntityType.Builder.<ForestSpikeEntity>of(ForestSpikeEntity::new, MobCategory.MISC)
                    .sized(1.0F, 1.0F)
                    .build(ResourceKey.create(Registries.ENTITY_TYPE, id)));
    public static DeferredHolder<EntityType<?>, EntityType<WoodSegmentEntity>> WOOD_SEGMENT = ENTITIES.register("wood_segment", id ->
            EntityType.Builder.<WoodSegmentEntity>of(WoodSegmentEntity::new, MobCategory.MISC)
                    .sized(0.5F, 0.5F)
                    .build(ResourceKey.create(Registries.ENTITY_TYPE, id)));
    public static DeferredHolder<EntityType<?>, EntityType<WoodShieldSegmentEntity>> WOOD_SHIELD_SEGMENT = ENTITIES.register("wood_shield_segment", id ->
            EntityType.Builder.<WoodShieldSegmentEntity>of(WoodShieldSegmentEntity::new, MobCategory.MISC)
                    .sized(0.5F, 0.5F)
                    .build(ResourceKey.create(Registries.ENTITY_TYPE, id)));
    public static DeferredHolder<EntityType<?>, EntityType<WoodShieldEntity>> WOOD_SHIELD = ENTITIES.register("wood_shield", id ->
            EntityType.Builder.<WoodShieldEntity>of(WoodShieldEntity::new, MobCategory.MISC)
                    .build(ResourceKey.create(Registries.ENTITY_TYPE, id)));
    public static DeferredHolder<EntityType<?>, EntityType<CursedBudProjectile>> CURSED_BUD = ENTITIES.register("cursed_bud", id ->
            EntityType.Builder.<CursedBudProjectile>of(CursedBudProjectile::new, MobCategory.MISC)
                    .sized(0.5F, 0.5F)
                    .build(ResourceKey.create(Registries.ENTITY_TYPE, id)));
    public static DeferredHolder<EntityType<?>, EntityType<ForestWaveEntity>> FOREST_WAVE = ENTITIES.register("forest_wave", id ->
            EntityType.Builder.<ForestWaveEntity>of(ForestWaveEntity::new, MobCategory.MISC)
                    .sized(0.5F, 0.5F)
                    .build(ResourceKey.create(Registries.ENTITY_TYPE, id)));
    public static DeferredHolder<EntityType<?>, EntityType<LavaRockProjectile>> LAVA_ROCK = ENTITIES.register("lava_rock", id ->
            EntityType.Builder.<LavaRockProjectile>of(LavaRockProjectile::new, MobCategory.MISC)
                    .sized(1.0F, 1.0F)
                    .build(ResourceKey.create(Registries.ENTITY_TYPE, id)));
    public static DeferredHolder<EntityType<?>, EntityType<LightningEntity>> LIGHTNING = ENTITIES.register("lightning", id ->
            EntityType.Builder.<LightningEntity>of(LightningEntity::new, MobCategory.MISC)
                    .sized(0.5F, 0.5F)
                    .build(ResourceKey.create(Registries.ENTITY_TYPE, id)));
    public static DeferredHolder<EntityType<?>, EntityType<ProjectionFrameEntity>> PROJECTION_FRAME = ENTITIES.register("projection_frame", id ->
            EntityType.Builder.<ProjectionFrameEntity>of(ProjectionFrameEntity::new, MobCategory.MISC)
                    .sized(1.0F, 1.0F)
                    .build(ResourceKey.create(Registries.ENTITY_TYPE, id)));
    public static DeferredHolder<EntityType<?>, EntityType<AirFrameEntity>> AIR_FRAME = ENTITIES.register("air_frame", id ->
            EntityType.Builder.<AirFrameEntity>of(AirFrameEntity::new, MobCategory.MISC)
                    .sized(1.0F, 1.0F)
                    .build(ResourceKey.create(Registries.ENTITY_TYPE, id)));
    public static DeferredHolder<EntityType<?>, EntityType<BlackFlashEntity>> BLACk_FLASH = ENTITIES.register("black_flash", id ->
            EntityType.Builder.<BlackFlashEntity>of(BlackFlashEntity::new, MobCategory.MISC)
                    .sized(0.5F, 0.5F)
                    .build(ResourceKey.create(Registries.ENTITY_TYPE, id)));
    public static DeferredHolder<EntityType<?>, EntityType<ForestRootsEntity>> FOREST_ROOTS = ENTITIES.register("forest_roots", id ->
            EntityType.Builder.<ForestRootsEntity>of(ForestRootsEntity::new, MobCategory.MISC)
                    .sized(1.0F, 1.0F)
                    .build(ResourceKey.create(Registries.ENTITY_TYPE, id)));
    public static DeferredHolder<EntityType<?>, EntityType<FilmGaugeProjectile>> FILM_GAUGE = ENTITIES.register("film_gauge", id ->
            EntityType.Builder.<FilmGaugeProjectile>of(FilmGaugeProjectile::new, MobCategory.MISC)
                    .sized(0.5F, 0.5F)
                    .build(ResourceKey.create(Registries.ENTITY_TYPE, id)));
    public static DeferredHolder<EntityType<?>, EntityType<TimeCellMoonPalaceEntity>> TIME_CELL_MOON_PALACE = ENTITIES.register("time_cell_moon_palace", id ->
            EntityType.Builder.<TimeCellMoonPalaceEntity>of(TimeCellMoonPalaceEntity::new, MobCategory.MISC)
                    .sized(1.9F, 2.4F)
                    .build(ResourceKey.create(Registries.ENTITY_TYPE, id)));
    public static DeferredHolder<EntityType<?>, EntityType<SelfEmbodimentOfPerfectionEntity>> SELF_EMBODIMENT_OF_PERFECTION = ENTITIES.register("self_embodiment_of_perfection", id ->
            EntityType.Builder.<SelfEmbodimentOfPerfectionEntity>of(SelfEmbodimentOfPerfectionEntity::new, MobCategory.MISC)
                    .sized(3.0F, 3.0F)
                    .build(ResourceKey.create(Registries.ENTITY_TYPE, id)));
    public static DeferredHolder<EntityType<?>, EntityType<DisasterPlantEntity>> DISASTER_PLANT = ENTITIES.register("disaster_plant", id ->
            EntityType.Builder.<DisasterPlantEntity>of(DisasterPlantEntity::new, MobCategory.MISC)
                    .sized(3.0F, 5.0F)
                    .build(ResourceKey.create(Registries.ENTITY_TYPE, id)));
    public static DeferredHolder<EntityType<?>, EntityType<WheelEntity>> WHEEL = ENTITIES.register("wheel", id ->
            EntityType.Builder.<WheelEntity>of(WheelEntity::new, MobCategory.MISC)
                    .sized(1.0F, 0.5F)
                    .build(ResourceKey.create(Registries.ENTITY_TYPE, id)));
    public static DeferredHolder<EntityType<?>, EntityType<NyoiStaffEntity>> NYOI_STAFF = ENTITIES.register("nyoi_staff", id ->
            EntityType.Builder.<NyoiStaffEntity>of(NyoiStaffEntity::new, MobCategory.MISC)
                    .sized(0.5F, 2.0F)
                    .build(ResourceKey.create(Registries.ENTITY_TYPE, id)));
    public static DeferredHolder<EntityType<?>, EntityType<MimicryKatanaEntity>> MIMICRY_KATANA = ENTITIES.register("mimicry_katana", id ->
            EntityType.Builder.<MimicryKatanaEntity>of(MimicryKatanaEntity::new, MobCategory.MISC)
                    .sized(0.5F, 2.0F)
                    .build(ResourceKey.create(Registries.ENTITY_TYPE, id)));
    public static DeferredHolder<EntityType<?>, EntityType<FireBeamEntity>> FIRE_BEAM = ENTITIES.register("fire_beam", id ->
            EntityType.Builder.<FireBeamEntity>of(FireBeamEntity::new, MobCategory.MISC)
                    .sized(0.5F, 0.5F)
                    .build(ResourceKey.create(Registries.ENTITY_TYPE, id)));
    public static DeferredHolder<EntityType<?>, EntityType<ForestDashEntity>> FOREST_DASH = ENTITIES.register("forest_dash", id ->
            EntityType.Builder.<ForestDashEntity>of(ForestDashEntity::new, MobCategory.MISC)
                    .sized(ForestDashEntity.SIZE, ForestDashEntity.SIZE)
                    .build(ResourceKey.create(Registries.ENTITY_TYPE, id)));
    public static DeferredHolder<EntityType<?>, EntityType<CursedEnergyImbuedItemProjectile>> CURSED_ENERGY_IMBUED_ITEM = ENTITIES.register("cursed_energy_imbued_item", id ->
            EntityType.Builder.<CursedEnergyImbuedItemProjectile>of(CursedEnergyImbuedItemProjectile::new, MobCategory.MISC)
                    .sized(0.25F, 0.25F)
                    .build(ResourceKey.create(Registries.ENTITY_TYPE, id)));
    public static DeferredHolder<EntityType<?>, EntityType<CursedEnergyBombEntity>> CURSED_ENERGY_BOMB = ENTITIES.register("cursed_energy_bomb", id ->
            EntityType.Builder.<CursedEnergyBombEntity>of(CursedEnergyBombEntity::new, MobCategory.MISC)
                    .sized(0.5F, 0.5F)
                    .build(ResourceKey.create(Registries.ENTITY_TYPE, id)));
    public static DeferredHolder<EntityType<?>, EntityType<CursedEnergyBlastEntity>> CURSED_ENERGY_BLAST = ENTITIES.register("cursed_energy_blast", id ->
            EntityType.Builder.<CursedEnergyBlastEntity>of(CursedEnergyBlastEntity::new, MobCategory.MISC)
                    .sized(1.0F, 1.0F)
                    .build(ResourceKey.create(Registries.ENTITY_TYPE, id)));
    public static DeferredHolder<EntityType<?>, EntityType<EelGrappleProjectile>> EEL_GRAPPLE = ENTITIES.register("eel_grapple", id ->
            EntityType.Builder.<EelGrappleProjectile>of(EelGrappleProjectile::new, MobCategory.MISC)
                    .sized(0.5F, 0.5F)
                    .build(ResourceKey.create(Registries.ENTITY_TYPE, id)));
    public static DeferredHolder<EntityType<?>, EntityType<TransfiguredSoulProjectile>> TRANSFIGURED_SOUL = ENTITIES.register("transfigured_soul", id ->
            EntityType.Builder.<TransfiguredSoulProjectile>of(TransfiguredSoulProjectile::new, MobCategory.MISC)
                    .sized(0.25F, 0.25F)
                    .build(ResourceKey.create(Registries.ENTITY_TYPE, id)));
    public static DeferredHolder<EntityType<?>, EntityType<ElectricBlastEntity>> ELECTRIC_BLAST = ENTITIES.register("electric_blast", id ->
            EntityType.Builder.<ElectricBlastEntity>of(ElectricBlastEntity::new, MobCategory.MISC)
                    .build(ResourceKey.create(Registries.ENTITY_TYPE, id)));
    public static DeferredHolder<EntityType<?>, EntityType<BodyRepelEntity>> BODY_REPEL = ENTITIES.register("body_repel", id ->
            EntityType.Builder.<BodyRepelEntity>of(BodyRepelEntity::new, MobCategory.MISC)
                    .sized(1.3125F, 1.375F)
                    .build(ResourceKey.create(Registries.ENTITY_TYPE, id)));
    public static DeferredHolder<EntityType<?>, EntityType<FerociousBodyRepelEntity>> FEROCIOUS_BODY_REPEL = ENTITIES.register("ferocious_body_repel", id ->
            EntityType.Builder.<FerociousBodyRepelEntity>of(FerociousBodyRepelEntity::new, MobCategory.MISC)
                    .sized(0.5F, 0.6F)
                    .build(ResourceKey.create(Registries.ENTITY_TYPE, id)));
    public static DeferredHolder<EntityType<?>, EntityType<SpiderwebEntity>> SPIDERWEB = ENTITIES.register("spiderweb", id ->
            EntityType.Builder.<SpiderwebEntity>of(SpiderwebEntity::new, MobCategory.MISC)
                    .build(ResourceKey.create(Registries.ENTITY_TYPE, id)));

    @SubscribeEvent
    public static void onSpawnPlacementsRegister(RegisterSpawnPlacementsEvent event) {
        event.register(TOJI_FUSHIGURO.get(), SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, Mob::checkMobSpawnRules, RegisterSpawnPlacementsEvent.Operation.REPLACE);
        event.register(SATORU_GOJO.get(), SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, Mob::checkMobSpawnRules, RegisterSpawnPlacementsEvent.Operation.REPLACE);
        event.register(MEGUMI_FUSHIGURO.get(), SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, Mob::checkMobSpawnRules, RegisterSpawnPlacementsEvent.Operation.REPLACE);
        event.register(YUTA_OKKOTSU.get(), SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, Mob::checkMobSpawnRules, RegisterSpawnPlacementsEvent.Operation.REPLACE);
        event.register(YUJI_ITADORI.get(), SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, Mob::checkMobSpawnRules, RegisterSpawnPlacementsEvent.Operation.REPLACE);
        event.register(TOGE_INUMAKI.get(), SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, Mob::checkMobSpawnRules, RegisterSpawnPlacementsEvent.Operation.REPLACE);
        event.register(SUGURU_GETO.get(), SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, Mob::checkMobSpawnRules, RegisterSpawnPlacementsEvent.Operation.REPLACE);
        event.register(NAOYA_ZENIN.get(), SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, Mob::checkMobSpawnRules, RegisterSpawnPlacementsEvent.Operation.REPLACE);
        event.register(HAJIME_KASHIMO.get(), SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, Mob::checkMobSpawnRules, RegisterSpawnPlacementsEvent.Operation.REPLACE);
        event.register(MAKI_ZENIN.get(), SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, Mob::checkMobSpawnRules, RegisterSpawnPlacementsEvent.Operation.REPLACE);
        event.register(AOI_TODO.get(), SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, Mob::checkMobSpawnRules, RegisterSpawnPlacementsEvent.Operation.REPLACE);
        event.register(MIWA_KASUMI.get(), SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, Mob::checkMobSpawnRules, RegisterSpawnPlacementsEvent.Operation.REPLACE);
        event.register(WINDOW.get(), SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, Mob::checkMobSpawnRules, RegisterSpawnPlacementsEvent.Operation.REPLACE);

        event.register(RUGBY_FIELD_CURSE.get(), SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, Mob::checkMobSpawnRules, RegisterSpawnPlacementsEvent.Operation.REPLACE);
        event.register(FISH_CURSE.get(), SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, Mob::checkMobSpawnRules, RegisterSpawnPlacementsEvent.Operation.REPLACE);
        event.register(CYCLOPS_CURSE.get(), SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, Mob::checkMobSpawnRules, RegisterSpawnPlacementsEvent.Operation.REPLACE);
        event.register(KUCHISAKE_ONNA.get(), SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, Mob::checkMobSpawnRules, RegisterSpawnPlacementsEvent.Operation.REPLACE);
        event.register(ZOMBA_CURSE.get(), SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, Mob::checkMobSpawnRules, RegisterSpawnPlacementsEvent.Operation.REPLACE);
        event.register(WORM_CURSE.get(), SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, Mob::checkMobSpawnRules, RegisterSpawnPlacementsEvent.Operation.REPLACE);
        event.register(FELINE_CURSE.get(), SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, Mob::checkMobSpawnRules, RegisterSpawnPlacementsEvent.Operation.REPLACE);
        event.register(FUGLY_CURSE.get(), SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, Mob::checkMobSpawnRules, RegisterSpawnPlacementsEvent.Operation.REPLACE);
        event.register(BIRD_CURSE.get(), SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, Mob::checkMobSpawnRules, RegisterSpawnPlacementsEvent.Operation.REPLACE);
        event.register(FINGER_BEARER.get(), SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, Mob::checkMobSpawnRules, RegisterSpawnPlacementsEvent.Operation.REPLACE);
        event.register(RAINBOW_DRAGON.get(), SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, Mob::checkMobSpawnRules, RegisterSpawnPlacementsEvent.Operation.REPLACE);
        event.register(DINO_CURSE.get(), SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, Mob::checkMobSpawnRules, RegisterSpawnPlacementsEvent.Operation.REPLACE);
        event.register(KO_GUY.get(), SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, Mob::checkMobSpawnRules, RegisterSpawnPlacementsEvent.Operation.REPLACE);
    }

    @SubscribeEvent
    public static void onCreateEntityAttributes(EntityAttributeCreationEvent event) {
        event.put(SUKUNA.get(), SorcererEntity.createAttributes().build());
        event.put(HEIAN_SUKUNA.get(), SorcererEntity.createAttributes().build());

        event.put(TOJI_FUSHIGURO.get(), SorcererEntity.createAttributes().build());
        event.put(SATORU_GOJO.get(), SorcererEntity.createAttributes().build());
        event.put(MEGUMI_FUSHIGURO.get(), SorcererEntity.createAttributes().build());
        event.put(YUTA_OKKOTSU.get(), SorcererEntity.createAttributes().build());
        event.put(YUJI_ITADORI.get(), SorcererEntity.createAttributes().build());
        event.put(TOGE_INUMAKI.get(), SorcererEntity.createAttributes().build());
        event.put(SUGURU_GETO.get(), SorcererEntity.createAttributes().build());
        event.put(NAOYA_ZENIN.get(), SorcererEntity.createAttributes().build());
        event.put(HAJIME_KASHIMO.get(), SorcererEntity.createAttributes().build());
        event.put(MAKI_ZENIN.get(), SorcererEntity.createAttributes().build());
        event.put(AOI_TODO.get(), SorcererEntity.createAttributes().build());
        event.put(MIWA_KASUMI.get(), SorcererEntity.createAttributes().build());
        event.put(WINDOW.get(), SorcererEntity.createAttributes().build());

        event.put(RIKA.get(), RikaEntity.createAttributes().build());

        event.put(MAHORAGA.get(), MahoragaEntity.createAttributes().build());
        event.put(DIVINE_DOG_WHITE.get(), DivineDogEntity.createAttributes().build());
        event.put(DIVINE_DOG_BLACK.get(), DivineDogEntity.createAttributes().build());
        event.put(DIVINE_DOG_TOTALITY.get(), DivineDogTotalityEntity.createAttributes().build());
        event.put(TOAD.get(), ToadEntity.createAttributes().build());
        event.put(TOAD_FUSION.get(), ToadFusionEntity.createAttributes().build());
        event.put(RABBIT_ESCAPE.get(), RabbitEscapeEntity.createAttributes().build());
        event.put(NUE.get(), NueEntity.createAttributes().build());
        event.put(NUE_TOTALITY.get(), NueTotalityEntity.createAttributes().build());
        event.put(GREAT_SERPENT.get(), GreatSerpentEntity.createAttributes().build());
        event.put(MAX_ELEPHANT.get(), MaxElephantEntity.createAttributes().build());
        event.put(TRANQUIL_DEER.get(), TranquilDeerEntity.createAttributes().build());
        event.put(PIERCING_BULL.get(), PiercingBullEntity.createAttributes().build());
        event.put(AGITO.get(), AgitoEntity.createAttributes().build());

        event.put(TRANSFIGURED_SOUL_SMALL.get(), TransfiguredSoulSmallEntity.createAttributes().build());
        event.put(TRANSFIGURED_SOUL_NORMAL.get(), SorcererEntity.createAttributes().build());
        event.put(TRANSFIGURED_SOUL_LARGE.get(), TransfiguredSoulLargeEntity.createAttributes().build());
        event.put(POLYMORPHIC_SOUL_ISOMER.get(), PolymorphicSoulIsomerEntity.createAttributes().build());

        event.put(JOGO.get(), SorcererEntity.createAttributes().build());
        event.put(JOGOAT.get(), SorcererEntity.createAttributes().build());
        event.put(DAGON.get(), SorcererEntity.createAttributes().build());
        event.put(HANAMI.get(), SorcererEntity.createAttributes().build());

        event.put(RUGBY_FIELD_CURSE.get(), SorcererEntity.createAttributes().build());
        event.put(FISH_CURSE.get(), FishCurseEntity.createAttributes().build());
        event.put(CYCLOPS_CURSE.get(), CyclopsCurseEntity.createAttributes().build());
        event.put(KUCHISAKE_ONNA.get(), KuchisakeOnnaEntity.createAttributes().build());
        event.put(ZOMBA_CURSE.get(), SorcererEntity.createAttributes().build());
        event.put(WORM_CURSE.get(), SorcererEntity.createAttributes().build());
        event.put(FELINE_CURSE.get(), FelineCurseEntity.createAttributes().build());
        event.put(FUGLY_CURSE.get(), SorcererEntity.createAttributes().build());
        event.put(BIRD_CURSE.get(), BirdCurseEntity.createAttributes().build());
        event.put(FINGER_BEARER.get(), SorcererEntity.createAttributes().build());
        event.put(RAINBOW_DRAGON.get(), RainbowDragonEntity.createAttributes().build());
        event.put(DINO_CURSE.get(), DinoCurseEntity.createAttributes().build());
        event.put(KO_GUY.get(), SorcererEntity.createAttributes().build());
        event.put(ABSORBED_PLAYER.get(), SorcererEntity.createAttributes().build());

        event.put(WOOD_SHIELD.get(), Mob.createMobAttributes().build());
    }
}
