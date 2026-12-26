package main;

public enum StoryStage {
    ARRIVED,
    NEEDS_SWORD,
    HAS_SWORD,
    BONE_FOUND,
    DOG_FOUND;

    public boolean hasSword() {
        return compareTo(HAS_SWORD) >= 0;
    }
}
