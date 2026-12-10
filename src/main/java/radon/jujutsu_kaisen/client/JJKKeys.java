package radon.jujutsu_kaisen.client;


import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;
import net.minecraft.resources.Identifier;
import radon.jujutsu_kaisen.JujutsuKaisen;

public class JJKKeys {
    public static final KeyMapping.Category JJK_CATEGORY = new KeyMapping.Category(
            Identifier.fromNamespaceAndPath(JujutsuKaisen.MOD_ID, "controls"));

    public static final KeyMapping ACTIVATE_MELEE_MENU = createKeyMapping("activate_melee_menu",
            InputConstants.KEY_LALT);
    public static final KeyMapping MELEE_MENU_UP = createKeyMapping("melee_menu_up",
            InputConstants.UNKNOWN.getValue());
    public static final KeyMapping MELEE_MENU_DOWN = createKeyMapping("melee_menu_down",
            InputConstants.UNKNOWN.getValue());
    public static final KeyMapping ACTIVATE_ABILITY = createKeyMapping("activate_ability",
            InputConstants.KEY_R);
    public static final KeyMapping ACTIVATE_RCT_OR_HEAL = createKeyMapping("activate_rct_or_heal",
            InputConstants.KEY_X);
    public static final KeyMapping OPEN_INVENTORY_CURSE = createKeyMapping("open_inventory_curse",
            InputConstants.KEY_B);
    public static final KeyMapping ACTIVATE_CURSED_ENERGY_SHIELD = createKeyMapping("activate_cursed_energy_shield",
            InputConstants.KEY_Z);
    public static final KeyMapping SHOW_ABILITY_MENU = createKeyMapping("show_ability_menu",
            InputConstants.KEY_C);
    public static final KeyMapping SHOW_DOMAIN_MENU = createKeyMapping("show_domain_menu",
            InputConstants.KEY_V);
    public static final KeyMapping DASH = createKeyMapping("dash",
            InputConstants.KEY_G);
    public static final KeyMapping OPEN_JUJUTSU_MENU = createKeyMapping("open_jujutsu_menu",
            InputConstants.KEY_J);
    public static final KeyMapping INCREASE_OUTPUT = createKeyMapping("increase_output",
            InputConstants.KEY_UP);
    public static final KeyMapping DECREASE_OUTPUT = createKeyMapping("decrease_output",
            InputConstants.KEY_DOWN);

    private static KeyMapping createKeyMapping(String name, int keyCode) {
        return new KeyMapping(String.format("key.%s.%s", JujutsuKaisen.MOD_ID, name), keyCode, JJK_CATEGORY);
    }
}
