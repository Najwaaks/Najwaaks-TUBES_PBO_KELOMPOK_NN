package com.percetakan.model;

// class
public class DetailOrder {
    // visability
    private int idDetail;
    private Order order;
    private Produk produk;
    private int jumlah;
    private String warna;
    private double subtotal;
    
    public DetailOrder() {}
    
    // constructor
    public DetailOrder(int idDetail, Order order, Produk produk, int jumlah, String warna, double subtotal) {
        // this
        this.idDetail = idDetail;
        this.order = order;
        this.produk = produk;
        this.jumlah = jumlah;
        this.warna = warna;
        this.subtotal = subtotal;
    }
    
    // Getters and Setters
    public int getIdDetail() { return idDetail; }
    public void setIdDetail(int idDetail) { this.idDetail = idDetail; }
    
    public Order getOrder() { return order; }
    public void setOrder(Order order) { this.order = order; }
    
    public Produk getProduk() { return produk; }
    public void setProduk(Produk produk) { this.produk = produk; }
    
    public int getJumlah() { return jumlah; }
    public void setJumlah(int jumlah) { this.jumlah = jumlah; }
    
    public String getWarna() { return warna; }
    public void setWarna(String warna) { this.warna = warna; }
    
    public double getSubtotal() { return subtotal; }
    public void setSubtotal(double subtotal) { this.subtotal = subtotal; }
    
    public String getFormattedSubtotal() {
        return String.format("Rp %, .2f", subtotal);
    }
}