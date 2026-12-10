package radon.jujutsu_kaisen.client.gui.screen.widget;


import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.ObjectSelectionList;
import net.minecraft.locale.Language;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.FormattedText;
import org.jetbrains.annotations.NotNull;
import radon.jujutsu_kaisen.pact.Pact;

public class PactListWidget extends JJKSelectionList<Pact, PactListWidget.Entry> {
    public PactListWidget(IBuilder<Pact, Entry> builder, ICallback<Entry> callback, Minecraft minecraft, int width, int height, int x, int y) {
        super(builder, callback, minecraft, width, height, x, y);
    }

    @Override
    public void refreshList() {
        super.refreshList();

        this.builder.build(this::addEntry, PactListWidget.Entry::new);
    }

    public class Entry extends ObjectSelectionList.Entry<Entry> {
        private final Pact pact;

        Entry(Pact pact) {
            this.pact = pact;
        }

        public Pact get() {
            return this.pact;
        }

        @Override
        public void extractContent(@NotNull GuiGraphicsExtractor pGuiGraphics, int pMouseX, int pMouseY, boolean pHovering, float pPartialTick) {
            FormattedText formatted = this.pact.getName();

            int delta = PactListWidget.this.minecraft.font.width(formatted) - getWidth();

            formatted = PactListWidget.this.minecraft.font.substrByWidth(formatted, getWidth());

            if (delta > 0) {
                String text = formatted.getString();
                formatted = FormattedText.of(String.format("%s...", text.substring(0, Math.max(0, text.length() - 3))));
            }
            pGuiGraphics.text(PactListWidget.this.minecraft.font, Language.getInstance().getVisualOrder(FormattedText.composite(formatted)),
                    getX() + 3, getY() + 2, 0xFFFFFFFF, false);
        }

        @Override
        public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
            PactListWidget.this.callback.setSelected(this);
            PactListWidget.this.setSelected(this);
            return false;
        }

        @Override
        public @NotNull Component getNarration() {
            return this.pact.getName();
        }
    }
}
