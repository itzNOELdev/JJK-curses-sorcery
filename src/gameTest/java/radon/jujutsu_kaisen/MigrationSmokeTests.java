package radon.jujutsu_kaisen;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import io.netty.buffer.Unpooled;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EntityType;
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
import net.minecraft.world.level.storage.loot.LootTable;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;
import radon.jujutsu_kaisen.ability.registry.JJKAbilities;
import radon.jujutsu_kaisen.imbuement.ImbuementHandler;
import radon.jujutsu_kaisen.block.JJKBlocks;
import radon.jujutsu_kaisen.block.base.TemporaryBlockEntity;
import radon.jujutsu_kaisen.block.entity.DomainBlockEntity;
import radon.jujutsu_kaisen.block.entity.VeilBlockEntity;
import radon.jujutsu_kaisen.event.JJKDamageEvent;
import radon.jujutsu_kaisen.item.registry.JJKDataComponentTypes;
import radon.jujutsu_kaisen.item.registry.JJKItems;
import radon.jujutsu_kaisen.tags.JJKItemTags;
import radon.jujutsu_kaisen.particle.CursedEnergyParticleOptions;
import radon.jujutsu_kaisen.particle.JJKParticles;
import radon.jujutsu_kaisen.particle.SlicedEntityParticleOptions;
import radon.jujutsu_kaisen.world.gen.processor.CursedToolItemFrameProcessor;
import org.joml.Vector3f;

@GameTestHolder(JujutsuKaisen.MOD_ID)
@PrefixGameTestTemplate(false)
public class MigrationSmokeTests {
    private static ResourceLocation id(String path) {
        return ResourceLocation.fromNamespaceAndPath(JujutsuKaisen.MOD_ID, path);
    }

    @GameTest(template = "migration_smoke")
    public static void datapackEntriesLoad(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        helper.assertTrue(level.getRecipeManager().byKey(id("altar")).isPresent(), "Altar recipe");
        helper.assertTrue(level.getServer().getAdvancements().get(id("jujutsu_kaisen/root")) != null, "Root advancement");
        helper.assertTrue(level.getStructureManager().get(id("hospital_4")).isPresent(), "Hospital structure template");
        helper.assertTrue(new ItemStack(JJKItems.STEEL_GAUNTLET.get()).is(JJKItemTags.CURSED_TOOL), "Cursed tool item tag");
        helper.assertTrue(level.getServer().reloadableRegistries()
                .getLootTable(ResourceKey.create(Registries.LOOT_TABLE, id("blocks/altar"))) != LootTable.EMPTY, "Altar loot table");
        helper.succeed();
    }

    @GameTest(template = "migration_smoke")
    public static void persistentDataRoundTrips(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        ItemStack item = new ItemStack(JJKItems.SUKUNA_FINGER.get());
        item.set(JJKDataComponentTypes.IS_FULL_SOUL, true);
        ItemStack loaded = ItemStack.parse(level.registryAccess(), item.save(level.registryAccess())).orElseThrow();
        helper.assertTrue(loaded.is(JJKItems.SUKUNA_FINGER.get()) && Boolean.TRUE.equals(loaded.get(JJKDataComponentTypes.IS_FULL_SOUL)), "Sukuna finger component");

        ItemStack inventory = new ItemStack(JJKItems.INVENTORY_CURSE.get());
        inventory.set(JJKDataComponentTypes.HIDDEN_INVENTORY, List.of(ItemStack.EMPTY, item));
        var savedInventory = ItemStack.parse(level.registryAccess(), inventory.save(level.registryAccess())).orElseThrow()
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
        restored.loadWithComponents(saved, level.registryAccess());
        helper.assertTrue(parent.equals(restored.getParentUUID()) && owner.equals(restored.getOwnerUUID()), "Veil parent and owner");
        helper.succeed();
    }

    @GameTest(template = "migration_smoke")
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
        reloaded.loadWithComponents(domain.saveWithFullMetadata(level.registryAccess()), level.registryAccess());
        CompoundTag resaved = reloaded.saveWithFullMetadata(level.registryAccess());
        helper.assertTrue(resaved.contains("original"), "An unresolved original block state survives a second save");
        var installed = new DomainBlockEntity(pos, domain.getBlockState());
        installed.loadWithComponents(resaved, level.registryAccess());
        level.setBlockEntity(installed);

        helper.succeedWhen(() -> {
            helper.assertBlockPresent(Blocks.BARREL, localPos);
            var restored = (BarrelBlockEntity) level.getBlockEntity(pos);
            helper.assertTrue(restored.getItem(0).is(Items.EMERALD) && restored.getItem(0).getCount() == 4,
                    "Temporary domain block restores the original barrel and contents");
            helper.assertItemEntityNotPresent(Items.EMERALD);
        });
    }

    @GameTest(template = "migration_smoke")
    public static void combatStagesPreserveAbsorption(GameTestHelper helper) {
        var pig = helper.spawnWithNoFreeWill(EntityType.PIG, 1, 2, 1);
        var player = helper.makeMockPlayer(GameType.SURVIVAL);
        assertCombatStages(helper, pig);
        assertCombatStages(helper, player);
        helper.succeed();
    }

    @GameTest(template = "migration_smoke")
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

    @GameTest(template = "migration_smoke")
    public static void itemFrameUsesTransformedCoordinates(GameTestHelper helper) {
        var nbt = new CompoundTag();
        nbt.putString("id", "minecraft:item_frame");
        nbt.putInt("TileX", 42);
        var transformed = new BlockPos(330, 65, 789);
        var original = new StructureTemplate.StructureEntityInfo(Vec3.ZERO, BlockPos.ZERO, nbt);
        var moved = new StructureTemplate.StructureEntityInfo(Vec3.atCenterOf(transformed), transformed, nbt);
        var processed = new CursedToolItemFrameProcessor().processEntity(
                helper.getLevel(), transformed, original, moved, new StructurePlaceSettings(), new StructureTemplate());

        helper.assertValueEqual(nbt.getInt("TileX"), 42, "Template retains original position");
        helper.assertValueEqual(processed.nbt.getInt("TileX"), transformed.getX(), "Transformed frame X");
        helper.assertValueEqual(processed.nbt.getInt("TileY"), transformed.getY(), "Transformed frame Y");
        helper.assertValueEqual(processed.nbt.getInt("TileZ"), transformed.getZ(), "Transformed frame Z");
        helper.assertTrue(ItemStack.parse(helper.getLevel().registryAccess(), processed.nbt.getCompound("Item"))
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
            victim.hurt(victim.damageSources().fellOutOfWorld(), 6.0F);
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
