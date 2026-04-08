package com.inventory.dao;

import com.inventory.util.DBConnection;

import java.math.BigDecimal;
import java.sql.*;
import java.util.*;

/**
 * SaleDAO - Handles sales transactions
 */
public class SaleDAO {

    private Connection getConn() throws ClassNotFoundException, SQLException {
        return DBConnection.getInstance().getConnection();
    }

    /**
     * Records a new sale and updates stock using a transaction
     * Implements atomicity to avoid partial updates
     */
    public boolean recordSale(String invoiceNo, String customerName, String customerPhone,
                              BigDecimal discount, String paymentMethod, int soldBy,
                              Map<Integer, Integer> items)  // productId -> quantity
            throws Exception {

        Connection conn = getConn();
        conn.setAutoCommit(false);
        try {
            // Calculate total
            BigDecimal total = BigDecimal.ZERO;
            ProductDAO pdao = new ProductDAO();

            // Validate stock availability
            for (Map.Entry<Integer, Integer> entry : items.entrySet()) {
                var product = pdao.getProductById(entry.getKey());
                if (product == null || product.getQuantityInStock() < entry.getValue()) {
                    conn.rollback();
                    return false;
                }
                total = total.add(product.getSellingPrice().multiply(BigDecimal.valueOf(entry.getValue())));
            }

            BigDecimal netAmount = total.subtract(discount);

            // Insert sale header
            String saleSql = "INSERT INTO sales (invoice_no,customer_name,customer_phone," +
                             "total_amount,discount,net_amount,payment_method,sold_by) VALUES (?,?,?,?,?,?,?,?)";
            int saleId;
            try (PreparedStatement ps = conn.prepareStatement(saleSql, Statement.RETURN_GENERATED_KEYS)) {
                ps.setString(1, invoiceNo);
                ps.setString(2, customerName);
                ps.setString(3, customerPhone);
                ps.setBigDecimal(4, total);
                ps.setBigDecimal(5, discount);
                ps.setBigDecimal(6, netAmount);
                ps.setString(7, paymentMethod);
                ps.setInt(8, soldBy);
                ps.executeUpdate();
                ResultSet rs = ps.getGeneratedKeys();
                rs.next();
                saleId = rs.getInt(1);
            }

            // Insert sale items and deduct stock
            String itemSql = "INSERT INTO sale_items (sale_id,product_id,quantity,unit_price) VALUES (?,?,?,?)";
            for (Map.Entry<Integer, Integer> entry : items.entrySet()) {
                var product = pdao.getProductById(entry.getKey());
                try (PreparedStatement ps = conn.prepareStatement(itemSql)) {
                    ps.setInt(1, saleId);
                    ps.setInt(2, entry.getKey());
                    ps.setInt(3, entry.getValue());
                    ps.setBigDecimal(4, product.getSellingPrice());
                    ps.executeUpdate();
                }
                // Deduct stock
                int newQty = product.getQuantityInStock() - entry.getValue();
                pdao.updateStock(entry.getKey(), newQty);
            }

            conn.commit();
            return true;

        } catch (Exception e) {
            conn.rollback();
            throw e;
        } finally {
            conn.setAutoCommit(true);
        }
    }

    public int getTotalSalesCount() throws Exception {
        String sql = "SELECT COUNT(*) FROM sales";
        try (Statement st = getConn().createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            return rs.next() ? rs.getInt(1) : 0;
        }
    }

    public BigDecimal getTotalRevenue() throws Exception {
        String sql = "SELECT COALESCE(SUM(net_amount),0) FROM sales";
        try (Statement st = getConn().createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            return rs.next() ? rs.getBigDecimal(1) : BigDecimal.ZERO;
        }
    }

    public List<Map<String, Object>> getMonthlySalesReport() throws Exception {
        List<Map<String, Object>> report = new ArrayList<>();
        String sql = "SELECT DATE_FORMAT(sale_date,'%Y-%m') AS month, " +
                     "COUNT(*) AS total_transactions, SUM(net_amount) AS revenue " +
                     "FROM sales GROUP BY month ORDER BY month DESC LIMIT 12";
        try (Statement st = getConn().createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                Map<String, Object> row = new LinkedHashMap<>();
                row.put("month", rs.getString("month"));
                row.put("transactions", rs.getInt("total_transactions"));
                row.put("revenue", rs.getBigDecimal("revenue"));
                report.add(row);
            }
        }
        return report;
    }

    public List<Map<String, Object>> getTopSellingProducts(int limit) throws Exception {
        List<Map<String, Object>> list = new ArrayList<>();
        String sql = "SELECT p.product_name, SUM(si.quantity) AS total_sold, " +
                     "SUM(si.total_price) AS revenue " +
                     "FROM sale_items si JOIN products p ON si.product_id=p.product_id " +
                     "GROUP BY si.product_id ORDER BY total_sold DESC LIMIT ?";
        try (PreparedStatement ps = getConn().prepareStatement(sql)) {
            ps.setInt(1, limit);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Map<String, Object> row = new LinkedHashMap<>();
                    row.put("productName", rs.getString("product_name"));
                    row.put("totalSold", rs.getInt("total_sold"));
                    row.put("revenue", rs.getBigDecimal("revenue"));
                    list.add(row);
                }
            }
        }
        return list;
    }
}
