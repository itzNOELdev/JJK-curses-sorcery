package radon.jujutsu_kaisen.item.registry;


import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.core.component.DataComponents;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.item.component.BlocksAttacks;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.item.equipment.Equippable;
import net.minecraft.world.item.equipment.EquipmentAssets;
import net.minecraft.world.item.SpawnEggItem;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import radon.jujutsu_kaisen.JujutsuKaisen;
import radon.jujutsu_kaisen.block.JJKBlocks;
import radon.jujutsu_kaisen.entity.registry.JJKEntities;
import radon.jujutsu_kaisen.item.*;
import radon.jujutsu_kaisen.item.armor.*;
import radon.jujutsu_kaisen.item.cursed_object.SukunaFingerItem;
import radon.jujutsu_kaisen.item.cursed_tool.*;
import radon.jujutsu_kaisen.item.veil.VeilRodItem;

import java.util.List;
import java.util.Optional;

public class JJKItems {
    public static final DeferredRegister<Item> ITEMS = DeferredRegister.create(Registries.ITEM, JujutsuKaisen.MOD_ID);

    public static DeferredHolder<Item, Item> INVERTED_SPEAR_OF_HEAVEN = ITEMS.register("inverted_spear_of_heaven", id ->
            new InvertedSpearOfHeavenItem(JJKTiers.sword(new Item.Properties().setId(ResourceKey.create(Registries.ITEM, id)), JJKTiers.SPECIAL_GRADE, 0, -1.2F)));
    public static DeferredHolder<Item, Item> PLAYFUL_CLOUD = ITEMS.register("playful_cloud",
            id -> new PlayfulCloudItem(JJKTiers.sword(new Item.Properties().setId(ResourceKey.create(Registries.ITEM, id)), JJKTiers.SPECIAL_GRADE, 0, -2.4F)));
    public static DeferredHolder<Item, Item> SPLIT_SOUL_KATANA = ITEMS.register("split_soul_katana",
            id -> new SplitSoulKatanaItem(JJKTiers.sword(new Item.Properties().setId(ResourceKey.create(Registries.ITEM, id)), JJKTiers.SPECIAL_GRADE, 0, -2.4F)));
    public static DeferredHolder<Item, Item> DRAGON_BONE = ITEMS.register("dragon_bone",
            id -> new DragonBoneItem(JJKTiers.sword(new Item.Properties().setId(ResourceKey.create(Registries.ITEM, id)), JJKTiers.SPECIAL_GRADE, 0, -2.4F)));
    public static DeferredHolder<Item, Item> CHAIN_OF_A_THOUSAND_MILES = ITEMS.register("chain_of_a_thousand_miles",
            id -> new ChainOfAThousandMilesItem(JJKTiers.sword(new Item.Properties().setId(ResourceKey.create(Registries.ITEM, id)), JJKTiers.SPECIAL_GRADE, -5, 0.0F)));
    public static DeferredHolder<Item, Item> NYOI_STAFF = ITEMS.register("nyoi_staff",
            id -> new NyoiStaffItem(JJKTiers.sword(new Item.Properties().setId(ResourceKey.create(Registries.ITEM, id)), JJKTiers.SPECIAL_GRADE, 0, -2.4F)));
    public static DeferredHolder<Item, Item> SLAUGHTER_DEMON = ITEMS.register("slaughter_demon",
            id -> new SlaughterDemonItem(JJKTiers.sword(new Item.Properties().setId(ResourceKey.create(Registries.ITEM, id)), JJKTiers.GRADE_4, 0, -1.2F)));
    public static DeferredHolder<Item, Item> KAMUTOKE_DAGGER = ITEMS.register("kamutoke_dagger",
            id -> new KamutokeDaggerItem(JJKTiers.sword(new Item.Properties().setId(ResourceKey.create(Registries.ITEM, id)), JJKTiers.SPECIAL_GRADE, 0, -1.2F)));
    public static DeferredHolder<Item, Item> HITEN_STAFF = ITEMS.register("hiten_staff",
            id -> new HitenStaffItem(JJKTiers.sword(new Item.Properties().setId(ResourceKey.create(Registries.ITEM, id)), JJKTiers.SPECIAL_GRADE, 0, -2.4F)));
    public static DeferredHolder<Item, Item> POLEARM_STAFF = ITEMS.register("polearm_staff",
            id -> new PolearmStaffItem(JJKTiers.sword(new Item.Properties().setId(ResourceKey.create(Registries.ITEM, id)), JJKTiers.GRADE_2, 0, -1.2F)));
    public static DeferredHolder<Item, Item> STEEL_GAUNTLET = ITEMS.register("steel_gauntlet",
            id -> new SteelGauntletItem(JJKTiers.sword(new Item.Properties().setId(ResourceKey.create(Registries.ITEM, id)), JJKTiers.GRADE_1, -4, 0.0F)
                    .delayedComponent(DataComponents.BLOCKS_ATTACKS, context -> new BlocksAttacks(
                            0.25F, 1.0F,
                            List.of(new BlocksAttacks.DamageReduction(90.0F, Optional.empty(), 0.0F, 1.0F)),
                            new BlocksAttacks.ItemDamageFunction(3.0F, 1.0F, 1.0F),
                            Optional.of(context.getOrThrow(DamageTypeTags.BYPASSES_SHIELD)),
                            Optional.empty(), Optional.empty()))));

