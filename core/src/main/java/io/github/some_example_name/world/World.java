package io.github.some_example_name.world;

import java.util.Random;

/** Procedural 2D tile world: overworld hills or nether caves. */
public final class World {
    public static final int WIDTH = 256;
    public static final int HEIGHT = 96;
    public static final int SEA_LEVEL = 48;

    public final long seed;
    public final Level level;
    private final byte[] tiles;
    private final int[] heightMap;
    private int[] torchPacked = new int[0];
    private boolean torchesDirty = true;
    private int portalX;
    private int portalY;
    private int entryX;
    private int entryY;

    public World(long seed, Level level) {
        this.seed = seed;
        this.level = level;
        this.tiles = new byte[WIDTH * HEIGHT];
        this.heightMap = new int[WIDTH];
        if (level.nether) {
            generateNether(seed ^ (level == Level.TWO ? 0xC0FFEE : 0xBADC0DE));
        } else {
            generateOverworld(level == Level.ONE ? seed : seed ^ 0xA5A5A5A5L);
        }
    }

    World(long seed, Level level, byte[] tiles, int entryX, int entryY) {
        this.seed = seed;
        this.level = level;
        this.tiles = tiles;
        this.heightMap = new int[WIDTH];
        this.entryX = entryX;
        this.entryY = entryY;
        fixSpawnIfNeeded();
    }

    public static World loadOrCreate(long seed, Level level) {
        if (MapFile.exists(level)) {
            World loaded = MapFile.load(level);
            loaded.save();
            return loaded;
        }
        World world = new World(seed, level);
        world.save();
        return world;
    }

    public void save() {
        MapFile.save(this);
    }

    public BlockType get(int x, int y) {
        if (!inBounds(x, y)) {
            return BlockType.AIR;
        }
        return BlockType.values()[tiles[index(x, y)]];
    }

    public void set(int x, int y, BlockType type) {
        if (!inBounds(x, y)) {
            return;
        }
        BlockType previous = get(x, y);
        tiles[index(x, y)] = (byte) type.ordinal();
        if (previous == BlockType.TORCH || type == BlockType.TORCH) {
            torchesDirty = true;
        }
    }

    public boolean inBounds(int x, int y) {
        return x >= 0 && y >= 0 && x < WIDTH && y < HEIGHT;
    }

    public boolean isSolid(int x, int y) {
        return get(x, y).solid;
    }

    public float lightAt(float x, float y) {
        ensureTorches();
        float light = level.ambient;
        for (int i = 0; i < torchPacked.length; i++) {
            int packed = torchPacked[i];
            int tx = packed & 0xffff;
            int ty = packed >>> 16;
            float dx = x - (tx + 0.5f);
            float dy = y - (ty + 0.5f);
            float dist = (float) Math.sqrt(dx * dx + dy * dy);
            if (dist < 8.5f) {
                float falloff = 1f - dist / 8.5f;
                light = Math.max(light, 0.28f + 0.72f * falloff * falloff);
            }
        }
        int ix = (int) Math.floor(x);
        int iy = (int) Math.floor(y);
        if (get(ix, iy) == BlockType.LAVA || get(ix, iy - 1) == BlockType.LAVA) {
            light = Math.max(light, 0.62f);
        }
        if (light > 1f) {
            light = 1f;
        }
        return light;
    }

    public int torchCount() {
        ensureTorches();
        return torchPacked.length;
    }

    public int torchX(int index) {
        return torchPacked[index] & 0xffff;
    }

    public int torchY(int index) {
        return torchPacked[index] >>> 16;
    }

    private void ensureTorches() {
        if (!torchesDirty) {
            return;
        }
        int count = 0;
        for (int i = 0; i < tiles.length; i++) {
            if (tiles[i] == (byte) BlockType.TORCH.ordinal()) {
                count++;
            }
        }
        torchPacked = new int[count];
        int n = 0;
        for (int y = 0; y < HEIGHT; y++) {
            for (int x = 0; x < WIDTH; x++) {
                if (get(x, y) == BlockType.TORCH) {
                    torchPacked[n++] = x | (y << 16);
                }
            }
        }
        torchesDirty = false;
    }

    public int spawnX() {
        return level.nether ? entryX : WIDTH / 2;
    }

    public int spawnY() {
        return groundY(spawnX()) + 1;
    }

    public int entryX() {
        return entryX;
    }

    public int entryY() {
        return entryY;
    }

    public int groundY(int x) {
        if (x < 0 || x >= WIDTH) {
            return 1;
        }
        for (int y = HEIGHT - 3; y >= 1; y--) {
            if (get(x, y).solid && isOpen(x, y + 1) && isOpen(x, y + 2)) {
                return y;
            }
        }
        return 8;
    }

    private boolean isOpen(int x, int y) {
        BlockType type = get(x, y);
        return !type.solid && type != BlockType.LAVA;
    }

    private void fixSpawnIfNeeded() {
        if (!isOpen(entryX, entryY) || !isOpen(entryX, entryY + 1) || entryY < 1 || entryY >= HEIGHT - 2) {
            entryY = groundY(entryX) + 1;
        }
    }

