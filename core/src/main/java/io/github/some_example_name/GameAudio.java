package io.github.some_example_name;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Preferences;
import com.badlogic.gdx.audio.Music;
import com.badlogic.gdx.audio.Sound;
import com.badlogic.gdx.files.FileHandle;
import com.badlogic.gdx.utils.Disposable;

import java.util.HashMap;
import java.util.Map;
import java.util.Random;

public final class GameAudio implements Disposable {
    private static final int SAMPLE_RATE = 22050;
    private static final float[] VOLUME_STEPS = {0f, 0.25f, 0.5f, 0.75f, 1f};

    private static final String PREF_MUSIC = "musicVolume";
    private static final String PREF_SOUND = "soundVolume";
    private static final String PREF_MUTED = "muted";

    private final Preferences prefs;
    private final Map<String, Sound> sounds = new HashMap<String, Sound>();
    private Music menuMusic;
    private Music gameMusic;
    private Music current;
    private float musicVolume;
    private float soundVolume;
    private boolean muted;

    public GameAudio(Preferences prefs) {
        this.prefs = prefs;
        musicVolume = prefs.getFloat(PREF_MUSIC, 0.5f);
        soundVolume = prefs.getFloat(PREF_SOUND, 0.8f);
        muted = prefs.getBoolean(PREF_MUTED, false);
        cacheAll();
    }

    public void playMenuMusic() {
        switchTo(menuMusic);
    }

    public void playGameMusic() {
        switchTo(gameMusic);
    }

    public void stopMusic() {
        if (current != null) {
            current.stop();
            current = null;
        }
    }

    private void switchTo(Music music) {
        if (current == music && music.isPlaying()) {
            return;
        }
        if (current != null) {
            current.stop();
        }
        current = music;
        if (music != null) {
            music.setLooping(true);
            music.setVolume(effectiveMusicVolume());
            music.play();
        }
    }

    public void play(String name) {
        Sound sound = sounds.get(name);
        if (sound != null) {
            sound.play(effectiveSoundVolume());
        }
    }

    public float musicVolume() {
        return musicVolume;
    }

    public float soundVolume() {
        return soundVolume;
    }

    public boolean muted() {
        return muted;
    }

    // 0 → 25 → 50 → 75 → 100 %
    public float cycleMusicVolume() {
        musicVolume = step(musicVolume);
        prefs.putFloat(PREF_MUSIC, musicVolume);
        prefs.flush();
        applyMusicVolume();
        return musicVolume;
    }

    public float cycleSoundVolume() {
        soundVolume = step(soundVolume);
        prefs.putFloat(PREF_SOUND, soundVolume);
        prefs.flush();
        play("click");
        return soundVolume;
    }

    public boolean toggleMute() {
        muted = !muted;
        prefs.putBoolean(PREF_MUTED, muted);
        prefs.flush();
        applyMusicVolume();
        return muted;
    }

    public void applyMusicVolume() {
        if (current != null) {
            current.setVolume(effectiveMusicVolume());
        }
    }

    private float effectiveMusicVolume() {
        return muted ? 0f : musicVolume;
    }

    private float effectiveSoundVolume() {
        return muted ? 0f : soundVolume;
    }

    private static float step(float volume) {
        int index = 0;
        for (int i = 0; i < VOLUME_STEPS.length; i++) {
            if (Math.abs(VOLUME_STEPS[i] - volume) < 0.01f) {
                index = i;
            }
        }
        return VOLUME_STEPS[(index + 1) % VOLUME_STEPS.length];
    }

    private void cacheAll() {
        FileHandle dir = Gdx.files.local("audio-cache");
        dir.mkdirs();
        sounds.put("click", loadSound(dir, "click.wav", makeClick()));
        sounds.put("break", loadSound(dir, "break.wav", makeBreak()));
        sounds.put("place", loadSound(dir, "place.wav", makePlace()));
        sounds.put("jump", loadSound(dir, "jump.wav", makeJump()));
        sounds.put("hurt", loadSound(dir, "hurt.wav", makeHurt()));
        sounds.put("hit", loadSound(dir, "hit.wav", makeHit()));
        sounds.put("die", loadSound(dir, "die.wav", makeDie()));
        sounds.put("victory", loadSound(dir, "victory.wav", makeVictory()));
        sounds.put("portal", loadSound(dir, "portal.wav", makePortal()));
        menuMusic = Gdx.audio.newMusic(writeWav(dir.child("menu_theme.wav"),
            compose(96, MENU_LEAD, MENU_BASS)));
        gameMusic = Gdx.audio.newMusic(writeWav(dir.child("game_theme.wav"),
            compose(132, GAME_LEAD, GAME_BASS)));
    }

    private static Sound loadSound(FileHandle dir, String name, short[] pcm) {
        return Gdx.audio.newSound(writeWav(dir.child(name), pcm));
    }

