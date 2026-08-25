package io.github.some_example_name;

import com.badlogic.gdx.ApplicationAdapter;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.InputAdapter;
import com.badlogic.gdx.Preferences;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.GlyphLayout;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Vector3;
import com.badlogic.gdx.utils.Array;
import com.badlogic.gdx.utils.ScreenUtils;
import io.github.some_example_name.world.BlockType;
import io.github.some_example_name.world.Level;
import io.github.some_example_name.world.TileAtlas;
import io.github.some_example_name.world.World;

/** Mini Minecraft: 2D tile world with walking, mining and building. */
public class Main extends ApplicationAdapter {
    private static final float VIEW_TILES_X = 32f;
    private static final int VICTORY_SCORE = 20;
    private static final BlockType[] HOTBAR = {
        BlockType.GRASS, BlockType.DIRT, BlockType.STONE, BlockType.WOOD,
        BlockType.TORCH, BlockType.COAL, BlockType.IRON, BlockType.SAND
    };

    private SpriteBatch batch;
    private ShapeRenderer shapes;
    private GameFonts fonts;
    private BitmapFont font;
    private GlyphLayout layout;
    private OrthographicCamera camera;
    private OrthographicCamera uiCamera;
    private TileAtlas atlas;
    private World[] worlds;
    private Array<Array<Enemy>> levelMobs;
    private World world;
    private Player player;
    private final Vector3 worldMouse = new Vector3();
    private final StartMenu startMenu = new StartMenu();
    private Preferences prefs;
    private int selected = 0;
    private int score;
    private float portalCooldown;
    private float deathTimer;
    private boolean inMenu = true;
    private boolean victory;
    private String unlockMessage = "";

    @Override
    public void create() {
        batch = new SpriteBatch();
        shapes = new ShapeRenderer();
        fonts = new GameFonts();
        font = fonts.font;
        layout = new GlyphLayout();
        camera = new OrthographicCamera();
        uiCamera = new OrthographicCamera();
        atlas = new TileAtlas();
        prefs = Gdx.app.getPreferences("mini-minecraft");
        score = prefs.getInteger("score", 0);
        long seed = System.currentTimeMillis();
        worlds = new World[Level.values().length];
        levelMobs = new Array<Array<Enemy>>();
        for (Level level : Level.values()) {
            worlds[level.ordinal()] = World.loadOrCreate(seed, level);
            levelMobs.add(Enemy.spawnFor(worlds[level.ordinal()]));
        }
        world = worlds[Level.ONE.ordinal()];
        player = new Player(world);
        resize(Gdx.graphics.getWidth(), Gdx.graphics.getHeight());
        Gdx.input.setInputProcessor(new InputAdapter() {
            @Override
            public boolean scrolled(float amountX, float amountY) {
                if (inMenu) {
                    return false;
                }
                selected = Math.floorMod(selected + (amountY > 0 ? 1 : -1), HOTBAR.length);
                return true;
            }

            @Override
            public boolean touchDown(int screenX, int screenY, int pointer, int button) {
                if (inMenu) {
                    Level picked = startMenu.clickedLevel(score);
                    if (picked != null) {
                        startLevel(picked);
                    }
                    return true;
                }
                if (victory) {
                    if (startMenu.clickedVictoryMenu()) {
                        goToMenu();
                    }
                    return true;
                }
                handleClick(button);
                return true;
            }

            @Override
            public boolean keyDown(int keycode) {
                if (inMenu) {
                    if (keycode >= Input.Keys.NUM_1 && keycode <= Input.Keys.NUM_4) {
                        startLevel(Level.values()[keycode - Input.Keys.NUM_1]);
                        return true;
                    }
                    if (keycode >= Input.Keys.NUMPAD_1 && keycode <= Input.Keys.NUMPAD_4) {
                        startLevel(Level.values()[keycode - Input.Keys.NUMPAD_1]);
                        return true;
                    }
                    return false;
                }
                if (victory) {
                    if (keycode == Input.Keys.ESCAPE || keycode == Input.Keys.ENTER
                        || keycode == Input.Keys.SPACE) {
                        goToMenu();
                    }
                    return true;
                }
                if (keycode == Input.Keys.ESCAPE) {
                    goToMenu();
                    return true;
                }
                return false;
            }
        });
    }

