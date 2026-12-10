package radon.jujutsu_kaisen.client.gui.screen;


import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.input.KeyEvent;
import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.neoforged.neoforge.client.network.ClientPacketDistributor;
import org.jetbrains.annotations.NotNull;
import radon.jujutsu_kaisen.JujutsuKaisen;
import radon.jujutsu_kaisen.menu.BountyMenu;
import radon.jujutsu_kaisen.network.packet.c2s.RequestBountyCostC2SPacket;
import radon.jujutsu_kaisen.network.packet.c2s.SetTojiBountyC2SPacket;

public class BountyScreen extends AbstractContainerScreen<BountyMenu> {
    private static final Identifier TEXTURE = Identifier.fromNamespaceAndPath(JujutsuKaisen.MOD_ID, "textures/gui/container/bounty.png");

    private EditBox name;

    public BountyScreen(BountyMenu pMenu, Inventory pPlayerInventory, Component pTitle) {
        super(pMenu, pPlayerInventory, pTitle);
    }

    @Override
    protected void init() {
        super.init();

        int i = (this.width - this.imageWidth) / 2;
        int j = (this.height - this.imageHeight) / 2;
        this.name = new EditBox(this.font, i + 18, j + 29, 103, 12, Component.translatable(String.format("container.%s.bounty.target", JujutsuKaisen.MOD_ID)));
        this.name.setTextColor(-1);
        this.name.setTextColorUneditable(-1);
        this.name.setBordered(false);
        this.name.setMaxLength(16);
        this.name.setResponder(this::onNameChanged);
        this.name.setValue("");
        this.addRenderableWidget(this.name);
        this.setInitialFocus(this.name);

        Button button = new Button.Builder(Component.translatable(String.format("container.%s.bounty.accept", JujutsuKaisen.MOD_ID)), ignored -> {
            if (this.menu.charge()) {
                ClientPacketDistributor.sendToServer(new SetTojiBountyC2SPacket(this.name.getValue()));
                this.onClose();
            }
        }).pos(i + 59, j + 46).size(58, 16).build();
        this.addRenderableWidget(button);
    }

    private void onNameChanged(String name) {
        if (!name.isEmpty()) {
            ClientPacketDistributor.sendToServer(new RequestBountyCostC2SPacket(name));
        }
    }

    @Override
    public void resize(int pWidth, int pHeight) {
        String name = this.name.getValue();
        this.init(pWidth, pHeight);
        this.name.setValue(name);
    }

    @Override
    public boolean keyPressed(KeyEvent event) {
        if (event.key() == InputConstants.KEY_ESCAPE) {
            if (this.minecraft != null && this.minecraft.player != null) {
                this.minecraft.player.closeContainer();
            }
        }
        return this.name.keyPressed(event) || this.name.canConsumeInput() || super.keyPressed(event);
    }

    private void renderPlaceholderSlot(GuiGraphicsExtractor graphics, Slot slot) {
        int i = slot.x;
        int j = slot.y;
        String s = null;

        graphics.pose().pushMatrix();
        graphics.nextStratum();

        if (this.minecraft != null && this.minecraft.player != null) {
            ItemStack display = new ItemStack(Items.EMERALD, this.menu.getCost());
            graphics.fakeItem(display, i, j);
            graphics.itemDecorations(this.font, display, i, j, s);
        }

        graphics.pose().popMatrix();
    }

    @Override
    public void extractRenderState(@NotNull GuiGraphicsExtractor pGuiGraphics, int pMouseX, int pMouseY, float pPartialTick) {
        super.extractRenderState(pGuiGraphics, pMouseX, pMouseY, pPartialTick);

        Slot slot = this.menu.slots.get(0);

        if (!slot.hasItem()) {
            int i = this.leftPos;
            int j = this.topPos;

            pGuiGraphics.pose().pushMatrix();
            pGuiGraphics.pose().translate((float) i, (float) j);

            this.renderPlaceholderSlot(pGuiGraphics, slot);

            pGuiGraphics.pose().popMatrix();
        }
        this.extractTooltip(pGuiGraphics, pMouseX, pMouseY);
    }

    @Override
    public void extractBackground(@NotNull GuiGraphicsExtractor pGuiGraphics, int pX, int pY, float pPartialTick) {
        pGuiGraphics.blit(RenderPipelines.GUI_TEXTURED, TEXTURE, this.leftPos, this.topPos, 0, 0, this.imageWidth, this.imageHeight, 256, 256);
        pGuiGraphics.blit(RenderPipelines.GUI_TEXTURED, TEXTURE, this.leftPos + 15, this.topPos + 25, 0, this.imageHeight, 110, 16, 256, 256);
    }
}
