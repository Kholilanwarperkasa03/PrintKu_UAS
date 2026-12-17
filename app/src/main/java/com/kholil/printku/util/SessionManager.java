package com.kholil.printku.util;

import android.content.Context;
import android.content.SharedPreferences;

import com.kholil.printku.model.User;

public class SessionManager {
    private final SharedPreferences sp;

    public SessionManager(Context c) {
        sp = c.getSharedPreferences("printku", Context.MODE_PRIVATE);
    }

    public void save(User u) {
        sp.edit()
                .putInt("id", u.id_user)
                .putString("nama", u.nama)
                .putString("role", u.role)
                .putString("email", u.email)
                .apply();
    }

    public void updateNama(String nama) {
        sp.edit().putString("nama", nama).apply();
    }

    public boolean isLoggedIn() { return sp.getInt("id", 0) != 0; }
    public String getRole()     { return sp.getString("role", "guest"); }
    public int getUserId()      { return sp.getInt("id", 0); }
    public String getNama()     { return sp.getString("nama", ""); }
    public String getEmail()    { return sp.getString("email", ""); }
    public void logout()        { sp.edit().clear().apply(); }
}