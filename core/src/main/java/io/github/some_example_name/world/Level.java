package io.github.some_example_name.world;

/** Playable maps. Level 1 is free; the rest unlock with score. */
public enum Level {
    ONE(1, "Уровень 1", "Верхний мир", "Равнины, деревья, вода и пещеры",
        "level-1.map", 0, false, 0.86f, 0.53f, 0.81f, 0.98f, BlockType.GRASS),
    TWO(2, "Уровень 2", "Нижний мир", "Лава, незерак и портал домой",
        "level-2.map", 40, true, 0.16f, 0.28f, 0.07f, 0.07f, BlockType.NETHERRACK),
    THREE(3, "Уровень 3", "Сумеречные горы", "Тёмные пики и больше зомби",
        "level-3.map", 110, false, 0.42f, 0.16f, 0.18f, 0.32f, BlockType.STONE),
    FOUR(4, "Уровень 4", "Адская крепость", "Жарче, теснее, сильнее враги",
        "level-4.map", 200, true, 0.14f, 0.22f, 0.03f, 0.03f, BlockType.LAVA);

    public final int number;
    public final String shortTitle;
    public final String title;
    public final String description;
    public final String mapFileName;
    public final int unlockScore;
    public final boolean nether;
    public final float ambient;
    public final float skyR;
    public final float skyG;
    public final float skyB;
    public final BlockType icon;

    Level(int number, String shortTitle, String title, String description, String mapFileName,
          int unlockScore, boolean nether, float ambient,
          float skyR, float skyG, float skyB, BlockType icon) {
        this.number = number;
        this.shortTitle = shortTitle;
        this.title = title;
        this.description = description;
        this.mapFileName = mapFileName;
        this.unlockScore = unlockScore;
        this.nether = nether;
        this.ambient = ambient;
        this.skyR = skyR;
        this.skyG = skyG;
        this.skyB = skyB;
        this.icon = icon;
    }

    public boolean unlocked(int score) {
        return score >= unlockScore;
    }

    public Level pair() {
        switch (this) {
            case ONE:
                return TWO;
            case TWO:
                return ONE;
            case THREE:
                return FOUR;
            default:
                return THREE;
        }
    }
}
