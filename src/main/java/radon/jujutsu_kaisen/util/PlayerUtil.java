package radon.jujutsu_kaisen.util;


import net.minecraft.advancements.AdvancementHolder;
import net.minecraft.advancements.AdvancementProgress;
import net.minecraft.resources.Identifier;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import radon.jujutsu_kaisen.JujutsuKaisen;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class PlayerUtil {
    private static final Map<String, Identifier> ADVANCEMENT_IDS = new ConcurrentHashMap<>();

    private static Identifier getAdvancementId(String name) {
        return ADVANCEMENT_IDS.computeIfAbsent(name,
                key -> Identifier.fromNamespaceAndPath(JujutsuKaisen.MOD_ID, JujutsuKaisen.MOD_ID + "/" + key));
    }

    public static void giveAdvancement(ServerPlayer player, String name) {
        MinecraftServer server = player.level().getServer();

        if (server == null) return;

        AdvancementHolder advancement = server.getAdvancements().get(getAdvancementId(name));

        if (advancement != null) {
            AdvancementProgress progress = player.getAdvancements().getOrStartProgress(advancement);

            if (!progress.isDone()) {
                for (String criterion : progress.getRemainingCriteria()) {
                    player.getAdvancements().award(advancement, criterion);
                }
            }
        }
    }

    public static void removeAdvancement(ServerPlayer player, String name) {
        MinecraftServer server = player.level().getServer();

        if (server == null) return;

        AdvancementHolder advancement = server.getAdvancements().get(getAdvancementId(name));

        if (advancement != null) {
            AdvancementProgress progress = player.getAdvancements().getOrStartProgress(advancement);

            if (progress.isDone()) {
                for (String criterion : progress.getCompletedCriteria()) {
                    player.getAdvancements().revoke(advancement, criterion);
                }
            }
        }
    }
}
