package radon.jujutsu_kaisen.network.packet.s2c;


import net.minecraft.core.UUIDUtil;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import org.jetbrains.annotations.NotNull;
import radon.jujutsu_kaisen.JujutsuKaisen;
import radon.jujutsu_kaisen.client.visual.ClientVisualHandler;

import java.util.UUID;

public record ReceiveVisualDataS2CPacket(UUID src, ClientVisualHandler.ClientData data) implements CustomPacketPayload {
    public static final CustomPacketPayload.Type<ReceiveVisualDataS2CPacket> TYPE = new CustomPacketPayload.Type<>(Identifier.fromNamespaceAndPath(JujutsuKaisen.MOD_ID, "receive_visual_data_clientbound"));
    public static final StreamCodec<? super RegistryFriendlyByteBuf, ReceiveVisualDataS2CPacket> STREAM_CODEC = StreamCodec.composite(
            UUIDUtil.STREAM_CODEC,
            ReceiveVisualDataS2CPacket::src,
            ClientVisualHandler.ClientData.STREAM_CODEC,
            ReceiveVisualDataS2CPacket::data,
            ReceiveVisualDataS2CPacket::new
    );

    public void handle(IPayloadContext ctx) {
        ctx.enqueueWork(() -> ClientVisualHandler.receive(this.src, this.data));
    }

    @Override
    public @NotNull Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}