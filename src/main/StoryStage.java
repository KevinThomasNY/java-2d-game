package main;

public enum StoryStage {
    ARRIVED,
    NEEDS_SWORD,
    HAS_SWORD,
    BONE_FOUND,
    DOG_FOUND,
    THANKED,
    HOME;

    public boolean hasSword() {
        return compareTo(HAS_SWORD) >= 0;
    }

    public boolean foundDog() {
        return compareTo(DOG_FOUND) >= 0;
    }
}
