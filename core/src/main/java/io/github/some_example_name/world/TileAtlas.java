package io.github.some_example_name.world;

import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.Texture.TextureFilter;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.utils.Disposable;

import java.util.Random;

/** Pixel-art block textures generated at runtime (no copyrighted Minecraft assets). */
public final class TileAtlas implements Disposable {
    public static final int TILE_PX = 16;
    private static final int PAD = 2;

    private final Texture atlas;
    private final TextureRegion[] regions;

    public TileAtlas() {
        BlockType[] types = BlockType.values();
        int cols = 4;
        int rows = (types.length + cols - 1) / cols;
        int cell = TILE_PX + PAD * 2;
        Pixmap pixmap = new Pixmap(cols * cell, rows * cell, Pixmap.Format.RGBA8888);
        pixmap.setBlending(Pixmap.Blending.None);

        for (int i = 0; i < types.length; i++) {
            int ox = (i % cols) * cell + PAD;
            int oy = (i / cols) * cell + PAD;
            paint(pixmap, ox, oy, types[i]);
            bleed(pixmap, ox, oy);
        }

        atlas = new Texture(pixmap);
        atlas.setFilter(TextureFilter.Nearest, TextureFilter.Nearest);
        pixmap.dispose();

        regions = new TextureRegion[types.length];
        for (int i = 0; i < types.length; i++) {
            int ox = (i % cols) * cell + PAD;
            int oy = (i / cols) * cell + PAD;
            regions[i] = new TextureRegion(atlas, ox, oy, TILE_PX, TILE_PX);
        }
    }

    public TextureRegion region(BlockType type) {
        return regions[type.ordinal()];
    }

    private void paint(Pixmap pixmap, int ox, int oy, BlockType type) {
        Random random = new Random(type.ordinal() * 7919L + 17L);
        switch (type) {
            case AIR:
                fill(pixmap, ox, oy, 0, 0, 0, 0, random, 0);
                break;
            case GRASS:
                fill(pixmap, ox, oy, 121, 85, 58, 255, random, 18);
                for (int y = 0; y < 5; y++) {
                    for (int x = 0; x < TILE_PX; x++) {
                        shade(pixmap, ox + x, oy + y, 86, 158, 52, 14, random);
                    }
                }
                for (int x = 0; x < TILE_PX; x++) {
                    shade(pixmap, ox + x, oy + 5, 102, 128, 48, 12, random);
                }
                break;
            case DIRT:
                fill(pixmap, ox, oy, 121, 85, 58, 255, random, 18);
                break;
            case STONE:
                fill(pixmap, ox, oy, 125, 125, 125, 255, random, 16);
                speck(pixmap, ox, oy, 90, 90, 90, 10, random);
                break;
            case COAL:
                fill(pixmap, ox, oy, 118, 118, 118, 255, random, 14);
                blob(pixmap, ox, oy, 28, 28, 28, 7, random);
                blob(pixmap, ox, oy, 22, 22, 22, 5, random);
                break;
            case IRON:
                fill(pixmap, ox, oy, 122, 122, 122, 255, random, 14);
                blob(pixmap, ox, oy, 196, 178, 148, 6, random);
                blob(pixmap, ox, oy, 168, 152, 128, 5, random);
                break;
            case WOOD:
                for (int y = 0; y < TILE_PX; y++) {
                    for (int x = 0; x < TILE_PX; x++) {
                        boolean bark = x % 4 == 0;
                        if (bark) {
                            shade(pixmap, ox + x, oy + y, 78, 52, 28, 8, random);
                        } else {
                            shade(pixmap, ox + x, oy + y, 145, 106, 58, 12, random);
                        }
                    }
                }
                break;
            case LEAVES:
                fill(pixmap, ox, oy, 0, 0, 0, 0, random, 0);
                for (int y = 0; y < TILE_PX; y++) {
                    for (int x = 0; x < TILE_PX; x++) {
                        if (random.nextFloat() > 0.18f) {
                            shade(pixmap, ox + x, oy + y, 46, 112, 38, 18, random);
                        }
                    }
                }
                break;
            case SAND:
                fill(pixmap, ox, oy, 219, 207, 145, 255, random, 16);
                speck(pixmap, ox, oy, 196, 180, 118, 8, random);
                break;
            case WATER:
                fill(pixmap, ox, oy, 52, 112, 214, 170, random, 12);
                for (int x = 0; x < TILE_PX; x++) {
                    shade(pixmap, ox + x, oy + 2, 120, 180, 240, 10, random);
                    shade(pixmap, ox + x, oy + 9, 40, 90, 190, 10, random);
                }
                break;
            case BEDROCK:
                fill(pixmap, ox, oy, 42, 42, 42, 255, random, 12);
                speck(pixmap, ox, oy, 18, 18, 18, 18, random);
                speck(pixmap, ox, oy, 70, 70, 70, 8, random);
                break;
            case NETHERRACK:
                fill(pixmap, ox, oy, 110, 42, 42, 255, random, 18);
                speck(pixmap, ox, oy, 72, 24, 24, 12, random);
                speck(pixmap, ox, oy, 148, 64, 52, 8, random);
                break;
            case LAVA:
                fill(pixmap, ox, oy, 214, 86, 18, 210, random, 16);
                for (int x = 0; x < TILE_PX; x++) {
                    shade(pixmap, ox + x, oy + 3, 255, 170, 40, 12, random);
                    shade(pixmap, ox + x, oy + 11, 160, 36, 8, 12, random);
                }
                break;
            case OBSIDIAN:
                fill(pixmap, ox, oy, 22, 12, 36, 255, random, 10);
                speck(pixmap, ox, oy, 48, 24, 72, 10, random);
                speck(pixmap, ox, oy, 8, 4, 16, 8, random);
                break;
            case PORTAL:
                fill(pixmap, ox, oy, 92, 28, 168, 200, random, 18);
                for (int y = 0; y < TILE_PX; y++) {
                    shade(pixmap, ox + 3, oy + y, 196, 120, 255, 10, random);
                    shade(pixmap, ox + 12, oy + y, 48, 8, 96, 10, random);
                }
                break;
            case TORCH:
                fill(pixmap, ox, oy, 0, 0, 0, 0, random, 0);
                for (int y = 6; y < 16; y++) {
                    shade(pixmap, ox + 7, oy + y, 110, 70, 32, 8, random);
                    shade(pixmap, ox + 8, oy + y, 92, 56, 24, 8, random);
                }
                shade(pixmap, ox + 7, oy + 4, 255, 210, 70, 6, random);
                shade(pixmap, ox + 8, oy + 4, 255, 170, 40, 6, random);
                shade(pixmap, ox + 6, oy + 5, 255, 140, 30, 6, random);
                shade(pixmap, ox + 9, oy + 5, 255, 160, 40, 6, random);
                shade(pixmap, ox + 7, oy + 3, 255, 240, 160, 6, random);
                shade(pixmap, ox + 8, oy + 3, 255, 220, 90, 6, random);
                break;
        }
    }

