package com.example.pa_pbo.model;

import java.time.LocalDate;

public class SleepingBag extends AlatCamping {
    private String bahan;

    public SleepingBag(String namaAlat, String penyewa, int lamaSewa, String bahan) {
        super(namaAlat, penyewa, lamaSewa);
        this.bahan = bahan;
    }

    public SleepingBag(String namaAlat, String penyewa, LocalDate mulai, LocalDate selesai, String bahan) {
        super(namaAlat, penyewa, mulai, selesai);
        this.bahan = bahan;
    }

    public String getBahan() { return bahan; }

    @Override public String getJenis() { return "Sleeping Bag"; }
    @Override public String caraPerawatan() { return "Angin-anginkan setelah dipakai."; }
}
