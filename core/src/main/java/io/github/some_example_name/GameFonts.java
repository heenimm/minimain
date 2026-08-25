package io.github.some_example_name;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Texture.TextureFilter;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.freetype.FreeTypeFontGenerator;
import com.badlogic.gdx.graphics.g2d.freetype.FreeTypeFontGenerator.FreeTypeFontParameter;
import com.badlogic.gdx.utils.Disposable;

/** Bitmap font with Latin + Cyrillic glyphs (default libGDX font has no Russian). */
public final class GameFonts implements Disposable {
    private static final String CYRILLIC =
        "АБВГДЕЁЖЗИЙКЛМНОПРСТУФХЦЧШЩЪЫЬЭЮЯ"
            + "абвгдеёжзийклмнопрстуфхцчшщъыьэюя"
            + "—–«»№";

    private final FreeTypeFontGenerator generator;
    public final BitmapFont font;

    public static float uiScale() {
        float width = Gdx.graphics.getWidth();
        float height = Gdx.graphics.getHeight();
        if (width <= 0f || height <= 0f) {
            return 1f;
        }
        return Math.max(1f, Math.min(width / 1280f, height / 720f));
    }

    public GameFonts() {
        generator = new FreeTypeFontGenerator(Gdx.files.internal("fonts/NotoSans-Regular.ttf"));
        FreeTypeFontParameter parameter = new FreeTypeFontParameter();
        parameter.size = Math.round(22f * uiScale());
        parameter.color = Color.WHITE;
        parameter.incremental = true;
        parameter.minFilter = TextureFilter.Linear;
        parameter.magFilter = TextureFilter.Linear;
        parameter.characters = FreeTypeFontGenerator.DEFAULT_CHARS + CYRILLIC;
        font = generator.generateFont(parameter);
        font.setUseIntegerPositions(true);
    }

    @Override
    public void dispose() {
        font.dispose();
        generator.dispose();
    }
}