    private static FileHandle writeWav(FileHandle file, short[] pcm) {
        byte[] bytes = new byte[44 + pcm.length * 2];
        int i = 0;
        i = ascii(bytes, i, "RIFF");
        i = int32(bytes, i, 36 + pcm.length * 2);
        i = ascii(bytes, i, "WAVE");
        i = ascii(bytes, i, "fmt ");
        i = int32(bytes, i, 16);
        bytes[i++] = 1;
        bytes[i++] = 0;
        bytes[i++] = 1;
        bytes[i++] = 0;
        i = int32(bytes, i, SAMPLE_RATE);
        i = int32(bytes, i, SAMPLE_RATE * 2);
        bytes[i++] = 2;
        bytes[i++] = 0;
        bytes[i++] = 16;
        bytes[i++] = 0;
        i = ascii(bytes, i, "data");
        i = int32(bytes, i, pcm.length * 2);
        for (short sample : pcm) {
            bytes[i++] = (byte) (sample & 0xFF);
            bytes[i++] = (byte) ((sample >> 8) & 0xFF);
        }
        file.writeBytes(bytes, false);
        return file;
    }

    private static int ascii(byte[] bytes, int i, String text) {
        for (int c = 0; c < text.length(); c++) {
            bytes[i++] = (byte) text.charAt(c);
        }
        return i;
    }

    private static int int32(byte[] bytes, int i, int value) {
        bytes[i] = (byte) (value & 0xFF);
        bytes[i + 1] = (byte) ((value >> 8) & 0xFF);
        bytes[i + 2] = (byte) ((value >> 16) & 0xFF);
        bytes[i + 3] = (byte) ((value >> 24) & 0xFF);
        return i + 4;
    }

    // ---------------------------------------------------------------- tunes

    private static final int[] MENU_LEAD = {
        69, -1, 72, -1, 76, -1, 72, -1, 74, -1, 72, -1, 69, -1, 67, -1,
        69, -1, 72, -1, 76, -1, 79, -1, 76, -1, 74, -1, 72, -1, 71, -1,
        69, -1, 72, -1, 76, -1, 72, -1, 74, -1, 76, -1, 74, -1, 72, -1,
        67, -1, 71, -1, 74, -1, 71, -1, 69, -1, -1, -1, -1, -1, -1, -1
    };
    private static final int[] MENU_BASS = {
        45, -1, -1, -1, 45, -1, -1, -1, 43, -1, -1, -1, 43, -1, -1, -1,
        45, -1, -1, -1, 45, -1, -1, -1, 41, -1, -1, -1, 43, -1, -1, -1,
        45, -1, -1, -1, 45, -1, -1, -1, 43, -1, -1, -1, 43, -1, -1, -1,
        40, -1, -1, -1, 40, -1, -1, -1, 45, -1, -1, -1, 45, -1, 45, -1
    };
    private static final int[] GAME_LEAD = {
        72, -1, 76, -1, 79, -1, 76, -1, 81, -1, 79, -1, 76, -1, 72, -1,
        74, -1, 77, -1, 81, -1, 77, -1, 79, -1, 76, -1, 74, -1, 71, -1,
        72, -1, 76, -1, 79, -1, 84, -1, 81, -1, 79, -1, 76, -1, 79, -1,
        77, -1, 74, -1, 71, -1, 74, -1, 72, -1, -1, -1, 72, -1, -1, -1
    };
    private static final int[] GAME_BASS = {
        48, -1, -1, 48, -1, -1, 48, -1, 45, -1, -1, 45, -1, -1, 45, -1,
        50, -1, -1, 50, -1, -1, 50, -1, 47, -1, -1, 47, -1, -1, 47, -1,
        48, -1, -1, 48, -1, -1, 48, -1, 45, -1, -1, 45, -1, -1, 45, -1,
        43, -1, -1, 43, -1, -1, 47, -1, 48, -1, 48, -1, 48, -1, 47, -1
    };

    private static short[] compose(int bpm, int[] lead, int[] bass) {
        double step = 60.0 / bpm / 4.0;
        int stepSamples = (int) (step * SAMPLE_RATE);
        short[] pcm = new short[lead.length * stepSamples];
        for (int s = 0; s < lead.length; s++) {
            int offset = s * stepSamples;
            if (lead[s] > 0) {
                addSquare(pcm, offset, stepSamples, midiFreq(lead[s]), 0.20, 6.0);
            }
            if (bass[s] > 0) {
                addSquare(pcm, offset, stepSamples, midiFreq(bass[s]), 0.26, 4.0);
            }
        }
        fadeEnds(pcm, (int) (0.02 * SAMPLE_RATE));
        return pcm;
    }

