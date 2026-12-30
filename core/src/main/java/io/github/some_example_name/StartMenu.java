package io.github.some_example_name;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.GlyphLayout;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.math.Rectangle;
import io.github.some_example_name.world.BlockType;
import io.github.some_example_name.world.Level;
import io.github.some_example_name.world.TileAtlas;

public final class StartMenu {
    private final Rectangle[] cards;
    private final Rectangle victoryCard = new Rectangle();
    private final Rectangle victoryButton = new Rectangle();
    private final Rectangle musicRow = new Rectangle();
    private final Rectangle soundRow = new Rectangle();
    private final GlyphLayout layout = new GlyphLayout();
    private int hovered = -1;
    private float s = 1f;
    private float cardW = 560f;
    private float cardH = 96f;

    public StartMenu() {
        cards = new Rectangle[Level.values().length];
        for (int i = 0; i < cards.length; i++) {
            cards[i] = new Rectangle();
        }
    }

    public void layout(float width, float height) {
        s = GameFonts.uiScale();
        int n = cards.length;
        float gap = u(12);
        float header = u(150);
        float footer = u(130);
        cardW = Math.min(width - u(40), u(720));
        cardH = u(110);
        float need = header + footer + n * cardH + (n - 1) * gap;
        if (need > height) {
            float shrink = height / need;
            header *= shrink;
            footer *= shrink;
            gap *= shrink;
            cardH *= shrink;
            cardW = Math.min(cardW, width - u(40) * shrink);
        }
        float x = (width - cardW) * 0.5f;
        float y = height - header - cardH;
        for (int i = 0; i < cards.length; i++) {
            cards[i].set(x, y - i * (cardH + gap), cardW, cardH);
        }
        float rowW = Math.min(u(340), width * 0.42f);
        float rowH = Math.min(u(46), footer * 0.34f);
        float rowY = Math.min(u(14), footer * 0.1f);
        musicRow.set(u(20), rowY, rowW, rowH);
        soundRow.set(width - u(20) - rowW, rowY, rowW, rowH);
    }

    public void updateHover() {
        hovered = hit(mouseX(), mouseY());
    }

    public Level clickedLevel(int score) {
        int index = hit(mouseX(), mouseY());
        if (index < 0) {
            return null;
        }
        Level level = Level.values()[index];
        return level.unlocked(score) ? level : null;
    }

    public boolean clickedVictoryMenu() {
        return victoryButton.contains(mouseX(), mouseY());
    }

    public boolean clickedMusic(float x, float y) {
        return musicRow.contains(x, y);
    }

    public boolean clickedSound(float x, float y) {
        return soundRow.contains(x, y);
    }

