package com.example.modernnewsapp.util;

import android.content.Context;
import android.content.SharedPreferences;
import androidx.appcompat.app.AppCompatDelegate;

public class ThemeHelper {

    private static final String PREFS_NAME = "ThemePrefs";
    private static final String KEY_THEME = "theme_mode";

    // Define our three modes
    public static final int MODE_LIGHT = AppCompatDelegate.MODE_NIGHT_NO;
    public static final int MODE_DARK = AppCompatDelegate.MODE_NIGHT_YES;
    public static final int MODE_SYSTEM = AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM;

    // Get the saved theme from SharedPreferences
    private static int getSavedTheme(Context context) {
        SharedPreferences prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        return prefs.getInt(KEY_THEME, MODE_SYSTEM); // Default to "Follow System"
    }

    // This applies the theme when the app starts
    public static void applyTheme(Context context) {
        int currentMode = getSavedTheme(context);
        AppCompatDelegate.setDefaultNightMode(currentMode);
    }

    // This checks if the app is *currently* in dark mode
    public static boolean isDarkMode(Context context) {
        return getSavedTheme(context) == MODE_DARK;
    }

    // This is called when the user clicks the button
    public static void toggleTheme(Context context) {
        int currentMode = getSavedTheme(context);
        int newMode = (currentMode == MODE_LIGHT) ? MODE_DARK : MODE_LIGHT;

        // Save the new choice
        SharedPreferences.Editor prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE).edit();
        prefs.putInt(KEY_THEME, newMode);
        prefs.apply();

        // Apply the new theme immediately
        AppCompatDelegate.setDefaultNightMode(newMode);
    }
}