package net.minecraft.client;

/** Refusing stand-in, made from the game's signatures (its API): what a mod names of it, each refusing when run. */
public enum CameraType {
    FIRST_PERSON, THIRD_PERSON_BACK, THIRD_PERSON_FRONT;

    public boolean isFirstPerson() {
        throw net.minecraft.HorizonRefused.of("net.minecraft.client.CameraType.isFirstPerson");
    }
}