    private static void fill(Pixmap pixmap, int ox, int oy, int r, int g, int b, int a, Random random, int jitter) {
        for (int y = 0; y < TILE_PX; y++) {
            for (int x = 0; x < TILE_PX; x++) {
                shade(pixmap, ox + x, oy + y, r, g, b, a, jitter, random);
            }
        }
    }

    private static void shade(Pixmap pixmap, int x, int y, int r, int g, int b, int jitter, Random random) {
        shade(pixmap, x, y, r, g, b, 255, jitter, random);
    }

    private static void shade(Pixmap pixmap, int x, int y, int r, int g, int b, int a, int jitter, Random random) {
        int n = jitter == 0 ? 0 : random.nextInt(jitter * 2 + 1) - jitter;
        pixmap.setColor(clamp(r + n) / 255f, clamp(g + n) / 255f, clamp(b + n) / 255f, a / 255f);
        pixmap.drawPixel(x, y);
    }

    private static void speck(Pixmap pixmap, int ox, int oy, int r, int g, int b, int count, Random random) {
        for (int i = 0; i < count; i++) {
            shade(pixmap, ox + random.nextInt(TILE_PX), oy + random.nextInt(TILE_PX), r, g, b, 8, random);
        }
    }

    private static void blob(Pixmap pixmap, int ox, int oy, int r, int g, int b, int radius, Random random) {
        int cx = 2 + random.nextInt(TILE_PX - 4);
        int cy = 2 + random.nextInt(TILE_PX - 4);
        for (int y = -radius; y <= radius; y++) {
            for (int x = -radius; x <= radius; x++) {
                if (x * x + y * y <= radius * radius && random.nextFloat() > 0.25f) {
                    int px = cx + x;
                    int py = cy + y;
                    if (px >= 0 && py >= 0 && px < TILE_PX && py < TILE_PX) {
                        shade(pixmap, ox + px, oy + py, r, g, b, 10, random);
                    }
                }
            }
        }
    }

    private static void bleed(Pixmap pixmap, int ox, int oy) {
        for (int i = 0; i < TILE_PX; i++) {
            int left = pixmap.getPixel(ox, oy + i);
            int right = pixmap.getPixel(ox + TILE_PX - 1, oy + i);
            int top = pixmap.getPixel(ox + i, oy);
            int bottom = pixmap.getPixel(ox + i, oy + TILE_PX - 1);
            for (int p = 1; p <= PAD; p++) {
                pixmap.drawPixel(ox - p, oy + i, left);
                pixmap.drawPixel(ox + TILE_PX - 1 + p, oy + i, right);
                pixmap.drawPixel(ox + i, oy - p, top);
                pixmap.drawPixel(ox + i, oy + TILE_PX - 1 + p, bottom);
            }
        }
        int tl = pixmap.getPixel(ox, oy);
        int tr = pixmap.getPixel(ox + TILE_PX - 1, oy);
        int bl = pixmap.getPixel(ox, oy + TILE_PX - 1);
        int br = pixmap.getPixel(ox + TILE_PX - 1, oy + TILE_PX - 1);
        for (int y = 1; y <= PAD; y++) {
            for (int x = 1; x <= PAD; x++) {
                pixmap.drawPixel(ox - x, oy - y, tl);
                pixmap.drawPixel(ox + TILE_PX - 1 + x, oy - y, tr);
                pixmap.drawPixel(ox - x, oy + TILE_PX - 1 + y, bl);
                pixmap.drawPixel(ox + TILE_PX - 1 + x, oy + TILE_PX - 1 + y, br);
            }
        }
    }

    private static int clamp(int v) {
        return v < 0 ? 0 : Math.min(255, v);
    }

    @Override
    public void dispose() {
        atlas.dispose();
    }
}
