package radon.jujutsu_kaisen.world.gen.processor;


import com.mojang.serialization.MapCodec;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureProcessor;
import net.neoforged.neoforge.registries.DeferredRegister;
import radon.jujutsu_kaisen.JujutsuKaisen;

public class JJKProcessors {
    public static final DeferredRegister<MapCodec<? extends StructureProcessor>> PROCESSORS = DeferredRegister.create(Registries.STRUCTURE_PROCESSOR, JujutsuKaisen.MOD_ID);

    static {
        PROCESSORS.register("cursed_tool_item_frame_processor", () -> CursedToolItemFrameProcessor.CODEC);
        PROCESSORS.register("waterlogging_fix_processor", () -> WaterloggingFixProcessor.CODEC);
        PROCESSORS.register("headquarters_processor", () -> HeadquartersProcessor.CODEC);
        PROCESSORS.register("mission_processor", () -> MissionProcessor.CODEC);
    }
}
