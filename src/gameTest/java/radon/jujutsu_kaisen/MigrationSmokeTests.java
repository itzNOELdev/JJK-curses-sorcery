package radon.jujutsu_kaisen;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.function.Consumer;

import io.netty.buffer.Unpooled;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.FunctionGameTestInstance;
import net.minecraft.gametest.framework.TestData;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.util.ProblemReporter;
import net.minecraft.world.entity.decoration.BlockAttachedEntity;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.storage.TagValueInput;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BarrelBlockEntity;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructurePlaceSettings;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.level.storage.loot.BuiltInLootTables;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.RegisterGameTestsEvent;
import net.neoforged.neoforge.registries.RegisterEvent;
import net.neoforged.neoforge.common.NeoForge;
import radon.jujutsu_kaisen.ability.registry.JJKAbilities;
import radon.jujutsu_kaisen.imbuement.ImbuementHandler;
import radon.jujutsu_kaisen.block.JJKBlocks;
import radon.jujutsu_kaisen.block.base.TemporaryBlockEntity;
import radon.jujutsu_kaisen.block.entity.DomainBlockEntity;
import radon.jujutsu_kaisen.block.entity.VeilBlockEntity;
import radon.jujutsu_kaisen.event.JJKDamageEvent;
import radon.jujutsu_kaisen.data.registry.JJKAttachmentTypes;
import radon.jujutsu_kaisen.item.registry.JJKDataComponentTypes;
import radon.jujutsu_kaisen.item.registry.JJKItems;
import radon.jujutsu_kaisen.tags.JJKItemTags;
import radon.jujutsu_kaisen.particle.CursedEnergyParticleOptions;
import radon.jujutsu_kaisen.particle.JJKParticles;
import radon.jujutsu_kaisen.particle.SlicedEntityParticleOptions;
import radon.jujutsu_kaisen.world.gen.processor.CursedToolItemFrameProcessor;
import org.joml.Vector3f;

@EventBusSubscriber(modid = JujutsuKaisen.MOD_ID)
public class MigrationSmokeTests {
    private static final Map<String, Consumer<GameTestHelper>> TESTS = Map.of(
            "datapack_entries_load", MigrationSmokeTests::datapackEntriesLoad,
            "persistent_data_round_trips", MigrationSmokeTests::persistentDataRoundTrips,
            "domain_block_restores_container_after_repeated_saving", MigrationSmokeTests::domainBlockRestoresContainerAfterRepeatedSaving,
            "combat_stages_preserve_absorption", MigrationSmokeTests::combatStagesPreserveAbsorption,
            "particle_options_sync_on_dedicated_server", MigrationSmokeTests::particleOptionsSyncOnDedicatedServer,
            "item_frame_uses_transformed_coordinates", MigrationSmokeTests::itemFrameUsesTransformedCoordinates
    );

    @SubscribeEvent
    public static void registerFunctions(RegisterEvent event) {
        event.register(Registries.TEST_FUNCTION, registry ->
                TESTS.forEach((name, test) -> registry.register(id(name), test)));
    }

    @SubscribeEvent
    public static void registerTests(RegisterGameTestsEvent event) {
        var environment = event.registerEnvironment(id("migration"));
        var data = new TestData<>(environment, id("migration_smoke"), 100, 0, true);
        TESTS.forEach((name, test) -> event.registerTest(id(name), new FunctionGameTestInstance(
                ResourceKey.create(Registries.TEST_FUNCTION, id(name)), data)));
    }

    private static ItemStack reloadItem(ServerLevel level, ItemStack stack) {
        var ops = level.registryAccess().createSerializationContext(NbtOps.INSTANCE);
        return ItemStack.CODEC.parse(ops, ItemStack.CODEC.encodeStart(ops, stack).getOrThrow()).getOrThrow();
    }

    private static void loadBlockEntity(ServerLevel level, BlockEntity blockEntity, CompoundTag tag) {
        blockEntity.loadWithComponents(TagValueInput.create(ProblemReporter.DISCARDING, level.registryAccess(), tag));
    }

