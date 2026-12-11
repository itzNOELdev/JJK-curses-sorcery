package radon.jujutsu_kaisen;

import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.FunctionGameTestInstance;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.gametest.framework.TestData;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.ProblemReporter;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BarrelBlockEntity;
import net.minecraft.world.level.storage.TagValueOutput;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.RegisterGameTestsEvent;
import net.neoforged.neoforge.registries.RegisterEvent;
import radon.jujutsu_kaisen.ability.Ability;
import radon.jujutsu_kaisen.ability.AbilityHandler;
import radon.jujutsu_kaisen.ability.registry.JJKAbilities;
import radon.jujutsu_kaisen.ability.shrine.Cleave;
import radon.jujutsu_kaisen.ability.shrine.MalevolentShrine;
import radon.jujutsu_kaisen.block.JJKBlocks;
import radon.jujutsu_kaisen.block.entity.DomainBlockEntity;
import radon.jujutsu_kaisen.config.ConfigHolder;
import radon.jujutsu_kaisen.cursed_technique.registry.JJKCursedTechniques;
import radon.jujutsu_kaisen.damage.JJKDamageSources;
import radon.jujutsu_kaisen.data.ability.IAbilityData;
import radon.jujutsu_kaisen.data.capability.IJujutsuCapability;
import radon.jujutsu_kaisen.data.capability.JujutsuCapabilityHandler;
import radon.jujutsu_kaisen.data.registry.JJKAttachmentTypes;
import radon.jujutsu_kaisen.data.sorcerer.ISorcererData;
import radon.jujutsu_kaisen.data.stat.Skill;
import radon.jujutsu_kaisen.entity.VeilEntity;
import radon.jujutsu_kaisen.item.veil.modifier.GriefingModifier;
import radon.jujutsu_kaisen.item.veil.modifier.Modifier;
import radon.jujutsu_kaisen.entity.domain.ClosedDomainExpansionEntity;
import radon.jujutsu_kaisen.entity.domain.MalevolentShrineEntity;
import radon.jujutsu_kaisen.entity.domain.OpenDomainExpansionEntity;
import radon.jujutsu_kaisen.entity.registry.JJKEntities;

import java.util.List;
import java.util.Map;
import java.util.function.Consumer;

@EventBusSubscriber(modid = JujutsuKaisen.MOD_ID)
public class PerfRegressionTests {
    private static final Map<String, Consumer<GameTestHelper>> TESTS = Map.of(
            "ability_list_cost_and_technique_switch", PerfRegressionTests::abilityListCostAndTechniqueSwitch,
            "capability_consistency_and_round_trip", PerfRegressionTests::capabilityConsistencyAndRoundTrip,
            "closed_domain_restores_terrain_and_barrel", PerfRegressionTests::closedDomainRestoresTerrainAndBarrel,
            "open_domain_hits_domain_blocks_and_respects_veil", PerfRegressionTests::openDomainHitsDomainBlocksAndRespectsVeil,
            "veil_completes_and_restores_blocks", PerfRegressionTests::veilCompletesAndRestoresBlocks,
            "explosion_handler_destroys_uncovered_stone", PerfRegressionTests::explosionHandlerDestroysUncoveredStone,
            "sukuna_without_vessel_type_saves", PerfRegressionTests::sukunaWithoutVesselTypeSaves,
            "malevolent_shrine_recleaves_after_blocked_hit", PerfRegressionTests::malevolentShrineRecleavesAfterBlockedHit
    );

    @SubscribeEvent
    public static void registerFunctions(RegisterEvent event) {
        event.register(Registries.TEST_FUNCTION, registry ->
                TESTS.forEach((name, test) -> registry.register(id(name), test)));
    }

    @SubscribeEvent
    public static void registerTests(RegisterGameTestsEvent event) {
        var defaultEnv = event.registerEnvironment(id("perf_regression"));
        TESTS.forEach((name, test) -> {
            // Isolate spatial tests into distinct environments so overlapping domains,
            // veils, and explosions do not interfere when GameTestRunner packs cells together.
            var env = switch (name) {
                case "closed_domain_restores_terrain_and_barrel" -> event.registerEnvironment(id("perf_regression_closed"));
                case "open_domain_hits_domain_blocks_and_respects_veil" -> event.registerEnvironment(id("perf_regression_open"));
                case "veil_completes_and_restores_blocks" -> event.registerEnvironment(id("perf_regression_veil"));
                case "explosion_handler_destroys_uncovered_stone" -> event.registerEnvironment(id("perf_regression_explosion"));
                default -> defaultEnv;
            };
            var data = new TestData<>(env, id("migration_smoke"), 200, 0, true);
            event.registerTest(id(name), new FunctionGameTestInstance(
                    ResourceKey.create(Registries.TEST_FUNCTION, id(name)), data));
        });
    }

