package com.percetakan.model;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

//class
public class Payment {
    private int idPayment;
    private int idOrder;
    private int idCustomer;
    private double totalHarga;
    private String statusPayment;
    private LocalDateTime tanggalPayment; //composition
    
    //constructor
    public Payment() {
        this.statusPayment = "BELUM BAYAR";
        this.tanggalPayment = LocalDateTime.now();
    }
    
    // Getter dan Setter
    public int getIdPayment() { return idPayment; }
    public void setIdPayment(int idPayment) { this.idPayment = idPayment; }
    
    public int getIdOrder() { return idOrder; }
    public void setIdOrder(int idOrder) { this.idOrder = idOrder; }
    
    public int getIdCustomer() { return idCustomer; }
    public void setIdCustomer(int idCustomer) { this.idCustomer = idCustomer; }
    
    public double getTotalHarga() { return totalHarga; }
    public void setTotalHarga(double totalHarga) { this.totalHarga = totalHarga; }
    
    public String getStatusPayment() { return statusPayment; }
    public void setStatusPayment(String statusPayment) { this.statusPayment = statusPayment; }
    
    public LocalDateTime getTanggalPayment() { return tanggalPayment; }
    public void setTanggalPayment(LocalDateTime tanggalPayment) { this.tanggalPayment = tanggalPayment; }
    
    public String getFormattedTotalHarga() {
        return String.format("Rp %,.2f", totalHarga);
    }
    
    public String getFormattedTanggal() {
        if (this.tanggalPayment != null) {
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm:ss");
            return tanggalPayment.format(formatter);
        }
        return "-";
    }
}