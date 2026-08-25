package io.github.some_example_name.world;

import java.util.Random;

/** Seeded value-noise used for hills, caves and ores. */
public final class Noise {
    private final int[] perm = new int[512];

    public Noise(long seed) {
        int[] source = new int[256];
        for (int i = 0; i < 256; i++) {
            source[i] = i;
        }
        Random random = new Random(seed);
        for (int i = 255; i > 0; i--) {
            int j = random.nextInt(i + 1);
            int tmp = source[i];
            source[i] = source[j];
            source[j] = tmp;
        }
        for (int i = 0; i < 256; i++) {
            perm[i] = perm[i + 256] = source[i];
        }
    }

    public float fbm1(float x) {
        return fbm(x, 0.37f);
    }

    public float fbm(float x, float y) {
        float sum = 0f;
        float amp = 1f;
        float freq = 1f;
        float norm = 0f;
        for (int i = 0; i < 5; i++) {
            sum += amp * value(x * freq, y * freq);
            norm += amp;
            amp *= 0.5f;
            freq *= 2f;
        }
        return sum / norm;
    }

    private float value(float x, float y) {
        int x0 = floor(x);
        int y0 = floor(y);
        float tx = fade(x - x0);
        float ty = fade(y - y0);
        float v00 = hash(x0, y0);
        float v10 = hash(x0 + 1, y0);
        float v01 = hash(x0, y0 + 1);
        float v11 = hash(x0 + 1, y0 + 1);
        return lerp(lerp(v00, v10, tx), lerp(v01, v11, tx), ty);
    }

    private float hash(int x, int y) {
        int n = perm[(perm[x & 255] + y) & 255];
        return n / 127.5f - 1f;
    }

    private static float fade(float t) {
        return t * t * (3f - 2f * t);
    }

    private static float lerp(float a, float b, float t) {
        return a + (b - a) * t;
    }

    private static int floor(float v) {
        int i = (int) v;
        return v < i ? i - 1 : i;
    }
}