    public static DeferredHolder<Item, Item> GREEN_HANDLE_KATANA = ITEMS.register("green_handle_katana",
            id -> new KatanaItem(JJKTiers.sword(new Item.Properties().setId(ResourceKey.create(Registries.ITEM, id)), JJKTiers.GRADE_4)));
    public static DeferredHolder<Item, Item> RED_HANDLE_KATANA = ITEMS.register("red_handle_katana",
            id -> new KatanaItem(JJKTiers.sword(new Item.Properties().setId(ResourceKey.create(Registries.ITEM, id)), JJKTiers.GRADE_4)));
    public static DeferredHolder<Item, Item> MIMICRY_KATANA_BLACK = ITEMS.register("mimicry_katana_black",
            id -> new MimicryKatanaItem(JJKTiers.sword(new Item.Properties().setId(ResourceKey.create(Registries.ITEM, id)), JJKTiers.GRADE_4)));
    public static DeferredHolder<Item, Item> MIMICRY_KATANA_WHITE = ITEMS.register("mimicry_katana_white",
            id -> new MimicryKatanaItem(JJKTiers.sword(new Item.Properties().setId(ResourceKey.create(Registries.ITEM, id)), JJKTiers.GRADE_4)));
    public static DeferredHolder<Item, Item> JET_BLACK_SHADOW_SWORD = ITEMS.register("jet_black_shadow_sword",
            id -> new JetBlackShadowSwordItem(JJKTiers.sword(new Item.Properties().setId(ResourceKey.create(Registries.ITEM, id)), JJKTiers.GRADE_3)));

    public static DeferredHolder<Item, Item> INSTANT_SPIRIT_BODY_OF_DISTORTED_KILLING = ITEMS.register("instant_body_of_distorted_killing",
            id -> new InstantSpiritBodyOfDistortedKillingItem(equippable(new Item.Properties().setId(ResourceKey.create(Registries.ITEM, id)), EquipmentSlot.CHEST, "custom_model")));
    public static DeferredHolder<Item, Item> ARM_BLADE = ITEMS.register("arm_blade",
            id -> new ArmBladeItem(equippable(new Item.Properties().setId(ResourceKey.create(Registries.ITEM, id)), EquipmentSlot.CHEST, "custom_model")));
    public static DeferredHolder<Item, Item> GUN = ITEMS.register("gun",
            id -> new GunItem(equippable(new Item.Properties().setId(ResourceKey.create(Registries.ITEM, id)), EquipmentSlot.CHEST, "custom_model")));
    public static DeferredHolder<Item, Item> HORSE_LEGS = ITEMS.register("horse_legs",
            id -> new HorseLegsItem(equippable(new Item.Properties().setId(ResourceKey.create(Registries.ITEM, id)), EquipmentSlot.LEGS, "custom_model")));
    public static DeferredHolder<Item, Item> WINGS = ITEMS.register("wings",
            id -> new WingsItem(equippable(new Item.Properties().setId(ResourceKey.create(Registries.ITEM, id)), EquipmentSlot.CHEST, "custom_model")));

    public static DeferredHolder<Item, Item> INVENTORY_CURSE = ITEMS.register("inventory_curse",
            id -> new InventoryCurseItem(equippable(new Item.Properties().setId(ResourceKey.create(Registries.ITEM, id)), EquipmentSlot.CHEST, "inventory_curse")
                    .component(JJKDataComponentTypes.HIDDEN_INVENTORY.get(), List.of())));
    public static DeferredHolder<Item, Item> BLINDFOLD = ITEMS.register("blindfold",
            id -> new BlindfoldItem(equippable(new Item.Properties().setId(ResourceKey.create(Registries.ITEM, id)), EquipmentSlot.HEAD, "blindfold")));

