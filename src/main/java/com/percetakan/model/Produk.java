package com.percetakan.model;

public class Produk { //Encapsulation
    private int idProduk;
    private String nameProduk;
    private String jenisCetak;
    private String ukuranKertas;
    private double hargaPerLembar;
    private String deskripsi;
    private boolean status;
    
    public Produk() {}
    
    public Produk(int idProduk, String nameProduk, String jenisCetak, String ukuranKertas, 
                  double hargaPerLembar, String deskripsi, boolean status) {
        this.idProduk = idProduk;
        this.nameProduk = nameProduk;
        this.jenisCetak = jenisCetak;
        this.ukuranKertas = ukuranKertas;
        this.hargaPerLembar = hargaPerLembar;
        this.deskripsi = deskripsi;
        this.status = status;
    }
    
    // Getters and Setters
    public int getIdProduk() { return idProduk; }
    public void setIdProduk(int idProduk) { this.idProduk = idProduk; }
    
    public String getNameProduk() { return nameProduk; }
    public void setNameProduk(String nameProduk) { this.nameProduk = nameProduk; }
    
    public String getJenisCetak() { return jenisCetak; }
    public void setJenisCetak(String jenisCetak) { this.jenisCetak = jenisCetak; }
    
    public String getUkuranKertas() { return ukuranKertas; }
    public void setUkuranKertas(String ukuranKertas) { this.ukuranKertas = ukuranKertas; }
    
    public double getHargaPerLembar() { return hargaPerLembar; }
    public void setHargaPerLembar(double hargaPerLembar) { this.hargaPerLembar = hargaPerLembar; }
    
    public String getDeskripsi() { return deskripsi; }
    public void setDeskripsi(String deskripsi) { this.deskripsi = deskripsi; }
    
    public boolean isStatus() { return status; }
    public void setStatus(boolean status) { this.status = status; }
    
    @Override
    public String toString() {
        return nameProduk + " - " + jenisCetak + " (" + ukuranKertas + ") - Rp " + hargaPerLembar;
    }
}