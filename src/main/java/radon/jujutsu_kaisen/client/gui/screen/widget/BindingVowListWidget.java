package radon.jujutsu_kaisen.client.gui.screen.widget;


import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.ObjectSelectionList;
import net.minecraft.locale.Language;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.FormattedText;
import org.jetbrains.annotations.NotNull;
import radon.jujutsu_kaisen.binding_vow.BindingVow;

public class BindingVowListWidget extends JJKSelectionList<BindingVow, BindingVowListWidget.Entry> {
    public BindingVowListWidget(IBuilder<BindingVow, Entry> builder, ICallback<Entry> callback, Minecraft minecraft, int width, int height, int x, int y) {
        super(builder, callback, minecraft, width, height, x, y);
    }

    @Override
    public void refreshList() {
        super.refreshList();

        this.builder.build(this::addEntry, BindingVowListWidget.Entry::new);
    }

    public class Entry extends ObjectSelectionList.Entry<Entry> {
        private final BindingVow vow;

        Entry(BindingVow pact) {
            this.vow = pact;
        }

        public BindingVow get() {
            return this.vow;
        }

        @Override
        public void extractContent(@NotNull GuiGraphicsExtractor pGuiGraphics, int pMouseX, int pMouseY, boolean pHovering, float pPartialTick) {
            FormattedText formatted = FormattedText.of(this.vow.getName().getString());

            int delta = BindingVowListWidget.this.minecraft.font.width(formatted) - getWidth();

            formatted = BindingVowListWidget.this.minecraft.font.substrByWidth(formatted, getWidth());

            if (delta > 0) {
                String text = formatted.getString();
                formatted = FormattedText.of(String.format("%s...", text.substring(0, Math.max(0, text.length() - 3))));
            }
            pGuiGraphics.text(BindingVowListWidget.this.minecraft.font, Language.getInstance()
                            .getVisualOrder(FormattedText.composite(formatted)),
                    getX() + 3, getY() + 2, 0xFFFFFFFF, false);
        }

        @Override
        public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
            BindingVowListWidget.this.callback.setSelected(this);
            BindingVowListWidget.this.setSelected(this);
            return false;
        }

        @Override
        public @NotNull Component getNarration() {
            return this.vow.getName();
        }
    }
}