    private static Identifier id(String path) {
        return Identifier.fromNamespaceAndPath(JujutsuKaisen.MOD_ID, path);
    }

    public static void abilityListCostAndTechniqueSwitch(GameTestHelper helper) {
        LivingEntity sorcerer = helper.spawnWithNoFreeWill(JJKEntities.SATORU_GOJO.get(), 1, 2, 1);
        IJujutsuCapability cap = sorcerer.getCapability(JujutsuCapabilityHandler.INSTANCE);
        helper.assertTrue(cap != null, "Sorcerer has JujutsuCapability");

        ISorcererData data = cap.getSorcererData();
        data.setEnergy(5000.0F);
        data.setTechnique(JJKCursedTechniques.SHRINE.get());
        data.unlock(JJKAbilities.DISMANTLE.get());
        data.unlock(JJKAbilities.MALEVOLENT_SHRINE.get());

        List<Ability> shrineAbilities = JJKAbilities.getAbilities(sorcerer);
        helper.assertTrue(shrineAbilities.contains(JJKAbilities.DISMANTLE.get()), "Shrine exposes Dismantle");
        helper.assertTrue(shrineAbilities.contains(JJKAbilities.MALEVOLENT_SHRINE.get()), "Shrine exposes Malevolent Shrine");

        float cost = JJKAbilities.DISMANTLE.get().getRealCost(sorcerer);
        helper.assertTrue(cost > 0.0F && Math.abs(cost - (Math.round(cost * 100.0F) / 100.0F)) < 1.0E-4F,
                "Ability real cost is positive and rounded to 2 decimals");

        data.setTechnique(JJKCursedTechniques.LIMITLESS.get());
        data.unlock(JJKAbilities.INFINITY.get());
        List<Ability> limitlessAbilities = JJKAbilities.getAbilities(sorcerer);
        helper.assertTrue(limitlessAbilities.contains(JJKAbilities.INFINITY.get()), "Limitless exposes Infinity");
        helper.assertTrue(!limitlessAbilities.contains(JJKAbilities.DISMANTLE.get()), "Switched technique removes Dismantle");
        helper.succeed();
    }

    public static void capabilityConsistencyAndRoundTrip(GameTestHelper helper) {
        var level = helper.getLevel();
        var player = helper.makeMockPlayer(GameType.SURVIVAL);
        IJujutsuCapability capA = player.getCapability(JujutsuCapabilityHandler.INSTANCE);
        IJujutsuCapability capB = player.getCapability(JujutsuCapabilityHandler.INSTANCE);
        helper.assertTrue(capA != null && capB != null, "Player exposes capability consistently");

        ISorcererData sorcerer = capA.getSorcererData();
        sorcerer.setTechnique(JJKCursedTechniques.SHRINE.get());
        sorcerer.setExperience(1234.0F);
        sorcerer.setEnergy(45.5F);
        sorcerer.unlock(JJKAbilities.DISMANTLE.get());

        IAbilityData abilityData = capB.getAbilityData();
        abilityData.addCooldown(JJKAbilities.DISMANTLE.get());
        helper.assertTrue(capB.getSorcererData().getTechnique() == JJKCursedTechniques.SHRINE.get(),
                "Subsequent capability reads reflect technique state");
        helper.assertTrue(Math.abs(capB.getSorcererData().getEnergy() - 45.5F) < 0.01F,
                "Subsequent capability reads reflect energy state");

        var serializedSorcerer = capA.getSorcererData().serializeNBT(level.registryAccess());
        var serializedAbility = capA.getAbilityData().serializeNBT(level.registryAccess());
        var target = helper.makeMockPlayer(GameType.SURVIVAL);
        IJujutsuCapability targetCap = target.getCapability(JujutsuCapabilityHandler.INSTANCE);
        helper.assertTrue(targetCap != null, "Target player exposes capability");
        targetCap.getSorcererData().deserializeNBT(level.registryAccess(), serializedSorcerer);
        targetCap.getAbilityData().deserializeNBT(level.registryAccess(), serializedAbility);
        helper.assertTrue(targetCap.getSorcererData().getTechnique() == JJKCursedTechniques.SHRINE.get(),
                "Deserialized capability preserves technique");
        helper.assertTrue(targetCap.getSorcererData().isUnlocked(JJKAbilities.DISMANTLE.get()),
                "Deserialized capability preserves unlocks");
        helper.succeed();
    }

