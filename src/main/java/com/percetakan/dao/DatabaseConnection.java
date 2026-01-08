package com.percetakan.dao;

import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;
import org.mindrot.jbcrypt.BCrypt;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class DatabaseConnection { //class
    private final HikariDataSource dataSource;
    private final String DB_NAME = "percetakan_db";

    public DatabaseConnection() throws SQLException {
        // 1. Pastikan database ada
        createDatabaseIfNotExists(DB_NAME);

        // 2. Config HikariCP
        HikariConfig config = new HikariConfig();
        config.setJdbcUrl("jdbc:mysql://localhost:3306/" + DB_NAME);
        config.setUsername("root");
        config.setPassword("");
        config.addDataSourceProperty("cachePrepStmts", "true");
        config.addDataSourceProperty("prepStmtCacheSize", "250");
        config.addDataSourceProperty("prepStmtCacheSqlLimit", "2048");
        config.setMaximumPoolSize(20);
        config.setMinimumIdle(5);
        config.setIdleTimeout(30000);
        config.setMaxLifetime(1800000);
        config.setLeakDetectionThreshold(2000);

        this.dataSource = new HikariDataSource(config);
        System.out.println("Berhasil terhubung ke database '" + DB_NAME + "' dengan HikariCP!");

        try (Connection connection = getConnection()) {
            // 3. Buat tabel customer
            if (!isTableExist(connection, "customer")) {
                createCustomerTable(connection);
            } else {
                System.out.println("Tabel 'customer' sudah ada.");
            }

            // 4. Buat tabel admin
            if (!isTableExist(connection, "admin")) {
                createAdminTable(connection);
            } else {
                System.out.println("Tabel 'admin' sudah ada.");
            }

            // 5. Buat tabel produk
            if (!isTableExist(connection, "produk")) {
                createProdukTable(connection);
            } else {
                System.out.println("Tabel 'produk' sudah ada.");
            }

            // 6. Buat tabel orders
            if (!isTableExist(connection, "orders")) {
                createOrdersTable(connection);
            } else {
                System.out.println("Tabel 'orders' sudah ada.");
            }

            // 7. Buat tabel detail_order
            if (!isTableExist(connection, "detail_order")) {
                createDetailOrderTable(connection);
            } else {
                System.out.println("Tabel 'detail_order' sudah ada.");
            }

            // 8. Buat tabel payment
            if (!isTableExist(connection, "payment")) {
                createPaymentTable(connection);
            } else {
                System.out.println("Tabel 'payment' sudah ada.");
            }

            // 9. Buat tabel upload_file
            if (!isTableExist(connection, "upload_file")) {
                createUploadFileTable(connection);
            } else {
                System.out.println("Tabel 'upload_file' sudah ada.");
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    /** Ambil connection dari HikariCP */
    public Connection getConnection() throws SQLException {
        return dataSource.getConnection();
    }

    /** Buat database jika belum ada */
    private void createDatabaseIfNotExists(String dbName) {
        String sql = "CREATE DATABASE IF NOT EXISTS " + dbName;
        try (Connection conn = DriverManager.getConnection("jdbc:mysql://localhost:3306/", "root", "");
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.executeUpdate();
            System.out.println("Database '" + dbName + "' siap.");
        } catch (SQLException e) {
            System.err.println("Gagal membuat database: " + e.getMessage());
        }
    }

    /** Cek tabel exist */
    private boolean isTableExist(Connection connection, String tableName) {
        try (ResultSet rs = connection.getMetaData().getTables(connection.getCatalog(), null, tableName, new String[]{"TABLE"})) {
            return rs.next();
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    private void createCustomerTable(Connection connection) throws SQLException {
        String sql = "CREATE TABLE customer (" +
                "id_customer INT AUTO_INCREMENT PRIMARY KEY, " +
                "name VARCHAR(100) NOT NULL, " +
                "email VARCHAR(100) UNIQUE NOT NULL, " +
                "password VARCHAR(255) NOT NULL, " +
                "created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP" +
                ")";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.executeUpdate();
            System.out.println("Tabel 'customer' berhasil dibuat.");
        }
    }

    private void createAdminTable(Connection connection) throws SQLException {
        String sql = "CREATE TABLE admin (" +
                "id_admin INT AUTO_INCREMENT PRIMARY KEY, " +
                "username VARCHAR(50) UNIQUE NOT NULL, " +
                "password VARCHAR(255) NOT NULL, " +
                "created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP" +
                ")";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.executeUpdate();
            
            // Insert default admin
            String insertAdmin = "INSERT INTO admin (username, password) VALUES (?, ?)";
            try (PreparedStatement stmtInsert = connection.prepareStatement(insertAdmin)) {
                String hashedPassword = BCrypt.hashpw("admin123", BCrypt.gensalt());
                stmtInsert.setString(1, "admin");
                stmtInsert.setString(2, hashedPassword);
                stmtInsert.executeUpdate();
                System.out.println("Admin default berhasil dibuat.");
            }
        }
    }

    private void createProdukTable(Connection connection) throws SQLException {
        String sql = "CREATE TABLE produk (" +
                "id_produk INT AUTO_INCREMENT PRIMARY KEY, " +
                "name_produk VARCHAR(100) NOT NULL, " +
                "jenis_cetak VARCHAR(50) NOT NULL, " +
                "ukuran_kertas VARCHAR(50) NOT NULL, " +
                "harga_perlembar DECIMAL(10,2) NOT NULL, " +
                "deskripsi TEXT, " +
                "status BOOLEAN DEFAULT TRUE, " +
                "created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP" +
                ")";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.executeUpdate();
            
            // Insert sample products
            String insertProduk = "INSERT INTO produk (name_produk, jenis_cetak, ukuran_kertas, harga_perlembar, deskripsi) VALUES (?, ?, ?, ?, ?)";
            try (PreparedStatement stmtInsert = connection.prepareStatement(insertProduk)) {
                // Sample products
                String[][] products = {
                    {"Cetak Warna", "Color", "A4", "5000", "Cetak berwarna kualitas tinggi"},
                    {"Cetak Hitam Putih", "Black White", "A4", "2000", "Cetak hitam putih ekonomis"},
                    {"Cetak Foto", "Photo", "4R", "10000", "Cetak foto glossy"},
                    {"Banner", "Large Format", "A1", "50000", "Cetak banner vinyl"},
                    {"Sticker", "Vinyl", "10x10cm", "15000", "Sticker vinyl waterproof"}
                };
                
                for (String[] product : products) {
                    stmtInsert.setString(1, product[0]);
                    stmtInsert.setString(2, product[1]);
                    stmtInsert.setString(3, product[2]);
                    stmtInsert.setDouble(4, Double.parseDouble(product[3]));
                    stmtInsert.setString(5, product[4]);
                    stmtInsert.executeUpdate();
                }
                System.out.println("Sample produk berhasil ditambahkan.");
            }
        }
    }

    // DatabaseConnection.java - PERBAIKI metode createOrdersTable()
    private void createOrdersTable(Connection connection) throws SQLException {
        String sql = "CREATE TABLE orders (" +
                "id_order INT AUTO_INCREMENT PRIMARY KEY, " +
                "id_customer INT NOT NULL, " +
                "tanggal_order DATETIME DEFAULT CURRENT_TIMESTAMP, " +
                "name_file VARCHAR(255), " +
                "status_order ENUM('Menunggu', 'Sedang Cetak', 'Selesai') DEFAULT 'Menunggu', " +
                "payment_status ENUM('BELUM BAYAR', 'SUDAH BAYAR') DEFAULT 'BELUM BAYAR', " + 
                "total_pesanan INT NOT NULL, " +
                "total_harga DECIMAL(10,2) NOT NULL, " +
                "FOREIGN KEY (id_customer) REFERENCES customer(id_customer) ON DELETE CASCADE" +
                ")";
        
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.executeUpdate();
            System.out.println("Tabel 'orders' berhasil dibuat.");
        }
    }

    private void createDetailOrderTable(Connection connection) throws SQLException {
        String sql = "CREATE TABLE detail_order (" +
                "id_detail INT AUTO_INCREMENT PRIMARY KEY, " +
                "id_order INT NOT NULL, " +
                "id_produk INT NOT NULL, " +
                "jumlah INT NOT NULL, " +
                "warna VARCHAR(50), " +
                "subtotal DECIMAL(10,2) NOT NULL, " +
                "FOREIGN KEY (id_order) REFERENCES orders(id_order) ON DELETE CASCADE, " +
                "FOREIGN KEY (id_produk) REFERENCES produk(id_produk) ON DELETE CASCADE" +
                ")";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.executeUpdate();
            System.out.println("Tabel 'detail_order' berhasil dibuat.");
        }
    }

    private void createPaymentTable(Connection connection) throws SQLException {
        String sql = "CREATE TABLE payment (" +
                "id_payment INT AUTO_INCREMENT PRIMARY KEY, " +
                "id_order INT NOT NULL, " +
                "id_customer INT NOT NULL, " +
                "total_harga DECIMAL(10,2) NOT NULL, " +
                "payment_status ENUM('BELUM BAYAR', 'SUDAH BAYAR') DEFAULT 'BELUM BAYAR', " + 
                "tanggal_payment DATETIME DEFAULT CURRENT_TIMESTAMP, " +
                "FOREIGN KEY (id_order) REFERENCES orders(id_order) ON DELETE CASCADE, " +
                "FOREIGN KEY (id_customer) REFERENCES customer(id_customer) ON DELETE CASCADE" +
                ")";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.executeUpdate();
            System.out.println("Tabel 'payment' berhasil dibuat.");
        }
    }

    private void createUploadFileTable(Connection connection) throws SQLException {
        String sql = "CREATE TABLE upload_file (" +
                "id_file INT AUTO_INCREMENT PRIMARY KEY, " +
                "id_order INT NOT NULL, " +
                "name_file VARCHAR(255) NOT NULL, " +
                "ukuran_file INT, " +
                "file_path VARCHAR(500), " +
                "tanggal_upload DATETIME DEFAULT CURRENT_TIMESTAMP, " +
                "FOREIGN KEY (id_order) REFERENCES orders(id_order) ON DELETE CASCADE" +
                ")";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.executeUpdate();
            System.out.println("Tabel 'upload_file' berhasil dibuat.");
        }
    }

    /** Tutup HikariCP */
    public void close() {
        if (dataSource != null) {
            dataSource.close();
            System.out.println("HikariCP DataSource closed.");
        }
    }
}