    private static Identifier id(String path) {
        return Identifier.fromNamespaceAndPath(JujutsuKaisen.MOD_ID, path);
    }

    public static void datapackEntriesLoad(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        helper.assertTrue(level.recipeAccess().byKey(ResourceKey.create(Registries.RECIPE, id("altar"))).isPresent(), "Altar recipe");
        helper.assertTrue(level.getServer().getAdvancements().get(id("jujutsu_kaisen/root")) != null, "Root advancement");
        helper.assertTrue(level.getStructureTemplateManager().get(id("hospital_4")).isPresent(), "Hospital structure template");
        helper.assertTrue(new ItemStack(JJKItems.STEEL_GAUNTLET.get()).is(JJKItemTags.CURSED_TOOL), "Cursed tool item tag");
        helper.assertTrue(level.getServer().reloadableRegistries()
                .getLootTable(ResourceKey.create(Registries.LOOT_TABLE, id("blocks/altar"))) != LootTable.EMPTY, "Altar loot table");
        var bonusChest = level.getServer().reloadableRegistries().getLootTable(BuiltInLootTables.SPAWN_BONUS_CHEST);
        var bonusChestParams = new LootParams.Builder(level)
                .withParameter(LootContextParams.ORIGIN, Vec3.atCenterOf(helper.absolutePos(BlockPos.ZERO)))
                .create(LootContextParamSets.CHEST);
        helper.assertTrue(bonusChest.getRandomItems(bonusChestParams, 1L).stream()
                .anyMatch(stack -> stack.is(JJKItems.BLINDFOLD.get())), "Global chest loot modifier adds the blindfold");
        helper.succeed();
    }

    public static void persistentDataRoundTrips(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        ItemStack item = new ItemStack(JJKItems.SUKUNA_FINGER.get());
        item.set(JJKDataComponentTypes.IS_FULL_SOUL, true);
        ItemStack loaded = reloadItem(level, item);
        helper.assertTrue(loaded.is(JJKItems.SUKUNA_FINGER.get()) && Boolean.TRUE.equals(loaded.get(JJKDataComponentTypes.IS_FULL_SOUL)), "Sukuna finger component");

        ItemStack inventory = new ItemStack(JJKItems.INVENTORY_CURSE.get());
        inventory.set(JJKDataComponentTypes.HIDDEN_INVENTORY, List.of(ItemStack.EMPTY, item));
        var savedInventory = reloadItem(level, inventory)
                .get(JJKDataComponentTypes.HIDDEN_INVENTORY);
        helper.assertTrue(savedInventory.size() == 2 && savedInventory.get(0).isEmpty()
                && savedInventory.get(1).is(JJKItems.SUKUNA_FINGER.get()), "Empty inventory slots round trip");

        var payload = new RegistryFriendlyByteBuf(Unpooled.buffer(), level.registryAccess());
        try {
            ItemStack.STREAM_CODEC.encode(payload, inventory);
            var syncedInventory = ItemStack.STREAM_CODEC.decode(payload).get(JJKDataComponentTypes.HIDDEN_INVENTORY);
            helper.assertTrue(syncedInventory.size() == 2 && syncedInventory.get(0).isEmpty()
                    && syncedInventory.get(1).is(JJKItems.SUKUNA_FINGER.get()), "Empty inventory slots sync to remote clients");
        } finally {
            payload.release();
        }

        var slash = JJKAbilities.DISMANTLE.get();
        var slashTool = new ItemStack(JJKItems.DRAGON_BONE.get());
        ImbuementHandler.increaseImbuementAmount(slashTool, slash, 1);
        var copiedTool = slashTool.copy();
        ImbuementHandler.increaseImbuementAmount(slashTool, slash, 1);
        helper.assertValueEqual(ImbuementHandler.getImbuementAmount(copiedTool, slash), 1, "Copy retains imbuement snapshot");
        helper.assertValueEqual(ImbuementHandler.getImbuementAmount(copiedTool, JJKAbilities.INFINITY.get()), 0, "Missing imbuement");

        BlockPos pos = helper.absolutePos(new BlockPos(1, 1, 1));
        var state = JJKBlocks.VEIL.get().defaultBlockState();
        UUID parent = UUID.randomUUID();
        UUID owner = UUID.randomUUID();
        var veil = new VeilBlockEntity(pos, state);
        veil.create(parent, owner, 100, 10, List.of(), Blocks.STONE.defaultBlockState(), null);
        CompoundTag saved = veil.saveWithFullMetadata(level.registryAccess());
        var restored = new VeilBlockEntity(pos, state);
        loadBlockEntity(level, restored, saved);
        helper.assertTrue(parent.equals(restored.getParentUUID()) && owner.equals(restored.getOwnerUUID()), "Veil parent and owner");

        CompoundTag legacyAttachments = new CompoundTag();
        legacyAttachments.putBoolean(id("cleaved").toString(), true);
        CompoundTag legacyEntity = new CompoundTag();
        legacyEntity.put("neoforge:attachments", legacyAttachments);
        var pig = helper.spawnWithNoFreeWill(EntityTypes.PIG, 2, 2, 2);
        pig.load(TagValueInput.create(ProblemReporter.DISCARDING, level.registryAccess(), legacyEntity));
        helper.assertTrue(pig.getData(JJKAttachmentTypes.CLEAVED) == 0L,
                "Legacy Cleaved flag is dropped instead of leaving the entity permanently immune to Malevolent Shrine");
        helper.succeed();
    }

