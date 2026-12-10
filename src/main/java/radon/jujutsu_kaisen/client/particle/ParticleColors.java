package radon.jujutsu_kaisen.client.particle;


import net.minecraft.util.ARGB;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3f;
import radon.jujutsu_kaisen.client.visual.ClientVisualHandler;
import radon.jujutsu_kaisen.data.capability.IJujutsuCapability;
import radon.jujutsu_kaisen.data.capability.JujutsuCapabilityHandler;
import radon.jujutsu_kaisen.data.sorcerer.ISorcererData;
import radon.jujutsu_kaisen.data.sorcerer.JujutsuType;


public class ParticleColors {
    public static Vector3f DARK_BLUE = ARGB.vector3fFromRGB24(6911);
    public static Vector3f LIGHT_BLUE = ARGB.vector3fFromRGB24(6199039);
    public static Vector3f DARK_RED = ARGB.vector3fFromRGB24(9837082);
    public static Vector3f LIGHT_RED = ARGB.vector3fFromRGB24(16721446);
    public static Vector3f DARK_PURPLE = ARGB.vector3fFromRGB24(7283199);
    public static Vector3f LIGHT_PURPLE = ARGB.vector3fFromRGB24(10379007);
    public static Vector3f RCT = ARGB.vector3fFromRGB24(16776670);
    public static Vector3f SIMPLE_DOMAIN = ARGB.vector3fFromRGB24(9756159);
    public static Vector3f FALLING_BLOSSOM_EMOTION = ARGB.vector3fFromRGB24(8454141);
    public static Vector3f CURSED_ENERGY_SORCERER = ARGB.vector3fFromRGB24(6527999);
    public static Vector3f CURSED_ENERGY_CURSE = ARGB.vector3fFromRGB24(10890961);
    public static Vector3f PURPLE_LIGHTNING = ARGB.vector3fFromRGB24(9267447);
    public static Vector3f BLACK_FLASH = ARGB.vector3fFromRGB24(16188677);
    public static Vector3f FIRE_ORANGE = ARGB.vector3fFromRGB24(16734720);
    public static Vector3f FIRE_YELLOW = ARGB.vector3fFromRGB24(15249481);
    public static Vector3f BLUE_FIRE = ARGB.vector3fFromRGB24(7530229);
    public static Vector3f PURE_LOVE_DARK = ARGB.vector3fFromRGB24(16745178);
    public static Vector3f PURE_LOVE_BRIGHT = ARGB.vector3fFromRGB24(12748287);

    public static Vector3f getCursedEnergyColor(Entity entity) {
        if (entity.level().isClientSide()) {
            ClientVisualHandler.ClientData client = ClientVisualHandler.get(entity);

            if (client == null) {
                return Vec3.ZERO.toVector3f();
            }
            return ARGB.vector3fFromRGB24(client.cursedEnergyColor);
        }

        IJujutsuCapability cap = entity.getCapability(JujutsuCapabilityHandler.INSTANCE);

        if (cap == null) return Vec3.ZERO.toVector3f();

        ISorcererData data = cap.getSorcererData();
        return ARGB.vector3fFromRGB24(data.getCursedEnergyColor());
    }

    public static Vector3f getCursedEnergyColorBright(LivingEntity entity) {
        Vector3f color = new Vector3f(getCursedEnergyColor(entity));
        Vector3f white = new Vector3f(1.0F, 1.0F, 1.0F);
        return color.lerp(white, 0.5F);
    }

    public static Vector3f getCursedEnergyColor(JujutsuType type) {
        return type == JujutsuType.CURSE ? CURSED_ENERGY_CURSE : CURSED_ENERGY_SORCERER;
    }
}
