package com.inventory.model;

import java.math.BigDecimal;
import java.sql.Timestamp;

/**
 * Product - Model class representing a product in inventory
 */
public class Product {

    private int productId;
    private String productCode;
    private String productName;
    private int categoryId;
    private String categoryName;
    private int supplierId;
    private String supplierName;
    private String description;
    private BigDecimal unitPrice;
    private BigDecimal sellingPrice;
    private int quantityInStock;
    private int reorderLevel;
    private String unit;
    private Timestamp createdAt;
    private Timestamp updatedAt;

    // Constructors
    public Product() {}

    public Product(String productCode, String productName, int categoryId, int supplierId,
                   BigDecimal unitPrice, BigDecimal sellingPrice, int quantityInStock,
                   int reorderLevel, String unit) {
        this.productCode      = productCode;
        this.productName      = productName;
        this.categoryId       = categoryId;
        this.supplierId       = supplierId;
        this.unitPrice        = unitPrice;
        this.sellingPrice     = sellingPrice;
        this.quantityInStock  = quantityInStock;
        this.reorderLevel     = reorderLevel;
        this.unit             = unit;
    }

    // Getters and Setters
    public int getProductId()                     { return productId; }
    public void setProductId(int productId)       { this.productId = productId; }

    public String getProductCode()                { return productCode; }
    public void setProductCode(String productCode){ this.productCode = productCode; }

    public String getProductName()                { return productName; }
    public void setProductName(String productName){ this.productName = productName; }

    public int getCategoryId()                    { return categoryId; }
    public void setCategoryId(int categoryId)     { this.categoryId = categoryId; }

    public String getCategoryName()               { return categoryName; }
    public void setCategoryName(String categoryName){ this.categoryName = categoryName; }

    public int getSupplierId()                    { return supplierId; }
    public void setSupplierId(int supplierId)     { this.supplierId = supplierId; }

    public String getSupplierName()               { return supplierName; }
    public void setSupplierName(String supplierName){ this.supplierName = supplierName; }

    public String getDescription()                { return description; }
    public void setDescription(String description){ this.description = description; }

    public BigDecimal getUnitPrice()              { return unitPrice; }
    public void setUnitPrice(BigDecimal unitPrice){ this.unitPrice = unitPrice; }

    public BigDecimal getSellingPrice()                   { return sellingPrice; }
    public void setSellingPrice(BigDecimal sellingPrice)  { this.sellingPrice = sellingPrice; }

    public int getQuantityInStock()               { return quantityInStock; }
    public void setQuantityInStock(int qty)       { this.quantityInStock = qty; }

    public int getReorderLevel()                  { return reorderLevel; }
    public void setReorderLevel(int reorderLevel) { this.reorderLevel = reorderLevel; }

    public String getUnit()                       { return unit; }
    public void setUnit(String unit)              { this.unit = unit; }

    public Timestamp getCreatedAt()               { return createdAt; }
    public void setCreatedAt(Timestamp createdAt) { this.createdAt = createdAt; }

    public Timestamp getUpdatedAt()               { return updatedAt; }
    public void setUpdatedAt(Timestamp updatedAt) { this.updatedAt = updatedAt; }

    public boolean isLowStock() {
        return this.quantityInStock <= this.reorderLevel;
    }

    @Override
    public String toString() {
        return "Product{id=" + productId + ", code='" + productCode +
               "', name='" + productName + "', qty=" + quantityInStock + "}";
    }
}
