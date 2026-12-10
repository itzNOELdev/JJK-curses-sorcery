package radon.jujutsu_kaisen.client.util;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.ByteBufferBuilder;
import com.mojang.blaze3d.vertex.MeshData;
import com.mojang.renderpearl.api.buffers.GpuBuffer;
import com.mojang.renderpearl.api.commands.RenderPass;
import com.mojang.renderpearl.api.pipeline.PrimitiveTopology;
import com.mojang.renderpearl.api.vertex.VertexFormat;

import java.util.function.Consumer;

public final class GpuMesh implements AutoCloseable {
    private final GpuBuffer vertices;
    private final RenderSystem.AutoStorageIndexBuffer indices;
    private final int indexCount;
    private final int vertexCount;

    public GpuMesh(String label, int count, VertexFormat format, PrimitiveTopology topology, Consumer<BufferBuilder> emit) {
        try (ByteBufferBuilder bytes = ByteBufferBuilder.exactlySized(count * format.getVertexSize())) {
            BufferBuilder builder = new BufferBuilder(bytes, topology, format);
            emit.accept(builder);
            try (MeshData mesh = builder.buildOrThrow()) {
                this.vertices = RenderSystem.getDevice().createBuffer(() -> label, GpuBuffer.USAGE_VERTEX, mesh.vertexBuffer());
                this.indexCount = mesh.drawState().indexCount();
                this.vertexCount = mesh.drawState().vertexCount();
                this.indices = topology == PrimitiveTopology.QUADS ? RenderSystem.getSequentialBuffer(topology) : null;
            }
        }
    }

    public void prepare() {
        if (this.indices != null) this.indices.getBuffer(this.indexCount);
    }

    public void draw(RenderPass pass) {
        pass.setVertexBuffer(0, this.vertices.slice());
        if (this.indices == null) {
            pass.draw(this.vertexCount, 1, 0, 0);
        } else {
            pass.setIndexBuffer(this.indices.getBuffer(), this.indices.type());
            pass.drawIndexed(this.indexCount, 1, 0, 0, 0);
        }
    }

    @Override
    public void close() {
        this.vertices.close();
    }
}
