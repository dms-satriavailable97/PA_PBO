package com.example.pa_pbo.model;

import java.time.LocalDate;

public abstract class AlatCamping implements AturanSewa {

    private String namaAlat;
    private String penyewa;
    private int lamaSewa;
    private boolean statusKembali;
    private boolean statusBatal;
    private LocalDate tanggalMulai;
    private LocalDate tanggalSelesai;

    public AlatCamping(String namaAlat, String penyewa, int lamaSewa) {
        this.namaAlat       = namaAlat;
        this.penyewa        = penyewa;
        this.lamaSewa       = lamaSewa;
        this.statusKembali  = false;
        this.statusBatal    = false;
    }

    public AlatCamping(String namaAlat, String penyewa, LocalDate tanggalMulai, LocalDate tanggalSelesai) {
        this.namaAlat        = namaAlat;
        this.penyewa         = penyewa;
        this.tanggalMulai    = tanggalMulai;
        this.tanggalSelesai  = tanggalSelesai;
        this.lamaSewa        = (tanggalMulai != null && tanggalSelesai != null)
                               ? (int) java.time.temporal.ChronoUnit.DAYS.between(tanggalMulai, tanggalSelesai)
                               : 0;
        this.statusKembali   = false;
        this.statusBatal     = false;
    }

    public String getNamaAlat()     { return namaAlat; }
    public String getPenyewa()      { return penyewa; }
    public int getLamaSewa()        { return lamaSewa; }
    public boolean getStatusKembali() { return statusKembali; }
    public boolean getStatusBatal()   { return statusBatal; }
    public LocalDate getTanggalMulai()   { return tanggalMulai; }
    public LocalDate getTanggalSelesai() { return tanggalSelesai; }

    public void setNamaAlat(String v)   { this.namaAlat = v; }
    public void setPenyewa(String v)    { this.penyewa = v; }
    public void setTanggalMulai(LocalDate v)   { this.tanggalMulai = v; recalcLama(); }
    public void setTanggalSelesai(LocalDate v) { this.tanggalSelesai = v; recalcLama(); }

    private void recalcLama() {
        if (tanggalMulai != null && tanggalSelesai != null)
            this.lamaSewa = (int) java.time.temporal.ChronoUnit.DAYS.between(tanggalMulai, tanggalSelesai);
    }

    public void setStatusKembali(boolean statusKembali) { this.statusKembali = statusKembali; }
    public void setStatusBatal(boolean statusBatal)     { this.statusBatal = statusBatal; }

    public void tambahLamaSewa(int tambahanHari) { this.lamaSewa += tambahanHari; }

    public abstract String getJenis();
    public abstract String caraPerawatan();

    @Override
    public String syaratPinjam() { return "Wajib meninggalkan kartu identitas sebagai jaminan."; }

    @Override
    public String dendaKerusakan() { return "Kerusakan alat dikenakan biaya penggantian barang baru."; }
}