    @Override
    public void render() {
        float dt = Math.min(Gdx.graphics.getDeltaTime(), 0.05f);
        Gdx.gl.glEnable(GL20.GL_BLEND);
        Gdx.gl.glBlendFunc(GL20.GL_SRC_ALPHA, GL20.GL_ONE_MINUS_SRC_ALPHA);
        if (inMenu) {
            ScreenUtils.clear(0.12f, 0.1f, 0.08f, 1f);
            batch.setProjectionMatrix(uiCamera.combined);
            startMenu.draw(batch, shapes, font, atlas, Gdx.graphics.getWidth(), Gdx.graphics.getHeight(), score);
            return;
        }

        handleHotkeys();
        camera.unproject(worldMouse.set(Gdx.input.getX(), Gdx.input.getY(), 0f));
        if (!victory) {
            player.update(dt, world, worldMouse);
            updateEnemies(dt);
            updateDeath(dt);
            updatePortal(dt);
            checkVictory();
        }
        followPlayer();

        ScreenUtils.clear(world.level.skyR, world.level.skyG, world.level.skyB, 1f);
        batch.setProjectionMatrix(camera.combined);
        batch.begin();
        drawWorld();
        for (Enemy enemy : enemies()) {
            enemy.draw(batch, world.lightAt(enemy.centerX(), enemy.centerY()));
        }
        player.draw(batch, world.lightAt(player.centerX(), player.centerY()));
        batch.end();

        drawTorchGlow();
        drawTarget();
        drawUi();
        if (victory) {
            startMenu.drawVictory(batch, shapes, font, Gdx.graphics.getWidth(), Gdx.graphics.getHeight(),
                world.level.shortTitle + " — " + world.level.title, score, unlockMessage);
        }
    }

    @Override
    public void resize(int width, int height) {
        if (width <= 0 || height <= 0) {
            return;
        }
        float aspect = (float) height / (float) width;
        camera.setToOrtho(false, VIEW_TILES_X, VIEW_TILES_X * aspect);
        uiCamera.setToOrtho(false, width, height);
        startMenu.layout(width, height);
        if (!inMenu) {
            followPlayer();
        }
    }

    @Override
    public void dispose() {
        batch.dispose();
        shapes.dispose();
        fonts.dispose();
        atlas.dispose();
        for (World saved : worlds) {
            saved.save();
        }
        player.dispose();
        Enemy.unload();
    }

    private void updatePortal(float dt) {
        portalCooldown = Math.max(0f, portalCooldown - dt);
        if (portalCooldown <= 0f && !player.dead && world.overlapsPortal(player.x, player.y, Player.WIDTH, Player.HEIGHT)) {
            Level dest = world.level.pair();
            if (!dest.unlocked(score)) {
                return;
            }
            world = worlds[dest.ordinal()];
            player.teleportTo(world);
            portalCooldown = 1.6f;
        }
    }

    private Array<Enemy> enemies() {
        return levelMobs.get(world.level.ordinal());
    }

    private void updateEnemies(float dt) {
        for (Enemy enemy : enemies()) {
            enemy.update(dt, world, player);
        }
    }

    private void updateDeath(float dt) {
        if (!player.dead) {
            deathTimer = 0f;
            return;
        }
        deathTimer += dt;
        if (deathTimer >= 1.8f) {
            player.respawn(world);
            deathTimer = 0f;
        }
    }

    private void startLevel(Level level) {
        if (!level.unlocked(score)) {
            return;
        }
        world = worlds[level.ordinal()];
        levelMobs.set(level.ordinal(), Enemy.spawnFor(world));
        player.startOn(world);
        portalCooldown = 0.4f;
        victory = false;
        unlockMessage = "";
        deathTimer = 0f;
        inMenu = false;
        followPlayer();
    }

    private void addScore(int amount) {
        if (amount <= 0) {
            return;
        }
        int before = score;
        score += amount;
        prefs.putInteger("score", score);
        prefs.flush();
        String extra = unlockText(before, score);
        if (!extra.isEmpty()) {
            unlockMessage = unlockMessage.isEmpty() ? extra : unlockMessage + "   " + extra;
        }
    }

    private static String unlockText(int before, int after) {
        StringBuilder text = new StringBuilder();
        for (Level level : Level.values()) {
            if (before < level.unlockScore && after >= level.unlockScore) {
                if (text.length() > 0) {
                    text.append("   ");
                }
                text.append("Открыт ").append(level.shortTitle).append("!");
            }
        }
        return text.toString();
    }

    private void goToMenu() {
        world.save();
        victory = false;
        inMenu = true;
    }

    private void checkVictory() {
        if (player.dead) {
            return;
        }
        Array<Enemy> list = enemies();
        if (list.size == 0) {
            return;
        }
        for (Enemy enemy : list) {
            if (enemy.alive) {
                return;
            }
        }
        victory = true;
        addScore(VICTORY_SCORE);
    }

    private void handleHotkeys() {
        for (int i = 0; i < HOTBAR.length; i++) {
            if (Gdx.input.isKeyJustPressed(Input.Keys.NUM_1 + i)) {
                selected = i;
            }
        }
    }