    public static void domainBlockRestoresContainerAfterRepeatedSaving(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        BlockPos localPos = new BlockPos(1, 1, 1);
        BlockPos pos = helper.absolutePos(localPos);
        helper.setBlock(localPos, Blocks.BARREL);
        var barrel = (BarrelBlockEntity) level.getBlockEntity(pos);
        var original = barrel.getBlockState();
        barrel.setItem(0, new ItemStack(Items.EMERALD, 4));
        CompoundTag contents = barrel.saveWithFullMetadata(level.registryAccess());

        helper.assertTrue(TemporaryBlockEntity.replacePreservingInventory(level, pos, JJKBlocks.DOMAIN.get().defaultBlockState(),
                Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE, barrel), "The temporary domain block replaces the barrel");
        helper.assertItemEntityNotPresent(Items.EMERALD);
        var domain = (DomainBlockEntity) level.getBlockEntity(pos);
        domain.create(UUID.randomUUID(), 2, original, contents);

        var reloaded = new DomainBlockEntity(pos, domain.getBlockState());
        loadBlockEntity(level, reloaded, domain.saveWithFullMetadata(level.registryAccess()));
        CompoundTag resaved = reloaded.saveWithFullMetadata(level.registryAccess());
        helper.assertTrue(resaved.contains("original"), "An unresolved original block state survives a second save");
        var installed = new DomainBlockEntity(pos, domain.getBlockState());
        loadBlockEntity(level, installed, resaved);
        level.setBlockEntity(installed);

        helper.succeedWhen(() -> {
            helper.assertBlockPresent(Blocks.BARREL, localPos);
            var restored = (BarrelBlockEntity) level.getBlockEntity(pos);
            helper.assertTrue(restored.getItem(0).is(Items.EMERALD) && restored.getItem(0).getCount() == 4,
                    "Temporary domain block restores the original barrel and contents");
            helper.assertItemEntityNotPresent(Items.EMERALD);
        });
    }

    public static void combatStagesPreserveAbsorption(GameTestHelper helper) {
        var pig = helper.spawnWithNoFreeWill(EntityTypes.PIG, 1, 2, 1);
        var player = helper.makeMockPlayer(GameType.SURVIVAL);
        assertCombatStages(helper, pig);
        assertCombatStages(helper, player);
        helper.succeed();
    }

