package com.percetakan.model;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

// class 
public class Order {
    // visibility
    private int idOrder;
    private Customer customer;
    private LocalDateTime tanggalOrder;
    private String namaFile;
    private String statusOrder;
    private String paymentStatus; 
    private int totalPesanan;
    private double totalHarga;
    private List<DetailOrder> detailOrders;

    public Order() {
        // this
        this.statusOrder = "Menunggu";
        this.paymentStatus = "BELUM BAYAR";
    }

    // ========= GETTER & SETTER =========
    public int getIdOrder() {
        return idOrder;
    }

    public void setIdOrder(int idOrder) {
        this.idOrder = idOrder;
    }

    public Customer getCustomer() {
        return customer;
    }

    public void setCustomer(Customer customer) {
        this.customer = customer;
    }

    public LocalDateTime getTanggalOrder() {
        return tanggalOrder;
    }

    public void setTanggalOrder(LocalDateTime tanggalOrder) {
        this.tanggalOrder = tanggalOrder;
    }

    public String getNamaFile() {
        return namaFile;
    }

    public void setNamaFile(String namaFile) {
        this.namaFile = namaFile; 
    }

    public String getStatusOrder() {
        return statusOrder;
    }

    public void setStatusOrder(String statusOrder) {
        this.statusOrder = statusOrder;
    }

    public String getPaymentStatus() {
        return paymentStatus;
    }

    public void setPaymentStatus(String paymentStatus) {
        this.paymentStatus = paymentStatus;
    }

    public int getTotalPesanan() {
        return totalPesanan;
    }

    public void setTotalPesanan(int totalPesanan) {
        this.totalPesanan = totalPesanan;
    }

    public double getTotalHarga() {
        return totalHarga;
    }

    public void setTotalHarga(double totalHarga) {
        this.totalHarga = totalHarga;
    }

    public List<DetailOrder> getDetailOrders() {
        return detailOrders;
    }

    public void setDetailOrders(List<DetailOrder> detailOrders) {
        this.detailOrders = detailOrders;
    }


    // ========= FORMAT =========
    public String getFormattedTanggal() {
        if (tanggalOrder == null) {
            return "-";
        }
        // Format: "dd-MM-yyyy HH:mm"
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm");
        return tanggalOrder.format(formatter);
    }

    public String getFormattedTotalHarga() {
        return String.format("Rp %,.2f", totalHarga);
    }

    // ========= HELPER METHODS =========
    public String getShortStatus() {
        if (statusOrder == null) return "";
        switch (statusOrder) {
            case "Menunggu": return "⏳ " + statusOrder;
            case "Sedang Cetak": return "🖨️ " + statusOrder;
            case "Selesai": return "✅ " + statusOrder;
            default: return statusOrder;
        }
    }

    public String getShortPaymentStatus() {
        if (paymentStatus == null) return "";
        switch (paymentStatus) {
            case "SUDAH BAYAR": return "💰 " + paymentStatus;
            case "BELUM BAYAR": return "💳 " + paymentStatus;
            default: return paymentStatus;
        }
    }

    // ========= TO STRING =========
    //polymorphism
    @Override
    public String toString() {
        return "Order #" + idOrder + 
               " - " + (customer != null ? customer.getName() : "Unknown") +
               " (" + getFormattedTanggal() + ")";
    }
}