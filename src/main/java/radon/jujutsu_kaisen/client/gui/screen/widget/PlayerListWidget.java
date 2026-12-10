package radon.jujutsu_kaisen.client.gui.screen.widget;


import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.ObjectSelectionList;
import net.minecraft.client.multiplayer.PlayerInfo;
import net.minecraft.locale.Language;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.FormattedText;
import org.jetbrains.annotations.NotNull;

public class PlayerListWidget extends JJKSelectionList<PlayerInfo, PlayerListWidget.Entry> {
    public PlayerListWidget(IBuilder<PlayerInfo, Entry> builder, ICallback<Entry> callback, Minecraft minecraft, int width, int height, int x, int y) {
        super(builder, callback, minecraft, width, height, x, y);
    }

    @Override
    public void refreshList() {
        super.refreshList();

        this.builder.build(this::addEntry, Entry::new);
    }

    public class Entry extends ObjectSelectionList.Entry<Entry> {
        private final PlayerInfo player;

        Entry(PlayerInfo player) {
            this.player = player;
        }

        public PlayerInfo get() {
            return this.player;
        }

        @Override
        public void extractContent(GuiGraphicsExtractor pGuiGraphics, int pMouseX, int pMouseY, boolean pHovering, float pPartialTick) {
            pGuiGraphics.text(PlayerListWidget.this.minecraft.font, Language.getInstance().getVisualOrder(FormattedText
                            .composite(PlayerListWidget.this.minecraft.font.substrByWidth(Component.literal(this.player.getProfile().name()), PlayerListWidget.this.width))),
                    getX() + 3, getY() + 2, 0xFFFFFFFF, false);
        }

        @Override
        public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
            PlayerListWidget.this.callback.setSelected(this);
            PlayerListWidget.this.setSelected(this);
            return false;
        }

        @Override
        public @NotNull Component getNarration() {
            return Component.literal(this.player.getProfile().name());
        }
    }
}
