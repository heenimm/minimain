package io.github.some_example_name;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.Texture.TextureFilter;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.utils.Array;
import io.github.some_example_name.world.World;

import java.util.Random;

/** Walking/hopping mobs that chase and punch the player. */
public final class Enemy {
    private static final float GRAVITY = 28f;
    private static Texture zombieSkin;
    private static Texture magmaSkin;

    public final EnemyKind kind;
    public float x;
    public float y;
    public float hp;
    public boolean alive = true;

    private float vx;
    private float vy;
    private boolean onGround;
    private int patrol = 1;
    private float hopTimer;
    private float hurtFlash;
    private float attackCooldown;
    private int facing = 1;

    public Enemy(EnemyKind kind, float x, float y) {
        this.kind = kind;
        this.x = x;
        this.y = y;
        this.hp = kind.maxHp;
        this.hopTimer = 0.4f + (float) Math.random();
    }

    public static void load() {
        if (zombieSkin == null) {
            zombieSkin = makeZombie();
            magmaSkin = makeMagma();
        }
    }

    public static void unload() {
        if (zombieSkin != null) {
            zombieSkin.dispose();
            magmaSkin.dispose();
            zombieSkin = null;
            magmaSkin = null;
        }
    }

    public static Array<Enemy> spawnFor(World world) {
        load();
        Array<Enemy> list = new Array<Enemy>();
        Random random = new Random(world.seed + world.level.number * 17L);
        EnemyKind kind = world.level.nether ? EnemyKind.MAGMA : EnemyKind.ZOMBIE;
        int wanted = world.level.number == 1 ? 16
            : world.level.number == 2 ? 12
            : world.level.number == 3 ? 20
            : 16;
        int attempts = 0;
        while (list.size < wanted && attempts < 400) {
            attempts++;
            int tx = 8 + random.nextInt(World.WIDTH - 16);
            if (!world.isMobSpawnSafe(tx, kind == EnemyKind.ZOMBIE ? 2 : 1)) {
                continue;
            }
            float ex = tx + (1f - kind.width) * 0.5f;
            float ey = world.groundY(tx) + 1.05f;
            list.add(new Enemy(kind, ex, ey));
        }
        return list;
    }

    public void update(float dt, World world, Player player) {
        if (!alive) {
            return;
        }
        hurtFlash = Math.max(0f, hurtFlash - dt);
        attackCooldown = Math.max(0f, attackCooldown - dt);

        float dx = player.centerX() - centerX();
        float dy = player.centerY() - centerY();
        float dist = (float) Math.sqrt(dx * dx + dy * dy);
        boolean see = dist < kind.detectRange && !player.dead;

        if (kind == EnemyKind.ZOMBIE) {
            int dir = see ? (dx >= 0f ? 1 : -1) : patrol;
            vx = dir * kind.speed;
            facing = dir;
            vy -= GRAVITY * dt;
            if (vy < -22f) {
                vy = -22f;
            }
            float oldVx = vx;
            move(world, vx * dt, 0f);
            if (onGround && vx == 0f && oldVx != 0f) {
                vy = 7.4f;
                onGround = false;
                patrol = -patrol;
            }
            onGround = false;
            move(world, 0f, vy * dt);
        } else {
            hopTimer -= dt;
            vy -= GRAVITY * dt;
            if (vy < -22f) {
                vy = -22f;
            }
            if (onGround) {
                vx = 0f;
                if (hopTimer <= 0f) {
                    int dir = see ? (dx >= 0f ? 1 : -1) : patrol;
                    facing = dir;
                    vx = dir * kind.speed;
                    vy = 8.2f;
                    onGround = false;
                    hopTimer = 0.85f + (float) Math.random() * 0.5f;
                    if (!see && Math.random() < 0.35) {
                        patrol = -patrol;
                    }
                }
            }
            move(world, vx * dt, 0f);
            onGround = false;
            move(world, 0f, vy * dt);
        }

        if (!player.dead && attackCooldown <= 0f && overlaps(player.x, player.y, Player.WIDTH, Player.HEIGHT)) {
            player.hurt(kind.damage, centerX());
            attackCooldown = 0.85f;
        }
    }

    public void hurt(float amount) {
        if (!alive) {
            return;
        }
        hp -= amount;
        hurtFlash = 0.18f;
        if (hp <= 0f) {
            alive = false;
        }
    }

