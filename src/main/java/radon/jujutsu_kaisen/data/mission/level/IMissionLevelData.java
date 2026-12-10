package radon.jujutsu_kaisen.data.mission.level;


import net.minecraft.core.BlockPos;
import radon.jujutsu_kaisen.data.AttachmentData;
import org.jetbrains.annotations.Nullable;
import radon.jujutsu_kaisen.data.mission.Mission;
import radon.jujutsu_kaisen.data.mission.MissionGrade;
import radon.jujutsu_kaisen.data.mission.MissionType;

import java.util.Set;
import java.util.UUID;

public interface IMissionLevelData extends AttachmentData {
    void tick();

    void register(MissionType type, MissionGrade grade, BlockPos pos);

    Set<Mission> getMissions();

    boolean isRegistered(BlockPos pos);

    @Nullable
    Mission getMission(BlockPos pos);

    boolean isTaken(Mission mission);

    void setTaken(Mission mission, UUID identifier);
}
