package radon.jujutsu_kaisen.item;

import net.minecraft.core.HolderSet;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.component.ItemAttributeModifiers;
import net.minecraft.world.item.component.Tool;
import net.minecraft.world.item.component.Weapon;
import net.minecraft.world.level.block.Blocks;

import java.util.List;

public record JJKTiers(int durability, float attackDamageBonus) {
    public static final JJKTiers GRADE_4 = new JJKTiers(301, 1.5F);
    public static final JJKTiers GRADE_3 = new JJKTiers(401, 2.0F);
    public static final JJKTiers SEMI_GRADE_2 = new JJKTiers(501, 2.5F);
    public static final JJKTiers GRADE_2 = new JJKTiers(601, 3.0F);
    public static final JJKTiers SEMI_GRADE_1 = new JJKTiers(701, 3.5F);
    public static final JJKTiers GRADE_1 = new JJKTiers(801, 4.0F);
    public static final JJKTiers SPECIAL_GRADE_1 = new JJKTiers(3001, 4.5F);
    public static final JJKTiers SPECIAL_GRADE = new JJKTiers(6001, 5.0F);

    public static Item.Properties sword(Item.Properties properties, JJKTiers tier) {
        var blocks = BuiltInRegistries.acquireBootstrapRegistrationLookup(BuiltInRegistries.BLOCK);
        return properties.durability(tier.durability())
                .component(DataComponents.WEAPON, new Weapon(1))
                .component(DataComponents.TOOL, new Tool(List.of(
                        Tool.Rule.minesAndDrops(HolderSet.direct(Blocks.COBWEB.builtInRegistryHolder()), 15.0F),
                        Tool.Rule.overrideSpeed(blocks.getOrThrow(BlockTags.SWORD_EFFICIENT), 1.5F)
                ), 1.0F, 2, false));
    }

    public static Item.Properties sword(Item.Properties properties, JJKTiers tier, float damage, float speed) {
        return sword(properties, tier).attributes(ItemAttributeModifiers.builder()
                .add(Attributes.ATTACK_DAMAGE,
                        new AttributeModifier(Item.BASE_ATTACK_DAMAGE_ID, damage + tier.attackDamageBonus(),
                                AttributeModifier.Operation.ADD_VALUE), EquipmentSlotGroup.MAINHAND)
                .add(Attributes.ATTACK_SPEED,
                        new AttributeModifier(Item.BASE_ATTACK_SPEED_ID, speed, AttributeModifier.Operation.ADD_VALUE),
                        EquipmentSlotGroup.MAINHAND)
                .build());
    }
}