    public static void closedDomainRestoresTerrainAndBarrel(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        int prevRadius = ConfigHolder.SERVER.domainRadius.getAsInt();
        BlockPos localBarrel = new BlockPos(3, 5, 3);
        BlockPos barrelPos = helper.absolutePos(localBarrel);
        BlockPos localStone = new BlockPos(4, 5, 3);
        helper.setBlock(localBarrel, Blocks.BARREL);
        helper.setBlock(localStone, Blocks.STONE);
        BarrelBlockEntity barrel = (BarrelBlockEntity) level.getBlockEntity(barrelPos);
        barrel.setItem(0, new ItemStack(Items.EMERALD, 3));

        LivingEntity owner = helper.spawnWithNoFreeWill(JJKEntities.SATORU_GOJO.get(), 3, 6, 3);
        IJujutsuCapability cap = owner.getCapability(JujutsuCapabilityHandler.INSTANCE);
        cap.getSorcererData().setEnergy(10000.0F);
        cap.getSorcererData().setTechnique(JJKCursedTechniques.LIMITLESS.get());
        cap.getSorcererData().unlock(JJKAbilities.UNLIMITED_VOID.get());

        ClosedDomainExpansionEntity domain;
        try {
            ConfigHolder.SERVER.domainRadius.set(12);
            AbilityHandler.trigger(owner, JJKAbilities.UNLIMITED_VOID.get(), true);
            domain = cap.getSorcererData().getSummonByClass(ClosedDomainExpansionEntity.class);
            helper.assertTrue(domain != null, "Owner summoned closed domain");
            domain.snapTo(barrelPos.getX() + 0.5, barrelPos.getY() - 12.0, barrelPos.getZ() + 0.5, 0.0F, 0.0F);
        } finally {
            ConfigHolder.SERVER.domainRadius.set(prevRadius);
        }

        // Wait for barrier construction (center delay = 0, full sphere completes by tick 12), then disable domain
        final ClosedDomainExpansionEntity domainRef = domain;
        final boolean[] discarded = {false};
        helper.succeedWhen(() -> {
            if (!discarded[0] && domainRef.getTime() >= 15) {
                helper.assertTrue(!level.getBlockState(barrelPos).is(Blocks.BARREL),
                        "Closed domain replaced the barrel block");
                helper.assertItemEntityNotPresent(Items.EMERALD);
                AbilityHandler.untrigger(owner, JJKAbilities.UNLIMITED_VOID.get());
                discarded[0] = true;
                return;
            }
            if (!discarded[0]) {
                throw helper.assertionException("Waiting for closed domain build");
            }
            helper.assertBlockPresent(Blocks.BARREL, localBarrel);
            helper.assertBlockPresent(Blocks.STONE, localStone);
            BarrelBlockEntity restored = (BarrelBlockEntity) level.getBlockEntity(barrelPos);
            helper.assertTrue(restored != null && restored.getItem(0).is(Items.EMERALD) && restored.getItem(0).getCount() == 3,
                    "Closed domain teardown restores barrel and items");
        });
    }

