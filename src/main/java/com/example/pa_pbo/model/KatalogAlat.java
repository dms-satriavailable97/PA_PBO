package com.example.pa_pbo.model;

public class KatalogAlat {

    private String namaAlat;
    private String jenis;
    private String spesifikasi;
    private int hargaPerHari;
    private int stok;          // ← tambah ini

    public KatalogAlat(String namaAlat, String jenis, String spesifikasi, int hargaPerHari, int stok) {
        this.namaAlat     = namaAlat;
        this.jenis        = jenis;
        this.spesifikasi  = spesifikasi;
        this.hargaPerHari = hargaPerHari;
        this.stok         = stok;
    }

    public String getNamaAlat()    { return namaAlat; }
    public String getJenis()       { return jenis; }
    public String getSpesifikasi() { return spesifikasi; }
    public int getHargaPerHari()   { return hargaPerHari; }
    public int getStok()           { return stok; }

    // isTersedia sekarang cek dari stok, bukan boolean lagi
    public boolean isTersedia()    { return stok > 0; }

    public void setNamaAlat(String namaAlat)       { this.namaAlat = namaAlat; }
    public void setJenis(String jenis)             { this.jenis = jenis; }
    public void setSpesifikasi(String spesifikasi) { this.spesifikasi = spesifikasi; }
    public void setHargaPerHari(int hargaPerHari)  { this.hargaPerHari = hargaPerHari; }
    public void setStok(int stok)                  { this.stok = stok; }

    // dipanggil saat disewa
    public void kurangiStok() {
        if (stok > 0) stok--;
    }

    // dipanggil saat dikembalikan
    public void tambahStok() {
        stok++;
    }

    @Override
    public String toString() {
        return namaAlat + " (stok: " + stok + ")";
    }
}