    public static void particleOptionsSyncOnDedicatedServer(GameTestHelper helper) {
        var options = new CursedEnergyParticleOptions(new Vector3f(0.4F, 0.2F, 0.8F), 0.5F, 1.0F, 12);
        var energyCodec = JJKParticles.CURSED_ENERGY.get().streamCodec();
        var slice = new SlicedEntityParticleOptions(123, new Vector3f(0, 1, 0), 0.5F);
        var sliceCodec = JJKParticles.SLICE.get().streamCodec();
        var payload = new RegistryFriendlyByteBuf(Unpooled.buffer(), helper.getLevel().registryAccess());
        try {
            energyCodec.encode(payload, options);
            sliceCodec.encode(payload, slice);
            helper.assertValueEqual(energyCodec.decode(payload), options, "Cursed energy particle packet round trip");
            helper.assertValueEqual(sliceCodec.decode(payload), slice, "Sliced entity particle packet round trip");
        } finally {
            payload.release();
        }
        helper.succeed();
    }

    public static void itemFrameUsesTransformedCoordinates(GameTestHelper helper) {
        var nbt = new CompoundTag();
        nbt.putString("id", "minecraft:item_frame");
        var originalAttachment = new BlockPos(42, 0, 0);
        nbt.store(BlockAttachedEntity.TAG_BLOCK_POS, BlockPos.CODEC, originalAttachment);
        var transformed = new BlockPos(330, 65, 789);
        var original = new StructureTemplate.StructureEntityInfo(Vec3.ZERO, BlockPos.ZERO, nbt);
        var moved = new StructureTemplate.StructureEntityInfo(Vec3.atCenterOf(transformed), transformed, nbt);
        var processed = new CursedToolItemFrameProcessor().processEntity(
                helper.getLevel(), transformed, original, moved, new StructurePlaceSettings(), new StructureTemplate());

        helper.assertValueEqual(nbt.read(BlockAttachedEntity.TAG_BLOCK_POS, BlockPos.CODEC).orElseThrow(),
                originalAttachment, "Template retains original position");
        helper.assertValueEqual(processed.nbt.read(BlockAttachedEntity.TAG_BLOCK_POS, BlockPos.CODEC).orElseThrow(),
                transformed, "Placed frame uses transformed attachment position");
        var ops = helper.getLevel().registryAccess().createSerializationContext(NbtOps.INSTANCE);
        helper.assertTrue(processed.nbt.read("Item", ItemStack.CODEC, ops)
                .orElseThrow().is(JJKItemTags.CURSED_TOOL), "Placed frame has a cursed tool");
        helper.succeed();
    }

    private static void assertCombatStages(GameTestHelper helper, LivingEntity victim) {
        DamageProbe probe = new DamageProbe(victim);
        NeoForge.EVENT_BUS.register(probe);
        try {
            float health = victim.getHealth();
            victim.getAttribute(Attributes.MAX_ABSORPTION).setBaseValue(4.0);
            victim.setAbsorptionAmount(4.0F);
            victim.hurtServer(helper.getLevel(), victim.damageSources().fellOutOfWorld(), 6.0F);
            helper.assertValueEqual(probe.amounts, List.of(6.0F, 6.0F, 2.0F), "Attempt, before armor and after absorption");
            helper.assertValueEqual(victim.getHealth(), health, "Canceled health damage");
            helper.assertValueEqual(victim.getAbsorptionAmount(), 0.0F, "Consumed absorption");
        } finally {
            NeoForge.EVENT_BUS.unregister(probe);
        }
    }

    public static class DamageProbe {
        private final LivingEntity victim;
        private final List<Float> amounts = new ArrayList<>();

        DamageProbe(LivingEntity victim) {
            this.victim = victim;
        }

        @SubscribeEvent
        public void attack(JJKDamageEvent.Attack event) {
            if (event.getEntity() == victim) amounts.add(event.getAmount());
        }

        @SubscribeEvent
        public void beforeArmor(JJKDamageEvent.BeforeArmor event) {
            if (event.getEntity() == victim) amounts.add(event.getAmount());
        }

        @SubscribeEvent
        public void beforeHealth(JJKDamageEvent.BeforeHealth event) {
            if (event.getEntity() != victim) return;
            amounts.add(event.getAmount());
            event.setCanceled(true);
        }
    }
}