    public static DeferredHolder<Item, Item> SUKUNA_FINGER = ITEMS.register("sukuna_finger",
            id -> new SukunaFingerItem(new Item.Properties().setId(ResourceKey.create(Registries.ITEM, id)).fireResistant().food(JJKFoods.CURSED_OBJECT, JJKFoods.CURSED_OBJECT_CONSUMPTION).stacksTo(20)));

    public static DeferredHolder<Item, Item> CURSED_SPIRIT_ORB = ITEMS.register("cursed_spirit_orb",
            id -> new CursedSpiritOrbItem(new Item.Properties().setId(ResourceKey.create(Registries.ITEM, id)).food(JJKFoods.CURSED_OBJECT, JJKFoods.CURSED_OBJECT_CONSUMPTION)));

    public static DeferredHolder<Item, Item> TRANSFIGURED_SOUL = ITEMS.register("transfigured_soul",
            id -> new TransfiguredSoulItem(new Item.Properties().setId(ResourceKey.create(Registries.ITEM, id)).food(JJKFoods.TRANSFIGURED_SOUL)));

    public static DeferredHolder<Item, Item> VEIL_ROD = ITEMS.register("veil_rod",
            id -> new VeilRodItem(JJKBlocks.VEIL_ROD.get(), new Item.Properties().setId(ResourceKey.create(Registries.ITEM, id))));
    public static DeferredHolder<Item, Item> ALTAR = ITEMS.register("altar",
            id -> new BlockItem(JJKBlocks.ALTAR.get(), new Item.Properties().setId(ResourceKey.create(Registries.ITEM, id))));
    public static DeferredHolder<Item, Item> MISSION = ITEMS.register("mission",
            id -> new BlockItem(JJKBlocks.MISSION.get(), new Item.Properties().setId(ResourceKey.create(Registries.ITEM, id))));

    public static DeferredHolder<Item, Item> CURSE_SPAWNER = ITEMS.register("curse_spawner",
            id -> new BlockItem(JJKBlocks.CURSE_SPAWNER.get(), new Item.Properties().setId(ResourceKey.create(Registries.ITEM, id))));
    public static DeferredHolder<Item, Item> CURSE_BOSS_SPAWNER = ITEMS.register("curse_boss_spawner",
            id -> new BlockItem(JJKBlocks.CURSE_BOSS_SPAWNER.get(), new Item.Properties().setId(ResourceKey.create(Registries.ITEM, id))));

    public static DeferredHolder<Item, Item> TARGETING_STICK = ITEMS.register("targeting_stick",
            id -> new TargetingStickItem(new Item.Properties().setId(ResourceKey.create(Registries.ITEM, id))));

