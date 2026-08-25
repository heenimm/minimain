package io.github.some_example_name.world;

import com.badlogic.gdx.Application;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.files.FileHandle;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

/** Saves and loads tile maps from assets/maps. */
public final class MapFile {
    public static final String FOLDER = "maps";

    private static final String HEADER = "MINIMAP";
    private static final char[] SYMBOLS = {
        '.', 'G', 'D', 'S', 'C', 'I', 'W', 'L', 'N', '~', 'B', 'R', '*', 'O', 'P', 'T'
    };

    private MapFile() {
    }

    public static FileHandle file(Level level) {
        FileHandle local = Gdx.files.local(FOLDER + "/" + level.mapFileName);
        if (local.exists()) {
            return local;
        }
        return Gdx.files.internal(FOLDER + "/" + level.mapFileName);
    }

    public static boolean exists(Level level) {
        return file(level).exists();
    }

    public static void save(World world) {
        String text = toText(world);
        FileHandle handle = writableHandle(world.level);
        handle.parent().mkdirs();
        handle.writeString(text, false, "UTF-8");
    }

    public static void saveToPath(World world, Path path) {
        try {
            Files.createDirectories(path.getParent());
            Files.write(path, toText(world).getBytes(StandardCharsets.UTF_8));
        } catch (Exception error) {
            throw new RuntimeException("Не удалось записать карту: " + path, error);
        }
    }

    public static String toText(World world) {
        StringBuilder out = new StringBuilder(64 + World.WIDTH * World.HEIGHT + World.HEIGHT);
        out.append(HEADER).append('\n');
        out.append("width=").append(World.WIDTH).append('\n');
        out.append("height=").append(World.HEIGHT).append('\n');
        out.append("seed=").append(world.seed).append('\n');
        out.append("level=").append(world.level.number).append('\n');
        out.append("entry=").append(world.entryX()).append(',').append(world.entryY()).append('\n');
        out.append("# .=air G=grass D=dirt S=stone C=coal I=iron W=wood L=leaves N=sand ~=water B=bedrock R=netherrack *=lava O=obsidian P=portal T=torch\n");
        for (int y = World.HEIGHT - 1; y >= 0; y--) {
            for (int x = 0; x < World.WIDTH; x++) {
                out.append(symbol(world.get(x, y)));
            }
            out.append('\n');
        }
        return out.toString();
    }

    public static World load(Level level) {
        FileHandle handle = file(level);
        String[] lines = handle.readString("UTF-8").split("\n");
        long seed = 0L;
        int entryX = World.WIDTH / 2;
        int entryY = World.SEA_LEVEL;
        int row = 0;
        byte[] tiles = new byte[World.WIDTH * World.HEIGHT];
        for (String raw : lines) {
            String line = raw.endsWith("\r") ? raw.substring(0, raw.length() - 1) : raw;
            if (line.isEmpty() || line.startsWith("# ") || line.equals("#") || line.equals(HEADER)) {
                continue;
            }
            if (line.startsWith("width=") || line.startsWith("height=") || line.startsWith("level=")) {
                continue;
            }
            if (line.startsWith("seed=")) {
                seed = Long.parseLong(line.substring(5).trim());
                continue;
            }
            if (line.startsWith("entry=")) {
                String[] parts = line.substring(6).split(",");
                entryX = Integer.parseInt(parts[0].trim());
                entryY = Integer.parseInt(parts[1].trim());
                continue;
            }
            int y = World.HEIGHT - 1 - row;
            if (y < 0 || y >= World.HEIGHT) {
                break;
            }
            int width = Math.min(World.WIDTH, line.length());
            for (int x = 0; x < width; x++) {
                tiles[y * World.WIDTH + x] = (byte) fromSymbol(line.charAt(x)).ordinal();
            }
            row++;
        }
        return new World(seed, level, tiles, entryX, entryY);
    }

    private static FileHandle writableHandle(Level level) {
        if (Gdx.app != null && Gdx.app.getType() == Application.ApplicationType.Desktop) {
            FileHandle internal = Gdx.files.internal(FOLDER + "/" + level.mapFileName);
            try {
                java.io.File file = internal.file().getAbsoluteFile();
                java.io.File parent = file.getParentFile();
                if (parent != null && (parent.isDirectory() || parent.mkdirs()) && parent.canWrite()) {
                    return Gdx.files.absolute(file.getPath());
                }
            } catch (Exception ignored) {
                // Assets may be inside a jar; fall back to local storage.
            }
        }
        FileHandle local = Gdx.files.local(FOLDER + "/" + level.mapFileName);
        local.parent().mkdirs();
        return local;
    }

    private static char symbol(BlockType type) {
        int index = type.ordinal();
        return index >= 0 && index < SYMBOLS.length ? SYMBOLS[index] : '.';
    }

    private static BlockType fromSymbol(char symbol) {
        for (int i = 0; i < SYMBOLS.length; i++) {
            if (SYMBOLS[i] == symbol) {
                return BlockType.values()[i];
            }
        }
        return BlockType.AIR;
    }
}
