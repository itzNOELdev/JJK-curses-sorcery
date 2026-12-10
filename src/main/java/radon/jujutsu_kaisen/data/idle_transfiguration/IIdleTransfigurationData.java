package radon.jujutsu_kaisen.data.idle_transfiguration;


import radon.jujutsu_kaisen.data.AttachmentData;

public interface IIdleTransfigurationData extends AttachmentData {
    void tick();

    int getTransfiguredSouls();

    void increaseTransfiguredSouls();

    void decreaseTransfiguredSouls();

    void useTransfiguredSouls(int amount);
}
