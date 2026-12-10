package radon.jujutsu_kaisen.damage;


import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.tags.TagKey;
import net.minecraft.world.damagesource.DamageType;
import radon.jujutsu_kaisen.JujutsuKaisen;

public class JJKDamageTypeTags {
    public static TagKey<DamageType> SOUL = TagKey.create(Registries.DAMAGE_TYPE, Identifier.fromNamespaceAndPath(JujutsuKaisen.MOD_ID, "soul"));
}
