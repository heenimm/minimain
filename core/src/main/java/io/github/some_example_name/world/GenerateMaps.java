package io.github.some_example_name.world;

import java.nio.file.Path;
import java.nio.file.Paths;

/** Writes all level maps into assets/maps. */
public final class GenerateMaps {
    public static void main(String[] args) {
        Path dir = args.length > 0
            ? Paths.get(args[0])
            : Paths.get("assets", "maps");
        long seed = 20260822L;
        for (Level level : Level.values()) {
            World world = new World(seed, level);
            MapFile.saveToPath(world, dir.resolve(level.mapFileName));
        }
        System.out.println("Карты записаны в " + dir.toAbsolutePath());
    }
}
