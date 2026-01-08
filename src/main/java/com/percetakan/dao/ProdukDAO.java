package com.percetakan.dao;

import com.percetakan.model.Produk;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ProdukDAO { //class
    private final DatabaseConnection dbConnection; //associatoin
    
    public ProdukDAO(DatabaseConnection dbConnection) { //constructor
        this.dbConnection = dbConnection;
    }
    
    public List<Produk> getAllProduk() { //abstract
        List<Produk> produkList = new ArrayList<>();
        String sql = "SELECT * FROM produk ORDER BY name_produk";
        
        try (Connection conn = dbConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            while (rs.next()) {
                Produk produk = new Produk(
                    rs.getInt("id_produk"),
                    rs.getString("name_produk"),
                    rs.getString("jenis_cetak"),
                    rs.getString("ukuran_kertas"),
                    rs.getDouble("harga_perlembar"),
                    rs.getString("deskripsi"),
                    rs.getBoolean("status")
                );
                produkList.add(produk);
            }
            
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return produkList;
    }
    
    public List<Produk> getActiveProduk() {
        List<Produk> produkList = new ArrayList<>();
        String sql = "SELECT * FROM produk WHERE status = true ORDER BY name_produk";
        
        try (Connection conn = dbConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            while (rs.next()) {
                Produk produk = new Produk(
                    rs.getInt("id_produk"),
                    rs.getString("name_produk"),
                    rs.getString("jenis_cetak"),
                    rs.getString("ukuran_kertas"),
                    rs.getDouble("harga_perlembar"),
                    rs.getString("deskripsi"),
                    rs.getBoolean("status")
                );
                produkList.add(produk);
            }
            
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return produkList;
    }
    
    public boolean addProduk(Produk produk) {
        String sql = "INSERT INTO produk (name_produk, jenis_cetak, ukuran_kertas, harga_perlembar, deskripsi) VALUES (?, ?, ?, ?, ?)";
        
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, produk.getNameProduk());
            stmt.setString(2, produk.getJenisCetak());
            stmt.setString(3, produk.getUkuranKertas());
            stmt.setDouble(4, produk.getHargaPerLembar());
            stmt.setString(5, produk.getDeskripsi());
            
            int rowsInserted = stmt.executeUpdate();
            return rowsInserted > 0;
            
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
    
    public boolean updateProduk(Produk produk) {
        String sql = "UPDATE produk SET name_produk = ?, jenis_cetak = ?, ukuran_kertas = ?, harga_perlembar = ?, deskripsi = ? WHERE id_produk = ?";
        
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, produk.getNameProduk());
            stmt.setString(2, produk.getJenisCetak());
            stmt.setString(3, produk.getUkuranKertas());
            stmt.setDouble(4, produk.getHargaPerLembar());
            stmt.setString(5, produk.getDeskripsi());
            stmt.setInt(6, produk.getIdProduk());
            
            int rowsUpdated = stmt.executeUpdate();
            return rowsUpdated > 0;
            
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
    
    public boolean updateHarga(int idProduk, double hargaBaru) {
        String sql = "UPDATE produk SET harga_perlembar = ? WHERE id_produk = ?";
        
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setDouble(1, hargaBaru);
            stmt.setInt(2, idProduk);
            
            int rowsUpdated = stmt.executeUpdate();
            return rowsUpdated > 0;
            
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
    
    public boolean setStatus(int idProduk, boolean status) {
        String sql = "UPDATE produk SET status = ? WHERE id_produk = ?";
        
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setBoolean(1, status);
            stmt.setInt(2, idProduk);
            
            int rowsUpdated = stmt.executeUpdate();
            return rowsUpdated > 0;
            
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
    
    public Produk getProdukById(int id) {
        String sql = "SELECT * FROM produk WHERE id_produk = ?";
        
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, id);
            ResultSet rs = stmt.executeQuery();
            
            if (rs.next()) {
                return new Produk(
                    rs.getInt("id_produk"),
                    rs.getString("name_produk"),
                    rs.getString("jenis_cetak"),
                    rs.getString("ukuran_kertas"),
                    rs.getDouble("harga_perlembar"),
                    rs.getString("deskripsi"),
                    rs.getBoolean("status")
                );
            }
            
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }
}