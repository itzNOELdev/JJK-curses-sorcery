package radon.jujutsu_kaisen.util;


import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientboundLevelParticlesPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;

public class ParticleUtil {

    private static void sendParticles(ServerLevel pLevel, ServerPlayer pPlayer, boolean pLongDistance, double pPosX, double pPosY, double pPosZ, Packet<?> pPacket) {
        if (pPlayer.level() == pLevel) {
            double maxDist = pLongDistance ? 512.0D : 32.0D;
            double dx = (pPlayer.getBlockX() + 0.5D) - pPosX;
            double dy = (pPlayer.getBlockY() + 0.5D) - pPosY;
            double dz = (pPlayer.getBlockZ() + 0.5D) - pPosZ;

            if (dx * dx + dy * dy + dz * dz < maxDist * maxDist) {
                pPlayer.connection.send(pPacket);
            }
        }
    }

    public static <T extends ParticleOptions> void sendParticle(ServerPlayer player, T pType, boolean pLongDistance, double pPosX, double pPosY, double pPosZ, double pXSpeed, double pYSpeed, double pZSpeed) {
        ClientboundLevelParticlesPacket packet = new ClientboundLevelParticlesPacket(pType, pLongDistance, false, pPosX, pPosY, pPosZ, (float) pXSpeed, (float) pYSpeed, (float) pZSpeed, 1.0F, 0);
        sendParticles(player.level(), player, pLongDistance, pPosX, pPosY, pPosZ, packet);
    }

    public static <T extends ParticleOptions> void sendParticles(ServerLevel pLevel, T pType, boolean pLongDistance, double pPosX, double pPosY, double pPosZ, double pXSpeed, double pYSpeed, double pZSpeed) {
        ClientboundLevelParticlesPacket packet = new ClientboundLevelParticlesPacket(pType, pLongDistance, false, pPosX, pPosY, pPosZ, (float) pXSpeed, (float) pYSpeed, (float) pZSpeed, 1.0F, 0);

        for (int i = 0; i < pLevel.players().size(); i++) {
            ServerPlayer player = pLevel.players().get(i);
            sendParticles(pLevel, player, pLongDistance, pPosX, pPosY, pPosZ, packet);
        }
    }
}
