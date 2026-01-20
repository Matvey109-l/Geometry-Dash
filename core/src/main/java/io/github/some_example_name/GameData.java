package io.github.some_example_name;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Preferences;

public class GameData {

    private static final String PREF_NAME = "my_game_data";
    private static final String KEY_BEST_SCORE = "bestScore";
    private static final String KEY_THEME = "theme";

    private static Preferences prefs() {
        return Gdx.app.getPreferences(PREF_NAME);
    }

    public static int getBestScore() {
        return prefs().getInteger(KEY_BEST_SCORE, 0);
    }
    public static ThemeType getTheme() {
        String saved = prefs().getString(KEY_THEME, ThemeType.THEME_1.name());
        return ThemeType.valueOf(saved);
    }

    public static void setTheme(ThemeType theme) {
        prefs().putString(KEY_THEME, theme.name());
        prefs().flush();
    }

    public static void setBestScore(int score) {
        int best = getBestScore();
        if (score > best) {
            prefs().putInteger(KEY_BEST_SCORE, score);
            prefs().flush();
        }
    }
}
