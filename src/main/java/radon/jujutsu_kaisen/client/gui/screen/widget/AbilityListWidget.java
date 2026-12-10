package radon.jujutsu_kaisen.client.gui.screen.widget;


import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.ObjectSelectionList;
import net.minecraft.locale.Language;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.FormattedText;
import org.jetbrains.annotations.NotNull;
import radon.jujutsu_kaisen.ability.Ability;

public class AbilityListWidget extends JJKSelectionList<Ability, AbilityListWidget.Entry> {
    public AbilityListWidget(IBuilder<Ability, Entry> builder, ICallback<Entry> callback, Minecraft minecraft, int width, int height, int x, int y) {
        super(builder, callback, minecraft, width, height, x, y);
    }

    @Override
    public void refreshList() {
        super.refreshList();

        this.builder.build(this::addEntry, AbilityListWidget.Entry::new);
    }

    public class Entry extends ObjectSelectionList.Entry<Entry> {
        private final Ability ability;

        Entry(Ability ability) {
            this.ability = ability;
        }

        public Ability get() {
            return this.ability;
        }

        @Override
        public void extractContent(@NotNull GuiGraphicsExtractor pGuiGraphics, int pMouseX, int pMouseY, boolean pHovering, float pPartialTick) {
            FormattedText formatted = FormattedText.of(this.ability.getName().getString());

            int delta = AbilityListWidget.this.minecraft.font.width(formatted) - getWidth();

            formatted = AbilityListWidget.this.minecraft.font.substrByWidth(formatted, getWidth());

            if (delta > 0) {
                String text = formatted.getString();
                formatted = FormattedText.of(String.format("%s...", text.substring(0, Math.max(0, text.length() - 3))));
            }
            pGuiGraphics.text(AbilityListWidget.this.minecraft.font, Language.getInstance()
                            .getVisualOrder(FormattedText.composite(formatted)),
                    getX() + 3, getY() + 2, 0xFFFFFFFF, false);
        }

        @Override
        public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
            AbilityListWidget.this.callback.setSelected(this);
            AbilityListWidget.this.setSelected(this);
            return false;
        }

        @Override
        public @NotNull Component getNarration() {
            return this.ability.getName();
        }
    }
}