    private void handleClick(int button) {
        if (player.dead) {
            return;
        }
        if (button == Input.Buttons.LEFT) {
            Enemy hit = enemyAlongSwing();
            if (hit != null) {
                hit.hurt(1f);
                if (!hit.alive) {
                    addScore(hit.kind.score);
                }
                return;
            }
            if (world.inBounds(player.targetX, player.targetY)) {
                BlockType block = world.get(player.targetX, player.targetY);
                if (block.breakable) {
                    world.set(player.targetX, player.targetY, BlockType.AIR);
                }
            }
        } else if (button == Input.Buttons.RIGHT) {
            if (player.canPlaceAt(world, player.placeX, player.placeY)) {
                world.set(player.placeX, player.placeY, HOTBAR[selected]);
            }
        }
    }

    private Enemy enemyAlongSwing() {
        float originX = player.centerX();
        float originY = player.y + Player.HEIGHT * 0.7f;
        float distX = worldMouse.x - originX;
        float distY = worldMouse.y - originY;
        float length = (float) Math.sqrt(distX * distX + distY * distY);
        if (length < 0.001f) {
            return null;
        }
        distX /= length;
        distY /= length;
        float reach = Math.min(length, 5.5f);
        for (float t = 0f; t <= reach; t += 0.08f) {
            float px = originX + distX * t;
            float py = originY + distY * t;
            int tx = floor(px);
            int ty = floor(py);
            if (world.get(tx, ty).solid) {
                return null;
            }
            for (Enemy enemy : enemies()) {
                if (enemy.contains(px, py)) {
                    return enemy;
                }
            }
        }
        return null;
    }

    private static int floor(float v) {
        int i = (int) v;
        return v < i ? i - 1 : i;
    }

    private void followPlayer() {
        float viewW = camera.viewportWidth;
        float viewH = camera.viewportHeight;
        float cx = player.x + Player.WIDTH * 0.5f;
        float cy = player.y + Player.HEIGHT * 0.5f + 1.2f;
        camera.position.x = MathUtils.clamp(cx, viewW * 0.5f, World.WIDTH - viewW * 0.5f);
        camera.position.y = MathUtils.clamp(cy, viewH * 0.5f, World.HEIGHT - viewH * 0.5f);
        float pixelsPerTile = Gdx.graphics.getBackBufferWidth() / camera.viewportWidth;
        camera.position.x = Math.round(camera.position.x * pixelsPerTile) / pixelsPerTile;
        camera.position.y = Math.round(camera.position.y * pixelsPerTile) / pixelsPerTile;
        camera.update();
    }

    private void drawWorld() {
        int x0 = Math.max(0, (int) (camera.position.x - camera.viewportWidth * 0.5f) - 1);
        int y0 = Math.max(0, (int) (camera.position.y - camera.viewportHeight * 0.5f) - 1);
        int x1 = Math.min(World.WIDTH - 1, (int) (camera.position.x + camera.viewportWidth * 0.5f) + 1);
        int y1 = Math.min(World.HEIGHT - 1, (int) (camera.position.y + camera.viewportHeight * 0.5f) + 1);
        batch.setColor(Color.WHITE);
        batch.disableBlending();
        drawWorldLayer(x0, y0, x1, y1, false);
        batch.enableBlending();
        drawWorldLayer(x0, y0, x1, y1, true);
    }

    private void drawWorldLayer(int x0, int y0, int x1, int y1, boolean translucent) {
        for (int y = y0; y <= y1; y++) {
            for (int x = x0; x <= x1; x++) {
                BlockType type = world.get(x, y);
                if (type == BlockType.AIR) {
                    continue;
                }
                if (isTranslucent(type) != translucent) {
                    continue;
                }
                float light = world.lightAt(x + 0.5f, y + 0.5f);
                if (type == BlockType.TORCH) {
                    batch.setColor(1f, 1f, 1f, 1f);
                } else {
                    batch.setColor(light, light * 0.9f, light * 0.72f, 1f);
                }
                batch.draw(atlas.region(type), x, y, 1f, 1f);
            }
        }
    }

    private static boolean isTranslucent(BlockType type) {
        return type == BlockType.WATER || type == BlockType.LAVA
            || type == BlockType.PORTAL || type == BlockType.LEAVES || type == BlockType.TORCH;
    }

    private void drawTorchGlow() {
        int count = world.torchCount();
        if (count == 0) {
            return;
        }
        Gdx.gl.glEnable(GL20.GL_BLEND);
        Gdx.gl.glBlendFunc(GL20.GL_SRC_ALPHA, GL20.GL_ONE);
        shapes.setProjectionMatrix(camera.combined);
        shapes.begin(ShapeRenderer.ShapeType.Filled);
        float time = Gdx.graphics.getFrameId() * 0.08f;
        for (int i = 0; i < count; i++) {
            float tx = world.torchX(i) + 0.5f;
            float ty = world.torchY(i) + 0.65f;
            float flicker = 0.85f + 0.15f * MathUtils.sin(time + i * 1.7f);
            shapes.setColor(1f, 0.55f, 0.12f, 0.16f * flicker);
            shapes.circle(tx, ty, 3.2f, 18);
            shapes.setColor(1f, 0.8f, 0.3f, 0.22f * flicker);
            shapes.circle(tx, ty, 1.35f, 14);
        }
        shapes.end();
        Gdx.gl.glBlendFunc(GL20.GL_SRC_ALPHA, GL20.GL_ONE_MINUS_SRC_ALPHA);
    }

