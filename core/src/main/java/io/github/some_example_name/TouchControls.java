package io.github.some_example_name;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.GlyphLayout;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.math.Rectangle;

public final class TouchControls {
    public boolean enabled;

    public final Rectangle left = new Rectangle();
    public final Rectangle right = new Rectangle();
    public final Rectangle jump = new Rectangle();
    public final Rectangle mine = new Rectangle();
    public final Rectangle place = new Rectangle();
    public final Rectangle torch = new Rectangle();

    private boolean jumpHeld;
    private boolean mineHeld;
    private boolean placeHeld;
    private boolean torchHeld;
    private boolean jumpPressed;
    private boolean minePressed;
    private boolean placePressed;
    private boolean torchPressed;
    private float s = 1f;

    public void layout(float width, float height) {
        s = GameFonts.uiScale();
        float fit = Math.min(1f, width / (1000f * s));
        float u = s * fit;
        float size = 84f * u;
        float small = 68f * u;
        float gap = 14f * u;
        float margin = 14f * u;

        left.set(margin, margin, size, size);
        right.set(margin + size + gap, margin, size, size);
        jump.set(width - margin - size - gap - small, margin, size + gap + small * 0.5f, size);
        mine.set(width - margin - size * 2f - gap * 2f - small, margin, size, size);
        place.set(width - margin - size * 2f - gap * 2f - small, margin + size + gap, size, size);
        torch.set(width - margin - size * 3f - gap * 3f - small, margin, small, small);
    }

    /** Polls touch state; call once per frame before reading the controls. */
    public void update() {
        jumpPressed = pressedNow(jump) && !jumpHeld;
        minePressed = pressedNow(mine) && !mineHeld;
        placePressed = pressedNow(place) && !placeHeld;
        torchPressed = pressedNow(torch) && !torchHeld;
        jumpHeld = pressedNow(jump);
        mineHeld = pressedNow(mine);
        placeHeld = pressedNow(place);
        torchHeld = pressedNow(torch);
    }

    public int moveAxis() {
        int axis = 0;
        if (pressedNow(left)) {
            axis -= 1;
        }
        if (pressedNow(right)) {
            axis += 1;
        }
        return axis;
    }

    public boolean jumpJustPressed() {
        return jumpPressed;
    }

    public boolean mineJustPressed() {
        return minePressed;
    }

    public boolean placeJustPressed() {
        return placePressed;
    }

    public boolean torchJustPressed() {
        return torchPressed;
    }

    public boolean jumpHeld() {
        return jumpHeld;
    }

    public boolean contains(float x, float y) {
        return left.contains(x, y) || right.contains(x, y) || jump.contains(x, y)
            || mine.contains(x, y) || place.contains(x, y) || torch.contains(x, y);
    }

    public void draw(ShapeRenderer shapes, SpriteBatch batch, BitmapFont font) {
        if (!enabled) {
            return;
        }
        shapes.begin(ShapeRenderer.ShapeType.Filled);
        button(shapes, left);
        button(shapes, right);
        button(shapes, jump);
        button(shapes, mine);
        button(shapes, place);
        button(shapes, torch);
        shapes.end();

        batch.begin();
        font.setColor(Color.WHITE);
        font.getData().setScale(1.6f);
        label(batch, font, "<", left);
        label(batch, font, ">", right);
        label(batch, font, "^", jump);
        font.getData().setScale(1.1f);
        label(batch, font, "Бить", mine);
        label(batch, font, "Ставить", place);
        label(batch, font, "Факел", torch);
        font.getData().setScale(1f);
        batch.end();
    }

    private void button(ShapeRenderer shapes, Rectangle r) {
        float light = pressedNow(r) ? 0.55f : 0.3f;
        shapes.setColor(0f, 0f, 0f, 0.35f);
        shapes.rect(r.x + 3f * s, r.y - 3f * s, r.width, r.height);
        shapes.setColor(light, light, light + 0.08f, 0.45f);
        shapes.rect(r.x, r.y, r.width, r.height);
    }

    private static void label(SpriteBatch batch, BitmapFont font, String text, Rectangle r) {
        GlyphLayout layout = new GlyphLayout(font, text);
        font.draw(batch, layout, r.x + (r.width - layout.width) * 0.5f, r.y + (r.height + layout.height) * 0.5f);
    }

    private static boolean pressedNow(Rectangle r) {
        int pointers = Math.min(Gdx.input.getMaxPointers(), 10);
        float height = Gdx.graphics.getHeight();
        for (int i = 0; i < pointers; i++) {
            if (Gdx.input.isTouched(i) && r.contains(Gdx.input.getX(i), height - Gdx.input.getY(i))) {
                return true;
            }
        }
        return false;
    }
}