    public boolean isMobSpawnSafe(int x, int tall) {
        if (x < 6 || x >= WIDTH - 6) {
            return false;
        }
        if (Math.abs(x - spawnX()) < 14 || Math.abs(x - entryX) < 10) {
            return false;
        }
        int ground = groundY(x);
        if (ground < 4 || ground > HEIGHT - 8) {
            return false;
        }
        BlockType feet = get(x, ground + 1);
        if (feet == BlockType.WATER || feet == BlockType.LAVA || feet == BlockType.PORTAL) {
            return false;
        }
        for (int i = 1; i <= tall; i++) {
            if (get(x, ground + i).solid) {
                return false;
            }
        }
        return true;
    }

    public boolean overlapsSolid(float x, float y, float w, float h) {
        return overlaps(x, y, w, h, true, null);
    }

    public boolean overlapsPortal(float x, float y, float w, float h) {
        return overlaps(x, y, w, h, false, BlockType.PORTAL);
    }

    private boolean overlaps(float x, float y, float w, float h, boolean solidOnly, BlockType match) {
        int x0 = floor(x);
        int y0 = floor(y);
        int x1 = floor(x + w - 0.001f);
        int y1 = floor(y + h - 0.001f);
        for (int ty = y0; ty <= y1; ty++) {
            for (int tx = x0; tx <= x1; tx++) {
                BlockType type = get(tx, ty);
                if (solidOnly && type.solid) {
                    return true;
                }
                if (match != null && type == match) {
                    return true;
                }
            }
        }
        return false;
    }

    private void generateOverworld(long seed) {
        Noise noise = new Noise(seed);
        Noise caveNoise = new Noise(seed ^ 0x9E3779B97F4A7C15L);
        Random random = new Random(seed);
        boolean mountains = level.number >= 3;

        for (int x = 0; x < WIDTH; x++) {
            float hills = noise.fbm1(x * (mountains ? 0.02f : 0.025f)) * (mountains ? 22f : 14f);
            float detail = noise.fbm1(x * 0.08f + 40f) * (mountains ? 6f : 4f);
            int surface = SEA_LEVEL + Math.round(hills + detail);
            surface = Math.max(12, Math.min(HEIGHT - 12, surface));
            heightMap[x] = surface;

            for (int y = 0; y < HEIGHT; y++) {
                BlockType type = BlockType.AIR;
                if (y <= 1 || (y == 2 && random.nextFloat() < 0.7f)) {
                    type = BlockType.BEDROCK;
                } else if (y > surface) {
                    type = y <= SEA_LEVEL ? BlockType.WATER : BlockType.AIR;
                } else if (y == surface) {
                    if (surface < SEA_LEVEL + 1) {
                        type = BlockType.SAND;
                    } else if (mountains && random.nextFloat() < 0.35f) {
                        type = BlockType.STONE;
                    } else {
                        type = BlockType.GRASS;
                    }
                } else if (y > surface - 4) {
                    type = surface < SEA_LEVEL + 1 ? BlockType.SAND : BlockType.DIRT;
                } else {
                    type = BlockType.STONE;
                    float ore = noise.fbm(x * 0.18f, y * 0.18f);
                    if (ore > 0.42f && y < surface - 6) {
                        type = BlockType.COAL;
                    } else if (ore < -0.48f && y < 36) {
                        type = BlockType.IRON;
                    }
                }
                set(x, y, type);
            }
        }

        for (int x = 0; x < WIDTH; x++) {
            for (int y = 4; y < heightMap[x] - 2; y++) {
                BlockType current = get(x, y);
                if (current != BlockType.STONE && current != BlockType.COAL && current != BlockType.IRON) {
                    continue;
                }
                float caves = caveNoise.fbm(x * 0.07f, y * 0.09f);
                float tunnels = caveNoise.fbm(x * 0.14f + 80f, y * 0.14f);
                if (caves > 0.28f || (tunnels > 0.38f && y < SEA_LEVEL - 4)) {
                    set(x, y, BlockType.AIR);
                }
            }
        }

        for (int x = 4; x < WIDTH - 4; x++) {
            int surface = heightMap[x];
            if (get(x, surface) != BlockType.GRASS) {
                continue;
            }
            if (random.nextFloat() > (mountains ? 0.035f : 0.08f)) {
                continue;
            }
            if (get(x - 1, surface + 1) == BlockType.WOOD || get(x + 1, surface + 1) == BlockType.WOOD) {
                continue;
            }
            growTree(x, surface + 1, 4 + random.nextInt(3), random);
        }

        int px = WIDTH - 18;
        buildPortal(px, heightMap[px] + 1);
        entryX = px - 6;
        entryY = standY(entryX);
    }

