package radon.jujutsu_kaisen.data.cursed_speech;


import radon.jujutsu_kaisen.data.AttachmentData;

public interface ICursedSpeechData extends AttachmentData {
    void tick();

    void hurtThroat(int cooldown);

    int getThroatDamage();

    boolean isThroatDamaged();
}
