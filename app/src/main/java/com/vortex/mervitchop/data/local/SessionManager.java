package com.vortex.mervitchop.data.local;

import android.content.Context;
import android.content.SharedPreferences;

import com.vortex.mervitchop.utils.Constants;

public class SessionManager {

    private static SessionManager instance;
    private final SharedPreferences prefs;

    private SessionManager(Context ctx) {
        prefs = ctx.getApplicationContext()
                .getSharedPreferences(Constants.PREF_NAME, Context.MODE_PRIVATE);
    }

    public static SessionManager getInstance(Context ctx) {
        if (instance == null) instance = new SessionManager(ctx);
        return instance;
    }

    public void saveRole(String v) {
        prefs.edit().putString(Constants.KEY_ROLE, v).apply();
    }

    public void saveName(String v) {
        prefs.edit().putString(Constants.KEY_NAME, v).apply();
    }

    public void savePhone(String v) {
        prefs.edit().putString(Constants.KEY_PHONE, v).apply();
    }

    public void saveCity(String v) {
        prefs.edit().putString(Constants.KEY_CITY, v).apply();
    }

    public void save(String role, String name, String phone, String city) {
        prefs.edit()
                .putString(Constants.KEY_ROLE, role)
                .putString(Constants.KEY_NAME, name)
                .putString(Constants.KEY_PHONE, phone)
                .putString(Constants.KEY_CITY, city)
                .apply();
    }

    public String getRole(){
        return prefs.getString(Constants.KEY_ROLE, Constants.ROLE_ADMIN);
    }

    public String getName() {
        return prefs.getString(Constants.KEY_NAME, "");
    }

    public String getPhone() {
        return prefs.getString(Constants.KEY_PHONE, "");
    }

    public String getCity() {
        return prefs.getString(Constants.KEY_CITY, "");
    }

    public boolean isAdmin() {
        return Constants.ROLE_ADMIN.equals(getRole());
    }

    public void clear() {
        prefs.edit().clear().apply();
    }

    public boolean isLoggedIn() {
        return !Constants.ROLE_CLIENT.equals(getRole());
    }
}