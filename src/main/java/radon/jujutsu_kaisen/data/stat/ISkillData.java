package radon.jujutsu_kaisen.data.stat;


import radon.jujutsu_kaisen.data.AttachmentData;

public interface ISkillData extends AttachmentData {
    int getSkill(Skill skill);

    void setSkill(Skill skill, int level);

    void increaseSkill(Skill skill, int amount);

    void resetSkills();
}
