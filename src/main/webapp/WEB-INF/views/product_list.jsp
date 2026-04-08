<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ page import="com.inventory.model.Product, java.util.List" %>
<%
    List<Product> products = (List<Product>) request.getAttribute("products");
    String title = request.getAttribute("title") != null ? (String)request.getAttribute("title") : "All Products";
%>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <title><%= title %> - IMS</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
</head>
<body>
<%@ include file="navbar.jsp" %>
<div class="main-content">
    <div class="page-header">
        <h2><%= title %></h2>
        <a href="${pageContext.request.contextPath}/products?action=add" class="btn btn-primary">+ Add Product</a>
    </div>

    <% if (request.getParameter("msg") != null) { %>
    <div class="alert alert-success">Operation completed successfully.</div>
    <% } %>

    <div class="card">
        <div class="card-body">
            <form action="${pageContext.request.contextPath}/products" method="get" class="search-form">
                <input type="hidden" name="action" value="search">
                <input type="text" name="q" placeholder="Search products..." value="${keyword}" class="form-control search-input">
                <button type="submit" class="btn btn-primary">Search</button>
            </form>

            <table class="table table-striped">
                <thead>
                    <tr>
                        <th>#</th>
                        <th>Code</th>
                        <th>Product Name</th>
                        <th>Category</th>
                        <th>Supplier</th>
                        <th>Unit Price (Rs.)</th>
                        <th>Selling Price (Rs.)</th>
                        <th>In Stock</th>
                        <th>Status</th>
                        <th>Actions</th>
                    </tr>
                </thead>
                <tbody>
                    <% if (products != null && !products.isEmpty()) {
                        int i = 1;
                        for (Product p : products) { %>
                    <tr class="<%= p.isLowStock() ? "warning-row" : "" %>">
                        <td><%= i++ %></td>
                        <td><code><%= p.getProductCode() %></code></td>
                        <td><strong><%= p.getProductName() %></strong></td>
                        <td><%= p.getCategoryName() %></td>
                        <td><%= p.getSupplierName() != null ? p.getSupplierName() : "-" %></td>
                        <td><%= String.format("%,.2f", p.getUnitPrice()) %></td>
                        <td><%= String.format("%,.2f", p.getSellingPrice()) %></td>
                        <td><%= p.getQuantityInStock() %> <%= p.getUnit() %></td>
                        <td>
                            <% if (p.isLowStock()) { %>
                                <span class="badge badge-danger">Low Stock</span>
                            <% } else { %>
                                <span class="badge badge-success">OK</span>
                            <% } %>
                        </td>
                        <td class="actions">
                            <a href="${pageContext.request.contextPath}/products?action=edit&id=<%= p.getProductId() %>"
                               class="btn btn-sm btn-warning">Edit</a>
                            <a href="${pageContext.request.contextPath}/products?action=delete&id=<%= p.getProductId() %>"
                               class="btn btn-sm btn-danger"
                               onclick="return confirm('Delete this product?')">Delete</a>
                        </td>
                    </tr>
                    <% } } else { %>
                    <tr><td colspan="10" class="text-center text-muted">No products found.</td></tr>
                    <% } %>
                </tbody>
            </table>
        </div>
    </div>
</div>
<script src="${pageContext.request.contextPath}/js/app.js"></script>
</body>
</html>