    public static void openDomainHitsDomainBlocksAndRespectsVeil(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        BlockPos localExposed = new BlockPos(1, 3, 1);
        BlockPos localExposedAbove = new BlockPos(1, 4, 1);
        BlockPos localVeiled = new BlockPos(10, 3, 10);
        BlockPos localVeiledAbove = new BlockPos(10, 4, 10);
        BlockPos localVeilOwnerFloor = new BlockPos(40, 2, 40);
        BlockPos exposedPos = helper.absolutePos(localExposed);
        BlockPos exposedAbovePos = helper.absolutePos(localExposedAbove);
        BlockPos veiledPos = helper.absolutePos(localVeiled);
        BlockPos veiledAbovePos = helper.absolutePos(localVeiledAbove);
        helper.setBlock(localExposed, JJKBlocks.DOMAIN.get());
        helper.setBlock(localExposedAbove, JJKBlocks.DOMAIN.get());
        helper.setBlock(localVeiled, JJKBlocks.DOMAIN.get());
        helper.setBlock(localVeiledAbove, JJKBlocks.DOMAIN.get());
        helper.setBlock(localVeilOwnerFloor, Blocks.STONE);

        LivingEntity shrineOwner = helper.spawnWithNoFreeWill(JJKEntities.SATORU_GOJO.get(), 2, 3, 2);
        IJujutsuCapability shrineCap = shrineOwner.getCapability(JujutsuCapabilityHandler.INSTANCE);
        shrineCap.getSkillData().setSkill(Skill.ENERGY, 5000);
        shrineCap.getSkillData().setSkill(Skill.BARRIER, 0);
        shrineCap.getSorcererData().setEnergy(50000.0F);
        shrineCap.getSorcererData().setTechnique(JJKCursedTechniques.SHRINE.get());
        shrineCap.getSorcererData().unlock(JJKAbilities.MALEVOLENT_SHRINE.get());

        LivingEntity veilOwner = helper.spawnWithNoFreeWill(JJKEntities.SATORU_GOJO.get(), 40, 3, 40);
        IJujutsuCapability veilCap = veilOwner.getCapability(JujutsuCapabilityHandler.INSTANCE);
        veilCap.getSorcererData().setEnergy(20000.0F);
        veilCap.getSkillData().setSkill(Skill.BARRIER, 5000);

        VeilEntity veil = new VeilEntity(veilOwner, Vec3.atCenterOf(veiledPos), 3,
                List.of(new GriefingModifier(Modifier.Action.DENY)));
        level.addFreshEntity(veil);

        shrineOwner.snapTo(exposedPos.getX() + 0.5, exposedPos.getY(), exposedPos.getZ() + 0.5, 0.0F, 0.0F);
        AbilityHandler.trigger(shrineOwner, JJKAbilities.MALEVOLENT_SHRINE.get(), true);
        OpenDomainExpansionEntity shrine = shrineCap.getSorcererData().getSummonByClass(OpenDomainExpansionEntity.class);
        helper.assertTrue(shrine != null, "Shrine owner summoned open domain");
        shrine.setInstant(true);
        shrine.snapTo(exposedPos.getX() + 0.5, exposedPos.getY(), exposedPos.getZ() + 0.5, 0.0F, 0.0F);

        for (BlockPos p : List.of(exposedPos, exposedAbovePos, veiledPos, veiledAbovePos)) {
            if (level.getBlockEntity(p) instanceof DomainBlockEntity be) {
                be.create(java.util.UUID.randomUUID(), 400, Blocks.STONE.defaultBlockState(), null);
            }
        }

        helper.succeedWhen(() -> {
            boolean exposedBroken = !level.getBlockState(exposedPos).is(JJKBlocks.DOMAIN.get())
                    || !level.getBlockState(exposedAbovePos).is(JJKBlocks.DOMAIN.get());
            helper.assertTrue(exposedBroken, "Malevolent Shrine destroys uncovered domain block");
            helper.assertTrue(level.getBlockState(veiledPos).is(JJKBlocks.DOMAIN.get())
                    && level.getBlockState(veiledAbovePos).is(JJKBlocks.DOMAIN.get()),
                    "Stronger veil protects covered domain blocks");
            veil.discard();
            AbilityHandler.untrigger(shrineOwner, JJKAbilities.MALEVOLENT_SHRINE.get());
        });
    }

    public static void veilCompletesAndRestoresBlocks(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        BlockPos localShell = new BlockPos(4, 6, 4);
        BlockPos shellPos = helper.absolutePos(localShell);
        helper.setBlock(localShell, Blocks.BARREL);
        BarrelBlockEntity barrel = (BarrelBlockEntity) level.getBlockEntity(shellPos);
        barrel.setItem(0, new ItemStack(Items.DIAMOND, 2));

        LivingEntity owner = helper.spawnWithNoFreeWill(JJKEntities.SATORU_GOJO.get(), 4, 4, 4);
        owner.getCapability(JujutsuCapabilityHandler.INSTANCE).getSorcererData().setEnergy(10000.0F);

        // Radius 3, center at (4,4,4) -> shell at (4, 6, 4) has distance 2.0..3.0 -> sqrt(4)=2 (<3 && >=2)
        VeilEntity veil = new VeilEntity(owner, new Vec3(shellPos.getX() + 0.5, shellPos.getY() - 2.0, shellPos.getZ() + 0.5), 3, List.of());
        level.addFreshEntity(veil);

        final boolean[] discarded = {false};
        helper.succeedWhen(() -> {
            if (!discarded[0] && veil.getTime() >= 8) {
                helper.assertTrue(level.getBlockState(shellPos).is(JJKBlocks.VEIL.get()), "Veil shell replaced block cleanly");
                helper.assertItemEntityNotPresent(Items.DIAMOND);
                veil.discard();
                discarded[0] = true;
                return;
            }
            if (!discarded[0]) {
                throw helper.assertionException("Waiting for veil construction");
            }
            helper.assertBlockPresent(Blocks.BARREL, localShell);
            BarrelBlockEntity restored = (BarrelBlockEntity) level.getBlockEntity(shellPos);
            helper.assertTrue(restored != null && restored.getItem(0).is(Items.DIAMOND) && restored.getItem(0).getCount() == 2,
                    "Veil teardown restores barrel and items");
        });
    }

