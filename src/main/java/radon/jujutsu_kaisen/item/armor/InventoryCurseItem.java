package radon.jujutsu_kaisen.item.armor;


import radon.jujutsu_kaisen.client.render.item.armor.InventoryCurseRenderer;
import radon.jujutsu_kaisen.client.JJKClientExtensions;
import java.util.function.Consumer;
import com.geckolib.animatable.client.GeoRenderProvider;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ChestMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import radon.jujutsu_kaisen.item.registry.JJKDataComponentTypes;
import radon.jujutsu_kaisen.sound.JJKSounds;
import radon.jujutsu_kaisen.util.CuriosUtil;
import com.geckolib.animatable.GeoItem;
import com.geckolib.animatable.instance.AnimatableInstanceCache;
import com.geckolib.animatable.manager.AnimatableManager;
import com.geckolib.util.GeckoLibUtil;
import top.theillusivec4.curios.api.SlotContext;
import top.theillusivec4.curios.api.common.DropRule;
import top.theillusivec4.curios.api.type.capability.ICurioItem;

import java.util.List;

public class InventoryCurseItem extends Item implements GeoItem, MenuProvider, ICurioItem {
    private static final int CAPACITY = 9;

    private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);

    public InventoryCurseItem(Properties pProperties) {
        super(pProperties);
    }

    @NotNull
    @Override
    public DropRule getDropRule(SlotContext slotContext, DamageSource source, boolean recentlyHit, ItemStack stack) {
        return slotContext.entity() instanceof Player ? ICurioItem.super.getDropRule(slotContext, source, recentlyHit, stack) : DropRule.DESTROY;
    }

    @Override
    public void createGeoRenderer(Consumer<GeoRenderProvider> consumer) {
        consumer.accept(JJKClientExtensions.armorRenderer(InventoryCurseRenderer::new));
    }

    @Override
    public void registerControllers(AnimatableManager.ControllerRegistrar controllerRegistrar) {

    }

    @Override
    public AnimatableInstanceCache getAnimatableInstanceCache() {
        return this.cache;
    }

    @Override
    public @NotNull Component getDisplayName() {
        return Component.translatable(String.format("%s.desc", this.getDescriptionId()));
    }

    @Nullable
    @Override
    public AbstractContainerMenu createMenu(int pContainerId, @NotNull net.minecraft.world.entity.player.Inventory pPlayerInventory, @NotNull Player pPlayer) {
        ItemStack chest = this.getEquippedStack(pPlayer);
        List<ItemStack> inventory = chest.get(JJKDataComponentTypes.HIDDEN_INVENTORY);
        if (inventory == null) return null;

        ItemStack[] contents = new ItemStack[CAPACITY];
        for (int slot = 0; slot < contents.length; slot++) {
            contents[slot] = slot < inventory.size() ? inventory.get(slot).copy() : ItemStack.EMPTY;
        }

        SimpleContainer container = new SimpleContainer(contents) {
            @Override
            public boolean stillValid(Player player) {
                return InventoryCurseItem.this.getEquippedStack(player) == chest;
            }

            @Override
            public void setChanged() {
                chest.set(JJKDataComponentTypes.HIDDEN_INVENTORY, this.getItems().stream().map(ItemStack::copy).toList());
                pPlayer.level().playSound(null, pPlayer.getX(), pPlayer.getY(), pPlayer.getZ(),
                        JJKSounds.SWALLOW.get(), SoundSource.MASTER, 1.0F, 1.0F);
            }
        };

        return new ChestMenu(MenuType.GENERIC_9x1, pContainerId, pPlayerInventory, container, 1);
    }

    private ItemStack getEquippedStack(Player player) {
        ItemStack chest = player.getItemBySlot(EquipmentSlot.CHEST);
        return chest.is(this) ? chest : CuriosUtil.findSlot(player, "body");
    }
}
