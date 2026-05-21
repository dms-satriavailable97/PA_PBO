package com.example.pa_pbo.model;

import java.time.LocalDate;

public class Tenda extends AlatCamping {
    private int kapasitasOrang;

    public Tenda(String namaAlat, String penyewa, int lamaSewa, int kapasitasOrang) {
        super(namaAlat, penyewa, lamaSewa);
        this.kapasitasOrang = kapasitasOrang;
    }

    public Tenda(String namaAlat, String penyewa, LocalDate mulai, LocalDate selesai, int kapasitasOrang) {
        super(namaAlat, penyewa, mulai, selesai);
        this.kapasitasOrang = kapasitasOrang;
    }

    public int getKapasitasOrang() { return kapasitasOrang; }

    @Override public String getJenis() { return "Tenda"; }
    @Override public String caraPerawatan() { return "Pastikan tenda kering sebelum dilipat."; }
}
