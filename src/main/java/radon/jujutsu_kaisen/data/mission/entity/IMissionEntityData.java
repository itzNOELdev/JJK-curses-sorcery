package radon.jujutsu_kaisen.data.mission.entity;


import radon.jujutsu_kaisen.data.AttachmentData;
import org.jetbrains.annotations.Nullable;
import radon.jujutsu_kaisen.data.mission.Mission;

public interface IMissionEntityData extends AttachmentData {
    @Nullable Mission getMission();

    void setMission(@Nullable Mission mission);
}
