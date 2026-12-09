package radon.jujutsu_kaisen.client;

import com.mojang.blaze3d.vertex.ByteBufferBuilder;
import net.minecraft.client.renderer.MultiBufferSource;

import java.util.function.Consumer;

public class MultiBufferSourceSingleton {
    private static final int BUFFER_BUILDER_CAPACITY = 786432;
    private static final MultiBufferSource.BufferSource bufferSource = MultiBufferSource.immediate(new ByteBufferBuilder(BUFFER_BUILDER_CAPACITY));

    public static void use(Consumer<MultiBufferSource.BufferSource> consumer) {
        try {
            consumer.accept(bufferSource);
        } finally {
            bufferSource.endBatch();
        }
    }
}
