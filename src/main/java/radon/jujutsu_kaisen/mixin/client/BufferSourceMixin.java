package radon.jujutsu_kaisen.mixin.client;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.MeshData;
import com.mojang.blaze3d.vertex.VertexFormat;
import com.mojang.blaze3d.vertex.VertexFormatElement;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.util.FastColor;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import radon.jujutsu_kaisen.client.VertexCapturer;
import radon.jujutsu_kaisen.client.slice.RigidBody;

import java.nio.ByteBuffer;
import java.util.ArrayList;
import java.util.List;

@Mixin(MultiBufferSource.BufferSource.class)
public abstract class BufferSourceMixin {
    @WrapOperation(method = "endBatch(Lnet/minecraft/client/renderer/RenderType;Lcom/mojang/blaze3d/vertex/BufferBuilder;)V",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/RenderType;draw(Lcom/mojang/blaze3d/vertex/MeshData;)V"),
            require = 1, allow = 1)
    private void jujutsuKaisen$captureMesh(RenderType type, MeshData mesh, Operation<Void> draw) {
        if (VertexCapturer.capture && mesh.drawState().format() == DefaultVertexFormat.NEW_ENTITY
                && mesh.drawState().mode() == VertexFormat.Mode.QUADS) {
            jujutsuKaisen$captureCubes(type, mesh);
        }
        draw.call(type, mesh);
    }

    @Unique
    private static void jujutsuKaisen$captureCubes(RenderType type, MeshData mesh) {
        VertexFormat format = mesh.drawState().format();
        ByteBuffer buffer = mesh.vertexBuffer();
        int stride = format.getVertexSize();
        int positionOffset = format.getOffset(VertexFormatElement.POSITION);
        int colorOffset = format.getOffset(VertexFormatElement.COLOR);
        int uvOffset = format.getOffset(VertexFormatElement.UV0);
        int cubeCount = mesh.drawState().vertexCount() / 24;
        List<RigidBody.Triangle[]> cubes = new ArrayList<>(cubeCount);

        // Entity model cubes are emitted as six quads. Read vertices in emission order,
        // even when the render type has generated a sorted index buffer.
        for (int cube = 0; cube < cubeCount; cube++) {
            RigidBody.Triangle[] triangles = new RigidBody.Triangle[12];
            for (int face = 0; face < 6; face++) {
                RigidBody.Triangle.TexVertex[] vertices = new RigidBody.Triangle.TexVertex[4];
                for (int i = 0; i < vertices.length; i++) {
                    int start = (cube * 24 + face * 4 + i) * stride;
                    int pos = start + positionOffset;
                    int color = start + colorOffset;
                    int uv = start + uvOffset;
                    int tint = FastColor.ARGB32.color(buffer.get(color + 3) & 0xFF, buffer.get(color) & 0xFF,
                            buffer.get(color + 1) & 0xFF, buffer.get(color + 2) & 0xFF);
                    vertices[i] = new RigidBody.Triangle.TexVertex(
                            new Vec3(buffer.getFloat(pos), buffer.getFloat(pos + 4), buffer.getFloat(pos + 8)),
                            buffer.getFloat(uv), buffer.getFloat(uv + 4), tint);
                }
                triangles[face * 2] = jujutsuKaisen$triangle(vertices[0], vertices[1], vertices[2]);
                triangles[face * 2 + 1] = jujutsuKaisen$triangle(vertices[2], vertices[3], vertices[0]);
            }
            cubes.add(triangles);
        }

        VertexCapturer.captured.add(new VertexCapturer.Capture(type, cubes));
    }

    @Unique
    private static RigidBody.Triangle jujutsuKaisen$triangle(RigidBody.Triangle.TexVertex a,
                                                            RigidBody.Triangle.TexVertex b,
                                                            RigidBody.Triangle.TexVertex c) {
        return new RigidBody.Triangle(a.pos, b.pos, c.pos,
                new float[]{a.u, a.v, b.u, b.v, c.u, c.v}, new int[]{a.color, b.color, c.color});
    }
}
