<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ page import="com.inventory.model.User, com.inventory.model.Product, java.util.List, java.util.Map" %>
<%
    User user = (User) session.getAttribute("loggedUser");
    List<Product> lowStock = (List<Product>) request.getAttribute("lowStockItems");
    List<Map<String,Object>> topProducts = (List<Map<String,Object>>) request.getAttribute("topProducts");
%>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <title>Dashboard - IMS</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
</head>
<body>

<%@ include file="navbar.jsp" %>

<div class="main-content">
    <div class="page-header">
        <h2>Dashboard</h2>
        <p>Welcome back, <strong><%= user.getFullName() %></strong>! Here is your inventory overview.</p>
    </div>

    <!-- KPI Cards -->
    <div class="kpi-grid">
        <div class="kpi-card blue">
            <div class="kpi-icon">&#128230;</div>
            <div class="kpi-info">
                <h3><%= request.getAttribute("totalProducts") %></h3>
                <p>Total Products</p>
            </div>
        </div>
        <div class="kpi-card green">
            <div class="kpi-icon">&#128178;</div>
            <div class="kpi-info">
                <h3>Rs. <%= String.format("%,.2f", request.getAttribute("inventoryValue")) %></h3>
                <p>Inventory Value</p>
            </div>
        </div>
        <div class="kpi-card orange">
            <div class="kpi-icon">&#128203;</div>
            <div class="kpi-info">
                <h3><%= request.getAttribute("totalSales") %></h3>
                <p>Total Sales</p>
            </div>
        </div>
        <div class="kpi-card purple">
            <div class="kpi-icon">&#128200;</div>
            <div class="kpi-info">
                <h3>Rs. <%= String.format("%,.2f", request.getAttribute("totalRevenue")) %></h3>
                <p>Total Revenue</p>
            </div>
        </div>
        <div class="kpi-card red">
            <div class="kpi-icon">&#9888;</div>
            <div class="kpi-info">
                <h3><%= request.getAttribute("lowStockCount") %></h3>
                <p>Low Stock Alerts</p>
            </div>
        </div>
        <div class="kpi-card teal">
            <div class="kpi-icon">&#128101;</div>
            <div class="kpi-info">
                <h3><%= request.getAttribute("totalUsers") %></h3>
                <p>System Users</p>
            </div>
        </div>
    </div>

    <div class="row-2col">
        <!-- Low Stock Alerts -->
        <div class="card">
            <div class="card-header">&#9888; Low Stock Alerts</div>
            <div class="card-body">
                <% if (lowStock != null && !lowStock.isEmpty()) { %>
                <table class="table">
                    <thead>
                        <tr><th>Product</th><th>In Stock</th><th>Reorder Level</th></tr>
                    </thead>
                    <tbody>
                        <% for (Product p : lowStock) { %>
                        <tr class="warning-row">
                            <td><%= p.getProductName() %></td>
                            <td><span class="badge badge-danger"><%= p.getQuantityInStock() %></span></td>
                            <td><%= p.getReorderLevel() %></td>
                        </tr>
                        <% } %>
                    </tbody>
                </table>
                <% } else { %>
                    <p class="text-success">&#10003; All products are adequately stocked!</p>
                <% } %>
            </div>
        </div>

        <!-- Top Selling Products -->
        <div class="card">
            <div class="card-header">&#128200; Top Selling Products</div>
            <div class="card-body">
                <% if (topProducts != null && !topProducts.isEmpty()) { %>
                <table class="table">
                    <thead>
                        <tr><th>Product</th><th>Sold</th><th>Revenue</th></tr>
                    </thead>
                    <tbody>
                        <% for (Map<String,Object> row : topProducts) { %>
                        <tr>
                            <td><%= row.get("productName") %></td>
                            <td><%= row.get("totalSold") %></td>
                            <td>Rs. <%= String.format("%,.2f", row.get("revenue")) %></td>
                        </tr>
                        <% } %>
                    </tbody>
                </table>
                <% } else { %>
                    <p class="text-muted">No sales data yet.</p>
                <% } %>
            </div>
        </div>
    </div>

    <div class="card quick-links-card">
        <div class="card-header">Quick Actions</div>
        <div class="card-body quick-links">
            <a href="${pageContext.request.contextPath}/products?action=add" class="quick-btn">+ Add Product</a>
            <a href="${pageContext.request.contextPath}/products?action=lowstock" class="quick-btn warning">View Low Stock</a>
            <a href="${pageContext.request.contextPath}/products" class="quick-btn">All Products</a>
        </div>
    </div>
</div>

<script src="${pageContext.request.contextPath}/js/app.js"></script>
</body>
</html>
