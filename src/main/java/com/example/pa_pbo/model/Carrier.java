package com.example.pa_pbo.model;

import java.time.LocalDate;

public class Carrier extends AlatCamping {
    private int kapasitasLiter;

    public Carrier(String namaAlat, String penyewa, int lamaSewa, int kapasitasLiter) {
        super(namaAlat, penyewa, lamaSewa);
        this.kapasitasLiter = kapasitasLiter;
    }

    public Carrier(String namaAlat, String penyewa, LocalDate mulai, LocalDate selesai, int kapasitasLiter) {
        super(namaAlat, penyewa, mulai, selesai);
        this.kapasitasLiter = kapasitasLiter;
    }

    public int getKapasitasLiter() { return kapasitasLiter; }

    @Override public String getJenis() { return "Carrier"; }
    @Override public String caraPerawatan() { return "Jangan dicuci dengan mesin."; }
}
