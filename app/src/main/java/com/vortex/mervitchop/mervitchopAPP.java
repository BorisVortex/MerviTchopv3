package com.vortex.mervitchop;

import android.app.Application;
import com.vortex.mervitchop.utils.ThemeManager;

public class mervitchopAPP extends Application {

    @Override
    public void onCreate() {
        super.onCreate();
        //MultiDex.install(this);
        // Appliquer le thème sauvegardé avant tout
        ThemeManager.applyTheme(ThemeManager.getStoredTheme(this));
    }
}