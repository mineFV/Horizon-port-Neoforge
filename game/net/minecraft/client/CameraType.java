package net.minecraft.client;

/** The stand-in for the game's CameraType: from where the player looks. */
public enum CameraType {
    FIRST_PERSON, THIRD_PERSON_BACK, THIRD_PERSON_FRONT;

    public boolean isFirstPerson() {
        return this == FIRST_PERSON;
    }

    /** From the front, back at them. */
    public boolean isMirrored() {
        return this == THIRD_PERSON_FRONT;
    }
}