    public boolean contains(float px, float py) {
        return alive && px >= x && px <= x + kind.width && py >= y && py <= y + kind.height;
    }

    public boolean overlaps(float ox, float oy, float ow, float oh) {
        return alive && x < ox + ow && x + kind.width > ox && y < oy + oh && y + kind.height > oy;
    }

    public float centerX() {
        return x + kind.width * 0.5f;
    }

    public float centerY() {
        return y + kind.height * 0.5f;
    }

    public void draw(SpriteBatch batch, float light) {
        if (!alive) {
            return;
        }
        Texture skin = kind == EnemyKind.ZOMBIE ? zombieSkin : magmaSkin;
        if (hurtFlash > 0f) {
            batch.setColor(light, 0.45f * light, 0.45f * light, 1f);
        } else {
            batch.setColor(light, light * 0.9f, light * 0.75f, 1f);
        }
        if (facing < 0) {
            batch.draw(skin, x + kind.width, y, -kind.width, kind.height);
        } else {
            batch.draw(skin, x, y, kind.width, kind.height);
        }
        batch.setColor(Color.WHITE);
    }

    private void move(World world, float dx, float dy) {
        if (dx != 0f) {
            x += dx;
            if (world.overlapsSolid(x, y, kind.width, kind.height)) {
                if (dx > 0f) {
                    x = (float) Math.floor(x + kind.width) - kind.width - 0.001f;
                } else {
                    x = (float) Math.floor(x) + 1.001f;
                }
                vx = 0f;
            }
        }
        if (dy != 0f) {
            y += dy;
            if (world.overlapsSolid(x, y, kind.width, kind.height)) {
                if (dy > 0f) {
                    y = (float) Math.floor(y + kind.height) - kind.height - 0.001f;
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

    private static Texture makeZombie() {
        Pixmap pixmap = new Pixmap(8, 20, Pixmap.Format.RGBA8888);
        pixmap.setColor(0.42f, 0.62f, 0.32f, 1f);
        pixmap.fillRectangle(1, 0, 6, 6);
        pixmap.setColor(0.22f, 0.38f, 0.28f, 1f);
        pixmap.fillRectangle(1, 6, 6, 8);
        pixmap.setColor(0.32f, 0.5f, 0.28f, 1f);
        pixmap.fillRectangle(0, 7, 2, 6);
        pixmap.fillRectangle(6, 7, 2, 6);
        pixmap.setColor(0.28f, 0.32f, 0.42f, 1f);
        pixmap.fillRectangle(1, 14, 3, 6);
        pixmap.fillRectangle(4, 14, 3, 6);
        pixmap.setColor(0.12f, 0.12f, 0.12f, 1f);
        pixmap.fillRectangle(2, 2, 1, 1);
        pixmap.fillRectangle(5, 2, 1, 1);
        pixmap.setColor(0.35f, 0.12f, 0.12f, 1f);
        pixmap.fillRectangle(3, 4, 2, 1);
        return toTexture(pixmap);
    }

    private static Texture makeMagma() {
        Pixmap pixmap = new Pixmap(12, 12, Pixmap.Format.RGBA8888);
        pixmap.setColor(0.72f, 0.22f, 0.08f, 1f);
        pixmap.fillRectangle(0, 0, 12, 12);
        pixmap.setColor(0.95f, 0.55f, 0.12f, 1f);
        pixmap.fillRectangle(1, 1, 10, 10);
        pixmap.setColor(0.45f, 0.1f, 0.04f, 1f);
        pixmap.fillRectangle(2, 3, 2, 2);
        pixmap.fillRectangle(8, 3, 2, 2);
        pixmap.fillRectangle(4, 8, 4, 2);
        pixmap.setColor(1f, 0.85f, 0.35f, 1f);
        pixmap.fillRectangle(3, 6, 1, 1);
        pixmap.fillRectangle(8, 7, 1, 1);
        return toTexture(pixmap);
    }

    private static Texture toTexture(Pixmap pixmap) {
        Texture texture = new Texture(pixmap);
        texture.setFilter(TextureFilter.Nearest, TextureFilter.Nearest);
        pixmap.dispose();
        return texture;
    }
}
