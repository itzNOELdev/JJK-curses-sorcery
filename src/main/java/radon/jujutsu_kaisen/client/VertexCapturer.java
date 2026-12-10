package radon.jujutsu_kaisen.client;

import com.mojang.blaze3d.vertex.VertexConsumer;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.util.ARGB;
import net.minecraft.world.phys.Vec3;
import radon.jujutsu_kaisen.client.slice.RigidBody;

public final class VertexCapturer implements VertexConsumer {
    private final List<RigidBody.Triangle[]> cubes = new ArrayList<>();
    private final RigidBody.Triangle.TexVertex[] vertices = new RigidBody.Triangle.TexVertex[24];
    private int size;
    private Vec3 position;
    private float u;
    private float v;
    private int color = -1;

    public List<RigidBody.Triangle[]> finish() {
        this.endVertex();
        return this.cubes;
    }

    private void endVertex() {
        if (this.position == null) return;
        this.vertices[this.size++] = new RigidBody.Triangle.TexVertex(this.position, this.u, this.v, this.color);
        if (this.size == this.vertices.length) {
            RigidBody.Triangle[] triangles = new RigidBody.Triangle[12];
            for (int i = 0; i < triangles.length; i += 2) {
                int start = i * 2;
                var a = this.vertices[start];
                var b = this.vertices[start + 1];
                var c = this.vertices[start + 2];
                var d = this.vertices[start + 3];
                triangles[i] = triangle(a, b, c);
                triangles[i + 1] = triangle(c, d, a);
            }
            this.cubes.add(triangles);
            this.size = 0;
        }
        this.position = null;
    }

    private static RigidBody.Triangle triangle(RigidBody.Triangle.TexVertex a, RigidBody.Triangle.TexVertex b, RigidBody.Triangle.TexVertex c) {
        return new RigidBody.Triangle(a.pos, b.pos, c.pos, new float[]{a.u, a.v, b.u, b.v, c.u, c.v},
                new int[]{a.color, b.color, c.color});
    }

    @Override
    public VertexConsumer addVertex(float x, float y, float z) {
        this.endVertex();
        this.position = new Vec3(x, y, z);
        this.u = this.v = 0.0F;
        this.color = -1;
        return this;
    }

    @Override public VertexConsumer setUv(float u, float v) { this.u = u; this.v = v; return this; }
    @Override public VertexConsumer setColor(int r, int g, int b, int a) { return this.setColor(ARGB.color(a, r, g, b)); }
    @Override public VertexConsumer setColor(int color) { this.color = color; return this; }
    @Override public VertexConsumer setUv1(int u, int v) { return this; }
    @Override public VertexConsumer setUv2(int u, int v) { return this; }
    @Override public VertexConsumer setUv3(float u, float v) { return this; }
    @Override public VertexConsumer setNormal(float x, float y, float z) { return this; }
    @Override public VertexConsumer setLineWidth(float width) { return this; }
}
