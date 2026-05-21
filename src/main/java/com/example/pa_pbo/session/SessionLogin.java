package com.example.pa_pbo.session;

import com.example.pa_pbo.model.Akun;

/**
 * SessionLogin menyimpan akun yang sedang aktif login.
 * Digunakan controller untuk cek role (ADMIN / SUPER_ADMIN).
 */
public class SessionLogin {

    private static Akun akunAktif = null;

    public static void login(Akun akun) {
        akunAktif = akun;
    }

    public static void logout() {
        akunAktif = null;
    }

    public static Akun getAkunAktif() {
        return akunAktif;
    }

    public static boolean sudahLogin() {
        return akunAktif != null;
    }

    public static boolean isSuperAdmin() {
        return sudahLogin() && akunAktif.getRole().equals("SUPER_ADMIN");
    }

    public static boolean isAdmin() {
        return sudahLogin() && akunAktif.getRole().equals("ADMIN");
    }
}