    private static void addSquare(short[] pcm, int offset, int length, double freq, double amp, double decay) {
        double period = SAMPLE_RATE / freq;
        for (int i = 0; i < length && offset + i < pcm.length; i++) {
            double t = (double) i / SAMPLE_RATE;
            double envelope = Math.exp(-decay * t / (length / (double) SAMPLE_RATE) * 3.0);
            double wave = ((i % period) < period * 0.5 ? 1.0 : -1.0) * amp * envelope;
            pcm[offset + i] = (short) Math.max(-30000, Math.min(30000, pcm[offset + i] + wave * 30000));
        }
    }

    private static short[] makeClick() {
        return tone(0.05, 880.0, 0.4, 30.0, true);
    }

    private static short[] makeBreak() {
        return noise(0.16, 0.55, 22.0);
    }

    private static short[] makePlace() {
        return sweep(0.10, 220.0, 480.0, 0.45, true);
    }

    private static short[] makeJump() {
        return sweep(0.14, 300.0, 620.0, 0.35, false);
    }

    private static short[] makeHurt() {
        short[] pcm = sweep(0.18, 170.0, 90.0, 0.6, true);
        mix(pcm, noise(0.12, 0.25, 18.0), 0);
        return pcm;
    }

    private static short[] makeHit() {
        short[] pcm = noise(0.07, 0.45, 26.0);
        mix(pcm, tone(0.07, 520.0, 0.4, 30.0, true), 0);
        return pcm;
    }

    private static short[] makeDie() {
        return sweep(0.4, 620.0, 70.0, 0.5, true);
    }

    private static short[] makeVictory() {
        int note = (int) (0.13 * SAMPLE_RATE);
        int[] notes = {72, 76, 79, 84, 79, 84};
        short[] pcm = new short[note * notes.length + (int) (0.25 * SAMPLE_RATE)];
        for (int n = 0; n < notes.length; n++) {
            addSquare(pcm, n * note, note, midiFreq(notes[n]), 0.35, 2.0);
        }
        fadeEnds(pcm, (int) (0.02 * SAMPLE_RATE));
        return pcm;
    }

    private static short[] makePortal() {
        return sweep(0.45, 200.0, 1250.0, 0.4, false);
    }

    private static short[] tone(double seconds, double freq, double amp, double decay, boolean square) {
        int length = (int) (seconds * SAMPLE_RATE);
        short[] pcm = new short[length];
        double period = SAMPLE_RATE / freq;
        for (int i = 0; i < length; i++) {
            double t = (double) i / SAMPLE_RATE;
            double envelope = Math.exp(-decay * t);
            double wave = square
                ? ((i % period) < period * 0.5 ? 1.0 : -1.0)
                : Math.sin(2.0 * Math.PI * freq * t);
            pcm[i] = (short) (wave * amp * envelope * 30000);
        }
        return pcm;
    }

    private static short[] sweep(double seconds, double from, double to, double amp, boolean square) {
        int length = (int) (seconds * SAMPLE_RATE);
        short[] pcm = new short[length];
        double phase = 0.0;
        for (int i = 0; i < length; i++) {
            double k = (double) i / length;
            double freq = from + (to - from) * k;
            phase += freq / SAMPLE_RATE;
            double wave = square ? (phase % 1.0 < 0.5 ? 1.0 : -1.0) : Math.sin(2.0 * Math.PI * phase);
            double envelope = Math.sin(Math.PI * k);
            pcm[i] = (short) (wave * amp * envelope * 30000);
        }
        return pcm;
    }

    private static short[] noise(double seconds, double amp, double decay) {
        int length = (int) (seconds * SAMPLE_RATE);
        short[] pcm = new short[length];
        Random random = new Random(42);
        for (int i = 0; i < length; i++) {
            double t = (double) i / SAMPLE_RATE;
            double envelope = Math.exp(-decay * t);
            pcm[i] = (short) ((random.nextDouble() * 2.0 - 1.0) * amp * envelope * 30000);
        }
        return pcm;
    }

    private static void mix(short[] into, short[] from, int offset) {
        for (int i = 0; i < from.length && offset + i < into.length; i++) {
            into[offset + i] = (short) Math.max(-30000, Math.min(30000, into[offset + i] + from[i]));
        }
    }

    private static void fadeEnds(short[] pcm, int fade) {
        for (int i = 0; i < fade && i < pcm.length; i++) {
            double k = (double) i / fade;
            pcm[i] = (short) (pcm[i] * k);
            pcm[pcm.length - 1 - i] = (short) (pcm[pcm.length - 1 - i] * k);
        }
    }

    private static double midiFreq(int midi) {
        return 440.0 * Math.pow(2.0, (midi - 69) / 12.0);
    }

    @Override
    public void dispose() {
        for (Sound sound : sounds.values()) {
            sound.dispose();
        }
        sounds.clear();
        if (menuMusic != null) {
            menuMusic.dispose();
        }
        if (gameMusic != null) {
            gameMusic.dispose();
        }
    }
}