    public void drawVictory(SpriteBatch batch, ShapeRenderer shapes, BitmapFont font,
                            float width, float height, String levelTitle, int score, String unlockMessage) {
        float cardW = Math.min(width - u(48), u(620));
        float cardH = u(340);
        victoryCard.set((width - cardW) * 0.5f, (height - cardH) * 0.5f, cardW, cardH);
        float btnW = Math.min(cardW - u(48), u(320));
        float btnH = u(72);
        victoryButton.set(victoryCard.x + (cardW - btnW) * 0.5f, victoryCard.y + u(40), btnW, btnH);
        boolean hot = victoryButton.contains(mouseX(), mouseY());

        shapes.setProjectionMatrix(batch.getProjectionMatrix());
        shapes.begin(ShapeRenderer.ShapeType.Filled);
        shapes.setColor(0f, 0f, 0f, 0.62f);
        shapes.rect(0f, 0f, width, height);
        shapes.setColor(0f, 0f, 0f, 0.55f);
        shapes.rect(victoryCard.x + u(6), victoryCard.y - u(6), cardW, cardH);
        shapes.setColor(0.95f, 0.82f, 0.22f, 1f);
        shapes.rect(victoryCard.x - u(5), victoryCard.y - u(5), cardW + u(10), cardH + u(10));
        shapes.setColor(0.18f, 0.16f, 0.12f, 0.98f);
        shapes.rect(victoryCard.x, victoryCard.y, cardW, cardH);
        if (hot) {
            shapes.setColor(0.95f, 0.86f, 0.32f, 1f);
        } else {
            shapes.setColor(0.55f, 0.42f, 0.12f, 1f);
        }
        shapes.rect(victoryButton.x - u(3), victoryButton.y - u(3), btnW + u(6), btnH + u(6));
        shapes.setColor(hot ? 0.42f : 0.28f, hot ? 0.32f : 0.22f, 0.1f, 1f);
        shapes.rect(victoryButton.x, victoryButton.y, btnW, btnH);
        shapes.end();

        batch.begin();
        font.getData().setScale(2.2f);
        font.setColor(0.98f, 0.84f, 0.22f, 1f);
        layout.setText(font, "Победа!");
        font.draw(batch, layout, (width - layout.width) * 0.5f, victoryCard.y + cardH - u(48));

        font.getData().setScale(1.15f);
        font.setColor(0.9f, 0.9f, 0.86f, 1f);
        layout.setText(font, "Вы очистили " + levelTitle);
        font.draw(batch, layout, (width - layout.width) * 0.5f, victoryCard.y + cardH - u(110));

        font.getData().setScale(1.1f);
        font.setColor(0.95f, 0.86f, 0.4f, 1f);
        layout.setText(font, "Очки: " + score);
        font.draw(batch, layout, (width - layout.width) * 0.5f, victoryCard.y + cardH - u(150));

        if (unlockMessage != null && !unlockMessage.isEmpty()) {
            font.getData().setScale(1.05f);
            font.setColor(0.55f, 0.92f, 0.45f, 1f);
            layout.setText(font, unlockMessage);
            font.draw(batch, layout, (width - layout.width) * 0.5f, victoryCard.y + cardH - u(188));
        }

        font.getData().setScale(1.25f);
        font.setColor(1f, 1f, 0.92f, 1f);
        layout.setText(font, "В меню");
        font.draw(batch, layout,
            victoryButton.x + (btnW - layout.width) * 0.5f,
            victoryButton.y + (btnH + layout.height) * 0.5f);
        batch.end();
        font.getData().setScale(1f);
        font.setColor(Color.WHITE);
    }