    public static void explosionHandlerDestroysUncoveredStone(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        BlockPos localExposed = new BlockPos(1, 2, 1);
        BlockPos localProtected = new BlockPos(4, 2, 4);
        BlockPos exposedPos = helper.absolutePos(localExposed);
        BlockPos protectedPos = helper.absolutePos(localProtected);
        helper.setBlock(localExposed, Blocks.STONE);
        helper.setBlock(localProtected, Blocks.STONE);

        LivingEntity attacker = helper.spawnWithNoFreeWill(JJKEntities.SATORU_GOJO.get(), 1, 3, 1);
        LivingEntity protector = helper.spawnWithNoFreeWill(JJKEntities.SATORU_GOJO.get(), 4, 3, 4);
        protector.getCapability(JujutsuCapabilityHandler.INSTANCE).getSkillData().setSkill(Skill.BARRIER, 5000);

        VeilEntity veil = new VeilEntity(protector, Vec3.atCenterOf(protectedPos), 2,
                List.of(new GriefingModifier(Modifier.Action.DENY)));
        level.addFreshEntity(veil);

        ExplosionHandler.spawn(level.dimension(), Vec3.atCenterOf(exposedPos), 5.0F, 6, 10.0F, attacker,
                JJKDamageSources.jujutsuAttack(attacker, null), false);

        helper.succeedWhen(() -> {
            helper.assertTrue(!level.getBlockState(exposedPos).is(Blocks.STONE), "Explosion destroys uncovered stone");
            helper.assertBlockPresent(Blocks.STONE, localProtected);
            veil.discard();
        });
    }

    public static void sukunaWithoutVesselTypeSaves(GameTestHelper helper) {
        LivingEntity sukuna = helper.spawnWithNoFreeWill(JJKEntities.SUKUNA.get(), 1, 2, 1);

        try (ProblemReporter.ScopedCollector reporter = new ProblemReporter.ScopedCollector(JujutsuKaisen.LOGGER)) {
            TagValueOutput output = TagValueOutput.createWithContext(reporter, helper.getLevel().registryAccess());
            sukuna.saveWithoutId(output);
            helper.assertTrue(output.buildResult().getStringOr("entity", "missing").isEmpty(),
                    "Sukuna summoned without a vessel saves an empty entity type");
        }
        helper.succeed();
    }

    public static void malevolentShrineRecleavesAfterBlockedHit(GameTestHelper helper) {
        LivingEntity owner = helper.spawnWithNoFreeWill(JJKEntities.SUKUNA.get(), 1, 2, 1);
        LivingEntity target = helper.spawnWithNoFreeWill(EntityTypes.VILLAGER, 3, 2, 1);
        target.setPermanentlyInvulnerable(true);

        MalevolentShrine shrine = JJKAbilities.MALEVOLENT_SHRINE.get();
        MalevolentShrineEntity domain = new MalevolentShrineEntity(owner, shrine, shrine.getDiameter(), shrine.getHeight());

        shrine.onHitLiving(domain, owner, target, true);
        long first = target.getData(JJKAttachmentTypes.CLEAVED);
        helper.assertTrue(first > 0L, "Domain hit starts a cleave");

        helper.runAfterDelay(Cleave.DURATION + 5, () -> {
            shrine.onHitLiving(domain, owner, target, true);
            helper.assertTrue(target.getData(JJKAttachmentTypes.CLEAVED) > first,
                    "A blocked cleave does not leave the target permanently immune");
            helper.succeed();
        });
    }
}
