package radon.jujutsu_kaisen.world.gen.processor;


import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructurePlaceSettings;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureProcessor;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureProcessorType;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate;
import org.jetbrains.annotations.NotNull;
import radon.jujutsu_kaisen.data.sorcerer.SorcererGrade;
import radon.jujutsu_kaisen.item.CursedToolItem;
import radon.jujutsu_kaisen.tags.JJKItemTags;
import radon.jujutsu_kaisen.util.HelperMethods;

import java.util.HashMap;
import java.util.Map;


public class CursedToolItemFrameProcessor extends StructureProcessor {
    public static final MapCodec<CursedToolItemFrameProcessor> CODEC = MapCodec.unit(CursedToolItemFrameProcessor::new);

    private static ItemStack getRandomCursedTool(RandomSource random) {
        Map<Item, Double> pool = new HashMap<>();
        for (var holder : BuiltInRegistries.ITEM.getTagOrEmpty(JJKItemTags.CURSED_TOOL)) {
            if (holder.value() instanceof CursedToolItem tool) {
                pool.put(tool, (double) SorcererGrade.values().length - tool.getGrade().ordinal());
            }
        }
        Item item = HelperMethods.getWeightedRandom(pool, random);
        return item == null ? ItemStack.EMPTY : new ItemStack(item);
    }

    @Override
    protected @NotNull StructureProcessorType<?> getType() {
        return JJKProcessors.CURSED_TOOL_ITEM_FRAME_PROCESSOR.get();
    }

    @Override
    public StructureTemplate.@NotNull StructureEntityInfo processEntity(@NotNull LevelReader world, @NotNull BlockPos seedPos, StructureTemplate.@NotNull StructureEntityInfo rawEntityInfo, StructureTemplate.@NotNull StructureEntityInfo entityInfo, @NotNull StructurePlaceSettings placementSettings, @NotNull StructureTemplate template) {
        String id = entityInfo.nbt.getString("id");
        if (!id.equals("minecraft:item_frame") && !id.equals("minecraft:glow_item_frame")) return entityInfo;

        RandomSource random = RandomSource.create(Mth.getSeed(seedPos));
        ItemStack tool = getRandomCursedTool(random);
        CompoundTag nbt = entityInfo.nbt.copy();
        if (!tool.isEmpty()) {
            nbt.put("Item", tool.save(world.registryAccess()));
        }
        // 1.21 requires the attachment position to match the transformed entity.
        nbt.putInt("TileX", entityInfo.blockPos.getX());
        nbt.putInt("TileY", entityInfo.blockPos.getY());
        nbt.putInt("TileZ", entityInfo.blockPos.getZ());
        return new StructureTemplate.StructureEntityInfo(entityInfo.pos, entityInfo.blockPos, nbt);
    }
}