    private void drawTarget() {
        if (!world.inBounds(player.targetX, player.targetY)) {
            return;
        }
        shapes.setProjectionMatrix(camera.combined);
        shapes.begin(ShapeRenderer.ShapeType.Line);
        shapes.setColor(1f, 1f, 1f, 0.9f);
        shapes.rect(player.targetX + 0.03f, player.targetY + 0.03f, 0.94f, 0.94f);
        shapes.end();
    }

    private void drawUi() {
        float width = Gdx.graphics.getWidth();
        float s = GameFonts.uiScale();
        float slot = 52f * s;
        float pad = 6f * s;
        float barWidth = HOTBAR.length * (slot + pad) - pad;
        float barX = (width - barWidth) * 0.5f;
        float barY = 18f * s;

        shapes.setProjectionMatrix(uiCamera.combined);
        shapes.begin(ShapeRenderer.ShapeType.Filled);
        drawHealthBar(width);
        shapes.setColor(0f, 0f, 0f, 0.45f);
        shapes.rect(barX - 10f * s, barY - 10f * s, barWidth + 20f * s, slot + 20f * s);
        for (int i = 0; i < HOTBAR.length; i++) {
            float sx = barX + i * (slot + pad);
            shapes.setColor(i == selected ? 0.95f : 0.18f, i == selected ? 0.95f : 0.18f, i == selected ? 0.95f : 0.2f, 1f);
            shapes.rect(sx - 3f * s, barY - 3f * s, slot + 6f * s, slot + 6f * s);
            shapes.setColor(0.12f, 0.12f, 0.14f, 0.9f);
            shapes.rect(sx, barY, slot, slot);
        }
        shapes.end();

        batch.setProjectionMatrix(uiCamera.combined);
        batch.begin();
        batch.setColor(Color.WHITE);
        for (int i = 0; i < HOTBAR.length; i++) {
            float sx = barX + i * (slot + pad);
            batch.draw(atlas.region(HOTBAR[i]), sx + 8f * s, barY + 8f * s, slot - 16f * s, slot - 16f * s);
        }
        font.setColor(Color.WHITE);
        font.draw(batch, world.level.shortTitle + " — " + world.level.title, 16f * s, Gdx.graphics.getHeight() - 16f * s);
        String hint;
        Level pair = world.level.pair();
        if (!pair.unlocked(score)) {
            hint = "Очки: " + score + "  ·  " + pair.shortTitle + " откроется с " + pair.unlockScore;
        } else if (world.level.nether) {
            hint = "Очки: " + score + "  ·  портал ведёт в парный мир";
        } else {
            hint = "Очки: " + score + "  ·  портал справа ведёт в парный мир";
        }
        font.draw(batch, hint, 16f * s, Gdx.graphics.getHeight() - 38f * s);
        font.draw(batch, "A/D — ходить   Пробел — прыжок   ЛКМ — бить / ломать   ПКМ — ставить   5 — факел   Esc — меню", 16f * s, Gdx.graphics.getHeight() - 60f * s);
        if (player.dead) {
            font.setColor(1f, 0.35f, 0.28f, 1f);
            layout.setText(font, "Вы погибли — возрождение...");
            font.draw(batch, layout, (width - layout.width) * 0.5f, Gdx.graphics.getHeight() * 0.55f);
            font.setColor(Color.WHITE);
        }
        layout.setText(font, "Очки " + score);
        font.draw(batch, layout, width - layout.width - 16f * s, Gdx.graphics.getHeight() - 16f * s);
        batch.end();
    }

    private void drawHealthBar(float width) {
        float s = GameFonts.uiScale();
        int hearts = (int) Player.MAX_HP;
        float size = 18f * s;
        float gap = 4f * s;
        float total = hearts * (size + gap) - gap;
        float x0 = (width - total) * 0.5f;
        float y = Gdx.graphics.getHeight() - 92f * s;
        for (int i = 0; i < hearts; i++) {
            float hx = x0 + i * (size + gap);
            shapes.setColor(0.12f, 0.08f, 0.08f, 0.85f);
            shapes.rect(hx, y, size, size);
            if (i < player.hp) {
                shapes.setColor(0.86f, 0.16f, 0.16f, 1f);
                shapes.rect(hx + 2f * s, y + 2f * s, size - 4f * s, size - 4f * s);
            }
        }
    }
}
