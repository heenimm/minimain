package io.github.some_example_name.world;

/** Blocks of the 2D mini-Minecraft world. */
public enum BlockType {
    AIR(false, false),
    GRASS(true, true),
    DIRT(true, true),
    STONE(true, true),
    COAL(true, true),
    IRON(true, true),
    WOOD(true, true),
    LEAVES(true, true),
    SAND(true, true),
    WATER(false, false),
    BEDROCK(true, false),
    NETHERRACK(true, true),
    LAVA(false, false),
    OBSIDIAN(true, true),
    PORTAL(false, false),
    TORCH(false, true);

    public final boolean solid;
    public final boolean breakable;

    BlockType(boolean solid, boolean breakable) {
        this.solid = solid;
        this.breakable = breakable;
    }
}
