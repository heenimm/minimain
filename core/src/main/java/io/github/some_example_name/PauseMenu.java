package io.github.some_example_name;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.GlyphLayout;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.math.Rectangle;

public final class PauseMenu {
    public enum Action {
        NONE, RESUME, TO_MENU, MUSIC_VOLUME, SOUND_VOLUME, MUTE
    }

    private final Rectangle panel = new Rectangle();
    private final Rectangle resumeButton = new Rectangle();
    private final Rectangle menuButton = new Rectangle();
    private final Rectangle musicRow = new Rectangle();
    private final Rectangle soundRow = new Rectangle();
    private final Rectangle muteRow = new Rectangle();
    private final GlyphLayout layout = new GlyphLayout();
    private float s = 1f;

    public void layout(float width, float height) {
        s = GameFonts.uiScale();
        float panelW = Math.min(width - u(48), u(560));
        float rowH = u(64);
        float gap = u(14);
        float panelH = u(158) + rowH * 5f + gap * 4f + u(36);
        panel.set((width - panelW) * 0.5f, (height - panelH) * 0.5f, panelW, panelH);
        float x = panel.x + u(40);
        float w = panelW - u(80);
        float y = panel.y + panelH - u(158);
        resumeButton.set(x, y, w, rowH);
        y -= rowH + gap;
        menuButton.set(x, y, w, rowH);
        y -= rowH + gap * 1.6f;
        musicRow.set(x, y, w, rowH);
        y -= rowH + gap;
        soundRow.set(x, y, w, rowH);
        y -= rowH + gap;
        muteRow.set(x, y, w, rowH);
    }

    public Action clicked() {
        float x = Gdx.input.getX();
        float y = Gdx.graphics.getHeight() - Gdx.input.getY();
        if (resumeButton.contains(x, y)) {
            return Action.RESUME;
        }
        if (menuButton.contains(x, y)) {
            return Action.TO_MENU;
        }
        if (musicRow.contains(x, y)) {
            return Action.MUSIC_VOLUME;
        }
        if (soundRow.contains(x, y)) {
            return Action.SOUND_VOLUME;
        }
        if (muteRow.contains(x, y)) {
            return Action.MUTE;
        }
        return Action.NONE;
    }

    public void draw(SpriteBatch batch, ShapeRenderer shapes, BitmapFont font, GameAudio audio,
                     float width, float height) {
        shapes.setProjectionMatrix(batch.getProjectionMatrix());
        shapes.begin(ShapeRenderer.ShapeType.Filled);
        shapes.setColor(0f, 0f, 0f, 0.6f);
        shapes.rect(0f, 0f, width, height);
        shapes.setColor(0f, 0f, 0f, 0.55f);
        shapes.rect(panel.x + u(6), panel.y - u(6), panel.width, panel.height);
        shapes.setColor(0.3f, 0.52f, 0.85f, 1f);
        shapes.rect(panel.x - u(4), panel.y - u(4), panel.width + u(8), panel.height + u(8));
        shapes.setColor(0.13f, 0.14f, 0.18f, 0.98f);
        shapes.rect(panel.x, panel.y, panel.width, panel.height);
        bigButton(shapes, resumeButton, 0.24f, 0.5f, 0.24f);
        bigButton(shapes, menuButton, 0.5f, 0.22f, 0.2f);
        row(shapes, musicRow);
        row(shapes, soundRow);
        row(shapes, muteRow);
        shapes.end();

        batch.begin();
        font.setColor(0.85f, 0.9f, 1f, 1f);
        font.getData().setScale(2.0f);
        layout.setText(font, "Пауза");
        font.draw(batch, layout, (width - layout.width) * 0.5f, panel.y + panel.height - u(44));

        font.getData().setScale(1.2f);
        center(font, batch, "Продолжить  (Esc)", resumeButton);
        center(font, batch, "В главное меню", menuButton);

        font.getData().setScale(1.1f);
        font.setColor(0.85f, 0.87f, 0.9f, 1f);
        left(font, batch, "Музыка:  " + percent(audio.musicVolume()), musicRow);
        left(font, batch, "Звуки:  " + percent(audio.soundVolume()), soundRow);
        left(font, batch, "Отключить звук:  " + (audio.muted() ? "да" : "нет"), muteRow);
        batch.end();
        font.getData().setScale(1f);
        font.setColor(Color.WHITE);
    }

    private void bigButton(ShapeRenderer shapes, Rectangle r, float rC, float gC, float bC) {
        boolean hot = r.contains(Gdx.input.getX(), Gdx.graphics.getHeight() - Gdx.input.getY());
        shapes.setColor(hot ? rC + 0.18f : rC, hot ? gC + 0.18f : gC, hot ? bC + 0.12f : bC, 1f);
        shapes.rect(r.x, r.y, r.width, r.height);
    }

    private void row(ShapeRenderer shapes, Rectangle r) {
        boolean hot = r.contains(Gdx.input.getX(), Gdx.graphics.getHeight() - Gdx.input.getY());
        shapes.setColor(hot ? 0.3f : 0.2f, hot ? 0.32f : 0.22f, hot ? 0.4f : 0.3f, 1f);
        shapes.rect(r.x, r.y, r.width, r.height);
    }

    private void center(BitmapFont font, SpriteBatch batch, String text, Rectangle r) {
        layout.setText(font, text);
        font.draw(batch, layout, r.x + (r.width - layout.width) * 0.5f, r.y + (r.height + layout.height) * 0.5f);
    }

    private void left(BitmapFont font, SpriteBatch batch, String text, Rectangle r) {
        font.draw(batch, text, r.x + u(18), r.y + r.height * 0.5f + layout.height * 0.5f);
    }

    private static String percent(float volume) {
        return Math.round(volume * 100f) + "%";
    }

    private float u(float px) {
        return px * s;
    }
}
