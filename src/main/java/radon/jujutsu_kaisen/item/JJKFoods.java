package radon.jujutsu_kaisen.item;


import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.component.Consumable;
import net.minecraft.world.item.component.Consumables;
import net.minecraft.world.item.consume_effects.ApplyStatusEffectsConsumeEffect;

public class JJKFoods {
    public static final FoodProperties CURSED_OBJECT = new FoodProperties.Builder()
            .nutrition(8)
            .saturationModifier(0.8F)
            .alwaysEdible()
            .build();
    public static final Consumable CURSED_OBJECT_CONSUMPTION = Consumables.defaultFood()
            .onConsume(new ApplyStatusEffectsConsumeEffect(new MobEffectInstance(MobEffects.NAUSEA, 10 * 20)))
            .build();
    public static final FoodProperties TRANSFIGURED_SOUL = new FoodProperties.Builder()
            .nutrition(3)
            .saturationModifier(0.3F)
            .alwaysEdible()
            .build();
}