    public static DeferredHolder<Item, SpawnEggItem> TOJI_FUSHIGURO_SPAWN_EGG = ITEMS.register("toji_fushiguro_spawn_egg",
            id -> new SpawnEggItem(new Item.Properties().setId(ResourceKey.create(Registries.ITEM, id)).spawnEgg(JJKEntities.TOJI_FUSHIGURO.get())));
    public static DeferredHolder<Item, SpawnEggItem> SATORU_GOJO_SPAWN_EGG = ITEMS.register("satoru_gojo_spawn_egg",
            id -> new SpawnEggItem(new Item.Properties().setId(ResourceKey.create(Registries.ITEM, id)).spawnEgg(JJKEntities.SATORU_GOJO.get())));
    public static DeferredHolder<Item, SpawnEggItem> YUTA_OKKOTSU_SPAWN_EGG = ITEMS.register("yuta_okkotsu_spawn_egg",
            id -> new SpawnEggItem(new Item.Properties().setId(ResourceKey.create(Registries.ITEM, id)).spawnEgg(JJKEntities.YUTA_OKKOTSU.get())));
    public static DeferredHolder<Item, SpawnEggItem> MEGUMI_FUSHIGURO_SPAWN_EGG = ITEMS.register("megumi_fushiguro_spawn_egg",
            id -> new SpawnEggItem(new Item.Properties().setId(ResourceKey.create(Registries.ITEM, id)).spawnEgg(JJKEntities.MEGUMI_FUSHIGURO.get())));
    public static DeferredHolder<Item, SpawnEggItem> YUJI_IDATORI_SPAWN_EGG = ITEMS.register("yuji_itadori_spawn_egg",
            id -> new SpawnEggItem(new Item.Properties().setId(ResourceKey.create(Registries.ITEM, id)).spawnEgg(JJKEntities.YUJI_ITADORI.get())));
    public static DeferredHolder<Item, SpawnEggItem> TOGE_INUMAKI_SPAWN_EGG = ITEMS.register("toge_inumaki_spawn_egg",
            id -> new SpawnEggItem(new Item.Properties().setId(ResourceKey.create(Registries.ITEM, id)).spawnEgg(JJKEntities.TOGE_INUMAKI.get())));
    public static DeferredHolder<Item, SpawnEggItem> SUGURU_GETO_SPAWN_EGG = ITEMS.register("suguru_geto_spawn_egg",
            id -> new SpawnEggItem(new Item.Properties().setId(ResourceKey.create(Registries.ITEM, id)).spawnEgg(JJKEntities.SUGURU_GETO.get())));
    public static DeferredHolder<Item, SpawnEggItem> NAOYA_ZENIN_SPAWN_EGG = ITEMS.register("naoya_zenin_spawn_egg",
            id -> new SpawnEggItem(new Item.Properties().setId(ResourceKey.create(Registries.ITEM, id)).spawnEgg(JJKEntities.NAOYA_ZENIN.get())));
    public static DeferredHolder<Item, SpawnEggItem> HAJIME_KASHIMO_SPAWN_EGG = ITEMS.register("hajime_kashimo_spawn_egg",
            id -> new SpawnEggItem(new Item.Properties().setId(ResourceKey.create(Registries.ITEM, id)).spawnEgg(JJKEntities.HAJIME_KASHIMO.get())));
    public static DeferredHolder<Item, SpawnEggItem> MAKI_ZENIN_SPAWN_EGG = ITEMS.register("maki_zenin_spawn_egg",
            id -> new SpawnEggItem(new Item.Properties().setId(ResourceKey.create(Registries.ITEM, id)).spawnEgg(JJKEntities.MAKI_ZENIN.get())));
    public static DeferredHolder<Item, SpawnEggItem> AOI_TODO_SPAWN_EGG = ITEMS.register("aoi_todo_spawn_egg",
            id -> new SpawnEggItem(new Item.Properties().setId(ResourceKey.create(Registries.ITEM, id)).spawnEgg(JJKEntities.AOI_TODO.get())));
    public static DeferredHolder<Item, SpawnEggItem> MIWA_KASUMI_SPAWN_EGG = ITEMS.register("miwa_kasumi_spawn_egg",
            id -> new SpawnEggItem(new Item.Properties().setId(ResourceKey.create(Registries.ITEM, id)).spawnEgg(JJKEntities.MIWA_KASUMI.get())));
    public static DeferredHolder<Item, SpawnEggItem> WINDOW_SPAWN_EGG = ITEMS.register("window_spawn_egg",
            id -> new SpawnEggItem(new Item.Properties().setId(ResourceKey.create(Registries.ITEM, id)).spawnEgg(JJKEntities.WINDOW.get())));

