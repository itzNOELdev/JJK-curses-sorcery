package radon.jujutsu_kaisen.event;

import net.minecraft.core.registries.Registries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.AxeItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.common.util.TriState;
import net.minecraft.world.item.enchantment.Enchantments;
import radon.jujutsu_kaisen.JujutsuKaisen;
import radon.jujutsu_kaisen.data.capability.IJujutsuCapability;
import radon.jujutsu_kaisen.data.capability.JujutsuCapabilityHandler;
import radon.jujutsu_kaisen.data.sorcerer.ISorcererData;
import radon.jujutsu_kaisen.data.sorcerer.Trait;
import radon.jujutsu_kaisen.util.DamageUtil;
import radon.jujutsu_kaisen.util.HelperMethods;
import top.theillusivec4.curios.api.CuriosApi;
import top.theillusivec4.curios.api.SlotResult;
import top.theillusivec4.curios.api.event.CurioCanEquipEvent;
import top.theillusivec4.curios.api.type.capability.ICuriosItemHandler;
import java.util.Optional;

@EventBusSubscriber(modid = JujutsuKaisen.MOD_ID)
public class CuriosEventHandler {
    @SubscribeEvent
    public static void onCuriosEquip(CurioCanEquipEvent event) {
        LivingEntity entity = event.getEntity();

        IJujutsuCapability cap = entity.getCapability(JujutsuCapabilityHandler.INSTANCE);

        if (cap == null) return;

        ISorcererData data = cap.getSorcererData();

        if (!data.hasTrait(Trait.PERFECT_BODY)) return;

        if (event.getSlotContext().identifier().equals("right_hand") || event.getSlotContext().identifier().equals("left_hand")) {
            event.setEquipResult(TriState.TRUE);
        }
    }

    @SubscribeEvent
    public static void onLivingHurt(JJKDamageEvent.BeforeArmor event) {
        LivingEntity victim = event.getEntity();

        if (!(victim.level() instanceof ServerLevel level)) return;

        DamageSource source = event.getSource();

        if (!(source.getEntity() instanceof LivingEntity attacker)) return;

        IJujutsuCapability cap = attacker.getCapability(JujutsuCapabilityHandler.INSTANCE);

        if (cap == null) return;

        ISorcererData data = cap.getSorcererData();

        if (!data.hasTrait(Trait.PERFECT_BODY)) return;

        if (!DamageUtil.isMelee(source)) return;

        Optional<ICuriosItemHandler> optional = CuriosApi.getCuriosInventory(attacker);

        if (optional.isEmpty()) return;

        ICuriosItemHandler inventory = optional.get();

        String handSlot = attacker.getMainArm() == HumanoidArm.RIGHT ? "right_hand" : "left_hand";
        ItemStack stack = inventory.findCurio(handSlot, 0).map(SlotResult::stack).orElse(ItemStack.EMPTY);
        if (stack.isEmpty()) return;

        event.setAmount(EnchantmentHelper.modifyDamage(level, stack, victim, source, event.getAmount()));

        if (attacker instanceof Player player && stack.hurtEnemy(victim, player)) {
            stack.postHurtEnemy(victim, player);
        }

        if (victim instanceof Player player) {
            ItemStack using = player.isUsingItem() ? player.getUseItem() : ItemStack.EMPTY;

            if (stack.getItem() instanceof AxeItem && using.is(Items.SHIELD)) {
                var efficiency = level.registryAccess().registryOrThrow(Registries.ENCHANTMENT).getHolder(Enchantments.EFFICIENCY);
                int efficiencyLevel = efficiency.map(enchantment -> EnchantmentHelper.getEnchantmentLevel(enchantment, attacker)).orElse(0);
                float f = 0.25F + efficiencyLevel * 0.05F;

                if (HelperMethods.RANDOM.nextFloat() < f) {
                    player.getCooldowns().addCooldown(Items.SHIELD, 100);
                    attacker.level().broadcastEntityEvent(player, (byte) 30);
                }
            }
        }
    }
}
