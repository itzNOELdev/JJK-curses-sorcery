package radon.jujutsu_kaisen.data.projection_sorcery;


import net.minecraft.world.phys.Vec3;
import radon.jujutsu_kaisen.data.AttachmentData;

import java.util.AbstractMap;
import java.util.List;

public interface IProjectionSorceryData extends AttachmentData {
    void tick();

    List<AbstractMap.SimpleEntry<Vec3, Float>> getFrames();

    void addFrame(Vec3 frame, float yaw);

    void removeFrame(AbstractMap.SimpleEntry<Vec3, Float> frame);

    void resetFrames();

    int getSpeedStacks();

    void addSpeedStack();

    void resetSpeedStacks();
}
