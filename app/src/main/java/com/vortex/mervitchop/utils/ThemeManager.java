package com.vortex.mervitchop.utils;

import android.content.Context;
import android.content.SharedPreferences;

import androidx.appcompat.app.AppCompatDelegate;

/**
 * ThemeManager — Gère le basculement Clair / Sombre / Système
 * <p>
 * Utilisation :
 * // Appliquer le thème au démarrage (dans MyApplication ou MainActivity)
 * ThemeManager.applyTheme(ThemeManager.getStoredTheme(context));
 * <p>
 * // Basculer vers le mode sombre
 * ThemeManager.setTheme(context, ThemeManager.DARK);
 * <p>
 * // Basculer vers le mode clair
 * ThemeManager.setTheme(context, ThemeManager.LIGHT);
 * <p>
 * // Suivre le système
 * ThemeManager.setTheme(context, ThemeManager.SYSTEM);
 */
public class ThemeManager {

    // ── Constantes ──────────────────────────────────────────
    public static final int LIGHT = AppCompatDelegate.MODE_NIGHT_NO;
    public static final int DARK = AppCompatDelegate.MODE_NIGHT_YES;
    public static final int SYSTEM = AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM;

    private static final String PREF_NAME = "mervitchop_theme";
    private static final String KEY_THEME = "theme_mode";
    private static final int DEFAULT = SYSTEM;

    // ── Appliquer un thème ──────────────────────────────────
    public static void applyTheme(int mode) {
        AppCompatDelegate.setDefaultNightMode(mode);
    }

    // ── Sauvegarder + appliquer ─────────────────────────────
    public static void setTheme(Context ctx, int mode) {
        getPrefs(ctx).edit().putInt(KEY_THEME, mode).apply();
        applyTheme(mode);
    }

    // ── Lire le thème stocké ────────────────────────────────
    public static int getStoredTheme(Context ctx) {
        return getPrefs(ctx).getInt(KEY_THEME, DEFAULT);
    }

    // ── Vérifier si le mode sombre est actif ────────────────
    public static boolean isDark(Context ctx) {
        return getStoredTheme(ctx) == DARK;
    }

    // ── Basculer entre clair et sombre ──────────────────────
    public static void toggle(Context ctx) {
        int current = getStoredTheme(ctx);
        int next = (current == DARK) ? LIGHT : DARK;
        setTheme(ctx, next);
    }

    // ── Label lisible pour l'UI ─────────────────────────────
    public static String getLabel(Context ctx) {
        switch (getStoredTheme(ctx)) {
            case DARK:
                return "🌙 Mode sombre";
            case LIGHT:
                return "☀️ Mode clair";
            default:
                return "🔄 Thème système";
        }
    }

    // ── Prefs ────────────────────────────────────────────────
    private static SharedPreferences getPrefs(Context ctx) {
        return ctx.getApplicationContext()
                .getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
    }
}
