package io.github.some_example_name;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.Texture.TextureFilter;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.math.Vector3;
import com.badlogic.gdx.utils.Disposable;
import io.github.some_example_name.world.BlockType;
import io.github.some_example_name.world.World;

/** Steve-like character with gravity, jumps and block targeting. */
public final class Player implements Disposable {
    public static final float WIDTH = 0.6f;
    public static final float HEIGHT = 1.8f;
    private static final float SPEED = 5.2f;
    private static final float GRAVITY = 28f;
    private static final float JUMP = 9.6f;
    private static final float REACH = 5.5f;

    public static final float MAX_HP = 10f;

    public float x;
    public float y;
    public float hp = MAX_HP;
    public boolean dead;
    public int targetX = Integer.MIN_VALUE;
    public int targetY = Integer.MIN_VALUE;
    public int placeX = Integer.MIN_VALUE;
    public int placeY = Integer.MIN_VALUE;

    private float vx;
    private float vy;
    private boolean onGround;
    private float invuln;
    private float knockback;
    private final Texture skin;

    public Player(World world) {
        this.x = world.spawnX() + 0.2f;
        this.y = world.spawnY() + 0.05f;
        this.skin = createSkin();
    }

    public void update(float dt, World world, Vector3 worldMouse) {
        invuln = Math.max(0f, invuln - dt);
        if (dead) {
            vx = 0f;
            vy -= GRAVITY * dt;
            onGround = false;
            move(world, 0f, vy * dt);
            return;
        }
        float ax = 0f;
        if (Gdx.input.isKeyPressed(Input.Keys.A) || Gdx.input.isKeyPressed(Input.Keys.LEFT)) {
            ax -= 1f;
        }
        if (Gdx.input.isKeyPressed(Input.Keys.D) || Gdx.input.isKeyPressed(Input.Keys.RIGHT)) {
            ax += 1f;
        }
        vx = ax * SPEED + knockback;
        knockback *= Math.max(0f, 1f - dt * 8f);
        if (Math.abs(knockback) < 0.15f) {
            knockback = 0f;
        }
        vy -= GRAVITY * dt;
        if (vy < -22f) {
            vy = -22f;
        }
        if (onGround && (Gdx.input.isKeyJustPressed(Input.Keys.SPACE) || Gdx.input.isKeyJustPressed(Input.Keys.W)
            || Gdx.input.isKeyJustPressed(Input.Keys.UP))) {
            vy = JUMP;
            onGround = false;
        }

        move(world, vx * dt, 0f);
        onGround = false;
        move(world, 0f, vy * dt);
        updateTarget(world, worldMouse);
    }

    public void startOn(World world) {
        vx = 0f;
        vy = 0f;
        x = world.spawnX() + 0.2f;
        y = world.spawnY() + 0.05f;
        hp = MAX_HP;
        dead = false;
        invuln = 1.2f;
        knockback = 0f;
        targetX = targetY = placeX = placeY = Integer.MIN_VALUE;
    }

    public void teleportTo(World world) {
        vx = 0f;
        vy = 0f;
        x = world.entryX() + 0.2f;
        y = world.spawnY() + 0.05f;
        invuln = 1.0f;
        targetX = targetY = placeX = placeY = Integer.MIN_VALUE;
    }

    public void hurt(float amount, float fromX) {
        if (dead || invuln > 0f) {
            return;
        }
        hp -= amount;
        invuln = 0.7f;
        float dir = centerX() >= fromX ? 1f : -1f;
        knockback = dir * 7.5f;
        vy = 4.2f;
        onGround = false;
        if (hp <= 0f) {
            hp = 0f;
            dead = true;
        }
    }

    public void respawn(World world) {
        startOn(world);
    }

    public float centerX() {
        return x + WIDTH * 0.5f;
    }

    public float centerY() {
        return y + HEIGHT * 0.5f;
    }

    public void draw(SpriteBatch batch, float light) {
        if (!dead && invuln > 0f && ((int) (invuln * 16f) % 2 == 0)) {
            batch.setColor(light, light * 0.9f, light * 0.75f, 0.35f);
        } else if (dead) {
            batch.setColor(0.7f * light, 0.2f * light, 0.2f * light, 0.85f);
        } else {
            batch.setColor(light, light * 0.92f, light * 0.78f, 1f);
        }
        batch.draw(skin, x, y, WIDTH, HEIGHT);
        batch.setColor(Color.WHITE);
    }

