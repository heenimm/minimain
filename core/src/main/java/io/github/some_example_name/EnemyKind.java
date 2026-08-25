package io.github.some_example_name;

public enum EnemyKind {
    ZOMBIE(0.6f, 1.8f, 2.15f, 4f, 1f, 18f, 5),
    MAGMA(0.9f, 0.9f, 3.4f, 3f, 2f, 16f, 8);

    public final float width;
    public final float height;
    public final float speed;
    public final float maxHp;
    public final float damage;
    public final float detectRange;
    public final int score;

    EnemyKind(float width, float height, float speed, float maxHp, float damage, float detectRange, int score) {
        this.width = width;
        this.height = height;
        this.speed = speed;
        this.maxHp = maxHp;
        this.damage = damage;
        this.detectRange = detectRange;
        this.score = score;
    }
}