    public static DeferredHolder<Item, SpawnEggItem> JOGO_SPAWN_EGG = ITEMS.register("jogo_spawn_egg",
            id -> new SpawnEggItem(new Item.Properties().setId(ResourceKey.create(Registries.ITEM, id)).spawnEgg(JJKEntities.JOGO.get())));
    public static DeferredHolder<Item, SpawnEggItem> JOGOAT_SPAWN_EGG = ITEMS.register("jogoat_spawn_egg",
            id -> new SpawnEggItem(new Item.Properties().setId(ResourceKey.create(Registries.ITEM, id)).spawnEgg(JJKEntities.JOGOAT.get())));
    public static DeferredHolder<Item, SpawnEggItem> DAGON_SPAWN_EGG = ITEMS.register("dagon_spawn_egg",
            id -> new SpawnEggItem(new Item.Properties().setId(ResourceKey.create(Registries.ITEM, id)).spawnEgg(JJKEntities.DAGON.get())));
    public static DeferredHolder<Item, SpawnEggItem> HANAMI_SPAWN_EGG = ITEMS.register("hanami_spawn_egg",
            id -> new SpawnEggItem(new Item.Properties().setId(ResourceKey.create(Registries.ITEM, id)).spawnEgg(JJKEntities.HANAMI.get())));
    public static DeferredHolder<Item, SpawnEggItem> RUGBY_FIELD_CURSE_SPAWN_EGG = ITEMS.register("rugby_field_curse_spawn_egg",
            id -> new SpawnEggItem(new Item.Properties().setId(ResourceKey.create(Registries.ITEM, id)).spawnEgg(JJKEntities.RUGBY_FIELD_CURSE.get())));
    public static DeferredHolder<Item, SpawnEggItem> FISH_CURSE_SPAWN_EGG = ITEMS.register("fish_curse_spawn_egg",
            id -> new SpawnEggItem(new Item.Properties().setId(ResourceKey.create(Registries.ITEM, id)).spawnEgg(JJKEntities.FISH_CURSE.get())));
    public static DeferredHolder<Item, SpawnEggItem> CYCLOPS_CURSE_SPAWN_EGG = ITEMS.register("cyclops_curse_spawn_egg",
            id -> new SpawnEggItem(new Item.Properties().setId(ResourceKey.create(Registries.ITEM, id)).spawnEgg(JJKEntities.CYCLOPS_CURSE.get())));
    public static DeferredHolder<Item, SpawnEggItem> KUCHISAKE_ONNA_SPAWN_EGG = ITEMS.register("kuchisake_onna_spawn_egg",
            id -> new SpawnEggItem(new Item.Properties().setId(ResourceKey.create(Registries.ITEM, id)).spawnEgg(JJKEntities.KUCHISAKE_ONNA.get())));
    public static DeferredHolder<Item, SpawnEggItem> ZOMBA_CURSE_SPAWN_EGG = ITEMS.register("zomba_curse_spawn_egg",
            id -> new SpawnEggItem(new Item.Properties().setId(ResourceKey.create(Registries.ITEM, id)).spawnEgg(JJKEntities.ZOMBA_CURSE.get())));
    public static DeferredHolder<Item, SpawnEggItem> WORM_CURSE_SPAWN_EGG = ITEMS.register("worm_curse_spawn_egg",
            id -> new SpawnEggItem(new Item.Properties().setId(ResourceKey.create(Registries.ITEM, id)).spawnEgg(JJKEntities.WORM_CURSE.get())));
    public static DeferredHolder<Item, SpawnEggItem> FELINE_CURSE_SPAWN_EGG = ITEMS.register("feline_curse_spawn_egg",
            id -> new SpawnEggItem(new Item.Properties().setId(ResourceKey.create(Registries.ITEM, id)).spawnEgg(JJKEntities.FELINE_CURSE.get())));
    public static DeferredHolder<Item, SpawnEggItem> FUGLY_CURSE_SPAWN_EGG = ITEMS.register("fugly_curse_spawn_egg",
            id -> new SpawnEggItem(new Item.Properties().setId(ResourceKey.create(Registries.ITEM, id)).spawnEgg(JJKEntities.FUGLY_CURSE.get())));
    public static DeferredHolder<Item, SpawnEggItem> BIRD_CURSE_SPAWN_EGG = ITEMS.register("bird_curse_spawn_egg",
            id -> new SpawnEggItem(new Item.Properties().setId(ResourceKey.create(Registries.ITEM, id)).spawnEgg(JJKEntities.BIRD_CURSE.get())));
    public static DeferredHolder<Item, SpawnEggItem> FINGER_BEARER_SPAWN_EGG = ITEMS.register("finger_bearer_spawn_egg",
            id -> new SpawnEggItem(new Item.Properties().setId(ResourceKey.create(Registries.ITEM, id)).spawnEgg(JJKEntities.FINGER_BEARER.get())));
    public static DeferredHolder<Item, SpawnEggItem> RAINBOW_DRAGON_SPAWN_EGG = ITEMS.register("rainbow_dragon_spawn_egg",
            id -> new SpawnEggItem(new Item.Properties().setId(ResourceKey.create(Registries.ITEM, id)).spawnEgg(JJKEntities.RAINBOW_DRAGON.get())));
    public static DeferredHolder<Item, SpawnEggItem> DINO_CURSE_SPAWN_EGG = ITEMS.register("dino_curse_spawn_egg",
            id -> new SpawnEggItem(new Item.Properties().setId(ResourceKey.create(Registries.ITEM, id)).spawnEgg(JJKEntities.DINO_CURSE.get())));
    public static DeferredHolder<Item, SpawnEggItem> KO_GUY_SPAWN_EGG = ITEMS.register("ko_guy_spawn_egg",
            id -> new SpawnEggItem(new Item.Properties().setId(ResourceKey.create(Registries.ITEM, id)).spawnEgg(JJKEntities.KO_GUY.get())));

    private static Item.Properties equippable(Item.Properties properties, EquipmentSlot slot, String asset) {
        return properties.component(DataComponents.EQUIPPABLE, Equippable.builder(slot)
                .setEquipSound(SoundEvents.ARMOR_EQUIP_LEATHER)
                .setAsset(ResourceKey.create(EquipmentAssets.ROOT_ID, Identifier.fromNamespaceAndPath(JujutsuKaisen.MOD_ID, asset)))
                .setDamageOnHurt(false)
                .build());
    }
}