    private void generateNether(long seed) {
        Noise noise = new Noise(seed);
        Random random = new Random(seed);

        for (int x = 0; x < WIDTH; x++) {
            int floor = 16 + Math.round(noise.fbm1(x * 0.04f) * 7f);
            int ceiling = HEIGHT - 8 - Math.round(noise.fbm1(x * 0.05f + 20f) * 5f);
            floor = Math.max(8, Math.min(28, floor));
            ceiling = Math.max(floor + 18, Math.min(HEIGHT - 4, ceiling));
            heightMap[x] = floor;

            int lavaTop = level.number >= 4 ? 9 : 7;
            for (int y = 0; y < HEIGHT; y++) {
                BlockType type = BlockType.AIR;
                if (y <= 1 || y >= HEIGHT - 2) {
                    type = BlockType.BEDROCK;
                } else if (y < lavaTop) {
                    type = BlockType.LAVA;
                } else if (y <= floor) {
                    type = BlockType.NETHERRACK;
                    float ore = noise.fbm(x * 0.2f, y * 0.2f);
                    if (ore > 0.4f) {
                        type = BlockType.COAL;
                    } else if (ore < -0.5f) {
                        type = BlockType.IRON;
                    }
                } else if (y >= ceiling) {
                    type = BlockType.NETHERRACK;
                }
                set(x, y, type);
            }
        }

        for (int x = 0; x < WIDTH; x++) {
            for (int y = 8; y < HEIGHT - 3; y++) {
                BlockType current = get(x, y);
                if (current != BlockType.NETHERRACK && current != BlockType.COAL && current != BlockType.IRON) {
                    continue;
                }
                float caves = noise.fbm(x * 0.06f + 12f, y * 0.08f);
                if (caves > 0.22f && y > heightMap[x] - 1 && y < HEIGHT - 10) {
                    set(x, y, y < 10 ? BlockType.LAVA : BlockType.AIR);
                }
            }
        }

        for (int i = 0; i < 18; i++) {
            int gx = 20 + random.nextInt(WIDTH - 40);
            int gy = 22 + random.nextInt(40);
            int radius = 3 + random.nextInt(4);
            for (int dy = -radius; dy <= radius; dy++) {
                for (int dx = -radius; dx <= radius; dx++) {
                    if (dx * dx + dy * dy <= radius * radius && random.nextFloat() > 0.2f) {
                        int tx = gx + dx;
                        int ty = gy + dy;
                        if (get(tx, ty) == BlockType.AIR) {
                            set(tx, ty, BlockType.NETHERRACK);
                        }
                    }
                }
            }
        }

        int px = 14;
        int py = heightMap[px] + 1;
        for (int x = px - 3; x <= px + 6; x++) {
            set(x, py - 1, BlockType.NETHERRACK);
            set(x, py - 2, BlockType.NETHERRACK);
        }
        buildPortal(px, py);
        entryX = px + 6;
        entryY = standY(entryX);
        scatterTorches(random, level.number >= 4 ? 110 : 90);
    }

    private void buildPortal(int x, int y) {
        portalX = x;
        portalY = y;
        for (int dx = 0; dx < 4; dx++) {
            for (int dy = 0; dy < 5; dy++) {
                boolean frame = dx == 0 || dx == 3 || dy == 0 || dy == 4;
                set(x + dx, y + dy, frame ? BlockType.OBSIDIAN : BlockType.PORTAL);
            }
        }
        for (int dx = -1; dx < 5; dx++) {
            if (get(x + dx, y - 1) == BlockType.AIR || get(x + dx, y - 1) == BlockType.WATER
                || get(x + dx, y - 1) == BlockType.LAVA) {
                set(x + dx, y - 1, level.nether ? BlockType.NETHERRACK : BlockType.STONE);
            }
        }
    }

    private int standY(int x) {
        return groundY(x) + 1;
    }

    private void scatterTorches(Random random, int attempts) {
        int placed = 0;
        for (int i = 0; i < attempts * 40 && placed < attempts; i++) {
            int x = 4 + random.nextInt(WIDTH - 8);
            int y = groundY(x) + 2;
            if (y >= HEIGHT - 2) {
                continue;
            }
            if (get(x, y) != BlockType.AIR) {
                continue;
            }
            if (!isSolid(x - 1, y) && !isSolid(x + 1, y)) {
                continue;
            }
            set(x, y, BlockType.TORCH);
            placed++;
        }
        torchesDirty = true;
    }

    private void growTree(int x, int y, int trunk, Random random) {
        for (int i = 0; i < trunk; i++) {
            if (get(x, y + i) == BlockType.AIR) {
                set(x, y + i, BlockType.WOOD);
            }
        }
        int top = y + trunk - 1;
        for (int dy = -2; dy <= 2; dy++) {
            for (int dx = -2; dx <= 2; dx++) {
                if (Math.abs(dx) == 2 && Math.abs(dy) == 2 && random.nextBoolean()) {
                    continue;
                }
                int lx = x + dx;
                int ly = top + dy;
                if (get(lx, ly) == BlockType.AIR) {
                    set(lx, ly, BlockType.LEAVES);
                }
            }
        }
    }

    private static int index(int x, int y) {
        return y * WIDTH + x;
    }

    private static int floor(float v) {
        int i = (int) v;
        return v < i ? i - 1 : i;
    }
}
