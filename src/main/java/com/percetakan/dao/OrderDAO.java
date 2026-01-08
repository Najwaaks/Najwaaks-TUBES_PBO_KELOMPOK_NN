package com.percetakan.dao;

import com.percetakan.model.Order;
import com.percetakan.model.Produk;
import com.percetakan.model.DetailOrder;
import com.percetakan.model.Customer;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class OrderDAO {

    private final DatabaseConnection dbConnection;

    public OrderDAO(DatabaseConnection dbConnection) {
        this.dbConnection = dbConnection;
    }

    // ================= CREATE ORDER =================
    public int createOrder(Order order) {
        String sql = """
            INSERT INTO orders 
            (id_customer, name_file, total_pesanan, total_harga, status_order, payment_status)
            VALUES (?, ?, ?, ?, 'Menunggu', 'Belum Bayar')
        """;

        try (Connection conn = dbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            stmt.setInt(1, order.getCustomer().getIdCustomer());
            stmt.setString(2, order.getNamaFile());
            stmt.setInt(3, order.getTotalPesanan());
            stmt.setDouble(4, order.getTotalHarga());

            stmt.executeUpdate();

            ResultSet rs = stmt.getGeneratedKeys();
            if (rs.next()) return rs.getInt(1);

        } catch (SQLException e) {
            e.printStackTrace();
        }
        return -1;
    }

    // ================= DETAIL ORDER =================
    public boolean addDetailOrder(DetailOrder detailOrder) {
        String sql = """
            INSERT INTO detail_order 
            (id_order, id_produk, jumlah, warna, subtotal)
            VALUES (?, ?, ?, ?, ?)
        """;

        try (Connection conn = dbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, detailOrder.getOrder().getIdOrder());
            stmt.setInt(2, detailOrder.getProduk().getIdProduk());
            stmt.setInt(3, detailOrder.getJumlah());
            stmt.setString(4, detailOrder.getWarna());
            stmt.setDouble(5, detailOrder.getSubtotal());

            return stmt.executeUpdate() > 0;

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    // ================= GET ORDERS BY CUSTOMER =================
    public List<Order> getOrdersByCustomer(int customerId) {
        List<Order> orders = new ArrayList<>();

        String sql = """
            SELECT 
                o.*,
                c.name,
                c.email,
                CASE 
                    WHEN EXISTS (
                        SELECT 1 FROM payment p 
                        WHERE p.id_order = o.id_order 
                        AND p.payment_status = 'SUDAH BAYAR'
                    ) THEN 'SUDAH BAYAR'
                    ELSE 'BELUM BAYAR'
                END AS payment_status
            FROM orders o
            JOIN customer c ON o.id_customer = c.id_customer
            WHERE o.id_customer = ?
            ORDER BY o.tanggal_order DESC
        """;

        try (Connection conn = dbConnection.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, customerId);
            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                Order order = mapOrder(rs);
                orders.add(order);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        return orders;
    }

    // ================= GET ORDER DETAILS =================
    public List<DetailOrder> getOrderDetails(int orderId) {
        List<DetailOrder> details = new ArrayList<>();
        
        String sql = """
            SELECT 
                d.id_detail,
                d.id_order,
                d.id_produk,
                d.jumlah,
                d.warna,
                d.subtotal,
                p.name_produk,
                p.jenis_cetak,
                p.ukuran_kertas,
                p.harga_perlembar
            FROM detail_order d
            JOIN produk p ON d.id_produk = p.id_produk
            WHERE d.id_order = ?
            ORDER BY d.id_detail
        """;
        
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, orderId);
            ResultSet rs = stmt.executeQuery();
            
            while (rs.next()) {
                DetailOrder detail = new DetailOrder();
                detail.setIdDetail(rs.getInt("id_detail"));
                detail.setJumlah(rs.getInt("jumlah"));
                detail.setWarna(rs.getString("warna"));
                detail.setSubtotal(rs.getDouble("subtotal"));
                
                // Set produk
                Produk produk = new Produk();
                produk.setIdProduk(rs.getInt("id_produk"));
                produk.setNameProduk(rs.getString("name_produk"));
                produk.setJenisCetak(rs.getString("jenis_cetak"));
                produk.setUkuranKertas(rs.getString("ukuran_kertas"));
                produk.setHargaPerLembar(rs.getDouble("harga_perlembar"));
                detail.setProduk(produk);
                
                // Set order (minimal dengan ID)
                Order order = new Order();
                order.setIdOrder(rs.getInt("id_order"));
                detail.setOrder(order);
                
                details.add(detail);
            }
            
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return details;
    }

    // ================= GET ALL ORDERS =================
    public List<Order> getAllOrders() {
        List<Order> orders = new ArrayList<>();

        String sql = """
            SELECT 
                o.*, 
                c.name,
                c.email,
                CASE 
                    WHEN EXISTS (
                        SELECT 1 FROM payment p 
                        WHERE p.id_order = o.id_order 
                        AND p.payment_status = 'SUDAH BAYAR'
                    ) THEN 'SUDAH BAYAR'
                    ELSE 'BELUM BAYAR'
                END AS payment_status
            FROM orders o
            JOIN customer c ON o.id_customer = c.id_customer
            ORDER BY o.tanggal_order DESC
        """;

        try (Connection conn = dbConnection.getConnection();
            Statement stmt = conn.createStatement();
            ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                Order order = mapOrder(rs);
                orders.add(order);
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return orders;
    }

    // ================= GET ORDER BY ID =================
    public Order getOrderById(int idOrder) {
        String sql = """
            SELECT 
                o.*, 
                c.name,
                c.email,
                CASE 
                    WHEN EXISTS (
                        SELECT 1 FROM payment p 
                        WHERE p.id_order = o.id_order 
                        AND p.payment_status = 'SUDAH BAYAR'
                    ) THEN 'SUDAH BAYAR'
                    ELSE 'BELUM BAYAR'
                END AS payment_status
            FROM orders o
            JOIN customer c ON o.id_customer = c.id_customer
            WHERE o.id_order = ?
        """;

        try (Connection conn = dbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, idOrder);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                return mapOrder(rs);
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    // ================= UPDATE STATUS ORDER =================
    public boolean updateStatusOrder(int idOrder, String status) {
        String sql = "UPDATE orders SET status_order = ? WHERE id_order = ?";

        try (Connection conn = dbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, status);
            stmt.setInt(2, idOrder);
            return stmt.executeUpdate() > 0;

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    // ================= UPDATE PAYMENT STATUS =================
    public boolean updatePaymentStatus(int idOrder, String status) {
        String sql = "UPDATE orders SET payment_status = ? WHERE id_order = ?";

        try (Connection conn = dbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, status);
            stmt.setInt(2, idOrder);
            return stmt.executeUpdate() > 0;

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    // ================= DELETE ORDER =================
    public boolean deleteOrder(int idOrder) {
        String sql = "DELETE FROM orders WHERE id_order = ?";

        try (Connection conn = dbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, idOrder);
            return stmt.executeUpdate() > 0;

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    // ================= MAPPING ORDER =================
    private Order mapOrder(ResultSet rs) throws SQLException {
        Order order = new Order();
        order.setIdOrder(rs.getInt("id_order"));
        order.setTanggalOrder(rs.getTimestamp("tanggal_order").toLocalDateTime());
        order.setNamaFile(rs.getString("name_file"));
        order.setStatusOrder(rs.getString("status_order"));
        order.setTotalHarga(rs.getDouble("total_harga"));
        order.setTotalPesanan(rs.getInt("total_pesanan"));
        
        // Set payment status
        String paymentStatus = rs.getString("payment_status");
        order.setPaymentStatus(paymentStatus != null ? paymentStatus : "BELUM BAYAR");

        // Set customer
        Customer customer = new Customer();
        customer.setIdCustomer(rs.getInt("id_customer"));
        customer.setName(rs.getString("name"));
        customer.setEmail(rs.getString("email"));
        order.setCustomer(customer);

        return order;
    }

    // ================= SEARCH ORDERS (OPTIONAL) =================
    public List<Order> searchOrders(String keyword) {
        List<Order> orders = new ArrayList<>();

        String sql = """
            SELECT 
                o.*, 
                c.name,
                c.email,
                CASE 
                    WHEN EXISTS (
                        SELECT 1 FROM payment p 
                        WHERE p.id_order = o.id_order 
                        AND p.payment_status = 'SUDAH BAYAR'
                    ) THEN 'SUDAH BAYAR'
                    ELSE 'BELUM BAYAR'
                END AS payment_status
            FROM orders o
            JOIN customer c ON o.id_customer = c.id_customer
            WHERE o.id_order LIKE ? OR c.name LIKE ? OR o.status_order LIKE ?
            ORDER BY o.tanggal_order DESC
        """;

        try (Connection conn = dbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            String searchTerm = "%" + keyword + "%";
            stmt.setString(1, searchTerm);
            stmt.setString(2, searchTerm);
            stmt.setString(3, searchTerm);

            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                Order order = mapOrder(rs);
                orders.add(order);
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return orders;
    }

    // ================= GET ORDERS BY STATUS =================
    public List<Order> getOrdersByStatus(String status) {
        List<Order> orders = new ArrayList<>();

        String sql = """
            SELECT 
                o.*, 
                c.name,
                c.email,
                CASE 
                    WHEN EXISTS (
                        SELECT 1 FROM payment p 
                        WHERE p.id_order = o.id_order 
                        AND p.payment_status = 'SUDAH BAYAR'
                    ) THEN 'SUDAH BAYAR'
                    ELSE 'BELUM BAYAR'
                END AS payment_status
            FROM orders o
            JOIN customer c ON o.id_customer = c.id_customer
            WHERE o.status_order = ?
            ORDER BY o.tanggal_order DESC
        """;

        try (Connection conn = dbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, status);
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                Order order = mapOrder(rs);
                orders.add(order);
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return orders;
    }
}