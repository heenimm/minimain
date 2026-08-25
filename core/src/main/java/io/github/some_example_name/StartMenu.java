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
    private static final float CARD_W = 560f;
    private static final float CARD_H = 96f;
    private static final float CARD_GAP = 10f;

    private final Rectangle[] cards;
    private final Rectangle victoryCard = new Rectangle();
    private final Rectangle victoryButton = new Rectangle();
    private final GlyphLayout layout = new GlyphLayout();
    private int hovered = -1;

    public StartMenu() {
        cards = new Rectangle[Level.values().length];
        for (int i = 0; i < cards.length; i++) {
            cards[i] = new Rectangle();
        }
    }

    public void layout(float width, float height) {
        float x = (width - CARD_W) * 0.5f;
        float y = height - 168f - CARD_H;
        for (int i = 0; i < cards.length; i++) {
            cards[i].set(x, y - i * (CARD_H + CARD_GAP), CARD_W, CARD_H);
        }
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

    public void drawVictory(SpriteBatch batch, ShapeRenderer shapes, BitmapFont font,
                            float width, float height, String levelTitle, int score, String unlockMessage) {
        float cardW = 560f;
        float cardH = 320f;
        victoryCard.set((width - cardW) * 0.5f, (height - cardH) * 0.5f, cardW, cardH);
        float btnW = 280f;
        float btnH = 56f;
        victoryButton.set(victoryCard.x + (cardW - btnW) * 0.5f, victoryCard.y + 36f, btnW, btnH);
        boolean hot = victoryButton.contains(mouseX(), mouseY());

        shapes.setProjectionMatrix(batch.getProjectionMatrix());
        shapes.begin(ShapeRenderer.ShapeType.Filled);
        shapes.setColor(0f, 0f, 0f, 0.62f);
        shapes.rect(0f, 0f, width, height);
        shapes.setColor(0f, 0f, 0f, 0.55f);
        shapes.rect(victoryCard.x + 6f, victoryCard.y - 6f, cardW, cardH);
        shapes.setColor(0.95f, 0.82f, 0.22f, 1f);
        shapes.rect(victoryCard.x - 5f, victoryCard.y - 5f, cardW + 10f, cardH + 10f);
        shapes.setColor(0.18f, 0.16f, 0.12f, 0.98f);
        shapes.rect(victoryCard.x, victoryCard.y, cardW, cardH);
        if (hot) {
            shapes.setColor(0.95f, 0.86f, 0.32f, 1f);
        } else {
            shapes.setColor(0.55f, 0.42f, 0.12f, 1f);
        }
        shapes.rect(victoryButton.x - 3f, victoryButton.y - 3f, btnW + 6f, btnH + 6f);
        shapes.setColor(hot ? 0.42f : 0.28f, hot ? 0.32f : 0.22f, 0.1f, 1f);
        shapes.rect(victoryButton.x, victoryButton.y, btnW, btnH);
        shapes.end();

        batch.begin();
        font.getData().setScale(2.2f);
        font.setColor(0.98f, 0.84f, 0.22f, 1f);
        layout.setText(font, "Победа!");
        font.draw(batch, layout, (width - layout.width) * 0.5f, victoryCard.y + cardH - 42f);

        font.getData().setScale(1.15f);
        font.setColor(0.9f, 0.9f, 0.86f, 1f);
        layout.setText(font, "Вы очистили " + levelTitle);
        font.draw(batch, layout, (width - layout.width) * 0.5f, victoryCard.y + cardH - 100f);

        font.getData().setScale(1.1f);
        font.setColor(0.95f, 0.86f, 0.4f, 1f);
        layout.setText(font, "Очки: " + score);
        font.draw(batch, layout, (width - layout.width) * 0.5f, victoryCard.y + cardH - 138f);

        if (unlockMessage != null && !unlockMessage.isEmpty()) {
            font.getData().setScale(1.05f);
            font.setColor(0.55f, 0.92f, 0.45f, 1f);
            layout.setText(font, unlockMessage);
            font.draw(batch, layout, (width - layout.width) * 0.5f, victoryCard.y + cardH - 172f);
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
                     float width, float height, int score) {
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
            shapes.rect(card.x + 5f, card.y - 5f, card.width, card.height);
            if (!open) {
                shapes.setColor(0.12f, 0.12f, 0.13f, 1f);
            } else if (hot) {
                shapes.setColor(0.95f, 0.86f, 0.32f, 1f);
            } else {
                shapes.setColor(0.18f, 0.18f, 0.2f, 1f);
            }
            shapes.rect(card.x - 4f, card.y - 4f, card.width + 8f, card.height + 8f);
            if (!open) {
                shapes.setColor(0.1f, 0.1f, 0.11f, 0.96f);
            } else {
                shapes.setColor(hot ? 0.28f : 0.16f, hot ? 0.24f : 0.16f, hot ? 0.14f : 0.17f, 0.96f);
            }
            shapes.rect(card.x, card.y, card.width, card.height);
        }
        shapes.end();

        batch.begin();
        batch.setColor(Color.WHITE);
        font.getData().setScale(2.1f);
        font.setColor(0.98f, 0.84f, 0.22f, 1f);
        layout.setText(font, "MINI MINECRAFT");
        font.draw(batch, layout, (width - layout.width) * 0.5f, height - 42f);

        font.getData().setScale(1.1f);
        font.setColor(0.95f, 0.86f, 0.4f, 1f);
        layout.setText(font, "Очки: " + score);
        font.draw(batch, layout, (width - layout.width) * 0.5f, height - 82f);

        font.getData().setScale(1f);
        font.setColor(0.78f, 0.78f, 0.74f, 1f);
        layout.setText(font, "Закрытые уровни открываются за очки");
        font.draw(batch, layout, (width - layout.width) * 0.5f, height - 108f);

        for (int i = 0; i < Level.values().length; i++) {
            Level level = Level.values()[i];
            Rectangle card = cards[i];
            boolean open = level.unlocked(score);
            if (open) {
                batch.setColor(Color.WHITE);
            } else {
                batch.setColor(0.32f, 0.32f, 0.34f, 1f);
            }
            batch.draw(atlas.region(level.icon), card.x + 18f, card.y + 16f, 64f, 64f);

            font.getData().setScale(1.25f);
            if (!open) {
                font.setColor(0.55f, 0.55f, 0.52f, 1f);
            } else {
                font.setColor(i == hovered ? 1f : 0.96f, i == hovered ? 0.92f : 0.96f, i == hovered ? 0.45f : 0.9f, 1f);
            }
            font.draw(batch, level.shortTitle + "  —  " + level.title, card.x + 100f, card.y + 68f);

            font.getData().setScale(1f);
            if (!open) {
                font.setColor(0.92f, 0.55f, 0.32f, 1f);
                font.draw(batch, "Закрыто  ·  нужно " + level.unlockScore + " очков", card.x + 100f, card.y + 36f);
            } else {
                font.setColor(0.78f, 0.78f, 0.74f, 1f);
                font.draw(batch, level.description, card.x + 100f, card.y + 36f);
            }
        }

        font.getData().setScale(1f);
        font.setColor(0.7f, 0.7f, 0.66f, 1f);
        layout.setText(font, "1–4 — выбор уровня     зомби +5     магма +8     зачистка +20");
        font.draw(batch, layout, (width - layout.width) * 0.5f, 36f);
        batch.end();
        font.getData().setScale(1f);
        batch.setColor(Color.WHITE);
    }

    private void drawBackground(SpriteBatch batch, TileAtlas atlas, float width, float height) {
        float tile = 56f;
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