    public void draw(SpriteBatch batch, ShapeRenderer shapes, BitmapFont font, TileAtlas atlas,
                     float width, float height, int score, GameAudio audio) {
        updateHover();
        drawBackground(batch, atlas, width, height);

        shapes.setProjectionMatrix(batch.getProjectionMatrix());
        shapes.begin(ShapeRenderer.ShapeType.Filled);
        for (int i = 0; i < cards.length; i++) {
            Rectangle card = cards[i];
            Level level = Level.values()[i];
            boolean open = level.unlocked(score);
            boolean hot = i == hovered && open;
            shapes.setColor(0f, 0f, 0f, 0.55f);
            shapes.rect(card.x + u(5), card.y - u(5), card.width, card.height);
            if (!open) {
                shapes.setColor(0.12f, 0.12f, 0.13f, 1f);
            } else if (hot) {
                shapes.setColor(0.95f, 0.86f, 0.32f, 1f);
            } else {
                shapes.setColor(0.18f, 0.18f, 0.2f, 1f);
            }
            shapes.rect(card.x - u(4), card.y - u(4), card.width + u(8), card.height + u(8));
            if (!open) {
                shapes.setColor(0.1f, 0.1f, 0.11f, 0.96f);
            } else {
                shapes.setColor(hot ? 0.28f : 0.16f, hot ? 0.24f : 0.16f, hot ? 0.14f : 0.17f, 0.96f);
            }
            shapes.rect(card.x, card.y, card.width, card.height);
        }
        volumeRow(shapes, musicRow);
        volumeRow(shapes, soundRow);
        shapes.end();

        float icon = Math.min(u(72), cardH - u(24));
        float textX = cards[0].x + icon + u(28);

        batch.begin();
        batch.setColor(Color.WHITE);
        font.getData().setScale(2.2f);
        font.setColor(0.98f, 0.84f, 0.22f, 1f);
        layout.setText(font, "MINI MINECRAFT");
        font.draw(batch, layout, (width - layout.width) * 0.5f, height - u(36));

        font.getData().setScale(1.2f);
        font.setColor(0.95f, 0.86f, 0.4f, 1f);
        layout.setText(font, "Очки: " + score);
        font.draw(batch, layout, (width - layout.width) * 0.5f, height - u(78));

        font.getData().setScale(1.05f);
        font.setColor(0.78f, 0.78f, 0.74f, 1f);
        layout.setText(font, "Закрытые уровни открываются за очки");
        font.draw(batch, layout, (width - layout.width) * 0.5f, height - u(108));

        for (int i = 0; i < Level.values().length; i++) {
            Level level = Level.values()[i];
            Rectangle card = cards[i];
            boolean open = level.unlocked(score);
            if (open) {
                batch.setColor(Color.WHITE);
            } else {
                batch.setColor(0.32f, 0.32f, 0.34f, 1f);
            }
            batch.draw(atlas.region(level.icon), card.x + u(16), card.y + (card.height - icon) * 0.5f, icon, icon);

            font.getData().setScale(1.35f);
            if (!open) {
                font.setColor(0.55f, 0.55f, 0.52f, 1f);
            } else {
                font.setColor(i == hovered ? 1f : 0.96f, i == hovered ? 0.92f : 0.96f, i == hovered ? 0.45f : 0.9f, 1f);
            }
            font.draw(batch, level.shortTitle + "  —  " + level.title, textX, card.y + card.height * 0.68f);

            font.getData().setScale(1.1f);
            if (!open) {
                font.setColor(0.92f, 0.55f, 0.32f, 1f);
                font.draw(batch, "Закрыто  ·  нужно " + level.unlockScore + " очков", textX, card.y + card.height * 0.34f);
            } else {
                font.setColor(0.78f, 0.78f, 0.74f, 1f);
                font.draw(batch, level.description, textX, card.y + card.height * 0.34f);
            }
        }

        font.getData().setScale(1.05f);
        font.setColor(0.7f, 0.7f, 0.66f, 1f);
        layout.setText(font, "Нажмите карточку     зомби +5     магма +8     зачистка +20");
        font.draw(batch, layout, (width - layout.width) * 0.5f, musicRow.y + musicRow.height + u(14));

        font.getData().setScale(1.05f);
        font.setColor(0.85f, 0.87f, 0.9f, 1f);
        font.draw(batch, "Музыка:  " + Math.round(audio.musicVolume() * 100f) + "%",
            musicRow.x + u(16), musicRow.y + musicRow.height * 0.5f + u(8));
        font.draw(batch, "Звуки:  " + Math.round(audio.soundVolume() * 100f) + "%",
            soundRow.x + u(16), soundRow.y + soundRow.height * 0.5f + u(8));
        batch.end();
        font.getData().setScale(1f);
        batch.setColor(Color.WHITE);
    }

    private void volumeRow(ShapeRenderer shapes, Rectangle row) {
        boolean hot = row.contains(mouseX(), mouseY());
        shapes.setColor(0f, 0f, 0f, 0.4f);
        shapes.rect(row.x + u(3), row.y - u(3), row.width, row.height);
        shapes.setColor(hot ? 0.3f : 0.2f, hot ? 0.32f : 0.22f, hot ? 0.4f : 0.3f, 0.95f);
        shapes.rect(row.x, row.y, row.width, row.height);
    }

    private float u(float px) {
        return px * s;
    }

    private void drawBackground(SpriteBatch batch, TileAtlas atlas, float width, float height) {
        float tile = u(56);
        batch.begin();
        batch.setColor(0.55f, 0.55f, 0.55f, 1f);
        for (float y = 0; y < height + tile; y += tile) {
            for (float x = 0; x < width + tile; x += tile) {
                BlockType type = ((int) (x / tile) + (int) (y / tile)) % 5 == 0 ? BlockType.STONE : BlockType.DIRT;
                if (y > height * 0.72f) {
                    type = BlockType.GRASS;
                }
                batch.draw(atlas.region(type), x, y, tile, tile);
            }
        }
        batch.end();
    }

    private int hit(float x, float y) {
        for (int i = 0; i < cards.length; i++) {
            if (cards[i].contains(x, y)) {
                return i;
            }
        }
        return -1;
    }

    private static float mouseX() {
        return Gdx.input.getX();
    }

    private static float mouseY() {
        return Gdx.graphics.getHeight() - Gdx.input.getY();
    }
}