    private void move(World world, float dx, float dy) {
        if (dx != 0f) {
            x += dx;
            if (world.overlapsSolid(x, y, WIDTH, HEIGHT)) {
                if (dx > 0f) {
                    x = (float) Math.floor(x + WIDTH) - WIDTH - 0.001f;
                } else {
                    x = (float) Math.floor(x) + 1.001f;
                }
                vx = 0f;
            }
        }
        if (dy != 0f) {
            y += dy;
            if (world.overlapsSolid(x, y, WIDTH, HEIGHT)) {
                if (dy > 0f) {
                    y = (float) Math.floor(y + HEIGHT) - HEIGHT - 0.001f;
                } else {
                    y = (float) Math.floor(y) + 1.001f;
                    onGround = true;
                }
                vy = 0f;
            }
        }
        if (y < 1f) {
            y = 1f;
            vy = 0f;
            onGround = true;
        }
    }

    private void updateTarget(World world, Vector3 worldMouse) {
        targetX = targetY = placeX = placeY = Integer.MIN_VALUE;
        float originX = x + WIDTH * 0.5f;
        float originY = y + HEIGHT * 0.7f;
        float destX = worldMouse.x;
        float destY = worldMouse.y;
        float distX = destX - originX;
        float distY = destY - originY;
        float length = (float) Math.sqrt(distX * distX + distY * distY);
        if (length < 0.001f) {
            return;
        }
        distX /= length;
        distY /= length;
        float step = 0.08f;
        int lastAirX = Integer.MIN_VALUE;
        int lastAirY = Integer.MIN_VALUE;
        int prevTx = Integer.MIN_VALUE;
        int prevTy = Integer.MIN_VALUE;
        for (float t = 0f; t <= Math.min(length, REACH); t += step) {
            int tx = floor(originX + distX * t);
            int ty = floor(originY + distY * t);
            if (tx == prevTx && ty == prevTy) {
                continue;
            }
            prevTx = tx;
            prevTy = ty;
            BlockType block = world.get(tx, ty);
            if (block == BlockType.TORCH || block.solid) {
                targetX = tx;
                targetY = ty;
                placeX = lastAirX;
                placeY = lastAirY;
                return;
            }
            if (block == BlockType.AIR || block == BlockType.WATER) {
                lastAirX = tx;
                lastAirY = ty;
            }
        }
    }

    public boolean canPlaceAt(World world, int tx, int ty) {
        if (!world.inBounds(tx, ty)) {
            return false;
        }
        BlockType current = world.get(tx, ty);
        if (current != BlockType.AIR && current != BlockType.WATER) {
            return false;
        }
        float left = tx;
        float right = tx + 1f;
        float bottom = ty;
        float top = ty + 1f;
        return x + WIDTH <= left || x >= right || y + HEIGHT <= bottom || y >= top;
    }

    private static Texture createSkin() {
        Pixmap pixmap = new Pixmap(8, 20, Pixmap.Format.RGBA8888);
        pixmap.setColor(0.85f, 0.68f, 0.52f, 1f);
        pixmap.fillRectangle(1, 0, 6, 6);
        pixmap.setColor(0.22f, 0.22f, 0.72f, 1f);
        pixmap.fillRectangle(1, 6, 6, 8);
        pixmap.setColor(0.28f, 0.32f, 0.72f, 1f);
        pixmap.fillRectangle(0, 7, 2, 6);
        pixmap.fillRectangle(6, 7, 2, 6);
        pixmap.setColor(0.25f, 0.28f, 0.62f, 1f);
        pixmap.fillRectangle(1, 14, 3, 6);
        pixmap.fillRectangle(4, 14, 3, 6);
        pixmap.setColor(0.18f, 0.14f, 0.12f, 1f);
        pixmap.fillRectangle(1, 18, 3, 2);
        pixmap.fillRectangle(4, 18, 3, 2);
        pixmap.setColor(0.12f, 0.12f, 0.16f, 1f);
        pixmap.fillRectangle(2, 2, 1, 1);
        pixmap.fillRectangle(5, 2, 1, 1);
        Texture texture = new Texture(pixmap);
        texture.setFilter(TextureFilter.Nearest, TextureFilter.Nearest);
        pixmap.dispose();
        return texture;
    }

    private static int floor(float v) {
        int i = (int) v;
        return v < i ? i - 1 : i;
    }

    @Override
    public void dispose() {
        skin.dispose();
    }
}
