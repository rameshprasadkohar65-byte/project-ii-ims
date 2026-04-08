package com.inventory.dao;

import com.inventory.model.Product;
import com.inventory.util.DBConnection;

import java.math.BigDecimal;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * ProductDAO - Handles all CRUD operations for Product
 * Implements Data Access Object design pattern
 */
public class ProductDAO {

    private Connection getConn() throws ClassNotFoundException, SQLException {
        return DBConnection.getInstance().getConnection();
    }

    // ---- CREATE --------------------------------------------------------
    public boolean addProduct(Product p) throws Exception {
        String sql = "INSERT INTO products (product_code, product_name, category_id, supplier_id, " +
                     "description, unit_price, selling_price, quantity_in_stock, reorder_level, unit) " +
                     "VALUES (?,?,?,?,?,?,?,?,?,?)";
        try (PreparedStatement ps = getConn().prepareStatement(sql)) {
            ps.setString(1, p.getProductCode());
            ps.setString(2, p.getProductName());
            ps.setInt(3, p.getCategoryId());
            ps.setInt(4, p.getSupplierId());
            ps.setString(5, p.getDescription());
            ps.setBigDecimal(6, p.getUnitPrice());
            ps.setBigDecimal(7, p.getSellingPrice());
            ps.setInt(8, p.getQuantityInStock());
            ps.setInt(9, p.getReorderLevel());
            ps.setString(10, p.getUnit());
            return ps.executeUpdate() > 0;
        }
    }

    // ---- READ ALL -------------------------------------------------------
    public List<Product> getAllProducts() throws Exception {
        List<Product> list = new ArrayList<>();
        String sql = "SELECT p.*, c.category_name, s.supplier_name " +
                     "FROM products p " +
                     "JOIN categories c ON p.category_id = c.category_id " +
                     "LEFT JOIN suppliers s ON p.supplier_id = s.supplier_id " +
                     "ORDER BY p.product_name";
        try (Statement st = getConn().createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                list.add(mapRow(rs));
            }
        }
        return list;
    }

    // ---- READ BY ID -----------------------------------------------------
    public Product getProductById(int id) throws Exception {
        String sql = "SELECT p.*, c.category_name, s.supplier_name " +
                     "FROM products p " +
                     "JOIN categories c ON p.category_id = c.category_id " +
                     "LEFT JOIN suppliers s ON p.supplier_id = s.supplier_id " +
                     "WHERE p.product_id = ?";
        try (PreparedStatement ps = getConn().prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return mapRow(rs);
            }
        }
        return null;
    }

    // ---- SEARCH ---------------------------------------------------------
    public List<Product> searchProducts(String keyword) throws Exception {
        List<Product> list = new ArrayList<>();
        String sql = "SELECT p.*, c.category_name, s.supplier_name " +
                     "FROM products p " +
                     "JOIN categories c ON p.category_id = c.category_id " +
                     "LEFT JOIN suppliers s ON p.supplier_id = s.supplier_id " +
                     "WHERE p.product_name LIKE ? OR p.product_code LIKE ?";
        try (PreparedStatement ps = getConn().prepareStatement(sql)) {
            ps.setString(1, "%" + keyword + "%");
            ps.setString(2, "%" + keyword + "%");
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(mapRow(rs));
            }
        }
        return list;
    }

    // ---- LOW STOCK ALERT ------------------------------------------------
    public List<Product> getLowStockProducts() throws Exception {
        List<Product> list = new ArrayList<>();
        String sql = "SELECT p.*, c.category_name, s.supplier_name " +
                     "FROM products p " +
                     "JOIN categories c ON p.category_id = c.category_id " +
                     "LEFT JOIN suppliers s ON p.supplier_id = s.supplier_id " +
                     "WHERE p.quantity_in_stock <= p.reorder_level";
        try (Statement st = getConn().createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) list.add(mapRow(rs));
        }
        return list;
    }

    // ---- UPDATE ---------------------------------------------------------
    public boolean updateProduct(Product p) throws Exception {
        String sql = "UPDATE products SET product_name=?, category_id=?, supplier_id=?, " +
                     "description=?, unit_price=?, selling_price=?, quantity_in_stock=?, " +
                     "reorder_level=?, unit=? WHERE product_id=?";
        try (PreparedStatement ps = getConn().prepareStatement(sql)) {
            ps.setString(1, p.getProductName());
            ps.setInt(2, p.getCategoryId());
            ps.setInt(3, p.getSupplierId());
            ps.setString(4, p.getDescription());
            ps.setBigDecimal(5, p.getUnitPrice());
            ps.setBigDecimal(6, p.getSellingPrice());
            ps.setInt(7, p.getQuantityInStock());
            ps.setInt(8, p.getReorderLevel());
            ps.setString(9, p.getUnit());
            ps.setInt(10, p.getProductId());
            return ps.executeUpdate() > 0;
        }
    }

    // ---- UPDATE STOCK ---------------------------------------------------
    public boolean updateStock(int productId, int newQty) throws Exception {
        String sql = "UPDATE products SET quantity_in_stock=? WHERE product_id=?";
        try (PreparedStatement ps = getConn().prepareStatement(sql)) {
            ps.setInt(1, newQty);
            ps.setInt(2, productId);
            return ps.executeUpdate() > 0;
        }
    }

    // ---- DELETE ---------------------------------------------------------
    public boolean deleteProduct(int id) throws Exception {
        String sql = "DELETE FROM products WHERE product_id=?";
        try (PreparedStatement ps = getConn().prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        }
    }

    // ---- DASHBOARD STATS ------------------------------------------------
    public int getTotalProducts() throws Exception {
        String sql = "SELECT COUNT(*) FROM products";
        try (Statement st = getConn().createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            return rs.next() ? rs.getInt(1) : 0;
        }
    }

    public BigDecimal getTotalInventoryValue() throws Exception {
        String sql = "SELECT SUM(quantity_in_stock * selling_price) FROM products";
        try (Statement st = getConn().createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            return rs.next() ? rs.getBigDecimal(1) : BigDecimal.ZERO;
        }
    }

    // ---- HELPER ---------------------------------------------------------
    private Product mapRow(ResultSet rs) throws SQLException {
        Product p = new Product();
        p.setProductId(rs.getInt("product_id"));
        p.setProductCode(rs.getString("product_code"));
        p.setProductName(rs.getString("product_name"));
        p.setCategoryId(rs.getInt("category_id"));
        p.setCategoryName(rs.getString("category_name"));
        p.setSupplierId(rs.getInt("supplier_id"));
        p.setSupplierName(rs.getString("supplier_name"));
        p.setDescription(rs.getString("description"));
        p.setUnitPrice(rs.getBigDecimal("unit_price"));
        p.setSellingPrice(rs.getBigDecimal("selling_price"));
        p.setQuantityInStock(rs.getInt("quantity_in_stock"));
        p.setReorderLevel(rs.getInt("reorder_level"));
        p.setUnit(rs.getString("unit"));
        p.setCreatedAt(rs.getTimestamp("created_at"));
        return p;
    }
}
