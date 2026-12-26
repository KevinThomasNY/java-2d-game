package main;

public enum StoryStage {
    ARRIVED,
    NEEDS_SWORD,
    HAS_SWORD;

    public boolean hasSword() {
        return compareTo(HAS_SWORD) >= 0;
    }
}
