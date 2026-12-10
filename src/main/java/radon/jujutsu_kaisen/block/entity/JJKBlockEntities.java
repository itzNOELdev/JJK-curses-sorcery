package radon.jujutsu_kaisen.block.entity;


import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import radon.jujutsu_kaisen.JujutsuKaisen;
import radon.jujutsu_kaisen.block.JJKBlocks;

public class JJKBlockEntities {
    public static DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES = DeferredRegister.create(Registries.BLOCK_ENTITY_TYPE, JujutsuKaisen.MOD_ID);

    public static DeferredHolder<BlockEntityType<?>, BlockEntityType<DomainBlockEntity>> DOMAIN = BLOCK_ENTITIES.register("domain", () ->
            new BlockEntityType<>(DomainBlockEntity::new,
                    JJKBlocks.DOMAIN.get(),
                    JJKBlocks.DOMAIN_AIR.get(),
                    JJKBlocks.DOMAIN_TRANSPARENT.get(),

                    JJKBlocks.FAKE_WATER_DOMAIN.get(),

                    JJKBlocks.CHIMERA_SHADOW_GARDEN.get()
            ));
    public static DeferredHolder<BlockEntityType<?>, BlockEntityType<DomainSkyBlockEntity>> DOMAIN_SKY = BLOCK_ENTITIES.register("domain_sky", () ->
            new BlockEntityType<>(DomainSkyBlockEntity::new,
                    JJKBlocks.DOMAIN_SKY.get()
            ));

    public static DeferredHolder<BlockEntityType<?>, BlockEntityType<VeilRodBlockEntity>> VEIL_ROD = BLOCK_ENTITIES.register("veil_rod", () ->
            new BlockEntityType<>(VeilRodBlockEntity::new,
                    JJKBlocks.VEIL_ROD.get()
            ));

    public static DeferredHolder<BlockEntityType<?>, BlockEntityType<VeilBlockEntity>> VEIL = BLOCK_ENTITIES.register("veil", () ->
            new BlockEntityType<>(VeilBlockEntity::new,
                    JJKBlocks.VEIL.get()
            ));

    public static DeferredHolder<BlockEntityType<?>, BlockEntityType<DurationBlockEntity>> DURATION = BLOCK_ENTITIES.register("duration", () ->
            new BlockEntityType<>(DurationBlockEntity::new,
                    JJKBlocks.FAKE_WATER_DURATION.get(),
                    JJKBlocks.FAKE_WOOD.get()
            ));
    public static DeferredHolder<BlockEntityType<?>, BlockEntityType<MissionBlockEntity>> MISSION = BLOCK_ENTITIES.register("mission", () ->
            new BlockEntityType<>(MissionBlockEntity::new,
                    JJKBlocks.MISSION.get()
            ));
    public static DeferredHolder<BlockEntityType<?>, BlockEntityType<CurseSpawnerBlockEntity>> CURSE_SPAWNER = BLOCK_ENTITIES.register("curse_spawner", () ->
            new BlockEntityType<>(CurseSpawnerBlockEntity::new,
                    JJKBlocks.CURSE_SPAWNER.get(),
                    JJKBlocks.CURSE_BOSS_SPAWNER.get()
            ));
}
